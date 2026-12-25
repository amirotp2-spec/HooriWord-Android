import React from 'react';
import { toPersianDigits } from '../utils/persian';

export function Icon({
  name,
  className = '',
  filled = false,
  size,
}: {
  name: string;
  className?: string;
  filled?: boolean;
  size?: number;
}) {
  return (
    <span
      className={`material-symbols-outlined ${filled ? 'icon-filled' : ''} ${className}`}
      style={size ? { fontSize: `${size}px` } : undefined}
      aria-hidden="true"
    >
      {name}
    </span>
  );
}

export function CoinBadge({ coins, className = '' }: { coins: number; className?: string }) {
  return (
    <span
      role="status"
      aria-label={`${toPersianDigits(coins)} سکه`}
      className={`inline-flex items-center gap-gutter-xs px-gutter-md py-gutter-xs rounded-full bg-surface-container border border-tertiary text-tertiary font-label shrink-0 whitespace-nowrap ${className}`}
    >
      <Icon name="stars" size={18} filled />
      <span className="text-[13px] leading-[18px] font-semibold tabular-nums">
        {toPersianDigits(coins)}
      </span>
    </span>
  );
}

export function IconButton({
  icon,
  label,
  onClick,
  className = '',
}: {
  icon: string;
  label: string;
  onClick: () => void;
  className?: string;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      aria-label={label}
      className={`inline-flex items-center justify-center w-11 h-11 rounded-full bg-surface-container text-on-surface border border-outline transition-transform duration-100 hover:bg-surface-container-high active:translate-y-0.5 focus-visible:outline focus-visible:outline-2 focus-visible:outline-tertiary shrink-0 ${className}`}
    >
      <Icon name={icon} size={22} />
    </button>
  );
}

export function ChapterIllustration({
  skyColor,
  hillBack,
  hillFront,
  accentColor,
  orbColor,
  variant = 0,
  className = '',
}: {
  skyColor: string;
  hillBack: string;
  hillFront: string;
  accentColor: string;
  orbColor: string;
  variant?: number;
  className?: string;
}) {
  const v = variant % 4;
  return (
    <svg
      className={`w-full h-full ${className}`}
      viewBox="0 0 360 176"
      fill="none"
      preserveAspectRatio="xMidYMid slice"
      aria-hidden="true"
    >
      <rect width="360" height="176" fill={skyColor} />
      {/* Glowing moon / orb */}
      <circle cx={v === 1 ? 74 : 290} cy={v === 2 ? 52 : 44} r="24" fill={orbColor} opacity="0.9" />
      <circle cx={v === 1 ? 74 : 290} cy={v === 2 ? 52 : 44} r="36" fill={orbColor} opacity="0.18" />

      {/* Back hill ridge */}
      <path
        d={
          v === 2
            ? 'M0 132C70 118 140 144 210 124C280 106 320 128 360 120V176H0V132Z'
            : 'M0 140C60 112 120 120 180 132C240 144 300 116 360 126V176H0V140Z'
        }
        fill={hillBack}
      />

      {/* Front hill ridge */}
      <path
        d={
          v === 1
            ? 'M0 152C60 140 140 154 220 140C290 128 330 148 360 144V176H0V152Z'
            : 'M0 154C80 136 160 152 240 142C290 136 330 144 360 148V176H0V154Z'
        }
        fill={hillFront}
      />

      {/* Signature botanical / lantern accents matching Stitch Chapter 1 card */}
      {v === 0 && (
        <>
          <circle cx="92" cy="112" r="28" fill={accentColor} opacity="0.25" />
          <circle cx="92" cy="112" r="18" fill={accentColor} opacity="0.85" />
          <rect x="89" y="126" width="6" height="26" rx="3" fill={orbColor} />
          <circle cx="136" cy="124" r="14" fill={accentColor} opacity="0.65" />
          <rect x="133.5" y="135" width="5" height="20" rx="2.5" fill={orbColor} opacity="0.8" />
        </>
      )}

      {v === 1 && (
        <>
          <line x1="168" y1="18" x2="152" y2="54" stroke={accentColor} strokeWidth="2" strokeLinecap="round" opacity="0.55" />
          <line x1="214" y1="32" x2="198" y2="68" stroke={accentColor} strokeWidth="2" strokeLinecap="round" opacity="0.45" />
          <line x1="268" y1="22" x2="252" y2="58" stroke={orbColor} strokeWidth="2" strokeLinecap="round" opacity="0.4" />
          <line x1="122" y1="68" x2="108" y2="96" stroke={accentColor} strokeWidth="2" strokeLinecap="round" opacity="0.35" />
        </>
      )}

      {v === 2 && (
        <>
          <path d="M24 156C56 146 92 146 124 156" stroke={accentColor} strokeWidth="3" strokeLinecap="round" opacity="0.65" />
          <path d="M168 158C204 148 242 148 278 158" stroke={accentColor} strokeWidth="3" strokeLinecap="round" opacity="0.55" />
          <path d="M98 142C126 134 156 134 184 142" stroke={orbColor} strokeWidth="2.5" strokeLinecap="round" opacity="0.4" />
        </>
      )}

      {v === 3 && (
        <>
          <path d="M74 142L92 92L110 142H74Z" fill={accentColor} opacity="0.8" />
          <rect x="89" y="140" width="6" height="16" rx="2" fill={orbColor} opacity="0.85" />
          <path d="M118 144L132 106L146 144H118Z" fill={accentColor} opacity="0.55" />
          <path d="M250 142L268 96L286 142H250Z" fill={accentColor} opacity="0.65" />
        </>
      )}

      {/* Ambient stars */}
      <circle cx="54" cy="48" r="2" fill="#F7F4FF" />
      <circle cx="164" cy="34" r="2" fill={orbColor} />
      <circle cx="212" cy="62" r="1.5" fill="#F7F4FF" />
      <circle cx="326" cy="92" r="1.5" fill={accentColor} opacity="0.85" />
    </svg>
  );
}

