import os
import zipfile
import shutil
from pathlib import Path

DATASET = "paultimothymooney/chest-xray-pneumonia"

def download():
    print("Downloading dataset...")
    os.system(f"kaggle datasets download -d {DATASET}")

def unzip():
    print("Extracting dataset...")
    with zipfile.ZipFile("chest-xray-pneumonia.zip", 'r') as zip_ref:
        zip_ref.extractall("dataset")

def organize():
    print("Organizing dataset...")
    base = "dataset/chest_xray"
    for folder in ["train", "val", "test"]:
        src = os.path.join(base, folder)
        dst = os.path.join("dataset", folder)
        if os.path.exists(src):
            if os.path.exists(dst):
                print(f"  {folder} already exists, skipping...")
            else:
                shutil.move(src, dst)
                print(f"  Moved {folder}")

if __name__ == "__main__":
    download()
    unzip()
    organize()
    print("✅ Dataset ready.")