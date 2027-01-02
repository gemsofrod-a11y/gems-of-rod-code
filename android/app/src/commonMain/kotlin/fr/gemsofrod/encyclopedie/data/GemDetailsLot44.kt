package fr.gemsofrod.encyclopedie.data

/** Rubriques approfondies, lot 44 (nouvelles pierres v10.14) : jaspe-ocean, calcedoine-chromifere, larvikite, shungite, nuummite. */
object GemDetailsLot44 {
    val data: Map<String, Map<String, GemDetails>> by lazy {
        mapOf(
            "jaspe-ocean" to jaspeOcean(),
            "calcedoine-chromifere" to calcedoineChromifere(),
            "larvikite" to larvikite(),
            "shungite" to shungite(),
            "nuummite" to nuummite()
        )
    }

    private fun jaspeOcean() = mapOf(
        "fr" to GemDetails(
            "Une lave riche en silice, la rhyolite, s'est refroidie en développant des boules de cristaux rayonnants. Des eaux chaudes ont ensuite remplacé la roche par de la calcédoine et du quartz, en respectant ces sphères. Le fer et d'autres éléments ont coloré chaque couronne d'une teinte différente.",
            "Agrégat de calcédoine et de quartz microcristallins (trigonal), sans clivage, à cassure conchoïdale. Dureté 6,5 à 7, densité 2,58 à 2,91. Il prend un beau poli, mais les petites cavités de quartz demandent une taille prudente. On le travaille en cabochons, plaques et sphères.",
            "Madagascar seulement : district d'Analalava, sur la côte nord-ouest. Le filon de Marovato, sur le rivage, a été exploité à partir de 2000 et s'est épuisé vers 2006. D'autres veines, trouvées ensuite à l'intérieur des terres près de Kabamby, montrent des couleurs différentes.",
            "Associé au plexus solaire et au cœur, et au signe des Poissons. Ses ronds évoquent la patience et les cycles de la vie. On le tient en main pour un moment de calme ou on le porte en pendentif. Purification à l'eau claire, rechargement au soleil doux."
        ),
        "en" to GemDetails(
            "A silica-rich lava, rhyolite, cooled while growing balls of radiating crystals. Hot waters then replaced the rock with chalcedony and quartz while keeping these spheres. Iron and other elements gave each ring a different tint.",
            "Aggregate of microcrystalline chalcedony and quartz (trigonal), no cleavage, conchoidal fracture. Hardness 6.5 to 7, density 2.58 to 2.91. It takes a fine polish, but the small quartz cavities call for careful cutting. Worked as cabochons, slabs and spheres.",
            "Madagascar only: Analalava district on the north-west coast. The shoreline vein at Marovato was mined from 2000 and ran out around 2006. Other veins found later inland near Kabamby show different colours.",
            "Associated with the solar plexus and heart chakras and with Pisces. Its circles suggest patience and the cycles of life. Held in the hand for a moment of calm or worn as a pendant. Cleanse with clear water, recharge in gentle sunlight."
        ),
        "es" to GemDetails(
            "Una lava rica en sílice, la riolita, se enfrió formando bolas de cristales radiados. Después, aguas calientes sustituyeron la roca por calcedonia y cuarzo respetando esas esferas. El hierro y otros elementos tiñeron cada corona de un tono distinto.",
            "Agregado de calcedonia y cuarzo microcristalinos (trigonal), sin exfoliación, de fractura concoidea. Dureza de 6,5 a 7, densidad de 2,58 a 2,91. Admite un buen pulido, pero las pequeñas cavidades de cuarzo exigen una talla prudente. Se trabaja en cabujones, placas y esferas.",
            "Solo Madagascar: distrito de Analalava, en la costa noroeste. El filón de Marovato, en la orilla, se explotó desde 2000 y se agotó hacia 2006. Otras vetas halladas después tierra adentro, cerca de Kabamby, muestran colores distintos.",
            "Asociado a los chakras del plexo solar y del corazón y al signo de Piscis. Sus círculos evocan la paciencia y los ciclos de la vida. Se sostiene en la mano para un momento de calma o se lleva en colgante. Purificación con agua clara, recarga con sol suave."
        ),
        "it" to GemDetails(
            "Una lava ricca di silice, la riolite, si è raffreddata sviluppando sfere di cristalli raggiati. Acque calde hanno poi sostituito la roccia con calcedonio e quarzo rispettando queste sfere. Il ferro e altri elementi hanno colorato ogni corona di una tinta diversa.",
            "Aggregato di calcedonio e quarzo microcristallini (trigonale), senza sfaldatura, a frattura concoide. Durezza da 6,5 a 7, densità da 2,58 a 2,91. Prende una bella lucidatura, ma le piccole cavità di quarzo richiedono un taglio prudente. Si lavora in cabochon, lastre e sfere.",
            "Solo Madagascar: distretto di Analalava, sulla costa nord-occidentale. Il filone di Marovato, sulla riva, è stato sfruttato dal 2000 e si è esaurito verso il 2006. Altre vene trovate poi nell'entroterra, vicino a Kabamby, mostrano colori diversi.",
            "Associato ai chakra del plesso solare e del cuore e al segno dei Pesci. I suoi cerchi evocano la pazienza e i cicli della vita. Si tiene in mano per un momento di calma o si porta come pendente. Purificazione con acqua limpida, ricarica al sole dolce."
        ),
        "de" to GemDetails(
            "Eine kieselsäurereiche Lava, der Rhyolith, erkaltete und bildete dabei Kugeln aus strahligen Kristallen. Heiße Wässer ersetzten später das Gestein durch Chalcedon und Quarz und bewahrten diese Kugeln. Eisen und andere Elemente färbten jeden Ring anders.",
            "Aggregat aus mikrokristallinem Chalcedon und Quarz (trigonal), keine Spaltbarkeit, muscheliger Bruch. Härte 6,5 bis 7, Dichte 2,58 bis 2,91. Er lässt sich schön polieren, doch die kleinen Quarzhohlräume verlangen vorsichtiges Schleifen. Verarbeitet zu Cabochons, Platten und Kugeln.",
            "Nur Madagaskar: Distrikt Analalava an der Nordwestküste. Die Uferader von Marovato wurde ab 2000 abgebaut und war um 2006 erschöpft. Weitere, später im Landesinneren bei Kabamby gefundene Adern zeigen andere Farben.",
            "Dem Solarplexus- und dem Herzchakra sowie den Fischen zugeordnet. Seine Kreise stehen für Geduld und die Zyklen des Lebens. Man hält ihn für einen ruhigen Moment in der Hand oder trägt ihn als Anhänger. Reinigung mit klarem Wasser, Aufladen in milder Sonne."
        ),
        "pt" to GemDetails(
            "Uma lava rica em sílica, o riolito, arrefeceu desenvolvendo bolas de cristais radiados. Depois, águas quentes substituíram a rocha por calcedónia e quartzo, respeitando essas esferas. O ferro e outros elementos tingiram cada coroa de um tom diferente.",
            "Agregado de calcedónia e quartzo microcristalinos (trigonal), sem clivagem, de fratura concoidal. Dureza de 6,5 a 7, densidade de 2,58 a 2,91. Aceita um belo polimento, mas as pequenas cavidades de quartzo exigem um corte prudente. Trabalha-se em cabochões, placas e esferas.",
            "Apenas Madagáscar: distrito de Analalava, na costa noroeste. O filão de Marovato, na costa, foi explorado a partir de 2000 e esgotou-se por volta de 2006. Outros veios, encontrados depois no interior, perto de Kabamby, mostram cores diferentes.",
            "Associado aos chakras do plexo solar e do coração e ao signo de Peixes. Os seus círculos evocam a paciência e os ciclos da vida. Segura-se na mão para um momento de calma ou usa-se em pendente. Purificação com água limpa, recarga ao sol suave."
        ),
        "ru" to GemDetails(
            "Богатая кремнезёмом лава, риолит, остывая, образовала шары из лучистых кристаллов. Затем горячие воды заместили породу халцедоном и кварцем, сохранив эти сферы. Железо и другие элементы окрасили каждое кольцо в свой оттенок.",
            "Агрегат микрокристаллических халцедона и кварца (тригональный), спайности нет, излом раковистый. Твёрдость 6,5–7, плотность 2,58–2,91. Хорошо полируется, но мелкие кварцевые пустоты требуют осторожной обработки. Из неё делают кабошоны, пластины и шары.",
            "Только Мадагаскар: район Аналалава на северо-западном побережье. Береговую жилу Марувату разрабатывали с 2000 года, к 2006 году она иссякла. Другие жилы, найденные позже в глубине острова близ Кабамби, имеют иную окраску.",
            "Связана с чакрами солнечного сплетения и сердца и знаком Рыб. Её круги напоминают о терпении и циклах жизни. Камень держат в руке ради минуты покоя или носят в кулоне. Очищение чистой водой, подзарядка на мягком солнце."
        ),
        "nl" to GemDetails(
            "Een kiezelzuurrijke lava, ryoliet, koelde af en vormde daarbij bollen van stralende kristallen. Heet water verving het gesteente later door calcedoon en kwarts en behield die bollen. IJzer en andere elementen gaven elke ring een andere tint.",
            "Aggregaat van microkristallijne calcedoon en kwarts (trigonaal), geen splijting, schelpvormige breuk. Hardheid 6,5 tot 7, dichtheid 2,58 tot 2,91. Hij laat zich mooi polijsten, maar de kleine kwartsholtes vragen voorzichtig slijpen. Verwerkt tot cabochons, platen en bollen.",
            "Alleen Madagaskar: district Analalava aan de noordwestkust. De kustader van Marovato werd vanaf 2000 ontgonnen en was rond 2006 uitgeput. Andere aders, later landinwaarts bij Kabamby gevonden, tonen andere kleuren.",
            "Verbonden met het zonnevlecht- en het hartchakra en met Vissen. Zijn cirkels staan voor geduld en de cycli van het leven. Men houdt hem in de hand voor een rustig moment of draagt hem als hanger. Reinigen met helder water, opladen in zachte zon."
        ),
        "zh" to GemDetails(
            "富含二氧化硅的流纹岩熔岩在冷却时长出放射状晶体球。随后热水以玉髓和石英取代了岩石，并保留了这些球体。铁和其他元素给每一圈染上不同色调。",
            "微晶玉髓与石英的集合体（三方），无解理，贝壳状断口。硬度6.5至7，密度2.58至2.91。抛光效果好，但细小的石英空洞需要谨慎切磨。多制成弧面、薄片和圆球。",
            "仅产于马达加斯加：西北海岸的阿纳拉拉瓦县。海岸边的马鲁瓦图矿脉自2000年开采，约2006年枯竭。此后在内陆卡班比附近发现的矿脉呈现不同的颜色。",
            "与太阳神经丛、心轮及双鱼座相关。它的圆圈让人联想到耐心与生命的循环。可握在手中享受片刻宁静，或作吊坠佩戴。用清水净化，在柔和阳光下充能。"
        )
    )

