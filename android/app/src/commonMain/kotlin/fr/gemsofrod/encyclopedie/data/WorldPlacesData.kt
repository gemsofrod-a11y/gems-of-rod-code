package fr.gemsofrod.encyclopedie.data

/**
 * Les 261 lieux fournis par la maison : une ligne par lieu.
 * `M` mine ou zone d'extraction, `T` centre de taille :
 *     genre;pays;latitude;longitude;pierres;nom;nom international;russe;chinois
 * `L` laboratoire (point du globe à l'échelle du quartier, c'est l'adresse qui compte) :
 *     genre;pays;latitude;longitude;adresse;nom;nom international;;;accueil (R rendez-vous, P professionnels)
 * Un nom international vide est identique au nom français.
 */
internal object WorldPlacesData {
    const val LABORATORIES = """
L;États-Unis;40.757;-73.979;580 5th Avenue, New York, NY 10036;AGL, American Gemological Laboratories
L;Thaïlande;13.7233;100.5175;Jewelry Trade Center, 48e étage, 919/539 Silom Road, Bang Rak, Bangkok 10500;AIGS
L;Colombie;4.6;-74.0745;Calle 12B 6-82, piso 11, Bogotá;CDTEC Gemlab
L;Italie;45.4805;9.201;Via Vittor Pisani 12, 20124 Milano;CISGEM
L;Allemagne;49.714;7.31;Prof.-Schlossmacher-Straße 1, 55743 Idar-Oberstein;DSEF German Gem Lab
L;Suisse;46.19;6.133;Route des Jeunes 4bis, 1227 Les Acacias;GGTL Laboratories Genève;GGTL Laboratories Geneva
L;Thaïlande;13.7305;100.53;944 Rama IV Road, Pathum Wan, Bangkok 10330;GIA Bangkok
L;États-Unis;33.128;-117.312;5355 Armada Drive, Carlsbad, CA 92008;GIA Carlsbad
L;Émirats arabes unis;25.068;55.141;Uptown Tower, 13e et 14e étages, First Al Khail Street, Dubai;GIA Dubaï;GIA Dubai;;;P
L;Botswana;-24.605;25.915;GIA Centre, Diamond Technology Park, Plot 67782, Block 8, Gaborone;GIA Gaborone
L;Hong Kong;22.323;114.206;17 Kai Cheung Road, Kowloon Bay;GIA Hong Kong
L;Afrique du Sud;-26.18;28.123;The Paragon, 2e étage, 1 Kramer Road, Bedfordview, Johannesburg 2007;GIA Johannesburg
L;Inde;19.066;72.865;Trade Centre, 10e étage, Bandra Kurla Complex, Mumbai 400098;GIA Mumbai
L;États-Unis;40.7568;-73.979;50 West 47th Street, New York, NY 10036;GIA New York
L;Inde;21.15;72.77;Swastik Universal, 2e et 3e étages, Dumas Road, Piplod, Surat 395007;GIA Surat
L;Japon;35.708;139.778;4-19-9 Taito, Taito-ku, Tokyo 110-0016;GIA Tokyo
L;Thaïlande;13.7275;100.53;140 Silom Road, Bang Rak, Bangkok 10500;GIT, Gem and Jewelry Institute of Thailand
L;Suisse;47.047;8.374;Baumschulweg 13, 6045 Meggen;GRS Gemresearch Swisslab;;;;R
L;Thaïlande;13.7235;100.519;Silom 19 Building, Unit 211, 45/1 Silom Soi 19, Bang Rak, Bangkok 10500;Gübelin Gem Lab Bangkok
L;Suisse;47.063;8.315;Maihofstrasse 102, 6006 Luzern;Gübelin Gem Lab Lucerne
L;Belgique;51.2145;4.418;Hoveniersstraat 22, 2018 Antwerpen;HRD Antwerp
L;Belgique;51.215;4.4175;Schupstraat 1, 2018 Antwerpen;IGI Anvers;IGI Antwerp
L;Inde;26.777;75.845;R.K. Derewala Tower, KGK Campus, Sitapura Industrial Area, Jaipur 302022;IIGJ Lab Jaipur (ex-GTL)
L;France;48.8755;2.3335;30 rue de la Victoire, 75009 Paris;LFG, Laboratoire Français de Gemmologie
L;Thaïlande;13.7235;100.519;Silom 19 Building, Suite 411, 45/1 Silom Soi 19, Bang Rak, Bangkok 10500;Lotus Gemology
L;Suisse;47.5485;7.5905;Aeschengraben 26, 4051 Basel;SSEF, Institut suisse de gemmologie;SSEF, Swiss Gemmological Institute
"""

