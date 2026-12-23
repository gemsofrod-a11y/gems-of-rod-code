"""
Scénario des deux tutoriels filmés (bague, collier). Chaque phrase est dite pendant les gestes
qui la suivent ; driver.py attend la fin de la phrase avant la suivante.
Les libellés touchés sont ceux de l'app (textes exacts, apostrophes typographiques comprises).
"""

STEPPER = (0, 296, 1080, 366)          # « Chaton — Corps — Pierres de décoration »
RAIL = (24, 426, 190, 1456)            # outils, à gauche de la vue 3D
VIEWS = (900, 405, 1056, 850)          # ISO, FACE, PROFIL, DESSUS
PANEL_BOX = (0, 1505, 1080, 2175)      # réglages
TOPBAR = (440, 160, 1060, 260)         # annuler, rétablir, copilote, rapport, rendu, export
LINK = (210, 405, 720, 500)            # contrôle des liaisons


def new_project(d, cell, name, client):
    """Écran d'accueil → nouveau projet (nom, cliente) → atelier."""
    if cell:
        d.say(f"Sur l’écran d’accueil, dans « Créer de A à Z », je touche la case « {cell} ».")
        d.tap(cell, scroll=True)
    else:
        d.say("Sur l’écran d’accueil, je touche le bouton doré « plus », en bas à droite : il crée une nouvelle bague.")
        d.tap_desc("Nouveau projet", label="Nouveau projet")
    d.say(f"Une fenêtre demande le nom du projet. J’efface le nom proposé et j’écris « {name} ».")
    d.tap_field(0); d.type_text(name)
    d.say("Puis le nom de la cliente, pour la retrouver dans la liste des projets.")
    d.tap_field(1); d.type_text(client)
    d.say("Je valide avec « Créer ». L’atelier s’ouvre et le moteur 3D construit le bijou.")
    d.tap("Créer", zoom=True)
    d.settle(8, 120)
    d.frame()
    d.project = name                      # pour le rouvrir si l'app retombe sur l'accueil


