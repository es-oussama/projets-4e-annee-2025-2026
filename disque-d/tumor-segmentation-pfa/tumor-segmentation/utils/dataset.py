"""
Module de chargement des données BraTS.

Gère le chargement des fichiers NIfTI (.nii.gz), l'extraction
de coupes 2D à partir de volumes 3D, et la préparation des
batches pour l'entraînement.
"""

import os
import glob
import numpy as np
import torch
from torch.utils.data import Dataset, DataLoader
from sklearn.model_selection import train_test_split

try:
    import nibabel as nib
except ImportError:
    nib = None
    print("⚠ nibabel non installé. Installer avec: pip install nibabel")

from .transforms import get_train_transforms, get_val_transforms


class BraTSDataset(Dataset):
    """
    Dataset pour les données BraTS.

    Chaque patient contient 4 modalités IRM :
        - T1    : Pondération T1
        - T1ce  : T1 avec injection de gadolinium
        - T2    : Pondération T2
        - FLAIR : Fluid-Attenuated Inversion Recovery

    Et un masque de segmentation avec 4 classes :
        0: Fond, 1: NCR, 2: ED, 3: ET (remappé de 4)

    Args:
        data_dir:    Chemin vers le dossier des données
        transform:   Transformations d'augmentation (albumentations)
        slice_range: Tuple (start, end) pour sélectionner les coupes
        mode:        "train", "val" ou "test"
    """

    def __init__(self, data_dir, transform=None,
                 slice_range=(60, 120), mode="train"):
        self.data_dir = data_dir
        self.transform = transform
        self.slice_range = slice_range
        self.mode = mode

        # Trouver tous les dossiers patients
        self.patient_dirs = sorted(glob.glob(os.path.join(data_dir, "*")))
        self.patient_dirs = [d for d in self.patient_dirs if os.path.isdir(d)]

        # Construire la liste de toutes les coupes disponibles
        self.samples = self._build_sample_list()
        print(f"[{mode.upper()}] {len(self.patient_dirs)} patients, "
              f"{len(self.samples)} coupes")

    def _build_sample_list(self):
        """
        Construit la liste des (patient_dir, slice_index) disponibles.
        On ne garde que les coupes contenant potentiellement de la tumeur.
        """
        samples = []
        start, end = self.slice_range

        for patient_dir in self.patient_dirs:
            for slice_idx in range(start, end):
                samples.append((patient_dir, slice_idx))

        return samples

    def _load_nifti(self, filepath):
        """Charge un fichier NIfTI et retourne le volume numpy."""
        if nib is None:
            raise ImportError("nibabel requis pour charger les données BraTS")
        img = nib.load(filepath)
        return img.get_fdata().astype(np.float32)

    def _find_modality_file(self, patient_dir, modality):
        """Trouve le fichier correspondant à une modalité."""
        patterns = [
            f"*_{modality}.nii.gz",
            f"*_{modality}.nii",
        ]
        for pattern in patterns:
            files = glob.glob(os.path.join(patient_dir, pattern))
            if files:
                return files[0]
        return None

    def _normalize_slice(self, slice_2d):
        """
        Normalisation par z-score d'une coupe 2D.
        On ne normalise que les voxels non-nuls (cerveau).
        """
        mask = slice_2d > 0
        if mask.sum() > 0:
            mean = slice_2d[mask].mean()
            std = slice_2d[mask].std() + 1e-8
            slice_2d[mask] = (slice_2d[mask] - mean) / std
        return slice_2d

    def _remap_labels(self, seg):
        """
        Remappe les labels BraTS :
            0 → 0 (fond)
            1 → 1 (NCR - noyau nécrotique)
            2 → 2 (ED - œdème)
            4 → 3 (ET - tumeur rehaussée)
        """
        new_seg = np.zeros_like(seg)
        new_seg[seg == 1] = 1
        new_seg[seg == 2] = 2
        new_seg[seg == 4] = 3
        return new_seg

    def __len__(self):
        return len(self.samples)

    def __getitem__(self, idx):
        patient_dir, slice_idx = self.samples[idx]

        # Charger les 4 modalités
        modalities = ["t1", "t1ce", "t2", "flair"]
        slices = []

        for mod in modalities:
            filepath = self._find_modality_file(patient_dir, mod)
            if filepath is None:
                # Fallback : générer une coupe vide
                slices.append(np.zeros((240, 240), dtype=np.float32))
                continue

            volume = self._load_nifti(filepath)
            slice_2d = volume[:, :, slice_idx]
            slice_2d = self._normalize_slice(slice_2d)
            slices.append(slice_2d)

        # Charger le masque de segmentation
        seg_file = self._find_modality_file(patient_dir, "seg")
        if seg_file is not None:
            seg_volume = self._load_nifti(seg_file)
            mask = seg_volume[:, :, slice_idx].astype(np.int64)
            mask = self._remap_labels(mask)
        else:
            mask = np.zeros((240, 240), dtype=np.int64)

        # Empiler les modalités : (4, H, W)
        image = np.stack(slices, axis=-1)  # (H, W, 4) pour albumentations

        # Appliquer les transformations
        if self.transform:
            augmented = self.transform(image=image, mask=mask)
            image = augmented["image"]
            mask = augmented["mask"]
        else:
            image = torch.from_numpy(image).permute(2, 0, 1).float()
            mask = torch.from_numpy(mask).long()

        return image, mask


