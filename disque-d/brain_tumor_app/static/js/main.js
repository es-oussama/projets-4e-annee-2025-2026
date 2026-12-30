/* ══════════════════════════════════════════════════════════════════════════════
   NeuroSeg — main.js
   Index page  : upload form + drag-drop + loading overlay with step messages
   Results page: 3-image slice viewer, slider, histogram, thumbnail gallery
   ══════════════════════════════════════════════════════════════════════════════ */

const onIndex   = !!document.getElementById("analyze-form");
const onResults = !!document.getElementById("img-irm");

// ════════════════════════════════════════════════════════════════════════════════
// INDEX PAGE
// ════════════════════════════════════════════════════════════════════════════════
if (onIndex) {
  // ── Disclaimer modal — affiché une fois par navigateur (localStorage) ─────
  const dModal    = document.getElementById("disclaimer-modal");
  const dCheck    = document.getElementById("disclaimer-accept");
  const dContinue = document.getElementById("disclaimer-continue");
  if (dModal && !localStorage.getItem("neuroseg_disclaimer_ok")) {
    dModal.removeAttribute("hidden");
    dCheck.addEventListener("change", () => { dContinue.disabled = !dCheck.checked; });
    dContinue.addEventListener("click", () => {
      localStorage.setItem("neuroseg_disclaimer_ok", "1");
      dModal.setAttribute("hidden", "");
    });
  }

  const MODALITIES = ["t1", "t1ce", "t2", "flair"];
  const filled     = {};

  MODALITIES.forEach(key => {
    const input = document.getElementById(`file-${key}`);
    const dz    = document.getElementById(`dz-${key}`);
    const fn    = document.getElementById(`fn-${key}`);

    dz.addEventListener("click",   () => input.click());
    dz.addEventListener("keydown", e => { if (e.key === "Enter" || e.key === " ") input.click(); });

    dz.addEventListener("dragover",  e => { e.preventDefault(); dz.classList.add("drag-over"); });
    dz.addEventListener("dragleave", () => dz.classList.remove("drag-over"));

    dz.addEventListener("drop", e => {
      e.preventDefault();
      dz.classList.remove("drag-over");
      const file = e.dataTransfer.files[0];
      if (!file) return;
      if (!isNifti(file.name)) {
        alert(`Fichier ${key.toUpperCase()} : le format doit être .nii ou .nii.gz`);
        return;
      }
      const dt = new DataTransfer();
      dt.items.add(file);
      input.files = dt.files;
      markFilled(key, file.name, dz, fn);
    });

    input.addEventListener("change", () => {
      if (input.files[0]) markFilled(key, input.files[0].name, dz, fn);
    });
  });

  function isNifti(name) {
    const n = name.toLowerCase();
    return n.endsWith(".nii") || n.endsWith(".nii.gz");
  }

  function markFilled(key, name, dz, fn) {
    filled[key] = true;
    dz.classList.add("has-file");
    fn.textContent = name.length > 28 ? name.slice(0, 25) + "…" : name;
    updateSubmitBtn();
  }

  function updateSubmitBtn() {
    const allFilled = MODALITIES.every(k => filled[k]);
    document.getElementById("submit-btn").disabled = !allFilled;
  }

  // Loading overlay with cycling step messages
  const STEPS = [
    "Chargement des fichiers IRM…",
    "Normalisation Z-score des volumes…",
    "Inférence Attention U-Net en cours…",
    "Calcul des statistiques tumorales…",
    "Génération des images de segmentation…",
    "Préparation des résultats…",
  ];
  const STEP_DURATIONS = [5000, 8000, 90000, 5000, 60000, 5000]; // ms per step

  document.getElementById("analyze-form").addEventListener("submit", () => {
    const overlay  = document.getElementById("loading-overlay");
    const stepEl   = document.getElementById("loading-step");
    overlay.removeAttribute("hidden");
    document.getElementById("submit-btn").disabled = true;

    if (!stepEl) return;
    let i = 0;
    function showStep() {
      stepEl.textContent = STEPS[i];
      if (i < STEPS.length - 1) {
        i++;
        setTimeout(showStep, STEP_DURATIONS[i - 1]);
      }
    }
    showStep();
  });
}


