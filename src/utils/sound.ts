let audioCtx: AudioContext | null = null;

function getAudioContext(): AudioContext | null {
  if (typeof window === 'undefined') return null;
  const Ctx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
  if (!Ctx) return null;
  if (!audioCtx) {
    audioCtx = new Ctx();
  }
  if (audioCtx.state === 'suspended') {
    audioCtx.resume().catch(() => {});
  }
  return audioCtx;
}

function playTone(
  frequency: number,
  duration: number,
  type: OscillatorType = 'sine',
  volume = 0.08,
  delay = 0,
): void {
  const ctx = getAudioContext();
  if (!ctx) return;

  const start = ctx.currentTime + delay;
  const osc = ctx.createOscillator();
  const gain = ctx.createGain();

  osc.type = type;
  osc.frequency.setValueAtTime(frequency, start);

  gain.gain.setValueAtTime(0.0001, start);
  gain.gain.exponentialRampToValueAtTime(volume, start + 0.015);
  gain.gain.exponentialRampToValueAtTime(0.0001, start + duration);

  osc.connect(gain);
  gain.connect(ctx.destination);

  osc.start(start);
  osc.stop(start + duration + 0.02);
}

const PENTATONIC = [392.0, 440.0, 523.25, 587.33, 659.25, 783.99, 880.0];

export function playTileSelect(stepIndex: number, enabled: boolean): void {
  if (!enabled) return;
  const freq = PENTATONIC[Math.min(stepIndex, PENTATONIC.length - 1)] ?? 523.25;
  playTone(freq, 0.11, 'triangle', 0.08);
}

export function playWordSuccess(enabled: boolean): void {
  if (!enabled) return;
  playTone(523.25, 0.18, 'triangle', 0.09, 0);
  playTone(659.25, 0.18, 'triangle', 0.09, 0.07);
  playTone(783.99, 0.26, 'sine', 0.1, 0.14);
}

export function playBonusWord(enabled: boolean): void {
  if (!enabled) return;
  playTone(659.25, 0.14, 'sine', 0.08, 0);
  playTone(880.0, 0.22, 'sine', 0.09, 0.08);
}

export function playWordError(enabled: boolean): void {
  if (!enabled) return;
  playTone(210, 0.16, 'sine', 0.08, 0);
  playTone(175, 0.2, 'sine', 0.07, 0.08);
}

export function playAlreadyFound(enabled: boolean): void {
  if (!enabled) return;
  playTone(349.23, 0.12, 'triangle', 0.06, 0);
  playTone(329.63, 0.14, 'triangle', 0.06, 0.07);
}

export function playHintReveal(enabled: boolean): void {
  if (!enabled) return;
  playTone(587.33, 0.16, 'sine', 0.08, 0);
  playTone(880.0, 0.26, 'sine', 0.08, 0.09);
}

export function playShuffle(enabled: boolean): void {
  if (!enabled) return;
  playTone(320, 0.07, 'triangle', 0.05, 0);
  playTone(430, 0.07, 'triangle', 0.05, 0.045);
}

export function playButtonTap(enabled: boolean): void {
  if (!enabled) return;
  playTone(480, 0.055, 'sine', 0.045, 0);
}

export function playLevelComplete(enabled: boolean): void {
  if (!enabled) return;
  playTone(523.25, 0.2, 'triangle', 0.09, 0);
  playTone(659.25, 0.2, 'triangle', 0.09, 0.09);
  playTone(783.99, 0.22, 'triangle', 0.1, 0.18);
  playTone(1046.5, 0.45, 'sine', 0.11, 0.28);
}

export function triggerHaptic(pattern: number | number[], enabled: boolean): void {
  if (!enabled) return;
  if (typeof navigator !== 'undefined' && typeof navigator.vibrate === 'function') {
    try {
      navigator.vibrate(pattern);
    } catch {
      // Ignore unsupported vibration errors
    }
  }
}
