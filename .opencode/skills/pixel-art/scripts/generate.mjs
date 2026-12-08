#!/usr/bin/env node
// Project-local wrapper around /home/diamssword/Dev/Git/runpod_cli.
//
// Safety model:
//   - Dry run by default. Credits are only spent with --yes.
//   - Identical workflow+prompt reuses the cached image.
//   - Daily generation cap (default 3) protects against loops.
//   - Explicit --out paths are not overwritten without --force.

import fs from "node:fs";
import path from "node:path";
import crypto from "node:crypto";
import { spawn } from "node:child_process";
import { fileURLToPath } from "node:url";

const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url));
const PROJECT_ROOT = path.resolve(SCRIPT_DIR, "../../../..");
const CLI_DIR = process.env.RUNPOD_CLI_DIR
  ? path.resolve(process.env.RUNPOD_CLI_DIR)
  : path.resolve(PROJECT_ROOT, "..", "runpod_cli");
const CLI_ENTRY = path.join(CLI_DIR, "cli.ts");
const WORKFLOWS_DIR = path.join(CLI_DIR, "workflows");
const STATE_DIR = path.join(PROJECT_ROOT, ".opencode", "state", "pixel-art");
const STATE_FILE = path.join(STATE_DIR, "state.json");
const DEFAULT_WORKFLOW = "resurgence";
const DEFAULT_MAX_PER_DAY = 3;
const DEFAULT_OUT_DIR = path.join(
  PROJECT_ROOT,
  "src/main/resources/assets/green_resurgence/textures/block/diams/generated",
);

const HELP = `Pixel-art generation for green-resurgence (RunPod CLI wrapper)

Usage:
  node .opencode/skills/pixel-art/scripts/generate.mjs [options] "<prompt>"

Options:
  -w, --workflow <name>   Workflow to run (default: ${DEFAULT_WORKFLOW})
  -o, --out <path>        Copy the result here (project-relative or absolute)
  -i, --image <path>      Reference image (repeatable; workflows with $IMAGE slots)
      --prompt <text>     Prompt (alternative to positional arguments)
  -y, --yes               Actually spend credits (default is a dry run)
  -f, --force             Regenerate even if this prompt is cached; allow overwrite
      --no-copy           Do not copy; report the RunPod output path only
      --json              Print a machine-readable summary
      --list-workflows    List available workflows and exit
      --max-per-day <n>   Daily generation cap (default: ${DEFAULT_MAX_PER_DAY})
      --ignore-budget     Bypass the daily cap (still requires --yes)
      --timeout <sec>     RunPod timeout (sets RUNPOD_TIMEOUT_SECONDS)
  -h, --help              Show this help

Default output:
  src/main/resources/assets/green_resurgence/textures/block/diams/generated/

Examples:
  node .opencode/skills/pixel-art/scripts/generate.mjs "rusted atm casing"
  node .opencode/skills/pixel-art/scripts/generate.mjs --yes "rusted atm casing"
  node .opencode/skills/pixel-art/scripts/generate.mjs -w krea2_pixel_nobg --out textures/item/atm_card.png "atm card icon"
  node .opencode/skills/pixel-art/scripts/generate.mjs -w krea2_refmix --image subject.png --image style.png --out refmix.png "the subject from Picture 1 in the style of Picture 2"
`;

function fail(message) {
  throw new Error(message);
}

function parseArgs(argv) {
  const opts = {
    workflow: DEFAULT_WORKFLOW,
    out: null,
    prompt: null,
    images: [],
    yes: false,
    force: false,
    noCopy: false,
    json: false,
    listWorkflows: false,
    maxPerDay: Number(process.env.PIXEL_ART_MAX_PER_DAY ?? DEFAULT_MAX_PER_DAY),
    ignoreBudget: false,
    timeout: null,
    help: false,
  };
  const positional = [];

  for (let i = 0; i < argv.length; i++) {
    const a = argv[i];
    if (a === "--") {
      positional.push(...argv.slice(i + 1));
      break;
    }
    if (a === "--workflow" || a === "-w") opts.workflow = argv[++i];
    else if (a === "--out" || a === "-o") opts.out = argv[++i];
    else if (a === "--image" || a === "-i") {
      const image = argv[++i];
      if (!image) fail("--image requires a path");
      opts.images.push(image);
    }
    else if (a === "--prompt") opts.prompt = argv[++i];
    else if (a === "--yes" || a === "-y") opts.yes = true;
    else if (a === "--force" || a === "-f") opts.force = true;
    else if (a === "--no-copy") opts.noCopy = true;
    else if (a === "--json") opts.json = true;
    else if (a === "--list-workflows") opts.listWorkflows = true;
    else if (a === "--max-per-day") opts.maxPerDay = Number(argv[++i]);
    else if (a === "--ignore-budget") opts.ignoreBudget = true;
    else if (a === "--timeout") opts.timeout = Number(argv[++i]);
    else if (a === "--help" || a === "-h") opts.help = true;
    else if (a.startsWith("-")) fail(`Unknown option: ${a}`);
    else positional.push(a);
  }

  if (!opts.prompt) opts.prompt = positional.join(" ").trim();
  return opts;
}

