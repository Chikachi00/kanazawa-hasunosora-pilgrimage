/**
 * Sync shared JSON datasets from data/ to both Web (apps/web/public/data)
 * and Kotlin Android (apps/android/app/src/main/assets/data).
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, '..');
const DATA_DIR = path.join(ROOT, 'data');

const TARGETS = [
  path.join(ROOT, 'apps/web/public/data'),
  path.join(ROOT, 'apps/android/app/src/main/assets/data')
];

const FILES = ['hasunosora.json', 'regions.json', 'categories.json'];

for (const target of TARGETS) {
  fs.mkdirSync(target, { recursive: true });
  for (const file of FILES) {
    fs.copyFileSync(path.join(DATA_DIR, file), path.join(target, file));
  }
  console.log(`Synced ${FILES.length} data files -> ${path.relative(ROOT, target)}`);
}
