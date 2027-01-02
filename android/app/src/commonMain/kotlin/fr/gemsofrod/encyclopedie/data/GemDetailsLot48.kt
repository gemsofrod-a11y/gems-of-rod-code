package fr.gemsofrod.encyclopedie.data

/** Rubriques approfondies, lot 48 (nouvelles pierres v10.14, lot 2) : musgravite, pezzottaite, poudretteite, serendibite, tugtupite. */
object GemDetailsLot48 {
    val data: Map<String, Map<String, GemDetails>> by lazy {
        mapOf(
            "musgravite" to musgravite(),
            "pezzottaite" to pezzottaite(),
            "poudretteite" to poudretteite(),
            "serendibite" to serendibite(),
            "tugtupite" to tugtupite()
        )
    }

    private fun musgravite() = mapOf(
        "fr" to GemDetails(
            "Elle naît dans des roches riches en magnésium et en aluminium, transformées à haute température, quand des fluides y apportent du béryllium, élément peu courant. Cette rencontre est exceptionnelle, d'où sa rareté. L'érosion libère ensuite les cristaux dans les graviers.",
            "Système trigonal, structure faite de couches empilées ; celle de la taafféite diffère seulement par l'ordre de ces couches. Dureté 8 à 8,5, densité 3,61 à 3,69, indices 1,715 à 1,728, clivage imparfait. Elle se taille comme un spinelle.",
            "Sri Lanka : graviers de la région de Ratnapura. Tanzanie : Tunduru, pierres gris-violet. Birmanie : Mogok. Australie : monts Musgrave, lieu de découverte, sans qualité gemme. Quelques pierres seulement apparaissent chaque année.",
            "Liée aux chakras de la couronne et du troisième œil, et au signe du Verseau. Aucune tradition ancienne ne la mentionne. Elle se porte en bague ou en pendentif. Purification à l'eau claire, rechargement à la lumière du jour."
        ),
        "en" to GemDetails(
            "It is born in magnesium- and aluminium-rich rocks transformed at high temperature when fluids bring in beryllium, an uncommon element. This encounter is exceptional, hence its rarity. Erosion then frees the crystals into gravels.",
            "Trigonal system, a structure of stacked layers; that of taaffeite differs only in the order of these layers. Hardness 8 to 8.5, density 3.61 to 3.69, indices 1.715 to 1.728, imperfect cleavage. It is cut like a spinel.",
            "Sri Lanka: gravels of the Ratnapura region. Tanzania: Tunduru, grey-violet stones. Myanmar: Mogok. Australia: Musgrave Ranges, place of discovery, not of gem quality. Only a few stones appear each year.",
            "Linked to the crown and third eye chakras and to Aquarius. No ancient tradition mentions it. Worn as a ring or pendant. Cleanse with clear water, recharge in daylight."
        ),
        "es" to GemDetails(
            "Nace en rocas ricas en magnesio y aluminio, transformadas a alta temperatura, cuando los fluidos aportan berilio, un elemento poco común. Ese encuentro es excepcional, de ahí su rareza. La erosión libera después los cristales en las gravas.",
            "Sistema trigonal, estructura de capas apiladas; la de la taaffeíta solo difiere en el orden de esas capas. Dureza de 8 a 8,5, densidad de 3,61 a 3,69, índices de 1,715 a 1,728, exfoliación imperfecta. Se talla como una espinela.",
            "Sri Lanka: gravas de la región de Ratnapura. Tanzania: Tunduru, piedras gris violeta. Birmania: Mogok. Australia: montes Musgrave, lugar del descubrimiento, sin calidad gema. Solo aparecen unas pocas piedras al año.",
            "Vinculada a los chakras de la corona y del tercer ojo y al signo de Acuario. Ninguna tradición antigua la menciona. Se lleva en anillo o colgante. Purificación con agua clara, recarga a la luz del día."
        ),
        "it" to GemDetails(
            "Nasce in rocce ricche di magnesio e alluminio, trasformate ad alta temperatura, quando i fluidi vi portano berillio, elemento poco comune. Questo incontro è eccezionale, da cui la rarità. L'erosione libera poi i cristalli nelle ghiaie.",
            "Sistema trigonale, struttura a strati impilati; quella della taaffeite differisce solo per l'ordine degli strati. Durezza da 8 a 8,5, densità da 3,61 a 3,69, indici da 1,715 a 1,728, sfaldatura imperfetta. Si taglia come uno spinello.",
            "Sri Lanka: ghiaie della regione di Ratnapura. Tanzania: Tunduru, pietre grigio-viola. Birmania: Mogok. Australia: monti Musgrave, luogo della scoperta, senza qualità gemma. Compaiono solo poche pietre l'anno.",
            "Legata ai chakra della corona e del terzo occhio e al segno dell'Acquario. Nessuna tradizione antica la menziona. Si porta all'anello o come pendente. Purificazione con acqua limpida, ricarica alla luce del giorno."
        ),
        "de" to GemDetails(
            "Er entsteht in magnesium- und aluminiumreichen, bei hoher Temperatur umgewandelten Gesteinen, wenn Fluide Beryllium zuführen, ein seltenes Element. Dieses Zusammentreffen ist außergewöhnlich, daher seine Seltenheit. Die Erosion gibt die Kristalle dann in Kiese frei.",
            "Trigonales System, Struktur aus gestapelten Schichten; die des Taaffeits unterscheidet sich nur in deren Reihenfolge. Härte 8 bis 8,5, Dichte 3,61 bis 3,69, Brechungsindizes 1,715 bis 1,728, unvollkommene Spaltbarkeit. Er wird wie ein Spinell geschliffen.",
            "Sri Lanka: Kiese der Region Ratnapura. Tansania: Tunduru, grauviolette Steine. Myanmar: Mogok. Australien: Musgrave Ranges, Entdeckungsort, ohne Edelsteinqualität. Jedes Jahr tauchen nur wenige Steine auf.",
            "Dem Kronenchakra und dem dritten Auge sowie dem Wassermann zugeordnet. Keine alte Überlieferung erwähnt ihn. Als Ring oder Anhänger getragen. Reinigung mit klarem Wasser, Aufladen im Tageslicht."
        ),
        "pt" to GemDetails(
            "Nasce em rochas ricas em magnésio e alumínio, transformadas a alta temperatura, quando fluidos lhes trazem berílio, elemento pouco comum. Esse encontro é excecional, daí a raridade. A erosão liberta depois os cristais nos cascalhos.",
            "Sistema trigonal, estrutura de camadas empilhadas; a da taaffeíta difere apenas na ordem dessas camadas. Dureza de 8 a 8,5, densidade de 3,61 a 3,69, índices de 1,715 a 1,728, clivagem imperfeita. Lapida-se como uma espinela.",
            "Sri Lanka: cascalhos da região de Ratnapura. Tanzânia: Tunduru, pedras cinzento-violeta. Birmânia: Mogok. Austrália: montes Musgrave, local da descoberta, sem qualidade gema. Só aparecem algumas pedras por ano.",
            "Ligada aos chakras da coroa e do terceiro olho e ao signo de Aquário. Nenhuma tradição antiga a menciona. Usa-se em anel ou pendente. Purificação com água limpa, recarga à luz do dia."
        ),
        "ru" to GemDetails(
            "Он рождается в породах, богатых магнием и алюминием и изменённых при высокой температуре, когда флюиды приносят редкий бериллий. Такое сочетание исключительно, отсюда редкость. Затем эрозия освобождает кристаллы в галечники.",
            "Тригональная сингония, структура из сложенных слоёв; у таафеита отличается только их порядок. Твёрдость 8–8,5, плотность 3,61–3,69, показатели 1,715–1,728, спайность несовершенная. Гранят его, как шпинель.",
            "Шри-Ланка: галечники района Ратнапуры. Танзания: Тундуру, серо-фиолетовые камни. Мьянма: Могок. Австралия: горы Масгрейв, место открытия, без ювелирного качества. За год появляется лишь несколько камней.",
            "Связан с коронной чакрой и третьим глазом, со знаком Водолея. Древние традиции его не упоминают. Носят в кольце или кулоне. Очищение чистой водой, подзарядка при дневном свете."
        ),
        "nl" to GemDetails(
            "Hij ontstaat in magnesium- en aluminiumrijke gesteenten die bij hoge temperatuur zijn omgezet, wanneer vloeistoffen beryllium aanvoeren, een ongewoon element. Die ontmoeting is uitzonderlijk, vandaar de zeldzaamheid. Erosie brengt de kristallen daarna in grind.",
            "Trigonaal stelsel, een structuur van gestapelde lagen; die van taaffeiet verschilt alleen in de volgorde van die lagen. Hardheid 8 tot 8,5, dichtheid 3,61 tot 3,69, indices 1,715 tot 1,728, onvolmaakte splijting. Hij wordt geslepen als een spinel.",
            "Sri Lanka: grind in de streek van Ratnapura. Tanzania: Tunduru, grijsviolette stenen. Myanmar: Mogok. Australië: Musgrave Ranges, plaats van ontdekking, zonder edelsteenkwaliteit. Per jaar duiken maar enkele stenen op.",
            "Verbonden met het kruinchakra en het derde oog en met Waterman. Geen oude traditie vermeldt hem. Gedragen als ring of hanger. Reinigen met helder water, opladen in daglicht."
        ),
        "zh" to GemDetails(
            "它形成于富镁富铝、经高温改造的岩石中，并需流体带来罕见的铍。这种相遇极为难得，故而稀有。随后侵蚀将晶体释放到砾石中。",
            "三方晶系，由层状结构堆叠而成；塔菲石仅在层序上有所不同。硬度8至8.5，密度3.61至3.69，折射率1.715至1.728，解理不完全。切磨方式与尖晶石相同。",
            "斯里兰卡：拉特纳普拉地区砾石。坦桑尼亚：通杜鲁，灰紫色宝石。缅甸：抹谷。澳大利亚：穆斯格雷夫山脉，发现地，无宝石级。每年仅出现寥寥数颗。",
            "与顶轮、眉心轮及水瓶座相关。没有古老传统提及它。可作戒指或吊坠。用清水净化，在日光下充能。"
        )
    )

