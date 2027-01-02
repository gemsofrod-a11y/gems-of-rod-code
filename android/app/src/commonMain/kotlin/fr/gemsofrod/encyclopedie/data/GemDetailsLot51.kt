package fr.gemsofrod.encyclopedie.data

/** Rubriques approfondies, lot 51 (nouvelles pierres v10.14, lot 2) : datolite, beryllonite, anglesite, triplite, natrolite. */
object GemDetailsLot51 {
    val data: Map<String, Map<String, GemDetails>> by lazy {
        mapOf(
            "datolite" to datolite(),
            "beryllonite" to beryllonite(),
            "anglesite" to anglesite(),
            "triplite" to triplite(),
            "natrolite" to natrolite()
        )
    }

    private fun datolite() = mapOf(
        "fr" to GemDetails(
            "Elle se dépose dans les cavités de laves anciennes, quand de l'eau chaude chargée de bore y circule. Elle y accompagne la prehnite, la calcite et les zéolites. À Dalnegorsk, elle vient de calcaires transformés par un granite.",
            "Système monoclinique, cristaux trapus à nombreuses faces. Aucun clivage, dureté 5 à 5,5, densité 2,90 à 3,00, indices 1,621 à 1,675, double réfraction 0,044. La flamme d'un essai la colore en vert, signe du bore.",
            "Russie : Dalnegorsk, grands cristaux verdâtres. États-Unis : Michigan pour les nodules, Massachusetts et New Jersey pour les cristaux. Mexique : Charcas. Norvège : Arendal, localité d'origine.",
            "Liée aux chakras du cœur et de la couronne, et au signe du Bélier. On la garde sur un bureau lors d'un travail de mémoire. Purification brève à l'eau claire, sans sel ; rechargement à la lumière du jour. Pas d'élixir."
        ),
        "en" to GemDetails(
            "It is deposited in cavities of ancient lavas when hot boron-bearing water flows through them. There it accompanies prehnite, calcite and zeolites. At Dalnegorsk it comes from limestones transformed by a granite.",
            "Monoclinic system, stubby many-faced crystals. No cleavage, hardness 5 to 5.5, density 2.90 to 3.00, indices 1.621 to 1.675, double refraction 0.044. It colours a test flame green, the sign of boron.",
            "Russia: Dalnegorsk, large greenish crystals. United States: Michigan for nodules, Massachusetts and New Jersey for crystals. Mexico: Charcas. Norway: Arendal, original locality.",
            "Linked to the heart and crown chakras and to Aries. Kept on a desk during memory work. Cleanse briefly with clear water, without salt; recharge in daylight. No elixir."
        ),
        "es" to GemDetails(
            "Se deposita en las cavidades de lavas antiguas cuando circula por ellas agua caliente cargada de boro. Allí acompaña a la prehnita, la calcita y las zeolitas. En Dalnegorsk procede de calizas transformadas por un granito.",
            "Sistema monoclínico, cristales achaparrados de muchas caras. Sin exfoliación, dureza de 5 a 5,5, densidad de 2,90 a 3,00, índices de 1,621 a 1,675, doble refracción 0,044. Tiñe de verde la llama de ensayo, señal del boro.",
            "Rusia: Dalnegorsk, grandes cristales verdosos. Estados Unidos: Míchigan para los nódulos, Massachusetts y Nueva Jersey para los cristales. México: Charcas. Noruega: Arendal, localidad de origen.",
            "Vinculada a los chakras del corazón y de la corona y al signo de Aries. Se guarda en el escritorio durante un trabajo de memoria. Purificación breve con agua clara, sin sal; recarga a la luz del día. Sin elixir."
        ),
        "it" to GemDetails(
            "Si deposita nelle cavità di lave antiche, quando vi circola acqua calda carica di boro. Vi accompagna la prehnite, la calcite e le zeoliti. A Dalnegorsk proviene da calcari trasformati da un granito.",
            "Sistema monoclino, cristalli tozzi a molte facce. Nessuna sfaldatura, durezza da 5 a 5,5, densità da 2,90 a 3,00, indici da 1,621 a 1,675, doppia rifrazione 0,044. Colora di verde la fiamma di prova, segno del boro.",
            "Russia: Dalnegorsk, grandi cristalli verdastri. Stati Uniti: Michigan per i noduli, Massachusetts e New Jersey per i cristalli. Messico: Charcas. Norvegia: Arendal, località d'origine.",
            "Legata ai chakra del cuore e della corona e al segno dell'Ariete. La si tiene sulla scrivania durante un lavoro di memoria. Purificazione breve con acqua limpida, senza sale; ricarica alla luce del giorno. Niente elisir."
        ),
        "de" to GemDetails(
            "Er setzt sich in Hohlräumen alter Laven ab, wenn heißes borhaltiges Wasser hindurchströmt. Dort begleitet er Prehnit, Calcit und Zeolithe. In Dalnegorsk stammt er aus Kalksteinen, die ein Granit umgewandelt hat.",
            "Monoklines System, gedrungene, flächenreiche Kristalle. Keine Spaltbarkeit, Härte 5 bis 5,5, Dichte 2,90 bis 3,00, Brechungsindizes 1,621 bis 1,675, Doppelbrechung 0,044. Er färbt eine Prüfflamme grün, das Zeichen von Bor.",
            "Russland: Dalnegorsk, große grünliche Kristalle. USA: Michigan für Knollen, Massachusetts und New Jersey für Kristalle. Mexiko: Charcas. Norwegen: Arendal, Typlokalität.",
            "Dem Herz- und dem Kronenchakra sowie dem Widder zugeordnet. Man legt ihn bei Gedächtnisarbeit auf den Schreibtisch. Kurz mit klarem Wasser reinigen, ohne Salz; im Tageslicht aufladen. Kein Elixier."
        ),
        "pt" to GemDetails(
            "Deposita-se nas cavidades de lavas antigas, quando aí circula água quente carregada de boro. Acompanha a prehnite, a calcite e os zeólitos. Em Dalnegorsk vem de calcários transformados por um granito.",
            "Sistema monoclínico, cristais atarracados de muitas faces. Sem clivagem, dureza de 5 a 5,5, densidade de 2,90 a 3,00, índices de 1,621 a 1,675, dupla refração 0,044. Cora de verde a chama de ensaio, sinal do boro.",
            "Rússia: Dalnegorsk, grandes cristais esverdeados. Estados Unidos: Michigan para os nódulos, Massachusetts e Nova Jérsia para os cristais. México: Charcas. Noruega: Arendal, localidade de origem.",
            "Ligada aos chakras do coração e da coroa e ao signo de Carneiro. Guarda-se na secretária durante um trabalho de memória. Purificação breve com água limpa, sem sal; recarga à luz do dia. Sem elixir."
        ),
        "ru" to GemDetails(
            "Он отлагается в пустотах древних лав, когда по ним движется горячая вода с бором. Там он сопровождает пренит, кальцит и цеолиты. В Дальнегорске он происходит из известняков, преобразованных гранитом.",
            "Моноклинная сингония, короткие многогранные кристаллы. Спайности нет, твёрдость 5–5,5, плотность 2,90–3,00, показатели 1,621–1,675, двупреломление 0,044. Окрашивает пламя в зелёный — признак бора.",
            "Россия: Дальнегорск, крупные зеленоватые кристаллы. США: Мичиган — желваки, Массачусетс и Нью-Джерси — кристаллы. Мексика: Чаркас. Норвегия: Арендал, место открытия.",
            "Связан с сердечной и коронной чакрами и знаком Овна. Его держат на столе, когда тренируют память. Недолгое очищение чистой водой, без соли; подзарядка при дневном свете. Эликсир не готовят."
        ),
        "nl" to GemDetails(
            "Hij zet zich af in holten van oude lava's wanneer heet boorhoudend water erdoor stroomt. Daar vergezelt hij prehniet, calciet en zeolieten. In Dalnegorsk komt hij uit kalksteen die door een graniet is omgezet.",
            "Monoklien stelsel, gedrongen kristallen met veel vlakken. Geen splijting, hardheid 5 tot 5,5, dichtheid 2,90 tot 3,00, indices 1,621 tot 1,675, dubbelbreking 0,044. Hij kleurt een testvlam groen, het teken van boor.",
            "Rusland: Dalnegorsk, grote groenachtige kristallen. Verenigde Staten: Michigan voor knollen, Massachusetts en New Jersey voor kristallen. Mexico: Charcas. Noorwegen: Arendal, de typelokaliteit.",
            "Verbonden met het hart- en het kruinchakra en met Ram. Men legt hem op het bureau bij geheugenwerk. Kort met helder water reinigen, zonder zout; opladen in daglicht. Geen elixer."
        ),
        "zh" to GemDetails(
            "含硼热水在古老熔岩的空洞中流动时沉积而成，与葡萄石、方解石和沸石相伴。在达利涅戈尔斯克，它来自被花岗岩改造的石灰岩。",
            "单斜晶系，多面的短粗晶体。无解理，硬度5至5.5，密度2.90至3.00，折射率1.621至1.675，双折射0.044。它使试验火焰呈绿色，这是硼的标志。",
            "俄罗斯：达利涅戈尔斯克，大颗淡绿晶体。美国：密歇根州产结核，马萨诸塞州和新泽西州产晶体。墨西哥：查尔卡斯。挪威：阿伦达尔，原产地。",
            "与心轮、顶轮及白羊座相关。做记忆工作时置于书桌上。用清水短暂净化，不用盐；在日光下充能。不制作能量水。"
        )
    )

