import streamlit as st
import tensorflow as tf
import numpy as np
from PIL import Image
import os
import json
from pathlib import Path
import matplotlib.pyplot as plt

st.set_page_config(page_title="Pneumonia Detection Dashboard", layout="wide")

st.title("🫁 Pneumonia Detection Model Dashboard")

# Sidebar navigation
page = st.sidebar.radio("Select Page", ["Training Results", "Model Evaluation", "Make Prediction", "About"])

# Check if model exists
MODEL_PATH = "models/model.h5"
model_exists = os.path.exists(MODEL_PATH)

if page == "Training Results":
    st.header("📊 Training Results")
    
    col1, col2 = st.columns(2)
    
    with col1:
        st.subheader("Training Status")
        if model_exists:
            st.success("✅ Model trained and saved")
            st.info(f"Model location: {MODEL_PATH}")
            
            # Display model info
            try:
                model = tf.keras.models.load_model(MODEL_PATH)
                st.write(f"**Model Name:** {model.name}")
                st.write(f"**Parameters:** {model.count_params():,}")
                
                # Model summary
                with st.expander("View Model Architecture"):
                    stringlist = []
                    model.summary(print_fn=lambda x: stringlist.append(x))
                    model_summary = "\n".join(stringlist)
                    st.code(model_summary, language="text")
            except Exception as e:
                st.error(f"Error loading model: {e}")
        else:
            st.warning("⚠️ No trained model found. Please train the model first.")
    
    with col2:
        st.subheader("Training Configuration")
        config_data = {
            "Epochs": "15 (or until early stop)",
            "Batch Size": "16",
            "Optimizer": "Adam",
            "Loss Function": "Binary Crossentropy",
            "Patience (Early Stop)": "3",
            "Model Type": "Lightweight CNN"
        }
        for key, value in config_data.items():
            st.write(f"**{key}:** {value}")

elif page == "Model Evaluation":
    st.header("📈 Model Evaluation")
    
    if model_exists:
        try:
            model = tf.keras.models.load_model(MODEL_PATH)
            
            # Check if results file exists
            results_file = "results/evaluation_results.json"
            
            if os.path.exists(results_file):
                with open(results_file, 'r') as f:
                    results = json.load(f)
                
                st.success("✅ Evaluation Results Found!")
                
                # Metrics display with actual values
                col1, col2, col3 = st.columns(3)
                with col1:
                    acc = results.get("accuracy", 0)
                    st.metric("Accuracy", f"{acc:.4f}", delta=f"{acc*100:.2f}%")
                with col2:
                    prec = results.get("precision", 0)
                    st.metric("Precision", f"{prec:.4f}", delta=f"{prec*100:.2f}%")
                with col3:
                    rec = results.get("recall", 0)
                    st.metric("Recall", f"{rec:.4f}", delta=f"{rec*100:.2f}%")
                
                # Show loss
                st.divider()
                loss = results.get("loss", 0)
                st.metric("Loss", f"{loss:.4f}", delta=f"Lower is better")
                
                # Full results
                with st.expander("📊 View Full Results"):
                    st.json(results)
                
                # Visualize metrics
                if "accuracy" in results and "loss" in results:
                    st.divider()
                    st.subheader("Performance Visualization")
                    fig, axes = plt.subplots(1, 2, figsize=(12, 4))
                    
                    axes[0].bar(["Accuracy"], [results["accuracy"]], color="green", alpha=0.7)
                    axes[0].set_ylabel("Score")
                    axes[0].set_title("Accuracy")
                    axes[0].set_ylim([0, 1])
                    axes[0].axhline(y=0.5, color='r', linestyle='--', alpha=0.3)
                    
                    axes[1].bar(["Loss"], [results["loss"]], color="red", alpha=0.7)
                    axes[1].set_ylabel("Loss Value")
                    axes[1].set_title("Loss (Lower is Better)")
                    axes[1].axhline(y=0, color='g', linestyle='--', alpha=0.3)
                    
                    st.pyplot(fig)
            else:
                st.warning("⚠️ No evaluation results found yet")
                st.info("""
                To evaluate the model on test data, run:
                ```bash
                python run.py evaluate models/model.h5 dataset/test
                ```
                Then refresh this page to see the results.
                """)
                
                # Show placeholder metrics
                col1, col2, col3 = st.columns(3)
                with col1:
                    st.metric("Accuracy", "-", delta="Pending")
                with col2:
                    st.metric("Precision", "-", delta="Pending")
                with col3:
                    st.metric("Recall", "-", delta="Pending")
        except Exception as e:
            st.error(f"Error: {e}")
    else:
        st.warning("⚠️ No trained model found.")

