/**
 * Fetch exact official Hasunosora YouTube せーので！はすのそら！ (准备莲) episode thumbnails
 * by querying the official @lovelive_hasu channel search and parsing ytInitialData cleanly.
 * Usage: node scripts/fetch-sehasu-thumbs.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const DATA_PATH = path.resolve(__dirname, '../data/hasunosora.json');

const HEADERS = {
  'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
  'Accept-Language': 'ja,en;q=0.9'
};

function extractInitialData(html) {
  const m = html.match(/var ytInitialData = (\{[\s\S]*?\});<\/script>/);
  if (!m) return null;
  try {
    return JSON.parse(m[1]);
  } catch {
    return null;
  }
}

function collectVideos(node, out = []) {
  if (!node || typeof node !== 'object') return out;
  if (typeof node.videoId === 'string' && node.title?.runs?.[0]?.text) {
    out.push({
      videoId: node.videoId,
      title: node.title.runs.map((r) => r.text).join('')
    });
  }
  if (Array.isArray(node)) {
    for (const item of node) collectVideos(item, out);
  } else {
    for (const val of Object.values(node)) collectVideos(val, out);
  }
  return out;
}

async function findEpisodeVideo(season, ep) {
  const query =
    season === '103'
      ? `せーので！はすのそら！ #${ep}`
      : `せーので！はすのそら！${season} #${ep}`;
  const url = `https://www.youtube.com/channel/UCxUgvwrVfqVpyak4cuKcevQ/search?query=${encodeURIComponent(query)}`;

  try {
    const res = await fetch(url, { headers: HEADERS });
    if (!res.ok) return null;
    const html = await res.text();
    const data = extractInitialData(html);
    if (!data) return null;

    const videos = collectVideos(data);
    const epRegex = new RegExp(`[#＃]${ep}(?!\\d)`);

    for (const v of videos) {
      if (!v.title.includes('せーので！はすのそら！')) continue;
      if (!epRegex.test(v.title)) continue;

      if (season === '103') {
        if (v.title.includes('104') || v.title.includes('105')) continue;
      } else {
        if (!v.title.includes(season)) continue;
      }

      return {
        videoId: v.videoId,
        title: v.title,
        thumb: `https://i.ytimg.com/vi/${v.videoId}/hqdefault.jpg`
      };
    }
  } catch {
    // ignore transient errors
  }
  return null;
}

async function main() {
  const spots = JSON.parse(fs.readFileSync(DATA_PATH, 'utf-8'));

  // Collect all unique (season, episode) pairs referenced in spot descriptions
  const needed = new Set();
  for (const spot of spots) {
    const m = spot.description.match(/准备莲\s*(103|104|105)\s*期\s*(\d+)/);
    if (m) needed.add(`${m[1]}-${Number(m[2])}`);
  }

  console.log(`Looking up ${needed.size} unique 准备莲 episodes on @lovelive_hasu...`);
  const episodeMap = new Map();

  for (const key of needed) {
    const [season, ep] = key.split('-');
    const found = await findEpisodeVideo(season, ep);
    if (found) {
      episodeMap.set(key, found);
      console.log(`  [FOUND ${key}] ${found.title} -> ${found.videoId}`);
    } else {
      console.log(`  [MISS  ${key}]`);
    }
  }

  let updated = 0;
  for (const spot of spots) {
    const m = spot.description.match(/准备莲\s*(103|104|105)\s*期\s*(\d+)/);
    if (!m) continue;
    const key = `${m[1]}-${Number(m[2])}`;
    const found = episodeMap.get(key);
    if (found) {
      // Use official せーはす episode thumbnail for prep spots or spots without an image
      if (!spot.image || spot.sourceTag === 'prep') {
        spot.image = found.thumb;
        updated++;
      }
    }
  }

  fs.writeFileSync(DATA_PATH, JSON.stringify(spots, null, 2) + '\n', 'utf-8');
  const totalWithImg = spots.filter((s) => Boolean(s.image)).length;
  console.log(`\nUpdated ${updated} 准备莲 spots with official episode thumbnails!`);
  console.log(`Grand total spots with verified thumbnails: ${totalWithImg} / ${spots.length}`);
}

main();
