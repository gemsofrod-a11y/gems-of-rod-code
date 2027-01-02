package fr.gemsofrod.encyclopedie.data

/** Rubriques approfondies, lot 50 (nouvelles pierres v10.14, lot 2) : willemite, anatase, amblygonite, herderite, pollucite. */
object GemDetailsLot50 {
    val data: Map<String, Map<String, GemDetails>> by lazy {
        mapOf(
            "willemite" to willemite(),
            "anatase" to anatase(),
            "amblygonite" to amblygonite(),
            "herderite" to herderite(),
            "pollucite" to pollucite()
        )
    }

    private fun willemite() = mapOf(
        "fr" to GemDetails(
            "À Franklin, elle est née il y a environ un milliard d'années, quand un gisement de zinc fut enfoui et transformé par la chaleur et la pression. Ailleurs, elle se forme plus simplement, dans la zone oxydée de filons de zinc.",
            "Système trigonal, prismes à six côtés ou masses grenues. Clivage net, dureté 5,5, densité 3,89 à 4,19, indices 1,691 à 1,725. Un peu de manganèse remplace le zinc : il donne la fluorescence verte.",
            "États-Unis : Franklin et Sterling Hill, dans le New Jersey, principales pierres taillées. Namibie : Tsumeb, cristaux bleus ou incolores. Belgique : Moresnet, localité d'origine, sans qualité gemme.",
            "Liée aux chakras du cœur et du plexus solaire, et au signe des Gémeaux. On aime l'éclairer d'une petite lampe ultraviolette. Purification brève à l'eau claire, sans sel ; rechargement à la lumière du jour. Pas d'élixir."
        ),
        "en" to GemDetails(
            "At Franklin it was born about a billion years ago, when a zinc deposit was buried and transformed by heat and pressure. Elsewhere it forms more simply, in the oxidised zone of zinc veins.",
            "Trigonal system, six-sided prisms or granular masses. Distinct cleavage, hardness 5.5, density 3.89 to 4.19, indices 1.691 to 1.725. A little manganese replaces zinc: it gives the green fluorescence.",
            "United States: Franklin and Sterling Hill, New Jersey, most cut stones. Namibia: Tsumeb, blue or colourless crystals. Belgium: Moresnet, the original locality, not of gem quality.",
            "Linked to the heart and solar plexus chakras and to Gemini. People like to light it with a small ultraviolet lamp. Cleanse briefly with clear water, without salt; recharge in daylight. No elixir."
        ),
        "es" to GemDetails(
            "En Franklin nació hace unos mil millones de años, cuando un yacimiento de cinc quedó enterrado y fue transformado por el calor y la presión. En otros lugares se forma de modo más sencillo, en la zona oxidada de filones de cinc.",
            "Sistema trigonal, prismas de seis lados o masas granulares. Exfoliación clara, dureza 5,5, densidad de 3,89 a 4,19, índices de 1,691 a 1,725. Un poco de manganeso sustituye al cinc: da la fluorescencia verde.",
            "Estados Unidos: Franklin y Sterling Hill, en Nueva Jersey, la mayoría de las piedras talladas. Namibia: Tsumeb, cristales azules o incoloros. Bélgica: Moresnet, localidad de origen, sin calidad gema.",
            "Vinculada a los chakras del corazón y del plexo solar y al signo de Géminis. Gusta iluminarla con una pequeña lámpara ultravioleta. Purificación breve con agua clara, sin sal; recarga a la luz del día. Sin elixir."
        ),
        "it" to GemDetails(
            "A Franklin nacque circa un miliardo di anni fa, quando un giacimento di zinco fu sepolto e trasformato da calore e pressione. Altrove si forma più semplicemente, nella zona ossidata dei filoni di zinco.",
            "Sistema trigonale, prismi a sei lati o masse granulari. Sfaldatura netta, durezza 5,5, densità da 3,89 a 4,19, indici da 1,691 a 1,725. Un po' di manganese sostituisce lo zinco: dà la fluorescenza verde.",
            "Stati Uniti: Franklin e Sterling Hill, nel New Jersey, la maggior parte delle pietre tagliate. Namibia: Tsumeb, cristalli blu o incolori. Belgio: Moresnet, località d'origine, senza qualità gemma.",
            "Legata ai chakra del cuore e del plesso solare e al segno dei Gemelli. Piace illuminarla con una piccola lampada ultravioletta. Purificazione breve con acqua limpida, senza sale; ricarica alla luce del giorno. Niente elisir."
        ),
        "de" to GemDetails(
            "In Franklin entstand er vor etwa einer Milliarde Jahren, als ein Zinkvorkommen versenkt und durch Hitze und Druck umgewandelt wurde. Andernorts bildet er sich einfacher, in der Oxidationszone von Zinkgängen.",
            "Trigonales System, sechsseitige Prismen oder körnige Massen. Deutliche Spaltbarkeit, Härte 5,5, Dichte 3,89 bis 4,19, Brechungsindizes 1,691 bis 1,725. Etwas Mangan ersetzt das Zink: Es bewirkt die grüne Fluoreszenz.",
            "USA: Franklin und Sterling Hill, New Jersey, die meisten geschliffenen Steine. Namibia: Tsumeb, blaue oder farblose Kristalle. Belgien: Moresnet, Typlokalität, ohne Edelsteinqualität.",
            "Dem Herz- und dem Solarplexuschakra sowie den Zwillingen zugeordnet. Man beleuchtet ihn gern mit einer kleinen UV-Lampe. Kurz mit klarem Wasser reinigen, ohne Salz; im Tageslicht aufladen. Kein Elixier."
        ),
        "pt" to GemDetails(
            "Em Franklin nasceu há cerca de mil milhões de anos, quando um jazigo de zinco foi enterrado e transformado pelo calor e pela pressão. Noutros locais forma-se de modo mais simples, na zona oxidada de filões de zinco.",
            "Sistema trigonal, prismas de seis lados ou massas granulares. Clivagem nítida, dureza 5,5, densidade de 3,89 a 4,19, índices de 1,691 a 1,725. Um pouco de manganês substitui o zinco: dá a fluorescência verde.",
            "Estados Unidos: Franklin e Sterling Hill, em Nova Jérsia, a maioria das pedras lapidadas. Namíbia: Tsumeb, cristais azuis ou incolores. Bélgica: Moresnet, localidade de origem, sem qualidade gema.",
            "Ligada aos chakras do coração e do plexo solar e ao signo de Gémeos. Gosta-se de a iluminar com uma pequena lâmpada ultravioleta. Purificação breve com água limpa, sem sal; recarga à luz do dia. Sem elixir."
        ),
        "ru" to GemDetails(
            "Во Франклине он родился около миллиарда лет назад, когда цинковое месторождение погрузилось и было преобразовано теплом и давлением. В других местах он образуется проще — в окисленной зоне цинковых жил.",
            "Тригональная сингония, шестигранные призмы или зернистые массы. Ясная спайность, твёрдость 5,5, плотность 3,89–4,19, показатели 1,691–1,725. Немного марганца замещает цинк: он и даёт зелёное свечение.",
            "США: Франклин и Стерлинг-Хилл, Нью-Джерси, большинство огранённых камней. Намибия: Цумеб, голубые или бесцветные кристаллы. Бельгия: Моресне, место первого описания, без ювелирного качества.",
            "Связан с сердечной чакрой и солнечным сплетением, со знаком Близнецов. Его любят подсвечивать маленькой ультрафиолетовой лампой. Недолгое очищение чистой водой, без соли; подзарядка при дневном свете. Эликсир не готовят."
        ),
        "nl" to GemDetails(
            "In Franklin ontstond hij ongeveer een miljard jaar geleden, toen een zinkafzetting werd begraven en door hitte en druk omgezet. Elders vormt hij zich eenvoudiger, in de geoxideerde zone van zinkaders.",
            "Trigonaal stelsel, zeszijdige prisma's of korrelige massa's. Duidelijke splijting, hardheid 5,5, dichtheid 3,89 tot 4,19, indices 1,691 tot 1,725. Wat mangaan vervangt het zink: het geeft de groene fluorescentie.",
            "Verenigde Staten: Franklin en Sterling Hill, New Jersey, de meeste geslepen stenen. Namibië: Tsumeb, blauwe of kleurloze kristallen. België: Moresnet, de typelokaliteit, zonder edelsteenkwaliteit.",
            "Verbonden met het hart- en het zonnevlechtchakra en met Tweelingen. Men verlicht hem graag met een ultravioletlampje. Kort met helder water reinigen, zonder zout; opladen in daglicht. Geen elixer."
        ),
        "zh" to GemDetails(
            "在富兰克林，它约诞生于十亿年前，当时一处锌矿床被深埋并经高温高压改造。在其他地方，它更简单地形成于锌矿脉的氧化带。",
            "三方晶系，六边柱状或粒状块体。解理清晰，硬度5.5，密度3.89至4.19，折射率1.691至1.725。少量锰取代锌，产生绿色荧光。",
            "美国：新泽西州富兰克林和斯特林山，多数刻面宝石来源。纳米比亚：楚梅布，蓝色或无色晶体。比利时：莫雷斯内，原产地，无宝石级。",
            "与心轮、太阳轮及双子座相关。人们喜欢用小紫外灯照亮它。用清水短暂净化，不用盐；在日光下充能。不制作能量水。"
        )
    )