    private fun beryllonite() = mapOf(
        "fr" to GemDetails(
            "Elle cristallise tardivement dans des pegmatites granitiques riches en phosphore et en sodium, quand le béryl est attaqué par les derniers fluides. On la trouve avec la tourmaline, l'albite et la herdérite.",
            "Système monoclinique, cristaux en tablettes striées, souvent maclés en fausse étoile à six pointes. Clivage parfait dans une direction, bon dans une autre. Dureté 5,5 à 6, densité 2,80 à 2,87, indices 1,552 à 1,562.",
            "États-Unis : Stoneham et Newry, dans le Maine. Afghanistan : Paprok, grands cristaux blancs striés. Brésil : Minas Gerais. Les pierres taillées de plus de cinq carats sont rares.",
            "Liée au chakra de la couronne et au signe des Poissons. On la pose près de soi pour méditer. Purification brève à l'eau claire, sans sel, acide ni ultrasons ; rechargement à la lumière du jour. Pas d'élixir : elle contient du béryllium."
        ),
        "en" to GemDetails(
            "It crystallises late in granitic pegmatites rich in phosphorus and sodium, when beryl is attacked by the last fluids. It is found with tourmaline, albite and herderite.",
            "Monoclinic system, striated tabular crystals, often twinned as false six-pointed stars. Perfect cleavage in one direction, good in another. Hardness 5.5 to 6, density 2.80 to 2.87, indices 1.552 to 1.562.",
            "United States: Stoneham and Newry, Maine. Afghanistan: Paprok, large striated white crystals. Brazil: Minas Gerais. Cut stones over five carats are rare.",
            "Linked to the crown chakra and to Pisces. Placed nearby for meditation. Cleanse briefly with clear water, without salt, acid or ultrasound; recharge in daylight. No elixir: it contains beryllium."
        ),
        "es" to GemDetails(
            "Cristaliza tardíamente en pegmatitas graníticas ricas en fósforo y sodio, cuando los últimos fluidos atacan el berilo. Se encuentra con la turmalina, la albita y la herderita.",
            "Sistema monoclínico, cristales tabulares estriados, a menudo maclados en falsa estrella de seis puntas. Exfoliación perfecta en una dirección, buena en otra. Dureza de 5,5 a 6, densidad de 2,80 a 2,87, índices de 1,552 a 1,562.",
            "Estados Unidos: Stoneham y Newry, en Maine. Afganistán: Paprok, grandes cristales blancos estriados. Brasil: Minas Gerais. Las piedras talladas de más de cinco quilates son raras.",
            "Vinculada al chakra de la corona y al signo de Piscis. Se coloca cerca para meditar. Purificación breve con agua clara, sin sal, ácido ni ultrasonidos; recarga a la luz del día. Sin elixir: contiene berilio."
        ),
        "it" to GemDetails(
            "Cristallizza tardi in pegmatiti granitiche ricche di fosforo e sodio, quando il berillo è attaccato dagli ultimi fluidi. La si trova con la tormalina, l'albite e l'herderite.",
            "Sistema monoclino, cristalli tabulari striati, spesso geminati in falsa stella a sei punte. Sfaldatura perfetta in una direzione, buona in un'altra. Durezza da 5,5 a 6, densità da 2,80 a 2,87, indici da 1,552 a 1,562.",
            "Stati Uniti: Stoneham e Newry, nel Maine. Afghanistan: Paprok, grandi cristalli bianchi striati. Brasile: Minas Gerais. Le pietre tagliate oltre i cinque carati sono rare.",
            "Legata al chakra della corona e al segno dei Pesci. La si posa vicino per meditare. Purificazione breve con acqua limpida, senza sale, acido né ultrasuoni; ricarica alla luce del giorno. Niente elisir: contiene berillio."
        ),
        "de" to GemDetails(
            "Er kristallisiert spät in phosphor- und natriumreichen Granitpegmatiten, wenn die letzten Fluide den Beryll angreifen. Man findet ihn mit Turmalin, Albit und Herderit.",
            "Monoklines System, gestreifte tafelige Kristalle, oft zu falschen sechsstrahligen Sternen verzwillingt. Vollkommene Spaltbarkeit in einer, gute in einer anderen Richtung. Härte 5,5 bis 6, Dichte 2,80 bis 2,87, Brechungsindizes 1,552 bis 1,562.",
            "USA: Stoneham und Newry, Maine. Afghanistan: Paprok, große gestreifte weiße Kristalle. Brasilien: Minas Gerais. Geschliffene Steine über fünf Karat sind selten.",
            "Dem Kronenchakra und den Fischen zugeordnet. Man legt ihn zum Meditieren in die Nähe. Kurz mit klarem Wasser reinigen, ohne Salz, Säure und Ultraschall; im Tageslicht aufladen. Kein Elixier: Er enthält Beryllium."
        ),
        "pt" to GemDetails(
            "Cristaliza tardiamente em pegmatitos graníticos ricos em fósforo e sódio, quando os últimos fluidos atacam o berilo. Encontra-se com a turmalina, a albite e a herderite.",
            "Sistema monoclínico, cristais tabulares estriados, muitas vezes maclados em falsa estrela de seis pontas. Clivagem perfeita numa direção, boa noutra. Dureza de 5,5 a 6, densidade de 2,80 a 2,87, índices de 1,552 a 1,562.",
            "Estados Unidos: Stoneham e Newry, no Maine. Afeganistão: Paprok, grandes cristais brancos estriados. Brasil: Minas Gerais. As pedras lapidadas com mais de cinco quilates são raras.",
            "Ligada ao chakra da coroa e ao signo de Peixes. Coloca-se por perto para meditar. Purificação breve com água limpa, sem sal, ácido nem ultrassons; recarga à luz do dia. Sem elixir: contém berílio."
        ),
        "ru" to GemDetails(
            "Он поздно кристаллизуется в гранитных пегматитах, богатых фосфором и натрием, когда последние флюиды разъедают берилл. Его находят с турмалином, альбитом и гердеритом.",
            "Моноклинная сингония, штрихованные таблитчатые кристаллы, часто двойники в виде ложной шестилучевой звезды. Совершенная спайность в одном направлении, хорошая в другом. Твёрдость 5,5–6, плотность 2,80–2,87, показатели 1,552–1,562.",
            "США: Стонем и Ньюри, штат Мэн. Афганистан: Папрок, крупные белые штрихованные кристаллы. Бразилия: Минас-Жерайс. Огранённые камни тяжелее пяти карат редки.",
            "Связан с коронной чакрой и знаком Рыб. Его кладут рядом для медитации. Недолгое очищение чистой водой, без соли, кислоты и ультразвука; подзарядка при дневном свете. Эликсир не готовят: в нём есть бериллий."
        ),
        "nl" to GemDetails(
            "Hij kristalliseert laat in graniet-pegmatieten die rijk zijn aan fosfor en natrium, wanneer de laatste vloeistoffen beril aantasten. Men vindt hem met toermalijn, albiet en herderiet.",
            "Monoklien stelsel, gestreepte tafelvormige kristallen, vaak vertweelingd tot valse zespuntige sterren. Volmaakte splijting in één richting, goede in een andere. Hardheid 5,5 tot 6, dichtheid 2,80 tot 2,87, indices 1,552 tot 1,562.",
            "Verenigde Staten: Stoneham en Newry, Maine. Afghanistan: Paprok, grote gestreepte witte kristallen. Brazilië: Minas Gerais. Geslepen stenen boven vijf karaat zijn zeldzaam.",
            "Verbonden met het kruinchakra en met Vissen. Men legt hem in de buurt om te mediteren. Kort met helder water reinigen, zonder zout, zuur of ultrasoon; opladen in daglicht. Geen elixer: hij bevat beryllium."
        ),
        "zh" to GemDetails(
            "它在富磷富钠的花岗伟晶岩中较晚结晶，此时最后的流体侵蚀绿柱石。它与电气石、钠长石和磷铍钙石共生。",
            "单斜晶系，带条纹的板状晶体，常成假六角星形双晶。一个方向完全解理，另一方向良好。硬度5.5至6，密度2.80至2.87，折射率1.552至1.562。",
            "美国：缅因州斯托纳姆和纽里。阿富汗：帕普罗克，带条纹的大颗白色晶体。巴西：米纳斯吉拉斯。五克拉以上的刻面宝石稀少。",
            "与顶轮及双鱼座相关。冥想时置于身旁。用清水短暂净化，不用盐、酸和超声波；在日光下充能。不制作能量水：它含有铍。"
        )
    )

