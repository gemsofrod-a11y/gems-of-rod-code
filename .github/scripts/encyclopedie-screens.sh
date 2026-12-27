#!/usr/bin/env bash
# Fait tourner l'encyclopédie dans l'émulateur : captures de chaque étape et
# vidéos des animations 3D. Les écrans où une pierre tourne sans fin ne sont
# jamais « au repos » : uiautomator n'y lit rien, on y touche des positions.
# Usage : encyclopedie-screens.sh <apk> <dossier> [tout|atelier|couleurs|diamant|calme|articles|lieux]
set -u
APK=$1; OUT=$2; PARCOURS=${3:-tout}; PKG=fr.gemsofrod.encyclopedie
# un simulateur qui ne répond plus ne doit pas bloquer jusqu'à la fin du temps imparti
adb() { timeout 150 "$(which adb)" "$@"; }
mkdir -p "$OUT"

shot() {
  adb exec-out screencap -p > "$OUT/$1.png"
  # capture vide : le simulateur ne répond plus, la suite ne prouverait rien
  [ -s "$OUT/$1.png" ] || { echo "ÉCHEC : simulateur arrêté à la capture $1"; sleep 2; exit 1; }
  echo "capture $1 · mémoire libre $(free -m | awk '/Mem/{print $7}') Mo"
}
rec_start() { adb shell screenrecord --bit-rate 12000000 --time-limit "$2" "/sdcard/$1.mp4" & REC=$!; REC_NAME=$1; sleep 1.5; }
rec_stop() { wait $REC; adb pull -q "/sdcard/$REC_NAME.mp4" "$OUT/$REC_NAME.mp4" || true; }
touch_at() { adb shell input tap "$1" "$2"; }
# touche un texte d'un écran au repos
tap_text() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  local b
  b=$(adb shell cat /sdcard/ui.xml | tr '>' '\n' | grep -F "text=\"$1" | head -1 | sed -E 's/.*bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]".*/\1 \2 \3 \4/')
  [ -z "$b" ] && { echo "introuvable : $1"; return 1; }
  set -- $b; adb shell input tap $((($1 + $3) / 2)) $((($2 + $4) / 2))
}
# touche un texte sur un écran qui bouge : on relit la dernière liste de positions connue
touch_text() {
  local b
  b=$(adb shell cat /sdcard/ui.xml | tr '>' '\n' | grep -F "text=\"$1" | head -1 | sed -E 's/.*bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]".*/\1 \2 \3 \4/')
  [ -z "$b" ] && return 1
  set -- $b; adb shell input tap $((($1 + $3) / 2)) $((($2 + $4) / 2))
}
launch() { adb shell am force-stop $PKG; adb shell am start -W -n $PKG/.MainActivity >/dev/null; }

adb wait-for-device
adb install -r -g "$APK"
adb shell settings put secure location_mode 0
# écran réduit d'un tiers : l'émulateur dessine sans carte graphique
adb shell wm size 720x1600; adb shell wm density 280
# le lanceur de l'émulateur, trop lent, afficherait « ne répond pas » par-dessus l'app
adb shell settings put global hide_error_dialogs 1
adb shell cmd uimode night yes
sleep 20; adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS >/dev/null
adb logcat -c; adb logcat -G 16M
# journal copié au fur et à mesure : il survit à l'arrêt du simulateur
"$(which adb)" logcat -v time '*:I' > "$OUT/journal_complet.txt" 2>/dev/null &
JOURNAL=$!; trap 'kill $JOURNAL 2>/dev/null' EXIT

if [ "$PARCOURS" = tout ]; then
launch; sleep 6; shot 01_accueil_sombre
adb shell am force-stop $PKG
rec_start v1_ouverture_defilement 14
adb shell am start -n $PKG/.MainActivity >/dev/null; sleep 5
adb shell input swipe 360 1267 360 467 1200; sleep 0.6
adb shell input swipe 360 1267 360 467 1200; sleep 0.6
adb shell input swipe 360 467 360 1267 900
rec_stop
# un défilement pris pour un appui par le simulateur trop lent : on repart de l'accueil
launch; sleep 8
adb shell input swipe 360 1267 360 600 700; sleep 1; shot 02_accueil_defile
adb shell input swipe 360 467 360 1400 500; adb shell input swipe 360 467 360 1400 500; sleep 1