    private fun anatase() = mapOf(
        "fr" to GemDetails(
            "Elle se forme à température modérée, dans les fentes des roches alpines, quand l'eau chaude libère le titane des roches voisines. Chauffée fortement, elle se change en rutile, la forme la plus stable, sans pouvoir revenir en arrière.",
            "Système quadratique, bipyramides aiguës souvent striées. Clivage parfait dans deux directions, dureté 5,5 à 6, densité 3,79 à 3,97, indices 2,488 à 2,561. Pierre cassante : le lapidaire évite de placer la table sur un plan de clivage.",
            "Norvège : plateau de Hardangervidda, cristaux bleus réputés. Suisse : Grisons, dans des fentes alpines. Brésil : Minas Gerais, cristaux bruns. France : Oisans, région où on l'appela « oisanite » au XVIIIᵉ siècle.",
            "Liée au troisième œil et à la couronne, et au signe du Capricorne. On la garde plutôt en cristal de collection. Purification à l'eau claire, sans sel ni ultrasons ; rechargement à la lumière du jour. Pas d'élixir."
        ),
        "en" to GemDetails(
            "It forms at moderate temperature in the clefts of Alpine rocks, when hot water frees titanium from neighbouring rocks. Strongly heated, it changes to rutile, the most stable form, with no way back.",
            "Tetragonal system, sharp, often striated bipyramids. Perfect cleavage in two directions, hardness 5.5 to 6, density 3.79 to 3.97, indices 2.488 to 2.561. Brittle stone: the cutter avoids setting the table on a cleavage plane.",
            "Norway: Hardangervidda plateau, renowned blue crystals. Switzerland: Graubünden, in Alpine clefts. Brazil: Minas Gerais, brown crystals. France: Oisans, the region where it was called “oisanite” in the 18th century.",
            "Linked to the third eye and crown chakras and to Capricorn. Rather kept as a collector's crystal. Cleanse with clear water, without salt or ultrasound; recharge in daylight. No elixir."
        ),
        "es" to GemDetails(
            "Se forma a temperatura moderada, en las grietas de las rocas alpinas, cuando el agua caliente libera el titanio de las rocas vecinas. Muy calentada, se transforma en rutilo, la forma más estable, sin vuelta atrás.",
            "Sistema tetragonal, bipirámides agudas a menudo estriadas. Exfoliación perfecta en dos direcciones, dureza de 5,5 a 6, densidad de 3,79 a 3,97, índices de 2,488 a 2,561. Piedra frágil: el lapidario evita colocar la tabla sobre un plano de exfoliación.",
            "Noruega: meseta de Hardangervidda, cristales azules afamados. Suiza: Grisones, en grietas alpinas. Brasil: Minas Gerais, cristales pardos. Francia: Oisans, región donde se la llamó «oisanita» en el siglo XVIII.",
            "Vinculada a los chakras del tercer ojo y de la corona y al signo de Capricornio. Se guarda más bien como cristal de colección. Purificación con agua clara, sin sal ni ultrasonidos; recarga a la luz del día. Sin elixir."
        ),
        "it" to GemDetails(
            "Si forma a temperatura moderata, nelle fessure delle rocce alpine, quando l'acqua calda libera il titanio dalle rocce vicine. Fortemente riscaldato, si trasforma in rutilo, la forma più stabile, senza poter tornare indietro.",
            "Sistema tetragonale, bipiramidi aguzze spesso striate. Sfaldatura perfetta in due direzioni, durezza da 5,5 a 6, densità da 3,79 a 3,97, indici da 2,488 a 2,561. Pietra fragile: il lapidario evita di porre la tavola su un piano di sfaldatura.",
            "Norvegia: altopiano di Hardangervidda, rinomati cristalli blu. Svizzera: Grigioni, in fessure alpine. Brasile: Minas Gerais, cristalli bruni. Francia: Oisans, regione dove fu chiamato «oisanite» nel XVIII secolo.",
            "Legato ai chakra del terzo occhio e della corona e al segno del Capricorno. Lo si conserva piuttosto come cristallo da collezione. Purificazione con acqua limpida, senza sale né ultrasuoni; ricarica alla luce del giorno. Niente elisir."
        ),
        "de" to GemDetails(
            "Er bildet sich bei mäßiger Temperatur in alpinen Klüften, wenn heißes Wasser Titan aus den Nachbargesteinen löst. Stark erhitzt, wandelt er sich in Rutil um, die stabilste Form, ohne Rückweg.",
            "Tetragonales System, spitze, oft gestreifte Doppelpyramiden. Vollkommene Spaltbarkeit in zwei Richtungen, Härte 5,5 bis 6, Dichte 3,79 bis 3,97, Brechungsindizes 2,488 bis 2,561. Spröder Stein: Der Schleifer legt die Tafel nicht auf eine Spaltebene.",
            "Norwegen: Hochebene Hardangervidda, bekannte blaue Kristalle. Schweiz: Graubünden, in alpinen Klüften. Brasilien: Minas Gerais, braune Kristalle. Frankreich: Oisans, wo man ihn im 18. Jahrhundert „Oisanit“ nannte.",
            "Dem dritten Auge, dem Kronenchakra und dem Steinbock zugeordnet. Eher als Sammlerkristall aufbewahrt. Reinigung mit klarem Wasser, ohne Salz und Ultraschall; Aufladen im Tageslicht. Kein Elixier."
        ),
        "pt" to GemDetails(
            "Forma-se a temperatura moderada, nas fendas das rochas alpinas, quando a água quente liberta o titânio das rochas vizinhas. Muito aquecida, transforma-se em rutilo, a forma mais estável, sem poder voltar atrás.",
            "Sistema tetragonal, bipirâmides agudas muitas vezes estriadas. Clivagem perfeita em duas direções, dureza de 5,5 a 6, densidade de 3,79 a 3,97, índices de 2,488 a 2,561. Pedra quebradiça: o lapidário evita colocar a mesa sobre um plano de clivagem.",
            "Noruega: planalto de Hardangervidda, afamados cristais azuis. Suíça: Grisões, em fendas alpinas. Brasil: Minas Gerais, cristais castanhos. França: Oisans, região onde lhe chamaram «oisanite» no século XVIII.",
            "Ligada aos chakras do terceiro olho e da coroa e ao signo de Capricórnio. Guarda-se sobretudo como cristal de coleção. Purificação com água limpa, sem sal nem ultrassons; recarga à luz do dia. Sem elixir."
        ),
        "ru" to GemDetails(
            "Он образуется при умеренной температуре в трещинах альпийских пород, когда горячая вода извлекает титан из соседних пород. При сильном нагреве он необратимо превращается в рутил, самую устойчивую форму.",
            "Тетрагональная сингония, острые, часто штрихованные бипирамиды. Совершенная спайность в двух направлениях, твёрдость 5,5–6, плотность 3,79–3,97, показатели 2,488–2,561. Камень хрупок: огранщик не кладёт площадку на плоскость спайности.",
            "Норвегия: плато Хардангервидда, известные синие кристаллы. Швейцария: Граубюнден, альпийские трещины. Бразилия: Минас-Жерайс, бурые кристаллы. Франция: Уазан, где в XVIII веке его звали «уазанитом».",
            "Связан с третьим глазом, коронной чакрой и знаком Козерога. Чаще его хранят как коллекционный кристалл. Очищение чистой водой, без соли и ультразвука; подзарядка при дневном свете. Эликсир не готовят."
        ),
        "nl" to GemDetails(
            "Hij vormt zich bij matige temperatuur in spleten van alpiene gesteenten, wanneer heet water titaan uit de naburige gesteenten vrijmaakt. Sterk verhit verandert hij onomkeerbaar in rutiel, de stabielste vorm.",
            "Tetragonaal stelsel, spitse, vaak gestreepte bipiramides. Volmaakte splijting in twee richtingen, hardheid 5,5 tot 6, dichtheid 3,79 tot 3,97, indices 2,488 tot 2,561. Brosse steen: de slijper legt de tafel niet op een splijtvlak.",
            "Noorwegen: hoogvlakte Hardangervidda, befaamde blauwe kristallen. Zwitserland: Graubünden, in alpiene spleten. Brazilië: Minas Gerais, bruine kristallen. Frankrijk: Oisans, waar hij in de 18e eeuw ‘oisaniet’ heette.",
            "Verbonden met het derde oog, het kruinchakra en Steenbok. Men bewaart hem eerder als verzamelkristal. Reinigen met helder water, zonder zout of ultrasoon; opladen in daglicht. Geen elixer."
        ),
        "zh" to GemDetails(
            "它在中等温度下形成于阿尔卑斯型裂隙中，热水从邻近岩石中释放出钛。强烈加热时，它会不可逆地转变为最稳定的金红石。",
            "四方晶系，尖锐的双锥，常有条纹。两个方向完全解理，硬度5.5至6，密度3.79至3.97，折射率2.488至2.561。性脆：切割师避免将台面置于解理面上。",
            "挪威：哈当厄高原，著名的蓝色晶体。瑞士：格劳宾登，阿尔卑斯裂隙。巴西：米纳斯吉拉斯，褐色晶体。法国：瓦桑，18世纪曾称其为“oisanite”。",
            "与眉心轮、顶轮及摩羯座相关。多作为收藏晶体保存。用清水净化，不用盐和超声波；在日光下充能。不制作能量水。"
        )
    )