    private fun anglesite() = mapOf(
        "fr" to GemDetails(
            "Elle naît dans la partie oxydée des gisements de plomb : l'eau et l'oxygène changent la galène, sulfure de plomb, en sulfate. Souvent, elle se transforme ensuite en cérusite. Les beaux cristaux occupent de petites cavités au cœur de la galène.",
            "Système orthorhombique, même structure que la barytine. Clivage bon, dureté 2,5 à 3,5, densité 6,30 à 6,39, indices 1,877 à 1,894, dispersion 0,044. Le polissage demande peu de pression et beaucoup de patience.",
            "Maroc : Touissit, cristaux jaunes de grande taille. Namibie : Tsumeb, pierres incolores ou jaunes. Royaume-Uni : île d'Anglesey, localité d'origine. Ces sources ne produisent presque plus de pierres taillables.",
            "Liée au plexus solaire et à la couronne, et au signe du Verseau. Elle se contemple sous vitrine. Ni eau, ni sel, ni élixir : elle contient du plomb. Évitez la chaleur et le plein soleil ; purification à la fumée ou au son, puis lavez-vous les mains."
        ),
        "en" to GemDetails(
            "It is born in the oxidised part of lead deposits: water and oxygen turn galena, a lead sulphide, into sulphate. It often then changes into cerussite. Fine crystals occupy small cavities within the galena.",
            "Orthorhombic system, same structure as baryte. Good cleavage, hardness 2.5 to 3.5, density 6.30 to 6.39, indices 1.877 to 1.894, dispersion 0.044. Polishing calls for little pressure and much patience.",
            "Morocco: Touissit, large yellow crystals. Namibia: Tsumeb, colourless or yellow stones. United Kingdom: island of Anglesey, original locality. These sources now yield almost no cuttable stones.",
            "Linked to the solar plexus and crown chakras and to Aquarius. Admired in a display case. No water, salt or elixir: it contains lead. Avoid heat and full sun; cleanse with smoke or sound, then wash your hands."
        ),
        "es" to GemDetails(
            "Nace en la parte oxidada de los yacimientos de plomo: el agua y el oxígeno convierten la galena, sulfuro de plomo, en sulfato. A menudo se transforma después en cerusita. Los cristales bellos ocupan pequeñas cavidades dentro de la galena.",
            "Sistema ortorrómbico, misma estructura que la barita. Exfoliación buena, dureza de 2,5 a 3,5, densidad de 6,30 a 6,39, índices de 1,877 a 1,894, dispersión 0,044. El pulido exige poca presión y mucha paciencia.",
            "Marruecos: Touissit, cristales amarillos de gran tamaño. Namibia: Tsumeb, piedras incoloras o amarillas. Reino Unido: isla de Anglesey, localidad de origen. Estas fuentes ya casi no dan piedras tallables.",
            "Vinculada a los chakras del plexo solar y de la corona y al signo de Acuario. Se contempla en vitrina. Ni agua, ni sal, ni elixir: contiene plomo. Evite el calor y el pleno sol; purificación con humo o sonido, y luego lávese las manos."
        ),
        "it" to GemDetails(
            "Nasce nella parte ossidata dei giacimenti di piombo: acqua e ossigeno trasformano la galena, solfuro di piombo, in solfato. Spesso diventa poi cerussite. I bei cristalli occupano piccole cavità dentro la galena.",
            "Sistema ortorombico, stessa struttura della barite. Sfaldatura buona, durezza da 2,5 a 3,5, densità da 6,30 a 6,39, indici da 1,877 a 1,894, dispersione 0,044. La lucidatura richiede poca pressione e molta pazienza.",
            "Marocco: Touissit, grandi cristalli gialli. Namibia: Tsumeb, pietre incolori o gialle. Regno Unito: isola di Anglesey, località d'origine. Queste fonti non danno quasi più pietre tagliabili.",
            "Legata ai chakra del plesso solare e della corona e al segno dell'Acquario. Si contempla in vetrina. Né acqua, né sale, né elisir: contiene piombo. Evitate il calore e il pieno sole; purificazione con il fumo o il suono, poi lavatevi le mani."
        ),
        "de" to GemDetails(
            "Er entsteht im oxidierten Teil von Bleilagerstätten: Wasser und Sauerstoff verwandeln Bleiglanz, ein Bleisulfid, in Sulfat. Oft wird er danach zu Cerussit. Schöne Kristalle sitzen in kleinen Hohlräumen im Bleiglanz.",
            "Orthorhombisches System, gleiche Struktur wie Baryt. Gute Spaltbarkeit, Härte 2,5 bis 3,5, Dichte 6,30 bis 6,39, Brechungsindizes 1,877 bis 1,894, Dispersion 0,044. Das Polieren verlangt wenig Druck und viel Geduld.",
            "Marokko: Touissit, große gelbe Kristalle. Namibia: Tsumeb, farblose oder gelbe Steine. Vereinigtes Königreich: Insel Anglesey, Typlokalität. Diese Quellen liefern kaum noch schleifbare Steine.",
            "Dem Solarplexus- und dem Kronenchakra sowie dem Wassermann zugeordnet. Man bewundert ihn in der Vitrine. Kein Wasser, kein Salz, kein Elixier: Er enthält Blei. Hitze und volle Sonne meiden; mit Rauch oder Klang reinigen, danach Hände waschen."
        ),
        "pt" to GemDetails(
            "Nasce na parte oxidada dos jazigos de chumbo: a água e o oxigénio transformam a galena, sulfureto de chumbo, em sulfato. Muitas vezes transforma-se depois em cerussite. Os belos cristais ocupam pequenas cavidades no interior da galena.",
            "Sistema ortorrômbico, mesma estrutura da barite. Clivagem boa, dureza de 2,5 a 3,5, densidade de 6,30 a 6,39, índices de 1,877 a 1,894, dispersão 0,044. O polimento exige pouca pressão e muita paciência.",
            "Marrocos: Touissit, cristais amarelos de grande tamanho. Namíbia: Tsumeb, pedras incolores ou amarelas. Reino Unido: ilha de Anglesey, localidade de origem. Estas fontes já quase não dão pedras lapidáveis.",
            "Ligada aos chakras do plexo solar e da coroa e ao signo de Aquário. Contempla-se em vitrina. Nem água, nem sal, nem elixir: contém chumbo. Evite o calor e o sol pleno; purificação com fumo ou som, depois lave as mãos."
        ),
        "ru" to GemDetails(
            "Он рождается в окисленной части свинцовых месторождений: вода и кислород превращают галенит, сульфид свинца, в сульфат. Затем он часто переходит в церуссит. Красивые кристаллы сидят в мелких пустотах внутри галенита.",
            "Ромбическая сингония, структура как у барита. Спайность хорошая, твёрдость 2,5–3,5, плотность 6,30–6,39, показатели 1,877–1,894, дисперсия 0,044. Полировка требует малого нажима и большого терпения.",
            "Марокко: Туиссит, крупные жёлтые кристаллы. Намибия: Цумеб, бесцветные или жёлтые камни. Великобритания: остров Англси, место открытия. Эти источники почти не дают камней для огранки.",
            "Связан с солнечным сплетением, коронной чакрой и знаком Водолея. Им любуются в витрине. Ни воды, ни соли, ни эликсира: в нём свинец. Избегайте тепла и яркого солнца; очищение дымом или звуком, затем вымойте руки."
        ),
        "nl" to GemDetails(
            "Hij ontstaat in het geoxideerde deel van loodafzettingen: water en zuurstof veranderen galeniet, een loodsulfide, in sulfaat. Vaak wordt hij daarna cerussiet. Mooie kristallen zitten in kleine holten in het galeniet.",
            "Orthorombisch stelsel, dezelfde structuur als bariet. Goede splijting, hardheid 2,5 tot 3,5, dichtheid 6,30 tot 6,39, indices 1,877 tot 1,894, dispersie 0,044. Polijsten vraagt weinig druk en veel geduld.",
            "Marokko: Touissit, grote gele kristallen. Namibië: Tsumeb, kleurloze of gele stenen. Verenigd Koninkrijk: het eiland Anglesey, de typelokaliteit. Deze bronnen leveren bijna geen slijpbare stenen meer.",
            "Verbonden met het zonnevlecht- en het kruinchakra en met Waterman. Men bewondert hem in een vitrine. Geen water, zout of elixer: hij bevat lood. Vermijd warmte en volle zon; reinigen met rook of klank, was daarna de handen."
        ),
        "zh" to GemDetails(
            "它形成于铅矿床的氧化带：水和氧将方铅矿（硫化铅）变为硫酸盐。随后常转变为白铅矿。优质晶体生长于方铅矿内的小空洞中。",
            "斜方晶系，与重晶石结构相同。解理良好，硬度2.5至3.5，密度6.30至6.39，折射率1.877至1.894，色散0.044。抛光需压力小、耐心足。",
            "摩洛哥：图伊西特，大颗黄色晶体。纳米比亚：楚梅布，无色或黄色宝石。英国：安格尔西岛，原产地。这些产地如今几乎不再产出可切磨的宝石。",
            "与太阳轮、顶轮及水瓶座相关。宜在展柜中欣赏。不沾水、不用盐、不制能量水：它含铅。避免高温和烈日；用烟熏或声音净化，随后洗手。"
        )
    )