function assertCli() {
  if (!fs.existsSync(CLI_ENTRY)) {
    fail(`RunPod CLI not found at ${CLI_ENTRY}. Set RUNPOD_CLI_DIR to its directory.`);
  }
  if (!fs.existsSync(WORKFLOWS_DIR)) {
    fail(`Workflows directory not found at ${WORKFLOWS_DIR}.`);
  }
}

function countImageSlots(value) {
  let max = 0;
  const scan = (item) => {
    if (typeof item === "string") {
      for (const match of item.matchAll(/\$IMAGE(\d+)/g)) {
        max = Math.max(max, Number(match[1]));
      }
    } else if (Array.isArray(item)) {
      item.forEach(scan);
    } else if (item && typeof item === "object") {
      Object.values(item).forEach(scan);
    }
  };
  scan(value);
  return max;
}

function describeWorkflow(json) {
  const nodes = Object.values(json || {});
  const refiner = nodes.find((n) => n && n.class_type === "Krea2PixelArtRefiner");
  const latent = nodes.find((n) => n && n.class_type === "EmptyLatentImage");
  const save = nodes.find((n) => n && n.class_type === "SaveImage");
  const transparent = nodes.some((n) => n && n.class_type === "RemoveBackground");
  return {
    width: refiner?.inputs?.width ?? latent?.inputs?.width ?? null,
    height: refiner?.inputs?.height ?? latent?.inputs?.height ?? null,
    colors: refiner?.inputs?.colors ?? null,
    transparent,
    referenceSlots: countImageSlots(nodes),
    filenamePrefix: save?.inputs?.filename_prefix ?? null,
  };
}

function listWorkflows() {
  assertCli();
  const files = fs.readdirSync(WORKFLOWS_DIR)
    .filter((f) => f.endsWith(".json"))
    .sort();
  return files.map((file) => {
    const name = path.basename(file, ".json");
    let meta = {};
    try {
      meta = describeWorkflow(JSON.parse(fs.readFileSync(path.join(WORKFLOWS_DIR, file), "utf8")));
    } catch {}
    return { name, ...meta };
  });
}

function formatWorkflow(meta) {
  if (!meta) return "";
  const size = meta.width && meta.height ? `${meta.width}x${meta.height}` : "unknown size";
  const colors = meta.colors ? `, ${meta.colors} colors` : "";
  const refs = meta.referenceSlots ? `, ${meta.referenceSlots} refs` : "";
  const alpha = meta.referenceSlots
    ? ""
    : meta.transparent
      ? ", transparent"
      : ", opaque";
  return `${size}${colors}${refs}${alpha}`;
}

function loadState() {
  try {
    const state = JSON.parse(fs.readFileSync(STATE_FILE, "utf8"));
    if (!state || typeof state !== "object") throw new Error("invalid state");
    state.entries ??= {};
    state.usage ??= {};
    return state;
  } catch {
    return { version: 1, entries: {}, usage: {} };
  }
}

function saveState(state) {
  fs.mkdirSync(STATE_DIR, { recursive: true });
  const gitignore = path.join(STATE_DIR, ".gitignore");
  if (!fs.existsSync(gitignore)) {
    fs.writeFileSync(gitignore, "*\n!.gitignore\n");
  }
  const tmp = STATE_FILE + ".tmp";
  fs.writeFileSync(tmp, JSON.stringify(state, null, 2) + "\n");
  fs.renameSync(tmp, STATE_FILE);
}

function todayKey() {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
}

function slugify(prompt) {
  const slug = prompt
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-+|-+$/g, "")
    .slice(0, 48);
  return slug || "texture";
}

