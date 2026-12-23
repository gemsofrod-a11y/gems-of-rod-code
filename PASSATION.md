# Passation — Studio CAO (`android/cad`), 19/12/2026

## 1. Objectif

Sébastien a demandé d'« améliorer l'application ». Il a fixé 4 priorités :

1. Ergonomie.
2. Rendu plus réaliste.
3. Nouveaux bijoux.
4. Devis et fiche client.

Deux demandes concrètes ont été traitées en premier :

- **Oreille libre** : « crée moi-même les boucles d'oreille avec les éléments que je veux et les positionner sur l'oreille », « et aussi des chaînes comme le principe du collier libre ».
- **Fichier de fonte propre** : un STL de bague marquise avait le métal coupé par la 3D de la pierre. Il veut un message d'erreur quand le métal est coupé, car les fichiers partent en fonderie.

## 2. Où on en est

| Élément | État |
|---|---|
| Branche | `ccr-3b310b0f-jazqx1` |
| PR | #305, brouillon, non fusionnée. La session est abonnée à son activité. |
| Dernier commit | `25c3058`, fichier de fonte propre |
| CI de `6955d50` (oreille libre) | Tout est vert : build, test, apk, captures. Les 4 captures ont été vues et envoyées à Sébastien. |
| CI de `25c3058` | build ✅, test ✅, **apk en cours**, puis captures |
| Tests locaux | `npm test` : 3732 cas, 0 anomalie. `npm run build` OK. `python3 scripts/i18n.py --check` OK. |
| Fusion | **Seulement quand Sébastien écrit « fusionne ».** |

Promesse faite à Sébastien et pas encore tenue : lui envoyer les captures `metal-coupe` et `metal-coupe-export`, avec le lien de l'APK (release `cad-latest`), dès que la compilation est finie.

## 3. Fichiers en cours (commit `25c3058`)

**Moteur** (`android/cad/engine/src/`) :

- `fab.js` :
  - `seatCutter` : le siège épouse la pierre sous le rondiste (+0,04 mm). Pour le cœur, c'est le contour extrudé plus un cône.
  - `cutSeats` : le trou de dégagement ne creuse que le chaton de la pierre, et seulement s'il ne détache rien.
  - `gemIntrusions` : colonnes verticales à travers la pierre. Alerte si le métal restant dessous fait moins de 0,3 mm.
  - `confirmCuts` : confirme la coupe avec manifold (plus de morceaux, ou genre qui baisse).
  - `intrusionExempt` : exempte les sertis tension et les perles.
- `bridge.js` : `gemCuts` dans le contrôle en direct, le rapport et l'export STL (`pieces`, `gemCuts`). La pierre fautive s'affiche en rouge.
- `ring.js` :
  - corps cathédrale arrêté à 0,3 mm sous le pavillon (creux arrondi) ;
  - bélière « double » corrigée ;
  - bélière « V » sur serti clos corrigée.
- `scripts/test-links.mjs` : 72 tests de sièges, 3 tests d'alerte, et aucun modèle du catalogue signalé.
- `src/main/assets/engine/engine.js` et `catalog.json` sont reconstruits et commités.

**App Kotlin** (`android/cad/src/main/java/fr/gemsofrod/cad/`) :

- `Engine.kt` : `GemCut`, `EngineState.gemCuts`, `Report.gemCuts`, `EngineFile.Mesh` (pieces, cuts).
- `Editor.kt` : `gemCutText` ; la puce des liaisons passe au rouge.
- `Screens.kt` :
  - ligne « Pierres et métal » au rapport ;
  - encadré rouge « Fichier pas encore propre pour la fonte » à l'export.
- `App.kt` : avertissement « le métal est en {0} morceaux » et démos `metal-coupe` / `metal-coupe-export`.

**Autres fichiers** :

- `.github/scripts/cad-screens.sh` : ajout des captures `metal-coupe` et `metal-coupe-export`.
- `src/main/assets/i18n/*.json` : 9 nouvelles clés traduites dans les 8 langues.
- `CLAUDE.md` et `android/cad/README.md` sont à jour.

## 4. Ce qui a changé

**Oreille libre** (`6955d50`) :

