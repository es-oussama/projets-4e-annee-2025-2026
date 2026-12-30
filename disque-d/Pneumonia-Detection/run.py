import subprocess
import sys
from pathlib import Path

def run_command(cmd, description):
    """Run a command and handle errors"""
    print(f"\n{'='*60}")
    print(f"{description}")
    print(f"{'='*60}")
    try:
        result = subprocess.run(cmd, shell=True, check=True)
        print(f"✅ {description} completed successfully")
        return result.returncode == 0
    except subprocess.CalledProcessError as e:
        print(f"❌ Error during {description}: {e}")
        return False

# Ensure models and results directories exist
Path('models').mkdir(parents=True, exist_ok=True)
Path('results').mkdir(parents=True, exist_ok=True)

print("\n🫁 Pneumonia Detection Pipeline Starting...\n")

# Step 1: Download dataset
if not Path('dataset/train').exists():
    if not run_command("python src/download_dataset.py", "1. Download dataset"):
        print("Dataset download failed. Continuing...")
else:
    print("✅ Dataset already exists, skipping download...")

# Step 2: Train model
print("\n✅ Model training...")
if not run_command("python src/train.py", "2. Train model"):
    print("❌ Training failed!")
    sys.exit(1)

# Step 3: Evaluate model
print("\n✅ Model evaluation...")
if Path('dataset/test').exists():
    if not run_command("python src/evaluate.py", "3. Evaluate model"):
        print("❌ Evaluation failed!")
        sys.exit(1)
else:
    print("⚠️ Test dataset not found, skipping evaluation...")

print("\n" + "="*60)
print("🎉 Pipeline completed!")
print("="*60)
print("\nNext steps:")
print("1. Review model: python -c \"from tensorflow.keras.models import load_model; m = load_model('models/model.h5'); m.summary()\"")
print("2. Launch dashboard: streamlit run web_app.py")
print("3. Make predictions: python src/predict.py <image_path>")
