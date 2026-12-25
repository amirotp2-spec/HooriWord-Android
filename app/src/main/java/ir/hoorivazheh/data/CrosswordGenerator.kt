package ir.hoorivazheh.data

import kotlin.random.Random

enum class WordDirection { H, V }

data class PlacedWord(
    val word: String,
    val row: Int,
    val col: Int,
    val dir: WordDirection,
)

data class GridCellData(
    val row: Int,
    val col: Int,
    val letter: String,
    val wordIndices: List<Int>,
)

data class LevelPuzzle(
    val levelNumber: Int,
    val letters: List<String>,
    val words: List<PlacedWord>,
    val bonusWords: List<String>,
    val rows: Int,
    val cols: Int,
    val cellMap: Map<String, GridCellData>,
) {
    val allCellKeys: List<String> get() = cellMap.keys.toList()
}

object CrosswordGenerator {
    private val cache = HashMap<Int, LevelPuzzle>()

    fun cellKey(row: Int, col: Int): String = "$row,$col"

    fun getPuzzle(levelNumber: Int): LevelPuzzle {
        val safeLevel = levelNumber.coerceIn(1, Chapters.TOTAL_LEVELS)
        cache[safeLevel]?.let { return it }

        // Level 1 matches the exact Stitch Gameplay HTML design: بار, ران, ناب
        if (safeLevel == 1) {
            val puzzle = finalize(
                levelNumber = 1,
                letters = listOf("ر", "ا", "ن", "ب"),
                placedWords = listOf(
                    PlacedWord("بار", 0, 0, WordDirection.H),
                    PlacedWord("ران", 0, 2, WordDirection.V),
                    PlacedWord("ناب", 2, 2, WordDirection.H),
                ),
                bonusWords = listOf("ابر", "نار", "بان", "بر", "نر", "اب"),
            )
            cache[1] = puzzle
            return puzzle
        }

        val packs = WordBank.verifiedPacks
        val packIndex = (safeLevel - 1) % packs.size
        val cycle = (safeLevel - 1) / packs.size
        val pack = packs[packIndex]

        val shuffledLetters = PersianUtils.shuffleDeterministic(
            pack.letters,
            safeLevel * 7919L + cycle * 31L,
        )

        val placed = buildLayout(pack.words, safeLevel * 3571L + 17L)
        val safePlaced = if (placed.size >= 2) {
            placed
        } else {
            pack.words.take(3).mapIndexed { idx, word -> PlacedWord(word, idx * 2, 0, WordDirection.H) }
        }

        val placedSet = safePlaced.map { it.word }.toSet()
        val extraFromPack = pack.words.filter { it !in placedSet }
        val bonus = (pack.bonusWords + extraFromPack).distinct()

        val puzzle = finalize(safeLevel, shuffledLetters, safePlaced, bonus)
        cache[safeLevel] = puzzle
        return puzzle
    }

