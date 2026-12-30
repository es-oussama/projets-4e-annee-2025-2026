"""
Métriques d'évaluation pour la segmentation de tumeurs.

Implémente les métriques standard utilisées dans le BraTS Challenge :
- Dice Coefficient (DSC)
- Intersection over Union (IoU / Jaccard)
- Sensitivity (Rappel)
- Specificity
- Hausdorff Distance (HD95)
"""

import numpy as np
import torch
import torch.nn.functional as F


# ============================================================
# FONCTIONS DE PERTE (LOSS)
# ============================================================

class DiceLoss(torch.nn.Module):
    """
    Dice Loss pour la segmentation multi-classes.

    DL = 1 - (2 × |P ∩ G| + ε) / (|P| + |G| + ε)

    où P = prédiction, G = ground truth, ε = lissage
    """

    def __init__(self, smooth=1e-6, num_classes=4):
        super().__init__()
        self.smooth = smooth
        self.num_classes = num_classes

    def forward(self, predictions, targets):
        """
        Args:
            predictions: (B, C, H, W) — logits du modèle
            targets:     (B, H, W)    — masques de vérité terrain
        """
        # Softmax pour obtenir des probabilités
        probs = F.softmax(predictions, dim=1)

        # One-hot encoding des targets
        targets_one_hot = F.one_hot(targets, self.num_classes)
        targets_one_hot = targets_one_hot.permute(0, 3, 1, 2).float()

        # Calcul du Dice par classe
        intersection = (probs * targets_one_hot).sum(dim=(2, 3))
        union = probs.sum(dim=(2, 3)) + targets_one_hot.sum(dim=(2, 3))

        dice_per_class = (2 * intersection + self.smooth) / (union + self.smooth)

        # Moyenne sur toutes les classes (en ignorant le fond)
        dice_loss = 1 - dice_per_class[:, 1:].mean()  # Exclure classe 0 (fond)

        return dice_loss


class CombinedLoss(torch.nn.Module):
    """
    Fonction de perte combinée : Dice Loss + Cross Entropy.

    Cette combinaison est couramment utilisée en segmentation médicale
    car la Dice Loss gère bien le déséquilibre de classes tandis que
    la Cross Entropy fournit un gradient plus stable.
    """

    def __init__(self, dice_weight=0.5, ce_weight=0.5,
                 num_classes=4, class_weights=None):
        super().__init__()
        self.dice_weight = dice_weight
        self.ce_weight = ce_weight
        self.dice_loss = DiceLoss(num_classes=num_classes)

        if class_weights is not None:
            class_weights = torch.FloatTensor(class_weights)
        self.ce_loss = torch.nn.CrossEntropyLoss(weight=class_weights)

    def forward(self, predictions, targets):
        dice = self.dice_loss(predictions, targets)
        ce = self.ce_loss(predictions, targets)
        return self.dice_weight * dice + self.ce_weight * ce


# ============================================================
# MÉTRIQUES D'ÉVALUATION
# ============================================================

def dice_coefficient(predictions, targets, num_classes=4, smooth=1e-6):
    """
    Calcule le Dice Coefficient par classe.

    DSC = 2|P ∩ G| / (|P| + |G|)

    Returns:
        dict: {"classe_i": score_dice} pour chaque classe
    """
    if isinstance(predictions, torch.Tensor):
        preds = predictions.argmax(dim=1).cpu().numpy()
        targets = targets.cpu().numpy()
    else:
        preds = predictions

    dice_scores = {}
    for cls in range(1, num_classes):  # Ignorer le fond (0)
        pred_mask = (preds == cls).astype(np.float32)
        true_mask = (targets == cls).astype(np.float32)

        intersection = (pred_mask * true_mask).sum()
        total = pred_mask.sum() + true_mask.sum()

        if total == 0:
            dice_scores[f"classe_{cls}"] = 1.0  # Pas de tumeur, pas d'erreur
        else:
            dice_scores[f"classe_{cls}"] = (2 * intersection + smooth) / (total + smooth)

    dice_scores["moyenne"] = np.mean(list(dice_scores.values()))
    return dice_scores


def iou_score(predictions, targets, num_classes=4, smooth=1e-6):
    """
    Calcule l'Intersection over Union (IoU / Jaccard Index) par classe.

    IoU = |P ∩ G| / |P ∪ G|
    """
    if isinstance(predictions, torch.Tensor):
        preds = predictions.argmax(dim=1).cpu().numpy()
        targets = targets.cpu().numpy()
    else:
        preds = predictions

    iou_scores = {}
    for cls in range(1, num_classes):
        pred_mask = (preds == cls)
        true_mask = (targets == cls)

        intersection = (pred_mask & true_mask).sum()
        union = (pred_mask | true_mask).sum()

        if union == 0:
            iou_scores[f"classe_{cls}"] = 1.0
        else:
            iou_scores[f"classe_{cls}"] = (intersection + smooth) / (union + smooth)

    iou_scores["moyenne"] = np.mean(list(iou_scores.values()))
    return iou_scores


def sensitivity(predictions, targets, num_classes=4):
    """
    Sensibilité (Rappel / True Positive Rate).

    Sensitivity = TP / (TP + FN)
    """
    if isinstance(predictions, torch.Tensor):
        preds = predictions.argmax(dim=1).cpu().numpy()
        targets = targets.cpu().numpy()
    else:
        preds = predictions

    scores = {}
    for cls in range(1, num_classes):
        tp = ((preds == cls) & (targets == cls)).sum()
        fn = ((preds != cls) & (targets == cls)).sum()

        if (tp + fn) == 0:
            scores[f"classe_{cls}"] = 1.0
        else:
            scores[f"classe_{cls}"] = tp / (tp + fn)

    scores["moyenne"] = np.mean(list(scores.values()))
    return scores


def specificity(predictions, targets, num_classes=4):
    """
    Spécificité (True Negative Rate).

    Specificity = TN / (TN + FP)
    """
    if isinstance(predictions, torch.Tensor):
        preds = predictions.argmax(dim=1).cpu().numpy()
        targets = targets.cpu().numpy()
    else:
        preds = predictions

    scores = {}
    for cls in range(1, num_classes):
        tn = ((preds != cls) & (targets != cls)).sum()
        fp = ((preds == cls) & (targets != cls)).sum()

        if (tn + fp) == 0:
            scores[f"classe_{cls}"] = 1.0
        else:
            scores[f"classe_{cls}"] = tn / (tn + fp)

    scores["moyenne"] = np.mean(list(scores.values()))
    return scores


def compute_all_metrics(predictions, targets, num_classes=4):
    """
    Calcule toutes les métriques d'un coup.

    Returns:
        dict avec dice, iou, sensitivity, specificity
    """
    return {
        "dice": dice_coefficient(predictions, targets, num_classes),
        "iou": iou_score(predictions, targets, num_classes),
        "sensitivity": sensitivity(predictions, targets, num_classes),
        "specificity": specificity(predictions, targets, num_classes),
    }
