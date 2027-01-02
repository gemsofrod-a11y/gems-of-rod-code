package fr.gemsofrod.encyclopedie.data

/** Rubriques approfondies, lot 46 (nouvelles pierres v10.14) : tektite, oeil-de-chat, grenat-mali, grenat-melanite, triphane. */
object GemDetailsLot46 {
    val data: Map<String, Map<String, GemDetails>> by lazy {
        mapOf(
            "tektite" to tektite(),
            "oeil-de-chat" to oeilDeChat(),
            "grenat-mali" to grenatMali(),
            "grenat-melanite" to grenatMelanite(),
            "triphane" to triphane()
        )
    }

    private fun tektite() = mapOf(
        "fr" to GemDetails(
            "Lors de l'impact, la température dépasse 2 000 °C. Les sédiments de surface fondent, perdent leur eau et sont projetés à des centaines, voire des milliers de kilomètres. Les gouttes se figent en vol et prennent des formes aérodynamiques ; certaines ont fondu une seconde fois en rentrant dans l'atmosphère.",
            "Verre amorphe, sans clivage, à cassure conchoïdale. Dureté 5,5 à 6,5, densité 2,34 à 2,51, indice 1,490 à 1,520. Noir à l'œil nu, brun à verdâtre en lame mince. Les creux de la surface viennent en partie du vol, en partie de l'attaque des sols.",
            "Asie du Sud-Est et Australie : le plus vaste champ, vieux d'environ 790 000 ans, de la Thaïlande et du Viêt Nam au sud de la Chine et à l'Australie. États-Unis : Texas et Géorgie, environ 35 millions d'années. Côte d'Ivoire : environ un million d'années.",
            "Associée au troisième œil et à la couronne, et au signe du Verseau. En Chine ancienne on y voyait la trace du dieu du tonnerre. On la porte brute, en pendentif. Attention aux arêtes vives. Purification à l'eau claire, sans sel ; rechargement au soleil ou à la lune."
        ),
        "en" to GemDetails(
            "During the impact the temperature exceeds 2,000 °C. Surface sediments melt, lose their water and are thrown hundreds or even thousands of kilometres. The drops freeze in flight into aerodynamic shapes; some melted a second time as they re-entered the atmosphere.",
            "Amorphous glass, no cleavage, conchoidal fracture. Hardness 5.5 to 6.5, density 2.34 to 2.51, index 1.490 to 1.520. Black to the eye, brown to greenish in thin section. The surface pits come partly from flight and partly from attack by soils.",
            "South-East Asia and Australia: the largest field, about 790,000 years old, from Thailand and Vietnam to southern China and Australia. United States: Texas and Georgia, about 35 million years. Ivory Coast: about one million years.",
            "Associated with the third eye and crown chakras and with Aquarius. In ancient China it was seen as the trace of the thunder god. Worn rough as a pendant. Beware of sharp edges. Cleanse with clear water, without salt; recharge in sunlight or moonlight."
        ),
        "es" to GemDetails(
            "Durante el impacto la temperatura supera los 2000 °C. Los sedimentos superficiales se funden, pierden el agua y son proyectados a cientos o incluso miles de kilómetros. Las gotas se solidifican en vuelo con formas aerodinámicas; algunas se fundieron por segunda vez al reentrar en la atmósfera.",
            "Vidrio amorfo, sin exfoliación, de fractura concoidea. Dureza de 5,5 a 6,5, densidad de 2,34 a 2,51, índice de 1,490 a 1,520. Negro a simple vista, pardo a verdoso en lámina fina. Los hoyos de la superficie se deben en parte al vuelo y en parte al ataque de los suelos.",
            "Sudeste asiático y Australia: el campo más extenso, de unos 790 000 años, desde Tailandia y Vietnam hasta el sur de China y Australia. Estados Unidos: Texas y Georgia, unos 35 millones de años. Costa de Marfil: cerca de un millón de años.",
            "Asociada a los chakras del tercer ojo y de la corona y al signo de Acuario. En la China antigua se veía en ella la huella del dios del trueno. Se lleva en bruto, como colgante. Cuidado con las aristas vivas. Purificación con agua clara, sin sal; recarga al sol o a la luna."
        ),
        "it" to GemDetails(
            "Durante l'impatto la temperatura supera i 2000 °C. I sedimenti superficiali fondono, perdono l'acqua e vengono scagliati a centinaia, perfino migliaia di chilometri. Le gocce si solidificano in volo in forme aerodinamiche; alcune sono fuse una seconda volta rientrando nell'atmosfera.",
            "Vetro amorfo, senza sfaldatura, a frattura concoide. Durezza da 5,5 a 6,5, densità da 2,34 a 2,51, indice da 1,490 a 1,520. Nero a occhio nudo, da bruno a verdastro in lamina sottile. Le cavità della superficie vengono in parte dal volo, in parte dall'attacco dei suoli.",
            "Sud-est asiatico e Australia: il campo più vasto, di circa 790.000 anni, da Thailandia e Vietnam alla Cina meridionale e all'Australia. Stati Uniti: Texas e Georgia, circa 35 milioni di anni. Costa d'Avorio: circa un milione di anni.",
            "Associata ai chakra del terzo occhio e della corona e al segno dell'Acquario. Nell'antica Cina vi si vedeva la traccia del dio del tuono. Si porta grezza, come pendente. Attenzione agli spigoli vivi. Purificazione con acqua limpida, senza sale; ricarica al sole o alla luna."
        ),
        "de" to GemDetails(
            "Beim Einschlag steigt die Temperatur über 2000 °C. Oberflächensedimente schmelzen, verlieren ihr Wasser und werden Hunderte, ja Tausende Kilometer weit geschleudert. Die Tropfen erstarren im Flug zu aerodynamischen Formen; manche schmolzen beim Wiedereintritt in die Atmosphäre ein zweites Mal.",
            "Amorphes Glas, keine Spaltbarkeit, muscheliger Bruch. Härte 5,5 bis 6,5, Dichte 2,34 bis 2,51, Brechungsindex 1,490 bis 1,520. Mit bloßem Auge schwarz, im Dünnschliff braun bis grünlich. Die Gruben der Oberfläche stammen teils vom Flug, teils vom Angriff der Böden.",
            "Südostasien und Australien: das größte Feld, rund 790 000 Jahre alt, von Thailand und Vietnam bis Südchina und Australien. USA: Texas und Georgia, rund 35 Millionen Jahre. Elfenbeinküste: rund eine Million Jahre.",
            "Dem dritten Auge und dem Kronenchakra sowie dem Wassermann zugeordnet. Im alten China sah man darin die Spur des Donnergottes. Roh als Anhänger getragen. Vorsicht vor scharfen Kanten. Reinigung mit klarem Wasser, ohne Salz; Aufladen in Sonne oder Mond."
        ),
        "pt" to GemDetails(
            "No impacto, a temperatura ultrapassa 2000 °C. Os sedimentos da superfície fundem, perdem a água e são projetados a centenas, até milhares de quilómetros. As gotas solidificam em voo com formas aerodinâmicas; algumas fundiram segunda vez ao reentrar na atmosfera.",
            "Vidro amorfo, sem clivagem, de fratura concoidal. Dureza de 5,5 a 6,5, densidade de 2,34 a 2,51, índice de 1,490 a 1,520. Negro a olho nu, castanho a esverdeado em lâmina fina. As cavidades da superfície vêm em parte do voo, em parte do ataque dos solos.",
            "Sudeste asiático e Austrália: o campo mais vasto, com cerca de 790 000 anos, da Tailândia e do Vietname ao sul da China e à Austrália. Estados Unidos: Texas e Geórgia, cerca de 35 milhões de anos. Costa do Marfim: cerca de um milhão de anos.",
            "Associada aos chakras do terceiro olho e da coroa e ao signo de Aquário. Na China antiga via-se nela o rasto do deus do trovão. Usa-se em bruto, como pendente. Cuidado com as arestas vivas. Purificação com água limpa, sem sal; recarga ao sol ou à lua."
        ),
        "ru" to GemDetails(
            "При ударе температура превышает 2000 °C. Поверхностные осадки плавятся, теряют воду и разлетаются на сотни и даже тысячи километров. Капли застывают в полёте, принимая обтекаемую форму; некоторые оплавились второй раз при входе в атмосферу.",
            "Аморфное стекло, спайности нет, излом раковистый. Твёрдость 5,5–6,5, плотность 2,34–2,51, показатель 1,490–1,520. На глаз чёрный, в тонком срезе бурый или зеленоватый. Ямки на поверхности — отчасти след полёта, отчасти действия почв.",
            "Юго-Восточная Азия и Австралия: самое обширное поле возрастом около 790 000 лет, от Таиланда и Вьетнама до юга Китая и Австралии. США: Техас и Джорджия, около 35 миллионов лет. Кот-д'Ивуар: около миллиона лет.",
            "Связан с третьим глазом и коронной чакрой, со знаком Водолея. В древнем Китае в нём видели след бога грома. Носят необработанным, в кулоне. Осторожно: острые края. Очищение чистой водой, без соли; подзарядка на солнце или при луне."
        ),
        "nl" to GemDetails(
            "Bij de inslag stijgt de temperatuur boven 2000 °C. Oppervlaktesedimenten smelten, verliezen hun water en worden honderden, zelfs duizenden kilometers weggeslingerd. De druppels stollen tijdens de vlucht in aerodynamische vormen; sommige smolten een tweede keer bij terugkeer in de atmosfeer.",
            "Amorf glas, geen splijting, schelpvormige breuk. Hardheid 5,5 tot 6,5, dichtheid 2,34 tot 2,51, index 1,490 tot 1,520. Met het blote oog zwart, in dunne plak bruin tot groenachtig. De putjes komen deels van de vlucht, deels van aantasting door de bodem.",
            "Zuidoost-Azië en Australië: het grootste veld, ongeveer 790.000 jaar oud, van Thailand en Vietnam tot Zuid-China en Australië. Verenigde Staten: Texas en Georgia, ongeveer 35 miljoen jaar. Ivoorkust: ongeveer een miljoen jaar.",
            "Verbonden met het derde oog en het kruinchakra en met Waterman. In het oude China zag men er het spoor van de dondergod in. Ruw gedragen als hanger. Let op scherpe randen. Reinigen met helder water, zonder zout; opladen in zon of maan."
        ),
        "zh" to GemDetails(
            "撞击时温度超过2000°C。地表沉积物熔化、失水，被抛射到数百乃至数千公里之外。液滴在飞行中凝固成流线型；有些在重返大气层时再次熔化。",
            "非晶质玻璃，无解理，贝壳状断口。硬度5.5至6.5，密度2.34至2.51，折射率1.490至1.520。肉眼看为黑色，薄片呈褐色至淡绿色。表面凹坑部分源于飞行，部分源于土壤侵蚀。",
            "东南亚与澳大利亚：最大的散布区，约79万年，从泰国、越南延伸至中国南部和澳大利亚。美国：得克萨斯州和佐治亚州，约3500万年。科特迪瓦：约100万年。",
            "与眉心轮、顶轮及水瓶座相关。在中国古代，它被视为雷神留下的痕迹，称“雷公墨”。常以原石作吊坠。小心锋利边缘。用清水净化，不用盐；在阳光或月光下充能。"
        )
    )

