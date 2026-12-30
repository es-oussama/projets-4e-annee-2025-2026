"""
Script de téléchargement du dataset BraTS 2020 depuis Kaggle.

Ce script télécharge, extrait et organise le dataset BraTS 2020
pour l'entraînement du modèle de segmentation.

=== PRÉREQUIS ===
1. Créer un compte Kaggle : https://www.kaggle.com
2. Générer une clé API :
   - Aller sur https://www.kaggle.com/settings
   - Section "API" → "Create New Token"
   - Cela télécharge un fichier kaggle.json
3. Placer le fichier kaggle.json :
   - Linux/Mac : ~/.kaggle/kaggle.json
   - Windows   : C:\\Users\\<username>\\.kaggle\\kaggle.json
4. Installer le package kaggle :
   pip install kaggle

=== USAGE ===
    python download_data.py
    python download_data.py --dataset awsaf49/brats20-dataset-training-validation
    python download_data.py --output_dir ./data
"""

import os
import sys
import argparse
import shutil
import zipfile
import glob


def check_kaggle_credentials():
    """Vérifie que les identifiants Kaggle sont configurés."""
    kaggle_json = os.path.expanduser("~/.kaggle/kaggle.json")
    
    if os.path.exists(kaggle_json):
        print("✓ Fichier kaggle.json trouvé")
        return True
    
    # Vérifier les variables d'environnement
    if os.environ.get("KAGGLE_USERNAME") and os.environ.get("KAGGLE_KEY"):
        print("✓ Identifiants Kaggle trouvés (variables d'environnement)")
        return True
    
    print("=" * 60)
    print("  CONFIGURATION KAGGLE REQUISE")
    print("=" * 60)
    print()
    print("Option 1 — Fichier kaggle.json :")
    print("  1. Aller sur https://www.kaggle.com/settings")
    print("  2. Section 'API' → 'Create New Token'")
    print("  3. Placer le fichier téléchargé dans ~/.kaggle/kaggle.json")
    print()
    print("Option 2 — Variables d'environnement :")
    print("  export KAGGLE_USERNAME=votre_username")
    print("  export KAGGLE_KEY=votre_api_key")
    print()
    print("Option 3 — Entrer les identifiants maintenant :")
    
    try:
        username = input("  Kaggle Username : ").strip()
        key = input("  Kaggle API Key  : ").strip()
        
        if username and key:
            os.makedirs(os.path.expanduser("~/.kaggle"), exist_ok=True)
            import json
            with open(kaggle_json, "w") as f:
                json.dump({"username": username, "key": key}, f)
            os.chmod(kaggle_json, 0o600)
            print("✓ Identifiants sauvegardés dans ~/.kaggle/kaggle.json")
            return True
    except (EOFError, KeyboardInterrupt):
        pass
    
    print("\n✗ Configuration Kaggle incomplète. Abandon.")
    return False


def download_dataset(dataset_slug, output_dir):
    """
    Télécharge le dataset depuis Kaggle.
    
    Args:
        dataset_slug: Identifiant du dataset (ex: awsaf49/brats20-dataset-training-validation)
        output_dir:   Dossier de destination
    """
    try:
        from kaggle.api.kaggle_api_extended import KaggleApi
    except ImportError:
        print("✗ Package 'kaggle' non installé.")
        print("  Installer avec : pip install kaggle")
        sys.exit(1)
    
    print(f"\n📦 Téléchargement du dataset : {dataset_slug}")
    print(f"   Destination : {output_dir}")
    print("   (Cela peut prendre plusieurs minutes selon votre connexion...)\n")
    
    api = KaggleApi()
    api.authenticate()
    
    os.makedirs(output_dir, exist_ok=True)
    
    # Télécharger et décompresser
    api.dataset_download_files(
        dataset_slug,
        path=output_dir,
        unzip=True,
        quiet=False
    )
    
    print(f"\n✓ Dataset téléchargé et extrait dans : {output_dir}")