# carte tenue appuyée à droite, relâchée hors de la carte pour ne pas l'ouvrir
adb shell input motionevent DOWN 640 673; sleep 0.7; shot 03_carte_appuyee
adb shell input motionevent CANCEL 640 673; sleep 0.8

touch_at 360 673; sleep 3; shot 04_menu_gemmologie
rec_start v2_couleurs 9
tap_text "Couleur"; sleep 4; shot 05_couleurs
rec_stop
touch_at 180 413; sleep 3; shot 06_liste
tap_text "Rubis" || touch_at 360 467
sleep 3; shot 07_fiche
rec_start v3_cube 8
adb shell input swipe 653 1133 80 1133 900; sleep 0.8
adb shell input swipe 653 1133 80 1133 900
rec_stop
adb shell input motionevent DOWN 653 1133
for x in 600 540 480 440 400 370; do adb shell input motionevent MOVE $x 1133; done
sleep 0.5; shot 08_cube; adb shell input motionevent UP 373 1133; sleep 1
for i in 1 2 3 4; do adb shell input keyevent BACK; sleep 1; done

# thème clair
adb shell cmd uimode night no; sleep 1; launch; sleep 6; shot 09_accueil_clair
adb shell input swipe 360 1267 360 467 700; sleep 1; shot 10_accueil_clair_defile
adb shell input swipe 360 1267 360 200 400; sleep 1.5; shot 11_accueil_bas
adb shell cmd uimode night yes; sleep 1

# signes et pays : glisser d'une carte à la suivante
section() { # menu, vidéo, première rubrique
  tap_text "$1"; sleep 3; shot "$2_liste"
  tap_text "$3"; sleep 3; shot "$2_page"
  rec_start "$2" 9
  adb shell input swipe 653 1133 80 1133 700; sleep 1
  adb shell input swipe 653 1133 80 1133 700; sleep 1
  adb shell input swipe 80 1133 653 1133 700
  rec_stop; shot "$2_suivante"
  adb shell input keyevent BACK; sleep 1; adb shell input keyevent BACK; sleep 1
}
launch; sleep 6; touch_at 360 673; sleep 3
section "Pays d" v5_pays "Afghanistan"
# gisements : la Birmanie, puis Mogok
tap_text "Pays d"; sleep 3
tap_text "Rechercher"; sleep 1; adb shell input text "birm"; sleep 1; adb shell input keyevent BACK; sleep 1
tap_text "Birmanie"; sleep 3; shot 16_gisements
rec_start v8_mogok 5; tap_text "Mogok"; rec_stop; shot 17_mogok
adb shell input keyevent BACK; sleep 1; adb shell input keyevent BACK; sleep 1
tap_text "Tour du monde"; sleep 4; shot 13_jeu
touch_at 360 800; sleep 2; shot 14_jeu_reponse
touch_at 250 900; sleep 3; shot 15_jeu_fin
adb shell input keyevent BACK; sleep 1
adb shell input keyevent BACK; sleep 1
for i in 1 2 3 4 5 6 7 8 9 10; do
  tap_text "Lithoth" && break
  adb shell input swipe 360 1267 360 767 500; sleep 1
done
sleep 3
section "Signe" v6_signes "Taureau"
section "Chakra" v7_chakras "Sacr"

# pierre de naissance, puis l'écrin avec un favori
launch; sleep 6
for i in 1 2 3 4 5; do tap_text "Ma pierre" && break; adb shell input swipe 360 1267 360 867 500; sleep 1; done
sleep 4; shot 18_naissance
tap_text "Partager ma carte" || { adb shell input swipe 360 1267 360 467 500; sleep 1; tap_text "Partager ma carte"; }
sleep 4; shot 19_partage; adb shell input keyevent BACK; sleep 1; adb shell input keyevent BACK; sleep 1
launch; sleep 6; touch_at 360 340; sleep 4; touch_at 587 141; sleep 1; adb shell input keyevent BACK; sleep 2
rec_start v9_ecrin 5; touch_at 503 141; rec_stop; shot 20_ecrin
fi

