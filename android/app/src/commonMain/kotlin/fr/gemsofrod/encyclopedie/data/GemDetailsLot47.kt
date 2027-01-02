package fr.gemsofrod.encyclopedie.data

/** Rubriques approfondies, lot 47 (nouvelles pierres v10.14) : bresilianite, clinohumite, dravite, moissanite, saphir-du-carmel. */
object GemDetailsLot47 {
    val data: Map<String, Map<String, GemDetails>> by lazy {
        mapOf(
            "bresilianite" to bresilianite(),
            "clinohumite" to clinohumite(),
            "dravite" to dravite(),
            "moissanite" to moissanite(),
            "saphir-du-carmel" to saphirDuCarmel()
        )
    }

    private fun bresilianite() = mapOf(
        "fr" to GemDetails(
            "Elle se forme à la fin du refroidissement des pegmatites, quand des eaux chaudes chargées de phosphore attaquent les minéraux déjà présents. Sodium et aluminium se combinent alors au phosphate dans les cavités du filon, souvent à côté de quartz, de mica et d'apatite.",
            "Système monoclinique, cristaux trapus ou en pointe de lance à faces striées. Bon clivage dans une direction, dureté 5,5, densité 2,98 à 2,99, indices 1,602 à 1,625. Le lapidaire oriente la table à l'écart du clivage et finit par un polissage doux.",
            "Brésil : Conselheiro Pena et vallée du Rio Doce, dans le Minas Gerais, presque toute la production de qualité gemme. États-Unis : New Hampshire, mines Palermo et Smith, petits cristaux de collection.",
            "Liée aux chakras sacré et du plexus solaire, et au signe du Capricorne. Pierre récente, elle n'a pas de tradition ancienne : ses vertus viennent d'auteurs contemporains. Passage bref à l'eau tiède, sans sel ; rechargement au soleil doux. Pas d'élixir."
        ),
        "en" to GemDetails(
            "It forms at the end of the cooling of pegmatites, when hot phosphorus-laden waters attack minerals already present. Sodium and aluminium then combine with phosphate in the cavities of the vein, often beside quartz, mica and apatite.",
            "Monoclinic system, stocky or spearhead crystals with striated faces. Good cleavage in one direction, hardness 5.5, density 2.98 to 2.99, indices 1.602 to 1.625. The cutter keeps the table away from the cleavage and finishes with a gentle polish.",
            "Brazil: Conselheiro Pena and the Rio Doce valley in Minas Gerais, almost all gem-quality production. United States: New Hampshire, the Palermo and Smith mines, small collector's crystals.",
            "Linked to the sacral and solar plexus chakras and to Capricorn. A recent stone, it has no ancient tradition: its virtues come from contemporary authors. Rinse briefly in lukewarm water, without salt; recharge in gentle sunlight. No elixir."
        ),
        "es" to GemDetails(
            "Se forma al final del enfriamiento de las pegmatitas, cuando aguas calientes cargadas de fósforo atacan los minerales ya presentes. El sodio y el aluminio se combinan entonces con el fosfato en las cavidades del filón, a menudo junto a cuarzo, mica y apatito.",
            "Sistema monoclínico, cristales rechonchos o en punta de lanza de caras estriadas. Buena exfoliación en una dirección, dureza 5,5, densidad de 2,98 a 2,99, índices de 1,602 a 1,625. El lapidario aparta la tabla de la exfoliación y termina con un pulido suave.",
            "Brasil: Conselheiro Pena y valle del Río Doce, en Minas Gerais, casi toda la producción de calidad gema. Estados Unidos: New Hampshire, minas Palermo y Smith, pequeños cristales de colección.",
            "Vinculada a los chakras sacro y plexo solar y al signo de Capricornio. Piedra reciente, no tiene tradición antigua: sus virtudes proceden de autores contemporáneos. Breve paso por agua tibia, sin sal; recarga con sol suave. Sin elixir."
        ),
        "it" to GemDetails(
            "Si forma alla fine del raffreddamento delle pegmatiti, quando acque calde cariche di fosforo attaccano i minerali già presenti. Sodio e alluminio si combinano allora con il fosfato nelle cavità del filone, spesso accanto a quarzo, mica e apatite.",
            "Sistema monoclino, cristalli tozzi o a punta di lancia con facce striate. Buona sfaldatura in una direzione, durezza 5,5, densità da 2,98 a 2,99, indici da 1,602 a 1,625. Il lapidario tiene la tavola lontana dalla sfaldatura e finisce con una lucidatura dolce.",
            "Brasile: Conselheiro Pena e valle del Rio Doce, nel Minas Gerais, quasi tutta la produzione di qualità gemma. Stati Uniti: New Hampshire, miniere Palermo e Smith, piccoli cristalli da collezione.",
            "Legata ai chakra sacrale e del plesso solare e al segno del Capricorno. Pietra recente, non ha una tradizione antica: le sue virtù vengono da autori contemporanei. Breve passaggio in acqua tiepida, senza sale; ricarica al sole dolce. Niente elisir."
        ),
        "de" to GemDetails(
            "Er entsteht am Ende der Abkühlung von Pegmatiten, wenn heißes phosphorhaltiges Wasser bereits vorhandene Minerale angreift. Natrium und Aluminium verbinden sich dann in den Hohlräumen des Gangs mit Phosphat, oft neben Quarz, Glimmer und Apatit.",
            "Monoklines System, gedrungene oder speerspitzenförmige Kristalle mit gestreiften Flächen. Gute Spaltbarkeit in einer Richtung, Härte 5,5, Dichte 2,98 bis 2,99, Brechungsindizes 1,602 bis 1,625. Der Schleifer hält die Tafel von der Spaltfläche fern und poliert zum Schluss sanft.",
            "Brasilien: Conselheiro Pena und das Rio-Doce-Tal in Minas Gerais, fast die gesamte Produktion in Edelsteinqualität. USA: New Hampshire, Minen Palermo und Smith, kleine Sammlerkristalle.",
            "Dem Sakral- und dem Solarplexuschakra sowie dem Steinbock zugeordnet. Als junger Stein hat er keine alte Überlieferung: Seine Tugenden stammen von heutigen Autoren. Kurz in lauwarmem Wasser abspülen, ohne Salz; in milder Sonne aufladen. Kein Elixier."
        ),
        "pt" to GemDetails(
            "Forma-se no fim do arrefecimento dos pegmatitos, quando águas quentes carregadas de fósforo atacam os minerais já presentes. O sódio e o alumínio combinam-se então com o fosfato nas cavidades do filão, muitas vezes ao lado de quartzo, mica e apatite.",
            "Sistema monoclínico, cristais atarracados ou em ponta de lança de faces estriadas. Boa clivagem numa direção, dureza 5,5, densidade de 2,98 a 2,99, índices de 1,602 a 1,625. O lapidário afasta a mesa da clivagem e termina com um polimento suave.",
            "Brasil: Conselheiro Pena e vale do Rio Doce, em Minas Gerais, quase toda a produção de qualidade gema. Estados Unidos: New Hampshire, minas Palermo e Smith, pequenos cristais de coleção.",
            "Ligada aos chakras sacral e plexo solar e ao signo de Capricórnio. Pedra recente, não tem tradição antiga: as suas virtudes vêm de autores contemporâneos. Passagem breve por água morna, sem sal; recarga ao sol suave. Sem elixir."
        ),
        "ru" to GemDetails(
            "Он образуется в конце остывания пегматитов, когда горячие фосфорные воды разъедают уже имеющиеся минералы. Натрий и алюминий соединяются с фосфатом в пустотах жилы, часто рядом с кварцем, слюдой и апатитом.",
            "Моноклинная сингония, коренастые или копьевидные кристаллы со штрихованными гранями. Хорошая спайность в одном направлении, твёрдость 5,5, плотность 2,98–2,99, показатели 1,602–1,625. Огранщик отводит площадку от спайности и заканчивает мягкой полировкой.",
            "Бразилия: Конселейру-Пена и долина Риу-Доси в Минас-Жерайсе, почти вся добыча ювелирного качества. США: Нью-Гэмпшир, рудники Палермо и Смит, мелкие коллекционные кристаллы.",
            "Связан с сакральной чакрой и солнечным сплетением, со знаком Козерога. Камень недавний, древней традиции у него нет: его свойства описали современные авторы. Недолго сполоснуть тёплой водой, без соли; подзарядка на мягком солнце. Эликсир не готовят."
        ),
        "nl" to GemDetails(
            "Hij ontstaat aan het einde van de afkoeling van pegmatieten, wanneer heet fosforhoudend water al aanwezige mineralen aantast. Natrium en aluminium verbinden zich dan met fosfaat in de holtes van de ader, vaak naast kwarts, mica en apatiet.",
            "Monoklien stelsel, gedrongen of speerpuntvormige kristallen met gestreepte vlakken. Goede splijting in één richting, hardheid 5,5, dichtheid 2,98 tot 2,99, indices 1,602 tot 1,625. De slijper houdt de tafel weg van de splijting en eindigt met zacht polijsten.",
            "Brazilië: Conselheiro Pena en het dal van de Rio Doce in Minas Gerais, bijna de hele productie van edelsteenkwaliteit. Verenigde Staten: New Hampshire, de mijnen Palermo en Smith, kleine verzamelkristallen.",
            "Verbonden met het sacraal- en het zonnevlechtchakra en met Steenbok. Als recente steen heeft hij geen oude traditie: zijn deugden komen van hedendaagse auteurs. Kort afspoelen in lauw water, zonder zout; opladen in zachte zon. Geen elixer."
        ),
        "zh" to GemDetails(
            "它形成于伟晶岩冷却末期，含磷热水侵蚀已有矿物，钠和铝便在岩脉空洞中与磷酸根结合，常与石英、云母和磷灰石共生。",
            "单斜晶系，晶体粗短或呈矛头状，晶面有条纹。一个方向解理良好，硬度5.5，密度2.98至2.99，折射率1.602至1.625。切割师让台面避开解理面，最后轻柔抛光。",
            "巴西：米纳斯吉拉斯州孔塞列鲁佩纳和多西河谷，几乎供应全部宝石级产量。美国：新罕布什尔州巴勒莫矿和史密斯矿，产小颗收藏级晶体。",
            "与脐轮、太阳神经丛及摩羯座相关。作为新近发现的宝石，它没有古老传统：其寓意来自当代作者。用温水短暂冲洗，不用盐；在柔和阳光下充能。不制作能量水。"
        )
    )

