# 🫁 Pneumonia Detection Project - Complete Setup & Troubleshooting Guide

## Project Overview

This project uses a lightweight CNN (Convolutional Neural Network) to detect pneumonia from chest X-ray images. It includes:
- Data loading and preprocessing
- Model training with early stopping
- Model evaluation with metrics
- Web-based dashboard for visualization and predictions
- Command-line prediction interface

## Quick Start

### 1. Install Dependencies
```bash
pip install -r requirements.txt
```

### 2. Download & Process Dataset
```bash
python run.py
```
This will:
- Download dataset from Kaggle
- Extract and organize into train/val/test folders
- Train the model
- Evaluate on test data

### 3. Launch Dashboard
```bash
streamlit run web_app.py
```
Open browser at `http://localhost:8501`

## Complete Workflow

### Option A: Step-by-Step
```bash
# 1. Download dataset (only if not already downloaded)
python src/download_dataset.py

# 2. Train model
python src/train.py

# 3. Evaluate model
python src/evaluate.py

# 4. Launch dashboard
streamlit run web_app.py

# 5. Make predictions on individual images
python src/predict.py path/to/image.jpg
```

### Option B: Automated (Recommended)
```bash
python run.py
streamlit run web_app.py
```

## Troubleshooting

### Issue: "Out of Memory" Error

**Solution:** The current configuration uses batch size 16 which should work on most systems. If you still get OOM errors:

```bash
# Edit src/data_loader.py and change batch_size to 8:
# train = train_gen.flow_from_directory(..., batch_size=8)
# val = val_gen.flow_from_directory(..., batch_size=8)
```

### Issue: "No module named 'kaggle'"

**Solution:** Install kaggle and configure credentials:
```bash
pip install kaggle
# Download kaggle.json from https://www.kaggle.com/account
# Place at ~/.kaggle/kaggle.json (Linux/Mac) or C:\Users\<user>\.kaggle\kaggle.json (Windows)
# Run: python src/download_dataset.py
```

### Issue: "Dataset already exists" - can't re-run training

**Solution:** Delete the old model and results:
```bash
# Windows
del models\model.h5
del results\evaluation_results.json

# Linux/Mac
rm models/model.h5 results/evaluation_results.json
```
Then re-train:
```bash
python src/train.py
```

### Issue: Dashboard shows "No evaluation results found"

**Solution:** Run evaluation first:
```bash
python src/evaluate.py
# Then refresh dashboard in browser
```

### Issue: "Image shape mismatch" during prediction

**Solution:** Ensure images are 224x224 pixels or larger. The code will resize them automatically.

### Issue: Accuracy/Precision/Recall showing as "-" in dashboard

**Solution:** This happens if evaluation hasn't been run yet:
```bash
python src/evaluate.py
# Refresh dashboard
```

## Project Structure

```
Pneumonia-Detection/
├── src/
│   ├── __init__.py              # Package marker
│   ├── download_dataset.py      # Download from Kaggle
│   ├── data_loader.py           # Data loading & preprocessing
│   ├── model.py                 # CNN architecture
│   ├── train.py                 # Training script
│   ├── evaluate.py              # Evaluation & metrics
│   ├── predict.py               # Single image prediction
│   └── history_utils.py         # Training history helpers
├── dataset/                     # Downloaded data (auto-created)
│   ├── train/                   # Training images
│   ├── val/                     # Validation images
│   └── test/                    # Test images
├── models/                      # Saved models (auto-created)
│   └── model.h5                 # Trained model
├── results/                     # Evaluation results (auto-created)
│   ├── evaluation_results.json  # Metrics
│   └── training_history.json    # Training metrics (optional)
├── web_app.py                   # Streamlit dashboard
├── run.py                       # Main pipeline runner
├── requirements.txt             # Python dependencies
├── .streamlit/config.toml       # Streamlit config
├── launch_web.bat               # Windows launcher
├── launch_web.sh                # Linux/Mac launcher
└── WEB_APP_GUIDE.md             # Dashboard documentation
```

## Model Architecture

The CNN consists of:
- 3 convolutional blocks (32, 64, 128 filters)
- Max pooling after each block
- Dropout for regularization
- Flatten layer
- Dense layers (128 neurons)
- Binary classification output (Normal/Pneumonia)

Total parameters: ~200K (lightweight, runs on CPU)

## Dataset Information

- **Source:** Kaggle - Chest X-Ray Images
- **Classes:** 2 (Normal, Pneumonia)
- **Image Size:** 224x224 pixels
- **Format:** JPEG images
- **License:** Academic use

## Performance Metrics

Expected results on test set:
- Accuracy: 85-90%
- Precision: 85-95%
- Recall: 90-95%

(Actual results depend on data and hardware)

## Dashboard Features

### 📊 Training Results Page
- Model architecture visualization
- Parameter count
- Training configuration
- Model status

### 📈 Model Evaluation Page
- Accuracy, Precision, Recall metrics
- Performance charts
- Confusion matrix
- Classification report

### 🔍 Make Prediction Page
- Upload X-ray images
- Real-time predictions
- Confidence scores
- Class probabilities visualization

### ℹ️ About Page
- Project documentation
- Quick start guide
- Technology stack

## Making Predictions

### Via Dashboard
1. Launch: `streamlit run web_app.py`
2. Go to "Make Prediction"
3. Upload image
4. View results

### Via Command Line
```bash
python src/predict.py path/to/chest_xray.jpg
# Output: Prediction: PNEUMONIA (Confidence: 95.23%)
```

### Via Python Script
```python
from src.predict import predict
result, confidence = predict('image.jpg')
print(f"{result} ({confidence:.2%})")
```

## Important Notes

1. **Training Time:** ~5-10 minutes on CPU, 1-2 minutes on GPU
2. **Model Size:** ~2.5 MB
3. **RAM Required:** Minimum 4GB, recommended 8GB+
4. **Batch Size:** Reduced to 16 to minimize OOM errors
5. **Early Stopping:** Model stops if validation loss doesn't improve for 3 epochs

## System Requirements

- Python 3.8+
- TensorFlow 2.x
- 4GB+ RAM
- ~10GB disk space for dataset

## Common Commands

```bash
# Install all dependencies
pip install -r requirements.txt

# Full pipeline (download, train, evaluate)
python run.py

# Just train
python src/train.py

# Just evaluate
python src/evaluate.py

# Launch dashboard
streamlit run web_app.py

# Predict single image
python src/predict.py <image_path>

# View model architecture
python -c "from tensorflow.keras.models import load_model; m = load_model('models/model.h5'); m.summary()"

# Delete model to retrain
rm models/model.h5  # Linux/Mac
del models\model.h5  # Windows
```

## Support

If you encounter issues:
1. Check the troubleshooting section above
2. Verify all dependencies are installed: `pip list | grep -E "tensorflow|streamlit|keras"`
3. Ensure you have enough disk space: `python -c "import shutil; print(shutil.disk_usage('.'))"` 
4. Check Python version: `python --version` (should be 3.8+)

## License

This project is for educational purposes.

---

**Last Updated:** April 2026
**Status:** ✅ Fully Functional