// ════════════════════════════════════════════════════════════════════════════════
// RESULTS PAGE
// ════════════════════════════════════════════════════════════════════════════════
if (onResults) {
  // Parse embedded JSON data
  const raw = document.getElementById("app-data");
  if (!raw) { console.error("Missing #app-data"); }
  else {
    const APP = JSON.parse(raw.textContent);
    const { slices, bestSliceArrayIdx, tumorPerSlice, sessionId, totalSlices } = APP;

    // DOM refs
    const imgIrm     = document.getElementById("img-irm");
    const imgSeg     = document.getElementById("img-seg");
    const imgOverlay = document.getElementById("img-overlay");
    const sliceTitle = document.getElementById("slice-title");
    const tumorBadge = document.getElementById("tumor-badge");
    const slider     = document.getElementById("slice-slider");
    const prevBtn    = document.getElementById("prev-btn");
    const nextBtn    = document.getElementById("next-btn");
    const ssNCR      = document.getElementById("ss-ncr");
    const ssED       = document.getElementById("ss-ed");
    const ssET       = document.getElementById("ss-et");
    const thumbStrip = document.getElementById("thumb-strip");
    const thumbCount = document.getElementById("thumb-count");
    const histCanvas = document.getElementById("histogram-canvas");

    let current = 0;  // index into slices[]

    // ── URL builder ─────────────────────────────────────────────────────────
    const base = `/static/results/${sessionId}/`;

    // ── Configure slider ─────────────────────────────────────────────────────
    slider.min   = 0;
    slider.max   = slices.length - 1;
    slider.value = bestSliceArrayIdx;

    // ── Animate progress bars + confidence bars + count-up numbers ───────────
    setTimeout(() => {
      document.querySelectorAll(".class-bar[data-pct], .conf-bar[data-pct]").forEach(bar => {
        bar.style.width = bar.dataset.pct + "%";
      });
    }, 300);

    // Count-up animation for the volume number
    const volEl = document.querySelector(".vol-total-main");
    if (volEl) {
      const raw = volEl.textContent.replace(/\s/g, '').replace(/[^\d.]/g, '');
      const target = parseFloat(raw);
      if (!isNaN(target)) {
        const unit = volEl.querySelector(".vol-unit");
        const unitHtml = unit ? unit.outerHTML : "";
        const dur = 1200, fps = 60, steps = dur / (1000 / fps);
        let step = 0;
        const timer = setInterval(() => {
          step++;
          const t = step / steps;
          const ease = 1 - Math.pow(1 - t, 3);
          const val = Math.round(ease * target);
          volEl.innerHTML = val.toLocaleString("fr-FR") + " " + unitHtml;
          if (step >= steps) { volEl.innerHTML = target.toLocaleString("fr-FR") + " " + unitHtml; clearInterval(timer); }
        }, 1000 / fps);
      }
    }

    // ── Navigate to a slice ──────────────────────────────────────────────────
    function goTo(idx) {
      if (idx < 0 || idx >= slices.length) return;
      current = idx;

      const s = slices[idx];

      // Mark images as loading
      [imgIrm, imgSeg, imgOverlay].forEach(im => im.classList.add("loading"));

      // Update all 3 images
      imgIrm.src     = base + s.irm;
      imgSeg.src     = base + s.seg;
      imgOverlay.src = base + s.overlay;

      // Remove loading class on load
      let loaded = 0;
      [imgIrm, imgSeg, imgOverlay].forEach(im => {
        im.onload  = () => { if (++loaded === 3) [imgIrm, imgSeg, imgOverlay].forEach(x => x.classList.remove("loading")); };
        im.onerror = () => im.classList.remove("loading");
      });

      // Slice title
      sliceTitle.textContent = `Coupe axiale N° ${s.index} / ${totalSlices}`;

      // Tumor badge
      s.has_tumor ? tumorBadge.removeAttribute("hidden") : tumorBadge.setAttribute("hidden", "");

      // Per-slice stats
      ssNCR.textContent = s.ncr.toLocaleString("fr-FR");
      ssED.textContent  = s.ed.toLocaleString("fr-FR");
      ssET.textContent  = s.et.toLocaleString("fr-FR");

      // Slider & buttons
      slider.value     = idx;
      prevBtn.disabled = idx === 0;
      nextBtn.disabled = idx === slices.length - 1;

      // Histogram highlight
      drawHistogram(tumorPerSlice, s.index);

      // Thumbnail highlight
      updateThumbHighlight(idx);

      // Preload neighbours
      [-1, 1, 2].forEach(off => {
        const ni = idx + off;
        if (ni >= 0 && ni < slices.length) {
          const ns = slices[ni];
          [ns.irm, ns.seg, ns.overlay].forEach(fn => { const p = new Image(); p.src = base + fn; });
        }
      });
    }

    // ── Events ───────────────────────────────────────────────────────────────
    slider.addEventListener("input",  () => goTo(parseInt(slider.value)));
    prevBtn.addEventListener("click", () => goTo(current - 1));
    nextBtn.addEventListener("click", () => goTo(current + 1));

    document.addEventListener("keydown", e => {
      if (e.key === "ArrowLeft")  { e.preventDefault(); goTo(current - 1); }
      if (e.key === "ArrowRight") { e.preventDefault(); goTo(current + 1); }
    });

    // ── Histogram ────────────────────────────────────────────────────────────
    function drawHistogram(perSlice, activeAbsIdx) {
      if (!histCanvas) return;

      const dpr = window.devicePixelRatio || 1;
      const W   = histCanvas.clientWidth  || histCanvas.offsetWidth  || 600;
      const H   = histCanvas.clientHeight || histCanvas.offsetHeight || 80;
      histCanvas.width  = W * dpr;
      histCanvas.height = H * dpr;

      const ctx = histCanvas.getContext("2d");
      ctx.scale(dpr, dpr);

      // Dark background
      ctx.fillStyle = "rgba(255,255,255,0.02)";
      ctx.fillRect(0, 0, W, H);

      const n   = perSlice.length;
      const max = Math.max(...perSlice, 1);
      const bw  = W / n;
      const DISP_S = 50, DISP_E = 130;

      perSlice.forEach((val, i) => {
        if (val === 0) return;
        const x = i * bw;
        const h = Math.max(2, (val / max) * (H - 6));
        const y = H - h;
        const isActive  = i === activeAbsIdx;
        const inRange   = i >= DISP_S && i <= DISP_E;

        if (isActive) {
          const g = ctx.createLinearGradient(0, y, 0, H);
          g.addColorStop(0, "#f87171");
          g.addColorStop(1, "rgba(248,113,113,0.3)");
          ctx.fillStyle = g;
          ctx.shadowColor = "#f87171"; ctx.shadowBlur = 8;
        } else if (inRange) {
          const g = ctx.createLinearGradient(0, y, 0, H);
          g.addColorStop(0, "#38bdf8");
          g.addColorStop(1, "rgba(56,189,248,0.15)");
          ctx.fillStyle = g;
          ctx.shadowColor = "transparent"; ctx.shadowBlur = 0;
        } else {
          ctx.fillStyle = "rgba(148,163,184,0.2)";
          ctx.shadowColor = "transparent"; ctx.shadowBlur = 0;
        }

        ctx.beginPath();
        ctx.roundRect(x + 0.5, y, Math.max(bw - 1, 1), h, 2);
        ctx.fill();
      });

      ctx.shadowBlur = 0;

      // Active slice marker
      const ax = activeAbsIdx * bw + bw / 2;
      const grad = ctx.createLinearGradient(0, 0, 0, H);
      grad.addColorStop(0, "rgba(248,113,113,0.8)");
      grad.addColorStop(1, "rgba(248,113,113,0.1)");
      ctx.strokeStyle = grad;
      ctx.lineWidth   = 1.5;
      ctx.setLineDash([3, 3]);
      ctx.beginPath();
      ctx.moveTo(ax, 0);
      ctx.lineTo(ax, H);
      ctx.stroke();
      ctx.setLineDash([]);
    }

    // Click on histogram → jump to that slice
    if (histCanvas) {
      histCanvas.addEventListener("click", e => {
        const rect  = histCanvas.getBoundingClientRect();
        const xPct  = (e.clientX - rect.left) / rect.width;
        const absI  = Math.round(xPct * (tumorPerSlice.length - 1));
        // Find closest slice in our slices[] array
        let best = 0, bestDist = Infinity;
        slices.forEach((s, i) => {
          const d = Math.abs(s.index - absI);
          if (d < bestDist) { bestDist = d; best = i; }
        });
        goTo(best);
      });
    }

    // ── Thumbnail gallery ─────────────────────────────────────────────────────
    const tumorSlices = slices.filter(s => s.has_tumor);
    if (thumbCount) thumbCount.textContent = `${tumorSlices.length} coupe(s)`;

    if (thumbStrip) {
      tumorSlices.forEach(s => {
        const arrayIdx = slices.indexOf(s);
        const item  = document.createElement("div");
        item.className = "thumb-item";
        item.dataset.arrayIdx = arrayIdx;

        const img   = document.createElement("img");
        img.src     = base + s.overlay;
        img.alt     = `Coupe ${s.index}`;
        img.loading = "lazy";
        img.title   = `Coupe ${s.index}`;

        item.appendChild(img);
        item.addEventListener("click", () => goTo(arrayIdx));
        thumbStrip.appendChild(item);
      });
    }

    function updateThumbHighlight(arrayIdx) {
      document.querySelectorAll(".thumb-item").forEach(el => {
        el.classList.toggle("active", parseInt(el.dataset.arrayIdx) === arrayIdx);
      });
      // Scroll active thumbnail into view
      const active = thumbStrip ? thumbStrip.querySelector(".thumb-item.active") : null;
      if (active) active.scrollIntoView({ behavior: "smooth", block: "nearest", inline: "center" });
    }

    // ── Initial render ────────────────────────────────────────────────────────
    goTo(bestSliceArrayIdx);
  }
}
