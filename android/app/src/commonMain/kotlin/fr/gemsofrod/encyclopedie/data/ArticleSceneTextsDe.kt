package fr.gemsofrod.encyclopedie.data

internal const val DE = """
ui|Animation|Abspielen|Pause|Schritt
roche_magmatique|Magma steigt aus der Tiefe auf und füllt eine große Kammer.|In der Tiefe kühlt es langsam ab: Die Kristalle haben Zeit zu wachsen. Das ist Granit.|An der Oberfläche erstarrt die Lava schnell: Ihre Körner bleiben winzig.|Diamanten aus dem Erdmantel steigen durch einen engen Schlot auf, den Kimberlit.
roche_pegmatite|Der Granit erstarrt von den Rändern her. Eine letzte Magmatasche bleibt.|Sie ist reich an Wasser und seltenen Elementen, die andere Minerale nicht aufgenommen haben.|In diesem freien Raum wachsen große Kristalle von den Wänden.|Die seltenen Elemente sammeln sich: Beryll, Turmalin und Morganit.
roche_metamorphique|Ein altes Gestein wird immer tiefer begraben.|Hitze und Druck falten es, ohne es zu schmelzen.|Seine Minerale ordnen sich neu und richten sich aus.|Neue Kristalle entstehen: Rubin im Marmor, Granat im Schiefer.
roche_sedimentaire|Sand und Bruchstücke setzen sich unter Wasser ab, Korn für Korn.|Das Gewicht der Schichten presst sie zusammen, dann verkitten sie.|Später löst Regenwasser Kieselsäure und sickert in die Risse.|Das Wasser verschwindet, die Kieselsäure bleibt: Das ist Opal.
formation_diamant|In mehr als 150 km Tiefe sind Hitze und Druck extrem.|Kohlenstoffatome verbinden sich zu einem sehr dichten Gitter: dem Diamanten.|Ein seltenes Magma, der Kimberlit, trägt ihn rasch an die Oberfläche.
formation_emeraude|Das Gestein bricht auf. Heißes Wasser strömt hindurch.|Es bringt Elemente zusammen, die selten Nachbarn sind: Beryllium sowie Chrom oder Vanadium.|Beim Abkühlen setzt es sechsseitige Prismen ab: Smaragd.
formation_corindon|Hitze verwandelt Gesteine, die reich an Aluminium und arm an Kieselsäure sind.|Korund wächst: rot durch Chrom, blau durch Eisen und Titan.|Der Berg wird abgetragen. Schwer und hart sammeln sich Rubine und Saphire im Flusskies.
cristal_cubique|Die Elementarzelle: drei gleiche Achsen, alle im rechten Winkel.|Sie wiederholt sich unverändert in alle drei Richtungen.|Der Kristall behält diese Regelmäßigkeit: hier ein Oktaeder, wie beim Diamanten.
cristal_quadratique|Die Elementarzelle: zwei gleiche Achsen und eine andere, alle im rechten Winkel.|Sie wiederholt sich unverändert in alle drei Richtungen.|Der Kristall ist ein quadratisches Prisma, wie beim Zirkon.
cristal_hexagonal|Die Elementarzelle: drei gleiche Achsen im Winkel von 120° und eine senkrechte Achse.|Die Zellen greifen ineinander wie Bienenwaben.|Der Kristall hat oft sechs Seiten, wie Beryll oder Quarz.
cristal_monoclinique|Die Elementarzelle: drei ungleiche Achsen, eine davon geneigt.|Sie wiederholt sich, immer mit derselben Neigung.|Der Kristall ist ein geneigtes Prisma, wie Orthoklas oder Azurit.
cristal_orthorhombique|Die Elementarzelle: drei ungleiche Achsen, alle im rechten Winkel.|Sie wiederholt sich unverändert in alle drei Richtungen.|Der Kristall ist ein gerades Prisma, wie Topas oder Peridot.
cristal_triclinique|Die Elementarzelle: drei ungleiche Achsen, kein rechter Winkel.|Sie wiederholt sich, in jede Richtung geneigt.|Der Kristall ist der am wenigsten symmetrische, wie Amazonit oder Disthen.
traitement_chauffage|Der Saphir ist blass, von feinen Rutilnadeln verschleiert.|Bei sehr hoher Temperatur lösen sich die Nadeln auf und die Farbe ändert sich.|Nach dem Abkühlen ist der Stein lebhafter und reiner. Die Wirkung ist beständig.
traitement_huilage|Weiße, zur Oberfläche offene Risse stören den Blick.|Öl oder Harz dringt ein und macht sie fast unsichtbar.|Unter der Lupe ist die Füllung noch zu erahnen: fettiger Glanz und Bläschen.
traitement_irradiation|Dieser Topas kommt farblos aus der Erde.|Strahlung verändert seine Atome: Er wird braun.|Leichtes Erhitzen stabilisiert die Farbe: Er wird blau.
traitement_diffusion|Links Titan, rechts Beryllium: Färbende Elemente umgeben den Stein.|Bei sehr hoher Temperatur bleibt Titan an der Oberfläche, Beryllium dringt tief ein.|Nach dem Nachpolieren verliert der erste seine Farbe. Der zweite behält sie.
traitement_verre|Dieser Rubin ist von breiten Brüchen durchzogen.|Geschmolzenes Bleiglas füllt sie: Der Stein wirkt rein.|Blaue oder orange Blitze und Bläschen verraten es. Der Stein bleibt empfindlich.
traitement_teinture|Der Stein ist porös und von Rissen durchzogen.|Der Farbstoff dringt ein und sammelt sich in den Hohlräumen.|Ein Wattestäbchen mit Aceton kann sich verfärben: Der Test schadet dem Stein, überlassen Sie ihn Fachleuten.
traitement_blanchiment|Eine Jade zeigt braune Flecken.|Ein chemisches Bad entfernt sie, lässt das Material aber porös zurück.|Dann füllt ein Harz die Poren. Beide Behandlungen treten oft gemeinsam auf.
traitement_hpht|Ein brauner Diamant wird zwischen Ambosse gesetzt.|Extremer Druck und Hitze ordnen seine Atome neu.|Der Diamant kommt farblos heraus. Nur ein Labor kann es nachweisen.
traitement_enrobage|Metalldampf schlägt sich auf dem farblosen Stein nieder.|Diese hauchdünne Schicht erzeugt schillernde Farben.|Beim Tragen verkratzt sie und verschwindet zuerst an den Kanten.
traitement_stabilisation|Dieser Türkis ist porös und bröckelig.|Harz füllt die Poren: Der Stein wird fester, seine Farbe kräftiger.|Ein Wassertropfen perlt an der Oberfläche, statt einzuziehen.
traitement_laser|Im Diamanten ist ein schwarzer Einschluss zu sehen.|Ein Laser bohrt einen sehr feinen Kanal bis zu ihm.|Eine Säure bleicht ihn. Unter der Lupe bleibt der Tunnel sichtbar.
instrument_refractometre|Der Stein liegt mit der Tafel nach unten auf einem Tropfen Flüssigkeit.|Je nach Winkel tritt das Licht in den Stein ein oder wird ganz zurückgeworfen.|Die Grenze zwischen Hell und Dunkel wird auf der Skala abgelesen: der Brechungsindex.
instrument_balance|Der Stein wird zuerst an der Luft gewogen.|Im Wasser erfährt er Auftrieb und wirkt leichter.|Der Unterschied zwischen beiden Wägungen ergibt seine Dichte.
instrument_dichroscope|Das Licht durchquert den Stein und tritt in das Rohr ein.|Ein Calcitkristall teilt es in zwei Bilder.|Zwei verschiedene Farben: Der Stein ist pleochroitisch. Beim Drehen tauschen sie.
instrument_polariscope|Zwei gekreuzte Filter sperren das Licht.|Man legt einen Stein dazwischen und dreht ihn.|Links bleibt ein Granat dunkel. Rechts wird ein Saphir abwechselnd hell und dunkel.
instrument_spectroscope|Das Licht durchquert den Stein, dann ein Prisma.|Das Prisma fächert es zum Regenbogen auf. Einige Farben fehlen: Der Stein hat sie absorbiert.|Diese dunklen Bänder sind eine Signatur. Hier die des Chroms im Rubin.
instrument_loupe|Eingeschlossene Kristalle erzählen von der Entstehung des Steins.|Ein Schleier winziger Tröpfchen zeigt einen natürlich verheilten Bruch.|Bläschen in einem Riss verraten eine Füllung.
instrument_uv|Unter Langwelle glüht Rubin rot, manche Diamanten leuchten blau.|Im Dunkeln reagiert der Granat nicht.|Unter Kurzwelle ändert sich die Reaktion: Man vergleicht beide.
instrument_chelsea|Mit bloßem Auge ähneln sich diese drei grünen Steine.|Durch den Filter wirkt ein chromreicher Smaragd rot.|Die anderen bleiben grün. Das ist ein Hinweis, nie ein Beweis.
instrument_mohs|Eine weichere Spitze gleitet ab: Ihre Spur lässt sich wegwischen.|Eine härtere Spitze ritzt den Stein dauerhaft.|Von 1 bis 10 sind die Abstände nicht gleich: Der Diamant liegt weit vorn.
instrument_conductivite|Die Spitze der Sonde wird erhitzt.|Der Diamant leitet die Wärme sofort ab, die Imitation hält sie unter der Spitze.|Das Gerät zeigt es an. Auch Moissanit leitet Wärme: Ein zweiter, elektrischer Test ist nötig.
lapidaire_machine|Der auf den Dop geklebte Stein berührt die Scheibe im gewählten Winkel.|Man hebt ihn an, dreht den Index und schleift die nächste Facette.|Für einen anderen Winkel verschiebt man den Kopf am Mast.
lapidaire_disques|Grobschliff: Grobes Korn gibt die Form und hinterlässt tiefe Kratzer.|Formschliff: Ein feineres Korn setzt die Facetten.|Vorpolitur: Die Kratzer sind mit bloßem Auge nicht mehr zu sehen.|Politur: Die Fläche ist glatt, der Stein wirft endlich das Licht zurück.
lapidaire_index|Das Rad hat 96 Zähne. Acht Facetten: Halt alle 12 Zähne.|Bei jedem Halt eine Facette. Der Stein schließt sich gleichmäßig.|Dasselbe Rad ergibt 4, 6, 8 oder 3 Facetten: Man teilt einfach 96.
lapidaire_optique|Richtiger Winkel: Das Licht wird zweimal reflektiert und kehrt zum Auge zurück.|Unterteil zu flach: Das Licht geht hindurch, man sieht durch den Stein. Das ist das Fenster.|Unterteil zu tief: Das Licht entweicht seitlich, die Mitte wirkt schwarz.
lapidaire_conservation|Lauwarmes Wasser, milde Seife und eine weiche Bürste.|Ein harter Stein zerkratzt weichere: jedem sein eigenes Säckchen.|Ein plötzlicher Wechsel von heiß zu kalt kann einen Stein spalten.
diamant_couleur|Der Diamant liegt mit der Tafel nach unten auf weißem Grund.|Man legt Vergleichssteine dazu, von farblos bis gelb.|Man rückt ihn neben den Stein mit gleicher Tönung: Das ist sein Grad.
diamant_purete|Unter der 10×-Lupe ist nichts zu sehen: Der Stein ist sehr rein.|Winzige Punkte erscheinen, nur unter der Lupe.|Mit bloßem Auge sichtbare Einschlüsse: Der Stein wird als I eingestuft.
achat_examen|Die Farbe: weder zu blass noch zu dunkel.|Die Reinheit: Die Lupe wandert über den ganzen Stein.|Herkunft und Behandlungen: Sie stehen im Zertifikat.|Die Pflege: Die Widerstandskraft des Steins bestimmt seine Verwendung.
nuancier_couleur|Der Farbton: Rot, Grün, Blau … die Farbfamilie.|Die Sättigung: von gräulich bis intensiv.|Die Helligkeit: von fast schwarz bis hell.
litho_rechargement|Abspülen mit klarem Wasser, außer bei weichen oder porösen Steinen.|Eine Nacht unter dem Vollmond, sie gilt als sanfteste Methode.|Den Stein auf eine Quarzstufe legen.
litho_associations|Die Tradition geht von einer Absicht aus und wählt dann den Stein.|Man vereint zwei oder drei, statt vieler auf einmal.
meteorite_siderite|In einem noch geschmolzenen Asteroiden sinkt das schwere Metall zur Mitte.|Ein Zusammenstoß zerbricht den Asteroiden und legt seinen Kern frei.|Auf einer polierten Scheibe macht Säure ein Lamellenmuster sichtbar: die Widmanstätten-Figuren.
meteorite_siderolithe|Olivinkristalle schwimmen auf dem geschmolzenen Metall.|Sie vermischen sich damit, dann kühlt alles sehr langsam ab.|In dünner Scheibe scheint das Licht durch den Olivin wie durch ein Kirchenfenster.
meteorite_chondrite|In der Frühzeit des Sonnensystems schmilzt Staub zu Tröpfchen.|Sie kühlen ab und ballen sich zu einem Asteroiden.|Im Schnitt sind diese Kügelchen unversehrt: die Chondren.
meteorite_achondrite|Ein ausreichend großer Körper schmilzt: Metall sinkt, leichtes Gestein steigt.|Lava durchbricht die Oberfläche und bildet eine Kruste.|Ein Einschlag reißt ein Stück heraus, das manchmal auf der Erde landet.
fossile_ammonite|Der Ammonit schwimmt, stirbt und sinkt auf den Grund.|Schlamm bedeckt ihn. Minerale ersetzen oder füllen die Schale.|Im Schnitt erscheinen seine Kammern. Manche behalten ein schillerndes Perlmutt, den Ammolit.
fossile_trilobite|Der Trilobit kriecht über den Meeresgrund.|Ein Schlammstrom begräbt ihn und erhärtet zu Schiefer.|Man spaltet die Platte: auf einer Seite das Fossil, auf der anderen sein Abdruck.
fossile_vertebre|Ein Knochen wird begraben, bevor er zerfällt.|Wasser lagert farbige Kieselsäure in jeder seiner Zellen ab.|Zu Achat geworden, wird der Knochen wie ein Edelstein geschliffen und poliert.
fossile_vegetal|Ein Baum stürzt um und Asche bedeckt ihn.|Kieselsäure füllt das Holz, Zelle für Zelle.|Alles ist zu Stein geworden, doch die Jahresringe lassen sich noch zählen.
fossile_ambre|Harz läuft über die Rinde. Ein Insekt landet und bleibt kleben.|Es wird begraben und härtet über Millionen Jahre aus.|Poliert wird daraus Bernstein, samt Passagier.
fossile_corail|Eine Korallenkolonie baut ihr Kalkskelett.|Begraben wird sie durch Kieselsäure ersetzt, Polyp für Polyp.|Als Cabochon geschliffen zeigt sie ein Blütenmuster.
coquillage_gasteropode|Das Gehäuse windet sich, während das Tier wächst.|Innen stapelt sich Perlmutt in hauchdünnen Plättchen, die das Licht zerlegen.|Wird die Oberfläche abgeschliffen, erscheint das Perlmutt.
coquillage_bivalve|Ein Fremdkörper gerät in die Auster.|Zum Schutz umhüllt sie ihn mit Perlmutt, Schicht um Schicht.|Nach einigen Jahren ist es eine Perle.
coquillage_nautile|Der Nautilus lebt in der letzten Kammer seines Gehäuses.|Beim Wachsen verschließt er die alten Kammern. Ein Rohr, der Sipho, verbindet sie.|Mehr oder weniger Flüssigkeit in den Kammern: Er sinkt oder steigt.
"""
