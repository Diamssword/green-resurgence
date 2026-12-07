#!/usr/bin/env node
/**
 * Validator for green-resurgence `diams` block/item models and textures.
 *
 * Enforces the project art rules:
 *   - 32x32 pixels of authored detail per block face (2 px per model unit)
 *   - textures stitched from 32px cells (file dimensions are multiples of 32)
 *   - hard pixels: alpha is 0 or 255, no anti-aliasing
 *   - simple geometry: detail belongs in the texture, not in extra boxes
 *   - repo model conventions (texture_size 32, tabs, Blockbench credit)
 *
 * Usage:
 *   node check.mjs <model.json | texture.png> [...]
 *   node check.mjs src/main/resources/assets/green_resurgence/models/block/diams/new_block.json
 *
 * Exit code is 1 when any error is reported.
 */

import fs from "node:fs";
import path from "node:path";
import { execFileSync } from "node:child_process";

const FACES = new Set(["north", "south", "east", "west", "up", "down"]);
const EXPECTED_DENSITY = 2.0; // 32 px per 16 model units
const DEFAULTS = {
  maxElements: 32,
  warnElements: 16,
  densityTolerance: 0.25,
  maxColors: 4096,
  minCellColors: 40,
  maxDominant: 0.35,
  minCellStd: 4.0,
  smooth: false,
  strict: false,
  legacy: false,
  allowAlpha: false,
  json: false,
};

const HELP = `Validate green-resurgence models and textures.

Usage:
  node check.mjs [options] <model.json | texture.png> [...]

Options:
  --json                     Machine-readable output
  --strict                   Treat warnings as errors
  --legacy                   Downgrade style errors to warnings (for old assets)
  --allow-alpha              Allow partial alpha (glass, water, translucent)
  --max-elements <n>         Hard element limit (default: ${DEFAULTS.maxElements})
  --warn-elements <n>        Warn above this element count (default: ${DEFAULTS.warnElements})
  --density-tolerance <n>    Allowed deviation from 2.0 px/unit (default: ${DEFAULTS.densityTolerance})
  --max-colors <n>           Warn above this unique-color count (default: ${DEFAULTS.maxColors})
  --min-cell-colors <n>      Minimum unique colors in each used 32px cell (default: ${DEFAULTS.minCellColors})
  --max-dominant <0-1>       Max share of one color in each used cell (default: ${DEFAULTS.maxDominant})
  --min-cell-std <n>         Minimum luma std-dev in each used cell (default: ${DEFAULTS.minCellStd})
  --smooth                   Skip shading checks (intentionally smooth plastic/glass)
  --assets-root <dir>        Path to src/main/resources (auto-detected by default)
  -h, --help                 Show this help

Rules checked:
  * every face must be authored at 32px density (2 px per model unit)
  * texture dimensions are multiples of 32px (32px cells)
  * alpha is hard 0/255 unless --allow-alpha
  * each used cell needs >= ${DEFAULTS.minCellColors} colors, <= ${Math.round(DEFAULTS.maxDominant * 100)}% dominant fill, and std >= ${DEFAULTS.minCellStd}
  * element count stays low; detail belongs in the texture
  * texture_size is [32, 32], tabs, Blockbench credit, no format_version
`;

