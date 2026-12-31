# Current handoff

Updated 2026-12-30. Keep this to one page about now: replace old lines, don't add a log. Test results and history go on the pull request.

## Where the work is

Each branch sits on the one above it, and nothing is merged. The app is on the last one.

| Branch | Holds | State on Dec 30 |
| --- | --- | --- |
| `main` | Plans, designs, help pages. No app code | Current |
| `codex/forecast-hierarchy`, [PR #16](https://github.com/INFORMATION89/solstice-rebuild/pull/16) | Offline Forecast, search, preview, Places. Contains [#8](https://github.com/INFORMATION89/solstice-rebuild/pull/8) and [#9](https://github.com/INFORMATION89/solstice-rebuild/pull/9) | Draft |
| `claude/forecast-design`, [PR #25](https://github.com/INFORMATION89/solstice-rebuild/pull/25) | The approved Forecast design | Draft |
| `claude/forecast-advice`, [PR #31](https://github.com/INFORMATION89/solstice-rebuild/pull/31) | Matching temperatures and the advice card | Checks passed |
| `claude/haze-cards`, [PR #32](https://github.com/INFORMATION89/solstice-rebuild/pull/32) | Glass on Forecast's cards | Checks passed. Needs review by another session |
| `claude/toolbar`, [PR #33](https://github.com/INFORMATION89/solstice-rebuild/pull/33) | The toolbar, clearer text levels, sun path from real times | Checks passed. Needs review by another session |
| `claude/outlook`, [PR #34](https://github.com/INFORMATION89/solstice-rebuild/pull/34) | Outlook's summary and week card | [Checks passed](https://github.com/INFORMATION89/solstice-rebuild/actions/runs/52861098601) at `01075f1` |
| `claude/outlook-advice`, [PR #35](https://github.com/INFORMATION89/solstice-rebuild/pull/35) | Outlook's advice cards ([Slice 04](SLICE_04.md)) | Seen on the Pixel 7 in light mode. Marco has not judged it |
| `claude/sun-path-edges`, on top of #35 | The sun path without its baseline, and simpler hours | Checks passed. Seen on the Pixel 7 |
| `claude/outlook-glass`, on top of #36 | Outlook's soft sky, one-color cards, rings and joined days. **This is the build to install** | On Marco's phone, in light and dark mode. He has not judged the lighter cards yet |

Beside that line:

- `claude/design-docs`, [PR #27](https://github.com/INFORMATION89/solstice-rebuild/pull/27): these documents. Design changes go here, not on the code branches.
- `codex/pull-to-refresh`, [PR #17](https://github.com/INFORMATION89/solstice-rebuild/pull/17): a sample in debug builds, on top of #16. **On hold** (Marco, Dec 28). One Android test fails at `d6fd683`, and it conflicts with #16. When he brings it back, find why `previewBackCancelAddReopenAndColdActivityLaunch` in `JourneyTest` times out. The two newest commits on #16 fixed Back and keyboard timing in that same test, so merge #16 in first. Don't raise the limit or skip the test.
- `codex/forecast-audit`: on Marco's computer only, not pushed. Its six own commits are already in #25. Its folder also has files that aren't committed. Look before you change or remove anything there.
- [#1](https://github.com/INFORMATION89/solstice-rebuild/pull/1) is an early trial, not product code.

## Tasks

In order. Neither needs a build. A session that didn't write the code does them, so no helper agent is needed.

### 1. Check that saved places can't be lost
- Goal: the places someone saved are still there after an update, a crash or opening the new Places page.
- Where: `PlaceStore.kt`, `PlacesViewModel.kt` and the backup rules in #16, then the change to `PlacesViewModel.kt` in #33. Tests: `PlacesTest`, `PlaceRecoveryTest`.
- Limits: review only, change no code. [AGENTS](../AGENTS.md#testing) asks for this review by another session.
- Done when: #16 and #33 each have a comment with the problems found, or saying there are none. A real problem becomes a new task here.
- Model: strong (Opus), because it's saved data.
- State: open

### 2. Check the new glass library and the app settings file
- Goal: the app asks for no new permission, sends nothing to a new place and uses only code it's allowed to use.
- Where: both `AndroidManifest.xml` files in #25, and `haze-blur-materials` 2.2.0 in `app/build.gradle.kts` in #32, with its license and what it brings along.
- Limits: review only, change no code. Marco chose Haze ([D-021](DECISIONS.md)), so don't propose replacing it for its looks.
- Done when: #25 and #32 each have a comment with the problems found, or saying there are none. A real problem becomes a new task here.
- Model: strong (Opus), because it's permissions and a new dependency.
- State: open

Nothing else can start without Marco. The look at Outlook's cards, the search menu and the merge are in [STATUS](STATUS.md#waiting-for-the-owner). Merge only on his word, from #16 up, and close #8 and #9 only when he says so.

## Where the app still differs from the design

[DESIGN.md](DESIGN.md) wins on looks.

- **Outlook:** the advice cards have no color, and no sheets open from a card or a day. Nothing hints that the week swipes to days 8 to 10.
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
- Live weather has a proposed plan, [Slice 05](SLICE_05.md), on Meridian `v0.1.0-alpha.2`. It waits for Marco's yes. [Releases and 1.0](RELEASE.md) has the full list.
