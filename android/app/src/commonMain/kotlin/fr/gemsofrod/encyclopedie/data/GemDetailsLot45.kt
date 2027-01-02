package fr.gemsofrod.encyclopedie.data

/** Rubriques approfondies, lot 45 (nouvelles pierres v10.14) : magnesite, septaria, bronzite, nacre, colombianite. */
object GemDetailsLot45 {
    val data: Map<String, Map<String, GemDetails>> by lazy {
        mapOf(
            "magnesite" to magnesite(),
            "septaria" to septaria(),
            "bronzite" to bronzite(),
            "nacre" to nacre(),
            "colombianite" to colombianite()
        )
    }

    private fun magnesite() = mapOf(
        "fr" to GemDetails(
            "Elle se forme surtout quand des eaux chargées de gaz carbonique traversent des roches riches en magnésium, comme les serpentinites. Le magnésium se combine au carbonate et se dépose en veines et en nodules blancs. Les beaux cristaux transparents poussent, eux, dans des cavités de marbres magnésiens.",
            "Système trigonal, même famille que la calcite. Clivage parfait dans trois directions, dureté 3,5 à 4,5, densité 2,92 à 3,12. Biréfringence très forte, proche de 0,19. Elle est tendre et sensible aux acides : on la réserve aux perles, sculptures et pendentifs.",
            "Brésil : Brumado, dans l'État de Bahia, pour les cristaux transparents. Grèce : île d'Eubée, magnésite blanche très pure. Autriche : Styrie. Chine : Liaoning, premier producteur industriel. Le nom évoque la Magnésie, région de Grèce.",
            "Liée aux chakras de la couronne et du cœur, et au signe de la Balance. On la tient en main pour ralentir et respirer, ou on la place près du lit. Passage bref sous l'eau puis séchage, jamais de sel ni de vinaigre. Rechargement à la lumière de la lune ou au soleil doux."
        ),
        "en" to GemDetails(
            "It forms mainly when waters charged with carbon dioxide pass through magnesium-rich rocks such as serpentinites. The magnesium combines with carbonate and settles as white veins and nodules. Fine transparent crystals grow instead in cavities of magnesian marbles.",
            "Trigonal system, same family as calcite. Perfect cleavage in three directions, hardness 3.5 to 4.5, density 2.92 to 3.12. Very strong birefringence, close to 0.19. Soft and sensitive to acids, it is kept for beads, carvings and pendants.",
            "Brazil: Brumado in the state of Bahia, for transparent crystals. Greece: island of Euboea, very pure white magnesite. Austria: Styria. China: Liaoning, the leading industrial producer. The name recalls Magnesia, a region of Greece.",
            "Linked to the crown and heart chakras and to Libra. Held in the hand to slow down and breathe, or placed near the bed. Rinse briefly and dry, never salt or vinegar. Recharge in moonlight or gentle sunlight."
        ),
        "es" to GemDetails(
            "Se forma sobre todo cuando aguas cargadas de dióxido de carbono atraviesan rocas ricas en magnesio, como las serpentinitas. El magnesio se combina con el carbonato y se deposita en vetas y nódulos blancos. Los bellos cristales transparentes crecen en cavidades de mármoles magnésicos.",
            "Sistema trigonal, misma familia que la calcita. Exfoliación perfecta en tres direcciones, dureza de 3,5 a 4,5, densidad de 2,92 a 3,12. Birrefringencia muy fuerte, cercana a 0,19. Blanda y sensible a los ácidos, se reserva para cuentas, esculturas y colgantes.",
            "Brasil: Brumado, en el estado de Bahía, para los cristales transparentes. Grecia: isla de Eubea, magnesita blanca muy pura. Austria: Estiria. China: Liaoning, primer productor industrial. El nombre evoca Magnesia, región de Grecia.",
            "Vinculada a los chakras de la corona y del corazón y al signo de Libra. Se sostiene en la mano para ir más despacio y respirar, o se coloca junto a la cama. Breve paso por agua y secado, nunca sal ni vinagre. Recarga a la luz de la luna o con sol suave."
        ),
        "it" to GemDetails(
            "Si forma soprattutto quando acque cariche di anidride carbonica attraversano rocce ricche di magnesio, come le serpentiniti. Il magnesio si combina con il carbonato e si deposita in vene e noduli bianchi. I bei cristalli trasparenti crescono invece in cavità di marmi magnesiaci.",
            "Sistema trigonale, stessa famiglia della calcite. Sfaldatura perfetta in tre direzioni, durezza da 3,5 a 4,5, densità da 2,92 a 3,12. Birifrangenza fortissima, vicina a 0,19. Tenera e sensibile agli acidi, si riserva a perle, sculture e pendenti.",
            "Brasile: Brumado, nello stato di Bahia, per i cristalli trasparenti. Grecia: isola di Eubea, magnesite bianca molto pura. Austria: Stiria. Cina: Liaoning, primo produttore industriale. Il nome evoca la Magnesia, regione della Grecia.",
            "Legata ai chakra della corona e del cuore e al segno della Bilancia. Si tiene in mano per rallentare e respirare, o si mette vicino al letto. Breve passaggio in acqua e asciugatura, mai sale né aceto. Ricarica alla luce della luna o al sole dolce."
        ),
        "de" to GemDetails(
            "Er entsteht vor allem, wenn kohlensäurehaltiges Wasser durch magnesiumreiche Gesteine wie Serpentinite fließt. Das Magnesium verbindet sich mit Karbonat und setzt sich in weißen Adern und Knollen ab. Schöne durchsichtige Kristalle wachsen dagegen in Hohlräumen magnesiumreicher Marmore.",
            "Trigonales System, dieselbe Familie wie Calcit. Vollkommene Spaltbarkeit in drei Richtungen, Härte 3,5 bis 4,5, Dichte 2,92 bis 3,12. Sehr starke Doppelbrechung, nahe 0,19. Weich und säureempfindlich, bleibt er Perlen, Schnitzereien und Anhängern vorbehalten.",
            "Brasilien: Brumado im Bundesstaat Bahia, für durchsichtige Kristalle. Griechenland: Insel Euböa, sehr reiner weißer Magnesit. Österreich: Steiermark. China: Liaoning, größter industrieller Produzent. Der Name erinnert an Magnesia, eine Region Griechenlands.",
            "Dem Kronen- und dem Herzchakra sowie der Waage zugeordnet. Man hält ihn in der Hand, um langsamer zu werden und zu atmen, oder legt ihn ans Bett. Kurz abspülen und trocknen, nie Salz oder Essig. Aufladen im Mondlicht oder in milder Sonne."
        ),
        "pt" to GemDetails(
            "Forma-se sobretudo quando águas carregadas de dióxido de carbono atravessam rochas ricas em magnésio, como os serpentinitos. O magnésio combina-se com o carbonato e deposita-se em veios e nódulos brancos. Os belos cristais transparentes crescem em cavidades de mármores magnesianos.",
            "Sistema trigonal, mesma família da calcite. Clivagem perfeita em três direções, dureza de 3,5 a 4,5, densidade de 2,92 a 3,12. Birrefringência muito forte, próxima de 0,19. Macia e sensível aos ácidos, reserva-se para contas, esculturas e pendentes.",
            "Brasil: Brumado, no estado da Bahia, para os cristais transparentes. Grécia: ilha de Eubeia, magnesite branca muito pura. Áustria: Estíria. China: Liaoning, primeiro produtor industrial. O nome evoca a Magnésia, região da Grécia.",
            "Ligada aos chakras da coroa e do coração e ao signo de Balança. Segura-se na mão para abrandar e respirar, ou coloca-se junto à cama. Passagem breve por água e secagem, nunca sal nem vinagre. Recarga à luz da lua ou ao sol suave."
        ),
        "ru" to GemDetails(
            "Он образуется главным образом там, где насыщенные углекислотой воды проходят через богатые магнием породы, например серпентиниты. Магний соединяется с карбонатом и оседает белыми жилами и желваками. Красивые прозрачные кристаллы растут в пустотах магнезиальных мраморов.",
            "Тригональная сингония, то же семейство, что и кальцит. Совершенная спайность в трёх направлениях, твёрдость 3,5–4,5, плотность 2,92–3,12. Очень сильное двупреломление, около 0,19. Мягкий и чувствительный к кислотам, он идёт на бусины, резьбу и кулоны.",
            "Бразилия: Брумаду в штате Баия, прозрачные кристаллы. Греция: остров Эвбея, очень чистый белый магнезит. Австрия: Штирия. Китай: Ляонин, крупнейший промышленный производитель. Название напоминает о Магнезии, области Греции.",
            "Связан с коронной и сердечной чакрами и знаком Весов. Его держат в руке, чтобы замедлиться и подышать, или кладут у кровати. Недолго сполоснуть и высушить, никакой соли и уксуса. Подзарядка при луне или на мягком солнце."
        ),
        "nl" to GemDetails(
            "Het ontstaat vooral wanneer koolzuurhoudend water door magnesiumrijke gesteenten zoals serpentiniet stroomt. Het magnesium verbindt zich met carbonaat en zet zich af in witte aders en knollen. Mooie doorzichtige kristallen groeien juist in holtes van magnesiumrijk marmer.",
            "Trigonaal stelsel, dezelfde familie als calciet. Volmaakte splijting in drie richtingen, hardheid 3,5 tot 4,5, dichtheid 2,92 tot 3,12. Zeer sterke dubbelbreking, bijna 0,19. Zacht en gevoelig voor zuren, dus voorbehouden aan kralen, snijwerk en hangers.",
            "Brazilië: Brumado in de staat Bahia, voor doorzichtige kristallen. Griekenland: het eiland Euboea, zeer zuiver wit magnesiet. Oostenrijk: Stiermarken. China: Liaoning, de grootste industriële producent. De naam verwijst naar Magnesia, een streek in Griekenland.",
            "Verbonden met het kruin- en het hartchakra en met Weegschaal. Men houdt het in de hand om te vertragen en te ademen, of legt het bij het bed. Kort afspoelen en drogen, nooit zout of azijn. Opladen in maanlicht of zachte zon."
        ),
        "zh" to GemDetails(
            "它主要形成于含二氧化碳的水流经蛇纹岩等富镁岩石时。镁与碳酸根结合，沉淀为白色脉体和结核。而美丽的透明晶体则生长在镁质大理岩的空洞中。",
            "三方晶系，与方解石同族。三个方向完全解理，硬度3.5至4.5，密度2.92至3.12。双折射极强，接近0.19。质软且怕酸，宜用于珠子、雕刻和吊坠。",
            "巴西：巴伊亚州布鲁马杜，出产透明晶体。希腊：埃维亚岛，白色高纯度菱镁矿。奥地利：施蒂利亚州。中国：辽宁，最大的工业产地。其名源自希腊的马格尼西亚地区。",
            "与顶轮、心轮及天秤座相关。可握在手中放慢节奏、调整呼吸，或放在床边。用水短暂冲洗后擦干，切勿使用盐或醋。在月光或柔和阳光下充能。"
        )
    )