    private fun amblygonite() = mapOf(
        "fr" to GemDetails(
            "Elle cristallise dans les pegmatites granitiques riches en lithium et en phosphore, à la fin du refroidissement du magma. Elle y forme des masses blanches, parfois énormes, avec le spodumène, la lépidolite et la tourmaline.",
            "Système triclinique. Clivage parfait dans une direction, bon dans une autre. Dureté 5,5 à 6, densité 2,98 à 3,11, indices 1,578 à 1,612. Le lapidaire incline la table de quelques degrés par rapport au clivage.",
            "Brésil : Minas Gerais, principales pierres taillables jaunes. États-Unis : Maine et Californie. Namibie : Karibib. Allemagne : Saxe, lieu de la première description. France : Montebras, dans la Creuse, qui a donné son nom à la montebrasite.",
            "Liée au chakra du plexus solaire et au signe du Taureau. On la tient en main pour se détendre. Purification brève à l'eau claire, sans sel ni ultrasons ; rechargement à la lumière du jour. Pas d'élixir."
        ),
        "en" to GemDetails(
            "It crystallises in granitic pegmatites rich in lithium and phosphorus, at the end of the magma's cooling. There it forms white, sometimes huge masses with spodumene, lepidolite and tourmaline.",
            "Triclinic system. Perfect cleavage in one direction, good in another. Hardness 5.5 to 6, density 2.98 to 3.11, indices 1.578 to 1.612. The cutter tilts the table a few degrees from the cleavage.",
            "Brazil: Minas Gerais, most of the yellow cuttable stones. United States: Maine and California. Namibia: Karibib. Germany: Saxony, place of the first description. France: Montebras, in the Creuse, which gave montebrasite its name.",
            "Linked to the solar plexus chakra and to Taurus. Held in the hand to relax. Cleanse briefly with clear water, without salt or ultrasound; recharge in daylight. No elixir."
        ),
        "es" to GemDetails(
            "Cristaliza en pegmatitas graníticas ricas en litio y fósforo, al final del enfriamiento del magma. Allí forma masas blancas, a veces enormes, con la espodumena, la lepidolita y la turmalina.",
            "Sistema triclínico. Exfoliación perfecta en una dirección, buena en otra. Dureza de 5,5 a 6, densidad de 2,98 a 3,11, índices de 1,578 a 1,612. El lapidario inclina la tabla unos grados respecto a la exfoliación.",
            "Brasil: Minas Gerais, la mayoría de las piedras amarillas tallables. Estados Unidos: Maine y California. Namibia: Karibib. Alemania: Sajonia, lugar de la primera descripción. Francia: Montebras, en la Creuse, que dio nombre a la montebrasita.",
            "Vinculada al chakra del plexo solar y al signo de Tauro. Se sostiene en la mano para relajarse. Purificación breve con agua clara, sin sal ni ultrasonidos; recarga a la luz del día. Sin elixir."
        ),
        "it" to GemDetails(
            "Cristallizza nelle pegmatiti granitiche ricche di litio e fosforo, alla fine del raffreddamento del magma. Vi forma masse bianche, talvolta enormi, con spodumene, lepidolite e tormalina.",
            "Sistema triclino. Sfaldatura perfetta in una direzione, buona in un'altra. Durezza da 5,5 a 6, densità da 2,98 a 3,11, indici da 1,578 a 1,612. Il lapidario inclina la tavola di qualche grado rispetto alla sfaldatura.",
            "Brasile: Minas Gerais, la maggior parte delle pietre gialle tagliabili. Stati Uniti: Maine e California. Namibia: Karibib. Germania: Sassonia, luogo della prima descrizione. Francia: Montebras, nella Creuse, che ha dato il nome alla montebrasite.",
            "Legata al chakra del plesso solare e al segno del Toro. La si tiene in mano per rilassarsi. Purificazione breve con acqua limpida, senza sale né ultrasuoni; ricarica alla luce del giorno. Niente elisir."
        ),
        "de" to GemDetails(
            "Er kristallisiert in lithium- und phosphorreichen Granitpegmatiten am Ende der Abkühlung des Magmas. Dort bildet er weiße, manchmal riesige Massen, mit Spodumen, Lepidolith und Turmalin.",
            "Triklines System. Vollkommene Spaltbarkeit in einer, gute in einer anderen Richtung. Härte 5,5 bis 6, Dichte 2,98 bis 3,11, Brechungsindizes 1,578 bis 1,612. Der Schleifer neigt die Tafel einige Grad gegen die Spaltbarkeit.",
            "Brasilien: Minas Gerais, die meisten gelben schleifbaren Steine. USA: Maine und Kalifornien. Namibia: Karibib. Deutschland: Sachsen, Ort der Erstbeschreibung. Frankreich: Montebras, Creuse, das dem Montebrasit seinen Namen gab.",
            "Dem Solarplexuschakra und dem Stier zugeordnet. Man hält ihn zur Entspannung in der Hand. Kurz mit klarem Wasser reinigen, ohne Salz und Ultraschall; im Tageslicht aufladen. Kein Elixier."
        ),
        "pt" to GemDetails(
            "Cristaliza nos pegmatitos graníticos ricos em lítio e fósforo, no fim do arrefecimento do magma. Aí forma massas brancas, por vezes enormes, com a espodumena, a lepidolite e a turmalina.",
            "Sistema triclínico. Clivagem perfeita numa direção, boa noutra. Dureza de 5,5 a 6, densidade de 2,98 a 3,11, índices de 1,578 a 1,612. O lapidário inclina a mesa alguns graus em relação à clivagem.",
            "Brasil: Minas Gerais, a maioria das pedras amarelas lapidáveis. Estados Unidos: Maine e Califórnia. Namíbia: Karibib. Alemanha: Saxónia, local da primeira descrição. França: Montebras, na Creuse, que deu o nome à montebrasite.",
            "Ligada ao chakra do plexo solar e ao signo de Touro. Segura-se na mão para descontrair. Purificação breve com água limpa, sem sal nem ultrassons; recarga à luz do dia. Sem elixir."
        ),
        "ru" to GemDetails(
            "Он кристаллизуется в гранитных пегматитах, богатых литием и фосфором, в конце остывания магмы. Там он образует белые, порой огромные массы со сподуменом, лепидолитом и турмалином.",
            "Триклинная сингония. Совершенная спайность в одном направлении, хорошая в другом. Твёрдость 5,5–6, плотность 2,98–3,11, показатели 1,578–1,612. Огранщик наклоняет площадку на несколько градусов к спайности.",
            "Бразилия: Минас-Жерайс, большинство жёлтых камней для огранки. США: Мэн и Калифорния. Намибия: Карибиб. Германия: Саксония, место первого описания. Франция: Монтебра в Крёзе, давший имя монтебразиту.",
            "Связан с чакрой солнечного сплетения и знаком Тельца. Его держат в руке, чтобы расслабиться. Недолгое очищение чистой водой, без соли и ультразвука; подзарядка при дневном свете. Эликсир не готовят."
        ),
        "nl" to GemDetails(
            "Hij kristalliseert in graniet-pegmatieten die rijk zijn aan lithium en fosfor, aan het einde van de afkoeling van het magma. Daar vormt hij witte, soms enorme massa's, met spodumeen, lepidoliet en toermalijn.",
            "Triklien stelsel. Volmaakte splijting in één richting, goede in een andere. Hardheid 5,5 tot 6, dichtheid 2,98 tot 3,11, indices 1,578 tot 1,612. De slijper kantelt de tafel enkele graden ten opzichte van de splijting.",
            "Brazilië: Minas Gerais, de meeste gele slijpbare stenen. Verenigde Staten: Maine en Californië. Namibië: Karibib. Duitsland: Saksen, plaats van de eerste beschrijving. Frankrijk: Montebras, in de Creuse, dat montebrasiet zijn naam gaf.",
            "Verbonden met het zonnevlechtchakra en met Stier. Men houdt hem in de hand om te ontspannen. Kort met helder water reinigen, zonder zout of ultrasoon; opladen in daglicht. Geen elixer."
        ),
        "zh" to GemDetails(
            "它在岩浆冷却末期结晶于富锂富磷的花岗伟晶岩中，与锂辉石、锂云母、电气石一起形成白色、有时巨大的块体。",
            "三斜晶系。一个方向完全解理，另一方向良好。硬度5.5至6，密度2.98至3.11，折射率1.578至1.612。切割师使台面与解理偏离数度。",
            "巴西：米纳斯吉拉斯，多数可切磨的黄色宝石。美国：缅因州和加利福尼亚州。纳米比亚：卡里比布。德国：萨克森，首次描述地。法国：克勒兹省蒙特布拉，羟磷锂铝石（montebrasite）因此得名。",
            "与太阳轮及金牛座相关。人们将它握在手中以放松。用清水短暂净化，不用盐和超声波；在日光下充能。不制作能量水。"
        )
    )

