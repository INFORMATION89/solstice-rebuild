# Sheets and the moon

Status: **Marco passed the moon sheet on 2027-01-01** ([D-059](DECISIONS.md)). Everything else here is pending since 2026-12-28, and **UV isn't designed yet**. What sheets do comes from [Forecast](FORECAST.md#sheets-2026-11-22-refined-2026-11-23). This page owns how they look and move. Lines marked proposed or open wait for him, on the moon sheet too. Nothing here is built.

A sheet is what a card says next. It grows out of the card, answers first and explains if you pull it up. The moon has its own sheet, black, with a dial for the date.

Pictures: [the moon sheet](references/moon.jpg), [all of it, scrolled](references/moon-scrolled.jpg), and [the sun sheet at both heights](references/sheets.jpg), still a proposal. The moon's light, tilt, times and dates are real for Tijuana on Jan 1, 2027, at 4 AM. Its surface is a drawing, and the clouds and the sun sheet's weather are samples.

## Don't regress

- A sheet grows out of what was tapped and closes back into it.
- The answer comes first, then a timeline, then what to do. Explanations only at the large height.
- One sheet at a time, never one on top of another.
- ✕ at the end of the header. Back and a pull down close it too.
- The moon sheet is plain black from edge to edge, with no stars and no sky color. The moon is the only bright thing on it.
- The moon moves with the dial, and the dial has visible ends.

## Every sheet

| Part | Value | Where it comes from |
| --- | --- | --- |
| Glass | The page's sky, blurred 24 dp, with its Base at 75% | [Toolbar](TOOLBAR.md): 75% stays readable even without blur |
| Outline | White, as on [glass cards](GLASS_AND_CARDS.md) | Same |
| Top corners | 28 dp | Material |
| Behind it | Darkened 32%, and the page steps back | Material scrim, decided Nov 22 |
| Grabber | 32 by 4 dp, 16 dp from the top | Material |
| Header | `headlineSmall` at weight 500, and a 48 dp ✕ | Material, Android touch size |
| Cards inside | The same glass card, 16 dp at the sides, 8 dp apart | Glass and cards |
| Medium | As tall as its content, up to half the screen | Material's half height |
| Large | Up to the status bar, then it scrolls | Decided |

