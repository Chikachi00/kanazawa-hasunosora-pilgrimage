import type { RegionConfig, Spot } from '../types';

// Common Japanese Shinjitai / Traditional Chinese -> Simplified Chinese folding map
const KANJI_FOLD_MAP: Record<string, string> = {
  '沢': '泽', '澤': '泽',
  '駅': '站', '驛': '站',
  '園': '园', '館': '馆', '場': '场', '橋': '桥',
  '東': '东', '廣': '广', '広': '广', '縣': '县', '県': '县',
  '櫻': '樱', '桜': '樱', '濱': '浜', '浜': '滨',
  '島': '岛', '嶋': '岛', '鳥': '鸟', '烏': '乌',
  '學': '学', '藝': '艺', '芸': '艺', '術': '术',
  '圖': '图', '図': '图', '書': '书', '樂': '乐', '楽': '乐',
  '國': '国', '會': '会', '社': '社', '鐵': '铁', '鉄': '铁',
  '線': '线', '車': '车', '門': '门', '間': '间', '開': '开',
  '關': '关', '関': '关', '區': '区', '町': '町',
  '邊': '边', '辺': '边', '萬': '万', '與': '与', '為': '为',
  '實': '实', '実': '实', '寫': '写', '写': '写', '真': '真',
  '絵': '绘', '繪': '绘', '畫': '画', '画': '画', '聲': '声', '声': '声',
  '優': '优', '連': '连', '聯': '联', '動': '动', '記': '记', '錄': '录', '録': '录',
  '準': '准', '備': '备', '蓮': '莲', '華': '华', '葉': '叶',
  '龍': '龙', '竜': '龙', '寶': '宝', '宝': '宝', '壽': '寿', '寿': '寿',
  '湯': '汤', '溫泉': '温泉', '溫': '温', '黒': '黑', '來': '来',
  '號': '号', '點': '点', '臺': '台',
  '灣': '湾', '樓': '楼', '層': '层',
  '買': '买', '賣': '卖', '売': '卖', '飯': '饭', '麵': '面', '麺': '面',
  '菓': '果', '茶': '茶', '珈琲': '咖啡', '蔵': '藏', '藏': '藏',
  'ヶ': '', 'ケ': '', 'ノ': '', 'の': '', '之': ''
};

// Popular Kanazawa & Hasunosora readings / romaji / fan aliases
const LANDMARK_ALIASES: Array<[string, string]> = [
  ['金泽', 'kanazawa かなざわ'],
  ['鼓门', 'tsuzumimon つづみもん 金泽站 かなざわえき'],
  ['兼六园', 'kenrokuen けんろくえん'],
  ['近江町', 'omicho おうみちょう 市场'],
  ['东茶屋', 'higashi chaya ひがしちゃや 茶屋街'],
  ['西茶屋', 'nishi chaya にしちゃや'],
  ['主计町', 'kazuemachi かずえまち'],
  ['尾山神社', 'oyama jinja おやまじんじゃ'],
  ['香林坊', 'korinbo こうりんぼう'],
  ['片町', 'katamachi かたまち'],
  ['犀川', 'saigawa さいがわ'],
  ['浅野川', 'asanogawa あさのがわ'],
  ['卯辰山', 'utatsuyama うたつやま 见晴台 みはらしだい'],
  ['图书馆', 'toshokan としょかん 县立图书馆'],
  ['美术馆', 'bijutsukan びじゅつかん 21世纪 21st'],
  ['金泽城', 'kanazawa castle かなざわじょう'],
  ['フォーラス', 'forus ふぉーらす 金泽forus'],
  ['クロスゲート', 'crossgate くろすげーと'],
  ['能登', 'noto のと'],
  ['小松', 'komatsu こまつ'],
  ['加贺', 'kaga かが'],
  ['福井', 'fukui ふくい'],
  ['东京', 'tokyo とうきょう'],
  ['准备莲', 'sehasu せーはす 莲生放送'],
  ['活动记录', 'activity かつどうきろく 剧情 主线'],
  ['花帆', 'kaho かほ'],
  ['梢', 'kozue こずえ'],
  ['吟子', 'ginko ぎんこ'],
  ['瑠璃乃', 'rurino るりの'],
  ['慈', 'megumi めぐみ'],
  ['姬芽', 'hime ひめ'],
  ['沙耶香', 'sayaka さやか'],
  ['缀理', 'tsuzuri つづり'],
  ['小铃', 'kosuzu こすず']
];

