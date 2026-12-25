import React from 'react';
import { Icon, IconButton, StarFieldBackdrop } from '../components/SharedUI';

interface HelpScreenProps {
  onBack: () => void;
}

const GUIDE_CARDS = [
  {
    icon: 'gesture',
    iconBg: 'bg-primary-container text-on-primary-container',
    title: 'اتصال حروف و ثبت کلمه',
    body: 'انگشت خود را روی حروف بکشید یا با لمس حروف و زدن دکمه «ثبت کلمه»، واژه را بسازید.',
  },
  {
    icon: 'shuffle',
    iconBg: 'bg-secondary text-on-secondary',
    title: 'به‌هم‌ریختن حروف',
    body: 'برای دید تازه به حروف، دکمه «به‌هم‌ریختن حروف» را بزنید. این کار همیشه رایگان است.',
  },
  {
    icon: 'lightbulb',
    iconBg: 'bg-tertiary-container text-tertiary',
    title: 'راهنما و سکه‌ها',
    body: 'با هر مرحله ۱۰ سکه و با هر فصل ۵۰ سکه می‌گیرید. نمایش یک حرف ۲۰ سکه و نمایش یک کلمه ۶۰ سکه هزینه دارد.',
  },
  {
    icon: 'stars',
    iconBg: 'bg-primary-container text-on-primary-container',
    title: 'کلمات اضافی و باز شدن فصل‌ها',
    body: 'کلمات معتبر خارج از جدول ۲ سکه جایزه دارند. با پایان هر ۱۰۰ مرحله، فصل بعدی باز می‌شود.',
  },
];

export function HelpScreen({ onBack }: HelpScreenProps) {
  return (
    <div className="relative min-h-screen w-full bg-surface overflow-x-hidden">
      <StarFieldBackdrop />

      <div className="relative z-10 min-h-screen w-full max-w-md md:max-w-2xl mx-auto flex flex-col px-4 py-4 md:py-8 gap-5">
        {/* Top bar */}
        <header className="flex items-center gap-3">
          <IconButton icon="arrow_forward" label="بازگشت" onClick={onBack} />
          <h1 className="font-headline text-[22px] leading-[30px] font-bold text-on-surface">
            راهنمای بازی
          </h1>
        </header>

        {/* Guide Cards */}
        <main className="grid grid-cols-1 md:grid-cols-2 gap-3 animate-fade-in">
          {GUIDE_CARDS.map((card) => (
            <article
              key={card.title}
              className="rounded-lg bg-surface-container border border-outline p-4 flex items-start gap-3"
            >
              <div
                className={`w-11 h-11 rounded-md flex items-center justify-center shrink-0 ${card.iconBg}`}
              >
                <Icon name={card.icon} size={22} />
              </div>
              <div className="flex flex-col gap-1">
                <h2 className="font-title text-[16px] leading-[24px] font-semibold text-on-surface">
                  {card.title}
                </h2>
                <p className="font-body text-[14px] leading-[22px] text-on-surface-variant text-pretty">
                  {card.body}
                </p>
              </div>
            </article>
          ))}
        </main>
      </div>
    </div>
  );
}
