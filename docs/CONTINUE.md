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
| `claude/keep-places`, [PR #40](https://github.com/INFORMATION89/solstice-rebuild/pull/40) | Saved places survive a damaged file | In review. Not tried on a phone |
| `claude/weather-age`, [PR #41](https://github.com/INFORMATION89/solstice-rebuild/pull/41) | The forecast's age stays true while the app is open, and a thermometer when the weather isn't known. **This is the build to install** | In review. Not tried on a phone |

Beside that line:

- `claude/design-docs`, [PR #27](https://github.com/INFORMATION89/solstice-rebuild/pull/27): these documents. Design changes go here, not on the code branches.
- `codex/pull-to-refresh`, [PR #17](https://github.com/INFORMATION89/solstice-rebuild/pull/17): a sample in debug builds, on top of #16. **On hold** (Marco, Dec 28). One Android test fails at `d6fd683`, and it conflicts with #16. When he brings it back, find why `previewBackCancelAddReopenAndColdActivityLaunch` in `JourneyTest` times out. The two newest commits on #16 fixed Back and keyboard timing in that same test, so merge #16 in first. Don't raise the limit or skip the test.
- `codex/forecast-audit`: on Marco's computer only, not pushed. Its six own commits are already in #25. Its folder also has files that aren't committed. Look before you change or remove anything there.
- [#1](https://github.com/INFORMATION89/solstice-rebuild/pull/1) is an early trial, not product code.

## Tasks

In order. The session or agent that wrote the code can't do its review.

### 1. Fix what the review of live weather found
- Goal: an old forecast never looks current, "You're offline" only shows when it's true, and past days really go after 30 days.
- Where: [#41](https://github.com/INFORMATION89/solstice-rebuild/pull/41), on top of #40. The problems are in [the review of #39](https://github.com/INFORMATION89/solstice-rebuild/pull/39#issuecomment-8268822502). For number 5, Marco chose a thermometer (D-050).
- Limits: no new text or screen, and no more requests than Meridian allows.
- Done when: tests cover each problem, and the app builds.
- Model: standard (Sonnet)
- State: in progress (Claude Code, since 2026-12-31). The five problems are fixed. Left: [two problems with cleaning up past days](https://github.com/INFORMATION89/solstice-rebuild/pull/41#issuecomment-8269233994), then push, run the checks and have them reviewed again

### 2. Keep saved places when something goes wrong
- Goal: a damaged file or a city the app doesn't know never costs someone their places.
- Where: [#40](https://github.com/INFORMATION89/solstice-rebuild/pull/40), on top of #39. The problems are in [the review of #16](https://github.com/INFORMATION89/solstice-rebuild/pull/16#issuecomment-8268795907).
- Limits: no new text or screen. After the fix, another session reviews it.
- Done when: tests with real damaged files pass, and the review finds nothing serious.
- Model: standard (Sonnet) to write it, strong (Opus) to review it, because it's saved data.
- State: written, in review by another session (Claude Code, since 2026-12-31)

### 3. Check that everything lines up on Forecast and Outlook
- Goal: text, icons, cards, the sun path and the timeline share the same edges and centers, and nothing looks a little off.
- Where: `ui/ForecastScreen.kt`, `ui/OutlookPage.kt`, `ui/AdviceTimeline.kt`, `ui/WeekCard.kt` and the toolbar, on the newest build (#41 or later). The right positions are in [Forecast screen](FORECAST_SCREEN.md) and [Outlook screen](OUTLOOK_SCREEN.md).
- How: measure real positions instead of judging by eye. Cover both languages, normal and 200% text, a narrow and a wide screen, a day and a night, and weeks with and without cards. Include icons next to text, the degree signs, both pages' margins and titles, and the gaps between cards.
- Limits: fix what differs from a written value. If no value is written, or a fix would change a look Marco chose, list it for him with a picture and don't change it. His phone only after "use my phone".
- Done when: a list gives each element's measured and expected position, every difference from a written value is fixed, and the app builds.
- Model: standard (Sonnet)
- State: open

Nothing else can start without Marco. The rest is in [STATUS](STATUS.md#waiting-for-the-owner). Merge only on his word, from #16 up, and close #8 and #9 only when he says so.

## Where the app still differs from the design

[DESIGN.md](DESIGN.md) wins on looks.

- **Outlook:** no sheets open from a card or a day. Nothing hints that the week swipes to days 8 to 10.
- **Toolbar:** no dragging, press squeeze or fade above it. The search button doesn't stretch.
- **Search menu:** no glass. It gets its own batch.
- **Forecast:** no sheet with more hours, no rain graph, and the moon doesn't tilt.
- **Everywhere:** search only knows the nine places in the app, and calls them sample cities.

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
