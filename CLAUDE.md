# Gems of Rod — Base de connaissance & Guide de l'agent IA

## L'entreprise

**Gems of Rod** est une maison française indépendante fondée en 2020, spécialisée dans la sélection, la vente et la valorisation de pierres précieuses, pierres fines, métaux précieux et bijoux d'exception. Basée en France, elle s'adresse à une clientèle de collectionneurs, investisseurs et amateurs de joaillerie fine.

**Contact principal :** gemsofrod@gmail.com  
**Site web :** gems-of-rod.fr  
**Instagram :** @gemsofrod  
**Slogan :** *"Pierres précieuses & bijoux d'exception"*  

---

## Catégories de produits

### Pierres précieuses
Les quatre grandes pierres précieuses : **diamant, rubis, émeraude, saphir**. Critères de sélection : origine, traitement, certification GIA/GUBELIN/GFCO, couleur (hue/tone/saturation), pureté (clarity), taille (cut).

### Pierres fines
Alexandrite, tanzanite, spinelle, tourmaline, topaze impériale, grenat démantoïde, kunzite, morganite, etc. Sélectionnées pour leur rareté et leur éclat.

### Métaux précieux
Or 18 carats (jaune, blanc, rose), platine, palladium. Achat/vente de lingots, pièces et recyclage joaillier.

### Bijoux
Bijoux sertis sur commande, créations partenaires joailliers. Bagues, colliers, pendentifs, boucles d'oreilles.

---

## Voix de marque & Ton

- **Registre :** Luxueux, authentique, expert, chaleureux mais formel
- **Langue :** Français en priorité, anglais pour les fournisseurs internationaux
- **Valeurs :** Rareté, authenticité, transparence, passion, expertise
- **À éviter :** Langage commercial agressif, fausses promesses, hyperboles vides

**Formules d'ouverture email :** "Madame, Monsieur," / "Cher [prénom]," (clients VIP)  
**Signature :** "Avec mes sincères salutations, / L'équipe Gems of Rod"

---

## Fournisseurs & Partenaires

### Types de fournisseurs
- **Lapidaires** : Taillent et polissent les pierres brutes
- **Négociants** : Achètent/vendent des pierres taillées en gros
- **Joailliers/Bijoutiers** : Créent des montages sur mesure
- **Mineurs/Exportateurs** : Fournissent des pierres brutes à la source