    private fun calcedoineChromifere() = mapOf(
        "fr" to GemDetails(
            "Elle se forme dans l'altération de roches très riches en magnésium et en chrome. Des eaux chargées de silice circulent dans les fissures, dissolvent un peu de chrome et déposent une calcédoine verte. De minuscules cristaux de chromite, arrachés à la roche, restent pris dans la pierre.",
            "Calcédoine microcristalline (quartz trigonal), sans clivage, à cassure conchoïdale. Dureté 6,5 à 7, densité voisine de 2,60. Translucide à opaque, elle se taille en cabochons et en intailles. Le chrome laisse des raies fines dans le rouge au spectroscope.",
            "Zimbabwe : Mutorashanga, sur le Great Dyke, source principale et berceau du nom mtorolite. Turquie : Anatolie, origine possible des intailles romaines. On la connaît aussi en Bolivie, en Australie-Occidentale, dans les Balkans et dans l'Oural.",
            "Liée au chakra du cœur et au signe du Taureau. Peu citée dans les textes anciens sous ce nom, elle reprend les vertus prêtées aux calcédoines vertes : douceur et confiance. On la porte en pendentif. Purification à l'eau claire, rechargement au soleil doux."
        ),
        "en" to GemDetails(
            "It forms during the weathering of rocks very rich in magnesium and chromium. Silica-laden waters circulate through cracks, dissolve a little chromium and deposit green chalcedony. Tiny chromite crystals torn from the rock remain trapped in the stone.",
            "Microcrystalline chalcedony (trigonal quartz), no cleavage, conchoidal fracture. Hardness 6.5 to 7, density near 2.60. Translucent to opaque, it is cut as cabochons and intaglios. Chromium leaves fine lines in the red part of the spectrum.",
            "Zimbabwe: Mutorashanga on the Great Dyke, the main source and the origin of the name mtorolite. Turkey: Anatolia, a possible origin of Roman intaglios. Also known in Bolivia, Western Australia, the Balkans and the Urals.",
            "Linked to the heart chakra and to Taurus. Rarely named as such in old texts, it takes on the virtues credited to green chalcedonies: gentleness and confidence. Worn as a pendant. Cleanse with clear water, recharge in gentle sunlight."
        ),
        "es" to GemDetails(
            "Se forma durante la alteración de rocas muy ricas en magnesio y cromo. Aguas cargadas de sílice circulan por las fisuras, disuelven un poco de cromo y depositan una calcedonia verde. Diminutos cristales de cromita arrancados a la roca quedan atrapados en la piedra.",
            "Calcedonia microcristalina (cuarzo trigonal), sin exfoliación, de fractura concoidea. Dureza de 6,5 a 7, densidad cercana a 2,60. De translúcida a opaca, se talla en cabujones y entalles. El cromo deja finas rayas en el rojo del espectro.",
            "Zimbabue: Mutorashanga, en el Great Dyke, fuente principal y cuna del nombre mtorolita. Turquía: Anatolia, posible origen de los entalles romanos. También se conoce en Bolivia, Australia Occidental, los Balcanes y los Urales.",
            "Vinculada al chakra del corazón y al signo de Tauro. Poco citada con este nombre en los textos antiguos, retoma las virtudes atribuidas a las calcedonias verdes: dulzura y confianza. Se lleva en colgante. Purificación con agua clara, recarga con sol suave."
        ),
        "it" to GemDetails(
            "Si forma nell'alterazione di rocce molto ricche di magnesio e cromo. Acque cariche di silice circolano nelle fessure, sciolgono un po' di cromo e depositano un calcedonio verde. Minuscoli cristalli di cromite strappati alla roccia restano imprigionati nella pietra.",
            "Calcedonio microcristallino (quarzo trigonale), senza sfaldatura, a frattura concoide. Durezza da 6,5 a 7, densità vicina a 2,60. Da traslucido a opaco, si taglia a cabochon e a intaglio. Il cromo lascia righe sottili nel rosso dello spettro.",
            "Zimbabwe: Mutorashanga, sul Great Dyke, fonte principale e culla del nome mtorolite. Turchia: Anatolia, possibile origine degli intagli romani. È noto anche in Bolivia, nell'Australia Occidentale, nei Balcani e negli Urali.",
            "Legato al chakra del cuore e al segno del Toro. Poco citato con questo nome nei testi antichi, riprende le virtù attribuite ai calcedoni verdi: dolcezza e fiducia. Si porta come pendente. Purificazione con acqua limpida, ricarica al sole dolce."
        ),
        "de" to GemDetails(
            "Er entsteht bei der Verwitterung sehr magnesium- und chromreicher Gesteine. Kieselsäurehaltiges Wasser fließt durch Risse, löst etwas Chrom und setzt grünen Chalcedon ab. Winzige, dem Gestein entrissene Chromitkristalle bleiben im Stein eingeschlossen.",
            "Mikrokristalliner Chalcedon (trigonaler Quarz), keine Spaltbarkeit, muscheliger Bruch. Härte 6,5 bis 7, Dichte um 2,60. Durchscheinend bis undurchsichtig, wird er zu Cabochons und Intaglien geschliffen. Chrom hinterlässt feine Linien im Rot des Spektrums.",
            "Simbabwe: Mutorashanga am Great Dyke, Hauptquelle und Ursprung des Namens Mtorolith. Türkei: Anatolien, mögliche Herkunft römischer Gemmen. Auch aus Bolivien, Westaustralien, dem Balkan und dem Ural bekannt.",
            "Dem Herzchakra und dem Stier zugeordnet. In alten Texten unter diesem Namen kaum erwähnt, übernimmt er die den grünen Chalcedonen zugeschriebenen Tugenden: Sanftheit und Vertrauen. Als Anhänger getragen. Reinigung mit klarem Wasser, Aufladen in milder Sonne."
        ),
        "pt" to GemDetails(
            "Forma-se na alteração de rochas muito ricas em magnésio e crómio. Águas carregadas de sílica circulam nas fissuras, dissolvem um pouco de crómio e depositam uma calcedónia verde. Minúsculos cristais de cromite arrancados à rocha ficam presos na pedra.",
            "Calcedónia microcristalina (quartzo trigonal), sem clivagem, de fratura concoidal. Dureza de 6,5 a 7, densidade próxima de 2,60. Translúcida a opaca, lapida-se em cabochões e entalhes. O crómio deixa finas riscas no vermelho do espetro.",
            "Zimbabué: Mutorashanga, no Great Dyke, principal fonte e berço do nome mtorolite. Turquia: Anatólia, possível origem dos entalhes romanos. Conhece-se também na Bolívia, na Austrália Ocidental, nos Balcãs e nos Urais.",
            "Ligada ao chakra do coração e ao signo de Touro. Pouco citada com este nome nos textos antigos, retoma as virtudes atribuídas às calcedónias verdes: doçura e confiança. Usa-se em pendente. Purificação com água limpa, recarga ao sol suave."
        ),
        "ru" to GemDetails(
            "Он образуется при выветривании пород, очень богатых магнием и хромом. Насыщенные кремнезёмом воды идут по трещинам, растворяют немного хрома и откладывают зелёный халцедон. Крошечные кристаллы хромита, вырванные из породы, остаются внутри камня.",
            "Микрокристаллический халцедон (тригональный кварц), спайности нет, излом раковистый. Твёрдость 6,5–7, плотность около 2,60. Просвечивающий или непрозрачный, идёт на кабошоны и инталии. Хром даёт тонкие линии в красной части спектра.",
            "Зимбабве: Муторашанга на Великой дайке, главный источник, давший имя мторолиту. Турция: Анатолия, возможная родина римских инталий. Известен также в Боливии, Западной Австралии, на Балканах и Урале.",
            "Связан с сердечной чакрой и знаком Тельца. В старых текстах под этим именем почти не упоминается и наследует качества, приписываемые зелёным халцедонам: мягкость и доверие. Носят в кулоне. Очищение чистой водой, подзарядка на мягком солнце."
        ),
        "nl" to GemDetails(
            "Hij ontstaat bij de verwering van gesteenten die zeer rijk zijn aan magnesium en chroom. Water vol kiezelzuur stroomt door scheuren, lost wat chroom op en zet groene calcedoon af. Piepkleine chromietkristallen uit het gesteente blijven in de steen gevangen.",
            "Microkristallijne calcedoon (trigonaal kwarts), geen splijting, schelpvormige breuk. Hardheid 6,5 tot 7, dichtheid rond 2,60. Doorschijnend tot ondoorzichtig, geslepen als cabochon en intaglio. Chroom geeft fijne lijnen in het rood van het spectrum.",
            "Zimbabwe: Mutorashanga aan de Great Dyke, de belangrijkste bron en oorsprong van de naam mtoroliet. Turkije: Anatolië, mogelijke herkomst van Romeinse intaglio's. Ook bekend in Bolivia, West-Australië, de Balkan en de Oeral.",
            "Verbonden met het hartchakra en met Stier. In oude teksten zelden onder deze naam genoemd, neemt hij de deugden over die aan groene calcedonen worden toegeschreven: zachtheid en vertrouwen. Gedragen als hanger. Reinigen met helder water, opladen in zachte zon."
        ),
        "zh" to GemDetails(
            "它形成于富镁、富铬岩石的风化过程中。富含二氧化硅的水在裂隙中流动，溶解少量铬，沉淀出绿色玉髓。从岩石中脱落的微小铬铁矿晶体被封存在宝石内。",
            "微晶质玉髓（三方石英），无解理，贝壳状断口。硬度6.5至7，密度约2.60。半透明至不透明，多切磨成弧面或凹雕。铬在光谱红区留下细线。",
            "津巴布韦：大岩墙上的穆托拉尚加，主要产地，也是“姆托罗石”名称的由来。土耳其：安纳托利亚，可能是罗马凹雕的来源。玻利维亚、西澳大利亚、巴尔干和乌拉尔也有发现。",
            "与心轮和金牛座相关。古籍中很少以此名提及，它沿袭了人们赋予绿色玉髓的品质：温柔与信任。可作吊坠佩戴。用清水净化，在柔和阳光下充能。"
        )
    )