    private fun buildLayout(words: List<String>, seed: Long): List<PlacedWord> {
        val rng = Random(seed)
        val sorted = words.sortedByDescending { it.length }
        if (sorted.isEmpty()) return emptyList()

        val grid = HashMap<String, Char>()
        val placed = mutableListOf<PlacedWord>()

        fun place(word: String, row: Int, col: Int, dir: WordDirection) {
            for (i in word.indices) {
                val r = if (dir == WordDirection.H) row else row + i
                val c = if (dir == WordDirection.H) col + i else col
                grid[cellKey(r, c)] = word[i]
            }
            placed.add(PlacedWord(word, row, col, dir))
        }

        fun canPlace(word: String, row: Int, col: Int, dir: WordDirection): Boolean {
            val beforeR = if (dir == WordDirection.H) row else row - 1
            val beforeC = if (dir == WordDirection.H) col - 1 else col
            val afterR = if (dir == WordDirection.H) row else row + word.length
            val afterC = if (dir == WordDirection.H) col + word.length else col
            if (grid.containsKey(cellKey(beforeR, beforeC)) || grid.containsKey(cellKey(afterR, afterC))) {
                return false
            }

            var intersections = 0
            for (i in word.indices) {
                val r = if (dir == WordDirection.H) row else row + i
                val c = if (dir == WordDirection.H) col + i else col
                val existing = grid[cellKey(r, c)]
                if (existing != null) {
                    if (existing != word[i]) return false
                    intersections++
                } else {
                    val side1 = if (dir == WordDirection.H) cellKey(r - 1, c) else cellKey(r, c - 1)
                    val side2 = if (dir == WordDirection.H) cellKey(r + 1, c) else cellKey(r, c + 1)
                    if (grid.containsKey(side1) || grid.containsKey(side2)) return false
                }
            }
            return intersections > 0
        }

        val firstDir = if (rng.nextDouble() > 0.35) WordDirection.H else WordDirection.V
        place(sorted[0], 0, 0, firstDir)

        for (word in sorted.drop(1)) {
            var bestRow = 0
            var bestCol = 0
            var bestDir = WordDirection.H
            var bestScore = -1.0

            for (p in placed) {
                val tryDir = if (p.dir == WordDirection.H) WordDirection.V else WordDirection.H
                for (pi in p.word.indices) {
                    for (wi in word.indices) {
                        if (p.word[pi] != word[wi]) continue
                        val intR = if (p.dir == WordDirection.H) p.row else p.row + pi
                        val intC = if (p.dir == WordDirection.H) p.col + pi else p.col
                        val startR = if (tryDir == WordDirection.H) intR else intR - wi
                        val startC = if (tryDir == WordDirection.H) intC - wi else intC

                        if (canPlace(word, startR, startC, tryDir)) {
                            val score = rng.nextDouble() * 10.0
                            if (score > bestScore) {
                                bestScore = score
                                bestRow = startR
                                bestCol = startC
                                bestDir = tryDir
                            }
                        }
                    }
                }
            }

            if (bestScore >= 0.0) {
                place(word, bestRow, bestCol, bestDir)
            }
        }

        return placed
    }

    private fun finalize(
        levelNumber: Int,
        letters: List<String>,
        placedWords: List<PlacedWord>,
        bonusWords: List<String>,
    ): LevelPuzzle {
        var minR = Int.MAX_VALUE
        var minC = Int.MAX_VALUE
        var maxR = Int.MIN_VALUE
        var maxC = Int.MIN_VALUE

        for (pw in placedWords) {
            for (i in pw.word.indices) {
                val r = if (pw.dir == WordDirection.H) pw.row else pw.row + i
                val c = if (pw.dir == WordDirection.H) pw.col + i else pw.col
                if (r < minR) minR = r
                if (c < minC) minC = c
                if (r > maxR) maxR = r
                if (c > maxC) maxC = c
            }
        }

        val normalizedWords = placedWords.map { it.copy(row = it.row - minR, col = it.col - minC) }
        val rows = maxR - minR + 1
        val cols = maxC - minC + 1
        val cells = LinkedHashMap<String, GridCellData>()

        normalizedWords.forEachIndexed { wordIdx, pw ->
            for (i in pw.word.indices) {
                val r = if (pw.dir == WordDirection.H) pw.row else pw.row + i
                val c = if (pw.dir == WordDirection.H) pw.col + i else pw.col
                val key = cellKey(r, c)
                val existing = cells[key]
                if (existing == null) {
                    cells[key] = GridCellData(r, c, pw.word[i].toString(), listOf(wordIdx))
                } else {
                    cells[key] = existing.copy(wordIndices = existing.wordIndices + wordIdx)
                }
            }
        }

        return LevelPuzzle(
            levelNumber = levelNumber,
            letters = letters,
            words = normalizedWords,
            bonusWords = bonusWords,
            rows = rows,
            cols = cols,
            cellMap = cells,
        )
    }
}
