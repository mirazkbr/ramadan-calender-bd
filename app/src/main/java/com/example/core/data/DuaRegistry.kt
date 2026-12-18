package com.example.core.data

data class DuaItem(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val category: String,
    val arabic: String,
    val transliteration: String,
    val translationEn: String,
    val translationBn: String,
    val reference: String
)

data class TasbihPhrase(
    val id: String,
    val arabic: String,
    val labelEn: String,
    val labelBn: String,
    val defaultTarget: Int
)

/**
 * Curated authentic Ramadan Du'as and Dhikr registry in Arabic, English, and Bengali.
 */
object DuaRegistry {

    val allDuas: List<DuaItem> = listOf(
        DuaItem(
            id = "sehri_niyyah",
            titleEn = "Sehri Intention (Niyyah)",
            titleBn = "সাহরীর নিয়ত",
            category = "Daily",
            arabic = "نَوَيْتُ أَنْ أَصُومَ غَدًا مِنْ شَهْرِ رَمَضَانَ الْمُبَارَكِ فَرْضًا لَكَ يَا اللَّهُ فَتَقَبَّلْ مِنِّي إِنَّكَ أَنْتَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Nawaitu an asuma ghadam min shahri Ramadanal mubaraki fardal laka ya Allahu fataqabbal minni innaka antas-sami'ul 'alim.",
            translationEn = "I intend to keep the obligatory fast tomorrow in the blessed month of Ramadan for You, O Allah. Please accept it from me; indeed, You are the All-Hearing, All-Knowing.",
            translationBn = "হে আল্লাহ! আমি আগামীকাল পবিত্র রমজান মাসের ফরজ রোজা রাখার নিয়ত করছি। আপনি তা আমার পক্ষ থেকে কবুল করুন। নিশ্চয়ই আপনি সর্বশ্রোতা, সর্বজ্ঞ।",
            reference = "Traditional Ramadan Intention"
        ),
        DuaItem(
            id = "iftar_dua",
            titleEn = "Iftar Du'a (Breaking Fast)",
            titleBn = "ইফতারের দোয়া",
            category = "Daily",
            arabic = "اللَّهُمَّ لَكَ صُمْتُ وَعَلَى رِزْقِكَ أَفْطَرْتُ",
            transliteration = "Allahumma laka sumtu wa 'ala rizqika aftartu.",
            translationEn = "O Allah, I fasted for You and with Your provision I break my fast.",
            translationBn = "হে আল্লাহ! আমি আপনারই সন্তুষ্টির জন্য রোজা রেখেছি এবং আপনারই দেওয়া রিজিক দ্বারা ইফতার করছি।",
            reference = "Sunan Abi Dawud 2358"
        ),
        DuaItem(
            id = "iftar_sahih",
            titleEn = "Iftar Du'a (Sunnah)",
            titleBn = "ইফতার পরবর্তী দোয়া",
            category = "Daily",
            arabic = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
            transliteration = "Dhahabaz-zama'u wabtallatil 'uruqu wa thabatal ajru in sha Allah.",
            translationEn = "The thirst is gone, the veins are moistened, and the reward is confirmed, if Allah wills.",
            translationBn = "পিপাসা দূর হয়েছে, শিরা-উপশিরা সিক্ত হয়েছে এবং ইনশাআল্লাহ সওয়াব নির্ধারিত হয়েছে।",
            reference = "Sunan Abi Dawud 2357"
        ),
        DuaItem(
            id = "ashra_1",
            titleEn = "1st Ashra — Days of Mercy",
            titleBn = "প্রথম আশরা — রহমতের দোয়া",
            category = "Ashra",
            arabic = "رَبِّ اغْفِرْ وَارْحَمْ وَأَنْتَ خَيْرُ الرَّاحِمِينَ",
            transliteration = "Rabbighfir warham wa anta khairur-rahimin.",
            translationEn = "My Lord, forgive and have mercy, for You are the best of the merciful.",
            translationBn = "হে আমার প্রতিপালক! ক্ষমা করুন এবং দয়া করুন; নিশ্চয়ই আপনি সর্বশ্রেষ্ঠ দয়ালু।",
            reference = "Surah Al-Mu'minun 23:118"
        ),
        DuaItem(
            id = "ashra_2",
            titleEn = "2nd Ashra — Forgiveness",
            titleBn = "দ্বিতীয় আশরা — মাগফিরাতের দোয়া",
            category = "Ashra",
            arabic = "أَسْتَغْفِرُ اللَّهَ رَبِّي مِنْ كُلِّ ذَنْبٍ وَأَتُوبُ إِلَيْهِ",
            transliteration = "Astaghfirullaha rabbi min kulli dhambin wa atubu ilayh.",
            translationEn = "I seek forgiveness from Allah, my Lord, from every sin, and I turn to Him in repentance.",
            translationBn = "আমি আমার প্রতিপালক আল্লাহর নিকট সকল গুনাহের ক্ষমা প্রার্থনা করছি এবং তাঁরই নিকট তওবা করছি।",
            reference = "Istighfar"
        ),
        DuaItem(
            id = "ashra_3",
            titleEn = "3rd Ashra — Salvation",
            titleBn = "তৃতীয় আশরা — নাজাতের দোয়া",
            category = "Ashra",
            arabic = "اللَّهُمَّ أَجِرْنِي مِنَ النَّارِ",
            transliteration = "Allahumma ajirni minan-nar.",
            translationEn = "O Allah, protect me from the Fire.",
            translationBn = "হে আল্লাহ! আমাকে জাহান্নামের আগুন থেকে রক্ষা করুন।",
            reference = "Sunan Abi Dawud"
        ),
        DuaItem(
            id = "laylatul_qadr",
            titleEn = "Laylatul Qadr",
            titleBn = "শবে কদরের দোয়া",
            category = "Night",
            arabic = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            transliteration = "Allahumma innaka 'afuwwun tuhibbul 'afwa fa'fu 'anni.",
            translationEn = "O Allah, You are Pardoning and You love to pardon, so pardon me.",
            translationBn = "হে আল্লাহ! নিশ্চয়ই আপনি ক্ষমাশীল, ক্ষমা করতে ভালোবাসেন; অতএব আমাকে ক্ষমা করে দিন।",
            reference = "Jami' at-Tirmidhi 3513"
        )
    )

    val tasbihPhrases: List<TasbihPhrase> = listOf(
        TasbihPhrase("subhanallah", "سُبْحَانَ اللَّهِ", "SubhanAllah", "সুবহানাল্লাহ", 33),
        TasbihPhrase("alhamdulillah", "الْحَمْدُ لِلَّهِ", "Alhamdulillah", "আলহামদুলিল্লাহ", 33),
        TasbihPhrase("allahuakbar", "اللَّهُ أَكْبَرُ", "Allahu Akbar", "আল্লাহু আকবার", 34),
        TasbihPhrase("istighfar", "أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah", "আস্তাগফিরুল্লাহ", 100)
    )

    fun duaForAshra(phase: AshraPhase): DuaItem = when (phase) {
        AshraPhase.RAHMAT -> allDuas.first { it.id == "ashra_1" }
        AshraPhase.MAGHFIRAT -> allDuas.first { it.id == "ashra_2" }
        AshraPhase.NAJAT -> allDuas.first { it.id == "ashra_3" }
    }
}
