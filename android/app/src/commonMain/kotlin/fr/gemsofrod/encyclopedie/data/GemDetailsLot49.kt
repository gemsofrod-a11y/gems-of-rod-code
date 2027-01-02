package fr.gemsofrod.encyclopedie.data

/** Rubriques approfondies, lot 49 (nouvelles pierres v10.14, lot 2) : ekanite, johnkoivulaite, cassiterite, cuprite, wulfenite. */
object GemDetailsLot49 {
    val data: Map<String, Map<String, GemDetails>> by lazy {
        mapOf(
            "ekanite" to ekanite(),
            "johnkoivulaite" to johnkoivulaite(),
            "cassiterite" to cassiterite(),
            "cuprite" to cuprite(),
            "wulfenite" to wulfenite()
        )
    }

    private fun ekanite() = mapOf(
        "fr" to GemDetails(
            "Le thorium présent dans la pierre se désintègre très lentement. En plus de 500 millions d'années, ce rayonnement a brisé l'ordre de ses propres atomes : le cristal est devenu une sorte de verre. On dit qu'il est « métamicte ».",
            "Système quadratique à l'origine, le plus souvent amorphe aujourd'hui. Aucun clivage, dureté 5 à 6,5, densité 2,95 à 3,36, indices 1,560 à 1,596. La taille exige aspiration, eau et masque, car sa poussière est dangereuse.",
            "Sri Lanka : Eheliyagoda, près de Ratnapura, et Okkampitiya, seules sources de qualité gemme. De petits cristaux non taillables existent au Canada et en Asie centrale.",
            "Rattachée par les auteurs au troisième œil et au signe du Scorpion. Ni port, ni méditation au contact, ni élixir, ni eau : elle se regarde à distance. Elle se conserve en boîte étiquetée, jamais près d'un enfant."
        ),
        "en" to GemDetails(
            "The thorium in the stone decays very slowly. Over more than 500 million years this radiation has broken the order of its own atoms: the crystal has become a kind of glass. It is said to be “metamict”.",
            "Originally tetragonal, most often amorphous today. No cleavage, hardness 5 to 6.5, density 2.95 to 3.36, indices 1.560 to 1.596. Cutting requires extraction, water and a mask, as its dust is dangerous.",
            "Sri Lanka: Eheliyagoda, near Ratnapura, and Okkampitiya, the only gem-quality sources. Small uncuttable crystals exist in Canada and Central Asia.",
            "Linked by authors to the third eye chakra and to Scorpio. No wearing, no meditation in contact, no elixir, no water: it is looked at from a distance. Keep it in a labelled box, never near a child."
        ),
        "es" to GemDetails(
            "El torio de la piedra se desintegra muy lentamente. En más de 500 millones de años, esa radiación ha roto el orden de sus propios átomos: el cristal se ha convertido en una especie de vidrio. Se dice que es «metamíctico».",
            "Sistema tetragonal en origen, hoy casi siempre amorfa. Sin exfoliación, dureza de 5 a 6,5, densidad de 2,95 a 3,36, índices de 1,560 a 1,596. La talla exige aspiración, agua y mascarilla, pues su polvo es peligroso.",
            "Sri Lanka: Eheliyagoda, cerca de Ratnapura, y Okkampitiya, únicas fuentes de calidad gema. Existen pequeños cristales no tallables en Canadá y Asia central.",
            "Los autores la relacionan con el chakra del tercer ojo y el signo de Escorpio. Ni llevarla, ni meditar en contacto, ni elixir, ni agua: se mira a distancia. Se conserva en una caja etiquetada, nunca cerca de un niño."
        ),
        "it" to GemDetails(
            "Il torio della pietra decade molto lentamente. In più di 500 milioni di anni questa radiazione ha rotto l'ordine dei suoi stessi atomi: il cristallo è diventato una specie di vetro. Si dice che è «metamittico».",
            "Sistema tetragonale in origine, oggi per lo più amorfa. Nessuna sfaldatura, durezza da 5 a 6,5, densità da 2,95 a 3,36, indici da 1,560 a 1,596. Il taglio richiede aspirazione, acqua e mascherina, perché la polvere è pericolosa.",
            "Sri Lanka: Eheliyagoda, vicino a Ratnapura, e Okkampitiya, uniche fonti di qualità gemma. Piccoli cristalli non tagliabili esistono in Canada e in Asia centrale.",
            "Gli autori la collegano al chakra del terzo occhio e al segno dello Scorpione. Non si indossa, niente meditazione a contatto, né elisir, né acqua: si guarda a distanza. Si conserva in una scatola etichettata, mai vicino a un bambino."
        ),
        "de" to GemDetails(
            "Das Thorium im Stein zerfällt sehr langsam. In über 500 Millionen Jahren hat diese Strahlung die Ordnung seiner eigenen Atome zerstört: Der Kristall wurde zu einer Art Glas. Man nennt ihn „metamikt“.",
            "Ursprünglich tetragonal, heute meist amorph. Keine Spaltbarkeit, Härte 5 bis 6,5, Dichte 2,95 bis 3,36, Brechungsindizes 1,560 bis 1,596. Das Schleifen erfordert Absaugung, Wasser und Maske, denn sein Staub ist gefährlich.",
            "Sri Lanka: Eheliyagoda bei Ratnapura und Okkampitiya, die einzigen Quellen in Edelsteinqualität. Kleine, nicht schleifbare Kristalle gibt es in Kanada und Zentralasien.",
            "Von Autoren dem dritten Auge und dem Skorpion zugeordnet. Kein Tragen, keine Meditation mit Hautkontakt, kein Elixier, kein Wasser: Man betrachtet ihn aus der Ferne. In einer beschrifteten Schachtel aufbewahren, nie in der Nähe von Kindern."
        ),
        "pt" to GemDetails(
            "O tório presente na pedra desintegra-se muito lentamente. Em mais de 500 milhões de anos, essa radiação quebrou a ordem dos seus próprios átomos: o cristal tornou-se uma espécie de vidro. Diz-se que é «metamíctico».",
            "Sistema tetragonal na origem, hoje quase sempre amorfa. Sem clivagem, dureza de 5 a 6,5, densidade de 2,95 a 3,36, índices de 1,560 a 1,596. A lapidação exige aspiração, água e máscara, pois o pó é perigoso.",
            "Sri Lanka: Eheliyagoda, perto de Ratnapura, e Okkampitiya, únicas fontes de qualidade gema. Existem pequenos cristais não lapidáveis no Canadá e na Ásia Central.",
            "Os autores ligam-na ao chakra do terceiro olho e ao signo de Escorpião. Nem uso, nem meditação em contacto, nem elixir, nem água: olha-se à distância. Conserva-se em caixa etiquetada, nunca perto de uma criança."
        ),
        "ru" to GemDetails(
            "Торий в камне распадается очень медленно. За более чем 500 миллионов лет это излучение разрушило порядок его собственных атомов: кристалл стал подобием стекла. Такое состояние называют «метамиктным».",
            "Изначально тетрагональная сингония, сегодня чаще аморфный. Спайности нет, твёрдость 5–6,5, плотность 2,95–3,36, показатели 1,560–1,596. При огранке нужны вытяжка, вода и маска: его пыль опасна.",
            "Шри-Ланка: Эхелиягода близ Ратнапуры и Оккампития, единственные источники ювелирного качества. Мелкие, негодные для огранки кристаллы есть в Канаде и Средней Азии.",
            "Авторы связывают его с третьим глазом и знаком Скорпиона. Не носить, не медитировать в контакте, не делать эликсир, не мочить: на него смотрят издали. Хранить в подписанной коробке, никогда рядом с ребёнком."
        ),
        "nl" to GemDetails(
            "Het thorium in de steen vervalt zeer langzaam. In ruim 500 miljoen jaar heeft die straling de ordening van zijn eigen atomen verbroken: het kristal is een soort glas geworden. Men noemt dat ‘metamict’.",
            "Oorspronkelijk tetragonaal, vandaag meestal amorf. Geen splijting, hardheid 5 tot 6,5, dichtheid 2,95 tot 3,36, indices 1,560 tot 1,596. Slijpen vergt afzuiging, water en een masker, want het stof is gevaarlijk.",
            "Sri Lanka: Eheliyagoda bij Ratnapura en Okkampitiya, de enige bronnen van edelsteenkwaliteit. Kleine, niet slijpbare kristallen bestaan in Canada en Centraal-Azië.",
            "Door auteurs verbonden met het derde oog en met Schorpioen. Niet dragen, niet mee mediteren in contact, geen elixer, geen water: men bekijkt hem op afstand. Bewaar hem in een gelabelde doos, nooit bij een kind."
        ),
        "zh" to GemDetails(
            "石中的钍衰变极慢。五亿多年来，这种辐射破坏了自身原子的有序排列：晶体变成了一种玻璃。人们称之为“蜕晶质”。",
            "原为四方晶系，如今多为非晶质。无解理，硬度5至6.5，密度2.95至3.36，折射率1.560至1.596。切磨时需抽风、用水并佩戴口罩，因其粉尘危险。",
            "斯里兰卡：拉特纳普拉附近的埃赫利亚戈达和奥坎皮蒂亚，唯一的宝石级产地。加拿大和中亚有无法切磨的小晶体。",
            "作者们将它与眉心轮及天蝎座相联系。不佩戴、不贴身冥想、不制能量水、不沾水：只宜远观。存放于贴有标签的盒中，绝不靠近儿童。"
        )
    )

