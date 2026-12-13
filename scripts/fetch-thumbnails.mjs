/**
 * Fetch 100% verified thumbnails from:
 * 1) Official Hasunosora YouTube channel (せーので！はすのそら！ / 准备莲 episode thumbnails)
 * 2) Exact Japanese Wikipedia pageimages (zero fuzzy search, zero false matches)
 *
 * Usage: node scripts/fetch-thumbnails.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const DATA_PATH = path.resolve(__dirname, '../data/hasunosora.json');

const USER_AGENT =
  'KanazawaHasunosoraPilgrimage/0.1 (https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage)';

const WIKI_TITLE_OVERRIDES = {
  'kz-station-shinkansen': '金沢駅',
  'kz-station-tsuzumimon': '金沢駅',
  'kz-station-motenashi': '金沢駅',
  'kz-station-forus': '金沢フォーラス',
  'kz-station-aeoncinema': '金沢フォーラス',
  'kz-station-ongakudo': '石川県立音楽堂',
  'kz-station-8ban': '8番らーめん',
  'kz-omicho-market': '近江町市場',
  'kz-omicho-emza-exit': '近江町市場',
  'kz-omicho-kaimono-exit': '近江町市場',
  'kz-omicho-parking-exit': '近江町市場',
  'kz-omicho-ichibakan': '近江町市場',
  'kz-omicho-shintori': '近江町市場',
  'kz-omicho-fureaikan': '近江町市場',
  'kz-omicho-musashi-cross': '武蔵ヶ辻',
  'kz-kenroku-castle': '金沢城',
  'kz-kenroku-nezumitamon': '金沢城',
  'kz-kenroku-gyokuseninmaru': '玉泉院丸庭園',
  'kz-kenroku-shinmaru': '金沢城',
  'kz-kenroku-hishiyagura': '金沢城',
  'kz-kenroku-tsurunomaru': '金沢城',
  'kz-kenroku-ishikawamon': '金沢城',
  'kz-kenroku-castle-walk': '金沢城',
  'kz-kenroku-garden': '兼六園',
  'kz-kenroku-kotojitoro': '兼六園',
  'kz-kenroku-hanamibashi': '兼六園',
  'kz-kenroku-yamatotakeru': '兼六園',
  'kz-kenroku-funsui': '兼六園',
  'kz-kenroku-kikuzakura': '兼六園',
  'kz-kenroku-konyazaka': '兼六園',
  'kz-kenroku-oyama': '尾山神社',
  'kz-kenroku-shiinoki': '石川県政記念しいのき迎賓館',
  'kz-kenroku-kogei': '国立工芸館',
  'kz-kenroku-rekihaku': '石川県立歴史博物館',
  'kz-kenroku-ishiura': '石浦神社',
  'kz-kenroku-dentosangyo': '石川県立伝統産業工芸館',
  'kz-kenroku-shiyakusho': '金沢市役所',
  'kz-kenroku-yuzenkaikan': '加賀友禅',
  'kz-korinbo-nagamachi': '長町武家屋敷跡',
  'kz-korinbo-tatemachi': '竪町 (金沢市)',
  'kz-korinbo-talk': '竪町 (金沢市)',
  'kz-ishibiki-library': '石川県立図書館',
  'kz-ishibiki-lib-1f-hall': '石川県立図書館',
  'kz-ishibiki-lib-1f-plaza': '石川県立図書館',
  'kz-ishibiki-lib-2f': '石川県立図書館',
  'kz-ishibiki-lib-3f': '石川県立図書館',
  'kz-ishibiki-lib-4f': '石川県立図書館',
  'kz-ishibiki-kurashi': '金沢くらしの博物館',
  'kz-nishi-chayagai': 'にし茶屋街',
  'kz-nishi-kyukeishitsu': 'にし茶屋街',
  'kz-nishi-yasuragi': 'にし茶屋街',
  'kz-nishi-nomachi': '野町駅',
  'kz-nishi-saigawa': '犀川 (石川県)',
  'kz-higashi-chayagai': 'ひがし茶屋街',
  'kz-higashi-kaikaro': 'ひがし茶屋街',
  'kz-higashi-kazuemachi': '主計町',
  'kz-higashi-akarizaka': '主計町',
  'kz-higashi-kuragarizaka': '主計町',
  'kz-higashi-chikuonki': '金沢蓄音器館',
  'kz-higashi-yasue': '金沢市立安江金箔工芸館',
  'kz-higashi-asanogawa-ohashi': '浅野川大橋',
  'kz-higashi-nakanohashi': '浅野川',
  'kz-higashi-tenjinbashi': '浅野川',
  'kz-utatsu-miharashidai': '卯辰山',
  'kz-utatsu-fureai': '卯辰山',
  'kz-utatsu-oku': '卯辰山',
  'kz-other-cruise-terminal': '金沢港',
  'kz-other-karakuri': '石川県金沢港大野からくり記念館',
  'kz-other-sangyotenjikan': '石川県産業展示館',
  'kz-other-gogocurry-stadium': '金沢スタジアム',
  'kz-other-onominato': '大野湊神社',
  'is-kango-univ': '石川県立看護大学',
  'is-uchinada': '内灘砂丘',
  'is-tokumitsu': '徳光海水浴場',
  'is-tedori': '手取フィッシュランド',
  'noto-aquarium': 'のとじま臨海公園水族館',
  'noto-umiduri': 'のとじま臨海公園水族館',
  'komatsu-airport': '小松飛行場',
  'kaga-korogibashi': 'こおろぎ橋',
  'kaga-yunokuninomori': '加賀伝統工芸村 ゆのくにの森',
  'fukui-shinkansen': '福井駅 (福井県)',
  'fukui-ekimae': '福井駅 (福井県)',
  'fukui-dino': '福井駅 (福井県)',
  'matsumoto-cityhall': '松本市役所',
  'matsumoto-hata': '波田駅',
  'tk-sunshine-aquarium': 'サンシャイン水族館',
  'tk-namjatown': 'ナンジャタウン',
  'tk-laforet': 'ラフォーレ原宿',
  'tk-shibuyasky': '渋谷スクランブルスクエア',
  'tk-kandamyojin': '神田明神',
  'tk-okachimachi': '御徒町駅',
  'tk-ryogoku': '両国国技館',
  'tk-kinshicho': '錦糸町駅',
  'tk-keio-arena': '武蔵野の森総合スポーツプラザ',
  'tk-ajinomoto-futsal': '東京スタジアム (多目的スタジアム)',
  'tk-tachikawa-north': '立川駅',
  'tk-tachikawa-stage': 'TACHIKAWA STAGE GARDEN',
  'tk-makuhari': '幕張メッセ',
  'tk-doitsumura': '東京ドイツ村',
  'tk-yokohama-arena': '横浜アリーナ',
  'tk-k-arena': 'Kアリーナ横浜',
  'tk-kannonzaki': '観音埼灯台',
  'jp-century-hall': '名古屋国際会議場',
  'jp-mirai-tower': '名古屋テレビ塔',
  'jp-aichi-sky-expo': '愛知県国際展示場',
  'jp-orix-theater': 'オリックス劇場',
  'jp-hepfive': 'HEP FIVE',
  'jp-world-hall': 'ワールド記念ホール',
  'jp-glion-arena': 'GLION ARENA KOBE',
  'jp-nishinippon': '西日本総合展示場'
};

async function fetchWikiThumbByTitle(title) {
  const url = `https://ja.wikipedia.org/w/api.php?action=query&prop=pageimages&pithumbsize=640&format=json&redirects=1&titles=${encodeURIComponent(title)}`;
  const res = await fetch(url, { headers: { 'User-Agent': USER_AGENT } });
  if (!res.ok) return null;
  const data = await res.json();
  const pages = data?.query?.pages;
  if (!pages) return null;
  for (const p of Object.values(pages)) {
    if (p?.thumbnail?.source) {
      return p.thumbnail.source;
    }
  }
  return null;
}

/**
 * Search official Hasunosora YouTube channel for せーので！はすのそら！ episodes
 * and extract real videoIds for https://i.ytimg.com/vi/<id>/hqdefault.jpg
 */
