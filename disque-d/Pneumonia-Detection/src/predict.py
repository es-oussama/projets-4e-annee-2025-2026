from tensorflow.keras.models import load_model
from tensorflow.keras.preprocessing import image
import numpy as np

def predict(img_path):
    """Predict if image contains pneumonia"""
    model = load_model('models/model.h5')
    img = image.load_img(img_path, target_size=(224,224))
    img = image.img_to_array(img)/255
    img = np.expand_dims(img, axis=0)
    pred = model.predict(img, verbose=0)
    result = "PNEUMONIA" if pred[0][0] > 0.5 else "NORMAL"
    confidence = pred[0][0] if pred[0][0] > 0.5 else 1 - pred[0][0]
    return result, float(confidence)

if __name__ == "__main__":
    import sys
    if len(sys.argv) > 1:
        result, conf = predict(sys.argv[1])
        print(f"Prediction: {result} (Confidence: {conf:.2%})")
    else:
        print("Usage: python predict.py <image_path>")