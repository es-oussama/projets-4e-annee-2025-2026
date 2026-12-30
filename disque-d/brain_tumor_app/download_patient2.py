"""
Télécharge les 4 fichiers NIfTI du patient BraTS20_Training_100
depuis Kaggle et les place dans test_data/patient2/.
Les fichiers existants dans test_data/ NE sont PAS touchés.
"""

import os
import shutil
import subprocess
import sys
import zipfile

PATIENT_ID  = "BraTS20_Training_100"
DATASET     = "awsaf49/brats20-dataset-training-validation"
BASE_PATH   = f"BraTS2020_TrainingData/MICCAI_BraTS2020_TrainingData/{PATIENT_ID}"
MODALITIES  = ["t1", "t1ce", "t2", "flair"]

DST_DIR = os.path.join(os.path.dirname(__file__), "test_data", "patient2")
TMP_DIR = os.path.join(os.path.dirname(__file__), "tmp_download")
os.makedirs(DST_DIR, exist_ok=True)
os.makedirs(TMP_DIR, exist_ok=True)

KAGGLE = os.path.join(os.path.dirname(sys.executable), "kaggle.exe")

print(f"=== Téléchargement {PATIENT_ID} ===\n")
print(f"  Destination : {DST_DIR}\n")

for mod in MODALITIES:
    src_filename = f"{PATIENT_ID}_{mod}.nii"
    remote_path  = f"{BASE_PATH}/{src_filename}"
    dst_file     = os.path.join(DST_DIR, f"{mod}.nii")

    if os.path.exists(dst_file):
        print(f"  [SKIP] {mod}.nii déjà présent")
        continue

    print(f"  Téléchargement {mod}.nii  (~17 MB)...", end="", flush=True)
    result = subprocess.run(
        [KAGGLE, "datasets", "download",
         "-d", DATASET,
         "-f", remote_path,
         "-p", TMP_DIR,
         "--quiet"],
        capture_output=True, text=True
    )

    if result.returncode != 0:
        print(f"\n  ERREUR : {result.stderr.strip()}")
        sys.exit(1)

    # Kaggle télécharge en .zip — on extrait le .nii
    zip_file = os.path.join(TMP_DIR, src_filename + ".zip")
    extracted = None

    if os.path.exists(zip_file):
        with zipfile.ZipFile(zip_file, "r") as z:
            for name in z.namelist():
                if name.endswith(".nii") or name.endswith(".nii.gz"):
                    z.extract(name, TMP_DIR)
                    extracted = os.path.join(TMP_DIR, name)
                    break
        os.remove(zip_file)
    else:
        # Cherche le .nii directement (téléchargé sans zip)
        for root, dirs, files in os.walk(TMP_DIR):
            for f in files:
                if f == src_filename:
                    extracted = os.path.join(root, f)
                    break

    if not extracted or not os.path.exists(extracted):
        print(f"\n  ERREUR : fichier introuvable après téléchargement")
        sys.exit(1)

    shutil.move(extracted, dst_file)
    size_mb = os.path.getsize(dst_file) / (1024 * 1024)
    print(f"  OK  ({size_mb:.1f} MB)")

# Nettoyage
shutil.rmtree(TMP_DIR, ignore_errors=True)

print(f"""
╔══════════════════════════════════════════════════════════╗
║  Patient 2 ({PATIENT_ID}) prêt !        ║
║                                                          ║
║  Fichiers dans : test_data/patient2/                     ║
║    t1.nii      t1ce.nii      t2.nii      flair.nii       ║
║                                                          ║
║  test_data/ original intact (patient 1 inchangé)         ║
╚══════════════════════════════════════════════════════════╝

  → Lance l'app et uploade les 4 fichiers depuis :
    d:\\brain_tumor_app\\test_data\\patient2\\
""")
