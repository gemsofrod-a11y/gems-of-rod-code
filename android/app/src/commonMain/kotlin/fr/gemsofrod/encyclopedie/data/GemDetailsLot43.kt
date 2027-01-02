package fr.gemsofrod.encyclopedie.data

/** Rubriques approfondies, lot 43 (nouvelles pierres v10.14) : heliotrope, agate-mousse, agate-de-feu, sardonyx, prasiolite. */
object GemDetailsLot43 {
    val data: Map<String, Map<String, GemDetails>> by lazy {
        mapOf(
            "heliotrope" to heliotrope(),
            "agate-mousse" to agateMousse(),
            "agate-de-feu" to agateDeFeu(),
            "sardonyx" to sardonyx(),
            "prasiolite" to prasiolite()
        )
    }

    private fun heliotrope() = mapOf(
        "fr" to GemDetails(
            "L'héliotrope naît à basse température, quand des eaux riches en silice circulent dans les fissures et les cavités de roches volcaniques. La silice se dépose en calcédoine et emprisonne de fines particules de chlorite, qui la teintent en vert, puis de petits amas d'oxyde de fer qui forment les points rouges.",
            "Calcédoine faite de fibres de quartz microscopiques (système trigonal), sans cristaux visibles. Aucun clivage, cassure conchoïdale, éclat cireux à vitreux après polissage. Densité 2,55 à 2,70. Sa dureté régulière et l'absence de clivage en font une excellente pierre à graver.",
            "Inde : plateau du Deccan et Gujarat, principale source depuis l'Antiquité. Brésil : Rio Grande do Sul. Écosse : île de Rum, où il servait déjà d'outil au Mésolithique. On en trouve aussi en Australie et aux États-Unis.",
            "Pierre associée au chakra racine et au cœur, et au signe du Bélier. Au Moyen Âge, on voyait dans ses points rouges des gouttes de sang, et on lui attribuait le pouvoir d'arrêter les saignements : une croyance, jamais un soin. On la porte en bague ou on la garde en poche. Purification à l'eau claire, rechargement au soleil doux."
        ),
        "en" to GemDetails(
            "Bloodstone forms at low temperature when silica-rich waters circulate through cracks and cavities in volcanic rocks. The silica settles as chalcedony and traps fine particles of chlorite, which colour it green, then small clusters of iron oxide that form the red dots.",
            "Chalcedony made of microscopic quartz fibres (trigonal system), with no visible crystals. No cleavage, conchoidal fracture, waxy to vitreous lustre once polished. Density 2.55 to 2.70. Its even hardness and lack of cleavage make it an excellent stone for engraving.",
            "India: Deccan Plateau and Gujarat, the main source since antiquity. Brazil: Rio Grande do Sul. Scotland: the Isle of Rum, where it was already used for tools in the Mesolithic. Also found in Australia and the United States.",
            "Associated with the root and heart chakras and with Aries. In the Middle Ages its red dots were seen as drops of blood and it was thought to stop bleeding: a belief, never a treatment. It is worn as a ring or kept in a pocket. Cleanse with clear water, recharge in gentle sunlight."
        ),
        "es" to GemDetails(
            "El heliotropo nace a baja temperatura, cuando aguas ricas en sílice circulan por las fisuras y cavidades de rocas volcánicas. La sílice se deposita como calcedonia y atrapa finas partículas de clorita, que la tiñen de verde, y después pequeños grupos de óxido de hierro que forman los puntos rojos.",
            "Calcedonia formada por fibras de cuarzo microscópicas (sistema trigonal), sin cristales visibles. Sin exfoliación, fractura concoidea, brillo céreo a vítreo tras el pulido. Densidad de 2,55 a 2,70. Su dureza regular y la ausencia de exfoliación la hacen excelente para el grabado.",
            "India: meseta del Decán y Guyarat, principal fuente desde la Antigüedad. Brasil: Rio Grande do Sul. Escocia: isla de Rum, donde ya servía para hacer herramientas en el Mesolítico. También en Australia y Estados Unidos.",
            "Piedra asociada a los chakras raíz y corazón y al signo de Aries. En la Edad Media se veían en sus puntos rojos gotas de sangre y se creía que detenía las hemorragias: una creencia, nunca un tratamiento. Se lleva en anillo o en el bolsillo. Purificación con agua clara, recarga con sol suave."
        ),
        "it" to GemDetails(
            "L'eliotropio nasce a bassa temperatura, quando acque ricche di silice circolano nelle fessure e nelle cavità di rocce vulcaniche. La silice si deposita come calcedonio e imprigiona fini particelle di clorite, che lo tingono di verde, poi piccoli ammassi di ossido di ferro che formano i punti rossi.",
            "Calcedonio composto da fibre di quarzo microscopiche (sistema trigonale), senza cristalli visibili. Nessuna sfaldatura, frattura concoide, lucentezza da cerosa a vitrea dopo la lucidatura. Densità da 2,55 a 2,70. La durezza regolare e l'assenza di sfaldatura ne fanno un'ottima pietra da incisione.",
            "India: altopiano del Deccan e Gujarat, fonte principale fin dall'antichità. Brasile: Rio Grande do Sul. Scozia: isola di Rum, dove serviva già per fabbricare utensili nel Mesolitico. Si trova anche in Australia e negli Stati Uniti.",
            "Pietra associata ai chakra della radice e del cuore e al segno dell'Ariete. Nel Medioevo nei suoi punti rossi si vedevano gocce di sangue e si credeva che fermasse le emorragie: una credenza, mai una cura. Si porta all'anello o in tasca. Purificazione con acqua limpida, ricarica al sole dolce."
        ),
        "de" to GemDetails(
            "Heliotrop entsteht bei niedriger Temperatur, wenn kieselsäurereiches Wasser durch Risse und Hohlräume vulkanischer Gesteine fließt. Die Kieselsäure setzt sich als Chalcedon ab und schließt feine Chloritteilchen ein, die ihn grün färben, sowie kleine Eisenoxidansammlungen, die die roten Punkte bilden.",
            "Chalcedon aus mikroskopischen Quarzfasern (trigonales System) ohne sichtbare Kristalle. Keine Spaltbarkeit, muscheliger Bruch, poliert wachs- bis glasglänzend. Dichte 2,55 bis 2,70. Gleichmäßige Härte und fehlende Spaltbarkeit machen ihn zu einem hervorragenden Gravurstein.",
            "Indien: Dekkan-Hochland und Gujarat, seit der Antike die Hauptquelle. Brasilien: Rio Grande do Sul. Schottland: Insel Rum, wo er schon in der Mittelsteinzeit für Werkzeuge diente. Auch in Australien und den USA.",
            "Dem Wurzel- und dem Herzchakra sowie dem Widder zugeordnet. Im Mittelalter sah man in den roten Punkten Blutstropfen und glaubte, er stille Blutungen: ein Glaube, niemals eine Behandlung. Man trägt ihn als Ring oder in der Tasche. Reinigung mit klarem Wasser, Aufladen in milder Sonne."
        ),
        "pt" to GemDetails(
            "O heliotrópio nasce a baixa temperatura, quando águas ricas em sílica circulam nas fissuras e cavidades de rochas vulcânicas. A sílica deposita-se como calcedónia e aprisiona finas partículas de clorite, que a tingem de verde, e depois pequenos grupos de óxido de ferro que formam os pontos vermelhos.",
            "Calcedónia feita de fibras de quartzo microscópicas (sistema trigonal), sem cristais visíveis. Sem clivagem, fratura concoidal, brilho ceroso a vítreo após polimento. Densidade de 2,55 a 2,70. A dureza regular e a ausência de clivagem fazem dela uma excelente pedra de gravação.",
            "Índia: planalto do Decão e Guzerate, principal fonte desde a Antiguidade. Brasil: Rio Grande do Sul. Escócia: ilha de Rum, onde já servia para fazer ferramentas no Mesolítico. Também na Austrália e nos Estados Unidos.",
            "Pedra associada aos chakras raiz e coração e ao signo de Carneiro. Na Idade Média viam-se nos seus pontos vermelhos gotas de sangue e acreditava-se que estancava hemorragias: uma crença, nunca um tratamento. Usa-se em anel ou no bolso. Purificação com água limpa, recarga ao sol suave."
        ),
        "ru" to GemDetails(
            "Гелиотроп образуется при низкой температуре, когда богатые кремнезёмом воды движутся по трещинам и пустотам вулканических пород. Кремнезём осаждается в виде халцедона и захватывает мелкие частицы хлорита, придающие зелёный цвет, а затем скопления оксида железа, образующие красные точки.",
            "Халцедон из микроскопических волокон кварца (тригональная сингония), без видимых кристаллов. Спайности нет, излом раковистый, блеск после полировки от воскового до стеклянного. Плотность 2,55–2,70. Ровная твёрдость и отсутствие спайности делают его отличным камнем для резьбы.",
            "Индия: плоскогорье Декан и Гуджарат, главный источник с античности. Бразилия: Риу-Гранди-ду-Сул. Шотландия: остров Рам, где из него делали орудия уже в мезолите. Встречается также в Австралии и США.",
            "Связан с корневой и сердечной чакрами и со знаком Овна. В Средние века в красных точках видели капли крови и верили, что камень останавливает кровотечение: это поверье, а не лечение. Его носят в перстне или в кармане. Очищение чистой водой, подзарядка на мягком солнце."
        ),
        "nl" to GemDetails(
            "Heliotroop ontstaat bij lage temperatuur, wanneer kiezelzuurrijk water door scheuren en holtes in vulkanisch gesteente stroomt. Het kiezelzuur slaat neer als calcedoon en sluit fijne chlorietdeeltjes in, die hem groen kleuren, en daarna kleine ophopingen ijzeroxide die de rode stippen vormen.",
            "Calcedoon van microscopische kwartsvezels (trigonaal stelsel), zonder zichtbare kristallen. Geen splijting, schelpvormige breuk, was- tot glasglans na het polijsten. Dichtheid 2,55 tot 2,70. De gelijkmatige hardheid en het ontbreken van splijting maken hem uitstekend om te graveren.",
            "India: Deccanplateau en Gujarat, de belangrijkste bron sinds de oudheid. Brazilië: Rio Grande do Sul. Schotland: het eiland Rum, waar hij al in het mesolithicum voor werktuigen diende. Ook in Australië en de Verenigde Staten.",
            "Verbonden met het wortel- en het hartchakra en met het sterrenbeeld Ram. In de middeleeuwen zag men in de rode stippen bloeddruppels en geloofde men dat hij bloedingen stelpte: een geloof, nooit een behandeling. Men draagt hem als ring of in de zak. Reinigen met helder water, opladen in zachte zon."
        ),
        "zh" to GemDetails(
            "血石形成于低温环境：富含二氧化硅的水在火山岩的裂隙和空洞中流动，二氧化硅沉淀为玉髓，同时包裹细小的绿泥石颗粒而呈绿色，随后又包裹氧化铁小团块，形成红点。",
            "由显微石英纤维（三方晶系）构成的玉髓，没有可见晶体。无解理，贝壳状断口，抛光后呈蜡状至玻璃光泽。密度2.55至2.70。硬度均匀且无解理，是极佳的雕刻材料。",
            "印度：德干高原和古吉拉特邦，自古以来的主要产地。巴西：南里奥格兰德州。苏格兰：拉姆岛，中石器时代就已用它制作工具。澳大利亚和美国也有产出。",
            "与海底轮、心轮及白羊座相关。中世纪的人们把红点看作血滴，相信它能止血：这只是信仰，绝非治疗。可作戒指佩戴或放在口袋里。用清水净化，在柔和的阳光下充能。"
        )
    )