function parseArgs(argv) {
  const opts = { ...DEFAULTS, assetsRoot: null, paths: [] };
  for (let i = 0; i < argv.length; i++) {
    const a = argv[i];
    if (a === "--json") opts.json = true;
    else if (a === "--strict") opts.strict = true;
    else if (a === "--legacy") opts.legacy = true;
    else if (a === "--allow-alpha") opts.allowAlpha = true;
    else if (a === "--max-elements") opts.maxElements = Number(argv[++i]);
    else if (a === "--warn-elements") opts.warnElements = Number(argv[++i]);
    else if (a === "--density-tolerance") opts.densityTolerance = Number(argv[++i]);
    else if (a === "--max-colors") opts.maxColors = Number(argv[++i]);
    else if (a === "--min-cell-colors") opts.minCellColors = Number(argv[++i]);
    else if (a === "--max-dominant") opts.maxDominant = Number(argv[++i]);
    else if (a === "--min-cell-std") opts.minCellStd = Number(argv[++i]);
    else if (a === "--smooth") opts.smooth = true;
    else if (a === "--assets-root") opts.assetsRoot = path.resolve(argv[++i]);
    else if (a === "--help" || a === "-h") opts.help = true;
    else if (a.startsWith("-")) throw new Error(`Unknown option: ${a}`);
    else opts.paths.push(a);
  }
  if (!Number.isFinite(opts.maxElements) || opts.maxElements < 1) throw new Error("--max-elements must be >= 1");
  if (!Number.isFinite(opts.warnElements) || opts.warnElements < 0) throw new Error("--warn-elements must be >= 0");
  if (!Number.isFinite(opts.densityTolerance) || opts.densityTolerance < 0) throw new Error("--density-tolerance must be >= 0");
  if (!Number.isFinite(opts.minCellColors) || opts.minCellColors < 1) throw new Error("--min-cell-colors must be >= 1");
  if (!Number.isFinite(opts.maxDominant) || opts.maxDominant <= 0 || opts.maxDominant > 1) throw new Error("--max-dominant must be in (0, 1]");
  if (!Number.isFinite(opts.minCellStd) || opts.minCellStd < 0) throw new Error("--min-cell-std must be >= 0");
  return opts;
}

function makeReport(file, kind) {
  return { file, kind, errors: [], warnings: [], info: [] };
}

function error(report, message) {
  report.errors.push(message);
}

function warn(report, message) {
  report.warnings.push(message);
}

/** Style problems become warnings under --legacy. */
function styleError(report, message, opts) {
  if (opts.legacy) warn(report, `${message} (legacy: warning)`);
  else error(report, message);
}

function rel(file) {
  const r = path.relative(process.cwd(), file);
  return r.startsWith("..") ? file : r;
}

function hasCommand(cmd) {
  try {
    execFileSync(cmd, ["-version"], { stdio: "ignore" });
    return true;
  } catch {
    return false;
  }
}

const IM_AVAILABLE = hasCommand("magick") || hasCommand("identify");
const MAGICK = hasCommand("magick") ? "magick" : null;
const CONVERT = hasCommand("convert") ? "convert" : null;

function identifyFormat(format, file) {
  if (MAGICK) {
    return execFileSync(MAGICK, ["identify", "-format", format, file], {
      encoding: "utf8",
      maxBuffer: 8 * 1024 * 1024,
    });
  }
  return execFileSync("identify", ["-format", format, file], {
    encoding: "utf8",
    maxBuffer: 8 * 1024 * 1024,
  });
}

function readRaw(file) {
  const bin = MAGICK || CONVERT;
  if (!bin) throw new Error("ImageMagick not found");
  const [width, height] = identifyFormat("%w %h", file)
    .trim()
    .split(/\s+/)
    .map(Number);
  const data = execFileSync(bin, [file, "-depth", "8", "rgba:-"], {
    maxBuffer: 64 * 1024 * 1024,
  });
  const expected = width * height * 4;
  if (data.length !== expected) {
    throw new Error(`unexpected raw image size ${data.length}, expected ${expected}`);
  }
  return { width, height, data };
}

/** Per-32px-cell shading metrics used by the style checks. */
function analyzeCells(width, height, data) {
  const cells = new Map();
  for (let cy = 0; cy + 32 <= height; cy += 32) {
    for (let cx = 0; cx + 32 <= width; cx += 32) {
      const lumas = [];
      const colors = new Map();
      let opaque = 0;
      for (let y = 0; y < 32; y++) {
        for (let x = 0; x < 32; x++) {
          const i = ((cy + y) * width + (cx + x)) * 4;
          if (data[i + 3] < 128) continue;
          const r = data[i];
          const g = data[i + 1];
          const b = data[i + 2];
          lumas.push(0.2126 * r + 0.7152 * g + 0.0722 * b);
          const key = (r << 16) | (g << 8) | b;
          colors.set(key, (colors.get(key) || 0) + 1);
          opaque++;
        }
      }
      if (opaque === 0) continue;

      const sorted = [...lumas].sort((a, b) => a - b);
      const mean = lumas.reduce((a, b) => a + b, 0) / lumas.length;
      const variance = lumas.reduce((a, b) => a + (b - mean) ** 2, 0) / lumas.length;
      let dominant = 0;
      for (const count of colors.values()) dominant = Math.max(dominant, count);

      cells.set(`${cx / 32},${cy / 32}`, {
        col: cx / 32,
        row: cy / 32,
        opaque,
        colors: colors.size,
        dominant: dominant / opaque,
        mean,
        std: Math.sqrt(variance),
        spread:
          sorted[Math.floor(sorted.length * 0.9)] - sorted[Math.floor(sorted.length * 0.1)],
      });
    }
  }
  return cells;
}

