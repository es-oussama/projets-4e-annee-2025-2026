# NeuroSeg — Fiche de révision pour la soutenance PFA

Segmentation automatique de tumeurs cérébrales par **Attention U-Net** sur IRM
multimodales (**BraTS 2020**).

---

# PARTIE 1 — FICHE DE RÉVISION

## Chiffres clés à retenir par cœur
| Élément | Valeur |
|---|---|
| Dataset | BraTS 2020 — **369 patients** |
| Modalités IRM | 4 : T1, T1ce, T2, FLAIR |
| Dimensions volume | 240 × 240 × 155 |
| Modèle | Attention U-Net 2D — **31 389 936 paramètres** |
| Coupes après prétraitement | **17 341** (312 train / 56 validation) |
| Entraînement | 35 époques ≈ **4,9 h**, GPU Tesla T4 |
| **Dice moyen** | **0,818** (WT 0,828 · TC 0,805 · ET 0,821) |
| Perte | train 0,117 · validation 0,242 |

---

## 1. Données (BraTS 2020)
- Jeu de référence mondial, pris sur **Kaggle** (licence libre CC0, ≈ 4,16 Go).
- Pour chaque patient : **4 modalités IRM** + un **masque expert** (`seg`).
  - **T1** : anatomie générale.
  - **T1ce** : T1 + produit de contraste → **tumeur active** brillante (rupture de la barrière hémato-encéphalique).
  - **T2** : sensible à l'eau → **œdème**.
  - **FLAIR** : T2 avec liquide supprimé → œdème encore plus net.
- Format **NIfTI** (`.nii`), volume 3D = pile de 155 coupes 240×240.
- Étiquettes du masque : 0 (fond), 1 (NCR), 2 (ED), 4 (ET) → **4 remappé en 3**.
- Sous-régions : **NCR** (nécrose), **ED** (œdème), **ET** (tumeur active).
- Regroupements cliniques : **WT** = tout · **TC** = NCR+ET · **ET** = tumeur active.

## 2. Modèle (Attention U-Net 2D)
- Réseau **encodeur–décodeur** en « U » + **portes d'attention**.
- Encodeur 64→128→256→512, **goulot 1024**, décodeur symétrique.
- Briques :
  - **DoubleConv** : 2× (Conv 3×3 + BatchNorm + ReLU) + Dropout 0,2.
  - **AttentionGate** : pondère les connexions de saut → focalise sur la tumeur.
  - **ConvTranspose2d** : agrandit l'image dans le décodeur.
- Entrée **4 canaux** (les 4 modalités empilées) → sortie **4 classes**.

## 3. Prétraitement
- **Normalisation Z-score** sur les voxels cérébraux : `(x − μ) / σ`.
- Extraction des **coupes 60–120** (zone tumorale).
- Suppression de **~90 % des coupes sans tumeur** (équilibrage) → `.npz` compressé.
- **Split par patient** (jamais par coupe → pas de fuite de données).
- **Augmentation (Albumentations)** : flips H/V, rotation ±15°, contraste, bruit gaussien.

## 4. Entraînement
- **Optimiseur** AdamW (lr 1e-4, weight decay).
- **Scheduler** Cosine Annealing (lr décroît selon un cosinus).
- **Perte** DiceCELoss = Dice + Cross-Entropy.
- **AMP** (précision mixte 16 bits) · **gradient clipping** · **early stopping**.
- **Checkpoints** best + last (toutes les 5 époques) + **reprise** possible · graine fixée.
- Plateforme : **Google Colab**, GPU **Tesla T4**, Google Drive, **PyTorch 2.10**.

## 5. Évaluation
- **Dice** : recouvrement prédiction/vérité (0 à 1). Moyen = **0,818**.
- **Matrice de confusion** (scikit-learn) affichée avec **seaborn**.
- **Précision / Rappel / F1** par classe (macro 0,92 / 0,85 / 0,88).
- Courbes (Matplotlib) : loss, Dice par région, learning rate, temps/époque.
- **Test visuel** : FLAIR / T1ce / vérité terrain / prédiction.

