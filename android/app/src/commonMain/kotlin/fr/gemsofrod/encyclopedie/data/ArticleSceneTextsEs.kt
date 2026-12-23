package fr.gemsofrod.encyclopedie.data

internal const val ES = """
ui|Animación|Reproducir|Pausar|Paso
roche_magmatique|El magma asciende desde las profundidades y llena una gran cámara.|En profundidad se enfría despacio: los cristales tienen tiempo de crecer. Es el granito.|En la superficie, la lava solidifica rápido: sus granos quedan diminutos.|Los diamantes del manto suben por una chimenea estrecha, la kimberlita.
roche_pegmatite|El granito solidifica desde los bordes. Queda una última bolsa de magma.|Es rica en agua y en elementos raros que los otros minerales no absorbieron.|En ese espacio libre, grandes cristales crecen desde las paredes.|Los elementos raros se reúnen: berilo, turmalina y morganita.
roche_metamorphique|Una roca antigua queda enterrada, cada vez más hondo.|El calor y la presión la pliegan sin fundirla.|Sus minerales se reorganizan y se alinean.|Nacen nuevos cristales: rubí en el mármol, granate en el esquisto.
roche_sedimentaire|Arena y restos se depositan bajo el agua, grano a grano.|El peso de las capas los compacta y luego se cementan.|Más tarde, el agua de lluvia disuelve la sílice y se filtra por las grietas.|El agua se va, la sílice queda: es el ópalo.
formation_diamant|A más de 150 km de profundidad, el calor y la presión son extremos.|Los átomos de carbono se unen en una red muy compacta: el diamante.|Un magma raro, la kimberlita, lo lleva rápidamente a la superficie.
formation_emeraude|La roca se fractura. Por ella circula agua hirviente.|Reúne elementos que rara vez son vecinos: el berilio, y el cromo o el vanadio.|Al enfriarse deposita prismas de seis caras: la esmeralda.
formation_corindon|El calor transforma rocas ricas en aluminio y pobres en sílice.|El corindón crece: rojo con cromo, azul con hierro y titanio.|La montaña se desgasta. Pesados y duros, rubíes y zafiros se acumulan en las gravas de los ríos.
cristal_cubique|La celda: tres ejes iguales, todos en ángulo recto.|Se repite idéntica en las tres direcciones.|El cristal conserva esa regularidad: aquí un octaedro, como el diamante.
cristal_quadratique|La celda: dos ejes iguales y un tercero distinto, todos en ángulo recto.|Se repite idéntica en las tres direcciones.|El cristal es un prisma de base cuadrada, como el circón.
cristal_hexagonal|La celda: tres ejes iguales a 120° y un eje vertical.|Las celdas encajan como las de un panal.|El cristal suele tener seis caras, como el berilo o el cuarzo.
cristal_monoclinique|La celda: tres ejes desiguales, uno de ellos inclinado.|Se repite, siempre con la misma inclinación.|El cristal es un prisma inclinado, como la ortosa o la azurita.
cristal_orthorhombique|La celda: tres ejes desiguales, todos en ángulo recto.|Se repite idéntica en las tres direcciones.|El cristal es un prisma recto, como el topacio o el peridoto.
cristal_triclinique|La celda: tres ejes desiguales, ningún ángulo recto.|Se repite, inclinada en todos los sentidos.|El cristal es el menos simétrico de todos, como la amazonita o la distena.
traitement_chauffage|El zafiro es pálido, velado por finas agujas de rutilo.|A muy alta temperatura, las agujas se disuelven y el color cambia.|Ya fría, la piedra es más viva y más pura. El efecto es estable.
traitement_huilage|Unas grietas blancas abiertas en la superficie molestan a la vista.|El aceite o la resina penetra y las vuelve casi invisibles.|Con la lupa, el relleno aún se adivina: reflejos grasos y burbujas.
traitement_irradiation|Este topacio sale de la tierra incoloro.|Una radiación modifica sus átomos: se vuelve marrón.|Un calentamiento suave estabiliza el color: pasa a azul.
traitement_diffusion|A la izquierda titanio, a la derecha berilio: elementos colorantes rodean la piedra.|A muy alta temperatura, el titanio queda en la superficie y el berilio entra en profundidad.|Al repulirlas, la primera pierde el color. La segunda lo conserva.
traitement_verre|Este rubí está atravesado por anchas fracturas.|Un vidrio de plomo fundido las rellena: la piedra parece pura.|Lo delatan destellos azules o anaranjados y burbujas. La piedra sigue siendo frágil.
traitement_teinture|La piedra es porosa y está surcada de grietas.|El tinte se infiltra y se concentra en los huecos.|Un algodón con acetona puede teñirse: la prueba daña la piedra, déjela a los profesionales.
traitement_blanchiment|Un jade presenta manchas marrones.|Un baño químico las borra, pero deja la materia porosa.|Después una resina rellena los poros. Los dos tratamientos suelen ir juntos.
traitement_hpht|Un diamante marrón se coloca entre yunques.|Presión y calor extremos reordenan sus átomos.|El diamante sale incoloro. Solo un laboratorio puede demostrarlo.
traitement_enrobage|Un vapor de metal se deposita sobre la piedra incolora.|Esa capa finísima crea colores irisados.|Con el uso se raya y desaparece primero en las aristas.
traitement_stabilisation|Esta turquesa es porosa y quebradiza.|La resina llena los poros: la piedra se endurece y su color se refuerza.|Una gota de agua queda en la superficie en lugar de absorberse.
traitement_laser|Una inclusión negra se ve en el diamante.|Un láser perfora un canal finísimo hasta ella.|Un ácido la blanquea. Con la lupa, el túnel sigue siendo visible.
instrument_refractometre|La piedra se apoya con la tabla hacia abajo sobre una gota de líquido.|Según el ángulo, la luz entra en la piedra o es devuelta por completo.|El límite entre claro y oscuro se lee en la escala: es el índice de refracción.
instrument_balance|Primero se pesa la piedra en el aire.|Sumergida en agua, recibe un empuje hacia arriba y parece más ligera.|La diferencia entre las dos pesadas da su densidad.
instrument_dichroscope|La luz atraviesa la piedra y entra en el tubo.|Un cristal de calcita la separa en dos imágenes.|Dos colores distintos: la piedra es pleocroica. Al girar, se intercambian.
instrument_polariscope|Dos filtros cruzados detienen la luz.|Se coloca una piedra entre ellos y se hace girar.|A la izquierda, un granate sigue oscuro. A la derecha, un zafiro se enciende y se apaga.
instrument_spectroscope|La luz atraviesa la piedra y luego un prisma.|El prisma la abre en arcoíris. Faltan algunos colores: la piedra los absorbió.|Esas bandas oscuras son una firma. Aquí, la del cromo en el rubí.
instrument_loupe|Los cristales incluidos cuentan el nacimiento de la piedra.|Un velo de gotas diminutas muestra una fractura cicatrizada de forma natural.|Unas burbujas en una grieta delatan un relleno.
instrument_uv|Con onda larga, el rubí brilla en rojo y algunos diamantes en azul.|En la oscuridad, el granate no reacciona.|Con onda corta la reacción cambia: se comparan las dos.
instrument_chelsea|A simple vista, estas tres piedras verdes se parecen.|A través del filtro, una esmeralda rica en cromo parece roja.|Las demás siguen verdes. Es un indicio, nunca una prueba.
instrument_mohs|Una punta más blanda resbala: su huella se borra.|Una punta más dura raya la piedra para siempre.|De 1 a 10 los saltos no son iguales: el diamante va muy por delante.
instrument_conductivite|La punta de la sonda está caliente.|El diamante se lleva el calor al instante, la imitación lo guarda bajo la punta.|El aparato lo indica. La moissanita también conduce el calor: hace falta una segunda prueba, eléctrica.
lapidaire_machine|La piedra, pegada al dop, toca el plato con el ángulo elegido.|Se levanta, se gira el índice y se talla la faceta siguiente.|Para cambiar el ángulo se desplaza el cabezal por el mástil.
lapidaire_disques|Desbaste: un grano grueso da la forma y deja rayas profundas.|Formado: un grano más fino coloca las facetas.|Prepulido: las rayas se vuelven invisibles a simple vista.|Pulido: la superficie es lisa y la piedra por fin devuelve la luz.
lapidaire_index|La rueda tiene 96 dientes. Ocho facetas: se para cada 12 dientes.|En cada parada, una faceta. La piedra se cierra, regular.|La misma rueda da 4, 6, 8 o 3 facetas: basta con dividir 96.
lapidaire_optique|Ángulo correcto: la luz se refleja dos veces y vuelve al ojo.|Pabellón demasiado plano: la luz pasa y se ve a través. Es la ventana.|Pabellón demasiado profundo: la luz escapa por el lado y el centro parece negro.
lapidaire_conservation|Agua tibia, jabón suave y cepillo blando.|Una piedra dura raya a las más blandas: una bolsita para cada una.|Un cambio brusco de calor a frío puede agrietar una piedra.
diamant_couleur|El diamante se coloca con la tabla hacia abajo sobre un fondo blanco.|Se rodea de piedras patrón, de incolora a amarilla.|Se acerca a la que tiene el mismo tono: ese es su grado.
diamant_purete|Nada que ver con la lupa de 10×: la piedra es muy pura.|Aparecen puntos diminutos, solo con la lupa.|Inclusiones visibles a simple vista: la piedra se clasifica I.
achat_examen|El color: ni demasiado pálido ni demasiado oscuro.|La pureza: la lupa recorre toda la piedra.|El origen y los tratamientos: escritos en el certificado.|El cuidado: la resistencia de la piedra decide su uso.
nuancier_couleur|El tono: rojo, verde, azul… la familia de color.|La saturación: de grisácea a intensa.|La luminosidad: de casi negra a clara.
litho_rechargement|Un enjuague con agua clara, salvo para las piedras blandas o porosas.|Una noche bajo la luna llena, el método considerado más suave.|Colocar la piedra sobre una drusa de cuarzo.
litho_associations|La tradición parte de una intención y luego elige la piedra.|Se reúnen dos o tres, mejor que un gran número.
meteorite_siderite|En un asteroide aún fundido, el metal pesado cae hacia el centro.|Un choque rompe el asteroide y libera su núcleo.|En una loncha pulida, el ácido revela un dibujo de láminas: las figuras de Widmanstätten.
meteorite_siderolithe|Cristales de olivino flotan sobre el metal fundido.|Se mezclan con él y todo se enfría muy despacio.|En loncha fina, la luz atraviesa el olivino como una vidriera.
meteorite_chondrite|Al principio del sistema solar, el polvo se funde en gotas.|Se enfrían y se aglomeran en un asteroide.|En sección, esas bolitas están intactas: son los cóndrulos.
meteorite_achondrite|Un cuerpo lo bastante grande se funde: el metal baja, las rocas ligeras suben.|La lava rompe la superficie y forma una corteza.|Un impacto arranca un fragmento, que a veces acaba en la Tierra.
fossile_ammonite|El amonites nada, luego muere y cae al fondo.|El lodo lo cubre. Los minerales sustituyen o rellenan la concha.|En sección aparecen sus cámaras. Algunos conservan un nácar irisado, la ammolita.
fossile_trilobite|El trilobite repta por el fondo del mar.|Una colada de lodo lo entierra y se endurece en esquisto.|Se abre la placa: a un lado el fósil, al otro su huella.
fossile_vertebre|Un hueso queda enterrado antes de destruirse.|El agua deposita sílice coloreada en cada una de sus celdas.|Convertido en ágata, el hueso se talla y se pule como una gema.
fossile_vegetal|Un árbol cae y las cenizas lo cubren.|La sílice llena la madera, célula a célula.|Todo se ha vuelto piedra, pero aún se cuentan los anillos.
fossile_ambre|La resina corre por la corteza. Un insecto se posa y queda atrapado.|Queda enterrada y se endurece durante millones de años.|Pulida, se convierte en ámbar, con su pasajero.
fossile_corail|Una colonia de coral construye su esqueleto calizo.|Enterrada, la sílice la sustituye, pólipo a pólipo.|Tallada en cabujón, muestra un dibujo de flores.
coquillage_gasteropode|La concha se enrolla a medida que el animal crece.|Dentro, el nácar se apila en láminas finísimas que descomponen la luz.|Al lijar la superficie aparece el nácar.
coquillage_bivalve|Un cuerpo extraño se cuela en la ostra.|Para protegerse, lo recubre de nácar, capa tras capa.|Al cabo de unos años, es una perla.
coquillage_nautile|El nautilo vive en la última cámara de su concha.|Al crecer cierra las cámaras antiguas. Un tubo, el sifón, las une.|Más o menos líquido en las cámaras: baja o sube.
"""
