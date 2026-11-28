from pathlib import Path

import numpy as np
import streamlit as st
import tensorflow as tf
from PIL import Image, ImageOps


MODEL_PATH = Path(__file__).resolve().parent.parent / "models" / "mnist_mlp.keras"


@st.cache_resource
def load_model():
    return tf.keras.models.load_model(MODEL_PATH)


def preprocess(img: Image.Image) -> np.ndarray:
    img = img.convert("L")
    if np.array(img).mean() > 127:
        img = ImageOps.invert(img)
    img = img.resize((28, 28))
    return np.array(img).astype("float32") / 255


st.title("Reconocedor de dígitos (MNIST)")
st.write("Sube una imagen con un solo dígito escrito a mano, grande y centrado.")

if not MODEL_PATH.exists():
    st.error("No hay modelo guardado. Ejecuta primero: python src/train.py")
    st.stop()

file = st.file_uploader("Imagen", type=["png", "jpg", "jpeg"])

if file is not None:
    arr = preprocess(Image.open(file))
    probs = load_model().predict(arr.reshape(1, 28, 28), verbose=0)[0]

    st.image(arr, caption="Lo que ve el modelo (28x28)", width=150, clamp=True)
    st.subheader(f"Predicción: {int(np.argmax(probs))}")
    st.write(f"Confianza: {probs.max() * 100:.1f} %")
    st.bar_chart({str(i): float(p) for i, p in enumerate(probs)})
