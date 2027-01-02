# Background

Status: draft for Marco, 2026-12-27. Builds on the decided [living sky](FORECAST.md#living-sky). He liked the look of the skies (Dec 27) and asked for values that aren't arbitrary, so each one below names where it comes from. They still need his check on the phone. Nothing here is built.

The background is the original Solstice sky with Wada colors: three soft color fields that overlap, one moving light and film grain on top. It covers the full screen behind Forecast, status bar and toolbar included.

Pictures: [every sky](references/background-skies.jpg), [original daylight](references/forecast-daylight.jpg). Compare against both on the phone before calling this done.

## Don't regress

- Three fields plus a light. Never a single vertical gradient, which is what the build has today.
- No sun or moon disc, clouds, falling rain or lightning.
- Grain is visible, more at night than by day.
- The sky depends on place, time and weather. The phone's light or dark theme and wallpaper color never change it.
- Change a value here first, then in code. A new value follows [Where the values come from](#where-the-values-come-from).

## Where the values come from

| Value | Rule |
| --- | --- |
| Colors | Sanzo Wada's *A Dictionary of Color Combinations*. Each sky uses the swatches of one numbered combination |
| Mixing | A swatch is used as it is, or mixed 25, 50 or 75% with black, white or another swatch of the same combination |
| Field positions and sizes | Screen corners, the middle of the right edge, and quarters of the screen |
| Light strength and size | Quarters. Each step of cloud makes it weaker and wider |
| Light position | The sun's real position at that place and time |
| Time of day | Photographers' golden and blue hour, then civil and nautical twilight |
| Contrast | WCAG: 4.5:1 for small text, 3:1 for large |

Three skies borrow one swatch from a neighbor, because a single combination visibly changed them:

- **Sunrise** (246) takes the clear day's Salvia Blue (294). Without it there is no blue left in the sky.
- **Sunset** (309) takes the night's Violet (331) for its lavender corner. Its own Violet Blue turned that corner gray.
- **Clear night** (331) takes Deep Lyons Blue (344) for the blue on the right. Without it the night turned purple.

Grain and the amounts under [Movement](#movement) are set by eye, because nothing outside the app defines them. Tune them on Marco's phone.

## Layers, bottom to top

| Layer | What it does | Center (x, y) | Radius |
| --- | --- | --- | --- |
| Base | Fills the screen | | |
| Upper field | The cool or deep part of the sky | 0%, 0% | 100% of width, 75% of height |
| Side field | The accent, on the right edge | 100%, 50% | 100% of width, 50% of height |
| Low field | The ground tone | 0%, 100% | 125% of width, 50% of height |
| Light | The sun by day, a moon glow at night | Moves, see below | "Light size" below, times width |
| Stars | Clear nights, half as many when partly cloudy (proposed) | | |
| Grain | Fine noise over everything, about 3% of brightness by day and 6% at night | | |

Each field and the light fade from the center out as `(1 - d²)²`, where `d` is the distance over the radius. It reaches zero with no visible edge. On wide screens keep the percentages, and measure the light against 600 dp at most (Material's compact width).

## Skies

Contrast is the lowest found anywhere 16 dp in from the screen edges, with the light at every position it can take, without stars or grain.

| Sky | Wada | Base | Upper | Side | Low | Light | Strength | Light size | Text | Contrast |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Clear day | 294 | `#CBD6E4` | `#97ACC8` | `#F9D695` | `#FAF6E1` | `#F8F1D1` | 75% | 100% | dark | 8.05 |
| Partly cloudy day | 321 | `#E5EAF1` | `#97ACC8` | `#D5C0AA` | `#FAF6E1` | `#FAF6E1` | 50% | 125% | dark | 8.06 |
| Cloudy day | 139 | `#DBDFE0` | `#A7B6C5` | `#EDEFF0` | `#AEBAC3` | `#FFFFFF` | 25% | 150% | dark | 9.04 |
| Rain day | 324 | `#2D415A` | `#17212D` | `#446286` | `#2D415A` | `#88A1BA` | 25% | 150% | light | 5.01 |
| Storm day | 183 | `#38393E` | `#1C1D1F` | `#5F386F` | `#54565D` | `#70727C` | 25% | 150% | light | 7.11 |
| Snow day | 330 | `#EEF8F9` | `#CBD6E4` | `#FFFFFF` | `#B3D6DE` | `#FFFFFF` | 25% | 150% | dark | 12.08 |
| Fog day | 228 | `#DBDFE0` | `#C8CFD1` | `#FFFBEB` | `#C8CFD1` | `#FFFBEB` | 25% | 150% | dark | 11.81 |
| Sunrise | 246 | `#FDC57E` | `#97ACC8` | `#F8B6BA` | `#F5ECC2` | `#FDC57E` | 75% | 100% | dark | 8.04 |
| Sunset | 309 | `#F6B981` | `#A7A0C3` | `#F68C50` | `#F6B981` | `#F3A257` | 75% | 100% | dark | 7.52 |
| Twilight | 205 | `#3B3065` | `#282043` | `#775A88` | `#775A88` | `#9F7489` | 50% | 100% | light | 4.79 |
| Clear night | 331 | `#282043` | `#7B70A4` | `#364186` | `#080410` | `#7B70A4` | 25% | 100% | light | 4.49 |
| Partly cloudy night | 289 | `#0F0720` | `#40456A` | `#2F2A55` | `#080410` | `#70748F` | 25% | 125% | light | 7.73 |
| Cloudy night | 139 | `#2A3956` | `#313D54` | `#313D54` | `#051230` | `#5E6979` | 25% | 150% | light | 9.22 |
| Rain night | 119 | `#091B27` | `#0E283B` | `#375A6F` | `#050D14` | `#5C7F90` | 25% | 150% | light | 6.42 |
| Storm night | 183 | `#16091B` | `#000000` | `#431C50` | `#1C1D1F` | `#38393E` | 25% | 150% | light | 13.43 |
| Snow night | 139 | `#2A3956` | `#4E5F7C` | `#5E6979` | `#2A3956` | `#5E6979` | 25% | 150% | light | 5.58 |
| Fog night | 228 | `#2E3030` | `#2E3030` | `#5B6061` | `#2E3030` | `#5B6061` | 25% | 150% | light | 6.4 |

Clear night is the tight one: 4.49 in the top left corner and 5.1 behind the hero. Check the clock's corner on the phone.

Dark text is `#111314`, light text is `#FFFFFF`. Unknown weather or time uses a plain Material background, never a clear sky.

Sunrise, sunset and twilight apply only when it's clear or partly cloudy. Every other condition goes from its day to its night.

These skies replace the five three-stop palettes in [Sky palettes](SKY_PALETTES.md). Its source, license and mixing rules stay. Night moves toward violet and twilight gets its rose back, because the original had both.

Marco picked the bluer clear night (Dec 27), because the old night had blue over more of the screen.

<details><summary>Recipes</summary>

`A + B 30%` means `Mix(A, B, .30)` from Sky palettes. Black and white are mixing endpoints.

| Sky | Base | Upper | Side | Low | Light |
| --- | --- | --- | --- | --- | --- |
| Clear day | Salvia Blue + white 50% | Salvia Blue | Cream Yellow + Sulpher Yellow 50% | Sulpher Yellow + white 50% | Sulpher Yellow + white 25% |
| Partly cloudy day | Salvia Blue + white 75% | Salvia Blue | Light Brown Drab + Sulpher Yellow 50% | Sulpher Yellow + white 50% | Sulpher Yellow + white 50% |
| Cloudy day | Neutral Gray + white 50% | Salvia Blue + Neutral Gray 50% | Neutral Gray + white 75% | Neutral Gray + Salvia Blue 25% | White |
| Rain day | Olympic Blue + black 50% | Olympic Blue + black 75% | Olympic Blue + black 25% | Olympic Blue + black 50% | Neutral Gray + Olympic Blue 50% |
| Storm day | Deep Violet / Plumbeous + black 50% | Deep Violet / Plumbeous + black 75% | Red Violet + Deep Violet / Plumbeous 25% | Deep Violet / Plumbeous + black 25% | Deep Violet / Plumbeous |
| Snow day | Nile Blue + white 75% | Salvia Blue + white 50% | White | Nile Blue + Salvia Blue 25% | White |
| Fog day | Neutral Gray + white 50% | Neutral Gray + white 25% | Pale Lemon Yellow + white 75% | Neutral Gray + white 25% | Pale Lemon Yellow + white 75% |
| Sunrise | Cinnamon Buff | Salvia Blue | Corinthian Pink | Sulpher Yellow | Cinnamon Buff |
| Sunset | Golden Yellow + white 25% | Violet + white 50% | Apricot Orange | Golden Yellow + white 25% | Golden Yellow |
| Twilight | Violet + black 25% | Violet + black 50% | Violet + Vinaceous Cinnamon 25% | Violet + Vinaceous Cinnamon 25% | Violet + Vinaceous Cinnamon 50% |
| Clear night | Violet + black 50% | Violet + white 25% | Violet + Deep Lyons Blue 50% | Dull Violet Black + black 75% | Violet + white 25% |
| Partly cloudy night | Dull Violet Black + black 50% | Violet Blue | Violet Blue + Dull Violet Black 50% | Dull Violet Black + black 75% | Violet Blue + white 25% |
| Cloudy night | Deep Indigo + Salvia Blue 25% | Deep Indigo + Neutral Gray 25% | Deep Indigo + Neutral Gray 25% | Deep Indigo | Deep Indigo + Neutral Gray 50% |
| Rain night | Dark Tyrian Blue + black 50% | Dark Tyrian Blue + black 25% | Dark Tyrian Blue + Light Glaucous Blue 25% | Dark Tyrian Blue + black 75% | Dark Tyrian Blue + Light Glaucous Blue 50% |
| Storm night | Red Violet + black 75% | Black | Red Violet + black 25% | Deep Violet / Plumbeous + black 75% | Deep Violet / Plumbeous + black 50% |
| Snow night | Deep Indigo + Salvia Blue 25% | Deep Indigo + Salvia Blue 50% | Deep Indigo + Neutral Gray 50% | Deep Indigo + Salvia Blue 25% | Deep Indigo + Neutral Gray 50% |
| Fog night | Neutral Gray + black 75% | Neutral Gray + black 75% | Neutral Gray + black 50% | Neutral Gray + black 75% | Neutral Gray + black 50% |

</details>

## Light

- **Across:** left edge at sunrise, right edge at sunset, at the same horizontal spot as the marker on the sun path.
- **Up:** half the screen height at the horizon, rising by half the height times the sine of the sun's elevation. A winter noon in Tijuana (34°) puts it 22% from the top, and a sun straight overhead puts it at the top edge.
- **Night:** the sun's light stays where it set through civil twilight, then fades out by -12° while the moon glow fades in. The glow crosses from sunset to sunrise in step with the night path, as high as the sun is low.
- **Weather:** by day, clear is the smallest and strongest. More cloud makes it wider and weaker. The night glow is always 25%.
- **Pull to refresh** moves and dims this light from wherever it rests. [Pull to refresh](PULL_TO_REFRESH.md) owns those values.

## Time of day

Use the sun's real elevation at the selected place, so it works at any latitude and season.

| Sun elevation | Clear or partly cloudy | Why this angle |
| --- | --- | --- |
| Above 6° | Day | Golden hour hasn't started |
| 6° to 0° | Day blends to sunrise or sunset | Golden hour |
| 0° to -4° | Sunrise or sunset | Golden hour, sun below the horizon |
| At -4° | A 3 second blend to or from twilight | Golden hour ends, blue hour starts |
| -4° to -6° | Twilight | Blue hour, civil twilight ends at -6° |
| -6° to -12° | Twilight blends to night, stars fade in | Nautical twilight |
| Below -12° | Night | |

The step at -4° is on purpose. Halfway between a sky with dark text and one with light text, no text color passes 4.5:1 (the best is about 3:1), so the sky can't rest there. Text and status bar icons switch once, in the middle of that blend. Other conditions make their day to night step at -4° too. So does any weather change that flips the text color.

If the app opens on either side of a step, it starts on the right sky with no blend.

## Movement

How all of this moves is in [Slice 11](SLICE_11.md), approved by Marco on 2027-01-01 ([D-074](DECISIONS.md)). Every value is a start, to tune on his phone.

| Motion | Value to start from | Where it stands |
| --- | --- | --- |
| Fields drift, each on its own loop | 40 to 90 s per loop, up to 25% of the width. Speed follows the wind, and it never stops, even with no wind (Marco, 2027-01-01) | Decided |
| A cloud passes | Partly cloudy by day: the light goes to the cloudy strength and size, and back | Decided |
| Stars twinkle | 4 to 9 s each, out of step, up to 30% dimmer. Half as many when partly cloudy | Decided |
| Weather changes | 3 s blend, only while someone is looking | Decided |
| Light rises on cold start | Once, from the horizon, in 3 s | Decided |
| Light shifts on page swipe | 4% of the width against the swipe | Decided |
| Light pulses on new data | Once | Decided, see Pull to refresh |
| Sky scrolls slower than content | It moves 4% of what the cards move | Decided. First to go if scrolling isn't smooth |

**A switch in Settings turns the movement off (Marco, 2026-12-29).** One switch, on by default, in place of the original's four levels. The [web's accessibility rules](https://www.w3.org/WAI/WCAG22/Understanding/pause-stop-hide) ask for a way to stop anything that starts by itself and moves for more than five seconds. They're written for the web, and the need is the same here.

The switch, Reduce Motion and battery saver show the same sky, still. The light then updates its position once a minute at most, and weather changes use a short fade.

## Text, cards and system bars

- Text on the sky, the status bar and the navigation bar use the sky's text color.
- Small text needs 4.5:1 on the rendered screen, grain included. Secondary text is smaller or lighter in weight, never faded below that.
- Stars stay out of the area behind the hero and under cards.
- Cards are glass and let the sky through. See [Glass and cards](GLASS_AND_CARDS.md).

## Where it shows

Forecast, the first onboarding screen and a place preview use the full sky. Outlook and Settings keep a plain Material page. A saved place shows its own sky on [its card](PLACES_AND_SEARCH.md#places), and it [moves there too](SLICE_11.md#the-cards-in-places) (Marco, 2027-01-01).

## Build

Build it new from this page. Don't open or port the original app's sky files: they are LGPL and not cleared for this repo (see [AGENTS](../AGENTS.md#engineering)).

1. **Still sky, every Android version.** Draw the fields and light with Compose radial gradients, the grain as one repeated tile. Draw it once into a half-size image and reuse it until the sky, the size or the light's position changes. Replaces `forecastSky` and the `skies` stops.
2. **Time and weather.** Sun elevation, the table above and the blends. Fixtures supply the time and place until live data arrives.
3. **Movement.** As [Slice 11](SLICE_11.md#how-it-stays-fast) says: four soft shapes drawn 10 times a second, on every Android version, only while the sky is visible. A `RuntimeShader` is the way out if dark skies show bands.

Each step is its own PR with a phone screenshot next to the approved picture.

## Done when

- All 17 skies render from fixtures and match the approved picture side by side on the Pixel 7.
- Contrast passes on screenshots of each sky and at both ends of each blend.
- The same sky shows with the phone in light and in dark theme.
- Scrolling with the sky and a glass card stays within the frame budget on the Pixel 7 release build. Record the numbers.
- The Settings switch, Reduce Motion, battery saver, API 29 and a tablet width are checked.

## Sources

- Marco's decisions in [Forecast](FORECAST.md) and [Sky palettes](SKY_PALETTES.md), and his screenshots of the original app.
- Colors: Sanzo Wada, *A Dictionary of Color Combinations* (Seigensha, 2011), 348 combinations based on his [six volumes from 1933 and 1934](https://en.wikipedia.org/wiki/Sanzo_Wada). Screen values from [Matt DesLauriers' dataset](https://github.com/mattdesl/dictionary-of-colour-combinations/tree/c142bd0bc8049ea48db4da5eb397981f047e8ef4) (MIT). It converts the book's print colors, so they are close to the page and not exact.
- Golden and blue hour: [PhotoPills](https://www.photopills.com/articles/understanding-golden-hour-blue-hour-and-twilights). Twilight: [US Naval Observatory](https://aa.usno.navy.mil/faq/RST_defs).

The original's sky code was read to understand how it behaves. No code or colors were taken from it. The arrangement of the fields follows the pictures, and the numbers and falloff were chosen for this version.
