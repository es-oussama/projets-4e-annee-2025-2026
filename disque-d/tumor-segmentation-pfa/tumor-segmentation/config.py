"""
Configuration globale du projet de segmentation de tumeurs cérébrales.
"""
import os

# ============================================================
# CHEMINS
# ============================================================
BASE_DIR = os.path.dirname(os.path.abspath(__file__))
DATA_DIR = os.path.join(BASE_DIR, "data")
TRAIN_DIR = os.path.join(DATA_DIR, "train")
VAL_DIR = os.path.join(DATA_DIR, "val")
TEST_DIR = os.path.join(DATA_DIR, "test")
CHECKPOINT_DIR = os.path.join(BASE_DIR, "checkpoints")
LOG_DIR = os.path.join(BASE_DIR, "logs")

os.makedirs(CHECKPOINT_DIR, exist_ok=True)
os.makedirs(LOG_DIR, exist_ok=True)

# ============================================================
# PARAMÈTRES DU MODÈLE
# ============================================================
MODEL_CONFIG = {
    "architecture": "unet",        # "unet" ou "attention_unet"
    "in_channels": 4,              # 4 modalités IRM: T1, T1ce, T2, FLAIR
    "out_channels": 4,             # 4 classes: fond, NCR, ED, ET
    "features": [64, 128, 256, 512],  # Filtres par niveau de l'encodeur
    "dropout": 0.2,
}

# ============================================================
# PARAMÈTRES D'ENTRAÎNEMENT
# ============================================================
TRAIN_CONFIG = {
    "epochs": 100,
    "batch_size": 4,
    "learning_rate": 1e-4,
    "weight_decay": 1e-5,
    "scheduler": "cosine",         # "cosine", "step", "plateau"
    "scheduler_patience": 10,
    "early_stopping_patience": 15,
    "gradient_clip": 1.0,
    "mixed_precision": True,       # Entraînement en précision mixte (FP16)
}

# ============================================================
# PARAMÈTRES DES DONNÉES
# ============================================================
DATA_CONFIG = {
    "image_size": (128, 128, 128),   # Taille des volumes 3D (H, W, D)
    "slice_size": (240, 240),        # Taille des coupes 2D
    "num_workers": 4,
    "pin_memory": True,
    "train_val_split": 0.85,
    "use_2d_slices": True,           # True = coupes 2D, False = volumes 3D
}

# ============================================================
# AUGMENTATION DES DONNÉES
# ============================================================
AUGMENTATION_CONFIG = {
    "horizontal_flip": 0.5,
    "vertical_flip": 0.5,
    "rotation_limit": 15,
    "elastic_transform": 0.3,
    "brightness_contrast": 0.2,
    "gaussian_noise": 0.1,
}

# ============================================================
# CLASSES DE SEGMENTATION (BraTS)
# ============================================================
CLASSES = {
    0: "Fond (Background)",
    1: "Noyau Nécrotique (NCR)",
    2: "Œdème Péritumoral (ED)",
    3: "Tumeur Rehaussée (ET)",
}

CLASS_COLORS = {
    0: (0, 0, 0),        # Noir  — Fond
    1: (255, 0, 0),      # Rouge — Nécrose
    2: (0, 255, 0),      # Vert  — Œdème
    3: (255, 255, 0),    # Jaune — Tumeur rehaussée
}
