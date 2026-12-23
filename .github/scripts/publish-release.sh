#!/usr/bin/env bash
# Publie un fichier à adresse fixe : publish-release.sh <étiquette> <fichier> <titre> <notes>
# La version en ligne est remplacée sur place : jamais supprimée avant que la nouvelle soit prête,
# et l'étiquette n'est pas déplacée (GitHub refuse d'en poser une sur un commit dont les workflows
# ne sont plus ceux d'une branche : le téléchargement disparaissait).
set -euo pipefail
tag=$1 file=$2 title=$3 notes=$4
test -s "$file"
if ! gh release view "$tag" > /dev/null 2>&1; then
  gh release create "$tag" --prerelease --title "$title" --notes "$notes"
fi
for i in 1 2 3; do
  if gh release upload "$tag" "$file" --clobber; then
    gh release edit "$tag" --title "$title" --notes "$notes"
    exit 0
  fi
  sleep 10
done
exit 1