    private fun clinohumite() = mapOf(
        "fr" to GemDetails(
            "Elle naît quand des calcaires magnésiens sont transformés par la chaleur et des fluides riches en fluor. Dans le Pamir, la collision de l'Inde et de l'Asie a fourni cette chaleur. Le titane et le fer lui donnent sa couleur de flamme.",
            "Système monoclinique, clivage indistinct. Dureté 6, densité de 3,17 à 3,35, indices 1,628 à 1,674, biréfringence 0,024 à 0,041. Le lapidaire regarde la pierre sous plusieurs angles avant de la tailler, car sa couleur passe du jaune clair à l'orange soutenu.",
            "Tadjikistan : Kukh-i-Lal, dans le Pamir, source classique, aussi célèbre pour ses spinelles. Russie : Taïmyr, pierres brun foncé. Tanzanie : Mahenge, petites trouvailles. Italie : Vésuve, localité d'origine du minéral, sans qualité gemme notable.",
            "Liée aux chakras sacré et du plexus solaire, et au signe du Lion. Gemme moderne, elle n'a pas de tradition ancienne. On la choisit pour sa chaleur et son élan. Elle se porte en pendentif. Purification à l'eau claire, sans sel ; rechargement au soleil."
        ),
        "en" to GemDetails(
            "It is born when magnesian limestones are transformed by heat and fluorine-rich fluids. In the Pamirs, the collision of India and Asia supplied this heat. Titanium and iron give it its flame colour.",
            "Monoclinic system, indistinct cleavage. Hardness 6, density 3.17 to 3.35, indices 1.628 to 1.674, birefringence 0.024 to 0.041. The cutter studies the stone from several angles before cutting, as its colour shifts from pale yellow to strong orange.",
            "Tajikistan: Kukh-i-Lal in the Pamirs, the classic source, also famous for its spinels. Russia: Taymyr, dark brown stones. Tanzania: Mahenge, small finds. Italy: Vesuvius, where the mineral was first described, without notable gem quality.",
            "Linked to the sacral and solar plexus chakras and to Leo. A modern gem, it has no ancient tradition. Chosen for its warmth and drive. Worn as a pendant. Cleanse with clear water, without salt; recharge in sunlight."
        ),
        "es" to GemDetails(
            "Nace cuando calizas magnésicas son transformadas por el calor y por fluidos ricos en flúor. En el Pamir, la colisión de la India y Asia aportó ese calor. El titanio y el hierro le dan su color de llama.",
            "Sistema monoclínico, exfoliación indistinta. Dureza 6, densidad de 3,17 a 3,35, índices de 1,628 a 1,674, birrefringencia de 0,024 a 0,041. El lapidario mira la piedra desde varios ángulos antes de tallarla, pues su color pasa del amarillo claro al naranja intenso.",
            "Tayikistán: Kukh-i-Lal, en el Pamir, fuente clásica, también célebre por sus espinelas. Rusia: Taimir, piedras pardo oscuro. Tanzania: Mahenge, pequeños hallazgos. Italia: Vesubio, localidad original del mineral, sin calidad gema notable.",
            "Vinculada a los chakras sacro y plexo solar y al signo de Leo. Gema moderna, no tiene tradición antigua. Se elige por su calidez y su impulso. Se lleva en colgante. Purificación con agua clara, sin sal; recarga al sol."
        ),
        "it" to GemDetails(
            "Nasce quando calcari magnesiaci vengono trasformati dal calore e da fluidi ricchi di fluoro. Nel Pamir, la collisione tra India e Asia ha fornito questo calore. Titanio e ferro le danno il colore di fiamma.",
            "Sistema monoclino, sfaldatura indistinta. Durezza 6, densità da 3,17 a 3,35, indici da 1,628 a 1,674, birifrangenza da 0,024 a 0,041. Il lapidario osserva la pietra da più angoli prima di tagliarla, perché il colore passa dal giallo chiaro all'arancio intenso.",
            "Tagikistan: Kukh-i-Lal, nel Pamir, fonte classica, celebre anche per gli spinelli. Russia: Tajmyr, pietre bruno scuro. Tanzania: Mahenge, piccoli ritrovamenti. Italia: Vesuvio, località d'origine del minerale, senza qualità gemma di rilievo.",
            "Legata ai chakra sacrale e del plesso solare e al segno del Leone. Gemma moderna, non ha una tradizione antica. La si sceglie per il calore e lo slancio. Si porta come pendente. Purificazione con acqua limpida, senza sale; ricarica al sole."
        ),
        "de" to GemDetails(
            "Er entsteht, wenn magnesiumreiche Kalksteine durch Hitze und fluorreiche Fluide umgewandelt werden. Im Pamir lieferte der Zusammenstoß von Indien und Asien diese Hitze. Titan und Eisen geben ihm die Flammenfarbe.",
            "Monoklines System, undeutliche Spaltbarkeit. Härte 6, Dichte 3,17 bis 3,35, Brechungsindizes 1,628 bis 1,674, Doppelbrechung 0,024 bis 0,041. Der Schleifer betrachtet den Stein vor dem Schliff aus mehreren Winkeln, da die Farbe von Hellgelb zu kräftigem Orange wechselt.",
            "Tadschikistan: Kukh-i-Lal im Pamir, klassische Quelle, auch für Spinelle berühmt. Russland: Taimyr, dunkelbraune Steine. Tansania: Mahenge, kleine Funde. Italien: Vesuv, Typlokalität des Minerals, ohne nennenswerte Edelsteinqualität.",
            "Dem Sakral- und dem Solarplexuschakra sowie dem Löwen zugeordnet. Als moderner Edelstein hat er keine alte Überlieferung. Man wählt ihn wegen seiner Wärme und seines Schwungs. Als Anhänger getragen. Reinigung mit klarem Wasser, ohne Salz; Aufladen in der Sonne."
        ),
        "pt" to GemDetails(
            "Nasce quando calcários magnesianos são transformados pelo calor e por fluidos ricos em flúor. No Pamir, a colisão da Índia com a Ásia forneceu esse calor. O titânio e o ferro dão-lhe a cor de chama.",
            "Sistema monoclínico, clivagem indistinta. Dureza 6, densidade de 3,17 a 3,35, índices de 1,628 a 1,674, birrefringência de 0,024 a 0,041. O lapidário observa a pedra de vários ângulos antes de a lapidar, pois a cor passa do amarelo-claro ao laranja intenso.",
            "Tajiquistão: Kukh-i-Lal, no Pamir, fonte clássica, também célebre pelas espinelas. Rússia: Taimir, pedras castanho-escuras. Tanzânia: Mahenge, pequenos achados. Itália: Vesúvio, localidade de origem do mineral, sem qualidade gema notável.",
            "Ligada aos chakras sacral e plexo solar e ao signo de Leão. Gema moderna, não tem tradição antiga. Escolhe-se pelo calor e pelo ímpeto. Usa-se em pendente. Purificação com água limpa, sem sal; recarga ao sol."
        ),
        "ru" to GemDetails(
            "Он рождается, когда магнезиальные известняки преобразуются под действием жара и богатых фтором флюидов. На Памире этот жар дало столкновение Индии и Азии. Титан и железо придают ему цвет пламени.",
            "Моноклинная сингония, спайность неясная. Твёрдость 6, плотность 3,17–3,35, показатели 1,628–1,674, двупреломление 0,024–0,041. Перед огранкой мастер осматривает камень под разными углами: цвет меняется от светло-жёлтого до густо-оранжевого.",
            "Таджикистан: Кухи-Лал на Памире, классический источник, известный и своими шпинелями. Россия: Таймыр, тёмно-бурые камни. Танзания: Махенге, небольшие находки. Италия: Везувий, место первого описания минерала, без заметного ювелирного качества.",
            "Связан с сакральной чакрой и солнечным сплетением, со знаком Льва. Современный самоцвет, древней традиции не имеет. Его выбирают за тепло и порыв. Носят в кулоне. Очищение чистой водой, без соли; подзарядка на солнце."
        ),
        "nl" to GemDetails(
            "Hij ontstaat wanneer magnesiumrijke kalksteen door hitte en fluorrijke vloeistoffen wordt omgezet. In de Pamir leverde de botsing van India en Azië die hitte. Titanium en ijzer geven hem zijn vlamkleur.",
            "Monoklien stelsel, onduidelijke splijting. Hardheid 6, dichtheid 3,17 tot 3,35, indices 1,628 tot 1,674, dubbelbreking 0,024 tot 0,041. De slijper bekijkt de steen vooraf onder verschillende hoeken, want de kleur gaat van lichtgeel naar diep oranje.",
            "Tadzjikistan: Kukh-i-Lal in de Pamir, de klassieke bron, ook beroemd om zijn spinellen. Rusland: Tajmyr, donkerbruine stenen. Tanzania: Mahenge, kleine vondsten. Italië: de Vesuvius, de typelocatie van het mineraal, zonder noemenswaardige edelsteenkwaliteit.",
            "Verbonden met het sacraal- en het zonnevlechtchakra en met Leeuw. Als moderne edelsteen heeft hij geen oude traditie. Men kiest hem om zijn warmte en elan. Gedragen als hanger. Reinigen met helder water, zonder zout; opladen in de zon."
        ),
        "zh" to GemDetails(
            "它形成于镁质石灰岩受热并被富氟流体改造之时。在帕米尔，印度与亚洲板块的碰撞提供了热量。钛和铁赋予它火焰般的颜色。",
            "单斜晶系，解理不清晰。硬度6，密度3.17至3.35，折射率1.628至1.674，双折射0.024至0.041。切割师在切磨前会从多个角度观察，因为其颜色由浅黄变为浓橙。",
            "塔吉克斯坦：帕米尔的库希拉尔，经典产地，亦以尖晶石闻名。俄罗斯：泰梅尔，深褐色宝石。坦桑尼亚：马亨盖，少量发现。意大利：维苏威火山，该矿物的首次发现地，无明显宝石级产出。",
            "与脐轮、太阳神经丛及狮子座相关。作为现代宝石，它没有古老传统。人们因其温暖与冲劲而选择它。可作吊坠。用清水净化，不用盐；在阳光下充能。"
        )
    )

