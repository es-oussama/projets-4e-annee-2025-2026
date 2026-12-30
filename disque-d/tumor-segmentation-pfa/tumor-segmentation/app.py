"""
Application web Flask pour la démonstration de la segmentation.

Permet de charger une image IRM via un navigateur web et
d'afficher le résultat de la segmentation en temps réel.

Usage:
    python app.py
    → Ouvrir http://localhost:5000
"""

import os
import io
import base64
import numpy as np
import torch
from flask import Flask, render_template, request, jsonify
from PIL import Image

from models import UNet, AttentionUNet
from config import MODEL_CONFIG, CLASS_COLORS
from predict import preprocess_image, predict, colorize_mask

app = Flask(__name__)

# ============================================================
# CONFIGURATION
# ============================================================
MODEL_PATH = os.environ.get("MODEL_PATH", "checkpoints/best_model.pth")
ARCHITECTURE = os.environ.get("ARCHITECTURE", "unet")
DEVICE = torch.device("cuda" if torch.cuda.is_available() else "cpu")

# Charger le modèle au démarrage
model = None


def load_model_global():
    """Charge le modèle en mémoire."""
    global model

    if not os.path.exists(MODEL_PATH):
        print(f"⚠ Modèle non trouvé: {MODEL_PATH}")
        print("  L'application fonctionnera en mode démo (sans modèle réel)")
        return

    if ARCHITECTURE == "attention_unet":
        model = AttentionUNet(**MODEL_CONFIG)
    else:
        model = UNet(**MODEL_CONFIG)

    checkpoint = torch.load(MODEL_PATH, map_location=DEVICE, weights_only=False)
    if "model_state_dict" in checkpoint:
        model.load_state_dict(checkpoint["model_state_dict"])
    else:
        model.load_state_dict(checkpoint)

    model.to(DEVICE)
    model.eval()
    print(f"✓ Modèle chargé: {ARCHITECTURE} sur {DEVICE}")


# ============================================================
# ROUTES
# ============================================================

@app.route("/")
def index():
    """Page principale."""
    return render_template("index.html")


@app.route("/predict", methods=["POST"])
def predict_route():
    """
    Endpoint de prédiction.

    Reçoit une image en base64, effectue la segmentation,
    retourne le masque coloré et les statistiques.
    """
    try:
        # Récupérer l'image
        if "file" in request.files:
            file = request.files["file"]
            image = Image.open(file).convert("L")
        elif request.json and "image" in request.json:
            img_data = base64.b64decode(request.json["image"])
            image = Image.open(io.BytesIO(img_data)).convert("L")
        else:
            return jsonify({"error": "Aucune image fournie"}), 400

        image_array = np.array(image).astype(np.float32)

        # Prétraitement
        tensor = preprocess_image(image_array)

        if model is not None:
            # Prédiction réelle
            mask, probs = predict(model, tensor, DEVICE)
        else:
            # Mode démo : générer un masque synthétique
            mask = generate_demo_mask(image_array.shape)
            probs = np.zeros((4, mask.shape[0], mask.shape[1]))

        # Coloriser le masque
        colored = colorize_mask(mask)
        colored_pil = Image.fromarray(colored)

        # Encoder en base64
        buffer = io.BytesIO()
        colored_pil.save(buffer, format="PNG")
        mask_b64 = base64.b64encode(buffer.getvalue()).decode()

        # Superposition sur l'image originale
        original_resized = image.resize((mask.shape[1], mask.shape[0]))
        overlay = create_overlay(np.array(original_resized), mask)
        buffer2 = io.BytesIO()
        Image.fromarray(overlay).save(buffer2, format="PNG")
        overlay_b64 = base64.b64encode(buffer2.getvalue()).decode()

        # Statistiques
        unique, counts = np.unique(mask, return_counts=True)
        total = mask.size
        stats = {}
        class_names = {0: "Fond", 1: "Nécrose", 2: "Œdème", 3: "Tumeur rehaussée"}
        for cls, count in zip(unique, counts):
            stats[class_names.get(int(cls), f"Classe {cls}")] = round(100 * count / total, 2)

        return jsonify({
            "mask": mask_b64,
            "overlay": overlay_b64,
            "stats": stats,
            "tumor_detected": int(mask.max() > 0),
        })

    except Exception as e:
        return jsonify({"error": str(e)}), 500


def create_overlay(original_gray, mask, alpha=0.5):
    """Crée une superposition de l'image originale et du masque."""
    # Convertir en RGB
    if original_gray.ndim == 2:
        rgb = np.stack([original_gray] * 3, axis=-1)
    else:
        rgb = original_gray

    # Redimensionner si nécessaire
    from skimage.transform import resize
    if rgb.shape[:2] != mask.shape:
        rgb = resize(rgb, (mask.shape[0], mask.shape[1], 3),
                     preserve_range=True).astype(np.uint8)

    overlay = rgb.copy()
    for cls in range(1, 4):
        color = CLASS_COLORS[cls]
        region = mask == cls
        overlay[region] = (
            (1 - alpha) * overlay[region] +
            alpha * np.array(color)
        ).astype(np.uint8)

    return overlay


