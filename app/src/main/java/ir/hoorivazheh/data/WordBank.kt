package ir.hoorivazheh.data

data class WordPack(
    val letters: List<String>,
    val words: List<String>,
    val bonusWords: List<String>,
)

/**
 * Curated bank of verified, everyday Persian word packs.
 * Every target word and bonus word is checked programmatically with
 * PersianUtils.canBuildFromLetters before puzzle generation.
 */
object WordBank {
    private val rawPacks: List<WordPack> = listOf(
        // 0 — Exact Stitch Level 1 puzzle: بار, ران, ناب
        WordPack(listOf("ر", "ا", "ن", "ب"), listOf("بار", "ران", "ناب"), listOf("ابر", "نار", "بان", "بر", "نر", "اب")),
        // 1
        WordPack(listOf("م", "ا", "د", "ر"), listOf("مادر", "دام", "رام", "مرد"), listOf("دار", "مار", "در", "رد")),
        // 2
        WordPack(listOf("س", "ا", "ر", "ب"), listOf("سرب", "بار", "ابر", "سار"), listOf("سر", "بر", "رس", "اب")),
        // 3
        WordPack(listOf("ب", "ه", "ا", "ر"), listOf("بهار", "بار", "راه", "بره"), listOf("ابر", "بهر", "بر", "ره", "هر", "اب")),
        // 4
        WordPack(listOf("ن", "ا", "م", "ه"), listOf("نامه", "ماه", "نام", "نهم"), listOf("مه", "نم", "من", "اه")),
        // 5
        WordPack(listOf("ش", "ب", "ا", "ر"), listOf("بارش", "بار", "ابر", "شب"), listOf("شر", "رش", "بر", "اب")),
        // 6
        WordPack(listOf("گ", "ل", "ا", "ب"), listOf("گلاب", "بال", "گال", "گل"), listOf("لب", "اب")),
        // 7
        WordPack(listOf("د", "س", "ت", "ا"), listOf("دست", "است", "تاس", "سد"), listOf("ست", "تا")),
        // 8
        WordPack(listOf("ک", "ت", "ا", "ب"), listOf("کتاب", "تاب", "باک", "کت"), listOf("تک", "تب", "اب", "تا")),
        // 9
        WordPack(listOf("س", "ت", "ا", "ر"), listOf("راست", "تار", "سار", "تاس"), listOf("سر", "تر", "رس", "ست")),
        // 10
        WordPack(listOf("ش", "ا", "ع", "ر"), listOf("شاعر", "شعر", "عار", "شر"), listOf("رش", "را")),
        // 11
        WordPack(listOf("خ", "ا", "ن", "ه"), listOf("خانه", "خان", "اهن", "نه"), listOf("نا", "ان")),
        // 12
        WordPack(listOf("پ", "ا", "ر", "ک"), listOf("پارک", "پاک", "کار", "پر"), listOf("پا", "را")),
        // 13
        WordPack(listOf("س", "ا", "ع", "ت"), listOf("ساعت", "تاس", "ست", "تا"), listOf("ات", "اس")),
        // 14
        WordPack(listOf("م", "ه", "ر", "ا"), listOf("مهر", "ماه", "رام", "راه"), listOf("هم", "ره", "هر", "مار")),
        // 15
        WordPack(listOf("ش", "ه", "ر", "ا"), listOf("شهر", "راه", "شاه", "شر"), listOf("ره", "هر", "اش")),
        // 16
        WordPack(listOf("د", "ر", "ی", "ا"), listOf("دریا", "یار", "دار", "دیر"), listOf("در", "رد", "ری")),
        // 17
        WordPack(listOf("ب", "ا", "ر", "ا", "ن"), listOf("باران", "بار", "ران", "ناب", "انار"), listOf("ابر", "نار", "بان", "بر", "نر")),
        // 18
        WordPack(listOf("ز", "م", "ی", "ن"), listOf("زمین", "زین", "میز", "من"), listOf("نم", "نی", "زن")),
        // 19
        WordPack(listOf("پ", "ر", "و", "ا", "ز"), listOf("پرواز", "راز", "روز", "زور"), listOf("پر", "پز", "رو", "ور")),
        // 20
        WordPack(listOf("ن", "س", "ی", "م"), listOf("نسیم", "سیم", "سین", "من"), listOf("سم", "نم", "سن", "سی")),
        // 21
        WordPack(listOf("د", "ا", "ن", "ش"), listOf("دانش", "شاد", "شان", "دان"), listOf("شد")),
        // 22
        WordPack(listOf("ف", "ر", "ه", "ن", "گ"), listOf("فرهنگ", "رنگ", "نهر", "گره", "هنر"), listOf("ره", "هر", "نه")),
        // 23
        WordPack(listOf("م", "ی", "د", "ا", "ن"), listOf("میدان", "دام", "نام", "دان", "مین"), listOf("نم", "من", "ید")),
        // 24
        WordPack(listOf("س", "ا", "ح", "ل"), listOf("ساحل", "حال", "سال", "حل"), listOf("لا")),
        // 25
        WordPack(listOf("ش", "م", "س", "ا"), listOf("شمس", "شام", "سام", "ماش"), listOf("شم", "سم")),
        // 26
        WordPack(listOf("پ", "ن", "ج", "ر", "ه"), listOf("پنجره", "پنج", "رنج", "نهر", "پر"), listOf("ره", "هر", "نه")),
        // 27
        WordPack(listOf("ش", "ی", "ر", "ی", "ن"), listOf("شیرین", "شیر", "ریش", "نی"), listOf("شر", "رش", "ری", "نر")),
        // 28
        WordPack(listOf("خ", "و", "ر", "ش", "ی", "د"), listOf("خورشید", "شور", "شیر", "دور", "رود"), listOf("خور", "در", "رد", "رو", "دو")),
        // 29
        WordPack(listOf("ر", "ن", "گ", "ی", "ن"), listOf("رنگین", "رنگ", "گیر", "نگر"), listOf("رگ", "گر", "نر", "نی", "ری")),
        // 30
        WordPack(listOf("د", "ف", "ت", "ر"), listOf("دفتر", "رفت", "فرد", "در"), listOf("رد", "تر", "فر")),
        // 31
        WordPack(listOf("ن", "و", "ر", "و", "ز"), listOf("نوروز", "نور", "روز", "زور", "وزن"), listOf("رو", "نو", "زن", "ور")),
        // 32
        WordPack(listOf("پ", "ر", "د", "ه"), listOf("پرده", "پدر", "پر", "در"), listOf("رد", "ده", "ره", "هر")),
        // 33
        WordPack(listOf("ک", "و", "چ", "ه"), listOf("کوچه", "کوچ", "کوه"), listOf("چک", "هو")),
        // 34
        WordPack(listOf("ل", "ب", "خ", "ن", "د"), listOf("لبخند", "بند", "بلد", "لب"), listOf("دل", "بن")),
        // 35
        WordPack(listOf("ج", "ن", "گ", "ل"), listOf("جنگل", "لنگ", "گنج", "گل"), listOf("لج")),
        // 36
        WordPack(listOf("م", "و", "ج", "ا", "ن"), listOf("موج", "جام", "نام", "مان", "جان"), listOf("من", "نم", "جو", "مو")),
        // 37
        WordPack(listOf("س", "ر", "و", "ش"), listOf("سروش", "سور", "شور", "سر"), listOf("شر", "رو", "رس", "ور", "شو")),
        // 38
        WordPack(listOf("ا", "م", "ی", "د"), listOf("امید", "دام", "دی", "دم"), listOf("مد", "ما")),
        // 39
        WordPack(listOf("ن", "س", "ت", "ر", "ن"), listOf("نسترن", "سنت", "نترس", "سر"), listOf("تر", "نر", "سن", "ست", "تن")),
        // 40
        WordPack(listOf("گ", "ل", "د", "ا", "ن"), listOf("گلدان", "گال", "دان", "دال"), listOf("گل", "دل")),
        // 41
        WordPack(listOf("ب", "ا", "د", "ب", "ا", "ن"), listOf("بادبان", "باد", "ناب", "دان", "بان"), listOf("باب", "اب", "با")),
        // 42
        WordPack(listOf("ش", "ب", "ن", "م"), listOf("شبنم", "شب", "نم", "من"), listOf("شم", "بن")),
        // 43
        WordPack(listOf("پ", "ی", "ا", "م"), listOf("پیام", "پای", "می", "پا"), listOf("ما", "یا")),
        // 44
        WordPack(listOf("د", "ا", "س", "ت", "ا", "ن"), listOf("داستان", "دست", "دان", "سان", "تاس"), listOf("است", "ست", "سد", "تا", "تن")),
        // 45
        WordPack(listOf("ب", "ل", "و", "ر"), listOf("بلور", "بور", "رول", "لب"), listOf("بر", "رو", "ور")),
        // 46
        WordPack(listOf("س", "ف", "ر", "ه"), listOf("سفره", "سفر", "سر", "فر"), listOf("رس", "ره", "هر", "سه")),
        // 47
        WordPack(listOf("ت", "ر", "ا", "ن", "ه"), listOf("ترانه", "تار", "ران", "نار", "تن"), listOf("تر", "نر", "ره", "هر")),
        // 48
        WordPack(listOf("س", "ب", "ز", "ی"), listOf("سبزی", "سبز", "بز", "سی"), listOf("زی")),
        // 49
        WordPack(listOf("ک", "و", "ه", "س", "ت", "ا", "ن"), listOf("کوهستان", "کوه", "سنت", "تاس", "هست"), listOf("تک", "ست", "تن", "نو", "سو")),
    )

    val verifiedPacks: List<WordPack> = rawPacks.mapNotNull { pack ->
        val normLetters = pack.letters.map { PersianUtils.normalizePersian(it) }
        val validWords = pack.words
            .map { PersianUtils.normalizePersian(it) }
            .distinct()
            .filter { it.length >= 2 && PersianUtils.canBuildFromLetters(it, normLetters) }
        val targetSet = validWords.toSet()
        val validBonus = pack.bonusWords
            .map { PersianUtils.normalizePersian(it) }
            .distinct()
            .filter { it.length >= 2 && it !in targetSet && PersianUtils.canBuildFromLetters(it, normLetters) }

        if (validWords.size >= 2) {
            WordPack(normLetters, validWords, validBonus)
        } else {
            null
        }
    }
}