    private fun larvikite() = mapOf(
        "fr" to GemDetails(
            "La larvikite est née il y a environ 295 millions d'années, au Permien, quand la croûte s'est étirée dans la région d'Oslo. Le magma a refroidi lentement en profondeur. De grands feldspaths ont cristallisé, puis se sont séparés en lamelles microscopiques, qui dispersent la lumière.",
            "Roche faite surtout de feldspath ternaire (sodium, potassium, calcium), avec pyroxène, amphibole et magnétite. Dureté 6 à 6,5, densité de 2,59 à environ 2,75. Les feldspaths se clivent bien dans deux directions. Le reflet n'apparaît que sous certains angles : le lapidaire oriente la plaque.",
            "Norvège : comté de Vestfold, autour de Larvik, seul grand gisement exploité, avec des variétés claires et foncées. Une roche semblable est connue au Canada, à Killala Lake, en Ontario, sans la même importance commerciale.",
            "Liée au chakra racine et au troisième œil, et au signe du Scorpion. On la choisit pour garder les pieds sur terre tout en écoutant son intuition. Elle se porte en cabochon ou se pose sur un bureau. Purification à l'eau rapide, rechargement à la lumière de la lune ou du soleil."
        ),
        "en" to GemDetails(
            "Larvikite was born about 295 million years ago, in the Permian, when the crust stretched in the Oslo region. The magma cooled slowly at depth. Large feldspars crystallised, then separated into microscopic lamellae that scatter light.",
            "A rock made mostly of ternary feldspar (sodium, potassium, calcium) with pyroxene, amphibole and magnetite. Hardness 6 to 6.5, density from 2.59 to about 2.75. The feldspars cleave well in two directions. The flash appears only at certain angles: the cutter orients the slab.",
            "Norway: Vestfold county, around Larvik, the only major deposit worked, with light and dark varieties. A similar rock is known in Canada at Killala Lake, Ontario, without the same commercial importance.",
            "Linked to the root and third eye chakras and to Scorpio. Chosen to keep one's feet on the ground while listening to intuition. Worn as a cabochon or placed on a desk. Cleanse quickly with water, recharge in moonlight or sunlight."
        ),
        "es" to GemDetails(
            "La larvikita nació hace unos 295 millones de años, en el Pérmico, cuando la corteza se estiró en la región de Oslo. El magma se enfrió lentamente en profundidad. Cristalizaron grandes feldespatos que luego se separaron en láminas microscópicas, las cuales dispersan la luz.",
            "Roca compuesta sobre todo por feldespato ternario (sodio, potasio, calcio), con piroxeno, anfíbol y magnetita. Dureza de 6 a 6,5, densidad de 2,59 a cerca de 2,75. Los feldespatos se exfolian bien en dos direcciones. El reflejo solo aparece en ciertos ángulos: el lapidario orienta la placa.",
            "Noruega: condado de Vestfold, en torno a Larvik, único gran yacimiento explotado, con variedades claras y oscuras. Se conoce una roca similar en Canadá, en Killala Lake (Ontario), sin la misma importancia comercial.",
            "Vinculada a los chakras raíz y tercer ojo y al signo de Escorpio. Se elige para mantener los pies en la tierra escuchando la intuición. Se lleva en cabujón o se coloca en el escritorio. Purificación rápida con agua, recarga a la luz de la luna o del sol."
        ),
        "it" to GemDetails(
            "La larvikite è nata circa 295 milioni di anni fa, nel Permiano, quando la crosta si è distesa nella regione di Oslo. Il magma si è raffreddato lentamente in profondità. Sono cristallizzati grandi feldspati, poi separatisi in lamelle microscopiche che diffondono la luce.",
            "Roccia composta soprattutto di feldspato ternario (sodio, potassio, calcio), con pirosseno, anfibolo e magnetite. Durezza da 6 a 6,5, densità da 2,59 a circa 2,75. I feldspati si sfaldano bene in due direzioni. Il riflesso appare solo a certi angoli: il lapidario orienta la lastra.",
            "Norvegia: contea di Vestfold, intorno a Larvik, unico grande giacimento sfruttato, con varietà chiare e scure. Una roccia simile è nota in Canada, a Killala Lake, in Ontario, senza la stessa importanza commerciale.",
            "Legata ai chakra della radice e del terzo occhio e al segno dello Scorpione. La si sceglie per restare con i piedi per terra ascoltando l'intuizione. Si porta a cabochon o si posa sulla scrivania. Purificazione rapida con acqua, ricarica alla luce della luna o del sole."
        ),
        "de" to GemDetails(
            "Larvikit entstand vor rund 295 Millionen Jahren im Perm, als sich die Kruste im Gebiet von Oslo dehnte. Das Magma kühlte in der Tiefe langsam ab. Große Feldspäte kristallisierten und trennten sich dann in mikroskopische Lamellen, die das Licht streuen.",
            "Gestein überwiegend aus ternärem Feldspat (Natrium, Kalium, Kalzium) mit Pyroxen, Amphibol und Magnetit. Härte 6 bis 6,5, Dichte 2,59 bis etwa 2,75. Die Feldspäte spalten gut in zwei Richtungen. Der Schimmer erscheint nur unter bestimmten Winkeln: Der Schleifer richtet die Platte aus.",
            "Norwegen: Vestfold, rund um Larvik, das einzige große abgebaute Vorkommen, mit hellen und dunklen Sorten. Ein ähnliches Gestein kennt man in Kanada am Killala Lake, Ontario, ohne dieselbe wirtschaftliche Bedeutung.",
            "Dem Wurzelchakra und dem dritten Auge sowie dem Skorpion zugeordnet. Man wählt ihn, um mit beiden Beinen auf der Erde zu bleiben und doch der Intuition zu lauschen. Als Cabochon getragen oder auf den Schreibtisch gelegt. Kurz mit Wasser reinigen, im Mond- oder Sonnenlicht aufladen."
        ),
        "pt" to GemDetails(
            "A larvikite nasceu há cerca de 295 milhões de anos, no Pérmico, quando a crosta se esticou na região de Oslo. O magma arrefeceu lentamente em profundidade. Cristalizaram grandes feldspatos, que depois se separaram em lamelas microscópicas que dispersam a luz.",
            "Rocha feita sobretudo de feldspato ternário (sódio, potássio, cálcio), com piroxena, anfíbola e magnetite. Dureza de 6 a 6,5, densidade de 2,59 a cerca de 2,75. Os feldspatos clivam bem em duas direções. O reflexo só aparece em certos ângulos: o lapidário orienta a placa.",
            "Noruega: condado de Vestfold, em torno de Larvik, único grande jazigo explorado, com variedades claras e escuras. Conhece-se uma rocha semelhante no Canadá, em Killala Lake, no Ontário, sem a mesma importância comercial.",
            "Ligada aos chakras raiz e terceiro olho e ao signo de Escorpião. Escolhe-se para manter os pés na terra ouvindo a intuição. Usa-se em cabochão ou coloca-se na secretária. Purificação rápida com água, recarga à luz da lua ou do sol."
        ),
        "ru" to GemDetails(
            "Ларвикит родился около 295 миллионов лет назад, в пермском периоде, когда в районе Осло растягивалась земная кора. Магма медленно остывала на глубине. Выросли крупные полевые шпаты, затем они распались на микроскопические пластинки, рассеивающие свет.",
            "Порода в основном из тройного полевого шпата (натрий, калий, кальций) с пироксеном, амфиболом и магнетитом. Твёрдость 6–6,5, плотность от 2,59 до примерно 2,75. Полевые шпаты хорошо раскалываются в двух направлениях. Блик виден лишь под определёнными углами, и мастер ориентирует пластину.",
            "Норвегия: Вестфолл, окрестности Ларвика, единственное крупное разрабатываемое месторождение со светлыми и тёмными разновидностями. Похожая порода известна в Канаде, на озере Киллала в Онтарио, но без такого торгового значения.",
            "Связан с корневой чакрой и третьим глазом, со знаком Скорпиона. Его выбирают, чтобы твёрдо стоять на земле и слышать интуицию. Носят кабошоном или кладут на рабочий стол. Быстрое очищение водой, подзарядка при лунном или солнечном свете."
        ),
        "nl" to GemDetails(
            "Larvikiet ontstond ongeveer 295 miljoen jaar geleden, in het Perm, toen de korst bij Oslo uitrekte. Het magma koelde langzaam af in de diepte. Grote veldspaten kristalliseerden en splitsten zich daarna in microscopische lamellen die het licht verstrooien.",
            "Gesteente van vooral ternaire veldspaat (natrium, kalium, calcium) met pyroxeen, amfibool en magnetiet. Hardheid 6 tot 6,5, dichtheid 2,59 tot ongeveer 2,75. De veldspaten splijten goed in twee richtingen. De glans verschijnt alleen onder bepaalde hoeken: de slijper richt de plaat.",
            "Noorwegen: Vestfold, rond Larvik, de enige grote ontgonnen vindplaats, met lichte en donkere soorten. Een vergelijkbaar gesteente kent men in Canada bij Killala Lake, Ontario, zonder hetzelfde commerciële belang.",
            "Verbonden met het wortelchakra en het derde oog en met Schorpioen. Men kiest het om met beide voeten op de grond te blijven en toch naar de intuïtie te luisteren. Gedragen als cabochon of op het bureau gelegd. Kort met water reinigen, opladen in maan- of zonlicht."
        ),
        "zh" to GemDetails(
            "拉维克岩诞生于约2.95亿年前的二叠纪，当时奥斯陆地区的地壳发生拉张。岩浆在深处缓慢冷却，大颗粒长石结晶，随后分离成使光散射的显微薄层。",
            "岩石主要由三元长石（钠、钾、钙）组成，含辉石、角闪石和磁铁矿。硬度6至6.5，密度2.59至约2.75。长石沿两个方向解理良好。光彩只在特定角度出现，因此切割师要定向切片。",
            "挪威：西福尔郡拉维克周边，唯一大规模开采的产地，有浅色和深色品种。加拿大安大略省基拉拉湖也有类似岩石，但商业意义不及前者。",
            "与海底轮、眉心轮及天蝎座相关。人们选择它来脚踏实地，同时倾听直觉。可作弧面佩戴或摆在书桌上。用水快速净化，在月光或阳光下充能。"
        )
    )