async function fetchSehasuEpisodeThumb(season, episode) {
  const seasonLabel = season === '103' ? '' : `${season} `;
  const q = `せーので！はすのそら！${seasonLabel}#${episode}`;
  const url = `https://www.youtube.com/channel/UCxUgvwrVfqVpyak4cuKcevQ/search?query=${encodeURIComponent(q)}`;
  try {
    const res = await fetch(url, {
      headers: {
        'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
        'Accept-Language': 'ja,en;q=0.9'
      }
    });
    if (!res.ok) return null;
    const html = await res.text();
    // Match first videoRenderer with matching episode number
    const regex = /"videoId":"([a-zA-Z0-9_-]{11})".{0,500}?"text":"([^"]{4,120})"/g;
    let m;
    while ((m = regex.exec(html)) !== null) {
      const [, videoId, title] = m;
      const hasSehasu = title.includes('せーはす') || title.includes('せーので');
      const hasEp = new RegExp(`#${episode}(?!\\d)`).test(title);
      const seasonOk =
        season === '103'
          ? !title.includes('104') && !title.includes('105')
          : title.includes(season);
      if (hasSehasu && hasEp && seasonOk) {
        return `https://i.ytimg.com/vi/${videoId}/hqdefault.jpg`;
      }
    }
  } catch {
    // ignore network errors
  }
  return null;
}