    private fun septaria() = mapOf(
        "fr" to GemDetails(
            "Au fond d'une mer, il y a plusieurs dizaines de millions d'années, des boues calcaires ont durci autour d'un débris, coquille ou reste végétal. En se contractant, le nodule s'est fendu de l'intérieur ; l'origine exacte de ces fentes est encore discutée. Des eaux y ont ensuite déposé l'aragonite et la calcite.",
            "Ce n'est pas un minéral mais une roche composée : calcaire argileux gris, aragonite brune sur le bord des fentes, calcite jaune au centre. Dureté 3 à 4, densité 2,60 à 2,80. Quelques fentes restent creuses et tapissées de petits cristaux.",
            "Madagascar : région de Mahajanga, principale source des sphères et œufs polis. États-Unis : sud de l'Utah. Royaume-Uni : falaises du Dorset. Maroc : nodules proches, souvent vendus avec des fossiles.",
            "Associée aux chakras racine et du plexus solaire, et au signe du Taureau. On la garde sur un bureau ou en main comme pierre de patience. Dépoussiérage au chiffon doux, passage bref à l'eau, jamais de sel ni de vinaigre. Rechargement au soleil ou sur la terre."
        ),
        "en" to GemDetails(
            "On a sea floor tens of millions of years ago, limy mud hardened around a fragment of shell or plant. As it shrank, the nodule split from the inside; the exact origin of these cracks is still debated. Waters then deposited aragonite and calcite in them.",
            "It is not a mineral but a composite rock: grey clayey limestone, brown aragonite along the cracks, yellow calcite in the centre. Hardness 3 to 4, density 2.60 to 2.80. Some cracks stay hollow and lined with small crystals.",
            "Madagascar: the Mahajanga region, main source of polished spheres and eggs. United States: southern Utah. United Kingdom: the Dorset cliffs. Morocco: similar nodules, often sold alongside fossils.",
            "Associated with the root and solar plexus chakras and with Taurus. Kept on a desk or in the hand as a stone of patience. Dust with a soft cloth, rinse briefly, never salt or vinegar. Recharge in sunlight or on the earth."
        ),
        "es" to GemDetails(
            "En el fondo de un mar, hace decenas de millones de años, lodos calizos se endurecieron en torno a un resto de concha o planta. Al contraerse, el nódulo se agrietó desde dentro; el origen exacto de esas grietas aún se discute. Después, las aguas depositaron en ellas aragonito y calcita.",
            "No es un mineral sino una roca compuesta: caliza arcillosa gris, aragonito pardo en el borde de las grietas, calcita amarilla en el centro. Dureza de 3 a 4, densidad de 2,60 a 2,80. Algunas grietas quedan huecas y tapizadas de pequeños cristales.",
            "Madagascar: región de Mahajanga, principal fuente de esferas y huevos pulidos. Estados Unidos: sur de Utah. Reino Unido: acantilados de Dorset. Marruecos: nódulos similares, a menudo vendidos junto a fósiles.",
            "Asociada a los chakras raíz y plexo solar y al signo de Tauro. Se guarda en el escritorio o en la mano como piedra de paciencia. Limpieza con paño suave, breve paso por agua, nunca sal ni vinagre. Recarga al sol o sobre la tierra."
        ),
        "it" to GemDetails(
            "Sul fondo di un mare, decine di milioni di anni fa, fanghi calcarei si sono induriti attorno a un resto di conchiglia o di pianta. Contraendosi, il nodulo si è spaccato dall'interno; l'origine esatta di queste fessure è ancora discussa. Le acque vi hanno poi depositato aragonite e calcite.",
            "Non è un minerale ma una roccia composta: calcare argilloso grigio, aragonite bruna sul bordo delle fessure, calcite gialla al centro. Durezza da 3 a 4, densità da 2,60 a 2,80. Alcune fessure restano vuote e tappezzate di piccoli cristalli.",
            "Madagascar: regione di Mahajanga, fonte principale di sfere e uova lucidate. Stati Uniti: Utah meridionale. Regno Unito: scogliere del Dorset. Marocco: noduli simili, spesso venduti insieme ai fossili.",
            "Associata ai chakra della radice e del plesso solare e al segno del Toro. Si tiene sulla scrivania o in mano come pietra della pazienza. Spolverare con un panno morbido, breve passaggio in acqua, mai sale né aceto. Ricarica al sole o sulla terra."
        ),
        "de" to GemDetails(
            "Auf einem Meeresboden erhärteten vor mehreren zehn Millionen Jahren Kalkschlämme um einen Schalen- oder Pflanzenrest. Beim Schrumpfen riss die Knolle von innen; der genaue Ursprung dieser Risse ist noch umstritten. Danach setzte Wasser darin Aragonit und Calcit ab.",
            "Kein Mineral, sondern ein zusammengesetztes Gestein: grauer toniger Kalk, brauner Aragonit am Rand der Risse, gelber Calcit in der Mitte. Härte 3 bis 4, Dichte 2,60 bis 2,80. Einige Risse bleiben hohl und sind mit kleinen Kristallen ausgekleidet.",
            "Madagaskar: Region Mahajanga, Hauptquelle polierter Kugeln und Eier. USA: Süd-Utah. Vereinigtes Königreich: Klippen von Dorset. Marokko: ähnliche Knollen, oft neben Fossilien verkauft.",
            "Dem Wurzel- und dem Solarplexuschakra sowie dem Stier zugeordnet. Man bewahrt sie als Stein der Geduld auf dem Schreibtisch oder in der Hand. Mit weichem Tuch abstauben, kurz abspülen, nie Salz oder Essig. Aufladen in der Sonne oder auf der Erde."
        ),
        "pt" to GemDetails(
            "No fundo de um mar, há dezenas de milhões de anos, lamas calcárias endureceram à volta de um resto de concha ou de planta. Ao contrair-se, o nódulo fendeu-se por dentro; a origem exata dessas fendas ainda é discutida. Depois, as águas depositaram nelas aragonite e calcite.",
            "Não é um mineral mas uma rocha composta: calcário argiloso cinzento, aragonite castanha na borda das fendas, calcite amarela ao centro. Dureza de 3 a 4, densidade de 2,60 a 2,80. Algumas fendas ficam ocas e forradas de pequenos cristais.",
            "Madagáscar: região de Mahajanga, principal fonte de esferas e ovos polidos. Estados Unidos: sul do Utah. Reino Unido: falésias de Dorset. Marrocos: nódulos semelhantes, muitas vezes vendidos com fósseis.",
            "Associada aos chakras raiz e plexo solar e ao signo de Touro. Guarda-se na secretária ou na mão como pedra de paciência. Limpar com pano macio, passagem breve por água, nunca sal nem vinagre. Recarga ao sol ou sobre a terra."
        ),
        "ru" to GemDetails(
            "На дне моря десятки миллионов лет назад известковый ил затвердел вокруг обломка раковины или растения. Сжимаясь, желвак треснул изнутри; точная причина трещин ещё обсуждается. Затем воды отложили в них арагонит и кальцит.",
            "Это не минерал, а составная порода: серый глинистый известняк, бурый арагонит по краям трещин, жёлтый кальцит в середине. Твёрдость 3–4, плотность 2,60–2,80. Некоторые трещины остаются полыми и выстланы мелкими кристаллами.",
            "Мадагаскар: район Махадзанги, главный источник полированных шаров и яиц. США: юг Юты. Великобритания: утёсы Дорсета. Марокко: похожие желваки, которые часто продают вместе с окаменелостями.",
            "Связана с корневой чакрой и солнечным сплетением, со знаком Тельца. Её держат на столе или в руке как камень терпения. Протирать мягкой тканью, недолго ополаскивать, никакой соли и уксуса. Подзарядка на солнце или на земле."
        ),
        "nl" to GemDetails(
            "Op een zeebodem verhardde tientallen miljoenen jaren geleden kalkslib rond een schelp- of plantenrest. Bij het krimpen scheurde de knol van binnenuit; de precieze oorsprong van die scheuren staat nog ter discussie. Water zette er daarna aragoniet en calciet in af.",
            "Het is geen mineraal maar een samengesteld gesteente: grijze kleiige kalk, bruine aragoniet langs de scheuren, gele calciet in het midden. Hardheid 3 tot 4, dichtheid 2,60 tot 2,80. Sommige scheuren blijven hol en zijn bekleed met kleine kristallen.",
            "Madagaskar: de streek van Mahajanga, de belangrijkste bron van gepolijste bollen en eieren. Verenigde Staten: zuidelijk Utah. Verenigd Koninkrijk: de kliffen van Dorset. Marokko: vergelijkbare knollen, vaak naast fossielen verkocht.",
            "Verbonden met het wortel- en het zonnevlechtchakra en met Stier. Men bewaart hem op het bureau of in de hand als steen van geduld. Afstoffen met een zachte doek, kort afspoelen, nooit zout of azijn. Opladen in de zon of op de aarde."
        ),
        "zh" to GemDetails(
            "数千万年前，海底的石灰质淤泥围绕贝壳或植物残片硬化。结核收缩时从内部开裂；裂隙的确切成因至今仍有争议。随后水在其中沉淀出文石和方解石。",
            "它不是矿物，而是复合岩石：灰色黏土质石灰岩，裂隙边缘为褐色文石，中央为黄色方解石。硬度3至4，密度2.60至2.80。有些裂隙仍是空的，内壁布满小晶体。",
            "马达加斯加：马哈赞加地区，抛光圆球和蛋形制品的主要来源。美国：犹他州南部。英国：多塞特海崖。摩洛哥：类似结核，常与化石一同出售。",
            "与海底轮、太阳神经丛及金牛座相关。可放在书桌上或握在手中，作为耐心之石。用软布除尘，短暂过水，切勿使用盐或醋。在阳光下或土地上充能。"
        )
    )