    private fun oeilDeChat() = mapOf(
        "fr" to GemDetails(
            "Le chrysobéryl naît dans des pegmatites et des roches métamorphiques où béryllium et aluminium se rencontrent. Pendant la croissance ou le refroidissement, d'innombrables tubes ou aiguilles de rutile s'alignent dans une même direction. La taille en cabochon les fait travailler ensemble comme un miroir courbe.",
            "Système orthorhombique, clivage bon dans une direction, rarement gênant. Dureté 8,5, densité 3,69 à 3,81, indices 1,739 à 1,770. Le lapidaire oriente la base parallèlement aux aiguilles et garde un dôme assez haut. Cette dureté en fait une gemme de bague idéale.",
            "Sri Lanka : graviers de Ratnapura, origine historique des plus belles pierres. Brésil : Minas Gerais. Inde : Kerala et Odisha. Tanzanie : Tunduru. Madagascar en fournit aussi.",
            "Liée au plexus solaire et au troisième œil, et au signe des Poissons. Dans l'astrologie indienne, elle est la gemme de Ketu et se porte après conseil. On la met en bague ou en pendentif. Purification à l'eau claire, rechargement au soleil."
        ),
        "en" to GemDetails(
            "Chrysoberyl is born in pegmatites and metamorphic rocks where beryllium and aluminium meet. During growth or cooling, countless tubes or rutile needles align in one direction. Cabochon cutting makes them work together like a curved mirror.",
            "Orthorhombic system, good cleavage in one direction, rarely troublesome. Hardness 8.5, density 3.69 to 3.81, indices 1.739 to 1.770. The cutter sets the base parallel to the needles and keeps a fairly high dome. This hardness makes it an ideal ring gem.",
            "Sri Lanka: the gravels of Ratnapura, historic source of the finest stones. Brazil: Minas Gerais. India: Kerala and Odisha. Tanzania: Tunduru. Madagascar also supplies some.",
            "Linked to the solar plexus and third eye chakras and to Pisces. In Indian astrology it is the gem of Ketu and is worn after advice. Set in a ring or pendant. Cleanse with clear water, recharge in sunlight."
        ),
        "es" to GemDetails(
            "El crisoberilo nace en pegmatitas y rocas metamórficas donde se encuentran el berilio y el aluminio. Durante el crecimiento o el enfriamiento, innumerables tubos o agujas de rutilo se alinean en una misma dirección. La talla en cabujón los hace trabajar juntos como un espejo curvo.",
            "Sistema ortorrómbico, buena exfoliación en una dirección, rara vez molesta. Dureza 8,5, densidad de 3,69 a 3,81, índices de 1,739 a 1,770. El lapidario orienta la base paralela a las agujas y conserva una cúpula bastante alta. Esa dureza la hace ideal para anillos.",
            "Sri Lanka: gravas de Ratnapura, origen histórico de las piedras más bellas. Brasil: Minas Gerais. India: Kerala y Odisha. Tanzania: Tunduru. Madagascar también la suministra.",
            "Vinculado a los chakras del plexo solar y del tercer ojo y al signo de Piscis. En la astrología india es la gema de Ketu y se lleva tras consejo. Se monta en anillo o colgante. Purificación con agua clara, recarga al sol."
        ),
        "it" to GemDetails(
            "Il crisoberillo nasce in pegmatiti e rocce metamorfiche dove si incontrano berillio e alluminio. Durante la crescita o il raffreddamento, innumerevoli tubi o aghi di rutilo si allineano in una stessa direzione. Il taglio a cabochon li fa lavorare insieme come uno specchio curvo.",
            "Sistema ortorombico, buona sfaldatura in una direzione, raramente fastidiosa. Durezza 8,5, densità da 3,69 a 3,81, indici da 1,739 a 1,770. Il lapidario orienta la base parallela agli aghi e mantiene una cupola piuttosto alta. Questa durezza ne fa una gemma ideale per anelli.",
            "Sri Lanka: ghiaie di Ratnapura, origine storica delle pietre più belle. Brasile: Minas Gerais. India: Kerala e Odisha. Tanzania: Tunduru. Anche il Madagascar ne fornisce.",
            "Legato ai chakra del plesso solare e del terzo occhio e al segno dei Pesci. Nell'astrologia indiana è la gemma di Ketu e si porta dopo un consiglio. Si monta all'anello o come pendente. Purificazione con acqua limpida, ricarica al sole."
        ),
        "de" to GemDetails(
            "Chrysoberyll entsteht in Pegmatiten und metamorphen Gesteinen, wo Beryllium und Aluminium zusammentreffen. Beim Wachsen oder Abkühlen richten sich unzählige Röhrchen oder Rutilnadeln in einer Richtung aus. Der Cabochonschliff lässt sie wie einen gewölbten Spiegel zusammenwirken.",
            "Orthorhombisches System, gute Spaltbarkeit in einer Richtung, selten störend. Härte 8,5, Dichte 3,69 bis 3,81, Brechungsindizes 1,739 bis 1,770. Der Schleifer legt die Basis parallel zu den Nadeln und lässt eine recht hohe Kuppel. Diese Härte macht ihn zum idealen Ringstein.",
            "Sri Lanka: Kiese von Ratnapura, historische Herkunft der schönsten Steine. Brasilien: Minas Gerais. Indien: Kerala und Odisha. Tansania: Tunduru. Auch Madagaskar liefert ihn.",
            "Dem Solarplexuschakra und dem dritten Auge sowie den Fischen zugeordnet. In der indischen Astrologie ist es der Stein Ketus und wird nach Beratung getragen. In Ring oder Anhänger gefasst. Reinigung mit klarem Wasser, Aufladen in der Sonne."
        ),
        "pt" to GemDetails(
            "O crisoberilo nasce em pegmatitos e rochas metamórficas onde se encontram berílio e alumínio. Durante o crescimento ou o arrefecimento, inúmeros tubos ou agulhas de rútilo alinham-se numa mesma direção. A lapidação em cabochão fá-los trabalhar juntos como um espelho curvo.",
            "Sistema ortorrômbico, boa clivagem numa direção, raramente incómoda. Dureza 8,5, densidade de 3,69 a 3,81, índices de 1,739 a 1,770. O lapidário orienta a base paralela às agulhas e mantém uma cúpula bastante alta. Esta dureza torna-o ideal para anéis.",
            "Sri Lanka: cascalhos de Ratnapura, origem histórica das pedras mais belas. Brasil: Minas Gerais. Índia: Kerala e Odisha. Tanzânia: Tunduru. Madagáscar também o fornece.",
            "Ligado aos chakras do plexo solar e do terceiro olho e ao signo de Peixes. Na astrologia indiana é a gema de Ketu e usa-se após aconselhamento. Monta-se em anel ou pendente. Purificação com água limpa, recarga ao sol."
        ),
        "ru" to GemDetails(
            "Хризоберилл рождается в пегматитах и метаморфических породах, где встречаются бериллий и алюминий. При росте или остывании бесчисленные трубочки или иглы рутила выстраиваются в одном направлении. В кабошоне они работают вместе, как изогнутое зеркало.",
            "Ромбическая сингония, хорошая спайность в одном направлении, редко мешающая. Твёрдость 8,5, плотность 3,69–3,81, показатели 1,739–1,770. Мастер ставит основание параллельно иглам и сохраняет довольно высокий купол. Такая твёрдость идеальна для кольца.",
            "Шри-Ланка: галечники Ратнапуры, исторический источник лучших камней. Бразилия: Минас-Жерайс. Индия: Керала и Одиша. Танзания: Тундуру. Поставляет его и Мадагаскар.",
            "Связан с солнечным сплетением и третьим глазом, со знаком Рыб. В индийской астрологии это камень Кету, его носят после совета. Вставляют в кольцо или кулон. Очищение чистой водой, подзарядка на солнце."
        ),
        "nl" to GemDetails(
            "Chrysoberil ontstaat in pegmatieten en metamorfe gesteenten waar beryllium en aluminium samenkomen. Tijdens groei of afkoeling richten talloze buisjes of rutielnaalden zich in één richting. De cabochonslijping laat ze samenwerken als een gebogen spiegel.",
            "Orthorombisch stelsel, goede splijting in één richting, zelden hinderlijk. Hardheid 8,5, dichtheid 3,69 tot 3,81, indices 1,739 tot 1,770. De slijper legt de basis evenwijdig aan de naalden en houdt een vrij hoge koepel. Die hardheid maakt hem ideaal voor ringen.",
            "Sri Lanka: het grind van Ratnapura, historische herkomst van de mooiste stenen. Brazilië: Minas Gerais. India: Kerala en Odisha. Tanzania: Tunduru. Ook Madagaskar levert hem.",
            "Verbonden met het zonnevlechtchakra en het derde oog en met Vissen. In de Indiase astrologie is hij de steen van Ketu en draagt men hem na advies. Gezet in een ring of hanger. Reinigen met helder water, opladen in de zon."
        ),
        "zh" to GemDetails(
            "金绿宝石形成于铍与铝相遇的伟晶岩和变质岩中。在生长或冷却过程中，无数细管或金红石针沿同一方向排列。弧面切磨使它们如曲面镜般共同反光。",
            "斜方晶系，一个方向解理良好，通常无碍。硬度8.5，密度3.69至3.81，折射率1.739至1.770。切割师使底面与针状体平行，并保留较高的圆顶。这样的硬度使它成为理想的戒指宝石。",
            "斯里兰卡：拉特纳普拉砾石层，最美猫眼石的历史产地。巴西：米纳斯吉拉斯州。印度：喀拉拉邦和奥里萨邦。坦桑尼亚：通杜鲁。马达加斯加亦有产出。",
            "与太阳神经丛、眉心轮及双鱼座相关。在印度占星术中，它是计都（Ketu）的宝石，须经指点后佩戴。可镶为戒指或吊坠。用清水净化，在阳光下充能。"
        )
    )

