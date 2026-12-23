#!/usr/bin/env bash
# Installe Studio CAO dans l'émulateur et capture chaque écran de démonstration
# (MainActivity --es demo <nom>, voir App.kt). Usage : cad-screens.sh <apk> <dossier>
set -u
APK="$1"; OUT="$2"; mkdir -p "$OUT"
# fenêtre « … isn't responding » d'une appli de l'émulateur (lanceur, services Google) : on la ferme
dismiss_anr() {
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1; adb pull /sdcard/ui.xml /tmp/ui.xml > /dev/null 2>&1
  if grep -q "isn't responding\|ne répond pas" /tmp/ui.xml 2>/dev/null; then
    xy=$(python3 -c "import re,xml.etree.ElementTree as E
for n in E.parse('/tmp/ui.xml').iter('node'):
    if (n.get('text') or '') in ('Wait','Attendre'):
        a=list(map(int,re.findall(r'\\d+',n.get('bounds'))));print((a[0]+a[2])//2,(a[1]+a[3])//2);break")
    [ -n "$xy" ] && adb shell input tap $xy && echo "fenêtre « ne répond pas » fermée" | tee -a "$OUT/captures.txt" && sleep 2
  fi
}
adb install -r "$APK"
adb shell settings put system screen_off_timeout 1800000
# l'appli Google de l'émulateur plante parfois (SIGILL) et ramène le lanceur au premier plan
adb shell pm disable-user --user 0 com.google.android.googlequicksearchbox > /dev/null 2>&1 || true
# journal de l'émulateur gardé en continu côté machine hôte : s'il s'arrête, la cause reste lisible (logcat-live.txt)
adb logcat -v time > "$OUT/logcat-live.txt" 2>&1 &
# DEMOS (lettres, chiffres, tirets) : seulement ces écrans, puis fin
if [ -n "${DEMOS:-}" ]; then
  for d in $(printf '%s' "$DEMOS" | tr -cd 'a-z0-9 -'); do
    adb shell am force-stop fr.gemsofrod.cad
    adb shell am start -W -n fr.gemsofrod.cad/.MainActivity --es demo "$d" --es lang fr > /dev/null
    sleep 40; dismiss_anr
    # app absente du premier plan : la cause est écrite ici (plantage de l'app ou lanceur relancé), puis une seconde tentative
    if ! adb shell dumpsys activity activities | grep -m1 'ResumedActivity' | grep -q gemsofrod; then
      echo "$d : app absente du premier plan · processus : $(adb shell pidof fr.gemsofrod.cad || echo aucun)" | tee -a "$OUT/captures.txt"
      adb logcat -d -b crash | tail -40; adb logcat -d | grep -aE "has died|Killing|Force removing|Render process|FATAL|lowmemorykiller" | tail -25
      adb shell am start -W -n fr.gemsofrod.cad/.MainActivity --es demo "$d" --es lang fr > /dev/null; sleep 40; dismiss_anr
    fi
    adb exec-out screencap -p > "$OUT/$d.png"
    echo "capture $d : $(stat -c %s "$OUT/$d.png") octets · $(adb shell dumpsys activity activities | grep -m1 -o 'ResumedActivity.*' | cut -c1-90)" | tee -a "$OUT/captures.txt"
  done
  adb logcat -d -b crash > "$OUT/crash.txt" || true
  exit 0
fi
# quelques écrans dans d'autres langues d'abord (option « lang » : langue imposée, captures nommées <langue>-<écran>)
for ld in en:oreille-bijoux en:projets en:libre-composition en:rapport zh:projets zh:collier de:chevaliere es:pendentif ru:dessin-formes it:tarifs pt:rendu nl:pierres; do
  l=${ld%%:*}; d=${ld#*:}
  if ! adb get-state > /dev/null 2>&1; then break; fi
  adb shell am force-stop fr.gemsofrod.cad
  adb shell am start -W -n fr.gemsofrod.cad/.MainActivity --es demo "$d" --es lang "$l" > /dev/null
  sleep 40; dismiss_anr
  adb exec-out screencap -p > "$OUT/$l-$d.png"
  echo "capture $l-$d : $(stat -c %s "$OUT/$l-$d.png") octets" | tee -a "$OUT/captures.txt"
done
for d in boucle-libre boucle-libre-elements boucle-libre-chaines boucle-libre-rapport boucle-libre-rendu boucle-libre-nue oreille-attache oreille-ajouter oreille-chaine-arriere oreille-pieces metal-coupe metal-coupe-export oreille-percer oreille-creation oreille-chaines-libres oreille-deplacer oreille-chaines oreille-cascade oreille-manchette oreille oreille-bijoux oreille-industriel oreille-anneaux oreille-libre oreille-dessous oreille-rapport oreille-rendu gratuit-projets gratuit-pierres gratuit-motifs gratuit-pro dessin-metal dessin-metal-rendu dessin-formes dessin-points dessin-feuille tarifs gratuit-rapport gratuit-rendu gratuit-export rapport collier-pont collier-libre projets medaille cadre-coeur grappe tennis gourmette manchette jonc-ouvert boucle creole-ornee dessin-feuille dessin gravure-partout pendentif belieres gravure-corps jonc tresse pave-plateau tulipe epaisseurs image-gravee gravure gravure-texte gravure-catalogue chevaliere-corps marquise metaux projets libre libre-catalogue libre-motif libre-composition chaton-ajoute chaton-railbas pierres selection courbure chevaliere-plateau chevaliere chevaliere-pierre chaton couronne corps decoration deplacer echelle trilogie mesurer rapport vues rendu export collier-deplacer collier-nombre collier collier-festons collier-centre collier-perles collier-rapport collier-rendu; do
  # émulateur arrêté (plantage côté hôte) : inutile de continuer, les captures déjà faites sont publiées
  if ! adb get-state > /dev/null 2>&1; then echo "émulateur arrêté avant « $d » : captures interrompues" | tee -a "$OUT/captures.txt"; STOPPED=1; break; fi
  adb shell am force-stop fr.gemsofrod.cad
  adb shell am start -W -n fr.gemsofrod.cad/.MainActivity --es demo "$d" --es lang fr > /dev/null
  # le moteur 3D (WebGL logiciel dans l'émulateur) a besoin de temps pour la première image
  sleep 40
  # si l'app n'est plus au premier plan, une seconde tentative (la cause est gardée dans les journaux)
  if ! adb shell dumpsys activity activities | grep -m1 'ResumedActivity' | grep -q gemsofrod; then
    echo "$d : app absente du premier plan, nouvelle tentative" | tee -a "$OUT/captures.txt"
    adb shell am start -W -n fr.gemsofrod.cad/.MainActivity --es demo "$d" --es lang fr > /dev/null; sleep 40
  fi
  dismiss_anr
  adb exec-out screencap -p > "$OUT/$d.png"
  # l'app est-elle toujours au premier plan ? (sinon : arrêt, à chercher dans crash.txt)
  echo "capture $d : $(stat -c %s "$OUT/$d.png") octets · $(adb shell dumpsys activity activities | grep -m1 -o 'ResumedActivity.*' | cut -c1-90)" | tee -a "$OUT/captures.txt"
done
# rapport de plantage de l'émulateur lui-même, s'il y en a un
cp /tmp/android-runner/emu-crash* "$OUT/" 2>/dev/null || true
if [ "${STOPPED:-0}" = 1 ]; then exit 0; fi
adb logcat -d -s chromium:I AndroidRuntime:E > "$OUT/logcat.txt" || true
adb logcat -d -b crash > "$OUT/crash.txt" || true
adb logcat -d | grep -E "gemsofrod|Render process|renderer|lowmemorykiller|ActivityManager: (Process|Killing)" | tail -300 > "$OUT/app.txt" || true

# ---- Touchers réels : chaque bouton est retrouvé par son texte (arbre d'accessibilité), puis touché ----
tap_text() {
  dismiss_anr
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
  adb pull /sdcard/ui.xml /tmp/ui.xml > /dev/null 2>&1
  xy=$(python3 - "$1" <<'PY'
import re, sys, xml.etree.ElementTree as ET
want = sys.argv[1]
for n in ET.parse("/tmp/ui.xml").iter("node"):
    if (n.get("text") or "").strip() == want or n.get("content-desc") == want:
        x1, y1, x2, y2 = map(int, re.findall(r"\d+", n.get("bounds")))
        print((x1 + x2) // 2, (y1 + y2) // 2); break
PY
)
  if [ -z "$xy" ] && [ "${2:-0}" -lt 8 ]; then   # pas à l'écran : on fait défiler la liste et on recommence
    adb shell input swipe 540 1800 540 900 400; sleep 2; tap_text "$1" $(( ${2:-0} + 1 )); return $?
  fi
  if [ -z "$xy" ]; then echo "toucher « $1 » : bouton introuvable" | tee -a "$OUT/captures.txt"; return 1; fi
  adb shell input tap $xy; echo "toucher « $1 » en $xy" | tee -a "$OUT/captures.txt"
}
adb shell am force-stop fr.gemsofrod.cad
adb shell am start -W -n fr.gemsofrod.cad/.MainActivity --es demo interactions --es lang fr > /dev/null
sleep 40
tap_text "Échelle"; sleep 8; adb exec-out screencap -p > "$OUT/toucher-echelle.png"
tap_text "FACE"; sleep 12; adb exec-out screencap -p > "$OUT/toucher-face.png"
tap_text "Déplacer"; sleep 8; tap_text "DESSUS"; sleep 12; adb exec-out screencap -p > "$OUT/toucher-deplacer-dessus.png"
# oreille : la chaîne qui passe sous le lobe jusqu'au fermoir, vue de profil (toucher réel du bouton PROFIL)
adb shell am force-stop fr.gemsofrod.cad
adb shell am start -W -n fr.gemsofrod.cad/.MainActivity --es demo oreille-chaine-arriere --es lang fr > /dev/null
sleep 40
tap_text "PROFIL"; sleep 12; adb exec-out screencap -p > "$OUT/toucher-oreille-arriere-profil.png"
# ajout d'un motif en création libre par un vrai toucher sur sa vignette
adb shell am force-stop fr.gemsofrod.cad
adb shell am start -W -n fr.gemsofrod.cad/.MainActivity --es demo libre --es lang fr > /dev/null
sleep 40
# « Ajouter un élément » ouvre le catalogue ; on choisit un papillon, il est posé et ses flèches apparaissent
tap_text "Ajouter un élément (68 motifs)"; sleep 8; adb exec-out screencap -p > "$OUT/toucher-catalogue.png"
tap_text "Papillon"; sleep 15; adb exec-out screencap -p > "$OUT/toucher-ajout-papillon.png"
tap_text "+ Ajouter un élément"; sleep 8; tap_text "Fleur de cerisier"; sleep 15; adb exec-out screencap -p > "$OUT/toucher-ajout-fleur.png"
