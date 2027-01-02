package fr.gemsofrod.encyclopedie.data

/** Rubriques approfondies, lot 52 (nouvelles pierres v10.14, lot 2) : zincite, phosphophyllite, liddicoatite, vanadinite. */
object GemDetailsLot52 {
    val data: Map<String, Map<String, GemDetails>> by lazy {
        mapOf(
            "zincite" to zincite(),
            "phosphophyllite" to phosphophyllite(),
            "liddicoatite" to liddicoatite(),
            "vanadinite" to vanadinite()
        )
    }

    private fun zincite() = mapOf(
        "fr" to GemDetails(
            "À Franklin, elle est née il y a environ un milliard d'années, quand un gisement de zinc fut transformé en profondeur par la chaleur et la pression. Dans les fours, la vapeur de zinc a rencontré l'air et s'est déposée en longs cristaux sur les parois.",
            "Système hexagonal, pyramides dissymétriques dans les cristaux de four. Clivage parfait dans une direction. Dureté 4 à 4,5, densité 5,64 à 5,70, indices 2,013 à 2,029. Le manganèse colore la naturelle en rouge orangé.",
            "États-Unis : Franklin et Sterling Hill, au New Jersey, seule source importante de zincite naturelle. Pologne : cristaux de fours à zinc, surtout des années 1980, aujourd'hui presque épuisés.",
            "Liée aux chakras sacré et racine, et au signe du Lion. On la pose, on ne la porte pas longtemps. Ni eau, ni sel, ni élixir : elle contient du zinc soluble dans les acides. Purification à la fumée ou au son ; lavez-vous les mains après contact."
        ),
        "en" to GemDetails(
            "At Franklin it was born about a billion years ago, when a zinc deposit was transformed at depth by heat and pressure. In furnaces, zinc vapour met air and settled as long crystals on the walls.",
            "Hexagonal system, asymmetrical pyramids in furnace crystals. Perfect cleavage in one direction. Hardness 4 to 4.5, density 5.64 to 5.70, indices 2.013 to 2.029. Manganese colours the natural stone orange-red.",
            "United States: Franklin and Sterling Hill, New Jersey, the only major source of natural zincite. Poland: zinc furnace crystals, mostly from the 1980s, now almost exhausted.",
            "Linked to the sacral and root chakras and to Leo. It is set down, not worn for long. No water, salt or elixir: it contains zinc soluble in acids. Cleanse with smoke or sound; wash your hands after contact."
        ),
        "es" to GemDetails(
            "En Franklin nació hace unos mil millones de años, cuando un yacimiento de cinc fue transformado en profundidad por el calor y la presión. En los hornos, el vapor de cinc encontró el aire y se depositó en largos cristales sobre las paredes.",
            "Sistema hexagonal, pirámides asimétricas en los cristales de horno. Exfoliación perfecta en una dirección. Dureza de 4 a 4,5, densidad de 5,64 a 5,70, índices de 2,013 a 2,029. El manganeso colorea la natural de rojo anaranjado.",
            "Estados Unidos: Franklin y Sterling Hill, en Nueva Jersey, única fuente importante de zincita natural. Polonia: cristales de hornos de cinc, sobre todo de los años ochenta, hoy casi agotados.",
            "Vinculada a los chakras sacro y raíz y al signo de Leo. Se coloca, no se lleva mucho tiempo. Ni agua, ni sal, ni elixir: contiene cinc soluble en ácidos. Purificación con humo o sonido; lávese las manos tras el contacto."
        ),
        "it" to GemDetails(
            "A Franklin nacque circa un miliardo di anni fa, quando un giacimento di zinco fu trasformato in profondità da calore e pressione. Nei forni, il vapore di zinco ha incontrato l'aria e si è depositato in lunghi cristalli sulle pareti.",
            "Sistema esagonale, piramidi asimmetriche nei cristalli di forno. Sfaldatura perfetta in una direzione. Durezza da 4 a 4,5, densità da 5,64 a 5,70, indici da 2,013 a 2,029. Il manganese colora la naturale di rosso aranciato.",
            "Stati Uniti: Franklin e Sterling Hill, nel New Jersey, unica fonte importante di zincite naturale. Polonia: cristalli di forni da zinco, soprattutto degli anni Ottanta, oggi quasi esauriti.",
            "Legata ai chakra sacrale e della radice e al segno del Leone. La si posa, non la si porta a lungo. Né acqua, né sale, né elisir: contiene zinco solubile negli acidi. Purificazione con il fumo o il suono; lavatevi le mani dopo il contatto."
        ),
        "de" to GemDetails(
            "In Franklin entstand er vor etwa einer Milliarde Jahren, als ein Zinkvorkommen in der Tiefe durch Hitze und Druck umgewandelt wurde. In den Öfen traf Zinkdampf auf Luft und setzte sich als lange Kristalle an den Wänden ab.",
            "Hexagonales System, asymmetrische Pyramiden bei Ofenkristallen. Vollkommene Spaltbarkeit in einer Richtung. Härte 4 bis 4,5, Dichte 5,64 bis 5,70, Brechungsindizes 2,013 bis 2,029. Mangan färbt den natürlichen Stein orangerot.",
            "USA: Franklin und Sterling Hill, New Jersey, einzige bedeutende Quelle natürlichen Zinkits. Polen: Zinkofenkristalle, meist aus den 1980er-Jahren, heute fast erschöpft.",
            "Dem Sakral- und dem Wurzelchakra sowie dem Löwen zugeordnet. Man stellt ihn auf und trägt ihn nicht lange. Kein Wasser, kein Salz, kein Elixier: Er enthält säurelösliches Zink. Mit Rauch oder Klang reinigen; nach dem Berühren Hände waschen."
        ),
        "pt" to GemDetails(
            "Em Franklin nasceu há cerca de mil milhões de anos, quando um jazigo de zinco foi transformado em profundidade pelo calor e pela pressão. Nos fornos, o vapor de zinco encontrou o ar e depositou-se em longos cristais nas paredes.",
            "Sistema hexagonal, pirâmides assimétricas nos cristais de forno. Clivagem perfeita numa direção. Dureza de 4 a 4,5, densidade de 5,64 a 5,70, índices de 2,013 a 2,029. O manganês cora a natural de vermelho-alaranjado.",
            "Estados Unidos: Franklin e Sterling Hill, em Nova Jérsia, única fonte importante de zincite natural. Polónia: cristais de fornos de zinco, sobretudo dos anos 1980, hoje quase esgotados.",
            "Ligada aos chakras sacro e da raiz e ao signo de Leão. Pousa-se, não se usa muito tempo. Nem água, nem sal, nem elixir: contém zinco solúvel em ácidos. Purificação com fumo ou som; lave as mãos após o contacto."
        ),
        "ru" to GemDetails(
            "Во Франклине он родился около миллиарда лет назад, когда цинковое месторождение было преобразовано на глубине теплом и давлением. В печах пар цинка встретил воздух и осел длинными кристаллами на стенках.",
            "Гексагональная сингония, несимметричные пирамиды у печных кристаллов. Совершенная спайность в одном направлении. Твёрдость 4–4,5, плотность 5,64–5,70, показатели 2,013–2,029. Марганец окрашивает природный камень в оранжево-красный.",
            "США: Франклин и Стерлинг-Хилл, Нью-Джерси, единственный крупный источник природного цинкита. Польша: кристаллы цинковых печей, в основном 1980-х годов, сегодня почти исчерпаны.",
            "Связан с сакральной и корневой чакрами и знаком Льва. Его ставят, а не носят подолгу. Ни воды, ни соли, ни эликсира: в нём цинк, растворимый в кислотах. Очищение дымом или звуком; после контакта мойте руки."
        ),
        "nl" to GemDetails(
            "In Franklin ontstond hij ongeveer een miljard jaar geleden, toen een zinkafzetting in de diepte door hitte en druk werd omgezet. In de ovens ontmoette zinkdamp lucht en zette zich als lange kristallen op de wanden af.",
            "Hexagonaal stelsel, asymmetrische piramides bij ovenkristallen. Volmaakte splijting in één richting. Hardheid 4 tot 4,5, dichtheid 5,64 tot 5,70, indices 2,013 tot 2,029. Mangaan kleurt de natuurlijke steen oranjerood.",
            "Verenigde Staten: Franklin en Sterling Hill, New Jersey, de enige belangrijke bron van natuurlijke zinkiet. Polen: kristallen uit zinkovens, vooral uit de jaren tachtig, nu bijna uitgeput.",
            "Verbonden met het heiligbeen- en het wortelchakra en met Leeuw. Men zet hem neer, men draagt hem niet lang. Geen water, zout of elixer: hij bevat in zuur oplosbaar zink. Reinigen met rook of klank; was de handen na contact."
        ),
        "zh" to GemDetails(
            "在富兰克林，它约诞生于十亿年前，当时一处锌矿床在深部经高温高压改造。在炉中，锌蒸气遇到空气，在炉壁上沉积成长晶体。",
            "六方晶系，炉生晶体呈不对称锥形。一个方向完全解理。硬度4至4.5，密度5.64至5.70，折射率2.013至2.029。锰使天然者呈橙红色。",
            "美国：新泽西州富兰克林和斯特林山，天然红锌矿唯一的重要产地。波兰：锌炉晶体，多产自20世纪80年代，如今几近耗尽。",
            "与脐轮、海底轮及狮子座相关。宜摆放，不宜长时间佩戴。不沾水、不用盐、不制能量水：它含有可溶于酸的锌。用烟熏或声音净化；接触后请洗手。"
        )
    )