    private fun johnkoivulaite() = mapOf(
        "fr" to GemDetails(
            "Le cristal a été ramassé dans des graviers : on ne connaît pas avec certitude sa roche d'origine. La présence de césium, de béryllium et de bore fait penser à une pegmatite, ou à des fluides venus d'une pegmatite au contact de roches riches en magnésium.",
            "Système hexagonal, même charpente que le béryl. Dureté proche de 7,5, densité 3,01, indices 1,605 à 1,607, double réfraction très faible de 0,002. Pléochroïsme fort. Aucun clivage observé.",
            "Birmanie : secteur de Pein Pyit, dans la région de Mogok, seule localité connue. Le cristal d'étude a été conservé comme pierre de référence. Mogok a déjà donné la painite et de rares poudrettéites.",
            "Les auteurs la rattachent au troisième œil et à la couronne, et au signe du Verseau, par analogie avec d'autres gemmes violettes. Personne ne la porte : elle se découvre en photo. Aucun rituel ne lui est propre."
        ),
        "en" to GemDetails(
            "The crystal was picked up in gravels: its source rock is not known for certain. The presence of caesium, beryllium and boron suggests a pegmatite, or fluids from a pegmatite meeting magnesium-rich rocks.",
            "Hexagonal system, same framework as beryl. Hardness close to 7.5, density 3.01, indices 1.605 to 1.607, very low double refraction of 0.002. Strong pleochroism. No cleavage observed.",
            "Myanmar: Pein Pyit area in the Mogok region, the only known locality. The study crystal was kept as a reference stone. Mogok has already yielded painite and rare poudretteites.",
            "Authors link it to the third eye and crown chakras and to Aquarius, by analogy with other violet gems. No one wears it: it is discovered in photographs. No ritual is specific to it."
        ),
        "es" to GemDetails(
            "El cristal se recogió en gravas: no se conoce con certeza su roca de origen. La presencia de cesio, berilio y boro hace pensar en una pegmatita, o en fluidos de una pegmatita en contacto con rocas ricas en magnesio.",
            "Sistema hexagonal, mismo armazón que el berilo. Dureza cercana a 7,5, densidad 3,01, índices de 1,605 a 1,607, doble refracción muy débil de 0,002. Pleocroísmo fuerte. No se ha observado exfoliación.",
            "Birmania: sector de Pein Pyit, en la región de Mogok, única localidad conocida. El cristal de estudio se conservó como piedra de referencia. Mogok ya ha dado la painita y raras poudretteítas.",
            "Los autores la relacionan con los chakras del tercer ojo y de la corona y con Acuario, por analogía con otras gemas violetas. Nadie la lleva: se descubre en fotografía. No tiene ningún ritual propio."
        ),
        "it" to GemDetails(
            "Il cristallo fu raccolto in ghiaie: la roccia d'origine non è nota con certezza. La presenza di cesio, berillio e boro fa pensare a una pegmatite, o a fluidi di una pegmatite a contatto con rocce ricche di magnesio.",
            "Sistema esagonale, stessa impalcatura del berillo. Durezza vicina a 7,5, densità 3,01, indici da 1,605 a 1,607, doppia rifrazione debolissima di 0,002. Pleocroismo forte. Nessuna sfaldatura osservata.",
            "Birmania: settore di Pein Pyit, nella regione di Mogok, unica località nota. Il cristallo di studio è stato conservato come pietra di riferimento. Mogok ha già dato la painite e rare poudretteiti.",
            "Gli autori la collegano ai chakra del terzo occhio e della corona e all'Acquario, per analogia con altre gemme viola. Nessuno la indossa: si scopre in fotografia. Non ha alcun rituale proprio."
        ),
        "de" to GemDetails(
            "Der Kristall wurde in Kiesen aufgelesen: Sein Muttergestein ist nicht sicher bekannt. Cäsium, Beryllium und Bor lassen an einen Pegmatit denken oder an Fluide eines Pegmatits, die auf magnesiumreiche Gesteine trafen.",
            "Hexagonales System, gleiches Gerüst wie Beryll. Härte etwa 7,5, Dichte 3,01, Brechungsindizes 1,605 bis 1,607, sehr geringe Doppelbrechung von 0,002. Starker Pleochroismus. Keine Spaltbarkeit beobachtet.",
            "Myanmar: Gebiet Pein Pyit in der Region Mogok, einziger bekannter Fundort. Der untersuchte Kristall wurde als Referenzstein aufbewahrt. Mogok lieferte bereits den Painit und seltene Poudretteite.",
            "Autoren ordnen ihn in Analogie zu anderen violetten Steinen dem dritten Auge, dem Kronenchakra und dem Wassermann zu. Niemand trägt ihn: Man entdeckt ihn auf Fotos. Ein eigenes Ritual hat er nicht."
        ),
        "pt" to GemDetails(
            "O cristal foi recolhido em cascalhos: não se conhece com certeza a sua rocha de origem. A presença de césio, berílio e boro faz pensar num pegmatito, ou em fluidos de um pegmatito em contacto com rochas ricas em magnésio.",
            "Sistema hexagonal, mesma armação do berilo. Dureza próxima de 7,5, densidade 3,01, índices de 1,605 a 1,607, dupla refração muito fraca de 0,002. Pleocroísmo forte. Nenhuma clivagem observada.",
            "Birmânia: setor de Pein Pyit, na região de Mogok, única localidade conhecida. O cristal de estudo foi conservado como pedra de referência. Mogok já deu a painite e raras poudretteítes.",
            "Os autores ligam-na aos chakras do terceiro olho e da coroa e a Aquário, por analogia com outras gemas violetas. Ninguém a usa: descobre-se em fotografia. Não tem nenhum ritual próprio."
        ),
        "ru" to GemDetails(
            "Кристалл подобрали в галечнике: его материнская порода точно не известна. Цезий, бериллий и бор указывают на пегматит или на флюиды пегматита, встретившие породы, богатые магнием.",
            "Гексагональная сингония, тот же каркас, что у берилла. Твёрдость около 7,5, плотность 3,01, показатели 1,605–1,607, очень слабое двупреломление 0,002. Сильный плеохроизм. Спайность не наблюдалась.",
            "Мьянма: участок Пейн-Пьит в районе Могока, единственное известное место. Изученный кристалл хранят как эталон. Могок уже подарил миру пейнит и редкие пудреттеиты.",
            "Авторы связывают его с третьим глазом, коронной чакрой и Водолеем по аналогии с другими фиолетовыми камнями. Его никто не носит: с ним знакомятся по фотографиям. Собственных ритуалов у него нет."
        ),
        "nl" to GemDetails(
            "Het kristal werd in grind opgeraapt: zijn moedergesteente is niet met zekerheid bekend. Cesium, beryllium en boor doen denken aan een pegmatiet, of aan vloeistoffen uit een pegmatiet die op magnesiumrijk gesteente stuitten.",
            "Hexagonaal stelsel, hetzelfde raamwerk als beril. Hardheid ongeveer 7,5, dichtheid 3,01, indices 1,605 tot 1,607, zeer lage dubbelbreking van 0,002. Sterk pleochroïsme. Geen splijting waargenomen.",
            "Myanmar: het gebied Pein Pyit in de streek van Mogok, de enige bekende vindplaats. Het onderzochte kristal is als referentiesteen bewaard. Mogok leverde eerder al painiet en zeldzame poudretteieten.",
            "Auteurs verbinden hem met het derde oog, het kruinchakra en Waterman, naar analogie van andere violette stenen. Niemand draagt hem: men ontdekt hem op foto's. Hij kent geen eigen ritueel."
        ),
        "zh" to GemDetails(
            "该晶体拾自砾石，其母岩尚不能确定。铯、铍和硼的存在令人联想到伟晶岩，或伟晶岩流体与富镁岩石的相遇。",
            "六方晶系，与绿柱石骨架相同。硬度约7.5，密度3.01，折射率1.605至1.607，双折射极低，仅0.002。多色性强。未观察到解理。",
            "缅甸：抹谷地区的Pein Pyit，唯一已知产地。研究用晶体作为参考标本保存。抹谷此前已产出红硅硼铝钙石和稀有的普德雷特石。",
            "作者们依照其他紫色宝石，将它与眉心轮、顶轮及水瓶座相联系。没有人佩戴它：人们通过照片认识它。它没有专属仪式。"
        )
    )