def bague(d):
    d.chapter("Partie 1 · La bague — Accueil")
    d.say("Bienvenue dans ce tutoriel de Studio CAO. Nous allons construire une bague de A à Z : le chaton, la pierre, le serti, le corps, les pierres de décoration, puis les finitions.",
          tts="Bienvenue dans ce tutoriel de Studio C A O. Nous allons construire une bague de A à Z : le chaton, la pierre, le serti, le corps, les pierres de décoration, puis les finitions.")
    new_project(d, None, "Solitaire Saphir", "Mme L")

    # ---------------- Étape 1 : chaton ----------------
    d.chapter("Étape 1 · Le chaton")
    d.say("Voici l’atelier. En haut, les trois étapes de construction : chaton, corps, pierres de décoration.")
    d.callout("Les 3 étapes", box=STEPPER, dur=3.5)
    d.say("À gauche, les outils : choisir, déplacer, échelle, épaisseur, courber, dessiner et mesurer.")
    d.callout("Outils", box=RAIL, dur=4.5)
    d.say("En bas, les réglages de l’étape en cours ; ils défilent avec le doigt.")
    d.callout("Réglages", box=PANEL_BOX, dur=3.5)
    d.say("D’abord, je fais tourner le chaton pour le voir sous tous les angles : je glisse simplement le doigt sur la vue 3D.")
    d.orbit(380, 0, 3.0); d.orbit(-260, 220, 3.0)
    d.say("Les boutons à droite donnent les vues de référence : face, profil, dessus, puis la perspective, ISO.")
    for v in ("FACE", "PROFIL", "DESSUS", "ISO"):
        d.tap(v, region="view", zoom=True, scroll=False); d.pause(2.2)

    d.say("Je choisis la pierre du centre : je touche la ligne « Pierre ».")
    d.tap("Pierre", region="panel")
    d.say("La liste des pierres s’ouvre, avec leur indice de réfraction, leur densité et leur dureté. Je descends jusqu’au saphir bleu et je le touche.")
    d.tap("Saphir bleu")
    d.settle(3, 60)
    d.say("Le saphir prend place dans le chaton, avec sa couleur et ses reflets calculés par lancer de rayons.")
    d.orbit(300, 0, 2.5)
    d.say("Je change la taille de la pierre : je touche la ligne « Taille », puis je choisis « Ovale ».")
    d.tap("Taille", region="panel")
    d.tap("Ovale")
    d.settle(3, 60)
    d.say("Je règle la largeur de la pierre en faisant glisser le curseur, de six millimètres et demi à huit millimètres. Le poids estimé en carats suit en direct.")
    d.slider("Largeur de la pierre", 8.0, 2.0, 14.0, dur=3.5)
    d.settle(3, 60)
    d.say("Pour une valeur exacte, je touche le nombre : un clavier s’ouvre et je tape sept virgule cinq, puis « Valider ».")
    d.type_value("Largeur de la pierre", "7,5")
    d.settle(3, 60)

    d.say("Vient ensuite le serti, la façon de tenir la pierre. Je touche la ligne « Serti ».")
    d.tap("Serti", region="panel")
    d.say("Douze sertis sont proposés. Je prends les griffes doubles, plus sûres pour une pierre de cette taille.")
    d.tap("Griffes doubles")
    d.settle(3, 60)
    d.say("Le nombre de griffes se choisit ici : seuls les nombres symétriques pour cette taille sont proposés.")
    d.tap_first(["4 paires de griffes", "6 paires de griffes", "4 griffes", "6 griffes"], region="panel")
    d.settle(3, 60)
    d.say("Le halo est la couronne de petites pierres autour du centre. Je le retire avec « Aucun »…")
    d.tap("Aucun", region="panel", zoom=True)
    d.settle(3, 60)
    d.say("… puis je le remets avec « 1 halo ».")
    d.tap("1 halo", region="panel", zoom=True)
    d.settle(3, 60)

    d.say("Chaque partie du chaton se règle aussi à part. Je prends l’outil « Échelle », à gauche.")
    d.tap("Échelle", region="view", zoom=True, scroll=False)
    d.say("J’allonge toutes les griffes à cent trente pour cent : elles montent davantage sur la pierre.")
    d.slider("Longueur de toutes les griffes", 130, 70, 160, dur=3.0)
    d.settle(3, 60)
    d.say("Puis je resserre le pied du panier, la partie basse du chaton, à soixante-quinze pour cent.")
    d.slider("Partie basse du chaton", 75, 50, 150, dur=3.0)
    d.settle(3, 60)
    d.orbit(-320, 0, 3.0)
    d.say("Je reviens à l’outil « Choisir ».")
    d.tap("Choisir", region="view", zoom=True, scroll=False)

    # ---------------- Étape 2 : corps ----------------
    d.chapter("Étape 2 · Le corps")
    d.say("Le chaton est prêt. Je passe à l’étape deux avec le bouton doré « Suivant : Corps ».")
    d.tap("Suivant : Corps", zoom=True)
    d.settle(4, 90)
    d.say("La vue recule pour montrer toute la bague. Je choisis le style du corps : je touche « Style du corps ».")
    d.tap("Style du corps", region="panel")
    d.say("Je prends « Cathédrale » : les épaules montent soutenir le chaton.")
    d.tap("Cathédrale")
    d.settle(4, 90)
    d.orbit(400, 0, 3.5)
    d.say("Le profil, c’est la forme de la section de l’anneau. Je choisis « Demi-jonc », bombé dessus et plat côté doigt.")
    d.tap("Demi-jonc", region="panel", zoom=True)
    d.settle(3, 90)
    d.say("Le tour de doigt : je fais glisser le curseur de cinquante-quatre à cinquante-deux. Les équivalences américaine et anglaise s’affichent dessous.")
    d.slider("Tour de doigt (taille FR)", 52, 40, 72, dur=3.0)
    d.settle(3, 90)
    d.say("J’élargis le dessous de l’anneau à trois millimètres, pour une bague plus confortable.")
    d.slider("Largeur dessous", 3.0, 1.4, 4.5, dur=3.0)
    d.settle(3, 90)
    d.say("Attention à l’épaisseur : si je descends l’épaisseur dessous à un millimètre, l’application prévient que c’est sous le minimum conseillé.")
    d.slider("Épaisseur dessous", 1.0, 1.0, 3.0, dur=3.0)
    d.settle(3, 90)
    d.callout_text("sous le minimum conseillé", "Alerte : trop fin")
    d.say("Pour corriger, je remonte le curseur à un virgule huit : l’alerte disparaît.")
    d.slider("Épaisseur dessous", 1.8, 1.0, 3.0, dur=3.0)
    d.settle(3, 90)
    d.say("Je choisis le métal de la bague : or gris dix-huit carats rhodié.")
    d.tap("Or gris 18 ct rhodié", region="panel", zoom=True)
    d.settle(3, 90)
    d.say("Je fais tourner la bague pour vérifier le corps sous tous les angles.")
    d.orbit(420, 0, 4.0); d.orbit(0, 260, 2.5); d.orbit(0, -260, 2.5)

    # ---------------- Étape 3 : pierres de décoration ----------------
    d.chapter("Étape 3 · Pierres de décoration")
    d.say("Dernière étape de construction : les pierres de décoration. Bouton « Suivant ».")
    d.tap("Suivant : Pierres de décoration", zoom=True)
    d.settle(4, 90)
    d.say("J’agrandis d’abord les pierres du halo, à un virgule six millimètre.")
    d.slider("Ø pierres de halo", 1.6, 0.8, 2.2, dur=3.0)
    d.settle(3, 90)
    d.say("Le pavé sur les épaules est activé. Je règle ses pierres à un virgule quatre millimètre.")
    d.slider("Ø pierres de pavé", 1.4, 0.8, 2.2, dur=3.0)
    d.settle(3, 90)
    d.say("Le serti d’accompagnement : grains partagés, rail, barrettes… Je choisis le micro-pavé sur deux rangs.")
    d.tap("Micro-pavé 2 rangs", region="panel", zoom=True)
    d.settle(4, 90)
    d.say("Je fais tourner la bague pour contrôler le pavé.")
    d.orbit(-380, 0, 3.5); d.orbit(0, 220, 2.5)
    d.tap("ISO", region="view", zoom=True, scroll=False); d.pause(2)

    # ---------------- Corriger une erreur ----------------
    d.chapter("Corriger une erreur")
    d.say("Voyons comment repérer et corriger une erreur. Je prends l’outil « Déplacer ».")
    d.tap("Déplacer", region="view", zoom=True, scroll=False)
    d.say("Je touche la pierre du centre : tout le chaton est sélectionné, avec ses flèches de déplacement.")
    d.tap_view([(560, 650), (560, 700), (540, 620), (560, 760)], ["Chaton central", "Pierre", "Chaton"])
    d.settle(2, 30)
    d.say("Je désactive « Le corps suit le chaton », pour que le chaton bouge seul.")
    d.toggle("Le corps suit le chaton", want=False)
    d.say("Je choisis un pas d’un demi-millimètre…")
    d.tap("0,5 mm · 15°", region="panel", zoom=True)
    d.say("… et je monte le chaton en touchant quatre fois le « plus » de l’axe Y.")
    for _ in range(4):
        d.tap_axis("Y", +1); d.pause(1.5)
    d.settle(3, 60)
    d.say("Le chaton s’est détaché du corps : le contrôle des liaisons passe au rouge et annonce une pièce flottante. Une bague ne doit jamais en avoir : elle ne pourrait pas être fondue d’un seul bloc.")
    d.callout("Pièce flottante !", box=LINK, dur=5)
    d.say("Pour corriger, je touche la flèche « Annuler », en haut, autant de fois que nécessaire.")
    for _ in range(4):
        d.tap_desc("Annuler", label="Annuler"); d.pause(1.2)
    d.settle(3, 60)
    d.say("Tout est de nouveau relié, en vert. Le bouton « Rétablir », juste à côté, refait un geste annulé.")
    d.callout("Toutes reliées", box=LINK, dur=4)
    d.tap("Choisir", region="view", zoom=True, scroll=False)

    # ---------------- Finitions : mesurer, rendu, rapport, export ----------------
    d.chapter("Finitions · contrôle, rendu, rapport, export")
    d.say("L’outil « Mesurer » donne les cotes de la bague et colore les épaisseurs du métal : en rouge, ce qui descend sous zéro virgule six millimètre.")
    d.tap("Mesurer", region="view", zoom=True, scroll=False)
    d.settle(4, 60)
    d.orbit(380, 0, 3.0)
    d.tap("Choisir", region="view", zoom=True, scroll=False)
    d.say("Le bouton appareil photo, en haut, ouvre le rendu réaliste de la bague.")
    d.tap_desc("Rendu", label="Rendu")
    d.settle(10, 120)
    d.say("On peut changer l’ambiance : lumière du jour, bougie, fond clair. Je prends la lumière du jour.")
    d.tap("Lumière du jour", zoom=True, scroll=False)
    d.settle(8, 120)
    d.say("De là, on envoie l’image à la cliente ou on crée une vidéo à trois cent soixante degrés. Je reviens à l’atelier.")
    d.tap_desc("Retour", label="Retour")
    d.settle(3, 60)
    d.say("Le bouton document ouvre le rapport : poids du métal, liste des pierres et chiffrage d’après la grille tarifaire.")
    d.tap_desc("Rapport", label="Rapport")
    d.settle(8, 150)
    d.scroll(-1); d.pause(1.5); d.scroll(-1); d.pause(1.5); d.scroll(-1); d.pause(1.5)
    d.tap_desc("Retour", label="Retour")
    d.settle(3, 60)
    d.say("Enfin, le bouton « Exporter » : les plans en PDF avec les vues cotées, et les fichiers STL, 3MF ou OBJ pour l’impression 3D en cire ou en résine.",
          tts="Enfin, le bouton Exporter : les plans en P D F avec les vues cotées, et les fichiers S T L, 3 M F ou O B J pour l’impression 3D en cire ou en résine.")
    d.tap_desc("Export", label="Exporter")
    d.pause(3)
    d.tap_desc("Retour", label="Retour")
    d.settle(3, 60)
    d.say("La bague est terminée : chaton, serti, corps, pierres de décoration, contrôle et export. Vous pouvez reprendre chaque geste à votre rythme.")
    d.orbit(500, 0, 5.0)


