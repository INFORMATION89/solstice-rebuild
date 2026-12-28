# Forecast visual issues

26 December 2026 · Pixel 7 · Open · GPT-6.3 Astra in Codex

The [initial Pixel capture](references/forecast-rebuild-day-pixel7.png) shows pale text
over the brightest part of the sky. The local window theme fix restored dark text and
the blue and cream background. Keep the original atmosphere and centered composition.

## Design decision review · 26 December 2026

**First correction: remove the same-time clock.** The earlier review treated the
region and clock as a spacing problem. The Tijuana capture shows an extra field.
Marco confirmed the [17 December Places rule](PLACES.md#places-list). Compare the
place and phone at the same instant. Different zone names can still yield the same
local time. The fixture's time of day can differ from the status bar because the
fixture is a snapshot. That difference alone never warrants a clock.

| Forecast context | Same local time | Different local time |
| --- | --- | --- |
| Home, selected saved place or preview of a saved place | No clock or Visiting label | Place time and signed offset |
| Preview of an unsaved place | Visiting alone | Visiting, place time and signed offset |

Keep the city and distinct region in the place heading. Remove the empty clock row
and its gap when neither field applies. Keep the hours in the hourly strip.
With no valid instant, omit the clock and preserve Visiting where applicable.

### Where the rule drifted

- [Slice 01](SLICE_01.md#approved-visible-scope) previously listed local time without
  the condition. It and [Forecast](FORECAST.md#hero-2026-12-17) now link the
  [header table](PLACES.md#forecast-header).
- [ForecastScreen.kt](../app/src/main/java/io/github/information89/solstice/ui/ForecastScreen.kt)
  handles zero difference twice. It puts the bare time next to Visiting or prints it
  beside the region for a saved place. The offset helper already handles equality.
  Gate both the time and offset together. Determine Visiting independently.
- [VisitTimeTest.kt](../app/src/test/java/io/github/information89/solstice/VisitTimeTest.kt)
  checks offset arithmetic. Test the rendered header across the table above, including
  distinct zones with equal offsets, a daylight-saving transition, fractional offsets,
  a duplicate region and a missing forecast. Check absence in the accessibility tree.
- [Forecast help](../wiki/The-forecast.md) implies a permanent clock.
  [Search help](../wiki/Search-and-places.md) says all previews show Visiting.
  Qualify both when correcting the header. The [copy example](COPY.md#conditional-texts-reference)
  is draft wording. The [preview decision](PLACES.md#search-2026-11-22-and-2026-12-17)
  reserves Visiting for unsaved places.
- The [handoff](CONTINUE.md#place-time--forecast) defers simultaneous Places and
  Search clocks because snapshots use different instants. Keep that separate from
  the single Forecast header. The travel-specific Home row belongs to a later slice.

### Other discrepancies at audit head 7cafa63

1. **Summary placement.** The Hourly card appends the outlook below a divider.
   [Forecast](FORECAST.md#summary-under-the-hero-2026-12-17) calls for a standalone
   takeaway between the path and the first card. Omit redundant text and the gap.
   The existing reachability test can pass in either order. Verify reading order too.
2. **Card heading.** “Next six hours” identifies a period. [Copy](COPY.md)
   favors a useful forecast headline. Keep the required descriptive heading and
   avoid repeating the standalone takeaway. New wording needs Marco's review.
3. **Toolbar and window.** The [shell decision](LOOK_AND_FEEL.md#identity) calls for
   selected-page navigation and a contextual action. Places and Search currently
   act as peers. The preview decision explicitly leaves Pin versus Cancel/Add open.
   Keep the approved preview actions until that decision is resolved.
4. **Reference limits.** Retain the feels-like primary value, actual fallback,
   high/low and sample label. The original actual-first screenshot is historical.
   The placeholder path needs solar data before it can display event times.
   Card opacity remains an open material choice.

### Local correction on codex/forecast-audit

The app declared a light window in both system themes. The Pixel had Expanded dark
theme enabled. Commit `1935857b5593f92733e897adc676291179253921` supplied native
day and night window themes. With the same phone settings, the patched app showed
dark text on the Day sky at rest, during a pull and after release. The light and
page moved while the sample label and controls stayed in place. The three frames
support keeping the existing palette. They do not establish contrast on every sky.

Commit `72f0d90a8d80ed13019b8544a66ec607504eb851` separated the reading width and
sheet breakpoint, measured toolbar content, preserved the 16 dp initial gap under
one owner and corrected the hero description in Forecast help. The findings below
describe the baseline before those local commits.

### Pixel 7 verification

At `7cafa63a8eb5f0790ce2cda00d180c527cd45db3`, five focused instrumentation
tests passed on the phone. The tests applied layout and locale overrides inside
the test activity. They covered 320 dp, Spanish at 200% text, a short RTL layout,
a wide toolbar, 48 dp action bounds and access to the summary and last hour.
The RTL check used Spanish with a forced layout direction. Spoken TalkBack and
native RTL text remain open.

The matched English captures showed dark text in Tijuana and Seoul and light
text in Tokyo. Sol measured glyph ink against the least favorable nearby sky
at selected text box edges. The lowest samples were 11.25:1 for Day, 5.21:1 for
Sunset and 11.83:1 for Night. These spot checks use a different method from the
baseline patch measurements. They cover three static fixtures.

The solid hourly card and separate actions remain visible across all three skies.
Review the card backing first. Preserve the six-hour strip and its scrolling behavior.
Navigation depends on approved destinations. Event markers depend on real solar data.

### Pull timing

An initial pull and release missed 19 of 101 frame deadlines. On the same head,
the Pixel 7 ran API 37 at 90 Hz. After three warm-ups, six 650 ms subthreshold
pulls yielded 251 interior drag frames. Three completed after their Android
deadlines. Time from intended vsync to completion was 9.51 ms median and 16.81 ms
at the 95th percentile. The two windows cover different parts of the interaction.
The warmed sample excludes release. Idle and upward gestures produced no app frames
because the fixture fit the screen.

The longest interval on the late frames followed buffer swap. Before changing
the renderer, use FrameTimeline to distinguish app, GPU and compositor delays
through drag and release. Recomposition, API 29 and 120 Hz performance remain open.

## Evidence

The installed debug build came from [PR #17](https://github.com/INFORMATION89/solstice-rebuild/pull/17)
at `b506e9c4b06f8c6ae7665ddd0c77ee2a522bbd60`. It showed the sunny Tijuana sample at
2:20 PM. The original profile build on the same phone showed a clear night at 9:57 PM.
Use the [saved daylight reference](references/forecast-daylight.jpg) for the daytime atmosphere.
The night capture supports layout comparisons. A matched night comparison is still open.
The nine palette studies illustrate design notes and provide no evidence of rendered behavior.

## Clean-room implementation audit · 26 December 2026

Marco wants to preserve the original atmosphere and overall layout. Keep the centered
place and reading, low sky path, compact six-hour row, floating navigation and layered
light with grain. Rebuild those relationships using Solstice's design decisions, Compose
and the [approved palettes](SKY_PALETTES.md). Use the original as visual evidence only.
The following audit uses aggregate source counts to identify maintenance problems.
It transfers no implementation, assets, translations or original layout constants.

### Fix readability first

I sampled the original 1080 × 2400 rebuild PNG before resizing. In each 25 × 25 pixel
square I converted sRGB to linear relative luminance and divided the brightest value
plus 0.05 by the darkest plus 0.05. This bounds the contrast available inside the patch,
including grain and antialiasing. It is a screening measurement, not a full glyph audit.

| Rebuild region | Center in original PNG (x, y) | Maximum local contrast |
| --- | --- | --- |
| Feels-like label | 520, 520 | 1.29:1 |
| Large temperature | 507, 800 | 1.26:1 |
| Condition | 699, 960 | 1.20:1 |

All three patches fall below even the large-text threshold. Android recommends 4.5:1
for small text, 3:1 for large text and 48 dp touch targets. Test the actual controls
through the accessibility tree. A 24 dp weather symbol can be decorative.
[Android accessibility guidance](https://developer.android.com/guide/topics/ui/accessibility/apps)
and [Compose touch targets](https://developer.android.com/develop/ui/compose/accessibility/api-defaults).

The daylight role in [Theme.kt](../app/src/main/java/io/github/information89/solstice/ui/Theme.kt)
is dark. [ForecastScreen.kt](../app/src/main/java/io/github/information89/solstice/ui/ForecastScreen.kt)
passes it to Surface and the hero reads LocalContentColor. The screenshot disagrees.
Verify the installed revision, system display settings, selected phase and resolved
colors on the same device. Compare identical Day content in both system themes with
the pull layer enabled and disabled. Check the base by itself, then add glow and grain.
The cause remains open. Changing the palette now could conceal a rendering problem.
[Material 3 Surface](https://developer.android.com/reference/kotlin/androidx/compose/material3/Surface.composable).

### Where spacing drifted

At original Solstice revision `2882dc53ba9817c337751366803562bf713a939f`, a read-only
scan of ShellPages.kt found 66 numeric dp occurrences across 20 distinct values on
lines containing padding, spacedBy or Spacer calls. The ForecastPage declaration
through the next function alone had nine occurrences across seven values. The full
1,968-line file also contained 45 numeric alpha assignments. These counts flag repeated
local decisions. They include optical adjustments and exclude multiline arguments
on other lines. They cannot establish that every value is wrong.

In the rebuild, ForecastScreen and Toolbar contain zero direct dp or sp literals.
Keep the 16 dp compact margin and card inset, 8 dp between related items and 4 dp for
close pairs. Android recommends 16 dp compact margins and adaptive margins on larger
screens. The internal spacing scale is a Solstice choice.
[Android layout guidance](https://developer.android.com/design/ui/mobile/guides/layout-and-content/content-structure).

| Location | Evidence and impact | Recommended correction |
| --- | --- | --- |
| Forecast body | The sample label has 8 dp below it and the body contributes another 8 dp above its first child. The resulting 16 dp depends on two components. | Let one parent own each boundary. Preserve the total where it reads well. |
| Path, card and bottom controls | In the 405 × 900 review captures the path baseline to card gap is about 17 px in the rebuild and 77 px in the original. The original uses that space for event labels. The rebuild leaves about 115 px below the card before controls. | The path gap already follows the group token. The difference comes largely from missing content and the fixed toolbar. Keep reserved space for controls and check short screens before adding padding. |
| Width decisions | A 600 dp reading-width cap also switches the search sheet layout and decides whether toolbar icons fit. Changing one value affects three unrelated behaviors. | Separate reading width from the sheet breakpoint. Decide icon visibility from measured label and button widths. |
| Text scaling | [Toolbar.kt](../app/src/main/java/io/github/information89/solstice/ui/Toolbar.kt) hides icons below 600 dp as soon as font scale exceeds 1.0, even when room remains. Large screens always get icons. | Check actual space with English, Mexican Spanish, RTL and 200% text. Android font scaling is nonlinear. [Android 14 font scaling](https://developer.android.com/about/versions/14/features#non-linear-font-scaling). |
| Hero | The display size is doubled and letter spacing adjusted locally in the hero style. The place uses headlineLarge. The earlier refresh spec records a different hero size. | Record the effective type sizes and autosize range in the spec after a side-by-side review. Preserve the light numeral and secondary place hierarchy. |
| Path and sky | Curve control points, stroke opacities, glow strength and grain opacity mix artistic geometry with tunable appearance. An orbit minimum and maximum already bound the curve. | Keep geometry beside the drawing. Give repeated visual roles names and document the contrast reason for opacity choices. Avoid a global token per coordinate. |
| Sky rendering | [ForecastSky.kt](../app/src/main/java/io/github/information89/solstice/ui/ForecastSky.kt) has separate static and moving paths. Both reuse the glow and grain. The moving path allocates extra drawing height for travel. | Compare idle frames for equivalence and profile the moving layer. Retain cached brushes and layer reads. Cached objects alone do not prove frame timing. [Compose drawing guidance](https://developer.android.com/develop/ui/compose/graphics/draw/modifiers). |
| Pull | The approved 120 dp threshold, 85% hysteresis and 150 ms haptic limit have a rationale and unit coverage. The 350 ms scripted pause is a debug staging choice. | Keep the distinction documented. Verify release after reversal, cancellation and a second pull during the four-second sample on the phone. |

### Acceptance order

1. Reproduce and resolve the daylight contrast discrepancy. Capture matched day,
   sunset and night states on the same phone with system appearance recorded.
2. Compare the centered hierarchy, card alignment and toolbar at 320 dp, the Pixel's
   normal width, a short landscape window and 600 dp or wider. Repeat with enlarged
   text. Check the contents of the blank areas before tuning the gaps.
3. Verify 48 dp action bounds, spoken order, scroll reachability and frame timing
   separately. The existing Forecast UI assertions cover selected strings and semantics.
   They can pass while the reading is invisible.

This was a self-review of source structure, design decisions and existing captures.
The original profile APK's exact source revision is unknown. No device interaction
or runtime performance test was performed for this audit.

## Baseline findings

| Area | Observed problem | How to verify a correction |
| --- | --- | --- |
| Text contrast | White on cream obscures the hero, region, time and conditions. | Measure the rendered background beneath each label at rest and through the pull. Require 4.5:1 for body text and 3:1 for large text and essential icons. Check both system themes. |
| Daylight | A concentrated cream glow fades into gray-green and near-black at the bottom. The reference carries pale blue and warm cream down the page. | Compare the same Day fixture with and without the debug pull layer. Verify the base gradient, glow and grain separately before changing palette values. |
| Place and temperature | The city competes with the reading. The region and clock run together. Several stacked labels push the temperature down. | Keep feels-like primary, actual and condition together, high/low below and Sample data visible. Check hierarchy with long names, missing feels-like and 200% text. |
| Sky path | A centered icon floats inside an empty curve. There is no elapsed segment, moving marker, endpoint time or center explanation. | Keep the curve decorative until the data supports real events. Then verify day and night endpoints, progress and the center reading against the selected place. |
| Hourly card | The opaque pink block and strong divider interrupt the sky. The generic heading gets priority over the useful summary below the hours. | Check a concise takeaway below the path when supported, six readable hours and a descriptive heading. Evaluate card material on light and dark skies before choosing opacity. |
| Spacing | The path almost touches the card while a large empty area separates the card and controls. | Compare the gaps on short and tall displays, including enlarged text. Check that the last hour and summary remain reachable. |
| Toolbar | Two separate Places and Search buttons lack the selected Forecast context and unified navigation in the original. | Review against the approved pages pill and contextual accessory when those destinations exist. |

## Sky consistency

Marco flagged the lack of a clear order across the original backgrounds. The rebuild capture
shows one phase only. Review clear skies in solar order first, from dawn through daylight,
sunset and twilight to night. Then hold the phase constant and compare cloud cover, rain,
fog and storms as data becomes available. Check light position, warmth, depth, grain and
foreground legibility across adjacent states. The original's layered light is the visual
reference. The [Wada catalog](SKY_PALETTES.md) supplies the rebuild colors.

## Decision boundaries

The [Forecast decisions](FORECAST.md) supersede the original actual-first temperature
layout. [Forecast help](../wiki/The-forecast.md) still describes actual first and feels-like
underneath. Correct that wording to match the approved hierarchy. Keep the sample label and
avoid invented solar times or update claims. Card material remains open under
[Look and feel](LOOK_AND_FEEL.md). This review records issues without approving new UI.
