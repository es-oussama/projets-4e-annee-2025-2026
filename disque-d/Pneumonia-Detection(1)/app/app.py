from flask import Flask, render_template, request
from tensorflow.keras.models import load_model
from tensorflow.keras.preprocessing import image
import numpy as np
import json

app = Flask(__name__)

model = load_model("model(1).h5")

with open("history.json", "r") as f:
    history = json.load(f)

@app.route("/")
def home():
    return render_template("home.html")

@app.route("/dashboard")
def dashboard():

    acc = [x * 100 for x in history["accuracy"]]
    val_acc = [x * 100 for x in history["val_accuracy"]]
    loss = history["loss"]
    val_loss = history["val_loss"]

    return render_template(
        "dashboard.html",
        acc=acc,
        val_acc=val_acc,
        loss=loss,
        val_loss=val_loss
    )

@app.route("/predict", methods=["GET", "POST"])
def predict():

    result = None
    prob = None

    if request.method == "POST":

        img = request.files["image"]
        path = "temp.jpg"
        img.save(path)

        img = image.load_img(path, target_size=(224, 224))
        img = image.img_to_array(img) / 255.0
        img = np.expand_dims(img, axis=0)

        pred = model.predict(img)[0][0]
        prob = round(float(pred) * 100, 2)

        result = "PNEUMONIA" if pred > 0.5 else "NORMAL"

    return render_template("predict.html", result=result, prob=prob)

if __name__ == "__main__":
    app.run(debug=True)