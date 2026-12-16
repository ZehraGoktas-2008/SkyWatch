package com.skywatch.app.data.explore

import com.skywatch.app.domain.explore.*

/** Curated, source-linked reference catalogue. Measurements are only included where a cited source gives them. */
object ExploreCatalog {
    private val nasaPlanets = ExploreSource("NASA · Gezegen bilgi sayfaları", "https://science.nasa.gov/solar-system/planets/")
    private val nasaSheet = ExploreSource("NASA · Gezegen bilgi çizelgesi", "https://nssdc.gsfc.nasa.gov/planetary/factsheet/")
    private val nasaDwarfs = ExploreSource("NASA · Cüce gezegenler", "https://science.nasa.gov/dwarf-planets/")
    private val nasaSun = ExploreSource("NASA · Güneş bilgileri", "https://science.nasa.gov/sun/facts/")
    private val iau = ExploreSource("IAU · 88 takımyıldız", "https://www.iau.org/IAU/Astronomy-FAQs/Constellations.aspx")
    private val nasaMoon = ExploreSource("NASA · Ay bilgileri", "https://science.nasa.gov/moon/facts/")
    private val nasaPhases = ExploreSource("NASA · Ay evreleri", "https://science.nasa.gov/moon/moon-phases/")
    private val nasaEclipses = ExploreSource("NASA · Tutulmalar", "https://science.nasa.gov/eclipses/")
    private val nasaMoons = ExploreSource("NASA · Güneş Sistemi uyduları", "https://science.nasa.gov/solar-system/moons/facts/")
    private val nasaMessier = "https://science.nasa.gov/mission/hubble/science/explore-the-night-sky/hubble-messier-catalog/"

    private fun item(id: String, title: String, category: ExploreCategory, kind: String, summary: String,
                    description: String, sources: List<ExploreSource>, facts: List<String> = emptyList(),
                    measurements: List<ExploreMeasurement> = emptyList(), observing: String? = null,
                    related: List<String> = emptyList()) = ExploreObject(id, title, category, kind, summary,
        description, facts, measurements, observing, sources, related)

    private fun planet(id: String, tr: String, en: String, d: String, mass: String, dist: String, rot: String, year: String, fact: String) =
        item(id, tr, ExploreCategory.SOLAR_SYSTEM, "Gezegen", "$tr · Güneş Sistemi gezegeni",
            "$tr, Güneş Sistemi'ndeki sekiz gezegenden biridir. Sayısal değerler NASA'nın gezegen bilgi çizelgesindeki ortalama değerlerdir; dönme süresinde negatif işaret ters yönlü dönüşü gösterir.",
            listOf(nasaPlanets, nasaSheet), listOf(fact, planetContext.getValue(id), planetMission.getValue(id)), listOf(
                ExploreMeasurement("Ortalama çap", "$d km"), ExploreMeasurement("Kütle", "$mass × 10²⁴ kg"),
                ExploreMeasurement("Güneş'e ortalama uzaklık", "$dist milyon km"), ExploreMeasurement("Dönme süresi", "$rot saat"),
                ExploreMeasurement("Yörünge süresi", "$year gün")),
            "Gözlem koşulları tarihe, konuma ve gökyüzü parlaklığına göre değişir. Yerel gökyüzü planı için bir yıldız haritası kullanın.",
            related = when (id) { "earth" -> listOf("moon"); "jupiter" -> listOf("moon-io", "moon-europa", "moon-ganymede"); "saturn" -> listOf("moon-titan", "moon-enceladus"); else -> listOf("sun") })

