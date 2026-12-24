# Site gemsofrod.com — boutique en ligne Gems of Rod

Site statique sur mesure (thème « Rubis nuit », bordeaux et or) qui remplacera
la boutique en ligne SumUp sur `gemsofrod.com`. Aucune dépendance à installer
pour le construire : Python 3 suffit (Pillow seulement pour l'import des photos).

## Commandes

```bash
python3 site/tools/import_sumup.py   # reprend catalogue + photos depuis gemsofrod.com (SumUp)
python3 site/tools/build.py          # génère le site dans site/dist/
```

- `data/catalogue.json` : les 34 articles repris de SumUp (nom, prix, catégorie,
  textes, fiche technique, photos). Régénéré par l'import, ne pas éditer à la main.
- `data/maison.json` : réglages de la maison (conditions affichées, pièces mises
  en avant sur l'accueil, durée de validité des devis, acompte, liens) et l'email de contact
  officiel affiché sur le site.
- `public/` : photos produits (WebP, 640 × 480 comme chez SumUp), logo détouré,
  photos de la maison. Copié tel quel dans `dist/`.
- `src/site.css`, `src/site.js` : styles et script (panier, menu, filtres,
  galerie), sans bibliothèque.

- `tools/pages.py` : pages commande, merci et pages légales (mentions légales,
  CGV, livraison et retours, confidentialité). Une information légale absente de
  `maison.json` (`legal`, `livraison`, `expedition_sous_jours_ouvres`) s'affiche
  surlignée « à compléter » et le build en donne la liste : rien n'est inventé.
- `public/fonts/` : Geologica, Cormorant Garamond et Jost hébergées sur le site (licence OFL),
  aucun appel à Google Fonts.

## Refonte « tout est taillé » (23/12/2026)

Validée par Sébastien sur une vidéo de démonstration. `src/refonte.css` est chargée en dernier sur
toutes les pages et donne le style : police Geologica (axe SHRP : les lettres passent de rondes à
taillées ; latin + cyrillique, licence OFL), coins coupés comme une taille émeraude (`--oct`, `--cut`),
texte et boutons clairs, or réservé au logo et aux arêtes.

Accueil (`build.py` `home()`, `src/film.css` + `src/film.js`, classes `k-`, GSAP 3.15.1 + ScrollTrigger servis par le site) :
1. film piloté au défilement : le logo GR en verre grenat et arêtes d'or avec son diamant, en 5 plans d'un seul
   mouvement ; un chapitre de texte fixe par plan (Gems of Rod, Pierres, Taille, Sertissage, Sur mesure) ;
2. « En vente aujourd'hui » (6 pièces, filtre par couleur), 8 services, 3 étapes, atelier, questions, demande de devis
   (même envoi que la page Tarifs ; `BESOINS` et `BUDGETS` de `demande.js` suivent l'ordre des boutons).

Film : `public/film/f1-5` (ordinateur 1440×810 à 48 i/s, `-m` téléphone 608×1152 à 24 i/s, 1 à 4 Mo par plan, décodage rapide pour suivre
le doigt même en 4G ; `glide()` de `film.js` lisse les crans de la molette). Sur ordinateur, `film-worker.js` décode `f1-5.bin` (mêmes images que les mp4, WebCodecs) en avance et les dessine hors du fil de la page, car faire sauter une `<video>` d'instant en instant saccade avec les cartes graphiques ; la `<video>` reste pour le téléphone et en secours, monté par `tools/film.py`, qui écrit aussi `src/film-data.js`. Animations réduites ou économie de données :
images fixes, aucune vidéo chargée. Filmer la page : défilement `behavior:'instant'`, sinon l'image tremble.

## Paiement et commandes (Cloudflare Pages Functions)

- `functions/api/checkout.js` : recalcule le prix depuis le catalogue (jamais celui
  du navigateur), refuse une pièce déjà vendue ou un pays sans frais de port, crée
  un paiement SumUp hébergé (Hosted Checkout) et renvoie le client vers SumUp.
- `functions/api/sumup-webhook.js` : SumUp prévient du paiement ; le statut est
  relu chez SumUp avant d'être cru. Pièce marquée vendue, emails envoyés une fois.
- Stock : chaque article est une pièce unique, sauf ceux listés dans
  `data/stock.json` (quantité disponible en ligne + date « depuis »). Chaque vente
  en ligne décompte une unité ; l'article s'affiche « Vendue » une fois épuisé.
  Réassort : nouvelle quantité et nouvelle date (le compteur repart de zéro).
- Pièce vendue : jamais retirée du site, affichée « Vendue » (boutique, fiche,
  panier). Plusieurs clients peuvent ouvrir le paiement d'une même pièce ; dès que
  l'un paie, les paiements des autres sont annulés chez SumUp (rien débité) et
  leur page affiche « vendue avant votre paiement ». Si deux paiements passent à
  la même seconde, le second est marqué « à rembourser » (email à la maison et
  excuses au client) : le remboursement se fait à la main depuis SumUp.
- `functions/api/commande.js` : statut d'une commande pour la page merci (sans
  donnée personnelle). `vendus.js` : pièces vendues. `lettre.js` : inscription à
  la lettre avec consentement (gardée dans KV, puis ajoutée à la liste Brevo).
- `lib/shop.js` : outils communs et emails (Resend, facultatif).

Réglages Cloudflare (jamais dans le code, le dépôt est public) : espace KV lié
sous le nom `ORDERS` ; variables `SUMUP_API_KEY` (secret), `SUMUP_MERCHANT_CODE`,
et pour les emails `RESEND_API_KEY` (secret) + `MAIL_FROM` (domaine vérifié chez
Resend par DNS), et pour la lettre `BREVO_API_KEY` (secret) + `BREVO_LIST_ID`
(numéro de la liste « Lettre Gems of Rod » dans Brevo). Sans ces réglages, le site s'affiche et refuse poliment le paiement.

Lettre d'information (10/12/2026) : envoyée par Brevo (offre gratuite, 300 emails
par jour, compte de Sébastien). Rédigée chaque mois par Claude aux couleurs du site,
relue et envoyée par Sébastien depuis Brevo, qui ajoute la désinscription en un clic.
Une inscription faite alors que Brevo n'était pas réglé reste dans KV avec
`brevo: false`, à rajouter dans Brevo.

Les paiements restant chez SumUp, l'app Gestion continue de voir les ventes.

## Publication prévue

Cloudflare Pages (gratuit, usage commercial autorisé) : dossier racine `site`,
commande de build `python3 tools/build.py`, dossier publié `dist`.
Projet créé le 09/12/2026 : `gems-of-rod` (adresse provisoire
https://gems-of-rod.pages.dev), relié au dépôt GitHub, déploiement automatique à
chaque enregistrement. Espace KV `gems-of-rod-commandes` lié sous le nom `ORDERS`.
Attention, le dossier publié est `dist` (relatif à `site`), pas `site/dist`.

Domaine (09/12/2026) : `gemsofrod.com` reste enregistré chez LWS, mais ses
serveurs DNS sont ceux de Cloudflare (`lina.ns.cloudflare.com`,
`zod.ns.cloudflare.com`), DNSSEC désactivé chez LWS. La zone importée chez
Cloudflare garde la messagerie LWS : `mail` (A 193.203.239.100), `imap`, `pop`,
`smtp`, `ftp`, MX, SPF, DKIM, DMARC, tous en « DNS only » — ne jamais les passer
en « Proxied », l'email cesserait de fonctionner. Le TXT `google-site-verification`
est gardé pour la Search Console. Les lignes `@` et `www` pointaient vers la
boutique SumUp et sont remplacées par les domaines personnalisés du projet Pages.
`dist/_redirects` (généré par `build.py`) renvoie les anciennes adresses SumUp
`/product/<slug>` vers `/produit/<slug>.html` (301).
En ligne sur gemsofrod.com depuis le 09/12/2026 (domaines personnalisés
`gemsofrod.com` et `www.gemsofrod.com` du projet Pages, règle de redirection
www → gemsofrod.com dans Cloudflare).

## Reste à faire

1. Compléter `maison.json` : identité légale, SIRET, TVA, médiateur, frais de
   port et délai d'expédition.
2. Source du catalogue après la bascule : l'import lit aujourd'hui la boutique
   SumUp sur gemsofrod.com, qui ne sera plus là ; passer à l'export Excel SumUp
   ou éditer le catalogue directement.
3. Sitemap `https://gemsofrod.com/sitemap.xml` à envoyer dans la Search Console.

## Tarifs et cours des métaux

`tarifs.html` est générée depuis `data/tarifs.json` (copie publique de la grille de
`backend/app/pricing.py` : modifier les deux ensemble). Le cours des métaux se met à jour
tout seul : la page appelle `/api/cours` (`functions/api/cours.js`), qui lit le cours spot
sur gold-api.com et le taux dollar→euro de la BCE sur frankfurter.dev (gratuits, sans clé),
gardé 30 minutes en cache. Si la source ne répond pas, la page affiche les valeurs
relevées dans `tarifs.json` (`metaux_releve`).

### Simulateur de tarif

En tête de `tarifs.html` : `src/simu.js` calcule une estimation indicative à partir de
`data/tarifs.json` (bloc `simulateur` + grille `categories`). Règle de calcul confirmée par
Sébastien le 10/12/2026 : prix de taille = forfait de la tranche + supplément par carat ×
(poids − début de la tranche) ; tranches 0–1, 1–3, 3–10, plus de 10 ct ; émeraude au-delà de
10 ct « sur devis ». Le bouton « Demander ce devis » ouvre un email prérempli.

### Les tailles en détail

Section `#tailles` de `tarifs.html`, données `tailles` de `data/tarifs.json` (`familles`,
`tarifs`, `liste` : nom, famille, rapport L/l, nombre de facettes, description, atout, à
savoir, clé de tarif). Dessins vue de dessus calculés facette par facette par
`tools/cuts.py` (une teinte par facette selon son orientation ; planche de contrôle :
`python3 tools/cuts.py > planche.html`). Filtres par famille dans `src/simu.js`. Les
tailles sans tarif dans la grille de Sébastien affichent « Tarif confirmé sur devis ».

## Traduction (9 langues)

Le site est construit en français, puis `build.py` appelle `localise()` qui écrit
`dist/<langue>/…` pour chaque langue dont `i18n/<langue>.json` existe (en, es, it,
de, pt, ru, nl, zh). Chaque dictionnaire associe un texte français (morceau de HTML
avec ses balises en ligne) à sa traduction ; prix, poids, mesures et « photo N » se
traduisent tout seuls. Les textes JavaScript passent par `tr('…')` (`site.js`,
`simu.js`, script des tarifs).

Après l'ajout d'un produit ou d'un texte :

```bash
python3 tools/build.py                 # écrit i18n/.cles.json et compte les manquants
python3 tools/i18n.py manquants en     # textes à traduire (JSON), idem pour chaque langue
```

Ajouter les traductions dans `i18n/<langue>.json` en gardant balises, liens et
marqueurs (`{p}`, `{m}`, `{n}`, `{noms}`, `{ref}`, `{mm}`, `%1`, `%2`). Un texte non
traduit reste en français. Les pages légales portent une note « seule la version
française fait foi ».

## Référencement (SEO)

- Adresses publiques sans `.html` (`clean()` dans `tools/build.py`) : canonical, `og:url`, sitemap, JSON-LD et liens internes. Cloudflare Pages redirige `x.html` → `x` (308), Google doit recevoir l'adresse finale.
- `sitemap.xml` : pages principales et pièces disponibles, `lastmod` et photos (`image:image`).
- JSON-LD : `OnlineStore` + `WebSite` sur l'accueil, `Product` + `BreadcrumbList` sur chaque fiche, offres avec frais de port (`maison.json` → `livraison.FR`) et retours 14 jours (`OFFER_TERMS`).
- À faire côté Sébastien : Google Search Console (validation du domaine par DNS Cloudflare, envoi du sitemap) et fiche Google Business Profile.
- Flux produits Google Merchant Center : `https://gemsofrod.com/google-produits.xml` (pièces disponibles, prix, photos, livraison 9 €), refait à chaque build ; à déclarer dans Merchant Center comme « flux programmé ».

## Qualité, sécurité et mesure d'audience (14/12/2026)

- **Photos** : `python3 tools/thumbs.py` crée une version 400 px (`-400.webp`) de chaque photo
  produit ; `build.py` l'annonce en `srcset` (cartes, vignettes de l'accueil). À relancer après
  l'ajout de photos. Logo et monogramme ont aussi une version légère (`logo-480.webp`, `monogramme.webp`).
- **En-têtes** : `dist/_headers` (généré) impose le HTTPS aux navigateurs (HSTS, sans les
  sous-domaines de la messagerie LWS), ajoute les protections de base et un cache long pour
  `assets/` et `fonts/` (fichiers versionnés `?v=`), 7 jours pour `img/`.
- **Anti-spam** : champ piège invisible (`gor_verif`), délai minimum de 2 s et limite par IP
  (`isBot`, `tooMany` dans `lib/shop.js`) sur la lettre (5/h) et le paiement (20/h).
- **Mesure d'audience** : Cloudflare Web Analytics, activé côté Cloudflare (injecté
  automatiquement, sans cookie). Le site ne dépose aucun cookie : le bandeau
  (`#cookieNote`, affiché une fois) informe et renvoie à `confidentialite#cookies`. Si un outil
  avec cookies est ajouté un jour, il faudra un vrai choix Accepter / Refuser avant de le charger.
