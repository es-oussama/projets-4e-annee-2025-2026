"""
Script d'entraînement du modèle de segmentation de tumeurs cérébrales.

Usage:
    python train.py --epochs 50 --batch_size 4 --lr 0.001
    python train.py --synthetic  # Mode test avec données synthétiques
"""

import os
import argparse
import time
import numpy as np
import torch
import torch.nn as nn
from torch.cuda.amp import GradScaler, autocast
from tqdm import tqdm

from config import TRAIN_CONFIG, MODEL_CONFIG, CHECKPOINT_DIR, LOG_DIR
from models import UNet, AttentionUNet
from utils.dataset import get_dataloaders
from utils.metrics import CombinedLoss, dice_coefficient


def parse_args():
    parser = argparse.ArgumentParser(description="Entraînement - Segmentation de Tumeurs")
    parser.add_argument("--data_dir", type=str, default="data/BraTS2021",
                        help="Chemin vers les données BraTS")
    parser.add_argument("--epochs", type=int, default=TRAIN_CONFIG["epochs"])
    parser.add_argument("--batch_size", type=int, default=TRAIN_CONFIG["batch_size"])
    parser.add_argument("--lr", type=float, default=TRAIN_CONFIG["learning_rate"])
    parser.add_argument("--model", type=str, default="unet",
                        choices=["unet", "attention_unet"])
    parser.add_argument("--synthetic", action="store_true",
                        help="Utiliser des données synthétiques (test)")
    parser.add_argument("--resume", type=str, default=None,
                        help="Chemin vers un checkpoint pour reprendre")
    return parser.parse_args()


