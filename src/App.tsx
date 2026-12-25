import { useCallback, useEffect, useMemo, useState } from 'react';
import { getChapterById, getChapterForLevel, LEVELS_PER_CHAPTER, TOTAL_LEVELS } from './data/chapters';
import { getPuzzleForLevel } from './data/puzzles';
import {
  CHAPTER_BONUS_COINS,
  CompletionSummary,
  createDefaultState,
  GameSettings,
  LEVEL_REWARD_COINS,
  LevelProgressEntry,
  loadGameState,
  PersistedGameState,
  saveGameState,
  ScreenId,
} from './state/gameState';
import { playButtonTap, playLevelComplete, triggerHaptic } from './utils/sound';
import { WelcomeScreen } from './screens/WelcomeScreen';
import { HomeScreen } from './screens/HomeScreen';
import { ChaptersScreen } from './screens/ChaptersScreen';
import { LevelMapScreen } from './screens/LevelMapScreen';
import { GameplayScreen } from './screens/GameplayScreen';
import { CompletionScreen } from './screens/CompletionScreen';
import { HelpScreen } from './screens/HelpScreen';
import { SettingsScreen } from './screens/SettingsScreen';

const EMPTY_PROGRESS: LevelProgressEntry = {
  foundWords: [],
  revealedCells: [],
  bonusWordsFound: [],
};

