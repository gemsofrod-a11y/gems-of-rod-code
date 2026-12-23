# Studio CAO — conception de bagues en 3D (module `:cad`)

Application Android distincte de l'encyclopédie (`:app`), de l'assistant (`:assistant`)
et de la gestion (`:gestion`). Usage atelier de Gems of Rod : dessiner une bague au
millimètre, la contrôler, chiffrer, montrer un rendu réaliste à la cliente et produire
le fichier STL pour la fonte. Deux variantes (09/12/2026), aucune ne passe par
`android-release.yml` (scopé à `:app`) — voir « Version Play Store » plus bas.

Télécharger la dernière version (publiée par le workflow `cad-apk.yml`) :
https://github.com/gemsofrod-a11y/gems-of-rod/releases/download/cad-latest/gems-of-rod-studio-cao.apk

## Architecture

| Partie | Où | Rôle |
|---|---|---|
| Moteur 3D | `engine/src` (three.js) | Construit la bague, contrôle les liaisons, rend les pierres, fusionne le métal, exporte le STL |
| Moteur empaqueté | `src/main/assets/engine/` | `engine.js` + `manifold.wasm` + `catalog.json`, produits par `npm run build` — à recommiter après toute modification de `engine/src` |
| Vignettes | `src/main/assets/thumbs/` | Rendus pré-calculés des catalogues (`npm run thumbs`, poste avec Playwright) |
| App | `src/main/java/fr/gemsofrod/cad` | Kotlin / Compose : projets, atelier en 3 étapes, outils, rapport, rendu, export |

Trois sortes de projets (champ `mode` de la configuration, `stagesOf` dans `ring.js`) :

| Mode | Étape 1 | Étape 2 | Étape 3 |
|---|---|---|---|
| `bague` (modèles) | Chaton | Corps (+ chatons ajoutés) | Pierres de décoration (+ motifs) |
| `chevaliere` | Plateau (7 formes) | Corps | Gravure en creux ou en relief, pierre sertie, motifs |
| `libre` (« Créer de A à Z ») | Corps | Éléments : motifs et chatons posés un à un | Pierres de décoration |

**Création libre** : rien n'est posé d'office ; « Ajouter un élément » ouvre le catalogue
(par familles), chaque ajout est un élément indépendant (deux fleurs = deux éléments),
sélectionné aussitôt avec son gizmo.

**Chatons ajoutés** : chaque partie se règle elle-même comme celles du chaton central —
la pierre (n'importe quelle pierre du catalogue, sa taille, son serti, ses griffes), le
rail haut, le rail bas (taille et épaisseur), chaque griffe.

**Pierres d'ornement** : posées une à une (« Ajouter une pierre » à l'étape Pierres de
décoration de la création libre, ou dans le catalogue d'éléments) : pierre sertie à grains,
en serti clos, à griffes, en serti étoilé, ou rang de pierres ; chacune avec sa pierre,
sa taille et sa forme. Le pavé automatique reste disponible en option.

**Export** (bouton « Exporter » à la dernière étape, ou ⬇ en haut) : plans PDF (2 pages :
vues cotées puis nomenclature), et fichiers d'impression 3D en STL, 3MF (archive avec le
maillage en millimètres, produite par l'app à partir de l'OBJ du moteur) ou OBJ.

**Métal par partie** : la bague a son métal (corps, plateau, pavé) ; le chaton central, chaque
chaton ajouté et chaque élément peuvent en prendre un autre (argent 925, ors 18, 14 et 9 ct,
platine, palladium). Le rapport donne le poids et le prix de chaque métal (volume fusionné
réparti selon le volume de chaque métal) ; la nomenclature PDF indique le métal des parties
qui diffèrent. Chaque métal se fond à part puis s'assemble par soudure.

**Griffes** : toujours symétriques. Sur une forme à pointes, une griffe en V sur chaque pointe,
les autres réparties en miroir entre elles ; seuls les nombres qui restent symétriques sont
proposés (marquise : 4, 6 ou 8). `npm test` vérifie que chaque griffe a sa jumelle.

**Miroir** : chaque élément (feuille, volute…) peut être retourné ; « Dupliquer en symétrie »
le retourne aussi, pour une vraie paire gauche/droite.

**Gizmo** (outil Déplacer) : flèches X, Y, Z pour déplacer, trois anneaux pour tourner autour
de chaque axe, sur un motif, un chaton (central ou ajouté), la pierre ; une griffe se déplace
seule. Réglage fin au pas (0,01 à 0,5 mm ; 1°, 5° ou 15°) dans le panneau.

**Sélection** : un toucher sélectionne exactement l'élément touché (une griffe, le rail haut,
le rail bas, la pierre, une branche du corps, une pierre de pavé, un motif) et les outils
(Déplacer, Échelle, Épaisseur, Courber) agissent sur lui seul ; « Sélectionner tout le
chaton » élargit au besoin.

La WebView du moteur est servie par `WebViewAssetLoader` (adresse https locale, pour
que le moteur charge son WASM). **Aucune permission réseau** : tout est dans l'APK, les
projets restent dans le téléphone (`filesDir/projets`).

### Moteur (`engine/src`)

- `cuts.js` — 32 tailles du marché, facettées en vraie géométrie (brillants, à degrés,
  mixtes, anciennes, rose, briolette, cabochons, perle). Contours alignés sur ceux du
  compositeur de l'encyclopédie (`android/ring3d`, `RingStoneGeometry.kt`).