    private fun pezzottaite() = mapOf(
        "fr" to GemDetails(
            "Elle cristallise à la toute fin du refroidissement de certaines pegmatites, quand le liquide restant est saturé de césium et de lithium. Il suffit d'une poche de quelques mètres pour contenir presque toute la production d'un gisement.",
            "Système trigonal, cristaux plats à six côtés. Clivage imparfait, cassure conchoïdale. Dureté 7,5 à 8, densité 3,05 à 3,14, indices 1,600 à 1,621. Pléochroïsme net : rose orangé dans un sens, rose violacé dans l'autre ; le lapidaire choisit le plus beau.",
            "Madagascar : mine de Sakavalana, près d'Ambatovita, source historique vite épuisée, et un nouveau gisement signalé en 2025. Afghanistan : Nouristan, petites quantités. Birmanie : Mogok, cristaux clairs.",
            "Liée au chakra du cœur et au signe de la Balance. Sans passé traditionnel, elle séduit par sa couleur tendre. Elle se porte en pendentif ou en bague protégée. Purification brève à l'eau claire, sans sel ; rechargement à la lumière douce."
        ),
        "en" to GemDetails(
            "It crystallises at the very end of the cooling of certain pegmatites, when the remaining liquid is saturated with caesium and lithium. A pocket a few metres across can hold almost the entire output of a deposit.",
            "Trigonal system, flat six-sided crystals. Imperfect cleavage, conchoidal fracture. Hardness 7.5 to 8, density 3.05 to 3.14, indices 1.600 to 1.621. Clear pleochroism: orangey pink one way, purplish pink the other; the cutter picks the finer.",
            "Madagascar: Sakavalana mine near Ambatovita, the historic source, soon exhausted, and a new deposit reported in 2025. Afghanistan: Nuristan, small quantities. Myanmar: Mogok, pale crystals.",
            "Linked to the heart chakra and to Libra. With no traditional past, it charms by its tender colour. Worn as a pendant or protected ring. Cleanse briefly with clear water, without salt; recharge in soft light."
        ),
        "es" to GemDetails(
            "Cristaliza al final mismo del enfriamiento de ciertas pegmatitas, cuando el líquido restante está saturado de cesio y litio. Una bolsa de pocos metros puede contener casi toda la producción de un yacimiento.",
            "Sistema trigonal, cristales planos de seis lados. Exfoliación imperfecta, fractura concoidea. Dureza de 7,5 a 8, densidad de 3,05 a 3,14, índices de 1,600 a 1,621. Pleocroísmo claro: rosa anaranjado en un sentido, rosa violáceo en el otro; el lapidario elige el más bello.",
            "Madagascar: mina de Sakavalana, cerca de Ambatovita, fuente histórica pronto agotada, y un nuevo yacimiento señalado en 2025. Afganistán: Nuristán, pequeñas cantidades. Birmania: Mogok, cristales claros.",
            "Vinculada al chakra del corazón y al signo de Libra. Sin pasado tradicional, seduce por su color tierno. Se lleva en colgante o en anillo protegido. Purificación breve con agua clara, sin sal; recarga con luz suave."
        ),
        "it" to GemDetails(
            "Cristallizza proprio alla fine del raffreddamento di certe pegmatiti, quando il liquido rimasto è saturo di cesio e litio. Una sacca di pochi metri può contenere quasi tutta la produzione di un giacimento.",
            "Sistema trigonale, cristalli piatti a sei lati. Sfaldatura imperfetta, frattura concoide. Durezza da 7,5 a 8, densità da 3,05 a 3,14, indici da 1,600 a 1,621. Pleocroismo netto: rosa aranciato in un senso, rosa violaceo nell'altro; il lapidario sceglie il più bello.",
            "Madagascar: miniera di Sakavalana, vicino ad Ambatovita, fonte storica presto esaurita, e un nuovo giacimento segnalato nel 2025. Afghanistan: Nuristan, piccole quantità. Birmania: Mogok, cristalli chiari.",
            "Legata al chakra del cuore e al segno della Bilancia. Senza passato tradizionale, seduce per il colore tenero. Si porta come pendente o in un anello protetto. Purificazione breve con acqua limpida, senza sale; ricarica a luce dolce."
        ),
        "de" to GemDetails(
            "Er kristallisiert ganz am Ende der Abkühlung bestimmter Pegmatite, wenn die Restschmelze mit Cäsium und Lithium gesättigt ist. Eine nur wenige Meter große Tasche kann fast die ganze Ausbeute eines Vorkommens enthalten.",
            "Trigonales System, flache sechsseitige Kristalle. Unvollkommene Spaltbarkeit, muscheliger Bruch. Härte 7,5 bis 8, Dichte 3,05 bis 3,14, Brechungsindizes 1,600 bis 1,621. Deutlicher Pleochroismus: orangerosa in einer, violettrosa in der anderen Richtung; der Schleifer wählt die schönere.",
            "Madagaskar: Mine Sakavalana bei Ambatovita, historische, bald erschöpfte Quelle, und ein 2025 gemeldetes neues Vorkommen. Afghanistan: Nuristan, kleine Mengen. Myanmar: Mogok, helle Kristalle.",
            "Dem Herzchakra und der Waage zugeordnet. Ohne überlieferte Vergangenheit bezaubert er durch seine zarte Farbe. Als Anhänger oder geschützter Ring getragen. Kurz mit klarem Wasser reinigen, ohne Salz; in sanftem Licht aufladen."
        ),
        "pt" to GemDetails(
            "Cristaliza mesmo no fim do arrefecimento de certos pegmatitos, quando o líquido restante está saturado de césio e lítio. Uma bolsa de poucos metros pode conter quase toda a produção de um jazigo.",
            "Sistema trigonal, cristais achatados de seis lados. Clivagem imperfeita, fratura concoidal. Dureza de 7,5 a 8, densidade de 3,05 a 3,14, índices de 1,600 a 1,621. Pleocroísmo nítido: rosa-alaranjado num sentido, rosa-violáceo no outro; o lapidário escolhe o mais belo.",
            "Madagáscar: mina de Sakavalana, perto de Ambatovita, fonte histórica depressa esgotada, e um novo jazigo assinalado em 2025. Afeganistão: Nuristão, pequenas quantidades. Birmânia: Mogok, cristais claros.",
            "Ligada ao chakra do coração e ao signo de Balança. Sem passado tradicional, seduz pela cor terna. Usa-se em pendente ou anel protegido. Purificação breve com água limpa, sem sal; recarga com luz suave."
        ),
        "ru" to GemDetails(
            "Он кристаллизуется в самом конце остывания некоторых пегматитов, когда остаточный расплав насыщен цезием и литием. Полость в несколько метров может заключать почти всю добычу месторождения.",
            "Тригональная сингония, плоские шестигранные кристаллы. Спайность несовершенная, излом раковистый. Твёрдость 7,5–8, плотность 3,05–3,14, показатели 1,600–1,621. Явный плеохроизм: оранжево-розовый в одном направлении, фиолетово-розовый в другом; огранщик выбирает лучший.",
            "Мадагаскар: рудник Сакавалана близ Амбатувиты, быстро исчерпанный исторический источник, и новое месторождение, о котором сообщили в 2025 году. Афганистан: Нуристан, малые количества. Мьянма: Могок, светлые кристаллы.",
            "Связан с сердечной чакрой и знаком Весов. Традиционного прошлого нет, он пленяет нежным цветом. Носят в кулоне или защищённом кольце. Недолгое очищение чистой водой, без соли; подзарядка при мягком свете."
        ),
        "nl" to GemDetails(
            "Hij kristalliseert helemaal aan het einde van de afkoeling van bepaalde pegmatieten, wanneer de resterende vloeistof verzadigd is met cesium en lithium. Een holte van enkele meters kan bijna de hele opbrengst van een vindplaats bevatten.",
            "Trigonaal stelsel, platte zeszijdige kristallen. Onvolmaakte splijting, schelpvormige breuk. Hardheid 7,5 tot 8, dichtheid 3,05 tot 3,14, indices 1,600 tot 1,621. Duidelijk pleochroïsme: oranjeroze in de ene richting, paarsroze in de andere; de slijper kiest de mooiste.",
            "Madagaskar: de mijn Sakavalana bij Ambatovita, de historische, snel uitgeputte bron, en een in 2025 gemelde nieuwe vindplaats. Afghanistan: Nuristan, kleine hoeveelheden. Myanmar: Mogok, lichte kristallen.",
            "Verbonden met het hartchakra en met Weegschaal. Zonder traditioneel verleden bekoort hij door zijn tedere kleur. Gedragen als hanger of beschermde ring. Kort met helder water reinigen, zonder zout; opladen in zacht licht."
        ),
        "zh" to GemDetails(
            "它在某些伟晶岩冷却的最末阶段结晶，此时残余液体饱含铯和锂。一个仅数米的晶洞便可能容纳某矿床几乎全部产量。",
            "三方晶系，扁平的六边形晶体。解理不完全，贝壳状断口。硬度7.5至8，密度3.05至3.14，折射率1.600至1.621。多色性明显：一个方向呈橙粉，另一方向呈紫粉；切割师取其更美者。",
            "马达加斯加：安巴托维塔附近的萨卡瓦拉纳矿，历史产地，很快枯竭；2025年报道了新矿床。阿富汗：努里斯坦，少量。缅甸：抹谷，浅色晶体。",
            "与心轮及天秤座相关。它没有传统历史，以柔美的色彩动人。可作吊坠或有保护的戒指。用清水短暂净化，不用盐；在柔和光线下充能。"
        )
    )

