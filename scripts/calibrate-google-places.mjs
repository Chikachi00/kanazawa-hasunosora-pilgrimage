#!/usr/bin/env node
/**
 * Batch-calibrate all 202 spots in data/hasunosora.json using Google Places API (New).
 *
 * Usage (PowerShell):
 *   $env:GOOGLE_MAPS_API_KEY="AIza..."
 *   node scripts/calibrate-google-places.mjs
 *
 * Uses minimal FieldMask (places.displayName,places.formattedAddress,places.location)
 * so 202 spots stay well inside Google Maps Platform's monthly free quota (5,000 req/mo).
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, '..');
const DATA_PATH = path.join(ROOT, 'data', 'hasunosora.json');
const REGIONS_PATH = path.join(ROOT, 'data', 'regions.json');

const API_KEY = process.env.GOOGLE_MAPS_API_KEY?.trim();
if (!API_KEY) {
  console.error('❌ 请先设置环境变量 GOOGLE_MAPS_API_KEY 再运行本脚本');
  process.exit(1);
}

const REGION_HINTS = {
  kanazawa: { suffix: '石川県金沢市', maxKm: 25, biasRadius: 8000 },
  'ishikawa-around': { suffix: '石川県', maxKm: 55, biasRadius: 30000 },
  noto: { suffix: '石川県', maxKm: 75, biasRadius: 40000 },
  komatsu: { suffix: '石川県小松市', maxKm: 35, biasRadius: 20000 },
  kaga: { suffix: '石川県加賀市', maxKm: 35, biasRadius: 20000 },
  fukui: { suffix: '福井県', maxKm: 40, biasRadius: 20000 },
  matsumoto: { suffix: '長野県', maxKm: 50, biasRadius: 25000 },
  tokyo: { suffix: '', maxKm: 80, biasRadius: 45000 },
  'other-japan': { suffix: '', maxKm: 1500, biasRadius: 0 }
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

function isBareRegionAddress(addr = '') {
  const clean = addr.replace(/^日本、?/, '').replace(/〒\d{3}-\d{4}\s*/, '').trim();
  // Reject bare prefecture or prefecture+city only (e.g., "石川県金沢市")
  return /^[^0-9０-９丁目番地\-−ー]+(県|府|都|道)([^0-9０-９丁目番地\-−ー]+(市|区|町|村))?$/.test(clean);
}

async function searchPlace(textQuery, biasCenter, biasRadius) {
  const body = {
    textQuery,
    languageCode: 'ja',
    regionCode: 'JP',
    maxResultCount: 3
  };
  if (biasCenter && biasRadius > 0) {
    body.locationBias = {
      circle: {
        center: { latitude: biasCenter.lat, longitude: biasCenter.lng },
        radius: biasRadius
      }
    };
  }

  const res = await fetch('https://places.googleapis.com/v1/places:searchText', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'X-Goog-Api-Key': API_KEY,
      'X-Goog-FieldMask': 'places.displayName,places.formattedAddress,places.location'
    },
    body: JSON.stringify(body)
  });

  if (!res.ok) {
    const errText = await res.text();
    throw new Error(`HTTP ${res.status}: ${errText.slice(0, 300)}`);
  }

  const data = await res.json();
  return Array.isArray(data.places) ? data.places : [];
}

