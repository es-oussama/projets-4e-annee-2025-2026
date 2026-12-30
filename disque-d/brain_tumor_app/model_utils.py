"""
NIfTI inference pipeline for Attention U-Net brain tumour segmentation (BraTS 2020).

Input  : 4 NIfTI files – T1, T1ce, T2, FLAIR
Output : per-session PNG triplets (irm / seg / overlay) + results.json
"""

import os
import json
import math
import time
import shutil
import numpy as np
import torch
import nibabel as nib
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

DEVICE     = torch.device("cpu")
DISP_START = 50
DISP_END   = 131   # slices 50–130 inclusive

# Exploite tous les cœurs CPU pour l'inférence (réduit le temps sur CPU).
try:
    torch.set_num_threads(os.cpu_count() or 4)
except Exception:
    pass

_model_cache: dict = {}


# ── model ─────────────────────────────────────────────────────────────────────

def load_model(model_path: str):
    if model_path in _model_cache:
        return _model_cache[model_path]
    from models.attention_unet import AttentionUNet
    model = AttentionUNet(in_channels=4, num_classes=4,
                          features=[64, 128, 256, 512], dropout=0.2)
    ck = torch.load(model_path, map_location=DEVICE, weights_only=False)
    model.load_state_dict(ck.get("model_state_dict", ck))
    model.to(DEVICE).eval()
    _model_cache[model_path] = model
    return model


# ── pre-processing ────────────────────────────────────────────────────────────

def zscore_normalize(volume: np.ndarray) -> np.ndarray:
    """Normalise in-place (pas de copie) — évite un pic mémoire de 34 MB par modalité."""
    mask = volume > 0
    if not mask.any():
        return volume
    mu    = float(volume[mask].mean())
    sigma = float(volume[mask].std())
    if sigma > 0:
        volume[mask] = (volume[mask] - mu) / sigma
    return volume


# ── stats helpers ─────────────────────────────────────────────────────────────

def compute_tumor_stats(volume_mm3: float) -> dict:
    volume_cm3  = round(volume_mm3 / 1000, 1)
    diametre_mm = round(2 * (3 * volume_mm3 / (4 * math.pi)) ** (1 / 3), 1) if volume_mm3 > 0 else 0.0
    diametre_cm = round(diametre_mm / 10, 1)

    if diametre_mm < 10:
        comparaison, emoji = "Taille d'un petit pois", "🟢"
    elif diametre_mm < 20:
        comparaison, emoji = "Taille d'une bille", "🔵"
    elif diametre_mm < 30:
        comparaison, emoji = "Taille d'une noix", "🥜"
    elif diametre_mm < 40:
        comparaison, emoji = "Taille d'une balle de ping-pong", "⚪"
    elif diametre_mm < 50:
        comparaison, emoji = "Taille d'une balle de golf", "⛳"
    elif diametre_mm < 70:
        comparaison, emoji = "Taille d'un œuf", "🥚"
    else:
        comparaison, emoji = "Taille d'une balle de tennis", "🎾"

    return {
        "volume_mm3":  volume_mm3,
        "volume_cm3":  volume_cm3,
        "diametre_mm": diametre_mm,
        "diametre_cm": diametre_cm,
        "comparaison": comparaison,
        "emoji":       emoji,
    }


# ── image generation ──────────────────────────────────────────────────────────