export function StarFieldBackdrop({ dense = false }: { dense?: boolean }) {
  return (
    <>
      <div
        className="pointer-events-none fixed inset-0 bg-[radial-gradient(circle_at_50%_22%,rgba(48,32,93,0.72)_0%,rgba(16,21,45,0)_65%)]"
        aria-hidden="true"
      />
      <svg
        className={`pointer-events-none fixed inset-0 w-full h-full ${dense ? 'opacity-75' : 'opacity-45'}`}
        viewBox="0 0 800 800"
        preserveAspectRatio="xMidYMid slice"
        fill="none"
        aria-hidden="true"
      >
        <circle cx="96" cy="110" r="2.2" fill="#FFC857" />
        <circle cx="690" cy="88" r="2" fill="#35D9C5" />
        <circle cx="590" cy="210" r="1.6" fill="#F7F4FF" />
        <circle cx="160" cy="260" r="1.9" fill="#35D9C5" />
        <circle cx="720" cy="360" r="2.2" fill="#FFC857" />
        <circle cx="84" cy="490" r="1.6" fill="#F7F4FF" />
        <circle cx="420" cy="140" r="1.4" fill="#F7F4FF" opacity="0.8" />
        <circle cx="240" cy="640" r="1.8" fill="#FFC857" opacity="0.7" />
        <circle cx="630" cy="620" r="2" fill="#35D9C5" opacity="0.6" />
        <path d="M398 52L401 60L409 63L401 66L398 74L395 66L387 63L395 60Z" fill="#FFC857" opacity="0.85" />
        <path d="M640 156L642 162L648 164L642 166L640 172L638 166L632 164L638 162Z" fill="#35D9C5" opacity="0.75" />
        {dense && (
          <>
            <path d="M138 358L140 364L146 366L140 368L138 374L136 368L130 366L136 364Z" fill="#FFC857" opacity="0.65" />
            <circle cx="510" cy="440" r="1.5" fill="#F7F4FF" opacity="0.7" />
            <circle cx="320" cy="520" r="2" fill="#35D9C5" opacity="0.55" />
          </>
        )}
      </svg>
    </>
  );
}
