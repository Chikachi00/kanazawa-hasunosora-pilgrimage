/**
 * Validate shared pilgrimage datasets in data/ and verify byte-identical copies
 * in apps/web/public/data and apps/android/app/src/main/assets/data.
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, '..');
const DATA_DIR = path.join(ROOT, 'data');

const SYNC_TARGETS = [
  path.join(ROOT, 'apps/web/public/data'),
  path.join(ROOT, 'apps/android/app/src/main/assets/data'),
];

const FILES = ['hasunosora.json', 'regions.json', 'categories.json'];

const VALID_PLACE_TYPES = new Set([
  'station',
  'dessert',
  'drink',
  'meal',
  'cafe',
  'snack',
  'shop',
  'experience',
  'game',
  'spot',
  'passby',
]);

const VALID_STATUSES = new Set([
  'open',
  'closed_permanently',
  'renovating',
  'removed',
  'no_photo',
]);

const errors = [];

// 1. Check byte-identical sync across all copies
for (const file of FILES) {
  const srcPath = path.join(DATA_DIR, file);
  if (!fs.existsSync(srcPath)) {
    errors.push(`Missing source data file: data/${file}`);
    continue;
  }
  const srcBuf = fs.readFileSync(srcPath);
  for (const targetDir of SYNC_TARGETS) {
    const targetPath = path.join(targetDir, file);
    if (!fs.existsSync(targetPath)) {
      errors.push(`Missing synced file: ${path.relative(ROOT, targetPath)} (run npm run sync:assets)`);
      continue;
    }
    const targetBuf = fs.readFileSync(targetPath);
    if (!srcBuf.equals(targetBuf)) {
      errors.push(
        `Out-of-sync data file: ${path.relative(ROOT, targetPath)} differs from data/${file} (run npm run sync:assets)`
      );
    }
  }
}

// 2. Validate JSON schema & referential integrity
const regionsJson = JSON.parse(fs.readFileSync(path.join(DATA_DIR, 'regions.json'), 'utf8'));
const categoriesJson = JSON.parse(fs.readFileSync(path.join(DATA_DIR, 'categories.json'), 'utf8'));
const spotsJson = JSON.parse(fs.readFileSync(path.join(DATA_DIR, 'hasunosora.json'), 'utf8'));

const regionMap = new Map();
for (const r of regionsJson.regions ?? []) {
  regionMap.set(r.id, new Set((r.subAreas ?? []).map((s) => s.id)));
}

const categoryIds = new Set((categoriesJson ?? []).map((c) => c.id));
if (categoryIds.size === 0) {
  errors.push('categories.json contains no categories');
}

const seenIds = new Set();
for (let i = 0; i < spotsJson.length; i++) {
  const spot = spotsJson[i];
  const label = `spot[${i}] (${spot?.id ?? 'unknown'})`;

  if (!spot.id || typeof spot.id !== 'string') {
    errors.push(`${label}: missing string id`);
  } else if (seenIds.has(spot.id)) {
    errors.push(`${label}: duplicate spot id`);
  } else {
    seenIds.add(spot.id);
  }

  if (!spot.nameJa && !spot.nameZh) {
    errors.push(`${label}: missing both nameJa and nameZh`);
  }

  if (!regionMap.has(spot.regionId)) {
    errors.push(`${label}: unknown regionId "${spot.regionId}"`);
  } else if (spot.subAreaId) {
    const subAreas = regionMap.get(spot.regionId);
    if (!subAreas.has(spot.subAreaId)) {
      errors.push(`${label}: unknown subAreaId "${spot.subAreaId}" for region "${spot.regionId}"`);
    }
  }

  if (!categoryIds.has(spot.sourceTag)) {
    errors.push(`${label}: unknown sourceTag "${spot.sourceTag}"`);
  }

  if (spot.placeType && !VALID_PLACE_TYPES.has(spot.placeType)) {
    errors.push(`${label}: unexpected placeType "${spot.placeType}"`);
  }

  if (typeof spot.lat !== 'number' || !Number.isFinite(spot.lat) || spot.lat < -90 || spot.lat > 90) {
    errors.push(`${label}: invalid lat ${spot.lat}`);
  }
  if (typeof spot.lng !== 'number' || !Number.isFinite(spot.lng) || spot.lng < -180 || spot.lng > 180) {
    errors.push(`${label}: invalid lng ${spot.lng}`);
  }

  if (spot.status && !VALID_STATUSES.has(spot.status)) {
    errors.push(`${label}: invalid status "${spot.status}"`);
  }
}

// 3. Check Android build.gradle.kts version matches apps/web/public/version.json
const gradlePath = path.join(ROOT, 'apps/android/app/build.gradle.kts');
const versionJsonPath = path.join(ROOT, 'apps/web/public/version.json');
if (fs.existsSync(gradlePath) && fs.existsSync(versionJsonPath)) {
  const gradleText = fs.readFileSync(gradlePath, 'utf8');
  const vCodeMatch = gradleText.match(/versionCode\s*=\s*(\d+)/);
  const vNameMatch = gradleText.match(/versionName\s*=\s*"([^"]+)"/);
  const versionJson = JSON.parse(fs.readFileSync(versionJsonPath, 'utf8'));
  if (vCodeMatch && Number(vCodeMatch[1]) !== versionJson.versionCode) {
    errors.push(
      `Version mismatch: build.gradle.kts versionCode=${vCodeMatch[1]} != apps/web/public/version.json versionCode=${versionJson.versionCode}`
    );
  }
  if (vNameMatch && vNameMatch[1] !== versionJson.versionName) {
    errors.push(
      `Version mismatch: build.gradle.kts versionName="${vNameMatch[1]}" != apps/web/public/version.json versionName="${versionJson.versionName}"`
    );
  }
}

if (errors.length > 0) {
  console.error(`Data validation FAILED with ${errors.length} error(s):`);
  for (const err of errors) {
    console.error(`  - ${err}`);
  }
  process.exit(1);
}

console.log(
  `Data validation PASSED: ${spotsJson.length} spots, ${regionMap.size} regions, ${categoryIds.size} categories, 3 copies byte-identical.`
);
