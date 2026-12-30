import json
import os
from pathlib import Path


def save_training_history(history, save_path="results/training_history.json"):
    """Save training history to JSON file."""
    Path(save_path).parent.mkdir(parents=True, exist_ok=True)
    
    history_dict = {
        key: [float(val) for val in values]
        for key, values in history.history.items()
    }
    
    with open(save_path, 'w') as f:
        json.dump(history_dict, f, indent=4)
    
    print(f"Training history saved to {save_path}")
    return save_path


def save_evaluation_results(metrics, save_path="results/evaluation_results.json"):
    """Save evaluation metrics to JSON file."""
    Path(save_path).parent.mkdir(parents=True, exist_ok=True)
    
    metrics_dict = {
        key: float(value) for key, value in metrics.items()
    }
    
    with open(save_path, 'w') as f:
        json.dump(metrics_dict, f, indent=4)
    
    print(f"Evaluation results saved to {save_path}")
    return save_path


def load_training_history(load_path="results/training_history.json"):
    """Load training history from JSON file."""
    if not os.path.exists(load_path):
        print(f"No training history found at {load_path}")
        return None
    
    with open(load_path, 'r') as f:
        history = json.load(f)
    
    return history


def load_evaluation_results(load_path="results/evaluation_results.json"):
    """Load evaluation results from JSON file."""
    if not os.path.exists(load_path):
        print(f"No evaluation results found at {load_path}")
        return None
    
    with open(load_path, 'r') as f:
        results = json.load(f)
    
    return results