def collier(d):
    d.chapter("Partie 2 · Le collier — Accueil")
    d.say("Dans cette deuxième partie, nous construisons un collier : la chaîne, un pendentif serti, des pierres serties sur la chaîne, un pont de chaîne avec une médaille, puis les finitions.")
    new_project(d, "Collier libre", "Collier Saphir", "Mme L")

    # ---------------- Étape 1 : chaîne ----------------
    d.chapter("Étape 1 · La chaîne")
    d.say("Le collier est posé sur un buste de présentation. Je le fais tourner du doigt pour le voir de côté.")
    d.orbit(420, 0, 3.5); d.orbit(-420, 0, 3.0)
    d.say("Je règle la longueur de la chaîne, fermoir compris : quarante-deux centimètres, la longueur dite princesse.")
    d.slider("Longueur", 420, 300, 900, dur=3.5)
    d.settle(3, 90)
    d.say("Je choisis la maille. Voici la chaîne trombone, à grands maillons allongés…")
    d.tap("Trombone", region="panel", zoom=True)
    d.settle(3, 90)
    d.say("… mais pour ce collier je préfère un forçat fin, plus discret.")
    d.tap("Forçat fine", region="panel", zoom=True)
    d.settle(3, 90)

    # ---------------- Étape 2 : éléments ----------------
    d.chapter("Étape 2 · Pendentif, pierres et pont")
    d.say("Je passe à l’étape « Éléments » : tout ce qui se pose sur la chaîne.")
    d.tap("Suivant : Éléments", zoom=True)
    d.settle(3, 90)
    d.say("Je commence par le pendentif : je touche « plus Pendentif serti ».")
    d.tap("+ Pendentif serti", region="panel", zoom=True)
    d.settle(3, 90)
    d.say("Le pendentif apparaît au milieu, sous la chaîne. Je choisis sa pierre : ligne « Pierre », puis saphir bleu.")
    d.tap("Pierre", region="panel")
    d.tap("Saphir bleu")
    d.settle(3, 90)
    d.say("Puis sa taille : une poire facettée.")
    d.tap("Taille", region="panel")
    d.tap("Poire")
    d.settle(3, 90)
    d.say("J’agrandis la pierre à onze millimètres.")
    d.slider("Largeur de la pierre", 11, 5, 25, dur=3.0)
    d.settle(3, 90)
    d.say("La monture qui sertit la pierre : serti clos, dentelle, perlé, soleil ou filigrane. Je choisis « Perlé ».")
    d.tap("Perlé", region="panel", zoom=True)
    d.settle(3, 90)
    d.say("Le sens du pendentif : une poire peut pointer vers le bas ou vers le haut. Je la retourne…")
    d.tap("Retourné", region="panel", zoom=True)
    d.settle(3, 90)
    d.say("… puis je la remets dans le sens normal. Il n’y a pas d’inclinaison : la pesanteur tient toujours le pendentif d’aplomb.")
    d.tap("Normal", region="panel", zoom=True)
    d.settle(3, 90)
    d.say("Je l’éloigne un peu de la chaîne avec une chaîne d’accroche de six millimètres.")
    d.slider("Chaîne d’accroche", 6, 0, 300, dur=2.5)
    d.settle(3, 90)

    d.say("J’ajoute maintenant des pierres serties directement sur la chaîne : « plus Pierre sertie sur la chaîne ».")
    d.tap("+ Pierre sertie sur la chaîne", region="panel", zoom=True, up=True)
    d.settle(3, 90)
    d.say("Je la décale à trois centimètres du milieu…")
    d.slider("Position le long du rang", 30, -190, 190, dur=3.0)
    d.settle(3, 90)
    d.say("… et j’active « Doubler en miroir » : la même pierre apparaît de l’autre côté, parfaitement symétrique.")
    d.toggle("Doubler en miroir", want=True)
    d.settle(3, 90)

    d.say("Je crée un pont de chaîne entre deux points du collier. Je passe en vue de face pour bien viser.")
    d.tap("FACE", region="view", zoom=True, scroll=False)
    d.settle(3, 60)
    d.say("Je touche « plus Pont de chaîne » : un bandeau me demande de toucher le premier point, puis le second.")
    d.tap("+ Pont de chaîne", region="panel", zoom=True, up=True)
    d.say("Je touche le premier point, à gauche sur la chaîne…")
    d.tap_xy(390, 960, label="1er point")
    d.say("… puis le second, à droite.")
    d.tap_xy(690, 960, label="2e point")
    d.settle(3, 90)
    d.say("La chaîne se tend entre les deux points. Je règle sa courbure : plus elle est grande, plus le pont descend.")
    d.slider("Courbure", 35, 0, 150, dur=3.5)
    d.settle(3, 90)
    d.say("J’enfile quelques perles sur le pont.")
    d.slider("Perles enfilées sur le pont", 6, 0, 30, dur=2.5)
    d.settle(3, 90)
    d.say("Puis j’accroche une médaille au milieu du pont : « plus Médaille », dans « Accrocher sur ce pont ».")
    d.tap("+ Médaille", region="panel", zoom=True, last=True)
    d.settle(3, 90)
    d.say("Je choisis une médaille avec une pierre au centre.")
    d.tap("Pierre au centre", region="panel", zoom=True)
    d.settle(3, 90)
    d.tap("ISO", region="view", zoom=True, scroll=False)
    d.settle(3, 60)
    d.orbit(380, 0, 3.0)

    d.say("Une erreur ? J’ajoute par mégarde un cadenas…")
    d.tap("+ Cadenas", region="panel", zoom=True)
    d.settle(3, 90)
    d.say("… je touche simplement « Annuler », en haut, et il disparaît.")
    d.tap_desc("Annuler", label="Annuler")
    d.settle(3, 90)

    d.say("Pour déplacer une pièce, je prends l’outil « Déplacer » et je choisis le pendentif dans la liste.")
    d.tap("Déplacer", region="view", zoom=True, scroll=False)
    d.tap("1 · Pendentif serti", region="panel", zoom=True)
    d.settle(2, 60)
    d.say("Je le fais glisser le long de la chaîne, puis je le remets au milieu.")
    d.slider("Le long du rang (X)", 25, -190, 190, dur=3.0)
    d.settle(3, 90)
    d.slider("Le long du rang (X)", 0, -190, 190, dur=2.5)
    d.settle(3, 90)
    d.tap("Choisir", region="view", zoom=True, scroll=False)

    # ---------------- Étape 3 : finitions ----------------
    d.chapter("Étape 3 · Finitions")
    d.say("Dernière étape, les finitions : bouton « Suivant : Finitions ».")
    d.tap("Suivant : Finitions", zoom=True)
    d.settle(3, 90)
    d.say("Je règle la chaînette de rallonge du fermoir à cinq centimètres.")
    d.slider("Chaînette de rallonge", 50, 0, 120, dur=2.5)
    d.settle(3, 90)
    d.say("Le métal des apprêts : chaîne, anneaux et montures. Je choisis l’or jaune dix-huit carats.")
    d.tap("Or jaune 18 ct", region="panel", zoom=True)
    d.settle(3, 90)
    d.say("Je retire le buste pour voir le collier seul…")
    d.toggle("Buste de présentation", want=False)
    d.settle(3, 90)
    d.orbit(300, 0, 3.0)
    d.say("… puis je le remets.")
    d.toggle("Buste de présentation", want=True)
    d.settle(3, 90)
    d.say("Le rapport donne la nomenclature de montage : perles, longueurs de chaîne, anneaux, fermoir, et le poids estimé.")
    d.tap_desc("Rapport", label="Rapport")
    d.settle(8, 150)
    d.scroll(-1); d.pause(1.5); d.scroll(-1); d.pause(1.5)
    d.tap_desc("Retour", label="Retour")
    d.settle(3, 60)
    d.say("Et le rendu réaliste, à envoyer à la cliente.")
    d.tap_desc("Rendu", label="Rendu")
    d.settle(10, 120)
    d.pause(3)
    d.tap_desc("Retour", label="Retour")
    d.settle(3, 60)
    d.say("Le collier est terminé : chaîne, pendentif serti, pierres sur la chaîne, pont et médaille, finitions. Chaque geste peut être repris à votre rythme.")
    d.orbit(-450, 0, 5.0)