    private fun poudretteite() = mapOf(
        "fr" to GemDetails(
            "Au mont Saint-Hilaire, elle s'est formée dans des blocs de marbre emprisonnés par un magma riche en sodium et en bore. À Mogok, les pierres viennent de graviers ; leur roche d'origine exacte n'est pas bien établie.",
            "Système hexagonal, prismes à six faces. Aucun clivage, dureté proche de 5. Densité 2,50 à 2,53, indices 1,510 à 1,532. Anneaux doubles de silice, comme la milarite et la sugilite. Le lapidaire oriente la table pour montrer le rose, plus pâle dans l'autre direction.",
            "Canada : carrière Poudrette, mont Saint-Hilaire, petits cristaux de musée. Birmanie : région de Mogok, rares pierres taillables, dont une d'environ 9 carats conservée à la Smithsonian Institution, à Washington.",
            "Associée aux chakras du cœur et de la couronne, et au signe des Poissons. Aucun usage ancien n'existe. On la contemple plus qu'on ne la porte. Nettoyage bref à l'eau tiède, sans sel ni ultrasons ; rechargement à la lumière douce."
        ),
        "en" to GemDetails(
            "At Mont Saint-Hilaire it formed in blocks of marble trapped by a magma rich in sodium and boron. In Mogok the stones come from gravels; their exact source rock is not well established.",
            "Hexagonal system, six-sided prisms. No cleavage, hardness close to 5. Density 2.50 to 2.53, indices 1.510 to 1.532. Double silica rings, as in milarite and sugilite. The cutter sets the table to show the pink, which is paler in the other direction.",
            "Canada: Poudrette quarry, Mont Saint-Hilaire, small museum crystals. Myanmar: Mogok region, rare cuttable stones, including one of about 9 carats kept at the Smithsonian Institution in Washington.",
            "Associated with the heart and crown chakras and with Pisces. No ancient use exists. It is contemplated more than worn. Clean briefly in lukewarm water, without salt or ultrasound; recharge in soft light."
        ),
        "es" to GemDetails(
            "En el monte Saint-Hilaire se formó en bloques de mármol atrapados por un magma rico en sodio y boro. En Mogok, las piedras proceden de gravas; su roca de origen exacta no está bien establecida.",
            "Sistema hexagonal, prismas de seis caras. Sin exfoliación, dureza cercana a 5. Densidad de 2,50 a 2,53, índices de 1,510 a 1,532. Anillos dobles de sílice, como la milarita y la sugilita. El lapidario orienta la tabla para mostrar el rosa, más pálido en la otra dirección.",
            "Canadá: cantera Poudrette, monte Saint-Hilaire, pequeños cristales de museo. Birmania: región de Mogok, raras piedras tallables, entre ellas una de unos 9 quilates conservada en la Smithsonian Institution, en Washington.",
            "Asociada a los chakras del corazón y de la corona y al signo de Piscis. No existe ningún uso antiguo. Se contempla más que se lleva. Limpieza breve con agua tibia, sin sal ni ultrasonidos; recarga con luz suave."
        ),
        "it" to GemDetails(
            "Al Mont Saint-Hilaire si è formata in blocchi di marmo intrappolati da un magma ricco di sodio e boro. A Mogok le pietre vengono da ghiaie; la roccia d'origine esatta non è ben accertata.",
            "Sistema esagonale, prismi a sei facce. Nessuna sfaldatura, durezza vicina a 5. Densità da 2,50 a 2,53, indici da 1,510 a 1,532. Doppi anelli di silice, come la milarite e la sugilite. Il lapidario orienta la tavola per mostrare il rosa, più pallido nell'altra direzione.",
            "Canada: cava Poudrette, Mont Saint-Hilaire, piccoli cristalli da museo. Birmania: regione di Mogok, rare pietre tagliabili, tra cui una di circa 9 carati conservata alla Smithsonian Institution di Washington.",
            "Associata ai chakra del cuore e della corona e al segno dei Pesci. Non esiste alcun uso antico. Si contempla più che portarla. Pulizia breve con acqua tiepida, senza sale né ultrasuoni; ricarica a luce dolce."
        ),
        "de" to GemDetails(
            "Am Mont Saint-Hilaire bildete er sich in Marmorblöcken, die von einem natrium- und borreichen Magma eingeschlossen wurden. In Mogok stammen die Steine aus Kiesen; ihr genaues Muttergestein ist nicht sicher bekannt.",
            "Hexagonales System, sechsseitige Prismen. Keine Spaltbarkeit, Härte etwa 5. Dichte 2,50 bis 2,53, Brechungsindizes 1,510 bis 1,532. Doppelte Silikatringe wie bei Milarit und Sugilith. Der Schleifer richtet die Tafel so aus, dass das Rosa sichtbar wird, das in der anderen Richtung blasser ist.",
            "Kanada: Steinbruch Poudrette, Mont Saint-Hilaire, kleine Museumskristalle. Myanmar: Region Mogok, seltene schleifbare Steine, darunter einer von rund 9 Karat in der Smithsonian Institution in Washington.",
            "Dem Herz- und dem Kronenchakra sowie den Fischen zugeordnet. Eine alte Verwendung gibt es nicht. Man betrachtet ihn eher, als ihn zu tragen. Kurz in lauwarmem Wasser reinigen, ohne Salz und Ultraschall; in sanftem Licht aufladen."
        ),
        "pt" to GemDetails(
            "No monte Saint-Hilaire formou-se em blocos de mármore aprisionados por um magma rico em sódio e boro. Em Mogok, as pedras vêm de cascalhos; a rocha de origem exata não está bem estabelecida.",
            "Sistema hexagonal, prismas de seis faces. Sem clivagem, dureza próxima de 5. Densidade de 2,50 a 2,53, índices de 1,510 a 1,532. Anéis duplos de sílica, como a milarite e a sugilite. O lapidário orienta a mesa para mostrar o rosa, mais pálido na outra direção.",
            "Canadá: pedreira Poudrette, monte Saint-Hilaire, pequenos cristais de museu. Birmânia: região de Mogok, raras pedras lapidáveis, entre elas uma de cerca de 9 quilates conservada na Smithsonian Institution, em Washington.",
            "Associada aos chakras do coração e da coroa e ao signo de Peixes. Não existe nenhum uso antigo. Contempla-se mais do que se usa. Limpeza breve com água morna, sem sal nem ultrassons; recarga com luz suave."
        ),
        "ru" to GemDetails(
            "На горе Сент-Илер он образовался в блоках мрамора, захваченных магмой, богатой натрием и бором. В Могоке камни берут из галечников; их точная материнская порода не вполне установлена.",
            "Гексагональная сингония, шестигранные призмы. Спайности нет, твёрдость около 5. Плотность 2,50–2,53, показатели 1,510–1,532. Двойные кремнекислородные кольца, как у миларита и сугилита. Огранщик ориентирует площадку, чтобы показать розовый цвет: в другом направлении он бледнее.",
            "Канада: карьер Пудретт, гора Сент-Илер, мелкие музейные кристаллы. Мьянма: район Могока, редкие камни для огранки, в том числе один около 9 карат в Смитсоновском институте в Вашингтоне.",
            "Связан с сердечной и коронной чакрами и знаком Рыб. Древних обычаев нет. Его скорее созерцают, чем носят. Недолгая чистка тёплой водой, без соли и ультразвука; подзарядка при мягком свете."
        ),
        "nl" to GemDetails(
            "Op de Mont Saint-Hilaire vormde hij zich in marmerblokken die waren ingesloten door een natrium- en boorrijk magma. In Mogok komen de stenen uit grind; hun precieze moedergesteente staat niet goed vast.",
            "Hexagonaal stelsel, zeszijdige prisma's. Geen splijting, hardheid ongeveer 5. Dichtheid 2,50 tot 2,53, indices 1,510 tot 1,532. Dubbele silicaringen, zoals bij milariet en sugiliet. De slijper richt de tafel zo dat het roze zichtbaar is; in de andere richting is het bleker.",
            "Canada: groeve Poudrette, Mont Saint-Hilaire, kleine museumkristallen. Myanmar: de streek van Mogok, zeldzame slijpbare stenen, waaronder een van ongeveer 9 karaat in het Smithsonian Institution in Washington.",
            "Verbonden met het hart- en het kruinchakra en met Vissen. Er bestaat geen oud gebruik. Men bekijkt hem meer dan dat men hem draagt. Kort schoonmaken in lauw water, zonder zout of ultrasoon; opladen in zacht licht."
        ),
        "zh" to GemDetails(
            "在圣伊莱尔山，它形成于被富钠富硼岩浆包裹的大理岩块中。在抹谷，宝石采自砾石，其确切母岩尚未明确。",
            "六方晶系，六面柱状晶体。无解理，硬度约5。密度2.50至2.53，折射率1.510至1.532。与硅铝锂石（milarite）和舒俱来石一样具有双层硅氧环。切割师调整台面方向以呈现粉色，另一方向则较淡。",
            "加拿大：圣伊莱尔山普德雷特采石场，博物馆级小晶体。缅甸：抹谷地区，可刻面者稀少，其中一颗约9克拉藏于华盛顿史密森学会。",
            "与心轮、顶轮及双鱼座相关。没有任何古代用法。它更适合观赏而非佩戴。用温水短暂清洁，不用盐和超声波；在柔和光线下充能。"
        )
    )

