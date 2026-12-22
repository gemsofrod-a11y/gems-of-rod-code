# Gems of Rod — Assistant vocal (Android, autonome)

App Android **autonome** (usage personnel, pas de publication Play Store) qui
pilote Saphir à la voix — connexion Gmail directement dans l'app, appels
directs à l'API Anthropic, tri automatique en tâche de fond. **Plus de
serveur `backend/` à héberger** : tout tourne sur le téléphone, sauf l'IA
elle-même (Anthropic) qui reste un service payant à l'usage (voir plus bas).

Réécriture du 22/09/2026 à la demande de Sébastien (voir CLAUDE.md) : l'ancienne
version de cette app n'était qu'un client réseau pour `backend/`. Cette
version porte en Kotlin l'intégralité de la logique qui vivait côté serveur
(`backend/app/*.py`) — mêmes règles d'autonomie, même grille tarifaire, même
comportement.

## ⚠️ Avertissement important : code non compilé

Ce code a été écrit dans un environnement sans SDK Android installable
(téléchargement depuis `dl.google.com` bloqué par la politique réseau du
bac à sable) — **il n'a pas pu être compilé ni testé avant d'être livré.**
Chaque fichier a été relu attentivement à la main (cohérence des noms,
équilibre des accolades/parenthèses, signatures d'API), et les appels à
l'API Anthropic ont délibérément été faits en HTTP brut plutôt qu'avec le
SDK Java officiel — le format JSON de l'API Messages est bien connu, alors
que parier sur des noms de méthode précis d'un SDK qu'on ne peut pas
compiler aurait été un risque bien plus grand. Malgré ça, une vraie
première compilation dans Android Studio reste nécessaire pour attraper ce
qui a pu échapper à cette relecture. Si `./gradlew :assistant:assembleDebug`
échoue, l'erreur du compilateur pointera précisément l'endroit à corriger.

## Ce qui a changé par rapport à l'ancienne version

| Avant (client réseau) | Maintenant (autonome) |
|---|---|
| Connexion Gmail via un `token.json` généré sur ordinateur, côté serveur | Écran natif "Se connecter avec Google" dans l'app (`auth/GoogleAuthManager.kt`) |
| Appels Gmail/Anthropic via le serveur FastAPI (`backend/`) | Appels directs depuis le téléphone (`gmail/GmailClient.kt`, `ai/SaphirAgent.kt`) |
| Base SQLite du serveur | Base SQLite locale sur le téléphone (`data/LocalStore.kt`) |
| Tri automatique en tâche de fond serveur (toutes les 5 min, continu) | `WorkManager` périodique (toutes les 15 min minimum — plancher imposé par Android) |
| Réglages : URL du serveur + jeton d'accès | Réglages : connexion Google + clé API Anthropic |

## Coût : ce qui reste payant

Héberger `backend/` sur Render ne coûtait déjà rien (plan gratuit). Cette
version supprime même ce serveur. **Le seul coût réel, inchangé, est l'usage
de l'API Anthropic** (quelques centimes par conversation, quelques centimes
par email trié automatiquement — voir le détail donné à Sébastien dans la
conversation du 22/09/2026). Il n'existe pas de version gratuite de Claude à
l'usage : consultez console.anthropic.com → Facturation pour le coût réel.

**Réduction du coût (13/12/2026, choix de Sébastien)** :
- *Règles gratuites* (`triage/FreeRules.kt`, tests `FreeRulesTest`) : les
  cas évidents sont tranchés sans appeler Claude — publicité/newsletter
  (onglet Promotions de Gmail + envoi de masse, sujet non transactionnel)
  → désabonnement et corbeille ; notification automatique d'un service
  (onglets Notifications/Réseaux sociaux/Forums, adresse automatique ou envoi
  de masse) → étiquetée et archivée. Tout email qui parle de devis, commande,
  facture, rendez-vous, connexion, pierres ou bijoux… part chez Claude, même
  depuis une adresse « no-reply » (formulaire du site).
- *Claude Haiku pour le tri* (`AppConfig.TRIAGE_MODEL`) ; le modèle le plus
  capable (`AppConfig.ANTHROPIC_MODEL`) reste réservé à la conversation avec
  Saphir.
- *Cache du prompt* (`AnthropicClient`) : consignes, grille tarifaire et
  outils facturés ~10 % pendant 5 minutes après le premier appel.
- *Sans clé Anthropic* : le tri tourne quand même (analyse de sécurité et
  règles gratuites) ; les autres emails restent intacts dans la boîte.

## Installation et connexion Google

### Télécharger Saphir

Adresse fixe, toujours la dernière version (workflow `assistant-apk.yml`,
publié à chaque modification de `android/assistant`) :
https://github.com/gemsofrod-a11y/gems-of-rod/releases/download/assistant-latest/gems-of-rod-saphir.apk

