import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { ChapterInfo } from '../data/chapters';
import { LevelPuzzle } from '../data/puzzles';
import {
  BONUS_WORD_COINS,
  HINT_LETTER_COST,
  HINT_WORD_COST,
  LevelProgressEntry,
} from '../state/gameState';
import { normalizePersian, shuffleArray, toPersianDigits } from '../utils/persian';
import {
  playAlreadyFound,
  playBonusWord,
  playButtonTap,
  playHintReveal,
  playShuffle,
  playTileSelect,
  playWordError,
  playWordSuccess,
  triggerHaptic,
} from '../utils/sound';
import { HintSheet } from '../components/HintSheet';
import { CoinBadge, Icon, IconButton, StarFieldBackdrop } from '../components/SharedUI';

interface GameplayScreenProps {
  puzzle: LevelPuzzle;
  chapter: ChapterInfo;
  coins: number;
  progress: LevelProgressEntry;
  soundEnabled: boolean;
  vibrationEnabled: boolean;
  onBack: () => void;
  onSpendCoins: (amount: number) => boolean;
  onEarnBonusCoins: (amount: number) => void;
  onUpdateProgress: (next: LevelProgressEntry) => void;
  onLevelSolved: () => void;
}

interface ToastMessage {
  id: number;
  text: string;
  tone: 'primary' | 'tertiary' | 'error';
}

const WHEEL_SIZE = 256;
const WHEEL_CENTER = WHEEL_SIZE / 2;