def generate_slice_images(flair_slice: np.ndarray,
                           pred_slice:  np.ndarray,
                           slice_idx:   int,
                           out_dir:     str) -> tuple:
    """Write irm_NNN.png / seg_NNN.png / overlay_NNN.png using PIL (fast path)."""
    from PIL import Image, ImageFilter
    import matplotlib.cm as _cm

    # ── 1. Brain mask (fond = 0 exact après normalisation Z-score) ────────────
    brain_mask = flair_slice != 0

    # ── 2. Contraste adaptatif (CLAHE si OpenCV dispo, sinon égalisation globale)
    #        CLAHE travaille sur des patches locaux → révèle les gyri/sillons même
    #        quand le signal global est uniforme (ex: tissu sain dominant).
    f32 = flair_slice.astype(np.float32)
    pos = f32[brain_mask]
    if pos.size >= 100:
        vmin = float(np.percentile(pos, 1))
        vmax = float(np.percentile(pos, 99))
    else:
        vmin, vmax = float(f32.min()), float(f32.max()) or 1.0

    rng       = vmax - vmin if vmax != vmin else 1.0
    raw_uint8 = np.clip((f32 - vmin) / rng * 255, 0, 255).astype(np.uint8)
    raw_uint8[~brain_mask] = 0

    try:
        import cv2

        # ── CLAHE : révèle le contraste local ────────────────────────────────
        clahe = cv2.createCLAHE(clipLimit=3.5, tileGridSize=(4, 4))
        eq    = clahe.apply(raw_uint8)

        # ── Détection de contours Canny : révèle gyri/sillons/bords tumoraux
        #    même quand le signal est uniforme (patients 2, 3…)
        blurred_for_edges = cv2.GaussianBlur(eq, (3, 3), 0)
        edges = cv2.Canny(blurred_for_edges, threshold1=18, threshold2=50)
        edges = cv2.dilate(edges, np.ones((2, 2), np.uint8), iterations=1)
        edges[~brain_mask] = 0

        # Fond d'image : CLAHE + unsharp mask pour la netteté globale
        blur_us = cv2.GaussianBlur(eq, (0, 0), 2.0)
        eq = cv2.addWeighted(eq, 1.5, blur_us, -0.5, 0)
        eq = np.clip(eq, 0, 255).astype(np.uint8)

        # Fusion : les contours anatomiques sont rendus plus brillants (+70)
        eq = np.where(
            edges > 0,
            np.clip(eq.astype(np.int32) + 70, 0, 255).astype(np.uint8),
            eq
        ).astype(np.uint8)

    except ImportError:
        # Fallback sans OpenCV
        brain_px = raw_uint8[brain_mask].astype(np.int32)
        hist, _  = np.histogram(brain_px, bins=256, range=(0, 256))
        cdf      = hist.cumsum()
        cdf_min  = int(cdf[cdf > 0][0])
        n_brain  = int(brain_mask.sum())
        lut      = np.clip(np.round((cdf - cdf_min) / max(n_brain - cdf_min, 1) * 255),
                           0, 255).astype(np.uint8)
        eq = lut[raw_uint8]

    eq[~brain_mask] = 0

    # ── 3. Léger lissage final pour adoucir le grain ──────────────────────────
    eq_smooth = np.array(
        Image.fromarray(eq, "L").filter(ImageFilter.GaussianBlur(radius=0.5))
    ).astype(np.float32) / 255.0
    eq_smooth[~brain_mask] = 0.0

    # ── 4. Colormap inferno (violet→jaune) ───────────────────────────────────
    rgba    = _cm.get_cmap("inferno")(eq_smooth)
    irm_rgb = (rgba[:, :, :3] * 255).astype(np.uint8)
    irm_rgb[~brain_mask] = 0

    irm_fn = f"irm_{slice_idx:03d}.png"
    Image.fromarray(irm_rgb, "RGB").save(os.path.join(out_dir, irm_fn))

    # ── 5. Segmentation (régions colorées sur fond noir) ──────────────────────
    seg_rgb = np.zeros((*flair_slice.shape, 3), dtype=np.uint8)
    seg_rgb[pred_slice == 1] = (255,   0,   0)   # NCR — rouge
    seg_rgb[pred_slice == 2] = (  0, 255,   0)   # ED  — vert
    seg_rgb[pred_slice == 3] = (255, 255,   0)   # ET  — jaune
    seg_fn = f"seg_{slice_idx:03d}.png"
    Image.fromarray(seg_rgb, "RGB").save(os.path.join(out_dir, seg_fn))

    # ── 6. Overlay : base inferno (FLAIR) + couleurs tumeur (alpha=0.55) ─────
    bg = irm_rgb.astype(np.float32)
    ov = bg.copy()
    for cls, color in ((1, (255, 60, 60)), (2, (60, 255, 60)), (3, (255, 255, 60))):
        m = pred_slice == cls
        if m.any():
            ov[m] = (0.45 * bg[m] + 0.55 * np.array(color, dtype=np.float32)).clip(0, 255)
    ov_fn = f"overlay_{slice_idx:03d}.png"
    Image.fromarray(ov.astype(np.uint8), "RGB").save(os.path.join(out_dir, ov_fn))

    return irm_fn, seg_fn, ov_fn


# ── cleanup ───────────────────────────────────────────────────────────────────

def cleanup_old_results(results_dir: str, max_age_hours: float = 1.0) -> None:
    if not os.path.isdir(results_dir):
        return
    cutoff = time.time() - max_age_hours * 3600
    for name in os.listdir(results_dir):
        path = os.path.join(results_dir, name)
        if os.path.isdir(path):
            try:
                if os.path.getmtime(path) < cutoff:
                    shutil.rmtree(path, ignore_errors=True)
            except OSError:
                pass


# ── PDF report ────────────────────────────────────────────────────────────────