function imageInfo(file) {
  const { width, height, data } = readRaw(file);
  const colors = new Set();
  const alphas = new Set();
  for (let i = 0; i < data.length; i += 4) {
    colors.add(data.readUInt32BE(i));
    alphas.add(data[i + 3]);
  }
  const alphaList = [...alphas].sort((a, b) => a - b);

  return {
    width,
    height,
    colors: colors.size,
    alphas: alphaList.map((a) => a.toString(16).padStart(2, "0").toUpperCase()),
    partialAlpha: alphaList.some((a) => a !== 0 && a !== 255),
    cells: analyzeCells(width, height, data),
  };
}

function findAssetsRoot(start) {
  let dir = path.resolve(start);
  try {
    if (fs.statSync(dir).isFile()) dir = path.dirname(dir);
  } catch {
    return null;
  }
  for (let i = 0; i < 12; i++) {
    if (fs.existsSync(path.join(dir, "assets", "green_resurgence"))) return dir;
    const parent = path.dirname(dir);
    if (parent === dir) break;
    dir = parent;
  }
  return null;
}

function resolveTexture(ref, assetsRoot) {
  if (!assetsRoot || typeof ref !== "string") return null;
  if (ref.startsWith("data:") || ref.startsWith("#") || ref.startsWith("/")) return null;
  const idx = ref.indexOf(":");
  if (idx < 0) return null;
  const namespace = ref.slice(0, idx);
  const p = ref.slice(idx + 1);
  const base = path.basename(assetsRoot) === "assets" ? assetsRoot : path.join(assetsRoot, "assets");
  return path.join(base, namespace, "textures", p.endsWith(".png") ? p : `${p}.png`);
}

function faceDims(face, from, to) {
  const dx = Math.abs(to[0] - from[0]);
  const dy = Math.abs(to[1] - from[1]);
  const dz = Math.abs(to[2] - from[2]);
  switch (face) {
    case "north":
    case "south":
      return [dx, dy];
    case "east":
    case "west":
      return [dz, dy];
    case "up":
    case "down":
      return [dx, dz];
    default:
      return null;
  }
}

const textureReports = new Map();

function ensureTexture(file, opts) {
  const abs = path.resolve(file);
  if (textureReports.has(abs)) return textureReports.get(abs);

  const report = makeReport(abs, "texture");
  textureReports.set(abs, report);

  if (!fs.existsSync(abs)) {
    error(report, "texture file is missing");
    return report;
  }
  if (!IM_AVAILABLE) {
    warn(report, "ImageMagick not found; skipped pixel checks");
    return report;
  }

  let info;
  try {
    info = imageInfo(abs);
  } catch (e) {
    error(report, `could not read image: ${e.message}`);
    return report;
  }

  report._info = info;
  report.info.push(`${info.width}x${info.height}, ${info.colors} unique colors`);

  if (info.width % 32 !== 0 || info.height % 32 !== 0) {
    styleError(
      report,
      `texture is ${info.width}x${info.height}; dimensions must be multiples of 32px (32px face cells)`,
      opts,
    );
  }
  if (info.width < 32 || info.height < 32) {
    styleError(report, "texture is smaller than a 32x32 face", opts);
  }
  if (info.partialAlpha && !opts.allowAlpha) {
    warn(
      report,
      `partial alpha found (${info.alphas.join(", ")}); new pixel art should use hard 0/255 alpha`,
    );
  }
  if (info.colors > opts.maxColors) {
    warn(report, `${info.colors} unique colors (> ${opts.maxColors}); reduce noise or palette`);
  }

  return report;
}