- `gems.js` — 78 pierres. Indice, densité et dispersion repris de `FacetMaterial`
  (`FacetDesign.kt`) quand elles y figurent. Pierres transparentes rendues par lancer
  de rayons dans la pierre (Snell, Fresnel, réflexion totale, jusqu'à 7 rebonds,
  dispersion RVB, absorption de Beer-Lambert) ; astérie et chatoyance en shader.
- `ring.js` — construction en 3 étapes (chaton → corps → pierres de décoration),
  14 styles de corps × 6 profils, 11 sertis de centrale, 5 sertis d'accompagnement,
  chatons ajoutés (trilogie, toi et moi), outils d'édition (déplacer, échelle,
  épaisseur, courbure), contrôle des liaisons au 0,02 mm sur les maillages réels.
- `catalogue.js` — 68 éléments : 63 motifs décoratifs en 5 familles, inspirés des classiques de la
  bijouterie (motifs génériques, aucun modèle de maison reproduit) : feuillages (feuilles
  pointue, ronde, de saule, dentelée, de chêne, en cœur, lierre, vigne, ginkgo, trèfles à
  trois et quatre feuilles, fougère, branche, laurier, olivier, épi de blé, baies), fleurs
  (sertie, marguerite, rose, myosotis, cerisier, lotus, lys, tulipe, coquelicot, camélia,
  pivoine, jasmin, tournesol, hortensia, fleur pavée, fleur de lys), animaux (papillon,
  libellule, abeille, coccinelle, serpent), ornements (volute, arabesque, nœud, cœurs,
  étoiles, lune, soleil, croix, infini, goutte, boule, granulation, perle, torsade,
  couronne, grecque, éclair) et géométrie (anneau, losange, hexagone, triangle, chevron,
  barrette) ; plus 5 pierres d'ornement à poser une à une (grains, clos, griffes, étoilé,
  rang de pierres).
- `motifs.js` — pose des motifs : dessinés à plat puis « enroulés » sur le dessus du
  corps (les pierres restent rigides), puis déplacés et tournés librement (`off`, `rot3`) ;
  plateau de chevalière (lissé sur le
  corps, bord arrondi) et monogramme (polices `fonts.json`, sous-ensemble des polices
  libres de three.js produit par `scripts/fonts.mjs`) gravé en creux par soustraction
  `manifold`, en relief, ou en miroir pour un cachet.
- `motifs.js` (suite) — corps de chevalière (`SIGNET_BODIES`) : plateau posé (flancs creusés) ou corps
  plein — monobloc, anglaise massive, tank à gradins, ceinturon — où le corps prend toute la longueur du
  plateau et monte jusque sous son bord arrondi (la tête est prise dans la masse) ; 10 formes de plateau.