def organize_brats_data(raw_dir, organized_dir):
    """
    Organise les données BraTS dans la structure attendue par le projet.
    
    Structure attendue :
        data/
        ├── BraTS20_Training_001/
        │   ├── BraTS20_Training_001_t1.nii.gz
        │   ├── BraTS20_Training_001_t1ce.nii.gz
        │   ├── BraTS20_Training_001_t2.nii.gz
        │   ├── BraTS20_Training_001_flair.nii.gz
        │   └── BraTS20_Training_001_seg.nii.gz
        ├── BraTS20_Training_002/
        │   └── ...
    """
    print("\n📂 Organisation des données...")
    
    # Chercher les fichiers NIfTI dans le dossier brut
    nifti_files = []
    for ext in ["*.nii.gz", "*.nii"]:
        nifti_files.extend(glob.glob(os.path.join(raw_dir, "**", ext), recursive=True))
    
    if not nifti_files:
        print(f"⚠ Aucun fichier NIfTI trouvé dans {raw_dir}")
        # Lister ce qui existe
        for item in os.listdir(raw_dir):
            print(f"   → {item}")
        return raw_dir
    
    print(f"   {len(nifti_files)} fichiers NIfTI trouvés")
    
    # Vérifier si les données sont déjà dans des sous-dossiers patients
    patient_dirs = set()
    for f in nifti_files:
        parent = os.path.basename(os.path.dirname(f))
        if "BraTS" in parent or "brats" in parent.lower():
            patient_dirs.add(os.path.dirname(f))
    
    if patient_dirs:
        # Les données sont déjà organisées par patient
        # Trouver le dossier parent commun
        common_parent = os.path.commonpath(list(patient_dirs))
        print(f"✓ Données déjà organisées par patient dans : {common_parent}")
        
        # Copier/Déplacer vers le dossier organisé si nécessaire
        if common_parent != organized_dir:
            if not os.path.exists(organized_dir):
                # Créer un lien symbolique pour éviter de copier ~10 Go
                os.symlink(os.path.abspath(common_parent), organized_dir)
                print(f"✓ Lien symbolique créé : {organized_dir} → {common_parent}")
            else:
                print(f"✓ Dossier de données : {organized_dir}")
        
        return organized_dir if os.path.exists(organized_dir) else common_parent
    
    # Si les données ne sont pas organisées, les organiser
    os.makedirs(organized_dir, exist_ok=True)
    
    for f in nifti_files:
        basename = os.path.basename(f)
        # Extraire l'ID patient du nom de fichier
        # Ex: BraTS20_Training_001_t1.nii.gz → BraTS20_Training_001
        parts = basename.replace(".nii.gz", "").replace(".nii", "").rsplit("_", 1)
        if len(parts) == 2:
            patient_id = parts[0]
            patient_dir = os.path.join(organized_dir, patient_id)
            os.makedirs(patient_dir, exist_ok=True)
            dest = os.path.join(patient_dir, basename)
            if not os.path.exists(dest):
                shutil.copy2(f, dest)
    
    # Compter les patients
    patients = [d for d in os.listdir(organized_dir)
                if os.path.isdir(os.path.join(organized_dir, d))]
    print(f"✓ {len(patients)} patients organisés dans : {organized_dir}")
    
    return organized_dir


def verify_dataset(data_dir):
    """Vérifie l'intégrité du dataset."""
    print("\n🔍 Vérification du dataset...")
    
    patient_dirs = sorted(glob.glob(os.path.join(data_dir, "*")))
    patient_dirs = [d for d in patient_dirs if os.path.isdir(d)]
    
    if not patient_dirs:
        print(f"✗ Aucun dossier patient trouvé dans : {data_dir}")
        return False
    
    modalities = ["t1", "t1ce", "t2", "flair", "seg"]
    complete = 0
    incomplete = 0
    
    for patient_dir in patient_dirs:
        missing = []
        for mod in modalities:
            files = glob.glob(os.path.join(patient_dir, f"*_{mod}.nii*"))
            if not files:
                missing.append(mod)
        
        if missing:
            incomplete += 1
            if incomplete <= 3:  # Afficher les 3 premiers problèmes
                print(f"  ⚠ {os.path.basename(patient_dir)}: "
                      f"modalités manquantes: {', '.join(missing)}")
        else:
            complete += 1
    
    total = complete + incomplete
    print(f"\n   Patients total    : {total}")
    print(f"   Patients complets : {complete}")
    if incomplete > 0:
        print(f"   Patients partiels : {incomplete}")
    
    # Afficher la taille totale
    total_size = sum(
        os.path.getsize(os.path.join(dp, f))
        for dp, _, filenames in os.walk(data_dir)
        for f in filenames
    )
    print(f"   Taille totale     : {total_size / (1024**3):.2f} Go")
    
    if complete > 0:
        print(f"\n✓ Dataset prêt pour l'entraînement !")
        return True
    else:
        print(f"\n✗ Dataset incomplet.")
        return False