export default function App() {
  const [gameState, setGameState] = useState<PersistedGameState>(() => loadGameState());
  const [screen, setScreen] = useState<ScreenId>(() =>
    loadGameState().hasSeenWelcome ? 'home' : 'welcome',
  );
  const [backTarget, setBackTarget] = useState<ScreenId>('home');
  const [selectedChapterId, setSelectedChapterId] = useState<number>(() =>
    getChapterForLevel(loadGameState().currentLevel).id,
  );
  const [activeLevel, setActiveLevel] = useState<number>(() => loadGameState().currentLevel);
  const [completionSummary, setCompletionSummary] = useState<CompletionSummary | null>(null);

  // Persist every state change to localStorage
  useEffect(() => {
    saveGameState(gameState);
  }, [gameState]);

  // Apply reduced motion class globally on <html>
  useEffect(() => {
    const root = document.documentElement;
    if (gameState.settings.reducedMotion) {
      root.classList.add('reduce-motion');
    } else {
      root.classList.remove('reduce-motion');
    }
  }, [gameState.settings.reducedMotion]);

  const completedSet = useMemo(() => new Set(gameState.completedLevels), [gameState.completedLevels]);
  const currentChapter = useMemo(() => getChapterForLevel(gameState.currentLevel), [gameState.currentLevel]);

  const completedInCurrentChapter = useMemo(() => {
    let count = 0;
    for (let lvl = currentChapter.startLevel; lvl <= currentChapter.endLevel; lvl++) {
      if (completedSet.has(lvl)) count++;
    }
    return count;
  }, [currentChapter, completedSet]);

  const navigate = useCallback(
    (next: ScreenId, rememberBack?: ScreenId) => {
      playButtonTap(gameState.settings.sound);
      if (rememberBack) setBackTarget(rememberBack);
      setScreen(next);
    },
    [gameState.settings.sound],
  );

  const handleToggleSetting = useCallback(
    (key: keyof GameSettings) => {
      setGameState((prev) => {
        const nextValue = !prev.settings[key];
        if (key === 'sound' && nextValue) {
          playButtonTap(true);
        } else if (prev.settings.sound) {
          playButtonTap(true);
        }
        return {
          ...prev,
          settings: {
            ...prev.settings,
            [key]: nextValue,
          },
        };
      });
    },
    [],
  );

  const handleStartFromWelcome = useCallback(() => {
    playButtonTap(gameState.settings.sound);
    setGameState((prev) => ({ ...prev, hasSeenWelcome: true }));
    setScreen('home');
  }, [gameState.settings.sound]);

  const handleOpenLevel = useCallback(
    (levelNumber: number, returnTo: ScreenId) => {
      playButtonTap(gameState.settings.sound);
      const clamped = Math.max(1, Math.min(TOTAL_LEVELS, levelNumber));
      setActiveLevel(clamped);
      setSelectedChapterId(getChapterForLevel(clamped).id);
      setBackTarget(returnTo);
      setScreen('gameplay');
    },
    [gameState.settings.sound],
  );

  const handleSpendCoins = useCallback(
    (amount: number): boolean => {
      if (gameState.coins < amount) return false;
      setGameState((prev) => {
        if (prev.coins < amount) return prev;
        return { ...prev, coins: prev.coins - amount };
      });
      return true;
    },
    [gameState.coins],
  );

  const handleEarnBonusCoins = useCallback((amount: number) => {
    setGameState((prev) => ({ ...prev, coins: prev.coins + amount }));
  }, []);

  const handleUpdateProgress = useCallback(
    (next: LevelProgressEntry) => {
      setGameState((prev) => ({
        ...prev,
        activeProgress: {
          ...prev.activeProgress,
          [activeLevel]: next,
        },
      }));
    },
    [activeLevel],
  );

  const handleLevelSolved = useCallback(() => {
    const chapter = getChapterForLevel(activeLevel);
    const isFirstCompletion = !completedSet.has(activeLevel);
    const coinsEarned = isFirstCompletion ? LEVEL_REWARD_COINS : 0;
    const isLastInChapter = activeLevel % LEVELS_PER_CHAPTER === 0;
    const chapterCompleted = isFirstCompletion && isLastInChapter;
    const chapterBonus = chapterCompleted ? CHAPTER_BONUS_COINS : 0;
    const nextLevelNumber = Math.min(TOTAL_LEVELS, activeLevel + 1);

    playLevelComplete(gameState.settings.sound);
    triggerHaptic([25, 40, 25], gameState.settings.vibration);

    setGameState((prev) => {
      const nextCompleted = isFirstCompletion
        ? Array.from(new Set([...prev.completedLevels, activeLevel]))
        : prev.completedLevels;
      const nextActiveProgress = { ...prev.activeProgress };
      delete nextActiveProgress[activeLevel];

      return {
        ...prev,
        coins: prev.coins + coinsEarned + chapterBonus,
        currentLevel: Math.max(prev.currentLevel, nextLevelNumber),
        completedLevels: nextCompleted,
        activeProgress: nextActiveProgress,
      };
    });

    setCompletionSummary({
      levelNumber: activeLevel,
      chapterId: chapter.id,
      chapterTitle: chapter.title,
      coinsEarned,
      chapterBonus,
      isFirstCompletion,
      chapterCompleted,
      nextLevelNumber,
    });
    setScreen('completion');
  }, [activeLevel, completedSet, gameState.settings.sound, gameState.settings.vibration]);

  const handleResetAll = useCallback(() => {
    playButtonTap(gameState.settings.sound);
    const fresh = createDefaultState();
    setGameState(fresh);
    setActiveLevel(1);
    setSelectedChapterId(1);
    setCompletionSummary(null);
    setScreen('welcome');
  }, [gameState.settings.sound]);

  const activePuzzle = useMemo(() => getPuzzleForLevel(activeLevel), [activeLevel]);
  const activeChapter = useMemo(() => getChapterForLevel(activeLevel), [activeLevel]);
  const mapChapter = useMemo(() => getChapterById(selectedChapterId), [selectedChapterId]);
  const activeLevelProgress = gameState.activeProgress[activeLevel] ?? EMPTY_PROGRESS;

  if (screen === 'welcome') {
    return (
      <WelcomeScreen
        reducedMotion={gameState.settings.reducedMotion}
        onToggleReducedMotion={() => handleToggleSetting('reducedMotion')}
        onStart={handleStartFromWelcome}
      />
    );
  }

  if (screen === 'home') {
    return (
      <HomeScreen
        coins={gameState.coins}
        currentLevel={gameState.currentLevel}
        chapter={currentChapter}
        completedInChapter={completedInCurrentChapter}
        hasStarted={
          gameState.completedLevels.length > 0 ||
          Object.keys(gameState.activeProgress).length > 0
        }
        onPlay={() => handleOpenLevel(gameState.currentLevel, 'home')}
        onOpenChapters={() => navigate('chapters', 'home')}
        onOpenHelp={() => navigate('help', 'home')}
        onOpenSettings={() => navigate('settings', 'home')}
        onOpenCurrentChapterMap={() => {
          setSelectedChapterId(currentChapter.id);
          navigate('levelMap', 'home');
        }}
      />
    );
  }

  if (screen === 'chapters') {
    return (
      <ChaptersScreen
        coins={gameState.coins}
        currentLevel={gameState.currentLevel}
        completedLevels={completedSet}
        onBack={() => navigate('home')}
        onSelectChapter={(chapterId) => {
          setSelectedChapterId(chapterId);
          navigate('levelMap', 'chapters');
        }}
      />
    );
  }

  if (screen === 'levelMap') {
    return (
      <LevelMapScreen
        chapter={mapChapter}
        coins={gameState.coins}
        currentLevel={gameState.currentLevel}
        completedLevels={completedSet}
        onBack={() => navigate(backTarget === 'home' ? 'home' : 'chapters')}
        onSelectLevel={(lvl) => handleOpenLevel(lvl, 'levelMap')}
      />
    );
  }

  if (screen === 'gameplay') {
    return (
      <GameplayScreen
        puzzle={activePuzzle}
        chapter={activeChapter}
        coins={gameState.coins}
        progress={activeLevelProgress}
        soundEnabled={gameState.settings.sound}
        vibrationEnabled={gameState.settings.vibration}
        onBack={() => navigate(backTarget === 'levelMap' ? 'levelMap' : 'home')}
        onSpendCoins={handleSpendCoins}
        onEarnBonusCoins={handleEarnBonusCoins}
        onUpdateProgress={handleUpdateProgress}
        onLevelSolved={handleLevelSolved}
      />
    );
  }

  if (screen === 'completion' && completionSummary) {
    return (
      <CompletionScreen
        summary={completionSummary}
        onNextLevel={() => handleOpenLevel(completionSummary.nextLevelNumber, 'levelMap')}
        onBackToMap={() => {
          setSelectedChapterId(getChapterForLevel(completionSummary.nextLevelNumber).id);
          navigate('levelMap', 'chapters');
        }}
      />
    );
  }

  if (screen === 'help') {
    return <HelpScreen onBack={() => navigate(backTarget)} />;
  }

  return (
    <SettingsScreen
      settings={gameState.settings}
      onBack={() => navigate('home')}
      onToggleSetting={handleToggleSetting}
      onOpenHelp={() => navigate('help', 'settings')}
      onResetAll={handleResetAll}
    />
  );
}