    private fun bronzite() = mapOf(
        "fr" to GemDetails(
            "La bronzite cristallise à haute température dans des roches sombres venues des profondeurs, comme les péridotites et les norites. En refroidissant, le cristal expulse une partie de ses éléments, qui forment des lamelles très fines toutes alignées. Ce sont elles qui donnent le reflet bronze.",
            "Pyroxène orthorhombique à deux clivages presque perpendiculaires. Dureté 5,5 à 6, densité 3,30 à 3,43, indices 1,665 à 1,680. Le lapidaire pose la base du cabochon parallèle aux lamelles pour que le reflet couvre toute la pierre.",
            "Autriche : Kraubath, en Styrie, localité classique. Brésil : Minas Gerais, et Inde : Karnataka, pour les perles et galets du commerce. Afrique du Sud : complexe du Bushveld, où elle forme des couches entières de roche.",
            "Liée aux chakras racine et du plexus solaire, et au signe du Lion. On la choisit pour garder son calme dans une discussion difficile. Elle se porte en bracelet ou en pendentif. Passage à l'eau puis séchage, sans sel ; rechargement au soleil."
        ),
        "en" to GemDetails(
            "Bronzite crystallises at high temperature in dark rocks from the depths, such as peridotites and norites. As it cools the crystal expels some of its elements, which form very fine aligned lamellae. These give the bronze sheen.",
            "Orthorhombic pyroxene with two nearly perpendicular cleavages. Hardness 5.5 to 6, density 3.30 to 3.43, indices 1.665 to 1.680. The cutter sets the base of the cabochon parallel to the lamellae so that the sheen covers the whole stone.",
            "Austria: Kraubath in Styria, a classic locality. Brazil: Minas Gerais, and India: Karnataka, for commercial beads and pebbles. South Africa: the Bushveld Complex, where it forms entire layers of rock.",
            "Linked to the root and solar plexus chakras and to Leo. Chosen to stay calm in a difficult discussion. Worn as a bracelet or pendant. Rinse and dry, without salt; recharge in sunlight."
        ),
        "es" to GemDetails(
            "La broncita cristaliza a alta temperatura en rocas oscuras venidas de las profundidades, como peridotitas y noritas. Al enfriarse, el cristal expulsa parte de sus elementos, que forman láminas muy finas y alineadas. Son ellas las que dan el reflejo bronce.",
            "Piroxeno ortorrómbico con dos exfoliaciones casi perpendiculares. Dureza de 5,5 a 6, densidad de 3,30 a 3,43, índices de 1,665 a 1,680. El lapidario coloca la base del cabujón paralela a las láminas para que el reflejo cubra toda la piedra.",
            "Austria: Kraubath, en Estiria, localidad clásica. Brasil: Minas Gerais, e India: Karnataka, para las cuentas y cantos del comercio. Sudáfrica: complejo de Bushveld, donde forma capas enteras de roca.",
            "Vinculada a los chakras raíz y plexo solar y al signo de Leo. Se elige para conservar la calma en una conversación difícil. Se lleva en pulsera o colgante. Paso por agua y secado, sin sal; recarga al sol."
        ),
        "it" to GemDetails(
            "La bronzite cristallizza ad alta temperatura in rocce scure venute dal profondo, come peridotiti e noriti. Raffreddandosi, il cristallo espelle parte dei suoi elementi, che formano lamelle finissime e allineate. Sono queste a dare il riflesso bronzeo.",
            "Pirosseno ortorombico con due sfaldature quasi perpendicolari. Durezza da 5,5 a 6, densità da 3,30 a 3,43, indici da 1,665 a 1,680. Il lapidario pone la base del cabochon parallela alle lamelle perché il riflesso copra tutta la pietra.",
            "Austria: Kraubath, in Stiria, località classica. Brasile: Minas Gerais, e India: Karnataka, per perle e ciottoli del commercio. Sudafrica: complesso del Bushveld, dove forma interi strati di roccia.",
            "Legata ai chakra della radice e del plesso solare e al segno del Leone. La si sceglie per restare calmi in una discussione difficile. Si porta a bracciale o pendente. Passaggio in acqua e asciugatura, senza sale; ricarica al sole."
        ),
        "de" to GemDetails(
            "Bronzit kristallisiert bei hoher Temperatur in dunklen Gesteinen aus der Tiefe wie Peridotiten und Noriten. Beim Abkühlen scheidet der Kristall einen Teil seiner Elemente aus, die sehr feine, parallel ausgerichtete Lamellen bilden. Sie erzeugen den Bronzeschimmer.",
            "Orthorhombischer Pyroxen mit zwei fast rechtwinkligen Spaltrichtungen. Härte 5,5 bis 6, Dichte 3,30 bis 3,43, Brechungsindizes 1,665 bis 1,680. Der Schleifer legt die Basis des Cabochons parallel zu den Lamellen, damit der Schimmer den ganzen Stein bedeckt.",
            "Österreich: Kraubath in der Steiermark, ein klassischer Fundort. Brasilien: Minas Gerais, und Indien: Karnataka, für Perlen und Trommelsteine des Handels. Südafrika: Bushveld-Komplex, wo er ganze Gesteinsschichten bildet.",
            "Dem Wurzel- und dem Solarplexuschakra sowie dem Löwen zugeordnet. Man wählt ihn, um in einem schwierigen Gespräch ruhig zu bleiben. Als Armband oder Anhänger getragen. Abspülen und trocknen, ohne Salz; Aufladen in der Sonne."
        ),
        "pt" to GemDetails(
            "A bronzite cristaliza a alta temperatura em rochas escuras vindas das profundezas, como peridotitos e noritos. Ao arrefecer, o cristal expulsa parte dos seus elementos, que formam lamelas muito finas e alinhadas. São elas que dão o reflexo de bronze.",
            "Piroxena ortorrômbica com duas clivagens quase perpendiculares. Dureza de 5,5 a 6, densidade de 3,30 a 3,43, índices de 1,665 a 1,680. O lapidário coloca a base do cabochão paralela às lamelas para que o reflexo cubra toda a pedra.",
            "Áustria: Kraubath, na Estíria, localidade clássica. Brasil: Minas Gerais, e Índia: Karnataka, para as contas e seixos do comércio. África do Sul: complexo de Bushveld, onde forma camadas inteiras de rocha.",
            "Ligada aos chakras raiz e plexo solar e ao signo de Leão. Escolhe-se para manter a calma numa conversa difícil. Usa-se em pulseira ou pendente. Passagem por água e secagem, sem sal; recarga ao sol."
        ),
        "ru" to GemDetails(
            "Бронзит кристаллизуется при высокой температуре в тёмных глубинных породах — перидотитах и норитах. Остывая, кристалл вытесняет часть элементов, и они образуют тончайшие параллельные пластинки. Они и дают бронзовый отблеск.",
            "Ромбический пироксен с двумя почти перпендикулярными направлениями спайности. Твёрдость 5,5–6, плотность 3,30–3,43, показатели 1,665–1,680. Мастер располагает основание кабошона параллельно пластинкам, чтобы отблеск покрывал весь камень.",
            "Австрия: Краубат в Штирии, классическое место. Бразилия: Минас-Жерайс, и Индия: Карнатака, бусины и галька для торговли. ЮАР: Бушвельдский комплекс, где он слагает целые слои породы.",
            "Связан с корневой чакрой и солнечным сплетением, со знаком Льва. Его выбирают, чтобы сохранять спокойствие в трудном разговоре. Носят в браслете или кулоне. Ополоснуть и высушить, без соли; подзарядка на солнце."
        ),
        "nl" to GemDetails(
            "Bronziet kristalliseert bij hoge temperatuur in donkere gesteenten uit de diepte, zoals peridotiet en noriet. Bij het afkoelen stoot het kristal een deel van zijn elementen uit, die zeer fijne, evenwijdige lamellen vormen. Zij geven de bronsglans.",
            "Orthorombische pyroxeen met twee bijna loodrechte splijtingen. Hardheid 5,5 tot 6, dichtheid 3,30 tot 3,43, indices 1,665 tot 1,680. De slijper legt de basis van de cabochon evenwijdig aan de lamellen, zodat de glans de hele steen bedekt.",
            "Oostenrijk: Kraubath in Stiermarken, een klassieke vindplaats. Brazilië: Minas Gerais, en India: Karnataka, voor kralen en trommelstenen in de handel. Zuid-Afrika: het Bushveldcomplex, waar hij hele gesteentelagen vormt.",
            "Verbonden met het wortel- en het zonnevlechtchakra en met Leeuw. Men kiest hem om kalm te blijven in een moeilijk gesprek. Gedragen als armband of hanger. Afspoelen en drogen, zonder zout; opladen in de zon."
        ),
        "zh" to GemDetails(
            "古铜辉石在高温下结晶于来自深部的深色岩石中，如橄榄岩和苏长岩。冷却时晶体析出部分元素，形成极细且平行排列的薄片，正是它们产生了青铜光泽。",
            "斜方晶系辉石，两组解理近于垂直。硬度5.5至6，密度3.30至3.43，折射率1.665至1.680。切割师使弧面底部与薄片平行，让光泽覆盖整颗宝石。",
            "奥地利：施蒂利亚州克劳巴特，经典产地。巴西米纳斯吉拉斯州和印度卡纳塔克邦供应市场上的珠子和滚石。南非：布什维尔德杂岩体，在那里形成整层岩石。",
            "与海底轮、太阳神经丛及狮子座相关。人们选择它以便在艰难的谈话中保持冷静。可作手链或吊坠。过水后擦干，不用盐；在阳光下充能。"
        )
    )