    private fun dravite() = mapOf(
        "fr" to GemDetails(
            "La dravite se développe surtout dans des roches transformées par la chaleur et la pression, comme les marbres et les schistes riches en magnésium, quand des fluides y apportent du bore. Le fer et le titane lui donnent ses bruns ; le chrome ou le vanadium peuvent la verdir.",
            "Système trigonal, prismes striés à section en triangle arrondi. Clivage indistinct, cassure conchoïdale. Dureté 7 à 7,5, densité 3,03 à 3,18, indices 1,614 à 1,666. Pléochroïsme fort. Chauffée ou frottée, elle se charge d'électricité comme les autres tourmalines.",
            "Australie : Yinnietharra, en Australie-Occidentale, grands cristaux bruns réputés. Kenya et Tanzanie : pierres jaunes à brun doré à facetter. Brésil. Autriche et Slovénie : Carinthie et vallée de la Drave, région d'origine du nom.",
            "Associée aux chakras racine et du cœur, et au signe du Capricorne. On la choisit pour se sentir entouré et stable. Elle se porte en bague, en pendentif ou en perles. Purification à l'eau claire, rechargement au soleil."
        ),
        "en" to GemDetails(
            "Dravite grows mainly in rocks transformed by heat and pressure, such as marbles and magnesium-rich schists, when fluids bring in boron. Iron and titanium give it its browns; chromium or vanadium can turn it green.",
            "Trigonal system, striated prisms with a rounded triangular section. Indistinct cleavage, conchoidal fracture. Hardness 7 to 7.5, density 3.03 to 3.18, indices 1.614 to 1.666. Strong pleochroism. Heated or rubbed, it becomes electrically charged like other tourmalines.",
            "Australia: Yinnietharra in Western Australia, renowned large brown crystals. Kenya and Tanzania: yellow to golden-brown stones for faceting. Brazil. Austria and Slovenia: Carinthia and the Drava valley, the region that gave the name.",
            "Associated with the root and heart chakras and with Capricorn. Chosen to feel supported and stable. Worn as a ring, pendant or beads. Cleanse with clear water, recharge in sunlight."
        ),
        "es" to GemDetails(
            "La dravita se desarrolla sobre todo en rocas transformadas por el calor y la presión, como mármoles y esquistos ricos en magnesio, cuando los fluidos aportan boro. El hierro y el titanio le dan sus pardos; el cromo o el vanadio pueden volverla verde.",
            "Sistema trigonal, prismas estriados de sección triangular redondeada. Exfoliación indistinta, fractura concoidea. Dureza de 7 a 7,5, densidad de 3,03 a 3,18, índices de 1,614 a 1,666. Pleocroísmo fuerte. Calentada o frotada, se carga de electricidad como las demás turmalinas.",
            "Australia: Yinnietharra, en Australia Occidental, grandes cristales pardos de renombre. Kenia y Tanzania: piedras amarillas a pardo doradas para facetar. Brasil. Austria y Eslovenia: Carintia y valle del Drava, región que le dio nombre.",
            "Asociada a los chakras raíz y corazón y al signo de Capricornio. Se elige para sentirse acompañado y estable. Se lleva en anillo, colgante o cuentas. Purificación con agua clara, recarga al sol."
        ),
        "it" to GemDetails(
            "La dravite si sviluppa soprattutto in rocce trasformate da calore e pressione, come marmi e scisti ricchi di magnesio, quando i fluidi vi portano boro. Ferro e titanio le danno i bruni; cromo o vanadio possono renderla verde.",
            "Sistema trigonale, prismi striati a sezione triangolare arrotondata. Sfaldatura indistinta, frattura concoide. Durezza da 7 a 7,5, densità da 3,03 a 3,18, indici da 1,614 a 1,666. Pleocroismo forte. Scaldata o strofinata, si carica di elettricità come le altre tormaline.",
            "Australia: Yinnietharra, in Australia Occidentale, grandi cristalli bruni rinomati. Kenya e Tanzania: pietre da gialle a bruno dorato da sfaccettare. Brasile. Austria e Slovenia: Carinzia e valle della Drava, regione che le ha dato il nome.",
            "Associata ai chakra della radice e del cuore e al segno del Capricorno. La si sceglie per sentirsi sostenuti e stabili. Si porta all'anello, come pendente o in perle. Purificazione con acqua limpida, ricarica al sole."
        ),
        "de" to GemDetails(
            "Dravit wächst vor allem in durch Hitze und Druck umgewandelten Gesteinen wie Marmoren und magnesiumreichen Schiefern, wenn Fluide Bor zuführen. Eisen und Titan geben ihm die Brauntöne; Chrom oder Vanadium können ihn grün färben.",
            "Trigonales System, gestreifte Prismen mit gerundet dreieckigem Querschnitt. Undeutliche Spaltbarkeit, muscheliger Bruch. Härte 7 bis 7,5, Dichte 3,03 bis 3,18, Brechungsindizes 1,614 bis 1,666. Starker Pleochroismus. Erwärmt oder gerieben lädt er sich wie andere Turmaline elektrisch auf.",
            "Australien: Yinnietharra in Westaustralien, bekannte große braune Kristalle. Kenia und Tansania: gelbe bis goldbraune Steine zum Facettieren. Brasilien. Österreich und Slowenien: Kärnten und das Drautal, Namensregion.",
            "Dem Wurzel- und dem Herzchakra sowie dem Steinbock zugeordnet. Man wählt ihn, um sich getragen und stabil zu fühlen. Als Ring, Anhänger oder Perlen getragen. Reinigung mit klarem Wasser, Aufladen in der Sonne."
        ),
        "pt" to GemDetails(
            "A dravite desenvolve-se sobretudo em rochas transformadas pelo calor e pela pressão, como mármores e xistos ricos em magnésio, quando fluidos lhes trazem boro. O ferro e o titânio dão-lhe os castanhos; o crómio ou o vanádio podem torná-la verde.",
            "Sistema trigonal, prismas estriados de secção triangular arredondada. Clivagem indistinta, fratura concoidal. Dureza de 7 a 7,5, densidade de 3,03 a 3,18, índices de 1,614 a 1,666. Pleocroísmo forte. Aquecida ou friccionada, carrega-se de eletricidade como as outras turmalinas.",
            "Austrália: Yinnietharra, na Austrália Ocidental, grandes cristais castanhos afamados. Quénia e Tanzânia: pedras amarelas a castanho-douradas para facetar. Brasil. Áustria e Eslovénia: Caríntia e vale do Drava, região que lhe deu o nome.",
            "Associada aos chakras raiz e coração e ao signo de Capricórnio. Escolhe-se para se sentir acompanhado e estável. Usa-se em anel, pendente ou contas. Purificação com água limpa, recarga ao sol."
        ),
        "ru" to GemDetails(
            "Дравит растёт главным образом в породах, изменённых жаром и давлением, — мраморах и богатых магнием сланцах, когда флюиды приносят бор. Железо и титан дают бурые тона; хром или ванадий могут окрасить его в зелёный.",
            "Тригональная сингония, штрихованные призмы с округло-треугольным сечением. Спайность неясная, излом раковистый. Твёрдость 7–7,5, плотность 3,03–3,18, показатели 1,614–1,666. Сильный плеохроизм. При нагреве или трении электризуется, как другие турмалины.",
            "Австралия: Йиннитарра в Западной Австралии, знаменитые крупные бурые кристаллы. Кения и Танзания: жёлтые и золотисто-бурые камни для огранки. Бразилия. Австрия и Словения: Каринтия и долина Дравы, давшая имя.",
            "Связан с корневой и сердечной чакрами и знаком Козерога. Его выбирают, чтобы чувствовать поддержку и устойчивость. Носят в кольце, кулоне или бусинах. Очищение чистой водой, подзарядка на солнце."
        ),
        "nl" to GemDetails(
            "Draviet groeit vooral in gesteenten die door hitte en druk zijn omgezet, zoals marmer en magnesiumrijke schist, wanneer vloeistoffen er boor aanvoeren. IJzer en titanium geven de bruine tinten; chroom of vanadium kan hem groen maken.",
            "Trigonaal stelsel, gestreepte prisma's met een afgerond driehoekige doorsnede. Onduidelijke splijting, schelpvormige breuk. Hardheid 7 tot 7,5, dichtheid 3,03 tot 3,18, indices 1,614 tot 1,666. Sterk pleochroïsme. Verhit of gewreven laadt hij zich elektrisch op, zoals andere toermalijnen.",
            "Australië: Yinnietharra in West-Australië, vermaarde grote bruine kristallen. Kenia en Tanzania: gele tot goudbruine stenen om te facetteren. Brazilië. Oostenrijk en Slovenië: Karinthië en het Draudal, waaraan hij zijn naam dankt.",
            "Verbonden met het wortel- en het hartchakra en met Steenbok. Men kiest hem om zich gesteund en stabiel te voelen. Gedragen als ring, hanger of kralen. Reinigen met helder water, opladen in de zon."
        ),
        "zh" to GemDetails(
            "镁电气石主要生长在受热和压力改造的岩石中，如大理岩和富镁片岩，由流体带来硼。铁和钛赋予它褐色；铬或钒可使其变绿。",
            "三方晶系，带条纹的柱状晶体，横截面呈圆润三角形。解理不清晰，贝壳状断口。硬度7至7.5，密度3.03至3.18，折射率1.614至1.666。多色性强。受热或摩擦时与其他碧玺一样会带电。",
            "澳大利亚：西澳大利亚的因尼萨拉，以大颗褐色晶体闻名。肯尼亚和坦桑尼亚：可刻面的黄色至金褐色宝石。巴西。奥地利和斯洛文尼亚：克恩滕州与德拉瓦河谷，名称的由来地。",
            "与海底轮、心轮及摩羯座相关。人们选择它来感受陪伴与稳定。可作戒指、吊坠或珠子。用清水净化，在阳光下充能。"
        )
    )

