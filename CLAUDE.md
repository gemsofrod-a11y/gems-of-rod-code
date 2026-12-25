# Gems of Rod — Base de connaissance & Guide de l'agent IA

## L'entreprise

**Gems of Rod** est une maison française indépendante (passion née pendant le confinement en 2020, apprentissage de la taille en autodidacte, maison officielle depuis mars 2024), spécialisée dans la sélection, la vente et la valorisation de pierres précieuses, pierres fines, métaux précieux et bijoux d'exception. Basée en France, elle s'adresse à une clientèle de collectionneurs, investisseurs et amateurs de joaillerie fine.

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

**Protection du code** (22/12/2026, demande de Sébastien) : version publiée brouillée par R8 (`proguard-rules.pro` : classes regroupées sans nom, fichiers sources effacés) et testée telle quelle dans l'émulateur (`encyclopedie-emulator.yml` construit la version release) ; `LICENSE.md` = tous droits réservés. Jamais de clé, de secret ni de donnée réelle dans le dépôt, et jamais de code poussé dans `gems-of-rod`. **Passage en privé fait** (22/12/2026, accord de Sébastien ; étapes dans `DEPOT_PRIVE.md`) : le code vit dans `gems-of-rod-code` (privé), le `gems-of-rod` public garde les mêmes adresses pour les pages et les APK. `docs/` y est recopié par `site-public.yml` à partir d'une liste blanche (`.github/scripts/site-public.sh`) : toute nouvelle page publique doit y être ajoutée. Dépôt privé = minutes de compilation comptées, les workflows s'allègent seuls.

---

**Compositeur de bague — rendu 3D (14/11/2026) :** la bague est modélisée en vraie 3D par le moteur embarqué `android/ring3d` (three.js, sans réseau), affichée par `Ring3DView` (WebView) dans le compositeur et dans la fiche « Simuler la bague » (4 vues cotées → PDF A4 paysage). Après toute modification de `android/ring3d/src`, reconstruire `app/src/androidMain/assets/ring3d/ring3d.js` (`npm install && npm run build`) et le committer ; garder les contours de taille identiques à `RingStoneGeometry.kt`. Repli automatique sur l'aperçu 2D si WebGL est indisponible.

---