class SyntheticBraTSDataset(Dataset):
    """
    Dataset synthétique pour tester le pipeline sans données réelles.

    Génère des images aléatoires avec des "tumeurs" simulées
    (cercles/ellipses) pour valider l'architecture et le pipeline.
    """

    def __init__(self, num_samples=200, image_size=240,
                 num_classes=4, transform=None):
        self.num_samples = num_samples
        self.image_size = image_size
        self.num_classes = num_classes
        self.transform = transform

    def __len__(self):
        return self.num_samples

    def __getitem__(self, idx):
        h, w = self.image_size, self.image_size

        # Générer une image synthétique (4 canaux = 4 modalités)
        image = np.random.randn(h, w, 4).astype(np.float32) * 0.3

        # Créer un masque avec une tumeur simulée
        mask = np.zeros((h, w), dtype=np.int64)

        # Ajouter un fond de "cerveau" (ellipse)
        cy, cx = h // 2, w // 2
        Y, X = np.ogrid[:h, :w]
        brain_mask = ((X - cx) ** 2 / (90 ** 2) + (Y - cy) ** 2 / (70 ** 2)) < 1
        image[brain_mask] += 1.0  # Le cerveau est plus lumineux

        # Ajouter une tumeur (cercle aléatoire)
        tumor_cx = np.random.randint(cx - 40, cx + 40)
        tumor_cy = np.random.randint(cy - 30, cy + 30)
        tumor_r = np.random.randint(10, 30)

        tumor_mask = ((X - tumor_cx) ** 2 + (Y - tumor_cy) ** 2) < tumor_r ** 2
        mask[tumor_mask] = 3  # Tumeur rehaussée

        # Ajouter un œdème autour de la tumeur
        edema_r = tumor_r + np.random.randint(5, 15)
        edema_mask = ((X - tumor_cx) ** 2 + (Y - tumor_cy) ** 2) < edema_r ** 2
        edema_mask = edema_mask & ~tumor_mask
        mask[edema_mask] = 2  # Œdème

        # Noyau nécrotique au centre
        ncr_r = max(3, tumor_r // 3)
        ncr_mask = ((X - tumor_cx) ** 2 + (Y - tumor_cy) ** 2) < ncr_r ** 2
        mask[ncr_mask] = 1  # Nécrose

        # Modifier l'image en fonction des labels
        image[tumor_mask] += 2.0
        image[edema_mask] += 0.8
        image[ncr_mask] -= 0.5

        if self.transform:
            augmented = self.transform(image=image, mask=mask)
            image = augmented["image"]
            mask = augmented["mask"]
        else:
            image = torch.from_numpy(image).permute(2, 0, 1).float()
            mask = torch.from_numpy(mask).long()

        return image, mask


def get_dataloaders(data_dir=None, batch_size=4, num_workers=4,
                    use_synthetic=False, num_synthetic=500):
    """
    Crée les DataLoaders pour l'entraînement et la validation.

    Args:
        data_dir:       Chemin vers les données BraTS
        batch_size:     Taille du batch
        num_workers:    Nombre de workers pour le chargement
        use_synthetic:  Utiliser des données synthétiques (pour tester)
        num_synthetic:  Nombre d'échantillons synthétiques

    Returns:
        train_loader, val_loader
    """
    train_transform = get_train_transforms()
    val_transform = get_val_transforms()

    if use_synthetic:
        # Mode synthétique pour tester le pipeline
        full_dataset = SyntheticBraTSDataset(
            num_samples=num_synthetic,
            transform=None,  # On applique les transforms séparément
        )

        # Split train/val
        train_size = int(0.85 * len(full_dataset))
        val_size = len(full_dataset) - train_size
        train_dataset, val_dataset = torch.utils.data.random_split(
            full_dataset, [train_size, val_size]
        )

        print(f"[SYNTHÉTIQUE] Train: {train_size}, Val: {val_size}")

    else:
        # Mode réel avec données BraTS
        if data_dir is None:
            raise ValueError("data_dir requis pour les données réelles")

        all_patients = sorted(glob.glob(os.path.join(data_dir, "*")))
        all_patients = [d for d in all_patients if os.path.isdir(d)]

        train_patients, val_patients = train_test_split(
            all_patients, test_size=0.15, random_state=42
        )

        # Créer des dossiers temporaires avec des liens symboliques
        train_dataset = BraTSDataset(data_dir, transform=train_transform, mode="train")
        val_dataset = BraTSDataset(data_dir, transform=val_transform, mode="val")

    train_loader = DataLoader(
        train_dataset,
        batch_size=batch_size,
        shuffle=True,
        num_workers=num_workers,
        pin_memory=True,
        drop_last=True,
    )

    val_loader = DataLoader(
        val_dataset,
        batch_size=batch_size,
        shuffle=False,
        num_workers=num_workers,
        pin_memory=True,
    )

    return train_loader, val_loader