    private fun cassiterite() = mapOf(
        "fr" to GemDetails(
            "Elle se dépose autour des granites, dans des filons de quartz parcourus de fluides très chauds chargés d'étain. Dense et résistante, elle survit à l'érosion et s'accumule dans les rivières, où on l'a longtemps lavée comme l'or.",
            "Système quadratique, prismes trapus terminés par des pyramides. Clivage imparfait, cassure irrégulière. Dureté 6 à 7, densité 6,80 à 7,10, indices 1,997 à 2,093 : la forte double réfraction (0,096) dédouble les arêtes. Le lapidaire aligne la table sur l'axe optique.",
            "Bolivie : Viloco, cristaux blonds taillables. Chine : Yunnan et Sichuan, grands cristaux bruns. Namibie et Australie : belles pierres claires. Royaume-Uni : Cornouailles, exploitées dès l'Antiquité.",
            "Liée aux chakras racine et plexus solaire, et au signe du Sagittaire. On la garde près de soi lors d'un long projet. Purification à l'eau claire, sans sel ; rechargement au soleil doux. Pas d'élixir."
        ),
        "en" to GemDetails(
            "It is deposited around granites, in quartz veins crossed by very hot tin-bearing fluids. Dense and resistant, it survives erosion and gathers in rivers, where it was long washed like gold.",
            "Tetragonal system, stubby prisms ending in pyramids. Imperfect cleavage, uneven fracture. Hardness 6 to 7, density 6.80 to 7.10, indices 1.997 to 2.093: the strong double refraction (0.096) doubles the facet edges. The cutter aligns the table with the optic axis.",
            "Bolivia: Viloco, blond cuttable crystals. China: Yunnan and Sichuan, large brown crystals. Namibia and Australia: fine light stones. United Kingdom: Cornwall, worked since antiquity.",
            "Linked to the root and solar plexus chakras and to Sagittarius. Kept close during a long project. Cleanse with clear water, without salt; recharge in gentle sun. No elixir."
        ),
        "es" to GemDetails(
            "Se deposita alrededor de los granitos, en filones de cuarzo recorridos por fluidos muy calientes cargados de estaño. Densa y resistente, sobrevive a la erosión y se acumula en los ríos, donde se lavó durante mucho tiempo como el oro.",
            "Sistema tetragonal, prismas achaparrados terminados en pirámides. Exfoliación imperfecta, fractura irregular. Dureza de 6 a 7, densidad de 6,80 a 7,10, índices de 1,997 a 2,093: la fuerte doble refracción (0,096) duplica las aristas. El lapidario alinea la tabla con el eje óptico.",
            "Bolivia: Viloco, cristales rubios tallables. China: Yunnan y Sichuan, grandes cristales pardos. Namibia y Australia: bellas piedras claras. Reino Unido: Cornualles, explotada desde la Antigüedad.",
            "Vinculada a los chakras raíz y del plexo solar y al signo de Sagitario. Se guarda cerca durante un proyecto largo. Purificación con agua clara, sin sal; recarga al sol suave. Sin elixir."
        ),
        "it" to GemDetails(
            "Si deposita attorno ai graniti, in filoni di quarzo percorsi da fluidi caldissimi carichi di stagno. Densa e resistente, sopravvive all'erosione e si accumula nei fiumi, dove a lungo la si è lavata come l'oro.",
            "Sistema tetragonale, prismi tozzi terminati da piramidi. Sfaldatura imperfetta, frattura irregolare. Durezza da 6 a 7, densità da 6,80 a 7,10, indici da 1,997 a 2,093: la forte doppia rifrazione (0,096) sdoppia gli spigoli. Il lapidario allinea la tavola con l'asse ottico.",
            "Bolivia: Viloco, cristalli biondi tagliabili. Cina: Yunnan e Sichuan, grandi cristalli bruni. Namibia e Australia: belle pietre chiare. Regno Unito: Cornovaglia, sfruttata fin dall'antichità.",
            "Legata ai chakra della radice e del plesso solare e al segno del Sagittario. La si tiene vicino durante un lungo progetto. Purificazione con acqua limpida, senza sale; ricarica al sole dolce. Niente elisir."
        ),
        "de" to GemDetails(
            "Er setzt sich rund um Granite ab, in Quarzgängen, die von sehr heißen zinnhaltigen Fluiden durchströmt werden. Dicht und widerstandsfähig, übersteht er die Erosion und sammelt sich in Flüssen, wo man ihn lange wie Gold wusch.",
            "Tetragonales System, gedrungene Prismen mit Pyramidenenden. Unvollkommene Spaltbarkeit, unebener Bruch. Härte 6 bis 7, Dichte 6,80 bis 7,10, Brechungsindizes 1,997 bis 2,093: Die starke Doppelbrechung (0,096) verdoppelt die Kanten. Der Schleifer richtet die Tafel zur optischen Achse aus.",
            "Bolivien: Viloco, blonde schleifbare Kristalle. China: Yunnan und Sichuan, große braune Kristalle. Namibia und Australien: schöne helle Steine. Vereinigtes Königreich: Cornwall, seit der Antike abgebaut.",
            "Dem Wurzel- und dem Solarplexuschakra sowie dem Schützen zugeordnet. Man behält ihn bei langen Vorhaben in der Nähe. Reinigung mit klarem Wasser, ohne Salz; in sanfter Sonne aufladen. Kein Elixier."
        ),
        "pt" to GemDetails(
            "Deposita-se em torno dos granitos, em filões de quartzo percorridos por fluidos muito quentes carregados de estanho. Densa e resistente, sobrevive à erosão e acumula-se nos rios, onde durante muito tempo foi lavada como o ouro.",
            "Sistema tetragonal, prismas atarracados terminados em pirâmides. Clivagem imperfeita, fratura irregular. Dureza de 6 a 7, densidade de 6,80 a 7,10, índices de 1,997 a 2,093: a forte dupla refração (0,096) desdobra as arestas. O lapidário alinha a mesa com o eixo ótico.",
            "Bolívia: Viloco, cristais louros lapidáveis. China: Yunnan e Sichuan, grandes cristais castanhos. Namíbia e Austrália: belas pedras claras. Reino Unido: Cornualha, explorada desde a Antiguidade.",
            "Ligada aos chakras da raiz e do plexo solar e ao signo de Sagitário. Guarda-se por perto durante um longo projeto. Purificação com água limpa, sem sal; recarga ao sol suave. Sem elixir."
        ),
        "ru" to GemDetails(
            "Он отлагается вокруг гранитов, в кварцевых жилах, по которым движутся очень горячие оловоносные флюиды. Плотный и стойкий, он переживает эрозию и скапливается в реках, где его долго мыли, как золото.",
            "Тетрагональная сингония, короткие призмы с пирамидами. Спайность несовершенная, излом неровный. Твёрдость 6–7, плотность 6,80–7,10, показатели 1,997–2,093: сильное двупреломление (0,096) раздваивает рёбра. Огранщик ориентирует площадку по оптической оси.",
            "Боливия: Вилоко, светлые кристаллы для огранки. Китай: Юньнань и Сычуань, крупные бурые кристаллы. Намибия и Австралия: красивые светлые камни. Великобритания: Корнуолл, разрабатывался с древности.",
            "Связан с корневой чакрой и солнечным сплетением, со знаком Стрельца. Его держат рядом во время долгого дела. Очищение чистой водой, без соли; подзарядка на мягком солнце. Эликсир не готовят."
        ),
        "nl" to GemDetails(
            "Hij zet zich af rond graniet, in kwartsaders met zeer hete tinhoudende vloeistoffen. Dicht en sterk, overleeft hij erosie en hoopt zich op in rivieren, waar men hem lang als goud heeft gewassen.",
            "Tetragonaal stelsel, gedrongen prisma's met piramides. Onvolmaakte splijting, onregelmatige breuk. Hardheid 6 tot 7, dichtheid 6,80 tot 7,10, indices 1,997 tot 2,093: de sterke dubbelbreking (0,096) verdubbelt de ribben. De slijper richt de tafel op de optische as.",
            "Bolivia: Viloco, blonde slijpbare kristallen. China: Yunnan en Sichuan, grote bruine kristallen. Namibië en Australië: mooie lichte stenen. Verenigd Koninkrijk: Cornwall, sinds de oudheid ontgonnen.",
            "Verbonden met het wortel- en het zonnevlechtchakra en met Boogschutter. Men houdt hem bij zich tijdens een lang project. Reinigen met helder water, zonder zout; opladen in zachte zon. Geen elixer."
        ),
        "zh" to GemDetails(
            "它沉积于花岗岩周围的石英脉中，由极热的含锡流体形成。它致密坚韧，经得起侵蚀，聚集于河流，人们曾长期像淘金一样淘洗它。",
            "四方晶系，短柱状晶体，末端为锥面。解理不完全，断口不平坦。硬度6至7，密度6.80至7.10，折射率1.997至2.093：强双折射（0.096）使棱线重影。切割师将台面对准光轴。",
            "玻利维亚：维洛科，可切磨的浅黄褐晶体。中国：云南和四川，大颗褐色晶体。纳米比亚和澳大利亚：优质浅色宝石。英国：康沃尔，自古开采。",
            "与海底轮、太阳轮及射手座相关。人们在长期计划中将它带在身边。用清水净化，不用盐；在温和阳光下充能。不制作能量水。"
        )
    )

