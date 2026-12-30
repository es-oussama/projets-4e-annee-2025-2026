# Architecture du Projet

## Vue d'ensemble

```
tumor-segmentation/
│
├── main.py                     # Point d'entrée principal (CLI)
├── config.py                   # Configuration centralisée
├── setup.py                    # Installation pip
├── requirements.txt            # Dépendances Python
├── Makefile                    # Commandes rapides (make train, make serve...)
├── .gitignore                  # Fichiers ignorés par Git
├── README.md                   # Documentation principale
│
├── models/                     # 🧠 Architectures de deep learning
│   ├── __init__.py             #    Exports : UNet, AttentionUNet
│   ├── unet.py                 #    U-Net standard (encodeur-décodeur + skip)
│   └── attention_unet.py       #    Attention U-Net (+ portes d'attention)
│
├── utils/                      # 🔧 Utilitaires
│   ├── __init__.py             #    Exports
│   ├── dataset.py              #    BraTSDataset + SyntheticDataset + DataLoaders
│   ├── transforms.py           #    Augmentation (Albumentations)
│   ├── metrics.py              #    DiceLoss, CombinedLoss, Dice, IoU, etc.
│   └── visualization.py        #    Graphiques et visualisations
│
├── data/                       # 📊 Données (non versionnées)
│   ├── raw/                    #    Dataset BraTS brut (depuis Kaggle)
│   └── processed/              #    Données prétraitées (coupes 2D)
│
├── notebooks/                  # 📓 Notebooks Jupyter
│   └── train_colab.ipynb       #    Entraînement sur Google Colab
│
├── templates/                  # 🌐 Templates HTML (Flask)
│   └── index.html              #    Interface web principale
│
├── static/                     # 📁 Fichiers statiques (Flask)
│   ├── css/                    #    Styles CSS
│   ├── js/                     #    Scripts JavaScript
│   └── images/                 #    Images et assets
│
├── tests/                      # ✅ Tests unitaires
│   ├── __init__.py
│   └── test_project.py         #    Tests modèles, métriques, dataset, app
│
├── docs/                       # 📖 Documentation
│   ├── ARCHITECTURE.md         #    Ce fichier
│   └── PROMPT_FRONTEND.md      #    Prompt Claude Code pour le frontend
│
├── checkpoints/                # 💾 Modèles sauvegardés (non versionnés)
│   └── best_model.pth          #    Meilleur modèle (après entraînement)
│
├── results/                    # 📈 Résultats (non versionnés)
│   └── *.png                   #    Visualisations de prédictions
│
├── logs/                       # 📋 Logs d'entraînement
│   └── evaluation_report.json  #    Rapport d'évaluation
│
├── download_data.py            # ⬇️  Script de téléchargement Kaggle
├── train.py                    # 🚀 Pipeline d'entraînement
├── evaluate.py                 # 📊 Évaluation sur la validation
├── predict.py                  # 🔮 Inférence sur nouvelles images
└── app.py                      # 🌐 Application web Flask
```

## Flux de données

```
                    ┌──────────────┐
                    │   Kaggle     │
                    │  BraTS 2020  │
                    └──────┬───────┘
                           │ download_data.py
                           ▼
                    ┌──────────────┐
                    │   data/raw/  │
                    │  (NIfTI 3D)  │
                    └──────┬───────┘
                           │ utils/dataset.py
                           ▼
              ┌────────────────────────┐
              │  DataLoader PyTorch    │
              │  (coupes 2D, 240×240)  │
              │  4 canaux + masque     │
              └────────────┬───────────┘
                           │
              ┌────────────┴───────────┐
              │                        │
              ▼                        ▼
     ┌─────────────┐        ┌─────────────────┐
     │   U-Net     │        │ Attention U-Net  │
     │ (71M params)│        │   (31M params)   │
     └──────┬──────┘        └────────┬─────────┘
              │                        │
              └────────────┬───────────┘
                           │ train.py (Google Colab)
                           ▼
                    ┌──────────────┐
                    │ checkpoints/ │
                    │best_model.pth│
                    └──────┬───────┘
                           │
              ┌────────────┴───────────┐
              │                        │
              ▼                        ▼
     ┌─────────────┐        ┌─────────────────┐
     │ evaluate.py │        │    app.py        │
     │  (métriques)│        │  (Flask web)     │
     └─────────────┘        └─────────────────┘
```

## Modules clés

### models/
- **UNet** : Encodeur (4 niveaux [64→128→256→512]) → Bottleneck (1024) → Décodeur (skip connections)
- **AttentionUNet** : Même structure + AttentionGate à chaque skip connection

### utils/dataset.py
- **BraTSDataset** : Charge les NIfTI, normalise (Z-score), remappe les labels (4→3), extrait les coupes 2D
- **SyntheticBraTSDataset** : Génère des fausses tumeurs pour tester sans données réelles

### utils/metrics.py
- **DiceLoss** : Perte Dice multi-classe (ignore le fond)
- **CombinedLoss** : Dice + Cross-Entropy (pondérées 50/50)
- **Métriques** : Dice, IoU, sensibilité, spécificité par classe

### train.py
- Mixed precision (FP16), gradient clipping, cosine annealing LR
- Early stopping (patience=15), checkpoint automatique
- Compatible CPU et GPU

## Commandes rapides

```bash
make help              # Liste des commandes
make install           # Installer les dépendances
make train-synthetic   # Test rapide (CPU)
make test              # Tests unitaires
make serve             # Lancer l'interface web
```