/** Enforce distributed shading on the cells the model actually samples. */
function checkShading(report, usedCells, opts) {
  if (opts.smooth || report._shaded) return;
  report._shaded = true;
  const info = report._info;
  if (!info || !info.cells) return;

  const keys = usedCells ? [...usedCells] : [...info.cells.keys()];
  let checked = 0;
  for (const key of keys) {
    const cell = info.cells.get(key);
    if (!cell || cell.opaque < 512) continue; // skip mostly transparent/filler cells
    checked++;
    const label = `cell (${cell.col},${cell.row})`;

    if (cell.colors < opts.minCellColors) {
      styleError(
        report,
        `${label} has ${cell.colors} unique colors (< ${opts.minCellColors}); ` +
          `add distributed value steps instead of flat fills`,
        opts,
      );
    }
    if (cell.dominant > opts.maxDominant) {
      styleError(
        report,
        `${label} is ${(cell.dominant * 100).toFixed(0)}% one color ` +
          `(> ${(opts.maxDominant * 100).toFixed(0)}%); break up flat areas with mottling and bevels`,
        opts,
      );
    }
    if (cell.std < opts.minCellStd) {
      styleError(
        report,
        `${label} luma std ${cell.std.toFixed(1)} (< ${opts.minCellStd}); increase value contrast`,
        opts,
      );
    }
  }
  if (checked) report.info.push(`shading checked on ${checked} used cell(s)`);
}

