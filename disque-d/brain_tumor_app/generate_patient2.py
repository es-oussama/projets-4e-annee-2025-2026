"""
Génère un patient 2 synthétique à partir des fichiers NIfTI existants.
- Flip axial (gauche-droite) → présentation anatomique différente
- Intensités re-normalisées par modalité → simulation d'un autre scanner
- Bruit gaussien contrôlé → variabilité réaliste
- Légère dilatation/érosion de la région tumorale → volume différent
Résultat : 4 fichiers NIfTI dans patient2/ prêts à uploader.
"""

import os
import numpy as np
import nibabel as nib
from scipy.ndimage import gaussian_filter, binary_dilation, binary_erosion, label

# ── Paramètres ────────────────────────────────────────────────────────────────
SRC_DIR  = os.path.join(os.path.dirname(__file__), "test_data")
DST_DIR  = os.path.join(os.path.dirname(__file__), "patient2")
SEED     = 42          # reproductible
os.makedirs(DST_DIR, exist_ok=True)
rng = np.random.default_rng(SEED)

MODALITIES = ["t1", "t1ce", "t2", "flair"]

# Facteurs de variation par modalité (simule un autre protocole d'acquisition)
INTENSITY_SCALE = {"t1": 0.88, "t1ce": 1.14, "t2": 0.95, "flair": 1.07}
NOISE_STD       = {"t1": 0.04, "t1ce": 0.05, "t2": 0.03, "flair": 0.04}

print("=== NeuroSeg — Génération Patient 2 ===\n")

# ── Charge les volumes ────────────────────────────────────────────────────────
volumes = {}
affines = {}
headers = {}
for mod in MODALITIES:
    path = os.path.join(SRC_DIR, f"{mod}.nii")
    if not os.path.exists(path):
        path = os.path.join(SRC_DIR, f"{mod}.nii.gz")
    if not os.path.exists(path):
        raise FileNotFoundError(f"Fichier introuvable : {mod}.nii (ou .nii.gz) dans {SRC_DIR}")
    img = nib.load(path)
    volumes[mod] = img.get_fdata(dtype=np.float32)
    affines[mod] = img.affine.copy()
    headers[mod] = img.header
    print(f"  Chargé : {mod}  shape={volumes[mod].shape}  max={volumes[mod].max():.1f}")

shape = volumes["flair"].shape
print(f"\n  Dimensions : {shape}")

# ── Détecte la région tumorale via FLAIR (seuil statistique) ─────────────────
flair = volumes["flair"]
brain_mask = flair > 0
brain_vals = flair[brain_mask]
threshold  = float(np.percentile(brain_vals, 92))  # haut de l'histogramme
tumor_mask_raw = (flair > threshold) & brain_mask

# Garde uniquement les composantes connexes de taille > 100 voxels
labeled, n_comp = label(tumor_mask_raw)
tumor_mask = np.zeros_like(tumor_mask_raw)
for comp_id in range(1, n_comp + 1):
    comp = labeled == comp_id
    if comp.sum() > 100:
        tumor_mask |= comp

print(f"  Région tumorale estimée : {tumor_mask.sum()} voxels")

# ── Transformations ───────────────────────────────────────────────────────────
# 1) Flip gauche-droite (axe 0 = LR dans BraTS)
for mod in MODALITIES:
    volumes[mod] = volumes[mod][::-1, :, :]
tumor_mask = tumor_mask[::-1, :, :]
print("  ✓ Flip LR appliqué")

# 2) Légère rotation de la tumeur (dilatation/érosion différentielle)
struct_elem = np.ones((3, 3, 3), dtype=bool)
tumor_dilated  = binary_dilation(tumor_mask, structure=struct_elem, iterations=2)
tumor_eroded   = binary_erosion(tumor_mask,  structure=struct_elem, iterations=1)
tumor_modified = tumor_dilated & ~tumor_eroded  # anneau agrandi

print(f"  ✓ Masque tumoral modifié : {tumor_modified.sum()} voxels "
      f"(+{tumor_modified.sum() - tumor_mask.sum()})")

# 3) Re-normalisation des intensités + bruit par modalité
for mod in MODALITIES:
    vol = volumes[mod].copy()
    mask = vol > 0

    # Re-normalise Z-score
    mu, sigma = vol[mask].mean(), vol[mask].std()
    if sigma > 0:
        vol[mask] = (vol[mask] - mu) / sigma

    # Applique le facteur de scale
    vol[mask] *= INTENSITY_SCALE[mod]

    # Ajoute du bruit gaussien localisé au cerveau
    noise = rng.normal(0, NOISE_STD[mod], vol.shape).astype(np.float32)
    vol[mask] += noise[mask]

    # Accentue légèrement la région tumorale sur T1ce et FLAIR
    if mod in ("t1ce", "flair"):
        vol[tumor_modified] += rng.uniform(0.3, 0.6)

    # Lissage léger pour un aspect réaliste
    vol = gaussian_filter(vol, sigma=0.4)
    vol[~mask] = 0.0

    volumes[mod] = vol

print("  ✓ Intensités re-normalisées et bruit ajouté")

# ── Sauvegarde ────────────────────────────────────────────────────────────────
for mod in MODALITIES:
    # Modifie l'affine pour refléter le flip LR
    affine_new = affines[mod].copy()
    affine_new[0, 0] = -affine_new[0, 0]   # inversion de l'axe X

    new_img  = nib.Nifti1Image(volumes[mod], affine_new, headers[mod])
    out_path = os.path.join(DST_DIR, f"{mod}.nii")
    nib.save(new_img, out_path)
    size_mb = os.path.getsize(out_path) / (1024 * 1024)
    print(f"  Sauvegardé : {out_path}  ({size_mb:.1f} MB)")

print(f"""
╔══════════════════════════════════════════════════════╗
║  Patient 2 généré avec succès dans :                 ║
║  {DST_DIR:<52}║
║                                                      ║
║  Fichiers à uploader dans NeuroSeg :                 ║
║    T1   → patient2/t1.nii                            ║
║    T1ce → patient2/t1ce.nii                          ║
║    T2   → patient2/t2.nii                            ║
║    FLAIR → patient2/flair.nii                        ║
╚══════════════════════════════════════════════════════╝
""")
