package com.example.core.data

import com.example.core.config.AppVersionRegistry
import java.text.Normalizer
import kotlin.math.roundToInt

enum class BdDivision(val nameEn: String, val nameBn: String) {
    CHATTOGRAM("Chattogram", "চট্টগ্রাম"),
    DHAKA("Dhaka", "ঢাকা"),
    SYLHET("Sylhet", "সিলেট"),
    KHULNA("Khulna", "খুলনা"),
    RAJSHAHI("Rajshahi", "রাজশাহী"),
    BARISHAL("Barishal", "বরিশাল"),
    RANGPUR("Rangpur", "রংপুর"),
    MYMENSINGH("Mymensingh", "ময়মনসিংহ")
}

data class BdDistrict(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val division: BdDivision,
    val latitude: Double,
    val longitude: Double,
    val isPrimaryDefault: Boolean = false
) {
    /**
     * Approximate solar longitude offset in minutes compared to Dhaka (90.4125° E).
     * Negative values mean sunrise/sunset occur earlier than Dhaka (e.g., Noakhali ≈ -3m).
     */
    val approxOffsetVsDhakaMin: Int
        get() = ((90.4125 - longitude) * 4.0).roundToInt()

    val offsetLabelEn: String
        get() = when {
            id == AppVersionRegistry.REFERENCE_DISTRICT_ID -> "Base time"
            approxOffsetVsDhakaMin < 0 -> "$approxOffsetVsDhakaMin min vs Dhaka"
            approxOffsetVsDhakaMin > 0 -> "+$approxOffsetVsDhakaMin min vs Dhaka"
            else -> "Same as Dhaka"
        }

    val offsetLabelBn: String
        get() = when {
            id == AppVersionRegistry.REFERENCE_DISTRICT_ID -> "ঢাকার মূল সময়"
            approxOffsetVsDhakaMin < 0 -> "ঢাকা থেকে ${approxOffsetVsDhakaMin} মি."
            approxOffsetVsDhakaMin > 0 -> "ঢাকা থেকে +${approxOffsetVsDhakaMin} মি."
            else -> "ঢাকার সমান"
        }
}

/**
 * Registry of all 64 districts of Bangladesh with coordinates.
 * Noakhali is configured as the default selected district.
 */
object DistrictRegistry {