# Points à toucher sur l'oreille (écran 1080 × 2400, vue d'ouverture), mesurés dans le moteur 3D à la taille de la vue
EAR = {"2e trou": (556, 1238), "hélix": (726, 672), "tragus": (358, 980), "chaîne": (700, 900)}


def touch(d, what, label):
    """Toucher un bijou ou une chaîne dans la vue 3D, encadré et agrandi."""
    x, y = EAR[what]; d.tap_xy(x, y, label=label, zoom=True, box=(x - 52, y - 52, x + 52, y + 52))


def oreille(d):
    """Piercings : relier deux bijoux par une chaîne, puis une chaîne à une autre (demande de Sébastien, 23/12/2026)."""
    d.chapter("Piercings · relier avec une chaîne")
    d.say("Dans cette démonstration, je relie deux piercings avec une chaîne, puis j’accroche une deuxième chaîne à la première.")
    quick_project(d, "Oreille et piercings")
    d.say("L’oreille s’ouvre avec quatre bijoux déjà posés. Les points gris sont les trous libres.")
    d.pause(1)

    d.chapter("1 · Ouvrir l’onglet Chaînes")
    d.say("Je passe à l’étape deux, « Bijoux ».")
    d.tap("Suivant : Bijoux", zoom=True)
    d.settle(3, 60)
    d.say("Je touche l’onglet « Chaînes ».")
    d.tap("Chaînes (0)", region="panel", zoom=True)

    d.say("Je me mets bien en face avec le bouton « Face ».")
    d.tap("FACE", region="view", scroll=False); d.pause(1.5)

    d.chapter("2 · Relier deux bijoux")
    d.say("Puis « plus Chaîne, touchez deux points ». L’application attend maintenant deux touchers sur l’oreille.")
    d.tap("+ Chaîne : touchez deux points", region="panel", zoom=True)
    d.say("Premier point : je touche le bijou d’où part la chaîne, ici le deuxième trou du lobe.")
    touch(d, "2e trou", "1er point : départ"); d.pause(1.5)
    d.say("Deuxième point : je touche le bijou où elle arrive, le grimpeur de l’hélix.")
    touch(d, "hélix", "2e point : arrivée")
    d.settle(4, 60)
    d.say("La chaîne se tend entre les deux bijoux. Les anneaux d’accroche s’ajoutent tout seuls, et ses réglages s’ouvrent en bas.")
    d.pause(2)

    d.chapter("3 · Régler la chaîne")
    d.say("Le creux règle le tombé : plus il est grand, plus la chaîne pend.")
    d.slider("Creux de la chaîne", 10, 0, 25, dur=3.0)
    d.settle(3, 60)
    d.say("Plus bas, j’accroche une médaille au milieu de la chaîne.")
    d.tap("+ Médaille", region="panel", zoom=True)
    d.settle(4, 60)

    d.chapter("4 · Relier une chaîne à une autre")
    d.say("Une chaîne peut aussi partir d’une autre chaîne. Je retouche l’onglet « Chaînes » pour revenir à la liste.")
    d.tap("Chaînes (1)", region="panel", zoom=True, up=True)
    d.say("Je touche de nouveau « plus Chaîne, touchez deux points ».")
    d.tap("+ Chaîne : touchez deux points", region="panel", zoom=True)
    d.say("Premier point : cette fois, je touche la chaîne elle-même.")
    touch(d, "chaîne", "1er point : la chaîne"); d.pause(1.5)
    d.say("Deuxième point : le saphir du tragus, de l’autre côté de l’oreille.")
    touch(d, "tragus", "2e point : tragus")
    d.settle(4, 60)
    d.say("Les deux parties sont reliées. De profil, on voit que les chaînes reposent sur la peau.")
    d.tap("PROFIL", region="view", scroll=False); d.pause(2.5); d.tap("FACE", region="view", scroll=False); d.pause(2)

    d.chapter("5 · Corriger")
    d.say("Je me suis trompé ? La flèche « Annuler », en haut, retire la dernière chaîne…")
    d.tap_desc("Annuler", label="Annuler"); d.settle(3, 45)
    d.say("… et « Rétablir » la remet.")
    d.tap_desc("Rétablir", label="Rétablir"); d.settle(3, 45)

    d.chapter("Rendu")
    d.say("Pour finir, le bouton appareil photo montre le rendu réaliste.")
    d.tap_desc("Rendu", label="Rendu")
    d.settle(10, 120); d.pause(3)
    d.say("À retenir : onglet « Chaînes », « plus Chaîne », puis le bijou de départ et le bijou d’arrivée.")
    d.pause(2)


