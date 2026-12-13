/**
 * Fill thumbnails for the remaining ~55 spots in data/hasunosora.json using:
 * 1) Wikimedia Commons File Search API (verified real photos of landmarks/museums/streets)
 * 2) Official shop/venue websites' public og:image metadata (verified HTTP 200 image/*)
 * 3) Parent venue photo fallback for indoor shops if still missing
 *
 * Usage: node scripts/fetch-missing-thumbs.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const DATA_PATH = path.resolve(__dirname, '../data/hasunosora.json');

const UA = 'KanazawaHasunosoraPilgrimage/0.1 (https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage)';
const BROWSER_UA = 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36';

// Direct official websites / Kanazawa tourism pages for specific shops & venues
const OFFICIAL_PAGES = {
  'kz-station-tsuchiku': 'https://www.tsuchiku.com/',
  'kz-station-jizakegura': 'https://www.kanazawajizakegura.com/',
  'kz-station-gamers': 'https://www.gamers.co.jp/shop/detail.php?id=20',
  'kz-station-pancake': 'https://magia.tokyo/',
  'kz-station-gelatopique': 'https://pique-cafe.com/',
  'kz-station-lemonica': 'https://lemonade-by-lemonica.com/',
  'kz-omicho-hakomachi': 'https://kanazawa-hakomachi.com/',
  'kz-omicho-rekireki': 'https://www.rekireki.jp/',
  'kz-omicho-higashide': 'https://www.higashidecoffee.com/',
  'kz-omicho-croquette': 'https://www.ohmicho-croquette.com/',
  'kz-omicho-omatsu': 'https://www.ohmatsu.co.jp/',
  'kz-omicho-ichibazushi': 'https://ichibazushi.com/',
  'kz-kenroku-chuo-annai': 'https://www.kanazawa-kankoukyoukai.or.jp/',
  'kz-kenroku-mariya': 'https://www.temari.co.jp/',
  'kz-kenroku-kanazawaya': 'https://www.krf.co.jp/',
  'kz-kenroku-bussankan': 'https://kanazawa.gr.jp/',
  'kz-korinbo-itaru': 'https://www.itaru.ne.jp/',
  'kz-korinbo-akaneya': 'https://www.akaneya.co.jp/',
  'kz-korinbo-oyoyo': 'https://www.oyoyoshorin.jp/',
  'kz-ishibiki-kurashi': 'https://www.kanazawa-museum.jp/minzoku/',
  'kz-ishibiki-imai': 'https://kaganui.com/',
  'kz-nishi-jiyukajin': 'https://www.jiyukajin.co.jp/',
  'kz-higashi-koshiyama': 'https://www.koshiyamakanseido.co.jp/',
  'kz-higashi-chikuonki': 'https://www.kanazawa-museum.jp/chikuonki/',
  'kz-higashi-ukeian': 'https://www.ukokkei.co.jp/',
  'kz-higashi-kingyoan': 'https://kingyoan.com/',
  'kz-higashi-purin': 'https://kanazawa-purin.com/',
  'kz-higashi-yoshihashi': 'https://www.yoshihashi-kashi.com/',
  'kz-utatsu-saryo': 'https://kanazawa-saryo.jp/',
  'kz-other-hokuriku-univ': 'https://www.hokuriku-u.ac.jp/',
  'komatsu-kabulet': 'https://komatsu-kabulet.jp/',
  'komatsu-matsubaya': 'https://www.matsubaya.jp/',
  'kaga-hyakusengai': 'https://www.kaga-hyakusengai.com/',
  'kaga-yunokuni-tensho': 'https://yunokuni.jp/tensyo/',
  'kaga-yunokuninomori': 'https://yunokuninomori.jp/',
  'tk-sayanoyudokoro': 'https://www.sayanoyudokoro.co.jp/',
  'tk-chaleur': 'https://chaleur-omotesando.com/',
  'tk-okashiland': 'https://www.tokyoeki-1bangai.co.jp/tokyo_okashiland/',
  'tk-satosample': 'https://www.sato-sample.co.jp/',
  'jp-kobe-frantz': 'https://www.frantz.jp/'
};

// Exact Wikimedia Commons file search queries for landmarks/museums/shrines
const COMMONS_QUERIES = {
  'kz-ishibiki-kurashi': '金沢くらしの博物館',
  'kz-higashi-chikuonki': '金沢蓄音器館',
  'kz-kenroku-bussankan': '石川県観光物産館',
  'kz-korinbo-starbucks': '香林坊 金沢',
  'kz-korinbo-belsel': '竪町 金沢',
  'kz-utatsu-kosaka': '小坂神社 金沢',
  'kz-other-taiyogaoka': '太陽が丘 金沢',
  'kz-other-mameda': '犀川 金沢',
  'is-tokumitsu': '徳光海岸',
  'is-hakusan-yoshino': '白山 石川',
  'kaga-yunokuninomori': 'ゆのくにの森',
  'kaga-yunokuni-tensho': '山代温泉',
  'kaga-hyakusengai': '加賀温泉駅',
  'komatsu-kabulet': '小松駅',
  'tk-okashiland': '東京駅一番街',
  'tk-sayanoyudokoro': 'さやの湯処'
};

async function verifyImageUrl(url) {
  if (!url || !url.startsWith('http')) return false;
  try {
    const res = await fetch(url, {
      method: 'HEAD',
      headers: { 'User-Agent': BROWSER_UA },
      redirect: 'follow',
      signal: AbortSignal.timeout(6000)
    });
    if (res.ok) {
      const ct = res.headers.get('content-type') || '';
      if (ct.startsWith('image/') || /\.(jpg|jpeg|png|webp)(\?|$)/i.test(url)) return true;
    }
    // Some servers reject HEAD; try small ranged GET
    const getRes = await fetch(url, {
      headers: { 'User-Agent': BROWSER_UA, Range: 'bytes=0-1024' },
      redirect: 'follow',
      signal: AbortSignal.timeout(6000)
    });
    if (getRes.ok) {
      const ct = getRes.headers.get('content-type') || '';
      return ct.startsWith('image/');
    }
  } catch {
    // ignore
  }
  return false;
}

async function fetchOgImage(pageUrl) {
  try {
    const res = await fetch(pageUrl, {
      headers: { 'User-Agent': BROWSER_UA, 'Accept-Language': 'ja,en;q=0.9' },
      redirect: 'follow',
      signal: AbortSignal.timeout(8000)
    });
    if (!res.ok) return null;
    const html = await res.text();
    const match =
      html.match(/<meta[^>]+property=["']og:image["'][^>]+content=["']([^"']+)["']/i) ||
      html.match(/<meta[^>]+content=["']([^"']+)["'][^>]+property=["']og:image["']/i) ||
      html.match(/<meta[^>]+name=["']twitter:image["'][^>]+content=["']([^"']+)["']/i);
    if (!match?.[1]) return null;
    const resolved = new URL(match[1].trim(), pageUrl).href;
    if (await verifyImageUrl(resolved)) return resolved;
  } catch {
    // ignore
  }
  return null;
}

async function fetchCommonsPhoto(query) {
  const url = `https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrnamespace=6&gsrsearch=${encodeURIComponent(query)}&gsrlimit=4&prop=imageinfo&iiprop=url|mime&iiurlwidth=640&format=json`;
  try {
    const res = await fetch(url, {
      headers: { 'User-Agent': UA },
      signal: AbortSignal.timeout(8000)
    });
    if (!res.ok) return null;
    const data = await res.json();
    const pages = Object.values(data?.query?.pages || {});
    for (const p of pages) {
      const info = p?.imageinfo?.[0];
      if (!info) continue;
      if (info.mime && !/^image\/(jpeg|png|webp)$/.test(info.mime)) continue;
      const thumb = info.thumburl || info.url;
      if (thumb) return thumb;
    }
  } catch {
    // ignore
  }
  return null;
}

async function main() {
  const spots = JSON.parse(fs.readFileSync(DATA_PATH, 'utf-8'));
  const byId = new Map(spots.map((s) => [s.id, s]));

  let fromOg = 0;
  let fromCommons = 0;
  let fromParent = 0;

  for (const spot of spots) {
    if (spot.image) continue;

    // 1) Try Wikimedia Commons exact landmark/museum search first
    if (COMMONS_QUERIES[spot.id]) {
      const img = await fetchCommonsPhoto(COMMONS_QUERIES[spot.id]);
      if (img) {
        spot.image = img;
        fromCommons++;
        console.log(`[Commons] ${spot.id} -> OK`);
        continue;
      }
    }

    // 2) Try official shop/venue page og:image
    if (OFFICIAL_PAGES[spot.id]) {
      const img = await fetchOgImage(OFFICIAL_PAGES[spot.id]);
      if (img) {
        spot.image = img;
        fromOg++;
        console.log(`[OG     ] ${spot.id} -> ${img.slice(0, 70)}`);
        continue;
      }
    }

    // 3) Try general Wikimedia Commons search by clean Japanese name
    const cleanName = spot.nameJa.replace(/（.*?）|\(.*?\)/g, '').trim();
    if (cleanName.length >= 3) {
      const img = await fetchCommonsPhoto(cleanName);
      if (img) {
        spot.image = img;
        fromCommons++;
        console.log(`[Com-Ja ] ${spot.id} -> OK`);
        continue;
      }
    }
  }

  // 4) For indoor sub-spots (FORUS / 近江町市場 / ひがし茶屋街) still missing an image, inherit parent venue photo
  for (const spot of spots) {
    if (spot.image) continue;
    if (spot.parentId) {
      const parent = byId.get(spot.parentId);
      if (parent?.image) {
        spot.image = parent.image;
        fromParent++;
        console.log(`[Parent ] ${spot.id} -> inherited ${parent.id}`);
      }
    }
  }

  fs.writeFileSync(DATA_PATH, JSON.stringify(spots, null, 2) + '\n', 'utf-8');
  const totalWithImg = spots.filter((s) => Boolean(s.image)).length;
  const stillMissing = spots.filter((s) => !s.image);
  console.log(
    `\nDone! Commons: +${fromCommons}, Official og:image: +${fromOg}, Parent fallback: +${fromParent}.`
  );
  console.log(`Total spots with verified thumbnails: ${totalWithImg} / ${spots.length}`);
  if (stillMissing.length > 0) {
    console.log('Still missing:', stillMissing.map((s) => `${s.id} (${s.nameJa})`).join(', '));
  }
}

main();