def generate_demo_mask(shape):
    """Génère un masque de démo synthétique."""
    h, w = shape[:2]
    mask = np.zeros((240, 240), dtype=np.int64)

    cy, cx = 120, 120
    Y, X = np.ogrid[:240, :240]

    # Tumeur
    r = 25
    tumor = ((X - cx + 20)**2 + (Y - cy - 10)**2) < r**2
    mask[tumor] = 3

    # Œdème
    edema = ((X - cx + 20)**2 + (Y - cy - 10)**2) < (r + 15)**2
    mask[edema & ~tumor] = 2

    # Nécrose
    ncr = ((X - cx + 20)**2 + (Y - cy - 10)**2) < (r // 3)**2
    mask[ncr] = 1

    return mask


# ============================================================
# TEMPLATES (inline pour simplicité)
# ============================================================

TEMPLATE_DIR = os.path.join(os.path.dirname(__file__), "templates")
os.makedirs(TEMPLATE_DIR, exist_ok=True)

# Créer le template HTML s'il n'existe pas
template_path = os.path.join(TEMPLATE_DIR, "index.html")
if not os.path.exists(template_path):
    with open(template_path, "w") as f:
        f.write("""<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>🧠 Segmentation de Tumeurs Cérébrales</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: 'Segoe UI', system-ui, sans-serif;
            background: #0a0e1a;
            color: #e0e0e0;
            min-height: 100vh;
        }
        .header {
            background: linear-gradient(135deg, #1a1f35, #0d1117);
            padding: 2rem;
            text-align: center;
            border-bottom: 2px solid #2563eb;
        }
        .header h1 { font-size: 2rem; color: #60a5fa; }
        .header p { color: #94a3b8; margin-top: 0.5rem; }
        .container { max-width: 1200px; margin: 2rem auto; padding: 0 1rem; }
        .upload-zone {
            border: 2px dashed #334155;
            border-radius: 12px;
            padding: 3rem;
            text-align: center;
            cursor: pointer;
            transition: all 0.3s;
            background: #111827;
        }
        .upload-zone:hover { border-color: #2563eb; background: #1e293b; }
        .upload-zone.dragover { border-color: #60a5fa; background: #1e3a5f; }
        .btn {
            background: #2563eb;
            color: white;
            border: none;
            padding: 0.75rem 2rem;
            border-radius: 8px;
            font-size: 1rem;
            cursor: pointer;
            transition: all 0.3s;
        }
        .btn:hover { background: #1d4ed8; }
        .btn:disabled { opacity: 0.5; cursor: not-allowed; }
        .results {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 1.5rem;
            margin-top: 2rem;
        }
        .result-card {
            background: #111827;
            border-radius: 12px;
            padding: 1.5rem;
            border: 1px solid #1e293b;
        }
        .result-card h3 { color: #60a5fa; margin-bottom: 1rem; }
        .result-card img { width: 100%; border-radius: 8px; }
        .stats {
            margin-top: 2rem;
            background: #111827;
            border-radius: 12px;
            padding: 1.5rem;
            border: 1px solid #1e293b;
        }
        .stat-bar {
            display: flex;
            align-items: center;
            margin: 0.75rem 0;
        }
        .stat-label { width: 180px; font-size: 0.9rem; }
        .stat-fill {
            height: 24px;
            border-radius: 4px;
            transition: width 0.5s ease;
            min-width: 2px;
        }
        .stat-value { margin-left: 0.75rem; font-weight: bold; }
        .legend { display: flex; gap: 1.5rem; margin-top: 1rem; flex-wrap: wrap; }
        .legend-item { display: flex; align-items: center; gap: 0.5rem; }
        .legend-color { width: 16px; height: 16px; border-radius: 3px; }
        .loading { display: none; text-align: center; padding: 2rem; }
        .spinner {
            border: 3px solid #334155;
            border-top: 3px solid #2563eb;
            border-radius: 50%;
            width: 40px; height: 40px;
            animation: spin 1s linear infinite;
            margin: 0 auto 1rem;
        }
        @keyframes spin { to { transform: rotate(360deg); } }
        #preview { max-height: 300px; margin: 1rem auto; display: none; border-radius: 8px; }
    </style>
</head>
<body>
    <div class="header">
        <h1>🧠 Segmentation de Tumeurs Cérébrales</h1>
        <p>Intelligence Artificielle — U-Net Deep Learning</p>
    </div>

    <div class="container">
        <div class="upload-zone" id="dropZone" onclick="document.getElementById('fileInput').click()">
            <p style="font-size:3rem; margin-bottom:1rem;">📤</p>
            <p style="font-size:1.1rem;">Glissez une image IRM ici ou cliquez pour sélectionner</p>
            <p style="color:#64748b; margin-top:0.5rem;">Formats: PNG, JPEG, NIfTI</p>
            <input type="file" id="fileInput" accept="image/*,.nii,.nii.gz" style="display:none">
        </div>

        <div style="text-align:center; margin-top:1rem;">
            <img id="preview">
        </div>

        <div style="text-align:center; margin-top:1rem;">
            <button class="btn" id="predictBtn" disabled onclick="submitPrediction()">
                🔬 Lancer la Segmentation
            </button>
        </div>

        <div class="loading" id="loading">
            <div class="spinner"></div>
            <p>Analyse en cours... Le modèle segmente les régions tumorales.</p>
        </div>

        <div class="results" id="results" style="display:none;">
            <div class="result-card">
                <h3>📷 Masque de Segmentation</h3>
                <img id="maskResult">
            </div>
            <div class="result-card">
                <h3>🔍 Superposition</h3>
                <img id="overlayResult">
            </div>
        </div>

        <div class="stats" id="statsSection" style="display:none;">
            <h3 style="color:#60a5fa; margin-bottom:1rem;">📊 Résultats de l'Analyse</h3>
            <div id="statsContainer"></div>
            <div class="legend">
                <div class="legend-item">
                    <div class="legend-color" style="background:#ff0000;"></div>
                    <span>Nécrose (NCR)</span>
                </div>
                <div class="legend-item">
                    <div class="legend-color" style="background:#00ff00;"></div>
                    <span>Œdème (ED)</span>
                </div>
                <div class="legend-item">
                    <div class="legend-color" style="background:#ffff00;"></div>
                    <span>Tumeur rehaussée (ET)</span>
                </div>
            </div>
        </div>
    </div>

    <script>
        let selectedFile = null;
        const dropZone = document.getElementById('dropZone');
        const fileInput = document.getElementById('fileInput');
        const preview = document.getElementById('preview');
        const predictBtn = document.getElementById('predictBtn');

        // Drag & Drop
        dropZone.addEventListener('dragover', (e) => {
            e.preventDefault();
            dropZone.classList.add('dragover');
        });
        dropZone.addEventListener('dragleave', () => dropZone.classList.remove('dragover'));
        dropZone.addEventListener('drop', (e) => {
            e.preventDefault();
            dropZone.classList.remove('dragover');
            handleFile(e.dataTransfer.files[0]);
        });

        fileInput.addEventListener('change', (e) => handleFile(e.target.files[0]));

        function handleFile(file) {
            if (!file) return;
            selectedFile = file;
            predictBtn.disabled = false;

            if (file.type.startsWith('image/')) {
                const reader = new FileReader();
                reader.onload = (e) => {
                    preview.src = e.target.result;
                    preview.style.display = 'block';
                };
                reader.readAsDataURL(file);
            }
        }

        async function submitPrediction() {
            if (!selectedFile) return;

            document.getElementById('loading').style.display = 'block';
            document.getElementById('results').style.display = 'none';
            document.getElementById('statsSection').style.display = 'none';
            predictBtn.disabled = true;

            const formData = new FormData();
            formData.append('file', selectedFile);

            try {
                const response = await fetch('/predict', { method: 'POST', body: formData });
                const data = await response.json();

                if (data.error) {
                    alert('Erreur: ' + data.error);
                    return;
                }

                // Afficher les résultats
                document.getElementById('maskResult').src = 'data:image/png;base64,' + data.mask;
                document.getElementById('overlayResult').src = 'data:image/png;base64,' + data.overlay;
                document.getElementById('results').style.display = 'grid';

                // Statistiques
                const statsContainer = document.getElementById('statsContainer');
                statsContainer.innerHTML = '';
                const colors = { 'Fond': '#334155', 'Nécrose': '#ff0000', 'Œdème': '#00ff00', 'Tumeur rehaussée': '#ffff00' };

                for (const [label, pct] of Object.entries(data.stats)) {
                    const color = colors[label] || '#2563eb';
                    statsContainer.innerHTML += `
                        <div class="stat-bar">
                            <span class="stat-label">${label}</span>
                            <div style="flex:1; background:#1e293b; border-radius:4px; overflow:hidden;">
                                <div class="stat-fill" style="width:${pct}%; background:${color};"></div>
                            </div>
                            <span class="stat-value">${pct}%</span>
                        </div>
                    `;
                }
                document.getElementById('statsSection').style.display = 'block';

            } catch (err) {
                alert('Erreur de connexion: ' + err.message);
            } finally {
                document.getElementById('loading').style.display = 'none';
                predictBtn.disabled = false;
            }
        }
    </script>
</body>
</html>""")


# ============================================================
# LANCEMENT
# ============================================================

if __name__ == "__main__":
    load_model_global()
    print("\n🌐 Application web démarrée: http://localhost:5000\n")
    app.run(host="0.0.0.0", port=5000, debug=True)
