# green-resurgence — project instructions

## Block & item models and textures (permanent rules)

These rules encode the existing `diams` art style. They apply to every new
block/item model and texture. Read the full workflow in
`.opencode/skills/model-generation/SKILL.md` and the measured style notes in
`.opencode/skills/model-generation/references/art-style.md`.

### 1. Resolution and texel density

- One block face = **32×32 pixels** of authored detail. Never author a face at
  64px or above.
- Texel density is **2 px per model unit** (16 model units = 32 px).
- A texture file may stitch several face cells: dimensions must be multiples of
  32 (32×32, 64×64, 96×96, 128×128, 192×192, 256×256, ...). Each 32px cell
  holds exactly one face's worth of detail.
- Select a cell with UVs. A 32px cell is `32 / textureWidth * 16` UV units:
  8 UV units on a 64px atlas, 4 on 128px, 2 on 256px.
- Animated strips are the only exception: vertical stacks of 32×32 frames.
- Keep `"texture_size": [32, 32]` in the model.

### 2. Geometry: simple shapes, detail in the texture

- Start from one 16×16×16 cube. Add boxes only when they change the silhouette
  (protrusions, recesses, legs, handles, lids, separate moving parts).
- Paint panels, vents, rivets, seams, cracks, labels, screens, hazard stripes,
  rust, dirt, and edge wear into the texture. Do not model them.
- Prefer rotation to extra geometry (see `barrel_rust_up.json`).
- Target ≤ 8 elements for a block. More than 16 needs a justification; more
  than 32 is rejected by the checker.
- Never model bevels — paint them. Avoid coplanar duplicate faces; inset
  overlay panels by ~0.01.

### 3. Shading and palette

- **Urban materials first.** This is a grounded, urban/industrial setting:
  concrete, plaster, off-white and warm-gray plastic, galvanized / brushed /
  rusted metal, dark rubber and charcoal, asphalt, soot and grime should carry
  almost all of the surface area. **Green is not a default material color** — do
  not paint a prop green just because the mod is called green-resurgence.
  Saturated hues are accents only: screens, LEDs, hazard stripes, neon, the lit
  face of a sign, paint markings. A prop should read neutral with one or two
  small accents.
- Shade every face. Aim for a **10–20 step value ladder** per material, grouped
  into 3–5 perceptual bands: top lightest, front/back mid, east/west slightly
  darker, bottom darkest. No flat fills and no smooth gradients.
- **Bevel every panel**: 1px lit top/left, 1px shadowed bottom/right, plus an
  inner highlight or shadow. Recessed panels invert the bevel.
- **Protrusions** (hoods, plinths, rims, handles) stay on the body's own value
  ladder: lit top edge, mid front, dark underside. Never give them a separate
  bright/dark material or a smooth gradient.
- **Mottle the whole surface**, not just isolated clusters: 2–4 close value
  steps across large areas, with rust, dirt, and wear concentrated at edges,
  seams, and the bottom of the face. Blend wear into the surrounding value
  ladder: mix it with the adjacent colors and fade the cluster edges, never hard
  single-pixel rust specks.
- Dither deliberately at tone boundaries; keep clusters hard-edged. Use a
  cohesive neutral palette (concrete grays, off-whites, warm grays, rust browns,
  charcoal, plastic whites). Keep saturated colors for accents (screens, hazard
  stripes, neon, indicator lights, sign faces).
- Hard pixels only: alpha is 0 or 255. No anti-aliasing, blur, or photographic
  noise. `--allow-alpha` is only for glass/water/translucent materials.
- The checker enforces, per used 32px cell: **≥40 unique colors**, **no color
  covering >35% of the cell**, and **luma std ≥4**. Smooth materials (plastic,
  glass) may opt out with `--smooth`.

### 4. Authoring and iteration

- **Create textures yourself.** Do not use the RunPod / pixel-art generation
  CLI unless the user explicitly asks for it.
- Match neighbours: inspect 2–3 existing `diams` textures/models before picking
  a palette or silhouette.
- Use Blockbench (`bb`) to preview, frame, and screenshot when visual
  confirmation helps. When code/script iteration is faster, iterate there and
  open Blockbench for the final check. Do not let Blockbench block progress.
- Front faces north; Y is up; coordinates are 0–16. Name elements and groups.
- Models: `src/main/resources/assets/green_resurgence/models/block/diams/<name>.json`.
  Textures: `.../textures/block/diams/<name>.png`.
- Keep Blockbench formatting: `credit`, tabs, inline numeric arrays, inline
  face objects. Do not add `format_version` unless the file already has it.

### 5. Verify before finishing

Run the checker on every new model/texture, in strict mode:

```bash
node .opencode/skills/model-generation/scripts/check.mjs --strict <model.json> [...]
```

Then:

- `bb open <model.json>` and `bb inspect` (zero warnings)
- capture front + iso screenshots
- `bb save` round-trips; Blockbench 5.x may inject `format_version`, which you
  strip unless the file already had it

### 6. Registration

- Register with `diams.create("<id>")...` in `GenericBlocks.java`.
- Add en_us / fr_fr names in `src/main/devResources/lang/build_blocks_*.json`.
- Generated blockstate/item/loot are hand-written until `./gradlew runDatagen`
  can run.
- Never revert or overwrite unrelated user changes.

### Legacy assets

Most pre-existing `diams` props predate these rules (16px/64px faces, large
element counts). They are grandfathered: do not retrofit an old asset unless you
are already editing it. Check old files with `--legacy`, which downgrades style
errors to warnings. New work must pass the checker without `--legacy`.

The ATM was rebuilt to these rules (3 elements, 128×128 atlas at 2 px/unit) and
is no longer an exception.
