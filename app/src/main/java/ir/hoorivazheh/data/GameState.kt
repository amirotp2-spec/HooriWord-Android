package ir.hoorivazheh.data

sealed class Screen {
    data object Welcome : Screen()
    data object Home : Screen()
    data object Chapters : Screen()
    data class LevelMap(val chapterId: Int, val returnToHome: Boolean = false) : Screen()
    data class Gameplay(val levelNumber: Int, val returnToMapChapterId: Int? = null) : Screen()
    data class Completion(val summary: CompletionSummary) : Screen()
    data class Help(val returnToSettings: Boolean = false) : Screen()
    data object Settings : Screen()
}

data class GameSettings(
    val sound: Boolean = true,
    val vibration: Boolean = true,
    val reducedMotion: Boolean = false,
)

data class LevelProgressEntry(
    val foundWords: Set<String> = emptySet(),
    val revealedCells: Set<String> = emptySet(),
    val bonusWordsFound: Set<String> = emptySet(),
)

data class PersistedGameState(
    val coins: Int = GameConstants.INITIAL_COINS,
    val currentLevel: Int = 1,
    val completedLevels: Set<Int> = emptySet(),
    val activeProgress: Map<Int, LevelProgressEntry> = emptyMap(),
    val settings: GameSettings = GameSettings(),
)

data class CompletionSummary(
    val levelNumber: Int,
    val chapterId: Int,
    val chapterTitle: String,
    val coinsEarned: Int,
    val chapterBonus: Int,
    val isFirstCompletion: Boolean,
    val chapterCompleted: Boolean,
    val nextLevelNumber: Int,
)

object GameConstants {
    const val INITIAL_COINS = 120
    const val LEVEL_REWARD_COINS = 10
    const val CHAPTER_BONUS_COINS = 50
    const val BONUS_WORD_COINS = 2
    const val HINT_LETTER_COST = 20
    const val HINT_WORD_COST = 60
}
