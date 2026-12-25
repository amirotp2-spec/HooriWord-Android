package ir.hoorivazheh.data

import kotlin.random.Random

object PersianUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(value: Int): String = toPersianDigits(value.toString())

    fun toPersianDigits(value: String): String {
        val sb = StringBuilder(value.length)
        for (ch in value) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun normalizePersian(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text.trim()) {
            when (ch) {
                'آ', 'أ', 'إ' -> sb.append('ا')
                'ي', 'ى' -> sb.append('ی')
                'ك' -> sb.append('ک')
                'ة', 'ۀ' -> sb.append('ه')
                '\u200c', '\u200d', ' ', '\t', '\n' -> Unit
                in '\u064b'..'\u065f' -> Unit
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun canBuildFromLetters(word: String, letters: List<String>): Boolean {
        val counts = HashMap<Char, Int>()
        for (raw in letters) {
            val norm = normalizePersian(raw)
            if (norm.isNotEmpty()) {
                val c = norm[0]
                counts[c] = (counts[c] ?: 0) + 1
            }
        }
        for (ch in normalizePersian(word)) {
            val left = counts[ch] ?: 0
            if (left <= 0) return false
            counts[ch] = left - 1
        }
        return true
    }

    fun <T> shuffleDeterministic(items: List<T>, seed: Long): List<T> {
        val copy = items.toMutableList()
        val rng = Random(seed)
        for (i in copy.lastIndex downTo 1) {
            val j = rng.nextInt(i + 1)
            val tmp = copy[i]
            copy[i] = copy[j]
            copy[j] = tmp
        }
        return copy
    }
}
