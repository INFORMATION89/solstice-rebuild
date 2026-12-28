# Current handoff · 21 December 2026

**26 December 2026.** The [Pixel 7 Forecast review](FORECAST_VISUAL_REVIEW.md)
records the daylight fix and layout checks on local branch `codex/forecast-audit`.
Correct the same-time clock first, then review summary placement. See the
[header cases and design discrepancies](FORECAST_VISUAL_REVIEW.md#design-decision-review--26-december-2026).

### Forecast corrections · starting at 7cafa63

1. Apply the [header table](PLACES.md#forecast-header) to saved places and previews.
   Verify both visible text and accessibility semantics. Cover equal offsets across
   zone IDs, fractional offsets, daylight saving, missing time and duplicate regions.
2. Move the [optional summary](FORECAST.md#summary-under-the-hero-2026-12-17)
   below the path and ahead of the cards. Verify reading order, no empty gap or
   orphan divider, and independent handling of missing hours and missing summaries.
3. Update the matching help pages and repeat the compact, large-text, RTL and
   three-sky checks. Preserve the theme fix, sample label, hero order and pull.
   Record the tested revision and any remaining gaps before closing the task.

## Where things stand

- **Slice 01** (offline forecast, search, preview, save, reopen) is implemented for review in [PR #8](https://github.com/INFORMATION89/solstice-rebuild/pull/8) (forecast and Android foundation) and [PR #9](https://github.com/INFORMATION89/solstice-rebuild/pull/9) (search and places, stacked on #8). Review #8 first. The places branch is the evaluation build. Exact tested heads and results are on the PRs. Not merged, no release.
- **Product decisions** from the original Solstice, its unmerged branches and Marco's Dec 17 and Dec 21 answers are consolidated into [PLAN](PLAN.md) and its parts. This replaces the separate decision register proposed in PR #10.
- [Draft #1](https://github.com/INFORMATION89/solstice-rebuild/pull/1) is a feasibility spike, not product code.
- The original Solstice repository is frozen for features. Its rebuild-preparation PR #26 merged on 2026-12-12 and #27 points readers here. Don't change it from this repository.

## Next

1. Marco tries the Slice 01 build on his phone: TalkBack, keyboard and gesture feel, text scaling, daylight and golden-hour sky.
2. Then either refine the journey or qualify a bounded Meridian forecast adapter (roadmap R4).
3. Settle the 1.0 scope with Marco (see [Releases and 1.0](RELEASE.md)).

## Open evidence

Physical-device behavior, rights for fonts, icons and other assets, dependency licenses, branch protections, a production Meridian Android artifact and provider terms, app signing and distribution. No live weather or release without qualification. PSC is optional.

## Forecast refinement · codex/forecast-hierarchy

Owner authorized development after the 17 December Forecast review (product decisions PR #10).
Start with the offline hierarchy and atmosphere. Check Tijuana for feels-like first,
São Paulo for the actual fallback, Tokyo for night contrast and compact widths for
hourly overflow. Keep the curve decorative until snapshots supply solar events.
No live data, permissions, new sheets or motion in this pass. Device review pending.

Local self-review passed with Gradle offline tasks testDebugUnitTest, assembleDebug,
assembleDebugAndroidTest, connectedDebugAndroidTest and lintDebug (8 JVM and 5
API 37 emulator tests, 0 lint errors, 5 version warnings). Inspected the daytime
Pixel 6 preview. Night, large text, compact layouts and physical-device checks
remain open. Revert this refinement commit to restore the Places branch layout.

Atmosphere follow-up uses cached brushes and a small deterministic noise tile over
the existing sky roles. Static phase compositions keep fixture behavior reproducible
without a per-frame animation or an invented sunrise time. Check compact and
large-text previews, night contrast and normal daytime rendering before acceptance.

Follow-up self-review on API 37 covered daytime Tijuana, visiting Tokyo at night
in light mode and compact 900×1700 px with 150% text. Scrolled to the sixth
hour and full summary. Night and twilight cards use the darker Material surface
pair. Offline assembleDebug, testDebugUnitTest, connectedDebugAndroidTest and
lintDebug passed. Physical display, TalkBack and performance still need review.
Revert the sky follow-up independently to return to 1d45d25.

## Place time · Forecast

Use the forecast validity instant to compare the selected place and the phone.
Preserve fractional offsets and omit a zero difference. Keep Visiting exclusive
to unsaved previews. The fixtures represent different instants, so defer simultaneous
search and Places clocks until there is a shared reference time. No location access.

Offline assembleDebug, testDebugUnitTest, connectedDebugAndroidTest and lintDebug
passed on API 37 after one unchanged rerun. The first journey timed out at the
Paris, Texas Visiting assertion. Manual search and preview showed the correct
region and +2 h. Root cause unconfirmed. Watch for recurrence before merge.
No physical phone acceptance. Revert this change to restore the prior header.

## Layout audit follow-up
Use 16 dp content margins and card padding, 8 dp between related items and 4 dp
inside close groups. Each section owns a single gap. Hourly readings share the
available width with intrinsic overflow for enlarged labels. Prefer the Material
container and content pair to a fixed translucent card tint. Keep the atmospheric
art separate from layout tokens. Review 320 dp, maximum text and a short IME window.

Verified on API 37. All six hours fit at 320 dp with default text. At 200% text
the English home actions fit one row, and both Paris results were accessible
by scrolling beside the keyboard at 640×320 dp. Larger text can still require
scrolling. The toolbar drops decorative icons on narrow windows with enlarged
text. The separate time group wraps below the region. Physical phone, TalkBack,
Spanish layout and other keyboards remain unverified in this pass.
Offline assembleDebug, testDebugUnitTest (11), connectedDebugAndroidTest (5)
and lintDebug passed. Revert this layout commit to restore 844941e.

## Spanish and accessibility follow-up

API 37 emulator, 320 dp, es-MX. Observed all six hourly labels at default
scale, local time at 200% and Tab/Enter opening search. Fixed the truncated
“Ciudad o país” placeholder by falling back to the localized search label
when the full hint exceeds the field. Verified “Buscar” with the IME open
at 200%. Android's accessibility tree included feels-like, actual, high/low
and hourly conditions. Added a localized range description assertion.

Only LatinIME was installed. No physical device or TalkBack service was
available. Check spoken order, gesture navigation and a second keyboard on
a phone before acceptance. Emulator System UI stalled under heavy host load,
so these checks provide no performance evidence.

Offline assembleDebug, testDebugUnitTest (11), connectedDebugAndroidTest (5) and lintDebug passed with one worker. Lint reported five tooling and dependency warnings. Revert this follow-up to restore 60e3fff.