    private fun moissanite() = mapOf(
        "fr" to GemDetails(
            "Dans la nature, elle se forme là où l'oxygène manque presque totalement : dans certaines météorites et, en grains minuscules, dans des kimberlites. En laboratoire, du carbure de silicium est chauffé au-dessus de 2 000 °C ; sa vapeur se dépose et fait croître un cristal pendant plusieurs semaines.",
            "Système hexagonal pour la pierre de bijouterie. Dureté 9,25, juste après le diamant ; densité 3,17 à 3,24. Indices 2,648 à 2,691, biréfringence 0,043, dispersion 0,104, contre 0,044 pour le diamant. Elle supporte bien la chaleur du bijoutier.",
            "États-Unis : Canyon Diablo, Arizona, lieu de la découverte. Russie : kimberlites de Yakoutie, grains microscopiques. Ces gisements n'intéressent que la science ; aucune mine ne fournit de moissanite taillée.",
            "Associée aux chakras de la couronne et du troisième œil, et au signe de la Balance. Pierre moderne, sans tradition ancienne ; on y voit un symbole d'étoile filante. Elle se porte tous les jours. Purification à l'eau savonneuse, rechargement à la lumière."
        ),
        "en" to GemDetails(
            "In nature it forms where oxygen is almost entirely missing: in certain meteorites and, as tiny grains, in kimberlites. In the laboratory silicon carbide is heated above 2,000 °C; its vapour settles and makes a crystal grow over several weeks.",
            "Hexagonal system for the jewellery stone. Hardness 9.25, just after diamond; density 3.17 to 3.24. Indices 2.648 to 2.691, birefringence 0.043, dispersion 0.104 against 0.044 for diamond. It withstands the jeweller's heat well.",
            "United States: Canyon Diablo, Arizona, place of discovery. Russia: kimberlites of Yakutia, microscopic grains. These occurrences interest science only; no mine supplies cut moissanite.",
            "Associated with the crown and third eye chakras and with Libra. A modern stone with no ancient tradition; it is seen as a symbol of a shooting star. Suitable for daily wear. Cleanse with soapy water, recharge in light."
        ),
        "es" to GemDetails(
            "En la naturaleza se forma donde casi no hay oxígeno: en ciertos meteoritos y, en granos diminutos, en kimberlitas. En laboratorio se calienta carburo de silicio a más de 2000 °C; su vapor se deposita y hace crecer un cristal durante varias semanas.",
            "Sistema hexagonal en la piedra de joyería. Dureza 9,25, justo después del diamante; densidad de 3,17 a 3,24. Índices de 2,648 a 2,691, birrefringencia 0,043, dispersión 0,104, frente a 0,044 del diamante. Soporta bien el calor del joyero.",
            "Estados Unidos: Canyon Diablo, Arizona, lugar del descubrimiento. Rusia: kimberlitas de Yakutia, granos microscópicos. Estos yacimientos solo interesan a la ciencia; ninguna mina suministra moissanita tallada.",
            "Asociada a los chakras de la corona y del tercer ojo y al signo de Libra. Piedra moderna, sin tradición antigua; se ve en ella un símbolo de estrella fugaz. Se lleva a diario. Purificación con agua jabonosa, recarga a la luz."
        ),
        "it" to GemDetails(
            "In natura si forma dove l'ossigeno manca quasi del tutto: in certi meteoriti e, in granuli minuscoli, nelle kimberliti. In laboratorio si scalda il carburo di silicio oltre i 2000 °C; il suo vapore si deposita e fa crescere un cristallo per varie settimane.",
            "Sistema esagonale per la pietra da gioielleria. Durezza 9,25, subito dopo il diamante; densità da 3,17 a 3,24. Indici da 2,648 a 2,691, birifrangenza 0,043, dispersione 0,104, contro 0,044 del diamante. Sopporta bene il calore dell'orafo.",
            "Stati Uniti: Canyon Diablo, Arizona, luogo della scoperta. Russia: kimberliti della Jacuzia, granuli microscopici. Questi giacimenti interessano solo la scienza; nessuna miniera fornisce moissanite tagliata.",
            "Associata ai chakra della corona e del terzo occhio e al segno della Bilancia. Pietra moderna, senza tradizione antica; vi si vede un simbolo di stella cadente. Si porta ogni giorno. Purificazione con acqua saponata, ricarica alla luce."
        ),
        "de" to GemDetails(
            "In der Natur entsteht er dort, wo Sauerstoff fast völlig fehlt: in manchen Meteoriten und als winzige Körner in Kimberliten. Im Labor erhitzt man Siliziumkarbid auf über 2000 °C; sein Dampf setzt sich ab und lässt über mehrere Wochen einen Kristall wachsen.",
            "Hexagonales System beim Schmuckstein. Härte 9,25, gleich nach Diamant; Dichte 3,17 bis 3,24. Brechungsindizes 2,648 bis 2,691, Doppelbrechung 0,043, Dispersion 0,104 gegenüber 0,044 beim Diamanten. Er verträgt die Hitze des Goldschmieds gut.",
            "USA: Canyon Diablo, Arizona, Fundort der Entdeckung. Russland: Kimberlite Jakutiens, mikroskopische Körner. Diese Vorkommen interessieren nur die Wissenschaft; keine Mine liefert geschliffenen Moissanit.",
            "Dem Kronenchakra und dem dritten Auge sowie der Waage zugeordnet. Ein moderner Stein ohne alte Überlieferung; man sieht in ihm ein Symbol der Sternschnuppe. Für den Alltag geeignet. Reinigung mit Seifenwasser, Aufladen im Licht."
        ),
        "pt" to GemDetails(
            "Na natureza forma-se onde quase não há oxigénio: em certos meteoritos e, em grãos minúsculos, em kimberlitos. Em laboratório, aquece-se carboneto de silício acima de 2000 °C; o seu vapor deposita-se e faz crescer um cristal durante várias semanas.",
            "Sistema hexagonal na pedra de joalharia. Dureza 9,25, logo a seguir ao diamante; densidade de 3,17 a 3,24. Índices de 2,648 a 2,691, birrefringência 0,043, dispersão 0,104, contra 0,044 do diamante. Suporta bem o calor do ourives.",
            "Estados Unidos: Canyon Diablo, Arizona, local da descoberta. Rússia: kimberlitos da Iacútia, grãos microscópicos. Estes jazigos só interessam à ciência; nenhuma mina fornece moissanite lapidada.",
            "Associada aos chakras da coroa e do terceiro olho e ao signo de Balança. Pedra moderna, sem tradição antiga; vê-se nela um símbolo de estrela cadente. Usa-se todos os dias. Purificação com água e sabão, recarga à luz."
        ),
        "ru" to GemDetails(
            "В природе он образуется там, где почти нет кислорода: в некоторых метеоритах и крошечными зёрнами в кимберлитах. В лаборатории карбид кремния нагревают выше 2000 °C; его пар оседает, и за несколько недель вырастает кристалл.",
            "У ювелирного камня гексагональная сингония. Твёрдость 9,25, сразу после алмаза; плотность 3,17–3,24. Показатели 2,648–2,691, двупреломление 0,043, дисперсия 0,104 против 0,044 у алмаза. Хорошо выдерживает нагрев при ювелирной пайке.",
            "США: Каньон-Дьябло, Аризона, место открытия. Россия: кимберлиты Якутии, микроскопические зёрна. Эти находки важны только для науки; ни один рудник не даёт огранённого муассанита.",
            "Связан с коронной чакрой и третьим глазом, со знаком Весов. Современный камень без древней традиции; в нём видят символ падающей звезды. Подходит для ежедневной носки. Очищение мыльной водой, подзарядка на свету."
        ),
        "nl" to GemDetails(
            "In de natuur ontstaat hij waar zuurstof bijna geheel ontbreekt: in bepaalde meteorieten en, als piepkleine korrels, in kimberlieten. In het laboratorium wordt siliciumcarbide boven 2000 °C verhit; de damp slaat neer en laat in enkele weken een kristal groeien.",
            "Hexagonaal stelsel voor de juwelierssteen. Hardheid 9,25, vlak na diamant; dichtheid 3,17 tot 3,24. Indices 2,648 tot 2,691, dubbelbreking 0,043, dispersie 0,104 tegen 0,044 bij diamant. Hij verdraagt de hitte van de goudsmid goed.",
            "Verenigde Staten: Canyon Diablo, Arizona, plaats van de ontdekking. Rusland: kimberlieten van Jakoetië, microscopische korrels. Deze vindplaatsen zijn alleen voor de wetenschap van belang; geen mijn levert geslepen moissaniet.",
            "Verbonden met het kruinchakra en het derde oog en met Weegschaal. Een moderne steen zonder oude traditie; men ziet er een symbool van een vallende ster in. Geschikt voor dagelijks dragen. Reinigen met zeepsop, opladen in het licht."
        ),
        "zh" to GemDetails(
            "在自然界，它形成于几乎完全缺氧的环境：某些陨石中，以及金伯利岩里的微小颗粒。在实验室中，将碳化硅加热至2000°C以上，其蒸气沉积，历经数周长成晶体。",
            "首饰用石属六方晶系。硬度9.25，仅次于钻石；密度3.17至3.24。折射率2.648至2.691，双折射0.043，色散0.104，而钻石为0.044。能很好地承受首饰匠的加热。",
            "美国：亚利桑那州代亚布罗峡谷，发现地。俄罗斯：雅库特金伯利岩，微小颗粒。这些产地只具科学意义；没有任何矿山供应刻面莫桑石。",
            "与顶轮、眉心轮及天秤座相关。它是没有古老传统的现代宝石，人们视之为流星的象征。适合日常佩戴。用肥皂水净化，在光线下充能。"
        )
    )

