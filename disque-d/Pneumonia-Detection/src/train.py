import sys
import os
from pathlib import Path

# Add parent directory to path for imports
sys.path.insert(0, str(Path(__file__).parent))

from data_loader import load_data
from model import build_model
from tensorflow.keras.callbacks import EarlyStopping
from sklearn.utils import class_weight
import numpy as np

print("Loading training and validation data...")
train, val = load_data()

print("Building model...")
model = build_model()

classes = train.classes
weights = class_weight.compute_class_weight(
    class_weight='balanced',
    classes=np.unique(classes),
    y=classes
)

class_weights = dict(enumerate(weights))

early_stop = EarlyStopping(patience=3, restore_best_weights=True)

model.fit(
    train,
    validation_data=val,
    epochs=20,
    class_weight=class_weights,
    callbacks=[early_stop],
    verbose=1
)

# Create models directory if it doesn't exist
models_dir = Path('models')
models_dir.mkdir(parents=True, exist_ok=True)

model.save('models/model.h5')
print("✅ Model saved to models/model.h5")