function defaultOut(prompt, key, ext) {
  return path.join(DEFAULT_OUT_DIR, `${slugify(prompt)}-${key.slice(0, 8)}${ext}`);
}

function resolveOut(explicit, prompt, key, ext) {
  if (explicit) {
    const p = path.resolve(PROJECT_ROOT, explicit);
    return path.extname(p) ? p : p + ext;
  }
  return defaultOut(prompt, key, ext);
}

function rel(file) {
  const r = path.relative(PROJECT_ROOT, file);
  return r.startsWith("..") ? file : r;
}

function imageType(file) {
  let fd;
  try {
    fd = fs.openSync(file, "r");
    const buf = Buffer.alloc(12);
    fs.readSync(fd, buf, 0, 12, 0);
    if (buf[0] === 0x89 && buf.toString("ascii", 1, 4) === "PNG") return "png";
    if (buf[0] === 0xff && buf[1] === 0xd8 && buf[2] === 0xff) return "jpg";
    if (buf.toString("ascii", 0, 4) === "RIFF" && buf.toString("ascii", 8, 12) === "WEBP") return "webp";
    return null;
  } catch {
    return null;
  } finally {
    if (fd !== undefined) fs.closeSync(fd);
  }
}

function findOutputPaths(stdout) {
  const lines = stdout.split(/\r?\n/).map((l) => l.trim()).filter(Boolean);
  const marker = lines.lastIndexOf("Output paths:");
  const section = marker >= 0 ? lines.slice(marker + 1) : lines;
  const paths = [];
  for (const line of section) {
    const match = line.match(/([^\s]+\.(?:png|jpe?g|webp))$/i);
    if (!match) continue;
    const file = path.isAbsolute(match[1]) ? match[1] : path.resolve(CLI_DIR, match[1]);
    if (fs.existsSync(file) && !paths.includes(file)) paths.push(file);
  }
  return paths;
}

function runCli(opts, imagePaths = []) {
  return new Promise((resolve, reject) => {
    const env = { ...process.env };
    if (Number.isFinite(opts.timeout) && opts.timeout > 0) {
      env.RUNPOD_TIMEOUT_SECONDS = String(opts.timeout);
    }
    const args = ["run", "cli.ts", opts.workflow, opts.prompt];
    for (const imagePath of imagePaths) {
      args.push("--image", imagePath);
    }
    const child = spawn("bun", args, {
      cwd: CLI_DIR,
      env,
      stdio: ["ignore", "pipe", "pipe"],
    });
    let stdout = "";
    let stderr = "";
    child.stdout.on("data", (chunk) => {
      stdout += chunk;
      // Keep stdout clean for --json; progress still goes to the terminal.
      (opts.json ? process.stderr : process.stdout).write(chunk);
    });
    child.stderr.on("data", (chunk) => {
      stderr += chunk;
      process.stderr.write(chunk);
    });
    child.on("error", (err) => reject(new Error(`Could not start bun: ${err.message}`)));
    child.on("close", (code) => resolve({ code, stdout, stderr }));
  });
}

function copyResult(source, out) {
  fs.mkdirSync(path.dirname(out), { recursive: true });
  fs.copyFileSync(source, out);
}

function printPlan({ opts, meta, key, cacheHit, used, max, blocked, predictedOut, images = [] }) {
  if (opts.json) {
    console.log(JSON.stringify({
      ok: true,
      dryRun: true,
      ran: false,
      reused: false,
      workflow: opts.workflow,
      workflowMeta: meta,
      prompt: opts.prompt,
      images,
      cache: cacheHit ? "hit" : "miss",
      budget: { used, max, date: todayKey() },
      blocked: blocked || null,
      file: predictedOut ? rel(predictedOut) : null,
      out: predictedOut ? rel(predictedOut) : null,
    }, null, 2));
    return;
  }

  console.log("Generation plan (dry run — no credits spent)");
  console.log(`  Workflow: ${opts.workflow} (${formatWorkflow(meta)})`);
  console.log(`  Prompt:   ${opts.prompt}`);
  if (images.length) console.log(`  Images:   ${images.join(", ")}`);
  console.log(`  Cache:    ${cacheHit ? "hit (run without --force to reuse)" : "miss"}`);
  console.log(`  Budget:   ${used}/${max} used today`);
  if (blocked) console.log(`  Blocked:  ${blocked}`);
  if (predictedOut) console.log(`  Output:   ${rel(predictedOut)}`);
  console.log("");
  if (blocked) {
    console.log("Nothing was generated. Resolve the block above before using --yes.");
  } else {
    console.log("Re-run with --yes to spend credits and generate.");
  }
}