# ---------------- Démos courtes, une par catégorie (23/12/2026) ----------------

def quick_project(d, cell):
    """Case de l'accueil, puis « Créer » avec le nom proposé : la saisie est montrée dans les tutoriels complets."""
    if cell:
        d.say(f"Je touche la case « {cell} », puis « Créer ».")
        d.tap(cell, scroll=True)
    else:
        d.say("Je touche le bouton doré « plus », en bas à droite, puis « Créer ».")
        d.tap_desc("Nouveau projet", label="Nouveau projet")
    d.pause(1); d.tap("Créer")
    d.settle(8, 120)
    if cell: d.project = cell
    d.frame("FACE" if cell == "Oreille et piercings" else "ISO")


def demo(d, title, cell, intro, steps, view="ISO", views=("FACE", "PROFIL", "DESSUS", "ISO"), turn=None):
    """Ouvre la case de l'accueil, enchaîne les gestes (phrase, geste), puis montre le rendu.
    `view` : vue recadrée sans geste montré après chaque réglage, pour que le bijou qui grandit reste entier à l'écran."""
    d.chapter(title); d.say(intro)
    quick_project(d, cell)
    if view != "ISO": d.frame(view)
    for text, act in steps:
        d.say(text); act(); d.settle(3, 90); d.frame(view)
    if views:
        d.say(turn or "Les boutons Face, Profil et Dessus montrent le bijou sous tous les angles.")
        for v in views: d.tap(v, region="view", scroll=False); d.pause(1.8)
    d.say("Et voici le rendu réaliste, avec le bouton appareil photo.")
    d.tap_desc("Rendu", label="Rendu"); d.settle(10, 120); d.pause(3)


