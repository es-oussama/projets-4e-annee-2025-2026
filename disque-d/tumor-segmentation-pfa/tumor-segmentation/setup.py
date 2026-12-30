"""Setup script pour le projet de segmentation de tumeurs cérébrales."""

from setuptools import setup, find_packages

setup(
    name="tumor-segmentation",
    version="1.0.0",
    description="Segmentation de tumeurs cérébrales par deep learning (U-Net / Attention U-Net)",
    author="[Noms des étudiants]",
    author_email="[email]",
    url="https://github.com/[username]/tumor-segmentation",
    packages=find_packages(),
    python_requires=">=3.10",
    install_requires=[
        "torch>=2.0.0",
        "torchvision>=0.15.0",
        "numpy>=1.24.0",
        "matplotlib>=3.7.0",
        "opencv-python>=4.8.0",
        "albumentations>=1.3.0",
        "nibabel>=5.1.0",
        "scikit-learn>=1.3.0",
        "scikit-image>=0.21.0",
        "tqdm>=4.65.0",
        "flask>=3.0.0",
        "Pillow>=10.0.0",
        "pandas>=2.0.0",
    ],
    extras_require={
        "dev": ["pytest", "black", "flake8"],
        "colab": ["kaggle"],
    },
    classifiers=[
        "Development Status :: 4 - Beta",
        "Intended Audience :: Science/Research",
        "Topic :: Scientific/Engineering :: Medical Science Apps.",
        "Programming Language :: Python :: 3.10",
    ],
)