    private fun cuprite() = mapOf(
        "fr" to GemDetails(
            "Elle naît près de la surface, au-dessus des gisements de cuivre, quand l'eau et l'air oxydent les minerais profonds. Elle voisine avec le cuivre natif, la malachite et l'azurite ; certains cristaux sont couverts d'une fine peau verte de malachite.",
            "Système cubique : octaèdres, cubes et dodécaèdres. Clivage imparfait, dureté 3,5 à 4, densité 5,85 à 6,15, réfraction simple. Le lapidaire taille peu profond, car le rouge devient vite noir.",
            "Namibie : Onganja, cristaux de plusieurs centaines de carats, gisement épuisé. Russie : Rubtsovskoïe, dans l'Altaï. États-Unis : Bisbee, en Arizona. France : Chessy, dans le Rhône, célèbre pour ses octaèdres changés en malachite.",
            "Liée aux chakras racine et sacré, et au signe du Taureau. À garder sous vitrine, loin de la lumière. Ni eau, ni sel, ni élixir : le cuivre est toxique. On la purifie à la fumée ou au son ; lavez-vous les mains après contact."
        ),
        "en" to GemDetails(
            "It is born near the surface, above copper deposits, when water and air oxidise the deeper ores. It sits beside native copper, malachite and azurite; some crystals are covered by a thin green skin of malachite.",
            "Cubic system: octahedra, cubes and dodecahedra. Imperfect cleavage, hardness 3.5 to 4, density 5.85 to 6.15, single refraction. The cutter keeps it shallow, as the red soon turns black.",
            "Namibia: Onganja, crystals of several hundred carats, deposit exhausted. Russia: Rubtsovskoye in the Altai. United States: Bisbee, Arizona. France: Chessy, in the Rhône, famous for its octahedra turned into malachite.",
            "Linked to the root and sacral chakras and to Taurus. Keep in a display case, away from light. No water, salt or elixir: copper is toxic. Cleanse with smoke or sound; wash your hands after contact."
        ),
        "es" to GemDetails(
            "Nace cerca de la superficie, sobre los yacimientos de cobre, cuando el agua y el aire oxidan las menas profundas. Convive con el cobre nativo, la malaquita y la azurita; algunos cristales están cubiertos de una fina piel verde de malaquita.",
            "Sistema cúbico: octaedros, cubos y dodecaedros. Exfoliación imperfecta, dureza de 3,5 a 4, densidad de 5,85 a 6,15, refracción simple. El lapidario talla poco profundo, pues el rojo pronto se vuelve negro.",
            "Namibia: Onganja, cristales de varios cientos de quilates, yacimiento agotado. Rusia: Rubtsovskoye, en el Altái. Estados Unidos: Bisbee, en Arizona. Francia: Chessy, en el Ródano, célebre por sus octaedros convertidos en malaquita.",
            "Vinculada a los chakras raíz y sacro y al signo de Tauro. Se guarda en vitrina, lejos de la luz. Ni agua, ni sal, ni elixir: el cobre es tóxico. Se purifica con humo o sonido; lávese las manos tras el contacto."
        ),
        "it" to GemDetails(
            "Nasce vicino alla superficie, sopra i giacimenti di rame, quando acqua e aria ossidano i minerali profondi. Sta accanto al rame nativo, alla malachite e all'azzurrite; alcuni cristalli sono coperti da una sottile pelle verde di malachite.",
            "Sistema cubico: ottaedri, cubi e dodecaedri. Sfaldatura imperfetta, durezza da 3,5 a 4, densità da 5,85 a 6,15, rifrazione semplice. Il lapidario taglia poco profondo, perché il rosso diventa presto nero.",
            "Namibia: Onganja, cristalli di varie centinaia di carati, giacimento esaurito. Russia: Rubtsovskoe, nell'Altaj. Stati Uniti: Bisbee, in Arizona. Francia: Chessy, nel Rodano, celebre per gli ottaedri trasformati in malachite.",
            "Legata ai chakra della radice e sacrale e al segno del Toro. Da tenere in vetrina, lontano dalla luce. Né acqua, né sale, né elisir: il rame è tossico. Si purifica con il fumo o il suono; lavatevi le mani dopo il contatto."
        ),
        "de" to GemDetails(
            "Er entsteht nahe der Oberfläche über Kupferlagerstätten, wenn Wasser und Luft die tieferen Erze oxidieren. Er liegt neben gediegenem Kupfer, Malachit und Azurit; manche Kristalle überzieht eine dünne grüne Malachithaut.",
            "Kubisches System: Oktaeder, Würfel und Dodekaeder. Unvollkommene Spaltbarkeit, Härte 3,5 bis 4, Dichte 5,85 bis 6,15, einfache Lichtbrechung. Der Schleifer hält ihn flach, denn das Rot wird schnell schwarz.",
            "Namibia: Onganja, Kristalle von mehreren Hundert Karat, Vorkommen erschöpft. Russland: Rubzowskoje im Altai. USA: Bisbee, Arizona. Frankreich: Chessy an der Rhône, berühmt für seine in Malachit umgewandelten Oktaeder.",
            "Dem Wurzel- und dem Sakralchakra sowie dem Stier zugeordnet. In der Vitrine aufbewahren, fern vom Licht. Kein Wasser, kein Salz, kein Elixier: Kupfer ist giftig. Mit Rauch oder Klang reinigen; nach dem Berühren Hände waschen."
        ),
        "pt" to GemDetails(
            "Nasce perto da superfície, por cima dos jazigos de cobre, quando a água e o ar oxidam os minérios profundos. Convive com o cobre nativo, a malaquite e a azurite; alguns cristais estão cobertos por uma fina pele verde de malaquite.",
            "Sistema cúbico: octaedros, cubos e dodecaedros. Clivagem imperfeita, dureza de 3,5 a 4, densidade de 5,85 a 6,15, refração simples. O lapidário talha pouco profundo, porque o vermelho depressa se torna negro.",
            "Namíbia: Onganja, cristais de várias centenas de quilates, jazigo esgotado. Rússia: Rubtsovskoye, no Altai. Estados Unidos: Bisbee, no Arizona. França: Chessy, no Ródano, célebre pelos seus octaedros transformados em malaquite.",
            "Ligada aos chakras da raiz e sacro e ao signo de Touro. Guarde-a em vitrina, longe da luz. Nem água, nem sal, nem elixir: o cobre é tóxico. Purifica-se com fumo ou som; lave as mãos após o contacto."
        ),
        "ru" to GemDetails(
            "Он рождается у поверхности, над месторождениями меди, когда вода и воздух окисляют глубинные руды. Соседствует с самородной медью, малахитом и азуритом; некоторые кристаллы покрыты тонкой зелёной коркой малахита.",
            "Кубическая сингония: октаэдры, кубы и додекаэдры. Спайность несовершенная, твёрдость 3,5–4, плотность 5,85–6,15, преломление одинарное. Огранку делают неглубокой: красный быстро становится чёрным.",
            "Намибия: Онганджа, кристаллы в несколько сотен карат, месторождение исчерпано. Россия: Рубцовское на Алтае. США: Бисби, Аризона. Франция: Шесси, Рона, знаменит октаэдрами, превратившимися в малахит.",
            "Связан с корневой и сакральной чакрами и знаком Тельца. Хранить в витрине, вдали от света. Ни воды, ни соли, ни эликсира: медь токсична. Очищают дымом или звуком; после контакта мойте руки."
        ),
        "nl" to GemDetails(
            "Hij ontstaat dicht bij het oppervlak, boven koperafzettingen, wanneer water en lucht de diepere ertsen oxideren. Hij ligt naast gedegen koper, malachiet en azuriet; sommige kristallen dragen een dun groen malachiethuidje.",
            "Kubisch stelsel: octaëders, kubussen en dodecaëders. Onvolmaakte splijting, hardheid 3,5 tot 4, dichtheid 5,85 tot 6,15, enkelvoudige breking. De slijper houdt hem ondiep, want het rood wordt snel zwart.",
            "Namibië: Onganja, kristallen van honderden karaten, vindplaats uitgeput. Rusland: Roebtsovskoje in de Altaj. Verenigde Staten: Bisbee, Arizona. Frankrijk: Chessy, in de Rhône, beroemd om zijn in malachiet veranderde octaëders.",
            "Verbonden met het wortel- en het heiligbeenchakra en met Stier. Bewaar hem in een vitrine, weg van het licht. Geen water, zout of elixer: koper is giftig. Reinigen met rook of klank; was de handen na contact."
        ),
        "zh" to GemDetails(
            "它形成于铜矿床上方接近地表处，由水和空气氧化深部矿石而成。它与自然铜、孔雀石、蓝铜矿相伴；部分晶体覆有一层薄薄的绿色孔雀石。",
            "等轴晶系：八面体、立方体和十二面体。解理不完全，硬度3.5至4，密度5.85至6.15，单折射。切割师保持浅切，因红色很快会变黑。",
            "纳米比亚：翁甘贾，数百克拉的晶体，矿床已枯竭。俄罗斯：阿尔泰的鲁布佐夫斯科耶。美国：亚利桑那州比斯比。法国：罗讷省谢西，以转变为孔雀石的八面体闻名。",
            "与海底轮、脐轮及金牛座相关。应置于展柜中，避光保存。不沾水、不用盐、不制能量水：铜有毒。用烟熏或声音净化；接触后请洗手。"
        )
    )