    private fun agateMousse() = mapOf(
        "fr" to GemDetails(
            "Des eaux chargées de silice remplissent lentement les cavités et les fissures de roches volcaniques. Pendant que la silice est encore un gel, des solutions riches en fer et en manganèse s'y infiltrent et se ramifient, comme l'encre dans un papier mouillé. La calcédoine durcit ensuite et fige ces dessins.",
            "Calcédoine microcristalline (quartz trigonal), sans clivage, à cassure conchoïdale. Densité 2,55 à 2,70, éclat cireux. Le lapidaire choisit l'épaisseur avec soin : trop épaisse, la pierre cache ses dessins ; trop mince, elle perd sa profondeur. On la taille en cabochon ou en plaque.",
            "Inde : plateau du Deccan, principale source. États-Unis : Montana, graviers de la rivière Yellowstone, célèbres pour leurs paysages noirs et bruns. Madagascar et Kazakhstan : belles dendrites noires sur fond clair. Aussi le Brésil et l'Uruguay.",
            "Liée au chakra du cœur et au signe de la Vierge. On lui prêtait autrefois le pouvoir de favoriser les récoltes, d'où la coutume d'en enterrer un fragment au jardin. On la porte en pendentif près du cœur. Purification à l'eau, rechargement sur la terre ou au soleil doux."
        ),
        "en" to GemDetails(
            "Silica-laden waters slowly fill cavities and cracks in volcanic rocks. While the silica is still a gel, solutions rich in iron and manganese seep in and branch out, like ink on wet paper. The chalcedony then hardens and freezes these patterns.",
            "Microcrystalline chalcedony (trigonal quartz), no cleavage, conchoidal fracture. Density 2.55 to 2.70, waxy lustre. The cutter chooses the thickness carefully: too thick and the stone hides its patterns, too thin and it loses depth. Cut as cabochons or slabs.",
            "India: Deccan Plateau, the main source. United States: Montana, gravels of the Yellowstone River, famous for their black and brown landscapes. Madagascar and Kazakhstan: fine black dendrites on a pale ground. Also Brazil and Uruguay.",
            "Linked to the heart chakra and to Virgo. It was once thought to favour harvests, hence the custom of burying a piece in the garden. Worn as a pendant near the heart. Cleanse with water, recharge on the earth or in gentle sunlight."
        ),
        "es" to GemDetails(
            "Aguas cargadas de sílice rellenan lentamente cavidades y fisuras de rocas volcánicas. Mientras la sílice es todavía un gel, soluciones ricas en hierro y manganeso se infiltran y se ramifican, como la tinta en un papel mojado. Después la calcedonia se endurece y fija esos dibujos.",
            "Calcedonia microcristalina (cuarzo trigonal), sin exfoliación, de fractura concoidea. Densidad de 2,55 a 2,70, brillo céreo. El lapidario elige el grosor con cuidado: demasiado gruesa, la piedra oculta sus dibujos; demasiado fina, pierde profundidad. Se talla en cabujón o en placa.",
            "India: meseta del Decán, fuente principal. Estados Unidos: Montana, gravas del río Yellowstone, famosas por sus paisajes negros y pardos. Madagascar y Kazajistán: bellas dendritas negras sobre fondo claro. También Brasil y Uruguay.",
            "Vinculada al chakra del corazón y al signo de Virgo. Antiguamente se creía que favorecía las cosechas, de ahí la costumbre de enterrar un fragmento en el jardín. Se lleva como colgante cerca del corazón. Purificación con agua, recarga sobre la tierra o con sol suave."
        ),
        "it" to GemDetails(
            "Acque cariche di silice riempiono lentamente cavità e fessure di rocce vulcaniche. Mentre la silice è ancora un gel, soluzioni ricche di ferro e manganese vi si infiltrano e si ramificano, come inchiostro su carta bagnata. Il calcedonio poi indurisce e fissa questi disegni.",
            "Calcedonio microcristallino (quarzo trigonale), senza sfaldatura, a frattura concoide. Densità da 2,55 a 2,70, lucentezza cerosa. Il lapidario sceglie lo spessore con cura: troppo spessa, la pietra nasconde i disegni; troppo sottile, perde profondità. Si taglia a cabochon o in lastra.",
            "India: altopiano del Deccan, fonte principale. Stati Uniti: Montana, ghiaie del fiume Yellowstone, celebri per i loro paesaggi neri e bruni. Madagascar e Kazakistan: belle dendriti nere su fondo chiaro. Anche Brasile e Uruguay.",
            "Legata al chakra del cuore e al segno della Vergine. Un tempo si credeva che favorisse i raccolti, da cui l'usanza di sotterrarne un frammento in giardino. Si porta come pendente vicino al cuore. Purificazione con acqua, ricarica sulla terra o al sole dolce."
        ),
        "de" to GemDetails(
            "Kieselsäurehaltiges Wasser füllt langsam Hohlräume und Risse vulkanischer Gesteine. Solange die Kieselsäure noch ein Gel ist, dringen eisen- und manganreiche Lösungen ein und verzweigen sich wie Tinte auf nassem Papier. Danach erhärtet der Chalcedon und hält diese Zeichnungen fest.",
            "Mikrokristalliner Chalcedon (trigonaler Quarz), keine Spaltbarkeit, muscheliger Bruch. Dichte 2,55 bis 2,70, Wachsglanz. Der Schleifer wählt die Dicke sorgfältig: zu dick verbirgt der Stein seine Zeichnung, zu dünn verliert er Tiefe. Man schleift ihn als Cabochon oder Platte.",
            "Indien: Dekkan-Hochland, die Hauptquelle. USA: Montana, Kiese des Yellowstone River, berühmt für ihre schwarz-braunen Landschaften. Madagaskar und Kasachstan: schöne schwarze Dendriten auf hellem Grund. Auch Brasilien und Uruguay.",
            "Dem Herzchakra und der Jungfrau zugeordnet. Früher glaubte man, er fördere die Ernte, daher der Brauch, ein Stück im Garten zu vergraben. Man trägt ihn als Anhänger nahe am Herzen. Reinigung mit Wasser, Aufladen auf der Erde oder in milder Sonne."
        ),
        "pt" to GemDetails(
            "Águas carregadas de sílica enchem lentamente cavidades e fissuras de rochas vulcânicas. Enquanto a sílica ainda é um gel, soluções ricas em ferro e manganês infiltram-se e ramificam-se, como tinta em papel molhado. Depois a calcedónia endurece e fixa esses desenhos.",
            "Calcedónia microcristalina (quartzo trigonal), sem clivagem, de fratura concoidal. Densidade de 2,55 a 2,70, brilho ceroso. O lapidário escolhe a espessura com cuidado: demasiado espessa, a pedra esconde os desenhos; demasiado fina, perde profundidade. Lapida-se em cabochão ou em placa.",
            "Índia: planalto do Decão, principal fonte. Estados Unidos: Montana, cascalhos do rio Yellowstone, célebres pelas suas paisagens negras e castanhas. Madagáscar e Cazaquistão: belas dendrites negras sobre fundo claro. Também Brasil e Uruguai.",
            "Ligada ao chakra do coração e ao signo de Virgem. Antigamente acreditava-se que favorecia as colheitas, daí o costume de enterrar um fragmento no jardim. Usa-se em pendente junto ao coração. Purificação com água, recarga sobre a terra ou ao sol suave."
        ),
        "ru" to GemDetails(
            "Насыщенные кремнезёмом воды медленно заполняют пустоты и трещины вулканических пород. Пока кремнезём остаётся гелем, в него проникают растворы железа и марганца и ветвятся, как чернила на мокрой бумаге. Затем халцедон твердеет и закрепляет рисунок.",
            "Микрокристаллический халцедон (тригональный кварц), спайности нет, излом раковистый. Плотность 2,55–2,70, блеск восковой. Огранщик тщательно выбирает толщину: в слишком толстом камне рисунок не виден, слишком тонкий теряет глубину. Обрабатывают кабошоном или пластиной.",
            "Индия: плоскогорье Декан, главный источник. США: Монтана, галечники реки Йеллоустон, известные чёрно-бурыми пейзажами. Мадагаскар и Казахстан: красивые чёрные дендриты на светлом фоне. Также Бразилия и Уругвай.",
            "Связан с сердечной чакрой и знаком Девы. Когда-то верили, что он помогает урожаю, отсюда обычай закапывать кусочек в саду. Его носят как кулон у сердца. Очищение водой, подзарядка на земле или на мягком солнце."
        ),
        "nl" to GemDetails(
            "Water vol kiezelzuur vult langzaam holtes en scheuren in vulkanisch gesteente. Zolang het kiezelzuur nog een gel is, dringen ijzer- en mangaanrijke oplossingen binnen en vertakken ze zich, als inkt op nat papier. Daarna verhardt de calcedoon en legt hij die tekeningen vast.",
            "Microkristallijne calcedoon (trigonaal kwarts), geen splijting, schelpvormige breuk. Dichtheid 2,55 tot 2,70, wasglans. De slijper kiest de dikte met zorg: te dik verbergt de steen zijn tekening, te dun verliest hij diepte. Geslepen als cabochon of plaat.",
            "India: Deccanplateau, de belangrijkste bron. Verenigde Staten: Montana, grind van de Yellowstone, beroemd om zijn zwart-bruine landschappen. Madagaskar en Kazachstan: mooie zwarte dendrieten op lichte ondergrond. Ook Brazilië en Uruguay.",
            "Verbonden met het hartchakra en met Maagd. Vroeger geloofde men dat hij de oogst bevorderde, vandaar de gewoonte een stukje in de tuin te begraven. Men draagt hem als hanger bij het hart. Reinigen met water, opladen op de aarde of in zachte zon."
        ),
        "zh" to GemDetails(
            "富含二氧化硅的水缓慢填充火山岩的空洞和裂隙。当二氧化硅仍为凝胶时，富含铁和锰的溶液渗入并分枝扩散，如同墨水落在湿纸上。随后玉髓硬化，将图案定格。",
            "微晶质玉髓（三方晶系石英），无解理，贝壳状断口。密度2.55至2.70，蜡状光泽。切割师需仔细选择厚度：太厚会遮住图案，太薄则失去层次。通常切磨成弧面或薄片。",
            "印度：德干高原，主要产地。美国：蒙大拿州黄石河砾石，以黑褐色“风景”闻名。马达加斯加和哈萨克斯坦：浅底上的精美黑色树枝晶。巴西和乌拉圭亦有产出。",
            "与心轮和处女座相关。过去人们相信它有助于丰收，因此有在花园里埋一小块的习俗。可作吊坠佩戴于心口附近。用水净化，在土地上或柔和阳光下充能。"
        )
    )