    private val planetContext = mapOf(
        "mercury" to "Atmosfer/yüzey: Kalıcı yoğun atmosferi yoktur; kraterli, kayalık bir yüzeyi bulunur.",
        "venus" to "Atmosfer/yüzey: Kalın, çoğunlukla karbondioksit atmosferi ve kayalık yüzeyi vardır.",
        "earth" to "Atmosfer/yüzey: Azot ve oksijen ağırlıklı atmosferi; okyanuslar ve kayalık kıtaları vardır.",
        "mars" to "Atmosfer/yüzey: İnce, çoğunlukla karbondioksit atmosferi ve kayalık, tozlu yüzeyi vardır.",
        "jupiter" to "Atmosfer/yüzey: Hidrojen ve helyum ağırlıklı gaz devi; Dünya benzeri katı bir yüzeye sahip değildir.",
        "saturn" to "Atmosfer/yüzey: Hidrojen ve helyum ağırlıklı gaz devi; belirgin halkaları vardır, katı yüzeyi yoktur.",
        "uranus" to "Atmosfer/yüzey: Hidrojen, helyum ve metan içeren atmosferiyle bir buz devidir; katı yüzeyi yoktur.",
        "neptune" to "Atmosfer/yüzey: Hidrojen, helyum ve metan içeren atmosferiyle bir buz devidir; katı yüzeyi yoktur.",
    )
    private val planetMission = mapOf(
        "mercury" to "Görev örneği: Mariner 10 ve MESSENGER Merkür'ü yakından inceledi.",
        "venus" to "Görev örneği: NASA'nın Magellan uzay aracı Venüs'ün yüzeyini radar ile haritaladı.",
        "earth" to "Görev örneği: Apollo görevleri Ay'dan Dünya gözlemlerini belgeledi.",
        "mars" to "Görev örneği: Viking, Curiosity ve Perseverance Mars'ı farklı biçimlerde araştırdı.",
        "jupiter" to "Görev örneği: Galileo ve Juno görevleri Jüpiter sistemini inceledi.",
        "saturn" to "Görev örneği: Cassini-Huygens görevi Satürn, halkaları ve Titan'ı araştırdı.",
        "uranus" to "Görev örneği: Uranüs'ün yakınından geçen tek uzay aracı Voyager 2'dir.",
        "neptune" to "Görev örneği: Neptün'ün yakınından geçen tek uzay aracı Voyager 2'dir.",
    )

