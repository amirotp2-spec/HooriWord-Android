import React, { useMemo, useState } from 'react';
import { CHAPTERS, LEVELS_PER_CHAPTER, TOTAL_CHAPTERS, TOTAL_LEVELS } from '../data/chapters';
import { toPersianDigits } from '../utils/persian';
import { CoinBadge, Icon, IconButton, StarFieldBackdrop } from '../components/SharedUI';

interface ChaptersScreenProps {
  coins: number;
  currentLevel: number;
  completedLevels: Set<number>;
  onBack: () => void;
  onSelectChapter: (chapterId: number) => void;
}

export function ChaptersScreen({
  coins,
  currentLevel,
  completedLevels,
  onBack,
  onSelectChapter,
}: ChaptersScreenProps) {
  const [showAll, setShowAll] = useState(false);

  const chapterStats = useMemo(() => {
    return CHAPTERS.map((chapter) => {
      let completedCount = 0;
      for (let lvl = chapter.startLevel; lvl <= chapter.endLevel; lvl++) {
        if (completedLevels.has(lvl)) completedCount++;
      }
      const isUnlocked = chapter.id === 1 || currentLevel >= chapter.startLevel;
      const isCompleted = completedCount >= LEVELS_PER_CHAPTER;
      const isActive = isUnlocked && !isCompleted;
      const percent = Math.round((completedCount / LEVELS_PER_CHAPTER) * 100);
      return {
        chapter,
        completedCount,
        isUnlocked,
        isCompleted,
        isActive,
        percent,
      };
    });
  }, [completedLevels, currentLevel]);

  const visibleChapters = showAll ? chapterStats : chapterStats.slice(0, 12);

  return (
    <div className="relative min-h-screen w-full bg-surface overflow-x-hidden">
      <StarFieldBackdrop />

      <div className="relative z-10 min-h-screen w-full max-w-md md:max-w-3xl mx-auto flex flex-col px-4 py-4 md:py-8 gap-4">
        {/* Top bar */}
        <header className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-3">
            <IconButton icon="arrow_forward" label="بازگشت" onClick={onBack} />
            <div>
              <h1 className="font-title text-[18px] leading-[26px] font-bold text-on-surface">
                فصل‌ها
              </h1>
              <p className="font-label text-[12px] leading-[16px] font-medium text-on-surface-variant tabular-nums">
                {toPersianDigits(TOTAL_CHAPTERS)} فصل • {toPersianDigits(TOTAL_LEVELS)} مرحله
              </p>
            </div>
          </div>

          <CoinBadge coins={coins} />
        </header>

        {/* Chapter Cards Grid */}
        <main className="grid grid-cols-1 md:grid-cols-2 gap-3 pb-6 animate-fade-in">
          {visibleChapters.map(({ chapter, completedCount, isUnlocked, isCompleted, isActive, percent }) => {
            if (!isUnlocked) {
              return (
                <div
                  key={chapter.id}
                  role="button"
                  tabIndex={-1}
                  aria-disabled="true"
                  className="rounded-lg bg-surface-container-low p-4 border border-outline-variant flex flex-col gap-2 opacity-75"
                >
                  <div className="flex items-center justify-between gap-3">
                    <div className="flex items-center gap-3 min-w-0">
                      <div className="w-12 h-12 rounded-md bg-surface-container flex items-center justify-center text-on-surface-variant shrink-0">
                        <Icon name={chapter.icon} size={24} />
                      </div>
                      <div className="min-w-0">
                        <h2 className="font-title text-[16px] leading-[24px] font-semibold text-on-surface truncate">
                          فصل {toPersianDigits(chapter.id)} • {chapter.title}
                        </h2>
                        <p className="font-body text-[14px] leading-[22px] text-on-surface-variant tabular-nums">
                          ۰ از {toPersianDigits(LEVELS_PER_CHAPTER)} مرحله
                        </p>
                      </div>
                    </div>
                    <span className="w-10 h-10 rounded-full bg-surface-container flex items-center justify-center text-on-surface-variant shrink-0">
                      <Icon name="lock" size={20} />
                    </span>
                  </div>
                  <p className="font-label text-[12px] leading-[16px] font-medium text-on-surface-variant">
                    برای باز شدن، فصل {toPersianDigits(chapter.id - 1)} را کامل کنید
                  </p>
                </div>
              );
            }

            return (
              <button
                key={chapter.id}
                type="button"
                onClick={() => onSelectChapter(chapter.id)}
                className={`w-full text-right rounded-lg p-4 border flex flex-col gap-3 transition-transform duration-100 active:scale-[0.99] focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary cursor-pointer ${
                  isCompleted
                    ? 'bg-surface-container border-primary/50 hover:border-primary'
                    : 'bg-surface-container-high border-tertiary/60 hover:border-tertiary'
                }`}
              >
                <div className="flex items-center justify-between gap-3 w-full">
                  <div className="flex items-center gap-3 min-w-0">
                    <div
                      className={`w-12 h-12 rounded-md flex items-center justify-center shrink-0 ${
                        isCompleted
                          ? 'bg-primary-container text-on-primary-container'
                          : 'bg-secondary text-tertiary border border-tertiary/40'
                      }`}
                    >
                      <Icon name={chapter.icon} size={26} />
                    </div>
                    <div className="min-w-0">
                      <h2 className="font-title text-[16px] leading-[24px] font-semibold text-on-surface truncate">
                        فصل {toPersianDigits(chapter.id)} • {chapter.title}
                      </h2>
                      <p
                        className={`font-body text-[14px] leading-[22px] tabular-nums ${
                          isCompleted ? 'text-primary' : 'text-on-surface-variant'
                        }`}
                      >
                        {toPersianDigits(completedCount)} از {toPersianDigits(LEVELS_PER_CHAPTER)} مرحله
                      </p>
                    </div>
                  </div>

                  {isCompleted ? (
                    <span className="inline-flex items-center gap-1 px-3 py-1 rounded-full bg-primary-container text-on-primary-container font-label text-[12px] leading-[16px] font-medium shrink-0 whitespace-nowrap">
                      <Icon name="check_circle" size={16} />
                      تکمیل شده
                    </span>
                  ) : isActive ? (
                    <span className="inline-flex items-center gap-1 px-3 py-1 rounded-full bg-tertiary-container text-on-tertiary-container font-label text-[12px] leading-[16px] font-medium shrink-0 whitespace-nowrap">
                      در حال بازی
                    </span>
                  ) : null}
                </div>

                <div className="w-full h-2 rounded-full bg-surface-container-low overflow-hidden">
                  <div
                    className={`h-full rounded-full transition-all duration-300 ${
                      isCompleted ? 'bg-primary' : 'bg-tertiary'
                    }`}
                    style={{ width: `${Math.max(isActive && completedCount > 0 ? 3 : 0, percent)}%` }}
                  />
                </div>
              </button>
            );
          })}
        </main>

        {!showAll && (
          <div className="pb-8 flex justify-center">
            <button
              type="button"
              onClick={() => setShowAll(true)}
              className="inline-flex items-center justify-center gap-2 min-h-[44px] px-6 py-2 rounded-md bg-surface-container text-on-surface border border-outline font-label text-[13px] font-semibold hover:bg-surface-container-high transition-colors cursor-pointer"
            >
              <span>نمایش همه {toPersianDigits(TOTAL_CHAPTERS)} فصل</span>
              <Icon name="expand_more" size={20} />
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
