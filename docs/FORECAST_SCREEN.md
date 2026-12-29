# Forecast screen

Status: second pass, 2026-12-28. **Marco called this the final design.** This page owns how Forecast is laid out: the order, sizes and gaps. [Forecast](FORECAST.md) owns what it shows and when. Lines marked proposed or open wait for him. Don't build the second pass until he says so.

Forecast is one centered column over the [background](BACKGROUND.md), with [glass cards](GLASS_AND_CARDS.md) below the hero. One place at a time.

Pictures: [clear day, clear night and rain](references/forecast-screen.jpg). The sentences in them are samples. The rain picture's "Updated" line is still open, see [Open](#open).

## Don't regress

- Feels-like is the big number, with its label above it. Actual temperature goes below it, on one row with the high and the low.
- Advice is a card right under the sun path, bigger than the other cards' titles.
- The marker on the path has the same color as the part already gone. Never black on orange.
- No AM or PM on the path.
- "Sample data" is not part of the design. Only a test build shows it.
- No clock when the place's time matches the phone's.
- A row with nothing to say leaves no gap.
- Every size and gap below is a token. Change it here first, then in code.

## Top to bottom

Line heights are Material's. "Gap" is the space above the row.

| # | Row | Style | Gap |
| --- | --- | --- | --- |
| 1 | [Clock with real hands](PLACES_AND_SEARCH.md#the-small-clock), time and difference: "11:00 PM, +8 h". Only for a place in another time zone. Its 20 dp stay empty otherwise, so the place never jumps | 14 over 20 sp, weight 500 | 0 |
| 2 | Place, with a 20 dp location arrow before it when it's where you are, 8 dp apart | 24 over 32 sp, weight 500 | 24 dp |
| 3 | Region, or city under a neighborhood | 16 over 24 sp | 4 dp |
| 4 | "Feels like" | 16 over 24 sp | 16 dp |
| 5 | The big number | 114 over 114 sp, weight 300 | 0 |
| 6 | Condition | 24 over 32 sp | -4 dp, so the space looks the same above and below the number |
| 7 | "Actual 20°C", then high ↑ and low ↓ | 16 over 24 sp, 16 dp before the high and 8 dp before the low | 4 dp |
| 8 | Sun or moon path | See below | 24 dp |
| 9 | Times at both ends, UV or moon pill in the middle | See below | 0, and 4 dp above the pill |
| 10 | [Advice card](#advice-card), only when there's advice | See below | 24 dp |
| 11 | The other cards | [Glass and cards](GLASS_AND_CARDS.md) | 8 dp, or 24 dp when there's no advice |

- "Visiting" stays for a place you haven't saved, as the [header table](PLACES.md#places-list) says. The second pass has no picture of it.
- **Where the sizes come from:** Material's type scale and the app's 4, 8 and 16 dp spacing. The big number is twice Material's largest style (57 sp).
- **Color:** everything outside a card uses the sky's text color at full strength. At 75% it would drop below 4.5:1 in rain by day, at twilight, and on snow and fog at night. Only text on glass may fade.
- **Side margin:** 16 dp. The column is 600 dp wide at most and stays centered.
- **Bottom:** the last row scrolls clear of the [toolbar](TOOLBAR.md), which floats over the page.
- **The big number shrinks** to 36 sp at the least when it doesn't fit, such as "-18°" at 200% text. It never wraps.
- **Long place names** wrap to two lines.

## Sun and moon path

A low bell curve on a horizon line, as wide as the column and a fifth as tall, between 56 and 88 dp.

| Part | Value |
| --- | --- |
| Shape | Flat on the horizon for the first and last 12%, highest in the middle |
| Horizon | 1 dp, text color at 25% |
| Part still to come | 2 dp, text color at 50% |
| Part already gone | 3 dp, full strength |
| Fill under the curve | 25% at the top, fading to nothing at the horizon |
| Marker | 16 dp. A plain dot by day, in the same color as the part already gone. The moon's phase at night |
| Space around the marker | The line stops 13 dp from the marker's center, on both sides |

- By day it runs from sunrise to sunset, at night from sunset to sunrise.
- The marker sits at the share of that time already gone, left to right. The background's light uses the same position.
- **Times:** 16 over 24 sp at both ends, without AM or PM: "6:49". "Sunrise" or "Sunset" goes under them, 12 over 16 sp. Both at weight 400.
- **Middle button:** a glass pill, 32 dp tall with a 48 dp touch area, `labelLarge`. It says UV by day, time left in the hour before sunset or sunrise, and moon phase at night. The pill and the curve open the same sheet: sun by day, moon at night.
- With no sun times the whole block is left out.

**The part already gone has color when it's clear or partly cloudy (Marco, 2026-12-27).** Orange by day (Apricot Orange `#F68C50`, the sunset's own Wada orange) and pale blue at night (Pale King's Blue `#A7D4E4`, which passes 3:1 on both night skies). The original had this. Every other sky keeps the text color. The marker takes the same color (Marco, 2026-12-28: "Sun color should be same as in graph, so sun becomes orange"). The orange is below 3:1 on a day sky, so the marker's place is also given by the gap in the line, the times and what TalkBack reads.

## Advice card

The helpful text, on a [glass card](GLASS_AND_CARDS.md). Marco chose a card over plain text and a pill (2026-12-28), because the plain sentence looked "too plain".

| Part | Value |
| --- | --- |
| Icon | 24 dp, 16 dp before the text. A hanger for clothes, an umbrella for rain |
| Advice | 20 over 28 sp, weight 500 |
| Reason | 14 over 20 sp, at 75% |

It comes after an official warning and a full rain card, and before Hourly (proposed). [Recommendations](RECOMMENDATIONS.md) owns which advice shows. The sentences in the pictures are placeholders.

## Cards

[Forecast](FORECAST.md#cards) sets which cards exist, their order and when one moves up. The [rain card](RAIN_CARD.md) has three sizes: hidden, one line below Hourly, and full with a graph at the top. Its graph uses thin lines for every kind of data.

Advice never repeats a card. If a card already says it, the advice goes away.

## States

| State | What the person sees |
| --- | --- |
| First load | The place name on a plain page, [white or black](DESIGN.md#shared-by-every-page). Nothing pretends to be a reading |
| No forecast and no saved one | The place, one sentence and Try again |
| Old forecast | The same screen. How it says its age is [open](#open) |
| Feels-like is missing | Actual temperature becomes the big number, labeled "Actual". The condition stays under it |
| Another value is missing | Its row goes away and the gap closes |
| Refresh | [Pull to refresh](PULL_TO_REFRESH.md) |

## Reading order and size

- TalkBack reads top to bottom. The feels-like label and number are one item, high and low are one item, and the path reads as one sentence with both times and where we are between them.
- The place is a heading. So is each card's title.
- At 200% text everything wraps and the page scrolls. The hourly strip scrolls sideways.
- In a short window the same column scrolls. There is no second layout.

## Open

- The setting that makes the actual temperature the big number. Marco wants it as an option, with feels-like as the default (2026-12-28). Its name and place in Settings aren't designed.
- "Updated 12 min ago · {source}" at the bottom, 12 over 16 sp. Marco wants this wording for an old forecast, "like in the old app and standard weather apps" (2026-12-28). Whether it also shows when the forecast is fresh is still open.
- How to open the moon by day and the sun at night. The original gave each its own button.
- How much slower the sky scrolls than the page.

## Build

1. Move the sizes and gaps above into the app's layout tokens, and use them in `ForecastScreen.kt`.
2. Split the path into gone and still to come, add the marker, the times and the pill. Until live data arrives, fixtures supply the times.
3. Hourly becomes the first `GlassCard`, with a sentence for a title in place of "Next six hours".

Each step is its own PR with a phone screenshot next to the picture.

## Done when

- Clear day, clear night and rain match the picture on the Pixel 7, in light and in dark mode.
- A long name, "-18°", 200% text, a missing feels-like and a short window all read well.
- The marker and the background's light line up at sunrise, midday and sunset.

## Sources

Marco's notes of Dec 28 on the second pass, his Dec 17 hierarchy and Dec 26 header rule, his screenshots of the original and current app, the sizes in the current build (`Theme.kt` and `ForecastScreen.kt` at `b506e9c`), and Material's type scale.
