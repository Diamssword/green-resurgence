---
name: Model Generation
description: Create Minecraft Java block/item models and hand-painted 32px textures in the green-resurgence diams style. Use for new blocks, texture atlases, Blockbench previews, and validation.
---

# Model Generation

Project-local workflow for adding a `diams` block or item. The permanent rules
live in `AGENTS.md`; the measured art-style notes are in
`references/art-style.md`. Read both before starting.

## Core rules (summary)

- **32×32 px per face**, **2 px per model unit**.
- Stitch 32px cells into 64/96/128/... atlases; UV each cell.
- **Simple geometry**; paint detail into the texture.
- Shade every face with a 10–20 step ladder, bevels, and mottling.
- **Author textures directly** (no RunPod CLI unless asked).
- Validate with `scripts/check.mjs --strict`, then preview in Blockbench.

## Workflow

1. **Survey references.** Read 2–3 nearby models/textures (for example
   `concrete_block.json`, `barrel_rust_up.json`, `plastic_green.png`). Note the
   palette, shading direction, and how many elements they use.
2. **Design the silhouette.** Start from one cube. Add only boxes that change
   the silhouette. Prefer rotation. Target ≤ 8 elements.
3. **Lay out the atlas.** Choose a multiple-of-32 canvas:
   - 32×32: one face
   - 64×64: 2×2 cells
   - 96×96: 3×3 cells
   - 128×128: 4×4 cells

   Each cell is 32×32. Reserve cells for top, sides, front, back, ends, and
   detail variants.
4. **Paint the texture.** Create it directly (PIL/ImageMagick or a pixel
   editor). Follow `references/art-style.md`: build a 10–20 step value ladder,
   bevel every panel, and mottle the whole surface. Keep alpha hard (0/255).
5. **Author the model.** `texture_size: [32,32]`, named elements/groups, UVs on
   cell boundaries. Front faces north. Inset overlay panels by ~0.01.
6. **Validate.**
   ```bash
   node .opencode/skills/model-generation/scripts/check.mjs --strict path/to/model.json
   ```
   Fix errors. Use `--legacy` only for pre-rule assets, `--allow-alpha` only
   for glass/water, and `--smooth` only for intentionally smooth plastic/glass.
7. **Preview in Blockbench.**
   ```bash
   bb open path/to/model.json
   bb inspect
   bb shot /tmp/opencode/<name>-front.png --preset front
   bb shot /tmp/opencode/<name>-iso.png --preset iso
   bb save
   ```
   If Blockbench is unavailable or slower, iterate in code first; open it for
   the final visual check.
8. **Register.** `GenericBlocks.java`, lang overrides, then generated
   blockstate/item/loot (hand-written until datagen runs).

## UV math

For an atlas of width `W` (a multiple of 32), one 32px cell spans:

```text
cellUV = 32 / W * 16 = 512 / W
```

| Atlas | UV per 32px cell |
| --- | --- |
| 64 | 8 |
| 96 | 5.333… |
| 128 | 4 |
| 192 | 2.667… |
| 256 | 2 |

Cell `(col, row)` maps to
`[col*cellUV, row*cellUV, (col+1)*cellUV, (row+1)*cellUV]`.

## Texture authoring

- No image-generation CLI. Create pixels yourself.
- Build a 10–20 step value ladder per material (dark → light).
- Bevel every panel: lit top/left, shadowed bottom/right; invert for recesses.
- Mottle the whole surface with 2–4 close values; do not leave flat fills.
- Put rust/dirt/wear at seams, corners, and bottom edges, not uniform noise.
- Dither only at tone boundaries; keep clusters hard-edged.
- Target, per used 32px cell: ≥40 unique colors, ≤35% dominant fill, luma std ≥4.
- Check dimensions, alpha, and shading with the validator.

## Validation reference

```bash
node .opencode/skills/model-generation/scripts/check.mjs --help
node .opencode/skills/model-generation/scripts/check.mjs --strict model.json
node .opencode/skills/model-generation/scripts/check.mjs --legacy old_model.json
node .opencode/skills/model-generation/scripts/check.mjs --allow-alpha glass.json
node .opencode/skills/model-generation/scripts/check.mjs --smooth plastic.json
node .opencode/skills/model-generation/scripts/check.mjs --json model.json
```

The checker verifies texel density, 32px dimensions, alpha, per-cell shading
(colors, dominant fill, luma std), element count, UV range, texture references,
`texture_size`, and formatting. Palette cohesion is still reviewed by eye.

## Checklist

- [ ] 32×32 detail per face, 2 px/unit
- [ ] texture dimensions multiples of 32
- [ ] UVs on cell boundaries, within 0..16
- [ ] simple silhouette, detail painted
- [ ] 10–20 step ladder, every panel beveled, surface mottled
- [ ] per used cell: ≥40 colors, ≤35% dominant, luma std ≥4
- [ ] alpha 0/255
- [ ] `check.mjs --strict` clean (or `--legacy` for old assets)
- [ ] `bb inspect` zero warnings
- [ ] front + iso screenshots reviewed
- [ ] `bb save` round-trips (Blockbench 5.x may inject `format_version`; strip it if the file did not have one)
- [ ] registered + lang + generated files
