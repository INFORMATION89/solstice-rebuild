# Forecast screen

Status: draft for Marco, 2026-12-27. This page owns how Forecast is laid out: the order, sizes and gaps. [Forecast](FORECAST.md) owns what it shows and when. The order and the hierarchy are decided (Dec 17). Sizes come from the current build, which Marco has on his phone. Lines marked proposed wait for him.

Forecast is one centered column over the [background](BACKGROUND.md), with [glass cards](GLASS_AND_CARDS.md) below the hero. One place at a time.

Pictures: [clear day, clear night and rain](references/forecast-screen.jpg). The sentences in it are samples.

## Don't regress

- Feels-like is the big number, with its label above it. Actual temperature goes below it.
- The summary stands alone between the sun path and the cards. Never inside a card.
- No clock when the place's time matches the phone's.
- A row with nothing to say leaves no gap.
- Every size and gap below is a token. Change it here first, then in code.

## Top to bottom

Line heights are Material's. "Gap" is the space above the row.

| # | Row | Style | Gap |
| --- | --- | --- | --- |
| 1 | "Sample data" or the stale label, only when it applies | `labelLarge`, 14 sp | 8 dp |
| 2 | Visiting and local time, only as the [header table](PLACES.md#places-list) says | `titleMedium`, 16 sp | 8 dp |
| 3 | Place | `headlineLarge`, 32 sp, medium | 8 dp |
| 4 | Region, or city under a neighborhood | `bodyLarge`, 16 sp | 4 dp |
| 5 | "Feels like" | `titleMedium` | 16 dp |
| 6 | The big number | Light, 114 sp, line height 114 | 0 |
| 7 | Actual temperature, then condition | `titleMedium`, 16 dp between them | 0 |
| 8 | High ↑, then low ↓ | `bodyLarge`, 8 dp between them | 4 dp |
| 9 | Sun or moon path | See below | 16 dp |
| 10 | Times at both ends, sun or moon button in the middle | See below | 8 dp |
| 11 | Summary, only when it adds something | `bodyLarge`, centered | 16 dp |
| 12 | Cards | [Glass and cards](GLASS_AND_CARDS.md) | 16 dp, then 8 dp between cards |
| 13 | "Updated 12 min ago · {source}" | `labelMedium`, 12 sp | 16 dp |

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
| Marker | 16 dp. A plain dot by day, the moon's phase at night. Always the text color |

- By day it runs from sunrise to sunset, at night from sunset to sunrise.
- The marker sits at the share of that time already gone, left to right. The background's light uses the same position.
- **Times:** `titleMedium` at both ends, with "Sunrise" or "Sunset" under them in `labelMedium`.
- **Middle button:** a glass pill, 32 dp tall with a 48 dp touch area, `labelLarge`. It says UV by day, time left in the hour before sunset or sunrise, and moon phase at night. The pill and the curve open the same sheet: sun by day, moon at night.
- With no sun times the whole block is left out.

**The part already gone has color when it's clear or partly cloudy (Marco, 2026-12-27).** Orange by day (Apricot Orange `#F68C50`, the sunset's own Wada orange) and pale blue at night (Pale King's Blue `#A7D4E4`, which passes 3:1 on both night skies). The original had this. Every other sky keeps the text color. The orange is below 3:1 on a day sky, so the marker and the times stay in the text color and carry the meaning.

## Cards

[Forecast](FORECAST.md#cards) sets which cards exist, their order and when one moves up. The [rain card](RAIN_CARD.md) has three sizes: hidden, one line below Hourly, and full with a graph at the top. The rain picture shows the fine bars, which come after launch.

A summary never repeats a card. If a card already says it, the summary goes away, as in the rain picture.

## States

| State | What the person sees |
| --- | --- |
| First load | The place name on a plain Material background. Nothing pretends to be a reading |
| No forecast and no saved one | The place, one sentence and Try again |
| Old forecast | The same screen. The last row says how old it is |
| Feels-like is missing | Actual temperature becomes the big number, labeled "Current". Row 7 keeps the condition |
| Another value is missing | Its row goes away and the gap closes |
| Refresh | [Pull to refresh](PULL_TO_REFRESH.md) |

## Reading order and size

- TalkBack reads top to bottom. The feels-like label and number are one item, high and low are one item, and the path reads as one sentence with both times and where we are between them.
- The place is a heading. So is each card's title.
- At 200% text everything wraps and the page scrolls. The hourly strip scrolls sideways.
- In a short window the same column scrolls. There is no second layout.

## Open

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

Marco's Dec 17 hierarchy and Dec 26 header rule, his screenshots of the original and current app, the sizes in the current build (`Theme.kt` and `ForecastScreen.kt` at `b506e9c`), and Material's type scale.