    private fun wulfenite() = mapOf(
        "fr" to GemDetails(
            "Elle se forme dans la partie haute, oxydée, des gisements de plomb. L'eau y dissout la galène et rencontre le molybdène ; la wulfénite cristallise dans les fentes, avec la mimétite, la cérusite et la vanadinite.",
            "Système quadratique, tablettes carrées parfois minces comme du papier. Clivage net, dureté 2,5 à 3, densité 6,50 à 7,00, indices 2,283 à 2,405. La chaleur de la main ou un choc suffisent parfois à fendre un cristal.",
            "États-Unis : mine Red Cloud, en Arizona, cristaux rouges célèbres. Mexique : Los Lamentos. Namibie : Tsumeb, grands cristaux taillables. Autriche : Bad Bleiberg, en Carinthie, région où elle fut étudiée. Maroc : Mibladen.",
            "Liée aux chakras sacré et plexus solaire, et au signe du Sagittaire. On la regarde, on ne la porte pas. Ni eau, ni sel, ni élixir : elle contient du plomb. Purification à la fumée ou au son ; lavez-vous les mains après contact."
        ),
        "en" to GemDetails(
            "It forms in the upper, oxidised part of lead deposits. There water dissolves galena and meets molybdenum; wulfenite crystallises in the cracks with mimetite, cerussite and vanadinite.",
            "Tetragonal system, square tablets sometimes as thin as paper. Distinct cleavage, hardness 2.5 to 3, density 6.50 to 7.00, indices 2.283 to 2.405. The warmth of a hand or a knock is sometimes enough to split a crystal.",
            "United States: Red Cloud mine, Arizona, famous red crystals. Mexico: Los Lamentos. Namibia: Tsumeb, large cuttable crystals. Austria: Bad Bleiberg, in Carinthia, the region where it was studied. Morocco: Mibladen.",
            "Linked to the sacral and solar plexus chakras and to Sagittarius. It is looked at, not worn. No water, salt or elixir: it contains lead. Cleanse with smoke or sound; wash your hands after contact."
        ),
        "es" to GemDetails(
            "Se forma en la parte alta, oxidada, de los yacimientos de plomo. Allí el agua disuelve la galena y encuentra el molibdeno; la wulfenita cristaliza en las grietas, con la mimetita, la cerusita y la vanadinita.",
            "Sistema tetragonal, tablillas cuadradas a veces finas como el papel. Exfoliación clara, dureza de 2,5 a 3, densidad de 6,50 a 7,00, índices de 2,283 a 2,405. El calor de la mano o un golpe bastan a veces para partir un cristal.",
            "Estados Unidos: mina Red Cloud, en Arizona, cristales rojos célebres. México: Los Lamentos. Namibia: Tsumeb, grandes cristales tallables. Austria: Bad Bleiberg, en Carintia, región donde se estudió. Marruecos: Mibladen.",
            "Vinculada a los chakras sacro y del plexo solar y al signo de Sagitario. Se mira, no se lleva. Ni agua, ni sal, ni elixir: contiene plomo. Purificación con humo o sonido; lávese las manos tras el contacto."
        ),
        "it" to GemDetails(
            "Si forma nella parte alta, ossidata, dei giacimenti di piombo. L'acqua vi scioglie la galena e incontra il molibdeno; la wulfenite cristallizza nelle fessure, con la mimetite, la cerussite e la vanadinite.",
            "Sistema tetragonale, tavolette quadrate talvolta sottili come carta. Sfaldatura netta, durezza da 2,5 a 3, densità da 6,50 a 7,00, indici da 2,283 a 2,405. Il calore della mano o un urto bastano talvolta a spaccare un cristallo.",
            "Stati Uniti: miniera Red Cloud, in Arizona, celebri cristalli rossi. Messico: Los Lamentos. Namibia: Tsumeb, grandi cristalli tagliabili. Austria: Bad Bleiberg, in Carinzia, regione dove fu studiata. Marocco: Mibladen.",
            "Legata ai chakra sacrale e del plesso solare e al segno del Sagittario. Si guarda, non si indossa. Né acqua, né sale, né elisir: contiene piombo. Purificazione con il fumo o il suono; lavatevi le mani dopo il contatto."
        ),
        "de" to GemDetails(
            "Er bildet sich im oberen, oxidierten Teil von Bleilagerstätten. Dort löst Wasser den Bleiglanz und trifft auf Molybdän; Wulfenit kristallisiert in den Spalten, mit Mimetesit, Cerussit und Vanadinit.",
            "Tetragonales System, quadratische Täfelchen, manchmal dünn wie Papier. Deutliche Spaltbarkeit, Härte 2,5 bis 3, Dichte 6,50 bis 7,00, Brechungsindizes 2,283 bis 2,405. Die Wärme der Hand oder ein Stoß genügen manchmal, um einen Kristall zu spalten.",
            "USA: Red-Cloud-Mine, Arizona, berühmte rote Kristalle. Mexiko: Los Lamentos. Namibia: Tsumeb, große schleifbare Kristalle. Österreich: Bad Bleiberg in Kärnten, der Region, in der er untersucht wurde. Marokko: Mibladen.",
            "Dem Sakral- und dem Solarplexuschakra sowie dem Schützen zugeordnet. Man betrachtet ihn, man trägt ihn nicht. Kein Wasser, kein Salz, kein Elixier: Er enthält Blei. Mit Rauch oder Klang reinigen; nach dem Berühren Hände waschen."
        ),
        "pt" to GemDetails(
            "Forma-se na parte alta, oxidada, dos jazigos de chumbo. Aí a água dissolve a galena e encontra o molibdénio; a wulfenite cristaliza nas fendas, com a mimetite, a cerussite e a vanadinite.",
            "Sistema tetragonal, tabuletas quadradas por vezes finas como papel. Clivagem nítida, dureza de 2,5 a 3, densidade de 6,50 a 7,00, índices de 2,283 a 2,405. O calor da mão ou um choque bastam por vezes para fender um cristal.",
            "Estados Unidos: mina Red Cloud, no Arizona, célebres cristais vermelhos. México: Los Lamentos. Namíbia: Tsumeb, grandes cristais lapidáveis. Áustria: Bad Bleiberg, na Caríntia, região onde foi estudada. Marrocos: Mibladen.",
            "Ligada aos chakras sacro e do plexo solar e ao signo de Sagitário. Olha-se, não se usa. Nem água, nem sal, nem elixir: contém chumbo. Purificação com fumo ou som; lave as mãos após o contacto."
        ),
        "ru" to GemDetails(
            "Он образуется в верхней, окисленной части свинцовых месторождений. Там вода растворяет галенит и встречает молибден; вульфенит кристаллизуется в трещинах с миметитом, церусситом и ванадинитом.",
            "Тетрагональная сингония, квадратные таблички, иногда тонкие, как бумага. Ясная спайность, твёрдость 2,5–3, плотность 6,50–7,00, показатели 2,283–2,405. Иногда тепла руки или толчка достаточно, чтобы расколоть кристалл.",
            "США: рудник Ред-Клауд, Аризона, знаменитые красные кристаллы. Мексика: Лос-Ламентос. Намибия: Цумеб, крупные кристаллы для огранки. Австрия: Бад-Блайберг в Каринтии, крае, где его изучали. Марокко: Мибладен.",
            "Связан с сакральной чакрой и солнечным сплетением, со знаком Стрельца. На него смотрят, его не носят. Ни воды, ни соли, ни эликсира: в нём свинец. Очищение дымом или звуком; после контакта мойте руки."
        ),
        "nl" to GemDetails(
            "Hij vormt zich in het bovenste, geoxideerde deel van loodafzettingen. Water lost er galeniet op en ontmoet molybdeen; wulfeniet kristalliseert in de spleten, met mimetiet, cerussiet en vanadiniet.",
            "Tetragonaal stelsel, vierkante plaatjes soms dun als papier. Duidelijke splijting, hardheid 2,5 tot 3, dichtheid 6,50 tot 7,00, indices 2,283 tot 2,405. De warmte van een hand of een stoot volstaat soms om een kristal te splijten.",
            "Verenigde Staten: Red Cloud-mijn, Arizona, beroemde rode kristallen. Mexico: Los Lamentos. Namibië: Tsumeb, grote slijpbare kristallen. Oostenrijk: Bad Bleiberg in Karinthië, de streek waar hij werd bestudeerd. Marokko: Mibladen.",
            "Verbonden met het heiligbeen- en het zonnevlechtchakra en met Boogschutter. Men bekijkt hem, men draagt hem niet. Geen water, zout of elixer: hij bevat lood. Reinigen met rook of klank; was de handen na contact."
        ),
        "zh" to GemDetails(
            "它形成于铅矿床上部的氧化带。水溶解方铅矿并遇到钼；钼铅矿与砷铅矿、白铅矿、钒铅矿一起在裂隙中结晶。",
            "四方晶系，方形薄板，有时薄如纸。解理清晰，硬度2.5至3，密度6.50至7.00，折射率2.283至2.405。有时手温或轻轻一碰便足以使晶体开裂。",
            "美国：亚利桑那州红云矿，著名红色晶体。墨西哥：洛斯拉门托斯。纳米比亚：楚梅布，可切磨的大晶体。奥地利：克恩滕的巴德布莱贝格，当年研究它的地区。摩洛哥：米布拉登。",
            "与脐轮、太阳轮及射手座相关。只宜观赏，不宜佩戴。不沾水、不用盐、不制能量水：它含铅。用烟熏或声音净化；接触后请洗手。"
        )
    )
}