def generate_pdf_report(data: dict, results_base_dir: str):
    """Rapport PDF professionnel et illustre de l'analyse (reportlab)."""
    from io import BytesIO
    from datetime import datetime
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as _plt
    from reportlab.lib.pagesizes import A4
    from reportlab.lib.units import cm
    from reportlab.lib import colors
    from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
    from reportlab.platypus import (BaseDocTemplate, PageTemplate, Frame,
                                    Paragraph, Spacer, Table, TableStyle, Image,
                                    PageBreak)

    session_id  = data["session_id"]
    stats       = data["stats"]
    slices      = data.get("slices", [])
    tps         = data.get("tumor_per_slice", []) or []
    best_idx    = data.get("best_slice_array_idx", 0)
    best        = slices[best_idx] if slices else None
    results_dir = os.path.join(results_base_dir, session_id)
    now_str     = datetime.now().strftime("%d/%m/%Y  %H:%M")

    t   = stats["total"]; ncr = stats["ncr"]; ed = stats["ed"]; et = stats["et"]
    conf  = data.get("confidence", {}) or {}
    tumor = bool(stats.get("tumor_detected"))

    DBLUE = colors.HexColor("#1e3a8a")
    C_NCR = "#ef4444"; C_ED = "#10b981"; C_ET = "#f59e0b"
    GREY  = colors.HexColor("#6b7280"); LIGHT = colors.HexColor("#f1f5f9")
    GREYBAR = colors.HexColor("#e5e7eb")

    def _num(x):
        return f"{x:,.0f}".replace(",", " ")

    peak = best["index"] if best else 0
    if tps and max(tps) > 0:
        peak = int(np.argmax(tps))

    # ── donut de composition ─────────────────────────────────────────────────
    donut_path = None
    hist_path  = None
    if tumor and t.get("volume_mm3", 0) > 0:
        try:
            sizes  = [max(ncr["percent"], 0), max(ed["percent"], 0), max(et["percent"], 0)]
            cols   = [C_NCR, C_ED, C_ET]
            labels = [f"NCR {ncr['percent']:.1f}%", f"ED {ed['percent']:.1f}%",
                      f"ET {et['percent']:.1f}%"]
            nz = [(s, c, l) for s, c, l in zip(sizes, cols, labels) if s > 0]
            if nz:
                s2, c2, l2 = zip(*nz)
                fig, ax = _plt.subplots(figsize=(3.4, 3.4), dpi=150)
                ax.pie(s2, colors=c2, labels=l2, startangle=90,
                       wedgeprops=dict(width=0.42, edgecolor="white", linewidth=2),
                       textprops=dict(fontsize=9, fontweight="bold"))
                ax.text(0, 0, f"{t['volume_cm3']:.1f}\ncm3", ha="center", va="center",
                        fontsize=11, fontweight="bold", color="#1e3a8a")
                donut_path = os.path.join(results_dir, "_pdf_donut.png")
                fig.savefig(donut_path, bbox_inches="tight", facecolor="white")
                _plt.close(fig)
        except Exception:
            donut_path = None

    # ── histogramme repartition par coupe ────────────────────────────────────
    if tps and max(tps) > 0:
        try:
            fig, ax = _plt.subplots(figsize=(7.4, 2.5), dpi=150)
            ax.bar(range(len(tps)), tps, color="#3b82f6", width=1.0)
            ax.axvline(peak, color="#ef4444", lw=1.3, ls="--", label=f"Coupe la plus atteinte (N {peak})")
            ax.set_xlabel("Coupe axiale", fontsize=8)
            ax.set_ylabel("Voxels tumoraux", fontsize=8)
            ax.set_title("Repartition de la tumeur par coupe", fontsize=10,
                         fontweight="bold", color="#1f2937")
            ax.tick_params(labelsize=7)
            ax.legend(fontsize=7, loc="upper right")
            ax.spines["top"].set_visible(False); ax.spines["right"].set_visible(False)
            ax.grid(axis="y", alpha=0.25)
            hist_path = os.path.join(results_dir, "_pdf_hist.png")
            fig.savefig(hist_path, bbox_inches="tight", facecolor="white")
            _plt.close(fig)
        except Exception:
            hist_path = None

    # ── styles ───────────────────────────────────────────────────────────────
    ss   = getSampleStyleSheet()
    body = ParagraphStyle("b", parent=ss["Normal"], fontSize=9.5, leading=13)
    h2   = ParagraphStyle("h2", parent=ss["Normal"], fontSize=12, leading=15,
                          textColor=DBLUE, fontName="Helvetica-Bold",
                          spaceBefore=10, spaceAfter=5)
    cap  = ParagraphStyle("cap", parent=ss["Normal"], fontSize=8,
                          alignment=1, textColor=GREY, spaceBefore=4)
    metast = ParagraphStyle("meta", parent=ss["Normal"], fontSize=8, textColor=GREY, leading=11)

    def kpi(label, value, unit=""):
        return [Paragraph(f'<font size=15 color="#1e3a8a"><b>{value}</b></font>'
                          f' <font size=8 color="#6b7280">{unit}</font>', body),
                Paragraph(f'<font size=7.5 color="#6b7280">{label}</font>', body)]

    def _bar(pct, hexcol, total_w):
        pct = max(0.0, min(100.0, float(pct)))
        fw = max(0.05 * cm, total_w * pct / 100.0)
        ew = max(0.05 * cm, total_w - fw)
        b = Table([["", ""]], colWidths=[fw, ew], rowHeights=[0.30 * cm])
        b.setStyle(TableStyle([
            ("BACKGROUND", (0, 0), (0, 0), colors.HexColor(hexcol)),
            ("BACKGROUND", (1, 0), (1, 0), GREYBAR),
            ("TOPPADDING", (0, 0), (-1, -1), 0), ("BOTTOMPADDING", (0, 0), (-1, -1), 0),
            ("LEFTPADDING", (0, 0), (-1, -1), 0), ("RIGHTPADDING", (0, 0), (-1, -1), 0),
        ]))
        return b

    def bar_table(rows, total_w):
        """rows: list of (label, pct, hexcol). Returns a 3-col table with bars."""
        data_rows = [[r[0], _bar(r[1], r[2], total_w), f"{r[1]:.1f} %"] for r in rows]
        tb = Table(data_rows, colWidths=[4.4 * cm, total_w + 0.2 * cm, 1.8 * cm])
        tb.setStyle(TableStyle([
            ("FONTSIZE", (0, 0), (-1, -1), 9), ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
            ("TOPPADDING", (0, 0), (-1, -1), 4), ("BOTTOMPADDING", (0, 0), (-1, -1), 4),
            ("ALIGN", (2, 0), (2, -1), "RIGHT"),
            ("TEXTCOLOR", (2, 0), (2, -1), DBLUE), ("FONTNAME", (2, 0), (2, -1), "Helvetica-Bold"),
        ]))
        return tb

    story = []

    # ── verdict ───────────────────────────────────────────────────────────────
    if tumor:
        vtxt = (f"<b>TUMEUR DETECTEE</b> &mdash; {stats['total_tumor_slices']} "
                f"coupe(s) sur {stats['total_slices']}")
        vbg, vfg = colors.HexColor("#fef3c7"), "#92400e"
    else:
        vtxt = "<b>AUCUNE TUMEUR DETECTEE</b>"
        vbg, vfg = colors.HexColor("#d1fae5"), "#065f46"
    ctxt = ""
    if conf.get("global") is not None:
        warn = " (incertain)" if conf.get("uncertain") else ""
        ctxt = f"Confiance : {conf['global']}%{warn}"
    vrow = Table([[Paragraph(f'<font color="{vfg}">{vtxt}</font>', body),
                   Paragraph(f'<para align="right"><font color="{vfg}"><b>{ctxt}</b></font></para>', body)]],
                 colWidths=[11.3 * cm, 5.2 * cm])
    vrow.setStyle(TableStyle([("BACKGROUND", (0, 0), (-1, -1), vbg),
                              ("TOPPADDING", (0, 0), (-1, -1), 9),
                              ("BOTTOMPADDING", (0, 0), (-1, -1), 9),
                              ("LEFTPADDING", (0, 0), (-1, -1), 12),
                              ("RIGHTPADDING", (0, 0), (-1, -1), 12),
                              ("VALIGN", (0, 0), (-1, -1), "MIDDLE")]))
    story.append(vrow); story.append(Spacer(1, 0.3 * cm))

    # ── synthese interpretative ───────────────────────────────────────────────
    if tumor:
        doms = [("necrose", ncr["percent"]), ("oedeme", ed["percent"]),
                ("tumeur active", et["percent"])]
        dom_name, dom_pct = max(doms, key=lambda x: x[1])
        syn = (f"L'analyse identifie un <b>volume tumoral total de {t['volume_cm3']:.1f} cm3</b> "
               f"({_num(t['volume_mm3'])} mm3) reparti sur {stats['total_tumor_slices']} coupes, "
               f"a dominante <b>{dom_name}</b> ({dom_pct:.1f} %). Diametre equivalent &asymp; "
               f"{t['diametre_mm']:.1f} mm, coupe la plus atteinte N&deg; {peak}.")
        if conf.get("global") is not None:
            syn += (f" Confiance globale du modele : <b>{conf['global']} %</b>"
                    + (" &mdash; resultat a confirmer par un specialiste." if conf.get("uncertain") else "."))
    else:
        syn = "Aucune tumeur significative n'a ete detectee dans ce volume IRM."
    sbox = Table([[Paragraph(syn, body)]], colWidths=[16.5 * cm])
    sbox.setStyle(TableStyle([("BACKGROUND", (0, 0), (-1, -1), colors.HexColor("#eff6ff")),
                              ("LINEBEFORE", (0, 0), (0, 0), 4, DBLUE),
                              ("TOPPADDING", (0, 0), (-1, -1), 8), ("BOTTOMPADDING", (0, 0), (-1, -1), 8),
                              ("LEFTPADDING", (0, 0), (-1, -1), 12), ("RIGHTPADDING", (0, 0), (-1, -1), 10)]))
    story.append(sbox); story.append(Spacer(1, 0.3 * cm))

    # ── indicateurs cles ──────────────────────────────────────────────────────
    kpis = Table([[kpi("Volume tumoral total", _num(t["volume_mm3"]), "mm3"),
                   kpi("Diametre equivalent", f"{t['diametre_mm']:.1f}", "mm"),
                   kpi("Coupes affectees", f"{stats['total_tumor_slices']}",
                       f"/ {stats['total_slices']}"),
                   kpi("Taille de voxel", f"{stats['voxel_size_mm3']:.1f}", "mm3")]],
                 colWidths=[4.12 * cm] * 4)
    kpis.setStyle(TableStyle([("BOX", (0, 0), (-1, -1), 0.5, GREYBAR),
                              ("INNERGRID", (0, 0), (-1, -1), 0.5, GREYBAR),
                              ("BACKGROUND", (0, 0), (-1, -1), LIGHT),
                              ("TOPPADDING", (0, 0), (-1, -1), 9),
                              ("BOTTOMPADDING", (0, 0), (-1, -1), 9),
                              ("LEFTPADDING", (0, 0), (-1, -1), 9),
                              ("VALIGN", (0, 0), (-1, -1), "MIDDLE")]))
    story.append(kpis); story.append(Spacer(1, 0.15 * cm))

    # ── metadonnees d'examen ──────────────────────────────────────────────────
    meta = (f"Volume analyse : 240 &times; 240 &times; {stats['total_slices']} voxels &nbsp;|&nbsp; "
            f"Coupes analysees : {stats['total_slices']} &nbsp;|&nbsp; "
            f"Coupe la plus atteinte : N&deg; {peak} &nbsp;|&nbsp; "
            f"Espacement voxel : {stats['voxel_size_mm3']:.1f} mm3 &nbsp;|&nbsp; "
            f"Session : {session_id[:8]}")
    story.append(Paragraph(meta, metast))

    # ── tableau volumetrique ──────────────────────────────────────────────────
    story.append(Paragraph("Statistiques volumetriques par sous-region", h2))

    def vr(name, d):
        return [name, _num(d["volume_mm3"]), f"{d['volume_cm3']:.1f}",
                f"{d['diametre_mm']:.1f}", f"{d.get('percent', 0):.1f} %"]

    vdata = [["Sous-region", "Volume (mm3)", "Volume (cm3)", "Diametre (mm)", "Proportion"],
             vr("Necrose (NCR)", ncr), vr("Oedeme (ED)", ed), vr("Tumeur active (ET)", et),
             ["Total", _num(t["volume_mm3"]), f"{t['volume_cm3']:.1f}",
              f"{t['diametre_mm']:.1f}", "100 %"]]
    vtab = Table(vdata, colWidths=[4.6 * cm, 3.2 * cm, 3.0 * cm, 3.3 * cm, 2.4 * cm])
    vtab.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), DBLUE), ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
        ("FONTNAME", (0, 0), (-1, 0), "Helvetica-Bold"), ("FONTSIZE", (0, 0), (-1, -1), 9),
        ("GRID", (0, 0), (-1, -1), 0.4, GREYBAR),
        ("ALIGN", (1, 0), (-1, -1), "CENTER"), ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
        ("TOPPADDING", (0, 0), (-1, -1), 6), ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
        ("ROWBACKGROUNDS", (0, 1), (-1, 3), [colors.white, colors.HexColor("#f8fafc")]),
        ("BACKGROUND", (0, 4), (-1, 4), colors.HexColor("#dbeafe")),
        ("FONTNAME", (0, 4), (0, 4), "Helvetica-Bold"),
        ("LINEBEFORE", (0, 1), (0, 1), 4, colors.HexColor(C_NCR)),
        ("LINEBEFORE", (0, 2), (0, 2), 4, colors.HexColor(C_ED)),
        ("LINEBEFORE", (0, 3), (0, 3), 4, colors.HexColor(C_ET)),
    ]))
    story.append(vtab)

    # ── barres : proportions + confiance, cote a cote avec donut ──────────────
    if tumor:
        story.append(Paragraph("Proportions des sous-regions", h2))
        story.append(bar_table([("Necrose (NCR)", ncr["percent"], C_NCR),
                                ("Oedeme (ED)", ed["percent"], C_ED),
                                ("Tumeur active (ET)", et["percent"], C_ET)], 7.0 * cm))

    if conf:
        story.append(Paragraph("Score de confiance du modele", h2))
        def _cc(v):
            try: v = float(v)
            except Exception: return "#3b82f6"
            return "#10b981" if v >= 85 else ("#f59e0b" if v >= 70 else "#ef4444")
        crows = [("Globale", conf.get("global", 0), _cc(conf.get("global", 0)))]
        if tumor:
            crows += [("Necrose (NCR)", conf.get("ncr", 0), _cc(conf.get("ncr", 0))),
                      ("Oedeme (ED)", conf.get("ed", 0), _cc(conf.get("ed", 0))),
                      ("Tumeur active (ET)", conf.get("et", 0), _cc(conf.get("et", 0)))]
        cbars = bar_table([(n, float(v), c) for n, v, c in crows], 7.0 * cm)
        if donut_path and os.path.exists(donut_path):
            combo = Table([[cbars, Image(donut_path, width=5.4 * cm, height=5.4 * cm)]],
                          colWidths=[9.6 * cm, 6.6 * cm])
            combo.setStyle(TableStyle([("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
                                       ("ALIGN", (1, 0), (1, 0), "CENTER")]))
            story.append(combo)
        else:
            story.append(cbars)
        if conf.get("uncertain"):
            story.append(Spacer(1, 0.15 * cm))
            story.append(Paragraph('<font color="#b91c1c"><b>Avertissement :</b> confiance faible '
                                   '(&lt; 70%) &mdash; resultat a verifier par un specialiste.</font>', body))

    # ── page 2 : histogramme + coupe representative ───────────────────────────
    story.append(PageBreak())
    if hist_path and os.path.exists(hist_path):
        story.append(Paragraph("Distribution de la tumeur le long du volume", h2))
        story.append(Image(hist_path, width=16.0 * cm, height=16.0 * cm * 0.34))
        story.append(Paragraph("Nombre de voxels tumoraux par coupe axiale ; "
                               "la ligne rouge indique la coupe la plus atteinte.", cap))
        story.append(Spacer(1, 0.3 * cm))

    if best is not None:
        story.append(Paragraph(f"Coupe axiale representative N&deg; {best['index']}", h2))
        cells, widths = [], []
        for fn in (best.get("irm"), best.get("seg"), best.get("overlay")):
            p = os.path.join(results_dir, fn) if fn else None
            if p and os.path.exists(p):
                cells.append(Image(p, width=5.0 * cm, height=5.0 * cm)); widths.append(5.4 * cm)
        if cells:
            it = Table([cells], colWidths=widths)
            it.setStyle(TableStyle([("ALIGN", (0, 0), (-1, -1), "CENTER")]))
            story.append(it)
            story.append(Paragraph("De gauche a droite : IRM rehaussee (CLAHE + inferno), "
                                   "segmentation predite et superposition.", cap))
        story.append(Spacer(1, 0.2 * cm))
        story.append(Paragraph(
            '<b>Legende des couleurs :</b> '
            '<font color="#ef4444">&#9632; Necrose (NCR)</font> &nbsp; '
            '<font color="#10b981">&#9632; Oedeme (ED)</font> &nbsp; '
            '<font color="#f59e0b">&#9632; Tumeur active (ET)</font>', body))

    story.append(Spacer(1, 0.4 * cm))
    story.append(Paragraph("Methode", h2))
    story.append(Paragraph(
        "Segmentation par reseau Attention U-Net (31,4 M parametres) entraine sur le jeu "
        "BraTS 2020. Les quatre modalites IRM (T1, T1ce, T2, FLAIR) sont normalisees par "
        "Z-score puis traitees coupe par coupe. Les volumes sont obtenus en multipliant le "
        "nombre de voxels de chaque classe par la taille du voxel ; le diametre equivalent "
        "suppose un volume spherique. Le score de confiance derive de l'ecart entre les deux "
        "logits les plus eleves de chaque voxel.", body))

    # ── document ──────────────────────────────────────────────────────────────
    def _decorate(canvas, doc):
        canvas.saveState()
        canvas.setFillColor(DBLUE)
        canvas.rect(0, A4[1] - 2.0 * cm, A4[0], 2.0 * cm, fill=1, stroke=0)
        canvas.setFillColor(colors.white); canvas.setFont("Helvetica-Bold", 13)
        canvas.drawString(2 * cm, A4[1] - 1.15 * cm,
                          "NeuroSeg - Rapport d'analyse de segmentation tumorale")
        canvas.setFont("Helvetica", 8); canvas.setFillColor(colors.HexColor("#bfdbfe"))
        canvas.drawString(2 * cm, A4[1] - 1.62 * cm,
                          f"Session {session_id[:8]}    |    {now_str}    |    Patient anonyme")
        canvas.setFillColor(GREY); canvas.setFont("Helvetica-Oblique", 6.8)
        canvas.drawCentredString(A4[0] / 2, 1.05 * cm,
            "Outil de recherche academique non certifie a usage clinique - "
            "interpretation obligatoire par un professionnel de sante qualifie.")
        canvas.setFont("Helvetica", 7.5)
        canvas.drawRightString(A4[0] - 2 * cm, 0.62 * cm, f"Page {doc.page}")
        canvas.restoreState()

    buf = BytesIO()
    docp = BaseDocTemplate(buf, pagesize=A4, leftMargin=2 * cm, rightMargin=2 * cm,
                           topMargin=2.6 * cm, bottomMargin=1.7 * cm,
                           title="Rapport NeuroSeg", author="NeuroSeg")
    frame = Frame(docp.leftMargin, docp.bottomMargin, docp.width, docp.height, id="m")
    docp.addPageTemplates([PageTemplate(id="all", frames=[frame], onPage=_decorate)])
    docp.build(story)
    buf.seek(0)
    return buf

# ── main inference pipeline ───────────────────────────────────────────────────

def run_inference(paths: dict,
                  model_path: str,
                  session_id: str,
                  results_base_dir: str) -> dict:
    import gc
    gc.collect()   # libère les restes d'une éventuelle analyse précédente

    out_dir = os.path.join(results_base_dir, session_id)
    os.makedirs(out_dir, exist_ok=True)

    cleanup_old_results(results_base_dir)

    # ── load volumes — stockés en float16 (17 MB chacun au lieu de 34 MB) ────
    modality_order = ["t1", "t1ce", "t2", "flair"]

    # Header FLAIR seulement pour les zooms (pas de chargement des données)
    _nib = nib.load(paths["flair"])
    zooms     = _nib.header.get_zooms()[:3]
    voxel_mm3 = float(np.prod(np.abs(zooms))) if all(z > 0 for z in zooms) else 1.0
    del _nib

    normed: dict = {}
    for key in modality_order:
        vol = nib.load(paths[key]).get_fdata(dtype=np.float32)  # 34 MB
        vol[vol == 4] = 3
        zscore_normalize(vol)                   # en place — pas de copie
        normed[key] = vol.astype(np.float16)   # 17 MB (moitié moins)
        del vol
        gc.collect()                            # libère les 34 MB immédiatement

    shape    = normed["flair"].shape
    n_slices = shape[2]

    # ── load model then force GC before inference ────────────────────────────
    model     = load_model(model_path)
    full_mask = np.zeros(shape, dtype=np.uint8)
    gc.collect()

    # ── batch inference ───────────────────────────────────────────────────────
    # Accumulateurs numpy (plus rapides que dict Python)
    _csum = np.zeros(4, dtype=np.float64)   # somme des max-probs par classe
    _ccnt = np.zeros(4, dtype=np.int64)     # nombre de voxels par classe

    BATCH = 2
    for b_start in range(0, n_slices, BATCH):
        b_end  = min(b_start + BATCH, n_slices)
        batch  = np.stack([
            np.stack([normed[k][:, :, s].astype(np.float32)
                      for k in modality_order], axis=0)
            for s in range(b_start, b_end)
        ], axis=0)                                       # (B, 4, H, W)
        tensor = torch.from_numpy(batch).float()

        with torch.inference_mode():
            logits = model(tensor)                       # (B, 4, H, W)

        # ── Confiance via gap des logits (sans exp → rapide sur CPU) ─────
        # gap = max_logit − 2e_max ≥ 0
        #   ≈ 0  → modèle hésitant   → confiance faible
        #   >> 0 → une classe domine → confiance élevée
        logits_np = logits.numpy()                        # (B, 4, H, W)
        preds_np  = logits_np.argmax(axis=1).astype(np.uint8)       # (B, H, W)

        # np.partition : place le 2e plus grand en [-2], le max en [-1] (O(N))
        top2      = np.partition(logits_np, -2, axis=1)[:, -2:, :, :]  # (B,2,H,W)
        gap       = (top2[:, 1] - top2[:, 0]).clip(0)    # (B, H, W)
        conf_arr  = np.clip(gap / 8.0, 0.0, 1.0)         # normalisé [0, 1]

        # Mise à jour du masque
        for i, s in enumerate(range(b_start, b_end)):
            full_mask[:, :, s] = preds_np[i]

        # Accumulation : 2 appels bincount, aucune boucle Python
        p_flat  = preds_np.ravel().astype(np.int64)
        c_flat  = conf_arr.ravel().astype(np.float64)
        _ccnt  += np.bincount(p_flat, minlength=4)
        _csum  += np.bincount(p_flat, weights=c_flat, minlength=4)

        del tensor, logits, logits_np, top2, gap, conf_arr
        del preds_np, p_flat, c_flat, batch
        if b_start % 40 == 0:
            gc.collect()

    # ── score de confiance global ─────────────────────────────────────────────
    _tumor_sum   = float(_csum[1] + _csum[2] + _csum[3])
    _tumor_count = int(_ccnt[1]  + _ccnt[2]  + _ccnt[3])

    if _tumor_count > 0:
        _global_raw = _tumor_sum / _tumor_count
    else:
        _global_raw = float(_csum[0]) / max(int(_ccnt[0]), 1)

    model_confidence = {
        "global":    round(_global_raw * 100, 1),
        "ncr":       round(float(_csum[1]) / max(int(_ccnt[1]), 1) * 100, 1),
        "ed":        round(float(_csum[2]) / max(int(_ccnt[2]), 1) * 100, 1),
        "et":        round(float(_csum[3]) / max(int(_ccnt[3]), 1) * 100, 1),
        "uncertain": _global_raw < 0.70,
    }

    # Garde seulement le FLAIR — libère T1/T1ce/T2 (3 × 17 MB = 51 MB)
    flair_display = normed["flair"]             # référence, pas de copie
    for k in ["t1", "t1ce", "t2"]:
        del normed[k]
    del normed
    gc.collect()

    # ── global statistics ─────────────────────────────────────────────────────
    ncr         = int((full_mask == 1).sum())
    ed          = int((full_mask == 2).sum())
    et          = int((full_mask == 3).sum())
    total_tumor = ncr + ed + et

    tumor_slices    = [s for s in range(n_slices) if (full_mask[:, :, s] > 0).any()]
    tumor_per_slice = [int((full_mask[:, :, s] > 0).sum()) for s in range(n_slices)]

    # ── generate 3-image triplets for display range ───────────────────────────
    disp_start = max(0, DISP_START)
    disp_end   = min(n_slices, DISP_END)

    # ── Pré-calcul surface cérébrale par coupe ───────────────────────────────
    brain_area = np.array(
        [(flair_display[:, :, s] != 0).sum() for s in range(n_slices)],
        dtype=np.int32
    )
    max_brain_area  = int(brain_area.max()) if brain_area.max() > 0 else 1
    brain_threshold = max_brain_area * 0.55

    slices_meta: list = []
    best_score     = -1.0
    best_array_idx = (disp_end - disp_start) // 2   # fallback : milieu

    H, W = flair_display.shape[:2]

    for i, s in enumerate(range(disp_start, disp_end)):
        flair_sl = flair_display[:, :, s]
        mask_sl  = full_mask[:, :, s]

        irm_fn, seg_fn, ov_fn = generate_slice_images(flair_sl, mask_sl, s, out_dir)

        tumor_px    = int((mask_sl > 0).sum())
        slice_brain = int(brain_area[s])

        if slice_brain >= brain_threshold:
            # ── Centre-fill : détecte les coupes "en anneau" (ventricules) ──
            # Dans l'espace Z-score :
            #   tissu cérébral  → Z-score positif (signal > moyenne)
            #   ventricules/LCR → Z-score négatif (signal faible, supprimé en FLAIR)
            # On mesure la fraction de voxels POSITIFS dans la zone centrale.
            # Coupe "anneau"  → centre plein de valeurs négatives → centre_fill bas
            # Coupe "pleine"  → centre plein de tissu positif     → centre_fill élevé
            center = flair_sl[H//3:2*H//3, W//3:2*W//3].astype(np.float32)
            center_vox = center[center != 0]
            if center_vox.size > 50:
                center_fill = float((center_vox > 0).mean())
            else:
                center_fill = 0.5

            # Score : tumeur × surface × remplissage_centre²
            # Le carré pénalise fortement les coupes ventriculaires
            score = (tumor_px + 1) * slice_brain * (center_fill ** 2)
            if score > best_score:
                best_score     = score
                best_array_idx = i

        slices_meta.append({
            "index":     s,
            "irm":       irm_fn,
            "seg":       seg_fn,
            "overlay":   ov_fn,
            "has_tumor": bool((mask_sl > 0).any()),
            "ncr":       int((mask_sl == 1).sum()),
            "ed":        int((mask_sl == 2).sum()),
            "et":        int((mask_sl == 3).sum()),
        })

    # ── build enhanced per-region stats ──────────────────────────────────────
    total_stats = compute_tumor_stats(round(total_tumor * voxel_mm3, 1))
    ncr_stats   = compute_tumor_stats(round(ncr * voxel_mm3, 1))
    ed_stats    = compute_tumor_stats(round(ed  * voxel_mm3, 1))
    et_stats    = compute_tumor_stats(round(et  * voxel_mm3, 1))

    total_stats["voxels"]  = total_tumor
    ncr_stats["voxels"]    = ncr
    ncr_stats["percent"]   = round(100 * ncr / max(total_tumor, 1), 1)
    ed_stats["voxels"]     = ed
    ed_stats["percent"]    = round(100 * ed  / max(total_tumor, 1), 1)
    et_stats["voxels"]     = et
    et_stats["percent"]    = round(100 * et  / max(total_tumor, 1), 1)

    results = {
        "session_id":           session_id,
        "best_slice_array_idx": best_array_idx,
        "tumor_per_slice":      tumor_per_slice,
        "slices":               slices_meta,
        "confidence":           model_confidence,
        "stats": {
            "tumor_detected":     total_tumor > 0,
            "total_slices":       n_slices,
            "total_tumor_slices": len(tumor_slices),
            "voxel_size_mm3":     round(voxel_mm3, 4),
            "total":              total_stats,
            "ncr":                ncr_stats,
            "ed":                 ed_stats,
            "et":                 et_stats,
        },
    }

    with open(os.path.join(out_dir, "results.json"), "w", encoding="utf-8") as fp:
        json.dump(results, fp, indent=2, ensure_ascii=False)

    return results
