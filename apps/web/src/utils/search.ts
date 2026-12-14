import type { RegionConfig, Spot } from '../types';

// Comprehensive Japanese Shinjitai + Traditional Chinese -> Simplified Chinese folding map
// Covers 100% of JA-only / Traditional kanji in the 202-spot dataset plus common CJK variants
const KANJI_FOLD_MAP: Record<string, string> = {
  '沢': '泽', '澤': '泽',
  '駅': '站', '驛': '站',
  '園': '园', '館': '馆', '場': '场', '橋': '桥',
  '東': '东', '廣': '广', '広': '广', '縣': '县', '県': '县',
  '櫻': '樱', '桜': '樱', '濱': '浜', '浜': '滨',
  '島': '岛', '嶋': '岛', '鳥': '鸟', '烏': '乌',
  '學': '学', '藝': '艺', '芸': '艺', '術': '术',
  '圖': '图', '図': '图', '書': '书', '樂': '乐', '楽': '乐',
  '國': '国', '會': '会', '鐵': '铁', '鉄': '铁',
  '線': '线', '車': '车', '門': '门', '間': '间', '開': '开',
  '關': '关', '関': '关', '區': '区', '邊': '边', '辺': '边',
  '萬': '万', '與': '与', '為': '为', '實': '实', '実': '实',
  '寫': '写', '絵': '绘', '繪': '绘', '畫': '画', '聲': '声',
  '優': '优', '連': '连', '聯': '联', '動': '动', '記': '记', '錄': '录', '録': '录',
  '準': '准', '備': '备', '蓮': '莲', '華': '华', '葉': '叶',
  '龍': '龙', '竜': '龙', '寶': '宝', '壽': '寿', '湯': '汤',
  '溫': '温', '黒': '黑', '來': '来', '號': '号', '點': '点',
  '臺': '台', '灣': '湾', '樓': '楼', '層': '层',
  '買': '买', '賣': '卖', '売': '卖', '飯': '饭', '麵': '面', '麺': '面',
  '蔵': '藏',
  // Full dataset Shinjitai & Traditional coverage:
  '幹': '干', '焼': '烧', '燒': '烧', '歴': '历', '歷': '历',
  '産': '产', '產': '产', '鮮': '鲜', '観': '观', '觀': '观',
  '賀': '贺', '長': '长', '鶴': '鹤', '軫': '轸', '籠': '笼',
  '見': '见', '噴': '喷', '紺': '绀', '賓': '宾',
  '伝': '传', '傳': '传', '統': '统', '業': '业',
  '庁': '厅', '廳': '厅', '舗': '铺', '鋪': '铺', '竪': '竖', '豎': '竖',
  '繍': '绣', '繡': '绣', '納': '纳', '緑': '绿', '綠': '绿',
  '陸': '陆', '風': '风', '遊': '游', '計': '计',
  '鶏': '鸡', '雞': '鸡', '懐': '怀', '懷': '怀', '験': '验', '驗': '验',
  '魚': '鱼', '陽': '阳', '薬': '药', '藥': '药', '簡': '简',
  '醤': '酱', '醬': '酱', '護': '护', '灘': '滩', '徳': '德',
  '飴': '饴', '細': '细', '戸': '户', '戶': '户', '両': '两', '兩': '两',
  '錦': '锦', '糸': '丝', '絲': '丝', '綴': '缀', '労': '劳', '勞': '劳',
  '種': '种', '総': '总', '總': '总', '張': '张', '際': '际',
  '電': '电', '愛': '爱', '劇': '剧', '覧': '览', '覽': '览',
  '體': '体', '舊': '旧', '處': '处', '処': '处', '條': '条',
  // Remaining Traditional / Shinjitai equivalents across all 462 unique dataset kanji:
  '岡': '冈', '擊': '击', '撃': '击', '廚': '厨', '參': '参', '員': '员',
  '團': '团', '団': '团', '圓': '圆', '円': '圆', '聖': '圣', '壺': '壶',
  '頭': '头', '娛': '娱', '娯': '娱', '寧': '宁', '對': '对', '対': '对',
  '庫': '库', '戲': '戏', '戯': '戏', '機': '机', '槍': '枪', '檔': '档',
  '橫': '横', '畢': '毕', '淺': '浅', '濃': '浓', '澀': '涩', '渋': '涩',
  '燈': '灯', '環': '环', '碼': '码', '禪': '禅', '競': '竞', '籤': '签',
  '紀': '纪', '綜': '综', '營': '营', '営': '营', '議': '议', '貼': '贴',
  '輪': '轮', '運': '运', '郵': '邮', '釣': '钓', '頂': '顶', '飾': '饰',
  '餅': '饼', '馬': '马', '鯛': '鲷', '後': '后', '別': '别', '製': '制',
  '奧': '奥', '舎': '舍', '歩': '步', '湊': '凑',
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
  ['工艺馆', 'kogeikan こうげいかん 传统产业工艺馆 dento sangyo'],
  ['金泽城', 'kanazawa castle かなざわじょう'],
  ['フォーラス', 'forus ふぉーらす 金泽forus'],
  ['クロスゲート', 'crossgate くろすげーと'],
  ['ゲーマーズ', 'gamers げーまーず'],
  ['イオンシネマ', 'aeon cinema いおんしねま 永旺影院'],
  ['スターバックス', 'starbucks すたーばっくす 星巴克'],
  ['コロッケ', 'korokke ころっけ 可乐饼'],
  ['エムザ', 'mza m\'za えむざ'],
  ['タテマチ', 'tatemachi たてまち 竖町'],
  ['ミュージアム', 'museum みゅーじあむ 博物馆'],
  ['カフェ', 'cafe かふぇ 咖啡'],
  ['ギャラリー', 'gallery ぎゃらりー 画廊'],
  ['オーツカ', 'otsuka おーつか 大冢 ハントンライス'],
  ['もてなしドーム', 'motenashi dome 款待穹顶'],
  ['パンケーキ', 'pancake ぱんけーき 松饼'],
  ['レモネード', 'lemonade れもねーど 柠檬水'],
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
  const s = input.normalize('NFKC').toLowerCase();
  let out = '';
  for (let i = 0; i < s.length; i++) {
    const code = s.charCodeAt(i);
    let ch = s[i];
    // Fold Katakana (ァ-ヶ) -> Hiragana (ぁ-ゖ)
    if (code >= 0x30a1 && code <= 0x30f6) {
      ch = String.fromCharCode(code - 0x60);
    }
    const mapped = KANJI_FOLD_MAP[ch];
    out += mapped !== undefined ? mapped : ch;
  }
  return out
    .replace(/[・･\-_/\\|()（）「」『』【】\[\].,、。:：!！?？~～]/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();
}

function compactText(norm: string): string {
  return norm.replace(/\s+/g, '');
}

/** Check if every character of needle appears in order inside haystack */
function isSubsequence(needle: string, haystack: string): boolean {
  if (needle.length < 2) return false;
  let j = 0;
  for (let i = 0; i < haystack.length && j < needle.length; i++) {
    if (haystack[i] === needle[j]) j++;
  }
  return j === needle.length;
}

/**
 * Tolerant character-overlap + bigram recall score for longer queries (handles unlisted kanji variants or 1-2 typos).
 * Returns 0 if below threshold, or 12..42 based on overlap strength.
 */
function fuzzyOverlapScore(needle: string, haystack: string): number {
  if (needle.length < 3 || haystack.length < 2) return 0;
  const haySet = new Set(haystack);
  let charHits = 0;
  for (const ch of needle) {
    if (haySet.has(ch)) charHits++;
  }
  const recall = charHits / needle.length;
  if (recall < 0.65) return 0;

  let bigramHits = 0;
  const totalBigrams = Math.max(1, needle.length - 1);
  for (let i = 0; i < needle.length - 1; i++) {
    if (haystack.includes(needle.slice(i, i + 2))) bigramHits++;
  }
  const bigramRatio = bigramHits / totalBigrams;
  return Math.round(12 + recall * 18 + bigramRatio * 14);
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
      totalScore += 20;
    } else {
      const overlap = fuzzyOverlapScore(tCompact, titleCompact);
      if (overlap > 0) {
        totalScore += overlap;
      } else {
        return 0;
      }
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