## 6. Application web (Flask)
- **Flask + Werkzeug** ; routes `/`, `/analyze`, `/results/<id>`, `/pdf/<id>` ; sessions **UUID**.
- **Inférence CPU optimisée** : float16, batch 2, `torch.inference_mode`, `gc.collect`, `set_num_threads`.
- **nibabel** (NIfTI) + **NumPy**.
- **Score de confiance** : écart des 2 plus grands logits par voxel (vectorisé `bincount`).
- **Génération d'images** : Pillow + OpenCV (**CLAHE**, Canny, unsharp) + colormap **inferno** + sélection automatique de coupe.
- **Statistiques volumétriques** : volume (voxels × taille voxel), diamètre équivalent, %.
- **Rapport PDF** : ReportLab (+ Matplotlib pour donut/histogramme).
- **Avertissement clinique** : modal (localStorage) + bandeau fixe.

## 7. Interface (frontend)
- **HTML5 / CSS3** (thème médical sombre, glassmorphism).
- **JavaScript** : visionneuse (curseur + clavier + préchargement), histogramme, galerie, Canvas.

## 8. Outils de développement
- Python 3, venv, Jupyter/Colab, Git/GitHub, VS Code.

---

## Décisions clés (le « pourquoi »)
- **2D plutôt que 3D** → inférence possible sur **CPU**, moins de mémoire.
- **Dice loss** → robuste au **déséquilibre de classes** (le fond domine).
- **Split par patient** → évite la **fuite de données**.
- **AMP / float16 / batch 2** → vitesse + mémoire.
- **Confiance par écart de logits** → le softmax complet était **trop lent sur CPU**.
- **CLAHE + inferno** → rendu lisible malgré des IRM hétérogènes.
- **Segmentation ≠ détection** → entraîné uniquement sur des cas avec tumeur, donc il
  ne sait pas dire « pas de tumeur » de façon fiable.

## Limites à assumer
- Pas de **jeu de test indépendant** (scores sur la validation ; BraTS ne fournit pas les masques de test).
- **Un seul découpage**, sans **validation croisée k-fold**.
- **Serveur Flask de développement** (pas de production).
- Outil **non certifié** → aide à la décision uniquement.

---

# PARTIE 2 — QUESTIONS / RÉPONSES DU JURY

### Sujet & problématique
**Q1. De quoi parle votre projet ?**
Un système qui segmente automatiquement les tumeurs cérébrales sur IRM, avec une
application web qui produit des statistiques et un rapport PDF.

**Q2. Quelle est la problématique ?**
La segmentation manuelle est longue et varie selon le radiologue ; on veut
l'automatiser de façon fiable dans une application accessible (CPU).

**Q3. Pourquoi c'est utile ?**
Gain de temps, mesures reproductibles du volume tumoral, aide au suivi de l'évolution.

### Données
**Q4. Pourquoi 4 modalités IRM ?**
Chacune montre une info différente : T1 (anatomie), T1ce (tumeur active), T2/FLAIR (œdème). Combinées, elles donnent une vue complète.

**Q5. C'est quoi un voxel ?**
Un pixel en 3D : l'unité de volume de l'image (ici 1 mm³).

**Q6. Pourquoi remapper l'étiquette 4 en 3 ?**
BraTS saute le 3 ; on renomme pour avoir des classes contiguës 0,1,2,3.

### Modèle
**Q7. Pourquoi U-Net ?**
C'est la référence en segmentation médicale : encodeur–décodeur + skip connections qui préservent les détails.

**Q8. Qu'apporte l'attention ?**
Les portes d'attention pondèrent les zones utiles et atténuent le fond → meilleure précision sur les petites régions tumorales.

**Q9. Pourquoi 2D et pas 3D ?**
La 3D est plus précise mais lourde en mémoire/calcul. La 2D permet un entraînement rapide et surtout une **inférence sur CPU** pour l'app web.

**Q10. Combien de paramètres et pourquoi c'est important ?**
31,4 M. C'est un bon compromis : assez profond pour la tâche, assez léger pour le CPU.

**Q11. Rôle de BatchNorm / Dropout / ReLU ?**
BatchNorm stabilise l'apprentissage, Dropout évite le surapprentissage, ReLU apporte la non-linéarité.