    private fun herderite() = mapOf(
        "fr" to GemDetails(
            "Elle apparaît dans les cavités de pegmatites granitiques, quand des fluides tardifs attaquent le béryl et libèrent son béryllium. Celui-ci se combine au calcium et au phosphore pour former de nouveaux cristaux, souvent posés sur le quartz ou l'albite.",
            "Système monoclinique, cristaux trapus à l'aspect parfois hexagonal, souvent maclés en « queue de poisson ». Clivage imparfait, dureté 5 à 5,5, densité 2,95 à 3,02, indices 1,587 à 1,627.",
            "Brésil : Minas Gerais, cristaux de qualité gemme, parfois grands. Pakistan : pegmatites du nord. Namibie : Erongo. États-Unis : Maine, notamment le mont Apatite. Allemagne : Saxe, lieu de la première description.",
            "Liée à la couronne et au troisième œil, et au signe du Bélier. On la pose près de soi pour méditer. Purification brève à l'eau claire, sans sel ni acide ; rechargement à la lumière du jour. Pas d'élixir : elle contient du béryllium."
        ),
        "en" to GemDetails(
            "It appears in cavities of granitic pegmatites when late fluids attack beryl and free its beryllium. This combines with calcium and phosphorus to form new crystals, often resting on quartz or albite.",
            "Monoclinic system, stubby crystals that sometimes look hexagonal, often “fishtail” twinned. Imperfect cleavage, hardness 5 to 5.5, density 2.95 to 3.02, indices 1.587 to 1.627.",
            "Brazil: Minas Gerais, gem-quality, sometimes large crystals. Pakistan: northern pegmatites. Namibia: Erongo. United States: Maine, notably Mount Apatite. Germany: Saxony, place of the first description.",
            "Linked to the crown and third eye chakras and to Aries. Placed nearby for meditation. Cleanse briefly with clear water, without salt or acid; recharge in daylight. No elixir: it contains beryllium."
        ),
        "es" to GemDetails(
            "Aparece en las cavidades de pegmatitas graníticas, cuando fluidos tardíos atacan el berilo y liberan su berilio. Este se combina con el calcio y el fósforo para formar nuevos cristales, a menudo posados sobre cuarzo o albita.",
            "Sistema monoclínico, cristales achaparrados de aspecto a veces hexagonal, a menudo maclados en «cola de pez». Exfoliación imperfecta, dureza de 5 a 5,5, densidad de 2,95 a 3,02, índices de 1,587 a 1,627.",
            "Brasil: Minas Gerais, cristales de calidad gema, a veces grandes. Pakistán: pegmatitas del norte. Namibia: Erongo. Estados Unidos: Maine, sobre todo el monte Apatite. Alemania: Sajonia, lugar de la primera descripción.",
            "Vinculada a los chakras de la corona y del tercer ojo y al signo de Aries. Se coloca cerca para meditar. Purificación breve con agua clara, sin sal ni ácido; recarga a la luz del día. Sin elixir: contiene berilio."
        ),
        "it" to GemDetails(
            "Compare nelle cavità di pegmatiti granitiche, quando fluidi tardivi attaccano il berillo e ne liberano il berillio. Questo si combina con calcio e fosforo e forma nuovi cristalli, spesso posati su quarzo o albite.",
            "Sistema monoclino, cristalli tozzi dall'aspetto talvolta esagonale, spesso geminati a «coda di pesce». Sfaldatura imperfetta, durezza da 5 a 5,5, densità da 2,95 a 3,02, indici da 1,587 a 1,627.",
            "Brasile: Minas Gerais, cristalli di qualità gemma, talvolta grandi. Pakistan: pegmatiti del nord. Namibia: Erongo. Stati Uniti: Maine, in particolare il monte Apatite. Germania: Sassonia, luogo della prima descrizione.",
            "Legata ai chakra della corona e del terzo occhio e al segno dell'Ariete. La si posa vicino per meditare. Purificazione breve con acqua limpida, senza sale né acido; ricarica alla luce del giorno. Niente elisir: contiene berillio."
        ),
        "de" to GemDetails(
            "Er erscheint in Hohlräumen von Granitpegmatiten, wenn späte Fluide Beryll angreifen und dessen Beryllium freisetzen. Dieses verbindet sich mit Kalzium und Phosphor zu neuen Kristallen, oft auf Quarz oder Albit.",
            "Monoklines System, gedrungene, manchmal hexagonal wirkende Kristalle, oft als „Fischschwanz“ verzwillingt. Unvollkommene Spaltbarkeit, Härte 5 bis 5,5, Dichte 2,95 bis 3,02, Brechungsindizes 1,587 bis 1,627.",
            "Brasilien: Minas Gerais, Kristalle in Edelsteinqualität, manchmal groß. Pakistan: Pegmatite im Norden. Namibia: Erongo. USA: Maine, besonders Mount Apatite. Deutschland: Sachsen, Ort der Erstbeschreibung.",
            "Dem Kronenchakra, dem dritten Auge und dem Widder zugeordnet. Man legt ihn zum Meditieren in die Nähe. Kurz mit klarem Wasser reinigen, ohne Salz und Säure; im Tageslicht aufladen. Kein Elixier: Er enthält Beryllium."
        ),
        "pt" to GemDetails(
            "Surge nas cavidades de pegmatitos graníticos, quando fluidos tardios atacam o berilo e libertam o seu berílio. Este combina-se com o cálcio e o fósforo para formar novos cristais, muitas vezes pousados sobre quartzo ou albite.",
            "Sistema monoclínico, cristais atarracados de aspeto por vezes hexagonal, muitas vezes maclados em «cauda de peixe». Clivagem imperfeita, dureza de 5 a 5,5, densidade de 2,95 a 3,02, índices de 1,587 a 1,627.",
            "Brasil: Minas Gerais, cristais de qualidade gema, por vezes grandes. Paquistão: pegmatitos do norte. Namíbia: Erongo. Estados Unidos: Maine, em especial o monte Apatite. Alemanha: Saxónia, local da primeira descrição.",
            "Ligada aos chakras da coroa e do terceiro olho e ao signo de Carneiro. Coloca-se por perto para meditar. Purificação breve com água limpa, sem sal nem ácido; recarga à luz do dia. Sem elixir: contém berílio."
        ),
        "ru" to GemDetails(
            "Он появляется в полостях гранитных пегматитов, когда поздние флюиды разъедают берилл и высвобождают бериллий. Тот соединяется с кальцием и фосфором в новые кристаллы, часто сидящие на кварце или альбите.",
            "Моноклинная сингония, короткие кристаллы, иногда похожие на шестигранные, часто двойники «рыбий хвост». Спайность несовершенная, твёрдость 5–5,5, плотность 2,95–3,02, показатели 1,587–1,627.",
            "Бразилия: Минас-Жерайс, кристаллы ювелирного качества, порой крупные. Пакистан: северные пегматиты. Намибия: Эронго. США: Мэн, в частности гора Апатит. Германия: Саксония, место первого описания.",
            "Связан с коронной чакрой, третьим глазом и знаком Овна. Его кладут рядом для медитации. Недолгое очищение чистой водой, без соли и кислоты; подзарядка при дневном свете. Эликсир не готовят: в нём есть бериллий."
        ),
        "nl" to GemDetails(
            "Hij verschijnt in holten van graniet-pegmatieten wanneer late vloeistoffen beril aantasten en het beryllium vrijmaken. Dat verbindt zich met calcium en fosfor tot nieuwe kristallen, vaak op kwarts of albiet.",
            "Monoklien stelsel, gedrongen kristallen die soms hexagonaal lijken, vaak als ‘vissenstaart’ vertweelingd. Onvolmaakte splijting, hardheid 5 tot 5,5, dichtheid 2,95 tot 3,02, indices 1,587 tot 1,627.",
            "Brazilië: Minas Gerais, kristallen van edelsteenkwaliteit, soms groot. Pakistan: pegmatieten in het noorden. Namibië: Erongo. Verenigde Staten: Maine, vooral Mount Apatite. Duitsland: Saksen, plaats van de eerste beschrijving.",
            "Verbonden met het kruinchakra, het derde oog en Ram. Men legt hem in de buurt om te mediteren. Kort met helder water reinigen, zonder zout of zuur; opladen in daglicht. Geen elixer: hij bevat beryllium."
        ),
        "zh" to GemDetails(
            "它出现在花岗伟晶岩的晶洞中：晚期流体侵蚀绿柱石并释放出铍，铍与钙、磷结合生成新晶体，常附着于石英或钠长石上。",
            "单斜晶系，短粗晶体，有时貌似六方，常成“鱼尾”双晶。解理不完全，硬度5至5.5，密度2.95至3.02，折射率1.587至1.627。",
            "巴西：米纳斯吉拉斯，宝石级晶体，有时较大。巴基斯坦：北部伟晶岩。纳米比亚：埃龙戈。美国：缅因州，尤其是阿帕泰特山。德国：萨克森，首次描述地。",
            "与顶轮、眉心轮及白羊座相关。冥想时置于身旁。用清水短暂净化，不用盐和酸；在日光下充能。不制作能量水：它含有铍。"
        )
    )

