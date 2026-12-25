package ir.hoorivazheh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ir.hoorivazheh.audio.SoundEffects
import ir.hoorivazheh.data.Chapters
import ir.hoorivazheh.data.CompletionSummary
import ir.hoorivazheh.data.CrosswordGenerator
import ir.hoorivazheh.data.GameConstants
import ir.hoorivazheh.data.GamePreferences
import ir.hoorivazheh.data.LevelProgressEntry
import ir.hoorivazheh.data.PersistedGameState
import ir.hoorivazheh.data.Screen
import ir.hoorivazheh.ui.screens.ChaptersScreen
import ir.hoorivazheh.ui.screens.CompletionScreen
import ir.hoorivazheh.ui.screens.GameplayScreen
import ir.hoorivazheh.ui.screens.HelpScreen
import ir.hoorivazheh.ui.screens.HomeScreen
import ir.hoorivazheh.ui.screens.LevelMapScreen
import ir.hoorivazheh.ui.screens.SettingsScreen
import ir.hoorivazheh.ui.screens.WelcomeScreen
import ir.hoorivazheh.ui.theme.HooriVazhehTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = GamePreferences(applicationContext)
        val soundEffects = SoundEffects(applicationContext)

        setContent {
            HooriVazhehTheme {
                var state by remember { mutableStateOf(prefs.load()) }
                // Always display Welcome greeting ("سلام حوری خوش اومدی") on every fresh launch
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Welcome) }

                LaunchedEffect(state) {
                    prefs.save(state)
                }

                fun handleBack() {
                    when (val s = currentScreen) {
                        is Screen.Welcome -> finish()
                        is Screen.Home -> finish()
                        is Screen.Chapters -> currentScreen = Screen.Home
                        is Screen.LevelMap -> currentScreen = if (s.returnToHome) Screen.Home else Screen.Chapters
                        is Screen.Gameplay -> {
                            currentScreen = if (s.returnToMapChapterId != null) {
                                Screen.LevelMap(s.returnToMapChapterId)
                            } else {
                                Screen.Home
                            }
                        }
                        is Screen.Completion -> {
                            val nextChapterId = Chapters.forLevel(s.summary.nextLevelNumber).id
                            currentScreen = Screen.LevelMap(nextChapterId)
                        }
                        is Screen.Help -> currentScreen = if (s.returnToSettings) Screen.Settings else Screen.Home
                        is Screen.Settings -> currentScreen = Screen.Home
                    }
                }

                BackHandler(enabled = currentScreen !is Screen.Welcome && currentScreen !is Screen.Home) {
                    handleBack()
                }

                when (val s = currentScreen) {
                    is Screen.Welcome -> {
                        WelcomeScreen(
                            reducedMotion = state.settings.reducedMotion,
                            onToggleReducedMotion = {
                                soundEffects.playButtonTap(state.settings.sound)
                                state = state.copy(
                                    settings = state.settings.copy(reducedMotion = !state.settings.reducedMotion)
                                )
                            },
                            onStart = {
                                soundEffects.playButtonTap(state.settings.sound)
                                currentScreen = Screen.Home
                            },
                        )
                    }

                    is Screen.Home -> {
                        val chapter = Chapters.forLevel(state.currentLevel)
                        val completedInChapter = (chapter.startLevel..chapter.endLevel).count { it in state.completedLevels }
                        HomeScreen(
                            coins = state.coins,
                            currentLevel = state.currentLevel,
                            chapter = chapter,
                            completedInChapter = completedInChapter,
                            hasStarted = state.completedLevels.isNotEmpty() || state.activeProgress.isNotEmpty(),
                            onPlay = {
                                soundEffects.playButtonTap(state.settings.sound)
                                currentScreen = Screen.Gameplay(state.currentLevel)
                            },
                            onOpenChapters = {
                                soundEffects.playButtonTap(state.settings.sound)
                                currentScreen = Screen.Chapters
                            },
                            onOpenHelp = {
                                soundEffects.playButtonTap(state.settings.sound)
                                currentScreen = Screen.Help(returnToSettings = false)
                            },
                            onOpenSettings = {
                                soundEffects.playButtonTap(state.settings.sound)
                                currentScreen = Screen.Settings
                            },
                            onOpenCurrentChapterMap = {
                                soundEffects.playButtonTap(state.settings.sound)
                                currentScreen = Screen.LevelMap(chapter.id, returnToHome = true)
                            },
                        )
                    }

                    is Screen.Chapters -> {
                        ChaptersScreen(
                            coins = state.coins,
                            currentLevel = state.currentLevel,
                            completedLevels = state.completedLevels,
                            onBack = {
                                soundEffects.playButtonTap(state.settings.sound)
                                currentScreen = Screen.Home
                            },
                            onSelectChapter = { chapterId ->
                                soundEffects.playButtonTap(state.settings.sound)
                                currentScreen = Screen.LevelMap(chapterId, returnToHome = false)
                            },
                        )
                    }

                    is Screen.LevelMap -> {
                        val chapter = Chapters.byId(s.chapterId)
                        LevelMapScreen(
                            chapter = chapter,
                            coins = state.coins,
                            currentLevel = state.currentLevel,
                            completedLevels = state.completedLevels,
                            onBack = {
                                soundEffects.playButtonTap(state.settings.sound)
                                handleBack()
                            },
                            onSelectLevel = { lvl ->
                                soundEffects.playButtonTap(state.settings.sound)
                                currentScreen = Screen.Gameplay(lvl, returnToMapChapterId = chapter.id)
                            },
                        )
                    }

                    is Screen.Gameplay -> {
                        val puzzle = remember(s.levelNumber) { CrosswordGenerator.getPuzzle(s.levelNumber) }
                        val chapter = Chapters.forLevel(s.levelNumber)
                        val progress = state.activeProgress[s.levelNumber] ?: LevelProgressEntry()

                        GameplayScreen(
                            puzzle = puzzle,
                            chapter = chapter,
                            coins = state.coins,
                            progress = progress,
                            soundEnabled = state.settings.sound,
                            vibrationEnabled = state.settings.vibration,
                            soundEffects = soundEffects,
                            onBack = {
                                soundEffects.playButtonTap(state.settings.sound)
                                handleBack()
                            },
                            onSpendCoins = { amount ->
                                if (state.coins < amount) {
                                    false
                                } else {
                                    state = state.copy(coins = state.coins - amount)
                                    true
                                }
                            },
                            onEarnBonusCoins = { amount ->
                                state = state.copy(coins = state.coins + amount)
                            },
                            onUpdateProgress = { next ->
                                val nextMap = state.activeProgress.toMutableMap()
                                nextMap[s.levelNumber] = next
                                state = state.copy(activeProgress = nextMap)
                            },
                            onLevelSolved = {
                                val isFirst = s.levelNumber !in state.completedLevels
                                val earned = if (isFirst) GameConstants.LEVEL_REWARD_COINS else 0
                                val isChapterEnd = s.levelNumber % Chapters.LEVELS_PER_CHAPTER == 0
                                val chapterBonus = if (isFirst && isChapterEnd) GameConstants.CHAPTER_BONUS_COINS else 0
                                val nextLevel = (s.levelNumber + 1).coerceAtMost(Chapters.TOTAL_LEVELS)

                                soundEffects.playLevelComplete(state.settings.sound)
                                soundEffects.vibrate(40, state.settings.vibration)

                                val nextCompleted = if (isFirst) state.completedLevels + s.levelNumber else state.completedLevels
                                val nextActive = state.activeProgress.toMutableMap().apply { remove(s.levelNumber) }

                                state = state.copy(
                                    coins = state.coins + earned + chapterBonus,
                                    currentLevel = maxOf(state.currentLevel, nextLevel),
                                    completedLevels = nextCompleted,
                                    activeProgress = nextActive,
                                )

                                currentScreen = Screen.Completion(
                                    CompletionSummary(
                                        levelNumber = s.levelNumber,
                                        chapterId = chapter.id,
                                        chapterTitle = chapter.title,
                                        coinsEarned = earned,
                                        chapterBonus = chapterBonus,
                                        isFirstCompletion = isFirst,
                                        chapterCompleted = isFirst && isChapterEnd,
                                        nextLevelNumber = nextLevel,
                                    )
                                )
                            },
                        )
                    }

                    is Screen.Completion -> {
                        CompletionScreen(
                            summary = s.summary,
                            onNextLevel = {
                                soundEffects.playButtonTap(state.settings.sound)
                                val nextChapterId = Chapters.forLevel(s.summary.nextLevelNumber).id
                                currentScreen = Screen.Gameplay(
                                    levelNumber = s.summary.nextLevelNumber,
                                    returnToMapChapterId = nextChapterId,
                                )
                            },
                            onBackToMap = {
                                soundEffects.playButtonTap(state.settings.sound)
                                val nextChapterId = Chapters.forLevel(s.summary.nextLevelNumber).id
                                currentScreen = Screen.LevelMap(nextChapterId)
                            },
                        )
                    }

                    is Screen.Help -> {
                        HelpScreen(
                            onBack = {
                                soundEffects.playButtonTap(state.settings.sound)
                                handleBack()
                            },
                        )
                    }

                    is Screen.Settings -> {
                        SettingsScreen(
                            settings = state.settings,
                            onBack = {
                                soundEffects.playButtonTap(state.settings.sound)
                                currentScreen = Screen.Home
                            },
                            onToggleSound = {
                                val nextSound = !state.settings.sound
                                state = state.copy(settings = state.settings.copy(sound = nextSound))
                                if (nextSound) soundEffects.playButtonTap(true)
                            },
                            onToggleVibration = {
                                val nextVib = !state.settings.vibration
                                soundEffects.playButtonTap(state.settings.sound)
                                state = state.copy(settings = state.settings.copy(vibration = nextVib))
                                if (nextVib) soundEffects.vibrate(20, true)
                            },
                            onToggleReducedMotion = {
                                soundEffects.playButtonTap(state.settings.sound)
                                state = state.copy(
                                    settings = state.settings.copy(reducedMotion = !state.settings.reducedMotion)
                                )
                            },
                            onOpenHelp = {
                                soundEffects.playButtonTap(state.settings.sound)
                                currentScreen = Screen.Help(returnToSettings = true)
                            },
                            onResetAll = {
                                soundEffects.playButtonTap(state.settings.sound)
                                prefs.reset()
                                state = PersistedGameState()
                                currentScreen = Screen.Welcome
                            },
                        )
                    }
                }
            }
        }
    }
}
