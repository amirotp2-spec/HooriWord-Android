import React, { useState } from 'react';
import { GameSettings } from '../state/gameState';
import { Icon, IconButton, StarFieldBackdrop } from '../components/SharedUI';

interface SettingsScreenProps {
  settings: GameSettings;
  onBack: () => void;
  onToggleSetting: (key: keyof GameSettings) => void;
  onOpenHelp: () => void;
  onResetAll: () => void;
}

function ToggleSwitch({
  checked,
  label,
  onChange,
}: {
  checked: boolean;
  label: string;
  onChange: () => void;
}) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      aria-label={label}
      onClick={onChange}
      className={`w-12 h-7 rounded-full p-1 flex transition-colors duration-150 focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary cursor-pointer shrink-0 ${
        checked
          ? 'bg-primary justify-start'
          : 'bg-surface-container-low border border-outline justify-end'
      }`}
    >
      <span
        className={`w-5 h-5 rounded-full transition-colors duration-150 ${
          checked ? 'bg-on-primary' : 'bg-on-surface-variant'
        }`}
      />
    </button>
  );
}

export function SettingsScreen({
  settings,
  onBack,
  onToggleSetting,
  onOpenHelp,
  onResetAll,
}: SettingsScreenProps) {
  const [confirmReset, setConfirmReset] = useState(false);
  const [showAbout, setShowAbout] = useState(false);

  return (
    <div className="relative min-h-screen w-full bg-surface overflow-x-hidden">
      <StarFieldBackdrop />

      <div className="relative z-10 min-h-screen w-full max-w-md md:max-w-lg mx-auto flex flex-col justify-between px-4 py-4 md:py-8 gap-5">
        <div className="flex flex-col gap-5 animate-fade-in">
          {/* Top bar */}
          <header className="flex items-center gap-3">
            <IconButton icon="arrow_forward" label="بازگشت" onClick={onBack} />
            <h1 className="font-headline text-[22px] leading-[30px] font-bold text-on-surface">
              تنظیمات
            </h1>
          </header>

          {/* Toggles Group */}
          <section className="rounded-lg bg-surface-container border border-outline divide-y divide-outline">
            <div className="p-4 flex items-center justify-between gap-3">
              <div className="flex items-center gap-3">
                <Icon
                  name="volume_up"
                  size={22}
                  className={settings.sound ? 'text-primary' : 'text-on-surface-variant'}
                />
                <span className="font-title text-[16px] leading-[24px] font-semibold text-on-surface">
                  صدا
                </span>
              </div>
              <ToggleSwitch
                checked={settings.sound}
                label="صدا"
                onChange={() => onToggleSetting('sound')}
              />
            </div>

            <div className="p-4 flex items-center justify-between gap-3">
              <div className="flex items-center gap-3">
                <Icon
                  name="vibration"
                  size={22}
                  className={settings.vibration ? 'text-primary' : 'text-on-surface-variant'}
                />
                <span className="font-title text-[16px] leading-[24px] font-semibold text-on-surface">
                  لرزش
                </span>
              </div>
              <ToggleSwitch
                checked={settings.vibration}
                label="لرزش"
                onChange={() => onToggleSetting('vibration')}
              />
            </div>

            <div className="p-4 flex items-center justify-between gap-3">
              <div className="flex items-center gap-3">
                <Icon
                  name="motion_photos_off"
                  size={22}
                  className={settings.reducedMotion ? 'text-primary' : 'text-on-surface-variant'}
                />
                <span className="font-title text-[16px] leading-[24px] font-semibold text-on-surface">
                  کاهش حرکت
                </span>
              </div>
              <ToggleSwitch
                checked={settings.reducedMotion}
                label="کاهش حرکت"
                onChange={() => onToggleSetting('reducedMotion')}
              />
            </div>
          </section>

          {/* Info & Help Group */}
          <section className="rounded-lg bg-surface-container border border-outline divide-y divide-outline">
            <button
              type="button"
              onClick={onOpenHelp}
              className="w-full p-4 flex items-center justify-between text-right hover:bg-surface-container-high transition-colors rounded-t-lg cursor-pointer"
            >
              <div className="flex items-center gap-3">
                <Icon name="help" size={22} className="text-tertiary" />
                <span className="font-title text-[16px] leading-[24px] font-semibold text-on-surface">
                  راهنمای بازی
                </span>
              </div>
              <Icon name="chevron_left" size={20} className="text-on-surface-variant" />
            </button>

            <button
              type="button"
              onClick={() => setShowAbout((prev) => !prev)}
              className="w-full p-4 flex items-center justify-between text-right hover:bg-surface-container-high transition-colors rounded-b-lg cursor-pointer"
            >
              <div className="flex items-center gap-3">
                <Icon name="info" size={22} className="text-on-surface-variant" />
                <div className="text-right">
                  <span className="font-title text-[16px] leading-[24px] font-semibold text-on-surface block">
                    درباره بازی
                  </span>
                  <span className="font-label text-[12px] leading-[16px] font-medium text-on-surface-variant">
                    حوری‌واژه • نسخه ۱.۰ آفلاین
                  </span>
                </div>
              </div>
              <Icon
                name={showAbout ? 'expand_more' : 'chevron_left'}
                size={20}
                className="text-on-surface-variant"
              />
            </button>
          </section>

          {showAbout && (
            <section className="rounded-lg bg-surface-container-low border border-outline p-4 animate-fade-in">
              <p className="font-body text-[14px] leading-[22px] text-on-surface-variant text-pretty">
                حوری‌واژه یک بازی آرام و دلنشین اتصال حروف و جدول کلمات فارسی است که به‌صورت کامل
                آفلاین اجرا می‌شود و همه پیشرفت‌ها، سکه‌ها و تنظیمات شما روی همین دستگاه ذخیره
                می‌شوند.
              </p>
            </section>
          )}

          {/* Reset Confirmation Box */}
          {confirmReset && (
            <section className="rounded-lg bg-surface-container-low border border-error/50 p-4 flex flex-col gap-3 animate-fade-in">
              <p className="font-body text-[14px] leading-[22px] text-on-surface">
                همه پیشرفت‌ها و سکه‌ها پاک می‌شوند. مطمئنی؟
              </p>
              <div className="grid grid-cols-2 gap-2">
                <button
                  type="button"
                  onClick={() => setConfirmReset(false)}
                  className="min-h-[44px] rounded-md bg-surface-container text-on-surface border border-outline font-label text-[15px] leading-[20px] font-bold hover:bg-surface-container-high transition-colors cursor-pointer"
                >
                  انصراف
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setConfirmReset(false);
                    onResetAll();
                  }}
                  className="min-h-[44px] rounded-md bg-error text-on-error font-label text-[15px] leading-[20px] font-bold hover:brightness-105 transition-transform active:translate-y-0.5 cursor-pointer"
                >
                  پاک کردن
                </button>
              </div>
            </section>
          )}
        </div>

        {/* Bottom Destructive Action */}
        <footer className="pb-2">
          <button
            type="button"
            onClick={() => setConfirmReset(true)}
            className="w-full inline-flex items-center justify-center gap-2 min-h-[48px] rounded-md bg-surface-container border border-error text-error font-label text-[15px] leading-[20px] font-bold hover:bg-error/10 transition-colors cursor-pointer"
          >
            <Icon name="restart_alt" size={20} />
            <span>شروع دوباره</span>
          </button>
        </footer>
      </div>
    </div>
  );
}
