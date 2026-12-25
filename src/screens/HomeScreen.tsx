import React from 'react';
import { ChapterInfo, LEVELS_PER_CHAPTER } from '../data/chapters';
import { toPersianDigits } from '../utils/persian';
import {
  ChapterIllustration,
  CoinBadge,
  Icon,
  IconButton,
  StarFieldBackdrop,
} from '../components/SharedUI';

interface HomeScreenProps {
  coins: number;
  currentLevel: number;
  chapter: ChapterInfo;
  completedInChapter: number;
  hasStarted: boolean;
  onPlay: () => void;
  onOpenChapters: () => void;
  onOpenHelp: () => void;
  onOpenSettings: () => void;
  onOpenCurrentChapterMap: () => void;
}

export function HomeScreen({
  coins,
  currentLevel,
  chapter,
  completedInChapter,
  hasStarted,
  onPlay,
  onOpenChapters,
  onOpenHelp,
  onOpenSettings,
  onOpenCurrentChapterMap,
}: HomeScreenProps) {
  const progressPercent = Math.min(100, Math.round((completedInChapter / LEVELS_PER_CHAPTER) * 100));

  return (
    <div className="relative min-h-screen w-full bg-surface flex flex-col overflow-x-hidden">
      <StarFieldBackdrop />

      <div className="relative z-10 min-h-screen w-full max-w-md md:max-w-lg mx-auto flex flex-col justify-between px-4 py-4 md:py-8 gap-6">
        {/* Top bar: small game logo, coin balance, settings button */}
        <header className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <div className="w-10 h-10 rounded-md bg-tertiary border-b-4 border-tertiary-container flex items-center justify-center shrink-0">
              <span className="font-display text-[18px] leading-none font-extrabold text-on-tertiary">
                ح
              </span>
            </div>
            <span className="font-title text-[16px] leading-[24px] font-semibold text-on-surface whitespace-nowrap">
              حوری‌واژه
            </span>
          </div>

          <div className="flex items-center gap-2">
            <CoinBadge coins={coins} />
            <IconButton icon="settings" label="تنظیمات" onClick={onOpenSettings} />
          </div>
        </header>

        {/* Main area: Title, Illustrated Chapter Preview, Progress, Primary CTA */}
        <main className="flex flex-col gap-5 my-auto animate-fade-in">
          <div className="text-center flex flex-col gap-1">
            <h1 className="font-display text-[30px] md:text-[36px] leading-[40px] md:leading-[46px] font-extrabold text-on-surface">
              حوری‌واژه
            </h1>
            <p className="font-body text-[14px] leading-[22px] text-on-surface-variant">
              با حروف بازی کن، کلمه بساز
            </p>
          </div>

          {/* Illustrated current chapter card */}
          <article
            onClick={onOpenCurrentChapterMap}
            role="button"
            tabIndex={0}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault();
                onOpenCurrentChapterMap();
              }
            }}
            className="w-full rounded-xl bg-surface-container border border-outline overflow-hidden flex flex-col transition-transform duration-150 hover:border-primary/60 active:scale-[0.99] cursor-pointer focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary"
          >
            <div className="relative w-full h-44 md:h-52 bg-secondary flex items-center justify-center overflow-hidden">
              <ChapterIllustration
                skyColor={chapter.skyColor}
                hillBack={chapter.hillBack}
                hillFront={chapter.hillFront}
                accentColor={chapter.accentColor}
                orbColor={chapter.orbColor}
                variant={chapter.id - 1}
              />
              <span className="absolute top-3 right-3 px-3 py-1 rounded-full bg-surface/85 text-tertiary font-label text-[12px] leading-[16px] font-medium">
                فصل {toPersianDigits(chapter.id)}
              </span>
            </div>

            <div className="p-4 flex flex-col gap-3">
              <div className="flex items-center justify-between gap-2">
                <div className="text-right">
                  <h2 className="font-headline text-[22px] leading-[30px] font-bold text-on-surface">
                    {chapter.title}
                  </h2>
                  <p className="font-body text-[14px] leading-[22px] text-on-surface-variant tabular-nums">
                    مرحله فعلی: {toPersianDigits(currentLevel)}
                  </p>
                </div>
                <span className="font-label text-[13px] leading-[18px] font-semibold text-primary tabular-nums whitespace-nowrap">
                  {toPersianDigits(completedInChapter)} از {toPersianDigits(LEVELS_PER_CHAPTER)} مرحله
                </span>
              </div>

              <div className="w-full h-2.5 rounded-full bg-surface-container-low overflow-hidden">
                <div
                  className="h-full bg-primary rounded-full transition-all duration-300"
                  style={{ width: `${Math.max(hasStarted ? 3 : 0, progressPercent)}%` }}
                />
              </div>
            </div>
          </article>

          {/* Large primary CTA */}
          <button
            type="button"
            onClick={onPlay}
            className="w-full inline-flex items-center justify-center gap-2 min-h-[56px] px-6 py-3 rounded-md bg-primary text-on-primary border-b-4 border-primary-container font-label transition-transform duration-100 hover:brightness-105 active:translate-y-0.5 focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary cursor-pointer"
          >
            <Icon name="play_arrow" size={24} filled />
            <span className="text-[15px] leading-[20px] font-bold">
              {hasStarted ? 'ادامه بازی' : 'شروع بازی'}
            </span>
          </button>
        </main>

        {/* Secondary navigation buttons */}
        <footer className="grid grid-cols-2 gap-3">
          <button
            type="button"
            onClick={onOpenChapters}
            className="inline-flex items-center justify-center gap-2 min-h-[48px] px-4 py-2 rounded-md bg-secondary text-on-secondary border border-secondary-container border-b-4 border-b-surface-container-low font-label transition-transform duration-100 hover:bg-surface-container-high active:translate-y-0.5 focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary cursor-pointer"
          >
            <Icon name="map" size={20} />
            <span className="text-[15px] leading-[20px] font-bold whitespace-nowrap">فصل‌ها</span>
          </button>

          <button
            type="button"
            onClick={onOpenHelp}
            className="inline-flex items-center justify-center gap-2 min-h-[48px] px-4 py-2 rounded-md bg-secondary text-on-secondary border border-secondary-container border-b-4 border-b-surface-container-low font-label transition-transform duration-100 hover:bg-surface-container-high active:translate-y-0.5 focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary cursor-pointer"
          >
            <Icon name="help" size={20} />
            <span className="text-[15px] leading-[20px] font-bold whitespace-nowrap">راهنمای بازی</span>
          </button>
        </footer>
      </div>
    </div>
  );
}
