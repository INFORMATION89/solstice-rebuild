# Current handoff

Updated 2026-12-28. Keep this to one page about now: replace old lines, don't add a log. Test results and history go on the pull request.

## Where the work is

| Branch | Holds | State |
| --- | --- | --- |
| `main` | Plans, designs, help pages. No app code | Current |
| `codex/forecast-hierarchy`, [PR #16](https://github.com/INFORMATION89/solstice-rebuild/pull/16) | Offline Forecast, search, preview, Places. Contains [#8](https://github.com/INFORMATION89/solstice-rebuild/pull/8) and [#9](https://github.com/INFORMATION89/solstice-rebuild/pull/9) | Checks passed at `aeb1f5c` |
| `codex/pull-to-refresh`, [PR #17](https://github.com/INFORMATION89/solstice-rebuild/pull/17), on top of #16 | Pull to refresh sample in debug builds, plus the Dec 26 [doc edits](https://github.com/INFORMATION89/solstice-rebuild/commit/ada6934) | On hold (Marco, Dec 28). One Android test fails at `d6fd683` |
| `claude/forecast-design`, [PR #25](https://github.com/INFORMATION89/solstice-rebuild/pull/25), on top of #16 | The new Forecast: layout tokens, 17 still skies, a glass hourly card, the sun and moon path. Sample data only | Draft. This is the build to install |
| `codex/forecast-audit`, on Marco's computer only | Its six own commits are in `claude/forecast-design` | Nothing left to bring over |

[#1](https://github.com/INFORMATION89/solstice-rebuild/pull/1) is an early trial, not product code.

## Next

1. Marco checks the new Forecast on his phone: the grain and stars at night, the card's edge on snow and fog, the path, TalkBack, 200% text and Spanish.
2. He approves the new sentences, listed in [PR #25](https://github.com/INFORMATION89/solstice-rebuild/pull/25).
3. One independent review of the manifest change, then mark the PR ready.
4. Merge #16, then the new Forecast, on his word. Close #8 and #9 only when he says so.
5. Then the sky's movement ([Background](BACKGROUND.md#build), step 3) or the [toolbar](TOOLBAR.md).

Pull to refresh is on hold. When it comes back, find why `previewBackCancelAddReopenAndColdActivityLaunch` in `JourneyTest` times out there. Fix the cause. Don't raise the limit or skip the test.

## Where the app still differs from the design

[DESIGN.md](DESIGN.md) wins on looks. Don't copy these from the code:

| In the build | In the design |
| --- | --- |
| A still sky that switches at once | [Drift, twinkle and 3 second blends](BACKGROUND.md#movement) |
| The hourly card, the path and its pill can't be tapped | [Each opens a sheet](SHEETS_AND_MOON.md) |
| No "Updated 12 min ago" row | [The last row](FORECAST_SCREEN.md#top-to-bottom) |
| Two buttons under the page, with Search on Forecast | [One floating toolbar, Search only on Places](TOOLBAR.md) |

## When `main` goes into a code branch

Expect conflicts in `README.md`, this page and, on `codex/pull-to-refresh`, `wiki/The-forecast.md`. Take the version from `main`, then update the lines your change made untrue. Keep the branch's edits in every other doc.

## Not proven yet

- TalkBack, a second keyboard and performance are untested on a real phone. So is scrolling with the sky and a glass card on a release build.
- Rights for fonts, icons and sample assets, and the dependency licenses, need a check before release.
- Live weather waits for Meridian's Android package and its source terms. [Releases and 1.0](RELEASE.md) has the full list.
