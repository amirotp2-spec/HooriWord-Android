package ir.hoorivazheh.data

data class ChapterInfo(
    val id: Int,
    val title: String,
    val iconKey: String,
    val startLevel: Int,
    val endLevel: Int,
    val paletteIndex: Int,
)

object Chapters {
    const val LEVELS_PER_CHAPTER = 100
    const val TOTAL_CHAPTERS = 50
    const val TOTAL_LEVELS = LEVELS_PER_CHAPTER * TOTAL_CHAPTERS

    private val rawDefs: List<Triple<String, String, Int>> = listOf(
        Triple("باغ بهار", "eco", 0),
        Triple("کوچه‌های بارانی", "water_drop", 1),
        Triple("دریای آبی", "waves", 2),
        Triple("جنگل زمرد", "forest", 3),
        Triple("شب‌های کویر", "nights_stay", 4),
        Triple("بام‌های فیروزه", "location_city", 0),
        Triple("چشمه‌های روشن", "spa", 2),
        Triple("قله‌های سفید", "landscape", 1),
        Triple("باغ‌های پاییزی", "park", 4),
        Triple("مه صبحگاهی", "cloud", 1),
        Triple("ستاره‌های دور", "star", 4),
        Triple("ساحل نقره‌ای", "beach_access", 2),
        Triple("دره سکوت", "terrain", 3),
        Triple("بادهای شمال", "air", 1),
        Triple("آفتاب‌گردان", "wb_sunny", 4),
        Triple("باغ انار", "local_florist", 0),
        Triple("پل‌های کهن", "architecture", 1),
        Triple("آسمان شب", "dark_mode", 4),
        Triple("دشت شقایق", "local_florist", 0),
        Triple("جزیره آرام", "sailing", 2),
        Triple("باران اردیبهشت", "water_drop", 1),
        Triple("سایه سرو", "park", 3),
        Triple("ماه تابان", "bedtime", 4),
        Triple("تالاب نیلوفر", "waves", 2),
        Triple("کلبه‌های چوبی", "cottage", 3),
        Triple("خیابان برگ‌ها", "eco", 0),
        Triple("ابرهای سپید", "cloud", 1),
        Triple("گندم‌زار طلایی", "wb_sunny", 4),
        Triple("چراغ‌های شهر", "light_mode", 4),
        Triple("آبشار بلند", "waves", 2),
        Triple("کوچه نارنج", "eco", 0),
        Triple("دشت پرستوها", "flight", 1),
        Triple("کاج‌های بلند", "forest", 3),
        Triple("غروب دریا", "wb_twilight", 4),
        Triple("فانوس‌های دریایی", "light_mode", 2),
        Triple("کوهستان آرام", "landscape", 3),
        Triple("باغ گیلاس", "local_florist", 0),
        Triple("برکه‌های آبی", "water_drop", 2),
        Triple("سحرگاه کوه", "wb_sunny", 1),
        Triple("شبنم گل", "spa", 0),
        Triple("بیشه سبز", "park", 3),
        Triple("موج‌های آرام", "waves", 2),
        Triple("شفق شمالی", "auto_awesome", 4),
        Triple("چمنزار بهاری", "eco", 0),
        Triple("نارون‌های کهن", "forest", 3),
        Triple("باران ستاره", "auto_awesome", 4),
        Triple("بندرگاه قدیمی", "sailing", 2),
        Triple("افق روشن", "wb_sunny", 1),
        Triple("باغ خیال", "spa", 0),
        Triple("قله واژه‌ها", "emoji_events", 4),
    )

    val all: List<ChapterInfo> = rawDefs.mapIndexed { index, (title, iconKey, paletteIndex) ->
        val id = index + 1
        ChapterInfo(
            id = id,
            title = title,
            iconKey = iconKey,
            startLevel = index * LEVELS_PER_CHAPTER + 1,
            endLevel = id * LEVELS_PER_CHAPTER,
            paletteIndex = paletteIndex,
        )
    }

    fun forLevel(level: Int): ChapterInfo {
        val clamped = level.coerceIn(1, TOTAL_LEVELS)
        val idx = (clamped - 1) / LEVELS_PER_CHAPTER
        return all[idx]
    }

    fun byId(id: Int): ChapterInfo {
        val clamped = id.coerceIn(1, TOTAL_CHAPTERS)
        return all[clamped - 1]
    }
}
