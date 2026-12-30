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
| `claude/outlook`, [PR #34](https://github.com/INFORMATION89/solstice-rebuild/pull/34) | Outlook's summary and week card. **This is the build to install** | [Checks](https://github.com/INFORMATION89/solstice-rebuild/actions/runs/52861098601) were running at `01075f1` |

Beside that line:

- `claude/design-docs`, [PR #27](https://github.com/INFORMATION89/solstice-rebuild/pull/27): these documents. Design changes go here, not on the code branches.
- `codex/pull-to-refresh`, [PR #17](https://github.com/INFORMATION89/solstice-rebuild/pull/17): a sample in debug builds, on top of #16. One Android test fails at `d6fd683`, and it conflicts with #16.
- `codex/forecast-audit`: on Marco's computer only, not pushed. Its folder also has files that aren't committed. Look before you change or remove anything there.
- [#1](https://github.com/INFORMATION89/solstice-rebuild/pull/1) is an early trial, not product code.

## Next

1. Read the result of the checks on #34. The run before it failed on four layout tests and on a date that crashed Android 10 to 13. Both have a fix in `01075f1`.
2. Outlook's advice cards. Marco was asked on Dec 30 whether to prepare their rules and hasn't answered. Their [look](OUTLOOK_SCREEN.md#advice-cards) is passed and the [starting rules](RECOMMENDATIONS.md#starting-rules) are written. What counts as a big temperature change, heat or a cold snap isn't agreed. Bring those to him in one batch before any code.
3. #32 and #33 need a review by another session. A helper agent for that needs his yes first.
4. Merge only on his word, from #16 up. Close #8 and #9 only when he says so.
5. Pull to refresh: find why `previewBackCancelAddReopenAndColdActivityLaunch` in `JourneyTest` times out on #17. Fix the cause. Don't raise the limit or skip the test.

The questions waiting for him are in [STATUS](STATUS.md#waiting-for-the-owner).

## Where the app still differs from the design

[DESIGN.md](DESIGN.md) wins on looks.

- **Outlook:** no advice cards, no line or text between them, no bold for serious days, no day sheets. Nothing hints that the week swipes to days 8 to 10.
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
- Live weather waits for Meridian's Android package and its source terms. [Releases and 1.0](RELEASE.md) has the full list.