    private fun serendibite() = mapOf(
        "fr" to GemDetails(
            "Elle naît au contact de calcaires et de granites, sous une forte chaleur, dans des milieux riches en bore et pauvres en silice. Ces conditions se rencontrent rarement ensemble. Elle accompagne le spinelle, le diopside et le phlogopite.",
            "Système triclinique, le moins symétrique de tous. Aucun clivage, dureté 6,5 à 7, densité 3,42 à 3,52, indices 1,696 à 1,706. Macles répétées fréquentes. Le lapidaire garde les pierres fines et claires, sinon la couleur devient noire.",
            "Sri Lanka : environs de Kolonne, petites pierres bleu-vert de belle transparence. Birmanie : région de Mogok, pierres plus grandes, souvent très foncées. Des grains sans qualité gemme existent ailleurs, aux États-Unis notamment.",
            "Liée à la gorge et au troisième œil, et au signe du Sagittaire. Son nom a la même racine que « sérendipité », l'art des heureux hasards. Elle se porte en pendentif. Purification à l'eau claire, rechargement à la lumière du jour."
        ),
        "en" to GemDetails(
            "It is born at the contact of limestones and granites, under strong heat, in surroundings rich in boron and poor in silica. These conditions seldom occur together. It accompanies spinel, diopside and phlogopite.",
            "Triclinic system, the least symmetrical of all. No cleavage, hardness 6.5 to 7, density 3.42 to 3.52, indices 1.696 to 1.706. Repeated twinning is common. The cutter keeps stones shallow and light, otherwise the colour turns black.",
            "Sri Lanka: Kolonne area, small blue-green stones of fine transparency. Myanmar: Mogok region, larger stones, often very dark. Grains without gem quality exist elsewhere, notably in the United States.",
            "Linked to the throat and third eye chakras and to Sagittarius. Its name shares its root with “serendipity”, the art of happy accidents. Worn as a pendant. Cleanse with clear water, recharge in daylight."
        ),
        "es" to GemDetails(
            "Nace en el contacto de calizas y granitos, con fuerte calor, en medios ricos en boro y pobres en sílice. Estas condiciones rara vez se dan juntas. Acompaña a la espinela, el diópsido y la flogopita.",
            "Sistema triclínico, el menos simétrico de todos. Sin exfoliación, dureza de 6,5 a 7, densidad de 3,42 a 3,52, índices de 1,696 a 1,706. Maclas repetidas frecuentes. El lapidario deja las piedras finas y claras; de lo contrario el color se vuelve negro.",
            "Sri Lanka: alrededores de Kolonne, pequeñas piedras azul verdosas de bella transparencia. Birmania: región de Mogok, piedras mayores, a menudo muy oscuras. Existen granos sin calidad gema en otros lugares, sobre todo en Estados Unidos.",
            "Vinculada a los chakras de la garganta y del tercer ojo y al signo de Sagitario. Su nombre comparte raíz con «serendipia», el arte de los hallazgos felices. Se lleva en colgante. Purificación con agua clara, recarga a la luz del día."
        ),
        "it" to GemDetails(
            "Nasce al contatto tra calcari e graniti, sotto forte calore, in ambienti ricchi di boro e poveri di silice. Queste condizioni si trovano raramente insieme. Accompagna lo spinello, il diopside e la flogopite.",
            "Sistema triclino, il meno simmetrico di tutti. Nessuna sfaldatura, durezza da 6,5 a 7, densità da 3,42 a 3,52, indici da 1,696 a 1,706. Geminazioni ripetute frequenti. Il lapidario mantiene le pietre sottili e chiare, altrimenti il colore diventa nero.",
            "Sri Lanka: dintorni di Kolonne, piccole pietre blu-verdi di bella trasparenza. Birmania: regione di Mogok, pietre più grandi, spesso molto scure. Granuli senza qualità gemma esistono altrove, in particolare negli Stati Uniti.",
            "Legata ai chakra della gola e del terzo occhio e al segno del Sagittario. Il nome ha la stessa radice di «serendipità», l'arte dei casi fortunati. Si porta come pendente. Purificazione con acqua limpida, ricarica alla luce del giorno."
        ),
        "de" to GemDetails(
            "Er entsteht am Kontakt von Kalksteinen und Graniten, bei großer Hitze, in borreicher und kieselsäurearmer Umgebung. Diese Bedingungen treffen selten zusammen. Er begleitet Spinell, Diopsid und Phlogopit.",
            "Triklines System, das am wenigsten symmetrische von allen. Keine Spaltbarkeit, Härte 6,5 bis 7, Dichte 3,42 bis 3,52, Brechungsindizes 1,696 bis 1,706. Wiederholte Verzwilligung ist häufig. Der Schleifer hält die Steine flach und hell, sonst wird die Farbe schwarz.",
            "Sri Lanka: Umgebung von Kolonne, kleine blaugrüne Steine von schöner Transparenz. Myanmar: Region Mogok, größere, oft sehr dunkle Steine. Körner ohne Edelsteinqualität gibt es andernorts, besonders in den USA.",
            "Dem Halschakra und dem dritten Auge sowie dem Schützen zugeordnet. Sein Name hat dieselbe Wurzel wie „Serendipität“, die Kunst des glücklichen Zufalls. Als Anhänger getragen. Reinigung mit klarem Wasser, Aufladen im Tageslicht."
        ),
        "pt" to GemDetails(
            "Nasce no contacto de calcários e granitos, sob forte calor, em meios ricos em boro e pobres em sílica. Estas condições raramente se encontram juntas. Acompanha a espinela, o diópsido e a flogopite.",
            "Sistema triclínico, o menos simétrico de todos. Sem clivagem, dureza de 6,5 a 7, densidade de 3,42 a 3,52, índices de 1,696 a 1,706. Maclas repetidas frequentes. O lapidário mantém as pedras finas e claras; senão a cor torna-se negra.",
            "Sri Lanka: arredores de Kolonne, pequenas pedras azul-verdes de bela transparência. Birmânia: região de Mogok, pedras maiores, muitas vezes muito escuras. Existem grãos sem qualidade gema noutros locais, sobretudo nos Estados Unidos.",
            "Ligada aos chakras da garganta e do terceiro olho e ao signo de Sagitário. O nome tem a mesma raiz de «serendipidade», a arte dos acasos felizes. Usa-se em pendente. Purificação com água limpa, recarga à luz do dia."
        ),
        "ru" to GemDetails(
            "Он рождается на контакте известняков и гранитов, при сильном нагреве, в среде, богатой бором и бедной кремнезёмом. Такие условия редко сходятся. Сопутствует шпинели, диопсиду и флогопиту.",
            "Триклинная сингония, наименее симметричная из всех. Спайности нет, твёрдость 6,5–7, плотность 3,42–3,52, показатели 1,696–1,706. Частые повторные двойники. Огранщик делает камни неглубокими и светлыми, иначе цвет становится чёрным.",
            "Шри-Ланка: окрестности Колонне, мелкие прозрачные сине-зелёные камни. Мьянма: район Могока, камни крупнее, часто очень тёмные. Зёрна без ювелирного качества есть и в других местах, в частности в США.",
            "Связан с горловой чакрой и третьим глазом, со знаком Стрельца. Его имя одного корня со словом «серендипность» — искусство счастливых случайностей. Носят в кулоне. Очищение чистой водой, подзарядка при дневном свете."
        ),
        "nl" to GemDetails(
            "Hij ontstaat op het contact van kalksteen en graniet, bij grote hitte, in een boorrijke en kiezelzuurarme omgeving. Die omstandigheden komen zelden samen voor. Hij vergezelt spinel, diopsied en flogopiet.",
            "Triklien stelsel, het minst symmetrische van alle. Geen splijting, hardheid 6,5 tot 7, dichtheid 3,42 tot 3,52, indices 1,696 tot 1,706. Herhaalde tweelingvorming is gewoon. De slijper houdt de stenen ondiep en licht, anders wordt de kleur zwart.",
            "Sri Lanka: omgeving van Kolonne, kleine blauwgroene stenen van mooie transparantie. Myanmar: de streek van Mogok, grotere, vaak zeer donkere stenen. Korrels zonder edelsteenkwaliteit bestaan elders, met name in de Verenigde Staten.",
            "Verbonden met het keelchakra en het derde oog en met Boogschutter. Zijn naam heeft dezelfde wortel als ‘serendipiteit’, de kunst van het gelukkige toeval. Gedragen als hanger. Reinigen met helder water, opladen in daglicht."
        ),
        "zh" to GemDetails(
            "它形成于石灰岩与花岗岩的接触带，需高温、富硼而贫硅的环境。这些条件很少同时出现。它与尖晶石、透辉石和金云母伴生。",
            "三斜晶系，是对称性最低的晶系。无解理，硬度6.5至7，密度3.42至3.52，折射率1.696至1.706。常见重复双晶。切割师使宝石保持较浅较亮，否则颜色会发黑。",
            "斯里兰卡：科隆内一带，透明度佳的小颗蓝绿色宝石。缅甸：抹谷地区，颗粒较大，往往很深。其他地方也有非宝石级颗粒，尤其是美国。",
            "与喉轮、眉心轮及射手座相关。其名与“serendipity”（意外之喜）同源。可作吊坠。用清水净化，在日光下充能。"
        )
    )