**Atelier de facettage (16-17/11/2026) :** entrée du menu principal (`FacetAtelierScreen`) : bibliothèque (tailles de départ « Brillant rond » et « Coussin Gems of Rod », « Mes tailles », nouvelle taille), puis conception. Une taille part d'un **cube brut** (demande de Sébastien) découpé passe par passe ; chaque passe a un angle, des index (roue 64/72/80/96/120, symétrie + miroir ou index libres) et une règle (`FacetRule` : au centre, largeur, niveler le rondiste, fixer le rondiste, point de rencontre, table %, profondeur au curseur) ; les instructions s'écrivent toutes seules ; outils Modifier / Monter / Descendre / Masquer / Couper. Moteur `FacetDesign.kt` (commonMain) : proportions mesurées depuis la référence du rondiste, alertes par passe (`TierIssue`) ; tests `FacetGeometryTest` (Euler, convexité, angles et index mesurés, symétrie, volume recoupé par comptage de points, poids ≈ formule des laboratoires). 3D par `window.ring.setStone` (faces brutes dépolies, passe en cours en or). Captures de l'app compilée : workflow `facet-screenshots.yml` (`FacetAtelierScreenshotTest`). Sébastien veut que ce soit irréprochable : tester, retester et lui envoyer des captures à chaque étape. Rendu réaliste (étape 2, v10.04) : bouton « Rendu » → `FacetRenderScreen`, moteur `FacetRender.kt` (commonMain, lancer de rayons : Snell, Fresnel, réflexion totale, dispersion RVB, absorption Beer-Lambert ; réglages IR, dispersion, teinte, saturation, clarté, densité, inclinaison, éclairage studio/soleil/doux ; aperçu rapide puis image fine calculée en bandes parallèles ; studio sombre à boîtes à lumière, petites lampes pour le feu, observateur au zénith ; « lumière rendue » = lumière qui ressort à moins de 60° de la verticale) ; liste déroulante de 49 pierres facettables (`FacetMaterial` : IR, densité, dispersion et couleur, réglés automatiquement, `FacetMaterialMenu`) ; tests `FacetRenderTest` (Snell, angle critique, Fresnel 17,2 %, conservation de l'énergie, la couleur ne fait qu'absorber, pavillon sous l'angle critique qui fuit, diamant au maximum près du pavillon idéal, constantes des pierres). Vidéo explicative (v10.05, demande de Sébastien : « curseurs en mouvement, boutons, onglets, rendu ») : petit bouton « Démo » en haut de la bibliothèque → `FacetDemoScreen` (VideoView en boucle, `res/raw/facet_demo.mp4`, sans son ; sous-titre du passage en cours affiché sous la vidéo dans la langue de l'app, `CHAPTERS_MS` en phase avec le test). La vidéo est l'app elle-même filmée image par image par `FacetDemoVideoTest` (Robolectric, 12 images/s, doigt dessiné par-dessus, lancé seulement avec FACET_VIDEO=1) et assemblée par le workflow `facet-demo-video.yml` (branche `facet-video`), puis copiée dans res/raw. Fiche de taille PDF, machine, angles, carte ASET et mise en place dans le brut : voir ci-dessous.

**Atelier professionnel** (22/12/2026, v10.09, demandes de Sébastien : « vraiment pour les professionnels qui vont utiliser sur de vraies pierres après », « garder vraiment la partie design libre et non un jeu » — jamais de score ni d'étape imposée) : `FacetProScreen` (depuis une taille ou la carte Lapidaire) : machine à facetter en 3D avec décalage du rapporteur, angles (marge sous l'angle critique, courbe de fuite), carte ASET, pierre dans son brut ; calculs dans `FacetPro.kt` (testés contre un tirage de rayons indépendant), fiche A4 `FacetSheetPdf.kt`. Moteur WebGL `android/ring3d/src/gemlab.js` + `gem.js` (lancer de rayons sur la carte graphique ; `npm run build` produit `gemlab.js` et `ring3d.js`). **Rendu réaliste piloté au doigt, sans aucun curseur** : pierre roulée sous le doigt, deux doigts pour zoomer, double toucher pour la remettre de face, palette de couleur, valeurs à toucher ; `FacetRenderer` ne sert plus que de repli sans WebGL, aux captures et au pourcentage de lumière rendue. **Pierres à plusieurs couleurs** (`FacetZones.kt`, même calcul dans `gem.js`) : amétrine, tourmalines bi, tricolore et melon d'eau, saphir bicolore, ou n'importe quelle pierre à 2 ou 3 couleurs (côte à côte, cœur et écorce, de la table à la pointe) ; l'absorption se cumule zone par zone le long de chaque rayon, jamais de couleur peinte ; plan à piloter au doigt `FacetZoneMap` ; gardées avec la taille par un bouton (`FacetDesign.look`). Taille de départ « Rectangle à degrés » pour ces pierres (une taille ronde mélange les couleurs). **Conception : tout se règle en haut** (`WheelRuler` : la barre d'index se glisse au doigt, la passe tourne en direct ; symétrie et miroir commandent la passe en cours) — ne pas remettre ces réglages dans le panneau de coupe ; un seul bouton « Libre » y ouvre la saisie des index, pour recopier un diagramme existant. Le moteur règle sa finesse sur le temps mesuré et ne met jamais deux images en attente (sinon « l'application ne répond pas » sur un appareil lent). **« Mes tailles » ne reçoit que des tailles réalisées** : une taille de départ seulement ouverte n'y entre pas (`FacetPresets.isUntouched`).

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
import JSON depuis le menu). Accès réseau : SumUp (demande de Sébastien
le 04/10/2026, il encaisse au Tap to Pay) et, depuis le 14/12/2026, le widget tableau de bord qui lit `gemsofrod.com/api/tableau` — récupération des paiements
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
tout seul. **Chaînes et bijoux composés** (14/12/2026, retour de Sébastien : « il manque plein de choses pour créer des boucles personnalisées avec plusieurs chaînes », choix : chaîne entre 2 trous, pendants multi-chaînes, manchette, chaînes posées une à une) : `cfg.ear.chains[]` (`a`/`b` = `{hole}`, sans `b` la chaîne pend de `len` mm ; `drop` = creux, 1 à 3 `strands`, perles enfilées `beads`/`beadGem`, pièce au bout `end` : perle, pierre, goutte sertie, bille, étoile, lune, cœur) — maillons fins propres à l'oreille (`EAR_SPEC`), chaîne posée sur la peau là où elle passe devant, jamais dedans, anneau d'accroche ajouté tout seul sous chaque bijou ; bijou **pendant multi-chaînes** (`cascade` : barrette, gland ou éventail, longueurs dégradées / en V / égales, seulement aux trous d'où l'on pend, `DANGLE_OK`) ; **manchette d'oreille** sans trou (`manchette-haut/milieu/bas`, 1 à 3 bandes, lisse, perlée, pavée, pierre ou torsadée, à distance constante de la peau devant et derrière). Onglet « Chaînes (n) » de l'étape Bijoux (`ChainsPanel`, `EditorModel.selectEarChain`, toucher une chaîne l'ouvre) ; le rapport donne la longueur de chaque chaîne à couper. **Oreille libre** (19/12/2026, demande de Sébastien : « crée moi-même les boucles d'oreille avec les éléments que je veux et les positionner sur l'oreille », « et aussi des chaînes comme le principe du collier libre ») : **« + Percer ici »** (étape Trous, `EditorModel.earPierce`) — toucher l'oreille perce un trou `p1`, `p2`… à cet endroit (`J.p = [x, y]` en mm, ramené sur l'oreille s'il tombe à côté ; `CUSTOM`/`isCustom` dans `piercing.js`) ; **outil Déplacer** sur l'oreille (cibles `earJ:<trou>` bijou, `earE:<trou>:<i>` élément d'une création libre, `earC:<chaîne>:<k>` élément posé sur une chaîne : flèches X/Y qui restent sur la peau, anneau = tourner) ; **création libre** élément par élément (`FREE_KINDS` : pierre, bille, perle, motif du catalogue, barrette sertie ou lisse, pampille) reliés par un fil ; **chaînes comme le collier libre** : « + Chaîne : touchez deux points » (`startEarChain`), un point = bijou `{hole}`, élément `{hole, el}` ou autre chaîne `{chain, t}` (seulement une chaîne plus ancienne), la peau nue au 2e point donne une chaîne qui pend jusque-là ; éléments posés le long (`items[]`, `CHAIN_ITEMS` : perle enfilée, pierre sertie entre deux anneaux, pampille, breloque ; `t` 0–1). Captures `oreille-percer`, `oreille-creation`, `oreille-chaines-libres`, `oreille-deplacer`. **Pièces du collier sur les chaînes et chaîne sous le lobe** (20/12/2026, demande de Sébastien d'après des photos de boucles « double chaîne » : « utilise le même principe de fonctionnement que les colliers pour les éléments ») : `CHAIN_ITEMS` reprend les pièces du collier libre à l'échelle de l'oreille — perle sur clou, grappe, gland, pendentif serti (cabochon), médaille (lisse, rebord, perlée, pierre), initiale (polices du collier), barrette, cadenas, en plus de perle enfilée, pierre sertie, pampille et breloque — chacune pend d'aplomb, au bout d'une chaîne d'accroche `len` au choix, sens au quart de tour `turn` (`hangingBody`) ; faces de médaille, barrette et cadenas légèrement bombées (une face plate polie ne renvoie que le fond sombre du studio) ; **chaîne arrière** : `b = {hole, back: true}` (« Va jusqu'à : derrière, au fermoir », chip « + Chaîne sous le lobe ») — la chaîne part devant, passe sous le bord de l'oreille et remonte au fermoir où une boucle soudée la tient (`wrapPath`, `info.backHook`), 1 à 3 brins, `drop` = creux sous le lobe ; refusée (alerte « trop loin du bord ») si le bord est à plus de 22 mm sous le trou. Captures `oreille-chaine-arriere`, `oreille-pieces`, `toucher-oreille-arriere-profil`. Oreille ni pesée ni exportée ; tests `scripts/test-ear.mjs` (902 oreilles, lancés par `npm test`).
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

---

## Site gemsofrod.com — boutique en ligne sur mesure (`site/`)

Demandé le 09/12/2026 par Sébastien : remplacer la boutique en ligne SumUp
(domaine `gemsofrod.com` chez LWS, aujourd'hui relié à SumUp) par un site codé
sur mesure, design libre et luxueux (thème « Rubis nuit » choisi par lui :
bordeaux, vieux rose, or champagne ; Cormorant Garamond + Jost ; boutons à reflet
doré et onde au toucher), hébergé gratuitement (Cloudflare Pages prévu), paiement
gardé chez SumUp pour que l'app Gestion continue de voir les ventes. Travailler
« comme si on mettait en ligne dès le début » : catalogue réel repris de la
boutique SumUp par `site/tools/import_sumup.py` (34 articles, photos, textes et
fiches techniques de Sébastien), site généré par `site/tools/build.py` dans
`site/dist/` (ignoré par git). Logo fourni par Sébastien (monogramme GR doré au
diamant), détouré dans `site/public/img/logo/`. Aperçu à son lien d'artifact
« Gems of Rod — Aperçu du site », republié à chaque étape. Ne jamais mettre de
clé API ni de donnée client dans `site/` (dépôt public) ; l'email affiché vit
dans `site/data/maison.json`. Paiement (09/12/2026) : fonctions Cloudflare
`site/functions/api/` (paiement SumUp hébergé, prix recalculé côté serveur, pièce
unique jamais retirée mais affichée « Vendue » (demande de Sébastien), articles en plusieurs exemplaires
(loupes…) décomptés via `site/data/stock.json`, paiements
concurrents annulés chez SumUp avec message « vendue avant votre paiement », double
paiement simultané signalé « à rembourser », webhook revérifié chez SumUp, emails Resend facultatifs) ;
réglages KV `ORDERS`, `SUMUP_API_KEY`, `SUMUP_MERCHANT_CODE`, `RESEND_API_KEY`,
`MAIL_FROM` dans Cloudflare uniquement. Pages légales générées par
`site/tools/pages.py` : une info légale manquante s'affiche « à compléter », ne
jamais l'inventer. Polices hébergées sur le site. Domaine (09/12/2026) : enregistré chez LWS, DNS
chez Cloudflare ; les lignes de la messagerie LWS (mail, imap, pop, smtp, MX, SPF, DKIM,
DMARC) restent en « DNS only », ne jamais les passer en « Proxied ». Lettre
d'information (10/12/2026) : inscriptions du site ajoutées à la liste Brevo n° 2 (compte
gratuit de Sébastien, réglages `BREVO_API_KEY` secret + `BREVO_LIST_ID` dans Cloudflare) ;
lettre mensuelle (format validé par Sébastien le 13/12/2026) : une pierre, son histoire, un bijou historique et une pièce du stock en avant ; signée « Gems of Rod » ; HTML aux couleurs du site dans `data/drafts/newsletters/`, photos hébergées dans `site/public/img/lettre/<mois>/` (vraies photos uniquement : celles de Sébastien et, pour le bijou historique, une image du domaine public avec sa source) ; faits historiques sûrs seulement, « selon la tradition » pour les légendes. Claude la rédige, la montre à Sébastien, puis après sa validation crée la campagne par l'API Brevo (clé injectée par le réseau de la session, jamais dans le code), envoie un test à gemsofrod@gmail.com et la programme. Décembre 2026 : le spinelle (Rubis du Prince Noir), campagne n° 2, programmée le 18/12/2026 à 9 h. Janvier 2027 : le grenat (fermoirs de Sutton Hoo), campagne n° 3, programmée le 04/01/2027 à 9 h. Février 2027 : l'améthyste (anneau pastoral du musée de Cluny), campagne n° 4, programmée le 02/02/2027 à 9 h. Mars 2027 : l'aigue-marine (intaille de Julie, BnF ; photo Sailko CC BY-SA 3.0), campagne n° 5, programmée le 02/03/2027 à 9 h. Avril 2027 : le diamant (le Régent, Louvre ; photo Shonagon CC0), campagne n° 6, programmée le 01/04/2027 à 9 h. Mai à décembre 2027 (campagnes n° 7 à 14, programmées à 9 h ; photos des bijoux historiques du Met en domaine public, sauf le saphir Logan, Smithsonian) : émeraude (Couronne des Andes, 03/05), pierre de lune (broche franque, 01/06), rubis (bague gimmel du XVIe siècle, 01/07), péridot (intaille de Méduse, 02/08), saphir (saphir Logan, 01/09), opale (vase Magnolia de Tiffany, 01/10), topaze (intaille d’Hermès, 02/11), turquoise (pectoral de Sithathoryounet, 01/12). Apostrophes typographiques (’) dans le texte des lettres. Amétrine : ne jamais la présenter comme une simple nuance d'améthyste (remarque de Sébastien : mélange né d'une chauffe naturelle ou artificielle). Dans Cloudflare,
« Retry deployment » sur une ligne ancienne remet cette ancienne version en ligne : ne relancer
que la ligne du haut. Accueil immersif (10/12/2026, validé par Sébastien sur la page test « accueil animé ») : logo en ouverture sur la photo de l'amétrine « Jenny » (depuis le 15/12/2026 à sa demande, à la place du grenat à la brucelle ; `hero-jenny.webp` portrait pour téléphone, `hero-jenny-large.webp` pour écrans larges et tablettes, photo à taille réelle fondue dans un décor flouté ; image de partage `partage-jenny.jpg` 1200×630), manifeste qui s'allume, pièces 01/06 au défilement, atelier, portrait, sur mesure, univers, vitrine horizontale ; `site/src/home.css` + `home.js` (classes `x-`), pièces et vitrine choisies dans `maison.json` (`accueil_pieces`, `accueil_vitrine`, une pièce vendue disparaît d'elle-même) ; page « Notre histoire » (`histoire.html`, faits donnés par Sébastien uniquement : passion née au confinement, autodidacte, officielle en mars 2024) ; photos et cartes du site à coins arrondis et liseré or. Ouverture « La genèse » (15/12/2026, choisie par Sébastien après une présentation Claude Design) : avant l'accueil, des points de lumière tirés de la photo de l'amétrine « Jenny » se rassemblent en pierre, la vraie photo apparaît (à sa taille réelle, jamais agrandie : netteté), puis le logo et la phrase ; couleurs estompées, pas de rayons ; une fois par visite (`sessionStorage gor-intro`, rejouée avec `?intro` dans l'adresse), passée au toucher après 1,2 s, en version douce (photo, logo et phrase en fondu, sans particules) si le téléphone demande moins d'animations, absente si la pièce est vendue ; réglée par `accueil_ouverture` de `maison.json` (pièce, photo, boîte de la pierre dans la photo, phrase traduite dans les 8 langues). Page « Tarifs » (`tarifs.html`, 10/12/2026, demande de Sébastien) : grille de taille et de sertissage tirée de `site/data/tarifs.json` (copie publique de `backend/app/pricing.py`, à modifier ensemble ; clause de casse mot pour mot) et cours des métaux **actualisé automatiquement** par la fonction `site/functions/api/cours.js` (gold-api.com + taux BCE frankfurter.dev, sans clé, cache 30 min ; repli sur les valeurs relevées dans `tarifs.json` si la source ne répond pas) — cours indicatif, jamais une offre ferme. **Simulateur de tarif** en tête de page (10/12/2026, demande de Sébastien ; `site/src/simu.js`, réglages `simulateur` de `tarifs.json`) : taille (pierre → catégorie, poids, prestation, urgence, photo, certificat) + sertissage en option ; règle confirmée par Sébastien : prix = forfait de la tranche + supplément × (poids − début de la tranche) ; émeraude > 10 ct « sur devis » ; estimation indicative avec bouton « Demander ce devis » (email prérempli). Section **« Les tailles en détail »** (10/12/2026, demande de Sébastien) : 7 tailles classiques et 4 spéciales décrites (`tailles` de `tarifs.json`), dessinées facette par facette en SVG par `site/tools/cuts.py` (aspect « rendu », couleurs du site) ; enrichie le 10/12/2026 en s'inspirant de la présentation de FacetFinder (sans reprendre ses images) : 19 tailles en 5 familles filtrables (brillant, à degrés, fantaisie, sans facettes, travaux), repères L/l et nombre de facettes ; trillion au tarif fantaisie comme dans `pricing.py` ; princesse, radiant, Asscher, baguette, hexagone, rose et briolette « tarif confirmé sur devis » tant que Sébastien ne les a pas classées. Référencement Google (10/12/2026) : adresses sans « .html » partout (canonical, sitemap, liens internes, données structurées — `clean()` dans `build.py`, Cloudflare redirige `.html` en 308), sitemap avec dates et photos, Open Graph sur toutes les pages, données structurées magasin en ligne + site, fil d'Ariane et offres avec livraison et retours 14 jours (`OFFER_TERMS`) ; fiche Google Business Profile (déjà validée, catégorie Lapidaire) reliée par `fiche_google` de `maison.json` (sameAs + lien « Avis Google » du pied de page) ; flux Google Merchant Center `/google-produits.xml` (pièces disponibles, refait à chaque build). **Site en 9 langues** (12/12/2026, demande de Sébastien : drapeau en haut de page + vraie traduction) : fr, en, es, it, de, pt, ru, nl, zh, une version par langue (`/en/`, `/es/`… indexables, hreflang, sitemap multilingue) ; le site est généré en français puis traduit au build par `site/tools/i18n.py` avec les dictionnaires `site/i18n/<langue>.json` (texte français → traduction ; prix, poids et mesures traduits automatiquement) ; textes JavaScript passés par `tr()` ; pages légales avec mention « seule la version française fait foi » ; retour de paiement SumUp dans la langue du client. **Règle : tout nouveau produit ou texte du site se traduit dans les 8 langues dans la même livraison** — `python3 tools/i18n.py manquants <langue>` liste les textes à ajouter (un texte non traduit reste en français, sans casser la page). Instagram et TikTok (@gems.of.rod) en icônes dans le pied de page. Noms des pièces affichés sur le site (12/12/2026, validés par Sébastien) : `site/data/noms.json` (slug → nom, forme « Pierre couleur forme, poids ct »), appliqué par `build.py` et `lib/shop.js` (emails de commande) ; les articles SumUp et l'app Gestion gardent leurs noms d'origine — un nouveau produit reçoit son nom dans ce fichier et sa traduction dans les 8 langues. Boutique et fiche (12/12/2026, choix de Sébastien) : ligne sous le nom et couleurs de chaque pièce dans `site/data/cartes.json` (origine seulement si la fiche la donne ; un nouveau produit y reçoit sa ligne et ses couleurs), filtre par couleur combiné aux catégories, photos plein écran avec zoom (pincer, toucher deux fois, glisser ; lit `data-hd` si une version HD existe), barre d'achat fixe sur téléphone, « En stock » masqué pour les pièces uniques ; pastille « Vendu par lot » au lieu de « Pièce unique » pour les articles dont le slug commence par `lot-` (15/12/2026, `badge()` dans `build.py`). Photos SumUp limitées à 640 px : la haute qualité demande les originaux de Sébastien. Contrôle qualité du 14/12/2026 (liste de Sébastien) : vignettes 400 px (`tools/thumbs.py`, à relancer après de nouvelles photos), en-têtes `_headers` (HSTS, cache), anti-spam (champ piège, délai, limite par IP), bandeau d'information cookies (le site n'en dépose aucun ; audience mesurée par Cloudflare Web Analytics, sans cookie — ne jamais ajouter d'outil à cookies sans un vrai choix Accepter/Refuser), anciennes adresses SumUp redirigées (`_redirects`), un seul bouton plein sur l'accueil (« Boutique » de l'en-tête). **Tableau de bord privé** (14/12/2026, demande de Sébastien : ventes, visites, cours des métaux, lettre) : `site/functions/api/tableau.js` (clé `DASH_KEY` dans Cloudflare, plus `CF_API_TOKEN`/`CF_ACCOUNT_ID` pour les visites ; relevé quotidien dans le KV pour les courbes), affiché en fond d'écran Windows animé (`site/tableau/`, paquet Lively Wallpaper `/tableau/gems-of-rod-tableau.zip`, aperçu `/tableau/#demo`, hors index) et en widget Android dans l'app Gestion (`widget/TableauWidget.kt`, clé saisie dans le menu ⋮).  **Sécurité** (19/12/2026, audit demandé par Sébastien) : clé `DASH_KEY` lue seulement dans l'en-tête `x-cle` (plus jamais dans l'adresse), comparée en temps constant, 10 essais ratés par heure et par IP puis blocage (`checkKey` dans `lib/shop.js`, aussi exigée pour le diagnostic GET `/api/lettre`) ; suivi de commande et webhook SumUp limités en ne comptant que les échecs (`blocked`/`strike`, pas d'écriture KV à chaque visite) ; redirection de paiement acceptée seulement vers `*.sumup.com` ; CSP et Cross-Origin-Opener-Policy dans `_headers` (`build.py`) — toute nouvelle source externe (script, police, API appelée par le navigateur) doit y être ajoutée. Effets **« écrin »** sur tout le site (20/12/2026, validés par Sébastien d'après un modèle de code qu'il a envoyé, construits avec le seul contenu existant) : `src/fx.css` + `fx.js` (grain, or liquide sur les mots en italique des titres, titres en masque, bandeau double sens fait des univers de la boutique sur l'accueil, reflet doré à la souris sur cartes, vitrine et chiffres ; rien ne bouge si le téléphone demande moins d'animations). Lettre d'information en bas de **toutes** les pages (`letter_band`/`nl_form` dans `build.py`) et fenêtre d'invitation (`nl_pop`, site.js : après 25 s ou la moitié de la page, une fois, revient 60 jours après un refus, jamais si inscrit ni sur commande/merci). **Comptes clients** (20/12/2026, demande de Sébastien, facultatifs) : page `compte.html` (noindex, icône en haut sur ordinateur, « Mon compte » dans le menu et le pied de page) + `functions/api/compte.js` (mot de passe PBKDF2 100 000 tours, session en cookie HttpOnly `gor_s` 30 jours dont seule l'empreinte est dans KV, Origin vérifié, 10 essais ratés/h/IP, oubli et inscription muets sur l'existence d'un compte, commandes visibles seulement après confirmation de l'email ; index `cmds:<email>` tenu par `checkout.js`) ; emails du compte par Resend si réglé, sinon Brevo transactionnel (expéditeur vérifié gemsofrod@gmail.com) ; messages renvoyés en codes traduits par `src/compte.js` ; la commande se préremplit pour un client connecté ; à l'ouverture de la page commande (panier non vide, visiteur non connecté), une fenêtre propose de créer son compte ou de se connecter avant de commander (21/12/2026, demande de Sébastien) — toujours facultative (« Continuer sans compte »), une fois par visite (`sessionStorage gor-acask`), `#acAsk` dans `pages.py` `commande()` ; bandeau cookies et confidentialité mentionnent ce seul cookie strictement nécessaire. **Refonte « tout est taillé »** (23/12/2026, validée par Sébastien sur vidéo ; remplace l'accueil immersif, la genèse et la vitrine horizontale décrits plus haut, ainsi que l'or liquide, le grain et les polices Cormorant/Jost) : `src/refonte.css` chargée en dernier sur toutes les pages (police Geologica dont les lettres s'aiguisent, coins coupés « taille émeraude », boutons clairs, or réservé au logo et aux arêtes, fond bordeaux gardé) ; accueil `src/gem.js` (pierre et bague en lancer de rayons WebGL2) + `src/home.js` : pierre brute taillée au défilement, on y entre, pièces dont la photo se retourne facette par facette avec la couleur de la page (`accueil_teintes`), boutique « Par la couleur », bague sur mesure qui se forme et tourne sous le doigt ; finesse ajustée à l'appareil, images fixes en secours ; `accueil_ouverture` et `accueil_vitrine` n'existent plus. **Accueil « film »** (skill « 3d premium website » choisie par Sébastien ; publié puis retiré le 23/12/2026 car saccadé sur son PC, **remis en ligne le 24/12/2026 à sa demande** ; remplace l'accueil « tout est taillé » : pierre taillée au défilement, `gem.js` et `home.js`, gardés dans l'historique git) : logo GR en verre grenat et or filmé en 3D, piloté au défilement (`src/film.js`, `src/film.css`, `public/film/`, `tools/film.py`), 5 chapitres dont ses 4 activités, puis pièces filtrées par couleur, 8 services, 3 étapes, questions et demande de devis (même envoi que la page Tarifs). Sur ordinateur, images décodées d'avance par `src/film-worker.js` : fluide même sans carte graphique. Le reste du site garde le style « tout est taillé ». **Pierres confiées et demandes de devis** (24/12/2026, demandes de Sébastien) : article 9 des CGV (acompte de 30 % sans seuil, clause de casse signée, 14 jours à compter de la commande) ; formulaire de demande de devis sur la page Tarifs et sur l'accueil (`functions/api/demande.js`), accusé de réception dans la langue du client avec le document à signer (`tools/accord.py` → `public/documents/`, à relancer si la clause, l'acompte ou la validité changent). **Page « Faire tailler une pierre »** (26/12/2026, validée par Sébastien) : `faire_tailler()` dans `build.py`, prix calculés depuis `tarifs.json`, formulaire `src/devis.js` (même envoi que Tarifs). **Référencement** (25/12/2026) : vraie date de chaque page dans `site/data/dates.json` (réécrit par `build.py`, à versionner avec la modification), commande et merci hors de Google, adresses `pages.dev` en noindex, `www` redirigé vers `gemsofrod.com` par une règle Cloudflare. Voir `site/README.md`.
