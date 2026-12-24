import fs from 'node:fs';
import path from 'node:path';
import { Resvg } from '@resvg/resvg-js';

const root = path.resolve(import.meta.dirname, '..', '..');
const docsDir = path.join(root, 'docs');
const fontsDir = path.join(root, 'app', 'src', 'main', 'res', 'font');

const logoSvg = fs.readFileSync(path.join(root, 'assets', 'logo.svg'), 'utf8');
const ogSvg = fs.readFileSync(path.join(root, 'assets', 'og-image.svg'), 'utf8');

const fontFiles = [
  path.join(fontsDir, 'plus_jakarta_sans_regular.ttf'),
  path.join(fontsDir, 'plus_jakarta_sans_medium.ttf'),
  path.join(fontsDir, 'plus_jakarta_sans_semibold.ttf'),
  path.join(fontsDir, 'plus_jakarta_sans_bold.ttf'),
  path.join(fontsDir, 'jetbrains_mono_medium.ttf')
];

function renderPng(svg, width, outPath, useFonts = false) {
  const resvg = new Resvg(svg, {
    fitTo: { mode: 'width', value: width },
    font: useFonts ? { fontFiles, loadSystemFonts: false } : { loadSystemFonts: false }
  });
  const pngData = resvg.render().asPng();
  fs.writeFileSync(outPath, pngData);
  console.log(`Generated ${path.relative(root, outPath)} (${pngData.length} bytes)`);
  return pngData;
}

// Sync SVG brand marks and favicons
fs.mkdirSync(path.join(docsDir, 'assets'), { recursive: true });
fs.copyFileSync(path.join(root, 'assets', 'logo.svg'), path.join(docsDir, 'assets', 'logo.svg'));
fs.copyFileSync(path.join(root, 'assets', 'logo.svg'), path.join(docsDir, 'favicon.svg'));

const png16 = renderPng(logoSvg, 16, path.join(docsDir, 'favicon-16x16.png'));
const png32 = renderPng(logoSvg, 32, path.join(docsDir, 'favicon-32x32.png'));
renderPng(logoSvg, 180, path.join(docsDir, 'apple-touch-icon.png'));
renderPng(logoSvg, 192, path.join(docsDir, 'android-chrome-192x192.png'));
renderPng(logoSvg, 512, path.join(docsDir, 'android-chrome-512x512.png'));
renderPng(ogSvg, 1200, path.join(docsDir, 'og-image.png'), true);

// Build multi-image ICO containing 16x16 and 32x32 PNG entries
function buildIco(images) {
  const header = Buffer.alloc(6);
  header.writeUInt16LE(0, 0); // reserved
  header.writeUInt16LE(1, 2); // ICO type
  header.writeUInt16LE(images.length, 4);

  const entries = [];
  let offset = 6 + images.length * 16;
  for (const img of images) {
    const entry = Buffer.alloc(16);
    entry.writeUInt8(img.size >= 256 ? 0 : img.size, 0);
    entry.writeUInt8(img.size >= 256 ? 0 : img.size, 1);
    entry.writeUInt8(0, 2); // palette
    entry.writeUInt8(0, 3); // reserved
    entry.writeUInt16LE(1, 4); // planes
    entry.writeUInt16LE(32, 6); // bpp
    entry.writeUInt32LE(img.buf.length, 8);
    entry.writeUInt32LE(offset, 12);
    offset += img.buf.length;
    entries.push(entry);
  }
  return Buffer.concat([header, ...entries, ...images.map((i) => i.buf)]);
}

const icoBuf = buildIco([
  { size: 16, buf: png16 },
  { size: 32, buf: png32 }
]);
fs.writeFileSync(path.join(docsDir, 'favicon.ico'), icoBuf);
console.log(`Generated docs/favicon.ico (${icoBuf.length} bytes)`);

// Also emit legacy / OEM-fallback Android launcher mipmap PNGs from the exact same original logo.svg
const roundSvg = logoSvg.replaceAll('rx="30"', 'rx="64"');
const resDir = path.join(root, 'app', 'src', 'main', 'res');
const mipmaps = [
  ['mipmap-mdpi', 48],
  ['mipmap-hdpi', 72],
  ['mipmap-xhdpi', 96],
  ['mipmap-xxhdpi', 144],
  ['mipmap-xxxhdpi', 192]
];
for (const [folder, size] of mipmaps) {
  const dir = path.join(resDir, folder);
  fs.mkdirSync(dir, { recursive: true });
  renderPng(logoSvg, size, path.join(dir, 'ic_launcher.png'));
  renderPng(roundSvg, size, path.join(dir, 'ic_launcher_round.png'));
}