    private fun nacre() = mapOf(
        "fr" to GemDetails(
            "Le mollusque fabrique la nacre à température ambiante. Il dépose des plaquettes d'aragonite de quelques millièmes de millimètre, séparées par un film de protéine, la conchyoline. Couche après couche, il construit un mur de briques souple et très résistant, qui protège son corps et répare sa coquille.",
            "Aragonite orthorhombique à plus de 90 %, liée par la conchyoline. Plaquettes de 10 à 20 micromètres de large sur un demi-micromètre d'épaisseur. Dureté 2,5 à 4,5, densité 2,65 à 2,87. Elle résiste bien aux chocs pour une matière aussi tendre, mais craint les acides et la sécheresse.",
            "Australie : Broome, grandes huîtres à lèvres argentées ou dorées. Polynésie française : archipel des Tuamotu, nacre sombre de l'huître à lèvres noires. Nouvelle-Zélande : paua. Indonésie et Philippines fournissent aussi l'artisanat.",
            "Associée aux chakras de la couronne et du cœur, et au signe du Cancer. Liée à la mer, elle est offerte depuis longtemps comme signe de protection de la maison. Essuyez-la avec un chiffon humide, sans sel ni produit. Rechargement à la lune, loin de la chaleur."
        ),
        "en" to GemDetails(
            "The mollusc makes nacre at ordinary temperature. It lays down aragonite tablets a few thousandths of a millimetre across, separated by a film of protein, conchiolin. Layer after layer it builds a supple, very strong brick wall that protects its body and repairs its shell.",
            "More than 90% orthorhombic aragonite, bound by conchiolin. Tablets 10 to 20 micrometres wide and half a micrometre thick. Hardness 2.5 to 4.5, density 2.65 to 2.87. It resists knocks well for so soft a material but fears acids and dryness.",
            "Australia: Broome, large silver- or gold-lipped oysters. French Polynesia: the Tuamotu archipelago, dark nacre from the black-lipped oyster. New Zealand: paua. Indonesia and the Philippines also supply craft workers.",
            "Associated with the crown and heart chakras and with Cancer. Linked to the sea, it has long been given as a sign of protection for the home. Wipe with a damp cloth, without salt or cleaning products. Recharge in moonlight, away from heat."
        ),
        "es" to GemDetails(
            "El molusco fabrica el nácar a temperatura ambiente. Deposita plaquetas de aragonito de unas milésimas de milímetro, separadas por una película de proteína, la conquiolina. Capa tras capa construye un muro de ladrillos flexible y muy resistente que protege su cuerpo y repara la concha.",
            "Más del 90 % de aragonito ortorrómbico, unido por conquiolina. Plaquetas de 10 a 20 micrómetros de ancho y medio micrómetro de grosor. Dureza de 2,5 a 4,5, densidad de 2,65 a 2,87. Resiste bien los golpes para ser tan blando, pero teme los ácidos y la sequedad.",
            "Australia: Broome, grandes ostras de labios plateados o dorados. Polinesia Francesa: archipiélago de Tuamotu, nácar oscuro de la ostra de labios negros. Nueva Zelanda: paua. Indonesia y Filipinas también abastecen la artesanía.",
            "Asociado a los chakras de la corona y del corazón y al signo de Cáncer. Ligado al mar, se regala desde hace mucho como signo de protección del hogar. Límpielo con un paño húmedo, sin sal ni productos. Recarga a la luna, lejos del calor."
        ),
        "it" to GemDetails(
            "Il mollusco fabbrica la madreperla a temperatura ambiente. Deposita placchette di aragonite di pochi millesimi di millimetro, separate da un film di proteina, la conchiolina. Strato dopo strato costruisce un muro di mattoni flessibile e resistentissimo, che protegge il corpo e ripara la conchiglia.",
            "Aragonite ortorombica per oltre il 90%, legata dalla conchiolina. Placchette larghe da 10 a 20 micrometri e spesse mezzo micrometro. Durezza da 2,5 a 4,5, densità da 2,65 a 2,87. Resiste bene agli urti per una materia così tenera, ma teme gli acidi e la secchezza.",
            "Australia: Broome, grandi ostriche dalle labbra argentate o dorate. Polinesia Francese: arcipelago delle Tuamotu, madreperla scura dell'ostrica dalle labbra nere. Nuova Zelanda: paua. Anche Indonesia e Filippine riforniscono l'artigianato.",
            "Associata ai chakra della corona e del cuore e al segno del Cancro. Legata al mare, si regala da tempo come segno di protezione della casa. Pulitela con un panno umido, senza sale né prodotti. Ricarica alla luna, lontano dal calore."
        ),
        "de" to GemDetails(
            "Das Weichtier erzeugt Perlmutt bei gewöhnlicher Temperatur. Es lagert wenige Tausendstel Millimeter große Aragonitplättchen ab, getrennt durch einen Eiweißfilm, das Conchiolin. Schicht um Schicht entsteht eine elastische, sehr feste Ziegelmauer, die den Körper schützt und die Schale ausbessert.",
            "Über 90 % orthorhombischer Aragonit, durch Conchiolin verbunden. Plättchen von 10 bis 20 Mikrometern Breite und einem halben Mikrometer Dicke. Härte 2,5 bis 4,5, Dichte 2,65 bis 2,87. Für ein so weiches Material recht stoßfest, aber empfindlich gegen Säuren und Trockenheit.",
            "Australien: Broome, große silber- oder goldlippige Austern. Französisch-Polynesien: Tuamotu-Archipel, dunkles Perlmutt der schwarzlippigen Auster. Neuseeland: Paua. Auch Indonesien und die Philippinen beliefern das Handwerk.",
            "Dem Kronen- und dem Herzchakra sowie dem Krebs zugeordnet. Mit dem Meer verbunden, wird es seit Langem als Zeichen des Schutzes für das Heim verschenkt. Mit feuchtem Tuch abwischen, ohne Salz oder Mittel. Im Mondlicht aufladen, fern von Hitze."
        ),
        "pt" to GemDetails(
            "O molusco fabrica o nácar à temperatura ambiente. Deposita plaquetas de aragonite de alguns milésimos de milímetro, separadas por um filme de proteína, a conquiolina. Camada após camada constrói um muro de tijolos flexível e muito resistente, que protege o corpo e repara a concha.",
            "Mais de 90 % de aragonite ortorrômbica, ligada por conquiolina. Plaquetas de 10 a 20 micrómetros de largura e meio micrómetro de espessura. Dureza de 2,5 a 4,5, densidade de 2,65 a 2,87. Resiste bem aos choques para matéria tão macia, mas teme os ácidos e a secura.",
            "Austrália: Broome, grandes ostras de lábios prateados ou dourados. Polinésia Francesa: arquipélago de Tuamotu, nácar escuro da ostra de lábios negros. Nova Zelândia: paua. A Indonésia e as Filipinas também abastecem o artesanato.",
            "Associado aos chakras da coroa e do coração e ao signo de Caranguejo. Ligado ao mar, oferece-se há muito como sinal de proteção da casa. Limpe com um pano húmido, sem sal nem produtos. Recarga à lua, longe do calor."
        ),
        "ru" to GemDetails(
            "Моллюск создаёт перламутр при обычной температуре. Он откладывает пластинки арагонита размером в тысячные доли миллиметра, разделённые плёнкой белка — конхиолина. Слой за слоем растёт упругая и очень прочная кирпичная стена, защищающая тело и чинящая раковину.",
            "Более 90 % ромбического арагонита, скреплённого конхиолином. Пластинки шириной 10–20 микрометров и толщиной полмикрометра. Твёрдость 2,5–4,5, плотность 2,65–2,87. Для столь мягкого материала хорошо держит удар, но боится кислот и сухости.",
            "Австралия: Брум, крупные серебряно- и золотогубые устрицы. Французская Полинезия: архипелаг Туамоту, тёмный перламутр черногубой устрицы. Новая Зеландия: пауа. Мастеров снабжают также Индонезия и Филиппины.",
            "Связан с коронной и сердечной чакрами и знаком Рака. Связанный с морем, он издавна служит подарком как знак защиты дома. Протирать влажной тканью, без соли и средств. Подзарядка при луне, вдали от жара."
        ),
        "nl" to GemDetails(
            "Het weekdier maakt parelmoer bij gewone temperatuur. Het legt plaatjes aragoniet van enkele duizendsten van een millimeter neer, gescheiden door een eiwitlaagje, conchioline. Laag na laag bouwt het een soepele, zeer sterke bakstenen muur die zijn lichaam beschermt en de schelp herstelt.",
            "Meer dan 90% orthorombische aragoniet, gebonden door conchioline. Plaatjes van 10 tot 20 micrometer breed en een halve micrometer dik. Hardheid 2,5 tot 4,5, dichtheid 2,65 tot 2,87. Voor zo'n zacht materiaal goed bestand tegen stoten, maar gevoelig voor zuren en droogte.",
            "Australië: Broome, grote oesters met zilveren of gouden lippen. Frans-Polynesië: de Tuamotu-archipel, donker parelmoer van de zwartlipoester. Nieuw-Zeeland: paua. Ook Indonesië en de Filipijnen leveren aan ambachtslieden.",
            "Verbonden met het kruin- en het hartchakra en met Kreeft. Door zijn band met de zee wordt het al lang geschonken als teken van bescherming voor het huis. Afnemen met een vochtige doek, zonder zout of middelen. Opladen in maanlicht, ver van hitte."
        ),
        "zh" to GemDetails(
            "软体动物在常温下制造珍珠母。它沉积出几微米大小的文石片晶，中间隔着一层蛋白质薄膜——贝壳硬蛋白。一层又一层，筑成柔韧而坚固的“砖墙”，既保护身体又修补贝壳。",
            "90%以上为斜方晶系文石，由贝壳硬蛋白黏合。片晶宽10至20微米，厚约半微米。硬度2.5至4.5，密度2.65至2.87。作为如此柔软的材料，它相当耐冲击，但怕酸、怕干燥。",
            "澳大利亚：布鲁姆，大型银唇或金唇贝。法属波利尼西亚：土阿莫土群岛，黑唇贝的深色珍珠母。新西兰：帕瓦贝。印度尼西亚和菲律宾也为工艺匠人供货。",
            "与顶轮、心轮及巨蟹座相关。因与海洋相连，长久以来作为守护家宅的象征相赠。用湿布擦拭，不用盐或清洁剂。在月光下充能，远离高温。"
        )
    )

