# Passer le code en dépôt privé

> **État au 23/12/2026 : `gems-of-rod-code` est de nouveau public** (minutes de compilation
> épuisées). Pour le rendre privé, seule l'étape 6 est à refaire ; prévoir le budget de
> compilation décrit plus bas.

Principe : le dépôt actuel est renommé puis rendu privé, et un nouveau petit dépôt
public reprend le nom `gems-of-rod`. **Toutes les adresses restent les mêmes**
(politique de confidentialité du Play Store, Budget Clair, Risque Clair,
téléchargement de Gestion et de Studio CAO), et les données de Budget Clair et
Risque Clair, gardées dans le navigateur par adresse, sont conservées.

À faire sur github.com, dans cet ordre. Rien n'est irréversible avant l'étape 6,
qui se défait elle aussi (« Make public »). Les pages sont coupées quelques
minutes entre les étapes 1 et 5.

1. **Renommer** : dépôt `gems-of-rod` → Settings → General → Repository name :
   `gems-of-rod-code` → Rename.
2. **Créer le dépôt public** : github.com/new → nom `gems-of-rod`, Public, cocher
   « Add a README file » → Create repository.
3. **Créer la clé** : github.com/settings/personal-access-tokens/new → nom
   « Site public », durée au choix (1 an au plus), Only select repositories :
   `gems-of-rod` → Permissions → Contents : Read and write → Generate, copier.
   Puis dans `gems-of-rod-code` → Settings → Secrets and variables → Actions →
   New repository secret → nom `PUBLIC_REPO_TOKEN`, coller. Ne jamais l'envoyer
   dans une conversation.
4. **Remplir le dépôt public** : `gems-of-rod-code` → Actions → « Site et
   téléchargements publics » → Run workflow, cocher les deux cases.
5. **Activer les pages** : `gems-of-rod` → Settings → Pages → Deploy from a branch
   → `main`, dossier `/docs` → Save. Vérifier ensuite que ces adresses s'ouvrent :
   - https://gemsofrod-a11y.github.io/gems-of-rod/privacy-policy.html
   - https://gemsofrod-a11y.github.io/gems-of-rod/finances/
   - https://gemsofrod-a11y.github.io/gems-of-rod/trading/
   - https://github.com/gemsofrod-a11y/gems-of-rod/releases
6. **Rendre privé** : `gems-of-rod-code` → Settings → General → Danger Zone →
   Change repository visibility → Make private.

Les secrets de signature du Play Store suivent le dépôt renommé : rien à refaire.
Donner ensuite à Claude l'accès à `gems-of-rod-code` pour les prochaines sessions.

## Compilations

Un dépôt public compile gratuitement ; un dépôt privé dispose de 12 $ par mois
(offre gratuite) ou 18 $ (GitHub Pro), à 0,006 $ la minute Linux et 0,010 $ la
minute Windows, et de 500 Mo de fichiers. Sans moyen de paiement, les compilations
s'arrêtent une fois ce montant atteint ; avec une carte, fixer un budget dans
Settings → Billing → Budgets. Une fois le dépôt privé, les workflows s'allègent
seuls : captures de Studio CAO et version Windows à la demande, pas de doublon sur
`main` ni pour les pull requests, fichiers gardés 2 jours (7 pour le Play Store).

## Limites

Ce qui a été public a pu être copié avant le passage en privé. Le fichier
`LICENSE.md` en interdit la réutilisation.
