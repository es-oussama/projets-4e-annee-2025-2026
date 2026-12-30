"""
Module de visualisation pour la segmentation de tumeurs.

Fournit des fonctions pour afficher les images IRM, les masques
de segmentation, et les résultats de prédiction côte à côte.
"""

import numpy as np
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches
import torch


# Couleurs des classes (RGBA normalisé)
CLASS_COLORS = {
    0: [0, 0, 0, 0],         # Fond — transparent
    1: [1, 0, 0, 0.6],       # NCR — rouge
    2: [0, 1, 0, 0.5],       # ED  — vert
    3: [1, 1, 0, 0.6],       # ET  — jaune
}

CLASS_NAMES = {
    0: "Fond",
    1: "Nécrose (NCR)",
    2: "Œdème (ED)",
    3: "Tumeur rehaussée (ET)",
}


def mask_to_rgba(mask):
    """Convertit un masque de segmentation en image RGBA colorée."""
    h, w = mask.shape
    rgba = np.zeros((h, w, 4))
    for cls, color in CLASS_COLORS.items():
        rgba[mask == cls] = color
    return rgba


def plot_sample(image, mask, prediction=None, slice_idx=None,
                save_path=None, figsize=(16, 5)):
    """
    Affiche un échantillon avec image, vérité terrain et prédiction.

    Args:
        image:       Tensor (C, H, W) ou numpy (H, W, C)
        mask:        Masque de vérité terrain (H, W)
        prediction:  Masque prédit (H, W), optionnel
        slice_idx:   Index de la coupe (pour le titre)
        save_path:   Chemin pour sauvegarder la figure
    """
    if isinstance(image, torch.Tensor):
        image = image.cpu().numpy()
    if isinstance(mask, torch.Tensor):
        mask = mask.cpu().numpy()
    if prediction is not None and isinstance(prediction, torch.Tensor):
        prediction = prediction.cpu().numpy()

    # Si (C, H, W), prendre la modalité FLAIR (index 3) ou la première
    if image.ndim == 3 and image.shape[0] in [1, 4]:
        display_img = image[-1]  # FLAIR
    elif image.ndim == 3:
        display_img = image[:, :, -1]
    else:
        display_img = image

    ncols = 3 if prediction is not None else 2
    fig, axes = plt.subplots(1, ncols, figsize=figsize)

    title_prefix = f"Coupe {slice_idx} — " if slice_idx else ""

    # Image IRM
    axes[0].imshow(display_img, cmap="gray")
    axes[0].set_title(f"{title_prefix}IRM (FLAIR)", fontsize=12)
    axes[0].axis("off")

    # Vérité terrain
    axes[1].imshow(display_img, cmap="gray")
    axes[1].imshow(mask_to_rgba(mask))
    axes[1].set_title(f"{title_prefix}Vérité Terrain", fontsize=12)
    axes[1].axis("off")

    # Prédiction
    if prediction is not None:
        axes[2].imshow(display_img, cmap="gray")
        axes[2].imshow(mask_to_rgba(prediction))
        axes[2].set_title(f"{title_prefix}Prédiction", fontsize=12)
        axes[2].axis("off")

    # Légende
    legend_patches = [
        mpatches.Patch(color=CLASS_COLORS[i][:3], label=CLASS_NAMES[i])
        for i in range(1, 4)
    ]
    fig.legend(handles=legend_patches, loc="lower center",
               ncol=3, fontsize=10, frameon=True)

    plt.tight_layout()
    plt.subplots_adjust(bottom=0.12)

    if save_path:
        plt.savefig(save_path, dpi=150, bbox_inches="tight")
        print(f"Figure sauvegardée: {save_path}")

    plt.show()
    plt.close()


def plot_training_history(history, save_path=None):
    """
    Affiche les courbes d'entraînement (loss et Dice score).

    Args:
        history: dict avec "train_loss", "val_loss", "train_dice", "val_dice"
    """
    fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14, 5))

    epochs = range(1, len(history["train_loss"]) + 1)

    # Courbe de perte
    ax1.plot(epochs, history["train_loss"], "b-", label="Train Loss", linewidth=2)
    ax1.plot(epochs, history["val_loss"], "r-", label="Val Loss", linewidth=2)
    ax1.set_xlabel("Époque", fontsize=12)
    ax1.set_ylabel("Perte", fontsize=12)
    ax1.set_title("Évolution de la Perte", fontsize=14)
    ax1.legend(fontsize=11)
    ax1.grid(True, alpha=0.3)

    # Courbe de Dice
    ax2.plot(epochs, history["train_dice"], "b-", label="Train Dice", linewidth=2)
    ax2.plot(epochs, history["val_dice"], "r-", label="Val Dice", linewidth=2)
    ax2.set_xlabel("Époque", fontsize=12)
    ax2.set_ylabel("Dice Score", fontsize=12)
    ax2.set_title("Évolution du Dice Score", fontsize=14)
    ax2.legend(fontsize=11)
    ax2.grid(True, alpha=0.3)
    ax2.set_ylim(0, 1)

    plt.tight_layout()

    if save_path:
        plt.savefig(save_path, dpi=150, bbox_inches="tight")

    plt.show()
    plt.close()


def plot_metrics_per_class(metrics, save_path=None):
    """
    Affiche un bar chart des métriques par classe.
    """
    class_names = ["NCR", "ED", "ET"]
    metric_names = list(metrics.keys())

    fig, ax = plt.subplots(figsize=(10, 6))

    x = np.arange(len(class_names))
    width = 0.2

    for i, metric in enumerate(metric_names):
        values = [metrics[metric].get(f"classe_{j+1}", 0) for j in range(3)]
        ax.bar(x + i * width, values, width, label=metric.capitalize())

    ax.set_xlabel("Classe de Tumeur", fontsize=12)
    ax.set_ylabel("Score", fontsize=12)
    ax.set_title("Métriques par Classe de Segmentation", fontsize=14)
    ax.set_xticks(x + width)
    ax.set_xticklabels(class_names, fontsize=11)
    ax.legend(fontsize=10)
    ax.set_ylim(0, 1.05)
    ax.grid(True, axis="y", alpha=0.3)

    plt.tight_layout()

    if save_path:
        plt.savefig(save_path, dpi=150, bbox_inches="tight")

    plt.show()
    plt.close()
