# Current handoff

Updated 2026-12-27. Keep this to one page about now: replace old lines, don't add a log. Test results and history go on the pull request.

## Where the work is

| Branch | Holds | State |
| --- | --- | --- |
| `main` | Plans, designs, help pages. No app code | Current |
| `codex/forecast-hierarchy`, [PR #16](https://github.com/INFORMATION89/solstice-rebuild/pull/16) | Offline Forecast, search, preview, Places. Contains [#8](https://github.com/INFORMATION89/solstice-rebuild/pull/8) and [#9](https://github.com/INFORMATION89/solstice-rebuild/pull/9) | Checks passed at `aeb1f5c`. This is the build to install |
| `codex/pull-to-refresh`, [PR #17](https://github.com/INFORMATION89/solstice-rebuild/pull/17), on top of #16 | Pull to refresh sample in debug builds, plus the Dec 26 [doc edits](https://github.com/INFORMATION89/solstice-rebuild/commit/ada6934) | One Android test fails at `d6fd683` |
| `codex/forecast-audit`, on Marco's computer only | Clock only when the time differs, summary above the hours, toolbar fit, phone test script | Not pushed |

[#1](https://github.com/INFORMATION89/solstice-rebuild/pull/1) is an early trial, not product code.

## Next

1. Find why `previewBackCancelAddReopenAndColdActivityLaunch` in `JourneyTest` times out on PR #17. Fix the cause. Don't raise the limit or skip the test.
2. Push `codex/forecast-audit` and add it to PR #17.
3. Marco tries that build on his phone: how the pull feels, TalkBack, 200% text, Spanish, and the skies in daylight.
4. After his check and his word, merge #16, then #17. Close #8 and #9 only when he says so.
5. Bring Forecast up to its design pages, in the order of [The build](FORECAST_SCREEN.md#build).

## Where the app still differs from the design

[DESIGN.md](DESIGN.md) wins on looks. Don't copy these from the code:

| In the build | In the design |
| --- | --- |
| Solid hourly card | [Glass that follows the sky](GLASS_AND_CARDS.md) |
| Five skies | [17 skies](BACKGROUND.md) |
| Fixed sun or moon on the path | [A path that follows the real times](FORECAST_SCREEN.md#sun-and-moon-path) |
| Clock always shown, summary inside the hourly card | [Clock only when it differs, summary on its own](FORECAST_SCREEN.md#dont-regress). Fixed on `codex/forecast-audit` |
| Two buttons, with Search on Forecast | [One toolbar, Search only on Places](TOOLBAR.md) |

## When `main` goes into a code branch

Expect conflicts in `README.md`, this page and, on `codex/pull-to-refresh`, `wiki/The-forecast.md`. Take the version from `main`, then update the lines your change made untrue. Keep the branch's edits in every other doc.

## Not proven yet

- TalkBack, a second keyboard and performance are untested on a real phone.
- Rights for fonts, icons and sample assets, and the dependency licenses, need a check before release.
- Live weather waits for Meridian's Android package and its source terms. [Releases and 1.0](RELEASE.md) has the full list.
