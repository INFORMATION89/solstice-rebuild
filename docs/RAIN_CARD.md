# Rain card

Status: draft for Marco, 2026-12-28. Decided: the three sizes and when each shows (Dec 27), and thin, smoothed lines for every kind of data (Dec 28). Lines marked proposed or open wait for him. Nothing here is built.

The card takes only the room the rain deserves: nothing on a dry day, one line when rain is hours away, a graph when it's raining or about to.

Pictures: [the three sizes](references/rain-card.jpg), drawn with minute data, [15-minute and hourly data](references/rain-card-data.jpg), and [the looks compared](references/options/rain-card-lines-option.jpg), where Marco chose B. The sentences and data in them are samples.

## Sizes (2026-12-27)

| Size | When | What shows | Where |
| --- | --- | --- | --- |
| Hidden | No rain in the next 6 hours | Nothing, and no gap | |
| One line | Rain starts in 1 to 6 hours, and no umbrella advice is showing (Marco, 2026-12-30) | Icon and one sentence: "Rain will start around 6 PM" | Below Hourly (proposed) |
| Full | It's raining, steady rain included, or rain starts within the hour | Sentence, chance and amount, graph | First card, under the sun path. Only an official warning goes above it |

- "Rain" means the [rain rule](FORECAST.md#the-rain-rule-2026-11-22) says it's likely. Snow counts. The words follow [Text in the app](COPY.md): rain, snow or precipitation.
- When rain stops, the card goes back to one line if more is coming in 1 to 6 hours, and otherwise hides.
- **The umbrella advice takes the line's place** (Marco, 2026-12-30). It says when the rain starts, and a tap on it opens the rain sheet. The [second picture](references/rain-card.jpg) still shows both.
- A tap on either size opens the rain sheet. From one line, that's how to see the graph.
- **Missing rain data is not a dry day.** A hidden card means no rain, so with no data show one line that says so (proposed).

## One look for all data (Dec 28)

Every kind of data draws as thin, smoothed lines, from launch. Marco: "could we keep the thin line look but mostly visually?", then "B, smoothed". The wide bars are gone. The data still decides how far the graph looks ahead and how exact the words are.

| Data | Graph covers | Start or stop, as exact as |
| --- | --- | --- |
| Steps of 5 minutes or less, once Meridian has its nowcast | Next 2 hours | "in 45 min" |
| Steps of 6 to 30 minutes | Next 2 hours | "around 3:15 PM", on the step's own time |
| Hourly | Next 6 hours | Start: "around 3 PM". Stop: "by 4 PM", the end of the last wet hour |

- **The shape between steps is drawn, not forecast.** Sentences, chance, amount and TalkBack come from the real steps and never from the lines. Marco chose the look knowing this.
- **Only fine data may count minutes.** Never "in 20 min" from 15-minute or hourly data. The countdown in [COPY.md](COPY.md) follows this too.
- **The [rain sheet](SHEETS_AND_MOON.md#rain-sheet) gives the real steps** when you slide a finger (proposed), so the data behind the drawing is a tap away.
- **Where 5 minutes comes from (proposed):** the rain sheet already splits data into 5 and 15 minute steps. The best free radar found so far, NOAA's for the United States, comes every 2 minutes.
- The original's graph covered 1 hour. Two is proposed, because Marco's Google reference looks further ahead and Meridian's nowcast aims for 1 to 2 hours.
- Use the source's own steps. Hourly data cut into quarters is still hourly. A source that covers less than the 2 hours falls to the next row.
- The detail line says the chance and the amount for the time the graph covers. A line's height is a rate in mm an hour, so convert each step's amount first.
- The rain card, Hourly and the umbrella advice must agree on when rain starts and stops.
- **Rain rule for steps between minutes and hours (proposed, FORECAST.md has none):** one step of at least 0.1 mm/h, the minute rule's rate, and at least 40% chance when the source gives one.

### Meridian's estimates

Meridian is meant to estimate and predict on its own, using past weather, not only pass on what a source says. So data reaches the card in three kinds: from a source, from Meridian's nowcast, or as a Meridian estimate.

- An estimate goes through the same table. Meridian says how fine a step it can stand behind, and that sets the words and the range. An estimate never counts minutes just because it was computed in fine steps.
- **Open:** how the card says it's an estimate. Meridian keeps estimates apart from observations and forecasts, so the card can't hide it. Decide this before the first estimate ships.

### When the full card shows

Use the start of the first wet step, whatever its length.

- Rain observed now, or now is inside a wet step: full.
- The first wet step starts in 60 minutes or less: full. Later than that, up to 6 hours: one line.
- Hourly data works the same. At 2:20 a wet 3 PM hour is 40 minutes away, so the card is full. At 1:50 it is 70 minutes away, so it is one line. The rain itself may come late in that hour, which is why the sentence says "around".
- If rain is observed but the forecast is dry, show the full card with "It's raining now" and no stop time (proposed).

## Look

Both sizes are [glass cards](GLASS_AND_CARDS.md), with the same tint, corners and outline as the rest. The original turned light blue when rain was near. This one doesn't, because every card uses one recipe.

- **One line:** 56 dp tall, 24 dp icon, `titleMedium`. A long sentence wraps and the card grows.
- **Full:** the sentence in `titleMedium` is the header, with no "Rain" title. Under it, chance and amount in `bodyMedium` at 75%. Then the graph, 80 dp tall, and its times in `labelMedium` at 75%.

## Graph

| Part | Value | Where it comes from |
| --- | --- | --- |
| Range | See [One look for all data](#one-look-for-all-data-dec-28) | |
| Times | Now, then each half hour. Hourly data: every hour. A label sits where its step starts (proposed) | Marco's Google reference |
| Lines | 60 thin pills across, each half as wide as its slot, about 2.4 dp | Nov 19, thin pills. 60 is 2 hours in 2-minute steps |
| Height between steps (proposed) | A straight slope from the middle of one step to the middle of the next. A dry step counts as zero. Flat before the first middle | Needs no chosen number, and never goes above the highest real step |
| Dry step | Dots at 50%. Never a line in a step the forecast says is dry | Dots decided Nov 19 |
| Height, light rain | Up to 2.5 mm an hour fills the lowest third | AMS |
| Height, moderate | Up to 7.6 mm an hour fills the middle third | AMS |
| Height, heavy | The top third, full at 50 mm an hour | Proposed |
| Color on skies with dark text | `#00538A` (Blue + black 25%) | Wada 49, passes 3:1 on all light skies |
| Color on skies with light text | `#A7D4E4` (Pale King's Blue) | Wada 49, passes 3:1 on all dark skies |

- The scale never changes, so light rain always looks light.
- **Level names (proposed):** Light, Medium and Heavy on the left in `labelMedium` at 75%, with a line at the top of each at 16%. They come from Marco's Google reference and sit on the same three thirds. The graph shrinks to make room. No numbers on the lines.
- The original had an amount or chance switch on the card. The whole card is a button now, and in the sheet sliding a finger gives both, so the switch is gone (proposed).

## Changes on screen

- The card grows from one line to full in the same movement that takes it to the top, and shrinks the same way. The other cards make room. Reduce Motion fades.
- Its size changes only when new data arrives or a limit passes, and never while a finger is on the screen.
- TalkBack reads the sentence, chance and amount. The graph is one description, such as "Light rain from around 3 PM". Lines aren't read one by one.

## Other docs to change with this

- **FORECAST.md:** "Appears when it matters" and moving to the top "within 2 hours" become the sizes above. The rain rule gains 15-minute data, and the rain sheet's "5 or 15 minute steps" becomes the steps the source has.
- **COPY.md:** the rain card header drops "no rain in the next 6 hours". Hidden replaces that line. "Rain in {minutes} min" needs a version with a clock time.

## Done when

- Fixtures cover dry, rain in 3 hours, raining and stopping, steady rain, snow and no rain data.
- With each kind of data, rain starting in 60 minutes gives the full card and in 61 gives one line. Hourly data also has now inside a wet hour, and a wet hour starting in 40 and in 70 minutes.
- Hourly data cut into quarters gives the hourly graph and sentence.
- Rain observed under a dry forecast gives the full card with no stop time.
- No sentence from steps longer than 5 minutes contains minutes from now.
- Data every 2, 5, 10, 15 and 60 minutes each gets the range and wording in the table. A coarse estimate cut into 2-minute steps still says "around".
- Changing how the lines are smoothed changes no sentence and nothing TalkBack reads.
- Each matches the picture on the Pixel 7, on a light and a dark sky.

## Sources

Meridian's `PLAN.md` and `docs/ENGINE_SPEC.md` (next-hour rain), Marco's messages and Google weather picture of Dec 27, his pick of Dec 28, his Nov 18 and 19 decisions in the original's `docs/PLAN.md` (branch `material-symbols`, docs only), and the American Meteorological Society's [rain intensity limits](https://glossary.ametsoc.org/w/index.php?curid=4721).