def _p(d, label, **k): return lambda: d.tap(label, region="panel", zoom=True, **k)
def _next(d, label): return lambda: d.tap("Suivant : " + label, zoom=True)
def _slide(d, label, to, lo, hi): return lambda: d.slider(label, to, lo, hi, dur=3.0)
def _pick(d, row, value): return lambda: (d.tap(row, region="panel"), d.tap(value))


def creole(d):
    demo(d, "Créole", "Créole (boucle)", "Une créole en quelques gestes : le modèle, la taille, puis les pierres.", [
        ("Je pars d’un modèle tout prêt : « Goutte dégradée ».", _p(d, "Goutte dégradée")),
        ("J’agrandis le diamètre intérieur à trente millimètres.", _slide(d, "Diamètre intérieur", 30, 7, 70)),
        ("Puis la largeur de la bande.", _slide(d, "Largeur de la bande", 3, 1.2, 14)),
        ("Et je passe à l’étape suivante.", _next(d, "Éléments"))])


def pendante(d):
    demo(d, "Boucles pendantes", "Boucles pendantes", "Une boucle pendante se construit étage par étage, chacun articulé sous le précédent.", [
        ("Je pars du modèle « Trois pierres ».", _p(d, "Trois pierres")),
        ("Je passe à l’étape « Étages ».", _next(d, "Étages")),
        ("Chaque étage a sa pierre. Pour le premier, je choisis une émeraude.", _pick(d, "Pierre", "Émeraude")),
        ("J’agrandis cette pierre à six millimètres.", _slide(d, "Largeur de la pierre", 6, 1.5, 25))], view="FACE", views=("ISO", "FACE"), turn="Les boutons ISO et Face montrent le bijou de trois quarts, puis de face.")


