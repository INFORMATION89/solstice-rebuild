# Atmospheric colors — Wada palette catalog

Status: owner-approved direction and bounded side task, 2026-12-07. Initial derived tokens for Slice 01; appearance still requires on-device acceptance. This is not an independent milestone or prerequisite for implementation.

## Intent
Keep the original Solstice's pastel blue and cream daylight, lavender and peach golden hours, and subdued dark night. Use documented Sanzo Wada combinations instead of arbitrary UI colors. Material You remains the functional UI theme (sky-blue fallback); sky tokens only drive the forecast atmosphere and foregrounds directly on it. No new dependency, palette selector, framework, lab, weather simulation or full atmospheric redesign.

## Provenance
Source: Sanzo Wada, *A Dictionary of Color Combinations*, Seigensha reissue of the historic collection. Screen values from [Matt DesLauriers' digitized dataset](https://github.com/mattdesl/dictionary-of-colour-combinations), based on Dain M. Blodorn Kim's work. It uses CMYK-to-sRGB conversion; values are not exact print matches. [MIT license](https://github.com/mattdesl/dictionary-of-colour-combinations/blob/master/LICENSE.md), copyright (c) 2020 Matt DesLauriers, verified 2026-12-07. Use only needed swatches, pin the exact source revision and retain applicable MIT copyright/permission notice in source and distribution notices before adopting into code. Do not import book scans, site artwork or legacy implementation.

| Wada combination | Exact digital source swatches |
| --- | --- |
| [49](https://wadapalettes.com/palette/49/) | Pale King's Blue `#A7D4E4`; Blue `#006EB8` |
| [151](https://wadapalettes.com/palette/151/) | Sulpher Yellow `#F5ECC2`; Yellow Orange `#F99D1B`; Vandar Poel's Blue `#064F6E` |
| [309](https://wadapalettes.com/palette/309/) | Golden Yellow `#F3A257`; Apricot Orange `#F68C50`; Violet Blue `#40456A`; Vandar Poel's Blue `#064F6E` |
| [75](https://wadapalettes.com/palette/75/) | Pale King's Blue `#A7D4E4`; Violet Blue `#40456A` |
| [119](https://wadapalettes.com/palette/119/) | Light Glaucous Blue `#A5C8D1`; Dark Tyrian Blue `#12354E` |
| [196](https://wadapalettes.com/palette/196/) | Citron Yellow `#B2B73E`; Pale King's Blue `#A7D4E4`; Blue Violet `#6450A1` |

## Comparison with the original
Reference only: [legacy sky palette at 58109ef](https://github.com/INFORMATION89/Solstice/blob/58109ef7a739a37b2d9aa6b2c4852703cd60c21b/app/src/main/kotlin/org/breezyweather/ui/expressive/sky/SkyPalette.kt). The original clear day is pastel blue with warm cream accents; clear golden hour is peach/orange with a lavender field; twilight includes pink and violet; night is near-black indigo. It uses spatial color fields, not a simple vertical gradient, so the new swatches are a visual direction rather than a pixel match. The new twilight is cooler and less pink, sunset upper sky more muted, and night more blue; preserve room for adjustment after an actual screen comparison. No legacy code or assets copied. The legacy source was inspected for factual visual-reference evidence only.

## Initial named derived tokens
Use a small app-owned catalog under the theme, e.g. SkyDay, SkySunrise, SkySunset, SkyTwilight, SkyNight. Each has zenith, ambient and horizon roles plus onSky. The three stops are ordered top to bottom for initial static previews; use 0%, 50%, 100% in Slice 01. Source values above stay immutable and separate from these app-defined derivatives. Mix(A,B,t) is a per-channel 8-bit sRGB blend: round((1-t)A+tB), ties upward. White and black are neutral mixing endpoints, not Wada swatches. The dark foreground #111314 and white foreground #FFFFFF are functional neutrals, not part of the historic combinations.

| Token | Zenith | Ambient | Horizon | onSky | Minimum sampled contrast |
| --- | --- | --- | --- | --- | --- |
| SkyDay | #96B3D3 | #C0E0EC | #F8F2D4 | #111314 | 8.59:1 |
| SkySunrise | #8999C6 | #F7C877 | #F5ECC2 | #111314 | 6.60:1 |
| SkySunset | #7994AD | #F68C50 | #F4C082 | #111314 | 5.90:1 |
| SkyTwilight | #333755 | #40456A | #556282 | #FFFFFF | 6.08:1 |
| SkyNight | #081823 | #2A2D45 | #24475E | #FFFFFF | 9.82:1 |

Recipes, in zenith / ambient / horizon order:
- Day: mix(Pale King's Blue, Blue Violet, .25); mix(Pale King's Blue, white, .28); mix(Sulpher Yellow, white, .30). Pale King's Blue belongs to 49 and 196; use 196's violet to retain the periwinkle character; 151's cream supplies warmth.
- Sunrise: mix(Blue Violet, Pale King's Blue, .55); mix(Yellow Orange, Sulpher Yellow, .55); Sulpher Yellow.
- Sunset: mix(Violet Blue, Pale King's Blue, .55); Apricot Orange; mix(Golden Yellow, Sulpher Yellow, .40).
- Twilight: mix(Violet Blue, black, .20); Violet Blue; mix(Violet Blue, Pale King's Blue, .20).
- Night: mix(Dark Tyrian Blue, black, .55); mix(Violet Blue, black, .35); mix(Dark Tyrian Blue, Light Glaucous Blue, .12).

## Implementation and acceptance
- Place constants only in the central theme/catalog; features consume named semantic roles, not hex literals. Standard Compose Brush/animation APIs only. Preserve functional Material color roles, error/warning meanings and system light/dark preferences; no forced wallpaper override. Keep surfaces readable in either theme.
- For Slice 01 fixtures, choose phase deterministically from supplied fixture context; no new astronomical calculation or live updates. If weather/time data is missing, use a neutral accessible Material background; do not imply a clear forecast. Further condition-specific palettes (overcast, rain, storms, snow, fog), ambient drift and refined transitions are deferred; no weather family expansion in this side task.
- When real transitions are added, interpolate continuously using supported Compose APIs and test intermediary frames. Reduced motion uses static states. Do not use a single base-luminance threshold to assume contrast across a gradient: evaluate actual background under text, icons and status bars, including translucent compositing. Use a local protective scrim or opaque Material surface when necessary; avoid abrupt foreground flicker. No new rendering engine.
- Preliminary mathematical check performed 2026-12-07: WCAG relative luminance using linearized sRGB and (Llighter+.05)/(Ldarker+.05); each of two gradient segments sampled at 101 evenly spaced 8-bit sRGB blends, including ends. Table reports the minimum against the stated opaque foreground. All five static candidates pass 4.5:1 in this model. This is not proof of rendered UI contrast, transition contrast, transparency or full accessibility. At implementation, check actual screenshots and relevant intermediate colors, aim for 4.5:1 ordinary text, 3:1 large text and essential non-text controls ([WCAG text](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum), [non-text](https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast)). If fails, use protected surface; never sacrifice legibility to preserve swatches.
- Compare daytime/golden hour on the actual app and owner device at existing visual acceptance; refine only if needed. Do not delay unrelated Slice 01 work for perfection. No separate approval session or additional release feature.

Made by ChatGPT
