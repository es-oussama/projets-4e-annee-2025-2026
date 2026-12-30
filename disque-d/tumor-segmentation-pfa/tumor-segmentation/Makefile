# ============================================================
# Makefile — Segmentation de Tumeurs Cérébrales
# ============================================================

.PHONY: help install test train train-synthetic evaluate serve download clean

help: ## Afficher cette aide
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | \
		awk 'BEGIN {FS = ":.*?## "}; {printf "\033[36m%-20s\033[0m %s\n", $$1, $$2}'

# ============================================================
# INSTALLATION
# ============================================================

install: ## Installer les dépendances
	pip install -r requirements.txt
	@echo "✓ Dépendances installées"

install-dev: ## Installer les dépendances de développement
	pip install -r requirements.txt
	pip install pytest black flake8
	@echo "✓ Dépendances dev installées"

# ============================================================
# DONNÉES
# ============================================================

download: ## Télécharger le dataset BraTS depuis Kaggle
	python download_data.py --output_dir data/raw
	@echo "✓ Dataset téléchargé dans data/raw/"

# ============================================================
# ENTRAÎNEMENT
# ============================================================

train: ## Entraîner le modèle (nécessite les données BraTS)
	python train.py --data_dir data/raw --model attention_unet --epochs 100

train-synthetic: ## Entraîner avec des données synthétiques (test rapide)
	python train.py --synthetic --epochs 10 --batch_size 2

train-unet: ## Entraîner le U-Net standard
	python train.py --data_dir data/raw --model unet --epochs 100

train-attention: ## Entraîner l'Attention U-Net
	python train.py --data_dir data/raw --model attention_unet --epochs 100

# ============================================================
# ÉVALUATION & PRÉDICTION
# ============================================================

evaluate: ## Évaluer le modèle sur le set de validation
	python evaluate.py

predict: ## Prédire sur une image (usage: make predict INPUT=image.png)
	python predict.py --model_path checkpoints/best_model.pth --input $(INPUT)

# ============================================================
# INTERFACE WEB
# ============================================================

serve: ## Lancer l'application web Flask
	python app.py

serve-demo: ## Lancer en mode démo (sans modèle)
	@rm -f checkpoints/best_model.pth 2>/dev/null; python app.py

# ============================================================
# TESTS & QUALITÉ
# ============================================================

test: ## Lancer les tests unitaires
	python -m pytest tests/ -v --tb=short

test-fast: ## Lancer les tests rapides (sans GPU)
	python -m pytest tests/ -v --tb=short -x

lint: ## Vérifier le style du code
	flake8 --max-line-length 100 --ignore=E501,W503 models/ utils/ *.py

format: ## Formater le code avec Black
	black --line-length 100 models/ utils/ *.py

# ============================================================
# NETTOYAGE
# ============================================================

clean: ## Nettoyer les fichiers temporaires
	find . -type d -name __pycache__ -exec rm -rf {} + 2>/dev/null || true
	find . -type f -name "*.pyc" -delete 2>/dev/null || true
	rm -rf .pytest_cache/
	rm -rf results/*.png
	@echo "✓ Nettoyé"

clean-all: clean ## Nettoyer tout (incluant checkpoints et données)
	rm -rf checkpoints/*.pth
	rm -rf data/raw/*
	rm -rf data/processed/*
	rm -rf logs/*
	@echo "✓ Tout nettoyé"