def contour(d):
    demo(d, "Contour d’oreille", "Contours d’oreille", "Un contour d’oreille suit la courbe du lobe. Je pars d’un modèle, puis je règle la courbe.", [
        ("Je choisis « Grimpeur marquise ».", _p(d, "Grimpeur marquise")),
        ("J’ajoute des pierres : neuf au total.", _slide(d, "Nombre de pierres", 9, 1, 15)),
        ("Et j’accentue la courbure.", _slide(d, "Courbure", 80, -200, 200))], view="FACE", views=("ISO", "FACE"), turn="Les boutons ISO et Face montrent le bijou de trois quarts, puis de face.")


def puces(d):
    demo(d, "Puces d’oreilles", "Puces d’oreilles", "Une puce d’oreille : la pierre, le serti, puis l’attache.", [
        ("Je touche la ligne « Pierre » et je choisis l’émeraude.", _pick(d, "Pierre", "Émeraude")),
        ("Je règle la largeur de la pierre à six millimètres.", _slide(d, "Largeur de la pierre", 6, 2, 14)),
        ("J’ajoute un halo : son siège en or apparaît autour de la pierre.", _p(d, "1 halo")),
        ("Puis je passe à l’attache.", _next(d, "Attache")),
        ("Je choisis la dormeuse, qui se referme derrière l’oreille.", _p(d, "Dormeuse")),
        ("À l’étape « Décor », les diamants du halo se posent tout autour.", _next(d, "Décor"))], view="FACE", views=("ISO", "FACE"), turn="Les boutons ISO et Face montrent le bijou de trois quarts, puis de face.")


def bracelet(d):
    demo(d, "Bracelet", "Jonc ou bracelet", "Un bracelet rivière : je pars d’un modèle et je règle les pierres.", [
        ("Je choisis « Rivière deux pierres ».", _p(d, "Rivière deux pierres")),
        ("Le diamètre intérieur donne le tour de poignet : cinquante-huit millimètres.", _slide(d, "Diamètre intérieur", 58, 50, 75)),
        ("Le dégradé réduit les pierres vers les bouts : les plus grosses restent au sommet.", _slide(d, "Dégradé vers les bouts", 40, 0, 65))])


def pendentif(d):
    demo(d, "Pendentif", "Pendentif", "Un pendentif : la pierre, sa taille, puis la bélière où passe la chaîne.", [
        ("Je touche « Pierre » et je choisis la tanzanite.", _pick(d, "Pierre", "Tanzanite")),
        ("Je touche « Taille » : la poire laisse place au cœur.", _pick(d, "Taille", "Cœur")),
        ("Je passe à l’étape « Bélière ».", _next(d, "Bélière")),
        ("Je choisis la bélière « Pavée », sertie de diamants.", _p(d, "Pavée"))], view="FACE", views=("ISO", "FACE"), turn="Les boutons ISO et Face montrent le bijou de trois quarts, puis de face.")