export function GameplayScreen({
  puzzle,
  chapter,
  coins,
  progress,
  soundEnabled,
  vibrationEnabled,
  onBack,
  onSpendCoins,
  onEarnBonusCoins,
  onUpdateProgress,
  onLevelSolved,
}: GameplayScreenProps) {
  const [wheelLetters, setWheelLetters] = useState<string[]>(() => puzzle.letters);
  const [selectedIndices, setSelectedIndices] = useState<number[]>([]);
  const [pointerPos, setPointerPos] = useState<{ x: number; y: number } | null>(null);
  const [isDragging, setIsDragging] = useState(false);
  const [hintOpen, setHintOpen] = useState(false);
  const [shakePreview, setShakePreview] = useState(false);
  const [toast, setToast] = useState<ToastMessage | null>(null);
  const [recentlyRevealed, setRecentlyRevealed] = useState<Set<string>>(new Set());

  const wheelRef = useRef<HTMLDivElement | null>(null);
  const selectedIndicesRef = useRef<number[]>([]);
  const draggedEnoughRef = useRef(false);
  const toastIdRef = useRef(0);
  const completeTriggeredRef = useRef(false);

  const updateSelected = useCallback((next: number[] | ((prev: number[]) => number[])) => {
    setSelectedIndices((prev) => {
      const resolved = typeof next === 'function' ? next(prev) : next;
      selectedIndicesRef.current = resolved;
      return resolved;
    });
  }, []);

  // Sync wheel when level changes
  useEffect(() => {
    setWheelLetters(puzzle.letters);
    updateSelected([]);
    setPointerPos(null);
    setIsDragging(false);
    setHintOpen(false);
    setRecentlyRevealed(new Set());
    completeTriggeredRef.current = false;
  }, [puzzle.levelNumber, puzzle.letters, updateSelected]);

  const foundSet = useMemo(() => new Set(progress.foundWords), [progress.foundWords]);
  const revealedCellSet = useMemo(() => new Set(progress.revealedCells), [progress.revealedCells]);
  const bonusFoundSet = useMemo(() => new Set(progress.bonusWordsFound), [progress.bonusWordsFound]);

  const showToast = useCallback((text: string, tone: ToastMessage['tone']) => {
    const id = ++toastIdRef.current;
    setToast({ id, text, tone });
    window.setTimeout(() => {
      setToast((curr) => (curr && curr.id === id ? null : curr));
    }, 1900);
  }, []);

  // Calculate wheel tile positions evenly around circle (starting at top = -90deg)
  const tileRadius = wheelLetters.length >= 6 ? 88 : 84;
  const tileSize = wheelLetters.length >= 6 ? 56 : 64;

  const tilePositions = useMemo(() => {
    const count = wheelLetters.length;
    return wheelLetters.map((_, i) => {
      const angle = (-Math.PI / 2) + (i * 2 * Math.PI) / count;
      return {
        x: WHEEL_CENTER + Math.cos(angle) * tileRadius,
        y: WHEEL_CENTER + Math.sin(angle) * tileRadius,
      };
    });
  }, [wheelLetters, tileRadius]);

  const currentWord = selectedIndices.map((idx) => wheelLetters[idx]).join('');

  // Determine which cells belong to a word index
  const getWordCellKeys = useCallback(
    (wordIdx: number): string[] => {
      const pw = puzzle.words[wordIdx];
      if (!pw) return [];
      const keys: string[] = [];
      for (let i = 0; i < pw.word.length; i++) {
        const r = pw.dir === 'H' ? pw.row : pw.row + i;
        const c = pw.dir === 'H' ? pw.col + i : pw.col;
        keys.push(`${r},${c}`);
      }
      return keys;
    },
    [puzzle.words],
  );

  // Check if all target words are solved (and trigger completion transition once)
  const checkAndTriggerComplete = useCallback(
    (nextFoundWords: string[]) => {
      if (completeTriggeredRef.current) return;
      if (nextFoundWords.length >= puzzle.words.length) {
        completeTriggeredRef.current = true;
        window.setTimeout(() => {
          onLevelSolved();
        }, 520);
      }
    },
    [puzzle.words.length, onLevelSolved],
  );

  // Auto-mark any word whose cells are all revealed via hints
  const reconcileCompletedWords = useCallback(
    (foundWords: string[], revealedCells: string[]) => {
      const found = new Set(foundWords);
      const revealed = new Set(revealedCells);
      const addedKeys: string[] = [];

      puzzle.words.forEach((pw, idx) => {
        if (found.has(pw.word)) return;
        const keys = getWordCellKeys(idx);
        if (keys.every((k) => revealed.has(k))) {
          found.add(pw.word);
          addedKeys.push(...keys);
        }
      });

      return {
        foundWords: Array.from(found),
        addedKeys,
      };
    },
    [puzzle.words, getWordCellKeys],
  );

  const pulseRevealedCells = useCallback((keys: string[]) => {
    setRecentlyRevealed(new Set(keys));
    window.setTimeout(() => {
      setRecentlyRevealed(new Set());
    }, 520);
  }, []);

  const submitWord = useCallback(
    (rawWord: string) => {
      const normalized = normalizePersian(rawWord);
      updateSelected([]);
      setPointerPos(null);

      if (normalized.length < 2) return;

      const matchedIdx = puzzle.words.findIndex((pw) => normalizePersian(pw.word) === normalized);
      if (matchedIdx !== -1) {
        const matchedWord = puzzle.words[matchedIdx].word;
        if (foundSet.has(matchedWord)) {
          playAlreadyFound(soundEnabled);
          triggerHaptic(15, vibrationEnabled);
          showToast('این کلمه قبلاً پیدا شده', 'tertiary');
          return;
        }

        const keys = getWordCellKeys(matchedIdx);
        const nextRevealed = Array.from(new Set([...progress.revealedCells, ...keys]));
        const nextFound = [...progress.foundWords, matchedWord];
        const reconciled = reconcileCompletedWords(nextFound, nextRevealed);

        playWordSuccess(soundEnabled);
        triggerHaptic([18, 25, 18], vibrationEnabled);
        pulseRevealedCells([...keys, ...reconciled.addedKeys]);
        onUpdateProgress({
          foundWords: reconciled.foundWords,
          revealedCells: nextRevealed,
          bonusWordsFound: progress.bonusWordsFound,
        });
        showToast(`آفرین! «${matchedWord}» ثبت شد`, 'primary');
        checkAndTriggerComplete(reconciled.foundWords);
        return;
      }

      // Check bonus words
      const isBonus = puzzle.bonusWords.some((bw) => normalizePersian(bw) === normalized);
      if (isBonus) {
        if (bonusFoundSet.has(normalized)) {
          playAlreadyFound(soundEnabled);
          showToast('این کلمه اضافی قبلاً ثبت شده', 'tertiary');
          return;
        }
        playBonusWord(soundEnabled);
        triggerHaptic(20, vibrationEnabled);
        onEarnBonusCoins(BONUS_WORD_COINS);
        onUpdateProgress({
          ...progress,
          bonusWordsFound: [...progress.bonusWordsFound, normalized],
        });
        showToast(`کلمه اضافی! +${toPersianDigits(BONUS_WORD_COINS)} سکه`, 'tertiary');
        return;
      }

      // Invalid word
      playWordError(soundEnabled);
      triggerHaptic(35, vibrationEnabled);
      setShakePreview(true);
      window.setTimeout(() => setShakePreview(false), 340);
      showToast('این کلمه در جدول نیست', 'error');
    },
    [
      puzzle.words,
      puzzle.bonusWords,
      foundSet,
      bonusFoundSet,
      progress,
      soundEnabled,
      vibrationEnabled,
      getWordCellKeys,
      reconcileCompletedWords,
      pulseRevealedCells,
      onUpdateProgress,
      onEarnBonusCoins,
      showToast,
      checkAndTriggerComplete,
      updateSelected,
    ],
  );

  // Hit test pointer against wheel tiles
  const getWheelLocalCoords = (clientX: number, clientY: number) => {
    const rect = wheelRef.current?.getBoundingClientRect();
    if (!rect) return null;
    const scaleX = WHEEL_SIZE / rect.width;
    const scaleY = WHEEL_SIZE / rect.height;
    return {
      x: (clientX - rect.left) * scaleX,
      y: (clientY - rect.top) * scaleY,
    };
  };

  const findTileAt = (x: number, y: number): number => {
    const hitRadius = tileSize * 0.58;
    for (let i = 0; i < tilePositions.length; i++) {
      const dx = x - tilePositions[i].x;
      const dy = y - tilePositions[i].y;
      if (dx * dx + dy * dy <= hitRadius * hitRadius) {
        return i;
      }
    }
    return -1;
  };

  const handleWheelPointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    const pt = getWheelLocalCoords(e.clientX, e.clientY);
    if (!pt) return;
    const idx = findTileAt(pt.x, pt.y);
    if (idx === -1) return;

    e.currentTarget.setPointerCapture(e.pointerId);
    setIsDragging(true);
    draggedEnoughRef.current = false;
    setPointerPos(pt);

    const prev = selectedIndicesRef.current;
    if (prev.length === 0) {
      playTileSelect(0, soundEnabled);
      triggerHaptic(10, vibrationEnabled);
      updateSelected([idx]);
    } else if (prev[prev.length - 1] === idx) {
      return;
    } else if (!prev.includes(idx)) {
      playTileSelect(prev.length, soundEnabled);
      triggerHaptic(10, vibrationEnabled);
      updateSelected([...prev, idx]);
    } else {
      playTileSelect(0, soundEnabled);
      triggerHaptic(10, vibrationEnabled);
      updateSelected([idx]);
    }
  };

  const handleWheelPointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (!isDragging) return;
    const pt = getWheelLocalCoords(e.clientX, e.clientY);
    if (!pt) return;
    setPointerPos(pt);

    const idx = findTileAt(pt.x, pt.y);
    if (idx === -1) return;

    const prev = selectedIndicesRef.current;
    if (prev.length >= 2 && prev[prev.length - 2] === idx) {
      draggedEnoughRef.current = true;
      playButtonTap(soundEnabled);
      updateSelected(prev.slice(0, -1));
    } else if (!prev.includes(idx)) {
      draggedEnoughRef.current = true;
      playTileSelect(prev.length, soundEnabled);
      triggerHaptic(10, vibrationEnabled);
      updateSelected([...prev, idx]);
    }
  };

  const handleWheelPointerUp = (e: React.PointerEvent<HTMLDivElement>) => {
    if (!isDragging) return;
    setIsDragging(false);
    setPointerPos(null);
    try {
      e.currentTarget.releasePointerCapture(e.pointerId);
    } catch {
      // Ignore if pointer capture already released
    }
    const latest = selectedIndicesRef.current;
    if (draggedEnoughRef.current && latest.length >= 2) {
      const word = latest.map((i) => wheelLetters[i]).join('');
      submitWord(word);
    }
  };

  const handleShuffle = useCallback(() => {
    playShuffle(soundEnabled);
    triggerHaptic(12, vibrationEnabled);
    updateSelected([]);
    setPointerPos(null);
    setWheelLetters((prev) => {
      const next = shuffleArray(prev);
      if (next.join('') === prev.join('') && prev.length > 1) {
        return [...prev.slice(1), prev[0]];
      }
      return next;
    });
  }, [soundEnabled, vibrationEnabled, updateSelected]);

  const handleClear = useCallback(() => {
    if (selectedIndicesRef.current.length === 0) return;
    playButtonTap(soundEnabled);
    updateSelected((prev) => prev.slice(0, -1));
  }, [soundEnabled, updateSelected]);

  // Keyboard support for desktop convenience
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (hintOpen) return;
      if (e.key === 'Enter' && selectedIndicesRef.current.length >= 2) {
        e.preventDefault();
        const word = selectedIndicesRef.current.map((i) => wheelLetters[i]).join('');
        submitWord(word);
      } else if (e.key === 'Backspace') {
        e.preventDefault();
        handleClear();
      } else if (e.key === ' ') {
        e.preventDefault();
        handleShuffle();
      } else if (e.key.length === 1) {
        const ch = normalizePersian(e.key);
        const matchIdx = wheelLetters.findIndex(
          (l, idx) => normalizePersian(l) === ch && !selectedIndicesRef.current.includes(idx),
        );
        if (matchIdx !== -1) {
          playTileSelect(selectedIndicesRef.current.length, soundEnabled);
          updateSelected((prev) => [...prev, matchIdx]);
        }
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [hintOpen, wheelLetters, submitWord, handleClear, handleShuffle, soundEnabled, updateSelected]);

  // Hint helpers
  const unrevealedCellKeys = useMemo(() => {
    return puzzle.cells
      .map((c) => `${c.row},${c.col}`)
      .filter((key) => !revealedCellSet.has(key));
  }, [puzzle.cells, revealedCellSet]);

  const unsolvedWordIndices = useMemo(() => {
    return puzzle.words
      .map((pw, idx) => (foundSet.has(pw.word) ? -1 : idx))
      .filter((idx) => idx !== -1);
  }, [puzzle.words, foundSet]);

  const handleRevealLetter = () => {
    if (unrevealedCellKeys.length === 0) return;
    if (!onSpendCoins(HINT_LETTER_COST)) {
      showToast('سکه کافی نداری', 'error');
      return;
    }
    const targetKey = unrevealedCellKeys[Math.floor(Math.random() * unrevealedCellKeys.length)];
    const nextRevealed = Array.from(new Set([...progress.revealedCells, targetKey]));
    const reconciled = reconcileCompletedWords(progress.foundWords, nextRevealed);

    playHintReveal(soundEnabled);
    triggerHaptic(22, vibrationEnabled);
    pulseRevealedCells([targetKey, ...reconciled.addedKeys]);
    onUpdateProgress({
      foundWords: reconciled.foundWords,
      revealedCells: nextRevealed,
      bonusWordsFound: progress.bonusWordsFound,
    });
    setHintOpen(false);
    showToast('یک حرف در جدول نمایان شد', 'tertiary');
    checkAndTriggerComplete(reconciled.foundWords);
  };

  const handleRevealWord = () => {
    if (unsolvedWordIndices.length === 0) return;
    if (!onSpendCoins(HINT_WORD_COST)) {
      showToast('سکه کافی نداری', 'error');
      return;
    }
    const targetIdx = unsolvedWordIndices[Math.floor(Math.random() * unsolvedWordIndices.length)];
    const targetWord = puzzle.words[targetIdx].word;
    const keys = getWordCellKeys(targetIdx);
    const nextRevealed = Array.from(new Set([...progress.revealedCells, ...keys]));
    const nextFound = Array.from(new Set([...progress.foundWords, targetWord]));
    const reconciled = reconcileCompletedWords(nextFound, nextRevealed);

    playHintReveal(soundEnabled);
    triggerHaptic([20, 20, 20], vibrationEnabled);
    pulseRevealedCells([...keys, ...reconciled.addedKeys]);
    onUpdateProgress({
      foundWords: reconciled.foundWords,
      revealedCells: nextRevealed,
      bonusWordsFound: progress.bonusWordsFound,
    });
    setHintOpen(false);
    showToast(`کلمه «${targetWord}» نمایان شد`, 'primary');
    checkAndTriggerComplete(reconciled.foundWords);
  };

  // Compute responsive cell dimensions so larger grids always fit nicely
  const maxDim = Math.max(puzzle.rows, puzzle.cols);
  const cellSizeClass =
    maxDim >= 7
      ? 'w-9 h-9 md:w-11 md:h-11 text-[15px] md:text-[18px]'
      : maxDim === 6
        ? 'w-10 h-10 md:w-12 md:h-12 text-[16px] md:text-[18px]'
        : 'w-12 h-12 md:w-13 md:h-13 text-[18px] md:text-[20px]';

  // SVG line path points connecting selected tiles
  const polylinePoints = selectedIndices
    .map((idx) => `${tilePositions[idx].x},${tilePositions[idx].y}`)
    .concat(isDragging && pointerPos && selectedIndices.length > 0 ? [`${pointerPos.x},${pointerPos.y}`] : [])
    .join(' ');

  return (
    <div className="relative min-h-screen w-full bg-surface flex flex-col overflow-x-hidden">
      <StarFieldBackdrop />

      <div className="relative z-10 min-h-screen w-full max-w-md lg:max-w-4xl mx-auto flex flex-col justify-between px-4 py-4 lg:py-8 gap-3 lg:gap-6">
        {/* 1. Top bar: back, level number, coin balance */}
        <header className="flex items-center justify-between gap-2">
          <IconButton icon="arrow_forward" label="بازگشت" onClick={onBack} />

          <div className="text-center min-w-0">
            <h1 className="font-title text-[18px] leading-[26px] font-bold text-on-surface tabular-nums">
              مرحله {toPersianDigits(puzzle.levelNumber)}
            </h1>
            <p className="font-label text-[12px] leading-[16px] font-medium text-on-surface-variant truncate tabular-nums">
              {chapter.title} • {toPersianDigits(progress.foundWords.length)} از{' '}
              {toPersianDigits(puzzle.words.length)} کلمه
            </p>
          </div>

          <CoinBadge coins={coins} />
        </header>

        {/* Main play layout: stacked on mobile, balanced 2-column table on desktop */}
        <div className="flex-1 flex flex-col lg:grid lg:grid-cols-2 lg:items-center lg:gap-10 justify-between gap-3">
          {/* 2. Crossword-style grid of letter cells */}
          <section
            aria-label="جدول کلمات"
            className="flex-1 flex flex-col items-center justify-center py-2 lg:py-6 gap-3"
          >
            <div
              className="grid gap-2 p-4 rounded-xl bg-surface-container-low border border-outline shadow-sm"
              style={{ gridTemplateColumns: `repeat(${puzzle.cols}, minmax(0, 1fr))` }}
            >
              {Array.from({ length: puzzle.rows * puzzle.cols }).map((_, idx) => {
                const r = Math.floor(idx / puzzle.cols);
                const c = idx % puzzle.cols;
                const key = `${r},${c}`;
                const cell = puzzle.cellMap[key];

                if (!cell) {
                  return <div key={key} className={cellSizeClass} aria-hidden="true" />;
                }

                const isSolvedWordCell = cell.wordIndices.some((wIdx) =>
                  foundSet.has(puzzle.words[wIdx]?.word),
                );
                const isHintRevealed = revealedCellSet.has(key) && !isSolvedWordCell;
                const showLetter = isSolvedWordCell || isHintRevealed;
                const isPopping = recentlyRevealed.has(key);

                return (
                  <div
                    key={key}
                    className={`${cellSizeClass} rounded-sm flex items-center justify-center font-headline font-bold transition-colors duration-200 ${
                      isSolvedWordCell
                        ? 'bg-primary text-on-primary border-b-4 border-primary-container'
                        : isHintRevealed
                          ? 'bg-tertiary text-on-tertiary border-b-4 border-tertiary-container'
                          : 'bg-surface-container border-2 border-outline text-on-surface'
                    } ${isPopping ? 'animate-cell-pop' : ''}`}
                  >
                    {showLetter ? cell.letter : ''}
                  </div>
                );
              })}
            </div>

            {/* Subtle inline feedback toast (never covers the wheel or grid) */}
            <div className="h-8 flex items-center justify-center">
              {toast && (
                <div
                  key={toast.id}
                  role="status"
                  aria-live="polite"
                  className={`px-4 py-1 rounded-full font-label text-[13px] font-semibold animate-toast-pop border whitespace-nowrap ${
                    toast.tone === 'primary'
                      ? 'bg-primary-container border-primary text-on-primary-container'
                      : toast.tone === 'tertiary'
                        ? 'bg-tertiary-container border-tertiary text-on-tertiary-container'
                        : 'bg-surface-container border-error text-error'
                  }`}
                >
                  {toast.text}
                </div>
              )}
            </div>
          </section>

          {/* Right/Bottom Play Zone: Word preview + Circular Wheel + Controls */}
          <div className="flex flex-col gap-3 lg:gap-5">
            {/* 3. Current word preview */}
            <div className="flex flex-col items-center gap-2">
              <div
                className={`min-h-[48px] min-w-[144px] px-6 py-2 rounded-full bg-secondary border flex items-center justify-center transition-colors duration-150 ${
                  currentWord.length > 0 ? 'border-tertiary' : 'border-secondary-container'
                } ${shakePreview ? 'animate-gentle-shake border-error' : ''}`}
              >
                <span className="font-headline text-[22px] leading-[30px] font-bold text-tertiary min-h-[30px]">
                  {currentWord || '\u00A0'}
                </span>
              </div>
            </div>

            {/* 4. Circular scrambled letter wheel with active drag path */}
            <section
              ref={wheelRef}
              aria-label="دایره حروف"
              onPointerDown={handleWheelPointerDown}
              onPointerMove={handleWheelPointerMove}
              onPointerUp={handleWheelPointerUp}
              onPointerCancel={handleWheelPointerUp}
              className="relative w-64 h-64 mx-auto flex items-center justify-center touch-none select-none cursor-pointer"
            >
              {/* Wheel housing */}
              <div className="absolute inset-0 rounded-full bg-secondary/80 border-2 border-secondary-container" />

              {/* Smooth SVG connection line between selected tiles */}
              <svg
                className="absolute inset-0 w-full h-full pointer-events-none"
                viewBox={`0 0 ${WHEEL_SIZE} ${WHEEL_SIZE}`}
                fill="none"
                aria-hidden="true"
              >
                {polylinePoints && (
                  <polyline
                    points={polylinePoints}
                    stroke="#FFC857"
                    strokeWidth="8"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    opacity="0.88"
                  />
                )}
              </svg>

              {/* Center subtle shuffle trigger */}
              <button
                type="button"
                onPointerDown={(e) => e.stopPropagation()}
                onClick={handleShuffle}
                aria-label="به‌هم‌ریختن حروف"
                className="relative z-10 w-11 h-11 rounded-full bg-surface-container/70 border border-outline/80 text-on-surface-variant flex items-center justify-center hover:text-on-surface hover:bg-surface-container transition-colors cursor-pointer"
              >
                <Icon name="shuffle" size={20} />
              </button>

              {/* Letter Tiles */}
              {wheelLetters.map((letter, idx) => {
                const pos = tilePositions[idx];
                const isSelected = selectedIndices.includes(idx);
                return (
                  <button
                    key={`${idx}-${letter}`}
                    type="button"
                    aria-pressed={isSelected}
                    aria-label={`حرف ${letter}`}
                    style={{
                      width: `${tileSize}px`,
                      height: `${tileSize}px`,
                      left: `${pos.x - tileSize / 2}px`,
                      top: `${pos.y - tileSize / 2}px`,
                    }}
                    className={`absolute rounded-full border-b-4 flex items-center justify-center font-headline text-[22px] leading-none font-bold transition-transform duration-100 pointer-events-none ${
                      isSelected
                        ? 'bg-tertiary text-on-tertiary border-tertiary-container scale-105 shadow-lg'
                        : 'bg-tile-face text-on-tile-face border-tile-edge'
                    }`}
                  >
                    {letter}
                  </button>
                );
              })}
            </section>

            {/* 5. Controls: Submit (accessibility), Shuffle, Clear, Hint */}
            <footer className="flex flex-col gap-2">
              <button
                type="button"
                disabled={currentWord.length < 2}
                onClick={() => submitWord(currentWord)}
                className="w-full inline-flex items-center justify-center min-h-[48px] px-4 py-2 rounded-md bg-primary text-on-primary border-b-4 border-primary-container font-label text-[15px] leading-[20px] font-bold transition-all duration-100 hover:brightness-105 active:translate-y-0.5 disabled:opacity-45 disabled:cursor-not-allowed focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary cursor-pointer"
              >
                ثبت کلمه
              </button>

              <div className="grid grid-cols-3 gap-2">
                <button
                  type="button"
                  onClick={handleShuffle}
                  className="inline-flex items-center justify-center gap-1 min-h-[44px] px-2 rounded-md bg-surface-container text-on-surface border border-outline hover:bg-surface-container-high transition-colors active:translate-y-0.5 cursor-pointer"
                >
                  <Icon name="shuffle" size={18} />
                  <span className="font-label text-[12px] leading-[16px] font-medium whitespace-nowrap">
                    به‌هم‌ریختن حروف
                  </span>
                </button>

                <button
                  type="button"
                  onClick={handleClear}
                  className="inline-flex items-center justify-center gap-1 min-h-[44px] px-2 rounded-md bg-surface-container text-on-surface border border-outline hover:bg-surface-container-high transition-colors active:translate-y-0.5 cursor-pointer"
                >
                  <Icon name="backspace" size={18} />
                  <span className="font-label text-[12px] leading-[16px] font-medium whitespace-nowrap">
                    پاک کردن
                  </span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    playButtonTap(soundEnabled);
                    setHintOpen(true);
                  }}
                  className="inline-flex items-center justify-center gap-1 min-h-[44px] px-2 rounded-md bg-tertiary text-on-tertiary border-b-4 border-tertiary-container hover:brightness-105 transition-transform active:translate-y-0.5 cursor-pointer"
                >
                  <Icon name="lightbulb" size={18} />
                  <span className="font-label text-[12px] leading-[16px] font-semibold whitespace-nowrap">
                    راهنما
                  </span>
                </button>
              </div>
            </footer>
          </div>
        </div>
      </div>

      {/* Hint Sheet Modal */}
      <HintSheet
        open={hintOpen}
        coins={coins}
        hasUnrevealedLetter={unrevealedCellKeys.length > 0}
        hasUnsolvedWord={unsolvedWordIndices.length > 0}
        onClose={() => setHintOpen(false)}
        onRevealLetter={handleRevealLetter}
        onRevealWord={handleRevealWord}
      />
    </div>
  );
}
