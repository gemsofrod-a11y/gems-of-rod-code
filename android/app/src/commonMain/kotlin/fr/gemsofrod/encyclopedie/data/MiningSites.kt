package fr.gemsofrod.encyclopedie.data

/**
 * Gisement ou région minière, placé à une trentaine de kilomètres près : assez
 * pour le montrer sur le globe, pas pour s'y rendre (la fiche ouvre alors
 * Google Maps). [tokens] : mots qui le désignent dans les origines des gemmes.
 */
class MiningSite(
    val country: String,
    private val name: String,
    lon: Float,
    lat: Float,
    private val russian: String,
    private val chinese: String,
    private val tokens: List<String> = listOf(name),
    private val international: String = name
) {
    val point = GeoPoint(lon, lat)

    fun name(language: String): String = when (language) {
        "ru" -> russian
        "zh" -> chinese
        "fr" -> name
        else -> international
    }

    /** L'entrée d'origine (ex. « Birmanie (Mogok) ») parle-t-elle de ce gisement ? */
    fun matches(origin: String): Boolean =
        tokens.any { it in origin } && country in GemOrigins.countriesOf(origin)
}

object MiningSites {
    val all: List<MiningSite> = listOf(
        MiningSite("Afghanistan", "Sar-e-Sang", 70.8f, 36.2f, "Сар-и-Санг", "萨雷桑", listOf("Sar-e-Sang", "Badakhshan")),
        MiningSite("Afghanistan", "Nouristan", 71.0f, 35.4f, "Нуристан", "努尔斯坦", listOf("Nouristan"), "Nuristan"),
        MiningSite("Afrique du Sud", "Kimberley", 24.8f, -28.7f, "Кимберли", "金伯利"),
        MiningSite("Afrique du Sud", "Cullinan", 28.5f, -25.7f, "Куллинан", "库利南"),
        MiningSite("Afrique du Sud", "Kalahari", 22.9f, -27.1f, "Калахари", "卡拉哈里"),
        MiningSite("Afrique du Sud", "Prieska", 22.7f, -29.7f, "Приска", "普里斯卡"),
        MiningSite("Allemagne", "Eifel", 6.9f, 50.3f, "Айфель", "艾费尔"),
        MiningSite("Argentine", "Capillitas", -66.4f, -27.3f, "Капильитас", "卡皮利塔斯"),
        MiningSite("Australie", "Lightning Ridge", 148.0f, -29.4f, "Лайтнинг-Ридж", "闪电岭"),
        MiningSite("Australie", "Broken Hill", 141.5f, -32.0f, "Брокен-Хилл", "布罗肯希尔"),
        MiningSite("Australie", "Marlborough", 149.9f, -22.8f, "Марлборо", "马尔堡"),
        MiningSite("Australie occidentale", "Widgiemooltha", 121.6f, -31.5f, "Виджимулта", "威吉穆尔萨"),
        MiningSite("Autriche", "Knappenwand", 12.4f, 47.2f, "Кнаппенванд", "克纳彭万德"),
        MiningSite("Birmanie", "Mogok", 96.5f, 22.9f, "Могок", "抹谷"),
        MiningSite("Birmanie", "Hpakant", 96.3f, 25.6f, "Пхакан", "帕敢", listOf("Hpakant", "Tawmaw")),
        MiningSite("Bolivie", "Anahí", -57.8f, -18.2f, "Анаи", "阿纳伊"),
        MiningSite("Botswana", "Jwaneng", 24.7f, -24.5f, "Джваненг", "朱瓦能"),
        MiningSite("Brésil", "Minas Gerais", -42.0f, -18.5f, "Минас-Жерайс", "米纳斯吉拉斯"),
        MiningSite("Brésil", "Ouro Preto", -43.5f, -20.4f, "Ору-Прету", "欧鲁普雷图"),
        MiningSite("Brésil", "Paraíba", -36.8f, -7.1f, "Параиба", "帕拉伊巴"),
        MiningSite("Brésil", "Rio Grande do Sul", -53.2f, -27.4f, "Риу-Гранди-ду-Сул", "南里奥格兰德"),
        MiningSite("Brésil", "Bahia", -41.5f, -12.5f, "Баия", "巴伊亚"),
        MiningSite("Cachemire", "Padar", 76.4f, 33.4f, "Падар", "帕达尔"),
        MiningSite("Cambodge", "Ratanakiri", 107.0f, 13.7f, "Ратанакири", "腊塔纳基里"),
        MiningSite("Canada", "Mont Saint-Hilaire", -73.2f, 45.6f, "Мон-Сент-Илер", "圣伊莱尔山", listOf("aint-Hilaire")),
        MiningSite("Canada", "Jeffrey", -71.9f, 45.8f, "Джеффри", "杰弗里"),
        MiningSite("Canada", "Labrador", -61.7f, 56.5f, "Лабрадор", "拉布拉多"),
        MiningSite("Canada", "Diavik", -110.3f, 64.5f, "Дайавик", "戴维克"),
        MiningSite("Chine", "Yaogangxian", 113.3f, 25.6f, "Яогансянь", "瑶岗仙"),
        MiningSite("Chine", "Bayan Obo", 110.0f, 41.8f, "Баян-Обо", "白云鄂博"),
        MiningSite("Chine", "Xinjiang", 80.0f, 37.1f, "Синьцзян", "新疆"),
        MiningSite("Colombie", "Muzo", -74.1f, 5.5f, "Мусо", "木佐"),
        MiningSite("Colombie", "Chivor", -73.4f, 4.9f, "Чивор", "契沃尔"),
        MiningSite("Espagne", "Navajún", -2.1f, 42.0f, "Навахун", "纳瓦洪"),
        MiningSite("Espagne", "Molina de Aragón", -1.9f, 40.8f, "Молина-де-Арагон", "莫利纳德阿拉贡"),
        MiningSite("Espagne", "Áliva", -4.8f, 43.2f, "Алива", "阿利瓦"),
        MiningSite("Finlande", "Outokumpu", 29.0f, 62.7f, "Оутокумпу", "奥托昆普"),
        MiningSite("Finlande", "Ylämaa", 28.0f, 60.8f, "Юлямаа", "于莱马"),
        MiningSite("France", "Mont-Blanc", 6.9f, 45.9f, "Монблан", "勃朗峰"),
        MiningSite("France", "Cap Garonne", 6.0f, 43.1f, "Кап-Гаронн", "加龙角"),
        MiningSite("France", "Montebras", 2.3f, 46.3f, "Монтебра", "蒙特布拉"),
        MiningSite("France", "Bourg-d'Oisans", 6.0f, 45.1f, "Бур-д'Уазан", "瓦桑堡"),
        MiningSite("France", "Espaly", 3.9f, 45.05f, "Эспали", "埃斯帕利"),
        MiningSite("Groenland", "Ilímaussaq", -45.9f, 61.0f, "Илимауссак", "伊利毛沙克"),
        MiningSite("Groenland", "Fiskenæsset", -50.7f, 63.1f, "Фискенессет", "菲斯克内斯"),
        MiningSite("Guatemala", "Motagua", -89.8f, 15.0f, "Мотагуа", "莫塔瓜"),
        MiningSite("Hongrie", "Telkibánya", 21.4f, 48.5f, "Телькибанья", "泰尔基巴尼亚"),
        MiningSite("Inde", "Golconda", 78.4f, 17.4f, "Голконда", "戈尔康达"),
        MiningSite("Inde", "Odisha", 84.0f, 20.5f, "Одиша", "奥里萨", listOf("Odisha", "Orissa")),
        MiningSite("Inde", "Karnataka", 76.0f, 14.5f, "Карнатака", "卡纳塔克"),
        MiningSite("Inde", "Rajpipla", 73.5f, 21.9f, "Раджпипла", "拉杰皮普拉"),
        MiningSite("Inde", "Pune", 73.9f, 18.5f, "Пуна", "浦那"),
        MiningSite("Iran", "Neyshabur", 58.4f, 36.5f, "Нишапур", "内沙布尔"),
        MiningSite("Islande", "Hrafntinnusker", -19.2f, 63.9f, "Храфнтиннускер", "赫拉芬廷努斯克"),
        MiningSite("Italie", "Vesuvio", 14.4f, 40.8f, "Везувий", "维苏威火山", listOf("Vésuve")),
        MiningSite("Japon", "Iwagi", 133.1f, 34.3f, "Иваги", "岩城岛"),
        MiningSite("Kenya", "Taita-Taveta", 38.4f, -3.5f, "Таита-Тавета", "泰塔塔韦塔", listOf("Taita", "Voi", "Mgama")),
        MiningSite("Madagascar", "Ilakaka", 45.2f, -22.7f, "Илакака", "伊拉卡卡"),
        MiningSite("Madagascar", "Antsirabe", 47.0f, -19.9f, "Анцирабе", "安齐拉贝"),
        MiningSite("Madagascar", "Ambatondrazaka", 48.4f, -17.8f, "Амбатундразака", "安巴通德拉扎卡"),
        MiningSite("Madagascar", "Ambatofinandrahana", 46.8f, -20.6f, "Амбатуфинандрахана", "安巴图菲南德拉哈纳"),
        MiningSite("Madagascar", "Fort-Dauphin", 47.0f, -25.0f, "Форт-Дофин", "多凡堡"),
        MiningSite("Maroc", "Bou Azzer", -6.9f, 30.5f, "Бу-Аззер", "布阿泽尔"),
        MiningSite("Maroc", "Touissit", -1.8f, 34.5f, "Туиссит", "图伊西特"),
        MiningSite("Maroc", "Midelt", -4.7f, 32.8f, "Мидельт", "米德勒特"),
        MiningSite("Maroc", "Alnif", -5.2f, 31.1f, "Альниф", "阿勒尼夫"),
        MiningSite("Mexique", "Querétaro", -100.0f, 20.6f, "Керетаро", "克雷塔罗"),
        MiningSite("Mexique", "Naica", -105.5f, 27.9f, "Найка", "奈卡"),
        MiningSite("Mexique", "Charcas", -101.1f, 23.1f, "Чаркас", "查尔卡斯"),
        MiningSite("Mexique", "Santa Eulalia", -105.9f, 28.6f, "Санта-Эулалия", "圣欧拉利娅"),
        MiningSite("Mozambique", "Montepuez", 39.0f, -13.1f, "Монтепуэш", "蒙特普埃兹"),
        MiningSite("Mozambique", "Alto Ligonha", 38.3f, -15.5f, "Алту-Лигонья", "上利戈尼亚"),
        MiningSite("Mozambique", "Cuamba", 36.5f, -14.8f, "Куамба", "宽巴"),
        MiningSite("Namibie", "Tsumeb", 17.7f, -19.2f, "Цумеб", "楚梅布"),
        MiningSite("Namibie", "Erongo", 15.7f, -21.7f, "Эронго", "埃龙戈"),
        MiningSite("Namibie", "Kaokoveld", 13.5f, -18.5f, "Каоковельд", "考科韦尔德", listOf("Kaokoveld", "Kunene")),
        MiningSite("Namibie", "Karibib", 15.8f, -21.9f, "Карибиб", "卡里比布"),
        MiningSite("Nigeria", "Oyo", 3.9f, 7.9f, "Ойо", "奥约"),
        MiningSite("Nigeria", "Jos", 8.9f, 9.8f, "Джос", "乔斯"),
        MiningSite("Norvège", "Langesundfjord", 9.7f, 59.0f, "Лангесуннс-фьорд", "朗厄松峡湾"),
        MiningSite("Norvège", "Tvedestrand", 8.9f, 58.6f, "Тведестранн", "特韦德斯特兰"),
        MiningSite("Nouvelle-Zélande", "Arahura", 171.1f, -42.7f, "Арахура", "阿拉胡拉"),
        MiningSite("Nouvelle-Zélande", "Anita Bay", 167.8f, -44.6f, "Анита-Бэй", "安妮塔湾"),
        MiningSite("Népal", "Kali Gandaki", 83.6f, 28.7f, "Кали-Гандаки", "卡利甘达基"),
        MiningSite("Pakistan", "Skardu", 75.6f, 35.3f, "Скарду", "斯卡都"),
        MiningSite("Pakistan", "Katlang", 72.1f, 34.4f, "Катланг", "卡特朗"),
        MiningSite("Portugal", "Panasqueira", -7.8f, 40.1f, "Панашкейра", "帕纳什凯拉"),
        MiningSite("Pérou", "Huanzala", -77.0f, -9.9f, "Уансала", "万萨拉"),
        MiningSite("Pérou", "Huaraz", -77.5f, -9.5f, "Уарас", "瓦拉斯"),
        MiningSite("Pérou", "Uchucchacua", -76.7f, -10.6f, "Учукчакуа", "乌丘查夸"),
        MiningSite("Royaume-Uni", "Cornwall", -5.1f, 50.2f, "Корнуолл", "康沃尔", listOf("Cornouailles")),
        MiningSite("Royaume-Uni", "Cumbria", -3.2f, 54.6f, "Камбрия", "坎布里亚"),
        MiningSite("Royaume-Uni", "Weardale", -2.1f, 54.75f, "Уэрдейл", "威尔代尔"),
        MiningSite("Royaume-Uni", "Cairngorm", -3.7f, 57.1f, "Кернгорм", "凯恩戈姆"),
        MiningSite("Russie", "Oural", 61.0f, 57.2f, "Урал", "乌拉尔", listOf("Oural", "Poldnevaya", "Saranovskoye", "Malychevskoe"), "Ural"),
        MiningSite("Russie", "Kola", 34.5f, 67.8f, "Кольский полуостров", "科拉半岛"),
        MiningSite("Russie", "Baïkal", 104.0f, 51.7f, "Байкал", "贝加尔湖", listOf("Baïkal"), "Baikal"),
        MiningSite("Russie", "Chara", 119.0f, 58.4f, "Чара", "恰拉河"),
        MiningSite("Russie", "Mir", 114.0f, 62.5f, "Мир", "和平矿", listOf("mine Mir")),
        MiningSite("République dominicaine", "Barahona", -71.3f, 18.1f, "Бараона", "巴拉奥纳"),
        MiningSite("République dominicaine", "Santiago", -70.7f, 19.6f, "Сантьяго", "圣地亚哥"),
        MiningSite("République démocratique du Congo", "Katanga", 26.5f, -10.8f, "Катанга", "加丹加"),
        MiningSite("République démocratique du Congo", "Kivu", 28.5f, -2.5f, "Киву", "基伍"),
        MiningSite("République tchèque", "Podsedice", 14.0f, 50.5f, "Подседице", "波德塞迪采"),
        MiningSite("République tchèque", "Kutná Hora", 15.3f, 49.95f, "Кутна-Гора", "库特纳霍拉"),
        MiningSite("Slovaquie", "Ľubietová", 19.4f, 48.75f, "Любетова", "柳别托瓦"),
        MiningSite("Sri Lanka", "Ratnapura", 80.4f, 6.7f, "Ратнапура", "拉特纳普勒"),
        MiningSite("Sri Lanka", "Meetiyagoda", 80.1f, 6.2f, "Митиягода", "米蒂亚戈达"),
        MiningSite("Suisse", "Gotthard", 8.6f, 46.6f, "Сен-Готард", "圣哥达", listOf("Gothard")),
        MiningSite("Suède", "Långban", 14.3f, 59.9f, "Лонгбан", "朗班"),
        MiningSite("Suède", "Kiruna", 20.2f, 67.9f, "Кируна", "基律纳"),
        MiningSite("Tadjikistan", "Kuh-i-Lal", 71.5f, 37.2f, "Кухи-Лал", "库伊拉尔"),
        MiningSite("Tanzanie", "Merelani", 37.0f, -3.6f, "Мерелани", "梅勒拉尼", listOf("Merelani", "Mérelani")),
        MiningSite("Tanzanie", "Umba", 38.8f, -4.6f, "Умба", "翁巴"),
        MiningSite("Tanzanie", "Tunduru", 37.35f, -11.1f, "Тундуру", "通杜鲁"),
        MiningSite("Tanzanie", "Longido", 36.7f, -2.7f, "Лонгидо", "隆吉多"),
        MiningSite("Tanzanie", "Morogoro", 37.7f, -6.9f, "Морогоро", "莫罗戈罗", listOf("Morogoro", "Matombo")),
        MiningSite("Tanzanie", "Haneti", 35.9f, -5.5f, "Ханети", "哈内蒂"),
        MiningSite("Thaïlande", "Kanchanaburi", 99.5f, 14.0f, "Канчанабури", "北碧"),
        MiningSite("Thaïlande", "Chanthaburi", 102.1f, 12.6f, "Чантхабури", "尖竹汶"),
        MiningSite("Turquie", "Muğla", 27.8f, 37.4f, "Мугла", "穆拉"),
        MiningSite("Uruguay", "Artigas", -56.5f, -30.4f, "Артигас", "阿蒂加斯"),
        MiningSite("Zambie", "Kafubu", 28.1f, -13.1f, "Кафубу", "卡富布"),
        MiningSite("Zambie", "Lundazi", 33.2f, -12.3f, "Лундази", "伦达济"),
        MiningSite("Zambie", "Kalomo", 26.5f, -17.0f, "Каломо", "卡洛莫"),
        MiningSite("Zimbabwe", "Miami", 29.8f, -16.7f, "Майами", "迈阿密矿"),
        MiningSite("Égypte", "Zabargad", 36.2f, 23.6f, "Забаргад", "扎巴贾德岛"),
        MiningSite("États-Unis", "Bisbee", -109.9f, 31.4f, "Бисби", "比斯比"),
        MiningSite("États-Unis", "San Benito", -120.6f, 36.3f, "Сан-Бенито", "圣贝尼托"),
        MiningSite("États-Unis", "Sweet Home", -106.1f, 39.3f, "Свит-Хоум", "甜蜜之家"),
        MiningSite("États-Unis", "Mountain Pass", -115.5f, 35.5f, "Маунтин-Пасс", "芒廷帕斯"),
        MiningSite("États-Unis", "Wah Wah", -113.3f, 38.5f, "Уа-Уа", "瓦瓦山"),
        MiningSite("États-Unis", "Rock Creek", -113.5f, 46.2f, "Рок-Крик", "罗克溪"),
        MiningSite("États-Unis", "Cave-in-Rock", -88.2f, 37.5f, "Кейв-ин-Рок", "洞穴岩"),
        MiningSite("États-Unis", "Elmwood", -85.9f, 36.2f, "Элмвуд", "埃尔姆伍德"),
        MiningSite("États-Unis", "Hiddenite", -81.1f, 35.9f, "Хидденит", "希登奈特"),
        MiningSite("États-Unis", "San Carlos", -110.4f, 33.3f, "Сан-Карлос", "圣卡洛斯"),
        MiningSite("États-Unis", "Pikes Peak", -105.0f, 38.8f, "Пайкс-Пик", "派克斯峰"),
        MiningSite("États-Unis", "Black Hills", -103.7f, 43.9f, "Блэк-Хилс", "黑山"),
        MiningSite("États-Unis", "Plush", -119.9f, 42.4f, "Плаш", "普拉什"),
        MiningSite("Éthiopie", "Wollo", 39.3f, 11.6f, "Уолло", "沃洛")
    )

    /** Gisements d'un pays et leurs gemmes, du plus riche au plus modeste. */
    fun of(country: String): List<Pair<MiningSite, List<Gem>>> {
        val gems = GemOrigins.gemsFor(country)
        return all.filter { it.country == country }
            .map { site -> site to gems.filter { gem -> gem.origines.any(site::matches) } }
            .filter { it.second.isNotEmpty() }
            .sortedByDescending { it.second.size }
    }
}