    private fun saphirDuCarmel() = mapOf(
        "fr" to GemDetails(
            "Selon la première équipe, il aurait cristallisé près de la base de la croûte terrestre, dans des magmas très pauvres en oxygène, puis serait remonté avec des volcans il y a environ 100 millions d'années. Selon la thèse opposée, ces textures sont celles d'un abrasif fondu en usine à plus de 2 000 °C.",
            "Corindon, système trigonal : dureté 9, densité proche de 4, indices 1,762 à 1,770. La carmeltazite, ZrAl₂Ti₄O₁₁, noire, forme des grains de moins d'un dixième de millimètre dans des poches de verre. Trop fracturé pour être facetté le plus souvent, il se taille en cabochons.",
            "Israël : vallée du Kishon et pentes du mont Carmel, près de Haïfa, seule provenance connue. Les pierres viennent des graviers de la rivière, et non d'une roche en place, ce qui nourrit le doute sur leur origine. Avant tout achat, exigez un rapport de laboratoire.",
            "Associé à la gorge et au troisième œil, et au signe de la Vierge, comme les saphirs. Aucun texte ancien ne le mentionne. On le porte en pendentif pour son histoire singulière. Purification à l'eau claire, rechargement à la lumière du jour."
        ),
        "en" to GemDetails(
            "According to the first team, it crystallised near the base of the Earth's crust in magmas very poor in oxygen, then rose with volcanoes about 100 million years ago. According to the opposing view, these textures are those of an abrasive melted in a factory at over 2,000 °C.",
            "Corundum, trigonal system: hardness 9, density close to 4, indices 1.762 to 1.770. Carmeltazite, ZrAl₂Ti₄O₁₁, is black and forms grains under a tenth of a millimetre in pockets of glass. Usually too fractured to be faceted, the stone is cut as cabochons.",
            "Israel: the Kishon valley and the slopes of Mount Carmel near Haifa, the only known source. The stones come from river gravels and not from rock in place, which feeds doubt about their origin. Before any purchase, ask for a laboratory report.",
            "Associated with the throat and third eye chakras and with Virgo, like sapphires. No ancient text mentions it. Worn as a pendant for its singular story. Cleanse with clear water, recharge in daylight."
        ),
        "es" to GemDetails(
            "Según el primer equipo, habría cristalizado cerca de la base de la corteza terrestre, en magmas muy pobres en oxígeno, y habría subido con volcanes hace unos 100 millones de años. Según la tesis opuesta, esas texturas son las de un abrasivo fundido en fábrica a más de 2000 °C.",
            "Corindón, sistema trigonal: dureza 9, densidad cercana a 4, índices de 1,762 a 1,770. La carmeltazita, ZrAl₂Ti₄O₁₁, negra, forma granos de menos de una décima de milímetro en bolsas de vidrio. Casi siempre demasiado fracturado para facetarse, se talla en cabujones.",
            "Israel: valle del Kishon y laderas del monte Carmelo, cerca de Haifa, única procedencia conocida. Las piedras vienen de las gravas del río y no de una roca en su lugar, lo que alimenta la duda sobre su origen. Antes de comprar, exija un informe de laboratorio.",
            "Asociado a los chakras de la garganta y del tercer ojo y al signo de Virgo, como los zafiros. Ningún texto antiguo lo menciona. Se lleva en colgante por su historia singular. Purificación con agua clara, recarga a la luz del día."
        ),
        "it" to GemDetails(
            "Secondo la prima équipe, sarebbe cristallizzato vicino alla base della crosta terrestre, in magmi poverissimi di ossigeno, e sarebbe risalito con dei vulcani circa 100 milioni di anni fa. Secondo la tesi opposta, queste strutture sono quelle di un abrasivo fuso in fabbrica a oltre 2000 °C.",
            "Corindone, sistema trigonale: durezza 9, densità vicina a 4, indici da 1,762 a 1,770. La carmeltazite, ZrAl₂Ti₄O₁₁, nera, forma granuli di meno di un decimo di millimetro in tasche di vetro. Per lo più troppo fratturato per essere sfaccettato, si taglia a cabochon.",
            "Israele: valle del Kishon e pendici del monte Carmelo, vicino a Haifa, unica provenienza nota. Le pietre vengono dalle ghiaie del fiume e non da una roccia in posto, il che alimenta il dubbio sulla loro origine. Prima di ogni acquisto, esigete un rapporto di laboratorio.",
            "Associato ai chakra della gola e del terzo occhio e al segno della Vergine, come gli zaffiri. Nessun testo antico lo menziona. Si porta come pendente per la sua storia singolare. Purificazione con acqua limpida, ricarica alla luce del giorno."
        ),
        "de" to GemDetails(
            "Nach Ansicht des ersten Teams kristallisierte er nahe der Basis der Erdkruste in sehr sauerstoffarmen Magmen und stieg vor rund 100 Millionen Jahren mit Vulkanen auf. Nach der Gegenthese sind diese Strukturen die eines in der Fabrik bei über 2000 °C geschmolzenen Schleifmittels.",
            "Korund, trigonales System: Härte 9, Dichte nahe 4, Brechungsindizes 1,762 bis 1,770. Der schwarze Carmeltazit, ZrAl₂Ti₄O₁₁, bildet Körner unter einem Zehntelmillimeter in Glastaschen. Meist zu rissig zum Facettieren, wird er als Cabochon geschliffen.",
            "Israel: Kischon-Tal und Hänge des Bergs Karmel bei Haifa, einzige bekannte Herkunft. Die Steine stammen aus Flusskiesen und nicht aus anstehendem Gestein, was die Zweifel nährt. Verlangen Sie vor jedem Kauf einen Laborbericht.",
            "Wie Saphire dem Halschakra und dem dritten Auge sowie der Jungfrau zugeordnet. Kein alter Text erwähnt ihn. Man trägt ihn wegen seiner eigenartigen Geschichte als Anhänger. Reinigung mit klarem Wasser, Aufladen im Tageslicht."
        ),
        "pt" to GemDetails(
            "Segundo a primeira equipa, teria cristalizado perto da base da crosta terrestre, em magmas muito pobres em oxigénio, e subido com vulcões há cerca de 100 milhões de anos. Segundo a tese oposta, estas texturas são as de um abrasivo fundido em fábrica a mais de 2000 °C.",
            "Coríndon, sistema trigonal: dureza 9, densidade próxima de 4, índices de 1,762 a 1,770. A carmeltazite, ZrAl₂Ti₄O₁₁, negra, forma grãos com menos de um décimo de milímetro em bolsas de vidro. Quase sempre demasiado fraturada para se facetar, lapida-se em cabochões.",
            "Israel: vale do Kishon e encostas do monte Carmelo, perto de Haifa, única proveniência conhecida. As pedras vêm dos cascalhos do rio e não de uma rocha no local, o que alimenta a dúvida sobre a sua origem. Antes de comprar, exija um relatório de laboratório.",
            "Associada aos chakras da garganta e do terceiro olho e ao signo de Virgem, como as safiras. Nenhum texto antigo a menciona. Usa-se em pendente pela sua história singular. Purificação com água limpa, recarga à luz do dia."
        ),
        "ru" to GemDetails(
            "По мнению первой группы, он кристаллизовался у подошвы земной коры в очень бедной кислородом магме и поднялся с вулканами около 100 миллионов лет назад. По противоположной версии, такие структуры характерны для абразива, расплавленного на заводе при температуре выше 2000 °C.",
            "Корунд, тригональная сингония: твёрдость 9, плотность около 4, показатели 1,762–1,770. Чёрный кармельтацит, ZrAl₂Ti₄O₁₁, образует зёрна меньше десятой доли миллиметра в карманах стекла. Чаще всего слишком трещиноват для огранки и идёт на кабошоны.",
            "Израиль: долина Кишона и склоны горы Кармель близ Хайфы, единственное известное место. Камни берут из речных галечников, а не из коренной породы, что усиливает сомнения. Перед покупкой требуйте заключение лаборатории.",
            "Как и сапфиры, связан с горловой чакрой и третьим глазом, со знаком Девы. Ни один древний текст его не упоминает. Носят в кулоне ради необычной истории. Очищение чистой водой, подзарядка при дневном свете."
        ),
        "nl" to GemDetails(
            "Volgens het eerste team kristalliseerde hij bij de basis van de aardkorst in zeer zuurstofarme magma's en steeg hij ongeveer 100 miljoen jaar geleden met vulkanen op. Volgens de tegengestelde visie zijn deze structuren die van een schuurmiddel, in een fabriek gesmolten boven 2000 °C.",
            "Korund, trigonaal stelsel: hardheid 9, dichtheid bijna 4, indices 1,762 tot 1,770. Het zwarte carmeltaziet, ZrAl₂Ti₄O₁₁, vormt korrels kleiner dan een tiende millimeter in glasholtes. Meestal te gebarsten om te facetteren, wordt hij als cabochon geslepen.",
            "Israël: het Kisondal en de hellingen van de berg Karmel bij Haifa, de enige bekende herkomst. De stenen komen uit riviergrind en niet uit vast gesteente, wat de twijfel voedt. Vraag vóór elke aankoop om een laboratoriumrapport.",
            "Net als saffieren verbonden met het keelchakra en het derde oog en met Maagd. Geen enkele oude tekst vermeldt hem. Men draagt hem als hanger om zijn bijzondere verhaal. Reinigen met helder water, opladen in daglicht."
        ),
        "zh" to GemDetails(
            "按第一个团队的看法，它结晶于地壳底部附近极度缺氧的岩浆中，约1亿年前随火山上升。按相反的观点，这些结构属于工厂中在2000°C以上熔炼的磨料。",
            "刚玉，三方晶系：硬度9，密度接近4，折射率1.762至1.770。黑色的卡梅尔钛锆矿（ZrAl₂Ti₄O₁₁）以不足十分之一毫米的颗粒存在于玻璃囊中。宝石多因裂隙过多而无法刻面，故磨成弧面。",
            "以色列：海法附近的基顺河谷和迦密山坡，唯一已知来源。宝石采自河流砾石而非原生岩石，这加深了人们对其成因的疑问。购买前请务必索取实验室报告。",
            "与蓝宝石一样，与喉轮、眉心轮及处女座相关。没有任何古籍提及它。人们因其独特的故事而作吊坠佩戴。用清水净化，在日光下充能。"
        )
    )
}