function checkModel(file, opts) {
  const report = makeReport(file, "model");
  let raw;
  try {
    raw = fs.readFileSync(file, "utf8");
  } catch (e) {
    error(report, `could not read file: ${e.message}`);
    return report;
  }

  let json;
  try {
    json = JSON.parse(raw);
  } catch (e) {
    error(report, `invalid JSON: ${e.message}`);
    return report;
  }

  // Ignore JSON that is not a block/item model (lang, blockstates, etc.).
  const isModel = Array.isArray(json.elements) || json.textures || json.parent || json.display;
  if (!isModel) {
    report.info.push("not a block/item model; skipped");
    return report;
  }

  // Parent-only item models intentionally have no geometry or textures.
  if (!Array.isArray(json.elements) && typeof json.parent === "string") {
    report.info.push("parent-only item model; structural checks skipped");
    return report;
  }

  const assetsRoot = opts.assetsRoot || findAssetsRoot(file);
  if (!assetsRoot) {
    warn(report, "could not locate src/main/resources; pass --assets-root to check textures");
  }

  const ts = json.texture_size;
  if (!Array.isArray(ts) || ts[0] !== 32 || ts[1] !== 32) {
    warn(report, `texture_size should be [32, 32] (got ${JSON.stringify(ts)})`);
  }
  if (!json.credit || !String(json.credit).includes("Blockbench")) {
    warn(report, 'missing credit: "Made with Blockbench"');
  }
  if ("format_version" in json) {
    warn(report, "format_version is present; repo models omit it");
  }
  if (
    file.includes(`${path.sep}models${path.sep}block${path.sep}`) &&
    raw.includes('\n  "') &&
    !raw.includes('\n\t"')
  ) {
    warn(report, "indentation looks like spaces; block models use tabs");
  }

  const elements = Array.isArray(json.elements) ? json.elements : [];
  const usedCells = new Map(); // texture file -> Set of "col,row" cells sampled by faces
  if (elements.length === 0) warn(report, "model has no elements");
  if (elements.length > opts.maxElements) {
    styleError(
      report,
      `${elements.length} elements exceeds the ${opts.maxElements}-element limit; move detail into the texture`,
      opts,
    );
  } else if (elements.length > opts.warnElements) {
    warn(
      report,
      `${elements.length} elements (> ${opts.warnElements}); confirm each box changes the silhouette`,
    );
  }

  // Check every declared texture, even if no face references it.
  for (const [key, ref] of Object.entries(json.textures || {})) {
    if (typeof ref !== "string") continue;
    const texFile = resolveTexture(ref, assetsRoot);
    if (!texFile) {
      warn(report, `texture "${key}" is not a namespaced path: ${ref}`);
      continue;
    }
    if (!fs.existsSync(texFile)) {
      error(report, `texture "${key}" is missing: ${rel(texFile)}`);
      continue;
    }
    ensureTexture(texFile, opts);
  }

  elements.forEach((el, index) => {
    const name = el.name ? ` "${el.name}"` : "";
    const from = el.from;
    const to = el.to;
    if (!Array.isArray(from) || !Array.isArray(to) || from.length !== 3 || to.length !== 3) {
      error(report, `element ${index}${name} has invalid from/to`);
      return;
    }
    for (let axis = 0; axis < 3; axis++) {
      if (!Number.isFinite(from[axis]) || !Number.isFinite(to[axis])) {
        error(report, `element ${index}${name} has a non-numeric coordinate`);
        return;
      }
      if (from[axis] === to[axis]) {
        warn(report, `element ${index}${name} has zero thickness on axis ${"xyz"[axis]}`);
      }
      if (from[axis] > to[axis]) {
        warn(report, `element ${index}${name} has from > to on axis ${"xyz"[axis]}`);
      }
    }

    for (const [face, def] of Object.entries(el.faces || {})) {
      if (!FACES.has(face)) {
        warn(report, `element ${index}${name} has unknown face "${face}"`);
        continue;
      }
      const uv = def && def.uv;
      if (!Array.isArray(uv) || uv.length !== 4 || uv.some((v) => !Number.isFinite(v))) {
        error(report, `element ${index}${name} face ${face} has invalid uv`);
        continue;
      }
      if (uv.some((v) => v < -0.001 || v > 16.001)) {
        styleError(
          report,
          `element ${index}${name} face ${face} uv ${JSON.stringify(uv)} is outside 0..16`,
          opts,
        );
      }

      const texRef = def.texture;
      if (typeof texRef !== "string" || !texRef.startsWith("#")) {
        warn(report, `element ${index}${name} face ${face} has no #texture reference`);
        continue;
      }
      const key = texRef.slice(1);
      const ref = (json.textures || {})[key];
      if (typeof ref !== "string") {
        error(report, `element ${index}${name} face ${face} references missing texture key ${texRef}`);
        continue;
      }
      const texFile = resolveTexture(ref, assetsRoot);
      if (!texFile) continue;
      const texReport = ensureTexture(texFile, opts);
      const info = texReport._info;
      if (!info) continue;

      // Track which 32px cells this face samples, so shading is checked only
      // on authored cells (not atlas filler).
      if (!usedCells.has(texFile)) usedCells.set(texFile, new Set());
      const cellSet = usedCells.get(texFile);
      const x1 = Math.min(uv[0], uv[2]);
      const x2 = Math.max(uv[0], uv[2]);
      const y1 = Math.min(uv[1], uv[3]);
      const y2 = Math.max(uv[1], uv[3]);
      const px1 = Math.max(0, Math.floor((x1 / 16) * info.width));
      const px2 = Math.max(
        px1,
        Math.min(info.width - 1, Math.ceil((x2 / 16) * info.width) - 1),
      );
      const py1 = Math.max(0, Math.floor((y1 / 16) * info.height));
      const py2 = Math.max(
        py1,
        Math.min(info.height - 1, Math.ceil((y2 / 16) * info.height) - 1),
      );
      for (let cy = Math.floor(py1 / 32); cy <= Math.floor(py2 / 32); cy++) {
        for (let cx = Math.floor(px1 / 32); cx <= Math.floor(px2 / 32); cx++) {
          cellSet.add(`${cx},${cy}`);
        }
      }

      const dims = faceDims(face, from, to);
      if (!dims) continue;
      const [geomW, geomH] = dims;
      if (geomW < 8 || geomH < 8) continue; // tiny detail faces are allowed to reuse pixels

      let uvW = Math.abs(uv[2] - uv[0]);
      let uvH = Math.abs(uv[3] - uv[1]);
      if (((def.rotation || 0) % 180) === 90) [uvW, uvH] = [uvH, uvW];

      const pxW = (uvW / 16) * info.width;
      const pxH = (uvH / 16) * info.height;
      const densityX = pxW / geomW;
      const densityY = pxH / geomH;
      const tol = opts.densityTolerance;

      if (
        Math.abs(densityX - EXPECTED_DENSITY) > tol ||
        Math.abs(densityY - EXPECTED_DENSITY) > tol
      ) {
        styleError(
          report,
          `element ${index}${name} face ${face} is ${densityX.toFixed(2)}x${densityY.toFixed(2)} px/unit; ` +
            `expected ${EXPECTED_DENSITY.toFixed(1)}±${tol} (32px per 16u face)`,
          opts,
        );
      }
    }
  });

  for (const [texFile, cells] of usedCells) {
    const texReport = textureReports.get(path.resolve(texFile));
    if (texReport) checkShading(texReport, cells, opts);
  }

  return report;
}