async function main() {
  const startArg = process.argv.find((a) => a.startsWith('--start='));
  const startIndex = startArg ? Math.max(0, Number(startArg.split('=')[1]) || 0) : 0;
  const spots = JSON.parse(fs.readFileSync(DATA_PATH, 'utf-8'));
  const regionsFile = JSON.parse(fs.readFileSync(REGIONS_PATH, 'utf-8'));
  const regionMap = new Map(regionsFile.regions.map((r) => [r.id, r]));
  const subAreaMap = new Map();
  for (const r of regionsFile.regions) {
    for (const sub of r.subAreas || []) {
      subAreaMap.set(sub.id, sub);
    }
  }

  let updatedCount = 0;
  let keptCount = 0;
  let skippedCount = 0;
  const changes = [];
  const unmatched = [];

  for (let i = startIndex; i < spots.length; i++) {
    const spot = spots[i];
    const reg = regionMap.get(spot.regionId);
    const sub = spot.subAreaId ? subAreaMap.get(spot.subAreaId) : null;
    const hint = REGION_HINTS[spot.regionId] || { suffix: '', maxKm: 50, biasRadius: 20000 };

    // Build best query (ignore raw lat,lng coordinate strings in googleQuery)
    const rawGoogleQuery = (spot.googleQuery || '').trim();
    const isCoordQuery = /^\s*-?\d+(\.\d+)?\s*,\s*-?\d+(\.\d+)?\s*$/.test(rawGoogleQuery);
    let query = (!isCoordQuery && rawGoogleQuery ? rawGoogleQuery : spot.nameJa || '').trim();
    if (
      hint.suffix &&
      !query.includes('金沢') &&
      !query.includes('石川') &&
      !query.includes('小松') &&
      !query.includes('加賀') &&
      !query.includes('能登') &&
      !query.includes('福井') &&
      !query.includes('松本') &&
      !query.includes('長野')
    ) {
      query = `${query} ${hint.suffix}`;
    }

    const biasCenter = sub
      ? { lat: sub.lat, lng: sub.lng }
      : reg
        ? { lat: reg.lat, lng: reg.lng }
        : null;
    const regionCenter = reg ? { lat: reg.lat, lng: reg.lng } : null;

    try {
      const places = await searchPlace(query, biasCenter, hint.biasRadius);
      // Pick first valid candidate within region radius and not a bare city centroid
      let picked = null;
      for (const p of places) {
        const lat = p.location?.latitude;
        const lng = p.location?.longitude;
        if (!Number.isFinite(lat) || !Number.isFinite(lng)) continue;
        if (isBareRegionAddress(p.formattedAddress)) continue;
        if (regionCenter && hint.maxKm < 1000) {
          const distKm = haversineMeters(regionCenter.lat, regionCenter.lng, lat, lng) / 1000;
          if (distKm > hint.maxKm) continue;
        }
        picked = p;
        break;
      }

      if (!picked) {
        skippedCount++;
        unmatched.push({ id: spot.id, nameJa: spot.nameJa, query });
      } else {
        const newLat = Number(picked.location.latitude.toFixed(6));
        const newLng = Number(picked.location.longitude.toFixed(6));
        const shiftMeters = Math.round(haversineMeters(spot.lat, spot.lng, newLat, newLng));

        if (shiftMeters >= 8) {
          changes.push({
            id: spot.id,
            nameZh: spot.nameZh || spot.nameJa,
            matchedName: picked.displayName?.text || '',
            address: picked.formattedAddress || '',
            old: [spot.lat, spot.lng],
            new: [newLat, newLng],
            shiftMeters
          });
          spot.lat = newLat;
          spot.lng = newLng;
          updatedCount++;
        } else {
          keptCount++;
        }
      }
    } catch (err) {
      console.error(`❌ [${i + 1}/${spots.length}] ${spot.id} (${query}): ${err.message}`);
      if (String(err.message).includes('403')) {
        console.error('🛑 API Key 权限异常，已停止，未修改文件。');
        process.exit(1);
      }
      if (String(err.message).includes('429')) {
        console.warn(`⚠️ 在第 ${i + 1} 个点位触发今日配额上限，已保存前 ${i} 个点位的结果。下次请运行：node scripts/calibrate-google-places.mjs --start=${i}`);
        break;
      }
      skippedCount++;
      unmatched.push({ id: spot.id, nameJa: spot.nameJa, query, error: err.message });
    }

    if ((i + 1) % 25 === 0 || i + 1 === spots.length) {
      console.log(`进度: ${i + 1}/${spots.length} | 已校准: ${updatedCount} | 原已准确(<8m): ${keptCount} | 未匹配跳过: ${skippedCount}`);
    }
    // Gentle throttle (80ms)
    await new Promise((r) => setTimeout(r, 80));
  }

  fs.writeFileSync(DATA_PATH, JSON.stringify(spots, null, 2) + '\n', 'utf-8');

  changes.sort((a, b) => b.shiftMeters - a.shiftMeters);
  console.log('\n✅ 批量校准完成！已写入 data/hasunosora.json');
  console.log(`总计 ${spots.length} 点：校准更新 ${updatedCount} 点，原本已精准 ${keptCount} 点，跳过保留原坐标 ${skippedCount} 点。`);
  console.log('\n位移最大的前 15 个点位：');
  for (const c of changes.slice(0, 15)) {
    console.log(`- ${c.nameZh} (${c.shiftMeters}m) -> ${c.matchedName} [${c.address}]`);
  }
  if (unmatched.length > 0) {
    console.log(`\n未匹配（保留原坐标）的点位 (${unmatched.length} 个)：`);
    for (const u of unmatched.slice(0, 20)) {
      console.log(`- ${u.id}: ${u.nameJa}`);
    }
  }
}

main();