    private fun tugtupite() = mapOf(
        "fr" to GemDetails(
            "Elle se forme dans des roches magmatiques très pauvres en silice et riches en sodium, quand des fluides tardifs chargés de béryllium et de chlore circulent dans leurs fissures. Elle y remplit de petites veines blanches et roses, avec l'albite et l'analcime.",
            "Système quadratique, mais presque toujours en masses grenues. Clivage net, dureté 5,5 à 6, densité 2,30 à 2,57, indices 1,494 à 1,502. Sa structure proche de la sodalite piège des électrons sous la lumière : c'est ce qui la colore, de façon réversible.",
            "Groenland : massif d'Ilímaussaq, près de Narsaq, seule source de qualité gemme. Russie : péninsule de Kola, petites masses. Canada : mont Saint-Hilaire, au Québec, spécimens de collection.",
            "Liée au chakra du cœur et au signe du Bélier. On la choisit pour raviver les sentiments. Elle se porte en pendentif. Nettoyage bref à l'eau tiède, sans sel ; un peu de soleil ravive sa couleur. Pas d'élixir : elle contient du béryllium."
        ),
        "en" to GemDetails(
            "It forms in igneous rocks very poor in silica and rich in sodium, when late fluids charged with beryllium and chlorine move through their cracks. There it fills small white and pink veins with albite and analcime.",
            "Tetragonal system, but almost always in granular masses. Distinct cleavage, hardness 5.5 to 6, density 2.30 to 2.57, indices 1.494 to 1.502. Its sodalite-like structure traps electrons under light: this is what colours it, reversibly.",
            "Greenland: Ilímaussaq complex near Narsaq, the only gem-quality source. Russia: Kola Peninsula, small masses. Canada: Mont Saint-Hilaire, Quebec, collector's specimens.",
            "Linked to the heart chakra and to Aries. Chosen to rekindle feelings. Worn as a pendant. Clean briefly in lukewarm water, without salt; a little sunlight revives its colour. No elixir: it contains beryllium."
        ),
        "es" to GemDetails(
            "Se forma en rocas magmáticas muy pobres en sílice y ricas en sodio, cuando fluidos tardíos cargados de berilio y cloro circulan por sus grietas. Allí rellena pequeñas vetas blancas y rosas, con albita y analcima.",
            "Sistema tetragonal, pero casi siempre en masas granulares. Exfoliación clara, dureza de 5,5 a 6, densidad de 2,30 a 2,57, índices de 1,494 a 1,502. Su estructura cercana a la sodalita atrapa electrones bajo la luz: eso la colorea, de forma reversible.",
            "Groenlandia: macizo de Ilímaussaq, cerca de Narsaq, única fuente de calidad gema. Rusia: península de Kola, pequeñas masas. Canadá: monte Saint-Hilaire, en Quebec, ejemplares de colección.",
            "Vinculada al chakra del corazón y al signo de Aries. Se elige para reavivar los sentimientos. Se lleva en colgante. Limpieza breve con agua tibia, sin sal; un poco de sol reaviva su color. Sin elixir: contiene berilio."
        ),
        "it" to GemDetails(
            "Si forma in rocce magmatiche molto povere di silice e ricche di sodio, quando fluidi tardivi carichi di berillio e cloro circolano nelle fessure. Vi riempie piccole vene bianche e rosa, con albite e analcime.",
            "Sistema tetragonale, ma quasi sempre in masse granulari. Sfaldatura netta, durezza da 5,5 a 6, densità da 2,30 a 2,57, indici da 1,494 a 1,502. La struttura vicina alla sodalite intrappola elettroni sotto la luce: è ciò che la colora, in modo reversibile.",
            "Groenlandia: massiccio di Ilímaussaq, presso Narsaq, unica fonte di qualità gemma. Russia: penisola di Kola, piccole masse. Canada: Mont Saint-Hilaire, in Québec, esemplari da collezione.",
            "Legata al chakra del cuore e al segno dell'Ariete. La si sceglie per ravvivare i sentimenti. Si porta come pendente. Pulizia breve con acqua tiepida, senza sale; un po' di sole ne ravviva il colore. Niente elisir: contiene berillio."
        ),
        "de" to GemDetails(
            "Er bildet sich in sehr kieselsäurearmen, natriumreichen magmatischen Gesteinen, wenn späte Fluide mit Beryllium und Chlor durch ihre Risse ziehen. Dort füllt er kleine weiße und rosa Adern, zusammen mit Albit und Analcim.",
            "Tetragonales System, aber fast immer in körnigen Massen. Deutliche Spaltbarkeit, Härte 5,5 bis 6, Dichte 2,30 bis 2,57, Brechungsindizes 1,494 bis 1,502. Seine sodalithähnliche Struktur fängt im Licht Elektronen ein: Das färbt ihn, und zwar umkehrbar.",
            "Grönland: Ilímaussaq-Komplex bei Narsaq, einzige Quelle in Edelsteinqualität. Russland: Halbinsel Kola, kleine Massen. Kanada: Mont Saint-Hilaire, Québec, Sammlerstücke.",
            "Dem Herzchakra und dem Widder zugeordnet. Man wählt ihn, um Gefühle neu zu entfachen. Als Anhänger getragen. Kurz in lauwarmem Wasser reinigen, ohne Salz; etwas Sonne belebt seine Farbe. Kein Elixier: Er enthält Beryllium."
        ),
        "pt" to GemDetails(
            "Forma-se em rochas magmáticas muito pobres em sílica e ricas em sódio, quando fluidos tardios carregados de berílio e cloro circulam nas suas fendas. Aí preenche pequenos veios brancos e rosa, com albite e analcima.",
            "Sistema tetragonal, mas quase sempre em massas granulares. Clivagem nítida, dureza de 5,5 a 6, densidade de 2,30 a 2,57, índices de 1,494 a 1,502. A sua estrutura próxima da sodalite prende eletrões sob a luz: é o que a cora, de forma reversível.",
            "Gronelândia: maciço de Ilímaussaq, perto de Narsaq, única fonte de qualidade gema. Rússia: península de Kola, pequenas massas. Canadá: monte Saint-Hilaire, no Quebeque, exemplares de coleção.",
            "Ligada ao chakra do coração e ao signo de Carneiro. Escolhe-se para reavivar os sentimentos. Usa-se em pendente. Limpeza breve com água morna, sem sal; um pouco de sol reaviva a cor. Sem elixir: contém berílio."
        ),
        "ru" to GemDetails(
            "Он образуется в магматических породах, очень бедных кремнезёмом и богатых натрием, когда по трещинам движутся поздние флюиды с бериллием и хлором. Там он заполняет мелкие белые и розовые жилки вместе с альбитом и анальцимом.",
            "Тетрагональная сингония, но почти всегда зернистые массы. Ясная спайность, твёрдость 5,5–6, плотность 2,30–2,57, показатели 1,494–1,502. Его структура, близкая к содалиту, на свету захватывает электроны: это и окрашивает его, обратимо.",
            "Гренландия: массив Илимауссак близ Нарсака, единственный источник ювелирного качества. Россия: Кольский полуостров, небольшие массы. Канада: гора Сент-Илер, Квебек, коллекционные образцы.",
            "Связан с сердечной чакрой и знаком Овна. Его выбирают, чтобы оживить чувства. Носят в кулоне. Недолгая чистка тёплой водой, без соли; немного солнца оживляет цвет. Эликсир не готовят: в нём есть бериллий."
        ),
        "nl" to GemDetails(
            "Hij vormt zich in stollingsgesteenten die zeer arm aan kiezelzuur en rijk aan natrium zijn, wanneer late vloeistoffen met beryllium en chloor door hun barsten stromen. Daar vult hij kleine witte en roze aders, met albiet en analciem.",
            "Tetragonaal stelsel, maar bijna altijd in korrelige massa's. Duidelijke splijting, hardheid 5,5 tot 6, dichtheid 2,30 tot 2,57, indices 1,494 tot 1,502. Zijn op sodaliet lijkende structuur vangt elektronen onder licht: dat kleurt hem, omkeerbaar.",
            "Groenland: het Ilímaussaq-complex bij Narsaq, de enige bron van edelsteenkwaliteit. Rusland: het schiereiland Kola, kleine massa's. Canada: Mont Saint-Hilaire, Québec, verzamelstukken.",
            "Verbonden met het hartchakra en met Ram. Men kiest hem om gevoelens nieuw leven in te blazen. Gedragen als hanger. Kort schoonmaken in lauw water, zonder zout; wat zon doet zijn kleur herleven. Geen elixer: hij bevat beryllium."
        ),
        "zh" to GemDetails(
            "它形成于极贫硅而富钠的岩浆岩中，当含铍和氯的晚期流体在裂隙中流动时产生。它与钠长石、方沸石一起充填白色和粉色的细脉。",
            "四方晶系，但几乎总是粒状块体。解理清晰，硬度5.5至6，密度2.30至2.57，折射率1.494至1.502。其结构近似方钠石，受光时捕获电子：这使它着色，且过程可逆。",
            "格陵兰：纳萨克附近的伊利马萨克杂岩体，唯一的宝石级产地。俄罗斯：科拉半岛，小块体。加拿大：魁北克圣伊莱尔山，收藏标本。",
            "与心轮及白羊座相关。人们选择它来重燃情感。可作吊坠。用温水短暂清洁，不用盐；少许阳光可恢复其色泽。不制作能量水：它含有铍。"
        )
    )
}
