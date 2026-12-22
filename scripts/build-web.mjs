import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const ROOT = path.resolve(__dirname, "..");

const WEB_SRC = path.join(ROOT, "web");
const DIST = path.join(ROOT, "dist");
const SPEECH_JSON_SRC = path.join(ROOT, "app", "src", "main", "assets", "pidato_500.json");
const DRAWABLE_SRC = path.join(ROOT, "app", "src", "main", "res", "drawable");
const FONT_SRC = path.join(ROOT, "app", "src", "main", "res", "font");

function ensureDir(dir) {
  fs.mkdirSync(dir, { recursive: true });
}

function copyFile(src, dest) {
  if (!fs.existsSync(src)) {
    throw new Error(`File tidak ditemukan: ${path.relative(ROOT, src)}`);
  }
  ensureDir(path.dirname(dest));
  fs.copyFileSync(src, dest);
}

function copyDir(srcDir, destDir) {
  ensureDir(destDir);
  for (const entry of fs.readdirSync(srcDir, { withFileTypes: true })) {
    const srcPath = path.join(srcDir, entry.name);
    const destPath = path.join(destDir, entry.name);
    if (entry.isDirectory()) {
      copyDir(srcPath, destPath);
    } else {
      fs.copyFileSync(srcPath, destPath);
    }
  }
}

function folderStats(dir) {
  let files = 0;
  let bytes = 0;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      const sub = folderStats(full);
      files += sub.files;
      bytes += sub.bytes;
    } else {
      files += 1;
      bytes += fs.statSync(full).size;
    }
  }
  return { files, bytes };
}

function main() {
  console.log("Membangun versi web Gudang Pidato Islami Anak...");

  fs.rmSync(DIST, { recursive: true, force: true });
  ensureDir(DIST);

  // 1. Copy static web files (HTML, CSS, JS, manifest, _headers)
  copyDir(WEB_SRC, DIST);

  // 2. Validate & copy 500-speech dataset from Android assets
  const rawJson = fs.readFileSync(SPEECH_JSON_SRC, "utf8");
  const speeches = JSON.parse(rawJson);
  if (!Array.isArray(speeches) || speeches.length < 500) {
    throw new Error(`Dataset pidato tidak valid: ditemukan ${Array.isArray(speeches) ? speeches.length : 0} naskah.`);
  }
  copyFile(SPEECH_JSON_SRC, path.join(DIST, "data", "pidato_500.json"));

  // 3. Copy visual artwork from Android drawables
  copyFile(
    path.join(DRAWABLE_SRC, "img_banner_anak_kartun.jpg"),
    path.join(DIST, "assets", "img_banner_anak_kartun.jpg"),
  );
  copyFile(
    path.join(DRAWABLE_SRC, "img_screen_backdrop.jpg"),
    path.join(DIST, "assets", "img_screen_backdrop.jpg"),
  );
  copyFile(
    path.join(DRAWABLE_SRC, "ic_mimbar_logo_1797304778314.jpg"),
    path.join(DIST, "assets", "icon.jpg"),
  );

  // 4. Copy bundled fonts from Android res/font
  copyFile(path.join(FONT_SRC, "plus_jakarta_sans.ttf"), path.join(DIST, "fonts", "plus_jakarta_sans.ttf"));
  copyFile(path.join(FONT_SRC, "amiri.ttf"), path.join(DIST, "fonts", "amiri.ttf"));

  const stats = folderStats(DIST);
  const mb = (stats.bytes / (1024 * 1024)).toFixed(2);
  console.log(`Selesai! ${speeches.length} pidato siap di ./dist (${stats.files} file, ${mb} MB).`);
}

main();