Signée par la clé fixe `debug.keystore` de ce dossier, pour que chaque
nouvelle version s'installe par-dessus l'ancienne et que Google reconnaisse
l'app. Empreinte SHA-1 de cette clé :

    EA:B6:C1:A1:C0:92:1A:20:10:2A:FD:7D:B2:71:56:F8:C7:33:4B:0E

### Connexion Google (une seule fois, ~10 minutes)

Tant que ce n'est pas fait, l'écran Réglages l'indique en rouge et le bouton
« Se connecter avec Google » n'apparaît pas.

1. Ouvrir https://console.cloud.google.com avec le compte
   `gemsofrod@gmail.com`. Choisir le projet déjà utilisé pour `backend/`
   (s'il existe) ou en créer un nommé « Gems of Rod Saphir ».
2. **API Gmail** : menu ☰ → *API et services* → *Bibliothèque* → « Gmail
   API » → *Activer*.
3. **Écran de consentement** (*Google Auth Platform*) :
   - *Branding* : nom « Saphir », e-mail d'assistance `gemsofrod@gmail.com`.
   - *Audience* : type *Externe* ; ajouter `gemsofrod@gmail.com` comme
     utilisateur test ; puis **Publier l'application** (« En production »).
     En mode « Test », Google déconnecte l'app tous les 7 jours. L'app n'a
     pas besoin d'être vérifiée par Google pour un usage personnel.
   - *Accès aux données* : *Ajouter ou supprimer des champs d'application* →
     `https://www.googleapis.com/auth/gmail.modify`.
4. **Identifiant** : *Clients* → *Créer un client* → type **Android** :
   - Nom du package : `fr.gemsofrod.assistant`
   - Empreinte SHA-1 : la valeur ci-dessus
   - Rien à cocher dans *Paramètres avancés* : Saphir se connecte par la
     connexion Google intégrée au téléphone (services Google Play,
     `AuthorizationClient`), qui reconnaît l'app au nom du package et à la
     SHA-1. Google ne propose plus le « schéma d'URI personnalisé » sur les
     nouveaux clients Android (constaté le 13/12/2026), d'où l'abandon d'AppAuth.
   - *Créer*, puis copier l'**ID client** (`123456-abc….apps.googleusercontent.com`).
     Il est public (pas de secret pour un client Android).
5. Renseigner cet ID à **un seul endroit** : `googleOAuthClientId` en tête de
   `build.gradle.kts` (`AppConfig` en est déduit). Le workflow publie alors une nouvelle version.

### Premier lancement sur le téléphone

1. Ouvrir le lien de téléchargement, autoriser l'installation depuis le
   navigateur si Android le demande, installer.
2. Saphir → Réglages → **Se connecter avec Google** → `gemsofrod@gmail.com`.
   Google affiche « Google n'a pas validé cette application » : *Paramètres
   avancés* → *Accéder à Saphir*, puis accepter l'accès Gmail.
3. Toujours dans Réglages : **clé API Anthropic** (console.anthropic.com →
   Clés API) et, si vous le souhaitez, **clé VirusTotal** (facultative).
4. Le tri automatique démarre dès la connexion Google (toutes les 15
   minutes, en tâche de fond) ; autoriser les notifications pour recevoir
   les alertes de sécurité.

## Si la compilation échoue : points à vérifier en premier

Par ordre de risque décroissant (du plus probable au moins probable, selon
ce qui n'a pas pu être vérifié faute de compilateur) :

1. **Versions Gradle exactes** des nouvelles dépendances
   (`com.google.android.gms:play-services-auth:21.3.0`, `com.tom-roush:pdfbox-android:2.0.27.0`,
   `androidx.security:security-crypto:1.1.0-alpha06`,
   `androidx.work:work-runtime-ktx:2.9.1`) dans `build.gradle.kts` : si une
   version précise n'existe plus sur Maven Central, Android Studio proposera
   la version disponible la plus proche — accepter la suggestion.
2. **Connexion Google** (`auth/GoogleAuthManager.kt`) : `Identity.getAuthorizationClient`,
   `AuthorizationRequest.builder()`, `AuthorizationResult` (services Google
   Play). Le compte autorisé est retenu par son adresse pour redemander un
   jeton sans écran, y compris en tâche de fond.
3. **PdfBox-Android** (`ai/PdfTextExtractor.kt`) : `PDFBoxResourceLoader.init()`
   doit être appelé avant toute utilisation — déjà fait automatiquement à la
   première extraction, mais à surveiller si une erreur de ressources
   manquantes apparaît au premier essai.
4. Le reste (Gmail REST, appels Anthropic en HTTP brut, SQLite, WorkManager,
   Compose) utilise des API Android/OkHttp/org.json standards, bien connues.

## Analyse de sécurité des emails (liens, pièces jointes, images)

Ajoutée le 13/12/2026 à la demande de Sébastien, après une demande de devis
« réplique de la bague de la grand-mère » accompagnée de photos : savoir si
un email est piégé **sans avoir à cliquer** sur ses images ou ses liens.

- **Moteur** : `security/MailScanner.kt` (Kotlin pur, testé sur JVM par
  `src/test/.../MailScannerTest.kt`, 35 cas). Rien n'est ouvert, affiché ni
  visité : les pièces jointes sont lues en mémoire comme des octets, jamais
  enregistrées sur le téléphone.
  - *Expéditeur* : SPF/DKIM/DMARC (en-tête `Authentication-Results` posé par
    Google), Reply-To vers un autre domaine, nom affiché contenant une autre
    adresse, marque connue (Google, PayPal, SumUp, WeTransfer…) écrite depuis
    une autre adresse, domaine imitant `gems-of-rod.fr`, punycode.
  - *Liens* (corps HTML et texte, et liens contenus dans les PDF) : texte
    affiché ≠ vraie destination, adresse IP, `@` dans l'adresse, punycode,
    marque devant un autre site (`wetransfer.com.xxx.xyz`), `javascript:`,
    fichier `.exe`/`.apk`… à télécharger, raccourcisseurs, hébergements de
    partage (WeTransfer, Drive, Dropbox… : « à vérifier », jamais de mot de
    passe après un clic), extensions de site à risque, page de connexion,
    redirection ouverte.
  - *Pièces jointes et images* : vrai type d'après les octets (programme,
    page web, SVG, archive, document à macros déguisés en photo ou PDF),
    double extension et caractère d'inversion dans le nom, structure PNG/JPEG
    complète et **fichier caché après la fin de l'image** (programme, ZIP,
    PDF, code web). Données inoffensives reconnues pour éviter les fausses
    alertes : restes d'une capture recadrée (« aCropalypse », c'était le cas
    du mail du 13/12/2026), métadonnées Samsung, photos animées, seconde
    image JPEG. PDF : JavaScript, `/Launch`, fichier intégré, formulaire.
    ZIP : chiffré, contenu à risque. RTF/Office : objets intégrés, macros.