- « + Percer ici » perce un trou où l'on touche l'oreille.
- L'outil Déplacer agit sur les bijoux, les éléments et les éléments posés sur les chaînes.
- Création libre élément par élément.
- Chaînes posées entre deux points (bijou, élément ou autre chaîne), avec des éléments le long.
- Captures : `oreille-percer`, `oreille-creation`, `oreille-chaines-libres`, `oreille-deplacer`.

**Fichier de fonte propre** (`25c3058`) :

- Le siège ne tranche plus les griffes ni la galerie : une marquise de 10 mm est maintenant d'un seul morceau.
- Une alerte rouge apparaît dans l'atelier, le rapport et l'export quand une pierre coupe le métal.

**Avant cela, même PR** : chaînes d'oreille entre deux trous, pendants multi-chaînes et manchette d'oreille (`498d7f4`, `adc7ad0`, `908def4`).

## 5. Ce qui a raté, et comment c'est corrigé

Toutes ces erreurs ont été corrigées avant le commit `25c3058`.

**Siège sous la pierre**

- L'ancien outil (cylindre de 22 % puis cône) coupait une marquise de 10 mm en 6 morceaux et creusait le corps. Il a été réécrit pour suivre la forme réelle de la pierre.
- Pour le cœur, l'enveloppe convexe bouchait l'encoche. Elle est remplacée par un contour extrudé.
- L'épaisseur du rondiste n'était pas prise en compte. C'est corrigé avec `girdleTop`.
- Le trou de dégagement séparait les pieds de griffes. Il n'est maintenant gardé que s'il ne détache rien.

**Détection des coupes**

- Le premier test, sur les sommets, a été remplacé par des rayons verticaux.
- La parité des rayons échouait sur les faces en double. Les intervalles se lisent maintenant d'après les normales des faces.
- Le seuil de 0,6 mm donnait de fausses alertes. Il passe à 0,3 mm, avec les sertis tension et les perles exemptés.

**Corps cathédrale**

- Le contrôle du genre a révélé que ce corps traversait la colette. C'est corrigé par un adoucissement, avec une cassure réduite à 5,7°.

**Bruit de CI, sans action à mener**

- Cloudflare Pages échoue à chaque commit, sans lien avec l'app. C'est déjà commenté une fois sur la PR : ne pas recommenter.
- Netlify envoie des notifications qui ne demandent rien.

**Limite connue**

- La compilation Kotlin ne se vérifie que dans la CI. Si le job `apk` de `25c3058` échoue, lire les logs, corriger et repousser.

## 6. La suite

1. Attendre la fin des jobs `apk` puis `captures` de `25c3058`. Pour suivre l'état :
   ```
   gh api repos/gemsofrod-a11y/gems-of-rod/commits/25c3058/check-runs
   ```
2. Récupérer `metal-coupe.png` et `metal-coupe-export.png` sur la branche `cad-screenshots`. Les regarder, puis les envoyer à Sébastien en français avec :
   - la cause et la correction ;
   - l'alerte rouge (atelier, rapport, export) ;
   - les corrections du corps cathédrale et des bélières ;
   - les 72 tests de sièges ;
   - le lien de l'APK `cad-latest`.
3. Attendre son retour. Fusionner #305 seulement sur « fusionne ».
4. Prochaines priorités, dans l'ordre qu'il voudra : ergonomie, rendu plus réaliste, nouveaux bijoux, devis et fiche client. Lui poser des questions avant de se lancer.

## 7. Règles à garder

- Répondre en français. Envoyer des captures et des explications à chaque étape (Sébastien veut que ce soit irréprochable).
- Après toute modification du moteur :
  - lancer `npm test` et `npm run build` dans `android/cad/engine` ;
  - commiter `engine.js` et `catalog.json`.
- Tout texte d'app passe par `tr()`, est traduit dans les 8 JSON dans la même PR, et passe `i18n.py --check`.
- Mettre à jour `CLAUDE.md` et `android/cad/README.md`.
- GitHub : seulement `gh api` REST, car GraphQL et les commandes `gh pr` échouent.
- Ne jamais versionner de données réelles (clients, SumUp, relevés), car le dépôt est public.
- Aucune clé dans le code.
- Ne jamais mettre la grille Gems of Rod dans `src/main` ou `src/play`.
- `PRO_FREE` reste à `"true"` tant que Sébastien n'a rien demandé d'autre.
