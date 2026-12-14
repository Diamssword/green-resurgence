# `diams` art style — measured notes

These numbers come from the existing assets in
`src/main/resources/assets/green_resurgence/`.

## Texel density

The dominant convention is **2 px per model unit** (32×32 per full 16×16 face).

| Model | Texture | Density (px/unit) |
| --- | --- | --- |
| `concrete_block` | 128×128 | 2.00 |
| `barrel_rust_up` | 64×64 | 2.00 |
| `air_vent` | 128×128 | 2.00 |
| `safe_close` | 96×96 | 2.00 |
| `trash_can_square_exterior_wood` | 96×96 | 2.00 |
| `atm` | 128×128 | 2.00 |
| `pimpboy` (item) | 128×128 | 2.00 |

## Atlas layouts

- `concrete_block.png` — 128×128, a 4×4 grid of 32px cells: plain concrete,
  cracked concrete, dark edge, and hazard-stripe variants. UVs use 4 units per
  cell.
- `barrel_rust.png` — 64×64, a 2×2 grid: ribbed bands, side panel, octagon cap.
  UVs use 8 units per cell.
- `atm.png` — 128×128, a 4×4 grid of 32px cells. Seven are used: cabinet side,
  vented side, back, bottom, front fascia, top, and a banded trim strip for the
  hood/plinth (lit top edge, mid front, dark underside — no gradient). The fascia
  packs a header, screen, card reader, keypad and dispenser into one 32px cell.
  UVs use 4 units per cell.
- `pimpboy.png` — 128×128, a 4×4 grid of 32px cells for the cyberdeck item:
  keyboard deck, phosphor screen + radar UI, deck shell (bottom/front/back/
  sides), lid shell (back/edges) and a packed metal-detail cell (hinge, grip,
  antenna). UVs use 4 units per cell.

## Palette direction

The setting is grounded and urban/industrial. Most of every texture should be
neutral material, not green:

| Family | Examples | Notes |
| --- | --- | --- |
| Concrete / plaster | `#8f8f8c`, `#a2a19c`, `#b5b4ae` | stains, cracks, soot at the bottom |
| Plastic (light) | `#d2d0c9`, `#b7b5ae`, `#9c9a93` | off-white / warm gray housings, appliances |
| Plastic (dark) | `#2e3135`, `#212327`, `#191b1e` | charcoal trim, rubber, keyboards |
| Metal | `#6e7275`, `#898d90`, `#9b9fa2` | galvanized, brushed, painted; rust `#574b3d` |
| Asphalt / rubber | `#2b2b2a`, `#3a3a38`, `#4a4a47` | roads, mats, cables |
| Grime / rust | `#4a4036`, `#645544`, `#2f2b27` | seams, corners, bottom edges |

Green is an **accent**, not a material: use it for screens, LEDs, hazard
stripes, neon, the lit face of a sign, or paint markings, and keep it small
relative to the neutral surface. Never paint a whole prop green just because the
mod is called green-resurgence.

## Palette samples

| Texture | Dominant colors | Notes |
| --- | --- | --- |
| `plastic_green` | `#2e382c`, `#2d372a` | 35 colors, subtle dither |
| `barrel_rust` | `#714630`, `#623a25`, `#5d351e` | rust patches, rivets |
| `concrete_block` | `#979797`–`#a7a7a7` | cracks, hazard accents |
| `crate_wood` | `#524436`, `#5a4a3c` | plank seams |
| `atm` | `#0a120d`–`#658168`; accents `#dedbc8`, `#2c8454`, `#8a362e` | 20-step cabinet green, screen glow |
| `pimpboy` | `#080a09`–`#5f6d60`; accents `#88ee92`, `#f0ba4a`, `#982c22` | charcoal shell, phosphor screen, amber keys |

## Shading

Standard Minecraft directional shading:

| Face | Value |
| --- | --- |
| up | +20% |
| north | +10% |
| south | 0% |
| east / west | -10% |
| down | -20% |

Measured reference ranges per 32px cell:

| Texture | Unique colors | Dominant fill | Luma std |
| --- | --- | --- | --- |
| `concrete_block` | 143–603 | 1–4% | 8–22 |
| `barrel_rust` | 236–914 | 0–1% | 11–15 |
| `air_vent` | 128–861 | 1–3% | 13–34 |
| `metal` | 405–483 | 2% | 10–13 |
| `crate_wood` | 146–385 | 2–6% | 4–8 |
| `atm` (rebuilt) | 48–94 | 5–12% | 11–46 |
| `pimpboy` (item) | 43–71 | 6–10% | 11–33 |

Build each face from a **10–20 step value ladder**, not a 3-color fill. Add:

- a 1px highlight on top/exposed edges and a 1px shadow beneath them
- a bevel on every panel (lit top/left, dark bottom/right; inverted when recessed)
- protrusions/trim on the body's own ladder (lit top edge, mid front, dark
  underside), never a separate bright material or a smooth gradient
- distributed mottling across the whole panel (2–4 close values), not just
  isolated clusters
- rust/dirt clusters at seams, corners, and the bottom edge
- rust and grime blended into the surrounding values: mix the wear color with
  the base pixels and fade the cluster edges; avoid hard 1px specks that read as
  noise
- hard-edged dithering at tone boundaries

The checker enforces ≥40 unique colors, ≤35% dominant fill, and luma std ≥4 per
used cell. `--smooth` opts out for intentionally smooth plastic/glass.

## Geometry

- Most blocks use 1–8 elements.
- Detail is painted: ribs, rivets, panels, cracks, labels, vents.
- Rotated boxes are preferred over many boxes (see the barrel octagon).
- Overlay panels are inset ~0.01 to avoid z-fighting.
- `atm` uses 3 elements: one cube plus a hood and a plinth that change the
  silhouette. The fascia detail is entirely painted.

## Do / Don't

Do:

- 32px cells stitched into larger atlases
- neutral urban materials first: concrete, off-white/gray plastic, metal,
  charcoal, rust and grime
- saturated color only as a small accent (screen, LED, sign face, hazard paint)
- hard pixels and deliberate dithering
- simple silhouettes with rich textures

Don't:

- paint a prop green by default, or make green the dominant material
- 64px+ per face
- flat fills, single-color panels, or 3-color shading
- smooth gradients, anti-aliasing, or photographic noise
- modeled bevels, rivets, vents, or labels
- 20+ boxes for a single block
- the image-generation CLI for now