function printReuse({ opts, meta, source, out, used, max, images = [] }) {
  const file = out || source;
  if (opts.json) {
    console.log(JSON.stringify({
      ok: true,
      dryRun: false,
      ran: false,
      reused: true,
      workflow: opts.workflow,
      workflowMeta: meta,
      prompt: opts.prompt,
      images,
      source,
      file: rel(file),
      out: out ? rel(out) : null,
      budget: { used, max, date: todayKey() },
    }, null, 2));
    return;
  }
  console.log("Reused cached generation (no credits spent)");
  console.log(`  Source: ${source}`);
  if (images.length) console.log(`  Images: ${images.join(", ")}`);
  if (out) console.log(`  Output: ${rel(out)}`);
  console.log(`  Budget: ${used}/${max} used today`);
  console.log("");
  console.log(rel(file));
}

function printSuccess({ opts, meta, source, out, used, max, images = [] }) {
  const file = out || source;
  if (opts.json) {
    console.log(JSON.stringify({
      ok: true,
      dryRun: false,
      ran: true,
      reused: false,
      workflow: opts.workflow,
      workflowMeta: meta,
      prompt: opts.prompt,
      images,
      source,
      file: rel(file),
      out: out ? rel(out) : null,
      budget: { used, max, date: todayKey() },
    }, null, 2));
    return;
  }
  console.log("Generated image");
  console.log(`  Workflow: ${opts.workflow} (${formatWorkflow(meta)})`);
  if (images.length) console.log(`  Images:   ${images.join(", ")}`);
  console.log(`  Source:   ${source}`);
  if (out) console.log(`  Output:   ${rel(out)}`);
  console.log(`  Budget:   ${used}/${max} used today`);
  console.log("  Cache:    stored — the same prompt will reuse this image");
  console.log("");
  console.log(rel(file));
}

