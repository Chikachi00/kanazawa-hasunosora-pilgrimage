/**
 * Calibrate spot coordinates in data/hasunosora.json using:
 * 1) OpenStreetMap Overpass API (all named POIs in Kanazawa in a single fast query)
 * 2) Japan GSI (国土地理院) official AddressSearch API
 * 3) OpenStreetMap Nominatim (bounded to expected region so common names never jump cities)
 *
 * PDF-provided exact coordinates are locked and never overwritten.
 * Usage: node scripts/calibrate-coords.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const DATA_PATH = path.resolve(__dirname, '../data/hasunosora.json');

const USER_AGENT =
  'KanazawaHasunosoraPilgrimage/0.1 (https://github.com/Chikachi00/kanazawa-hasunosora-pilgrimage)';

// Spots whose exact coordinates came directly from the PDF text
const LOCKED_IDS = new Set([
  'kz-omicho-musashi-cross',
  'kz-kenroku-castle-walk',
  'kz-korinbo-starbucks',
  'tk-laforet',
  'jp-hepfive'
]);

const REGION_HINTS = {
  kanazawa: '金沢市',
  'ishikawa-around': '石川県',
  noto: '七尾市',
  komatsu: '小松市',
  kaga: '加賀市',
  fukui: '福井市',
  matsumoto: '松本市',
  tokyo: '',
  'other-japan': ''
};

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

function norm(s = '') {
  return s
    .toLowerCase()
    .replace(/[\s　・･\-ー－（）()【】「」『』\[\]\/]/g, '')
    .replace(/金沢/g, '金沢')
    .replace(/金泽/g, '金沢')
    .replace(/駅/g, '駅')
    .replace(/站/g, '駅')
    .replace(/澤/g, '沢')
    .replace(/壽/g, '寿')
    .replace(/櫻/g, '桜')
    .replace(/藝/g, '芸')
    .replace(/廣/g, '広')
    .replace(/淺/g, '浅')
    .replace(/濱/g, '浜');
}

async function fetchKanazawaOverpassPois() {
  // Single bbox covering all of Kanazawa (station, Omicho, Kenrokuen, Korinbo, Ishibiki, Nishi/Higashi Chaya, Utatsuyama, Ono/Port, Taiyogaoka)
  const query = `
    [out:json][timeout:35];
    (
      node["name"](36.525,136.585,36.630,136.730);
      way["name"](36.525,136.585,36.630,136.730);
      relation["name"](36.525,136.585,36.630,136.730);
    );
    out center tags;
  `;

  try {
    const res = await fetch('https://overpass-api.de/api/interpreter', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
        'User-Agent': USER_AGENT
      },
      body: `data=${encodeURIComponent(query)}`
    });
    if (!res.ok) {
      console.warn('Overpass HTTP status:', res.status);
      return [];
    }
    const data = await res.json();
    const pois = [];
    for (const el of data.elements || []) {
      const lat = el.lat ?? el.center?.lat;
      const lng = el.lon ?? el.center?.lon;
      const name = el.tags?.name;
      if (typeof lat === 'number' && typeof lng === 'number' && name) {
        pois.push({ name, normName: norm(name), lat, lng });
      }
    }
    console.log(`Loaded ${pois.length} named POIs in Kanazawa from Overpass API.`);
    return pois;
  } catch (err) {
    console.warn('Overpass failed:', err.message);
    return [];
  }
}

async function queryGsi(q) {
  const url = `https://msearch.gsi.go.jp/address-search/AddressSearch?q=${encodeURIComponent(q)}`;
  try {
    const res = await fetch(url, { headers: { 'User-Agent': USER_AGENT } });
    if (!res.ok) return [];
    const data = await res.json();
    if (!Array.isArray(data)) return [];
    return data
      .filter((item) => Array.isArray(item?.geometry?.coordinates))
      .map((item) => ({
        title: item.properties?.title || '',
        lng: item.geometry.coordinates[0],
        lat: item.geometry.coordinates[1]
      }));
  } catch {
    return [];
  }
}

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

async function queryNominatim(q, nearLat, nearLng, boxDeg = 0.08) {
  const viewbox = `${nearLng - boxDeg},${nearLat + boxDeg},${nearLng + boxDeg},${nearLat - boxDeg}`;
  const url = `https://nominatim.openstreetmap.org/search?format=json&limit=3&countrycodes=jp&bounded=1&viewbox=${viewbox}&q=${encodeURIComponent(q)}`;
  try {
    const res = await fetch(url, { headers: { 'User-Agent': USER_AGENT } });
    if (!res.ok) return [];
    const data = await res.json();
    if (!Array.isArray(data)) return [];
    return data.map((item) => ({
      title: item.display_name || '',
      lat: Number(item.lat),
      lng: Number(item.lon)
    }));
  } catch {
    return [];
  }
}

async function main() {
  const spots = JSON.parse(fs.readFileSync(DATA_PATH, 'utf-8'));
  const kzPois = await fetchKanazawaOverpassPois();

  let calibratedOverpass = 0;
  let calibratedGsi = 0;
  let calibratedNominatim = 0;
  let unchanged = 0;

  for (const spot of spots) {
    if (LOCKED_IDS.has(spot.id)) {
      unchanged++;
      continue;
    }

    const cleanJa = spot.nameJa.replace(/（.*?）|\(.*?\)/g, '').trim();
    const targetNorm = norm(cleanJa);
    const maxRadius =
      spot.regionId === 'kanazawa'
        ? spot.subAreaId === 'kanazawa-other'
          ? 2500
          : 750
        : 6000;

    let best = null;
    let source = '';

    // 1) Try Kanazawa Overpass exact/substring POI match (meter-accurate!)
    if (spot.regionId === 'kanazawa' && kzPois.length > 0 && targetNorm.length >= 2) {
      let bestScore = 0;
      for (const poi of kzPois) {
        const dist = haversineMeters(spot.lat, spot.lng, poi.lat, poi.lng);
        if (dist > maxRadius) continue;

        let score = 0;
        if (poi.normName === targetNorm) score = 100 - dist / 1000;
        else if (targetNorm.length >= 3 && poi.normName.includes(targetNorm))
          score = 80 - dist / 1000;
        else if (poi.normName.length >= 4 && targetNorm.includes(poi.normName))
          score = 72 - dist / 1000;

        if (score > bestScore) {
          bestScore = score;
          best = { lat: poi.lat, lng: poi.lng, title: poi.name, dist };
          source = 'overpass';
        }
      }
    }

    // 2) Try Japan GSI only for specific landmarks/stations (reject bare city/prefecture/town centroids)
    if (!best) {
      const hint = REGION_HINTS[spot.regionId] || '';
      const gsiQuery = spot.googleQuery && !/^\d/.test(spot.googleQuery)
        ? spot.googleQuery
        : `${hint} ${cleanJa}`.trim();
      const results = await queryGsi(gsiQuery);
      for (const r of results) {
        if (/[都道府県市区町村]$/.test(r.title.trim())) continue;
        if (!norm(r.title).includes(targetNorm.slice(0, Math.min(3, targetNorm.length)))) continue;
        const dist = haversineMeters(spot.lat, spot.lng, r.lat, r.lng);
        if (dist <= maxRadius && (!best || dist < best.dist)) {
          best = { lat: r.lat, lng: r.lng, title: r.title, dist };
          source = 'gsi';
        }
      }
    }

    // 3) Fallback to bounded Nominatim with strict name verification
    if (!best && cleanJa.length >= 2) {
      const hint = REGION_HINTS[spot.regionId] || '';
      const q = `${cleanJa} ${hint}`.trim();
      const box = spot.regionId === 'kanazawa' ? 0.03 : 0.12;
      const results = await queryNominatim(q, spot.lat, spot.lng, box);
      const token = targetNorm.slice(0, Math.min(3, targetNorm.length));
      for (const r of results) {
        if (!norm(r.title).includes(token)) continue;
        const dist = haversineMeters(spot.lat, spot.lng, r.lat, r.lng);
        if (dist <= maxRadius && (!best || dist < best.dist)) {
          best = { lat: r.lat, lng: r.lng, title: r.title, dist };
          source = 'nominatim';
        }
      }
      await sleep(1050); // Respect Nominatim 1 req/sec
    }

    if (best) {
      const shift = Math.round(best.dist);
      spot.lat = Number(best.lat.toFixed(6));
      spot.lng = Number(best.lng.toFixed(6));
      if (source === 'overpass') calibratedOverpass++;
      else if (source === 'gsi') calibratedGsi++;
      else calibratedNominatim++;
      if (shift >= 25) {
        console.log(`[${source.padEnd(9)}] ${spot.id} shifted ${shift}m -> (${spot.lat}, ${spot.lng}) [${best.title.slice(0, 35)}]`);
      }
    } else {
      unchanged++;
    }
  }

  // Re-anchor indoor child spots to their calibrated parent if parent moved significantly
  const byId = new Map(spots.map((s) => [s.id, s]));
  for (const spot of spots) {
    if (!spot.parentId || LOCKED_IDS.has(spot.id)) continue;
    const parent = byId.get(spot.parentId);
    if (!parent) continue;
    const dist = haversineMeters(spot.lat, spot.lng, parent.lat, parent.lng);
    // For indoor floors inside FORUS or Ishikawa Prefectural Library, keep within 40m of parent
    if (
      (spot.parentId === 'kz-station-forus' || spot.parentId === 'kz-ishibiki-library') &&
      dist > 45
    ) {
      spot.lat = Number((parent.lat + (Math.random() - 0.5) * 0.00018).toFixed(6));
      spot.lng = Number((parent.lng + (Math.random() - 0.5) * 0.00018).toFixed(6));
    }
  }

  fs.writeFileSync(DATA_PATH, JSON.stringify(spots, null, 2) + '\n', 'utf-8');
  console.log(
    `\nCalibration complete! Overpass: ${calibratedOverpass}, GSI: ${calibratedGsi}, Nominatim: ${calibratedNominatim}, Kept/Locked: ${unchanged} (Total: ${spots.length})`
  );
}

main();
