# Current handoff

Updated 2026-12-31. Keep this to one page about now: replace old lines, don't add a log. Test results and history go on the pull request.

## Where the work is

Each branch sits on the one above it, and nothing is merged. The app is on the last one.

| Branch | Holds | State on Dec 31 |
| --- | --- | --- |
| `main` | Plans, designs, help pages. No app code | Current |
| `codex/forecast-hierarchy`, [PR #16](https://github.com/INFORMATION89/solstice-rebuild/pull/16) | Offline Forecast, search, preview, Places. Contains [#8](https://github.com/INFORMATION89/solstice-rebuild/pull/8) and [#9](https://github.com/INFORMATION89/solstice-rebuild/pull/9) | Draft |
| `claude/forecast-design`, [PR #25](https://github.com/INFORMATION89/solstice-rebuild/pull/25) | The approved Forecast design | Draft |
| `claude/forecast-advice`, [PR #31](https://github.com/INFORMATION89/solstice-rebuild/pull/31) | Matching temperatures and the advice card | Checks passed |
| `claude/haze-cards`, [PR #32](https://github.com/INFORMATION89/solstice-rebuild/pull/32) | Glass on Forecast's cards | Checks passed. Needs review by another session |
| `claude/toolbar`, [PR #33](https://github.com/INFORMATION89/solstice-rebuild/pull/33) | The toolbar, clearer text levels, sun path from real times | Checks passed. Needs review by another session |
| `claude/outlook`, [PR #34](https://github.com/INFORMATION89/solstice-rebuild/pull/34) | Outlook's summary and week card | [Checks passed](https://github.com/INFORMATION89/solstice-rebuild/actions/runs/52861098601) at `01075f1` |
| `claude/outlook-advice`, [PR #35](https://github.com/INFORMATION89/solstice-rebuild/pull/35) | Outlook's advice cards ([Slice 04](SLICE_04.md)) | Checks passed at `f1c1e90`. #37 changes its look |
| `claude/sun-path-edges`, [PR #36](https://github.com/INFORMATION89/solstice-rebuild/pull/36) | The sun path without its baseline, and simpler hours | Checks passed. Seen on the Pixel 7 |
| `claude/outlook-glass`, [PR #37](https://github.com/INFORMATION89/solstice-rebuild/pull/37) | Outlook's soft sky, one-color cards, rings and joined days. **This is the build to install** | Checks passed at `bf8b3d1`. On Marco's phone. He has not judged the lighter cards yet |

Beside that line:

- `claude/design-docs`, [PR #27](https://github.com/INFORMATION89/solstice-rebuild/pull/27): these documents. Design changes go here, not on the code branches.
- `codex/pull-to-refresh`, [PR #17](https://github.com/INFORMATION89/solstice-rebuild/pull/17): a sample in debug builds, on top of #16. **On hold** (Marco, Dec 28). One Android test fails at `d6fd683`, and it conflicts with #16. When he brings it back, find why `previewBackCancelAddReopenAndColdActivityLaunch` in `JourneyTest` times out. The two newest commits on #16 fixed Back and keyboard timing in that same test, so merge #16 in first. Don't raise the limit or skip the test.
- `codex/forecast-audit`: on Marco's computer only, not pushed. Its six own commits are already in #25. Its folder also has files that aren't committed. Look before you change or remove anything there.
- [#1](https://github.com/INFORMATION89/solstice-rebuild/pull/1) is an early trial, not product code.

## Tasks

In order. The session or agent that wrote the code can't do its review.

### 1. Real weather, and no label over the big number
- Goal: Forecast and Outlook show the real weather for the places already in the app. The number has no "Feels like" or "Actual" above it.
- Where: `claude/no-temperature-label`, then `claude/live-weather`, on top of [#37](https://github.com/INFORMATION89/solstice-rebuild/pull/37). [Slice 05](SLICE_05.md), D-046 and D-047 in [DECISIONS](DECISIONS.md).
- Limits: only Meridian `v0.1.0-alpha.2`, through `forecast()`. Tests never use the network. No new sentences. No merge.
- Done when: its tests, lint and release build pass, and each branch has a pull request.
- Model: standard (Sonnet) for the code (Marco, 2026-12-31).
- State: in progress (Claude Code, a Sonnet agent, since 2026-12-31)

### 2. Check what live weather sends and keeps
- Goal: the app sends only what Marco approved, and an old forecast never looks current.
- Where: the live weather pull request, and [the review of Open-Meteo](DATA_AND_PRIVACY.md#open-meteo-reviewed-2026-12-31).
- Limits: review only, change no code. Read the merged manifest, the network calls, the new libraries and licenses, and the file that keeps past days.
- Done when: the pull request has a comment with the problems found, or saying there are none.
- Model: strong (Opus), because it's network access and location.
- State: open, after task 1

### 3. Check that saved places can't be lost
- Goal: the places someone saved are still there after an update, a crash or opening the new Places page.
- Where: `PlaceStore.kt`, `PlacesViewModel.kt` and the backup rules in #16, then the change to `PlacesViewModel.kt` in #33. Tests: `PlacesTest`, `PlaceRecoveryTest`.
- Limits: review only, change no code. [AGENTS](../AGENTS.md#testing) asks for this review by another session.
- Done when: #16 and #33 each have a comment with the problems found, or saying there are none. A real problem becomes a new task here.
- Model: strong (Opus), because it's saved data.
- State: open

### 4. Check the new glass library and the app settings file
- Goal: the app asks for no new permission, sends nothing to a new place and uses only code it's allowed to use.
- Where: both `AndroidManifest.xml` files in #25, and `haze-blur-materials` 2.2.0 in `app/build.gradle.kts` in #32, with its license and what it brings along.
- Limits: review only, change no code. Marco chose Haze ([D-021](DECISIONS.md)), so don't propose replacing it for its looks.
- Done when: #25 and #32 each have a comment with the problems found, or saying there are none. A real problem becomes a new task here.
- Model: strong (Opus), because it's permissions and a new dependency.
- State: open

Nothing else can start without Marco. The rest is in [STATUS](STATUS.md#waiting-for-the-owner). Merge only on his word, from #16 up, and close #8 and #9 only when he says so.

## Where the app still differs from the design

[DESIGN.md](DESIGN.md) wins on looks.

- **Outlook:** no sheets open from a card or a day. Nothing hints that the week swipes to days 8 to 10.
- **Toolbar:** no dragging, press squeeze or fade above it. The search button doesn't stretch.
- **Search menu:** no glass. It gets its own batch.
- **Forecast:** no sheet with more hours, no rain graph, and the moon doesn't tilt.
- **Everywhere:** sample weather only.

## Good to know

- **Hours on Forecast:** the drawn text is hidden from TalkBack, and a second layer reads each hour. Tests find an hour in the merged tree. The unmerged tree has it twice.
- **Dates:** `LocalDate.EPOCH` needs Android 14. `lintDebug` catches this kind of mistake, the unit tests don't.
- **Back:** it follows the page being moved to, not the one on screen. Otherwise, Back right after a tap closes the app.
- **Glass on a plain page:** Outlook's card is plain white or black with an outline. Marco turned down a piece of the sky inside it.

## When `main` goes into a code branch

Expect conflicts in `README.md`, this page and, on `codex/pull-to-refresh`, `wiki/The-forecast.md`. Take the version from `main`, then update the lines your change made untrue. Keep the branch's edits in every other doc.

## Not proven yet

- On a real phone: TalkBack, right to left, small screens, a second keyboard and performance. Only a Pixel 7 has been used.
- Android 10 to 13: nobody has run the app there.
- The sun path in a far-north winter.
- Rights for fonts, icons and sample assets, and the dependency licenses, need a check before release.
- Live weather ([Slice 05](SLICE_05.md)) on a real phone. [Releases and 1.0](RELEASE.md) has the full list.