    private fun phosphophyllite() = mapOf(
        "fr" to GemDetails(
            "À Potosí, elle a cristallisé dans des filons d'étain et d'argent, quand des eaux chaudes et phosphatées ont attaqué la sphalérite, riche en zinc. À Hagendorf, elle vient de l'altération de phosphates dans une pegmatite.",
            "Système monoclinique, prismes épais souvent maclés en « queue de poisson ». Clivage parfait dans une direction. Dureté 3 à 3,5, densité 3,08 à 3,16, indices 1,595 à 1,621. Son nom signifie « phosphore » et « feuille ».",
            "Bolivie : Cerro Rico, à Potosí, source de presque toutes les pierres taillées, gisement épuisé. Allemagne : Hagendorf, en Bavière, petits cristaux incolores, localité d'origine.",
            "Liée aux chakras de la gorge et du cœur, et au signe des Gémeaux. On la regarde sans la manipuler. Ni eau, ni sel, ni ultrasons, ni élixir ; loin de la chaleur et du soleil, car elle contient de l'eau. Purification à la fumée ou au son."
        ),
        "en" to GemDetails(
            "At Potosí it crystallised in tin and silver veins when hot phosphate-bearing waters attacked zinc-rich sphalerite. At Hagendorf it comes from the alteration of phosphates in a pegmatite.",
            "Monoclinic system, thick prisms often “fishtail” twinned. Perfect cleavage in one direction. Hardness 3 to 3.5, density 3.08 to 3.16, indices 1.595 to 1.621. Its name means “phosphorus” and “leaf”.",
            "Bolivia: Cerro Rico, Potosí, source of almost all cut stones, deposit exhausted. Germany: Hagendorf, Bavaria, small colourless crystals, original locality.",
            "Linked to the throat and heart chakras and to Gemini. It is looked at without handling. No water, salt, ultrasound or elixir; keep away from heat and sun, as it contains water. Cleanse with smoke or sound."
        ),
        "es" to GemDetails(
            "En Potosí cristalizó en filones de estaño y plata, cuando aguas calientes fosfatadas atacaron la esfalerita, rica en cinc. En Hagendorf procede de la alteración de fosfatos en una pegmatita.",
            "Sistema monoclínico, prismas gruesos a menudo maclados en «cola de pez». Exfoliación perfecta en una dirección. Dureza de 3 a 3,5, densidad de 3,08 a 3,16, índices de 1,595 a 1,621. Su nombre significa «fósforo» y «hoja».",
            "Bolivia: Cerro Rico, en Potosí, fuente de casi todas las piedras talladas, yacimiento agotado. Alemania: Hagendorf, en Baviera, pequeños cristales incoloros, localidad de origen.",
            "Vinculada a los chakras de la garganta y del corazón y al signo de Géminis. Se mira sin manipularla. Ni agua, ni sal, ni ultrasonidos, ni elixir; lejos del calor y del sol, pues contiene agua. Purificación con humo o sonido."
        ),
        "it" to GemDetails(
            "A Potosí cristallizzò in filoni di stagno e argento, quando acque calde fosfatiche attaccarono la sfalerite, ricca di zinco. A Hagendorf proviene dall'alterazione di fosfati in una pegmatite.",
            "Sistema monoclino, prismi spessi spesso geminati a «coda di pesce». Sfaldatura perfetta in una direzione. Durezza da 3 a 3,5, densità da 3,08 a 3,16, indici da 1,595 a 1,621. Il nome significa «fosforo» e «foglia».",
            "Bolivia: Cerro Rico, a Potosí, fonte di quasi tutte le pietre tagliate, giacimento esaurito. Germania: Hagendorf, in Baviera, piccoli cristalli incolori, località d'origine.",
            "Legata ai chakra della gola e del cuore e al segno dei Gemelli. La si guarda senza maneggiarla. Né acqua, né sale, né ultrasuoni, né elisir; lontano dal calore e dal sole, perché contiene acqua. Purificazione con il fumo o il suono."
        ),
        "de" to GemDetails(
            "In Potosí kristallisierte er in Zinn- und Silbergängen, als heiße phosphathaltige Wässer den zinkreichen Sphalerit angriffen. In Hagendorf entsteht er durch Umwandlung von Phosphaten in einem Pegmatit.",
            "Monoklines System, dicke Prismen, oft als „Fischschwanz“ verzwillingt. Vollkommene Spaltbarkeit in einer Richtung. Härte 3 bis 3,5, Dichte 3,08 bis 3,16, Brechungsindizes 1,595 bis 1,621. Sein Name bedeutet „Phosphor“ und „Blatt“.",
            "Bolivien: Cerro Rico, Potosí, Quelle fast aller geschliffenen Steine, Vorkommen erschöpft. Deutschland: Hagendorf, Bayern, kleine farblose Kristalle, Typlokalität.",
            "Dem Hals- und dem Herzchakra sowie den Zwillingen zugeordnet. Man betrachtet ihn, ohne ihn anzufassen. Kein Wasser, kein Salz, kein Ultraschall, kein Elixier; fern von Hitze und Sonne, denn er enthält Wasser. Mit Rauch oder Klang reinigen."
        ),
        "pt" to GemDetails(
            "Em Potosí cristalizou em filões de estanho e prata, quando águas quentes fosfatadas atacaram a esfalerite, rica em zinco. Em Hagendorf vem da alteração de fosfatos num pegmatito.",
            "Sistema monoclínico, prismas espessos muitas vezes maclados em «cauda de peixe». Clivagem perfeita numa direção. Dureza de 3 a 3,5, densidade de 3,08 a 3,16, índices de 1,595 a 1,621. O nome significa «fósforo» e «folha».",
            "Bolívia: Cerro Rico, em Potosí, fonte de quase todas as pedras lapidadas, jazigo esgotado. Alemanha: Hagendorf, na Baviera, pequenos cristais incolores, localidade de origem.",
            "Ligada aos chakras da garganta e do coração e ao signo de Gémeos. Olha-se sem a manusear. Nem água, nem sal, nem ultrassons, nem elixir; longe do calor e do sol, pois contém água. Purificação com fumo ou som."
        ),
        "ru" to GemDetails(
            "В Потоси он кристаллизовался в жилах олова и серебра, когда горячие фосфатные воды разъедали богатый цинком сфалерит. В Хагендорфе он возникает при изменении фосфатов в пегматите.",
            "Моноклинная сингония, толстые призмы, часто двойники «рыбий хвост». Совершенная спайность в одном направлении. Твёрдость 3–3,5, плотность 3,08–3,16, показатели 1,595–1,621. Название означает «фосфор» и «лист».",
            "Боливия: Серро-Рико, Потоси, источник почти всех огранённых камней, месторождение исчерпано. Германия: Хагендорф, Бавария, мелкие бесцветные кристаллы, место первого описания.",
            "Связан с горловой и сердечной чакрами и знаком Близнецов. На него смотрят, не трогая. Ни воды, ни соли, ни ультразвука, ни эликсира; вдали от тепла и солнца, ведь в нём есть вода. Очищение дымом или звуком."
        ),
        "nl" to GemDetails(
            "In Potosí kristalliseerde hij in tin- en zilveraders, toen hete fosfaathoudende wateren de zinkrijke sfaleriet aantastten. In Hagendorf ontstaat hij uit de omzetting van fosfaten in een pegmatiet.",
            "Monoklien stelsel, dikke prisma's, vaak als ‘vissenstaart’ vertweelingd. Volmaakte splijting in één richting. Hardheid 3 tot 3,5, dichtheid 3,08 tot 3,16, indices 1,595 tot 1,621. De naam betekent ‘fosfor’ en ‘blad’.",
            "Bolivia: Cerro Rico, Potosí, bron van bijna alle geslepen stenen, vindplaats uitgeput. Duitsland: Hagendorf, Beieren, kleine kleurloze kristallen, de typelokaliteit.",
            "Verbonden met het keel- en het hartchakra en met Tweelingen. Men bekijkt hem zonder hem aan te raken. Geen water, zout, ultrasoon of elixer; weg van warmte en zon, want hij bevat water. Reinigen met rook of klank."
        ),
        "zh" to GemDetails(
            "在波托西，它结晶于锡银矿脉中：含磷热水侵蚀富锌的闪锌矿而成。在哈根多夫，它由伟晶岩中的磷酸盐蚀变而来。",
            "单斜晶系，厚柱状，常成“鱼尾”双晶。一个方向完全解理。硬度3至3.5，密度3.08至3.16，折射率1.595至1.621。其名意为“磷”和“叶”。",
            "玻利维亚：波托西里科山，几乎所有刻面宝石的来源，矿床已枯竭。德国：巴伐利亚哈根多夫，无色小晶体，原产地。",
            "与喉轮、心轮及双子座相关。只看不碰。不沾水、不用盐、不用超声波、不制能量水；远离高温和阳光，因其含有水分。用烟熏或声音净化。"
        )
    )

