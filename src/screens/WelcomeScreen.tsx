import React from 'react';
import { Icon, StarFieldBackdrop } from '../components/SharedUI';

interface WelcomeScreenProps {
  reducedMotion: boolean;
  onToggleReducedMotion: () => void;
  onStart: () => void;
}

export function WelcomeScreen({
  reducedMotion,
  onToggleReducedMotion,
  onStart,
}: WelcomeScreenProps) {
  return (
    <main className="relative min-h-screen w-full bg-surface overflow-hidden flex flex-col justify-between px-6 py-8">
      <StarFieldBackdrop dense />

      <div className="relative z-10 w-full max-w-md md:max-w-lg mx-auto flex-1 flex flex-col justify-between">
        {/* Top accessibility reduced-motion toggle */}
        <header className="flex items-center justify-between gap-4">
          <span className="font-label text-[12px] leading-[16px] font-medium text-on-surface-variant whitespace-nowrap">
            نسخه ۱.۰
          </span>

          <button
            type="button"
            onClick={onToggleReducedMotion}
            aria-pressed={reducedMotion}
            className={`inline-flex items-center gap-gutter-xs px-gutter-md py-gutter-xs min-h-[36px] rounded-full border transition-colors duration-150 whitespace-nowrap shrink-0 focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary ${
              reducedMotion
                ? 'bg-primary-container border-primary text-on-primary-container'
                : 'bg-surface-container border-outline text-on-surface-variant hover:text-on-surface'
            }`}
          >
            <Icon name="motion_photos_off" size={16} className={reducedMotion ? 'text-primary' : 'text-primary'} />
            <span className="font-label text-[12px] leading-[16px] font-medium">
              کاهش حرکت
            </span>
          </button>
        </header>

        {/* Center hero: glowing Persian letter tile emblem + mandatory greeting */}
        <section className="flex flex-col items-center text-center gap-gutter-xl my-auto py-8 animate-fade-in">
          <div className="relative flex items-center justify-center animate-float-slow">
            <div className="absolute w-36 h-36 rounded-full bg-secondary opacity-70 blur-xl" aria-hidden="true" />
            <div className="relative w-28 h-28 rounded-xl bg-tertiary border-b-[8px] border-tertiary-container flex items-center justify-center shadow-lg">
              <div className="w-24 h-24 rounded-lg border-2 border-on-tertiary/20 flex items-center justify-center">
                <span className="font-display text-[56px] font-extrabold text-on-tertiary leading-none select-none">
                  ح
                </span>
              </div>
              <span className="absolute -top-2 -left-2 w-7 h-7 rounded-full bg-primary border-2 border-surface flex items-center justify-center">
                <Icon name="auto_awesome" size={16} filled className="text-on-primary" />
              </span>
            </div>
          </div>

          <div className="flex flex-col items-center gap-gutter-md">
            <span className="font-title text-[16px] leading-[24px] font-semibold text-primary">
              حوری‌واژه
            </span>
            <h1 className="font-display text-[30px] md:text-[36px] leading-[40px] md:leading-[48px] font-extrabold text-on-surface text-balance">
              سلام حوری خوش اومدی
            </h1>
            <p className="font-body text-[16px] leading-[26px] text-on-surface-variant max-w-xs text-pretty">
              با حروف بازی کن، کلمه بساز
            </p>
          </div>
        </section>

        {/* Bottom primary CTA */}
        <footer className="flex flex-col gap-gutter-md">
          <button
            type="button"
            onClick={onStart}
            className="w-full inline-flex items-center justify-center gap-gutter-sm min-h-[56px] px-gutter-xl py-gutter-md rounded-md bg-primary text-on-primary border-b-4 border-primary-container font-label transition-transform duration-100 hover:brightness-105 active:translate-y-0.5 focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary cursor-pointer"
          >
            <span className="text-[15px] leading-[20px] font-bold">شروع بازی</span>
            <Icon name="arrow_back" size={22} />
          </button>
        </footer>
      </div>
    </main>
  );
}
