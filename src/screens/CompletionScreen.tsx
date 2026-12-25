import React from 'react';
import { CompletionSummary } from '../state/gameState';
import { toPersianDigits } from '../utils/persian';
import { Icon } from '../components/SharedUI';

interface CompletionScreenProps {
  summary: CompletionSummary;
  onNextLevel: () => void;
  onBackToMap: () => void;
}

export function CompletionScreen({
  summary,
  onNextLevel,
  onBackToMap,
}: CompletionScreenProps) {
  const totalEarned = summary.coinsEarned + summary.chapterBonus;

  return (
    <main className="relative min-h-screen w-full bg-surface flex flex-col items-center justify-center px-6 py-8 overflow-hidden">
      {/* Subtle confetti & stars SVG matching Stitch Completion screen */}
      <svg
        className="pointer-events-none absolute inset-0 w-full h-full opacity-80"
        viewBox="0 0 390 844"
        preserveAspectRatio="xMidYMid slice"
        fill="none"
        aria-hidden="true"
      >
        <rect x="48" y="120" width="10" height="6" rx="2" transform="rotate(24 48 120)" fill="#FFC857" />
        <rect x="320" y="150" width="10" height="6" rx="2" transform="rotate(-18 320 150)" fill="#35D9C5" />
        <circle cx="88" cy="210" r="4" fill="#35D9C5" />
        <circle cx="305" cy="240" r="4" fill="#FFC857" />
        <rect x="64" y="640" width="10" height="6" rx="2" transform="rotate(-30 64 640)" fill="#FFC857" />
        <rect x="315" y="610" width="10" height="6" rx="2" transform="rotate(15 315 610)" fill="#35D9C5" />
        <circle cx="145" cy="110" r="3" fill="#F7F4FF" opacity="0.7" />
        <circle cx="248" cy="700" r="3.5" fill="#FFC857" opacity="0.7" />
      </svg>

      {/* Completion Card */}
      <section className="relative z-10 w-full max-w-md rounded-xl bg-surface-container border border-tertiary/50 p-6 flex flex-col items-center text-center gap-5 animate-sheet-up shadow-2xl">
        {/* Gold Emblem */}
        <div className="w-24 h-24 rounded-full bg-tertiary border-b-4 border-tertiary-container flex items-center justify-center text-on-tertiary">
          <Icon name="emoji_events" size={48} filled />
        </div>

        <div className="flex flex-col gap-1">
          <span className="font-label text-[13px] leading-[18px] font-semibold text-primary tabular-nums">
            مرحله {toPersianDigits(summary.levelNumber)} • {summary.chapterTitle}
          </span>
          <h1 className="font-headline text-[28px] leading-[38px] font-bold text-on-surface text-balance">
            {summary.chapterCompleted
              ? `فوق‌العاده! فصل ${toPersianDigits(summary.chapterId)} کامل شد`
              : 'آفرین! مرحله رو تموم کردی'}
          </h1>
        </div>

        {/* Earned Coins Box */}
        <div className="w-full rounded-lg bg-surface-container-low border border-outline p-4 flex items-center justify-between gap-2">
          <span className="font-title text-[16px] leading-[24px] font-semibold text-on-surface-variant">
            {summary.isFirstCompletion ? 'سکه‌های دریافتی' : 'تکمیل دوباره مرحله'}
          </span>
          <div className="inline-flex items-center gap-1 text-tertiary">
            <Icon name="stars" size={24} filled />
            <span className="font-headline text-[22px] leading-[30px] font-bold tabular-nums">
              {totalEarned > 0 ? `+${toPersianDigits(totalEarned)}` : '۰'}
            </span>
          </div>
        </div>

        {/* Chapter milestone preview badge */}
        {summary.isFirstCompletion && (
          <div className="w-full rounded-md bg-secondary/70 border border-secondary-container px-3 py-2 flex items-center justify-center gap-1.5 text-on-secondary">
            <Icon name="auto_awesome" size={18} className="text-tertiary" />
            <span className="font-label text-[13px] leading-[18px] font-semibold tabular-nums">
              {summary.chapterCompleted
                ? `فصل ${toPersianDigits(summary.chapterId + 1)} باز شد (+${toPersianDigits(summary.chapterBonus)} سکه جایزه)`
                : `مرحله ${toPersianDigits(summary.nextLevelNumber)} باز شد`}
            </span>
          </div>
        )}

        {/* Actions */}
        <div className="w-full flex flex-col gap-2 pt-1">
          <button
            type="button"
            onClick={onNextLevel}
            className="w-full inline-flex items-center justify-center gap-2 min-h-[52px] px-6 py-3 rounded-md bg-primary text-on-primary border-b-4 border-primary-container font-label text-[15px] leading-[20px] font-bold transition-transform duration-100 hover:brightness-105 active:translate-y-0.5 focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary cursor-pointer"
          >
            <span>مرحله بعد</span>
            <Icon name="arrow_back" size={20} />
          </button>

          <button
            type="button"
            onClick={onBackToMap}
            className="w-full inline-flex items-center justify-center gap-2 min-h-[48px] px-4 py-2 rounded-md bg-secondary text-on-secondary border border-secondary-container border-b-4 border-b-surface-container-low font-label text-[15px] leading-[20px] font-bold transition-transform duration-100 hover:bg-surface-container-high active:translate-y-0.5 focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary cursor-pointer"
          >
            <span>بازگشت به نقشه</span>
          </button>
        </div>
      </section>
    </main>
  );
}