    private fun shungite() = mapOf(
        "fr" to GemDetails(
            "Il y a environ deux milliards d'années, des boues très riches en matière organique, sans doute des restes de micro-organismes, se sont accumulées au fond d'un bassin. Enfouies et chauffées, elles ont perdu leurs hydrocarbures. Il est resté un carbone presque pur, dispersé dans la roche ou concentré en veines.",
            "Carbone non cristallisé, avec quartz, micas et pyrite en proportions variables. Dureté 3,5 à 4, densité 1,80 à 2,40, cassure conchoïdale pour la qualité noble. La roche conduit l'électricité, ce qui permet de la distinguer de beaucoup de pierres noires ou teintées.",
            "Russie : Carélie, autour du lac Onega. Zajoguino est le principal gisement exploité ; Chounga, le site historique, a donné la qualité noble. Des roches comparables existent ailleurs, mais le nom de shungite reste attaché à cette région.",
            "Associée au chakra racine et au signe du Capricorne. On la pose près de soi comme repère de calme, ou on la porte en pendentif. Ce sont des croyances, jamais un soin ni une protection technique. Purification brève à l'eau puis séchage, rechargement au soleil. Pas d'élixir."
        ),
        "en" to GemDetails(
            "About two billion years ago, mud very rich in organic matter, probably the remains of micro-organisms, built up at the bottom of a basin. Buried and heated, it lost its hydrocarbons. What remained was nearly pure carbon, scattered through the rock or concentrated in veins.",
            "Non-crystalline carbon with varying amounts of quartz, micas and pyrite. Hardness 3.5 to 4, density 1.80 to 2.40, conchoidal fracture in the noble grade. The rock conducts electricity, which distinguishes it from many black or dyed stones.",
            "Russia: Karelia, around Lake Onega. Zazhogino is the main working deposit; Shunga, the historic site, yielded the noble grade. Comparable rocks exist elsewhere, but the name shungite remains tied to this region.",
            "Associated with the root chakra and with Capricorn. Kept nearby as a sign of calm or worn as a pendant. These are beliefs, never a treatment or a technical protection. Cleanse briefly with water, then dry; recharge in sunlight. No elixir."
        ),
        "es" to GemDetails(
            "Hace unos dos mil millones de años, lodos muy ricos en materia orgánica, sin duda restos de microorganismos, se acumularon en el fondo de una cuenca. Enterrados y calentados, perdieron sus hidrocarburos. Quedó un carbono casi puro, disperso en la roca o concentrado en vetas.",
            "Carbono no cristalizado, con cuarzo, micas y pirita en proporciones variables. Dureza de 3,5 a 4, densidad de 1,80 a 2,40, fractura concoidea en la calidad noble. La roca conduce la electricidad, lo que permite distinguirla de muchas piedras negras o teñidas.",
            "Rusia: Carelia, alrededor del lago Onega. Zazhógino es el principal yacimiento en explotación; Shunga, el sitio histórico, dio la calidad noble. Existen rocas comparables en otros lugares, pero el nombre shungita sigue ligado a esta región.",
            "Asociada al chakra raíz y al signo de Capricornio. Se coloca cerca como referencia de calma o se lleva en colgante. Son creencias, nunca un tratamiento ni una protección técnica. Purificación breve con agua y secado, recarga al sol. Sin elixir."
        ),
        "it" to GemDetails(
            "Circa due miliardi di anni fa, fanghi ricchissimi di materia organica, probabilmente resti di microrganismi, si accumularono sul fondo di un bacino. Sepolti e riscaldati, persero gli idrocarburi. Restò un carbonio quasi puro, disperso nella roccia o concentrato in vene.",
            "Carbonio non cristallizzato, con quarzo, miche e pirite in proporzioni variabili. Durezza da 3,5 a 4, densità da 1,80 a 2,40, frattura concoide nella qualità nobile. La roccia conduce l'elettricità, il che la distingue da molte pietre nere o tinte.",
            "Russia: Carelia, intorno al lago Onega. Zažogino è il principale giacimento sfruttato; Šun'ga, il sito storico, ha dato la qualità nobile. Rocce simili esistono altrove, ma il nome shungite resta legato a questa regione.",
            "Associata al chakra della radice e al segno del Capricorno. La si tiene vicino come riferimento di calma o si porta come pendente. Sono credenze, mai una cura né una protezione tecnica. Purificazione breve con acqua, poi asciugatura; ricarica al sole. Niente elisir."
        ),
        "de" to GemDetails(
            "Vor rund zwei Milliarden Jahren sammelten sich am Grund eines Beckens Schlämme voller organischer Stoffe an, wohl Reste von Mikroorganismen. Vergraben und erhitzt verloren sie ihre Kohlenwasserstoffe. Zurück blieb fast reiner Kohlenstoff, im Gestein verteilt oder in Adern konzentriert.",
            "Nicht kristalliner Kohlenstoff mit wechselnden Anteilen Quarz, Glimmer und Pyrit. Härte 3,5 bis 4, Dichte 1,80 bis 2,40, muscheliger Bruch bei der edlen Qualität. Das Gestein leitet Strom, was es von vielen schwarzen oder gefärbten Steinen unterscheidet.",
            "Russland: Karelien, rund um den Onegasee. Saschogino ist das wichtigste abgebaute Vorkommen; Schunga, der historische Ort, lieferte die edle Qualität. Vergleichbare Gesteine gibt es auch anderswo, doch der Name bleibt mit dieser Region verbunden.",
            "Dem Wurzelchakra und dem Steinbock zugeordnet. Man legt ihn als Ruhepol in die Nähe oder trägt ihn als Anhänger. Das sind Glaubensvorstellungen, nie eine Behandlung oder ein technischer Schutz. Kurz mit Wasser reinigen, trocknen, in der Sonne aufladen. Kein Elixier."
        ),
        "pt" to GemDetails(
            "Há cerca de dois mil milhões de anos, lamas muito ricas em matéria orgânica, sem dúvida restos de microrganismos, acumularam-se no fundo de uma bacia. Enterradas e aquecidas, perderam os hidrocarbonetos. Ficou um carbono quase puro, disperso na rocha ou concentrado em veios.",
            "Carbono não cristalizado, com quartzo, micas e pirite em proporções variáveis. Dureza de 3,5 a 4, densidade de 1,80 a 2,40, fratura concoidal na qualidade nobre. A rocha conduz a eletricidade, o que a distingue de muitas pedras negras ou tingidas.",
            "Rússia: Carélia, em torno do lago Onega. Zazhogino é o principal jazigo explorado; Shunga, o sítio histórico, deu a qualidade nobre. Existem rochas comparáveis noutros locais, mas o nome shungite continua ligado a esta região.",
            "Associada ao chakra raiz e ao signo de Capricórnio. Coloca-se por perto como referência de calma ou usa-se em pendente. São crenças, nunca um tratamento nem uma proteção técnica. Purificação breve com água e secagem, recarga ao sol. Sem elixir."
        ),
        "ru" to GemDetails(
            "Около двух миллиардов лет назад на дне бассейна накопился ил, очень богатый органикой, вероятно остатками микроорганизмов. Погребённый и прогретый, он потерял углеводороды. Остался почти чистый углерод, рассеянный в породе или собранный в жилах.",
            "Некристаллический углерод с переменным количеством кварца, слюд и пирита. Твёрдость 3,5–4, плотность 1,80–2,40, у элитного шунгита раковистый излом. Порода проводит электричество, что отличает её от многих чёрных и окрашенных камней.",
            "Россия: Карелия, окрестности Онежского озера. Зажогино — главное разрабатываемое месторождение; историческое место, Шуньга, дало элитный шунгит. Похожие породы есть и в других местах, но название осталось за этим краем.",
            "Связан с корневой чакрой и знаком Козерога. Его кладут рядом как знак спокойствия или носят в кулоне. Это верования, а не лечение и не техническая защита. Недолгое очищение водой, затем просушка, подзарядка на солнце. Эликсир не готовят."
        ),
        "nl" to GemDetails(
            "Ongeveer twee miljard jaar geleden hoopte zich op de bodem van een bekken slib op dat zeer rijk was aan organisch materiaal, waarschijnlijk resten van micro-organismen. Begraven en verhit verloor het zijn koolwaterstoffen. Er bleef bijna zuivere koolstof over, verspreid in het gesteente of geconcentreerd in aders.",
            "Niet-kristallijne koolstof met wisselende hoeveelheden kwarts, mica's en pyriet. Hardheid 3,5 tot 4, dichtheid 1,80 tot 2,40, schelpvormige breuk bij de edele kwaliteit. Het gesteente geleidt elektriciteit, wat het onderscheidt van veel zwarte of geverfde stenen.",
            "Rusland: Karelië, rond het Onegameer. Zazjogino is de belangrijkste ontgonnen vindplaats; Sjoenga, de historische plek, leverde de edele kwaliteit. Vergelijkbare gesteenten bestaan elders, maar de naam blijft aan deze streek verbonden.",
            "Verbonden met het wortelchakra en met Steenbok. Men legt het in de buurt als rustpunt of draagt het als hanger. Dit zijn geloofsovertuigingen, nooit een behandeling of een technische bescherming. Kort met water reinigen en drogen, opladen in de zon. Geen elixer."
        ),
        "zh" to GemDetails(
            "约二十亿年前，富含有机质的淤泥（很可能是微生物遗骸）堆积在盆地底部。它们被埋藏、受热后失去碳氢化合物，留下近乎纯净的碳，分散在岩石中或集中成脉。",
            "非晶质碳，含不同比例的石英、云母和黄铁矿。硬度3.5至4，密度1.80至2.40，精品级呈贝壳状断口。该岩石能导电，这使它有别于许多黑色或染色的石头。",
            "俄罗斯：卡累利阿奥涅加湖周边。扎若吉诺是主要开采矿区；历史产地舒尼加曾产出精品级。其他地方也有类似岩石，但这一名称始终与该地区相连。",
            "与海底轮和摩羯座相关。人们把它放在身边作为平静的象征，或作吊坠佩戴。这些都是信仰，绝非治疗或技术防护。用水短暂净化后擦干，在阳光下充能。不制作能量水。"
        )
    )