elif page == "Make Prediction":
    st.header("🔍 Make Prediction")
    
    if model_exists:
        try:
            model = tf.keras.models.load_model(MODEL_PATH)
            
            col1, col2 = st.columns(2)
            
            with col1:
                st.subheader("Upload Image")
                uploaded_file = st.file_uploader("Choose an X-ray image", type=["jpg", "jpeg", "png"])
                
                if uploaded_file is not None:
                    image = Image.open(uploaded_file)
                    st.image(image, caption="Uploaded Image", use_column_width=True)
                    
                    # Preprocess image
                    img_array = np.array(image.resize((224, 224)))
                    
                    # Convert grayscale to RGB if needed
                    if len(img_array.shape) == 2:
                        img_array = np.stack([img_array] * 3, axis=-1)
                    
                    # Normalize
                    img_array = img_array / 255.0
                    img_array = np.expand_dims(img_array, axis=0)
                    
                    with col2:
                        st.subheader("Prediction Result")
                        
                        prediction = model.predict(img_array, verbose=0)
                        predicted_class = np.argmax(prediction[0])
                        confidence = np.max(prediction[0]) * 100
                        
                        # Assuming binary classification: [Normal, Pneumonia]
                        classes = ["Normal", "Pneumonia"]
                        predicted_label = classes[predicted_class] if predicted_class < len(classes) else f"Class {predicted_class}"
                        
                        if confidence > 70:
                            st.success(f"✅ **{predicted_label}**")
                        else:
                            st.info(f"⚠️ **{predicted_label}** (Low confidence)")
                        
                        st.metric("Confidence", f"{confidence:.2f}%")
                        
                        # Show all predictions
                        st.subheader("All Class Probabilities")
                        for i, prob in enumerate(prediction[0]):
                            class_name = classes[i] if i < len(classes) else f"Class {i}"
                            st.write(f"{class_name}: {prob*100:.2f}%")
                            st.progress(float(prob))
            
        except Exception as e:
            st.error(f"Error: {e}")
    else:
        st.warning("⚠️ No trained model found. Please train the model first.")

elif page == "About":
    st.header("ℹ️ About This Project")
    
    st.markdown("""
    ## Pneumonia Detection Using Deep Learning
    
    This project uses a Convolutional Neural Network (CNN) to detect pneumonia from chest X-ray images.
    
    ### Project Structure
    - **dataset/**: Training, validation, and test datasets
    - **models/**: Saved trained models
    - **results/**: Evaluation metrics and results
    - **src/**: Source code for data loading, model building, training, and evaluation
    
    ### Quick Start
    
    1. **Install dependencies:**
       ```bash
       pip install -r requirements.txt
       ```
    
    2. **Train the model:**
       ```bash
       python train.py
       ```
    
    3. **Evaluate the model:**
       ```bash
       python run.py evaluate models/model.h5 dataset/test
       ```
    
    4. **Launch this dashboard:**
       ```bash
       streamlit run web_app.py
       ```
    
    ### Model Architecture
    - Input: 224x224 RGB images
    - Convolutional layers with ReLU activation
    - Max pooling for dimensionality reduction
    - Dropout for regularization
    - Output: 2 classes (Normal / Pneumonia)
    
    ### Key Features
    - ✅ Real-time image prediction
    - 📊 Training metrics visualization
    - 📈 Model evaluation dashboard
    - 🎯 Confidence scoring
    
    ### Technologies Used
    - TensorFlow/Keras
    - Streamlit
    - NumPy, Pandas, Matplotlib
    - Scikit-learn
    """)
    
    st.divider()
    st.write("*Dashboard created for Pneumonia Detection Project*")
