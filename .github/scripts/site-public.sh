#!/usr/bin/env bash
# Recopie dans le dépôt public les seules parties publiques de docs/.
# Usage : site-public.sh <docs> <dépôt public>
set -euo pipefail
SRC=$1; OUT=$2/docs
# liste blanche : une note ajoutée dans docs/ ne devient jamais publique par accident
FILES=(
  privacy-policy.html
  finances/index.html finances/sw.js finances/manifest.webmanifest finances/icon.svg
  trading/index.html trading/tendance-mtf.pine
)
rm -rf "$OUT"
for f in "${FILES[@]}"; do install -D -m 644 "$SRC/$f" "$OUT/$f"; done
touch "$OUT/.nojekyll"
cat > "$2/README.md" <<'EOF'
# Gems of Rod

Pages et téléchargements publics de la maison Gems of Rod.

- [Politique de confidentialité](https://gemsofrod-a11y.github.io/gems-of-rod/privacy-policy.html)
- [Téléchargements](https://github.com/gemsofrod-a11y/gems-of-rod/releases)

© Gems of Rod. Tous droits réservés.
EOF