    private fun triplite() = mapOf(
        "fr" to GemDetails(
            "Elle se forme dans les pegmatites granitiques riches en phosphore, et dans certains filons d'étain très chauds. En surface, elle s'altère et se couvre d'oxydes noirs. Une teneur faible en fer donne les pierres les plus claires.",
            "Système monoclinique. Son nom grec, « triple », évoque ses trois clivages, dont un bon. Dureté 5 à 5,5, densité 3,50 à 3,94, indices 1,643 à 1,703. Pléochroïsme modéré : brun jaune et orangé.",
            "Pakistan : vallée de Shigar, au nord, seule source notable de pierres taillables. Namibie : Karibib. France : Chanteloube, en Limousin, lieu de la première description. Finlande : masses brunes de pegmatite.",
            "Liée au chakra sacré et au signe du Lion. On la choisit pour lancer un projet personnel. Purification brève à l'eau claire, sans sel, acide ni ultrasons ; rechargement à la lumière du jour. Pas d'élixir."
        ),
        "en" to GemDetails(
            "It forms in granitic pegmatites rich in phosphorus, and in some very hot tin veins. At the surface it alters and is coated with black oxides. A low iron content gives the lightest stones.",
            "Monoclinic system. Its Greek name, “triple”, refers to its three cleavages, one of them good. Hardness 5 to 5.5, density 3.50 to 3.94, indices 1.643 to 1.703. Moderate pleochroism: yellow-brown and orange.",
            "Pakistan: Shigar Valley in the north, the only notable source of cuttable stones. Namibia: Karibib. France: Chanteloube, Limousin, place of the first description. Finland: brown pegmatite masses.",
            "Linked to the sacral chakra and to Leo. Chosen to launch a personal project. Cleanse briefly with clear water, without salt, acid or ultrasound; recharge in daylight. No elixir."
        ),
        "es" to GemDetails(
            "Se forma en pegmatitas graníticas ricas en fósforo y en ciertos filones de estaño muy calientes. En superficie se altera y se cubre de óxidos negros. Un bajo contenido en hierro da las piedras más claras.",
            "Sistema monoclínico. Su nombre griego, «triple», evoca sus tres exfoliaciones, una de ellas buena. Dureza de 5 a 5,5, densidad de 3,50 a 3,94, índices de 1,643 a 1,703. Pleocroísmo moderado: pardo amarillento y anaranjado.",
            "Pakistán: valle de Shigar, en el norte, única fuente notable de piedras tallables. Namibia: Karibib. Francia: Chanteloube, en el Lemosín, lugar de la primera descripción. Finlandia: masas pardas de pegmatita.",
            "Vinculada al chakra sacro y al signo de Leo. Se elige para lanzar un proyecto personal. Purificación breve con agua clara, sin sal, ácido ni ultrasonidos; recarga a la luz del día. Sin elixir."
        ),
        "it" to GemDetails(
            "Si forma nelle pegmatiti granitiche ricche di fosforo e in certi filoni di stagno molto caldi. In superficie si altera e si copre di ossidi neri. Un basso tenore di ferro dà le pietre più chiare.",
            "Sistema monoclino. Il nome greco, «triplo», evoca le tre sfaldature, di cui una buona. Durezza da 5 a 5,5, densità da 3,50 a 3,94, indici da 1,643 a 1,703. Pleocroismo moderato: bruno giallo e aranciato.",
            "Pakistan: valle di Shigar, al nord, unica fonte notevole di pietre tagliabili. Namibia: Karibib. Francia: Chanteloube, nel Limosino, luogo della prima descrizione. Finlandia: masse brune di pegmatite.",
            "Legata al chakra sacrale e al segno del Leone. La si sceglie per avviare un progetto personale. Purificazione breve con acqua limpida, senza sale, acido né ultrasuoni; ricarica alla luce del giorno. Niente elisir."
        ),
        "de" to GemDetails(
            "Er bildet sich in phosphorreichen Granitpegmatiten und in manchen sehr heißen Zinngängen. An der Oberfläche verwittert er und überzieht sich mit schwarzen Oxiden. Wenig Eisen ergibt die hellsten Steine.",
            "Monoklines System. Sein griechischer Name, „dreifach“, verweist auf seine drei Spaltbarkeiten, davon eine gute. Härte 5 bis 5,5, Dichte 3,50 bis 3,94, Brechungsindizes 1,643 bis 1,703. Mäßiger Pleochroismus: gelbbraun und orange.",
            "Pakistan: Shigar-Tal im Norden, einzige nennenswerte Quelle schleifbarer Steine. Namibia: Karibib. Frankreich: Chanteloube, Limousin, Ort der Erstbeschreibung. Finnland: braune Pegmatitmassen.",
            "Dem Sakralchakra und dem Löwen zugeordnet. Man wählt ihn, um ein persönliches Vorhaben zu starten. Kurz mit klarem Wasser reinigen, ohne Salz, Säure und Ultraschall; im Tageslicht aufladen. Kein Elixier."
        ),
        "pt" to GemDetails(
            "Forma-se em pegmatitos graníticos ricos em fósforo e em certos filões de estanho muito quentes. À superfície altera-se e cobre-se de óxidos negros. Um baixo teor de ferro dá as pedras mais claras.",
            "Sistema monoclínico. O nome grego, «triplo», evoca as suas três clivagens, uma delas boa. Dureza de 5 a 5,5, densidade de 3,50 a 3,94, índices de 1,643 a 1,703. Pleocroísmo moderado: castanho-amarelado e alaranjado.",
            "Paquistão: vale de Shigar, no norte, única fonte notável de pedras lapidáveis. Namíbia: Karibib. França: Chanteloube, no Limousin, local da primeira descrição. Finlândia: massas castanhas de pegmatito.",
            "Ligada ao chakra sacro e ao signo de Leão. Escolhe-se para lançar um projeto pessoal. Purificação breve com água limpa, sem sal, ácido nem ultrassons; recarga à luz do dia. Sem elixir."
        ),
        "ru" to GemDetails(
            "Он образуется в гранитных пегматитах, богатых фосфором, и в некоторых очень горячих оловянных жилах. На поверхности изменяется и покрывается чёрными оксидами. Малое содержание железа даёт самые светлые камни.",
            "Моноклинная сингония. Греческое имя, «тройной», напоминает о трёх направлениях спайности, одно из которых хорошее. Твёрдость 5–5,5, плотность 3,50–3,94, показатели 1,643–1,703. Плеохроизм умеренный: жёлто-бурый и оранжевый.",
            "Пакистан: долина Шигар на севере, единственный заметный источник камней для огранки. Намибия: Карибиб. Франция: Шантелуб в Лимузене, место первого описания. Финляндия: бурые пегматитовые массы.",
            "Связан с сакральной чакрой и знаком Льва. Его выбирают, чтобы начать личный проект. Недолгое очищение чистой водой, без соли, кислоты и ультразвука; подзарядка при дневном свете. Эликсир не готовят."
        ),
        "nl" to GemDetails(
            "Hij vormt zich in fosforrijke graniet-pegmatieten en in sommige zeer hete tinaders. Aan het oppervlak verweert hij en krijgt hij een laag zwarte oxiden. Weinig ijzer geeft de lichtste stenen.",
            "Monoklien stelsel. De Griekse naam, ‘drievoudig’, verwijst naar zijn drie splijtingen, waarvan één goede. Hardheid 5 tot 5,5, dichtheid 3,50 tot 3,94, indices 1,643 tot 1,703. Matig pleochroïsme: geelbruin en oranje.",
            "Pakistan: Shigar-vallei in het noorden, de enige noemenswaardige bron van slijpbare stenen. Namibië: Karibib. Frankrijk: Chanteloube, Limousin, plaats van de eerste beschrijving. Finland: bruine pegmatietmassa's.",
            "Verbonden met het heiligbeenchakra en met Leeuw. Men kiest hem om een persoonlijk project te starten. Kort met helder water reinigen, zonder zout, zuur of ultrasoon; opladen in daglicht. Geen elixer."
        ),
        "zh" to GemDetails(
            "它形成于富磷的花岗伟晶岩以及某些高温锡矿脉中。在地表会风化并覆上黑色氧化物。含铁量低者颜色最浅。",
            "单斜晶系。希腊语名称意为“三重”，指其三组解理，其中一组良好。硬度5至5.5，密度3.50至3.94，折射率1.643至1.703。多色性中等：黄褐与橙色。",
            "巴基斯坦：北部希加尔谷，唯一值得一提的可切磨宝石产地。纳米比亚：卡里比布。法国：利穆赞的尚特卢布，首次描述地。芬兰：伟晶岩中的褐色块体。",
            "与脐轮及狮子座相关。人们选择它来开启个人计划。用清水短暂净化，不用盐、酸和超声波；在日光下充能。不制作能量水。"
        )
    )

