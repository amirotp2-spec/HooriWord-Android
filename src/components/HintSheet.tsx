import React, { useEffect } from 'react';
import { HINT_LETTER_COST, HINT_WORD_COST } from '../state/gameState';
import { toPersianDigits } from '../utils/persian';
import { Icon } from './SharedUI';

interface HintSheetProps {
  open: boolean;
  coins: number;
  hasUnrevealedLetter: boolean;
  hasUnsolvedWord: boolean;
  onClose: () => void;
  onRevealLetter: () => void;
  onRevealWord: () => void;
}

export function HintSheet({
  open,
  coins,
  hasUnrevealedLetter,
  hasUnsolvedWord,
  onClose,
  onRevealLetter,
  onRevealWord,
}: HintSheetProps) {
  useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [open, onClose]);

  if (!open) return null;

  const canAffordLetter = coins >= HINT_LETTER_COST && hasUnrevealedLetter;
  const canAffordWord = coins >= HINT_WORD_COST && hasUnsolvedWord;

  return (
    <div
      className="fixed inset-0 z-50 flex flex-col justify-end md:justify-center md:items-center"
      role="presentation"
    >
      {/* Dimmed backdrop */}
      <div
        className="absolute inset-0 bg-surface/75 backdrop-blur-sm"
        onClick={onClose}
        aria-hidden="true"
      />

      {/* Bottom Sheet (mobile) / Dialog (desktop) */}
      <section
        role="dialog"
        aria-modal="true"
        aria-labelledby="hint-sheet-title"
        className="relative z-10 w-full md:max-w-md rounded-t-xl md:rounded-xl bg-surface-container border-t-2 md:border-2 border-outline px-6 pt-3 pb-6 flex flex-col gap-5 animate-sheet-up shadow-2xl"
      >
        {/* Drag handle */}
        <div className="w-12 h-1.5 rounded-full bg-outline mx-auto md:hidden" aria-hidden="true" />

        <header className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <div className="w-10 h-10 rounded-md bg-tertiary-container text-tertiary flex items-center justify-center shrink-0">
              <Icon name="lightbulb" size={22} />
            </div>
            <div>
              <h2
                id="hint-sheet-title"
                className="font-headline text-[22px] leading-[30px] font-bold text-on-surface"
              >
                راهنما
              </h2>
              <p className="font-body text-[14px] leading-[22px] text-on-surface-variant tabular-nums">
                موجودی فعلی: {toPersianDigits(coins)} سکه
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={onClose}
            aria-label="بستن"
            className="w-10 h-10 rounded-full bg-surface-container-high text-on-surface flex items-center justify-center hover:bg-secondary-container transition-colors cursor-pointer"
          >
            <Icon name="close" size={20} />
          </button>
        </header>

        {/* Hint Options */}
        <div className="flex flex-col gap-3">
          {/* Option 1: Reveal one letter (20 coins) */}
          <button
            type="button"
            disabled={!canAffordLetter}
            onClick={onRevealLetter}
            className={`w-full rounded-lg bg-surface-container-high p-4 border border-outline flex items-center justify-between gap-3 text-right transition-transform duration-100 active:scale-[0.99] focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary ${
              canAffordLetter
                ? 'hover:border-primary cursor-pointer'
                : 'opacity-55 cursor-not-allowed'
            }`}
          >
            <div className="flex items-center gap-3 min-w-0">
              <div className="w-12 h-12 rounded-md bg-primary-container text-on-primary-container flex items-center justify-center shrink-0">
                <Icon name="abc" size={24} />
              </div>
              <div className="min-w-0">
                <h3 className="font-title text-[16px] leading-[24px] font-semibold text-on-surface">
                  نمایش یک حرف
                </h3>
                <p className="font-body text-[14px] leading-[22px] text-on-surface-variant text-balance">
                  یک خانه خالی از جدول را روشن می‌کند
                </p>
              </div>
            </div>
            <span className="inline-flex items-center gap-1 px-3 py-1 rounded-full bg-tertiary text-on-tertiary font-label text-[13px] leading-[18px] font-semibold tabular-nums shrink-0 whitespace-nowrap">
              {toPersianDigits(HINT_LETTER_COST)} سکه
            </span>
          </button>

          {/* Option 2: Reveal one full word (60 coins) */}
          <button
            type="button"
            disabled={!canAffordWord}
            onClick={onRevealWord}
            className={`w-full rounded-lg bg-surface-container-high p-4 border border-tertiary/50 flex items-center justify-between gap-3 text-right transition-transform duration-100 active:scale-[0.99] focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary ${
              canAffordWord
                ? 'hover:border-tertiary cursor-pointer'
                : 'opacity-55 cursor-not-allowed'
            }`}
          >
            <div className="flex items-center gap-3 min-w-0">
              <div className="w-12 h-12 rounded-md bg-secondary text-tertiary flex items-center justify-center border border-tertiary/40 shrink-0">
                <Icon name="auto_fix_high" size={24} />
              </div>
              <div className="min-w-0">
                <h3 className="font-title text-[16px] leading-[24px] font-semibold text-on-surface">
                  نمایش یک کلمه
                </h3>
                <p className="font-body text-[14px] leading-[22px] text-on-surface-variant text-balance">
                  یک کلمه کامل را در جدول پیدا می‌کند
                </p>
              </div>
            </div>
            <span className="inline-flex items-center gap-1 px-3 py-1 rounded-full bg-tertiary text-on-tertiary font-label text-[13px] leading-[18px] font-semibold tabular-nums shrink-0 whitespace-nowrap">
              {toPersianDigits(HINT_WORD_COST)} سکه
            </span>
          </button>
        </div>

        {coins < HINT_LETTER_COST && (
          <p className="font-label text-[12px] text-error text-center">
            سکه کافی نداری! با پیدا کردن کلمات اضافی یا اتمام مرحله سکه بگیر.
          </p>
        )}
      </section>
    </div>
  );
}