### Prétraitement
**Q12. C'est quoi la normalisation Z-score et pourquoi ?**
(x − moyenne) / écart-type, sur les voxels cérébraux. Rend le modèle robuste aux différences d'intensité entre machines/patients.

**Q13. Pourquoi supprimer 90 % des coupes vides ?**
Pour équilibrer : sinon le modèle apprend surtout à prédire « pas de tumeur ».

**Q14. C'est quoi une fuite de données et comment l'évitez-vous ?**
Quand des infos du test « fuient » dans l'entraînement. On l'évite en séparant **par patient** (pas par coupe).

**Q15. Pourquoi l'augmentation de données ?**
Créer de la variété artificielle → le modèle généralise mieux et surapprend moins.

### Entraînement
**Q16. Pourquoi la perte Dice + Cross-Entropy ?**
Dice gère le déséquilibre de classes (recouvrement), CE affine la classification par voxel. Les deux sont complémentaires.

**Q17. C'est quoi AdamW / Cosine Annealing ?**
AdamW = optimiseur adaptatif avec régularisation. Cosine Annealing = on diminue progressivement le learning rate.

**Q18. C'est quoi la précision mixte (AMP) ?**
Calculs en 16 bits au lieu de 32 → plus rapide, moins de mémoire, sans perte de qualité.

**Q19. À quoi servent les checkpoints ?**
Sauvegarder le meilleur modèle et pouvoir reprendre l'entraînement (on a repris à l'époque 25).

**Q20. C'est quoi l'early stopping ?**
On arrête quand la performance de validation ne s'améliore plus (évite le surapprentissage).

### Résultats
**Q21. C'est quoi le Dice ?**
Une mesure de recouvrement : 2×(intersection) / (somme des tailles). 1 = parfait. On a 0,818 en moyenne.

**Q22. Pourquoi la nécrose (NCR) a un rappel plus faible (0,63) ?**
C'est la classe la plus rare et elle est souvent confondue avec la tumeur active adjacente.

**Q23. Vos résultats sont-ils bons ?**
Oui, cohérents avec l'état de l'art pour une approche 2D sur BraTS (WT ≈ 0,83).

**Q24. Différence Précision / Rappel ?**
Précision = exactitude des prédictions positives. Rappel = capacité à retrouver tous les vrais positifs.

### Application & déploiement
**Q25. Comment fonctionne l'app ?**
Upload des 4 IRM → Flask → normalisation → modèle → segmentation → statistiques → visualisation + PDF.

**Q26. Comment calculez-vous le volume tumoral ?**
Nombre de voxels d'une classe × taille du voxel (mm³). Le diamètre équivalent suppose une sphère.

**Q27. C'est quoi le score de confiance ?**
L'écart entre les 2 plus grands logits par voxel : grand écart = décision sûre. (Le softmax complet était trop lent sur CPU.)

**Q28. Pourquoi l'analyse est lente parfois ?**
Inférence sur **CPU** (pas de GPU) + machine chargée. Sur GPU ça prendrait quelques secondes.

### Limites & éthique
**Q29. Le modèle peut-il dire « pas de tumeur » ?**
Non de façon fiable : c'est un modèle de **segmentation** entraîné uniquement sur des cas avec tumeur, pas un modèle de détection.

**Q30. Peut-on l'utiliser à l'hôpital ?**
Non en l'état : c'est un outil **d'aide à la décision** académique, non certifié. Tout résultat doit être validé par un médecin.

**Q31. Limites de l'évaluation ?**
Pas de jeu de test indépendant (validation seulement), un seul découpage (pas de k-fold).

### Perspectives
**Q32. Comment améliorer le projet ?**
Vues 3D (sagittale/coronale), modèle 3D (nnU-Net), carte d'incertitude, suivi longitudinal, accélération GPU + API.

---

## Conseils pour le jour J
- Sache **dessiner le U-Net** au tableau (encodeur, goulot, décodeur, skips, attention).
- Maîtrise **3 chiffres** : 0,818 (Dice), 31,4 M (params), 369 (patients).
- Prépare la **démo** : lancer l'app, faire une analyse, montrer le PDF.
- Si une question dépasse le projet, relie-la à un **choix que tu as fait** et assume les **limites**.