    private fun colombianite() = mapOf(
        "fr" to GemDetails(
            "Il y a un peu plus de trois millions d'années, un volcan de la région de Cali a émis une lave très riche en silice. Refroidie trop vite pour cristalliser, elle a donné un verre. L'érosion a ensuite libéré des galets ; leur surface creusée vient surtout de l'attaque lente des sols acides.",
            "Verre amorphe, sans cristaux ni clivage, à cassure conchoïdale tranchante. Dureté 5 à 5,5, densité 2,33 à 2,42, indice voisin de 1,49. Environ 75 % de silice. Isotrope, il s'éteint entre deux polariseurs croisés. On le taille en cabochon ou on le garde brut.",
            "Colombie : autour de Cali, dans la vallée du Cauca, seule région connue. Alexander von Humboldt signalait déjà des verres colombiens au début du XIXᵉ siècle. Demandez l'origine : d'autres obsidiennes arrondies se vendent sous ce nom.",
            "Associée au chakra racine et au troisième œil, et au signe du Scorpion. Les récits prêtés aux peuples andins en font une pierre de vérité, mais ils sont peu documentés. On la tient en main pour méditer. Purification à l'eau, sans sel ; rechargement à la lune selon l'usage."
        ),
        "en" to GemDetails(
            "A little over three million years ago, a volcano in the Cali region erupted a lava very rich in silica. Cooled too fast to crystallise, it became glass. Erosion then released pebbles; their pitted surface comes mainly from slow attack by acidic soils.",
            "Amorphous glass with no crystals or cleavage and a sharp conchoidal fracture. Hardness 5 to 5.5, density 2.33 to 2.42, index near 1.49. About 75% silica. Being isotropic, it stays dark between crossed polarisers. Cut as a cabochon or kept rough.",
            "Colombia: around Cali in the Cauca valley, the only known region. Alexander von Humboldt already reported Colombian glasses at the beginning of the 19th century. Ask about origin: other rounded obsidians are sold under this name.",
            "Associated with the root and third eye chakras and with Scorpio. Stories attributed to Andean peoples make it a stone of truth, but they are poorly documented. Held in the hand to meditate. Cleanse with water, without salt; traditionally recharged in moonlight."
        ),
        "es" to GemDetails(
            "Hace algo más de tres millones de años, un volcán de la región de Cali emitió una lava muy rica en sílice. Enfriada demasiado rápido para cristalizar, dio un vidrio. La erosión liberó después los cantos; su superficie picada se debe sobre todo al ataque lento de los suelos ácidos.",
            "Vidrio amorfo, sin cristales ni exfoliación, de fractura concoidea cortante. Dureza de 5 a 5,5, densidad de 2,33 a 2,42, índice cercano a 1,49. Alrededor del 75 % de sílice. Isótropo, se apaga entre dos polarizadores cruzados. Se talla en cabujón o se conserva en bruto.",
            "Colombia: alrededor de Cali, en el valle del Cauca, única región conocida. Alexander von Humboldt ya señalaba vidrios colombianos a comienzos del siglo XIX. Pregunte por el origen: otras obsidianas redondeadas se venden con este nombre.",
            "Asociada a los chakras raíz y tercer ojo y al signo de Escorpio. Los relatos atribuidos a pueblos andinos hacen de ella una piedra de la verdad, pero están poco documentados. Se sostiene en la mano para meditar. Purificación con agua, sin sal; recarga a la luna según la costumbre."
        ),
        "it" to GemDetails(
            "Poco più di tre milioni di anni fa, un vulcano della regione di Cali emise una lava ricchissima di silice. Raffreddata troppo in fretta per cristallizzare, diede un vetro. L'erosione ha poi liberato i ciottoli; la superficie scavata si deve soprattutto al lento attacco dei suoli acidi.",
            "Vetro amorfo, senza cristalli né sfaldatura, a frattura concoide tagliente. Durezza da 5 a 5,5, densità da 2,33 a 2,42, indice vicino a 1,49. Circa il 75% di silice. Isotropo, si spegne tra due polarizzatori incrociati. Si taglia a cabochon o si conserva grezzo.",
            "Colombia: intorno a Cali, nella valle del Cauca, unica regione nota. Alexander von Humboldt segnalava già vetri colombiani all'inizio dell'Ottocento. Chiedete l'origine: altre ossidiane arrotondate si vendono con questo nome.",
            "Associata ai chakra della radice e del terzo occhio e al segno dello Scorpione. I racconti attribuiti ai popoli andini ne fanno una pietra della verità, ma sono poco documentati. Si tiene in mano per meditare. Purificazione con acqua, senza sale; ricarica alla luna secondo l'uso."
        ),
        "de" to GemDetails(
            "Vor etwas mehr als drei Millionen Jahren förderte ein Vulkan in der Region Cali eine sehr kieselsäurereiche Lava. Zu schnell erkaltet, um zu kristallisieren, wurde sie zu Glas. Die Erosion legte später Kiesel frei; ihre narbige Oberfläche stammt vor allem vom langsamen Angriff saurer Böden.",
            "Amorphes Glas ohne Kristalle und Spaltbarkeit, mit scharfem muscheligem Bruch. Härte 5 bis 5,5, Dichte 2,33 bis 2,42, Brechungsindex um 1,49. Etwa 75 % Kieselsäure. Isotrop, bleibt er zwischen gekreuzten Polarisatoren dunkel. Als Cabochon geschliffen oder roh belassen.",
            "Kolumbien: rund um Cali im Cauca-Tal, die einzige bekannte Region. Alexander von Humboldt berichtete schon Anfang des 19. Jahrhunderts von kolumbianischen Gläsern. Fragen Sie nach der Herkunft: Auch andere gerundete Obsidiane werden unter diesem Namen verkauft.",
            "Dem Wurzelchakra und dem dritten Auge sowie dem Skorpion zugeordnet. Andenvölkern zugeschriebene Erzählungen machen ihn zum Stein der Wahrheit, sind aber kaum belegt. Man hält ihn beim Meditieren in der Hand. Reinigung mit Wasser, ohne Salz; Aufladen nach Brauch im Mondlicht."
        ),
        "pt" to GemDetails(
            "Há pouco mais de três milhões de anos, um vulcão da região de Cali emitiu uma lava muito rica em sílica. Arrefecida depressa demais para cristalizar, deu um vidro. A erosão libertou depois os seixos; a superfície escavada deve-se sobretudo ao ataque lento dos solos ácidos.",
            "Vidro amorfo, sem cristais nem clivagem, de fratura concoidal cortante. Dureza de 5 a 5,5, densidade de 2,33 a 2,42, índice próximo de 1,49. Cerca de 75 % de sílica. Isotrópico, extingue-se entre dois polarizadores cruzados. Lapida-se em cabochão ou guarda-se em bruto.",
            "Colômbia: em torno de Cali, no vale do Cauca, única região conhecida. Alexander von Humboldt já assinalava vidros colombianos no início do século XIX. Pergunte a origem: outras obsidianas arredondadas vendem-se com este nome.",
            "Associada aos chakras raiz e terceiro olho e ao signo de Escorpião. Os relatos atribuídos aos povos andinos fazem dela uma pedra da verdade, mas estão pouco documentados. Segura-se na mão para meditar. Purificação com água, sem sal; recarga à lua segundo o costume."
        ),
        "ru" to GemDetails(
            "Чуть более трёх миллионов лет назад вулкан в районе Кали извергнул лаву, очень богатую кремнезёмом. Остыв слишком быстро, чтобы кристаллизоваться, она стала стеклом. Позже эрозия высвободила гальки; их изъеденная поверхность — в основном след медленного действия кислых почв.",
            "Аморфное стекло без кристаллов и спайности, с острым раковистым изломом. Твёрдость 5–5,5, плотность 2,33–2,42, показатель около 1,49. Кремнезёма около 75 %. Изотропно и остаётся тёмным между скрещёнными поляризаторами. Идёт на кабошоны или хранится необработанным.",
            "Колумбия: окрестности Кали в долине Кауки, единственный известный район. Александр фон Гумбольдт упоминал колумбийские стёкла ещё в начале XIX века. Спрашивайте о происхождении: под этим именем продают и другие окатанные обсидианы.",
            "Связан с корневой чакрой и третьим глазом, со знаком Скорпиона. Рассказы, приписываемые андским народам, делают его камнем истины, но они плохо документированы. Его держат в руке при медитации. Очищение водой, без соли; подзарядка при луне, по обычаю."
        ),
        "nl" to GemDetails(
            "Iets meer dan drie miljoen jaar geleden stootte een vulkaan in de streek van Cali een zeer kiezelzuurrijke lava uit. Te snel afgekoeld om te kristalliseren, werd ze glas. Erosie maakte later kiezels vrij; hun pokdalige oppervlak komt vooral van de trage aantasting door zure bodems.",
            "Amorf glas zonder kristallen of splijting, met een scherpe schelpvormige breuk. Hardheid 5 tot 5,5, dichtheid 2,33 tot 2,42, index rond 1,49. Ongeveer 75% kiezelzuur. Isotroop, dus donker tussen gekruiste polarisatoren. Geslepen als cabochon of ruw bewaard.",
            "Colombia: rond Cali in de Caucavallei, de enige bekende streek. Alexander von Humboldt meldde al begin 19e eeuw Colombiaanse glazen. Vraag naar de herkomst: ook andere afgeronde obsidianen worden onder deze naam verkocht.",
            "Verbonden met het wortelchakra en het derde oog en met Schorpioen. Verhalen die aan Andesvolken worden toegeschreven maken er een steen van de waarheid van, maar zijn slecht gedocumenteerd. Men houdt hem in de hand om te mediteren. Reinigen met water, zonder zout; volgens gebruik opladen in maanlicht."
        ),
        "zh" to GemDetails(
            "三百多万年前，卡利地区的一座火山喷出富含二氧化硅的熔岩。它冷却过快而来不及结晶，成为玻璃。此后侵蚀作用释放出卵石；其凹坑表面主要是酸性土壤缓慢侵蚀的结果。",
            "非晶质玻璃，无晶体、无解理，贝壳状断口锋利。硬度5至5.5，密度2.33至2.42，折射率约1.49。二氧化硅约占75%。各向同性，在正交偏光镜下保持黑暗。可磨成弧面或保留原石。",
            "哥伦比亚：考卡山谷卡利周边，唯一已知产区。亚历山大·冯·洪堡早在19世纪初就提到过哥伦比亚的玻璃。请询问产地：其他磨圆的黑曜石也以此名出售。",
            "与海底轮、眉心轮及天蝎座相关。据称出自安第斯民族的传说视之为真理之石，但文献依据很少。冥想时握在手中。用水净化，不用盐；按惯例在月光下充能。"
        )
    )
}