class Trainer:
    """
    Classe d'entraînement pour la segmentation de tumeurs.

    Gère l'entraînement, la validation, la sauvegarde des checkpoints,
    l'early stopping, et le logging des métriques.
    """

    def __init__(self, model, train_loader, val_loader, args):
        self.model = model
        self.train_loader = train_loader
        self.val_loader = val_loader
        self.args = args

        # Device (GPU si disponible)
        self.device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
        print(f"🖥  Device: {self.device}")
        self.model.to(self.device)

        # Fonction de perte combinée (Dice + CE)
        self.criterion = CombinedLoss(
            dice_weight=0.5, ce_weight=0.5, num_classes=4
        )

        # Optimiseur Adam avec weight decay
        self.optimizer = torch.optim.AdamW(
            model.parameters(),
            lr=args.lr,
            weight_decay=TRAIN_CONFIG["weight_decay"],
        )

        # Scheduler de learning rate
        self.scheduler = torch.optim.lr_scheduler.CosineAnnealingLR(
            self.optimizer, T_max=args.epochs, eta_min=1e-7
        )

        # Mixed precision training
        self.scaler = GradScaler() if TRAIN_CONFIG["mixed_precision"] else None

        # Suivi des métriques
        self.history = {
            "train_loss": [], "val_loss": [],
            "train_dice": [], "val_dice": [],
            "learning_rate": [],
        }

        self.best_val_dice = 0.0
        self.patience_counter = 0

    def train_epoch(self, epoch):
        """Entraîne une époque complète."""
        self.model.train()
        running_loss = 0.0
        running_dice = 0.0
        num_batches = 0

        pbar = tqdm(self.train_loader, desc=f"Époque {epoch+1} [Train]",
                    leave=False)

        for images, masks in pbar:
            images = images.to(self.device)
            masks = masks.to(self.device)

            self.optimizer.zero_grad()

            if self.scaler:
                # Mixed precision
                with autocast():
                    outputs = self.model(images)
                    loss = self.criterion(outputs, masks)

                self.scaler.scale(loss).backward()

                # Gradient clipping
                self.scaler.unscale_(self.optimizer)
                nn.utils.clip_grad_norm_(
                    self.model.parameters(),
                    TRAIN_CONFIG["gradient_clip"]
                )

                self.scaler.step(self.optimizer)
                self.scaler.update()
            else:
                outputs = self.model(images)
                loss = self.criterion(outputs, masks)
                loss.backward()
                nn.utils.clip_grad_norm_(
                    self.model.parameters(),
                    TRAIN_CONFIG["gradient_clip"]
                )
                self.optimizer.step()

            # Métriques
            dice = dice_coefficient(outputs.detach(), masks)
            running_loss += loss.item()
            running_dice += dice["moyenne"]
            num_batches += 1

            pbar.set_postfix({
                "loss": f"{loss.item():.4f}",
                "dice": f"{dice['moyenne']:.4f}",
            })

        avg_loss = running_loss / num_batches
        avg_dice = running_dice / num_batches
        return avg_loss, avg_dice

    @torch.no_grad()
    def validate(self, epoch):
        """Évalue le modèle sur les données de validation."""
        self.model.eval()
        running_loss = 0.0
        running_dice = 0.0
        num_batches = 0

        pbar = tqdm(self.val_loader, desc=f"Époque {epoch+1} [Val]",
                    leave=False)

        for images, masks in pbar:
            images = images.to(self.device)
            masks = masks.to(self.device)

            outputs = self.model(images)
            loss = self.criterion(outputs, masks)

            dice = dice_coefficient(outputs, masks)
            running_loss += loss.item()
            running_dice += dice["moyenne"]
            num_batches += 1

        avg_loss = running_loss / max(num_batches, 1)
        avg_dice = running_dice / max(num_batches, 1)
        return avg_loss, avg_dice

    def save_checkpoint(self, epoch, val_dice, is_best=False):
        """Sauvegarde un checkpoint du modèle."""
        checkpoint = {
            "epoch": epoch,
            "model_state_dict": self.model.state_dict(),
            "optimizer_state_dict": self.optimizer.state_dict(),
            "scheduler_state_dict": self.scheduler.state_dict(),
            "val_dice": val_dice,
            "history": self.history,
        }

        path = os.path.join(CHECKPOINT_DIR, f"checkpoint_epoch_{epoch+1}.pth")
        torch.save(checkpoint, path)

        if is_best:
            best_path = os.path.join(CHECKPOINT_DIR, "best_model.pth")
            torch.save(checkpoint, best_path)
            print(f"  ★ Meilleur modèle sauvegardé (Dice: {val_dice:.4f})")

    def train(self):
        """Boucle d'entraînement principale."""
        print("\n" + "=" * 60)
        print("  ENTRAÎNEMENT — Segmentation de Tumeurs Cérébrales")
        print("=" * 60)
        print(f"  Modèle:     {self.args.model}")
        print(f"  Époques:    {self.args.epochs}")
        print(f"  Batch size: {self.args.batch_size}")
        print(f"  LR:         {self.args.lr}")
        print(f"  Paramètres: {self.model.count_parameters():,}")
        print("=" * 60 + "\n")

        start_time = time.time()

        for epoch in range(self.args.epochs):
            # Entraînement
            train_loss, train_dice = self.train_epoch(epoch)

            # Validation
            val_loss, val_dice = self.validate(epoch)

            # Mise à jour du scheduler
            self.scheduler.step()
            current_lr = self.optimizer.param_groups[0]["lr"]

            # Enregistrer l'historique
            self.history["train_loss"].append(train_loss)
            self.history["val_loss"].append(val_loss)
            self.history["train_dice"].append(train_dice)
            self.history["val_dice"].append(val_dice)
            self.history["learning_rate"].append(current_lr)

            # Affichage
            print(
                f"Époque {epoch+1:3d}/{self.args.epochs} │ "
                f"Train Loss: {train_loss:.4f}  Dice: {train_dice:.4f} │ "
                f"Val Loss: {val_loss:.4f}  Dice: {val_dice:.4f} │ "
                f"LR: {current_lr:.2e}"
            )

            # Sauvegarde du meilleur modèle
            is_best = val_dice > self.best_val_dice
            if is_best:
                self.best_val_dice = val_dice
                self.patience_counter = 0
            else:
                self.patience_counter += 1

            self.save_checkpoint(epoch, val_dice, is_best)

            # Early stopping
            if self.patience_counter >= TRAIN_CONFIG["early_stopping_patience"]:
                print(f"\n⏹  Early stopping après {epoch+1} époques "
                      f"(patience: {TRAIN_CONFIG['early_stopping_patience']})")
                break

        elapsed = time.time() - start_time
        print(f"\n✓ Entraînement terminé en {elapsed/60:.1f} minutes")
        print(f"  Meilleur Dice Score: {self.best_val_dice:.4f}")

        return self.history


def main():
    args = parse_args()

    # Charger les données
    print("📦 Chargement des données...")
    train_loader, val_loader = get_dataloaders(
        data_dir=args.data_dir,
        batch_size=args.batch_size,
        use_synthetic=args.synthetic,
        num_synthetic=500,
    )

    # Créer le modèle
    print("🧠 Création du modèle...")
    if args.model == "attention_unet":
        model = AttentionUNet(**MODEL_CONFIG)
    else:
        model = UNet(**MODEL_CONFIG)

    print(f"   Architecture: {args.model}")
    print(f"   Paramètres:   {model.count_parameters():,}")

    # Reprendre depuis un checkpoint
    if args.resume:
        print(f"📂 Chargement du checkpoint: {args.resume}")
        checkpoint = torch.load(args.resume, map_location="cpu", weights_only=False)
        model.load_state_dict(checkpoint["model_state_dict"])

    # Entraîner
    trainer = Trainer(model, train_loader, val_loader, args)
    history = trainer.train()

    # Sauvegarder l'historique
    import json
    history_serializable = {k: [float(v) for v in vals]
                            for k, vals in history.items()}
    with open(os.path.join(LOG_DIR, "training_history.json"), "w") as f:
        json.dump(history_serializable, f, indent=2)

    print("✓ Historique sauvegardé dans logs/training_history.json")


if __name__ == "__main__":
    main()
