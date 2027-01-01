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
| `claude/outlook-glass`, [PR #37](https://github.com/INFORMATION89/solstice-rebuild/pull/37) | Outlook's soft sky, one-color cards, rings and joined days. | Checks passed at `bf8b3d1`. On Marco's phone. He has not judged the lighter cards yet |
| `claude/no-temperature-label`, [PR #38](https://github.com/INFORMATION89/solstice-rebuild/pull/38) | No label over the big number | Not seen on a phone |
| `claude/live-weather`, [PR #39](https://github.com/INFORMATION89/solstice-rebuild/pull/39) | Real weather ([Slice 05](SLICE_05.md)). | Reviewed. Its problems are fixed in #40 and #41. Seen on a phone, with and without a connection |
| `claude/keep-places`, [PR #40](https://github.com/INFORMATION89/solstice-rebuild/pull/40) | Saved places survive a damaged file | Reviewed, nothing left to fix. Not tried on a phone |
| `claude/weather-age`, [PR #41](https://github.com/INFORMATION89/solstice-rebuild/pull/41) | The forecast's age stays true while the app is open, and a thermometer when the weather isn't known | Reviewed, nothing left to fix. On a phone, places and the thermometer are right. Not seen there: new weather arriving by itself |
| `claude/likely-rain-icon`, [PR #42](https://github.com/INFORMATION89/solstice-rebuild/pull/42) | A cloud on the hourly card when rain is unlikely | Checks passed. On Marco's phone, the card itself not checked |
| `claude/outlook-maybe-rain`, [PR #43](https://github.com/INFORMATION89/solstice-rebuild/pull/43) | The line and a sentence when there may be a little rain between two cards | Checks passed. Not tried on a phone |
| `claude/city-list`, [PR #44](https://github.com/INFORMATION89/solstice-rebuild/pull/44) | Finding and saving any city from a list on the phone ([Slice 06](SLICE_06.md), step 1) | Checks passed. Saving reviewed, no problems |
| `claude/online-search`, [PR #45](https://github.com/INFORMATION89/solstice-rebuild/pull/45) | Asking Open-Meteo for places the list doesn't have (step 2) | Reviewed. Its five problems are fixed |
| `claude/search-look`, [PR #46](https://github.com/INFORMATION89/solstice-rebuild/pull/46) | Search's new look, Popular, Recent and its words (step 3). | **Don't install yet:** the simulated phone crashes in its phone tests. The results list's faded edges are the suspect. Not seen on any screen |

Beside that line:

- `claude/sun-path-fade`, [PR #48](https://github.com/INFORMATION89/solstice-rebuild/pull/48): the full-width sun path with softly faded ends, on top of #45. It still has to go into the build to install. Not seen on a phone.
- `claude/design-docs`, [PR #27](https://github.com/INFORMATION89/solstice-rebuild/pull/27): these documents. Design changes go here, not on the code branches.
- `codex/pull-to-refresh`, [PR #17](https://github.com/INFORMATION89/solstice-rebuild/pull/17): a sample in debug builds, on top of #16. **On hold** (Marco, Dec 28). One Android test fails at `d6fd683`, and it conflicts with #16. When he brings it back, find why `previewBackCancelAddReopenAndColdActivityLaunch` in `JourneyTest` times out. The two newest commits on #16 fixed Back and keyboard timing in that same test, so merge #16 in first. Don't raise the limit or skip the test.
- `codex/forecast-audit`: on Marco's computer only, not pushed. Its six own commits are already in #25. Its folder also has files that aren't committed. Look before you change or remove anything there.
- [#1](https://github.com/INFORMATION89/solstice-rebuild/pull/1) is an early trial, not product code.

## Tasks

In order. The session or agent that wrote the code can't do its review.

### 1. Check that everything lines up on Forecast and Outlook
- Goal: text, icons, cards, the sun path and the timeline share the same edges and centers, and nothing looks a little off.
- Where: `ui/ForecastScreen.kt`, `ui/OutlookPage.kt`, `ui/AdviceTimeline.kt`, `ui/WeekCard.kt` and the toolbar, on the newest build (#46 or later). The right positions are in [Forecast screen](FORECAST_SCREEN.md) and [Outlook screen](OUTLOOK_SCREEN.md).
- How: measure real positions instead of judging by eye. Cover both languages, normal and 200% text, a narrow and a wide screen, a day and a night, and weeks with and without cards. Include icons next to text, the degree signs, both pages' margins and titles, and the gaps between cards.
- Limits: fix what differs from a written value. If no value is written, or a fix would change a look Marco chose, list it for him with a picture and don't change it. His phone only after "use my phone".
- Done when: a list gives each element's measured and expected position, every difference from a written value is fixed, and the app builds.
- Model: standard (Sonnet)
- State: open

### 2. Build search for any city
- [Slice 06](SLICE_06.md), three steps, each its own pull request on top of #43
- State: built, in #44 to #46. Left: his look on the phone

The rest waits for Marco, in [STATUS](STATUS.md#waiting-for-the-owner). Merge only on his word, from #16 up, and close #8 and #9 only when he says so.

## Where the app still differs from the design

[DESIGN.md](DESIGN.md) wins on looks.

- **Outlook:** no sheets open from a card or a day. Nothing hints that the week swipes to days 8 to 10.
- **Toolbar:** no dragging, press squeeze or fade above it. The search button doesn't stretch.
- **Search menu:** no icons beside Popular and Recent, no spoken number of results, and it doesn't grow out of the Search button.
- **Forecast:** no sheet with more hours, no rain graph, and the moon doesn't tilt.
- **Places:** a plain list. Places can't be removed or reordered, and there are no sky cards, high and low, Edit places or Settings button.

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
- Live weather's credit links, and that nothing is copied to a new phone ([Slice 05](SLICE_05.md)). [Releases and 1.0](RELEASE.md) has the full list.