async function main() {
  const opts = parseArgs(process.argv.slice(2));

  if (opts.help) {
    console.log(HELP);
    return;
  }

  if (opts.listWorkflows) {
    const workflows = listWorkflows();
    if (opts.json) {
      console.log(JSON.stringify(workflows, null, 2));
      return;
    }
    console.log(`Available workflows in ${WORKFLOWS_DIR}:`);
    for (const wf of workflows) {
      console.log(`  ${wf.name.padEnd(22)} ${formatWorkflow(wf)}`);
    }
    return;
  }

  if (!opts.prompt) fail('Prompt is required. Example: ... generate.mjs "rusted atm casing"');
  if (!/^[a-zA-Z0-9_-]+$/.test(opts.workflow)) {
    fail(`Invalid workflow name "${opts.workflow}".`);
  }
  if (!Number.isFinite(opts.maxPerDay) || opts.maxPerDay < 0) {
    fail("--max-per-day must be a non-negative number.");
  }
  if (opts.timeout !== null && (!Number.isFinite(opts.timeout) || opts.timeout <= 0)) {
    fail("--timeout must be a positive number of seconds.");
  }

  assertCli();

  const workflowPath = path.join(WORKFLOWS_DIR, `${opts.workflow}.json`);
  if (!fs.existsSync(workflowPath)) {
    const names = listWorkflows().map((w) => w.name).join(", ");
    fail(`Workflow "${opts.workflow}" not found. Available: ${names}`);
  }
  const meta = describeWorkflow(JSON.parse(fs.readFileSync(workflowPath, "utf8")));

  const imagePaths = opts.images.map((image) => path.resolve(PROJECT_ROOT, image));

  for (const imagePath of imagePaths) {
    if (!fs.existsSync(imagePath)) {
      fail(`Reference image not found: ${imagePath}`);
    }
  }

  if (meta.referenceSlots > 0 && imagePaths.length === 0) {
    fail(
      `Workflow "${opts.workflow}" expects up to ${meta.referenceSlots} reference image(s). Pass --image <path>.`
    );
  }

  if (imagePaths.length > meta.referenceSlots) {
    fail(
      `Workflow "${opts.workflow}" has ${meta.referenceSlots} image slot(s), but ${imagePaths.length} image(s) were provided.`
    );
  }

  const images = imagePaths.map(rel);

  const cacheParts = [opts.workflow, opts.prompt];

  if (imagePaths.length > 0) {
    const imageHashes = imagePaths
      .map((imagePath) =>
        crypto.createHash("sha256").update(fs.readFileSync(imagePath)).digest("hex")
      )
      .join(":");
    cacheParts.push(imageHashes);
  }

  const key = crypto.createHash("sha256")
    .update(cacheParts.join("\n"))
    .digest("hex");
  const state = loadState();
  const today = todayKey();
  const used = state.usage[today] || 0;
  const max = opts.maxPerDay;
  const cached = state.entries[key];

  const explicitOut = opts.out ? path.resolve(PROJECT_ROOT, opts.out) : null;

  // Reuse a previous generation. This never spends credits, even without --yes.
  if (cached && !opts.force) {
    let source = cached.source && fs.existsSync(cached.source) ? cached.source : null;
    if (!source && cached.out && fs.existsSync(cached.out)) source = cached.out;
    if (source) {
      const ext = "." + (imageType(source) || "png");
      let out = null;
      if (!opts.noCopy) {
        if (explicitOut) out = path.extname(explicitOut) ? explicitOut : explicitOut + ext;
        else if (cached.out && fs.existsSync(cached.out)) out = cached.out;
        else out = defaultOut(opts.prompt, key, ext);
      }
      if (out && out !== source) {
        if (explicitOut && fs.existsSync(out) && out !== cached.out && !opts.force) {
          fail(`Refusing to overwrite ${rel(out)}. Use --force or a different --out path.`);
        }
        copyResult(source, out);
      }
      cached.source = source;
      cached.out = out;
      cached.lastUsedAt = new Date().toISOString();
      saveState(state);
      printReuse({ opts, meta, source, out, used, max, images });
      return;
    }
  }

  const budgetBlocked = used >= max && !opts.ignoreBudget
    ? `daily cap reached (${used}/${max}); use --ignore-budget only with explicit approval`
    : null;

  const predictedExt = ".png";
  const predictedOut = opts.noCopy ? null : resolveOut(opts.out, opts.prompt, key, predictedExt);

  if (!opts.yes) {
    printPlan({
      opts,
      meta,
      key,
      cacheHit: !!cached,
      used,
      max,
      blocked: budgetBlocked,
      predictedOut,
      images,
    });
    return;
  }

  if (budgetBlocked) fail(`Generation blocked: ${budgetBlocked}.`);

  if (explicitOut && fs.existsSync(explicitOut) && !opts.force) {
    fail(`Refusing to overwrite ${rel(explicitOut)}. Use --force or a different --out path.`);
  }

  if (opts.ignoreBudget && used >= max) {
    console.error(`Warning: bypassing the daily cap (${used}/${max}).`);
  }

  const result = await runCli(opts, imagePaths);
  if (result.code !== 0) {
    const tail = (result.stderr || result.stdout).split(/\r?\n/).filter(Boolean).slice(-12).join("\n");
    fail(`RunPod CLI exited with code ${result.code}${tail ? `:\n${tail}` : ""}`);
  }

  const paths = findOutputPaths(result.stdout);
  if (!paths.length) {
    fail("The CLI finished but no output image path was found.");
  }
  const source = paths[paths.length - 1];
  const type = imageType(source);
  if (!type) fail(`Output is not a valid PNG/JPEG/WebP: ${source}`);
  const ext = "." + type;

  let out = null;
  if (!opts.noCopy) {
    out = explicitOut
      ? (path.extname(explicitOut) ? explicitOut : explicitOut + ext)
      : defaultOut(opts.prompt, key, ext);
    if (fs.existsSync(out) && explicitOut && !opts.force) {
      fail(`Refusing to overwrite ${rel(out)}. Use --force or a different --out path.`);
    }
    copyResult(source, out);
  }

  const now = new Date().toISOString();
  state.entries[key] = {
    workflow: opts.workflow,
    prompt: opts.prompt,
    images,
    source,
    out,
    createdAt: now,
    lastUsedAt: now,
  };
  state.usage[today] = used + 1;
  saveState(state);

  printSuccess({ opts, meta, source, out, used: used + 1, max, images });
}

const isMain = process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url);
if (isMain) {
  main().catch((err) => {
    console.error(`Error: ${err instanceof Error ? err.message : err}`);
    process.exit(1);
  });
}

export {
  parseArgs,
  describeWorkflow,
  findOutputPaths,
  imageType,
  slugify,
  todayKey,
};
