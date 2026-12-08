---
name: Pixel Art
description: Generate Minecraft pixel-art textures for green-resurgence through the local RunPod CLI. Use when a new block/item texture is needed. Wrapper enforces dry-run, prompt caching, and a daily credit budget.
---

# Pixel Art

> **Project policy:** do not use this CLI for green-resurgence model/texture
> work unless the user explicitly asks. Author textures directly per
> `AGENTS.md`.

Project-local wrapper around `/home/diamssword/Dev/Git/runpod_cli`. It runs a
ComfyUI workflow on RunPod and returns a generated image. Generation costs
credits, so the wrapper is deliberately conservative.

The `krea2_refmix` workflow adds reference-guided generation: pass one to three
`--image` files and refer to them as `Picture 1`, `Picture 2`... in the prompt.

## Rules

1. **Never pass `--yes` unless the user explicitly asked to generate an image.**
   A plain run is a dry run and spends nothing.
2. **Generate once, reuse forever.** Identical `workflow + prompt` pairs return
   the cached image without spending credits, even without `--yes`.
3. **Respect the budget.** Default cap is 3 generations per day. Do not use
   `--ignore-budget` without the user's explicit approval.
4. **Preview before accepting.** Run `bb`/an image viewer on the result; do not
   silently overwrite existing textures. `--out` refuses to overwrite unless
   `--force` is given.

## Quick start

```bash
# Dry run: shows workflow, prompt, cache, budget, output path. No credits.
node .opencode/skills/pixel-art/scripts/generate.mjs "rusted green ATM casing, moss"

# Actually generate (only after the user approves spending credits)
node .opencode/skills/pixel-art/scripts/generate.mjs --yes "rusted green ATM casing, moss"

# Generate straight into a specific texture path
node .opencode/skills/pixel-art/scripts/generate.mjs --yes \
  --out src/main/resources/assets/green_resurgence/textures/block/diams/atm_rust.png \
  "rusted green ATM casing, moss"

# Reference-guided generation (1-3 images; workflow fills $IMAGE1..$IMAGE3)
node .opencode/skills/pixel-art/scripts/generate.mjs -w krea2_refmix \
  --image references/subject.png --image references/style.png \
  --out /tmp/refmix.png \
  "the subject and outfit from Picture 1, in the art style of Picture 2"
```

The last line of output is always the path of the produced image.

## Workflows

Run `--list-workflows` for the live list. Current ones:

| Workflow | Output |
| --- | --- |
| `resurgence` (default) | 32×32, 64 colors, opaque — block textures |
| `krea2_pixel_nobg` | 128×128, 24 colors, transparent — items/icons |
| `krea2_refmix` | 1024×1024, 1–3 reference images — general reference mixing |

`krea2_refmix` requires a worker image with the `krea2_style_reference` LoRA
(the `runpod-krea2` Dockerfile). Rebuild/redeploy the endpoint before using it.
Each `--image` fills `$IMAGE1`, `$IMAGE2`, `$IMAGE3` in order; missing slots are
removed automatically. Images are part of the cache key.

## Options

```text
-w, --workflow <name>   Workflow to run (default: resurgence)
-o, --out <path>        Copy result here (project-relative or absolute)
-i, --image <path>      Reference image (repeatable; krea2_refmix)
    --prompt <text>     Prompt (alternative to positional args)
-y, --yes               Actually spend credits (default: dry run)
-f, --force             Regenerate cached prompt; allow overwrite
    --no-copy           Report the RunPod output path only
    --json              Machine-readable summary
    --list-workflows    List available workflows
    --max-per-day <n>   Daily cap (default: 3)
    --ignore-budget     Bypass cap (requires approval)
    --timeout <sec>     RunPod timeout
```

## Default output

```text
src/main/resources/assets/green_resurgence/textures/block/diams/generated/
```

Named `<prompt-slug>-<hash>.png`. Use `--out` to place a texture directly in a
real texture folder once it has been reviewed.

## After generating

- Inspect the PNG dimensions; `resurgence` yields 32×32, which fits the
  hand-painted `diams` texture style.
- If the result is wrong, **do not regenerate blindly** — revise the prompt and
  check the dry-run cache status first. Each `--yes` run spends credits.
- The state (cache + daily usage) lives in `.opencode/state/pixel-art/` and is
  gitignored.

## Configuration

- `RUNPOD_CLI_DIR` — override the CLI location (default `../runpod_cli`).
- `PIXEL_ART_MAX_PER_DAY` — override the daily cap.
- RunPod credentials stay in the CLI's own `.env`; this wrapper never reads or
  prints them.
