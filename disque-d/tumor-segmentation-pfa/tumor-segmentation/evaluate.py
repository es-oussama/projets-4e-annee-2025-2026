"""
Script d'évaluation du modèle sur le jeu de test.

Calcule toutes les métriques de segmentation et génère
un rapport d'évaluation détaillé.

Usage:
    python evaluate.py --model_path checkpoints/best_model.pth
    python evaluate.py --model_path checkpoints/best_model.pth --synthetic
"""

import os
import argparse
import json
import numpy as np
import torch
from tqdm import tqdm

from models import UNet, AttentionUNet
from config import MODEL_CONFIG
from utils.dataset import get_dataloaders
from utils.metrics import compute_all_metrics, dice_coefficient, iou_score


def evaluate(model_path, data_dir=None, architecture="unet",
             use_synthetic=False, batch_size=4):
    """
    Évalue le modèle sur les données de validation/test.

    Returns:
        Dictionnaire avec toutes les métriques agrégées
    """
    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")

    # Charger le modèle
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

    # Charger les données
    _, val_loader = get_dataloaders(
        data_dir=data_dir,
        batch_size=batch_size,
        use_synthetic=use_synthetic,
    )

    # Accumuler les métriques
    all_dice = {"classe_1": [], "classe_2": [], "classe_3": []}
    all_iou = {"classe_1": [], "classe_2": [], "classe_3": []}

    print("\n🔬 Évaluation en cours...")

    with torch.no_grad():
        for images, masks in tqdm(val_loader, desc="Évaluation"):
            images = images.to(device)
            masks = masks.to(device)

            outputs = model(images)
            dice = dice_coefficient(outputs, masks)
            iou = iou_score(outputs, masks)

            for cls in ["classe_1", "classe_2", "classe_3"]:
                all_dice[cls].append(dice[cls])
                all_iou[cls].append(iou[cls])

    # Calculer les moyennes
    results = {
        "dice": {},
        "iou": {},
    }

    class_names = {
        "classe_1": "Nécrose (NCR)",
        "classe_2": "Œdème (ED)",
        "classe_3": "Tumeur rehaussée (ET)",
    }

    print("\n" + "=" * 55)
    print("  RAPPORT D'ÉVALUATION")
    print("=" * 55)
    print(f"  Modèle: {architecture}")
    print(f"  Checkpoint: {model_path}")
    print("=" * 55)

    for cls_key, cls_name in class_names.items():
        avg_dice = np.mean(all_dice[cls_key])
        std_dice = np.std(all_dice[cls_key])
        avg_iou = np.mean(all_iou[cls_key])
        std_iou = np.std(all_iou[cls_key])

        results["dice"][cls_key] = {"mean": float(avg_dice), "std": float(std_dice)}
        results["iou"][cls_key] = {"mean": float(avg_iou), "std": float(std_iou)}

        print(f"\n  {cls_name}:")
        print(f"    Dice:  {avg_dice:.4f} ± {std_dice:.4f}")
        print(f"    IoU:   {avg_iou:.4f} ± {std_iou:.4f}")

    # Moyennes globales
    global_dice = np.mean([np.mean(v) for v in all_dice.values()])
    global_iou = np.mean([np.mean(v) for v in all_iou.values()])

    results["dice"]["global"] = float(global_dice)
    results["iou"]["global"] = float(global_iou)

    print(f"\n  {'─' * 40}")
    print(f"  GLOBAL:")
    print(f"    Dice moyen: {global_dice:.4f}")
    print(f"    IoU moyen:  {global_iou:.4f}")
    print("=" * 55)

    # Sauvegarder le rapport
    report_path = os.path.join("logs", "evaluation_report.json")
    os.makedirs("logs", exist_ok=True)
    with open(report_path, "w") as f:
        json.dump(results, f, indent=2)
    print(f"\n✓ Rapport sauvegardé: {report_path}")

    return results


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--model_path", required=True)
    parser.add_argument("--data_dir", default="data/BraTS2021")
    parser.add_argument("--model", default="unet", choices=["unet", "attention_unet"])
    parser.add_argument("--synthetic", action="store_true")
    parser.add_argument("--batch_size", type=int, default=4)
    args = parser.parse_args()

    evaluate(args.model_path, args.data_dir, args.model,
             args.synthetic, args.batch_size)