    const val CUTTING_CENTRES = """
T;Belgique;51.2211;4.3997;diamant;Anvers;Antwerp;Антверпен;安特卫普
T;Thaïlande;13.75;100.5167;saphir,rubis;Bangkok;;Бангкок;曼谷
T;Sri Lanka;6.4667;79.9833;saphir,chrysobéryl;Beruwala (China Fort);;Берувала (Чайна-Форт);贝鲁沃勒（中国堡）
T;Chine;23.13;113.26;jade jadéite;Canton (Guangzhou);Guangzhou;Гуанчжоу;广州
T;Thaïlande;12.6103;102.1028;saphir,rubis;Chanthaburi;;Чантхабури;尖竹汶
T;Allemagne;49.7019;7.3253;agate,améthyste,tourmaline;Idar-Oberstein;;Идар-Оберштайн;伊达尔-奥伯施泰因
T;Inde;26.915;75.82;émeraude,rubis,tanzanite,aigue-marine;Jaipur;;Джайпур;斋浦尔
T;Inde;22.3131;72.6194;agate;Khambhat;;Камбей (Кхамбхат);肯帕德
T;Japon;35.6621;138.5682;quartz;Kofu;;Кофу;甲府
T;Birmanie;21.9747;96.0836;jade jadéite;Mandalay;;Мандалай;曼德勒
T;Birmanie;22.9222;96.5053;rubis,saphir,spinelle;Mogok;;Могок;抹谷
T;Pakistan;34.0144;71.5675;émeraude,tourmaline,aigue-marine,kunzite;Peshawar (Namak Mandi);;Пешавар (Намак-Манди);白沙瓦（纳马克曼迪）
T;Israël;32.07;34.8235;diamant;Ramat Gan;;Рамат-Ган;拉马特甘
T;France;45.765;3.05;améthyste,agate,opale;Royat;;Руайя;鲁瓦亚
T;France;46.3872;5.8633;diamant;Saint-Claude;;Сен-Клод;圣克洛德
T;France;46.3706;5.9131;saphir,rubis,grenat;Septmoncel;;Сетмонсель;塞特蒙塞尔
T;Chine;23.3448;112.6956;jade jadéite;Sihui;;Сыхуэй;四会
T;Inde;21.205;72.84;diamant;Surat;;Сурат;苏拉特
T;Brésil;-17.8578;-41.505;aigue-marine,topaze,tourmaline,chrysobéryl;Teófilo Otoni;;Теофилу-Отони;特奥菲卢奥托尼
T;Italie;40.7853;14.3953;corail;Torre del Greco;;Торре-дель-Греко;托雷德尔格雷科
T;République tchèque;50.5873;15.1569;grenat pyrope;Turnov;;Турнов;图尔诺夫
T;Chine;23.4833;111.3167;pierres de synthèse;Wuzhou;;Учжоу;梧州
"""

