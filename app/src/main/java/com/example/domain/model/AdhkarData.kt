package com.example.domain.model

enum class DhikrCategory(val titleAr: String) {
    WAKE_UP("أذكار الاستيقاظ"),
    WAKE_UP_DUA("دعاء الاستيقاظ"),
    AFTER_FAJR("أذكار ودعاء بعد الفجر")
}

data class DhikrItem(
    val id: String,
    val category: DhikrCategory,
    val textAr: String,
    val referenceAr: String,
    val targetCount: Int = 1
)

object AdhkarRepository {

    val allItems: List<DhikrItem> = listOf(
        // أذكار الاستيقاظ من النوم
        DhikrItem(
            id = "wake_1",
            category = DhikrCategory.WAKE_UP,
            textAr = "الحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ.",
            referenceAr = "متفق عليه — يُقال عند الاستيقاظ مباشرة",
            targetCount = 1
        ),
        DhikrItem(
            id = "wake_2",
            category = DhikrCategory.WAKE_UP,
            textAr = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ، رَبِّ اغْفِرْ لِي.",
            referenceAr = "رواه البخاري — من قاله فدعا استُجيب له",
            targetCount = 1
        ),
        DhikrItem(
            id = "wake_3",
            category = DhikrCategory.WAKE_UP,
            textAr = "الحَمْدُ لِلَّهِ الَّذِي عَافَانِي فِي جَسَدِي، وَرَدَّ عَلَيَّ رُوحِي، وَأَذِنَ لِي بِذِكْرِهِ.",
            referenceAr = "رواه الترمذي",
            targetCount = 1
        ),

        // دعاء الاستيقاظ
        DhikrItem(
            id = "dua_wake_1",
            category = DhikrCategory.WAKE_UP_DUA,
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَ هَذَا الْيَوْمِ فَتْحَهُ وَنَصْرَهُ وَنُورَهُ وَبَرَكَتَهُ وَهُدَاهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِيهِ وَشَرِّ مَا بَعْدَهُ.",
            referenceAr = "رواه أبو داود",
            targetCount = 1
        ),
        DhikrItem(
            id = "dua_wake_2",
            category = DhikrCategory.WAKE_UP_DUA,
            textAr = "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ.",
            referenceAr = "رواه الترمذي وأبو داود",
            targetCount = 1
        ),
        DhikrItem(
            id = "dua_wake_3",
            category = DhikrCategory.WAKE_UP_DUA,
            textAr = "أَصْبَحْنَا عَلَى فِطْرَةِ الإِسْلَامِ، وَعَلَى كَلِمَةِ الإِخْلَاصِ، وَعَلَى دِينِ نَبِيِّنَا مُحَمَّدٍ ﷺ، وَعَلَى مِلَّةِ أَبِينَا إِبْرَاهِيمَ حَنِيفًا مُسْلِمًا وَمَا كَانَ مِنَ الْمُشْرِكِينَ.",
            referenceAr = "رواه أحمد",
            targetCount = 1
        ),

        // دعاء وأذكار بعد صلاة الفجر
        DhikrItem(
            id = "after_1",
            category = DhikrCategory.AFTER_FAJR,
            textAr = "أَسْتَغْفِرُ اللَّهَ (ثلاثاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالإِكْرَامِ.",
            referenceAr = "رواه مسلم — دبر كل صلاة",
            targetCount = 3
        ),
        DhikrItem(
            id = "after_2",
            category = DhikrCategory.AFTER_FAJR,
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا.",
            referenceAr = "رواه ابن ماجه — يُقال بعد التسليم من صلاة الفجر",
            targetCount = 1
        ),
        DhikrItem(
            id = "after_3",
            category = DhikrCategory.AFTER_FAJR,
            textAr = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، يُحْيِي وَيُمِيتُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            referenceAr = "رواه الترمذي — عشر مرات بعد صلاة الصبح",
            targetCount = 10
        ),
        DhikrItem(
            id = "after_4",
            category = DhikrCategory.AFTER_FAJR,
            textAr = "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَاللَّهُ أَكْبَرُ.",
            referenceAr = "رواه مسلم — ٣٣ مرة لكل تسبيحة",
            targetCount = 33
        ),
        DhikrItem(
            id = "after_5",
            category = DhikrCategory.AFTER_FAJR,
            textAr = "اللَّهُمَّ أَجِرْنِي مِنَ النَّارِ.",
            referenceAr = "رواه أبو داود — سبع مرات بعد صلاة الفجر",
            targetCount = 7
        )
    )

    val dailyMotivations: List<String> = listOf(
        "من صلّى الصبح فهو في ذمة الله؛ ابدأ يومك بحفظ الله ورعايته.",
        "ركعتا الفجر خير من الدنيا وما فيها، فكيف بصلاة الفجر المكتوبة!",
        "قرآن الفجر مشهود؛ خطواتك في السحر نور لك في الدنيا والآخرة.",
        "بورك لأمتي في بكورها — الاستيقاظ للفجر يفتح أبواب البركة والرزق.",
        "بشّر المشّائين في الظلم إلى المساجد بالنور التام يوم القيامة.",
        "صلاة الفجر علامة الصدق والثبات، وهي أول انتصار على النفس كل يوم.",
        "أجمل لحظات السكينة تبدأ مع نداء الفجر: الصلاة خير من النوم."
    )

    fun motivationForDay(epochDay: Long): String {
        val idx = ((epochDay % dailyMotivations.size) + dailyMotivations.size) % dailyMotivations.size
        return dailyMotivations[idx.toInt()]
    }
}