    val all: List<BdDistrict> = listOf(
        // Default District — Noakhali
        BdDistrict(
            id = "noakhali",
            nameEn = "Noakhali",
            nameBn = "নোয়াখালী",
            division = BdDivision.CHATTOGRAM,
            latitude = 22.8696,
            longitude = 91.0994,
            isPrimaryDefault = true
        ),
        // Chattogram Division
        BdDistrict("chattogram", "Chattogram", "চট্টগ্রাম", BdDivision.CHATTOGRAM, 22.3569, 91.7832),
        BdDistrict("feni", "Feni", "ফেনী", BdDivision.CHATTOGRAM, 23.0159, 91.3976),
        BdDistrict("lakshmipur", "Lakshmipur", "লক্ষ্মীপুর", BdDivision.CHATTOGRAM, 22.9447, 90.8282),
        BdDistrict("cumilla", "Cumilla", "কুমিল্লা", BdDivision.CHATTOGRAM, 23.4607, 91.1809),
        BdDistrict("chandpur", "Chandpur", "চাঁদপুর", BdDivision.CHATTOGRAM, 23.2333, 90.6713),
        BdDistrict("brahmanbaria", "Brahmanbaria", "ব্রাহ্মণবাড়িয়া", BdDivision.CHATTOGRAM, 23.9571, 91.1119),
        BdDistrict("coxsbazar", "Cox's Bazar", "কক্সবাজার", BdDivision.CHATTOGRAM, 21.4272, 92.0058),
        BdDistrict("rangamati", "Rangamati", "রাঙ্গামাটি", BdDivision.CHATTOGRAM, 22.7324, 92.2985),
        BdDistrict("bandarban", "Bandarban", "বান্দরবান", BdDivision.CHATTOGRAM, 22.1953, 92.2184),
        BdDistrict("khagrachhari", "Khagrachhari", "খাগড়াছড়ি", BdDivision.CHATTOGRAM, 23.1193, 91.9847),
        // Dhaka Division
        BdDistrict("dhaka", "Dhaka", "ঢাকা", BdDivision.DHAKA, 23.8103, 90.4125),
        BdDistrict("gazipur", "Gazipur", "গাজীপুর", BdDivision.DHAKA, 23.9999, 90.4203),
        BdDistrict("narayanganj", "Narayanganj", "নারায়ণগঞ্জ", BdDivision.DHAKA, 23.6238, 90.5000),
        BdDistrict("narsingdi", "Narsingdi", "নরসিংদী", BdDivision.DHAKA, 23.9193, 90.7176),
        BdDistrict("munshiganj", "Munshiganj", "মুন্সীগঞ্জ", BdDivision.DHAKA, 23.5422, 90.5305),
        BdDistrict("manikganj", "Manikganj", "মানিকগঞ্জ", BdDivision.DHAKA, 23.8644, 90.0047),
        BdDistrict("tangail", "Tangail", "টাঙ্গাইল", BdDivision.DHAKA, 24.2513, 89.9167),
        BdDistrict("faridpur", "Faridpur", "ফরিদপুর", BdDivision.DHAKA, 23.6071, 89.8429),
        BdDistrict("gopalganj", "Gopalganj", "গোপালগঞ্জ", BdDivision.DHAKA, 23.0051, 89.8266),
        BdDistrict("madaripur", "Madaripur", "মাদারীপুর", BdDivision.DHAKA, 23.1641, 90.1897),
        BdDistrict("shariatpur", "Shariatpur", "শরীয়তপুর", BdDivision.DHAKA, 23.2423, 90.4348),
        BdDistrict("rajbari", "Rajbari", "রাজবাড়ী", BdDivision.DHAKA, 23.7574, 89.6445),
        BdDistrict("kishoreganj", "Kishoreganj", "কিশোরগঞ্জ", BdDivision.DHAKA, 24.4449, 90.7766),
        // Sylhet Division
        BdDistrict("sylhet", "Sylhet", "সিলেট", BdDivision.SYLHET, 24.8949, 91.8687),
        BdDistrict("moulvibazar", "Moulvibazar", "মৌলভীবাজার", BdDivision.SYLHET, 24.4829, 91.7774),
        BdDistrict("habiganj", "Habiganj", "হবিগঞ্জ", BdDivision.SYLHET, 24.3749, 91.4155),
        BdDistrict("sunamganj", "Sunamganj", "সুনামগঞ্জ", BdDivision.SYLHET, 25.0658, 91.3950),
        // Barishal Division
        BdDistrict("barishal", "Barishal", "বরিশাল", BdDivision.BARISHAL, 22.7010, 90.3535),
        BdDistrict("bhola", "Bhola", "ভোলা", BdDivision.BARISHAL, 22.6859, 90.6482),
        BdDistrict("patuakhali", "Patuakhali", "পটুয়াখালী", BdDivision.BARISHAL, 22.3596, 90.3299),
        BdDistrict("pirojpur", "Pirojpur", "পিরোজপুর", BdDivision.BARISHAL, 22.5841, 89.9720),
        BdDistrict("jhalokati", "Jhalokati", "ঝালকাঠি", BdDivision.BARISHAL, 22.6406, 90.1987),
        BdDistrict("barguna", "Barguna", "বরগুনা", BdDivision.BARISHAL, 22.1592, 90.1256),
        // Khulna Division
        BdDistrict("khulna", "Khulna", "খুলনা", BdDivision.KHULNA, 22.8456, 89.5403),
        BdDistrict("jashore", "Jashore", "যশোর", BdDivision.KHULNA, 23.1664, 89.2081),
        BdDistrict("satkhira", "Satkhira", "সাতক্ষীরা", BdDivision.KHULNA, 22.7185, 89.0705),
        BdDistrict("bagerhat", "Bagerhat", "বাগেরহাট", BdDivision.KHULNA, 22.6516, 89.7859),
        BdDistrict("kushtia", "Kushtia", "কুষ্টিয়া", BdDivision.KHULNA, 23.9013, 89.1205),
        BdDistrict("jhenaidah", "Jhenaidah", "ঝিনাইদহ", BdDivision.KHULNA, 23.5450, 89.1726),
        BdDistrict("magura", "Magura", "মাগুরা", BdDivision.KHULNA, 23.4873, 89.4199),
        BdDistrict("narail", "Narail", "নড়াইল", BdDivision.KHULNA, 23.1725, 89.5127),
        BdDistrict("chuadanga", "Chuadanga", "চুয়াডাঙ্গা", BdDivision.KHULNA, 23.6402, 88.8418),
        BdDistrict("meherpur", "Meherpur", "মেহেরপুর", BdDivision.KHULNA, 23.7622, 88.6318),
        // Rajshahi Division
        BdDistrict("rajshahi", "Rajshahi", "রাজশাহী", BdDivision.RAJSHAHI, 24.3745, 88.6042),
        BdDistrict("bogura", "Bogura", "বগুড়া", BdDivision.RAJSHAHI, 24.8465, 89.3776),
        BdDistrict("pabna", "Pabna", "পাবনা", BdDivision.RAJSHAHI, 24.0064, 89.2372),
        BdDistrict("sirajganj", "Sirajganj", "সিরাজগঞ্জ", BdDivision.RAJSHAHI, 24.4534, 89.7007),
        BdDistrict("natore", "Natore", "নাটোর", BdDivision.RAJSHAHI, 24.4206, 89.0006),
        BdDistrict("naogaon", "Naogaon", "নওগাঁ", BdDivision.RAJSHAHI, 24.7936, 88.9318),
        BdDistrict("chapainawabganj", "Chapainawabganj", "চাঁপাইনবাবগঞ্জ", BdDivision.RAJSHAHI, 24.5965, 88.2775),
        BdDistrict("joypurhat", "Joypurhat", "জয়পুরহাট", BdDivision.RAJSHAHI, 25.0968, 89.0227),
        // Rangpur Division
        BdDistrict("rangpur", "Rangpur", "রংপুর", BdDivision.RANGPUR, 25.7439, 89.2752),
        BdDistrict("dinajpur", "Dinajpur", "দিনাজপুর", BdDivision.RANGPUR, 25.6217, 88.6355),
        BdDistrict("kurigram", "Kurigram", "কুড়িগ্রাম", BdDivision.RANGPUR, 25.8072, 89.6295),
        BdDistrict("gaibandha", "Gaibandha", "গাইবান্ধা", BdDivision.RANGPUR, 25.3288, 89.5281),
        BdDistrict("nilphamari", "Nilphamari", "নীলফামারী", BdDivision.RANGPUR, 25.9318, 88.8560),
        BdDistrict("lalmonirhat", "Lalmonirhat", "লালমনিরহাট", BdDivision.RANGPUR, 25.9923, 89.2847),
        BdDistrict("thakurgaon", "Thakurgaon", "ঠাকুরগাঁও", BdDivision.RANGPUR, 26.0337, 88.4616),
        BdDistrict("panchagarh", "Panchagarh", "পঞ্চগড়", BdDivision.RANGPUR, 26.3411, 88.5542),
        // Mymensingh Division
        BdDistrict("mymensingh", "Mymensingh", "ময়মনসিংহ", BdDivision.MYMENSINGH, 24.7471, 90.4203),
        BdDistrict("jamalpur", "Jamalpur", "জামালপুর", BdDivision.MYMENSINGH, 24.9375, 89.9378),
        BdDistrict("netrokona", "Netrokona", "নেত্রকোণা", BdDivision.MYMENSINGH, 24.8710, 90.7277),
        BdDistrict("sherpur", "Sherpur", "শেরপুর", BdDivision.MYMENSINGH, 25.0205, 90.0153)
    )