    private fun agateDeFeu() = mapOf(
        "fr" to GemDetails(
            "Des eaux chaudes chargées de silice et de fer circulent dans des roches volcaniques. Dans les cavités, elles déposent une calcédoine en grappes, alternant des couches très fines de silice et de goethite ou de limonite. La régularité de ces dépôts crée l'iridescence ; une calcédoine incolore recouvre souvent le tout.",
            "Calcédoine (quartz trigonal microcristallin) à surface en grappe de raisin. Aucun clivage, cassure conchoïdale, densité 2,60 à 2,64. L'effet de feu est une interférence en couches minces, comme sur une bulle de savon : la couleur change avec l'épaisseur des couches et l'angle de vue.",
            "Mexique : Aguascalientes et Calvillo, principale source des belles pierres. États-Unis : Arizona (Deer Creek, Saddle Mountain), Californie et Nouveau-Mexique. Elle n'est connue que dans cette région du monde.",
            "Associée aux chakras racine et sacré, et au signe du Bélier. On la choisit pour retrouver élan et courage sans perdre pied. Elle se porte en bague ou en pendentif. Purification à l'eau claire, rechargement au soleil doux."
        ),
        "en" to GemDetails(
            "Hot waters carrying silica and iron circulate through volcanic rocks. In cavities they deposit chalcedony in grape-like clusters, alternating very thin layers of silica and goethite or limonite. The regularity of these deposits creates the iridescence; colourless chalcedony often covers the whole.",
            "Chalcedony (microcrystalline trigonal quartz) with a botryoidal surface. No cleavage, conchoidal fracture, density 2.60 to 2.64. The fire is thin-film interference, as on a soap bubble: the colour changes with layer thickness and viewing angle.",
            "Mexico: Aguascalientes and Calvillo, the main source of fine stones. United States: Arizona (Deer Creek, Saddle Mountain), California and New Mexico. It is known only from this part of the world.",
            "Associated with the root and sacral chakras and with Aries. Chosen to regain drive and courage without losing one's footing. Worn as a ring or pendant. Cleanse with clear water, recharge in gentle sunlight."
        ),
        "es" to GemDetails(
            "Aguas calientes cargadas de sílice y hierro circulan por rocas volcánicas. En las cavidades depositan una calcedonia arracimada que alterna capas muy finas de sílice y de goethita o limonita. La regularidad de esos depósitos crea la iridiscencia; una calcedonia incolora suele recubrir el conjunto.",
            "Calcedonia (cuarzo trigonal microcristalino) de superficie arracimada. Sin exfoliación, fractura concoidea, densidad de 2,60 a 2,64. El fuego es una interferencia en capas finas, como en una pompa de jabón: el color cambia con el grosor de las capas y el ángulo de visión.",
            "México: Aguascalientes y Calvillo, principal fuente de las piedras bellas. Estados Unidos: Arizona (Deer Creek, Saddle Mountain), California y Nuevo México. Solo se conoce en esta región del mundo.",
            "Asociada a los chakras raíz y sacro y al signo de Aries. Se elige para recuperar el impulso y el valor sin perder pie. Se lleva en anillo o colgante. Purificación con agua clara, recarga con sol suave."
        ),
        "it" to GemDetails(
            "Acque calde cariche di silice e ferro circolano in rocce vulcaniche. Nelle cavità depositano un calcedonio a grappolo, alternando strati sottilissimi di silice e di goethite o limonite. La regolarità di questi depositi crea l'iridescenza; un calcedonio incolore ricopre spesso il tutto.",
            "Calcedonio (quarzo trigonale microcristallino) a superficie botrioidale. Nessuna sfaldatura, frattura concoide, densità da 2,60 a 2,64. Il fuoco è un'interferenza in strati sottili, come su una bolla di sapone: il colore cambia con lo spessore degli strati e l'angolo di osservazione.",
            "Messico: Aguascalientes e Calvillo, fonte principale delle pietre più belle. Stati Uniti: Arizona (Deer Creek, Saddle Mountain), California e Nuovo Messico. È nota solo in questa parte del mondo.",
            "Associata ai chakra della radice e sacrale e al segno dell'Ariete. La si sceglie per ritrovare slancio e coraggio senza perdere l'equilibrio. Si porta all'anello o come pendente. Purificazione con acqua limpida, ricarica al sole dolce."
        ),
        "de" to GemDetails(
            "Heißes Wasser mit Kieselsäure und Eisen fließt durch vulkanische Gesteine. In Hohlräumen setzt es traubigen Chalcedon ab, in dem sich hauchdünne Schichten aus Kieselsäure und Goethit oder Limonit abwechseln. Die Regelmäßigkeit dieser Lagen erzeugt das Irisieren; farbloser Chalcedon überdeckt oft das Ganze.",
            "Chalcedon (mikrokristalliner trigonaler Quarz) mit traubiger Oberfläche. Keine Spaltbarkeit, muscheliger Bruch, Dichte 2,60 bis 2,64. Das Feuer ist Interferenz an dünnen Schichten wie bei einer Seifenblase: Die Farbe ändert sich mit Schichtdicke und Blickwinkel.",
            "Mexiko: Aguascalientes und Calvillo, Hauptquelle schöner Steine. USA: Arizona (Deer Creek, Saddle Mountain), Kalifornien und New Mexico. Er ist nur aus dieser Weltgegend bekannt.",
            "Dem Wurzel- und dem Sakralchakra sowie dem Widder zugeordnet. Man wählt ihn, um Schwung und Mut zurückzugewinnen, ohne den Halt zu verlieren. Als Ring oder Anhänger getragen. Reinigung mit klarem Wasser, Aufladen in milder Sonne."
        ),
        "pt" to GemDetails(
            "Águas quentes carregadas de sílica e ferro circulam em rochas vulcânicas. Nas cavidades depositam uma calcedónia em cachos, alternando camadas muito finas de sílica e de goethite ou limonite. A regularidade destes depósitos cria a iridescência; uma calcedónia incolor cobre muitas vezes o conjunto.",
            "Calcedónia (quartzo trigonal microcristalino) de superfície botrioidal. Sem clivagem, fratura concoidal, densidade de 2,60 a 2,64. O fogo é uma interferência em camadas finas, como numa bola de sabão: a cor muda com a espessura das camadas e o ângulo de visão.",
            "México: Aguascalientes e Calvillo, principal fonte das belas pedras. Estados Unidos: Arizona (Deer Creek, Saddle Mountain), Califórnia e Novo México. Só é conhecida nesta região do mundo.",
            "Associada aos chakras raiz e sacral e ao signo de Carneiro. Escolhe-se para recuperar ímpeto e coragem sem perder o pé. Usa-se em anel ou pendente. Purificação com água limpa, recarga ao sol suave."
        ),
        "ru" to GemDetails(
            "Горячие воды с кремнезёмом и железом движутся по вулканическим породам. В пустотах они откладывают гроздевидный халцедон, где чередуются тончайшие слои кремнезёма и гётита или лимонита. Равномерность этих слоёв и создаёт иризацию; сверху часто лежит бесцветный халцедон.",
            "Халцедон (микрокристаллический тригональный кварц) с гроздевидной поверхностью. Спайности нет, излом раковистый, плотность 2,60–2,64. Огонь — это интерференция в тонких плёнках, как на мыльном пузыре: цвет меняется с толщиной слоёв и углом зрения.",
            "Мексика: Агуаскальентес и Кальвильо, главный источник красивых камней. США: Аризона (Дир-Крик, Сэддл-Маунтин), Калифорния и Нью-Мексико. Известен только в этой части мира.",
            "Связан с корневой и сакральной чакрами и со знаком Овна. Его выбирают, чтобы вернуть порыв и смелость, не теряя опоры. Носят в кольце или кулоне. Очищение чистой водой, подзарядка на мягком солнце."
        ),
        "nl" to GemDetails(
            "Heet water met kiezelzuur en ijzer stroomt door vulkanisch gesteente. In holtes zet het druifvormige calcedoon af, waarin zeer dunne lagen kiezelzuur en goethiet of limoniet elkaar afwisselen. De regelmaat van die lagen geeft de iriserende kleuren; kleurloze calcedoon bedekt vaak het geheel.",
            "Calcedoon (microkristallijn trigonaal kwarts) met druifvormig oppervlak. Geen splijting, schelpvormige breuk, dichtheid 2,60 tot 2,64. Het vuur is interferentie in dunne lagen, zoals bij een zeepbel: de kleur verandert met de laagdikte en de kijkhoek.",
            "Mexico: Aguascalientes en Calvillo, de belangrijkste bron van mooie stenen. Verenigde Staten: Arizona (Deer Creek, Saddle Mountain), Californië en New Mexico. Hij is alleen uit dit deel van de wereld bekend.",
            "Verbonden met het wortel- en het sacraalchakra en met Ram. Men kiest hem om elan en moed terug te vinden zonder de grond te verliezen. Gedragen als ring of hanger. Reinigen met helder water, opladen in zachte zon."
        ),
        "zh" to GemDetails(
            "富含二氧化硅和铁的热水在火山岩中流动，在空洞里沉积出葡萄状玉髓，由极薄的二氧化硅层与针铁矿或褐铁矿层交替构成。这些沉积层的规则性产生了晕彩；外面常覆盖一层无色玉髓。",
            "玉髓（微晶质三方石英），表面呈葡萄状。无解理，贝壳状断口，密度2.60至2.64。火彩属于薄膜干涉，如同肥皂泡：颜色随层厚和观察角度而变化。",
            "墨西哥：阿瓜斯卡连特斯和卡尔维约，优质宝石的主要产地。美国：亚利桑那州（鹿溪、鞍山）、加利福尼亚州和新墨西哥州。目前仅见于世界这一地区。",
            "与海底轮、脐轮及白羊座相关。人们选择它来找回冲劲与勇气而不失稳重。可作戒指或吊坠。用清水净化，在柔和阳光下充能。"
        )
    )

