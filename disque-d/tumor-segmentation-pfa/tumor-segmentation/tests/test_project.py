"""
Tests unitaires pour le projet de segmentation de tumeurs cérébrales.

Usage :
    pytest tests/
    pytest tests/test_project.py -v
"""

import os
import sys
import pytest
import numpy as np
import torch

# Ajouter le dossier parent au path
sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))


# ============================================================
# TESTS DES MODÈLES
# ============================================================

class TestModels:
    """Tests pour les architectures U-Net et Attention U-Net."""

    def test_unet_forward(self):
        """Vérifie que le U-Net produit la bonne forme de sortie."""
        from models import UNet
        model = UNet(in_channels=4, out_channels=4, features=[16, 32, 64, 128])
        x = torch.randn(2, 4, 240, 240)
        out = model(x)
        assert out.shape == (2, 4, 240, 240), f"Shape inattendue : {out.shape}"

    def test_attention_unet_forward(self):
        """Vérifie que l'Attention U-Net produit la bonne forme de sortie."""
        from models import AttentionUNet
        model = AttentionUNet(in_channels=4, out_channels=4, features=[16, 32, 64, 128])
        x = torch.randn(2, 4, 240, 240)
        out = model(x)
        assert out.shape == (2, 4, 240, 240), f"Shape inattendue : {out.shape}"

    def test_unet_parameter_count(self):
        """Vérifie que le modèle a des paramètres entraînables."""
        from models import UNet
        model = UNet(in_channels=4, out_channels=4, features=[16, 32, 64, 128])
        assert model.count_parameters() > 0

    def test_attention_unet_has_attention_gates(self):
        """Vérifie que l'Attention U-Net contient des portes d'attention."""
        from models import AttentionUNet
        model = AttentionUNet(in_channels=4, out_channels=4, features=[16, 32, 64, 128])
        assert hasattr(model, 'attention_gates')
        assert len(model.attention_gates) > 0

    def test_different_input_sizes(self):
        """Vérifie que le modèle gère différentes tailles d'entrée."""
        from models import UNet
        model = UNet(in_channels=4, out_channels=4, features=[16, 32, 64, 128])
        for size in [128, 160, 192, 240, 256]:
            x = torch.randn(1, 4, size, size)
            out = model(x)
            assert out.shape == (1, 4, size, size), f"Échec pour taille {size}"


# ============================================================
# TESTS DES MÉTRIQUES
# ============================================================

class TestMetrics:
    """Tests pour les fonctions de perte et métriques."""

    def test_dice_loss(self):
        """Vérifie que la Dice Loss retourne une valeur entre 0 et 1."""
        from utils.metrics import DiceLoss
        loss_fn = DiceLoss(num_classes=4)
        pred = torch.randn(2, 4, 64, 64)
        target = torch.randint(0, 4, (2, 64, 64))
        loss = loss_fn(pred, target)
        assert 0 <= loss.item() <= 1, f"Dice Loss hors bornes : {loss.item()}"

    def test_combined_loss(self):
        """Vérifie que la Combined Loss fonctionne."""
        from utils.metrics import CombinedLoss
        loss_fn = CombinedLoss(num_classes=4)
        pred = torch.randn(2, 4, 64, 64)
        target = torch.randint(0, 4, (2, 64, 64))
        loss = loss_fn(pred, target)
        assert loss.item() > 0, "Combined Loss doit être positive"
        assert not torch.isnan(loss), "Combined Loss ne doit pas être NaN"

    def test_dice_coefficient(self):
        """Vérifie le calcul du coefficient Dice."""
        from utils.metrics import dice_coefficient
        pred = torch.randn(2, 4, 64, 64)
        target = torch.randint(0, 4, (2, 64, 64))
        dice = dice_coefficient(pred, target)
        assert 'moyenne' in dice
        assert 0 <= dice['moyenne'] <= 1

    def test_perfect_dice(self):
        """Vérifie que Dice = 1 pour une prédiction parfaite."""
        from utils.metrics import dice_coefficient
        target = torch.zeros(1, 64, 64, dtype=torch.long)
        target[0, 10:30, 10:30] = 1
        target[0, 20:40, 20:40] = 2
        # Créer un pred one-hot qui correspond exactement
        pred = torch.zeros(1, 4, 64, 64)
        for c in range(4):
            pred[0, c][target[0] == c] = 100.0  # Logit très haut
        dice = dice_coefficient(pred, target)
        assert dice['moyenne'] > 0.95, f"Dice parfait trop bas : {dice['moyenne']}"

    def test_compute_all_metrics(self):
        """Vérifie que toutes les métriques sont calculées."""
        from utils.metrics import compute_all_metrics
        pred = torch.randn(2, 4, 64, 64)
        target = torch.randint(0, 4, (2, 64, 64))
        metrics = compute_all_metrics(pred, target)
        assert 'dice' in metrics
        assert 'iou' in metrics
        assert 'sensitivity' in metrics
        assert 'specificity' in metrics


