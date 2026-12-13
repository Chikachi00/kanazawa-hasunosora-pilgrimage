/**
 * Optional Nominatim (OSM) geocoding helper for spots missing coordinates
 * Usage: node scripts/geocode.mjs
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const DATA_PATH = path.resolve(__dirname, '../data/hasunosora.json');

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

async function main() {
  const spots = JSON.parse(fs.readFileSync(DATA_PATH, 'utf-8'));
  const missing = spots.filter((s) => typeof s.lat !== 'number' || typeof s.lng !== 'number');

  if (missing.length === 0) {
    console.log(`All ${spots.length} spots already have valid coordinates.`);
    return;
  }

  let updated = 0;
  for (const spot of missing) {
    const query = spot.googleQuery || `${spot.nameJa} 日本`;
    const url = `https://nominatim.openstreetmap.org/search?format=json&limit=1&q=${encodeURIComponent(query)}`;
    try {
      const res = await fetch(url, {
        headers: { 'User-Agent': 'kanazawa-hasunosora-pilgrimage/0.1' }
      });
      if (res.ok) {
        const items = await res.json();
        if (Array.isArray(items) && items.length > 0) {
          spot.lat = Number(Number(items[0].lat).toFixed(6));
          spot.lng = Number(Number(items[0].lon).toFixed(6));
          updated++;
          console.log(`Geocoded ${spot.nameJa} -> (${spot.lat}, ${spot.lng})`);
        }
      }
    } catch (err) {
      console.warn(`Failed geocoding ${spot.nameJa}: ${err.message}`);
    }
    await sleep(1100); // Respect Nominatim 1 req/sec rate limit
  }

  if (updated > 0) {
    fs.writeFileSync(DATA_PATH, JSON.stringify(spots, null, 2) + '\n', 'utf-8');
  }
  console.log(`Geocoding complete. Updated ${updated} spots.`);
}

main();