- **Appel à l'action** : le bouton doré « Boutique » de l'en-tête est le seul bouton plein de
  l'accueil ; les autres boutons de l'accueil restent en contour.

## Tableau de bord privé (14/12/2026)

Demandé par Sébastien : un tableau de bord sur son fond d'écran Windows et en widget Android,
avec ventes, visites du site, cours des métaux et lettre d'information.

- **Données** : `functions/api/tableau.js` (`GET /api/tableau`, clé dans l'en-tête `x-cle`,
  cache 4 min, lu toutes les 5 min par le fond d'écran et le widget, `?frais=1` pour forcer). Sources : SumUp (paiements réussis, 30 jours + mois en
  cours / précédent), Cloudflare Web Analytics (API GraphQL), `cours.js` (métaux), Brevo (liste 2 et
  dernières campagnes). Une source en panne renvoie `{erreur}` sans bloquer les autres. Un relevé
  par jour (or, argent, platine, inscrits) est gardé 400 jours dans le KV `ORDERS` (`tb:AAAA-MM-JJ`)
  pour tracer les courbes des métaux et des inscrits.
- **Réglages Cloudflare** (jamais dans le dépôt) : `DASH_KEY` (secret, longue phrase choisie par
  Sébastien), `CF_API_TOKEN` (jeton « Account Analytics : Read »), `CF_ACCOUNT_ID`, et
  `CF_SITE_TAG` si plusieurs sites sont mesurés. Sans `DASH_KEY`, l'adresse répond 503. Un réglage ajouté ou modifié ne compte qu'au déploiement suivant :
  relancer la ligne du haut de « Deployments », ou envoyer une nouvelle version du site.
