# Forecast

Forecast answers "What do I need to know about today?" for one place. It keeps the original Solstice layout (Marco, 2026-11-22: "it's more unique"), rebuilt from Material 3 Expressive, Solstice tokens, Google Sans Flex and Material Symbols. Never sample sizes or colors from old screenshots.

Each line below says when it was decided. "Open" means it still needs a proposal and the owner's yes.

## Hero (2026-12-17)

- **Place.** For the current device location, the neighborhood first and the city below when available. The location indicator appears only in that case. A manually chosen city leads with the city. Drop redundant secondary names.
- **Place time.** Follow the [Forecast header table](PLACES.md#forecast-header). Show the clock and signed difference only when the place's time differs from the phone's. Visiting depends on whether the preview is saved.
- **Temperature.** Feels-like is the large primary reading, labeled as feels-like. Actual temperature and condition sit together on the row below. Under that, on its own centered line, the daily high (↑) then the daily low (↓). If feels-like is missing, promote actual temperature and label it.
- **Sun and moon path.** A low bell curve that flattens into the horizon, a soft gradient below it, a highlight for the elapsed part and a marker at the current time. Sunrise to sunset by day, sunset to sunrise by night. The center text adapts: UV, the next sunrise or sunset, or moon phase and illumination. Tapping it opens the matching sheet.
- **Sun and moon buttons.** Sun and moon are not cards (2026-11-23). Each has its own entry in the hero. The sun sheet holds sunrise, sunset, daylight and UV through the day. The moon keeps its interactive date dial (see [Look and feel](LOOK_AND_FEEL.md#signature-interactions)).
- **Moon dial references (2026-12-17).** A fixed center marker, a Today control and illumination that changes as the date moves. Phase presentation, grouping, the moon sheet layout and the exact transition are open. No legacy texture or renderer is cleared for reuse.
- **References.** [Original daylight background](references/forecast-daylight.jpg), owner-supplied for atmosphere only. Its old temperature hierarchy and cards don't apply. Marco's Dec 17 screenshots: Azcona (light numeral, secondary locality, condition above feels-like, the low curve with elapsed progress, endpoint times, a center note) and London (the night version from sunset to sunrise, a phase marker and illumination, a trailing close control).
- **Open.** Type scale, path geometry, rendering, card designs, spacing and shape tokens. Validate against long names, large fonts and short windows.

### Checking a rebuild against the original

Preserve the centered composition, light numeral, low path, compact hourly strip and layered atmosphere. Read the [place header](PLACES.md#forecast-header), [summary placement](#summary-under-the-hero-2026-12-17) and [toolbar decisions](LOOK_AND_FEEL.md#identity) together. The original screenshots show the visual relationships. The December 17 decisions above govern the reading order.

For the offline slice, keep the sample label and the decorative path until real event data supports the marker and times. The [daylight reference](references/forecast-daylight.jpg) shows a cool blue edge and broad warm light blending into cream with fine grain. Use the [Wada roles](SKY_PALETTES.md). Check rendered text in both system themes, including Expanded dark theme where available. Measure battery cost before adopting continuous motion. Lighting blends and unusual daylight cycles still need design review.

## Living sky

The atmosphere behind Forecast is part of Solstice's identity. Colors come from the [Wada sky palettes](SKY_PALETTES.md).

Decided (2026-11-24 and 2026-12-17):

- Overlapping Wada color fields, fine grain and subtle movement. The light itself is the sun. There is no sun disc.
- The light follows the selected place's real solar elevation, sunrise, solar noon and sunset for its height, intensity and warmth, moving left to right in step with the sun path.
- When clear, the light is a bit tighter and brighter. Cloud cover diffuses it, rain cools and softens the sky, fog reduces depth, storms deepen the colors. Subtle stars twinkle on clear nights.
- When the condition changes, the sky blends to the new palette over a few seconds instead of switching at once.
- Drift follows the wind. Still air is still.
- On a cold start the light rises into place once. It never delays content or taps.
- When swiping between pages the light shifts a little against the swipe, like a panorama.
- When new data arrives the light pulses once. Numbers roll to new values, card text cross-fades, cards that appear or disappear grow or shrink in place. Nothing jumps.
- Forecast scrolls with subtle parallax: the sky moves slower than the content. The toolbar floats above with progressive haze behind it.
- Foreground contrast always wins over the palette. Reduce Motion gives a static sky and a still background.

No animated precipitation, drifting cloud objects or lightning (2026-12-17, confirmed 2026-12-21 over the Nov 24 idea of rain streaks). Rain shows through the sky's color and softness.

**Pull to refresh (2026-12-21): ideas A and C together.** Pulling down lowers the sun's light toward the horizon, with a haptic tick at the threshold. On release it springs back up and breathes slowly while loading. When data arrives the light pulses once and the big temperature's digits roll to the new value. No spinner icon. TalkBack gets a Refresh action, Reduce Motion a plain fade. Tune the feel on Marco's phone. Follow the [approved build order](PULL_TO_REFRESH.md#prototype-first).

Open: the amount of parallax and haze waits for readability and performance checks on real devices. A warmer light from feels-like needs a device test first, since it can look like sunrise or sunset.

## Summary under the hero (2026-12-17)

Show a short standalone summary below the sun and moon path only when it adds a useful takeaway or connects several conditions. Don't repeat what the cards show. Otherwise go straight to the cards and reserve no space.

A summary answers one question with the top one or two facts (2026-11-21):

- Until 6 PM, adjustable: "What do I need to know about today?" Priority: active warning, precipitation start or stop, the high and when (compared with yesterday if the data has it), extremes only.
- After the evening switch: "tonight and tomorrow".
- Nothing useful: say nothing extra.

Copy rules are in [Copy](COPY.md).

## Cards

Cards are optional and reorderable. The default order is Alerts, Rain and snow, Hourly, then the person's own order. The most important card moves to the top while it matters and then returns to its place. Promotion is on by default and can be switched off (2026-11-22). When several matter at once, the order is warnings, precipitation, wind, UV, air quality. A card is skipped when the data has nothing for it, and missing data is never shown as a normal reading.

| Card | Small view | Moves to the top when | Default |
| --- | --- | --- | --- |
| Alerts | Official warning title and severity | Always, while one is active | On, can't be turned off |
| Rain and snow | Start or stop time, chance, amount | It meets the rain rule within 2 hours | Appears when it matters |
| Hourly | Next 6 hours: temperature and icon | Never (the anchor card) | On |
| What to wear | Advice for now, or tomorrow morning after the evening switch | Always shows | On |
| UV | Index and "high until 4 PM" | Index 6 or above (WHO "high") | Appears when it matters |
| Air quality | Index and level | Anything worse than "good" | Appears when it matters |
| Wind | Speed, gusts, direction | Gusts of 50 km/h or more | Appears when it matters |
| Feels-like detail | Why it feels that way | 4° or more from actual, or 35° and above | Off |
| Humidity and dew point | Humidity, dew point, "muggy" or "dry" | Dew point 20° or above | Off |
| Pressure | Value and trend | 3 hPa or more change in 3 hours | Off |
| Visibility | Distance | Under 1 km | Off |
| Pollen | Main allergen and level | High for any allergen | Off |

Thresholds are tokens, tuned with real use (2026-11-23). Every card has a descriptive heading (2026-12-17).

- **UV.** The UV card opens the sun sheet with UV first: today's index, a timeline of the next hours and what to do at the current level, following WHO guidance. At UV 8 and above (WHO "very high") the card and the sun button turn red, always with a word or icon too.
- **What to wear.** Covers layers, footwear, rain and sun protection. Suggests sunscreen from the same UV rule. It is Solstice advice built on Meridian facts and never claims personal certainty.

### The rain rule (2026-11-22)

One "precipitation is likely" rule drives the rain card, notifications and the countdown:

- Hourly data: at least 40% chance and at least 0.2 mm.
- Minute data: at least 0.1 mm/h for two steps in a row.
- Snow counts. The same rain alerts at most once every 3 hours.
- Show timing, chance and amount only at the precision the data supports.

These values are tokens.

## Sheets (2026-11-22, refined 2026-11-23)

Every card opens one sheet with two heights. There is no separate full page.

- **Medium first:** the answer and its timeline, plus one "what to do" line where it applies.
- **Large:** drag, scroll or tap the grabber. Details, a short Solstice explainer with "Read more" from Wikipedia (CC BY-SA, credited and linked, never silently edited), then "Where this comes from" with source and freshness.
- The grabber is tappable (it cycles heights) and has a TalkBack action. Swipe down closes. One sheet at a time, never a sheet on a sheet. Settings inside a sheet apply at once, with no Done button. Close sits at the trailing edge (see [Look and feel](LOOK_AND_FEEL.md)).
- The page dims and recedes behind the sheet, done cheaply (2026-11-22).
- Maps stay full screen. Whole places open as windows, not sheets.

Proposed contents per card, still to confirm card by card:

| Card | Medium | Large adds |
| --- | --- | --- |
| Alerts | Title, severity, until when, first lines of the official text | Full text, instructions, issuing office, area; several alerts as a list |
| Rain and snow | Start or stop, next 2 hours in 5 or 15 minute steps, chance, amount | Next 48 hours, totals, type, the rain rule explained |
| Hourly | Next 12 hours: temperature, icon, rain chance | 48 hours with wind, feels-like, humidity |
| UV (sun sheet) | Index, next hours, what to do | Sunrise, sunset, daylight, golden hour, sun path |
| Air quality | Index, level, main pollutant, what to do | Each pollutant, next days, station or model |
| Wind | Speed, gusts, direction, next hours | 48 hours, Beaufort-style description |
| Feels-like | Value and why | Next hours, how it's calculated |
| Humidity and dew point | Values and "muggy" or "dry" | Next hours |
| Pressure | Value, 3-hour trend, what it usually means | 48-hour graph |
| Visibility | Distance and cause | Next hours |
| Pollen | Main allergen and level | Each allergen, next days |
| What to wear | Advice with reasons | Through the day: layers, umbrella, sunscreen |
| Moon | Phase, rise and set | Next phases |

## Freshness and refresh

- A last-updated line at the bottom of Forecast: "Updated 12 min ago · {source}". "Couldn't update · Try again" only on a real failure (2026-11-22).
- On a cold start, refresh the main place whatever its age (2026-11-22).
- A failed update keeps the last valid forecast and says honestly how old it is (2026-11-25).
- Sample data is always labeled and never claims a live update.