    private fun natrolite() = mapOf(
        "fr" to GemDetails(
            "Elle se dépose à basse température dans les bulles et les fentes des laves refroidies. L'eau chaude y dissout la roche, puis abandonne le sodium, l'aluminium et la silice. Elle accompagne l'analcime, l'apophyllite et la calcite.",
            "Système orthorhombique, prismes presque carrés, longs et striés. Clivage parfait dans deux directions. Dureté 5 à 5,5, densité 2,20 à 2,26, indices 1,473 à 1,493. Chauffée, elle perd son eau et devient trouble.",
            "États-Unis : New Jersey et Montana, prismes taillables. Allemagne : Hohentwiel, masses jaunes rubanées, lieu de la première description. Inde : région de Pune. Russie : péninsule de Kola, grands cristaux.",
            "Liée au chakra de la couronne et au signe de la Vierge. On la pose près du lieu de méditation. Purification brève à l'eau claire, sans sel ni acide. Évitez la chaleur et le soleil direct : elle perdrait son eau. Pas d'élixir."
        ),
        "en" to GemDetails(
            "It is deposited at low temperature in the bubbles and cracks of cooled lavas. Hot water dissolves the rock there, then leaves behind sodium, aluminium and silica. It accompanies analcime, apophyllite and calcite.",
            "Orthorhombic system, long, striated, almost square prisms. Perfect cleavage in two directions. Hardness 5 to 5.5, density 2.20 to 2.26, indices 1.473 to 1.493. Heated, it loses its water and turns cloudy.",
            "United States: New Jersey and Montana, cuttable prisms. Germany: Hohentwiel, banded yellow masses, place of the first description. India: Pune region. Russia: Kola Peninsula, large crystals.",
            "Linked to the crown chakra and to Virgo. Placed near the meditation spot. Cleanse briefly with clear water, without salt or acid. Avoid heat and direct sun: it would lose its water. No elixir."
        ),
        "es" to GemDetails(
            "Se deposita a baja temperatura en las burbujas y grietas de lavas enfriadas. El agua caliente disuelve allí la roca y luego deja el sodio, el aluminio y la sílice. Acompaña a la analcima, la apofilita y la calcita.",
            "Sistema ortorrómbico, prismas casi cuadrados, largos y estriados. Exfoliación perfecta en dos direcciones. Dureza de 5 a 5,5, densidad de 2,20 a 2,26, índices de 1,473 a 1,493. Calentada, pierde su agua y se enturbia.",
            "Estados Unidos: Nueva Jersey y Montana, prismas tallables. Alemania: Hohentwiel, masas amarillas bandeadas, lugar de la primera descripción. India: región de Pune. Rusia: península de Kola, grandes cristales.",
            "Vinculada al chakra de la corona y al signo de Virgo. Se coloca cerca del lugar de meditación. Purificación breve con agua clara, sin sal ni ácido. Evite el calor y el sol directo: perdería su agua. Sin elixir."
        ),
        "it" to GemDetails(
            "Si deposita a bassa temperatura nelle bolle e nelle fessure di lave raffreddate. L'acqua calda vi scioglie la roccia, poi abbandona sodio, alluminio e silice. Accompagna l'analcime, l'apofillite e la calcite.",
            "Sistema ortorombico, prismi quasi quadrati, lunghi e striati. Sfaldatura perfetta in due direzioni. Durezza da 5 a 5,5, densità da 2,20 a 2,26, indici da 1,473 a 1,493. Riscaldata, perde la sua acqua e diventa torbida.",
            "Stati Uniti: New Jersey e Montana, prismi tagliabili. Germania: Hohentwiel, masse gialle a bande, luogo della prima descrizione. India: regione di Pune. Russia: penisola di Kola, grandi cristalli.",
            "Legata al chakra della corona e al segno della Vergine. La si posa vicino al luogo di meditazione. Purificazione breve con acqua limpida, senza sale né acido. Evitate il calore e il sole diretto: perderebbe la sua acqua. Niente elisir."
        ),
        "de" to GemDetails(
            "Er setzt sich bei niedriger Temperatur in Blasen und Spalten erkalteter Laven ab. Heißes Wasser löst dort das Gestein und hinterlässt Natrium, Aluminium und Kieselsäure. Er begleitet Analcim, Apophyllit und Calcit.",
            "Orthorhombisches System, lange, gestreifte, fast quadratische Prismen. Vollkommene Spaltbarkeit in zwei Richtungen. Härte 5 bis 5,5, Dichte 2,20 bis 2,26, Brechungsindizes 1,473 bis 1,493. Erhitzt verliert er sein Wasser und wird trüb.",
            "USA: New Jersey und Montana, schleifbare Prismen. Deutschland: Hohentwiel, gebänderte gelbe Massen, Ort der Erstbeschreibung. Indien: Region Pune. Russland: Halbinsel Kola, große Kristalle.",
            "Dem Kronenchakra und der Jungfrau zugeordnet. Man legt ihn an den Meditationsplatz. Kurz mit klarem Wasser reinigen, ohne Salz und Säure. Hitze und direkte Sonne meiden: Er würde sein Wasser verlieren. Kein Elixier."
        ),
        "pt" to GemDetails(
            "Deposita-se a baixa temperatura nas bolhas e fendas de lavas arrefecidas. A água quente dissolve aí a rocha e depois deixa o sódio, o alumínio e a sílica. Acompanha a analcima, a apofilite e a calcite.",
            "Sistema ortorrômbico, prismas quase quadrados, longos e estriados. Clivagem perfeita em duas direções. Dureza de 5 a 5,5, densidade de 2,20 a 2,26, índices de 1,473 a 1,493. Aquecida, perde a água e fica turva.",
            "Estados Unidos: Nova Jérsia e Montana, prismas lapidáveis. Alemanha: Hohentwiel, massas amarelas bandadas, local da primeira descrição. Índia: região de Pune. Rússia: península de Kola, grandes cristais.",
            "Ligada ao chakra da coroa e ao signo de Virgem. Coloca-se perto do local de meditação. Purificação breve com água limpa, sem sal nem ácido. Evite o calor e o sol direto: perderia a sua água. Sem elixir."
        ),
        "ru" to GemDetails(
            "Он отлагается при низкой температуре в пузырях и трещинах остывших лав. Горячая вода растворяет там породу, а затем оставляет натрий, алюминий и кремнезём. Сопутствует анальциму, апофиллиту и кальциту.",
            "Ромбическая сингония, длинные штрихованные, почти квадратные призмы. Совершенная спайность в двух направлениях. Твёрдость 5–5,5, плотность 2,20–2,26, показатели 1,473–1,493. При нагреве теряет воду и мутнеет.",
            "США: Нью-Джерси и Монтана, призмы для огранки. Германия: Хоэнтвиль, жёлтые полосчатые массы, место первого описания. Индия: район Пуны. Россия: Кольский полуостров, крупные кристаллы.",
            "Связан с коронной чакрой и знаком Девы. Его кладут рядом с местом медитации. Недолгое очищение чистой водой, без соли и кислоты. Избегайте тепла и прямого солнца: он потеряет воду. Эликсир не готовят."
        ),
        "nl" to GemDetails(
            "Hij zet zich bij lage temperatuur af in bellen en spleten van afgekoelde lava's. Heet water lost er het gesteente op en laat dan natrium, aluminium en kiezelzuur achter. Hij vergezelt analciem, apofylliet en calciet.",
            "Orthorombisch stelsel, lange, gestreepte, bijna vierkante prisma's. Volmaakte splijting in twee richtingen. Hardheid 5 tot 5,5, dichtheid 2,20 tot 2,26, indices 1,473 tot 1,493. Verhit verliest hij zijn water en wordt hij troebel.",
            "Verenigde Staten: New Jersey en Montana, slijpbare prisma's. Duitsland: Hohentwiel, gebande gele massa's, plaats van de eerste beschrijving. India: de streek van Pune. Rusland: het schiereiland Kola, grote kristallen.",
            "Verbonden met het kruinchakra en met Maagd. Men legt hem bij de meditatieplek. Kort met helder water reinigen, zonder zout of zuur. Vermijd warmte en directe zon: hij zou zijn water verliezen. Geen elixer."
        ),
        "zh" to GemDetails(
            "它在低温下沉积于冷却熔岩的气泡和裂缝中。热水溶解岩石，随后留下钠、铝和二氧化硅。它与方沸石、鱼眼石和方解石相伴。",
            "斜方晶系，近方形的长柱，带条纹。两个方向完全解理。硬度5至5.5，密度2.20至2.26，折射率1.473至1.493。受热会失水变浑。",
            "美国：新泽西州和蒙大拿州，可切磨的柱晶。德国：霍恩特维尔，黄色带状块体，首次描述地。印度：浦那地区。俄罗斯：科拉半岛，大晶体。",
            "与顶轮及处女座相关。放在冥想处附近。用清水短暂净化，不用盐和酸。避免高温和阳光直射：它会失去水分。不制作能量水。"
        )
    )
}
