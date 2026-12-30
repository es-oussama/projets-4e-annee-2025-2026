"""
Script de prédiction / inférence.

Charge un modèle entraîné et effectue la segmentation
sur de nouvelles images IRM.

Usage:
    python predict.py --model_path checkpoints/best_model.pth --input image.nii.gz
    python predict.py --model_path checkpoints/best_model.pth --input_dir data/test/
"""

import os
import argparse
import numpy as np
import torch
import torch.nn.functional as F
from PIL import Image

from models import UNet, AttentionUNet
from config import MODEL_CONFIG, CLASS_COLORS


def load_model(model_path, architecture="unet", device="cpu"):
    """Charge un modèle depuis un checkpoint."""
    if architecture == "attention_unet":
        model = AttentionUNet(**MODEL_CONFIG)
    else:
        model = UNet(**MODEL_CONFIG)

    checkpoint = torch.load(model_path, map_location=device, weights_only=False)

    if "model_state_dict" in checkpoint:
        model.load_state_dict(checkpoint["model_state_dict"])
    else:
        model.load_state_dict(checkpoint)

    model.to(device)
    model.eval()

    print(f"✓ Modèle chargé: {model_path}")
    if "epoch" in checkpoint:
        print(f"  Époque: {checkpoint['epoch'] + 1}")
    if "val_dice" in checkpoint:
        print(f"  Val Dice: {checkpoint['val_dice']:.4f}")

    return model


def preprocess_image(image_array, target_size=240):
    """
    Prétraitement d'une image pour l'inférence.

    - Normalisation z-score
    - Redimensionnement
    - Conversion en tenseur
    """
    if image_array.ndim == 2:
        # Image 2D → ajouter un axe canal
        image_array = np.expand_dims(image_array, axis=-1)
        # Répliquer sur 4 canaux (simule les 4 modalités)
        image_array = np.repeat(image_array, 4, axis=-1)

    # Normalisation
    for c in range(image_array.shape[-1]):
        ch = image_array[:, :, c]
        mask = ch > 0
        if mask.sum() > 0:
            mean, std = ch[mask].mean(), ch[mask].std() + 1e-8
            ch[mask] = (ch[mask] - mean) / std
        image_array[:, :, c] = ch

    # Redimensionnement
    from skimage.transform import resize
    image_array = resize(
        image_array, (target_size, target_size, image_array.shape[-1]),
        preserve_range=True, anti_aliasing=True
    ).astype(np.float32)

    # Conversion en tenseur (C, H, W)
    tensor = torch.from_numpy(image_array).permute(2, 0, 1).unsqueeze(0).float()
    return tensor


@torch.no_grad()
def predict(model, image_tensor, device="cpu"):
    """
    Effectue la prédiction sur une image.

    Returns:
        prediction: masque de segmentation (H, W) avec classes 0-3
        probabilities: probabilités par classe (4, H, W)
    """
    image_tensor = image_tensor.to(device)

    output = model(image_tensor)
    probabilities = F.softmax(output, dim=1).squeeze(0).cpu().numpy()
    prediction = output.argmax(dim=1).squeeze(0).cpu().numpy()

    return prediction, probabilities


def colorize_mask(mask):
    """Convertit un masque de classes en image RGB colorée."""
    h, w = mask.shape
    rgb = np.zeros((h, w, 3), dtype=np.uint8)

    for cls, color in CLASS_COLORS.items():
        rgb[mask == cls] = color

    return rgb


def predict_single(model_path, input_path, output_dir="results",
                   architecture="unet"):
    """Pipeline complet de prédiction pour une seule image."""
    os.makedirs(output_dir, exist_ok=True)

    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    model = load_model(model_path, architecture, device)

    # Charger l'image
    if input_path.endswith((".nii", ".nii.gz")):
        import nibabel as nib
        nii = nib.load(input_path)
        volume = nii.get_fdata().astype(np.float32)
        # Prendre la coupe centrale
        slice_idx = volume.shape[2] // 2
        image = volume[:, :, slice_idx]
    else:
        image = np.array(Image.open(input_path).convert("L")).astype(np.float32)

    # Prétraitement
    tensor = preprocess_image(image)

    # Prédiction
    mask, probs = predict(model, tensor, device)

    # Sauvegarder les résultats
    colored = colorize_mask(mask)
    output_path = os.path.join(output_dir, "segmentation_result.png")
    Image.fromarray(colored).save(output_path)
    print(f"✓ Résultat sauvegardé: {output_path}")

    # Statistiques
    unique, counts = np.unique(mask, return_counts=True)
    total = mask.size
    print("\n📊 Résultats de la segmentation:")
    for cls, count in zip(unique, counts):
        pct = 100 * count / total
        name = {0: "Fond", 1: "Nécrose", 2: "Œdème", 3: "Tumeur rehaussée"}
        print(f"   {name.get(cls, f'Classe {cls}')}: {pct:.1f}%")

    return mask, probs


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--model_path", required=True)
    parser.add_argument("--input", required=True)
    parser.add_argument("--output_dir", default="results")
    parser.add_argument("--model", default="unet", choices=["unet", "attention_unet"])
    args = parser.parse_args()

    predict_single(args.model_path, args.input, args.output_dir, args.model)
