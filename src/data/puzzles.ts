import { canBuildFromLetters, normalizePersian, seededRandom, shuffleArray } from '../utils/persian';

export type Direction = 'H' | 'V';

export interface PlacedWord {
  word: string;
  row: number;
  col: number;
  dir: Direction;
}

export interface GridCellData {
  row: number;
  col: number;
  letter: string;
  wordIndices: number[];
}

export interface LevelPuzzle {
  levelNumber: number;
  letters: string[];
  words: PlacedWord[];
  bonusWords: string[];
  rows: number;
  cols: number;
  cells: GridCellData[];
  cellMap: Record<string, GridCellData>;
}

interface WordPack {
  letters: string[];
  words: string[];
  bonusWords: string[];
}

/**
 * Curated bank of authentic, common Persian word packs.
 * Every target word and bonus word is verified to be constructible from `letters`.
 */
const WORD_PACKS: WordPack[] = [
  // Pack 0 — Exact Stitch Gameplay Level 1 puzzle!
  {
    letters: ['ب', 'ا', 'ر', 'ن'],
    words: ['بار', 'ران', 'ناب'],
    bonusWords: ['ابر', 'نار', 'بان', 'بر', 'نر', 'اب'],
  },
  // Pack 1
  {
    letters: ['س', 'ا', 'ر', 'ب'],
    words: ['سرب', 'بار', 'ابر', 'سار'],
    bonusWords: ['سر', 'بر', 'رس', 'اب'],
  },
  // Pack 2
  {
    letters: ['م', 'ا', 'د', 'ر'],
    words: ['مادر', 'دام', 'رام', 'مرد'],
    bonusWords: ['دار', 'مار', 'رم', 'در', 'رد'],
  },
  // Pack 3
  {
    letters: ['ن', 'ا', 'م', 'ه'],
    words: ['نامه', 'ماه', 'نام', 'نهم'],
    bonusWords: ['مه', 'نم', 'من', 'اه'],
  },
  // Pack 4
  {
    letters: ['د', 'س', 'ت', 'ا'],
    words: ['دست', 'ساد', 'است', 'تاس'],
    bonusWords: ['سد', 'ست', 'تا', 'اد'],
  },
  // Pack 5
  {
    letters: ['ش', 'ب', 'ا', 'ر'],
    words: ['بارش', 'بار', 'ابر', 'شب'],
    bonusWords: ['شر', 'رش', 'بر', 'اب'],
  },
  // Pack 6
  {
    letters: ['گ', 'ل', 'ا', 'ب'],
    words: ['گلاب', 'بال', 'گال', 'گل'],
    bonusWords: ['لب', 'اب', 'لا'],
  },
  // Pack 7
  {
    letters: ['ب', 'ا', 'غ', 'ن'],
    words: ['باغ', 'ناب', 'بان', 'اب'],
    bonusWords: ['با', 'ان'],
  },
  // Pack 8
  {
    letters: ['ک', 'ت', 'ا', 'ب'],
    words: ['کتاب', 'تاب', 'باک', 'کت'],
    bonusWords: ['تک', 'تب', 'اب', 'تا'],
  },
  // Pack 9
  {
    letters: ['س', 'ت', 'ا', 'ر'],
    words: ['راست', 'تار', 'سار', 'تاس'],
    bonusWords: ['سر', 'تر', 'رس', 'ست'],
  },
  // Pack 10
  {
    letters: ['ش', 'ا', 'ع', 'ر'],
    words: ['شاعر', 'شعر', 'عار', 'شر'],
    bonusWords: ['رش', 'عش', 'را'],
  },
  // Pack 11
  {
    letters: ['خ', 'ا', 'ن', 'ه'],
    words: ['خانه', 'خان', 'اهن', 'نه'],
    bonusWords: ['نا', 'ان', 'خا'],
  },
  // Pack 12
  {
    letters: ['پ', 'ا', 'ر', 'ک'],
    words: ['پارک', 'پاک', 'کار', 'پر'],
    bonusWords: ['پا', 'کر', 'ار', 'را'],
  },
  // Pack 13
  {
    letters: ['س', 'ا', 'ع', 'ت'],
    words: ['ساعت', 'تاس', 'ست', 'تا'],
    bonusWords: ['ات', 'اس'],
  },
  // Pack 14
  {
    letters: ['ب', 'ه', 'ا', 'ر'],
    words: ['بهار', 'بار', 'راه', 'بره'],
    bonusWords: ['ابر', 'بهر', 'بر', 'ره', 'هر', 'اب'],
  },
  // Pack 15
  {
    letters: ['م', 'ه', 'ر', 'ا'],
    words: ['مهر', 'ماه', 'رام', 'راه'],
    bonusWords: ['هم', 'رم', 'ره', 'هر', 'مار'],
  },
  // Pack 16
  {
    letters: ['ش', 'ه', 'ر', 'ا'],
    words: ['شهر', 'راه', 'شاه', 'شر'],
    bonusWords: ['ره', 'هر', 'ار', 'اش'],
  },
  // Pack 17
  {
    letters: ['د', 'ر', 'ی', 'ا'],
    words: ['دریا', 'یار', 'دار', 'دیر'],
    bonusWords: ['در', 'رد', 'ید', 'ری'],
  },
  // Pack 18
  {
    letters: ['ب', 'ا', 'ر', 'ا', 'ن'],
    words: ['باران', 'بار', 'ران', 'ناب', 'انار'],
    bonusWords: ['ابر', 'نار', 'بان', 'بر', 'نر', 'ارن'],
  },
  // Pack 19
  {
    letters: ['ز', 'م', 'ی', 'ن'],
    words: ['زمین', 'زین', 'نم', 'میز'],
    bonusWords: ['من', 'نی', 'زن', 'یم'],
  },
  // Pack 20
  {
    letters: ['آ', 'س', 'م', 'ا', 'ن'],
    words: ['اسمان', 'سمان', 'نام', 'سان', 'مان'],
    bonusWords: ['سم', 'من', 'نم', 'ام'],
  },
  // Pack 21
  {
    letters: ['پ', 'ر', 'و', 'ا', 'ز'],
    words: ['پرواز', 'راز', 'روز', 'واز', 'پوز'],
    bonusWords: ['پر', 'پز', 'رو', 'ور', 'زور'],
  },
  // Pack 22
  {
    letters: ['س', 'ب', 'ز', 'ه'],
    words: ['سبزه', 'سبز', 'زبه', 'بز'],
    bonusWords: ['سه', 'زه', 'به'],
  },
  // Pack 23
  {
    letters: ['ن', 'س', 'ی', 'م'],
    words: ['نسیم', 'سیم', 'سین', 'منی'],
    bonusWords: ['سم', 'من', 'نم', 'سن', 'سی'],
  },
  // Pack 24
  {
    letters: ['گ', 'ف', 'ت', 'ا', 'ر'],
    words: ['گفتار', 'رفت', 'تار', 'گار', 'فتر'],
    bonusWords: ['تر', 'گر', 'رگ', 'فر', 'تف'],
  },
  // Pack 25
  {
    letters: ['چ', 'ش', 'م', 'ا', 'ن'],
    words: ['چشمان', 'چشم', 'شام', 'نام', 'مان'],
    bonusWords: ['شم', 'من', 'نم', 'چم'],
  },
  // Pack 26
  {
    letters: ['د', 'ا', 'ن', 'ش'],
    words: ['دانش', 'شاد', 'شان', 'دان'],
    bonusWords: ['شد', 'نش', 'نا', 'ان'],
  },
  // Pack 27
  {
    letters: ['ب', 'و', 'س', 'ت', 'ا', 'ن'],
    words: ['بوستان', 'تاب', 'سوت', 'نان', 'بان'],
    bonusWords: ['بست', 'تاس', 'ناب', 'سنت', 'نو', 'تو'],
  },
  // Pack 28
  {
    letters: ['ف', 'ر', 'ه', 'ن', 'گ'],
    words: ['فرهنگ', 'رنگ', 'نهر', 'گره', 'فر'],
    bonusWords: ['ره', 'هر', 'نه', 'هنر'],
  },
  // Pack 29
  {
    letters: ['م', 'ی', 'د', 'ا', 'ن'],
    words: ['میدان', 'دام', 'نام', 'دان', 'یمن'],
    bonusWords: ['مین', 'مد', 'نم', 'من', 'ید'],
  },
  // Pack 30
  {
    letters: ['خ', 'و', 'ش', 'ح', 'ا', 'ل'],
    words: ['خوشحال', 'حال', 'خوش', 'لاح', 'شال'],
    bonusWords: ['حل', 'خل', 'خو', 'شو', 'حول'],
  },
  // Pack 31
  {
    letters: ['س', 'ا', 'ح', 'ل'],
    words: ['ساحل', 'حال', 'سال', 'سل'],
    bonusWords: ['حل', 'لس', 'لا'],
  },
  // Pack 32
  {
    letters: ['ش', 'م', 'س', 'ا'],
    words: ['شمس', 'شام', 'سام', 'ماش'],
    bonusWords: ['شم', 'سم', 'اش', 'اس'],
  },
  // Pack 33
  {
    letters: ['ک', 'ل', 'ی', 'د'],
    words: ['کلید', 'دیک', 'لید', 'کد'],
    bonusWords: ['دل', 'کل', 'ید', 'دی'],
  },
  // Pack 34
  {
    letters: ['پ', 'ن', 'ج', 'ر', 'ه'],
    words: ['پنجره', 'پنج', 'رنج', 'نهر', 'پر'],
    bonusWords: ['ره', 'هر', 'نه', 'جر'],
  },
  // Pack 35
  {
    letters: ['ق', 'ل', 'م', 'ا'],
    words: ['قلم', 'مال', 'قام', 'لام'],
    bonusWords: ['قم', 'لا', 'ما', 'قل'],
  },
  // Pack 36
  {
    letters: ['ش', 'ی', 'ر', 'ی', 'ن'],
    words: ['شیرین', 'شیر', 'ریش', 'نیر', 'نی'],
    bonusWords: ['شر', 'رش', 'ری', 'نر'],
  },
  // Pack 37
  {
    letters: ['خ', 'و', 'ر', 'ش', 'ی', 'د'],
    words: ['خورشید', 'شور', 'شیر', 'دور', 'رود'],
    bonusWords: ['خور', 'در', 'رد', 'رو', 'دو', 'ری'],
  },
  // Pack 38
  {
    letters: ['ر', 'ن', 'گ', 'ی', 'ن'],
    words: ['رنگین', 'رنگ', 'نیر', 'گیر', 'نگر'],
    bonusWords: ['رگ', 'گر', 'نر', 'نی', 'ری'],
  },
  // Pack 39
  {
    letters: ['ت', 'ب', 'س', 'م'],
    words: ['تبسم', 'سمت', 'مبت', 'بست'],
    bonusWords: ['تب', 'سم', 'ست', 'تم'],
  },
  // Pack 40
  {
    letters: ['د', 'ف', 'ت', 'ر'],
    words: ['دفتر', 'رفت', 'درف', 'فرد'],
    bonusWords: ['در', 'رد', 'تر', 'فر', 'دف'],
  },
  // Pack 41
  {
    letters: ['ن', 'و', 'ر', 'و', 'ز'],
    words: ['نوروز', 'نور', 'روز', 'زور', 'وزن'],
    bonusWords: ['رو', 'نو', 'زن', 'ور'],
  },
  // Pack 42
  {
    letters: ['پ', 'ر', 'د', 'ه'],
    words: ['پرده', 'پدر', 'درد', 'ره'],
    bonusWords: ['در', 'رد', 'پر', 'ده', 'هر'],
  },
  // Pack 43
  {
    letters: ['ک', 'و', 'چ', 'ه'],
    words: ['کوچه', 'کوچ', 'وچ', 'چک'],
    bonusWords: ['کوه', 'هو', 'وه'],
  },
  // Pack 44
  {
    letters: ['ل', 'ب', 'خ', 'ن', 'د'],
    words: ['لبخند', 'بند', 'بلد', 'خل'],
    bonusWords: ['لب', 'دل', 'ند', 'بن'],
  },
  // Pack 45
  {
    letters: ['ج', 'ن', 'گ', 'ل'],
    words: ['جنگل', 'لنگ', 'گنج', 'جل'],
    bonusWords: ['گل', 'لج', 'نگ'],
  },
  // Pack 46
  {
    letters: ['ط', 'ل', 'و', 'ع'],
    words: ['طلوع', 'لعل', 'طول', 'علو'],
    bonusWords: ['لو', 'طو', 'عل'],
  },
  // Pack 47
  {
    letters: ['م', 'و', 'ج', 'ا', 'ن'],
    words: ['موج', 'جام', 'نام', 'مان', 'جان'],
    bonusWords: ['من', 'نم', 'جو', 'مو'],
  },
  // Pack 48
  {
    letters: ['س', 'ر', 'و', 'ش'],
    words: ['سروش', 'سور', 'شور', 'سر'],
    bonusWords: ['شر', 'رو', 'رس', 'ور', 'شو'],
  },
  // Pack 49
  {
    letters: ['ا', 'م', 'ی', 'د'],
    words: ['امید', 'مید', 'دام', 'ید'],
    bonusWords: ['دی', 'دم', 'مد', 'ما'],
  },
  // Pack 50
  {
    letters: ['ن', 'س', 'ت', 'ر', 'ن'],
    words: ['نسترن', 'سنت', 'تنس', 'نترس', 'سر'],
    bonusWords: ['تر', 'نر', 'سن', 'ست', 'تن'],
  },
  // Pack 51
  {
    letters: ['گ', 'ل', 'د', 'ا', 'ن'],
    words: ['گلدان', 'گال', 'دان', 'لنگ', 'دال'],
    bonusWords: ['گل', 'دل', 'ند', 'نا'],
  },
  // Pack 52
  {
    letters: ['ب', 'ا', 'د', 'ب', 'ا', 'ن'],
    words: ['بادبان', 'باد', 'ناب', 'دان', 'بان'],
    bonusWords: ['اب', 'با', 'ند', 'باب'],
  },
  // Pack 53
  {
    letters: ['ش', 'ب', 'ن', 'م'],
    words: ['شبنم', 'شب', 'نم', 'من'],
    bonusWords: ['شم', 'بن', 'نش'],
  },
  // Pack 54
  {
    letters: ['ص', 'ب', 'ح', 'ا'],
    words: ['صبح', 'صاح', 'حاب', 'حب'],
    bonusWords: ['با', 'اب', 'صح'],
  },
  // Pack 55
  {
    letters: ['غ', 'ز', 'ل', 'ا'],
    words: ['غزل', 'زال', 'لغز', 'لا'],
    bonusWords: ['از', 'گل', 'ال'],
  },
  // Pack 56
  {
    letters: ['پ', 'ی', 'ا', 'م'],
    words: ['پیام', 'پای', 'می', 'پم'],
    bonusWords: ['پا', 'ما', 'یا', 'یم'],
  },
  // Pack 57
  {
    letters: ['د', 'ا', 'س', 'ت', 'ا', 'ن'],
    words: ['داستان', 'دست', 'دان', 'سان', 'تاس'],
    bonusWords: ['ست', 'سد', 'تا', 'تن', 'است'],
  },
  // Pack 58
  {
    letters: ['ک', 'و', 'ه', 'س', 'ت', 'ا', 'ن'],
    words: ['کوهستان', 'کوه', 'سنت', 'تاس', 'هست'],
    bonusWords: ['تک', 'ست', 'تن', 'نو', 'سو'],
  },
  // Pack 59
  {
    letters: ['ب', 'ل', 'و', 'ر'],
    words: ['بلور', 'بور', 'رول', 'لب'],
    bonusWords: ['بر', 'رو', 'ور', 'لو'],
  },
];

