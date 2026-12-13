/**
 * Sync real thumbnails and verified coordinates from Anitabi Open API
 * Usage: node scripts/sync-anitabi.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const DATA_PATH = path.resolve(__dirname, '../data/hasunosora.json');

// Known Bangumi IDs related to Hasunosora (Link! Like! Love Live!)
const CANDIDATE_SUBJECT_IDS = ['431741', '425998', '406694'];

function normalize(str = '') {
  return str
    .toLowerCase()
    .replace(/[\s・･\-ー－（）()【】「」『』\[\]\/　]/g, '')
    .replace(/金沢/g, '金泽')
    .replace(/駅/g, '站')
    .replace(/市場/g, '市场')
    .replace(/図書館/g, '图书馆')
    .replace(/公園/g, '公园');
}

function haversineMeters(lat1, lng1, lat2, lng2) {
  const R = 6371000;
  const toRad = (d) => (d * Math.PI) / 180;
  const dLat = toRad(lat2 - lat1);
  const dLng = toRad(lng2 - lng1);
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLng / 2) ** 2;
  return 2 * R * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
}

async function fetchAnitabiPoints() {
  const localFile = process.argv[2];
  if (localFile && fs.existsSync(localFile)) {
    const parsed = JSON.parse(fs.readFileSync(localFile, 'utf-8'));
    if (Array.isArray(parsed)) {
      console.log(`Loaded ${parsed.length} points from local file ${localFile}`);
      return parsed;
    }
  }

  const allPoints = [];

  // Try lite search around Kanazawa first via public API
  try {
    const res = await fetch('https://api.anitabi.cn/bangumi/lite?city=%E9%87%91%E6%B3%BD');
    if (res.ok) {
      const list = await res.json();
      if (Array.isArray(list)) {
        for (const item of list) {
          const title = `${item.title || ''} ${item.cn || ''}`;
          if (/蓮ノ空|莲之空|Hasunosora|Link! Like!/i.test(title) && item.id) {
            if (!CANDIDATE_SUBJECT_IDS.includes(String(item.id))) {
              CANDIDATE_SUBJECT_IDS.unshift(String(item.id));
            }
          }
        }
      }
    }
  } catch {
    // Ignore discovery failure and fall back to known IDs
  }

  for (const id of CANDIDATE_SUBJECT_IDS) {
    try {
      const res = await fetch(`https://api.anitabi.cn/bangumi/${id}/points/detail`);
      if (!res.ok) continue;
      const points = await res.json();
      if (Array.isArray(points) && points.length > 0) {
        console.log(`Fetched ${points.length} points from Anitabi subject ${id}`);
        allPoints.push(...points);
      }
    } catch (err) {
      console.warn(`Could not fetch subject ${id}: ${err.message}`);
    }
  }

  return allPoints;
}

async function main() {
  const spots = JSON.parse(fs.readFileSync(DATA_PATH, 'utf-8'));
  const anitabiPoints = await fetchAnitabiPoints();

  if (anitabiPoints.length === 0) {
    console.log('No Anitabi points fetched (offline or API unavailable). Keeping local dataset unchanged.');
    return;
  }

  let matchedCount = 0;

  for (const spot of spots) {
    const nJa = normalize(spot.nameJa);
    const nZh = normalize(spot.nameZh);

    let best = null;
    let bestScore = 0;

    for (const pt of anitabiPoints) {
      if (!Array.isArray(pt.geo) || pt.geo.length < 2) continue;
      const [pLat, pLng] = pt.geo;
      const dist = haversineMeters(spot.lat, spot.lng, pLat, pLng);
      const pName = normalize(pt.name || '');
      const pCn = normalize(pt.cn || '');

      let score = 0;
      if (pName && (nJa.includes(pName) || pName.includes(nJa))) score += 10;
      if (pCn && nZh && (nZh.includes(pCn) || pCn.includes(nZh))) score += 10;
      if (dist < 80) score += 6;
      else if (dist < 180) score += 3;

      if (score >= 10 && score > bestScore) {
        bestScore = score;
        best = pt;
      }
    }

    if (best) {
      matchedCount++;
      if (best.image && !spot.image) {
        spot.image = best.image.replace('?plan=h160', '?plan=h360');
      }
      if (!spot.anitabiId && best.id) {
        spot.anitabiId = best.id;
      }
      // Only refine coordinates when Anitabi point is within 300m of our spot
      const [pLat, pLng] = best.geo;
      if (haversineMeters(spot.lat, spot.lng, pLat, pLng) < 300 && !spot.coordLocked) {
        spot.lat = Number(pLat.toFixed(6));
        spot.lng = Number(pLng.toFixed(6));
      }
    }
  }

  fs.writeFileSync(DATA_PATH, JSON.stringify(spots, null, 2) + '\n', 'utf-8');
  console.log(`Synced ${matchedCount} / ${spots.length} spots with Anitabi data.`);
}

main();
