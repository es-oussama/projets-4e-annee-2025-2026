# 🧠 Segmentation de Tumeurs Cérébrales par Deep Learning

**Projet de Fin d'Année (PFA) — Génie Informatique 2025-2026**

Segmentation automatique des tumeurs cérébrales à partir d'images IRM multimodales en utilisant les architectures U-Net et Attention U-Net, entraînées sur Google Colab avec le dataset BraTS 2020.

---

## 📁 Structure du Projet

```
tumor-segmentation/
├── config.py                  # Configuration globale (chemins, hyperparamètres)
├── download_data.py           # Téléchargement du dataset BraTS depuis Kaggle
├── train.py                   # Pipeline d'entraînement (local ou Colab)
├── train_colab.ipynb          # Notebook Google Colab (prêt à l'emploi)
├── evaluate.py                # Évaluation avec rapport JSON
├── predict.py                 # Inférence sur de nouvelles images
├── app.py                     # Application web Flask (démonstration)
├── requirements.txt           # Dépendances Python
├── models/
│   ├── unet.py                # Architecture U-Net
│   └── attention_unet.py      # Architecture Attention U-Net
└── utils/
    ├── dataset.py             # Chargement BraTS + dataset synthétique
    ├── transforms.py          # Augmentation (Albumentations)
    ├── metrics.py             # Dice Loss, IoU, sensibilité, spécificité
    └── visualization.py       # Visualisations et graphiques
```

---

## 🚀 Workflow Complet

### Étape 1 : Télécharger le dataset (Kaggle)

```bash
pip install kaggle
python download_data.py
```

### Étape 2 : Entraîner sur Google Colab

1. Ouvrir `train_colab.ipynb` dans Google Colab
2. Sélectionner Runtime > Change runtime type > GPU (T4)
3. Exécuter toutes les cellules
4. Le modèle sera sauvegardé dans Google Drive

### Étape 3 : Lancer l'interface web

```bash
pip install -r requirements.txt
python app.py
# Ouvrir http://localhost:5000
```

---

## 🧪 Test rapide (sans GPU)

```bash
python train.py --synthetic --epochs 10 --batch_size 2
python app.py
```

---

## 📊 Métriques cibles

| Région | Dice | IoU |
|--------|------|-----|
| Whole Tumor (WT) | >= 0.88 | >= 0.80 |
| Tumor Core (TC) | >= 0.82 | >= 0.72 |
| Enhancing Tumor (ET) | >= 0.78 | >= 0.65 |

---

## 📚 Références

1. Ronneberger et al. (2015) — U-Net (MICCAI)
2. Oktay et al. (2018) — Attention U-Net (MIDL)
3. Menze et al. (2015) — BraTS Benchmark (IEEE TMI)
4. Isensee et al. (2021) — nnU-Net (Nature Methods)
