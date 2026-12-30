import sys
from pathlib import Path

# Add parent directory to path for imports
sys.path.insert(0, str(Path(__file__).parent))

from tensorflow.keras.models import load_model
from tensorflow.keras.preprocessing.image import ImageDataGenerator
from sklearn.metrics import classification_report, confusion_matrix, accuracy_score, precision_score, recall_score
import json

print("Loading test data...")
gen = ImageDataGenerator(rescale=1./255)

test = gen.flow_from_directory(
    'dataset/test',
    target_size=(224,224),
    batch_size=16,
    class_mode='binary',
    shuffle=False
)

print("Loading trained model...")
model = load_model('models/model.h5')

print("Running predictions...")
pred = model.predict(test, verbose=1)
y_pred = (pred > 0.5).astype(int).flatten()

# Calculate metrics
accuracy = accuracy_score(test.classes, y_pred)
precision = precision_score(test.classes, y_pred)
recall = recall_score(test.classes, y_pred)
loss = 0.0  # Can be calculated if needed

# Print results
print(confusion_matrix(test.classes, y_pred))
print(classification_report(test.classes, y_pred))

# Save results to JSON
results = {
    "accuracy": float(accuracy),
    "precision": float(precision),
    "recall": float(recall),
    "loss": float(loss),
    "confusion_matrix": confusion_matrix(test.classes, y_pred).tolist(),
    "classification_report": classification_report(test.classes, y_pred)
}

# Create results directory if it doesn't exist
Path('results').mkdir(parents=True, exist_ok=True)

# Save to JSON file
with open('results/evaluation_results.json', 'w') as f:
    json.dump(results, f, indent=4)

print("\n✅ Evaluation results saved to results/evaluation_results.json")