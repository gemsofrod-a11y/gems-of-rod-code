package fr.gemsofrod.encyclopedie.data

internal const val PT = """
ui|Animação|Reproduzir|Pausar|Etapa
roche_magmatique|O magma sobe das profundezas e enche uma grande câmara.|Em profundidade arrefece devagar: os cristais têm tempo de crescer. É o granito.|À superfície, a lava solidifica depressa: os seus grãos ficam minúsculos.|Os diamantes do manto sobem por uma chaminé estreita, o kimberlito.
roche_pegmatite|O granito solidifica a partir das bordas. Resta uma última bolsa de magma.|É rica em água e em elementos raros que os outros minerais não absorveram.|Nesse espaço livre, grandes cristais crescem a partir das paredes.|Os elementos raros reúnem-se: berilo, turmalina e morganite.
roche_metamorphique|Uma rocha antiga é enterrada, cada vez mais fundo.|O calor e a pressão dobram-na sem a fundir.|Os seus minerais reorganizam-se e alinham-se.|Nascem novos cristais: rubi no mármore, granada no xisto.
roche_sedimentaire|Areia e detritos depositam-se debaixo de água, grão a grão.|O peso das camadas compacta-os e depois cimentam-se.|Mais tarde, a água da chuva dissolve a sílica e infiltra-se nas fissuras.|A água vai-se, a sílica fica: é a opala.
formation_diamant|A mais de 150 km de profundidade, o calor e a pressão são extremos.|Os átomos de carbono ligam-se numa rede muito compacta: o diamante.|Um magma raro, o kimberlito, leva-o rapidamente à superfície.
formation_emeraude|A rocha fratura-se. Nela circula água escaldante.|Reúne elementos que raramente são vizinhos: o berílio, e o crómio ou o vanádio.|Ao arrefecer, deposita prismas de seis faces: a esmeralda.
formation_corindon|O calor transforma rochas ricas em alumínio e pobres em sílica.|O coríndon cresce: vermelho com crómio, azul com ferro e titânio.|A montanha desgasta-se. Pesados e duros, rubis e safiras acumulam-se nos cascalhos dos rios.
cristal_cubique|A célula: três eixos iguais, todos em ângulo reto.|Repete-se de forma idêntica nas três direções.|O cristal mantém essa regularidade: aqui um octaedro, como o diamante.
cristal_quadratique|A célula: dois eixos iguais e um terceiro diferente, todos em ângulo reto.|Repete-se de forma idêntica nas três direções.|O cristal é um prisma de base quadrada, como o zircão.
cristal_hexagonal|A célula: três eixos iguais a 120° e um eixo vertical.|As células encaixam como os favos de uma colmeia.|O cristal tem muitas vezes seis faces, como o berilo ou o quartzo.
cristal_monoclinique|A célula: três eixos desiguais, um deles inclinado.|Repete-se, sempre com a mesma inclinação.|O cristal é um prisma inclinado, como a ortóclase ou a azurite.
cristal_orthorhombique|A célula: três eixos desiguais, todos em ângulo reto.|Repete-se de forma idêntica nas três direções.|O cristal é um prisma reto, como o topázio ou o peridoto.
cristal_triclinique|A célula: três eixos desiguais, nenhum ângulo reto.|Repete-se, inclinada em todos os sentidos.|O cristal é o menos simétrico de todos, como a amazonite ou a cianite.
traitement_chauffage|A safira é pálida, velada por finas agulhas de rutilo.|A temperatura muito alta, as agulhas dissolvem-se e a cor muda.|Depois de arrefecer, a pedra fica mais viva e mais pura. O efeito é estável.
traitement_huilage|Fissuras brancas abertas à superfície perturbam a vista.|O óleo ou a resina penetra e torna-as quase invisíveis.|À lupa, o enchimento ainda se adivinha: reflexos gordurosos e bolhas.
traitement_irradiation|Este topázio sai da terra incolor.|Uma radiação altera os seus átomos: fica castanho.|Um aquecimento ligeiro estabiliza a cor: passa a azul.
traitement_diffusion|À esquerda o titânio, à direita o berílio: elementos corantes rodeiam a pedra.|A temperatura muito alta, o titânio fica à superfície, o berílio entra em profundidade.|Repolida, a primeira perde a cor. A segunda conserva-a.
traitement_verre|Este rubi é atravessado por fraturas largas.|Um vidro de chumbo fundido enche-as: a pedra parece pura.|Denunciam-no clarões azuis ou alaranjados e bolhas. A pedra continua frágil.
traitement_teinture|A pedra é porosa e percorrida por fissuras.|O corante infiltra-se e concentra-se nas cavidades.|Um algodão com acetona pode ganhar cor: o teste danifica a pedra, deixe-o aos profissionais.
traitement_blanchiment|Um jade tem manchas castanhas.|Um banho químico apaga-as, mas deixa a matéria porosa.|Uma resina enche depois os poros. Os dois tratamentos andam muitas vezes juntos.
traitement_hpht|Um diamante castanho é colocado entre bigornas.|Pressão e calor extremos reordenam os seus átomos.|O diamante sai incolor. Só um laboratório o pode provar.
traitement_enrobage|Um vapor de metal deposita-se na pedra incolor.|Esta camada finíssima cria cores iridescentes.|Com o uso, risca-se e desaparece primeiro nas arestas.
traitement_stabilisation|Esta turquesa é porosa e quebradiça.|A resina enche os poros: a pedra endurece e a cor reforça-se.|Uma gota de água fica à superfície em vez de ser absorvida.
traitement_laser|Vê-se uma inclusão negra no diamante.|Um laser abre um canal finíssimo até ela.|Um ácido branqueia-a. À lupa, o túnel continua visível.
instrument_refractometre|A pedra é pousada com a mesa para baixo, sobre uma gota de líquido.|Conforme o ângulo, a luz entra na pedra ou é toda devolvida.|O limite entre claro e escuro lê-se na escala: é o índice de refração.
instrument_balance|A pedra é primeiro pesada no ar.|Mergulhada em água, é empurrada para cima e parece mais leve.|A diferença entre as duas pesagens dá a sua densidade.
instrument_dichroscope|A luz atravessa a pedra e entra no tubo.|Um cristal de calcite separa-a em duas imagens.|Duas cores diferentes: a pedra é pleocroica. Ao rodar, trocam de lugar.
instrument_polariscope|Dois filtros cruzados travam a luz.|Coloca-se uma pedra entre eles e faz-se rodar.|À esquerda, uma granada continua escura. À direita, uma safira acende e apaga.
instrument_spectroscope|A luz atravessa a pedra e depois um prisma.|O prisma abre-a em arco-íris. Faltam algumas cores: a pedra absorveu-as.|Essas faixas escuras são uma assinatura. Aqui, a do crómio no rubi.
instrument_loupe|Cristais incluídos contam o nascimento da pedra.|Um véu de gotículas mostra uma fratura cicatrizada naturalmente.|Bolhas numa fissura denunciam um enchimento.
instrument_uv|Com onda longa, o rubi brilha a vermelho e alguns diamantes a azul.|No escuro, a granada não reage.|Com onda curta a reação muda: comparam-se as duas.
instrument_chelsea|A olho nu, estas três pedras verdes parecem-se.|Através do filtro, uma esmeralda rica em crómio parece vermelha.|As outras continuam verdes. É um indício, nunca uma prova.
instrument_mohs|Uma ponta mais mole desliza: a marca apaga-se.|Uma ponta mais dura risca a pedra para sempre.|De 1 a 10, os degraus não são iguais: o diamante está muito à frente.
instrument_conductivite|A ponta da sonda é aquecida.|O diamante leva logo o calor, a imitação guarda-o debaixo da ponta.|O aparelho mostra-o. A moissanite também conduz o calor: é preciso um segundo teste, elétrico.
lapidaire_machine|A pedra, colada ao dop, toca no prato com o ângulo escolhido.|Levanta-se, roda-se o índice e talha-se a faceta seguinte.|Para mudar de ângulo, desloca-se a cabeça ao longo do mastro.
lapidaire_disques|Desbaste: um grão grosso dá a forma e deixa riscos profundos.|Formação: um grão mais fino coloca as facetas.|Pré-polimento: os riscos tornam-se invisíveis a olho nu.|Polimento: a superfície é lisa e a pedra devolve enfim a luz.
lapidaire_index|A roda tem 96 dentes. Oito facetas: para-se a cada 12 dentes.|Em cada paragem, uma faceta. A pedra fecha-se, regular.|A mesma roda dá 4, 6, 8 ou 3 facetas: basta dividir 96.
lapidaire_optique|Ângulo certo: a luz reflete-se duas vezes e volta ao olho.|Pavilhão demasiado raso: a luz passa e vê-se através. É a janela.|Pavilhão demasiado fundo: a luz foge pelo lado e o centro parece preto.
lapidaire_conservation|Água morna, sabão suave e escova macia.|Uma pedra dura risca as mais moles: uma bolsinha para cada uma.|Uma passagem brusca do quente ao frio pode fender uma pedra.
diamant_couleur|O diamante é pousado com a mesa para baixo sobre fundo branco.|Rodeia-se de pedras-padrão, do incolor ao amarelo.|Aproxima-se da que tem o mesmo tom: é o seu grau.
diamant_purete|Nada a ver à lupa de 10×: a pedra é muito pura.|Aparecem pontos minúsculos, só à lupa.|Inclusões visíveis a olho nu: a pedra é classificada I.
achat_examen|A cor: nem demasiado pálida, nem demasiado escura.|A pureza: a lupa percorre toda a pedra.|A origem e os tratamentos: escritos no certificado.|O cuidado: a resistência da pedra decide o seu uso.
nuancier_couleur|A tonalidade: vermelho, verde, azul… a família de cor.|A saturação: de acinzentada a intensa.|A luminosidade: de quase preta a clara.
litho_rechargement|Uma passagem por água limpa, exceto para pedras moles ou porosas.|Uma noite sob a lua cheia, o método tido como mais suave.|Pousar a pedra numa drusa de quartzo.
litho_associations|A tradição parte de uma intenção e só depois escolhe a pedra.|Juntam-se duas ou três, em vez de um grande número.
meteorite_siderite|Num asteroide ainda fundido, o metal pesado desce para o centro.|Um choque parte o asteroide e liberta o seu núcleo.|Numa fatia polida, o ácido revela um desenho de lamelas: as figuras de Widmanstätten.
meteorite_siderolithe|Cristais de olivina flutuam sobre o metal fundido.|Misturam-se com ele e tudo arrefece muito devagar.|Em fatia fina, a luz atravessa a olivina como um vitral.
meteorite_chondrite|No início do sistema solar, as poeiras fundem-se em gotas.|Arrefecem e aglomeram-se num asteroide.|Em corte, essas bolinhas estão intactas: são os côndrulos.
meteorite_achondrite|Um corpo suficientemente grande funde: o metal desce, as rochas leves sobem.|A lava rompe a superfície e forma uma crosta.|Um impacto arranca um fragmento, que por vezes acaba na Terra.
fossile_ammonite|A amonite nada, depois morre e cai no fundo.|A lama cobre-a. Minerais substituem ou enchem a concha.|Em corte, surgem as suas câmaras. Algumas guardam um nácar iridescente, a amolite.
fossile_trilobite|A trilobite rasteja no fundo do mar.|Uma corrente de lama enterra-a e endurece em xisto.|Abre-se a placa: de um lado o fóssil, do outro a sua marca.
fossile_vertebre|Um osso é enterrado antes de ser destruído.|A água deposita sílica colorida em cada uma das suas células.|Transformado em ágata, o osso é talhado e polido como uma gema.
fossile_vegetal|Uma árvore cai e as cinzas cobrem-na.|A sílica enche a madeira, célula a célula.|Tudo se tornou pedra, mas ainda se contam os anéis.
fossile_ambre|A resina escorre pela casca. Um inseto pousa e fica preso.|É enterrada e endurece durante milhões de anos.|Polida, torna-se âmbar, com o seu passageiro.
fossile_corail|Uma colónia de coral constrói o seu esqueleto calcário.|Enterrada, é substituída por sílica, pólipo a pólipo.|Talhada em cabochão, mostra um padrão de flores.
coquillage_gasteropode|A concha enrola-se à medida que o animal cresce.|No interior, o nácar empilha-se em lâminas finíssimas que decompõem a luz.|Lixada a superfície, surge o nácar.
coquillage_bivalve|Um corpo estranho entra na ostra.|Para se proteger, ela reveste-o de nácar, camada após camada.|Ao fim de alguns anos, é uma pérola.
coquillage_nautile|O náutilo vive na última câmara da sua concha.|Ao crescer, fecha as câmaras antigas. Um tubo, o sifão, liga-as.|Mais ou menos líquido nas câmaras: desce ou sobe.
"""