### Approche fournisseurs
- Toujours se présenter avec le nom de la société
- Préciser les volumes indicatifs pour obtenir des prix sérieux
- Demander certificats d'origine et fiches gemmologiques
- Négocier avec respect des délais et des cultures (Asie du Sud-Est, Afrique de l'Est, Amérique du Sud)

---

## Clients

### Segments
- **VIP** : Gros acheteurs (>5k€/an), contact direct, newsletter prioritaire
- **Réguliers** : 1-3 achats/an, newsletter mensuelle
- **Prospects** : Inscrits à la newsletter, pas encore acheteurs

### Communication clients
- Newsletter mensuelle avec nouvelles pierres et articles
- Email personnalisé pour les VIP sur les nouvelles acquisitions rares
- Propositions de bijoux sur mesure aux VIP

---

## Architecture de l'agent IA

### Fichiers principaux
```
agent/
├── main.py              # Point d'entrée CLI : python agent/main.py [commande]
├── agent.py             # Boucle agent avec Anthropic SDK (claude-opus-4-8)
├── config.py            # Configuration et chargement des données
├── tools/
│   ├── products.py      # Gestion des fiches produits
│   ├── instagram.py     # Création de posts Instagram
│   ├── suppliers.py     # Communications fournisseurs
│   ├── articles.py      # Articles site web
│   ├── newsletter.py    # Newsletters clients
│   └── email_tools.py   # Emails et récapitulatif journalier
└── knowledge/
    ├── company.json     # Infos société
    ├── products.json    # Catalogue produits
    ├── suppliers.json   # Base fournisseurs
    └── clients.json     # Base clients

data/
├── products/            # Fiches produits individuelles (JSON)
├── drafts/
│   ├── emails/          # Emails en attente d'envoi
│   ├── instagram/       # Posts Instagram prêts
│   ├── articles/        # Articles à valider
│   └── newsletters/     # Newsletters prêtes
└── logs/                # Journal des actions de l'agent
```

### Commandes disponibles
```bash
python agent/main.py run              # Lancement complet journalier
python agent/main.py products         # Gestion des fiches produits uniquement
python agent/main.py instagram        # Création de posts Instagram
python agent/main.py suppliers        # Communications fournisseurs
python agent/main.py articles         # Gestion articles web
python agent/main.py newsletter       # Création newsletter
python agent/main.py summary          # Envoi récapitulatif journalier
python agent/main.py ask "question"   # Poser une question précise à l'agent
```

---

## Workflow d'orchestration Claude Code

Quand l'agent Python génère du contenu (drafts), Claude Code doit ensuite :

### Envoi des emails (Gmail MCP)
1. Lire les fichiers dans `data/drafts/emails/`
2. Utiliser `mcp__Gmail__create_draft` pour créer des brouillons Gmail
3. Pour les récapitulatifs journaliers, envoyer directement à gemsofrod@gmail.com

### Posts Instagram (Canva MCP)
1. Lire les briefs dans `data/drafts/instagram/`
2. Utiliser `mcp__Canva__search-brand-templates` pour trouver des templates adaptés
3. Utiliser `mcp__Canva__generate-design` ou `mcp__Canva__create-design-from-brand-template`
4. Exporter le visuel avec `mcp__Canva__export-design`

### Articles web (Google Drive MCP)
1. Lire les articles dans `data/drafts/articles/`
2. Utiliser `mcp__Google_Drive__create_file` pour sauvegarder dans Drive
3. Partager le lien pour validation

### Newsletters
1. Lire dans `data/drafts/newsletters/`
2. Créer un brouillon Gmail avec `mcp__Gmail__create_draft`

---

## Règles de l'agent

1. **Toujours logger** chaque action dans `data/logs/`
2. **Jamais envoyer** d'email sans sauvegarder le brouillon d'abord
3. **Proposer** les articles, ne pas les publier directement
4. **Poser des questions** à l'utilisateur pour les décisions importantes
5. **Récapitulatif journalier** : toujours en fin de session
6. **Ton luxueux** dans toutes les communications

---

## Routines automatiques (planifiées)

Les routines s'exécutent automatiquement selon le planning ci-dessous. Chaque routine :
1. Lance l'agent Python correspondant
2. Traite les drafts générés via les MCP (Gmail, Canva, Google Drive)
3. Crée des **brouillons** — jamais d'envoi automatique sans validation

### Planning hebdomadaire

| Routine | Jours | Heure | Commande agent |
|---|---|---|---|
| Instagram | Lun / Mer / Ven | 9h03 | `python agent/main.py instagram` |
| Fournisseurs | Mardi | 9h07 | `python agent/main.py suppliers` |
| Articles web | Mercredi | 10h05 | `python agent/main.py articles` |
| Fiches produits | Jeudi | 9h05 | `python agent/main.py products` |
| Newsletter | 1er du mois | 8h05 | `python agent/main.py newsletter` |
| Récapitulatif | Lun–Ven | 18h03 | `python agent/main.py summary` |

### Ce que chaque routine produit

**Instagram (Lun/Mer/Ven 9h03)**
- Génère 2+ posts via `instagram` agent
- Crée les visuels sur Canva (`mcp__Canva__*`)
- Envoie un brouillon Gmail de récapitulatif avec liens Canva

**Fournisseurs (Mar 9h07)**
- Génère les emails fournisseurs (demandes de prix, relances, devis)
- Crée des brouillons Gmail (`mcp__Gmail__create_draft`) — prêts à l'envoi
- NE PAS envoyer sans validation

**Articles web (Mer 10h05)**
- Propose 1 article de blog gemmologique
- Sauvegarde dans Google Drive (`mcp__Google_Drive__create_file`)
- Envoie un brouillon Gmail avec le lien Drive pour validation

**Fiches produits (Jeu 9h05)**
- Enrichit et met à jour les fiches produits existantes
- Crée les nouvelles fiches si nécessaire
- Envoie un brouillon Gmail de synthèse

**Newsletter (1er du mois 8h05)**
- Génère la newsletter mensuelle HTML
- Crée un brouillon Gmail avec le contenu HTML
- Attendre la validation avant envoi à la liste clients

**Récapitulatif journalier (Lun–Ven 18h03)**
- Synthèse de toutes les actions de la journée
- Questions en attente de réponse
- Prochaines étapes suggérées
- Brouillon Gmail envoyé à gemsofrod@gmail.com

### Fichiers de configuration des routines
Les routines durables sont stockées dans `.claude/scheduled_tasks.json` et survivent aux redémarrages de session.

---

## Application Android — Encyclopédie « Gems of Rod »

Contenu éditorial (fiches Info.kt : `RochesMeresInfo`, `LapidaireInfo`, `GemGlossary`, etc.) dans `android/app/src/main/java/fr/gemsofrod/encyclopedie/data/` et `android/app/src/commonMain/kotlin/fr/gemsofrod/encyclopedie/data/`.

**Règle de traduction — automatique, sans qu'on ait à le redemander :** toute nouvelle section, fiche ou terme de glossaire ajouté à l'encyclopédie doit être traduit dans les **9 langues de l'app** (fr, en, es, it, de, pt, ru, nl, zh) avant d'être livré, dans la même PR que l'ajout — jamais laissé français uniquement par défaut. Exception : si une section est explicitement livrée français-only à la demande de l'utilisateur (ex. pour valider le contenu avant d'investir dans la traduction), le dire clairement et proposer la traduction dans un message séparé ensuite.

Pour traduire un nouveau contenu :
1. Repérer le bloc `private val fr = ...Page(...)` et les 8 autres blocs de langue existants dans le même fichier/objet.
2. Ajouter le nouveau contenu au même index/position dans chacun des 8 autres blocs (l'ordre suit celui du français, pas un ré-alphabétisation par langue — voir `GemGlossary.kt`).
3. Réutiliser la terminologie déjà employée ailleurs dans le même fichier pour cette langue (ex. comment « meule », « cabochon », « facettage » sont déjà traduits) plutôt que d'introduire une variante.
4. Vérifier l'équilibre des parenthèses/accolades et le nombre d'entrées par langue après édition (ex. `grep -c` sur le nom de la classe de données) avant de committer.

---

**Signal d'âge Google Play (30/11/2026, v10.06) :** `AgeSignalsCheck` (appelé dans `MainActivity.onCreate`) demande le signal d'âge via l'API Play Age Signals (`com.google.android.play:age-signals`) pour les lois de Californie (AB 1043) et du Brésil (ECA Digital) en vigueur en 2027 — seulement si Play renvoie `MANDATORY_SHARING`, réponse jamais conservée ni envoyée, tout échec ignoré. Ne pas s'en servir pour autre chose sans revoir la fiche « Sécurité des données ».

---

**Animations 3D et composants communs (22/12/2026, v10.07, demande de Sébastien : « des animations 3D au niveau des cartes », relecture complète, qualité et design) :** toute carte touchable passe par `GemCard` (inclinaison sous le doigt, entrée en cascade, bascule aux bords — `ui/motion/Motion3D.kt`), toute barre de titre par `GemTopBar`, tout menu par `MenuCard`, les fiches par `FicheComponents.kt` (`FicheRow`, `RareteBadge`, `CatalogPhotoGallery`) : ne pas recopier ces éléments dans un écran. `RotatingGem` affiche une pierre qui tourne dans la couleur d'une `GemColorCategory` à partir de `drawable-nodpi/gem3d_rotation.webp` (45 images du brillant sur un huitième de tour, calculées en gris par `FacetRenderer`, teintées à l'affichage). Tout effet doit respecter `LocalMotion3D` (réglage « Animations 3D » de l'écran Thème et accessibilité du téléphone). Palettes : les deux thèmes définissent tous les rôles Material (sinon rose/violet par défaut) ; en thème clair l'accent est `GorBronze`, l'or clair étant illisible sur parchemin. Photos : `rememberSampledDrawablePainter` décode hors du fil d'affichage (`PhotoCache`). Listes enregistrées : `readJsonList` / `writeJsonList` (fiche par fiche, copie de secours). Nombres saisis ou importés : `toDecimalOrNull()`. Fichiers partagés : `shareGeneratedFile` ; liens : `openWebLink`. **Aucun nom coupé dans une carte** (22/12/2026, exigence de Sébastien, « Hypersthèn-e » sur son téléphone aux textes agrandis) : tout nom ou titre passe par `WholeWordText` (rétrécit au lieu de couper un mot), pas de hauteur fixe qui tronque une description ; vérifier les écrans avec les textes agrandis (test `noNameIsEverSplit`, captures `18_grands_textes_*`). Tests de captures : toujours `prepareScreenCapture()` avant d'ouvrir l'activité (sinon la pierre qui tourne bloque Robolectric), puis `settle()` ; écrans au repos par `motion-screenshots.yml` (branche `motion-screenshots`), animations réelles filmées dans un émulateur par `encyclopedie-emulator.yml` (branche `encyclopedie-emulator`).

**Symboles et globe** (22/12/2026, demande de Sébastien : signes ♏ devant les noms, glisser vers la carte suivante, icônes des chakras et bienfaits, « un truc sympa » pour les pays) : `SectionMedallion` dessine le signe du zodiaque (tracé, jamais un emoji), le lotus du chakra, l'icône du bienfait ou la pierre du mois — toute nouvelle rubrique doit y avoir son symbole ; `SectionPagerScreen` fait glisser d'une rubrique à la suivante (`MedallionCarousel` en tête pour la lithothérapie, `PagerGlobe` pour les pays). `WorldGlobe.kt` : globe 3D hors-ligne (pays d'origine en or, tourne au doigt, toucher un pays l'ouvre) et `CountryMedallion` (silhouette) ; contours `assets/world/outlines.txt` produits par `android/app/scripts/world_outlines.py` à partir de Natural Earth (paquet npm `world-atlas`), rubriques de liste par `SectionRow` (nombre de gemmes sous le nom quand les textes sont agrandis), emplacements dans `OriginPlaces` (toute nouvelle origine du catalogue doit y être ajoutée, contrôlé par `WorldOutlinesTest`). Suite (« Fais tout ») : **Ma pierre de naissance** (`BirthStoneScreen`, accueil ; jour et mois seulement, rien n'est enregistré ni envoyé ; image à partager `BirthCardImage`, entièrement dessinée — jamais de photo du catalogue dans une image partagée, leur licence exige un crédit), **gisements** (`MiningSites`, repères sur `PagerGlobe` et filtres par gisement ; position à ~30 km près, `GlobeAndBirthTest` vérifie qu'ils tombent dans leur pays et ont des gemmes), **comparaison** avec les deux pierres en 3D, **écrin** de velours pour les favoris (`JewelBox`), jeu **Tour du monde des gemmes** (`GlobeGame` + `GlobeGameScreen`, 8 pierres, 2 essais, succès `globe_first` et `globe_perfect`).

**Protection du code** (22/12/2026, demande de Sébastien) : version publiée brouillée par R8 (`proguard-rules.pro` : classes regroupées sans nom, fichiers sources effacés) et testée telle quelle dans l'émulateur (`encyclopedie-emulator.yml` construit la version release) ; `LICENSE.md` = tous droits réservés. Jamais de clé, de secret ni de donnée réelle dans le dépôt, et jamais de code poussé dans `gems-of-rod`. **Passage en privé fait** (22/12/2026, accord de Sébastien ; étapes dans `DEPOT_PRIVE.md`) : le code vit dans `gems-of-rod-code` (privé), le `gems-of-rod` public garde les mêmes adresses pour les pages et les APK. `docs/` y est recopié par `site-public.yml` à partir d'une liste blanche (`.github/scripts/site-public.sh`) : toute nouvelle page publique doit y être ajoutée. Dépôt privé = minutes de compilation comptées, les workflows s'allègent seuls. **Repassé en public le 23/12/2026** (décision de Sébastien : minutes de compilation épuisées) : `gems-of-rod-code` est public, compilations gratuites ; les deux dépôts et les adresses restent en place, le code va toujours dans `gems-of-rod-code` seulement. Tout ce qui est poussé est donc visible de tous, fichiers des compilations compris.

---

**Compositeur de bague — rendu 3D (14/11/2026) :** la bague est modélisée en vraie 3D par le moteur embarqué `android/ring3d` (three.js, sans réseau), affichée par `Ring3DView` (WebView) dans le compositeur et dans la fiche « Simuler la bague » (4 vues cotées → PDF A4 paysage). Après toute modification de `android/ring3d/src`, reconstruire `app/src/androidMain/assets/ring3d/ring3d.js` (`npm install && npm run build`) et le committer ; garder les contours de taille identiques à `RingStoneGeometry.kt`. Repli automatique sur l'aperçu 2D si WebGL est indisponible.

---

**Atelier de facettage (16-17/11/2026) :** entrée du menu principal (`FacetAtelierScreen`) : bibliothèque (tailles de départ « Brillant rond » et « Coussin Gems of Rod », « Mes tailles », nouvelle taille), puis conception. Une taille part d'un **cube brut** (demande de Sébastien) découpé passe par passe ; chaque passe a un angle, des index (roue 64/72/80/96/120, symétrie + miroir ou index libres) et une règle (`FacetRule` : au centre, largeur, niveler le rondiste, fixer le rondiste, point de rencontre, table %, profondeur au curseur) ; les instructions s'écrivent toutes seules ; outils Modifier / Monter / Descendre / Masquer / Couper. Moteur `FacetDesign.kt` (commonMain) : proportions mesurées depuis la référence du rondiste, alertes par passe (`TierIssue`) ; tests `FacetGeometryTest` (Euler, convexité, angles et index mesurés, symétrie, volume recoupé par comptage de points, poids ≈ formule des laboratoires). 3D par `window.ring.setStone` (faces brutes dépolies, passe en cours en or). Captures de l'app compilée : workflow `facet-screenshots.yml` (`FacetAtelierScreenshotTest`). Sébastien veut que ce soit irréprochable : tester, retester et lui envoyer des captures à chaque étape. Rendu réaliste (étape 2, v10.04) : bouton « Rendu » → `FacetRenderScreen`, moteur `FacetRender.kt` (commonMain, lancer de rayons : Snell, Fresnel, réflexion totale, dispersion RVB, absorption Beer-Lambert ; réglages IR, dispersion, teinte, saturation, clarté, densité, inclinaison, éclairage studio/soleil/doux ; aperçu rapide puis image fine calculée en bandes parallèles ; studio sombre à boîtes à lumière, petites lampes pour le feu, observateur au zénith ; « lumière rendue » = lumière qui ressort à moins de 60° de la verticale) ; liste déroulante de 49 pierres facettables (`FacetMaterial` : IR, densité, dispersion et couleur, réglés automatiquement, `FacetMaterialMenu`) ; tests `FacetRenderTest` (Snell, angle critique, Fresnel 17,2 %, conservation de l'énergie, la couleur ne fait qu'absorber, pavillon sous l'angle critique qui fuit, diamant au maximum près du pavillon idéal, constantes des pierres). Vidéo explicative (v10.05, demande de Sébastien : « curseurs en mouvement, boutons, onglets, rendu ») : petit bouton « Démo » en haut de la bibliothèque → `FacetDemoScreen` (VideoView en boucle, `res/raw/facet_demo.mp4`, sans son ; sous-titre du passage en cours affiché sous la vidéo dans la langue de l'app, `CHAPTERS_MS` en phase avec le test). La vidéo est l'app elle-même filmée image par image par `FacetDemoVideoTest` (Robolectric, 12 images/s, doigt dessiné par-dessus, lancé seulement avec FACET_VIDEO=1) et assemblée par le workflow `facet-demo-video.yml` (branche `facet-video`), puis copiée dans res/raw. Fiche de taille PDF, machine, angles, carte ASET et mise en place dans le brut : voir ci-dessous.

**Atelier professionnel** (22/12/2026, v10.09, demandes de Sébastien : « vraiment pour les professionnels qui vont utiliser sur de vraies pierres après », « garder vraiment la partie design libre et non un jeu » — jamais de score ni d'étape imposée) : `FacetProScreen` (depuis une taille ou la carte Lapidaire) : machine à facetter en 3D avec décalage du rapporteur, angles (marge sous l'angle critique, courbe de fuite), carte ASET, pierre dans son brut ; calculs dans `FacetPro.kt` (testés contre un tirage de rayons indépendant), fiche A4 `FacetSheetPdf.kt`. Moteur WebGL `android/ring3d/src/gemlab.js` + `gem.js` (lancer de rayons sur la carte graphique ; `npm run build` produit `gemlab.js` et `ring3d.js`). **Rendu réaliste piloté au doigt, sans aucun curseur** : pierre roulée sous le doigt, deux doigts pour zoomer, double toucher pour la remettre de face, palette de couleur, valeurs à toucher ; `FacetRenderer` ne sert plus que de repli sans WebGL, aux captures et au pourcentage de lumière rendue. **Pierres à plusieurs couleurs** (`FacetZones.kt`, même calcul dans `gem.js`) : amétrine, tourmalines bi, tricolore et melon d'eau, saphir bicolore, ou n'importe quelle pierre à 2 ou 3 couleurs (côte à côte, cœur et écorce, de la table à la pointe) ; l'absorption se cumule zone par zone le long de chaque rayon, jamais de couleur peinte ; plan à piloter au doigt `FacetZoneMap` ; gardées avec la taille par un bouton (`FacetDesign.look`). Taille de départ « Rectangle à degrés » pour ces pierres (une taille ronde mélange les couleurs). **Conception : tout se règle en haut** (`WheelRuler` : la barre d'index se glisse au doigt, la passe tourne en direct ; symétrie et miroir commandent la passe en cours) — ne pas remettre ces réglages dans le panneau de coupe ; un seul bouton « Libre » y ouvre la saisie des index, pour recopier un diagramme existant. Le moteur règle sa finesse sur le temps mesuré et ne met jamais deux images en attente (sinon « l'application ne répond pas » sur un appareil lent). **« Mes tailles » ne reçoit que des tailles réalisées** : une taille de départ seulement ouverte n'y entre pas (`FacetPresets.isUntouched`).

**Animations explicatives des articles** (23/12/2026, v10.10, demande de Sébastien : « sur les articles j'aimerais des animations explicatives », « fais ça dans tous les articles ») : 58 scènes dans `commonMain/.../scene` (roches, cristaux, formation, traitements, instruments, atelier/diamant/achat/couleur/lithothérapie, météorites, fossiles, coquillages), dessinées en Kotlin pur (`ScenePen`, cadre 360 × 210, aucune image ni réseau) et jouées par `ArticleAnimation` : lecture à l'écran seulement, glisser = avancer ou rembobiner, toucher = pause, une barre par étape ; animations coupées = fin de chaque étape, à parcourir. Légendes dans `ArticleSceneTexts*.kt`, une ligne par scène et par langue (contrôlé par `ArticleScenesTest`). **Toute nouvelle fiche d'article doit avoir sa scène et ses légendes** (`ArticleScenesCountTest`). La science doit être juste (angle critique, poussée d'Archimède, densité…) : relire chaque étape image par image avant de livrer. Peu de dégradés par image (≤ 26), **jamais plus de 3 couleurs par dégradé** (un fond à 4 couleurs arrêtait net le simulateur, contrôlé par `ArticleScenesTest`). Matières communes à réutiliser, jamais d'aplat nu (v10.12, « make visual look better ») : pierres `brilliant` / `sideGem` / `prism` / `facetedGrain` / `octahedron` / `dome` avec `shadow`, métal `metalBar` (`SceneGems.kt`), décors `rockTexture`, `lavaCore`, `duskDetails`, `seaLight`, `sandTexture`, `boulder` (bloc de roche ou de métal en volume, `SceneNature.kt`) ; coins assombris ajoutés à toutes par `ArticleScene.draw`. Captures : `ArticleScreenshotTest` (workflow `motion-screenshots`), simulateur : parcours `articles`.

**Carte des lieux** (27/12/2026, v10.13, liste de 261 lieux fournie par Sébastien) : Gemmologie → « Carte des lieux » (`WorldPlacesScreen`, globe `PlacesGlobe`) : 213 mines, 22 centres de taille, 26 laboratoires, chacun à ouvrir dans Google Maps ou à copier. Données dans `WorldPlacesData.kt` (une ligne par lieu, format en tête de fichier), pierres citées et leurs 9 langues dans `PlaceStones` (fiche ou famille ouverte au toucher), pays dans `OriginPlaces` et `LabelLocalization`. Contrôlé par `WorldPlacesTest` (point dans son pays, traductions, fiches existantes). Point d'un laboratoire = quartier approché, c'est l'adresse qui compte. Simulateur : parcours `lieux`.

**Catalogue à 256 pierres** (02/01/2027, v10.14, demande de Sébastien : « les pierres qui n'y sont pas comme la colombianite, carmeltazite ») : 49 fiches de plus, comparées à la liste de Gemdat (ses 625 noms comptent synonymes, variétés de couleur et noms de commerce : ne pas viser ce chiffre). Une nouvelle pierre demande, dans la même PR : `GemsRepository`, `GemDiagnostics` (valeurs d'`AnalysisVocabulary`), `LithoGuideData` (eau, soleil, élixir et précautions en accord avec le texte), les 8 `GemTranslations*`, un `GemDetailsLotNN` (9 langues), la famille et le pays dans `LabelLocalization`, l'origine dans `OriginPlaces` — tout est contrôlé par `CatalogueCompletTest`. Honnêteté : colombianite = obsidienne longtemps vendue comme tectite, zincite « de Pologne » = cristal de four, pierres au plomb ou radioactives signalées. Photos libres, choisies à l'œil (v10.15) : 1) ajouter la pierre dans `scripts/fetch_gem_images.py` ; 2) workflow `fetch-gem-images.yml` avec `gems` et la case `candidates` → jusqu'à 14 vignettes par pierre sur la branche `gem-photo-candidates` ; 3) **regarder chaque photo**, noter les titres retenus (`BRUTE` / `FACETTEE`) dans `scripts/gem_photo_picks.json` — un créneau omis retire la photo existante ; 4) relancer le même workflow sans la case, puis regarder le résultat. Téléchargements espacés exprès (Wikimedia bloque sinon). **Aucune personne ni aucun visage sur une photo** (02/01/2027, exigence de Sébastien), même au fond, dans un reflet ou gravé sur un camée : vérifier en grand, recadrer ou remplacer, et noter « (photo recadrée) » dans le crédit si la licence l'exige.

**Étiquettes « NOUVEAU »** (02/01/2027, v10.14, demande de Sébastien : « que les nouveautés soient inscrites jusqu'au clic dessus ; une fois rentré dedans elles ne s'affichent plus ») : `NewsRepository` (gardé sur le téléphone) et `NewBadge(newsKey)`. À chaque version, y ajouter les pierres (`newGems`) et écrans nouveaux avec leur `versionCode` ; l'étiquette tombe à l'ouverture, quel que soit le chemin (`NewsSeenTracker` dans `GemsNavGraph`, fiche de pierre). Rien n'est « nouveau » pour une première installation. Ne jamais poser d'étiquette fixe. Tests `NewsRepositoryTest` et `newBadgesLeaveOnceOpened`.

**Quiz** (22/12/2026, « ici c'est un ovale et non marquise ») : contours des tailles corrects et à leurs vraies proportions (`RingStoneGeometry`, `RingOutlineTest`), sertissages dessinés comme ils existent (`RingSertissagePreview`), et jamais deux bonnes réponses (`QuizEngineTest` : couleurs citées dans la fiche, familles parentes, sertis à grains).

---

## Assistant vocal Gmail (usage personnel de Sébastien)

Application distincte de l'agent Python et de l'app encyclopédie : un service
qui lit, classe et agit sur `gemsofrod@gmail.com`, piloté à la voix depuis le
téléphone. Deux parties, indépendantes du reste du dépôt :

- `backend/` — service FastAPI avec sa propre connexion Gmail (OAuth, scope
  `gmail.modify`) et des appels à l'API Anthropic pour classer les emails et
  répondre aux commandes vocales. Voir `backend/README.md` pour
  l'installation, l'autorisation OAuth et les endpoints.
- `android/assistant` — module Android séparé (pas publié sur le Play Store),
  application Kotlin/Compose distincte de `android/app` (l'encyclopédie).
  Voix uniquement via les moteurs gratuits du téléphone (reconnaissance
  vocale Android + `TextToSpeech`), pas de service cloud payant pour la
  voix elle-même. Depuis le 22/09/2026 (demande explicite de Sébastien :
  app autonome sans serveur, connexion Gmail demandée directement par
  l'app), ce module **ne dépend plus de `backend/`** — toute la logique
  qui y vivait (Gmail, Saphir, tri automatique, grille tarifaire) a été
  portée en Kotlin à l'intérieur du module lui-même ; seul l'appel à
  l'API Anthropic reste un service payant à l'usage. Voir
  `android/assistant/README.md` pour la configuration OAuth requise et un
  avertissement important : ce portage n'a pas pu être compilé ni testé
  avant livraison (SDK Android indisponible dans l'environnement où il a
  été écrit) — une première compilation dans Android Studio est le
  prochain pas nécessaire, `backend/` reste inchangé et fonctionnel
  pendant ce temps si besoin.

Autonomie de l'assistant (ne pas assouplir sans demande explicite de
Sébastien — dernière extension demandée le 15/09/2026, voir historique) :
- Newsletters et publicités : **désabonnement automatique** (via l'en-tête
  Gmail `List-Unsubscribe`, best-effort — certains expéditeurs exigent une
  confirmation manuelle que l'automatisation ne peut pas franchir) puis
  **suppression** (corbeille, récupérable 30 jours comme dans Gmail — jamais
  un simple archivage pour ces emails-là).
- Notifications légitimes d'un service réellement utilisé (confirmation de
  commande, accusé administratif) qui ne sont pas des newsletters/pubs :
  tri, étiquetage, archivage automatique — jamais supprimées.
- Réponses courtes et récurrentes (accusé de réception, disponibilité,
  question déjà couverte par les infos connues de la maison) d'un contact
  non-VIP : réponse générée dans le ton de la maison et **envoyée
  automatiquement**.
- Tout le reste — **y compris une demande de devis et une prise de
  rendez-vous** — plus le prix, la négociation, un client VIP, une
  réclamation, ou tout email ambigu : réponse seulement *proposée*, jamais
  envoyée sans validation vocale ou manuelle de Sébastien.

Le pipeline de release Play Store (`android-release.yml`) est scopé à
`:app` uniquement — `:assistant` n'y participe jamais, même si les deux
modules cohabitent dans `android/`.

### Grille tarifaire complète (mémorisée par Saphir)

Grille complète (taille lapidaire par catégorie de pierre et poids, tailles
spéciales, prestations annexes, sertissage, cours des métaux précieux)
fournie par Sébastien le 20/09/2026, remplaçant le texte de conditions de
service plus court utilisé jusque-là. Vit dans un seul endroit,
`pricing.TARIFF_REFERENCE` (`backend/app/pricing.py`), importé à la fois par
`voice_agent._SYSTEM_PROMPT` (réponses à l'oral) et `classifier._SYSTEM_PROMPT`
(chiffrage indicatif dans les brouillons de réponse aux demandes de devis
entrantes) — modifier uniquement ce fichier si les tarifs changent, les deux
prompts se mettent à jour automatiquement. La clause de risque de casse est
une formulation contractuelle à reproduire fidèlement, jamais à paraphraser.

Ceci reste de l'information et un chiffrage *indicatif* que Saphir peut
partager ou proposer directement (à l'oral, ou dans un `suggested_reply` de
triage) — un chiffrage final ou un engagement de prix envoyé à un client
reste soumis à la règle d'autonomie ci-dessus (jamais décidé ou envoyé seule,
toujours via `list_pending_confirmations`/validation de Sébastien).

### Lecture des pièces jointes PDF (mémorisée par Saphir)

Fonctionnalité ajoutée le 21/09/2026 à la demande de Sébastien : Saphir peut
ouvrir une pièce jointe PDF d'un email (ex. un devis reçu d'un fournisseur,
une fiche technique) via l'outil `read_pdf_attachment`
(`backend/app/voice_agent.py`, extraction de texte dans
`backend/app/pdf_reader.py`). Le PDF original est en même temps affiché tel
quel dans le fil de discussion du client web (`backend/static/index.html`,
`renderDocumentCard` — servi par `GET /api/attachment/{message_id}/{attachment_id}`
dans `main.py`), pour que Sébastien le lise lui-même en parallèle, y compris
quand l'extraction de texte échoue (document scanné, PDF abîmé).

Cas d'usage typique : un fournisseur envoie un devis en PDF, Sébastien
demande à Saphir de le lire puis de « refaire un devis à son nom avec ses
tarifs et ses marges ». Saphir peut lire le PDF et proposer un chiffrage en
s'appuyant sur la grille tarifaire ci-dessus, mais reste soumise à la même
règle d'autonomie que toute demande de devis : elle rédige la réponse avec
`create_draft` (jamais `send_reply`) pour que Sébastien la relise avant
envoi, même si sa demande orale semblait explicite — un prix engagé se
relit toujours avant de partir.

### Devis fournisseur → devis client, avec marge (mémorisé par Saphir)

Fonctionnalité ajoutée le 21/09/2026, précisant le cas d'usage ci-dessus : un
devis fournisseur reçu en PDF correspond généralement à une demande de devis
qu'un client a faite à Sébastien au préalable. Décisions prises avec
Sébastien pour ce workflow (voir `voice_agent._SYSTEM_PROMPT` et
`pricing.SUPPLIER_MARGIN_PERCENT` / `pricing.QUOTE_VALIDITY_DAYS`) :

- **Mise en lien** : recherche automatique + confirmation. Saphir cherche
  avec `search_emails` l'email client dont la demande correspond
  probablement (type de pierre, poids, période), le lit avec `get_email`,
  puis annonce son meilleur candidat à Sébastien à l'oral et attend sa
  confirmation avant de continuer — jamais de lien assumé sans validation.
  S'il n'y a pas de candidat plausible, elle demande directement à
  Sébastien à quel email ça correspond.
- **Marge** : pourcentage fixe sur le coût fournisseur —
  `pricing.SUPPLIER_MARGIN_PERCENT` (30 % actuellement). Prix client = coût
  fournisseur du PDF majoré de ce pourcentage. Ne pas confondre avec la
  grille tarifaire elle-même (utilisée quand il n'y a pas de coût
  fournisseur à majorer, ex. une demande directe d'un client).
- **Acompte = validation de commande** : tout devis client (grille tarifaire
  ou calcul avec marge) doit explicitement mentionner que l'acompte de 30 %
  est requis à la commande et que son versement par le client vaut
  validation et confirmation ferme de cette commande — formulé dans
  `pricing.TARIFF_REFERENCE` (section Conditions générales) et rappelé
  explicitement dans le prompt système.
- **Durée de validité** : chaque devis doit mentionner sa validité de
  `pricing.QUOTE_VALIDITY_DAYS` jours (15 actuellement) à compter de son
  émission, le cours des métaux précieux pouvant varier entre-temps.

Ce workflow reste entièrement porté par les outils déjà existants
(`search_emails`, `get_email`, `read_pdf_attachment`, `create_draft`) et le
prompt système — aucun nouvel outil backend n'a été nécessaire.

### Pistes d'évolution envisagées (non prioritaires)

Idées avancées par Saphir elle-même le 20/09/2026 en réponse à une question
de Sébastien sur la suite ; aucune n'est indispensable à l'usage actuel,
à construire seulement si Sébastien le redemande explicitement :

- **Agenda** : lire les disponibilités et poser un créneau (Google Calendar),
  pour boucler une demande de rendez-vous détectée dans un email au lieu de
  s'arrêter à mi-chemin.
- **Carnet de contacts** : base des clients importants, fournisseurs et
  partenaires, pour reconnaître un expéditeur sensible sans que Sébastien
  ait à le repréciser à chaque fois, et ajuster le ton en conséquence.
- ~~Accès à la grille tarifaire~~ : fait le 20/09/2026, voir la section
  "Grille tarifaire complète" ci-dessus.
- **Mémoire des préférences de rédaction** : formules habituelles, signature,
  ton différent pour un client fidèle vs un prospect, pour des brouillons
  plus proches du style de Sébastien.

---

## Gems of Rod Gestion — app Android de gestion (usage interne)

Module `android/gestion` (`:gestion`), APK distribuée hors Play Store (comme
`:assistant`, jamais dans `android-release.yml`) : commandes clients, stock,
clients et tableau de bord avec graphiques dessinés en Compose (sans
bibliothèque de graphiques). Demandée le 03/10/2026 par Sébastien,
« minimaliste et simple » ; refondue le même jour au style d'une maquette
fintech fournie par Sébastien (cartes blanches, violet, panneau marine,
suivi des paiements : échéances, retards, délai de paiement) ; le 04/10/2026,
style rendu « plus luxueux, couleurs moins agressives » à sa demande : ivoire,
or champagne, onyx, titres et montants en police à empattements, courbes
fines dorées ; chaque carte de l'Aperçu s'ouvre sur une page de détail
(`InsightScreen`) ; plus de blanc par défaut à sa demande (04/10/2026) :
thème « Rubis nuit » (bordeaux profond, cartes vieux rose foncé, or) et menu
⋮ → Thème pour en changer (Onyx, Émeraude, Saphir, Champagne, Ivoire ;
`AppTheme` dans `ui/Theme.kt`, `Palette` lit le thème choisi — ne jamais
figer une couleur de `Palette` dans une valeur calculée une fois). Segments clients calculés sur 12 mois (règles de
Sébastien) : VIP dès 500 € d'achats, Régulier dès 3 commandes ou ancien
VIP (un VIP sous 500 € retombe en Régulier), sinon Occasionnel ; à la 3e
commande, code personnel de livraison offerte (`withShippingCodes`) envoyé
par message préparé, à créer à la main dans la boutique SumUp (`segmentOf`, constantes `VIP_MIN_SPENT` / `REGULAR_MIN_ORDERS`). Données locales (`gestion.json`, export /
import JSON depuis le menu). Seul accès réseau : SumUp (demande de Sébastien
le 04/10/2026, il encaisse au Tap to Pay) — récupération des paiements
(rattachables à une commande, sinon « ventes directes » comptées dans le CA)
et liens de paiement SumUp pour le reste dû d'une commande ; le stock baisse
avec les articles du catalogue SumUp vendus après la connexion (SumUp
n'expose pas son catalogue/stock, seulement les articles de chaque vente),
reconnus par nom ou par correspondance apprise ; catalogue et clients
importés depuis les exports Excel du tableau de bord SumUp (menu ⋮, pas
d'API SumUp pour les lister) — ne jamais versionner un vrai export client ; clé API saisie
par Sébastien dans l'app (menu ⋮ → SumUp), gardée dans les préférences
privées, exclue des sauvegardes, jamais dans le code. APK publiée à adresse
fixe par le workflow `gestion-apk.yml` (release `gestion-latest`). Un devis ne
touche pas le stock ; une commande confirmée, en préparation ou livrée sort
ses quantités du stock, une annulation ou suppression les rend. Fidélité
(règles de Sébastien, 04/10/2026, calculées sur 12 mois glissants, hors devis
et annulations) : VIP dès 500 € d'achats, Régulier dès 3 commandes (ou ancien
VIP), sinon Occasionnel ; code personnel de livraison offerte à la 3e
commande ; remise de 5 % sur la commande suivante à 5 commandes, une fois par
période de 12 mois. Fiche client avec son « panier » (articles achetés, panier
moyen). Paniers abandonnés : non exposés par l'API SumUp (vérifié le
04/10/2026) ; l'app montre à la place les paiements en ligne non aboutis
(échoués/annulés) à relancer par un nouveau lien de paiement. Changement de
tarif dans SumUp (07/10/2026) : pas d'API catalogue, donc prix repris des
ventes synchronisées après deux ventes au même prix (`withSalePrices`), ou
tout de suite par réimport de l'export d'articles. Voir
`android/gestion/README.md`.

---

## Studio CAO — conception de bagues en 3D (module `android/cad`, usage atelier)

App Android séparée (`:cad`, APK direct par `cad-apk.yml`, release `cad-latest`, jamais dans
`android-release.yml`), créée le 29/11/2026 à la demande de Sébastien sur le modèle d'un
logiciel de CAO joaillerie, « beaucoup plus professionnelle » que le compositeur de
l'encyclopédie. Construction en 3 étapes demandée par Sébastien : **chaton d'abord, puis
corps, puis pierres de décoration**, sans aucune pièce flottante (contrôle des liaisons au
0,02 mm sur les maillages réels, pièce flottante en rouge). Outils demandés : déplacer
chatons et pierres en X/Y/Z, échelle d'un élément (griffe, partie haute/basse du chaton),
épaisseur du métal, courbure. Catalogue : 32 tailles, 78 pierres (constantes de
`FacetMaterial`), 14 corps × 6 profils, 11 sertis + 5 sertis d'accompagnement ; pierres
rendues par lancer de rayons (Snell, Fresnel, réflexion totale, dispersion, absorption),
métal réaliste. Moteur three.js dans `android/cad/engine` (à reconstruire et recommiter :
`npm run build`) ; `npm test` contrôle 446 configurations (liaisons + métal fusionné en un
solide étanche par manifold-3d pour le STL de fonte). Chiffrage d'après la grille de
`backend/app/pricing.py`. Sébastien veut des captures et une relecture du code à chaque
étape : captures de l'app réelle dans un émulateur par `cad-apk.yml` (branche
`cad-screenshots`). Guide de prise en main : artifact « Guide Studio CAO ». Voir
`android/cad/README.md`. Ajouts du 29/11/2026 (demandes de Sébastien) : courbure en S
lisse (plus de cassure sur les flancs) ; sélection d'un seul élément (une griffe, un rail,
la pierre, un motif — plus tout le chaton) sur lequel agissent les outils ; section
« Créer de A à Z » : **Création libre** (corps, puis motifs posés un à un : feuilles,
fleurs, laurier, volutes…, puis décor) et **Chevalière** (plateau 7 formes, monogramme
gravé en creux/relief/miroir cachet, ou pierre sertie). Ajouts du 29/11/2026 (suite,
demandes de Sébastien) : la création libre démarre **vide** — chaque élément s'ajoute à la
demande (« Ajouter un élément »), indépendant des autres ; catalogue de **63 motifs** en 5
familles (feuillages, fleurs, animaux, ornements, géométrie ; `engine/src/catalogue.js`) ;
gizmo **flèches X/Y/Z + anneaux de rotation** sur motifs, chatons et pierres. Contrôle
renforcé : le métal doit former un seul bloc sans passer par une pierre, et fusionner en un
seul morceau. Ajouts du 29/11/2026 (soir, demandes de Sébastien) : chaque partie d'un chaton
ajouté se règle elle-même (pierre au choix dans tout le catalogue, taille, serti, griffes,
rail haut, rail bas) ; pierres d'ornement posées une à une (grains, clos, griffes, étoilé,
rang) ; bouton « Exporter » : plans PDF (vues cotées + nomenclature) et impression 3D en
STL, 3MF ou OBJ. Ajouts du 29/11/2026 (nuit, demandes de Sébastien) : griffes toujours
symétriques (formes à pointes : une griffe en V par pointe, les autres réparties en miroir,
seuls les nombres symétriques proposés — marquise 4/6/8 ; octogone : griffe au milieu du pan
coupé ; contrôlé par `npm test`) ; **métal au choix partie par partie** (chaton central,
chaton ajouté, chaque élément : « comme la bague » ou argent 925, or jaune/gris/rose/vert
18 ct, or jaune 14 et 9 ct, platine, palladium), poids et chiffrage par métal dans le
rapport ; **miroir** sur chaque élément (« Dupliquer en symétrie » retourne aussi le motif) ;
la bague remplit l'image de l'écran Rendu. Ajouts du 30/11/2026 (demandes de Sébastien, après une recherche sur les
chevalières homme) : **corps de chevalière** (plateau posé, monobloc « tête dans la masse », anglaise massive, tank à
gradins, ceinturon : le corps prend la longueur du plateau et monte sous son bord) et 3 plateaux de plus (tonneau,
hexagone, navette) ; **gravures en calque** (`engine/src/engrave.js`) : 41 motifs (effets naturels — écorce, bois,
martelé, sablé, craquelé… —, ornements, symboles et héraldique) ou un **texte libre** (15 polices : romaines,
anglaise, calligraphie, gothique, Didot, Art déco… ; `scripts/fonts.mjs`, polices OFL), posés en calque bleu sur le
plateau, le dessus ou l'intérieur de l'anneau, placés aux flèches (gizmo complet depuis le 30/11/2026 : flèches X/Y/Z glissent sur le métal, anneau vert = tourner le dessin, bleu = faire le tour du doigt — du plateau vers le corps —, rouge = travers de l'anneau ; le calque est découpé au bord réel du corps), puis bouton **« Graver »** (réactivité, 01/12/2026, Sébastien trouvait l'app lente avec les calques : `cad.load` ne traite
que la dernière demande, un calque qui change est refait seul via `ring.redoCalque` et gardé en mémoire, une gravure
creusée glisse en aperçu calque (`cfg.preview`) et n'est recreusée qu'au lâcher ou ½ s après le dernier cran, liaisons
contrôlées une fois le geste fini — jamais en baissant la finesse des maillages) ; **« Partout »** (01/12/2026, demande de Sébastien :
« faire des designs où j'ai envie sur la bague ») : `on: 'libre'`, le calque est un projecteur orienté au gizmo (6 axes)
projeté sur le métal par lancer de rayons (BVH), découpé au bord réel du métal, creusé là où il touche ; **déformations**
`bend`, `wave`/`waveN`, `shear`, `taper` (bords redécoupés tous les 0,15 mm) ; taille affichée selon le bijou
(`Ring.sizeInfo` : rien pour un pendentif, Ø intérieur pour jonc/créole) dans le PDF, l'atelier et le récapitulatif) : le métal est
réellement creusé (manifold) ou le motif sort en relief ; **pierres au détail** sur les chevalières (posées sur le
plateau ou l'anneau) et sur les bagues. **Fichier de fonte propre** (19/12/2026, retour de Sébastien : STL d'une marquise « pas fermé à cause de la 3D de la pierre », « avoir un message d'erreur si le métal est coupé ») : le siège sous une pierre (`fab.js`, `seatCutter`) épouse désormais la pierre elle-même sous le rondiste (+0,04 mm ; contour extrudé pour le cœur) — l'ancien outil (cylindre de 22 % du pavillon puis cône plus large) tranchait les griffes d'une grande pierre et séparait la galerie ; le trou de dégagement d'une pierre de chaton ne creuse que son chaton (`ownerOf`, `cutSeats`) et seulement s'il ne détache rien, jamais le corps. **Alerte « pierre qui coupe le métal »** (`gemIntrusions` : colonnes verticales à travers la pierre, métal restant dessous < 0,3 mm ; `confirmCuts` : pièce vraiment tranchée, deux morceaux ou anneau ouvert, d'après manifold) : pierre en rouge et message dans l'atelier, ligne « Pierres et métal » au rapport, encadré « Fichier pas encore propre pour la fonte » à l'export et rappel après l'export (morceaux du métal). Le corps cathédrale passait sous la colette : l'arche reste à 0,3 mm sous le pavillon (creux arrondi). Tests : chaque taille × serti × 5 et 10 mm en un seul morceau sans entamer le corps, aucun modèle du catalogue signalé, alerte vérifiée sur des chatons enfoncés. Captures `metal-coupe`, `metal-coupe-export`. **Sièges des pierres d'ornement** (19/12/2026, rapport de Sébastien « le métal se coupe en 20 morceaux une fois les sièges creusés ») : le rapport comptait aussi les éclats de volume nul laissés par manifold (l'export, lui, les ignorait) — il ne compte plus que les morceaux de plus de 0,01 mm³ ; le **pavé de surface** a une embase sous toutes ses pierres (grille fine qui épouse l'arrondi du corps, ovale par correspondance carré → disque) — plus large que le corps, ses pierres du bord et leurs grains n'avaient que l'air dessous ; le **serti étoilé** a une plaque ouverte au-dessus du rondiste (la pierre était enfermée sous 0,02 mm de métal, siège = bulle fermée), plaque à la taille d'une poire ou marquise, rabattu sur le contour réel de la pierre. Tests : chaque pierre d'ornement × 3 corps × 2 tailles et le serti étoilé × 6 tailles en un seul morceau une fois creusés. **Trou de dégagement d'un chaton** (19/12/2026, retour de Sébastien : griffes et rail bas « en dents de scie » dans le STL) : le trou (Ø 55 % de la pierre) était presque aussi large que le rail bas et le rongeait jusqu'à une pellicule déchiquetée ; il n'est plus percé que s'il traverse du métal plein (`pilotHole` : disque plein ≥ 85 %, sinon Ø 40 %, 28 %, 18 %, puis aucun). Les pierres sans chaton (halo, pavé, ornements) gardent leur trou d'avant. **Audit complet** (19/12/2026, demande de Sébastien : « regarder en profondeur tout ce qu'on a fait et corriger ») : banc d'essai au hasard `node scripts/fuzz.mjs <nombre> <graine>` (bijoux tirés dans tout le catalogue : plantage, pièce flottante, STL en plusieurs morceaux, pierre qui coupe le métal, lenteur ; `replay.mjs` rejoue une liste de cas, `repro.mjs` un cas, `pieces.mjs` montre les morceaux du STL) ; corrigés : contrôle des liaisons qui plantait sur les cabochons (BVH sur positions seules), attaches de bélière et de boucle posées sur le rail (`railAt`), rayons de cadre partant du chaton dans leur direction et restant à plat sous la pierre, double cadre agrandi, bélière au creux d'un cadre cœur (`axisTop`), bras de la bélière en V sur le bord de la médaille ou du cadre (`pendContour`), attache jamais de longueur nulle et 0,35 mm sous le dessus du rail (cabochon), rayons gravés du serti étoilé qui suivent le corps, halo sur médaille retiré, ponts de halo à travers chaque rang, corps facetté (pierres et barrettes posées sur les facettes), bélière cœur, double anneau sans chaton rejoint au sommet, monogramme manuscrit en relief/creux étanche (lettres réunies par manifold), contrôle des liaisons 3× plus rapide, rang tennis gardé en mémoire ; côté app : réponses illisibles du moteur sans plantage, curseurs à plage inversée, projets et bibliothèque écrits sans risque de fichier tronqué, fichier abîmé mis de côté (Studio CAO et Gestion, qui repartait à vide et effaçait tout). Améliorations d'après le logiciel Drakon (30/11/2026, Sébastien a choisi tous les lots, à livrer
dans l'ordre) : **lot 1 fabrication** (`engine/src/fab.js`) — sièges et trous de dégagement sous chaque pierre
(poids et STL, option à l'export), évidement intérieur de l'anneau (`cfg.hollow`), carte des épaisseurs dans l'outil
Mesurer (rouge sous 0,60 mm), écart entre pierres et pavé sans chevauchement ; **lot 2** — image à graver (logo,
armoiries : élément `image`, niveaux de gris dans le projet, seuil/inverser/lissage) et photo ou croquis de référence
en transparence sur la vue (`Images.kt`, fichier par projet) ; **lot 3** — rang ondulé ou dégradé (`pierre-rang-onde`),
pavé de surface en quinconce (`pierre-pave`, plateau compris), micro-cluster (`pierre-cluster`), perlage millegrain
(motif, bord du serti clos `head.millegrain`, tour du plateau `signet.millegrain`), serti tulipe (pétales) ; **lot 4** — corps bombé, tressé (3 brins), infini, criss-cross, facetté ; pendentif à
bélière (`jewel: 'pendentif'`, pas de corps, `cfg.bail` ; demande de Sébastien du 30/11/2026, « ce qui se fait de mieux sur
le marché » : 11 modèles `bail.type` dans `engine/src/bail.js` — fils : anneau, double, perlée, goutte, cœur de face, en V
(bras sur la pointe d'une poire/marquise) ; bandes : effilée soudée, cannelée, pavée de diamants (rang sur la face avant,
sans toucher la pierre centrale), ruban, coulissante — réglages ouverture, épaisseur, largeur, effilement, hauteur, Ø des
diamants ; vignettes `thumbs/belieres` par `npm run thumbs belieres`), jonc et créole (création libre avec `innerD`, diamètre
intérieur) ; ajourés (motifs voronoï, dentelle, quadrillage, écailles ; option `through` : percés de part en part) ;
**lot 5** — vidéo 360° depuis l'écran Rendu (le moteur filme le tour, `cad.turntable` ; pendentifs, dessins et boucles
d'oreilles rendus et filmés de face, bélière en haut, en tournant autour de leur fil — `flatJewel` dans `bridge.js`, 12/12/2026 ;
l'app encode le MP4 par MediaCodec, `VideoEncoder.kt`), « Ma bibliothèque » (éléments, chatons, compositions gardés,
`Library.kt`) ; le copilote IA de ce lot a été **retiré le 09/12/2026** à la demande de Sébastien (plus
aucune génération par IA ni permission INTERNET dans l'app, dans les deux variantes). **Mode Dessin**
(01/12/2026, demande de Sébastien : dessiner au stylet et créer le métal d'après ses tracés, « les deux ») : case « Dessin »
de l'accueil → `DrawScreen` (`ui/Draw.kt`, feuille quadrillée au mm, 15 à 60 mm, symétrie, remplir une forme fermée,
annuler/rétablir) → `jewel: 'dessin'` + `cfg.drawing` ; le moteur (`engine/src/draw.js`) lisse les tracés (Chaikin) et en
fait des fils ronds (tubes) ou plats (contour extrudé, manifold) et des plaques ; étapes Dessin / Attache (pendentif avec
toute la gamme de bélières, tige de puce, broche, motif seul) / Décor (gravures « Partout ») ; et sur une bague, outil
**Dessiner** de l'atelier : le trait suit le métal (lancer de rayons) et devient un élément `fil` soudé à la surface.
Dessin enrichi le 09/12/2026 (demande de Sébastien) : outils **Main levée / Formes / Points** — 12 formes de base
(ligne, arc, cercle, ovale, carré, rectangle, triangle, losange, hexagone, étoile, cœur, goutte) tirées en cadre ;
chaque élément est porté par des points (`ctrl` : x, y, angle) qu'on déplace, toucher la courbe ajoute un point qu'on tire
pour **courber** l'élément ; point arrondi (Catmull-Rom) ou anguleux ; le moteur reçoit toujours la courbe échantillonnée
`pts` (inchangé) ; tests `DrawShapesTest`.
**Boucles d'oreilles** (phase 3, 01/12/2026) : `jewel: 'boucle'` +
`cfg.earring` (`type` puce / dormeuse / pendante, crochet `hook`, fermoir `lever`, tête `top` pierre ou bille, `topD`, liaison
`len`, fil `wire`) — chaton au choix, attache soudée, vendues par paire (PDF : quantité 2) ; créole ornée : breloque
`cfg.charm` (anneau + pierre en serti clos) et pavé. **Bracelets** (phase 4, 01/12/2026) : `cfg.bracelet.type`
jonc / ouvert (têtes billes ou pierres) / manchette (`width`, ouverture `gap`) / tennis (paniers à 4 griffes fusionnés par
manifold) / gourmette (mailles soudées + plaque gravable) ; jonc décoré partout : `repeat` d'un élément tout autour.
**Pendentifs** (phase 5, 01/12/2026) : médaille sans pierre (`cfg.medal` :
rond, ovale, cœur, carré, écusson, rebord, gravée « Partout »), cadres de forme libre autour de la pierre (`cfg.frame` :
cercle, ovale, cœur, étoile, goutte, losange, double, rayons ; toujours au-delà du halo), pierres libres autour (`sides`
à plat, reliées par une barrette), motifs posés à plat (`px`/`pz`, angle `th`) ; la bélière se soude au haut du cadre ou de
la médaille (creux du cœur sur l'axe).
**Colliers** (05/12/2026, demande de Sébastien d'après des colliers de créatrice « chapelet & festons ») : case
« Collier » de l'accueil, `jewel: 'collier'` + `cfg.necklace`, moteur `engine/src/necklace.js`, panneaux `ui/Necklace.kt`.
3 étapes : **rangs de perles** (1 à 4 rangs, 300 à 900 mm fermoir compris, montage chapelet sur clous à œil / chaîne et
perles espacées / enfilées / chaîne seule, motif de 1 à 6 perles répété : 36 perles de pierre `BEADS`, 6 formes, Ø,
intercalaires) ; **festons et pampilles** (festons drapés 1 à 3 étages, chaîne, chaîne et perles ou tout en perles ;
pampilles au centre, le long du rang, sous les festons ou sous la pièce centrale, perle au bout) ; **pièce centrale**
(cabochon de tout le catalogue de pierres en serti clos, dentelle, perlé, soleil ou filigrane, ou breloque du
catalogue de motifs ; petites breloques ; rallonge ; métaux d'apprêts `NECK_METALS` dont acier doré). Posé sur un
buste de présentation (ni pesé ni exporté). Assemblage articulé : les accroches se contrôlent pièce par pièce
(`assembly()`, distances mesurées le long du buste), seules les pièces coulées (serti, breloques) partent en STL ;
rapport = nomenclature de montage (perles, chaînes au cm, clous, anneaux, fermoir) et poids estimé. Tests
`scripts/test-necklace.mjs` (533 colliers, lancés par `npm test`). Ajouts du 05/12/2026 (soir, demandes de Sébastien) :
**nombre de perles** choisi par rang (`rows[].count`, impair = une perle au milieu, plafonné à ce que la longueur contient
avec ces Ø — le moteur renvoie `rows[].beads/max/cover`, affichés sous le curseur) ; **éléments posés un à un**
(`necklace.items[]` : chaîne droite avec perles enfilées au plus `beadsMax(len, d)` et bout perle/breloque, perle sur clou,
perle enfilée sur le rang, grappe, gland, breloque, cabochon serti ; accrochés à un rang en `s` mm, chaîne d'accroche `len`,
inclinaison `rot`, `mirror`) ; **outil Déplacer** sur le collier (pièce centrale et éléments : flèche X = le long du rang,
Y = chaîne d'accroche, anneau Z = inclinaison ; pas de flèche Z, une pièce pend toujours de son rang) ; case
**« Collier libre »** (`necklace.mode: 'libre'`, chaîne vierge, étapes Chaîne / Éléments / Finitions) ; **toute valeur
de curseur se tape au clavier** dans toute l'app (`ValueSlider` : toucher le nombre ouvre un champ numérique). Ajouts du 06/12/2026 (retours de
Sébastien) : **plus d'inclinaison** sur les pièces qui pendent (la pesanteur les tient d'aplomb) mais un **sens** au quart
de tour (`turn` 0/90/180/270 : goutte ou cœur retournés, barrette horizontale) ; **anneaux selon le montage** (`needRing` :
perle, grappe, pendentif serti et barrette accrochés directement si `len` = 0, breloque, médaille, initiale, cadenas avec
un anneau) ; **pont de chaîne** (`type: 'pont'`, points `a`/`b` = `{row, s}` sur un rang ou `{item}` au bout d'une chaîne
droite, `drop` = courbure) : « + Pont de chaîne » puis on touche deux points sur le buste (`EditorModel.startPont`,
`ring.anchorAt`), courbure, chaîne et perles réglables, éléments posés dessus (`on` = numéro du pont, `t` 0–1) ;
nouvelles pièces d'après les tendances actuelles : chaîne trombone, perles baroques, **station** (pierre sertie sur la
chaîne), **médaille** (lisse, rebord, perlée, pierre), **initiale** (lettre extrudée, 6 polices), **barrette**,
**cadenas**. Fluidité : résolution réduite pendant les gestes puis image fine (`bridge.js`), repli sans transmission
sur les GPU logiciels (`__softGL`). Corrections du 07/12/2026 (demandes de Sébastien) : la **briolette** pend toujours
en goutte, pointe en haut, coiffée d'une **calotte à pétales** sous la bélière (jamais de serti ni de « Sens » ;
`briolette()`), perles goutte/briolette enfilées qui pendent elles aussi (`hangDrop`, jamais dans le buste) ; **serti
griffes** (`FRAMES` : galerie, une griffe sur chaque pointe, les autres en miroir, `prongIdx`) ; le **serti clos épouse
la pierre** : contour du rondiste recentré comme dans `gemGeometry` et décalé selon les normales (`rimOf`).
**Oreille et piercings** (13/12/2026, demande de Sébastien : « un support oreille avec plusieurs trous », planche
de perceur en exemple, puis « prends en compte le dessus dessous de la peau ») : case « Oreille et piercings » de
l'accueil, `jewel: 'oreille'` + `cfg.ear` (`side`, `skin`, `see`, `holes[]` : un bijou par trou), moteur
`engine/src/ear.js` (oreille 3D à épaisseur réelle) et `engine/src/piercing.js`, panneaux `ui/Ear.kt` (étapes Trous /
Bijoux / Finitions). 16 trous, 9 bijoux (puce, fleur, éventail, grimpeur, pendant, anneau, clicker, barre industrielle,
création libre), 3 fermoirs ; décor sur la peau, tige au travers de l'épaisseur mesurée, fermoir derrière, anneau qui
ne touche la peau qu'au trou ; la **barre industrielle traverse deux fois le cartilage du rebord** (retour de Sébastien :
« on voit la barre dessus l'oreille, pas réaliste ») ; un décalage qui ferait entrer un bijou dans la peau est corrigé
tout seul. **Chaînes et bijoux composés** (14/12/2026, retour de Sébastien : « il manque plein de choses pour créer des boucles personnalisées avec plusieurs chaînes », choix : chaîne entre 2 trous, pendants multi-chaînes, manchette, chaînes posées une à une) : `cfg.ear.chains[]` (`a`/`b` = `{hole}`, sans `b` la chaîne pend de `len` mm ; `drop` = creux, 1 à 3 `strands`, perles enfilées `beads`/`beadGem`, pièce au bout `end` : perle, pierre, goutte sertie, bille, étoile, lune, cœur) — maillons fins propres à l'oreille (`EAR_SPEC`), chaîne posée sur la peau là où elle passe devant, jamais dedans, anneau d'accroche ajouté tout seul sous chaque bijou ; bijou **pendant multi-chaînes** (`cascade` : barrette, gland ou éventail, longueurs dégradées / en V / égales, seulement aux trous d'où l'on pend, `DANGLE_OK`) ; **manchette d'oreille** sans trou (`manchette-haut/milieu/bas`, 1 à 3 bandes, lisse, perlée, pavée, pierre ou torsadée, à distance constante de la peau devant et derrière). Onglet « Chaînes (n) » de l'étape Bijoux (`ChainsPanel`, `EditorModel.selectEarChain`, toucher une chaîne l'ouvre) ; le rapport donne la longueur de chaque chaîne à couper. **Oreille libre** (19/12/2026, demande de Sébastien : « crée moi-même les boucles d'oreille avec les éléments que je veux et les positionner sur l'oreille », « et aussi des chaînes comme le principe du collier libre ») : **« + Percer ici »** (étape Trous, `EditorModel.earPierce`) — toucher l'oreille perce un trou `p1`, `p2`… à cet endroit (`J.p = [x, y]` en mm, ramené sur l'oreille s'il tombe à côté ; `CUSTOM`/`isCustom` dans `piercing.js`) ; **outil Déplacer** sur l'oreille (cibles `earJ:<trou>` bijou, `earE:<trou>:<i>` élément d'une création libre, `earC:<chaîne>:<k>` élément posé sur une chaîne : flèches X/Y qui restent sur la peau, anneau = tourner) ; **création libre** élément par élément (`FREE_KINDS` : pierre, bille, perle, motif du catalogue, barrette sertie ou lisse, pampille) reliés par un fil ; **chaînes comme le collier libre** : « + Chaîne : touchez deux points » (`startEarChain`), un point = bijou `{hole}`, élément `{hole, el}` ou autre chaîne `{chain, t}` (seulement une chaîne plus ancienne), la peau nue au 2e point donne une chaîne qui pend jusque-là ; éléments posés le long (`items[]`, `CHAIN_ITEMS` : perle enfilée, pierre sertie entre deux anneaux, pampille, breloque ; `t` 0–1). Captures `oreille-percer`, `oreille-creation`, `oreille-chaines-libres`, `oreille-deplacer`. **Pièces du collier sur les chaînes et chaîne sous le lobe** (20/12/2026, demande de Sébastien d'après des photos de boucles « double chaîne » : « utilise le même principe de fonctionnement que les colliers pour les éléments ») : `CHAIN_ITEMS` reprend les pièces du collier libre à l'échelle de l'oreille — perle sur clou, grappe, gland, pendentif serti (cabochon), médaille (lisse, rebord, perlée, pierre), initiale (polices du collier), barrette, cadenas, en plus de perle enfilée, pierre sertie, pampille et breloque — chacune pend d'aplomb, au bout d'une chaîne d'accroche `len` au choix, sens au quart de tour `turn` (`hangingBody`) ; faces de médaille, barrette et cadenas légèrement bombées (une face plate polie ne renvoie que le fond sombre du studio) ; **chaîne arrière** : `b = {hole, back: true}` (« Va jusqu'à : derrière, au fermoir », chip « + Chaîne sous le lobe ») — la chaîne part devant, passe sous le bord de l'oreille et remonte au fermoir où une boucle soudée la tient (`wrapPath`, `info.backHook`), 1 à 3 brins, `drop` = creux sous le lobe ; refusée (alerte « trop loin du bord ») si le bord est à plus de 22 mm sous le trou. Captures `oreille-chaine-arriere`, `oreille-pieces`, `toucher-oreille-arriere-profil`. **Refonte des boucles d'oreilles, étape 1** (19/12/2026, retour de Sébastien : « la désignation dit poire et on tombe sur un ovale », griffes à côté de la pierre, jours entre les matières ; choix : tout refaire, construction entièrement libre, tous les modèles du marché) : toute pierre de l'oreille est montée sur **le chaton de la bague** (`headGroup` dans `ring.js`, appelé par `stone()` de `piercing.js`) — contour réel de la taille, griffes posées dessus (en V sur les pointes), tous les sertis de la bague sauf tension/invisible/illusion, nombre de griffes symétrique, **halo** 0 à 2 rangs (`halo`, `haloGem` ; jamais sur une perle), profil bas, platine sous le rail bas où la tige se soude ; panneau `EarSetting` (puce, pendant multi-chaînes, élément Pierre de la création libre). L'ancien serti maison (griffes aux coins d'un rectangle, coupelle toujours ovale) est supprimé : ne jamais refaire un serti à part pour l'oreille. « + Percer ici » ne faisait rien : l'oreille est rangée dans un sous-groupe et `bustOf` (`bridge.js`) ne cherchait qu'au premier niveau. Oreille ni pesée ni exportée ; tests `scripts/test-ear.mjs` (1 320 oreilles, dont chaque taille × 6 sertis × halo, lancés par `npm test`). **Pesanteur et mouvement** (22/12/2026, demande de Sébastien : « de la gravité qui agit, du mouvement quand on bouge les bijoux », « quelque chose de réel au niveau des chaînes ») : `engine/src/physics.js` (dynamique par positions, pas de 1/960 s, longueur des maillons résolue exactement, poids au bout, contact et frottement sur la peau) — la forme au repos d'une chaîne d'oreille **est** le résultat du calcul (une breloque lourde tire sa chaîne en V), puis tout balance quand on tourne la vue, déplace un bijou, touche ou tire une chaîne au doigt, ou penche le téléphone (`PhoneLean`, `cad.lean`) ; bouton **MOUV.** sur la vue (`Motion.on`). Contrôles, plans, rendus et exports se font toujours au repos (`rest()`, `atRest`). `engine/src/sway.js` : pendentif, boucle pendante, dormeuse, breloque de créole et pièces de collier balancent d'un bloc autour de leur attache. `engine/src/chains.js` : 10 modèles de chaînes maillon par maillon (fine, forçat, gourmette, figaro, vénitienne, serpent, corde, boules, satellite, trombone) et **grosseur** (`ck`). Relief de l'oreille lissé, ombres portées, éclairage de face ; éventail monté sur un ovale ajouré. Tests `scripts/test-motion.mjs` (39 bijoux secoués, lancés par `npm test` ; `scripts/parts.mjs` répartit un test sur les cœurs). La case **« Dessin » est retirée de l'accueil** le même jour à sa demande (les projets dessinés s'ouvrent toujours ; l'outil Dessiner de l'atelier de bague est resté). **Palette « Ajouter sur l'oreille »** (20/12/2026, demande de Sébastien : « créer la boucle directement sur l'oreille, en plein centre, des éléments choisis dans une liste, et les placer comme j'ai envie ») : boutons Pierre, Bille, Perle, Motif, Barrette, Pampille, Chaîne en tête des étapes Trous et Bijoux et de l'outil Déplacer (`EarAddBar`) ; l'élément apparaît au centre de l'oreille (`p: 'centre'`, `c: n` ; `earCentre`/`freeElXY` dans `piercing.js`), déjà pris par les flèches ; il rejoint la création libre ouverte, sinon une nouvelle boucle naît sur un trou percé au centre. Entourage fleur (`decorFlower`) refait à griffes partagées (une entre deux pétales, une entre le cœur et chaque paire) : quatre griffes par pétale encombraient le lobe.
**Créoles** (22/12/2026, demande de Sébastien : « huggie pavée, sertie devant, dormeuse, avec breloque », d'après Drakon « Gems by Curve ») : `cfg.hoop`, moteur `engine/src/hoop.js`, panneaux `ui/Hoop.kt` (étapes Créole / Éléments / Pierres et breloque). Avant, la créole n'était qu'un anneau fermé, sans tige ni fermoir (toujours ouvert tel quel si `cfg.hoop` manque). 4 fermoirs (`huggie` charnière à 3 charnons, `infinie`, `dormeuse`, `tige`), 5 formes (ronde, ovale, goutte, carrée, trombone, `ratio`), bande élargie et épaissie toute seule sous les pierres ; **rangs de pierres le long de la courbe** (`rows[]` : face dehors/dedans, `from`/`to` en degrés depuis le haut vers l'avant, dégradé `d`/`d2`, nombre automatique ou plafonné, deux pierres alternées, grains, griffes partagées, rail, clos) : **écart réel mesuré et affiché en direct**, jamais deux pierres qui se touchent, le rang s'interrompt sous un chaton posé ; breloque enfilée (pierre de toute taille, perle, motif). **Fonte** (`engine/src/cast.js`) : une charnière coulée d'un bloc ne s'ouvrirait pas — partie avant, partie arrière et breloque sortent séparées, côte à côte dans le fichier (axe = fil Ø 0,7 mm, à monter après) ; `pieces` reste « 1 attendu », pièces nommées dans `cast` du rapport. Tests `scripts/test-hoop.mjs` et `KIND=hoop node scripts/fuzz.mjs 60 <graine>`.
**Boucles pendantes** (22/12/2026, demande de Sébastien : « pierre qui pend, chandelier à étages, articulée », « tout libre ») : case « Boucles pendantes » de l'accueil (l'ancienne « Boucles d’oreilles » devient « Puces d’oreilles »), `jewel: 'boucle'` + `cfg.drop`, moteur `engine/src/drop.js`, panneaux `ui/Drop.kt` (étapes Attache / Étages / Décor). `back` puce, crochet ou dormeuse ; `tiers[]` : 1 à 8 étages accrochés l'un sous l'autre (pierre sertie avec le chaton de la bague et halo, perle, bille, motif, cadre ajouré à pierre suspendue, barrette, lustre), reliés par anneau, chaîne ou tige articulée ; sous une barrette ou un lustre (un seul par boucle), les étages suivants sont répétés 1 à 9 fois, longueurs égales / en V / en V inversé / dégradées, support élargi tout seul pour que rien ne se touche (écart réel affiché). Chaque pièce balance sous la précédente. Export : chaque pièce coulée séparément ; anneaux, chaînes et crochet sont des apprêts. Chaton à profil bas sous un cabochon : la pierre est relevée et les griffes passent dehors (elles la traversaient et la fonte les coupait). Tests `scripts/test-drop.mjs`, tirage au hasard `KIND=drop node scripts/fuzz.mjs`. L'ancienne pendante (`earring.type: 'pendante'`) s'ouvre toujours ; la choisir la convertit en étages.
**Contours d'oreille** (22/12/2026, « oui tu peux quand même tout ce que tu as dit » : grimpeur, ear jacket, manchette, chaîne traversante) : case **« Contours d'oreille »**, `cfg.climb` (`kind` grimpeur / jacket, `n`, `d`/`d2`, `grade`, `gap`, `bend`, `lean`, `turn`, `gem2`, `items{i}` = pièce posée à la main, `front` = puce d'un jacket, `len`, `lobe`, `post`, `hook`, `side`), moteur `engine/src/climb.js`, écrans `ui/Climb.kt`. Vrais chatons de la bague (`headGroup`) soudés sur un rail ; perle sur calotte et pivot au-dessus du rail, motif bombé rejoint par un pontet ; fil de maintien caché derrière la courbe ; **oreille gauche = miroir exact** (`side`). Le jacket est une pièce à part, enfilée sur la tige de la puce derrière le lobe, et descend tout seul s'il toucherait la puce. **Manchette sans trou** = créole `hoop.type: 'manchette'` (rangs côte à côte par `rows[].off`) ; **chaîne traversante** = pendante `drop.back: 'traversante'` (`rear`, `stick`). Bijou qui pend : la vue s'ouvre de face, jamais couchée (`cad.camera`, `flatJewel`). Tests `scripts/test-climb.mjs`, dans `npm test`.
**Rangs de pierres sur les bagues et les joncs** (22/12/2026, « après tu t'actives sur les bagues », d'après « Gems by Curve » de Drakon) : `cfg.rows[]` (jusqu'à 4 : `side`, `from`/`to` en degrés depuis le sommet, `off`, `d`/`d2`, `grade`, `count`, `gap`, `cut`, `gem`/`gem2`, `set`, `turn`), moteur `engine/src/rows.js`, panneau `StoneRowsPanel` (`ui/Rows.kt`, étape Pierres de décoration, ou en touchant une pierre du rang). Demi-tour, trois quarts, tour complet ; le corps s'élargit et s'épaissit de lui-même sous les pierres (0,45 mm de métal sous la pointe), le rang s'arrête au chaton, aux chatons ajoutés et aux motifs ; écart réel affiché. Avec des rangs, le pavé automatique ne se pose pas. Pas de rang sur les corps à brins croisés, facettés ou en tension (`NO_ROWS`, à garder identique dans `Rows.kt`). Trois corps de plus : **chevron** et **contour** (`wave`, hauteur du V ou du creux), **spirale** (`coils`, `coilGap`). Modèles : alliance tour complet, trois rangs, chevron pavé, spirale. Tests `scripts/test-rows.mjs` (580 bagues, dans `npm test`). Corps fendu : chaque branche rejoint le rail (ou le bas du mur d'un serti clos) à son vrai point et passe hors du pavillon — avant, elle visait un point moyen, à côté du rail d'une taille asymétrique ou dans la pierre en serti clos (`scripts/test-split.mjs`, 1 440 bagues).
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
**Version Play Store** (09/12/2026, demande de Sébastien : « le mettre payant sur Play Store ») : variantes
`atelier` (son APK, `fr.gemsofrod.cad` : grille Gems of Rod, tout débloqué) et `play`
(`fr.gemsofrod.studio`, « Gems of Rod Studio », bundle `.aab` en artefact de `cad-apk.yml` : sans
INTERNET, tarifs vierges). **Mes tarifs** remplace la grille figée : métaux, serti, pierres au carat,
perles et montage de collier, main d'œuvre, acompte, validité — ne jamais mettre la grille de la maison
dans `src/main` ou `src/play`. **Studio Pro** par Google Play Billing (`studio_pro` mensuel 12,99 € /
annuel 99,99 € avec 7 jours d'essai, `studio_pro_a_vie` 249 €) : gratuit (12/12/2026, demande de Sébastien :
« donner l'envie de payer ») = bijoux classiques, 3 modèles, une sélection du catalogue (objet `Free` dans `Pro.kt` :
4 pierres, 3 tailles, 5 corps, 4 sertis, 3 motifs et gravures par famille ; le reste montré avec un cadenas « PRO »),
rendu filigrané, 3 projets ; Pro = création libre, Dessin (et l'outil Dessiner), collier libre, tout le catalogue et
tous les modèles, exports, plans PDF, vidéo 360°, illimité, chiffrage. **Pour l'instant tout reste gratuit**
(période de test, `PRO_FREE: "true"` dans `cad-apk.yml`) : ne pas activer le paiement sans demande de
Sébastien. **Traduite dans les 9 langues** (12/12/2026 : fr, en, es, it, de, pt, ru, nl, zh) : le texte français est la clé (`tr("texte {0}", arg)`, `I18n.kt`), traductions dans `src/main/assets/i18n/<langue>.json`, libellés du catalogue traduits au chargement, noms venus du moteur traduits par `trName` (morceau par morceau autour de « · ») ; langue du téléphone par défaut (anglais si ce n'est pas l'une des 9), sélecteur « 🌐 » sur l'accueil. **Tout texte ajouté à l'app doit passer par `tr()` et être traduit dans les 8 fichiers dans la même PR** : `python3 scripts/i18n.py --todo en` liste ce qui manque, `--check` (lancé par `cad-apk.yml`) bloque s'il manque un texte ou si un {n} est inventé. Captures dans une autre langue : option `--es lang <code>`. Voir `android/cad/README.md`.

---

## Budget Clair — analyse de finances personnelles (usage personnel de Sébastien)

Outil distinct du reste du dépôt, sans lien avec Gems of Rod : page web
autonome `docs/finances/index.html` (PWA installable, hors-ligne via `sw.js`) qui
analyse un export CSV de compte bancaire **personnel** et classe les dépenses
en Essentiel / Utile / Superflu avec des pistes d'économie. Choix faits avec
Sébastien le 28/09/2026 : **100 % local** (aucun appel à une IA ni à un
serveur, le relevé ne quitte jamais le téléphone), banque en ligne (détection
automatique des colonnes), compte perso uniquement. Ne pas y ajouter d'appel
réseau portant sur les opérations sans demande explicite. Relevés PDF
acceptés depuis le 28/09/2026 (demande de Sébastien) : lus dans la page par
pdf.js (seule bibliothèque externe, chargée depuis cdnjs et mise en cache
pour le hors-ligne — elle ne reçoit aucune donnée). Budgets mensuels par
catégorie avec alertes ajoutés le 28/09/2026 (alertes dans l'appli
uniquement, budgets gardés dans le navigateur). Même jour, à partir d'un relevé
d'épargne Revolut fourni par Sébastien : historique cumulé sans doublon (un
relevé retéléchargé met l'appli à jour directement), relevés de compte
d'épargne, partage Android vers l'appli. Fichiers Excel `.xlsx` (export Revolut
complet) lus par un lecteur intégré, sans bibliothèque externe. Les commerces
locaux de Sébastien se classent par un fichier `.json` de classement qu'il
importe dans l'appli (jamais dans le code : le dépôt est public). Conseils propres à Revolut (banque de
Sébastien) : tarifs dans `REVOLUT_PLANS` (`docs/finances/index.html`), relevés au
9 juillet 2026, à actualiser si Revolut change ses offres. Onglet « Mon
budget » (revenus, charges fixes, crédits avec date de fin, plan de
placements) : le profil réel de Sébastien (employeur, bénéficiaires) vit
dans son navigateur et dans son fichier de classement, jamais dans le code ;
taux des livrets dans `RATES` (au 1er août 2026). Revenus et charges avec « dernier mois » (fin de la CAF de
Sébastien, 28/09/2026) : conseils et plan de placements partent d'« un mois type aujourd'hui », pas de la moyenne passée. Publiée depuis le 29/09/2026 sur GitHub Pages
(https://gemsofrod-a11y.github.io/gems-of-rod/finances/) à la place de Netlify,
dont les crédits gratuits étaient épuisés : GitHub Pages sert le dossier `docs/`
de `main` (où vit aussi la politique de confidentialité exigée par le Play Store,
`docs/privacy-policy.html` — ne jamais remplacer ce mode de publication), d'où
l'emplacement `docs/finances/`, publié automatiquement à chaque fusion. Interface refondue le 29/09/2026 (Sébastien la trouvait trop chargée) : 5 onglets
(Accueil = reste à vivre du mois, Mouvements, Budgets, Conseils, Mon budget), moteur de
calcul inchangé ; ne pas réempiler de panneaux sur l'accueil. Le reste à vivre se calcule
par mois de budget de paie à paie (le salaire de fin de mois et ce qu'il paie le jour même comptent
pour le mois suivant), suit le solde réel du compte courant (entrées − dépenses − argent mis de côté ; le compte d'un proche rattaché et les paiements renvoyés du PDF Revolut sont ignorés) et ne descend jamais sous 0 € (Sébastien ne peut pas être à découvert). Le salaire est reconnu automatiquement (paiement de plus de 500 € d'une société/association/administration, même reçu une seule fois, ou virement régulier de montant proche ; jamais un virement isolé d'un proche) : sans lui, la coupure de mois de paie à paie ne s'applique pas et un salaire du 31/08 reste compté en août. Retiré à la main dans « Mon budget », il ne revient pas (`noAutoSalary`). Le pourcentage de dépenses n'est affiché que si les revenus dépassent 1 €. Relevé Revolut : la case « dépenses en positif » est ignorée (montants toujours signés), panneau des colonnes refermé après un import réussi (10/10/2026). Ne jamais versionner ni publier un
relevé réel de Sébastien (nom, adresse, opérations) : tester avec des PDF
fabriqués. Voir
`docs/finances/README.md`.

---

## Risque Clair — calculatrice de trading (usage personnel de Sébastien)

Page autonome `docs/trading/index.html`, publiée par GitHub Pages
(https://gemsofrod-a11y.github.io/gems-of-rod/trading/), créée le 05/10/2026
après analyse d'un live de vente de formation au trading. Quatre onglets :
calculatrice de taille de position (or/argent, risque réel en €, alertes),
simulateur de stratégie (2 000 parcours tirés au hasard) et journal de trades
(statistiques, garde-fous du jour, checklist, sauvegarde .json/.csv, gardé
dans le navigateur seulement), et indicateur de tendance multi-unités pour
TradingView (`docs/trading/tendance-mtf.pine`, règles EMA écrites, filtre
seulement, jamais de signal ni d'ordre). Ne prédit rien,
ne passe aucun ordre, aucune connexion à un broker : ne pas en ajouter sans
demande explicite de Sébastien. Voir `docs/trading/README.md`.
Analyses de graphiques de l'or demandées par Sébastien : suivre
`docs/trading/methode.md` (ses règles, écrites le 05/10/2026) ; ne jamais y
versionner ses trades réels (le dépôt est public).

---

## Skills réseaux sociaux (Charlie Hills) — `.claude/skills/`

Installées le 05/12/2026 à la demande de Sébastien : les 17 skills publiques de
`charlie947/social-media-skills` (licence MIT, commit `10ca79c`, relues avant
installation : uniquement des instructions markdown, aucun script).
`voice-builder` (à lancer en premier : « build my voice »), `newsletter-voice`,
`post-writer`, `post-formatter`, `hook-generator`, `content-matrix`,
`niche-research`, `graphic-designer`, `gemini-infographic`, `gemini-carousel`,
`quote-post`, `pinned-comment`, `post-scorer`, `profile-optimizer`,
`analytics-dashboard`, `reels-scripting`, `youtube-thumbnail`. Pensées pour
LinkedIn et en anglais : pour Gems of Rod, rédiger en français et dans la voix
de la maison (section « Voix de marque » ci-dessus). Les fichiers qu'elles
créent (`about-me.md`, `voice.md`, `newsletter-voice.md`, `outputs/…`) sont
exclus par `.gitignore` : ne jamais les versionner, le dépôt est public. Le
système privé payant « AI OS for LinkedIn » de Charlie Hills n'est pas inclus.