- **Fond d'écran Windows** : dossier `tableau/` (page autonome + `LivelyInfo.json` +
  `LivelyProperties.json`), copié dans `dist/tableau/` et empaqueté en
  `https://gemsofrod.com/tableau/gems-of-rod-tableau.zip` à importer dans Lively Wallpaper
  (gratuit, Microsoft Store). Clé et image de fond : clic droit → Personnaliser. Aperçu sans clé :
  `https://gemsofrod.com/tableau/#demo` (données d'exemple signalées). Hors index (robots + noindex).
- **Widget Android** : dans l'app Gestion (`android/gestion`, voir son README).

## Sécurité (19/12/2026)

- `DASH_KEY` : seulement en en-tête `x-cle`, comparée en temps constant, blocage d'une heure après 10 essais ratés par IP (`checkKey`, `lib/shop.js`). Protège `/api/tableau` et le diagnostic `GET /api/lettre`.
- `/api/commande` : 30 références inconnues par heure et par IP ; `/api/sumup-webhook` : 30 signalements inconnus par heure, chaque paiement toujours relu chez SumUp.
- Le navigateur ne suit la redirection de paiement que vers `https://*.sumup.com`.
- `_headers` : HSTS, CSP (sources du site + Cloudflare Web Analytics), COOP, X-Frame-Options, nosniff. Ajouter toute nouvelle source externe à la CSP, sinon le navigateur la bloque.

## Comptes clients (facultatifs)

Page `/compte` (`tools/pages.py` → `compte()`, script `src/compte.js`) et fonction `functions/api/compte.js`
(actions : inscription, verif, connexion, deconnexion, moi, oubli, reinit, profil, supprimer). Clés KV :
`user:<email>`, `sess:<empreinte>` (30 j), `verif:` (48 h), `reset:` (1 h), `cmds:<email>` (références de
commandes, écrites par `checkout.js`). Les emails partent par Resend (`RESEND_API_KEY` + `MAIL_FROM`) ou, à
défaut, par Brevo transactionnel (`BREVO_API_KEY`, expéditeur = email de `maison.json`). Rien à régler de plus
dans Cloudflare. Supprimer un compte n'efface pas les commandes (obligations comptables).

Sur la page commande, un visiteur non connecté avec un panier non vide voit une fenêtre « Créez votre compte
avant de commander » (`#acAsk`, `commande()` dans `pages.py`, code dans `src/site.js`) : créer un compte, se
connecter ou « Continuer sans compte ». Une seule fois par visite (`sessionStorage gor-acask`).

Ancien accueil « tout est taillé » (retiré le 24/12/2026, gardé dans l'historique : `gem.js`, `home.js`), sans carte graphique (ordinateur où WebGL manque ou reste trop lent) : même déroulé, avec 300 images calculées d'avance
(`public/img/taille/a.bin` puis `b.bin`, 3,9 Mo) par `tools/taille.cjs` puis `tools/taille.py` ; à refaire si `gem.js` ou la chronologie
de `home.js` change (reporter la version affichée dans `LITE`).

## Demande de devis (page Tarifs)

Formulaire « Demandez votre devis » sous le simulateur (`tarifs()` dans `build.py`, `src/simu.js`) et
fonction `functions/api/demande.js` : la demande part à `gemsofrod+devis@gmail.com` (même boîte, un
filtre Gmail la range dans le libellé « Demandes de devis » ; y répondre écrit au client), puis le client reçoit un accusé de réception dans sa langue (`data/demande-emails.json`) avec
le document à signer avant une taille (`public/documents/accord-taille-gems-of-rod.pdf`, en français,
page 2 = formulaire de rétractation). Un sertissage seul ne reçoit pas ce document. L'email au client
ne reprend jamais ce qui a été saisi (sinon le formulaire servirait à envoyer du spam). Limites : 5
demandes par heure et par IP, 3 accusés par jour et par adresse, champ piège. Copie de sécurité dans KV
(`demande:<réf>`) effacée au bout de 90 jours, comme l'annonce la page Confidentialité. Envoi par
`sendMail` (Resend, sinon Brevo).

Le document lit la clause de casse, la validité et l'acompte dans `data/` : après une modification,
relancer `python3 tools/accord.py` et committer le PDF.