def chevaliere(d):
    demo(d, "Chevalière", "Chevalière", "Une chevalière : la forme du plateau, le corps, puis le bord perlé.", [
        ("Je choisis un plateau « Coussin ».", _p(d, "Coussin")),
        ("Je touche « Monobloc » : la tête est prise dans la masse.", _p(d, "Monobloc (tête dans la masse)")),
        ("J’élargis le plateau à treize millimètres.", _slide(d, "Largeur du plateau", 13, 7, 18)),
        ("Le perlage pose une rangée de petites billes au bord.", lambda: d.toggle("Perlage (millegrain) autour du plateau", want=True))])


def baguelibre(d):
    def motif():
        d.tap("Ajouter un élément", region="panel", exact=False); d.tap("Feuille")
    demo(d, "Bague libre", "Création libre", "La création libre part d’un anneau nu : on ajoute chaque élément soi-même.", [
        ("Je passe à l’étape « Éléments ».", _next(d, "Éléments")),
        ("Je touche « Ajouter un élément », puis « Feuille ».", motif),
        ("La feuille est prise par les flèches. Je la fais avancer d’un cran sur l’anneau.", lambda: d.tap_axis("X", +1)),
        ("Je reviens à l’outil « Choisir ».", lambda: d.tap("Choisir", region="view", zoom=True, scroll=False))])


def baguecourte(d):
    demo(d, "Bague", None, "Une bague en trois étapes : le chaton avec sa pierre, le corps, puis les pierres de décoration.", [
        ("Je touche la ligne « Pierre » et je choisis le saphir bleu.", _pick(d, "Pierre", "Saphir bleu")),
        ("Puis la ligne « Taille » : je prends l’ovale.", _pick(d, "Taille", "Ovale")),
        ("À l’étape « Corps », l’anneau se construit sous le chaton.", _next(d, "Corps")),
        ("Et à la troisième étape, les pierres de décoration se posent.", _next(d, "Pierres de décoration"))])


def colliermodele(d):
    demo(d, "Collier", "Collier", "Un collier : je pars d’un modèle, puis je règle la longueur et j’ajoute un rang.", [
        ("Je choisis « Pendentif halo sur chaîne ».", _p(d, "Pendentif halo sur chaîne")),
        ("Je règle la longueur à quarante-cinq centimètres, fermoir compris.", _slide(d, "Longueur", 450, 300, 900)),
        ("« Plus Rang » ajoute une deuxième chaîne, un peu plus longue que la première.", _p(d, "+ Rang"))],
        view="FACE", views=("ISO", "FACE"), turn="Les boutons ISO et Face montrent le collier de trois quarts, puis de face.")


def collierlibre(d):
    def pont():
        d.tap("+ Pont de chaîne", region="panel", zoom=True); d.pause(1)
        d.tap_xy(390, 960, label="1er point", zoom=True); d.pause(1.2)
        d.tap_xy(690, 960, label="2e point", zoom=True)
    demo(d, "Collier libre", "Collier libre", "Le collier libre part d’une chaîne nue : on accroche chaque élément soi-même, et on relie deux points par une chaîne.", [
        ("Je passe à l’étape « Éléments ».", _next(d, "Éléments")),
        ("Je touche « plus Pont de chaîne », puis deux points de la chaîne : un à gauche, un à droite.", pont),
        ("La chaîne se tend entre les deux points. Je règle sa courbure.", _slide(d, "Courbure", 35, 0, 150)),
        ("Et j’accroche une médaille au milieu du pont.", lambda: d.tap("+ Médaille", region="panel", zoom=True, last=True))],
        view="FACE", views=("ISO", "FACE"), turn="Les boutons ISO et Face montrent le collier de trois quarts, puis de face.")


def diag(d):
    """Essai court : collier jusqu'au choix de la pierre du pendentif, puis la taille, la largeur et la monture."""
    new_project(d, "Collier libre", "Essai", "")
    d.tap("Suivant : Éléments"); d.settle(3, 90)
    d.tap("+ Pendentif serti", region="panel"); d.settle(3, 90)
    d.tap("Pierre", region="panel"); d.tap("Saphir bleu"); d.settle(3, 90)
    d.diag("retour-pierre")
    d.tap("Taille", region="panel"); d.tap("Poire"); d.settle(3, 90)
    d.slider("Largeur de la pierre", 11, 5, 25, dur=3.0); d.settle(3, 90)
    d.tap("Perlé", region="panel"); d.settle(3, 90)
    d.diag("fin")