# ============================================================
# TESTS DU DATASET
# ============================================================

class TestDataset:
    """Tests pour le chargement et la préparation des données."""

    def test_synthetic_dataset(self):
        """Vérifie le dataset synthétique."""
        from utils.dataset import SyntheticBraTSDataset
        dataset = SyntheticBraTSDataset(num_samples=5)
        assert len(dataset) == 5
        img, mask = dataset[0]
        assert img.shape == (4, 240, 240), f"Shape image : {img.shape}"
        assert mask.shape == (240, 240), f"Shape mask : {mask.shape}"

    def test_synthetic_mask_classes(self):
        """Vérifie que le masque synthétique contient les bonnes classes."""
        from utils.dataset import SyntheticBraTSDataset
        dataset = SyntheticBraTSDataset(num_samples=3)
        img, mask = dataset[0]
        classes = torch.unique(mask).tolist()
        assert 0 in classes, "Le fond (classe 0) doit être présent"

    def test_dataloaders(self):
        """Vérifie que les dataloaders fonctionnent."""
        from utils.dataset import get_dataloaders
        train_loader, val_loader = get_dataloaders(
            use_synthetic=True, num_synthetic=10, batch_size=2, num_workers=0
        )
        batch_img, batch_mask = next(iter(train_loader))
        assert batch_img.shape[0] <= 2
        assert batch_img.shape[1] == 4
        assert batch_mask.shape[0] <= 2


# ============================================================
# TESTS DU PRÉTRAITEMENT
# ============================================================

class TestPreprocessing:
    """Tests pour le prétraitement des images."""

    def test_preprocess_2d_image(self):
        """Vérifie le prétraitement d'une image 2D."""
        from predict import preprocess_image
        image = np.random.rand(100, 100).astype(np.float32) * 255
        tensor = preprocess_image(image, target_size=240)
        assert tensor.shape == (1, 4, 240, 240)

    def test_preprocess_multichannel(self):
        """Vérifie le prétraitement d'une image multi-canal."""
        from predict import preprocess_image
        image = np.random.rand(100, 100, 4).astype(np.float32) * 255
        tensor = preprocess_image(image, target_size=240)
        assert tensor.shape == (1, 4, 240, 240)


# ============================================================
# TESTS DE PRÉDICTION
# ============================================================

class TestPrediction:
    """Tests pour le pipeline de prédiction."""

    def test_colorize_mask(self):
        """Vérifie la colorisation du masque."""
        from predict import colorize_mask
        mask = np.zeros((64, 64), dtype=np.int64)
        mask[10:20, 10:20] = 1
        mask[20:30, 20:30] = 2
        mask[30:40, 30:40] = 3
        rgb = colorize_mask(mask)
        assert rgb.shape == (64, 64, 3)
        assert rgb.dtype == np.uint8

    def test_predict_function(self):
        """Vérifie la fonction de prédiction."""
        from models import UNet
        from predict import predict
        model = UNet(in_channels=4, out_channels=4, features=[16, 32, 64, 128])
        model.eval()
        x = torch.randn(1, 4, 240, 240)
        mask, probs = predict(model, x)
        assert mask.shape == (240, 240)
        assert probs.shape == (4, 240, 240)
        assert mask.min() >= 0 and mask.max() <= 3


# ============================================================
# TESTS DE L'APPLICATION FLASK
# ============================================================

class TestFlaskApp:
    """Tests pour l'application web Flask."""

    def test_demo_mask(self):
        """Vérifie la génération du masque de démo."""
        from app import generate_demo_mask
        mask = generate_demo_mask((240, 240))
        assert mask.shape == (240, 240)
        assert set(np.unique(mask)).issubset({0, 1, 2, 3})

    def test_overlay(self):
        """Vérifie la création de l'overlay."""
        from app import create_overlay
        gray = np.random.randint(0, 255, (240, 240), dtype=np.uint8)
        mask = np.zeros((240, 240), dtype=np.int64)
        mask[50:100, 50:100] = 2
        overlay = create_overlay(gray, mask)
        assert overlay.shape == (240, 240, 3)
        assert overlay.dtype == np.uint8


if __name__ == "__main__":
    pytest.main([__file__, "-v", "--tb=short"])
