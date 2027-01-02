# Rain card

Status: updated 2027-01-01 to what Marco decided on Dec 31 and Jan 1 ([D-076](DECISIONS.md)). Decided before: the three sizes (Dec 27), and thin, smoothed lines for every kind of data (Dec 28). Lines marked proposed or open wait for him. Nothing here is built.

The card takes only the room the rain deserves: nothing on a dry day, one line at most when rain is hours away, a graph when it's raining or about to.

**In 1.0 the card works by the hour.** Meridian gives rain for each hour and nothing finer, and its tests of shorter steps didn't pass. Marco: "minute by minute is not realistic, what matters is that it let's you know to be prepared ahead". What the card does with finer data is [after 1.0](#after-10-finer-data).

Pictures: [the three sizes](references/rain-card.jpg), [15-minute and hourly data](references/rain-card-data.jpg), and [the looks compared](references/options/rain-card-lines-option.jpg), where Marco chose B. **They're older than this page:** the minutes, the sentences, the two hours and the level names on the left no longer apply. The [rain sheet's picture](references/rain-sheet.jpg) has the lines with words on them.

## Sizes (2026-12-27)

| Size | When | What shows | Where |
| --- | --- | --- | --- |
| Hidden | No likely rain before 11 PM, or it's hours away and the umbrella advice says so | Nothing, and no gap | |
| One line | Rain later today, and no umbrella advice is showing | Icon and one sentence: "Rain will start around 6 PM" | Below Hourly (proposed) |
| Full | It's raining, or rain is likely this hour or starts within the hour | Sentence, chance and amount, graph | First card, under the sun path. Only an official warning goes above it |