    private fun grenatMali() = mapOf(
        "fr" to GemDetails(
            "Une roche volcanique, la dolérite, a traversé des calcaires au Jurassique et les a cuits à son contact. Le calcium du calcaire s'est combiné à l'aluminium, au fer et à la silice. Les cristaux ont grandi par couches plus ou moins riches en fer, d'où leurs zones de couleur.",
            "Système cubique, cristaux à douze ou vingt-quatre faces. Aucun clivage, dureté 6,5 à 7,5, densité 3,63 à 3,70, indice 1,752 à 1,782. Ces valeurs se placent entre celles du grossulaire et de l'andradite. La plus grosse pierre taillée citée par le GIA en 1995 pesait 57,5 carats, brune.",
            "Mali : région de Kayes, autour de Diakon et de Sandaré, seule source commerciale de ce grenat. Les pierres de bonne taille, vertes et propres, restent rares ; les tons jaunes et bruns sont plus fréquents.",
            "Associé aux chakras du plexus solaire et du cœur, et au signe du Capricorne, comme les autres grenats. On le choisit pour retrouver de l'élan. Il se porte en bague ou en pendentif. Purification à l'eau claire, rechargement au soleil."
        ),
        "en" to GemDetails(
            "A volcanic rock, dolerite, pushed through limestones in the Jurassic and baked them on contact. Calcium from the limestone combined with aluminium, iron and silica. The crystals grew in layers more or less rich in iron, hence their colour zones.",
            "Cubic system, crystals with twelve or twenty-four faces. No cleavage, hardness 6.5 to 7.5, density 3.63 to 3.70, index 1.752 to 1.782. These values lie between those of grossular and andradite. The largest cut stone cited by the GIA in 1995 weighed 57.5 carats and was brown.",
            "Mali: Kayes region, around Diakon and Sandaré, the only commercial source of this garnet. Clean green stones of good size remain rare; yellow and brown tones are more common.",
            "Associated with the solar plexus and heart chakras and with Capricorn, like other garnets. Chosen to regain drive. Worn as a ring or pendant. Cleanse with clear water, recharge in sunlight."
        ),
        "es" to GemDetails(
            "Una roca volcánica, la dolerita, atravesó calizas en el Jurásico y las coció por contacto. El calcio de la caliza se combinó con aluminio, hierro y sílice. Los cristales crecieron en capas más o menos ricas en hierro, de ahí sus zonas de color.",
            "Sistema cúbico, cristales de doce o veinticuatro caras. Sin exfoliación, dureza de 6,5 a 7,5, densidad de 3,63 a 3,70, índice de 1,752 a 1,782. Estos valores se sitúan entre los de la grosularia y la andradita. La mayor piedra tallada citada por el GIA en 1995 pesaba 57,5 quilates y era parda.",
            "Malí: región de Kayes, en torno a Diakon y Sandaré, única fuente comercial de este granate. Las piedras verdes, limpias y de buen tamaño siguen siendo raras; los tonos amarillos y pardos son más frecuentes.",
            "Asociado a los chakras del plexo solar y del corazón y al signo de Capricornio, como los demás granates. Se elige para recuperar el impulso. Se lleva en anillo o colgante. Purificación con agua clara, recarga al sol."
        ),
        "it" to GemDetails(
            "Una roccia vulcanica, la dolerite, ha attraversato dei calcari nel Giurassico e li ha cotti per contatto. Il calcio del calcare si è combinato con alluminio, ferro e silice. I cristalli sono cresciuti a strati più o meno ricchi di ferro, da cui le zone di colore.",
            "Sistema cubico, cristalli a dodici o ventiquattro facce. Nessuna sfaldatura, durezza da 6,5 a 7,5, densità da 3,63 a 3,70, indice da 1,752 a 1,782. Questi valori si collocano tra quelli della grossularia e dell'andradite. La pietra tagliata più grande citata dal GIA nel 1995 pesava 57,5 carati ed era bruna.",
            "Mali: regione di Kayes, intorno a Diakon e Sandaré, unica fonte commerciale di questo granato. Le pietre verdi, pulite e di buona dimensione restano rare; i toni gialli e bruni sono più frequenti.",
            "Associato ai chakra del plesso solare e del cuore e al segno del Capricorno, come gli altri granati. Lo si sceglie per ritrovare slancio. Si porta all'anello o come pendente. Purificazione con acqua limpida, ricarica al sole."
        ),
        "de" to GemDetails(
            "Ein vulkanisches Gestein, Dolerit, durchdrang im Jura Kalksteine und buk sie beim Kontakt. Das Kalzium des Kalks verband sich mit Aluminium, Eisen und Kieselsäure. Die Kristalle wuchsen in mehr oder weniger eisenreichen Schichten, daher ihre Farbzonen.",
            "Kubisches System, Kristalle mit zwölf oder vierundzwanzig Flächen. Keine Spaltbarkeit, Härte 6,5 bis 7,5, Dichte 3,63 bis 3,70, Brechungsindex 1,752 bis 1,782. Diese Werte liegen zwischen Grossular und Andradit. Der größte 1995 vom GIA genannte geschliffene Stein wog 57,5 Karat und war braun.",
            "Mali: Region Kayes, um Diakon und Sandaré, einzige kommerzielle Quelle dieses Granats. Reine grüne Steine guter Größe bleiben selten; gelbe und braune Töne sind häufiger.",
            "Wie andere Granate dem Solarplexus- und dem Herzchakra sowie dem Steinbock zugeordnet. Man wählt ihn, um neuen Schwung zu finden. Als Ring oder Anhänger getragen. Reinigung mit klarem Wasser, Aufladen in der Sonne."
        ),
        "pt" to GemDetails(
            "Uma rocha vulcânica, o dolerito, atravessou calcários no Jurássico e cozeu-os por contacto. O cálcio do calcário combinou-se com alumínio, ferro e sílica. Os cristais cresceram em camadas mais ou menos ricas em ferro, daí as suas zonas de cor.",
            "Sistema cúbico, cristais de doze ou vinte e quatro faces. Sem clivagem, dureza de 6,5 a 7,5, densidade de 3,63 a 3,70, índice de 1,752 a 1,782. Estes valores situam-se entre os da grossulária e os da andradite. A maior pedra lapidada citada pelo GIA em 1995 pesava 57,5 quilates e era castanha.",
            "Mali: região de Kayes, em torno de Diakon e Sandaré, única fonte comercial desta granada. As pedras verdes, limpas e de bom tamanho continuam raras; os tons amarelos e castanhos são mais frequentes.",
            "Associada aos chakras do plexo solar e do coração e ao signo de Capricórnio, como as outras granadas. Escolhe-se para recuperar o ímpeto. Usa-se em anel ou pendente. Purificação com água limpa, recarga ao sol."
        ),
        "ru" to GemDetails(
            "Вулканическая порода, долерит, в юрском периоде прорвала известняки и прокалила их на контакте. Кальций известняка соединился с алюминием, железом и кремнезёмом. Кристаллы росли слоями с разным содержанием железа, отсюда цветовые зоны.",
            "Кубическая сингония, кристаллы с двенадцатью или двадцатью четырьмя гранями. Спайности нет, твёрдость 6,5–7,5, плотность 3,63–3,70, показатель 1,752–1,782. Эти значения лежат между гроссуляром и андрадитом. Самый крупный огранённый камень, упомянутый GIA в 1995 году, весил 57,5 карата и был бурым.",
            "Мали: область Каес, окрестности Дьякона и Сандаре, единственный промышленный источник этого граната. Чистые зелёные камни хорошего размера редки; жёлтые и бурые тона встречаются чаще.",
            "Связан с чакрами солнечного сплетения и сердца и, как другие гранаты, со знаком Козерога. Его выбирают, чтобы вернуть порыв. Носят в кольце или кулоне. Очищение чистой водой, подзарядка на солнце."
        ),
        "nl" to GemDetails(
            "Een vulkanisch gesteente, doleriet, drong in het Jura door kalksteen en bakte die bij het contact. Het calcium van de kalk verbond zich met aluminium, ijzer en kiezelzuur. De kristallen groeiden in lagen met meer of minder ijzer, vandaar hun kleurzones.",
            "Kubisch stelsel, kristallen met twaalf of vierentwintig vlakken. Geen splijting, hardheid 6,5 tot 7,5, dichtheid 3,63 tot 3,70, index 1,752 tot 1,782. Die waarden liggen tussen grossulaar en andradiet. De grootste geslepen steen die het GIA in 1995 noemde woog 57,5 karaat en was bruin.",
            "Mali: de regio Kayes, rond Diakon en Sandaré, de enige commerciële bron van deze granaat. Zuivere groene stenen van goed formaat blijven zeldzaam; gele en bruine tinten komen vaker voor.",
            "Net als andere granaten verbonden met het zonnevlecht- en het hartchakra en met Steenbok. Men kiest hem om elan terug te vinden. Gedragen als ring of hanger. Reinigen met helder water, opladen in de zon."
        ),
        "zh" to GemDetails(
            "侏罗纪时期，一种名为粒玄岩的火成岩侵入石灰岩，并在接触处将其烘烤。石灰岩中的钙与铝、铁和二氧化硅结合。晶体以含铁量不同的层次生长，因而形成色带。",
            "等轴晶系，晶体有十二或二十四个面。无解理，硬度6.5至7.5，密度3.63至3.70，折射率1.752至1.782。这些数值介于钙铝榴石与钙铁榴石之间。GIA在1995年提到的最大刻面宝石重57.5克拉，为褐色。",
            "马里：卡伊地区迪亚孔和桑达雷周边，是这种石榴石唯一的商业产地。大颗、洁净的绿色宝石仍然稀少；黄色和褐色较常见。",
            "与其他石榴石一样，与太阳神经丛、心轮及摩羯座相关。人们选择它来重拾冲劲。可作戒指或吊坠。用清水净化，在阳光下充能。"
        )
    )

