export interface ChapterInfo {
  id: number;
  title: string;
  icon: string;
  startLevel: number;
  endLevel: number;
  skyColor: string;
  hillBack: string;
  hillFront: string;
  accentColor: string;
  orbColor: string;
}

export const LEVELS_PER_CHAPTER = 100;
export const TOTAL_CHAPTERS = 50;
export const TOTAL_LEVELS = LEVELS_PER_CHAPTER * TOTAL_CHAPTERS;

const CHAPTER_DEFS: Array<{ title: string; icon: string; palette: number }> = [
  { title: 'باغ بهار', icon: 'eco', palette: 0 },
  { title: 'کوچه‌های بارانی', icon: 'water_drop', palette: 1 },
  { title: 'دریای آبی', icon: 'waves', palette: 2 },
  { title: 'جنگل زمرد', icon: 'forest', palette: 3 },
  { title: 'شب‌های کویر', icon: 'nights_stay', palette: 4 },
  { title: 'بام‌های فیروزه', icon: 'location_city', palette: 0 },
  { title: 'چشمه‌های روشن', icon: 'spa', palette: 2 },
  { title: 'قله‌های سفید', icon: 'landscape', palette: 1 },
  { title: 'باغ‌های پاییزی', icon: 'park', palette: 4 },
  { title: 'مه صبحگاهی', icon: 'foggy', palette: 1 },
  { title: 'ستاره‌های دور', icon: 'star', palette: 4 },
  { title: 'ساحل نقره‌ای', icon: 'beach_access', palette: 2 },
  { title: 'دره سکوت', icon: 'terrain', palette: 3 },
  { title: 'بادهای شمال', icon: 'air', palette: 1 },
  { title: 'آفتاب‌گردان', icon: 'wb_sunny', palette: 4 },
  { title: 'باغ انار', icon: 'yard', palette: 0 },
  { title: 'پل‌های کهن', icon: 'architecture', palette: 1 },
  { title: 'آسمان شب', icon: 'dark_mode', palette: 4 },
  { title: 'دشت شقایق', icon: 'local_florist', palette: 0 },
  { title: 'جزیره آرام', icon: 'sailing', palette: 2 },
  { title: 'باران اردیبهشت', icon: 'rainy', palette: 1 },
  { title: 'سایه سرو', icon: 'nature', palette: 3 },
  { title: 'ماه تابان', icon: 'bedtime', palette: 4 },
  { title: 'تالاب نیلوفر', icon: 'water', palette: 2 },
  { title: 'کلبه‌های چوبی', icon: 'cottage', palette: 3 },
  { title: 'خیابان برگ‌ها', icon: 'filter_vintage', palette: 0 },
  { title: 'ابرهای سپید', icon: 'cloud', palette: 1 },
  { title: 'گندم‌زار طلایی', icon: 'grass', palette: 4 },
  { title: 'چراغ‌های شهر', icon: 'light_mode', palette: 4 },
  { title: 'آبشار بلند', icon: 'waterfall_chart', palette: 2 },
  { title: 'کوچه نارنج', icon: 'eco', palette: 0 },
  { title: 'دشت پرستوها', icon: 'flight', palette: 1 },
  { title: 'کاج‌های بلند', icon: 'forest', palette: 3 },
  { title: 'غروب دریا', icon: 'wb_twilight', palette: 4 },
  { title: 'فانوس‌های دریایی', icon: 'lighthouse', palette: 2 },
  { title: 'کوهستان آرام', icon: 'hiking', palette: 3 },
  { title: 'باغ گیلاس', icon: 'local_florist', palette: 0 },
  { title: 'برکه‌های آبی', icon: 'pool', palette: 2 },
  { title: 'سحرگاه کوه', icon: 'wb_iridescent', palette: 1 },
  { title: 'شبنم گل', icon: 'dew_point', palette: 0 },
  { title: 'بیشه سبز', icon: 'park', palette: 3 },
  { title: 'موج‌های آرام', icon: 'waves', palette: 2 },
  { title: 'شفق شمالی', icon: 'flare', palette: 4 },
  { title: 'چمنزار بهاری', icon: 'grass', palette: 0 },
  { title: 'نارون‌های کهن', icon: 'nature_people', palette: 3 },
  { title: 'باران ستاره', icon: 'auto_awesome', palette: 4 },
  { title: 'بندرگاه قدیمی', icon: 'anchor', palette: 2 },
  { title: 'افق روشن', icon: 'brightness_5', palette: 1 },
  { title: 'باغ خیال', icon: 'psychology', palette: 0 },
  { title: 'قله واژه‌ها', icon: 'emoji_events', palette: 4 },
];

const PALETTES = [
  { skyColor: '#30205D', hillBack: '#151A32', hillFront: '#005048', accentColor: '#35D9C5', orbColor: '#FFC857' },
  { skyColor: '#1E254D', hillBack: '#151A32', hillFront: '#2A2F48', accentColor: '#35D9C5', orbColor: '#B4FFF1' },
  { skyColor: '#12294A', hillBack: '#10152D', hillFront: '#005048', accentColor: '#35D9C5', orbColor: '#FFDEA4' },
  { skyColor: '#1B2D3E', hillBack: '#10152D', hillFront: '#005048', accentColor: '#35D9C5', orbColor: '#FFC857' },
  { skyColor: '#352562', hillBack: '#151A32', hillFront: '#2A2F48', accentColor: '#FFC857', orbColor: '#FFC857' },
];

export const CHAPTERS: ChapterInfo[] = CHAPTER_DEFS.map((def, idx) => {
  const id = idx + 1;
  const pal = PALETTES[def.palette % PALETTES.length];
  return {
    id,
    title: def.title,
    icon: def.icon,
    startLevel: idx * LEVELS_PER_CHAPTER + 1,
    endLevel: id * LEVELS_PER_CHAPTER,
    ...pal,
  };
});

export function getChapterForLevel(level: number): ChapterInfo {
  const clamped = Math.max(1, Math.min(TOTAL_LEVELS, level));
  const chapterIndex = Math.floor((clamped - 1) / LEVELS_PER_CHAPTER);
  return CHAPTERS[chapterIndex] ?? CHAPTERS[0];
}

export function getChapterById(id: number): ChapterInfo {
  const clamped = Math.max(1, Math.min(TOTAL_CHAPTERS, id));
  return CHAPTERS[clamped - 1] ?? CHAPTERS[0];
}