// Sanitize packs once so every word is strictly buildable from its letters (without duplicate typos)
function getVerifiedPack(pack: WordPack): WordPack {
  const letters = pack.letters.map(normalizePersian);
  const validWords = Array.from(
    new Set(pack.words.map(normalizePersian).filter((w) => w.length >= 2 && canBuildFromLetters(w, letters))),
  );
  const targetSet = new Set(validWords);
  const validBonus = Array.from(
    new Set(
      pack.bonusWords
        .map(normalizePersian)
        .filter((w) => w.length >= 2 && !targetSet.has(w) && canBuildFromLetters(w, letters)),
    ),
  );
  return { letters, words: validWords, bonusWords: validBonus };
}

const VERIFIED_PACKS = WORD_PACKS.map(getVerifiedPack).filter((p) => p.words.length >= 2);

const cellKey = (row: number, col: number) => `${row},${col}`;

/**
 * Places words onto an integer coordinate grid with valid crossword intersections
 * and NO accidental parallel adjacency creating invalid words.
 */
function buildCrosswordLayout(words: string[], seed: number): PlacedWord[] {
  const rand = seededRandom(seed);
  const sorted = [...words].sort((a, b) => b.length - a.length);
  const grid = new Map<string, string>();
  const placed: PlacedWord[] = [];

  const placeOnGrid = (word: string, row: number, col: number, dir: Direction) => {
    for (let i = 0; i < word.length; i++) {
      const r = dir === 'H' ? row : row + i;
      const c = dir === 'H' ? col + i : col;
      grid.set(cellKey(r, c), word[i]);
    }
    placed.push({ word, row, col, dir });
  };

  const canPlace = (word: string, row: number, col: number, dir: Direction): boolean => {
    // Check cell right before start and right after end
    const beforeR = dir === 'H' ? row : row - 1;
    const beforeC = dir === 'H' ? col - 1 : col;
    const afterR = dir === 'H' ? row : row + word.length;
    const afterC = dir === 'H' ? col + word.length : col;
    if (grid.has(cellKey(beforeR, beforeC)) || grid.has(cellKey(afterR, afterC))) {
      return false;
    }

    let intersections = 0;
    for (let i = 0; i < word.length; i++) {
      const r = dir === 'H' ? row : row + i;
      const c = dir === 'H' ? col + i : col;
      const existing = grid.get(cellKey(r, c));

      if (existing !== undefined) {
        if (existing !== word[i]) return false;
        intersections++;
      } else {
        // Ensure perpendicular neighbors are empty so parallel words never fuse
        const side1 = dir === 'H' ? cellKey(r - 1, c) : cellKey(r, c - 1);
        const side2 = dir === 'H' ? cellKey(r + 1, c) : cellKey(r, c + 1);
        if (grid.has(side1) || grid.has(side2)) return false;
      }
    }
    return intersections > 0;
  };

  if (sorted.length === 0) return [];

  const firstDir: Direction = rand() > 0.35 ? 'H' : 'V';
  placeOnGrid(sorted[0], 0, 0, firstDir);

  const remaining = sorted.slice(1);
  for (const word of remaining) {
    let best: { row: number; col: number; dir: Direction; score: number } | null = null;

    for (const p of placed) {
      const tryDir: Direction = p.dir === 'H' ? 'V' : 'H';
      for (let pi = 0; pi < p.word.length; pi++) {
        for (let wi = 0; wi < word.length; wi++) {
          if (p.word[pi] !== word[wi]) continue;
          const intersectR = p.dir === 'H' ? p.row : p.row + pi;
          const intersectC = p.dir === 'H' ? p.col + pi : p.col;
          const startR = tryDir === 'H' ? intersectR : intersectR - wi;
          const startC = tryDir === 'H' ? intersectC - wi : intersectC;

          if (canPlace(word, startR, startC, tryDir)) {
            const score = rand() * 10;
            if (!best || score > best.score) {
              best = { row: startR, col: startC, dir: tryDir, score };
            }
          }
        }
      }
    }

    if (best) {
      placeOnGrid(word, best.row, best.col, best.dir);
    }
  }

  return placed;
}

