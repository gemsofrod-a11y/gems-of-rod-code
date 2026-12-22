#!/usr/bin/env bash
# Fait tourner l'encyclopédie dans l'émulateur : captures de chaque étape et
# vidéos des animations 3D. Les écrans où une pierre tourne sans fin ne sont
# jamais « au repos » : uiautomator n'y lit rien, on y touche des positions.
# Usage : encyclopedie-screens.sh <apk> <dossier>
set -u
APK=$1; OUT=$2; PKG=fr.gemsofrod.encyclopedie
mkdir -p "$OUT"
W=1080; H=2400

shot() { adb exec-out screencap -p > "$OUT/$1.png"; echo "capture $1"; }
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
launch() { adb shell am force-stop $PKG; adb shell am start -W -n $PKG/.MainActivity >/dev/null; }

adb wait-for-device
adb install -r -g "$APK"
adb shell settings put secure location_mode 0
adb shell cmd uimode night yes
adb logcat -c

launch; sleep 6; shot 01_accueil_sombre
adb shell am force-stop $PKG
rec_start v1_ouverture_defilement 14
adb shell am start -n $PKG/.MainActivity >/dev/null; sleep 5
adb shell input swipe 540 1900 540 700 1200; sleep 0.6
adb shell input swipe 540 1900 540 700 1200; sleep 0.6
adb shell input swipe 540 700 540 1900 900
rec_stop
adb shell input swipe 540 1900 540 900 700; sleep 1; shot 02_accueil_defile
adb shell input swipe 540 700 540 2100 500; adb shell input swipe 540 700 540 2100 500; sleep 1

# carte tenue appuyée à droite, relâchée hors de la carte pour ne pas l'ouvrir
adb shell input motionevent DOWN 960 1010; sleep 0.7; shot 03_carte_appuyee
adb shell input motionevent CANCEL 960 1010; sleep 0.8

touch_at 540 1010; sleep 3; shot 04_menu_gemmologie
rec_start v2_couleurs 9
tap_text "Couleur"; sleep 4; shot 05_couleurs
rec_stop
touch_at 270 620; sleep 3; shot 06_liste
tap_text "Rubis" || touch_at 540 700
sleep 3; shot 07_fiche
rec_start v3_cube 8
adb shell input swipe 980 1700 120 1700 900; sleep 0.8
adb shell input swipe 980 1700 120 1700 900
rec_stop
adb shell input motionevent DOWN 980 1700
for x in 900 820 740 660 600 560; do adb shell input motionevent MOVE $x 1700; done
sleep 0.5; shot 08_cube; adb shell input motionevent UP 560 1700; sleep 1
for i in 1 2 3 4; do adb shell input keyevent BACK; sleep 1; done

# thème clair
adb shell cmd uimode night no; sleep 1; launch; sleep 6; shot 09_accueil_clair
adb shell input swipe 540 1900 540 700 700; sleep 1; shot 10_accueil_clair_defile
adb shell input swipe 540 1900 540 300 400; sleep 1.5; shot 11_accueil_bas
adb shell cmd uimode night yes; sleep 1

adb logcat -d -b crash > "$OUT/plantages.txt"
adb shell dumpsys gfxinfo $PKG | sed -n '1,40p' > "$OUT/fluidite.txt"
if grep -q "$PKG" "$OUT/plantages.txt"; then echo "PLANTAGE"; cat "$OUT/plantages.txt"; exit 1; fi