    val defaultDistrict: BdDistrict
        get() = all.first() // Noakhali

    fun findById(id: String): BdDistrict =
        all.firstOrNull { it.id == id } ?: defaultDistrict

    private val aliases: Map<String, List<String>> = mapOf(
        "chattogram" to listOf("chittagong", "ctg", "chattagram"),
        "cumilla" to listOf("comilla"),
        "barishal" to listOf("barisal"),
        "bogura" to listOf("bogra"),
        "jashore" to listOf("jessore"),
        "brahmanbaria" to listOf("bbaria", "b baria", "b-baria"),
        "coxsbazar" to listOf("coxs bazar", "cox bazar", "coxsbazar"),
        "lakshmipur" to listOf("laxmipur", "lokkhipur", "lokhipur"),
        "noakhali" to listOf("noakali", "noyakhali"),
        "chapainawabganj" to listOf("nawabganj", "chapai"),
        "jhalokati" to listOf("jhalakathi", "jhalokathi", "jhalakati"),
        "kishoreganj" to listOf("kishorganj"),
        "narayanganj" to listOf("narayangonj"),
        "sunamganj" to listOf("shunamganj"),
        "moulvibazar" to listOf("maulvibazar", "moulavibazar"),
        "khagrachhari" to listOf("khagrachari"),
        "mymensingh" to listOf("moymonsingh", "mymonsingh"),
        "netrokona" to listOf("netrakona"),
        "satkhira" to listOf("shatkhira"),
        "sherpur" to listOf("serpur")
    )

