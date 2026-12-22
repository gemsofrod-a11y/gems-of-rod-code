# Visionneuse STL — Gems of Rod

Petite app Android (module `:stl`, `fr.gemsofrod.stl`) pour ouvrir sur le
téléphone les fichiers STL reçus ou importés. Demandée par Sébastien le
15/12/2026. APK direct, jamais sur le Play Store.

**Télécharger l'APK** (dernière version, à ouvrir sur le téléphone) :
https://github.com/gemsofrod-a11y/gems-of-rod/releases/download/stl-latest/gems-of-rod-stl.apk

## Ce qu'elle fait

- Ouvre un STL binaire ou texte, un OBJ ou un 3MF (exports de Studio CAO compris),
  reconnus à leur contenu même sans la bonne extension : bouton « Ouvrir », ou depuis Gmail, Fichiers,
  Drive… par « Ouvrir avec » / « Partager » → Visionneuse STL.
- 3D au doigt : un doigt tourne, deux doigts zooment et déplacent ; vues 3D,
  Face, Dessus, Côté ; maillage en fil de fer.
- Infos : dimensions X × Y × Z, volume, surface, triangles, modèle fermé ou
  non (si le maillage a des trous, le volume n'est qu'approximatif).
- Poids estimé dans chaque matière (or jaune/gris/rose 18 ct, or 14 et 9 ct,
  argent 925, platine, palladium — mêmes densités que Studio CAO — plus cire
  de fonte et résine). La matière choisie colore aussi le modèle.
- Unité du fichier (mm par défaut, ou cm / pouce : un STL ne dit pas la sienne).
- Mesurer : toucher deux points du modèle donne leur distance en mm.
- Capture : partage une image du modèle tel qu'il est affiché.
- Bouton retour d'Android : referme d'abord le panneau d'infos ou la mesure.

Aucune permission, aucun accès réseau : le fichier est lu en flux au moment de
l'ouverture et n'est copié nulle part.

## Organisation

- `viewer/` — la visionneuse (three.js) : `src/viewer.js` (page), `src/measure.js`
  (dimensions, volume, étanchéité, poids). Après modification :
  `npm install && npm run build`, puis committer
  `src/main/assets/viewer/viewer.js` (le workflow vérifie qu'il est à jour).
  `npm test` contrôle les mesures (cube, anneau, modèle ouvert, STL binaire et
  texte, OBJ) et écrit des fichiers d'essai dans `viewer/samples/` (non versionnés).
- `src/main/java/fr/gemsofrod/stl/MainActivity.kt` — la WebView, « Ouvrir
  avec », le sélecteur de fichiers et le partage de capture.
- `.github/workflows/stl-apk.yml` — contrôle, compile et publie l'APK
  (release `stl-latest`) à chaque modification du module.