function checkTexturePath(file, opts) {
  const report = ensureTexture(file, opts);
  checkShading(report, null, opts);
  return report;
}

function collectFiles(targets, opts) {
  const models = [];
  const textures = [];
  for (const target of targets) {
    if (typeof target !== "string" || target.trim() === "") {
      throw new Error("empty path argument");
    }
    const abs = path.resolve(target);
    let stat;
    try {
      stat = fs.statSync(abs);
    } catch {
      models.push(abs); // let the checker report it as missing/invalid
      continue;
    }
    if (stat.isDirectory()) {
      for (const entry of fs.readdirSync(abs, { withFileTypes: true })) {
        const p = path.join(abs, entry.name);
        if (entry.isDirectory()) {
          if (entry.name === "node_modules" || entry.name === ".git") continue;
          const nested = collectFiles([p], opts);
          models.push(...nested.models);
          textures.push(...nested.textures);
        } else if (entry.name.endsWith(".json")) {
          models.push(p);
        }
      }
    } else if (abs.endsWith(".json")) {
      models.push(abs);
    } else if (abs.endsWith(".png")) {
      textures.push(abs);
    } else {
      throw new Error(`Unsupported file type: ${target} (expected .json or .png)`);
    }
  }
  return { models, textures };
}

function summarize(reports) {
  const summary = {
    models: 0,
    textures: 0,
    errors: 0,
    warnings: 0,
  };
  for (const r of reports) {
    if (r.kind === "model") summary.models++;
    else summary.textures++;
    summary.errors += r.errors.length;
    summary.warnings += r.warnings.length;
  }
  return summary;
}

function printReport(report) {
  const mark = report.errors.length ? "✗" : report.warnings.length ? "!" : "✓";
  console.log(`${mark} ${report.kind}: ${rel(report.file)}`);
  for (const message of report.errors) console.log(`   error: ${message}`);
  for (const message of report.warnings) console.log(`   warn:  ${message}`);
  for (const message of report.info) console.log(`   info:  ${message}`);
}

function main() {
  const opts = parseArgs(process.argv.slice(2));
  if (opts.help) {
    console.log(HELP);
    return;
  }
  if (opts.paths.length === 0) {
    console.error(HELP);
    process.exit(2);
  }

  const { models, textures } = collectFiles(opts.paths, opts);
  const modelReports = models.map((file) => checkModel(file, opts));
  for (const file of textures) checkTexturePath(file, opts);

  const reports = [...modelReports, ...textureReports.values()];

  if (opts.strict) {
    for (const r of reports) {
      if (r.warnings.length) {
        r.errors.push(...r.warnings);
        r.warnings = [];
      }
    }
  }

  const summary = summarize(reports);
  const ok = summary.errors === 0;

  if (opts.json) {
    console.log(
      JSON.stringify(
        {
          ok,
          summary,
          reports: reports.map((r) => ({
            file: rel(r.file),
            kind: r.kind,
            errors: r.errors,
            warnings: r.warnings,
            info: r.info,
          })),
        },
        null,
        2,
      ),
    );
  } else {
    for (const report of reports) printReport(report);
    console.log("");
    console.log(
      `${summary.models} model(s), ${summary.textures} texture(s): ` +
        `${summary.errors} error(s), ${summary.warnings} warning(s)`,
    );
    if (!ok) console.log("Fix the errors above. Legacy assets can be checked with --legacy.");
  }

  process.exit(ok ? 0 : 1);
}

try {
  main();
} catch (e) {
  console.error(`Error: ${e instanceof Error ? e.message : e}`);
  process.exit(2);
}