# carte des lieux : globe tourné et grossi, repère touché, recherche au clavier, lien vers Google Maps
if [ "$PARCOURS" = lieux ]; then
  cherche() { for i in 1 2 3 4 5 6 7 8 9; do tap_text "$1" && return; adb shell input swipe 360 1267 360 867 500; sleep 1; done; }
  vivante() { adb shell pidof $PKG >/dev/null || { echo "ATTENTION : app fermée après $1"; exit 1; }; }
  launch; sleep 12; cherche "Gemmologie"; sleep 5; shot 60_menu; cherche "Carte des lieux"; sleep 5; shot 61_lieux
  rec_start v30_lieux 14
  adb shell input swipe 500 480 200 480 900; sleep 1; adb shell input swipe 200 480 450 520 900; sleep 1; touch_at 360 480; sleep 3
  rec_stop; shot 62_repere; vivante "le globe"
  adb shell input swipe 620 366 120 366 400; sleep 1; tap_text "Laboratoires"; sleep 3; shot 63_laboratoires
  cherche "GIA Dub"; sleep 3; shot 64_dubai
  tap_text "Lieu, pays"; sleep 2; adb shell input text "emeraude"; sleep 3; shot 65_recherche_vide
  adb shell input keyevent BACK; sleep 1; adb shell input swipe 120 366 620 366 400; sleep 1; tap_text "Tous"; sleep 3; shot 66_emeraudes; vivante "la recherche"
  cherche "Muzo"; sleep 3; shot 67_muzo
  tap_text "Copier"; sleep 2; tap_text "Google Maps"; sleep 8; shot 68_google_maps; vivante "Google Maps"
fi

# articles : chaque animation joue, se glisse au doigt, se met en pause et change d'étape
if [ "$PARCOURS" = articles ]; then
  cherche() { for i in 1 2 3 4 5 6 7 8 9; do tap_text "$1" && return; adb shell input swipe 360 1267 360 867 500; sleep 1; done; }
  vivante() { adb shell pidof $PKG >/dev/null || { echo "ATTENTION : app fermée après $1"; exit 1; }; }
  launch; sleep 12; cherche "Gemmologie"; sleep 5; cherche "Roches mères"; sleep 4
  adb shell input swipe 360 1200 360 560 700; sleep 1
  rec_start v20_article_roches 18; rec_stop; shot 40_roches
  adb shell input swipe 120 620 600 620 1200; sleep 1; shot 41_roches_glissees; vivante "le glissement"
  for i in 1 2 3; do adb shell input swipe 360 1300 360 500 700; sleep 6; shot 42_roches_$i; done; vivante "les roches"
  launch; sleep 12; cherche "Gemmologie"; sleep 5; shot 43_menu_gemmologie; cherche "Systèmes cristallins"; sleep 4
  adb shell input swipe 360 1200 360 700 700; rec_start v21_article_cristaux 14; rec_stop; shot 43_cristaux
  for i in 1 2 3; do adb shell input swipe 360 1300 360 500 600; sleep 5; shot 44_cristaux_$i; done; vivante "les cristaux"
  launch; sleep 12; cherche "Laboratoire"; sleep 5; cherche "Formation des minéraux"; sleep 9; shot 47_formation; adb shell input swipe 360 1300 360 500 600; sleep 6; shot 47_formation_2; vivante "la formation"
  launch; sleep 7; cherche "Lapidaire"; sleep 5
  for i in 1 2 3; do adb shell input swipe 360 1300 360 700 600; sleep 5; shot 48_lapidaire_$i; done; vivante "le lapidaire"
fi

if [ "$PARCOURS" != articles ] && [ "$PARCOURS" != lieux ]; then
if [ "$PARCOURS" = tout ] || [ "$PARCOURS" = atelier ]; then
# Lapidaire → machine à facetter, puis angles, ASET et brut (WebGL dans l'émulateur)
launch; sleep 6
for i in 1 2 3 4 5 6 7 8; do tap_text "Lapidaire" && break; adb shell input swipe 360 1267 360 867 500; sleep 1; done
sleep 4; shot 21_lapidaire
tap_text "Machine à facetter"; sleep 25; shot 22_machine
rec_start v10_machine 5; rec_stop
for t in "Lumi:23_lumiere" "ASET:24_aset" "Brut:25_en_main"; do
  touch_text "${t%%:*}" || tap_text "${t%%:*}"; sleep 12; shot "${t##*:}"
done
adb shell input swipe 180 560 540 640 900; sleep 3; shot 26_en_main_tournee
adb shell input keyevent BACK; sleep 1; adb shell input keyevent BACK; sleep 1