    private fun liddicoatite() = mapOf(
        "fr" to GemDetails(
            "Elle grandit dans des pegmatites riches en lithium, au contact de roches qui apportent le calcium. À chaque changement du liquide, une nouvelle couche de couleur se dépose ; le cristal garde ainsi le journal de sa croissance.",
            "Système trigonal, prismes striés à section triangulaire bombée. Clivage indistinct, dureté 7 à 7,5, densité 3,02 à 3,08, indices 1,621 à 1,641. Les motifs apparaissent en coupant à travers le prisme, perpendiculairement à sa longueur.",
            "Madagascar : Anjanabonoina, dans les hautes terres du centre, source des grands cristaux zonés. Les pierres malgaches vendues comme elbaïte sont parfois de la liddicoatite, et l'inverse est vrai aussi.",
            "Liée aux chakras du cœur et de la couronne, et au signe de la Balance. On contemple ses triangles pour méditer. Purification à l'eau claire ou sur un lit de sel, rechargement au soleil doux. L'élixir se prépare par méthode indirecte."
        ),
        "en" to GemDetails(
            "It grows in lithium-rich pegmatites in contact with rocks that supply calcium. With each change in the liquid a new layer of colour is laid down; the crystal thus keeps the diary of its growth.",
            "Trigonal system, striated prisms with a rounded triangular section. Indistinct cleavage, hardness 7 to 7.5, density 3.02 to 3.08, indices 1.621 to 1.641. The patterns appear when cutting across the prism, perpendicular to its length.",
            "Madagascar: Anjanabonoina, in the central highlands, source of the large zoned crystals. Malagasy stones sold as elbaite are sometimes liddicoatite, and the reverse is also true.",
            "Linked to the heart and crown chakras and to Libra. Its triangles are contemplated in meditation. Cleanse with clear water or on a bed of salt, recharge in gentle sun. The elixir is prepared by the indirect method."
        ),
        "es" to GemDetails(
            "Crece en pegmatitas ricas en litio, en contacto con rocas que aportan el calcio. Con cada cambio del líquido se deposita una nueva capa de color; el cristal guarda así el diario de su crecimiento.",
            "Sistema trigonal, prismas estriados de sección triangular abombada. Exfoliación indistinta, dureza de 7 a 7,5, densidad de 3,02 a 3,08, índices de 1,621 a 1,641. Los dibujos aparecen al cortar a través del prisma, perpendicularmente a su longitud.",
            "Madagascar: Anjanabonoina, en las tierras altas centrales, fuente de los grandes cristales zonados. Las piedras malgaches vendidas como elbaíta son a veces liddicoatita, y también ocurre lo contrario.",
            "Vinculada a los chakras del corazón y de la corona y al signo de Libra. Sus triángulos se contemplan para meditar. Purificación con agua clara o sobre un lecho de sal, recarga al sol suave. El elixir se prepara por método indirecto."
        ),
        "it" to GemDetails(
            "Cresce in pegmatiti ricche di litio, a contatto con rocce che apportano il calcio. A ogni cambiamento del liquido si deposita un nuovo strato di colore; il cristallo conserva così il diario della sua crescita.",
            "Sistema trigonale, prismi striati a sezione triangolare bombata. Sfaldatura indistinta, durezza da 7 a 7,5, densità da 3,02 a 3,08, indici da 1,621 a 1,641. I disegni appaiono tagliando attraverso il prisma, perpendicolarmente alla sua lunghezza.",
            "Madagascar: Anjanabonoina, negli altopiani centrali, fonte dei grandi cristalli zonati. Le pietre malgasce vendute come elbaite sono talvolta liddicoatite, ed è vero anche il contrario.",
            "Legata ai chakra del cuore e della corona e al segno della Bilancia. I suoi triangoli si contemplano per meditare. Purificazione con acqua limpida o su un letto di sale, ricarica al sole dolce. L'elisir si prepara con metodo indiretto."
        ),
        "de" to GemDetails(
            "Er wächst in lithiumreichen Pegmatiten im Kontakt mit Gesteinen, die Kalzium liefern. Bei jeder Änderung der Flüssigkeit lagert sich eine neue Farbschicht ab; so führt der Kristall Tagebuch über sein Wachstum.",
            "Trigonales System, gestreifte Prismen mit gewölbt dreieckigem Querschnitt. Undeutliche Spaltbarkeit, Härte 7 bis 7,5, Dichte 3,02 bis 3,08, Brechungsindizes 1,621 bis 1,641. Die Muster erscheinen beim Schnitt quer durch das Prisma, senkrecht zu seiner Länge.",
            "Madagaskar: Anjanabonoina im zentralen Hochland, Quelle der großen zonierten Kristalle. Als Elbait verkaufte madagassische Steine sind manchmal Liddicoatit, und umgekehrt.",
            "Dem Herz- und dem Kronenchakra sowie der Waage zugeordnet. Man betrachtet seine Dreiecke beim Meditieren. Reinigung mit klarem Wasser oder auf einem Salzbett, Aufladen in sanfter Sonne. Das Elixier wird nach der indirekten Methode zubereitet."
        ),
        "pt" to GemDetails(
            "Cresce em pegmatitos ricos em lítio, em contacto com rochas que trazem o cálcio. A cada mudança do líquido deposita-se uma nova camada de cor; o cristal guarda assim o diário do seu crescimento.",
            "Sistema trigonal, prismas estriados de secção triangular abaulada. Clivagem indistinta, dureza de 7 a 7,5, densidade de 3,02 a 3,08, índices de 1,621 a 1,641. Os desenhos aparecem ao cortar através do prisma, perpendicularmente ao comprimento.",
            "Madagáscar: Anjanabonoina, nas terras altas do centro, fonte dos grandes cristais zonados. As pedras malgaxes vendidas como elbaíte são por vezes liddicoatite, e o inverso também é verdade.",
            "Ligada aos chakras do coração e da coroa e ao signo de Balança. Contemplam-se os seus triângulos para meditar. Purificação com água limpa ou sobre um leito de sal, recarga ao sol suave. O elixir prepara-se pelo método indireto."
        ),
        "ru" to GemDetails(
            "Он растёт в богатых литием пегматитах, на контакте с породами, дающими кальций. При каждом изменении раствора отлагается новый цветной слой; так кристалл ведёт дневник своего роста.",
            "Тригональная сингония, штрихованные призмы с выпуклым треугольным сечением. Спайность неясная, твёрдость 7–7,5, плотность 3,02–3,08, показатели 1,621–1,641. Узоры появляются при распиле поперёк призмы, перпендикулярно её длине.",
            "Мадагаскар: Анджанабуана в центральном нагорье, источник крупных зональных кристаллов. Мадагаскарские камни, проданные как эльбаит, иногда оказываются лиддикоатитом, и наоборот.",
            "Связан с сердечной и коронной чакрами и знаком Весов. Его треугольники созерцают при медитации. Очищение чистой водой или на подушке из соли, подзарядка на мягком солнце. Эликсир готовят непрямым методом."
        ),
        "nl" to GemDetails(
            "Hij groeit in lithiumrijke pegmatieten, in contact met gesteenten die calcium aanvoeren. Bij elke verandering van de vloeistof zet zich een nieuwe kleurlaag af; zo houdt het kristal het dagboek van zijn groei bij.",
            "Trigonaal stelsel, gestreepte prisma's met bolle driehoekige doorsnede. Onduidelijke splijting, hardheid 7 tot 7,5, dichtheid 3,02 tot 3,08, indices 1,621 tot 1,641. De patronen verschijnen bij het snijden dwars door het prisma, loodrecht op de lengte.",
            "Madagaskar: Anjanabonoina, in het centrale hoogland, bron van de grote gezoneerde kristallen. Malagassische stenen die als elbaiet worden verkocht zijn soms liddicoatiet, en omgekeerd.",
            "Verbonden met het hart- en het kruinchakra en met Weegschaal. Men bekijkt zijn driehoeken bij het mediteren. Reinigen met helder water of op een bed van zout, opladen in zachte zon. Het elixer wordt met de indirecte methode bereid."
        ),
        "zh" to GemDetails(
            "它生长于富锂伟晶岩中，与提供钙的岩石相接触。液体每有变化，便沉积一层新颜色；晶体由此写下自己的生长日记。",
            "三方晶系，带条纹的柱状晶体，截面为外凸三角形。解理不明显，硬度7至7.5，密度3.02至3.08，折射率1.621至1.641。垂直于柱长横切时图案才会显现。",
            "马达加斯加：中部高地的安扎纳布努伊纳，大颗分带晶体的来源。作为锂电气石出售的马达加斯加宝石有时其实是钙锂电气石，反之亦然。",
            "与心轮、顶轮及天秤座相关。冥想时凝视其三角图案。用清水或置于盐床上净化，在温和阳光下充能。能量水采用间接法制作。"
        )
    )

