# Artwork guidelines

No finished character art is supplied in the inspected repository. `CharacterArtwork` opens an Android asset on an IO dispatcher and renders it with `ContentScale.Crop`; on failure or missing file, it shows a visible placeholder. Do not report the artwork loader as proof that assets exist. Compose source inspection found no `app/src/main/assets/cards/` directory or character image files.

The catalogue expects local WebP assets at `app/src/main/assets/cards/<catalogue-id>.webp`. The ID uses a lowercase epic slug and lowercase character-name slug separated by an underscore. Recommended review specification: **2:3 portrait, 1024 × 1536 source pixels, opaque painted background, lossy WebP quality 90** (confirm encoder quality semantics when exporting). Use a centered three-quarter figure, with face, hands, headwear, and story-relevant object inside the central crop-safe area; avoid text, attributes, Rank, logos, borders, and watermarks. This is a proposal for owner approval, not an existing asset contract.

Use only original, properly licensed/commissioned work approved for this project. Do not copy unlicensed game/movie illustrations, actor portraits or other protected artwork. Keep character identity and epic grouping consistent with the catalogue. After approval, add the file, verify its catalogue path, and update [artwork manifest](ARTWORK_MANIFEST.md). The visible fallback should remain for missing assets.

## Source sizing and reuse audit

The dimensions below come from the Compose modifiers in `GameplayScreens.kt`, `CollectionScreens.kt`, and `PreparationPreviewScreen.kt`; flexible dimensions depend on parent constraints and display density. The source has no orientation-specific size branches or responsive breakpoints. `CharacterArtwork` uses `ContentScale.Crop` for loaded images and does not set an aspect ratio itself.

| Location | Image container | Aspect ratio | Crop/clip and content | Responsive behavior |
|---|---|---:|---|---|
| Gameplay active/inspection card (`CardFace`) | Width fills card inner width; height is remaining weighted height inside the card, after header/footer content and 10 dp card padding | Variable; no fixed ratio | Crop; parent card surface is 18 dp rounded. Name, epic, Rank, and six values are outside image | Follows available screen height/width; no orientation breakpoint |
| Preparation/deck tile | Width is the adaptive grid cell minus 16 dp tile padding; height 142 dp | Width ÷ 142 dp; varies by adaptive columns | Crop; parent tile surface has 13 dp rounded corners; number badge overlays top-right; name/epic/Rank text below | `GridCells.Adaptive(minSize = 142.dp)` changes column count with width |
| Collection tile | Adaptive grid cell width; height 156 dp | Width ÷ 156 dp | Crop and explicit 10 dp clip; name/epic below | `GridCells.Adaptive(minSize = 142.dp)` changes column count |
| Character details/preview | Available width inside 18 dp horizontal screen padding; weighted remaining height | Variable; no fixed ratio | Crop and explicit 18 dp clip; all metadata and six attribute rows below | Uses remaining layout space; no explicit orientation logic |
| Round-result reveal thumbnail | 54 × 68 dp (0.794 width:height) | 27:34 | Crop; no image-level clip, within a 12 dp rounded result Surface; name/player/reveal label are adjacent in the row, values appear separately | Fixed dp thumbnail; scales in pixels with device density |
| Game Over winner artwork | Available width; fixed 250 dp height | Width ÷ 250 dp; varies with screen width | Crop; no image-level clip; winner/name/stats appear outside image | Width adapts, height remains fixed; no orientation-specific branch |
| Clash | No character artwork component is rendered | — | Text/status only | Not applicable |

A single master image can be reused because all locations load the same catalogue asset; the current crop can remove top/bottom in square-ish tiles or side regions in wide layouts. Keep the face and identifying silhouette within the central safe area. A three-quarter portrait (head to mid-thigh) is the best compromise for the current small and variable crops; full-body framing may become too small, while a tight headshot can hide weapons or other episode-significant details. Art that cannot survive the center crop should receive a separate approved crop variant only if later visual QA shows it is necessary.

For 1024 × 1536, 2:3 is suitable as a shared master source, not as a promise that every displayed box is 2:3. Export opaque WebP around quality 90 as a starting point and visually inspect quality/file size before adopting it as final. Lossy WebP is supported below the project's minimum API 26; see [Android's supported image formats](https://developer.android.com/media/platform/supported-formats) and [WebP export guidance](https://developer.android.com/studio/write/convert-webp). Transparency is unnecessary for the current full-background presentation and could expose differing screen backgrounds. No image-size/device rendering test was run.

## Prompt and asset status
The catalogue maps all 100 characters to `cards/<id>.webp`. The checked project has no character art files. Each character has a prompt brief in [CHARACTER_ARTWORK_PROMPTS.md](CHARACTER_ARTWORK_PROMPTS.md), but all entries are `NOT_GENERATED` and `NOT_REVIEWED`. The prompt direction is an original concept and must be checked against the selected source text; prompts are not proof of canonical appearance. Keep using the shared loader and visible fallback until reviewed assets are actually added.
