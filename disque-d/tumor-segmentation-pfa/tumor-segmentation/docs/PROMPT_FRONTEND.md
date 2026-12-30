# 🧠 PROMPT CLAUDE CODE — Frontend Interface de Segmentation de Tumeurs Cérébrales

Copiez ce prompt dans Claude Code pour générer le frontend de votre projet PFA.

---

## PROMPT À COPIER :

```
Tu dois créer une interface web professionnelle et visuellement impressionnante pour une application de segmentation de tumeurs cérébrales par deep learning. C'est un projet universitaire PFA (Projet de Fin d'Année) qui sera présenté lors d'une soutenance.

## Contexte technique

L'application Flask Python est déjà fonctionnelle avec :
- Backend : Flask (app.py) avec un endpoint POST /predict qui accepte un fichier image (FormData avec clé "file") et retourne un JSON :
  ```json
  {
    "mask": "<base64 PNG du masque de segmentation coloré>",
    "overlay": "<base64 PNG de la superposition IRM + masque>",
    "stats": {
      "Fond": 85.2,
      "Nécrose": 2.1,
      "Œdème": 8.5,
      "Tumeur rehaussée": 4.2
    },
    "tumor_detected": 1
  }
  ```
- Modèles : U-Net et Attention U-Net entraînés sur BraTS 2020
- Les images d'entrée sont des coupes IRM (PNG, JPEG, ou NIfTI)

## Ce que tu dois créer

Remplace le fichier `templates/index.html` par une interface web complète (HTML + CSS + JS dans un seul fichier) qui est à la fois fonctionnelle ET visuellement spectaculaire pour une soutenance académique.

## Fonctionnalités requises

### 1. Page d'accueil / Hero Section
- Titre du projet : "Segmentation de Tumeurs Cérébrales par Intelligence Artificielle"
- Sous-titre : "U-Net & Attention U-Net — BraTS 2020"
- Mention "Projet de Fin d'Année — Génie Informatique 2025-2026"
- Animation d'entrée élégante (fade-in, stagger, etc.)

### 2. Zone d'upload
- Drag-and-drop avec feedback visuel (animation au survol/drop)
- Clic pour ouvrir le sélecteur de fichiers
- Aperçu de l'image uploadée
- Formats acceptés : PNG, JPEG, NIfTI (.nii, .nii.gz)
- Bouton "Lancer la Segmentation" qui envoie à POST /predict

### 3. Section résultats (après segmentation)
- Affichage côte à côte : Image originale | Masque de segmentation | Overlay (superposition)
- Transition fluide (slide-in, fade) quand les résultats apparaissent
- Possibilité de comparer (slider before/after ou toggle)

### 4. Statistiques
- Barres de progression animées avec les pourcentages de chaque classe tumorale
- Couleurs : Nécrose (NCR) = rouge #FF4444, Œdème (ED) = vert #00CC66, Tumeur rehaussée (ET) = jaune #FFD700
- Indicateur "Tumeur détectée" / "Aucune tumeur détectée"

### 5. Section "À propos" / Comment ça marche
- Pipeline visuel en 3-4 étapes : Upload → Prétraitement → Segmentation IA → Résultat
- Petites cartes ou icônes pour chaque étape
- Brève description des modèles U-Net et Attention U-Net

### 6. Footer
- Crédits : "PFA 2025-2026 — [Noms des étudiants] — Encadré par [Nom]"
- Liens : GitHub, BraTS 2020, Architecture U-Net

## Direction esthétique

### Thème : "Medical-tech futuriste" — Dark mode
- Background : Noir profond avec des nuances de bleu nuit (#0B0F1A, #111827)
- Accents : Bleu cyan lumineux (#00D4FF, #2563EB) avec des touches de bleu clair (#60A5FA)
- Texte : Blanc cassé (#E2E8F0) sur fond sombre
- Cartes/sections : Fond légèrement plus clair (#1E293B) avec bordures subtiles et glow effects

### Typographie
- Utiliser Google Fonts (via CDN) : 
  - Titres : "Plus Jakarta Sans" ou "Outfit" (bold, moderne)
  - Corps : "DM Sans" (clean, lisible)
  - Code/technique : "JetBrains Mono" pour les détails techniques

### Effets visuels
- Gradient mesh ou motif neural subtil en fond (CSS uniquement)
- Glow/halo bleu sur les éléments interactifs au hover
- Transitions douces sur tous les éléments (300-500ms ease)
- Loading : animation de scan médical (ligne qui balaie l'image) ou spinner personnalisé de style médical
- Barres de stats qui se remplissent avec animation au scroll
- Cards avec léger effet glassmorphism (backdrop-filter: blur)

### Layout
- Design one-page scrollable
- Navigation sticky en haut (optionnel, minimaliste)
- Sections bien espacées avec max-width 1200px
- Responsive : doit bien s'afficher sur l'écran de projection de la soutenance (16:9) ET sur mobile

## Contraintes techniques

- Un seul fichier HTML (CSS et JS inline — pas de build step)
- Google Fonts via CDN : <link href="https://fonts.googleapis.com/css2?family=..." rel="stylesheet">
- Pas de frameworks CSS (pas de Tailwind, Bootstrap) — CSS pur pour montrer la maîtrise
- Vanilla JavaScript uniquement (pas de React/Vue) — c'est un template Flask Jinja2
- Les appels API utilisent fetch() vers /predict (FormData pour l'upload du fichier)
- Le fichier sera dans templates/index.html (servi par Flask via render_template)
- Tout le code doit être production-ready et bien commenté

## Logique JavaScript à implémenter

```javascript
// 1. Drag-and-drop + file input
// 2. Preview de l'image uploadée
// 3. Envoi POST /predict avec FormData
// 4. Réception du JSON et affichage :
//    - data.mask → image base64 du masque
//    - data.overlay → image base64 de la superposition
//    - data.stats → objet {nom_classe: pourcentage}
//    - data.tumor_detected → 0 ou 1
// 5. Animations des barres de statistiques
// 6. Gestion des erreurs (fichier invalide, erreur serveur)
```

## Structure HTML suggérée

```
<header>   → Titre, sous-titre, animation hero
<section>  → Zone d'upload (drag-drop) + aperçu
<section>  → Résultats (masque + overlay + stats) [caché par défaut]
<section>  → Comment ça marche (pipeline visuel)
<footer>   → Crédits
```

Crée le fichier complet templates/index.html. Le code doit être impressionnant visuellement, fonctionnel, et prêt pour une démonstration de soutenance.
```

---

## COMMENT UTILISER CE PROMPT

### Option 1 : Claude Code (Terminal)
```bash
cd tumor-segmentation
claude
# Puis collez le prompt ci-dessus
```

### Option 2 : Claude Code avec fichier
```bash
cd tumor-segmentation
claude "Lis le fichier PROMPT_FRONTEND.md et crée le frontend décrit dedans. Le fichier de sortie est templates/index.html"
```

### Option 3 : Depuis ce fichier directement
```bash
cd tumor-segmentation
cat PROMPT_FRONTEND.md | claude
```

---

## APRÈS LA GÉNÉRATION

1. Vérifiez que le fichier `templates/index.html` a été créé/mis à jour
2. Lancez l'application :
   ```bash
   python app.py
   ```
3. Ouvrez http://localhost:5000 dans votre navigateur
4. Testez l'upload d'une image et la segmentation

Si vous n'avez pas de modèle entraîné, l'app fonctionne en **mode démo** avec des résultats synthétiques.