    private fun pollucite() = mapOf(
        "fr" to GemDetails(
            "Elle cristallise dans les pegmatites les plus évoluées, là où le césium s'est concentré jusqu'au bout. Elle y côtoie la lépidolite, le spodumène, la tourmaline elbaïte et la pétalite. La plupart du temps, elle forme des masses blanches sans forme cristalline.",
            "Système cubique, mais les cristaux sont rares. Aucun clivage, cassure conchoïdale, dureté 6,5 à 7, densité 2,85 à 2,94, indice 1,517 à 1,528. Elle appartient à la famille des zéolites, comme l'analcime.",
            "Afghanistan : Nouristan, et Pakistan : principales pierres taillables actuelles. États-Unis : Maine et Connecticut. Italie : île d'Elbe, localité d'origine. Canada : lac Bernic, au Manitoba, immense réserve de césium.",
            "Liée au chakra de la couronne et au signe des Gémeaux, en écho à Castor et Pollux. Elle se porte en pendentif. Purification à l'eau claire, sans sel ni ultrasons ; rechargement à la lumière du jour. Pas d'élixir."
        ),
        "en" to GemDetails(
            "It crystallises in the most evolved pegmatites, where caesium became concentrated to the very end. There it sits beside lepidolite, spodumene, elbaite tourmaline and petalite. Most of the time it forms white masses with no crystal shape.",
            "Cubic system, but crystals are rare. No cleavage, conchoidal fracture, hardness 6.5 to 7, density 2.85 to 2.94, index 1.517 to 1.528. It belongs to the zeolite family, like analcime.",
            "Afghanistan: Nuristan, and Pakistan: most cuttable stones today. United States: Maine and Connecticut. Italy: island of Elba, original locality. Canada: Bernic Lake, Manitoba, a huge caesium reserve.",
            "Linked to the crown chakra and to Gemini, echoing Castor and Pollux. Worn as a pendant. Cleanse with clear water, without salt or ultrasound; recharge in daylight. No elixir."
        ),
        "es" to GemDetails(
            "Cristaliza en las pegmatitas más evolucionadas, donde el cesio se concentró hasta el final. Allí convive con la lepidolita, la espodumena, la turmalina elbaíta y la petalita. Casi siempre forma masas blancas sin forma cristalina.",
            "Sistema cúbico, pero los cristales son raros. Sin exfoliación, fractura concoidea, dureza de 6,5 a 7, densidad de 2,85 a 2,94, índice de 1,517 a 1,528. Pertenece a la familia de las zeolitas, como la analcima.",
            "Afganistán: Nuristán, y Pakistán: la mayoría de las piedras tallables actuales. Estados Unidos: Maine y Connecticut. Italia: isla de Elba, localidad de origen. Canadá: lago Bernic, en Manitoba, inmensa reserva de cesio.",
            "Vinculada al chakra de la corona y al signo de Géminis, en eco a Cástor y Pólux. Se lleva en colgante. Purificación con agua clara, sin sal ni ultrasonidos; recarga a la luz del día. Sin elixir."
        ),
        "it" to GemDetails(
            "Cristallizza nelle pegmatiti più evolute, dove il cesio si è concentrato fino all'ultimo. Vi affianca la lepidolite, lo spodumene, la tormalina elbaite e la petalite. Il più delle volte forma masse bianche senza forma cristallina.",
            "Sistema cubico, ma i cristalli sono rari. Nessuna sfaldatura, frattura concoide, durezza da 6,5 a 7, densità da 2,85 a 2,94, indice da 1,517 a 1,528. Appartiene alla famiglia delle zeoliti, come l'analcime.",
            "Afghanistan: Nuristan, e Pakistan: la maggior parte delle pietre tagliabili attuali. Stati Uniti: Maine e Connecticut. Italia: isola d'Elba, località d'origine. Canada: lago Bernic, nel Manitoba, immensa riserva di cesio.",
            "Legata al chakra della corona e al segno dei Gemelli, in eco a Castore e Polluce. Si porta come pendente. Purificazione con acqua limpida, senza sale né ultrasuoni; ricarica alla luce del giorno. Niente elisir."
        ),
        "de" to GemDetails(
            "Er kristallisiert in den am weitesten entwickelten Pegmatiten, in denen sich das Cäsium bis zuletzt angereichert hat. Dort liegt er neben Lepidolith, Spodumen, Elbait-Turmalin und Petalit. Meist bildet er weiße Massen ohne Kristallform.",
            "Kubisches System, doch Kristalle sind selten. Keine Spaltbarkeit, muscheliger Bruch, Härte 6,5 bis 7, Dichte 2,85 bis 2,94, Brechungsindex 1,517 bis 1,528. Er gehört wie Analcim zur Familie der Zeolithe.",
            "Afghanistan: Nuristan, und Pakistan: heute die meisten schleifbaren Steine. USA: Maine und Connecticut. Italien: Insel Elba, Typlokalität. Kanada: Bernic Lake, Manitoba, eine riesige Cäsiumreserve.",
            "Dem Kronenchakra und den Zwillingen zugeordnet, im Anklang an Castor und Pollux. Als Anhänger getragen. Reinigung mit klarem Wasser, ohne Salz und Ultraschall; Aufladen im Tageslicht. Kein Elixier."
        ),
        "pt" to GemDetails(
            "Cristaliza nos pegmatitos mais evoluídos, onde o césio se concentrou até ao fim. Aí convive com a lepidolite, a espodumena, a turmalina elbaíte e a petalite. Na maior parte das vezes forma massas brancas sem forma cristalina.",
            "Sistema cúbico, mas os cristais são raros. Sem clivagem, fratura concoidal, dureza de 6,5 a 7, densidade de 2,85 a 2,94, índice de 1,517 a 1,528. Pertence à família dos zeólitos, como a analcima.",
            "Afeganistão: Nuristão, e Paquistão: a maioria das pedras lapidáveis atuais. Estados Unidos: Maine e Connecticut. Itália: ilha de Elba, localidade de origem. Canadá: lago Bernic, em Manitoba, imensa reserva de césio.",
            "Ligada ao chakra da coroa e ao signo de Gémeos, em eco a Castor e Pólux. Usa-se em pendente. Purificação com água limpa, sem sal nem ultrassons; recarga à luz do dia. Sem elixir."
        ),
        "ru" to GemDetails(
            "Он кристаллизуется в самых развитых пегматитах, где цезий накапливался до самого конца. Там он соседствует с лепидолитом, сподуменом, турмалином эльбаитом и петалитом. Чаще всего образует белые массы без кристаллической формы.",
            "Кубическая сингония, но кристаллы редки. Спайности нет, излом раковистый, твёрдость 6,5–7, плотность 2,85–2,94, показатель 1,517–1,528. Относится к семейству цеолитов, как и анальцим.",
            "Афганистан: Нуристан, и Пакистан: большинство камней для огранки сегодня. США: Мэн и Коннектикут. Италия: остров Эльба, место открытия. Канада: озеро Берник, Манитоба, огромный запас цезия.",
            "Связан с коронной чакрой и знаком Близнецов — как эхо Кастора и Поллукса. Носят в кулоне. Очищение чистой водой, без соли и ультразвука; подзарядка при дневном свете. Эликсир не готовят."
        ),
        "nl" to GemDetails(
            "Hij kristalliseert in de verst ontwikkelde pegmatieten, waar cesium zich tot het laatst heeft opgehoopt. Daar ligt hij naast lepidoliet, spodumeen, elbaiet-toermalijn en petaliet. Meestal vormt hij witte massa's zonder kristalvorm.",
            "Kubisch stelsel, maar kristallen zijn zeldzaam. Geen splijting, schelpvormige breuk, hardheid 6,5 tot 7, dichtheid 2,85 tot 2,94, index 1,517 tot 1,528. Hij hoort bij de zeolieten, net als analciem.",
            "Afghanistan: Nuristan, en Pakistan: vandaag de meeste slijpbare stenen. Verenigde Staten: Maine en Connecticut. Italië: het eiland Elba, de typelokaliteit. Canada: Bernic Lake, Manitoba, een enorme cesiumreserve.",
            "Verbonden met het kruinchakra en met Tweelingen, als echo van Castor en Pollux. Gedragen als hanger. Reinigen met helder water, zonder zout of ultrasoon; opladen in daglicht. Geen elixer."
        ),
        "zh" to GemDetails(
            "它结晶于演化程度最高的伟晶岩中，铯在那里富集到最后阶段。它与锂云母、锂辉石、锂电气石和透锂长石相伴。多数情况下形成无晶形的白色块体。",
            "等轴晶系，但晶体罕见。无解理，贝壳状断口，硬度6.5至7，密度2.85至2.94，折射率1.517至1.528。它与方沸石同属沸石族。",
            "阿富汗努里斯坦及巴基斯坦：当今多数可切磨宝石。美国：缅因州和康涅狄格州。意大利：厄尔巴岛，原产地。加拿大：曼尼托巴省伯尼克湖，巨大的铯储量。",
            "与顶轮及双子座相关，呼应卡斯托耳与波吕克斯。可作吊坠。用清水净化，不用盐和超声波；在日光下充能。不制作能量水。"
        )
    )
}