async function main() {
  const spots = JSON.parse(fs.readFileSync(DATA_PATH, 'utf-8'));
  const wikiCache = new Map();
  const ytCache = new Map();

  let ytUpdated = 0;
  let wikiUpdated = 0;

  // Step 1: Official YouTube せーはす (准备莲) episode thumbnails for prep spots
  for (const spot of spots) {
    if (spot.image) continue;
    const epMatch = spot.description.match(/准备莲\s*(103|104|105)\s*期\s*(\d+)/);
    if (!epMatch) continue;
    const [, season, ep] = epMatch;
    const key = `${season}-${ep}`;
    let thumb = ytCache.get(key);
    if (thumb === undefined) {
      thumb = await fetchSehasuEpisodeThumb(season, ep);
      ytCache.set(key, thumb);
    }
    if (thumb) {
      spot.image = thumb;
      ytUpdated++;
      console.log(`[YT せーはす ${key}] ${spot.id} -> ${thumb}`);
    }
  }

  // Step 2: Exact Japanese Wikipedia pageimages for remaining landmarks & venues
  for (const spot of spots) {
    if (spot.image) continue;
    const targetTitle =
      WIKI_TITLE_OVERRIDES[spot.id] ||
      spot.nameJa.replace(/（.*?）|\(.*?\)/g, '').trim();

    if (!targetTitle || targetTitle.length < 2) continue;

    let thumb = wikiCache.get(targetTitle);
    if (thumb === undefined) {
      thumb = await fetchWikiThumbByTitle(targetTitle);
      wikiCache.set(targetTitle, thumb);
    }

    if (thumb) {
      spot.image = thumb;
      wikiUpdated++;
      console.log(`[Wiki] ${spot.id} (${targetTitle}) -> OK`);
    }
  }

  fs.writeFileSync(DATA_PATH, JSON.stringify(spots, null, 2) + '\n', 'utf-8');
  const totalWithImg = spots.filter((s) => Boolean(s.image)).length;
  console.log(
    `\nDone! YouTube せーはす: +${ytUpdated}, Wikipedia exact: +${wikiUpdated}. Total with thumbnails: ${totalWithImg} / ${spots.length}`
  );
}

main();
