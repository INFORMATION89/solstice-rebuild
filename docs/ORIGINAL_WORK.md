# Work from the original Solstice

Status: inventory, 2026-12-28. Marco goes through it piece by piece and decides what comes back. **Nothing here is approved by being listed.** A piece counts once its answer is in the last column and in the page that owns it.

It covers design and behavior, read from the original's docs and seen in its last build. Any code is written new, from the behavior described here. Never open or copy the original's code, see the clean room rule in [AGENTS.md](../AGENTS.md).

- **Here:** already in the rebuild's docs.
- **Partly:** the rebuild has some of it.
- **Missing:** the rebuild's docs don't mention it.
- **Conflict:** two decisions disagree.

"Built" means the original's log says it was built. It doesn't mean Marco passed it.

## 1. Places and travel

| Original work | In the rebuild | Marco's answer |
| --- | --- | --- |
| Away from Home, Forecast switches to where you are, Home goes to the top of Places with its time, and it swaps back when you return (decided Nov 22, not built) | Here, in [Places](PLACES.md#travel-2026-11-22-confirmed-2026-12-28). It replaces the Nov 25 notes, which put the current location on top | Keep (Dec 28). Solstice remembers Home, Home goes on top, and it learns Home from the first place and asks if you moved |
| The current location as one slim line above the cards, with its weather (built Nov 19) | Not used | No (Dec 28). Home goes on top instead |
| How far or how long counts as away | Here. The exact time and distance are open | A different city, after a little while (Dec 28) |
| A place opens in its own window with its Forecast and Outlook, and pull to refresh inside (built) | Partly, in [Toolbar](TOOLBAR.md#parts), proposed | |
| Closing the window lands on its card, even if the list moved (built) | Partly. It shrinks into the same card | |
| Holding a card lifts it a little larger, and it tilts with your speed. Neighbors move before it arrives (built Nov 18) | Here | Keep, tilt included (Dec 28) |
| A small clock whose hands show the place's real time (built Nov 21) | Here | Keep (Dec 28) |
| A place that loads shows "Visiting Tokyo · 2:33 PM, 14 hours ahead" first, then its parts move into place (idea) | Partly. A new card shows its name with no weather | |
| Telling apart places with the same sky, such as with a faint map (idea) | Missing | |
| Places goes back to the top when you leave it (planned) | Here | Back to the top (Dec 28) |

Turned down since: the star, postcards, stamps, tape, paper and the red current location.

## 2. Search

| Original work | In the rebuild | Marco's answer |
| --- | --- | --- |
| Search never looks like it's loading. Known cities show at once, then online results settle into the same rows (built Nov 18) | Here | Keep, with the rows fading in and out (Dec 28) |
| The keyboard's key is a check mark, and the best match says "Select" (built) | Here | Keep (Dec 28) |
| Popular places before you type: five in your country, five in the world (built) | Here | Keep, and recent searches take their spots (Dec 28) |
| Rows rise in one after another, from the field up (built) | Partly. New rows rise in | |
| The card grows as you scroll up, and pulls down to close (built) | Here | |
| The search card itself becomes the place you picked (built) | Here | |

## 3. Forecast and sky

| Original work | In the rebuild | Marco's answer |
| --- | --- | --- |
| A setting for how much the sky moves: Still, Calm, Gentle, Lively (planned) | Here, as one switch, in [Background](BACKGROUND.md#movement) | One switch, on or off (Dec 29) |
| While data loads, Forecast is faint and develops like a photo (built) | Here, in [Forecast screen](FORECAST_SCREEN.md#first-load) | Keep (Dec 29) |
| Add, remove and move cards on Forecast itself (planned) | Here, in [Forecast screen](FORECAST_SCREEN.md#editing-cards) | Keep, with a button and by holding a card (Dec 29) |
| The moon icon on the path tilts like the real moon (built Nov 21) | Here | Keep (Dec 29) |
| The path fades out around the sun and moon (built Nov 19) | Here | Keep, in place of the clean gap (Dec 29) |
| Feels-like in the hours and the week too (planned) | Here, in [Forecast screen](FORECAST_SCREEN.md#one-kind-of-temperature) | Keep. They follow the big number, high and low included (Dec 29) |
| Summary, evening switch, card order and the rain rule | Here | |

Turned down since: rain, snow and lightning drawn on the sky.

## 4. Outlook

| Original work | In the rebuild | Marco's answer |
| --- | --- | --- |
| Tap a day in the week, or a day named in a sentence, to open it (planned) | Partly. Only days in the week card, proposed | |
| On a dry week, the headline says whether it's warming up, cooling down or steady (built Nov 21) | Missing | |
| A small weather icon inside a sentence (built Nov 19) | Missing | |
| Rainy days stand out in orange in the week (built Nov 19) | Missing. Serious days are bold | |
| Best time to be outside, and evenings for the sky (decided Nov 23, not built) | Left out of 1.0 | |
| Two ways to learn your routine: quiet, or explaining what it learned (Nov 25) | Partly. It explains now and then, with no choice | |

Turned down since: bold and underlined numbers in sentences.

## 5. Moon and sun

| Original work | In the rebuild | Marco's answer |
| --- | --- | --- |
| The real moon and the dial | [Kept as ideas](SHEETS_AND_MOON.md#moon-sheet), redrawn | Keep both, they need work (Dec 28). The new drawing passed (Jan 1) |
| Three sentences and the colors | | Turned down (Dec 28) |
| The moon turns smoothly while you move the dial, and ignores part of a fast flick (built) | Partly. The tilt follows the dial | |
| Flick the dial and it keeps turning, then settles. Double tap goes back to today (built) | Partly. It has a Today control | |
| The moon button itself becomes the card, and you can catch it halfway (built) | Here | |
| "Will I see it tonight?", from the moon's times and the clouds (built) | Here, as the [Clouds card](SHEETS_AND_MOON.md#cards) | Passed (Jan 1) |
| UV and the sun sheet | The [sheet](SHEETS_AND_MOON.md#sun-sheet) passed on Jan 1. So did the colors of the UV button. The UV card is pending. Never built in the original | |

## 6. How the app moves

| Original work | In the rebuild | Marco's answer |
| --- | --- | --- |
| Swipes and tab taps share one spring, which bounces a little past the first and last page (Marco picked it Nov 21) | Partly. The same movement, without the spring he picked | |
| Going from Outlook to Places doesn't flash Forecast on the way (planned) | Missing | |
| A page's title shrinks into the bar as one text, following the finger (built) | Partly. Only written for Settings | |
| Settings screens slide in from the side, and the one below moves back (built) | Missing | |
| Content blurs at the top and bottom edges while something is under them (built) | Partly. A fade at the toolbar | |
| Windows and sheets use the screen's own corner radius (built) | Missing | |
| How changing text swaps: fade through, soft blur, or only the changed digits move (three options, never picked) | Partly. The big number's digits roll and card text cross-fades | |
| Glass buttons that swell, stretch and light up under the finger (ideas) | Missing | |
| The toolbar and its button | Here, in [Toolbar](TOOLBAR.md) | |
| Messages that rise from the toolbar | Here, in [Alerts and messages](ALERTS_AND_MESSAGES.md) | |

## 7. Vibration

The rebuild's docs have two: when [pull to refresh](PULL_TO_REFRESH.md) is ready, and on the [moon dial](SLICE_08.md#what-you-feel). Everything else needs Marco's yes.

| Where the original vibrated | Marco's answer |
| --- | --- |
| Lifting a place, and each spot it passes | |
| Swiping a place far enough to remove it | |
| The moon dial: light every 6 hours, stronger each day | He wants vibration there (Jan 1). It starts as one light tick per day, tuned on his phone |
| Going back to today on the dial | |

## 8. Widgets, after 1.0

| Original work | In the rebuild | Marco's answer |
| --- | --- | --- |
| The 2 by 2 widget comes first (decided Nov 23) | Partly. [Releases](RELEASE.md) plans one widget for 1.1 | |
| One smart widget that picks what matters now, plus simple ones for current weather and hours (Nov 25) | Missing | |
| Widgets show Home only, and old data always says so (Nov 25) | Missing | |
| Solstice's own colors by default, the phone's as an option (decided Nov 23) | Missing | |

## Already carried over

The card list and its thresholds, sheets with two heights, alerts and their wording, Settings order and badges, the first screens, writing rules, data and privacy, and automatic weather sources. They live in the pages [PLAN.md](PLAN.md) links. Carried over doesn't mean passed: see [What Marco has passed](DESIGN.md#what-marco-has-passed).

## Sources

The original repository's docs only: `PLAN.md`, `LOG.md`, `DESIGN.md`, `PROPOSALS.md`, `MOTION.md`, `MORPH_STUDY.md`, `BEHAVIOR_CATALOG.md`, `WRITING.md`, `TOOLBAR_MOTION_PLAN.md`, `ROADMAP.md` and its archive, and the canvas notes of Nov 28, on `main` at `6ca7f8bc`. Travel, Outlook, widgets and learning also from the `docs/solstice-reconstruction-audit` branch at `647561b`. Places and the moon card were also seen running in the Nov 22 build.