- `engrave.js` — gravures : 41 motifs dessinés à plat (effets naturels, ornements, symboles) ou un texte
  libre (15 polices, dont 12 Google Fonts sous licence OFL converties par `scripts/fonts.mjs` avec
  opentype.js), réunis en une section 2D `manifold` (traits d'épaisseur fixe en mm), extrudés puis
  enroulés sur le plateau, le dessus ou l'intérieur de l'anneau (le profil du corps est suivi). Avant
  « Graver » : un calque bleu translucide (pièce `calque`, ignorée par le contrôle et la fusion) ; après :
  le plateau et le corps sont creusés par soustraction booléenne (résultats gardés en mémoire), ou le
  motif est ajouté en relief.
- `draw.js` — dessin à plat : chaque tracé (`pts`) est lissé puis devient un fil rond, plat ou une plaque. Côté app
  (`ui/Draw.kt`, 09/12/2026) : outils Main levée / Formes (12 formes de base tirées en cadre) / Points ; un tracé est
  porté par des points (`ctrl` : x, y, 1 = angle) — toucher la courbe ajoute un point qu'on tire pour la courber ;
  la courbe (Hermite, Catmull-Rom aux points arrondis) est échantillonnée tous les 0,25 mm dans `pts`, que le moteur
  lit comme avant. Tests : `DrawShapesTest`.
- `fab.js` — fabrication : sièges et trous de dégagement sous les pierres (soustraits du métal fusionné pour le
  poids et le STL), écarts entre pierres (contact signalé en rouge), épaisseur du métal en chaque sommet (carte des
  épaisseurs). L'évidement intérieur (`cfg.hollow`) est creusé dans `ring.js` : chambre au profil du corps rentré de
  la paroi, ouverte côté doigt par une fente.
- `engrave.js` (suite) — image à graver (`type: 'image'`) : niveaux de gris seuillés, rangées réunies en rectangles,
  bords lissés ; même calque et même « Graver » que les motifs.
- `necklace.js` — colliers montés (05/12/2026) : rangs de perles de pierre (chapelet sur clous à œil, perles
  espacées sur chaîne, enfilées, chaîne seule) tracés sur un buste de présentation (coupes elliptiques cou → épaules,
  longueur exacte au 0,5 mm par dichotomie), festons drapés, pampilles, cabochon serti (6 cadres : clos ajusté au rondiste, griffes, dentelle, perlé, soleil, filigrane ; briolette toujours en goutte sous une calotte à pétales) ou breloque,
  fermoir et rallonge, nombre de perles imposé par rang (`count`), éléments posés un à un (`items` : chaîne droite,
  perle, grappe, gland, breloque, pendentif serti, station, médaille, initiale, barrette, cadenas… déplacés au gizmo :
  X le long du rang, Y chaîne d'accroche ; pas d'inclinaison, la pièce pend d'aplomb, sens au quart de tour `turn`),
  ponts de chaîne entre deux points (`type: 'pont'`, `a`/`b`, courbure `drop`, pièces posées dessus par `on`/`t`,
  points choisis en touchant le buste : `anchorAt`) et collier libre (`mode: 'libre'`). Maillons, boucles et anneaux en `InstancedMesh`. Accroches contrôlées pièce par pièce
  (`assembly()`), poids et nomenclature de montage (`report()`). Tests : `scripts/test-necklace.mjs`.
- `fab.js` — sièges sous les pierres (19/12/2026 : forme exacte de la pierre sous le rondiste, trou de dégagement limité au
  chaton de la pierre et gardé seulement s'il ne détache rien) et alerte « pierre qui coupe le métal » (`gemIntrusions` +
  `confirmCuts` : pierre qui tranche une autre pièce ou n'y laisse pas 0,3 mm de métal), affichée dans l'atelier, le
  rapport et l'export. Captures : `metal-coupe`, `metal-coupe-export`.
- Sièges des pierres d'ornement (19/12/2026) : le rapport ne compte que les morceaux de plus de 0,01 mm³ (comme
  l'export) ; pavé de surface posé sur une embase qui épouse le corps (ses grains se détachaient une fois creusés) ;
  serti étoilé ouvert au-dessus du rondiste, plaque à la taille de la pierre, rabattu sur son contour.
- Trou de dégagement d'un chaton percé seulement à travers du métal plein (`pilotHole`) : il rongeait le rail bas et
  le pied des griffes en dents de scie dans le STL.
- `physics.js` + `chains.js` + `sway.js` — pesanteur et mouvement (22/12/2026) : chaînes simulées maillon par maillon
  (longueurs exactes, poids, peau), 10 modèles et grosseur `ck`, balancement des pièces rigides autour de leur attache.
  `makeWorld()` : `rope`, `body` (pièce qui pend), `swing` (pièce déjà posée), `rider` (enfilée), `settle` (repos, mémorisé),
  `step(dt)` (faux quand plus rien ne bouge : la vue ne se redessine plus). Toute mesure se fait au repos (`atRest`).
  `cad.lean(deg)` téléphone penché, `cad.shake()`, `cad.filmStep()` pour filmer une démonstration image par image.
  Tests : `scripts/test-motion.mjs`.
- `ear.js` + `piercing.js` — oreille composée (13/12/2026, demande de Sébastien : « un support oreille avec plusieurs
  trous ») : oreille de présentation modélisée en 3D (face avant, face arrière, épaisseur réelle 2,6 à 5,6 mm, rebord
  arrondi en demi-jonc ; `earAt(x, y)` → avant, arrière, distance au bord, sur une grille de 0,2 mm), 16 trous de la
  planche des perceurs (`EAR_HOLES` : lobe, 2e, 3e, tragus, anti-tragus, daith, rook, anti-hélix, flat, hélix, hélix bas,
  orbital, industriel, contraconch, snug, conque). Un bijou par trou (`cfg.ear.holes[]`) : puce (griffes, clos, bille),
  fleur, éventail, grimpeur (suit le sommet du bourrelet), pendant (pierre qui pend d'aplomb), anneau et clicker (dans un
  trou de bord il enjambe le bord, dans un pli — daith, rook, snug, tragus, anti-tragus — il traverse le pli et pend
  devant ; diamètre agrandi jusqu'à ne toucher la peau qu'au trou), barre industrielle (traverse **deux fois** le
  cartilage du rebord, bouts cachés dans le repli, seules les billes ressortent ; elle ne touche pas la peau entre les
  trous) et création libre (pierres et billes posées sur la peau, reliées par un fil d'or). **Dessus et dessous de la
  peau** : le décor est posé sur la face avant, la tige traverse l'épaisseur mesurée à cet endroit (Ø 0,8 mm au lobe,
  1,2 mm dans le cartilage), le fermoir (poussette papillon, disque plat, bille vissée) est repoussé derrière la face
  arrière. Un décalage ou une rotation qui ferait entrer le bijou dans la peau est ramené vers le trou jusqu'à ce qu'il
  tienne (« Position corrigée… » au rapport). Oreille droite ou gauche (miroir), 5 teintes de peau, peau transparente
  pour voir tiges et fermoirs. L'oreille n'est ni pesée ni exportée (`userData.bust`). Contrôles (`assembly()`) : décor
  enfoncé, fermoir dans la peau, tige trop courte, anneau qui traverse l'oreille, barre qui touche la peau, bijou en
  plusieurs morceaux, deux bijoux qui se touchent. Tests : `scripts/test-ear.mjs` (523 oreilles : chaque bijou dans
  chaque trou × chaque fermoir, oreille complète droite/gauche, décalages extrêmes, anneaux trop petits ; 735 depuis
  les chaînes).
  Chaînes (14/12/2026) : `cfg.ear.chains[]` posées une à une, d'un bijou à un autre (`a`, `b`, creux `drop`, 1 à 3
  brins) ou qui pendent (`len`, pièce au bout `end`), perles enfilées ; maillons fins `EAR_SPEC`, tracé posé sur la peau
  (`drapePath`/`hangPath` + `layOn`), anneau d'accroche sous chaque bijou (`hookUnder`). Articulées : contrôlées par leur
  tracé (« Chaîne dans la peau », « Accrochée à un trou sans bijou »), jamais coulées (exclues du STL et de `checkLinks`).
  Bijoux `cascade` (pendant multi-chaînes : barrette, gland, éventail ; longueurs dégradées, en V, égales) et
  `manchette` (emplacements `manchette-*` sans trou, 1 à 3 bandes qui enserrent le rebord à distance constante de la
  peau). Écran : onglet « Chaînes » de l'étape Bijoux (`ChainsPanel` dans `ui/Ear.kt`). Captures : `oreille-chaines`,
  `oreille-cascade`, `oreille-manchette`.
  Oreille libre (19/12/2026) : trous percés n'importe où (« + Percer ici », ids `p1`, `p2`…, position `J.p` en mm,
  ramenée sur l'oreille), outil Déplacer (cibles `earJ:`, `earE:`, `earC:` dans `bridge.js` : flèches X/Y qui suivent la
  peau, anneau de rotation), création libre élément par élément (`FREE_KINDS` : pierre, bille, perle, motif, barrette,
  pampille), chaînes tendues entre deux points touchés comme sur le collier libre (bijou, élément `{hole, el}` ou autre
  chaîne `{chain, t}`), avec des éléments posés le long (`items[]` : perle, pierre sertie, pampille, breloque).
  Captures : `oreille-percer`, `oreille-creation`, `oreille-chaines-libres`, `oreille-deplacer`.
  Pièces du collier sur les chaînes (20/12/2026) : `CHAIN_ITEMS` ajoute perle sur clou, grappe, gland, pendentif serti,
  médaille, initiale, barrette et cadenas (`hangingBody` : bélière, chaîne d'accroche `len`, sens `turn`) ; chaîne
  arrière `b = {hole, back: true}` qui passe sous le lobe et remonte à une boucle soudée sous le fermoir (`wrapPath`,
  `backHook`, alerte si le bord est trop loin). Captures `oreille-chaine-arriere`, `oreille-pieces`,
  `toucher-oreille-arriere-profil` (902 oreilles testées).
- **Refonte boucles d'oreilles, étape 1** (19/12/2026) : pierres de l'oreille montées sur le chaton de la bague
  (`headGroup`, `ring.js`) — vraie forme de la taille, griffes sur le contour, tous les sertis, halo 0 à 2 rangs,
  platine de tige ; « + Percer ici » réparé (`bustOf` cherche l'oreille dans les sous-groupes) ; 1 320 oreilles testées.
- **Palette « Ajouter sur l'oreille »** (20/12/2026) : boutons Pierre, Bille, Perle, Motif, Barrette, Pampille, Chaîne en
  tête des étapes Trous et Bijoux et de l'outil Déplacer (`EarAddBar`, `addEarElement` dans `ui/Ear.kt`). L'élément
  apparaît au centre de l'oreille (`p: 'centre'` pour un trou percé, `c: n` pour un élément de création libre ;
  `earCentre`, `freeElXY`, `customHoleXY` dans `piercing.js`), déjà pris par les flèches ; s'il y a une création libre
  ouverte il s'y ajoute, sinon une nouvelle boucle naît là. Entourage fleur refait à griffes partagées (`decorFlower`).
- `geom.js` — briques communes (balayage du corps, tubes bouchés, murets, lofts) ; tout
  maillage fermé est remis à l'endroit (`orient`) avant la fusion.
- `bridge.js` — API appelée par l'app (`window.cad.load / report / exportStl / render / views`)
  et réponses via l'interface Java `Android`. Fusion du métal en un seul solide
  étanche par `manifold-3d` : poids exact et STL imprimable.
  Rendu, vignette et vidéo 360° (`render`, `turntable`) : une bague garde la vue choisie dans l'atelier ; un bijou
  porté à plat (pendentif, dessin, boucle d'oreille — `flatJewel`) est montré de face, bélière en haut, et tourne
  autour de son fil.

### Contrôle continu

`npm test` (lancé par la CI à chaque compilation) construit 1 549 configurations et vérifie :
le métal forme un seul bloc par lui-même (une pierre ne soude rien : elle doit seulement
toucher ce bloc ; sommets au 0,02 mm puis vraie intersection de triangles), chaque pièce
de métal a un volume positif et l'ensemble se fusionne en **un seul morceau** étanche, le nombre de griffes posé est celui annoncé, le corps n'a
aucune cassure (moins de 8° d'un pas de balayage au suivant, courbure en S comprise),
toucher une griffe ne sélectionne qu'elle ; chevalière (10 plateaux × creux, relief miroir,
pierre ; 5 corps × 10 plateaux), chaque motif de gravure réellement creusé, chaque police, pierres au détail sur le plateau, chacun des 68 éléments sur 4 corps, motifs et chatons déplacés et tournés. Quatre cas
volontairement faux doivent être détectés.

## Version Play Store (variantes `atelier` / `play`)

Dimension de variante `canal` (`build.gradle.kts`) :

| | `atelier` | `play` |
|---|---|---|
| applicationId | `fr.gemsofrod.cad` | `fr.gemsofrod.studio` |
| Nom | Studio CAO | Gems of Rod Studio |
| Distribution | APK `cad-latest` | bundle `.aab` (artefact `studio-play-aab` de `cad-apk.yml`), à déposer dans la Play Console |
| Accès réseau | aucun (copilote IA retiré le 09/12/2026) | aucun |
| Tarifs par défaut | grille Gems of Rod (`src/atelier/.../TariffDefaults.kt`) | vierges : chacun saisit les siens (la grille de la maison n'est jamais dans l'APK publique) |
| Studio Pro | toujours actif (`src/atelier/.../Store.kt`) | Google Play Billing 9.1.0 (`src/play/.../Store.kt`) |

**Version gratuite** (12/12/2026, demande de Sébastien : « donner l'envie de payer ») : objet `Free` (`Pro.kt`).
Ouverts : chevalière, pendentif, jonc, créole, boucles d'oreilles, collier ; 3 modèles (solitaire, halo, trilogie) ;
4 pierres (diamant, rubis, saphir, émeraude), 3 tailles (rond, ovale, poire), 5 corps, 4 sertis, les 3 premiers motifs et gravures de chaque famille. Création libre, Dessin
(et l'outil Dessiner de l'atelier), collier libre et le reste du catalogue sont montrés avec un cadenas « PRO » et
ouvrent l'écran Studio Pro (`Pro.ask`, `Pro.onLocked`). Un réglage déjà présent dans un projet n'est jamais retiré.
Tests : `FreeTierTest`.

**Mes tarifs** (`Tariffs` dans `Model.kt`, `TariffStore`, écran `TariffsScreen` dans `ui/Pro.kt`) :
or 18 ct (14 et 9 ct déduits du titre), platine, palladium, argent, serti central à griffes (3
tranches) et clos (2 tranches), pierre centrale et pierres d'accompagnement au carat (équivalent
diamant), serti par pierre d'accompagnement, perle de collier, montage d'un collier, forfait
impression/fonte/polissage, acompte et validité des devis. Champ vide = « à chiffrer ».

**Studio Pro** (`Pro.kt`, `ui/Pro.kt`) — gratuit : toutes les créations, rapport technique,
rendu avec filigrane (`Exports.watermark`), 3 projets. Pro : exports STL/3MF/OBJ et plans PDF,
rendu sans filigrane, vidéo 360°, projets et bibliothèque illimités, chiffrage avec ses tarifs.
Produits à créer dans la Play Console : abonnement `studio_pro` (forfaits de base `mensuel`
12,99 € et `annuel` 99,99 € avec offre d'essai de 7 jours) et produit unique `studio_pro_a_vie`
(249 €). Les prix affichés viennent de Google Play ; achats confirmés (acknowledge), signature
vérifiée si le secret `STUDIO_PLAY_LICENSE_KEY` (clé de licence de l'app) est fourni.

**Période de test (demande de Sébastien, 09/12/2026)** : `PRO_FREE: "true"` dans `cad-apk.yml`,
la version Play est entièrement gratuite, aucun écran d'achat. Passer à `"false"` pour faire payer.

Signature du bundle : clé d'importation de l'encyclopédie (secrets `ANDROID_KEYSTORE_BASE64`,
`ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`).

## Traduction (9 langues)

L'app parle français, anglais, espagnol, italien, allemand, portugais, russe, néerlandais et chinois
(langue du téléphone par défaut, anglais sinon ; sélecteur « 🌐 » sur l'accueil, l'app redémarre).

- Le texte français est la clé : `tr("Rang {0}", n)` dans le code (`I18n.kt`). Les traductions vivent dans
  `src/main/assets/i18n/<langue>.json` (clé française → texte), une clé absente retombe sur le français.
- Libellés du catalogue (`catalog.json` : `label`, `name`, `group`, `family`) traduits au chargement par `Catalog.parse`.
- Noms venus du moteur 3D (pièces touchées, contrôles, nomenclature) : `trName`, mot à mot autour de « · »,
  nombres remplacés par `{n}`.
- Nombres et dates au format de la langue (`I18n.locale`).
- `python3 scripts/i18n.py` compte les textes traduits par langue ; `--todo en` liste ce qui manque en JSON ;
  `--check` (lancé par `cad-apk.yml`) échoue s'il manque un texte ou si une traduction invente un `{n}`.
  **Tout nouveau texte de l'app se traduit dans les 8 fichiers dans la même PR.**
- Captures dans une autre langue : `--es lang en` (langue imposée sans toucher au choix enregistré).

## Commandes

```bash
cd android/cad/engine
npm ci            # dépendances du moteur
npm test          # contrôle de fabrication sur tout le catalogue
npm run build     # moteur → src/main/assets/engine (à commiter)
node scripts/fuzz.mjs 800 1          # banc d'essai au hasard : 800 bijoux, graine 1 (plantage, flottant, STL, pierre qui coupe, lenteur)
node scripts/replay.mjs cas.tsv      # rejoue des cas « étiquette<TAB>cfg JSON » sortis du banc d'essai
node scripts/repro.mjs '<cfg JSON>'  # un seul cas, en détail ; pieces.mjs : morceaux du STL et écarts
NODE_PATH=$(npm root -g) npm run thumbs   # vignettes (Playwright + Chromium)
node scripts/thumbs.mjs motifs,plateaux     # seulement certains catalogues
node scripts/fonts.mjs                      # polices de gravure (src/fonts.json)

cd android
./gradlew :cad:testDebugUnitTest :cad:assembleRelease
```

## Captures de l'app

Le workflow `cad-apk.yml` installe l'APK dans un émulateur (Pixel 6, API 34) et capture
chaque écran de démonstration : `adb shell am start -n fr.gemsofrod.cad/.MainActivity --es demo <nom>`
avec `<nom>` parmi `projets libre libre-catalogue libre-motif libre-composition chaton-ajoute chaton-railbas pierres selection courbure chevaliere-plateau chevaliere chevaliere-pierre chaton couronne corps decoration deplacer echelle trilogie mesurer rapport vues rendu export`
`--es lang fr` (langue des captures ; quelques écrans sont aussi pris en anglais, chinois, allemand, espagnol,
russe, italien, portugais et néerlandais, nommés `<langue>-<écran>.png`) (voir `.github/scripts/cad-screens.sh`). Les images sont poussées sur la branche `cad-screenshots`.

## Limites connues

- Le chiffrage reprend la grille tarifaire (cours du 13/09/2026, cours de l'or modifiable
  dans le Rapport) ; le pavé, l'impression et la fonte restent « à chiffrer ».
- Un chaton ajouté sur un corps à deux branches se pose à cheval sur les deux ; un motif y
  reçoit un petit pont sous lui qui relie les deux branches.
- La gravure en creux s'affiche dès que le moteur booléen (WASM) est chargé ; avant, elle
  apparaît comme un émail sombre affleurant. Le STL, lui, est toujours gravé.
- La briolette se monte en pendentif : dans une bague, elle est remplacée par la poire.

## Boucles pendantes (22/12/2026)

`cfg.drop = { back, hook, wire, tiers: [...] }`, construit par `engine/src/drop.js`, réglé dans `ui/Drop.kt`.
Un étage : `type` (pierre, perle, bille, motif, cadre, barrette, lustre), `d`, `cut`, `gem`, `setting`, `halo`,
`link` (anneau, chaine, tige) et `len` ; sous une barrette ou un lustre, `pattern` et `step` règlent les longueurs.
Le moteur renvoie `drop.tiers[]` (nombre, écart réel, largeur, hauteur) et `castPieces()` : une pièce à couler par étage.
Contrôles : `node scripts/parts.mjs test-drop.mjs` et `KIND=drop node scripts/fuzz.mjs 40 <graine>`.

## Contours d'oreille (22/12/2026)

Contours d'oreille (22/12/2026, « oui tu peux quand même tout ce que tu as dit » : grimpeur, ear jacket, manchette, chaîne traversante) : case **« Contours d'oreille »**, `cfg.climb` (`kind` grimpeur / jacket, `n`, `d`/`d2`, `grade`, `gap`, `bend`, `lean`, `turn`, `gem2`, `items{i}` = pièce posée à la main, `front` = puce d'un jacket, `len`, `lobe`, `post`, `hook`, `side`), moteur `engine/src/climb.js`, écrans `ui/Climb.kt`. Vrais chatons de la bague (`headGroup`) soudés sur un rail ; perle sur calotte et pivot au-dessus du rail, motif bombé rejoint par un pontet ; fil de maintien caché derrière la courbe ; **oreille gauche = miroir exact** (`side`). Le jacket est une pièce à part, enfilée sur la tige de la puce derrière le lobe, et descend tout seul s'il toucherait la puce. **Manchette sans trou** = créole `hoop.type: 'manchette'` (rangs côte à côte par `rows[].off`) ; **chaîne traversante** = pendante `drop.back: 'traversante'` (`rear`, `stick`). Bijou qui pend : la vue s'ouvre de face, jamais couchée (`cad.camera`, `flatJewel`). Tests `scripts/test-climb.mjs`, dans `npm test`.

## Rangs de pierres sur les bagues (22/12/2026)

Rangs de pierres sur les bagues et les joncs (22/12/2026, « après tu t'actives sur les bagues », d'après « Gems by Curve » de Drakon) : `cfg.rows[]` (jusqu'à 4 : `side`, `from`/`to` en degrés depuis le sommet, `off`, `d`/`d2`, `grade`, `count`, `gap`, `cut`, `gem`/`gem2`, `set`, `turn`), moteur `engine/src/rows.js`, panneau `StoneRowsPanel` (`ui/Rows.kt`, étape Pierres de décoration, ou en touchant une pierre du rang). Demi-tour, trois quarts, tour complet ; le corps s'élargit et s'épaissit de lui-même sous les pierres (0,45 mm de métal sous la pointe), le rang s'arrête au chaton, aux chatons ajoutés et aux motifs ; écart réel affiché. Avec des rangs, le pavé automatique ne se pose pas. Pas de rang sur les corps à brins croisés, facettés ou en tension (`NO_ROWS`, à garder identique dans `Rows.kt`). Trois corps de plus : **chevron** et **contour** (`wave`, hauteur du V ou du creux), **spirale** (`coils`, `coilGap`). Modèles : alliance tour complet, trois rangs, chevron pavé, spirale. Tests `scripts/test-rows.mjs` (580 bagues, dans `npm test`). Corps fendu : chaque branche rejoint le rail (ou le bas du mur d'un serti clos) à son vrai point et passe hors du pavillon — avant, elle visait un point moyen, à côté du rail d'une taille asymétrique ou dans la pierre en serti clos (`scripts/test-split.mjs`, 1 440 bagues).
**Bague ouverte et montages repris** (22/12/2026, « bague libre ») : corps `ouvert` (`cfg.open` : `gap` −14 à 16 mm, négatif = les bouts se croisent côte à côte ; `cross` décalage le long du doigt ; `ends` billes, arrondis, effilés ; `endD`), une pierre à chaque bout = un chaton ajouté qui porte `end` 0 ou 1 (l'ouverture s'élargit d'elle-même pour que les deux pierres ne se touchent pas), panneau `OpenRingPanel`, modèles « Ouverte, deux pierres » et « Ouverte, bouts croisés ». Rien ne se pose au-dessus du vide : rangs, motifs et chatons s'arrêtent avant l'ouverture. Montages corrigés pour toutes les tailles : **perle** posée au-dessus du corps sur une coupelle galbée, un pied et une tige collée (une perle de 8 mm entrait de 2,4 mm dans l'anneau, et son siège effaçait la tige du fichier de fonte) ; **cabochon et taille rose** : rail au-delà du bord et sous la pierre (comme sur l'oreille) ; **couronne** : sommets hors du contour, une grande pierre passait dans le rail. Motif **serpent** redessiné. Tests `scripts/test-open.mjs` (dans `npm test`) : bagues ouvertes, puis chaque taille × 4 diamètres × 4 sertis en pierre centrale et en chaton ajouté, et chaque motif, en un seul morceau à la fonte.

**Bracelets articulés** (22/12/2026, « bracelets », `engine/src/bracelet.js`) : `cfg.bracelet.type` `tennis` = rivière, un vrai chaton par maillon (`headGroup`), charnière à trois charnons et axe, 1 à 4 pierres répétées (`stones[] {cut, gem, d, turn, halo}`), `setting`, `prongs`, `gap` (0,08 à 6 mm, ajusté pour que le tour tombe juste), `grad` (dégradé vers les bouts), `count`, fermoir à cliquet boîte et languette ; `span` ≤ 300° = demi-rivière finie par une chaîne et un mousqueton. `gourmette` = chaîne à mailles réellement entrelacées et tendues (`chain` gourmette, figaro, forçat, trombone, marine ; `wire` 0,5 à 3 mm ; `layArc` trouve un nombre entier de mailles et ajuste leur taille), portant (`mid`) rien, une plaque à graver (`plateS` rect, ovale, barre), 1 à 9 pierres serties ou motifs (`count`, `spread` en degrés). Chaque pièce est coulée à part (`castPieces`, maillons identiques fusionnés une fois ; `userData.shells` = volumes séparés d'un maillage affiché d'un bloc, lus par `shellsOf`). App : `ui/Bracelet.kt` (`BRACE_MODELS`, `BraceInfo`, pièces au plan PDF). Aussi : le halo épouse le vrai rondiste aux coins (`haloRing`), un trou de dégagement qui trancherait une pièce fine est abandonné (`cutSeats`). Tests : `test-bracelet.mjs` (777 bracelets avec `FULL=1`, à lancer après toute modification du moteur de bracelets ; un sur quatre dans `npm test`), `KIND=bracelet` pour `fuzz.mjs`.

**Vitesse** (23/12/2026, demande de Sébastien : « attention à la lenteur ») : sans toucher à la finesse des maillages
(images avant/après identiques sur 53 bijoux). Toucher une pièce ne reconstruit plus le bijou, elle est seulement recolorée
(`paintPick`, `onlyView` dans `bridge.js` : 1 à 4 ms au lieu de 0,3 à 0,8 s) ; chatons gardés en mémoire (`KITS` dans
`heads.js`) et géométries indexées ; positions de maillons gardées (`PULLS`, `bracelet.js`) ; relief de l'oreille lu par
grille (`insideAt`, `ear.js`) ; compte des pierres d'une rivière cherché sur des cotes approchées puis posé exactement
(`rough`, `necklace.js`) ; ombres de l'oreille refaites seulement quand un bijou bouge ; **contrôle des liaisons** dans le
repère de chaque pièce, un arbre par géométrie et réponses gardées (`localBVH`, `contact`, `PAIRS` dans `ring.js`).
Pendentif : changer la pierre ou la vue ne le fait plus basculer (traîne de 11° au plus, `physics.js` ; saut de vue ignoré).
Rivière de grosses pierres : un maillon qui toucherait la peau au creux du cou est relevé (`bumps`, `hullOf`), test sur tous les points.
Toujours juger une optimisation sur la rivière et la gourmette : une géométrie plus légère peut bloquer le contrôle des liaisons.

**Boucle libre** (23/12/2026, demandes de Sébastien : « construire ma propre boucle d'oreille librement », « les 2 » départs, « ajouter une
oreille pour avoir une base de travail ») : case « Boucle libre » de l'accueil, au choix **attache déjà posée** ou **oreille nue**.
C'est l'oreille composée réduite à une seule boucle (`jewel: 'oreille'`, `cfg.ear.free`, un bijou `libre` et ses `chains`) ; moteur
`freeEarring` (`piercing.js`), écrans `ui/FreeEarring.kt`, étapes Attache / Éléments / Finitions. 6 attaches (`FREE_BACKS` : poussette,
disque, bille, crochet, dormeuse, sans), changeables à tout moment ; éléments pierre, bille, perle, motif, barrette, pampille et
**cadre** (`cadre`, 7 formes), posés où l'on veut même sous l'oreille, décollés de la peau (`z`), dupliqués, en miroir (`flip`) ; **soudé à**
(`to` : n° d'élément ou `attache`, sinon le plus proche ; `link: 'sans'` = aucun fil), « + Fil soudé » et « + Chaîne » en touchant deux
éléments. Une pièce qui ne tient à rien passe en rouge (`assembly().loose`). L'oreille se masque (`ear.hide`) et n'est ni pesée ni
exportée ; **la paire** (`ear.pair`, oui par défaut) : 2e boucle en miroir dans le fichier de fonte, le poids et le prix. Retirer un élément
retire ses chaînes et recale les numéros (`withoutEarEl`). Tests `scripts/test-free.mjs` (585 boucles, lancés par `npm test`).
Captures `boucle-libre*`.
**Attache d'une chaîne** (23/12/2026, retour de Sébastien sur la tige qui relie sa pierre à la chaîne : « j'aime pas trop cette
tige, j'aimerais pouvoir juste la sélectionner pour la rétrécir ») : l'anneau est soudé contre le vrai bord du métal (`hookUnder`,
`piercing.js`), sans tige, du côté où part la chaîne (`hookSides` ; vers le bas pour une chaîne qui pend ou deux trous à moins de
12 mm), au lieu de tourner avec la pierre au bout d'une tige partie du centre. Toucher l'anneau ou la tige ne choisit qu'elle
(`…:attache`, `selectEarHook`) : longueur 0 à 20 mm, tour de la pièce, Ø du fil (`hook: {len, a, w}` du bijou ou de l'élément,
`HookPanel`) ; outil Déplacer `earH:<trou>[:<i>]`, flèche dans l'axe de la tige. Toucher un élément d'une création libre n'allume
plus que lui. Capture `oreille-attache`.
Mouvement (`physics.js`) : contact avec la peau sans rebond (une breloque tremblait sans fin) et amortissement plus fort après 6 s :
tout est posé en une dizaine de secondes ; une chaîne qui pend du même endroit garde l'attache en bas.

**Doigt et chaînes** (23/12/2026, demande de Sébastien : « voir comment relier une chaîne entre deux parties ») : une chaîne ne se touchait qu'au millimètre près ; à côté du doigt, le bijou ou la chaîne visible le plus proche (20 points d'écran, `nearPart` dans `bridge.js`, champ `near` de `onPick`) est pris, sauf en « Percer ici » ; le bijou de départ passe en bleu avant de toucher l'arrivée. Démo filmée dans l'app avec un doigt et la voix : partie `oreille` de `cad-tuto.yml` (`.github/tuto`, release publique `cad-tuto`). **Cadrage** (23/12/2026, vu en filmant les démos) : ouvert avant que l'écran soit mis en page, le bijou restait minuscule ; `cad.camera` se cale sur la taille réelle de la vue et la dernière vue choisie (`preset0`) est recadrée quand cette taille change, tant que l'utilisateur n'a pas bougé la caméra.

**Affichage sûr** (23/12/2026, capture de Sébastien : bijou sélectionné, tige et fermoir vus à travers la peau) : certains téléphones perdent le tampon de profondeur quand la surface d'affichage est réallouée ; un simple toucher ne la réalloue plus, et `engine/src/screen.js` (`paint`, seul point de dessin) contrôle la profondeur sur un pixel et, si elle manque, dessine dans une cible à lui. **Rivières de collier et chatons de joaillerie** (23/12/2026, « colliers et collier libre », `layRiver`, `jewelHead` dans `engine/src/necklace.js`, chatons préparés par `engine/src/heads.js`) : montage de rang `riviere` = un vrai chaton par pierre, relié au suivant par deux anneaux soudés entrelacés (l'un à plat, l'autre debout) ; `rows[].stones[] {cut, gem, d, turn, halo, haloGem}` (1 à 4, répétées depuis le milieu), `setting`, `prongs`, `gap` (0,08 à 8 mm, élargi tout seul dans les courbes et au creux du cou), `grad`, `count`, `front` ; écart réel, nombre et maximum renvoyés à l'app ; deux rivières s'arrêtent là où les rangs se rejoignent sur la nuque. Cadre `joaillerie` (pièce centrale, pendentif serti, pierre posée sur la chaîne) = le chaton de la bague avec `setting`, `prongs`, `halo`, `haloGem` ; une grande pierre pivote sur sa bélière pour reposer sur la peau. App : `RiverRow`, `HeadPanel`, `NECK_MODELS` (`ui/Necklace.kt`), `StoneCard` partagé avec les bracelets. Corrigés au passage : **le cœur pendait pointe en haut** (colliers et oreille : demi-tour, `upCut`, et attache soudée dans le creux) ; griffes et montants tranchés par le siège des **grandes pierres à fond plat** (cabochon, rose ; bague comprise : le rail et le muret passent sous la pierre) , serti clos d'un dôme limité à 1 mm au-dessus du rondiste, sans vide ; branches d'un corps fendu soudées à la coupelle d'une perle; la gravité remettait à zéro la place des pièces à matrice fixe (`swing`). Tests `test-river.mjs` (222 cas, un sur trois par défaut, tous avec `FULL=1`) et `test-flat.mjs`. Captures `collier-m-riviere`, `collier-m-saphirs`, `collier-m-duo`, `collier-m-goutte`, `collier-m-solitaire`, `collier-libre-chatons`, `collier-riviere-rendu`, `collier-riviere-rapport`.

## Créoles (22/12/2026)

`cfg.hoop` → `engine/src/hoop.js` : courbe intérieure (ronde, ovale, goutte, carrée, trombone) échantillonnée à pas
constant, bande balayée dessus, fermoir (`huggie`, `infinie`, `dormeuse`, `tige`), rangs de pierres posés à la longueur
vraie de la face. `ring.hoop` renvoie nombre, maximum et écart réel de chaque rang, affichés sous les curseurs (`ui/Hoop.kt`).

À l'export, `ring.castPieces()` et `engine/src/cast.js` séparent les pièces qui bougent (partie avant, partie arrière,
breloque) : logement du fil et charnons percés avec 0,08 mm de jeu ; la charnière se monte avec un fil Ø 0,7 mm.

`node scripts/parts.mjs test-hoop.mjs` (créoles : liaisons, écarts, morceaux montée et à la fonte, charnière libre) et
`KIND=hoop node scripts/fuzz.mjs 60 1` (réglages au hasard).