/**
 * Normalize text for CJK / Japanese / Katakana / Hiragana / Full-width tolerant search.
 */
export function normalizeSearchText(input: string): string {
  if (!input) return '';
  let s = input.normalize('NFKC').toLowerCase();
  // Fold Katakana (ァ-ヶ) -> Hiragana (ぁ-ゖ)
  let out = '';
  for (let i = 0; i < s.length; i++) {
    const code = s.charCodeAt(i);
    let ch = s[i];
    if (code >= 0x30a1 && code <= 0x30f6) {
      ch = String.fromCharCode(code - 0x60);
    }
    const mapped = KANJI_FOLD_MAP[ch];
    out += mapped !== undefined ? mapped : ch;
  }
  // Strip decorative punctuation while preserving spaces for multi-token queries
  return out
    .replace(/[・･\-_/\\|()（）「」『』【】\[\].,、。:：!！?？~～]/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();
}

function compactText(norm: string): string {
  return norm.replace(/\s+/g, '');
}

/** Check if every character of needle appears in order inside haystack (fuzzy subsequence) */
function isSubsequence(needle: string, haystack: string): boolean {
  if (needle.length < 2) return false;
  let j = 0;
  for (let i = 0; i < haystack.length && j < needle.length; i++) {
    if (haystack[i] === needle[j]) j++;
  }
  return j === needle.length;
}

function buildSpotAliases(normTitle: string): string {
  let extra = '';
  for (const [key, alias] of LANDMARK_ALIASES) {
    if (normTitle.includes(normalizeSearchText(key))) {
      extra += ' ' + normalizeSearchText(alias);
    }
  }
  return extra;
}

/**
 * Score a spot against a user search query (0 = no match, higher = better match).
 * Supports multi-keyword AND, Japanese/Traditional/Simplified folding, Kana folding, Romaji aliases, and fuzzy subsequence.
 */
export function scoreSpotMatch(
  spot: Spot,
  rawQuery: string,
  regionNameMap: Map<string, string>
): number {
  const normQuery = normalizeSearchText(rawQuery);
  if (!normQuery) return 1;

  const tokens = normQuery.split(' ').filter(Boolean);
  if (tokens.length === 0) return 1;

  const titleZh = normalizeSearchText(spot.nameZh || '');
  const titleJa = normalizeSearchText(spot.nameJa || '');
  const titleCompact = compactText(titleZh + ' ' + titleJa);
  const aliases = buildSpotAliases(titleZh + ' ' + titleJa);
  const regText = normalizeSearchText(regionNameMap.get(spot.regionId) ?? spot.regionId);
  const descText = normalizeSearchText(`${spot.description || ''} ${spot.hours || ''}`);
  const fullPool = `${titleZh} ${titleJa} ${aliases} ${regText} ${descText}`;
  const fullCompact = compactText(fullPool);

  let totalScore = 0;

  for (const token of tokens) {
    const tCompact = compactText(token);
    if (!tCompact) continue;

    if (titleZh === token || titleJa === token) {
      totalScore += 100;
    } else if (titleZh.startsWith(token) || titleJa.startsWith(token)) {
      totalScore += 80;
    } else if (titleZh.includes(token) || titleJa.includes(token) || titleCompact.includes(tCompact)) {
      totalScore += 65;
    } else if (aliases.includes(token) || compactText(aliases).includes(tCompact)) {
      totalScore += 55;
    } else if (regText.includes(token)) {
      totalScore += 40;
    } else if (descText.includes(token) || fullCompact.includes(tCompact)) {
      totalScore += 25;
    } else if (isSubsequence(tCompact, titleCompact)) {
      totalScore += 18;
    } else {
      return 0; // All tokens must match
    }
  }

  return totalScore;
}

export function searchSpotsGlobally(
  spots: Spot[],
  rawQuery: string,
  regions: RegionConfig[]
): Spot[] {
  const trimmed = rawQuery.trim();
  if (!trimmed) return spots;
  const regionNameMap = new Map(regions.map((r) => [r.id, `${r.name} ${r.group}`]));
  const scored: Array<{ spot: Spot; score: number }> = [];
  for (const spot of spots) {
    const score = scoreSpotMatch(spot, trimmed, regionNameMap);
    if (score > 0) scored.push({ spot, score });
  }
  scored.sort((a, b) => b.score - a.score);
  return scored.map((item) => item.spot);
}
