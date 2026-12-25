import React, { useMemo, useState } from 'react';
import { ChapterInfo, LEVELS_PER_CHAPTER } from '../data/chapters';
import { toPersianDigits } from '../utils/persian';
import { CoinBadge, Icon, IconButton, StarFieldBackdrop } from '../components/SharedUI';

interface LevelMapScreenProps {
  chapter: ChapterInfo;
  coins: number;
  currentLevel: number;
  completedLevels: Set<number>;
  onBack: () => void;
  onSelectLevel: (levelNumber: number) => void;
}

const WINDOW_SIZE = 12;

export function LevelMapScreen({
  chapter,
  coins,
  currentLevel,
  completedLevels,
  onBack,
  onSelectLevel,
}: LevelMapScreenProps) {
  const focusLevel = useMemo(() => {
    if (currentLevel >= chapter.startLevel && currentLevel <= chapter.endLevel) {
      return currentLevel;
    }
    return chapter.startLevel;
  }, [chapter, currentLevel]);

  const [windowStart, setWindowStart] = useState(() => {
    const start = Math.max(chapter.startLevel, focusLevel - 3);
    return Math.min(start, chapter.endLevel - WINDOW_SIZE + 1);
  });

  const completedInChapter = useMemo(() => {
    let count = 0;
    for (let lvl = chapter.startLevel; lvl <= chapter.endLevel; lvl++) {
      if (completedLevels.has(lvl)) count++;
    }
    return count;
  }, [chapter, completedLevels]);

  const percent = Math.round((completedInChapter / LEVELS_PER_CHAPTER) * 100);

  // Render descending from top to bottom matching the Stitch winding path
  const visibleLevels = useMemo(() => {
    const list: number[] = [];
    const end = Math.min(chapter.endLevel, windowStart + WINDOW_SIZE - 1);
    for (let lvl = end; lvl >= windowStart; lvl--) {
      list.push(lvl);
    }
    return list;
  }, [chapter.endLevel, windowStart]);

  const getAlignmentClass = (index: number) => {
    const pattern = index % 4;
    if (pattern === 0) return 'justify-start pr-8 md:pr-12';
    if (pattern === 1) return 'justify-center';
    if (pattern === 2) return 'justify-end pl-8 md:pl-12';
    return 'justify-center';
  };

  const canGoUp = windowStart + WINDOW_SIZE <= chapter.endLevel;
  const canGoDown = windowStart > chapter.startLevel;

  return (
    <div className="relative min-h-screen w-full bg-surface overflow-x-hidden">
      <StarFieldBackdrop />

      <div className="relative z-10 min-h-screen w-full max-w-md md:max-w-lg mx-auto flex flex-col px-4 py-4 md:py-8 gap-4">
        {/* Top bar */}
        <header className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-3 min-w-0">
            <IconButton icon="arrow_forward" label="بازگشت به فصل‌ها" onClick={onBack} />
            <div className="min-w-0">
              <h1 className="font-title text-[18px] leading-[26px] font-bold text-on-surface truncate">
                فصل {toPersianDigits(chapter.id)} • {chapter.title}
              </h1>
              <p className="font-label text-[12px] leading-[16px] font-medium text-primary tabular-nums">
                {toPersianDigits(completedInChapter)} از {toPersianDigits(LEVELS_PER_CHAPTER)} مرحله تکمیل شده
              </p>
            </div>
          </div>

          <CoinBadge coins={coins} />
        </header>

        {/* Progress bar */}
        <div className="w-full h-2.5 rounded-full bg-surface-container-low overflow-hidden">
          <div
            className="h-full bg-primary rounded-full transition-all duration-300"
            style={{ width: `${Math.max(completedInChapter > 0 ? 3 : 0, percent)}%` }}
          />
        </div>

        {/* Higher levels navigation button */}
        <div className="flex items-center justify-between gap-2">
          <button
            type="button"
            disabled={!canGoUp}
            onClick={() =>
              setWindowStart((prev) =>
                Math.min(chapter.endLevel - WINDOW_SIZE + 1, prev + WINDOW_SIZE),
              )
            }
            className="inline-flex items-center gap-1 min-h-[38px] px-3 py-1 rounded-md bg-surface-container text-on-surface border border-outline font-label text-[12px] font-semibold disabled:opacity-40 disabled:cursor-not-allowed hover:bg-surface-container-high transition-colors cursor-pointer"
          >
            <Icon name="keyboard_arrow_up" size={18} />
            <span>مراحل بالاتر</span>
          </button>

          <span className="font-label text-[12px] text-on-surface-variant tabular-nums">
            مرحله {toPersianDigits(windowStart)} تا{' '}
            {toPersianDigits(Math.min(chapter.endLevel, windowStart + WINDOW_SIZE - 1))}
          </span>

          <button
            type="button"
            disabled={!canGoDown}
            onClick={() => setWindowStart((prev) => Math.max(chapter.startLevel, prev - WINDOW_SIZE))}
            className="inline-flex items-center gap-1 min-h-[38px] px-3 py-1 rounded-md bg-surface-container text-on-surface border border-outline font-label text-[12px] font-semibold disabled:opacity-40 disabled:cursor-not-allowed hover:bg-surface-container-high transition-colors cursor-pointer"
          >
            <span>مراحل پایین‌تر</span>
            <Icon name="keyboard_arrow_down" size={18} />
          </button>
        </div>

        {/* Winding level path */}
        <main className="relative flex flex-col items-center gap-7 py-6 animate-fade-in">
          {/* Subtle central winding dashed guide */}
          <svg
            className="pointer-events-none absolute inset-0 w-full h-full opacity-25"
            viewBox="0 0 320 960"
            preserveAspectRatio="none"
            fill="none"
            aria-hidden="true"
          >
            <path
              d="M235 40 C235 120, 85 160, 85 260 C85 360, 235 400, 235 500 C235 600, 85 640, 85 740 C85 840, 160 880, 160 940"
              stroke="#A9AEC8"
              strokeWidth="4"
              strokeDasharray="10 14"
              strokeLinecap="round"
            />
          </svg>

          {visibleLevels.map((lvl, index) => {
            const isCompleted = completedLevels.has(lvl);
            const isCurrent = lvl === currentLevel;
            const isUnlocked = lvl <= currentLevel || isCompleted;

            return (
              <div key={lvl} className={`relative z-10 w-full flex ${getAlignmentClass(index)}`}>
                {isCurrent ? (
                  <button
                    type="button"
                    onClick={() => onSelectLevel(lvl)}
                    className="flex flex-col items-center gap-2 transition-transform duration-100 hover:scale-105 active:scale-95 focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary cursor-pointer"
                  >
                    <span className="px-3 py-1 rounded-full bg-tertiary text-on-tertiary font-label text-[12px] leading-[16px] font-semibold">
                      مرحله فعلی
                    </span>
                    <div className="w-20 h-20 rounded-full bg-tertiary border-b-4 border-tertiary-container ring-4 ring-tertiary/30 flex items-center justify-center text-on-tertiary">
                      <span className="font-headline text-[22px] leading-[30px] font-bold tabular-nums">
                        {toPersianDigits(lvl)}
                      </span>
                    </div>
                  </button>
                ) : isCompleted ? (
                  <button
                    type="button"
                    onClick={() => onSelectLevel(lvl)}
                    className="flex flex-col items-center gap-1 transition-transform duration-100 hover:scale-105 active:scale-95 focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary cursor-pointer"
                  >
                    <div className="w-16 h-16 rounded-full bg-primary-container border-b-4 border-primary text-on-primary-container flex items-center justify-center">
                      <Icon name="check" size={26} />
                    </div>
                    <span className="font-label text-[13px] leading-[18px] font-semibold text-on-surface tabular-nums">
                      {toPersianDigits(lvl)}
                    </span>
                  </button>
                ) : isUnlocked ? (
                  <button
                    type="button"
                    onClick={() => onSelectLevel(lvl)}
                    className="flex flex-col items-center gap-1 transition-transform duration-100 hover:scale-105 active:scale-95 focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary cursor-pointer"
                  >
                    <div className="w-16 h-16 rounded-full bg-surface-container-high border-b-4 border-secondary-container text-on-surface flex items-center justify-center">
                      <span className="font-headline text-[18px] font-bold tabular-nums">
                        {toPersianDigits(lvl)}
                      </span>
                    </div>
                    <span className="font-label text-[12px] text-on-surface-variant tabular-nums">
                      مرحله {toPersianDigits(lvl)}
                    </span>
                  </button>
                ) : (
                  <div className="flex flex-col items-center gap-1 opacity-60">
                    <div className="w-16 h-16 rounded-full bg-surface-container-low border-2 border-outline flex items-center justify-center text-on-surface-variant">
                      <Icon name="lock" size={22} />
                    </div>
                    <span className="font-label text-[12px] leading-[16px] font-medium text-on-surface-variant tabular-nums">
                      مرحله {toPersianDigits(lvl)}
                    </span>
                  </div>
                )}
              </div>
            );
          })}
        </main>
      </div>
    </div>
  );
}
