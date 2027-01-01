# Current handoff

Updated 2027-01-01. Keep this to one page about now: replace old lines, don't add a log. Test results and history go on the pull request.

## Where the work is

Each branch sits on the one above it, and nothing is merged. The app is on the last one.

| Branch | Holds | State on Jan 1 |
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
| `claude/search-look`, [PR #46](https://github.com/INFORMATION89/solstice-rebuild/pull/46) | Search's new look, Popular, Recent and its words (step 3), and #48's sun path | All checks passed at `7dd2649`. Not seen on a real phone |
| `claude/places-order`, [PR #51](https://github.com/INFORMATION89/solstice-rebuild/pull/51) | Places in the person's order, removing and Undo, with no buttons yet ([Slice 07](SLICE_07.md), step 1) | Checks passed. Reviewed, and its three problems are fixed. Not tried on a phone |
| `claude/places-weather`, [PR #53](https://github.com/INFORMATION89/solstice-rebuild/pull/53) | Weather for every saved place, in turns, with no cards yet (step 2) | Reviewed three times, nothing left to fix. Not tried on a phone |
| `claude/places-cards`, [PR #54](https://github.com/INFORMATION89/solstice-rebuild/pull/54) | The Places cards, each with its own sky (step 3) | Checks passed. Nobody has seen it drawn yet |
| `claude/places-editing`, [PR #56](https://github.com/INFORMATION89/solstice-rebuild/pull/56) | Edit places, Undo, swipe, drag and the TalkBack actions (step 4) | Checks passed. No gesture tried on a phone |
| `claude/places-opening`, [PR #57](https://github.com/INFORMATION89/solstice-rebuild/pull/57) | A card grows into its own page and shrinks back. The Forecast tab and the app's start stay on Home (step 5) | **This is the newest build,** on Marco's phone since Jan 1. His first notes are in [D-063](DECISIONS.md) |

Beside that line:

- `claude/sun-path-fade`, [PR #48](https://github.com/INFORMATION89/solstice-rebuild/pull/48): the full-width sun path with softly faded ends, on top of #45. Already in #46 too. Not seen on a phone.
- `claude/design-docs`, [PR #27](https://github.com/INFORMATION89/solstice-rebuild/pull/27): these documents. Design changes go here, not on the code branches.
- `codex/pull-to-refresh`, [PR #17](https://github.com/INFORMATION89/solstice-rebuild/pull/17): a sample in debug builds, on top of #16. **On hold** (Marco, Dec 28). One Android test fails at `d6fd683`, and it conflicts with #16. When he brings it back, find why `previewBackCancelAddReopenAndColdActivityLaunch` in `JourneyTest` times out. The two newest commits on #16 fixed Back and keyboard timing in that same test, so merge #16 in first. Don't raise the limit or skip the test.
- `codex/forecast-audit`: on Marco's computer only, not pushed. Its six own commits are already in #25. Its folder also has files that aren't committed. Look before you change or remove anything there.
- [#1](https://github.com/INFORMATION89/solstice-rebuild/pull/1) is an early trial, not product code.

## Tasks

In order. The session or agent that wrote the code can't do its review.

### 1. Finish search for any city
- Goal: search opens and shows results without crashing ([Slice 06](SLICE_06.md)).
- Where: `claude/search-look`, #46, `fadingEdges` in `ui/SearchSheet.kt`
- Limits: keep the faded edges. Don't skip or weaken `JourneyTest`.
- Done when: all of #46's checks pass at its newest commit.
- Model: strong (Opus), because the same test crashed twice
- State: done at `7dd2649`. Left: his look on the phone, with Places

### 2. Write the Places slice
- Goal: one page Marco can say yes to before anyone builds Places.
- Where: new `docs/SLICE_07.md`, shaped like [Slice 06](SLICE_06.md), from tasks 3 to 7 and [Places](PLACES_AND_SEARCH.md#places)
- Limits: only the Places page, which he passed ([D-056](DECISIONS.md)). Leave out the preview and [travel](PLACES.md#travel-2026-11-22-confirmed-2026-12-28). List every line still marked proposed there, so he can answer them together. Leave out the Settings button until there's a Settings page to open.
- Done when: it has scope, acceptance tests, exclusions and a stop condition, and its links work.
- Model: strong (Opus), it decides the scope
- State: done. Marco said yes on Jan 1 ([D-058](DECISIONS.md))

Tasks 3 to 7 follow [Slice 07](SLICE_07.md), which he approved. He said to start on Jan 1. Each is its own pull request, on top of #46 and then of the one before.

### 3. Keep places in order, and remove them
- Goal: places stay in the order the person picked, and a removed one can come back to the same spot.
- Where: `places/PlaceStore.kt`, `places/PlacesCopy.kt`, `places/PlacesViewModel.kt`. Today's file holds a set, with no order.
- Limits: no place saved by an older version is lost. Home is always first and can't be moved or removed. Removing the place that's open needs a rule in the slice. Keep the second copy, the checksum and the refusal to write over a newer format.
- Done when: `PlacesTest` and `PlaceRecoveryTest` pass, with a test for an old file, a removal with Undo and a damaged file, and another session has reviewed it.
- Model: strong (Opus), it's saved data
- State: done, #51. Step 4 uses `remove`, `undo`, `forgetRemoved`, `moveUp`, `moveDown`, `moveTo` and `retry` in `PlacesViewModel`

### 4. Get the weather for every saved place
- Goal: each card shows its place's weather, the saved one at once and the new one when it arrives.
- Where: `weather/WeatherViewModel.kt`, `weather/MeridianSource.kt`, [Data and privacy](DATA_AND_PRIVACY.md)
- Limits: Meridian allows ten units a minute for everything, and a forecast takes about three. The open place and search go first, and cards take turns. Old weather is never shown as current. No new recipient, but say on the privacy page that saved places are asked for without opening them.
- Done when: a test with six places shows that they take turns and that the open place doesn't wait, and another session has reviewed it.
- Also: Meridian needs a way to read saved weather without asking online ([choice 2](SLICE_07.md#marcos-choices)). This task doesn't wait for it.
- Model: standard (Sonnet) writes it, as Marco asked on Jan 1. Strong (Opus) reviews it, because a mistake here can leave Forecast without weather
- State: done, #53. A card reads `weather.state`, explained at `PlaceWeather`

### 5. Draw the Places cards
- Goal: each place is a card with its own sky, temperature, high and low, condition, and local time with the day.
- Where: `ui/PlacesPage.kt`, [Places](PLACES_AND_SEARCH.md#places) and its [picture](references/places.jpg), [approved words](COPY.md)
- Limits: skies stand still and are drawn once as a picture. All five [states](PLACES_AND_SEARCH.md#states) exist. Text keeps 4.5:1 on all 17 skies. Update the wiki.
- Done when: it builds, the contrast test passes, and previews cover the cases under [Done when](PLACES_AND_SEARCH.md#done-when).
- Model: standard (Sonnet)
- State: done, #54. The card is `ui/PlaceCard.kt`

### 6. Edit, move and remove places
- Goal: anyone can remove and move a place, with the **Edit places** buttons, a swipe, a drag or TalkBack.
- Where: `ui/PlacesPage.kt`, `ui/Toolbar.kt`, [Editing places](PLACES_AND_SEARCH.md#editing-places) and its [picture](references/places-editing.jpg). Icons are in `docs/references/source/icons`.
- Limits: needs 3 and 5. Nothing needs a swipe or a drag. Back means Done. No vibration. The point where a swipe removes is set on Marco's phone.
- Done when: it builds, and a test removes a place, undoes it and moves it with the buttons.
- Model: standard (Sonnet)
- State: done, #56. The swipe's removal point and the tilt wait for his phone

### 7. Let a card grow into its Forecast
- Goal: a tapped card becomes that place's page, and Back shrinks it into the same card.
- Where: `ui/PlacesPage.kt`, `MainActivity.kt`, [Movement](PLACES_AND_SEARCH.md#movement)
- Limits: needs 5. Input is never blocked, it can reverse at any point, and Reduce Motion fades. Use the `navigation-event` skill for Back.
- Done when: it builds and `JourneyTest` passes in CI.
- Model: standard (Sonnet)
- State: done, #57. Left: [his first notes](DECISIONS.md), with no code until he says so, and the lift and tilt

After 7, this is the build Marco wants on his phone. Install it only after "use my phone".

### 8. Check that everything lines up on Forecast and Outlook
- Goal: text, icons, cards, the sun path and the timeline share the same edges and centers, and nothing looks a little off.
- Where: `ui/ForecastScreen.kt`, `ui/OutlookPage.kt`, `ui/AdviceTimeline.kt`, `ui/WeekCard.kt` and the toolbar, on the newest build (#46 or later). The right positions are in [Forecast screen](FORECAST_SCREEN.md) and [Outlook screen](OUTLOOK_SCREEN.md).
- How: measure real positions instead of judging by eye. Cover both languages, normal and 200% text, a narrow and a wide screen, a day and a night, and weeks with and without cards. Include icons next to text, the degree signs, both pages' margins and titles, and the gaps between cards.
- Limits: fix what differs from a written value. If no value is written, or a fix would change a look Marco chose, list it for him with a picture and don't change it. His phone only after "use my phone".
- Done when: a list gives each element's measured and expected position, every difference from a written value is fixed, and the app builds.
- Model: standard (Sonnet)
- State: open

The rest waits for Marco, in [STATUS](STATUS.md#waiting-for-the-owner). Merge only on his word, from #16 up, and close #8 and #9 only when he says so.

## Where the app still differs from the design

[DESIGN.md](DESIGN.md) wins on looks.

- **Outlook:** no line between two cards with nothing to say between them, where there should always be one ([D-064](DECISIONS.md)). No sheets open from a card or a day. Nothing hints that the week swipes to days 8 to 10.
- **Toolbar:** no dragging, press squeeze or fade above it. The search button doesn't stretch.
- **Search menu:** no icons beside Popular and Recent, no spoken number of results, and it doesn't grow out of the Search button.
- **Forecast:** no sheet with more hours, no rain graph, and the moon doesn't tilt.
- **Places:** a swipe removes in one short pull, not in two stages. The main place is fixed to Tijuana, and its card opens like any other. Its card should go to the Forecast tab ([D-064](DECISIONS.md)). No code for any of this until he says so ([D-063](DECISIONS.md)). No Settings button, no warnings on cards and no fade above the toolbar. With "Remove animations" on, cards turn into rows at once instead of fading. Until Meridian can give saved weather, cards start with only the name.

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