function finalizePuzzle(
  levelNumber: number,
  letters: string[],
  placedWords: PlacedWord[],
  bonusWords: string[],
): LevelPuzzle {
  let minR = Infinity;
  let minC = Infinity;
  let maxR = -Infinity;
  let maxC = -Infinity;

  for (const pw of placedWords) {
    for (let i = 0; i < pw.word.length; i++) {
      const r = pw.dir === 'H' ? pw.row : pw.row + i;
      const c = pw.dir === 'H' ? pw.col + i : pw.col;
      if (r < minR) minR = r;
      if (c < minC) minC = c;
      if (r > maxR) maxR = r;
      if (c > maxC) maxC = c;
    }
  }

  const normalizedWords: PlacedWord[] = placedWords.map((pw) => ({
    ...pw,
    row: pw.row - minR,
    col: pw.col - minC,
  }));

  const rows = maxR - minR + 1;
  const cols = maxC - minC + 1;
  const cellMap: Record<string, GridCellData> = {};

  normalizedWords.forEach((pw, wordIdx) => {
    for (let i = 0; i < pw.word.length; i++) {
      const r = pw.dir === 'H' ? pw.row : pw.row + i;
      const c = pw.dir === 'H' ? pw.col + i : pw.col;
      const key = cellKey(r, c);
      if (!cellMap[key]) {
        cellMap[key] = {
          row: r,
          col: c,
          letter: pw.word[i],
          wordIndices: [wordIdx],
        };
      } else {
        cellMap[key].wordIndices.push(wordIdx);
      }
    }
  });

  return {
    levelNumber,
    letters,
    words: normalizedWords,
    bonusWords,
    rows,
    cols,
    cells: Object.values(cellMap),
    cellMap,
  };
}

