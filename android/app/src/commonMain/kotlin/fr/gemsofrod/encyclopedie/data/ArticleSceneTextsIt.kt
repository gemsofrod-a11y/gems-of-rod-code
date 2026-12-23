package fr.gemsofrod.encyclopedie.data

internal const val IT = """
ui|Animazione|Riproduci|Metti in pausa|Fase
roche_magmatique|Il magma sale dalle profondità e riempie una grande camera.|In profondità si raffredda lentamente: i cristalli hanno il tempo di crescere. È il granito.|In superficie la lava solidifica in fretta: i suoi grani restano minuscoli.|I diamanti del mantello risalgono da un camino stretto, la kimberlite.
roche_pegmatite|Il granito solidifica a partire dai bordi. Resta un'ultima sacca di magma.|È ricca d'acqua e di elementi rari che gli altri minerali non hanno assorbito.|In questo spazio libero, grandi cristalli crescono dalle pareti.|Gli elementi rari si riuniscono: berillo, tormalina e morganite.
roche_metamorphique|Una roccia antica viene sepolta, sempre più in profondità.|Il calore e la pressione la piegano senza fonderla.|I suoi minerali si riorganizzano e si allineano.|Nascono nuovi cristalli: rubino nel marmo, granato nello scisto.
roche_sedimentaire|Sabbia e detriti si depositano sott'acqua, grano dopo grano.|Il peso degli strati li compatta, poi si cementano.|Più tardi l'acqua piovana scioglie la silice e si infiltra nelle fessure.|L'acqua se ne va, la silice resta: è l'opale.
formation_diamant|A oltre 150 km di profondità, calore e pressione sono estremi.|Gli atomi di carbonio si legano in un reticolo molto compatto: il diamante.|Un magma raro, la kimberlite, lo porta rapidamente in superficie.
formation_emeraude|La roccia si frattura. Vi circola acqua bollente.|Riunisce elementi che raramente sono vicini: il berillio, e il cromo o il vanadio.|Raffreddandosi deposita prismi a sei facce: lo smeraldo.
formation_corindon|Il calore trasforma rocce ricche di alluminio e povere di silice.|Il corindone cresce: rosso con il cromo, blu con ferro e titanio.|La montagna si consuma. Pesanti e duri, rubini e zaffiri si accumulano nelle ghiaie dei fiumi.
cristal_cubique|La cella: tre assi uguali, tutti ad angolo retto.|Si ripete identica nelle tre direzioni.|Il cristallo conserva questa regolarità: qui un ottaedro, come il diamante.
cristal_quadratique|La cella: due assi uguali e un terzo diverso, tutti ad angolo retto.|Si ripete identica nelle tre direzioni.|Il cristallo è un prisma a base quadrata, come lo zircone.
cristal_hexagonal|La cella: tre assi uguali a 120° e un asse verticale.|Le celle si incastrano come quelle di un alveare.|Il cristallo ha spesso sei facce, come il berillo o il quarzo.
cristal_monoclinique|La cella: tre assi disuguali, uno dei quali inclinato.|Si ripete, sempre con la stessa inclinazione.|Il cristallo è un prisma inclinato, come l'ortoclasio o l'azzurrite.
cristal_orthorhombique|La cella: tre assi disuguali, tutti ad angolo retto.|Si ripete identica nelle tre direzioni.|Il cristallo è un prisma dritto, come il topazio o il peridoto.
cristal_triclinique|La cella: tre assi disuguali, nessun angolo retto.|Si ripete, inclinata in ogni senso.|Il cristallo è il meno simmetrico di tutti, come l'amazzonite o la cianite.
traitement_chauffage|Lo zaffiro è pallido, velato da sottili aghi di rutilo.|A temperatura molto alta gli aghi si dissolvono e il colore cambia.|Una volta fredda, la pietra è più viva e più pura. L'effetto è stabile.
traitement_huilage|Fessure bianche aperte in superficie disturbano la vista.|L'olio o la resina vi penetra e le rende quasi invisibili.|Alla lente il riempimento si intuisce ancora: riflessi oleosi e bolle.
traitement_irradiation|Questo topazio esce dalla terra incolore.|Una radiazione modifica i suoi atomi: diventa bruno.|Un leggero riscaldamento stabilizza il colore: vira al blu.
traitement_diffusion|A sinistra il titanio, a destra il berillio: elementi coloranti circondano la pietra.|A temperatura molto alta il titanio resta in superficie, il berillio entra in profondità.|Rilucidata, la prima perde il colore. La seconda lo conserva.
traitement_verre|Questo rubino è attraversato da larghe fratture.|Un vetro al piombo fuso le riempie: la pietra sembra pura.|Lo tradiscono lampi blu o arancio e bolle. La pietra resta fragile.
traitement_teinture|La pietra è porosa e percorsa da fessure.|Il colorante vi si infiltra e si concentra nelle cavità.|Un cotone con acetone può colorarsi: la prova rovina la pietra, lasciatela ai professionisti.
traitement_blanchiment|Una giada presenta macchie brune.|Un bagno chimico le cancella, ma lascia la materia porosa.|Una resina riempie poi i pori. I due trattamenti vanno spesso insieme.
traitement_hpht|Un diamante bruno viene posto tra delle incudini.|Pressione e calore estremi riordinano i suoi atomi.|Il diamante esce incolore. Solo un laboratorio può dimostrarlo.
traitement_enrobage|Un vapore di metallo si deposita sulla pietra incolore.|Questo strato sottilissimo crea colori iridescenti.|Con l'uso si graffia e scompare prima sugli spigoli.
traitement_stabilisation|Questo turchese è poroso e friabile.|La resina riempie i pori: la pietra si indurisce e il colore si rafforza.|Una goccia d'acqua resta in superficie invece di essere assorbita.
traitement_laser|Nel diamante si vede un'inclusione nera.|Un laser scava un canale sottilissimo fino a essa.|Un acido la sbianca. Alla lente il tunnel resta visibile.
instrument_refractometre|La pietra è posata con la tavola in basso, su una goccia di liquido.|A seconda dell'angolo, la luce entra nella pietra o viene rinviata del tutto.|Il limite tra chiaro e scuro si legge sulla scala: è l'indice di rifrazione.
instrument_balance|La pietra viene prima pesata in aria.|Immersa nell'acqua, è spinta verso l'alto e sembra più leggera.|La differenza tra le due pesate dà la sua densità.
instrument_dichroscope|La luce attraversa la pietra ed entra nel tubo.|Un cristallo di calcite la separa in due immagini.|Due colori diversi: la pietra è pleocroica. Ruotando, si scambiano.
instrument_polariscope|Due filtri incrociati fermano la luce.|Si mette una pietra tra i due e la si fa ruotare.|A sinistra un granato resta scuro. A destra uno zaffiro si accende e si spegne.
instrument_spectroscope|La luce attraversa la pietra, poi un prisma.|Il prisma la apre in un arcobaleno. Mancano alcuni colori: la pietra li ha assorbiti.|Queste bande scure sono una firma. Qui, quella del cromo nel rubino.
instrument_loupe|I cristalli inclusi raccontano la nascita della pietra.|Un velo di goccioline mostra una frattura cicatrizzata naturalmente.|Bolle in una fessura tradiscono un riempimento.
instrument_uv|Con onde lunghe il rubino si accende di rosso e alcuni diamanti di blu.|Al buio, il granato non reagisce.|Con onde corte la reazione cambia: si confrontano le due.
instrument_chelsea|A occhio nudo queste tre pietre verdi si somigliano.|Attraverso il filtro, uno smeraldo ricco di cromo appare rosso.|Le altre restano verdi. È un indizio, mai una prova.
instrument_mohs|Una punta più tenera scivola: la sua traccia si cancella.|Una punta più dura graffia la pietra per sempre.|Da 1 a 10 i gradini non sono uguali: il diamante è molto più avanti.
instrument_conductivite|La punta della sonda è riscaldata.|Il diamante porta via subito il calore, l'imitazione lo trattiene sotto la punta.|L'apparecchio lo mostra. Anche la moissanite conduce il calore: serve una seconda prova, elettrica.
lapidaire_machine|La pietra, incollata al dop, tocca il piatto all'angolo scelto.|La si solleva, si gira l'indice, si taglia la faccetta seguente.|Per cambiare angolo si sposta la testa lungo l'albero.
lapidaire_disques|Sgrossatura: una grana grossa dà la forma e lascia graffi profondi.|Formatura: una grana più fine colloca le faccette.|Prelucidatura: i graffi diventano invisibili a occhio nudo.|Lucidatura: la superficie è liscia, la pietra rimanda finalmente la luce.
lapidaire_index|La ruota ha 96 denti. Otto faccette: ci si ferma ogni 12 denti.|A ogni arresto una faccetta. La pietra si chiude, regolare.|La stessa ruota dà 4, 6, 8 o 3 faccette: basta dividere 96.
lapidaire_optique|Angolo giusto: la luce si riflette due volte e torna all'occhio.|Padiglione troppo piatto: la luce passa e si vede attraverso. È la finestra.|Padiglione troppo profondo: la luce fugge di lato e il centro appare nero.
lapidaire_conservation|Acqua tiepida, sapone delicato e spazzola morbida.|Una pietra dura graffia le più tenere: un sacchetto per ciascuna.|Un passaggio brusco dal caldo al freddo può spaccare una pietra.
diamant_couleur|Il diamante è posato con la tavola in basso su fondo bianco.|Gli si affiancano pietre campione, dall'incolore al giallo.|Lo si avvicina a quella della stessa tinta: è il suo grado.
diamant_purete|Nulla da vedere alla lente 10×: la pietra è molto pura.|Appaiono puntini minuscoli, solo alla lente.|Inclusioni visibili a occhio nudo: la pietra è classificata I.
achat_examen|Il colore: né troppo pallido né troppo scuro.|La purezza: la lente percorre tutta la pietra.|L'origine e i trattamenti: scritti sul certificato.|La cura: la resistenza della pietra ne decide l'uso.
nuancier_couleur|La tinta: rosso, verde, blu… la famiglia di colore.|La saturazione: da grigiastra a intensa.|La luminosità: da quasi nera a chiara.
litho_rechargement|Un risciacquo in acqua pulita, tranne per le pietre tenere o porose.|Una notte sotto la luna piena, il metodo ritenuto più dolce.|Posare la pietra su una drusa di quarzo.
litho_associations|La tradizione parte da un'intenzione, poi sceglie la pietra.|Se ne riuniscono due o tre, piuttosto che un gran numero.
meteorite_siderite|In un asteroide ancora fuso, il metallo pesante scende verso il centro.|Un urto spezza l'asteroide e libera il suo nucleo.|Su una fetta lucidata, l'acido rivela un disegno di lamelle: le figure di Widmanstätten.
meteorite_siderolithe|Cristalli di olivina galleggiano sul metallo fuso.|Vi si mescolano, poi tutto si raffredda molto lentamente.|In fetta sottile, la luce attraversa l'olivina come una vetrata.
meteorite_chondrite|All'inizio del sistema solare, le polveri fondono in gocce.|Si raffreddano e si agglomerano in un asteroide.|In sezione queste palline sono intatte: sono i condruli.
meteorite_achondrite|Un corpo abbastanza grande fonde: il metallo scende, le rocce leggere salgono.|La lava rompe la superficie e forma una crosta.|Un urto stacca un frammento, che a volte finisce sulla Terra.
fossile_ammonite|L'ammonite nuota, poi muore e cade sul fondo.|Il fango la ricopre. I minerali sostituiscono o riempiono la conchiglia.|In sezione appaiono le sue camere. Alcune conservano una madreperla iridescente, l'ammolite.
fossile_trilobite|Il trilobite striscia sul fondo del mare.|Una colata di fango lo seppellisce e indurisce in scisto.|Si apre la lastra: da un lato il fossile, dall'altro la sua impronta.
fossile_vertebre|Un osso viene sepolto prima di essere distrutto.|L'acqua deposita silice colorata in ognuna delle sue celle.|Diventato agata, l'osso si taglia e si lucida come una gemma.
fossile_vegetal|Un albero cade e le ceneri lo ricoprono.|La silice riempie il legno, cellula per cellula.|Tutto è diventato pietra, ma si contano ancora gli anelli.
fossile_ambre|La resina cola sulla corteccia. Un insetto vi si posa e resta invischiato.|Viene sepolta e indurisce per milioni di anni.|Lucidata, diventa ambra, con il suo passeggero.
fossile_corail|Una colonia di corallo costruisce il suo scheletro calcareo.|Sepolta, viene sostituita dalla silice, polipo per polipo.|Tagliata a cabochon, mostra un motivo di fiori.
coquillage_gasteropode|La conchiglia si avvolge man mano che l'animale cresce.|All'interno la madreperla si impila in lamine sottilissime che scompongono la luce.|Levigata la superficie, appare la madreperla.
coquillage_bivalve|Un corpo estraneo si infila nell'ostrica.|Per proteggersi, lo riveste di madreperla, strato dopo strato.|Dopo qualche anno è una perla.
coquillage_nautile|Il nautilo vive nell'ultima camera della sua conchiglia.|Crescendo chiude le vecchie camere. Un tubo, il sifone, le collega.|Più o meno liquido nelle camere: scende o risale.
"""