    private fun nuummite() = mapOf(
        "fr" to GemDetails(
            "Des roches anciennes, riches en magnésium, en fer et en aluminium, ont été enfouies et chauffées il y a environ 2,8 milliards d'années. Une amphibole unique a d'abord cristallisé ; en refroidissant, elle s'est séparée en lamelles alternées d'anthophyllite et de gédrite, trop fines pour être vues à l'œil nu.",
            "Roche à cristaux allongés d'amphiboles orthorhombiques, clivables dans deux directions. Dureté 5,5 à 6, densité 3,18 à 3,37, indices 1,635 à 1,663. Le lapidaire cherche l'angle où les lames s'allument ensemble. Il travaille à l'eau : la poussière d'amphibole ne doit jamais être respirée.",
            "Groenland : région de Nuuk, où le minéralogiste Giesecke l'a signalée vers 1810 ; la matière gemme y a été retrouvée en 1982. Mauritanie : une variété plus claire, décrite en 2009, alimente une partie du marché.",
            "Associée au chakra racine et au troisième œil, et au signe du Sagittaire. Son grand âge en fait, pour les amateurs, un symbole de mémoire de la Terre. On la porte en cabochon poli. Purification brève à l'eau puis séchage, rechargement au soleil ou à la lune. Pas d'élixir."
        ),
        "en" to GemDetails(
            "Ancient rocks rich in magnesium, iron and aluminium were buried and heated about 2.8 billion years ago. A single amphibole crystallised first; on cooling it separated into alternating lamellae of anthophyllite and gedrite too fine to be seen with the naked eye.",
            "A rock of elongated orthorhombic amphibole crystals that cleave in two directions. Hardness 5.5 to 6, density 3.18 to 3.37, indices 1.635 to 1.663. The cutter seeks the angle at which the blades light up together and works wet: amphibole dust must never be inhaled.",
            "Greenland: the Nuuk region, where the mineralogist Giesecke reported it around 1810; gem material was found again there in 1982. Mauritania: a paler variety described in 2009 supplies part of the market.",
            "Associated with the root and third eye chakras and with Sagittarius. For enthusiasts its great age makes it a symbol of the Earth's memory. Worn as a polished cabochon. Cleanse briefly with water, then dry; recharge in sunlight or moonlight. No elixir."
        ),
        "es" to GemDetails(
            "Rocas antiguas, ricas en magnesio, hierro y aluminio, fueron enterradas y calentadas hace unos 2800 millones de años. Primero cristalizó un único anfíbol; al enfriarse se separó en láminas alternas de antofilita y gedrita, demasiado finas para verse a simple vista.",
            "Roca de cristales alargados de anfíboles ortorrómbicos, exfoliables en dos direcciones. Dureza de 5,5 a 6, densidad de 3,18 a 3,37, índices de 1,635 a 1,663. El lapidario busca el ángulo en que las láminas se encienden juntas y trabaja con agua: nunca debe respirarse el polvo de anfíbol.",
            "Groenlandia: región de Nuuk, donde el mineralogista Giesecke la señaló hacia 1810; el material gema se reencontró allí en 1982. Mauritania: una variedad más clara, descrita en 2009, abastece parte del mercado.",
            "Asociada a los chakras raíz y tercer ojo y al signo de Sagitario. Su gran edad la convierte, para los aficionados, en símbolo de la memoria de la Tierra. Se lleva en cabujón pulido. Purificación breve con agua y secado, recarga al sol o a la luna. Sin elixir."
        ),
        "it" to GemDetails(
            "Rocce antiche, ricche di magnesio, ferro e alluminio, furono sepolte e riscaldate circa 2,8 miliardi di anni fa. Dapprima cristallizzò un solo anfibolo; raffreddandosi si separò in lamelle alternate di antofillite e gedrite, troppo fini per essere viste a occhio nudo.",
            "Roccia a cristalli allungati di anfiboli ortorombici, sfaldabili in due direzioni. Durezza da 5,5 a 6, densità da 3,18 a 3,37, indici da 1,635 a 1,663. Il lapidario cerca l'angolo in cui le lamine si accendono insieme e lavora ad acqua: la polvere di anfibolo non va mai respirata.",
            "Groenlandia: regione di Nuuk, dove il mineralogista Giesecke la segnalò verso il 1810; il materiale da gemma vi fu ritrovato nel 1982. Mauritania: una varietà più chiara, descritta nel 2009, rifornisce parte del mercato.",
            "Associata ai chakra della radice e del terzo occhio e al segno del Sagittario. La sua grande età ne fa, per gli appassionati, un simbolo della memoria della Terra. Si porta a cabochon lucidato. Purificazione breve con acqua, poi asciugatura; ricarica al sole o alla luna. Niente elisir."
        ),
        "de" to GemDetails(
            "Alte, an Magnesium, Eisen und Aluminium reiche Gesteine wurden vor rund 2,8 Milliarden Jahren vergraben und erhitzt. Zuerst kristallisierte ein einziger Amphibol; beim Abkühlen trennte er sich in abwechselnde Lamellen aus Anthophyllit und Gedrit, zu fein für das bloße Auge.",
            "Gestein aus länglichen orthorhombischen Amphibolkristallen, in zwei Richtungen spaltbar. Härte 5,5 bis 6, Dichte 3,18 bis 3,37, Brechungsindizes 1,635 bis 1,663. Der Schleifer sucht den Winkel, in dem die Lamellen gemeinsam aufleuchten, und arbeitet nass: Amphibolstaub darf nie eingeatmet werden.",
            "Grönland: Region Nuuk, wo der Mineraloge Giesecke ihn um 1810 meldete; Schmuckmaterial wurde dort 1982 wiedergefunden. Mauretanien: Eine hellere, 2009 beschriebene Varietät versorgt einen Teil des Marktes.",
            "Dem Wurzelchakra und dem dritten Auge sowie dem Schützen zugeordnet. Sein hohes Alter macht ihn für Liebhaber zum Symbol für das Gedächtnis der Erde. Als polierter Cabochon getragen. Kurz mit Wasser reinigen, trocknen, in Sonne oder Mond aufladen. Kein Elixier."
        ),
        "pt" to GemDetails(
            "Rochas antigas, ricas em magnésio, ferro e alumínio, foram enterradas e aquecidas há cerca de 2,8 mil milhões de anos. Primeiro cristalizou uma única anfíbola; ao arrefecer, separou-se em lamelas alternadas de antofilite e gedrite, demasiado finas para se verem a olho nu.",
            "Rocha de cristais alongados de anfíbolas ortorrômbicas, cliváveis em duas direções. Dureza de 5,5 a 6, densidade de 3,18 a 3,37, índices de 1,635 a 1,663. O lapidário procura o ângulo em que as lâminas se acendem juntas e trabalha com água: a poeira de anfíbola nunca deve ser respirada.",
            "Gronelândia: região de Nuuk, onde o mineralogista Giesecke a assinalou por volta de 1810; o material gema foi reencontrado ali em 1982. Mauritânia: uma variedade mais clara, descrita em 2009, abastece parte do mercado.",
            "Associada aos chakras raiz e terceiro olho e ao signo de Sagitário. A sua grande idade faz dela, para os amadores, um símbolo da memória da Terra. Usa-se em cabochão polido. Purificação breve com água e secagem, recarga ao sol ou à lua. Sem elixir."
        ),
        "ru" to GemDetails(
            "Древние породы, богатые магнием, железом и алюминием, были погребены и прогреты около 2,8 миллиарда лет назад. Сначала вырос единый амфибол; остывая, он распался на чередующиеся пластинки антофиллита и жедрита, слишком тонкие для невооружённого глаза.",
            "Порода из вытянутых кристаллов ромбических амфиболов со спайностью в двух направлениях. Твёрдость 5,5–6, плотность 3,18–3,37, показатели 1,635–1,663. Мастер ищет угол, при котором пластинки вспыхивают вместе, и работает с водой: пыль амфибола вдыхать нельзя.",
            "Гренландия: район Нуука, где минералог Гизеке отметил его около 1810 года; ювелирный материал вновь нашли там в 1982 году. Мавритания: более светлая разновидность, описанная в 2009 году, снабжает часть рынка.",
            "Связан с корневой чакрой и третьим глазом, со знаком Стрельца. Из-за огромного возраста любители видят в нём символ памяти Земли. Носят полированным кабошоном. Недолгое очищение водой, затем просушка, подзарядка на солнце или при луне. Эликсир не готовят."
        ),
        "nl" to GemDetails(
            "Oude gesteenten, rijk aan magnesium, ijzer en aluminium, werden ongeveer 2,8 miljard jaar geleden begraven en verhit. Eerst kristalliseerde één amfibool; bij het afkoelen splitste die zich in afwisselende lamellen anthofylliet en gedriet, te fijn voor het blote oog.",
            "Gesteente van langgerekte orthorombische amfiboolkristallen, splijtbaar in twee richtingen. Hardheid 5,5 tot 6, dichtheid 3,18 tot 3,37, indices 1,635 tot 1,663. De slijper zoekt de hoek waarin de lamellen samen oplichten en werkt nat: amfiboolstof mag nooit worden ingeademd.",
            "Groenland: de streek van Nuuk, waar de mineraloog Giesecke het rond 1810 meldde; edelsteenmateriaal werd er in 1982 teruggevonden. Mauritanië: een lichtere variëteit, beschreven in 2009, voorziet een deel van de markt.",
            "Verbonden met het wortelchakra en het derde oog en met Boogschutter. Door zijn hoge leeftijd is het voor liefhebbers een symbool van het geheugen van de aarde. Gedragen als gepolijste cabochon. Kort met water reinigen en drogen, opladen in zon of maan. Geen elixer."
        ),
        "zh" to GemDetails(
            "富含镁、铁、铝的古老岩石在约28亿年前被埋藏并受热。最初结晶出单一的角闪石；冷却时它分离为直闪石与铝直闪石交替的薄层，细到肉眼无法看见。",
            "由长条状斜方角闪石晶体组成的岩石，沿两个方向解理。硬度5.5至6，密度3.18至3.37，折射率1.635至1.663。切割师寻找晶片同时闪光的角度，并须湿法加工：切勿吸入角闪石粉尘。",
            "格陵兰：努克地区，矿物学家吉塞克约于1810年首次报道；1982年在当地重新发现宝石级材料。毛里塔尼亚：2009年描述的较浅色品种供应部分市场。",
            "与海底轮、眉心轮及射手座相关。其悠久年龄使爱好者视之为地球记忆的象征。以抛光弧面佩戴。用水短暂净化后擦干，在阳光或月光下充能。不制作能量水。"
        )
    )
}