    val all: List<ExploreObject> = buildList {
        add(item("sun", "Güneş", ExploreCategory.SOLAR_SYSTEM, "Yıldız", "Güneş Sistemi'nin merkezindeki yıldız",
            "Güneş, Dünya'ya en yakın yıldız ve Güneş Sistemi'nin merkezindeki enerji kaynağıdır. NASA'ya göre hidrojen ve helyumdan oluşan sıcak bir plazma küresidir.", listOf(nasaSun, nasaSheet),
            listOf("Güneş Sistemi'ndeki tek yıldızdır.", "Güneş'in ışığı ve ısısı Dünya'daki yaşam için temel enerji kaynağıdır."),
            listOf(ExploreMeasurement("Dünya'ya ortalama uzaklık", "yaklaşık 150 milyon km"), ExploreMeasurement("Yaş", "yaklaşık 4,5 milyar yıl")),
            "Güneş'e çıplak gözle veya uygun filtre kullanmadan optik araçlarla asla bakmayın."))
        add(planet("mercury", "Merkür", "Mercury", "4.879", "0,330", "57,9", "1.407,6", "88", "Güneş'e en yakın ve Güneş Sistemi'nin en küçük gezegenidir."))
        add(planet("venus", "Venüs", "Venus", "12.104", "4,87", "108,2", "−5.832,5", "224,7", "Yoğun atmosferi yüzey koşullarını belirler; kendi ekseni çevresinde ters yönde döner."))
        add(planet("earth", "Dünya", "Earth", "12.756", "5,97", "149,6", "23,9", "365,2", "Yüzeyinde kalıcı sıvı su bulunduğu bilinen tek gezegendir."))
        add(planet("mars", "Mars", "Mars", "6.792", "0,642", "228,0", "24,6", "687", "Yüzeyindeki demir oksit tozu gezegene kızıl görünüm verir."))
        add(planet("jupiter", "Jüpiter", "Jupiter", "142.984", "1.898", "778,5", "9,9", "4.331", "Güneş Sistemi'nin çapı ve kütlesi en büyük gezegenidir."))
        add(planet("saturn", "Satürn", "Saturn", "120.536", "568", "1.432", "10,7", "10.747", "Belirgin halka sistemi çok sayıda küçük buz ve kaya parçacığından oluşur."))
        add(planet("uranus", "Uranüs", "Uranus", "51.118", "86,8", "2.867", "−17,2", "30.589", "Bir buz devidir; ekseni yörünge düzlemine çok büyük açıyla eğiktir."))
        add(planet("neptune", "Neptün", "Neptune", "49.528", "102", "4.515", "16,1", "59.800", "Güneş Sistemi'ndeki sekizinci ve Güneş'e en uzak gezegendir."))
        val dwarf = listOf(
            listOf("ceres", "Ceres", "Asteroit kuşağındaki en büyük cisim ve iç Güneş Sistemi'ndeki tek cüce gezegen.", "940"),
            listOf("pluto", "Plüton", "2006'da IAU sınıflandırmasıyla cüce gezegen olarak yeniden sınıflandırıldı.", "2.377"),
            listOf("haumea", "Haumea", "Hızlı dönüşüyle dikkat çeken, Neptün ötesi cüce gezegen.", "1.740"),
            listOf("makemake", "Makemake", "Kuiper Kuşağı'nda bulunan cüce gezegenlerden biridir.", "1.430"),
            listOf("eris", "Eris", "Keşfi, Güneş Sistemi'ndeki gezegen tanımının tartışılmasına katkıda bulundu.", "2.400"),
        )
        dwarf.forEach { (id, name, fact, diameter) -> add(item(id, name, ExploreCategory.SOLAR_SYSTEM, "Cüce gezegen", fact,
            "IAU tanımına göre Güneş çevresinde dolanır ve yaklaşık küresel biçimdedir; ancak yörünge çevresini diğer cisimlerden arındırmış değildir. NASA'nın güncel tanıtımında beş resmî cüce gezegen arasında sayılır.", listOf(nasaPlanets, nasaDwarfs), listOf(fact), listOf(ExploreMeasurement("Yaklaşık çap", "$diameter km")))) }

        val constellations = listOf(
            Triple("orion", "Orion", "Avcı"), Triple("ursa-major", "Büyük Ayı", "Ursa Major"), Triple("ursa-minor", "Küçük Ayı", "Ursa Minor"),
            Triple("cassiopeia", "Kraliçe", "Cassiopeia"), Triple("scorpius", "Akrep", "Scorpius"), Triple("cygnus", "Kuğu", "Cygnus"),
            Triple("lyra", "Çalgı", "Lyra"), Triple("andromeda", "Andromeda", "Andromeda"),
        )
        val starNames = mapOf("orion" to "Betelgeuse, Rigel", "ursa-major" to "Dubhe, Merak", "ursa-minor" to "Polaris", "cassiopeia" to "Schedar, Caph", "scorpius" to "Antares", "cygnus" to "Deneb", "lyra" to "Vega", "andromeda" to "Alpheratz")
        val seasons = mapOf("orion" to "Kuzey Yarımküre'de kış", "ursa-major" to "Kuzey enlemlerinde yılın büyük bölümünde", "ursa-minor" to "Kuzey enlemlerinde yıl boyunca", "cassiopeia" to "Kuzey enlemlerinde yıl boyunca", "scorpius" to "Kuzey Yarımküre'de yaz", "cygnus" to "Kuzey Yarımküre'de yaz ve sonbahar", "lyra" to "Kuzey Yarımküre'de yaz", "andromeda" to "Kuzey Yarımküre'de sonbahar")
        constellations.forEach { (id, tr, latin) -> add(item("const-$id", tr, ExploreCategory.CONSTELLATIONS, "Takımyıldız", "$latin · takımyıldız",
            "$tr, gökyüzünün IAU tarafından tanımlanan 88 bölgesinden biridir. Takımyıldız desenleri gökyüzündeki görünür yönleri ifade eder; yıldızların uzayda birbirine yakın olduğu anlamına gelmez.", listOf(iau),
            listOf("Öne çıkan yıldızlar: ${starNames[id]}.", "Kuzey Yarımküre için yaklaşık uygun dönem: ${seasons[id]}. Ufuk, enlem ve mevsim görünürlüğü etkiler.", "Tarihsel not: IAU'nun bugün tanıdığı 88 takımyıldız listesi 1922'de kabul edildi."),
            observing = "Bulunduğunuz tarih ve konum için yıldız haritasında $latin bölgesini arayın. Şehir ışıklarından uzak ve açık ufuklu bir yer seçin.",
            related = when (id) { "orion" -> listOf("star-betelgeuse", "star-rigel", "m42"); "ursa-minor" -> listOf("star-polaris"); "lyra" -> listOf("star-vega"); "andromeda" -> listOf("m31"); else -> emptyList() })) }

        val starList = listOf(
            Triple("sirius", "Sirius", "Büyük Köpek takımyıldızında, Güneş'e yaklaşık 8,6 ışık yılı uzaklıkta A tipi anakol yıldızı."),
            Triple("polaris", "Polaris", "Küçük Ayı takımyıldızındaki Kutup Yıldızı; uzaklığı yaklaşık 430 ışık yılıdır ve parlaklığı değişkendir."),
            Triple("betelgeuse", "Betelgeuse", "Orion'daki kırmızı süperdev; uzaklık ölçümleri belirsizdir ve yaklaşık 700 ışık yılı mertebesindedir."),
            Triple("rigel", "Rigel", "Orion'daki mavi süperdev yıldız; yaklaşık 860 ışık yılı uzaklıktadır."),
            Triple("vega", "Vega", "Çalgı (Lyra) takımyıldızındaki A tipi yıldız; yaklaşık 25 ışık yılı uzaklıktadır."),
            Triple("proxima-centauri", "Proxima Centauri", "Güneş'e en yakın bilinen yıldız komşusu; yaklaşık 4,25 ışık yılı uzaklıktadır."),
            Triple("alpha-centauri", "Alpha Centauri", "Güneş'e yakın üç yıldızlı sistem; sistem yaklaşık 4,37 ışık yılı uzaklıktadır."),
        )
        val starMeasurements = mapOf(
            "sirius" to listOf(ExploreMeasurement("Yaklaşık uzaklık", "8,6 ışık yılı"), ExploreMeasurement("Tayf türü", "A1V")),
            "polaris" to listOf(ExploreMeasurement("Yaklaşık uzaklık", "430 ışık yılı · ölçümler değişebilir"), ExploreMeasurement("Tayf türü", "F7 Ib · Sefe değişeni")),
            "betelgeuse" to listOf(ExploreMeasurement("Yaklaşık uzaklık", "700 ışık yılı · belirsiz"), ExploreMeasurement("Tayf türü", "M sınıfı kırmızı süperdev")),
            "rigel" to listOf(ExploreMeasurement("Yaklaşık uzaklık", "860 ışık yılı"), ExploreMeasurement("Tayf türü", "B8 Ia")),
            "vega" to listOf(ExploreMeasurement("Yaklaşık uzaklık", "25 ışık yılı"), ExploreMeasurement("Tayf türü", "A0V")),
            "proxima-centauri" to listOf(ExploreMeasurement("Yaklaşık uzaklık", "4,25 ışık yılı"), ExploreMeasurement("Tayf türü", "M5.5Ve")),
            "alpha-centauri" to listOf(ExploreMeasurement("Sistemin yaklaşık uzaklığı", "4,37 ışık yılı"), ExploreMeasurement("Başlıca bileşenler", "A: G2V · B: K1V")),
        )
        starList.forEach { (id, name, text) -> add(item("star-$id", name, ExploreCategory.STARS, "Yıldız", text,
            "$text Uzaklık ve tayf türü yaklaşık/katalog değerleridir. Parlaklık, tayf ve ölçüm kaynakları yıldızın katalog kaydında yer alır; değişken yıldızlarda görünür parlaklık zamanla değişebilir.",
            listOf(ExploreSource("CDS Strasbourg · SIMBAD nesne kaydı", "https://simbad.cds.unistra.fr/simbad/sim-id?Ident=${name.replace(" ", "+")}")),
            listOf("Uzaklık, tayf türü ve parlaklık gibi değerler katalog ölçümleridir; kayıt sayfasında kaynak ve belirsizlikleriyle sunulur."),
            measurements = starMeasurements.getValue(id),
            related = when (id) { "betelgeuse" -> listOf("const-orion", "m42"); "rigel" -> listOf("const-orion"); "polaris" -> listOf("const-ursa-minor"); "vega" -> listOf("const-lyra"); else -> emptyList() })) }

        val deep = listOf(
            Triple("m31", "Andromeda Galaksisi", "Sarmal galaksi · yaklaşık 2,5 milyon ışık yılı uzaklıkta."),
            Triple("m42", "Orion Bulutsusu", "Yıldız oluşum bölgesi · NASA Messier kataloğunda yaklaşık 1.500 ışık yılı uzaklıkta."),
            Triple("m1", "Yengeç Bulutsusu", "Süpernova kalıntısı · Messier kataloğundaki M1."),
            Triple("m45", "Ülker (Pleiades)", "Açık yıldız kümesi · Boğa takımyıldızında."),
            Triple("m16", "Kartal Bulutsusu", "Yıldız oluşum bölgesi · Serpens takımyıldızında."),
        )
        val deepSources = mapOf("m31" to "messier-31/", "m42" to "messier-42/", "m1" to "messier-1/", "m45" to "messier-45/", "m16" to "messier-16/")
        val deepMeasurements = mapOf(
            "m31" to listOf(ExploreMeasurement("Uzaklık", "yaklaşık 2,5 milyon ışık yılı"), ExploreMeasurement("Görünür kadir", "3,1")),
            "m42" to listOf(ExploreMeasurement("Uzaklık", "yaklaşık 1.500 ışık yılı"), ExploreMeasurement("Görünür kadir", "4,0")),
            "m1" to listOf(ExploreMeasurement("Uzaklık", "yaklaşık 6.500 ışık yılı"), ExploreMeasurement("Görünür kadir", "8,4")),
            "m45" to listOf(ExploreMeasurement("Uzaklık", "yaklaşık 445 ışık yılı"), ExploreMeasurement("Görünür kadir", "1,6")),
            "m16" to listOf(ExploreMeasurement("Uzaklık", "yaklaşık 6.500 ışık yılı")),
        )
        val deepFacts = mapOf(
            "m31" to listOf("Andromeda takımyıldızı doğrultusunda görülen sarmal galaksidir."),
            "m42" to listOf("Yakın bir yıldız oluşum bölgesidir; merkezindeki Trapez Kümesi genç yıldızlar içerir."),
            "m1" to listOf("1054 yılında gözlenen süpernova ile ilişkilendirilen kalıntıdır."),
            "m45" to listOf("Boğa takımyıldızındaki açık yıldız kümesidir; çıplak gözle seçilebilen parlak yıldızları vardır."),
            "m16" to listOf("Serpens doğrultusundaki yıldız oluşum bölgesi; Hubble'ın Sütunlar görüntüsüyle tanınır."),
        )
        deep.forEach { (id, name, summary) -> add(item(id, name, ExploreCategory.DEEP_SPACE, "Derin uzay cismi", summary,
            "$summary Hubble Messier kataloğu nesnenin türü, görünür parlaklığı, uzaklığı ve gözlem bağlamı gibi bilgileri verir. Görsel/ölçüm ayrıntıları için kaynak sayfasını açın.",
            listOf(ExploreSource("NASA · Hubble Messier Kataloğu", nasaMessier + deepSources.getValue(id))),
            deepFacts.getValue(id), deepMeasurements.getValue(id), observing = "Gözlem için karanlık gökyüzü, uygun optik araç ve nesnenin ufuk üzerindeki konumunu kontrol edin.",
            related = when (id) { "m31" -> listOf("const-andromeda"); "m42" -> listOf("const-orion", "star-betelgeuse", "star-rigel"); else -> emptyList() })) }
        add(item("black-holes", "Kara delikler", ExploreCategory.DEEP_SPACE, "Öğrenme konusu", "Kütleçekiminin aşırı olduğu bölgeler",
            "Kara delik, kütleçekiminin ışığın kaçamayacağı kadar güçlü olduğu uzay-zaman bölgesidir. Bu konu kartı bir gözlem nesnesi değil, temel kavramlara giriş niteliğindedir.",
            listOf(ExploreSource("NASA · Kara delikler", "https://science.nasa.gov/universe/black-holes/")), listOf("Kara delikler doğrudan ışık yaymaz; çevrelerindeki madde ve etkileri aracılığıyla incelenir.")))

        add(item("moon", "Dünya'nın Ay'ı", ExploreCategory.MOONS, "Doğal uydu", "Dünya'nın tek doğal uydusu",
            "Ay, Dünya'nın doğal uydusudur. Evreleri, Ay'ın yörüngesindeki konumu değişirken Güneş tarafından aydınlatılan yarımküresinin Dünya'dan görünen bölümünün değişmesiyle oluşur.", listOf(nasaMoon, nasaPhases), listOf("Ay'ın kendi ekseni çevresindeki dönüşü ve Dünya çevresindeki dolanımı eşzamanlıdır; bu nedenle Dünya'dan çoğunlukla aynı yüzü görülür."), listOf(ExploreMeasurement("Ortalama uzaklık", "yaklaşık 384.400 km"), ExploreMeasurement("Çap", "yaklaşık 3.475 km")), observing = "Ay evrelerini birkaç akşam boyunca izlemek, görünür aydınlık kısmın nasıl değiştiğini anlamaya yardımcı olur."))
        listOf("Ay'ın evreleri" to "Ay'ın evreleri, aydınlanan kısmın Dünya'dan görülen oranındaki değişimdir. Yeniaydan yeniaya geçen döngü yaklaşık 29,5 gündür.", "Ay tutulmaları" to "Ay tutulması, Dünya Güneş ile Ay arasına girdiğinde ve Ay Dünya'nın gölgesinden geçtiğinde oluşur. Görülebilirlik konuma ve tutulma geometrisine bağlıdır.", "Güneş tutulmaları" to "Güneş tutulması, Ay'ın Dünya ile Güneş arasından geçerek Güneş diskini kısmen veya tamamen örtmesiyle oluşur. Güvenli gözlem için sertifikalı Güneş filtresi gerekir.")
            .forEachIndexed { i, pair -> add(item("moon-topic-$i", pair.first, ExploreCategory.MOONS, "Gök olayı", pair.second, pair.second, listOf(when (i) { 0 -> nasaPhases; 1 -> nasaEclipses; else -> nasaEclipses }), observing = if (i == 2) "Güneş'e doğrudan bakmayın; yalnızca amaca uygun, sertifikalı Güneş gözlem filtresi kullanın." else null)) }
        val moons = listOf("io" to "Io", "europa" to "Europa", "ganymede" to "Ganymede", "titan" to "Titan", "enceladus" to "Enceladus")
        val moonFacts = mapOf("io" to "Jüpiter'in uydusu Io, Güneş Sistemi'ndeki volkanik açıdan en etkin cisimdir.", "europa" to "Europa'nın buzlu kabuğunun altında küresel bir okyanus olabileceğine dair güçlü kanıtlar vardır.", "ganymede" to "Ganymede, Güneş Sistemi'ndeki en büyük doğal uydudur.", "titan" to "Titan'ın yoğun atmosferi ve yüzeyindeki sıvı metan/etan gölleri onu benzersiz kılar.", "enceladus" to "Enceladus, güney kutup bölgesinden uzaya su buharı ve buz parçacıkları püskürtür.")
        moons.forEach { (id, name) -> add(item("moon-$id", name, ExploreCategory.MOONS, "Doğal uydu", "$name · doğal uydu", moonFacts.getValue(id) + " NASA'nın uydu bilgi kaynağında fiziksel özellikleri ve uzay görevleri hakkında daha fazla bilgi bulunur.", listOf(nasaMoons), listOf(moonFacts.getValue(id)), related = when (id) { "io", "europa", "ganymede" -> listOf("jupiter"); else -> listOf("saturn") }, observing = "Dünya'dan gözlenebilirlik ve gerekli teleskop açıklığı için güncel gökyüzü konumunu kontrol edin.")) }

        val guides = listOf(
            "Gözleme başlamak" to "Önce gözlerinizi karanlığa alıştırın, açık bir ufuk seçin ve o gece görülebilecek parlak cisimleri yıldız haritasından belirleyin. Hava ve ışık kirliliği gözlemi etkiler.",
            "Teleskop kullanımı" to "Teleskobu sağlam zemine kurun, düşük büyütmeli göz merceğiyle başlayın ve hedefi bulduktan sonra büyütmeyi artırın. Görüş kalitesi büyütmeden çok atmosfer ve optik koşullara bağlıdır.",
            "Dürbünle gökyüzü" to "Dürbün geniş alanı göstererek Ay kraterleri, yıldız kümeleri ve parlak gök cisimlerini bulmayı kolaylaştırabilir. Sabit tutmak için destek kullanın.",
            "Yıldız haritası okuma" to "Haritanın tarih ve saatini gözlem anına ayarlayın; yönleri ve ufuk çizgisini kontrol edin. Harita izdüşümü gökyüzüyle birebir düz bir yüzey değildir.",
            "Görünür parlaklık" to "Görünür kadir, bir cismin Dünya'dan gözlenen parlaklığını ifade eden logaritmik ölçektir. Daha küçük, hatta negatif kadir daha parlak görünür.",
            "Işık yılı ve astronomik birim" to "Işık yılı bir zaman değil, ışığın bir yılda aldığı mesafedir. Astronomik birim yaklaşık Dünya ile Güneş arasındaki ortalama uzaklıktır.",
            "Göktaşı yağmurları" to "Göktaşı yağmuru, Dünya'nın uzaydaki parçacık akışından geçmesi sırasında görülen ışık izleridir. Tahmini en yüksek etkinlik tarihi gözlem koşullarını garanti etmez.",
            "Temel astrofotoğrafçılık" to "Ay ve parlak cisimlerle başlayın. Uzun pozlamalarda tripod, odak ve pozlama denemeleri önemlidir; gökyüzü hareketi pozlama süresini sınırlar.",
        )
        val guideSources = listOf(ExploreSource("NASA · Gözlem ipuçları", "https://science.nasa.gov/solar-system/skywatching/"), ExploreSource("NASA · Teleskop seçimi", "https://science.nasa.gov/solar-system/skywatching/night-sky-network/what-kind-of-telescope-should-i-buy/"))
        guides.forEachIndexed { i, (title, body) -> add(item("guide-$i", title, ExploreCategory.LEARNING, "Başlangıç rehberi", body, body, guideSources, observing = "Gözlem hedefiniz ve ekipmanınıza göre yönergeleri uyarlayın.")) }
    }

    fun get(id: String): ExploreObject? = all.firstOrNull { it.id == id }
    fun byCategory(category: ExploreCategory): List<ExploreObject> = all.filter { it.category == category }
    fun categories(): List<ExploreCategory> = ExploreCategory.entries
}