- A sheet follows the sky, like everything on Forecast. Secondary text at 75% is at least 5.3:1 on all 17 skies.
- **Order:** the answer as the header, one line on what to do, the timeline, then at the large height the details, a short explanation with Read more, and where it comes from.
- **A grabber means two heights.** Tapping it switches between them, and TalkBack has the same action. A sheet with one height has no grabber, only ✕. This settles LOOK_AND_FEEL.md's open item on handles (proposed).
- How far the page steps back is set on the Pixel 7. If it drops frames, keep the darkening alone.
- Timelines look like the [rain graph](RAIN_CARD.md#graph): thin pills, level names on the left, one line per level. Bars use the sky's text color at 60%, and now is at full strength. That's at least 4:1.

The moon sheet is the exception to the glass and the page's sky: [it's black](#moon-sheet).

On Places and Outlook, sheets use the theme glass from [Toolbar](TOOLBAR.md).

[Forecast's table](FORECAST.md#sheets-2026-11-22-refined-2026-11-23) lists what each sheet holds. This layout fits all of them, so each one still needs only its words and data confirmed.

## Sun sheet

**Pending (Marco, 2026-12-28).** Everything below is a proposal, UV included.

- Opens from the sun path and from the UV card. UV comes first.
- **Medium:** the index and its level, what to do, and UV through the day.
- **Large adds:** sunrise, sunset, daylight, golden hour, the explanation and the source.
- Levels are the WHO's: low under 3, moderate 3 to 5, high 6 to 7, very high from 8.
- From 8 up the level turns red, always with its word. The alerts doc sets that red on every sky.

### Sun and moon in one sheet

**A switch at the top goes between Sun and Moon (Marco, 2026-12-29).** The sheet opens on whichever is up: Sun by day, Moon at night. It replaces the Moon tonight row of Dec 27, which the sun sheet's picture still shows. The hero gets no extra button.

- The switch is Material's connected buttons, two halves of the same width, under the ✕ (proposed).
- From the UV card it always opens on Sun.
- The moon sheet keeps 48 dp free for the switch, with 24 dp above and below.
- **Open:** Sun has two heights and Moon has one, full screen. What happens to the height when you switch needs an answer before the switch is drawn.

## Moon sheet

**Passed (Marco, 2027-01-01).** One height, full screen under the status bar, with ✕ and no grabber. It scrolls. From the top: the phase, the date, room for the switch, the moon, the dial and six cards.

| Part | Value | Where it comes from |
| --- | --- | --- |
| Background | `#000000`, by day too | Marco: "a special exception". The same black as [plain pages](DESIGN.md#shared-by-every-page) in dark mode |
| Edge of the sheet | 1 dp, white at 25% | The outline of [glass cards](GLASS_AND_CARDS.md#the-glass) on dark skies. It shows the edge on Storm night too, whose top is black |
| Phase | `headlineSmall`, weight 500 | A sheet's title, in the [shared sizes](DESIGN.md#shared-by-every-page) |
| Date | 16 over 24 sp, 4 dp under the phase | Shared sizes |
| Moon | Three quarters of the sheet's width, lit and tilted as in the sky right now | Tilt decided Nov 21. The size follows the skies' [rule of quarters](BACKGROUND.md#where-the-values-come-from) |
| Dark side | Faint, never pure black. Brightest at new moon, gone at full, like the light the real one gets from Earth | How strong is by eye. Tune on the phone (proposed) |
| Between the moon, the dial and the first card | 24 dp | Shared spacing, between sections |

He compared [plain black and black with glass](references/options/moon-black-or-glass.jpg) and chose glass. He turned down the original moon card's three sentences and its colors on 2026-12-28.

### Dial

- Seven days fit the width, so a day is a seventh of it. Each day has a tall tick, 2 by 16 dp, and every 6 hours a small one, 1 by 8 dp.
- Day names above the tall ticks, `labelLarge`, and "Today" for today. The phase's icon, 16 dp like [Forecast's marker](FORECAST_SCREEN.md#sun-and-moon-path), goes over days when a main phase begins.
- **The center mark is white and stays put, 4 by 32 dp,** the size of Material's grabber. The days move under it.
- **"Today" is pale blue** (Pale King's Blue `#A7D4E4`, the night color of Forecast's path). On the cards, that blue marks today or now as well. Nothing else uses it.
- Names fade toward the edges: 100, 85, 70 and 55%. The faintest is 6.2:1 on black.
- Marco's reference is Apple's timer dial. Apple Weather's moon page also has a week ruler with a blue mark, so never make the center mark blue.
- Once today is out of view, an arrow at the edge points to it. Tapping the arrow comes back to today ([D-061](DECISIONS.md)).
- It goes one month each way (D-061), which covers a full round of phases. The ends stretch and spring back.
- It rests on days. Phase and light follow it live. Other dates keep today's tilt, and the cards go straight to the day where a flick lands (D-061).
- It vibrates (Marco, 2027-01-01): one light tick per day, never a buzz. [The details](SLICE_08.md#what-you-feel) are tuned on his phone. The original ticked every 6 hours and bumped every day.

### Cards

Six [glass cards](GLASS_AND_CARDS.md#the-glass), chosen by Marco from [eleven](references/options/moon-cards-1.jpg) [ideas](references/options/moon-cards-2.jpg): numbers 2, 3, 6, 7, 9 and 10. Same corners, padding, gaps and outline as every card. On black there's nothing to blur, so the tint is 30% of Clear night's Base over black, `#0C0A14`. Its secondary text is at least 13.9:1. The words are in [Text in the app](COPY.md#moon-sheet).

| Card | Shows | Drawn as |
| --- | --- | --- |
| Clouds | When the moon is easiest to see | A strip from moonrise to sunrise, 36 dp tall. Clouds cover it hour by hour, and the moon sits in the clearest part |
| Path | Where to look, and when the moon rises and sets | The moon's real height and direction, both to the same scale, over a horizon from east to west. The part already gone is pale blue and 3 dp, the rest white at 70% and 2 dp, as on Forecast's path |
| Light | How much is lit, and how fast that changes | A flat moon, tilted like the big one. Each shade is the part that goes dark by the next day, in four steps |
| Moonlight | How bright the night will be | 100 dots. The lit ones are the share of a full moon's light |
| 30 nights | The next phases | A ring of small moons, one per night, clockwise from today at the top. The next main phase is in the middle and the three after it are beside the ring |
| Light per night | How the light grows and fades over the month | One bar per night, 4 dp wide. Today is pale blue and the full moon is white |

- In that order, each full width, except Light and Moonlight, which share a row.
- The strip and the path need a place. Without coordinates, those two cards aren't there.
- The app has hourly clouds for 10 days. On a date past that, or with no weather, the Clouds card isn't there.
- The forecast only has the sky's total cloud. Thin, high clouds may not hide the moon, so the title says "easiest to see" and never promises.
- Moonlight isn't the lit share: at 33% lit, the moon gives 4% of a full moon's light. The card leaves out clouds and how high the moon is.
- Open, with no words or drawing yet: the path of a moon that isn't up, a cloudy night, a growing moon and a night with a lot of moonlight.

### Where the data comes from

| Data | Source | In the app today |
| --- | --- | --- |
| Phase | Worked out on the phone from the date | Yes |
| Share lit on any day, position, rise, set and tilt | The same, with the place's coordinates | Not yet |
| Moonlight | From the phase, with the formula of Krisciunas and Schaefer (1991) | Not yet |
| Hourly clouds | Meridian v0.1.0-alpha.2 | It arrives, and Solstice drops it |
| The moon's face | NASA's map, below | Not yet |

Nothing here needs a new service.

### The moon's picture

Nothing from the original can be reused. Use NASA's CGI Moon Kit, a map of the moon made from its Lunar Reconnaissance Orbiter. Shade it from the sun's real angle, on the phone. On Android 13 and up a shader draws it. Below that, use a flat picture with the shadow drawn on top. NASA's guidelines say its pictures generally have no copyright in the United States, ask for credit, and bar its logos and any hint that it endorses the app. The kit asks for "NASA's Scientific Visualization Studio". Record the file and credit in the PR, and show the credit in the app's licenses.

## Movement

| What | How |
| --- | --- |
| Opening | The card or pill becomes the sheet: one piece of glass that grows, no fade between two |
| Dragging | Follows the finger. Past the top it stretches, and letting go settles on the nearest height in the direction of the throw |
| Catching it | Touch it while it moves and it stops there |
| Sun to moon, with the switch | The glass darkens to black, and the small moon grows into the big one |
| Phase changes | The words cross over without moving anything else |

- Springs come from the shared [motion tokens](LOOK_AND_FEEL.md). **Reduce Motion:** the sheet fades in place, the page doesn't step back, and the moon steps a day at a time.

## States

| State | What shows |
| --- | --- |
| No data for the timeline | The answer and one line saying the rest is missing. No empty graph |
| Old data | The time of the data, under the header |
| Moon with no weather | Everything but the Clouds card. The moon is worked out on the phone |
| The moon doesn't rise or set that day | The path's card says so, instead of a time (words open) |

## Accessibility

- Focus goes to the header, and back to the card that opened it.
- The dial is one control. Swiping up or down with TalkBack moves a day, and it reads the date, phase and light.
- A timeline is read as one sentence, with its peak and when.
- At 200% text, Light and Moonlight stack, every other day on the dial loses its name, and medium grows past half if it has to (proposed).
- Each moon card is read as one sentence: its title and its values. The drawings aren't read on their own.

## Build

1. One sheet with two heights and the header, on the UV card.
2. The timeline, shared with the rain card.
3. The sun sheet, then the others as their words are confirmed.
4. Moon times and phases, tested against published ones. Then the black sheet with a flat moon and the cards that need no weather.
5. The dial, then the shaded moon.
6. The Clouds card, once Solstice keeps Meridian's hourly clouds.

How the moon sheet works and its own steps, in place of 4 to 6, are in [Slice 08](SLICE_08.md), which Marco approved on 2027-01-01. Building waits for his word.

Start from Material's bottom sheet and check that its two heights, its drag and the growing out of a card can work together. Write our own only for the part that can't.

## Other docs to change with this

- **LOOK_AND_FEEL.md:** the glass row for sheets, and the handles row.

## Done when

- It matches the picture on the Pixel 7, on a light and a dark sky.
- Moon fixtures cover every phase, both hemispheres, a day with no moonrise and a place far north.
- Phase and times match published tables for three places: rise and set to 2 minutes, light to 1%, since the tables round to 1.
- Opening, catching, closing with back and cancelling back never leave a stray sheet.
- TalkBack, 200% text, right to left and Reduce Motion pass. It has been seen on Android 10, 12, 13 and current.

## Sources

Decisions of Nov 21, 22 and 23 and Dec 17 in FORECAST.md, LOOK_AND_FEEL.md and the original's docs (docs only). Sizes from Material 3. NASA's [CGI Moon Kit](https://svs.gsfc.nasa.gov/4720) and [media guidelines](https://www.nasa.gov/nasa-brand-center/images-and-media/). UV levels from the WHO, as in COPY.md. The moon's times in the picture come from the ephem library, and [the script that draws it](references/source/moon/moon.py) is here too. Moonlight: K. Krisciunas and B. E. Schaefer, "A model of the brightness of moonlight", PASP 103, 1033 (1991). How other apps show the moon, seen in screenshots only: Apple Weather, Samsung Weather, Moonlitt and MOON.