    private fun sardonyx() = mapOf(
        "fr" to GemDetails(
            "Des eaux riches en silice remplissent par étapes les bulles de gaz de laves refroidies. Chaque apport dépose une couche de calcédoine ; la teneur en fer varie, et les bandes prennent une teinte brune, rouge ou blanche. Quand les couches se déposent à plat au fond de la cavité, elles restent droites et parallèles.",
            "Calcédoine microcristalline (quartz trigonal), sans clivage, à cassure conchoïdale. Densité 2,55 à 2,70, éclat cireux à vitreux. Le graveur oriente la pierre pour que les bandes soient parallèles à la table ; deux ou trois couches bien nettes valent mieux que beaucoup de bandes fines.",
            "Inde : Gujarat, source historique de l'Antiquité. Brésil : Rio Grande do Sul, et Uruguay : Artigas, qui fournissent l'essentiel aujourd'hui. Idar-Oberstein, en Allemagne, reste le grand centre de gravure et de teinture des agates.",
            "Liée aux chakras racine et sacré, et au signe du Lion ; c'est l'une des pierres de naissance du mois d'août. Les soldats romains la portaient gravée de Mars ou d'Hercule pour se donner du courage. Purification à l'eau, rechargement au soleil doux."
        ),
        "en" to GemDetails(
            "Silica-rich waters fill the gas bubbles of cooled lavas in stages. Each inflow deposits a layer of chalcedony; the iron content varies and the bands turn brown, red or white. When layers settle flat at the bottom of the cavity they stay straight and parallel.",
            "Microcrystalline chalcedony (trigonal quartz), no cleavage, conchoidal fracture. Density 2.55 to 2.70, waxy to vitreous lustre. The engraver orients the stone so that the bands run parallel to the table; two or three crisp layers are better than many thin ones.",
            "India: Gujarat, the historic source of antiquity. Brazil: Rio Grande do Sul, and Uruguay: Artigas, which supply most stones today. Idar-Oberstein in Germany remains the great centre for engraving and dyeing agates.",
            "Linked to the root and sacral chakras and to Leo; it is one of the birthstones of August. Roman soldiers wore it engraved with Mars or Hercules to give themselves courage. Cleanse with water, recharge in gentle sunlight."
        ),
        "es" to GemDetails(
            "Aguas ricas en sílice rellenan por etapas las burbujas de gas de lavas enfriadas. Cada aporte deposita una capa de calcedonia; el contenido de hierro varía y las bandas se vuelven pardas, rojas o blancas. Cuando las capas se depositan planas en el fondo de la cavidad, quedan rectas y paralelas.",
            "Calcedonia microcristalina (cuarzo trigonal), sin exfoliación, de fractura concoidea. Densidad de 2,55 a 2,70, brillo céreo a vítreo. El grabador orienta la piedra para que las bandas queden paralelas a la tabla; dos o tres capas nítidas valen más que muchas bandas finas.",
            "India: Guyarat, fuente histórica de la Antigüedad. Brasil: Rio Grande do Sul, y Uruguay: Artigas, que aportan hoy la mayor parte. Idar-Oberstein, en Alemania, sigue siendo el gran centro de grabado y teñido de ágatas.",
            "Vinculada a los chakras raíz y sacro y al signo de Leo; es una de las piedras de nacimiento de agosto. Los soldados romanos la llevaban grabada con Marte o Hércules para darse valor. Purificación con agua, recarga con sol suave."
        ),
        "it" to GemDetails(
            "Acque ricche di silice riempiono a tappe le bolle di gas di lave raffreddate. Ogni apporto deposita uno strato di calcedonio; il tenore di ferro varia e le bande diventano brune, rosse o bianche. Quando gli strati si depositano in piano sul fondo della cavità, restano diritti e paralleli.",
            "Calcedonio microcristallino (quarzo trigonale), senza sfaldatura, a frattura concoide. Densità da 2,55 a 2,70, lucentezza da cerosa a vitrea. L'incisore orienta la pietra perché le bande siano parallele alla tavola; due o tre strati netti valgono più di tante bande sottili.",
            "India: Gujarat, fonte storica dell'antichità. Brasile: Rio Grande do Sul, e Uruguay: Artigas, che oggi forniscono la maggior parte. Idar-Oberstein, in Germania, resta il grande centro di incisione e tintura delle agate.",
            "Legata ai chakra della radice e sacrale e al segno del Leone; è una delle pietre di nascita di agosto. I soldati romani la portavano incisa con Marte o Ercole per farsi coraggio. Purificazione con acqua, ricarica al sole dolce."
        ),
        "de" to GemDetails(
            "Kieselsäurereiches Wasser füllt schrittweise die Gasblasen erkalteter Laven. Jeder Zufluss lagert eine Chalcedonschicht ab; der Eisengehalt schwankt, und die Bänder werden braun, rot oder weiß. Setzen sich die Schichten flach am Boden des Hohlraums ab, bleiben sie gerade und parallel.",
            "Mikrokristalliner Chalcedon (trigonaler Quarz), keine Spaltbarkeit, muscheliger Bruch. Dichte 2,55 bis 2,70, Wachs- bis Glasglanz. Der Graveur richtet den Stein so aus, dass die Bänder parallel zur Tafel liegen; zwei oder drei klare Schichten sind besser als viele dünne.",
            "Indien: Gujarat, historische Quelle der Antike. Brasilien: Rio Grande do Sul, und Uruguay: Artigas, die heute das meiste liefern. Idar-Oberstein in Deutschland bleibt das große Zentrum für Gravur und Färbung von Achaten.",
            "Dem Wurzel- und dem Sakralchakra sowie dem Löwen zugeordnet; er ist einer der Geburtssteine des Augusts. Römische Soldaten trugen ihn mit Mars oder Herkules graviert, um sich Mut zu machen. Reinigung mit Wasser, Aufladen in milder Sonne."
        ),
        "pt" to GemDetails(
            "Águas ricas em sílica enchem por etapas as bolhas de gás de lavas arrefecidas. Cada aporte deposita uma camada de calcedónia; o teor de ferro varia e as bandas ficam castanhas, vermelhas ou brancas. Quando as camadas se depositam planas no fundo da cavidade, mantêm-se retas e paralelas.",
            "Calcedónia microcristalina (quartzo trigonal), sem clivagem, de fratura concoidal. Densidade de 2,55 a 2,70, brilho ceroso a vítreo. O gravador orienta a pedra para que as bandas fiquem paralelas à mesa; duas ou três camadas nítidas valem mais do que muitas bandas finas.",
            "Índia: Guzerate, fonte histórica da Antiguidade. Brasil: Rio Grande do Sul, e Uruguai: Artigas, que fornecem hoje o essencial. Idar-Oberstein, na Alemanha, continua a ser o grande centro de gravação e tingimento de ágatas.",
            "Ligada aos chakras raiz e sacral e ao signo de Leão; é uma das pedras de nascimento de agosto. Os soldados romanos usavam-na gravada com Marte ou Hércules para ganhar coragem. Purificação com água, recarga ao sol suave."
        ),
        "ru" to GemDetails(
            "Богатые кремнезёмом воды поэтапно заполняют газовые пузыри остывших лав. Каждое поступление откладывает слой халцедона; содержание железа меняется, и полосы становятся бурыми, красными или белыми. Если слои ложатся плоско на дно полости, они остаются прямыми и параллельными.",
            "Микрокристаллический халцедон (тригональный кварц), спайности нет, излом раковистый. Плотность 2,55–2,70, блеск от воскового до стеклянного. Резчик располагает камень так, чтобы полосы шли параллельно площадке; два-три чётких слоя лучше множества тонких.",
            "Индия: Гуджарат, исторический источник античности. Бразилия: Риу-Гранди-ду-Сул, и Уругвай: Артигас — сегодня дают основную часть. Идар-Оберштайн в Германии остаётся крупным центром резьбы и окраски агатов.",
            "Связан с корневой и сакральной чакрами и знаком Льва; один из камней рождения августа. Римские солдаты носили его с изображением Марса или Геркулеса, чтобы придать себе храбрости. Очищение водой, подзарядка на мягком солнце."
        ),
        "nl" to GemDetails(
            "Kiezelzuurrijk water vult in fasen de gasbellen van afgekoelde lava. Elke aanvoer zet een laag calcedoon af; het ijzergehalte wisselt en de banden worden bruin, rood of wit. Zetten de lagen zich vlak af op de bodem van de holte, dan blijven ze recht en evenwijdig.",
            "Microkristallijne calcedoon (trigonaal kwarts), geen splijting, schelpvormige breuk. Dichtheid 2,55 tot 2,70, was- tot glasglans. De graveur richt de steen zo dat de banden evenwijdig aan de tafel lopen; twee of drie scherpe lagen zijn beter dan veel dunne.",
            "India: Gujarat, de historische bron van de oudheid. Brazilië: Rio Grande do Sul, en Uruguay: Artigas, die nu het meeste leveren. Idar-Oberstein in Duitsland blijft het grote centrum voor het graveren en verven van agaat.",
            "Verbonden met het wortel- en het sacraalchakra en met Leeuw; hij is een van de geboortestenen van augustus. Romeinse soldaten droegen hem met Mars of Hercules erin gegraveerd om zich moed te geven. Reinigen met water, opladen in zachte zon."
        ),
        "zh" to GemDetails(
            "富含二氧化硅的水分阶段填充冷却熔岩中的气泡。每次补给都沉积一层玉髓；铁含量不同，条带便呈褐、红或白色。当各层平铺沉积在空洞底部时，条带就保持平直且平行。",
            "微晶质玉髓（三方晶系石英），无解理，贝壳状断口。密度2.55至2.70，蜡状至玻璃光泽。雕刻师会调整方向，使条带与台面平行；两三层清晰的条带胜过许多细条带。",
            "印度：古吉拉特邦，古代的历史产地。巴西南里奥格兰德州和乌拉圭阿蒂加斯是如今的主要来源。德国伊达尔-奥伯施泰因仍是玛瑙雕刻和染色的重镇。",
            "与海底轮、脐轮及狮子座相关；它是八月的诞生石之一。罗马士兵佩戴刻有战神马尔斯或赫拉克勒斯的缠丝玛瑙以壮胆。用水净化，在柔和阳光下充能。"
        )
    )