# atelier : une taille de départ, son rendu tourné au doigt, la palette ; puis « Mes tailles » doit rester vide
launch; sleep 6
for i in 1 2 3 4 5 6 7 8; do tap_text "Atelier de facettage" && break; adb shell input swipe 360 1267 360 867 500; sleep 1; done
sleep 5; tap_text "Brillant rond"; sleep 10; shot 27_atelier
# barre d'index glissée au doigt : la dernière passe tourne, la pierre change
rec_start v12_index 6; adb shell input swipe 560 215 330 215 1500; rec_stop; sleep 2; shot 27b_index_glisse
tap_text "Rendu"; sleep 14; shot 28_rendu
rec_start v11_rendu 7
adb shell input swipe 200 450 520 520 900; adb shell input swipe 400 600 380 330 900
rec_stop; shot 29_rendu_tourne
adb shell pidof $PKG >/dev/null || echo "ATTENTION : app fermée après la rotation"
adb shell input tap 360 450; adb shell input tap 360 450; sleep 5; shot 29b_de_face
adb shell pidof $PKG >/dev/null || echo "ATTENTION : app fermée après le double toucher"
adb shell input swipe 360 1300 360 900 600; sleep 3; shot 30_rendu_palette
adb shell input keyevent BACK; sleep 3; adb shell input keyevent BACK; sleep 3
adb shell input swipe 360 1267 360 467 500; sleep 2; shot 31_mes_tailles
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
adb shell cat /sdcard/ui.xml | grep -q "MES TAILLES" && echo "ATTENTION : taille de départ enregistrée dans Mes tailles"
else
  # simulateur au calme : sans les services Google qui saturent ses deux cœurs au premier démarrage
  if [ "$PARCOURS" = calme ]; then
    for g in com.google.android.gms com.google.android.googlequicksearchbox com.android.vending com.google.android.apps.messaging; do adb shell pm disable-user --user 0 $g >/dev/null; done; sleep 20
  fi
  launch; sleep 8
  for i in 1 2 3 4 5 6 7 8; do tap_text "Atelier de facettage" && break; adb shell input swipe 360 1267 360 867 500; sleep 1; done
  sleep 4
fi

# pierre à deux couleurs : amétrine dans le rectangle à degrés, limite déplacée au doigt
adb shell input swipe 360 467 360 1267 500; adb shell input swipe 360 467 360 1267 500; sleep 2
if [ "$PARCOURS" = diamant ]; then tap_text "Brillant rond"; else tap_text "Rectangle"; fi; sleep 10; tap_text "Rendu"; sleep 14; shot 32_ametrine
adb shell input swipe 360 1300 360 850 700; sleep 3; shot 33_plan_couleurs
adb shell input swipe 360 1300 360 850 700; sleep 3; shot 34_palette_garder
adb shell input swipe 360 1000 420 1000 400; sleep 2; shot 35_couleur_choisie
for i in 1 2 3; do adb shell input swipe 360 900 360 1350 400; adb shell input swipe 360 1350 360 900 400; done; sleep 3; shot 36_apres_defilements
adb shell pidof $PKG >/dev/null && echo "app toujours ouverte" || echo "ATTENTION : app fermée après la palette"
adb shell input keyevent BACK; sleep 2; adb shell input keyevent BACK; sleep 2

fi # fin des parcours autres que les articles

# textes agrandis dans les réglages du téléphone : aucun nom ne doit être coupé
adb shell settings put system font_scale 1.3; sleep 1; launch; sleep 6; shot 12_grands_textes
adb shell settings put system font_scale 1.0

adb logcat -d | grep -E "ANR in|am_anr|am_kill|am_proc_died|has died|lowmemorykiller|Render process|RenderProcessGone|FATAL|Fatal signal|OutOfMemory|Force finishing" | tail -80 > "$OUT/journal.txt"
adb logcat -d -b events | grep -E "am_anr|am_kill|am_proc_died|am_crash|lmk" | grep -F "$PKG" | tail -40 >> "$OUT/journal.txt"
adb logcat -d -b crash > "$OUT/plantages.txt"
adb shell dumpsys gfxinfo $PKG | sed -n '1,40p' > "$OUT/fluidite.txt"
if grep -q "$PKG" "$OUT/plantages.txt"; then echo "PLANTAGE"; cat "$OUT/plantages.txt"; exit 1; fi