    private fun vanadinite() = mapOf(
        "fr" to GemDetails(
            "Elle se forme dans les zones sèches, en haut des gisements de plomb altérés. L'eau de pluie y dissout la galène et rencontre un peu de vanadium venu des roches voisines. Elle se pose sur la barytine blanche ou sur des oxydes de fer.",
            "Système hexagonal, prismes courts parfois creusés au centre. Aucun clivage, cassure irrégulière. Dureté 2,5 à 3,5, densité 6,60 à 7,10, indices 2,350 à 2,416. L'arsenic peut remplacer le vanadium et donner des cristaux jaune brun.",
            "Maroc : Mibladen, près de Midelt, les plus beaux cristaux rouges. États-Unis : mines d'Arizona, dont Apache. Mexique : Chihuahua. Namibie : Abenab, très grands cristaux bruns.",
            "Liée aux chakras sacré et plexus solaire, et au signe de la Vierge. On la pose sur un bureau, hors de portée des enfants. Ni eau, ni sel, ni élixir : elle contient du plomb. Purification à la fumée ou au son ; lavez-vous les mains après contact."
        ),
        "en" to GemDetails(
            "It forms in dry regions, at the top of weathered lead deposits. There rainwater dissolves galena and meets a little vanadium from neighbouring rocks. It settles on white baryte or on iron oxides.",
            "Hexagonal system, short prisms sometimes hollow at the centre. No cleavage, uneven fracture. Hardness 2.5 to 3.5, density 6.60 to 7.10, indices 2.350 to 2.416. Arsenic can replace vanadium and give brownish yellow crystals.",
            "Morocco: Mibladen, near Midelt, the finest red crystals. United States: Arizona mines, including Apache. Mexico: Chihuahua. Namibia: Abenab, very large brown crystals.",
            "Linked to the sacral and solar plexus chakras and to Virgo. Placed on a desk, out of children's reach. No water, salt or elixir: it contains lead. Cleanse with smoke or sound; wash your hands after contact."
        ),
        "es" to GemDetails(
            "Se forma en zonas secas, en lo alto de yacimientos de plomo alterados. El agua de lluvia disuelve allí la galena y encuentra un poco de vanadio de las rocas vecinas. Se posa sobre barita blanca o sobre óxidos de hierro.",
            "Sistema hexagonal, prismas cortos a veces huecos en el centro. Sin exfoliación, fractura irregular. Dureza de 2,5 a 3,5, densidad de 6,60 a 7,10, índices de 2,350 a 2,416. El arsénico puede sustituir al vanadio y dar cristales pardo amarillentos.",
            "Marruecos: Mibladen, cerca de Midelt, los más bellos cristales rojos. Estados Unidos: minas de Arizona, entre ellas Apache. México: Chihuahua. Namibia: Abenab, cristales pardos muy grandes.",
            "Vinculada a los chakras sacro y del plexo solar y al signo de Virgo. Se coloca en un escritorio, fuera del alcance de los niños. Ni agua, ni sal, ni elixir: contiene plomo. Purificación con humo o sonido; lávese las manos tras el contacto."
        ),
        "it" to GemDetails(
            "Si forma in zone secche, in cima a giacimenti di piombo alterati. L'acqua piovana vi scioglie la galena e incontra un po' di vanadio delle rocce vicine. Si posa sulla barite bianca o su ossidi di ferro.",
            "Sistema esagonale, prismi corti talvolta cavi al centro. Nessuna sfaldatura, frattura irregolare. Durezza da 2,5 a 3,5, densità da 6,60 a 7,10, indici da 2,350 a 2,416. L'arsenico può sostituire il vanadio e dare cristalli giallo bruno.",
            "Marocco: Mibladen, vicino a Midelt, i più bei cristalli rossi. Stati Uniti: miniere dell'Arizona, tra cui Apache. Messico: Chihuahua. Namibia: Abenab, cristalli bruni molto grandi.",
            "Legata ai chakra sacrale e del plesso solare e al segno della Vergine. La si posa su una scrivania, fuori dalla portata dei bambini. Né acqua, né sale, né elisir: contiene piombo. Purificazione con il fumo o il suono; lavatevi le mani dopo il contatto."
        ),
        "de" to GemDetails(
            "Er bildet sich in trockenen Gebieten, oben in verwitterten Bleilagerstätten. Dort löst Regenwasser den Bleiglanz und trifft auf etwas Vanadium aus den Nachbargesteinen. Er sitzt auf weißem Baryt oder auf Eisenoxiden.",
            "Hexagonales System, kurze, manchmal in der Mitte hohle Prismen. Keine Spaltbarkeit, unebener Bruch. Härte 2,5 bis 3,5, Dichte 6,60 bis 7,10, Brechungsindizes 2,350 bis 2,416. Arsen kann Vanadium ersetzen und gelbbraune Kristalle ergeben.",
            "Marokko: Mibladen bei Midelt, die schönsten roten Kristalle. USA: Minen in Arizona, darunter Apache. Mexiko: Chihuahua. Namibia: Abenab, sehr große braune Kristalle.",
            "Dem Sakral- und dem Solarplexuschakra sowie der Jungfrau zugeordnet. Man stellt ihn auf den Schreibtisch, außer Reichweite von Kindern. Kein Wasser, kein Salz, kein Elixier: Er enthält Blei. Mit Rauch oder Klang reinigen; nach dem Berühren Hände waschen."
        ),
        "pt" to GemDetails(
            "Forma-se em zonas secas, no topo de jazigos de chumbo alterados. A água da chuva dissolve aí a galena e encontra um pouco de vanádio das rochas vizinhas. Pousa sobre barite branca ou sobre óxidos de ferro.",
            "Sistema hexagonal, prismas curtos por vezes ocos no centro. Sem clivagem, fratura irregular. Dureza de 2,5 a 3,5, densidade de 6,60 a 7,10, índices de 2,350 a 2,416. O arsénio pode substituir o vanádio e dar cristais castanho-amarelados.",
            "Marrocos: Mibladen, perto de Midelt, os mais belos cristais vermelhos. Estados Unidos: minas do Arizona, entre elas Apache. México: Chihuahua. Namíbia: Abenab, cristais castanhos muito grandes.",
            "Ligada aos chakras sacro e do plexo solar e ao signo de Virgem. Pousa-se numa secretária, fora do alcance das crianças. Nem água, nem sal, nem elixir: contém chumbo. Purificação com fumo ou som; lave as mãos após o contacto."
        ),
        "ru" to GemDetails(
            "Он образуется в сухих краях, в верхней части выветрелых свинцовых месторождений. Там дождевая вода растворяет галенит и встречает немного ванадия из соседних пород. Он садится на белый барит или оксиды железа.",
            "Гексагональная сингония, короткие призмы, иногда полые в центре. Спайности нет, излом неровный. Твёрдость 2,5–3,5, плотность 6,60–7,10, показатели 2,350–2,416. Мышьяк может замещать ванадий и давать жёлто-бурые кристаллы.",
            "Марокко: Мибладен близ Мидельта, лучшие красные кристаллы. США: рудники Аризоны, в том числе Апач. Мексика: Чиуауа. Намибия: Абенаб, очень крупные бурые кристаллы.",
            "Связан с сакральной чакрой и солнечным сплетением, со знаком Девы. Его ставят на стол, вне досягаемости детей. Ни воды, ни соли, ни эликсира: в нём свинец. Очищение дымом или звуком; после контакта мойте руки."
        ),
        "nl" to GemDetails(
            "Hij vormt zich in droge streken, boven in verweerde loodafzettingen. Regenwater lost er galeniet op en ontmoet wat vanadium uit naburige gesteenten. Hij zet zich af op wit bariet of op ijzeroxiden.",
            "Hexagonaal stelsel, korte prisma's die soms hol zijn in het midden. Geen splijting, onregelmatige breuk. Hardheid 2,5 tot 3,5, dichtheid 6,60 tot 7,10, indices 2,350 tot 2,416. Arseen kan vanadium vervangen en geelbruine kristallen geven.",
            "Marokko: Mibladen bij Midelt, de mooiste rode kristallen. Verenigde Staten: mijnen in Arizona, waaronder Apache. Mexico: Chihuahua. Namibië: Abenab, zeer grote bruine kristallen.",
            "Verbonden met het heiligbeen- en het zonnevlechtchakra en met Maagd. Men zet hem op een bureau, buiten bereik van kinderen. Geen water, zout of elixer: hij bevat lood. Reinigen met rook of klank; was de handen na contact."
        ),
        "zh" to GemDetails(
            "它形成于干旱地区风化铅矿床的顶部。雨水溶解方铅矿，并遇到邻近岩石中的少量钒。它附着在白色重晶石或铁氧化物上。",
            "六方晶系，短柱状，有时中心空心。无解理，断口不平坦。硬度2.5至3.5，密度6.60至7.10，折射率2.350至2.416。砷可取代钒，形成黄褐色晶体。",
            "摩洛哥：米德勒特附近的米布拉登，最美的红色晶体。美国：亚利桑那州各矿，包括阿帕奇矿。墨西哥：奇瓦瓦。纳米比亚：阿贝纳布，很大的褐色晶体。",
            "与脐轮、太阳轮及处女座相关。置于书桌上，放在儿童接触不到之处。不沾水、不用盐、不制能量水：它含铅。用烟熏或声音净化；接触后请洗手。"
        )
    )
}
