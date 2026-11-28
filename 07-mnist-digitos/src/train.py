from pathlib import Path

import tensorflow as tf
from keras.models import Sequential
from keras.layers import Input, Flatten, Dense

MODEL_PATH = Path(__file__).resolve().parent.parent / "models" / "mnist_mlp.keras"


def load_data():
    (x_train, y_train), (x_test, y_test) = tf.keras.datasets.mnist.load_data()
    x_train = x_train.astype("float32") / 255
    x_test = x_test.astype("float32") / 255
    return (x_train, y_train), (x_test, y_test)


def build_model():
    model = Sequential([
        Input(shape=(28, 28)),
        Flatten(),
        Dense(256, activation="sigmoid"),
        Dense(128, activation="sigmoid"),
        Dense(10, activation="softmax"),
    ])
    model.compile(
        optimizer="adam",
        loss="sparse_categorical_crossentropy",
        metrics=["accuracy"],
    )
    return model


def main():
    (x_train, y_train), (x_test, y_test) = load_data()
    model = build_model()
    model.fit(x_train, y_train, epochs=10, batch_size=2000, validation_split=0.2)

    test_loss, test_acc = model.evaluate(x_test, y_test, verbose=0)
    print(f"Test loss: {test_loss:.4f} | Test accuracy: {test_acc:.4f}")

    MODEL_PATH.parent.mkdir(exist_ok=True)
    model.save(MODEL_PATH)
    print(f"Modelo guardado en: {MODEL_PATH}")


if __name__ == "__main__":
    main()
