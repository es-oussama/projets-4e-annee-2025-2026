"""
Transformations et augmentation de données pour l'imagerie médicale.

Utilise Albumentations pour appliquer des transformations géométriques
et d'intensité adaptées aux images IRM cérébrales.
"""

import numpy as np
import torch

try:
    import albumentations as A
    from albumentations.pytorch import ToTensorV2
    HAS_ALBUMENTATIONS = True
except ImportError:
    HAS_ALBUMENTATIONS = False
    print("⚠ albumentations non installé. Augmentation désactivée.")


def get_train_transforms(image_size=240):
    """
    Transformations d'entraînement avec augmentation.

    Inclut :
    - Retournements horizontaux et verticaux
    - Rotations légères
    - Transformation élastique (simule les déformations anatomiques)
    - Ajustements de luminosité/contraste
    - Bruit gaussien
    """
    if not HAS_ALBUMENTATIONS:
        return None

    return A.Compose([
        A.Resize(image_size, image_size),

        # Transformations géométriques
        A.HorizontalFlip(p=0.5),
        A.VerticalFlip(p=0.5),
        A.Rotate(limit=15, border_mode=0, p=0.5),

        # Transformation élastique — très utile en imagerie médicale
        A.ElasticTransform(
            alpha=120, sigma=120 * 0.05,
            p=0.3,
        ),

        # Déformations en grille
        A.GridDistortion(num_steps=5, distort_limit=0.1, p=0.2),

        # Ajustements d'intensité
        A.RandomBrightnessContrast(
            brightness_limit=0.2, contrast_limit=0.2, p=0.3
        ),

        # Bruit gaussien (simule le bruit d'acquisition IRM)
        A.GaussNoise(std_range=(0.01, 0.05), p=0.2),

        # Flou gaussien léger
        A.GaussianBlur(blur_limit=(3, 5), p=0.1),

        # Conversion en tenseur PyTorch
        ToTensorV2(),
    ])


def get_val_transforms(image_size=240):
    """
    Transformations de validation (pas d'augmentation).
    Uniquement resize et conversion en tenseur.
    """
    if not HAS_ALBUMENTATIONS:
        return None

    return A.Compose([
        A.Resize(image_size, image_size),
        ToTensorV2(),
    ])


def get_test_transforms(image_size=240):
    """Transformations pour l'inférence / le test."""
    return get_val_transforms(image_size)


class BasicTransform:
    """
    Transformation basique sans albumentations.
    Utilisée comme fallback si albumentations n'est pas installé.
    """

    def __init__(self, image_size=240):
        self.image_size = image_size

    def __call__(self, image, mask):
        # Resize simple avec interpolation
        from skimage.transform import resize

        image = resize(image, (self.image_size, self.image_size, image.shape[-1]),
                       preserve_range=True, anti_aliasing=True).astype(np.float32)
        mask = resize(mask, (self.image_size, self.image_size),
                      order=0, preserve_range=True, anti_aliasing=False).astype(np.int64)

        image = torch.from_numpy(image).permute(2, 0, 1).float()
        mask = torch.from_numpy(mask).long()

        return {"image": image, "mask": mask}