def main():
    parser = argparse.ArgumentParser(
        description="Téléchargement du dataset BraTS depuis Kaggle"
    )
    parser.add_argument(
        "--dataset", type=str,
        default="awsaf49/brats20-dataset-training-validation",
        help="Slug du dataset Kaggle (default: awsaf49/brats20-dataset-training-validation)"
    )
    parser.add_argument(
        "--output_dir", type=str, default="data",
        help="Dossier de sortie (default: data)"
    )
    parser.add_argument(
        "--skip_download", action="store_true",
        help="Passer le téléchargement (si déjà fait)"
    )
    parser.add_argument(
        "--verify_only", action="store_true",
        help="Vérifier seulement le dataset existant"
    )
    args = parser.parse_args()
    
    print("=" * 60)
    print("  TÉLÉCHARGEMENT DU DATASET BraTS 2020")
    print("  Source : Kaggle")
    print("=" * 60)
    
    output_dir = os.path.abspath(args.output_dir)
    
    if args.verify_only:
        # Trouver le dossier de données
        possible_dirs = [
            os.path.join(output_dir, "BraTS2020_TrainingData", "MICCAI_BraTS2020_TrainingData"),
            os.path.join(output_dir, "BraTS2020_TrainingData"),
            os.path.join(output_dir, "MICCAI_BraTS2020_TrainingData"),
            output_dir,
        ]
        for d in possible_dirs:
            if os.path.exists(d):
                verify_dataset(d)
                break
        return
    
    if not args.skip_download:
        # Vérifier les identifiants Kaggle
        if not check_kaggle_credentials():
            sys.exit(1)
        
        # Télécharger
        download_dataset(args.dataset, output_dir)
    
    # Trouver et organiser les données
    # Le dataset BraTS de Kaggle a souvent cette structure :
    # data/BraTS2020_TrainingData/MICCAI_BraTS2020_TrainingData/BraTS20_Training_xxx/
    possible_raw_dirs = [
        os.path.join(output_dir, "BraTS2020_TrainingData", "MICCAI_BraTS2020_TrainingData"),
        os.path.join(output_dir, "BraTS2020_TrainingData"),
        os.path.join(output_dir, "MICCAI_BraTS2020_TrainingData"),
        output_dir,
    ]
    
    raw_dir = None
    for d in possible_raw_dirs:
        if os.path.exists(d):
            # Vérifier qu'il contient des sous-dossiers patients
            subdirs = [x for x in os.listdir(d) if os.path.isdir(os.path.join(d, x))]
            if any("BraTS" in s or "brats" in s.lower() for s in subdirs):
                raw_dir = d
                break
    
    if raw_dir is None:
        print(f"\n⚠ Structure du dataset non reconnue dans {output_dir}")
        print("  Contenu du dossier :")
        for item in os.listdir(output_dir):
            print(f"    → {item}")
        print("\n  Essayez de spécifier le chemin manuellement.")
        return
    
    print(f"\n✓ Données trouvées dans : {raw_dir}")
    
    # Vérifier
    verify_dataset(raw_dir)
    
    # Sauvegarder le chemin pour config.py
    config_data_dir = raw_dir
    print(f"\n{'='*60}")
    print(f"  PRÊT POUR L'ENTRAÎNEMENT !")
    print(f"{'='*60}")
    print(f"\n  Pour entraîner le modèle :")
    print(f"  python train.py --data_dir \"{config_data_dir}\"")
    print(f"\n  Pour entraîner avec Attention U-Net :")
    print(f"  python train.py --data_dir \"{config_data_dir}\" --model attention_unet")
    print(f"\n  Pour voir l'aide :")
    print(f"  python train.py --help")


if __name__ == "__main__":
    main()
