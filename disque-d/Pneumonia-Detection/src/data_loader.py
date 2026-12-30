from tensorflow.keras.preprocessing.image import ImageDataGenerator

def load_data():
    """Load training and validation data"""
    
    train_gen = ImageDataGenerator(
        rescale=1./255,
        rotation_range=15,
        zoom_range=0.15,
        horizontal_flip=True
    )

    val_gen = ImageDataGenerator(rescale=1./255)

    # Load from train folder
    train = train_gen.flow_from_directory(
        'dataset/train',
        target_size=(224, 224),
        batch_size=32,
        class_mode='binary',
        shuffle=True
    )

    # Load from val folder
    val = val_gen.flow_from_directory(
        'dataset/val',
        target_size=(224, 224),
        batch_size=32,
        class_mode='binary',
        shuffle=False
    )

    return train, val