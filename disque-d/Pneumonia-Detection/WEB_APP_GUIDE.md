# 🫁 Pneumonia Detection Dashboard

A web-based interface to visualize and interact with your pneumonia detection deep learning model.

## Features

✨ **Training Results Page**
- View model architecture and parameters
- Monitor training configuration
- Check model status

📊 **Model Evaluation Page**
- Display evaluation metrics (Accuracy, Precision, Recall)
- Visualize performance charts
- Load and display evaluation results

🔍 **Prediction Page**
- Upload chest X-ray images
- Get real-time predictions
- View confidence scores
- See all class probabilities

ℹ️ **About Page**
- Project documentation
- Quick start guide
- Model architecture overview

## Installation

1. Install dependencies:
```bash
pip install -r requirements.txt
```

2. Ensure you have a trained model at `models/model.h5`

## Running the Web Interface

### Windows
```bash
launch_web.bat
```

### Linux/Mac
```bash
bash launch_web.sh
```

### Manual Start
```bash
streamlit run web_app.py
```

The dashboard will automatically open at `http://localhost:8501`

## Workflow

1. **Train Your Model**
   ```bash
   python train.py
   ```

2. **Launch the Dashboard**
   ```bash
   streamlit run web_app.py
   ```

3. **Explore Results**
   - Check training metrics
   - Evaluate on test data
   - Make predictions on new images

## Dashboard Pages

### 📊 Training Results
- Model summary and architecture
- Parameter count
- Training configuration details

### 📈 Model Evaluation
- Accuracy and loss metrics
- Performance visualization
- Load pre-calculated evaluation results

### 🔍 Make Prediction
- Upload X-ray images (JPG, PNG, JPEG)
- Get classification results
- View confidence scores and probabilities

### ℹ️ About
- Project overview
- Quick start instructions
- Technology stack

## Requirements

- Python 3.8+
- TensorFlow 2.x
- Streamlit
- NumPy
- Matplotlib
- Pillow

## File Structure

```
Pneumonia-Detection/
├── web_app.py              # Main Streamlit application
├── launch_web.bat          # Windows launcher
├── launch_web.sh           # Linux/Mac launcher
├── requirements.txt        # Python dependencies
├── .streamlit/
│   └── config.toml        # Streamlit configuration
├── models/
│   └── model.h5           # Trained model
├── dataset/               # Training data
└── results/               # Evaluation results
```

## Tips

- Ensure your X-ray images are properly formatted (JPG, PNG, JPEG)
- Use 224x224 pixel images for best results
- Model works best with chest X-ray images
- Confidence > 70% is considered reliable

## Troubleshooting

**Port already in use?**
```bash
streamlit run web_app.py --server.port 8502
```

**Model not found?**
- Check that `models/model.h5` exists
- Train the model using `python train.py`

**Slow predictions?**
- First prediction loads the model into memory
- Subsequent predictions are faster
- GPU acceleration available if TensorFlow is configured with CUDA

## License

This project is provided as-is for educational purposes.