    const val MINES = """
M;Allemagne;49.7019;7.3253;agate,améthyste,jaspe;Idar-Oberstein;;Идар-Оберштайн;伊达尔-奥伯施泰因
M;Allemagne;50.4136;12.4447;topaze;Schneckenstein;;Шнеккенштайн;施内肯施泰因
M;Autriche;47.2242;12.3397;émeraude;Habachtal;;Хабахталь;哈巴赫塔尔
M;Autriche;47.3333;11.8667;grenat;Zillertal;;Циллерталь;齐勒河谷
M;Finlande;60.9167;27.5667;béryl;Luumäki;;Луумяки;卢乌迈基
M;Finlande;60.7986;28.0083;labradorite;Ylämaa;;Юлямаа;于莱马
M;France;45.9222;6.8689;quartz,fluorine;Chamonix, cristalliers;Chamonix;Шамони;夏蒙尼
M;France;45.0461;3.8594;saphir,grenat,zircon;Espaly-Saint-Marcel;;Эспали-Сен-Марсель;埃斯帕利-圣马塞尔
M;France;45.4747;3.4517;améthyste;Le Vernet-la-Varenne;;Ле-Верне-ла-Варен;勒韦尔内拉瓦雷讷
M;Italie;42.75;10.2333;tourmaline,béryl;Île d'Elbe, San Piero;Elba, San Piero;Эльба, Сан-Пьеро;厄尔巴岛圣皮耶罗
M;Italie;46.244;9.853;grenat démantoïde;Val Malenco;;Валь-Маленко;马伦科山谷
M;Norvège;61.8386;8.5674;thulite;Lom;;Лом;洛姆
M;Norvège;60.414;11.1977;émeraude;Mines d'émeraude de Minnesund;Minnesund;Миннесунн;明内松
M;Pologne;54.3483;18.654;ambre;Gdańsk;;Гданьск;格但斯克
M;Pologne;50.5897;16.8124;chrysoprase;Szklary;;Шкляры;什克拉里
M;Royaume-Uni;53.344;-1.775;fluorine;Castleton, Blue John;;Каслтон, Блю-Джон;卡斯尔顿（蓝约翰）
M;Royaume-Uni;54.4858;-0.6206;jais;Whitby;;Уитби;惠特比
M;Slovaquie;48.887;21.4506;opale;Dubník;;Дубник;杜布尼克
M;République tchèque;50.4764;13.9901;grenat pyrope;Třebenice;;Тршебенице;特热贝尼采
M;République tchèque;50.5873;15.1569;grenat pyrope;Turnov;;Турнов;图尔诺夫
M;Ukraine;50.6;28.45;topaze,béryl;Volodarsk-Volynskyï;Volodarsk-Volynskyi;Володарск-Волынский;沃洛达尔斯克-沃伦斯基
M;Russie;54.8728;19.9406;ambre;Iantarny, Kaliningrad;Yantarny, Kaliningrad;Янтарный, Калининград;扬塔尔内（加里宁格勒）
M;Russie;57.1153;61.4125;émeraude,alexandrite,phénacite;Malychéva;Malysheva;Малышева;马雷舍瓦
M;Russie;57.6903;61.0169;topaze,améthyste,béryl;Mourzinka;Murzinka;Мурзинка;穆尔津卡
M;Russie;57.9167;59.9667;malachite,grenat démantoïde;Nijni Taguil;Nizhny Tagil;Нижний Тагил;下塔吉尔
M;Russie;65.9269;111.4972;diamant;Aikhal;;Айхал;艾哈尔
M;Russie;65.0014;117.0547;diamant;Butuobinskaya;;Ботуобинская;博图奥宾斯克
M;Russie;70.9344;113.6675;diamant;Ebelyakh River;Ebelyakh;Река Эбелях;埃别利亚赫河
M;Russie;62.4675;113.9508;diamant;Dachnaya;;Дачная;达奇纳亚
M;Russie;66.2231;112.4767;diamant;Dalnyaya;;Дальняя;达利尼亚亚
M;Russie;62.4508;113.7675;diamant;XXIIIe Congrès du PCUS;XXIII Party Congress;Имени XXIII съезда КПСС;苏共二十三大矿
M;Russie;65.5075;41.4228;diamant;Grib;;Гриб;格里布
M;Russie;62.4564;113.7064;diamant;Internationalnaya;Internatsionalnaya;Интернациональная;国际矿
M;Russie;66.0122;111.7031;diamant;Komsomolskaya;;Комсомольская;共青团矿
M;Russie;65.8897;110.8006;diamant;Krasnopresnenskaya;;Краснопресненская;红普列斯尼亚矿
M;Russie;65.2911;41.0181;diamant;Lomonosov;;Ломоносовская;罗蒙诺索夫
M;Russie;64.9789;117.0111;diamant;Maiskoye;;Майское;迈斯科耶
M;Russie;66.1667;111.6825;diamant;Sytykanskaya;;Сытыканская;瑟特坎
M;Russie;62.3758;113.7258;diamant;Tayozhnaya;;Таёжная;泰加矿
M;Russie;67.2508;115.0508;diamant;Verkhne-Munskoye;;Верхне-Мунское;上蒙斯科耶
M;Russie;66.0008;111.2339;diamant;Yubileynaya;;Юбилейная;朱比利矿
M;Russie;62.5258;113.9842;diamant;Mir;;Мир;和平矿
M;Russie;66.4261;112.6739;diamant;Zarnitsa;;Зарница;扎尔尼察
M;Russie;66.4342;112.3175;diamant;Oudatchnaïa;Udachnaya;Удачная;乌达奇纳亚
M;Afghanistan;34.4331;69.8167;rubis,saphir;Jegdalek;;Джегдалек;杰格达列克
M;Afghanistan;35.25;70.75;tourmaline,kunzite,aigue-marine;Nouristan;Nuristan;Нуристан;努尔斯坦
M;Afghanistan;36.21;70.7933;lapis-lazuli;Sar-e Sang;;Сар-и-Санг;萨雷桑
M;Afghanistan;35.2667;69.4667;émeraude;Vallée du Panchir;Panjshir;Панджшер;潘杰希尔谷
M;Birmanie;25.6128;96.3114;jade;Hpakant;;Пхакан;帕敢
M;Birmanie;22.9222;96.5053;rubis,saphir,spinelle,péridot;Mogok;;Могок;抹谷
M;Birmanie;21.9167;98.3833;rubis;Mong Hsu;;Монг-Су;孟素
M;Birmanie;25.6667;96.55;rubis,spinelle;Namya;;Намья;南雅
M;Cambodge;13.7467;107.0044;zircon;Ban Lung, Ratanakiri;Banlung, Ratanakiri;Банлунг, Ратанакири;班隆（腊塔纳基里）
M;Cambodge;12.8553;102.6086;saphir,rubis,zircon;Pailin;;Пайлин;拜林
M;Chine;34.5251;118.7619;quartz;Donghai;;Дунхай;东海
M;Chine;37.1012;79.9327;jade néphrite;Hotan;;Хотан;和田
M;Chine;36.7;118.75;saphir;Shandong, Changle;;Чанлэ, Шаньдун;山东昌乐
M;Inde;20.083;83.2;rubis,grenat;Kalahandi, Orissa;Kalahandi, Odisha;Калаханди, Одиша;奥里萨邦卡拉汉迪
M;Inde;10.958;78.08;rubis,saphir,aigue-marine,pierre de lune,grenat;Karur;;Карур;卡鲁尔
M;Inde;22.3131;72.6194;agate;Khambhat;;Камбей (Кхамбхат);肯帕德
M;Inde;33.3127;75.7694;saphir;Kishtwar, Padar;;Киштвар, Падар;基什特瓦尔（帕达尔）
M;Inde;16.7029;80.0315;diamant;Mine Kollur;Kollur;Коллур;科鲁尔
M;Inde;24.5;80.25;diamant;Panna;;Панна;本纳
M;Indonésie;-3.409;114.8481;diamant;Martapura;;Мартапура;马塔普拉
M;Iran;36.2133;58.7958;turquoise;Nichapur;Nishapur;Нишапур;内沙布尔
M;Japon;37.039;137.8627;jade;Itoigawa;;Итоигава;糸鱼川
M;Laos;20.2764;100.4131;saphir;Houay Xai;;Хуайсай;会晒
M;Pakistan;34.35;72.0833;topaze;Katlang;;Катланг;卡特朗
M;Pakistan;34.7717;72.36;émeraude;Mingora, Swat;;Мингора, Сват;斯瓦特明戈拉
M;Pakistan;35.3;75.6167;aigue-marine,topaze,tourmaline;Skardu;;Скарду;斯卡都
M;Pakistan;36.3167;74.65;rubis,spinelle,aigue-marine;Vallée de Hunza;Hunza;Долина Хунза;罕萨河谷
M;Sri Lanka;7.705;80.7778;saphir,spinelle,grenat,chrysobéryl,zircon,tourmaline;Elahera;;Элахера;埃勒黑拉
M;Sri Lanka;6.1983;80.0972;pierre de lune;Meetiyagoda;;Митиягода;米蒂亚戈达
M;Sri Lanka;6.7481;81.309;saphir,spinelle,grenat,tourmaline,zircon;Okkampitiya;;Оккампития;奥坎皮蒂亚
M;Sri Lanka;6.6667;80.4003;saphir,chrysobéryl,spinelle,zircon,grenat,tourmaline;Ratnapura;;Ратнапура;拉特纳普勒
M;Tadjikistan;37.4917;71.5575;spinelle,clinohumite;Khorog, Kuh-i-Lal;;Хорог, Кухи-Лал;霍罗格（库伊拉尔）
M;Thaïlande;14.3258;99.5144;saphir;Bo Phloi;;Бопхлой;博菲洛伊
M;Thaïlande;12.6103;102.1028;saphir,rubis;Chanthaburi;;Чантхабури;尖竹汶
M;Viêt Nam;22.083;104.75;rubis,saphir,spinelle,tourmaline;Lục Yên;;Лукйен;陆安
M;Viêt Nam;19.5;105.083;rubis,saphir;Quỳ Châu;;Куитяу;葵州
M;Afrique du Sud;-28.7389;24.7589;diamant;Big Hole;;Биг-Хоул;金伯利大洞
M;Afrique du Sud;-28.7589;24.7811;diamant;Du Toit's Pan;;Дютойтспан;杜托伊茨潘
M;Afrique du Sud;-23.95;30.6167;émeraude;Gravelotte;;Гравелотте;赫拉弗洛特
M;Afrique du Sud;-27.2;22.95;sugilite,rhodochrosite;Hotazel;;Хотазел;霍塔泽尔
M;Afrique du Sud;-28.4827;16.777;diamant;Baken;;Бакен;巴肯
M;Afrique du Sud;-28.3822;23.4461;diamant;Finsch;;Финш;芬什
M;Afrique du Sud;-27.4;27.2;diamant;Voorspoed;;Ворспуд;福斯普德
M;Afrique du Sud;-29.7653;25.4189;diamant;Jagersfontein;;Ягерсфонтейн;亚赫斯方丹
M;Afrique du Sud;-29.4;25.0167;diamant;Koffiefontein;;Коффифонтейн;科菲方丹
M;Afrique du Sud;-22.4339;29.3139;diamant;Venetia;;Венеция;维尼夏
M;Afrique du Sud;-25.6753;28.5139;diamant;Mine Premier;Premier (Cullinan);Премьер (Куллинан);普列米尔矿（库利南）
M;Angola;-9.3989;20.3008;diamant;Catoca;;Катока;卡托卡
M;Angola;-7.3659;21.1969;diamant;Fucauma;;Фукаума;富考马
M;Angola;-8.2897;21.0369;diamant;Luarica;;Луарика;卢阿里卡
M;Angola;-8.9515;20.4964;diamant;Luó;;Луо;卢奥
M;Botswana;-21.3067;25.37;diamant;Orapa;;Орапа;奥拉帕
M;Botswana;-21.31;25.536;diamant;Damtshaa;;Дамтшаа;达姆察
M;Botswana;-24.5231;24.7019;diamant;Jwaneng;;Джваненг;朱瓦能
M;Botswana;-21.5064;25.4697;diamant;Karowe;;Карове;卡罗韦
M;Botswana;-21.5203;25.6889;diamant;Letlhakane;;Летлхакане;莱特拉卡内
M;Égypte;24.5833;34.8;émeraude;Sikait;;Сикайт;西卡特
M;Égypte;23.6097;36.1958;péridot;Zabargad;;Забаргад;扎巴贾德岛
M;Éthiopie;14.1284;38.7173;saphir;Axoum;Axum;Аксум;阿克苏姆
M;Éthiopie;5.775;38.9056;émeraude;Shakiso;;Шакисо;沙基索
M;Éthiopie;11.5833;39.2167;opale;Wegel Tena;;Вегель-Тена;韦格尔特纳
M;Kenya;0.5333;38.5167;saphir;Garba Tula;;Гарба-Тула;加尔巴图拉
M;Kenya;-3.3833;38.5667;grenat tsavorite,rubis;Voi, Taita-Taveta;;Вои, Таита-Тавета;沃伊（泰塔塔韦塔）
M;Lesotho;-29.0003;28.8619;diamant;Letseng;;Летсенг;莱特森
M;Lesotho;-28.9857;28.6205;diamant;Liqhobong;;Ликобонг;利霍邦
M;Madagascar;-12.9;49.2;saphir;Ambondromifehy;;Амбундрумифехи;安邦德罗米费希
M;Madagascar;-17.0167;48.5833;rubis,saphir;Andilamena;;Андиламена;安迪拉梅纳
M;Madagascar;-19.8667;47.0333;béryl,tourmaline,quartz;Antsirabe;;Анцирабе;安齐拉贝
M;Madagascar;-23.3574;45.9366;saphir;Betroka;;Бетрука;贝特鲁卡
M;Madagascar;-18.1167;48.5333;rubis,saphir;Didy;;Диди;迪迪
M;Madagascar;-22.68;45.21;saphir,chrysobéryl,grenat,spinelle;Ilakaka;;Илакака;伊拉卡卡
M;Madagascar;-21.209;48.105;émeraude;Mananjary;;Мананзари;马南扎里
M;Madagascar;-22.9175;44.5296;saphir;Sakaraha;;Сакараха;萨卡拉哈
M;Malawi;-14.75;34.75;saphir,rubis;Chimwadzulu;;Чимвадзулу;奇姆瓦祖卢
M;Mozambique;-15.7394;39.2483;tourmaline;Mavuco;;Мавуко;马武科
M;Mozambique;-13.1167;39;rubis;Montepuez;;Монтепуэш;蒙特普埃兹
M;Namibie;-21.9381;15.8544;tourmaline,aigue-marine;Karibib;;Карибиб;卡里比布
M;Namibie;-21.4183;15.9539;tourmaline,grenat démantoïde;Omaruru;;Омаруру;奥马鲁鲁
M;Namibie;-22;15.6;tourmaline;Usakos;;Усакос;乌萨科斯
M;Nigeria;9.9333;8.8833;saphir,topaze,aigue-marine;Jos;;Джос;乔斯
M;Nigeria;6.7167;11.25;saphir;Plateau de Mambilla, Gembu;Mambilla, Gembu;Плато Мамбила, Гембу;曼比拉高原（根布）
M;République démocratique du Congo;-10.7167;25.4667;malachite;Kolwezi;;Колвези;科卢韦齐
M;République démocratique du Congo;-6.1261;23.5997;diamant;Mbuji-Mayi;;Мбужи-Майи;姆布吉马伊
M;Sierra Leone;8.6439;-10.9717;diamant;Koidu;;Коиду;科伊杜
M;Tanzanie;-2.7325;36.6983;rubis;Longido;;Лонгидо;隆吉多
M;Tanzanie;-8.6833;36.7167;spinelle,rubis;Mahenge;;Махенге;马亨盖
M;Tanzanie;-3.5833;37.0083;tanzanite,grenat tsavorite;Mererani;Merelani;Мерелани;梅勒拉尼
M;Tanzanie;-3.5167;33.6;diamant;Williamson;;Уильямсон;威廉森
M;Tanzanie;-6.6667;36.4167;rubis,saphir;Mpwapwa, Winza;;Мпвапва, Винза;姆普瓦普瓦（温扎）
M;Tanzanie;-10.6833;35.65;saphir,rubis;Songea;;Сонгеа;松盖阿
M;Tanzanie;-11.0667;37.35;saphir,chrysobéryl,spinelle,grenat;Tunduru;;Тундуру;通杜鲁
M;Tanzanie;-4.6806;39.2133;saphir,grenat,rubis;Vallée de l'Umba;Umba;Долина Умба;翁巴河谷
M;Zambie;-12.8458;28.0875;émeraude;Kitwe, Kafubu;;Китве, Кафубу;基特韦（卡富布）
M;Zimbabwe;-16.81;29.7;aigue-marine,topaze;Karoi;;Карои;卡罗伊
M;Zimbabwe;-19.5906;32.3522;diamant;Marange;;Маранге;马兰吉
M;Zimbabwe;-20.5358;29.9156;diamant;Murowa;;Мурова;穆罗瓦
M;Zimbabwe;-20.4833;29.9167;émeraude;Sandawana, Mberengwa;;Сандавана, Мберенгва;桑达瓦纳（姆贝伦瓜）
M;Canada;45.05;-77.85;sodalite,apatite;Bancroft;;Банкрофт;班克罗夫特
M;Canada;49.6942;-112.8328;ammolite;Lethbridge;;Летбридж;莱斯布里奇
M;Canada;64.6983;-110.6475;diamant;Ekati;;Экати;埃卡蒂
M;Canada;64.4961;-110.273;diamant;Diavik;;Дайавик;戴维克
M;Canada;63.4347;-109.201;diamant;Gahcho Kué;;Гахчо-Куэ;加乔奎
M;Canada;65.9972;-111.475;diamant;Jericho;;Джерико;杰里科
M;Canada;63.6056;-110.867;diamant;Snap Lake;;Снап-Лейк;斯纳普湖
M;Canada;52.8169;-83.9064;diamant;Victor;;Виктор;维克托
M;Canada;52.7306;-72.2208;diamant;Renard;;Ренар;雷纳德
M;Canada;56.5422;-61.6928;labradorite;Nain;;Нейн;内恩
M;Canada;48.3822;-89.2461;améthyste;Thunder Bay;;Тандер-Бей;桑德贝
M;États-Unis;36.3696;-120.645;bénitoïte;Benitoite Gem Mine;;Рудник бенитоита;蓝锥矿宝石矿
M;États-Unis;31.4481;-109.9283;turquoise,malachite;Bisbee;;Бисби;比斯比
M;États-Unis;35.1811;-83.3817;rubis,saphir,grenat;Franklin, Caroline du Nord;Franklin, North Carolina;Франклин, Северная Каролина;北卡罗来纳州富兰克林
M;États-Unis;43.0261;-74.9903;quartz;Herkimer;;Херкимер;赫基默
M;États-Unis;35.9036;-81.0906;hiddenite,émeraude;Hiddenite;;Хидденит;希登奈特
M;États-Unis;40.9939;-105.505;diamant;Kelsey Lake;;Келси-Лейк;凯尔西湖
M;États-Unis;38.6742;-106.2461;aigue-marine;Mount Antero;;Маунт-Антеро;安特罗山
M;États-Unis;44.2597;-70.5006;tourmaline;Mount Mica, Paris, Maine;;Маунт-Майка, Пэрис, Мэн;缅因州巴黎云母山
M;États-Unis;33.3322;-117.1636;tourmaline,kunzite,béryl;Pala;;Пала;帕拉
M;États-Unis;34.0331;-93.6703;diamant;Crater of Diamonds;;Кратер алмазов;钻石坑
M;États-Unis;46.3331;-113.2967;saphir;Philipsburg, Montana;;Филипсберг, Монтана;蒙大拿州菲利普斯堡
M;États-Unis;42.4117;-119.9028;pierre de soleil;Plush;;Плаш;普拉什
M;États-Unis;33.3328;-110.161;péridot;San Carlos;;Сан-Карлос;圣卡洛斯
M;États-Unis;35.9136;-82.07;émeraude,aigue-marine,grenat,pierre de lune;Spruce Pine;;Спрус-Пайн;斯普鲁斯派恩
M;États-Unis;39.7094;-113.103;topaze,béryl rouge;Topaz Mountain;;Топаз-Маунтин;托帕石山
M;États-Unis;41.99;-118.6331;opale;Virgin Valley;;Верджин-Вэлли;维尔京谷
M;États-Unis;46.9269;-110.5456;saphir;Yogo;;Його;约戈
M;Groenland;63.0889;-50.6778;rubis,saphir;Aappaluttoq;;Аппалутток;阿帕卢托克
M;Guatemala;15.0464;-89.5847;jade;Vallée du Motagua, Río Hondo;Motagua, Río Hondo;Мотагуа, Рио-Ондо;莫塔瓜（里奥翁多）
M;Mexique;19.6125;-97.1;améthyste;Las Vigas;;Лас-Вигас;拉斯比加斯
M;Mexique;20.9167;-104.0667;opale;Magdalena, Jalisco;;Магдалена, Халиско;哈利斯科州马格达莱纳
M;Mexique;20.5881;-100.3881;opale;Querétaro;;Керетаро;克雷塔罗
M;Mexique;17.1333;-92.6167;ambre;Simojovel;;Симоховель;锡莫霍韦尔
M;République dominicaine;18.2;-71.1;larimar;Barahona;;Бараона;巴拉奥纳
M;Argentine;-27.6;-66.3167;rhodochrosite;Capillitas;;Капильитас;卡皮利塔斯
M;Bolivie;-18.9633;-57.7978;amétrine;Anahí, Puerto Suárez;;Анаи, Пуэрто-Суарес;阿纳伊（苏亚雷斯港）
M;Brésil;-27.3608;-53.1819;améthyste;Ametista do Sul;;Аметиста-ду-Сул;南阿梅蒂斯塔
M;Brésil;-10.7428;-40.3628;émeraude;Carnaíba, Pindobaçu;;Карнаиба, Пиндобасу;卡纳伊巴（平多巴苏）
M;Brésil;-18.2489;-43.6;diamant;Diamantina;;Диамантина;迪亚曼蒂纳
M;Brésil;-18.8508;-41.9489;tourmaline,aigue-marine,kunzite;Governador Valadares;;Говернадор-Валадарис;瓦拉达里斯州长市
M;Brésil;-19.6528;-42.8719;alexandrite;Hematita, Antônio Dias;;Эматита, Антониу-Диас;赫马蒂塔（安东尼奥迪亚斯）
M;Brésil;-19.6189;-43.2269;émeraude;Itabira;;Итабира;伊塔比拉
M;Brésil;-19.7606;-43.0289;émeraude;Nova Era;;Нова-Эра;新纪元市
M;Brésil;-20.3853;-43.5036;topaze impériale;Ouro Preto;;Ору-Прету;欧鲁普雷图
M;Brésil;-6.6878;-36.6578;tourmaline paraíba;Parelhas;;Парельяс;帕雷利亚斯
M;Brésil;-4.4338;-41.4534;opale;Pedro II;;Педру-Сегунду;佩德罗二世市
M;Brésil;-14.4378;-49.7058;émeraude;Santa Terezinha de Goiás;;Санта-Терезинья-ди-Гояс;圣特雷济尼亚-迪戈亚斯
M;Brésil;-7.1028;-36.845;tourmaline paraíba;São José da Batalha;;Сан-Жозе-да-Баталья;圣若泽达巴塔利亚
M;Brésil;-17.8578;-41.505;aigue-marine,topaze,tourmaline,chrysobéryl;Teófilo Otoni;;Теофилу-Отони;特奥菲卢奥托尼
M;Chili;-30.6031;-71.203;lapis-lazuli;Ovalle;;Овалье;奥瓦列
M;Colombie;4.6931;-73.52;émeraude;Gachalá;;Гачала;加查拉
M;Colombie;4.8833;-73.3669;émeraude;Chivor;;Чивор;契沃尔
M;Colombie;5.5352;-74.151;émeraude;Muzo;;Мусо;木佐
M;Colombie;5.5667;-74.0667;émeraude;La Pita;;Ла-Пита;拉皮塔
M;Colombie;5.5578;-74.2186;émeraude;Las Pavas;;Лас-Павас;拉斯帕瓦斯
M;Uruguay;-30.3984;-56.4638;améthyste,agate;Artigas;;Артигас;阿蒂加斯
M;Australie;-30.447;137.166;opale;Andamooka;;Андамука;安达穆卡
M;Australie;-29.0139;134.755;opale;Coober Pedy;;Кубер-Педи;库伯佩迪
M;Australie;-29.4483;151.6011;émeraude;Emmaville;;Эммавилл;埃马维尔
M;Australie;-22.9867;134.921;rubis,grenat;Harts Range;;Хартс-Рейндж;哈茨岭
M;Australie;-29.7817;151.1178;saphir;Inverell;;Инверелл;因弗雷尔
M;Australie;-29.4333;147.9667;opale;Lightning Ridge;;Лайтнинг-Ридж;闪电岭
M;Australie;-22.8167;149.883;chrysoprase;Marlborough;;Марлборо;马尔堡
M;Australie;-16.637;128.601;diamant;Bow River;;Боу-Ривер;弓河
M;Australie;-16.7122;128.3975;diamant;Argyle;;Аргайл;阿盖尔
M;Australie;-17.65;124.8833;diamant;Ellendale;;Эллендейл;埃伦代尔
M;Australie;-16.85;136.34;diamant;Merlin;;Мерлин;默林
M;Australie;-26.8667;144.1833;opale;Quilpie;;Куилпи;奎尔皮
M;Australie;-23.4167;147.683;saphir;Rubyvale;;Рубивейл;鲁比韦尔
M;Australie;-30.8483;143.0844;opale;White Cliffs;;Уайт-Клифс;白崖
M;Nouvelle-Zélande;-42.7167;170.9667;jade néphrite;Hokitika;;Хокитика;霍基蒂卡
"""
}