    private fun grenatMelanite() = mapOf(
        "fr" to GemDetails(
            "Elle cristallise surtout dans des laves et des roches magmatiques pauvres en silice mais riches en calcium, en fer et en titane, et au contact de calcaires chauffés par le magma. Le titane prend une partie de la place du fer et rend le cristal noir.",
            "Système cubique, beaux dodécaèdres à faces striées. Aucun clivage, cassure conchoïdale, dureté 6,5 à 7. Densité 3,70 à 4,10, indice 1,855 à 1,895, l'un des plus élevés parmi les grenats. Elle prend un poli presque métallique.",
            "Italie : Frascati, dans les monts Albains, au sud de Rome, localité classique. Mali : région de Kayes, cristaux nets et brillants, aujourd'hui courants chez les collectionneurs. États-Unis : San Benito, en Californie.",
            "Associée au chakra racine et au signe du Scorpion. On la choisit pour traverser une période sombre en gardant les pieds sur terre. Elle se porte en bague, en pendentif ou en perles. Purification à l'eau claire, rechargement au soleil."
        ),
        "en" to GemDetails(
            "It crystallises mainly in lavas and igneous rocks poor in silica but rich in calcium, iron and titanium, and at the contact of limestones heated by magma. Titanium takes part of the place of iron and turns the crystal black.",
            "Cubic system, fine dodecahedra with striated faces. No cleavage, conchoidal fracture, hardness 6.5 to 7. Density 3.70 to 4.10, index 1.855 to 1.895, one of the highest among garnets. It takes an almost metallic polish.",
            "Italy: Frascati in the Alban Hills south of Rome, a classic locality. Mali: Kayes region, sharp bright crystals now common among collectors. United States: San Benito, California.",
            "Associated with the root chakra and with Scorpio. Chosen to get through a dark period while keeping one's feet on the ground. Worn as a ring, pendant or beads. Cleanse with clear water, recharge in sunlight."
        ),
        "es" to GemDetails(
            "Cristaliza sobre todo en lavas y rocas magmáticas pobres en sílice pero ricas en calcio, hierro y titanio, y en el contacto de calizas calentadas por el magma. El titanio ocupa parte del lugar del hierro y vuelve negro el cristal.",
            "Sistema cúbico, bellos dodecaedros de caras estriadas. Sin exfoliación, fractura concoidea, dureza de 6,5 a 7. Densidad de 3,70 a 4,10, índice de 1,855 a 1,895, uno de los más altos entre los granates. Admite un pulido casi metálico.",
            "Italia: Frascati, en los montes Albanos, al sur de Roma, localidad clásica. Malí: región de Kayes, cristales nítidos y brillantes, hoy corrientes entre los coleccionistas. Estados Unidos: San Benito, en California.",
            "Asociada al chakra raíz y al signo de Escorpio. Se elige para atravesar una época oscura con los pies en la tierra. Se lleva en anillo, colgante o cuentas. Purificación con agua clara, recarga al sol."
        ),
        "it" to GemDetails(
            "Cristallizza soprattutto in lave e rocce magmatiche povere di silice ma ricche di calcio, ferro e titanio, e al contatto di calcari riscaldati dal magma. Il titanio prende parte del posto del ferro e rende nero il cristallo.",
            "Sistema cubico, bei dodecaedri dalle facce striate. Nessuna sfaldatura, frattura concoide, durezza da 6,5 a 7. Densità da 3,70 a 4,10, indice da 1,855 a 1,895, tra i più alti dei granati. Prende una lucidatura quasi metallica.",
            "Italia: Frascati, nei Colli Albani, a sud di Roma, località classica. Mali: regione di Kayes, cristalli netti e brillanti, oggi comuni tra i collezionisti. Stati Uniti: San Benito, in California.",
            "Associata al chakra della radice e al segno dello Scorpione. La si sceglie per attraversare un periodo buio con i piedi per terra. Si porta all'anello, come pendente o in perle. Purificazione con acqua limpida, ricarica al sole."
        ),
        "de" to GemDetails(
            "Er kristallisiert vor allem in Laven und magmatischen Gesteinen, die arm an Kieselsäure, aber reich an Kalzium, Eisen und Titan sind, sowie am Kontakt zu vom Magma erhitzten Kalksteinen. Titan nimmt teilweise den Platz des Eisens ein und macht den Kristall schwarz.",
            "Kubisches System, schöne Dodekaeder mit gestreiften Flächen. Keine Spaltbarkeit, muscheliger Bruch, Härte 6,5 bis 7. Dichte 3,70 bis 4,10, Brechungsindex 1,855 bis 1,895, einer der höchsten unter den Granaten. Er nimmt eine fast metallische Politur an.",
            "Italien: Frascati in den Albaner Bergen südlich von Rom, ein klassischer Fundort. Mali: Region Kayes, scharfe, glänzende Kristalle, heute bei Sammlern verbreitet. USA: San Benito, Kalifornien.",
            "Dem Wurzelchakra und dem Skorpion zugeordnet. Man wählt ihn, um eine dunkle Zeit mit beiden Beinen auf der Erde zu durchstehen. Als Ring, Anhänger oder Perlen getragen. Reinigung mit klarem Wasser, Aufladen in der Sonne."
        ),
        "pt" to GemDetails(
            "Cristaliza sobretudo em lavas e rochas magmáticas pobres em sílica mas ricas em cálcio, ferro e titânio, e no contacto de calcários aquecidos pelo magma. O titânio toma parte do lugar do ferro e torna o cristal negro.",
            "Sistema cúbico, belos dodecaedros de faces estriadas. Sem clivagem, fratura concoidal, dureza de 6,5 a 7. Densidade de 3,70 a 4,10, índice de 1,855 a 1,895, um dos mais altos entre as granadas. Aceita um polimento quase metálico.",
            "Itália: Frascati, nos montes Albanos, a sul de Roma, localidade clássica. Mali: região de Kayes, cristais nítidos e brilhantes, hoje correntes entre colecionadores. Estados Unidos: San Benito, na Califórnia.",
            "Associada ao chakra raiz e ao signo de Escorpião. Escolhe-se para atravessar um período sombrio com os pés na terra. Usa-se em anel, pendente ou contas. Purificação com água limpa, recarga ao sol."
        ),
        "ru" to GemDetails(
            "Он кристаллизуется главным образом в лавах и магматических породах, бедных кремнезёмом, но богатых кальцием, железом и титаном, а также на контакте с известняками, прогретыми магмой. Титан занимает часть места железа и делает кристалл чёрным.",
            "Кубическая сингония, красивые додекаэдры со штрихованными гранями. Спайности нет, излом раковистый, твёрдость 6,5–7. Плотность 3,70–4,10, показатель 1,855–1,895 — один из самых высоких среди гранатов. Принимает почти металлическую полировку.",
            "Италия: Фраскати в Альбанских горах к югу от Рима, классическое место. Мали: область Каес, чёткие блестящие кристаллы, ныне обычные у коллекционеров. США: Сан-Бенито в Калифорнии.",
            "Связан с корневой чакрой и знаком Скорпиона. Его выбирают, чтобы пройти тёмный период, твёрдо стоя на земле. Носят в кольце, кулоне или бусинах. Очищение чистой водой, подзарядка на солнце."
        ),
        "nl" to GemDetails(
            "Hij kristalliseert vooral in lava's en stollingsgesteenten die arm zijn aan kiezelzuur maar rijk aan calcium, ijzer en titanium, en op het contact met kalksteen die door magma is verhit. Titanium neemt een deel van de plaats van ijzer in en maakt het kristal zwart.",
            "Kubisch stelsel, mooie dodecaëders met gestreepte vlakken. Geen splijting, schelpvormige breuk, hardheid 6,5 tot 7. Dichtheid 3,70 tot 4,10, index 1,855 tot 1,895, een van de hoogste onder de granaten. Hij neemt een bijna metalen polijsting aan.",
            "Italië: Frascati in de Albaanse heuvels ten zuiden van Rome, een klassieke vindplaats. Mali: de regio Kayes, scherpe glanzende kristallen, nu gangbaar bij verzamelaars. Verenigde Staten: San Benito, Californië.",
            "Verbonden met het wortelchakra en met Schorpioen. Men kiest hem om een donkere periode door te komen met beide voeten op de grond. Gedragen als ring, hanger of kralen. Reinigen met helder water, opladen in de zon."
        ),
        "zh" to GemDetails(
            "它主要结晶于贫硅而富钙、铁、钛的熔岩和岩浆岩中，也见于被岩浆加热的石灰岩接触带。钛部分取代铁的位置，使晶体变黑。",
            "等轴晶系，常呈带条纹晶面的漂亮十二面体。无解理，贝壳状断口，硬度6.5至7。密度3.70至4.10，折射率1.855至1.895，在石榴石中名列前茅。抛光后近乎金属光泽。",
            "意大利：罗马以南阿尔巴诺丘陵的弗拉斯卡蒂，经典产地。马里：卡伊地区，晶形锐利明亮，如今在收藏家中很常见。美国：加利福尼亚州圣贝尼托。",
            "与海底轮及天蝎座相关。人们选择它，以便脚踏实地度过黑暗时期。可作戒指、吊坠或珠子。用清水净化，在阳光下充能。"
        )
    )