const puzzleCache = new Map<number, LevelPuzzle>();

export function getPuzzleForLevel(levelNumber: number): LevelPuzzle {
  const safeLevel = Math.max(1, Math.min(5000, Math.floor(levelNumber)));
  const cached = puzzleCache.get(safeLevel);
  if (cached) return cached;

  // Level 1 matches the exact Stitch Gameplay HTML design: بار, ران, ناب
  // Wheel order clockwise starting at top: ر, ا, ن, ب
  if (safeLevel === 1) {
    const level1 = finalizePuzzle(
      1,
      ['ر', 'ا', 'ن', 'ب'],
      [
        { word: 'بار', row: 0, col: 0, dir: 'H' },
        { word: 'ران', row: 0, col: 2, dir: 'V' },
        { word: 'ناب', row: 2, col: 2, dir: 'H' },
      ],
      ['ابر', 'نار', 'بان', 'بر', 'نر', 'اب'],
    );
    puzzleCache.set(1, level1);
    return level1;
  }

  // Deterministic progression across all 5,000 levels using the curated Persian word bank
  const packIndex = (safeLevel - 1) % VERIFIED_PACKS.length;
  const pack = VERIFIED_PACKS[packIndex];
  const cycle = Math.floor((safeLevel - 1) / VERIFIED_PACKS.length);
  const rand = seededRandom(safeLevel * 7919 + cycle * 31);

  const letters = shuffleArray(pack.letters, rand);
  const targetPlaced = buildCrosswordLayout(pack.words, safeLevel * 3571 + 17);

  // Fallback in case no intersection found for a rare pack
  const safePlaced: PlacedWord[] =
    targetPlaced.length >= 2
      ? targetPlaced
      : pack.words.slice(0, 3).map((word, idx) => ({ word, row: idx * 2, col: 0, dir: 'H' }));

  const placedSet = new Set(safePlaced.map((p) => p.word));
  const extraFromPack = pack.words.filter((w) => !placedSet.has(w));
  const bonusWords = Array.from(new Set([...pack.bonusWords, ...extraFromPack]));

  const puzzle = finalizePuzzle(safeLevel, letters, safePlaced, bonusWords);
  puzzleCache.set(safeLevel, puzzle);
  return puzzle;
}