    private fun prasiolite() = mapOf(
        "fr" to GemDetails(
            "Comme l'améthyste, elle cristallise dans des cavités de roches volcaniques à partir d'eaux riches en silice et en un peu de fer. La couleur verte vient du fer à l'état Fe²⁺. Dans la nature, c'est la chaleur d'une coulée voisine qui a transformé quelques rares améthystes ; en atelier, on reproduit ce chauffage.",
            "Quartz de système trigonal, prismes à six pans terminés en pyramide. Aucun clivage, cassure conchoïdale, éclat vitreux. Densité 2,65, indices 1,544 à 1,553. Sans clivage et de dureté 7, elle se facette facilement, souvent en grandes tailles à cause de sa couleur claire.",
            "Pologne : Płóczki Górne, en Basse-Silésie, gisement naturel le mieux étudié. Canada : Thunder Bay, et Namibie : Rooisand, petites quantités naturelles. Brésil : Bahia (et Montezuma, dans le Minas Gerais), dont l'améthyste verdit au chauffage et alimente le marché.",
            "Liée aux chakras du cœur et de la couronne, et au signe de la Balance. On la choisit pour méditer et retrouver une humeur égale. Elle se porte en pendentif ou en bague. Purification à l'eau claire ; rechargement à la lumière de la lune, car le soleil peut la décolorer."
        ),
        "en" to GemDetails(
            "Like amethyst, it crystallises in cavities of volcanic rocks from waters rich in silica with a little iron. The green comes from iron in the Fe²⁺ state. In nature, the heat of a nearby lava flow transformed a few rare amethysts; workshops reproduce this heating.",
            "Trigonal quartz, six-sided prisms ending in a pyramid. No cleavage, conchoidal fracture, vitreous lustre. Density 2.65, indices 1.544 to 1.553. With no cleavage and a hardness of 7 it facets easily, often in large sizes because of its pale colour.",
            "Poland: Płóczki Górne in Lower Silesia, the best-studied natural deposit. Canada: Thunder Bay, and Namibia: Rooisand, small natural quantities. Brazil: Bahia (and Montezuma in Minas Gerais), whose amethyst turns green on heating and supplies the market.",
            "Linked to the heart and crown chakras and to Libra. Chosen for meditation and to recover an even mood. Worn as a pendant or ring. Cleanse with clear water; recharge in moonlight, as the sun may fade it."
        ),
        "es" to GemDetails(
            "Como la amatista, cristaliza en cavidades de rocas volcánicas a partir de aguas ricas en sílice y con algo de hierro. El verde procede del hierro en estado Fe²⁺. En la naturaleza, el calor de una colada cercana transformó unas pocas amatistas; en el taller se reproduce ese calentamiento.",
            "Cuarzo trigonal, prismas de seis caras rematados en pirámide. Sin exfoliación, fractura concoidea, brillo vítreo. Densidad 2,65, índices de 1,544 a 1,553. Sin exfoliación y con dureza 7, se faceta con facilidad, a menudo en tamaños grandes por su color claro.",
            "Polonia: Płóczki Górne, en Baja Silesia, el yacimiento natural mejor estudiado. Canadá: Thunder Bay, y Namibia: Rooisand, pequeñas cantidades naturales. Brasil: Bahía (y Montezuma, en Minas Gerais), cuya amatista se vuelve verde al calentarla y abastece el mercado.",
            "Vinculada a los chakras del corazón y de la corona y al signo de Libra. Se elige para meditar y recuperar un ánimo sereno. Se lleva en colgante o anillo. Purificación con agua clara; recarga a la luz de la luna, pues el sol puede decolorarla."
        ),
        "it" to GemDetails(
            "Come l'ametista, cristallizza in cavità di rocce vulcaniche da acque ricche di silice e con un po' di ferro. Il verde viene dal ferro allo stato Fe²⁺. In natura il calore di una colata vicina ha trasformato poche rare ametiste; in laboratorio si riproduce questo riscaldamento.",
            "Quarzo trigonale, prismi a sei facce terminati a piramide. Nessuna sfaldatura, frattura concoide, lucentezza vitrea. Densità 2,65, indici da 1,544 a 1,553. Senza sfaldatura e con durezza 7 si sfaccetta facilmente, spesso in grandi dimensioni per il suo colore chiaro.",
            "Polonia: Płóczki Górne, in Bassa Slesia, il giacimento naturale meglio studiato. Canada: Thunder Bay, e Namibia: Rooisand, piccole quantità naturali. Brasile: Bahia (e Montezuma, nel Minas Gerais), la cui ametista diventa verde al riscaldamento e rifornisce il mercato.",
            "Legata ai chakra del cuore e della corona e al segno della Bilancia. La si sceglie per meditare e ritrovare un umore sereno. Si porta come pendente o all'anello. Purificazione con acqua limpida; ricarica alla luce della luna, perché il sole può scolorirla."
        ),
        "de" to GemDetails(
            "Wie Amethyst kristallisiert er in Hohlräumen vulkanischer Gesteine aus kieselsäurereichem, leicht eisenhaltigem Wasser. Das Grün stammt von Eisen im Zustand Fe²⁺. In der Natur hat die Hitze eines nahen Lavastroms einige wenige Amethyste umgewandelt; in der Werkstatt ahmt man dieses Erhitzen nach.",
            "Trigonaler Quarz, sechsseitige Prismen mit Pyramidenspitze. Keine Spaltbarkeit, muscheliger Bruch, Glasglanz. Dichte 2,65, Brechungsindizes 1,544 bis 1,553. Ohne Spaltbarkeit und mit Härte 7 lässt er sich leicht facettieren, wegen der hellen Farbe oft in großen Größen.",
            "Polen: Płóczki Górne in Niederschlesien, das am besten untersuchte natürliche Vorkommen. Kanada: Thunder Bay, und Namibia: Rooisand, kleine natürliche Mengen. Brasilien: Bahia (und Montezuma in Minas Gerais), dessen Amethyst beim Erhitzen grün wird und den Markt versorgt.",
            "Dem Herz- und dem Kronenchakra sowie der Waage zugeordnet. Man wählt ihn zur Meditation und für eine ausgeglichene Stimmung. Als Anhänger oder Ring getragen. Reinigung mit klarem Wasser; Aufladen im Mondlicht, denn die Sonne kann ihn ausbleichen."
        ),
        "pt" to GemDetails(
            "Como a ametista, cristaliza em cavidades de rochas vulcânicas a partir de águas ricas em sílica e com um pouco de ferro. O verde vem do ferro no estado Fe²⁺. Na natureza, o calor de uma escoada próxima transformou algumas raras ametistas; na oficina reproduz-se esse aquecimento.",
            "Quartzo trigonal, prismas de seis faces terminados em pirâmide. Sem clivagem, fratura concoidal, brilho vítreo. Densidade 2,65, índices de 1,544 a 1,553. Sem clivagem e com dureza 7, faceta-se facilmente, muitas vezes em tamanhos grandes devido à cor clara.",
            "Polónia: Płóczki Górne, na Baixa Silésia, o jazigo natural mais bem estudado. Canadá: Thunder Bay, e Namíbia: Rooisand, pequenas quantidades naturais. Brasil: Bahia (e Montezuma, em Minas Gerais), cuja ametista fica verde ao ser aquecida e abastece o mercado.",
            "Ligada aos chakras do coração e da coroa e ao signo de Balança. Escolhe-se para meditar e recuperar um humor sereno. Usa-se em pendente ou anel. Purificação com água limpa; recarga à luz da lua, pois o sol pode descolorá-la."
        ),
        "ru" to GemDetails(
            "Как и аметист, он кристаллизуется в пустотах вулканических пород из богатых кремнезёмом вод с примесью железа. Зелёный цвет даёт железо в состоянии Fe²⁺. В природе жар соседнего лавового потока изменил лишь немногие аметисты; в мастерских этот нагрев воспроизводят.",
            "Кварц тригональной сингонии, шестигранные призмы с пирамидальной вершиной. Спайности нет, излом раковистый, блеск стеклянный. Плотность 2,65, показатели 1,544–1,553. Без спайности и с твёрдостью 7 он легко гранится, часто в крупных размерах из-за светлой окраски.",
            "Польша: Плучки-Гурне в Нижней Силезии, лучше всего изученное природное месторождение. Канада: Тандер-Бей, и Намибия: Рооисанд, небольшие природные количества. Бразилия: Баия (и Монтезума в Минас-Жерайсе), где аметист зеленеет при нагреве и снабжает рынок.",
            "Связан с сердечной и коронной чакрами и знаком Весов. Его выбирают для медитации и ровного настроения. Носят в кулоне или кольце. Очищение чистой водой; подзарядка при лунном свете, так как на солнце он может выцвести."
        ),
        "nl" to GemDetails(
            "Net als amethist kristalliseert hij in holtes van vulkanisch gesteente uit water rijk aan kiezelzuur met wat ijzer. Het groen komt van ijzer in de toestand Fe²⁺. In de natuur heeft de hitte van een naburige lavastroom enkele zeldzame amethisten veranderd; in het atelier bootst men die verhitting na.",
            "Trigonale kwarts, zeszijdige prisma's met een piramidetop. Geen splijting, schelpvormige breuk, glasglans. Dichtheid 2,65, indices 1,544 tot 1,553. Zonder splijting en met hardheid 7 is hij makkelijk te facetteren, door zijn lichte kleur vaak in grote maten.",
            "Polen: Płóczki Górne in Neder-Silezië, de best bestudeerde natuurlijke vindplaats. Canada: Thunder Bay, en Namibië: Rooisand, kleine natuurlijke hoeveelheden. Brazilië: Bahia (en Montezuma in Minas Gerais), waar amethist bij verhitting groen wordt en de markt voorziet.",
            "Verbonden met het hart- en het kruinchakra en met Weegschaal. Men kiest hem om te mediteren en een gelijkmatige stemming terug te vinden. Gedragen als hanger of ring. Reinigen met helder water; opladen in maanlicht, want de zon kan hem verbleken."
        ),
        "zh" to GemDetails(
            "与紫水晶一样，它在火山岩空洞中由富含二氧化硅并带少量铁的水结晶而成。绿色来自Fe²⁺状态的铁。在自然界，邻近熔岩流的热量使少数紫水晶变色；工坊则重现这种加热。",
            "三方晶系石英，六方柱体，顶端呈锥形。无解理，贝壳状断口，玻璃光泽。密度2.65，折射率1.544至1.553。无解理且硬度为7，易于刻面；因颜色较浅，常切磨成大颗粒。",
            "波兰：下西里西亚的普沃奇基古尔内，研究最充分的天然产地。加拿大桑德贝和纳米比亚鲁伊桑德有少量天然产出。巴西：巴伊亚州（及米纳斯吉拉斯州蒙特祖马），当地紫水晶加热后变绿，供应市场。",
            "与心轮、顶轮及天秤座相关。人们选择它来冥想、恢复平和的心境。可作吊坠或戒指。用清水净化；宜在月光下充能，因为阳光可能使其褪色。"
        )
    )
}