    private fun triphane() = mapOf(
        "fr" to GemDetails(
            "Le spodumène se forme dans les pegmatites, ces filons à très gros cristaux où se concentrent les éléments rares en fin de refroidissement, ici le lithium. Des cristaux plats et striés de plusieurs dizaines de centimètres y poussent. De faibles traces de fer donnent le jaune.",
            "Système monoclinique, longs cristaux aplatis et striés. Clivage parfait dans deux directions proches de l'angle droit. Dureté 6,5 à 7, densité 3,15 à 3,21, indices 1,657 à 1,681. Le lapidaire incline la table par rapport aux clivages et chauffe le moins possible.",
            "Afghanistan : Nouristan, grands cristaux jaunes et incolores. Pakistan : régions voisines. Brésil : Minas Gerais. Madagascar en donne aussi. Aux États-Unis, la Caroline du Nord et le Dakota du Sud l'ont exploité pour le lithium.",
            "Lié aux chakras du plexus solaire et de la couronne, et au signe du Lion. On le choisit pour éclairer une décision. Il se porte plutôt en pendentif ou en boucles d'oreilles. Purification brève à l'eau, sans sel ; rechargement à la lune, car le soleil peut le pâlir."
        ),
        "en" to GemDetails(
            "Spodumene forms in pegmatites, veins of very large crystals where rare elements, here lithium, gather at the end of cooling. Flat striated crystals several tens of centimetres long grow there. Slight traces of iron give the yellow.",
            "Monoclinic system, long flattened striated crystals. Perfect cleavage in two directions close to a right angle. Hardness 6.5 to 7, density 3.15 to 3.21, indices 1.657 to 1.681. The cutter tilts the table relative to the cleavages and keeps heat to a minimum.",
            "Afghanistan: Nuristan, large yellow and colourless crystals. Pakistan: neighbouring regions. Brazil: Minas Gerais. Madagascar also yields it. In the United States, North Carolina and South Dakota mined it for lithium.",
            "Linked to the solar plexus and crown chakras and to Leo. Chosen to shed light on a decision. Best worn as a pendant or earrings. Cleanse briefly with water, without salt; recharge in moonlight, as the sun may fade it."
        ),
        "es" to GemDetails(
            "El espodumeno se forma en las pegmatitas, filones de cristales muy grandes donde se concentran los elementos raros al final del enfriamiento, aquí el litio. Allí crecen cristales planos y estriados de varias decenas de centímetros. Ligeras trazas de hierro dan el amarillo.",
            "Sistema monoclínico, largos cristales aplanados y estriados. Exfoliación perfecta en dos direcciones cercanas al ángulo recto. Dureza de 6,5 a 7, densidad de 3,15 a 3,21, índices de 1,657 a 1,681. El lapidario inclina la tabla respecto a las exfoliaciones y calienta lo menos posible.",
            "Afganistán: Nuristán, grandes cristales amarillos e incoloros. Pakistán: regiones vecinas. Brasil: Minas Gerais. Madagascar también la produce. En Estados Unidos, Carolina del Norte y Dakota del Sur la explotaron por el litio.",
            "Vinculada a los chakras del plexo solar y de la corona y al signo de Leo. Se elige para iluminar una decisión. Se lleva mejor en colgante o pendientes. Purificación breve con agua, sin sal; recarga a la luna, pues el sol puede palidecerla."
        ),
        "it" to GemDetails(
            "Lo spodumene si forma nelle pegmatiti, filoni a cristalli grandissimi dove a fine raffreddamento si concentrano gli elementi rari, qui il litio. Vi crescono cristalli piatti e striati di varie decine di centimetri. Lievi tracce di ferro danno il giallo.",
            "Sistema monoclino, lunghi cristalli appiattiti e striati. Sfaldatura perfetta in due direzioni vicine all'angolo retto. Durezza da 6,5 a 7, densità da 3,15 a 3,21, indici da 1,657 a 1,681. Il lapidario inclina la tavola rispetto alle sfaldature e scalda il meno possibile.",
            "Afghanistan: Nuristan, grandi cristalli gialli e incolori. Pakistan: regioni vicine. Brasile: Minas Gerais. Anche il Madagascar ne dà. Negli Stati Uniti, Carolina del Nord e Dakota del Sud l'hanno estratto per il litio.",
            "Legato ai chakra del plesso solare e della corona e al segno del Leone. Lo si sceglie per illuminare una decisione. Si porta preferibilmente come pendente o orecchini. Purificazione breve con acqua, senza sale; ricarica alla luna, perché il sole può sbiadirlo."
        ),
        "de" to GemDetails(
            "Spodumen entsteht in Pegmatiten, Gängen mit sehr großen Kristallen, in denen sich am Ende der Abkühlung seltene Elemente sammeln, hier Lithium. Dort wachsen flache, gestreifte Kristalle von mehreren zehn Zentimetern. Geringe Eisenspuren ergeben das Gelb.",
            "Monoklines System, lange, abgeflachte, gestreifte Kristalle. Vollkommene Spaltbarkeit in zwei fast rechtwinkligen Richtungen. Härte 6,5 bis 7, Dichte 3,15 bis 3,21, Brechungsindizes 1,657 bis 1,681. Der Schleifer neigt die Tafel gegen die Spaltflächen und erwärmt so wenig wie möglich.",
            "Afghanistan: Nuristan, große gelbe und farblose Kristalle. Pakistan: benachbarte Gebiete. Brasilien: Minas Gerais. Auch Madagaskar liefert ihn. In den USA bauten North Carolina und South Dakota ihn wegen des Lithiums ab.",
            "Dem Solarplexus- und dem Kronenchakra sowie dem Löwen zugeordnet. Man wählt ihn, um eine Entscheidung zu erhellen. Am besten als Anhänger oder Ohrringe getragen. Kurz mit Wasser reinigen, ohne Salz; im Mondlicht aufladen, da die Sonne ihn ausbleichen kann."
        ),
        "pt" to GemDetails(
            "O espodumeno forma-se nos pegmatitos, filões de cristais muito grandes onde se concentram os elementos raros no fim do arrefecimento, aqui o lítio. Crescem ali cristais achatados e estriados de várias dezenas de centímetros. Ligeiros vestígios de ferro dão o amarelo.",
            "Sistema monoclínico, longos cristais achatados e estriados. Clivagem perfeita em duas direções próximas do ângulo reto. Dureza de 6,5 a 7, densidade de 3,15 a 3,21, índices de 1,657 a 1,681. O lapidário inclina a mesa em relação às clivagens e aquece o menos possível.",
            "Afeganistão: Nuristão, grandes cristais amarelos e incolores. Paquistão: regiões vizinhas. Brasil: Minas Gerais. Madagáscar também a produz. Nos Estados Unidos, a Carolina do Norte e a Dakota do Sul exploraram-na pelo lítio.",
            "Ligada aos chakras do plexo solar e da coroa e ao signo de Leão. Escolhe-se para iluminar uma decisão. Usa-se de preferência em pendente ou brincos. Purificação breve com água, sem sal; recarga à lua, pois o sol pode desbotá-la."
        ),
        "ru" to GemDetails(
            "Сподумен образуется в пегматитах — жилах с очень крупными кристаллами, где в конце остывания собираются редкие элементы, здесь литий. Там растут плоские штрихованные кристаллы в десятки сантиметров. Слабые следы железа дают жёлтый цвет.",
            "Моноклинная сингония, длинные уплощённые штрихованные кристаллы. Совершенная спайность в двух направлениях почти под прямым углом. Твёрдость 6,5–7, плотность 3,15–3,21, показатели 1,657–1,681. Огранщик наклоняет площадку к плоскостям спайности и избегает нагрева.",
            "Афганистан: Нуристан, крупные жёлтые и бесцветные кристаллы. Пакистан: соседние районы. Бразилия: Минас-Жерайс. Есть он и на Мадагаскаре. В США его добывали ради лития в Северной Каролине и Южной Дакоте.",
            "Связан с чакрами солнечного сплетения и короны и знаком Льва. Его выбирают, чтобы прояснить решение. Лучше носить в кулоне или серьгах. Недолгое очищение водой, без соли; подзарядка при луне, так как солнце может его обесцветить."
        ),
        "nl" to GemDetails(
            "Spodumeen ontstaat in pegmatieten, aders met zeer grote kristallen waarin zich aan het einde van de afkoeling zeldzame elementen ophopen, hier lithium. Er groeien platte, gestreepte kristallen van tientallen centimeters. Geringe sporen ijzer geven het geel.",
            "Monoklien stelsel, lange, afgeplatte, gestreepte kristallen. Volmaakte splijting in twee bijna loodrechte richtingen. Hardheid 6,5 tot 7, dichtheid 3,15 tot 3,21, indices 1,657 tot 1,681. De slijper kantelt de tafel ten opzichte van de splijtvlakken en verhit zo min mogelijk.",
            "Afghanistan: Nuristan, grote gele en kleurloze kristallen. Pakistan: naburige streken. Brazilië: Minas Gerais. Ook Madagaskar levert hem. In de Verenigde Staten werd hij in North Carolina en South Dakota om het lithium gewonnen.",
            "Verbonden met het zonnevlecht- en het kruinchakra en met Leeuw. Men kiest hem om een beslissing te verhelderen. Liefst gedragen als hanger of oorbellen. Kort met water reinigen, zonder zout; opladen in maanlicht, want de zon kan hem verbleken."
        ),
        "zh" to GemDetails(
            "锂辉石形成于伟晶岩，即由巨大晶体构成的岩脉，冷却末期稀有元素（此处为锂）在其中富集。扁平带条纹的晶体可长达数十厘米。微量的铁带来黄色。",
            "单斜晶系，长而扁平、带条纹的晶体。两个近于垂直的方向完全解理。硬度6.5至7，密度3.15至3.21，折射率1.657至1.681。切割师让台面与解理面成一定倾角，并尽量避免发热。",
            "阿富汗：努里斯坦，黄色和无色的大晶体。巴基斯坦：邻近地区。巴西：米纳斯吉拉斯州。马达加斯加亦有产出。美国北卡罗来纳州和南达科他州曾为提取锂而开采。",
            "与太阳神经丛、顶轮及狮子座相关。人们选择它来照亮某个决定。宜作吊坠或耳环。用水短暂净化，不用盐；在月光下充能，因为阳光可能使其褪色。"
        )
    )
}
