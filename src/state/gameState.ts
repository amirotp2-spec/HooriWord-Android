export type ScreenId =
  | 'welcome'
  | 'home'
  | 'chapters'
  | 'levelMap'
  | 'gameplay'
  | 'completion'
  | 'help'
  | 'settings';

export interface GameSettings {
  sound: boolean;
  vibration: boolean;
  reducedMotion: boolean;
}

export interface LevelProgressEntry {
  foundWords: string[];
  revealedCells: string[]; // keys "row,col"
  bonusWordsFound: string[];
}

export interface PersistedGameState {
  version: 1;
  hasSeenWelcome: boolean;
  coins: number;
  currentLevel: number; // highest unlocked level (1..5000)
  completedLevels: number[];
  activeProgress: Record<number, LevelProgressEntry>;
  settings: GameSettings;
}

export interface CompletionSummary {
  levelNumber: number;
  chapterId: number;
  chapterTitle: string;
  coinsEarned: number;
  chapterBonus: number;
  isFirstCompletion: boolean;
  chapterCompleted: boolean;
  nextLevelNumber: number;
}

export const INITIAL_COINS = 120;
export const LEVEL_REWARD_COINS = 10;
export const CHAPTER_BONUS_COINS = 50;
export const BONUS_WORD_COINS = 2;
export const HINT_LETTER_COST = 20;
export const HINT_WORD_COST = 60;

export const STORAGE_KEY = 'hoorivazheh_state_v1';

export function createDefaultState(): PersistedGameState {
  return {
    version: 1,
    hasSeenWelcome: false,
    coins: INITIAL_COINS,
    currentLevel: 1,
    completedLevels: [],
    activeProgress: {},
    settings: {
      sound: true,
      vibration: true,
      reducedMotion: false,
    },
  };
}

export function loadGameState(): PersistedGameState {
  if (typeof window === 'undefined') return createDefaultState();
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return createDefaultState();
    const parsed = JSON.parse(raw) as Partial<PersistedGameState>;
    const defaults = createDefaultState();
    return {
      version: 1,
      hasSeenWelcome: Boolean(parsed.hasSeenWelcome),
      coins: typeof parsed.coins === 'number' && parsed.coins >= 0 ? Math.floor(parsed.coins) : defaults.coins,
      currentLevel:
        typeof parsed.currentLevel === 'number' && parsed.currentLevel >= 1 && parsed.currentLevel <= 5000
          ? Math.floor(parsed.currentLevel)
          : defaults.currentLevel,
      completedLevels: Array.isArray(parsed.completedLevels)
        ? Array.from(new Set(parsed.completedLevels.filter((n) => typeof n === 'number' && n >= 1 && n <= 5000)))
        : [],
      activeProgress:
        parsed.activeProgress && typeof parsed.activeProgress === 'object' ? parsed.activeProgress : {},
      settings: {
        sound: parsed.settings?.sound ?? defaults.settings.sound,
        vibration: parsed.settings?.vibration ?? defaults.settings.vibration,
        reducedMotion: parsed.settings?.reducedMotion ?? defaults.settings.reducedMotion,
      },
    };
  } catch {
    return createDefaultState();
  }
}

export function saveGameState(state: PersistedGameState): void {
  if (typeof window === 'undefined') return;
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // Ignore storage quota or private browsing errors
  }
}