- **Second avis facultatif** : `security/VirusTotalClient.kt`, avec une clé
  VirusTotal gratuite saisie dans Réglages. N'envoie que l'empreinte SHA-256
  des pièces et l'adresse des liens, jamais un fichier (une photo de client
  est donc simplement « inconnue », c'est normal). 4 requêtes maximum par
  email (quota gratuit : 4/minute).
- **Branchement sur la boîte** (`triage/TriageWorker.kt`, à chaque cycle de
  tri, avant le classement par Claude) :
  - *Dangereux* → étiquette Gmail « GoR-⚠ Dangereux », aucune action
    automatique (ni réponse, ni désabonnement — ce serait visiter un lien
    piégé), l'email reste dans la boîte, carte rouge dans « En attente »
    (bouton « Vu » seulement) et notification d'alerte prioritaire.
  - *À vérifier* → étiquette « GoR-⚠ À vérifier », jamais de réponse
    automatique ni de désabonnement, verdict rappelé dans « En attente ».
  - *Sans danger* (avec liens ou pièces jointes) → étiquette
    « GoR-✓ Sans danger », visible directement dans Gmail sur le téléphone.
- **À la voix** : outil Saphir `check_email_security` (« Saphir, le mail de
  Maxime est-il sûr ? »).

Limites : aucune analyse ne garantit l'absence de virus (Saphir dit « aucun
signe de danger trouvé », jamais « garanti ») ; les archives RAR/7z ne sont
pas ouvertes (signalées « à vérifier ») ; une page web n'est jamais visitée,
donc un site piégé encore inconnu derrière un lien d'apparence normale ne
peut être détecté que par VirusTotal.

## Limites assumées (différences avec la version serveur)

- **Tri automatique moins réactif** : toutes les 15 minutes minimum (plancher
  Android), contre 5 minutes en continu côté serveur.
- **App doit rester installée et le téléphone allumé** pour que le tri
  tourne — plus de serveur toujours disponible.
- **Pas de PDF.js / rendu visuel des pièces jointes PDF dans le fil de
  discussion** comme sur le client web : cette version affiche seulement le
  texte extrait par Saphir à l'écran. Si Sébastien veut aussi voir le PDF
  original tel quel dans l'app, c'est une amélioration à ajouter séparément
  (`android.graphics.pdf.PdfRenderer`, natif Android, bien adapté à cet
  usage).
- **Pas de streaming de la réponse** (contrairement au client web) : la
  réponse de Saphir arrive d'un bloc plutôt que phrase par phrase, pour
  fiabilité (voir `ai/AnthropicClient.kt`).
- **Contexte de marque figé** (`ai/Classifier.kt`, `BRAND_CONTEXT`) : copie
  statique de CLAUDE.md, pas de lecture dynamique d'un fichier de
  configuration comme `agent/knowledge/company.json` côté Python.