- **The rest of the day, not 6 hours (Marco, 2027-01-01).** It's the same range as [the advice](SLICE_10.md#heavy-rain-on-forecast). At night, only rain that's falling or starts within the hour gets a card.
- "Rain" means the [rain rule](FORECAST.md#the-rain-rule-2026-11-22) says it's likely. Snow counts. The words follow [Text in the app](COPY.md): rain, snow or precipitation.
- When rain stops, the card goes back to one line if more is coming today and no advice says so, and otherwise hides.
- **The umbrella advice takes the line's place** (Marco, 2026-12-30). It says when the rain starts, and a tap on it opens the rain sheet. The [second picture](references/rain-card.jpg) still shows both.
- A tap on either size opens the [rain sheet](SHEETS_AND_MOON.md#rain-sheet). From one line, that's how to see the graph.
- **Missing rain data is not a dry day.** A hidden card means no rain, so with no data show one line that says so (proposed).

## Words (2027-01-01)

**The sentence comes from the same code as the advice,** so the card, Forecast's advice and Outlook can't disagree. The words are approved, in [Slice 10](SLICE_10.md#what-changes).

| When | The card says |
| --- | --- |
| Raining, and this hour's rain is likely. "Heavy" when this hour is heavy | "Rain until 7 PM", "Heavy rain until 7 PM" |
| The reading is dry, but this hour's rain is likely | "Rain is likely until 7 PM", "Heavy rain is likely until 7 PM" |
| Starts within the hour, or lighter rain now and heavy later, as in the [sheet's picture](references/rain-sheet.jpg) | "Rain from 2 to 7 PM", "Heavy rain from 2 to 7 PM" |
| Raining, and the forecast is dry | "It's raining now", with no end time and no graph |

- **Heavy** starts at 7.6 mm in an hour.
- An end time is the end of the last wet hour.
- **The advice under a full card says only what to take,** "Take an umbrella. Wear boots.", because the card already has the hours (proposed).
- **A warning never changes this card.** It's about our own forecast. With a warning and a dry forecast there's no rain card: the warning card and the advice say it.
- The chance and the amount are for the time the graph covers.
- The rain card, Hourly, the advice and the word under the temperature agree on whether it's raining and until when.

### When the full card shows

Use the start of the first wet hour.

- It's raining now, or now is inside a wet hour: full.
- The first wet hour starts in 60 minutes or less: full. Later than that today: one line, or the umbrella advice.
- At 2:20 a wet 3 PM hour is 40 minutes away, so the card is full. At 1:50 it is 70 minutes away, so it isn't yet.

## Look

Both sizes are [glass cards](GLASS_AND_CARDS.md), with the same tint, corners and outline as the rest. The original turned light blue when rain was near. This one doesn't, because every card uses one recipe.

- **One line:** 56 dp tall, 24 dp icon, `titleMedium`. A long sentence wraps and the card grows.
- **Full:** the sentence in `titleMedium` is the header, with no "Rain" title. Under it, chance and amount in `bodyMedium` at 75%. Then the graph, 80 dp tall with the word above it, and its times in `labelMedium` at 75%.

## Graph

| Part | Value | Where it comes from |
| --- | --- | --- |
| Range | From now to 11 PM, and at least 6 hours, like the sheet | The rest of the day, 2027-01-01 |
| Times | Now, then about every 4 hours. A label sits where its hour starts | The rain sheet |
| Lines | 60 thin pills across, each half as wide as its slot, about 2.4 dp | Nov 19, thin pills |
| Height between steps (proposed) | A straight slope from the middle of one step to the middle of the next. A dry step counts as zero. Flat before the first middle | Needs no chosen number, and never goes above the highest real step |
| Dry step | Dots at 50%. Never a line in a step the forecast says is dry | Dots decided Nov 19 |
| Height, light rain | Up to 2.5 mm an hour fills the lowest third | AMS |
| Height, moderate | Up to 7.6 mm an hour fills the middle third | AMS |
| Height, heavy | The top third, full at 50 mm an hour | Proposed |
| Color on skies with dark text | `#00538A` (Blue + black 25%) | Wada 49, passes 3:1 on all light skies |
| Color on skies with light text | `#A7D4E4` (Pale King's Blue) | Wada 49, passes 3:1 on all dark skies |

- The scale never changes, so light rain always looks light.
- **The words go on the rain (2027-01-01),** as Marco chose for [the sheet](SHEETS_AND_MOON.md#the-words-on-the-rain). No level names on the left, no lines across and no numbers. The heaviest stretch has its level above it, "Heavy", with its lines at full strength and the rest at 55%. Its hours are already in the sentence, so they don't repeat here (proposed).
- **The shape between hours is drawn, not forecast.** The sentence, chance, amount and TalkBack come from the real hours and never from the lines. Marco chose the look knowing this. Sliding a finger in the sheet gives each real hour.
- The original had an amount or chance switch on the card. The whole card is a button now, and in the sheet sliding a finger gives both, so the switch is gone (proposed).

## Changes on screen

- The card grows from one line to full in the same movement that takes it to the top, and shrinks the same way. The other cards make room. Reduce Motion fades.
- Its size changes only when new data arrives or a limit passes, and never while a finger is on the screen.
- TalkBack reads the sentence, chance and amount. The graph is one description, such as "Light rain, heavy from 1 to 4 PM". Lines aren't read one by one.

## After 1.0: finer data

Kept from Dec 27 and 28, for when Meridian has finer rain that passes its tests and Marco approves. None of it goes in 1.0.

| Data | Graph covers | Start or stop, as exact as |
| --- | --- | --- |
| Steps of 5 minutes or less | Next 2 hours | "in 45 min" |
| Steps of 6 to 30 minutes | Next 2 hours | "around 3:15 PM", on the step's own time |

- **Only data in steps of 5 minutes or less may count minutes.** The countdown in [COPY.md](COPY.md), which is after 1.0 too, follows this.
- Hourly data cut into quarters is still hourly.
- **Rain rule for these steps (proposed):** one step of at least 0.1 mm/h, and at least 40% chance when the source gives one.
- **Meridian's estimates** go through the same table, by how fine a step Meridian can stand behind. **Open:** how the card says it's an estimate. Decide it before the first one ships.
- Radar for rain that's falling now is only an idea. It isn't tested or approved.

## Other docs to change with this

- **COPY.md:** "Rain in {minutes} min" waits for finer data.

## Done when

- Fixtures cover dry, rain at 10 PM seen in the morning, raining and stopping, steady rain, heavy later, snow, rain at 3 AM and no rain data.
- Rain starting in 60 minutes gives the full card and in 61 doesn't. Now is also tested inside a wet hour.
- The card and the advice give the same hours for each row in [Words](#words-2027-01-01).
- Rain now under a dry forecast gives the card with no end time and no graph.
- No sentence contains minutes from now.
- Changing how the lines are smoothed changes no sentence and nothing TalkBack reads.
- Each matches the look above on the Pixel 7, on a light and a dark sky.

## Sources

Meridian's `PLAN.md` and `docs/ENGINE_SPEC.md` (next-hour rain), Marco's messages and Google weather picture of Dec 27, his pick of Dec 28, his Nov 18 and 19 decisions in the original's `docs/PLAN.md` (branch `material-symbols`, docs only), and the American Meteorological Society's [rain intensity limits](https://glossary.ametsoc.org/w/index.php?curid=4721).
