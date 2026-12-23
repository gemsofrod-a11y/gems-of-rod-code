package fr.gemsofrod.encyclopedie.data

internal const val FR = """
ui|Animation|Lire|Mettre en pause|Étape
roche_magmatique|Le magma monte des profondeurs et remplit une grande poche.|En profondeur, il refroidit lentement : les cristaux ont le temps de grossir. C'est le granite.|En surface, la lave fige vite : ses grains restent minuscules.|Les diamants du manteau remontent par une cheminée étroite, la kimberlite.
roche_pegmatite|Le granite fige depuis les bords. Il reste une dernière poche de magma.|Elle est riche en eau et en éléments rares, que les autres minéraux n'ont pas absorbés.|Dans cet espace libre, de gros cristaux poussent depuis les parois.|Les éléments rares se rassemblent : béryl, tourmaline et morganite.
roche_metamorphique|Une roche ancienne est enfouie, toujours plus profond.|La chaleur et la pression la plissent, sans la faire fondre.|Ses minéraux se réorganisent et s'alignent.|De nouveaux cristaux naissent : rubis dans le marbre, grenats dans le schiste.
roche_sedimentaire|Sable et débris se déposent au fond de l'eau, grain après grain.|Le poids des couches les tasse, puis elles se cimentent.|Plus tard, l'eau de pluie dissout la silice et s'infiltre dans les fissures.|L'eau s'en va, la silice reste : c'est l'opale.
formation_diamant|À plus de 150 km de profondeur, la chaleur et la pression sont extrêmes.|Les atomes de carbone se lient en un réseau très serré : le diamant.|Un magma rare, la kimberlite, l'emporte rapidement vers la surface.
formation_emeraude|La roche se fracture. Une eau brûlante y circule.|Elle réunit deux éléments rarement voisins : le béryllium, et le chrome ou le vanadium.|En refroidissant, elle dépose des prismes à six pans : l'émeraude.
formation_corindon|La chaleur transforme des roches riches en aluminium et pauvres en silice.|Le corindon grandit : rouge avec du chrome, bleu avec du fer et du titane.|La montagne s'use. Lourds et durs, rubis et saphirs s'accumulent dans les graviers des rivières.
cristal_cubique|La maille : trois axes égaux, tous à angle droit.|Elle se répète à l'identique dans les trois directions.|Le cristal garde cette régularité : ici un octaèdre, comme le diamant.
cristal_quadratique|La maille : deux axes égaux, un troisième différent, tous à angle droit.|Elle se répète à l'identique dans les trois directions.|Le cristal est un prisme à base carrée, comme le zircon.
cristal_hexagonal|La maille : trois axes égaux à 120° et un axe vertical.|Les mailles s'emboîtent comme les alvéoles d'une ruche.|Le cristal a souvent six pans, comme le béryl ou le quartz.
cristal_monoclinique|La maille : trois axes inégaux, dont un penché.|Elle se répète, toujours avec la même inclinaison.|Le cristal est un prisme penché, comme l'orthose ou l'azurite.
cristal_orthorhombique|La maille : trois axes inégaux, tous à angle droit.|Elle se répète à l'identique dans les trois directions.|Le cristal est un prisme droit, comme la topaze ou le péridot.
cristal_triclinique|La maille : trois axes inégaux, aucun angle droit.|Elle se répète, penchée dans tous les sens.|Le cristal est le moins symétrique de tous, comme l'amazonite ou le disthène.
traitement_chauffage|Le saphir est pâle, voilé par de fines aiguilles de rutile.|À très haute température, les aiguilles se dissolvent et la couleur change.|Après refroidissement, la pierre est plus vive et plus pure. L'effet est stable.
traitement_huilage|Des fissures blanches ouvertes en surface gênent la vue.|L'huile ou la résine y pénètre et les rend presque invisibles.|À la loupe, le remplissage se devine encore : reflets gras et bulles.
traitement_irradiation|La topaze sort de terre incolore.|Un rayonnement modifie ses atomes : elle devient brune.|Un léger chauffage stabilise la couleur : elle vire au bleu.
traitement_diffusion|À gauche le titane, à droite le béryllium : des éléments colorants entourent la pierre.|À très haute température, le titane reste en surface, le béryllium entre en profondeur.|Repolie, la première perd sa couleur. La seconde la garde.
traitement_verre|Ce rubis est traversé de larges fractures.|Un verre au plomb fondu les remplit : la pierre semble pure.|Il se trahit par des éclairs bleus ou orangés et des bulles. La pierre reste fragile.
traitement_teinture|La pierre est poreuse et parcourue de fissures.|Le colorant s'y infiltre et se concentre dans les creux.|Un coton imbibé d'acétone peut se colorer : le test abîme la pierre, laissez-le aux professionnels.
traitement_blanchiment|Un jade porte des taches brunes.|Un bain chimique les efface, mais laisse la matière poreuse.|Une résine comble ensuite les pores. Les deux traitements vont souvent ensemble.
traitement_hpht|Un diamant brun est placé entre des enclumes.|Pression et chaleur extrêmes réarrangent ses atomes.|Le diamant ressort incolore. Seul un laboratoire peut le prouver.
traitement_enrobage|Une vapeur de métal se dépose sur la pierre incolore.|Cette couche très fine crée des couleurs irisées.|À l'usage, elle se raye et disparaît d'abord sur les arêtes.
traitement_stabilisation|Cette turquoise est poreuse et friable.|La résine remplit les pores : la pierre durcit, sa couleur se renforce.|Une goutte d'eau perle en surface, au lieu d'être absorbée.
traitement_laser|Une inclusion noire se voit dans le diamant.|Un laser perce un canal très fin jusqu'à elle.|Un acide la blanchit. À la loupe, le tunnel reste visible.
instrument_refractometre|La pierre est posée table en bas, sur une goutte de liquide.|Selon l'angle, la lumière entre dans la pierre ou est entièrement renvoyée.|La limite entre clair et sombre se lit sur l'échelle : c'est l'indice de réfraction.
instrument_balance|La pierre est d'abord pesée dans l'air.|Plongée dans l'eau, elle est poussée vers le haut et semble plus légère.|La différence entre les deux pesées donne sa densité.
instrument_dichroscope|La lumière traverse la pierre et entre dans le tube.|Un cristal de calcite la sépare en deux images.|Deux couleurs différentes : la pierre est pléochroïque. Tournez, elles s'échangent.
instrument_polariscope|Deux filtres croisés arrêtent la lumière.|On place une pierre entre eux et on la fait tourner.|À gauche, un grenat reste sombre. À droite, un saphir s'allume et s'éteint.
instrument_spectroscope|La lumière traverse la pierre, puis un prisme.|Le prisme l'étale en arc-en-ciel. Certaines couleurs manquent : la pierre les a absorbées.|Ces bandes sombres sont une signature. Ici, celle du chrome dans le rubis.
instrument_loupe|Des cristaux inclus racontent la naissance de la pierre.|Un voile de minuscules gouttes montre une fracture naturellement cicatrisée.|Des bulles dans une fissure trahissent un remplissage.
instrument_uv|Sous ondes longues, le rubis rougeoie et certains diamants bleuissent.|Dans le noir, le grenat, lui, ne réagit pas.|Sous ondes courtes, la réaction change : on compare les deux.
instrument_chelsea|À l'œil nu, ces trois pierres vertes se ressemblent.|À travers le filtre, une émeraude riche en chrome paraît rouge.|Les autres restent vertes. C'est un indice, jamais une preuve.
instrument_mohs|Une pointe plus tendre glisse : sa trace s'efface.|Une pointe plus dure raye la pierre pour de bon.|De 1 à 10, les écarts ne sont pas égaux : le diamant est très loin devant.
instrument_conductivite|La pointe de la sonde est chauffée.|Le diamant emporte la chaleur d'un coup, l'imitation la garde sous la pointe.|L'appareil l'affiche. La moissanite conduit aussi la chaleur : il faut un second test, électrique.
lapidaire_machine|La pierre, collée sur le dop, touche le plateau à l'angle choisi.|On la lève, on tourne l'index, on taille la facette suivante.|Pour changer d'angle, on déplace la tête le long du mât.
lapidaire_disques|Dégrossissage : de gros grains donnent la forme et laissent de profondes rayures.|Formage : un grain plus fin place les facettes.|Pré-polissage : les rayures deviennent invisibles à l'œil nu.|Polissage : la surface est lisse, la pierre renvoie enfin la lumière.
lapidaire_index|La roue porte 96 dents. Huit facettes : on s'arrête toutes les 12 dents.|À chaque arrêt, une facette. La pierre se ferme, régulière.|La même roue donne 4, 6, 8 ou 3 facettes : il suffit de diviser 96.
lapidaire_optique|Bon angle : la lumière se réfléchit deux fois et revient à l'œil.|Pavillon trop plat : elle traverse, on voit au travers. C'est la fenêtre.|Pavillon trop profond : elle fuit sur le côté, le centre paraît noir.
lapidaire_conservation|Eau tiède, savon doux et brosse souple.|Une pierre dure raye les plus tendres : une pochette pour chacune.|Un passage brutal du chaud au froid peut fendre une pierre.
diamant_couleur|Le diamant est posé table en bas sur un fond blanc.|On l'entoure de pierres étalons, de l'incolore au jaune.|On le rapproche de celle qui a la même teinte : c'est son grade.
diamant_purete|Rien à voir à la loupe ×10 : la pierre est très pure.|De minuscules points apparaissent, à la loupe seulement.|Des inclusions visibles à l'œil nu : la pierre est classée I.
achat_examen|La couleur : ni trop pâle, ni trop sombre.|La pureté : la loupe parcourt toute la pierre.|L'origine et les traitements : écrits sur le certificat.|L'entretien : la résistance de la pierre décide de son usage.
nuancier_couleur|La teinte : rouge, vert, bleu… la famille de couleur.|La saturation : de grise à intense.|La luminosité : de presque noire à claire.
litho_rechargement|Un rinçage à l'eau claire, sauf pour les pierres tendres ou poreuses.|Une nuit sous la pleine lune, la méthode dite la plus douce.|Poser la pierre sur un amas de quartz.
litho_associations|La tradition part d'une intention, puis choisit la pierre.|On en réunit deux ou trois, plutôt qu'un grand nombre.
meteorite_siderite|Dans un astéroïde encore fondu, le métal lourd coule vers le centre.|Un choc brise l'astéroïde et libère son noyau.|Sur une tranche polie, l'acide révèle un motif de lamelles : les figures de Widmanstätten.
meteorite_siderolithe|Des cristaux d'olivine flottent au-dessus du métal fondu.|Ils s'y mélangent, puis le tout refroidit très lentement.|En tranche fine, la lumière traverse l'olivine comme un vitrail.
meteorite_chondrite|Au début du système solaire, des poussières fondent en gouttes.|Elles refroidissent et s'agglomèrent en astéroïde.|En coupe, ces petites billes sont intactes : ce sont les chondres.
meteorite_achondrite|Un corps assez gros fond : le métal descend, les roches légères montent.|La lave perce la surface et forme une croûte.|Un choc arrache un éclat, qui finit parfois sur Terre.
fossile_ammonite|L'ammonite nage, puis meurt et tombe au fond.|La vase la recouvre. Des minéraux remplacent ou remplissent la coquille.|En coupe, ses loges apparaissent. Certaines gardent une nacre irisée, l'ammolite.
fossile_trilobite|Le trilobite rampe sur le fond de la mer.|Une coulée de vase l'ensevelit, puis durcit en schiste.|On fend la plaque : d'un côté le fossile, de l'autre son empreinte.
fossile_vertebre|Un os est enfoui avant d'être détruit.|L'eau dépose de la silice colorée dans chacune de ses cellules.|Devenu agate, l'os se taille et se polit comme une gemme.
fossile_vegetal|Un arbre tombe et les cendres le recouvrent.|La silice remplit le bois, cellule par cellule.|Tout est devenu pierre, mais on compte encore les cernes.
fossile_ambre|La résine coule sur l'écorce. Un insecte s'y pose et s'y englue.|Elle est enfouie et durcit pendant des millions d'années.|Polie, elle devient de l'ambre, avec son passager.
fossile_corail|Une colonie de corail bâtit son squelette de calcaire.|Enfouie, elle est remplacée par de la silice, polype par polype.|Taillée en cabochon, elle montre un motif de fleurs.
coquillage_gasteropode|La coquille s'enroule à mesure que l'animal grandit.|À l'intérieur, la nacre s'empile en plaquettes très fines qui décomposent la lumière.|La surface poncée, la nacre apparaît.
coquillage_bivalve|Un corps étranger se glisse dans l'huître.|Pour s'en protéger, elle l'enrobe de nacre, couche après couche.|Au bout de quelques années, c'est une perle.
coquillage_nautile|Le nautile vit dans la dernière loge de sa coquille.|En grandissant, il ferme les anciennes loges. Un tube, le siphon, les relie.|Plus ou moins de liquide dans les loges : il descend ou remonte.
"""