    fun normalizeForSearch(input: String): String {
        val nfc = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFC)
        return nfc
            // Canonicalize Bengali nukta combinations (Gboard / Avro / Ridmik compatibility)
            .replace("\u09AF\u09BC", "\u09DF") // য + ় -> য়
            .replace("\u09A1\u09BC", "\u09DC") // ড + ় -> ড়
            .replace("\u09A2\u09BC", "\u09DD") // ঢ + ় -> ঢ়
            .replace("'", "")
            .replace("’", "")
            .replace(".", " ")
            .replace("-", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private data class IndexedDistrict(
        val district: BdDistrict,
        val tokens: List<String>,
        val compactTokens: List<String>
    )

    private val searchIndex: List<IndexedDistrict> by lazy {
        all.map { district ->
            val rawTokens = buildList {
                add(district.nameEn)
                add(district.nameBn)
                add(district.division.nameEn)
                add(district.division.nameBn)
                addAll(aliases[district.id].orEmpty())
            }.map { normalizeForSearch(it) }
            IndexedDistrict(
                district = district,
                tokens = rawTokens,
                compactTokens = rawTokens.map { it.replace(" ", "") }
            )
        }
    }

    /**
     * Searches all 64 districts using a precomputed Unicode-normalized index.
     * Supports English, Bengali (NFC/decomposed safe), division names, and classic spelling aliases.
     * When a query is active, all 64 districts are searched regardless of the selected division chip.
     */
    fun search(query: String, division: BdDivision? = null): List<BdDistrict> {
        val normalized = normalizeForSearch(query)
        if (normalized.isEmpty()) {
            return if (division == null) all else all.filter { it.division == division }
        }
        val compact = normalized.replace(" ", "")
        return searchIndex
            .asSequence()
            .filter { entry ->
                entry.tokens.any { it.contains(normalized) } ||
                    entry.compactTokens.any { it.contains(compact) }
            }
            .map { it.district }
            .toList()
    }
}
