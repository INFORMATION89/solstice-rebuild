# Sheets and the moon

Status: pending, 2026-12-28. What sheets do comes from [Forecast](FORECAST.md#sheets-2026-11-22-refined-2026-11-23). **UV isn't designed yet, and neither is the moon.** Of the moon, only two things are worth keeping: [the way it's drawn and the dial](#what-stays-from-the-original-moon-card). This page owns how both look and move. Lines marked proposed or open wait for him. Nothing here is built.

A sheet is what a card says next. It grows out of the card, answers first and explains if you pull it up. The moon has its own sheet, a night sky with a dial for the date.

Picture: [the sun sheet at both heights, and the moon](references/sheets-and-moon.jpg). Its weather is sample data. The moon's phase, times and dates are real for Tijuana on Dec 26, 2026, and its surface is a drawing.

## Don't regress

- A sheet grows out of what was tapped and closes back into it.
- The answer comes first, then a timeline, then what to do. Explanations only at the large height.
- One sheet at a time, never one on top of another.
- ✕ at the end of the header. Back and a pull down close it too.
- The moon sheet is the whole night sky with stars, not a sky in a box.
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

**A switch at the top goes between Sun and Moon (Marco, 2026-12-29).** The sheet opens on whichever is up: Sun by day, Moon at night. It replaces the Moon tonight row of Dec 27, which the picture still shows. The hero gets no extra button.

- The switch is Material's connected buttons, two halves of the same width, under the ✕ (proposed).
- From the UV card it always opens on Sun.
- **Open:** Sun has two heights and Moon has one, full screen. What happens to the height when you switch needs an answer before this is drawn.

## Moon sheet

**Pending (Marco, 2026-12-28).** He didn't design the original moon card's text or colors. An agent chose them without asking him.

### What stays from the original moon card

| Part | State |
| --- | --- |
| The real moon: NASA's map on a sphere, lit from the sun's real angle and tilted as in the sky | Keep the idea. Needs work |
| The dial that turns the date | Keep the idea. Needs work |
| Three sentences: how lit, when it rises and sets, when it's full | Turned down |
| The colors | Turned down |

Both parts are rewritten here, since no code comes from the original. What needs work on each, what the sheet says and its colors are open. Ask Marco before drawing them. The rest of this section, its picture included, is an earlier proposal he hasn't passed. Don't build from it.

One height, full screen under the status bar, ✕ and no grabber.

| Part | Value | Where it comes from |
| --- | --- | --- |
| Sky | [Clear night](BACKGROUND.md) with stars, by day too | Nov 21. By day is proposed |
| Header | The phase, `headlineSmall` at weight 500 | Nov 21 |
| Date | `bodyLarge`, under it | Same |
| Tonight | One line, `bodyMedium`: can you see the moon tonight? | Nov 22 |
| Moon | Half the sheet's width, lit side and tilt as in the real sky | Tilt decided Nov 21. The size is proposed |
| Dial | A week across the width | Below |
| Three cards | How lit and growing or shrinking. Rises and sets. Next full moon and distance | Nov 22 |
| Next phases | Four, with their dates | Forecast's table |

- Text on this sky passes 4.5:1, and the cards add their glass.
- The tonight line uses the moon's times and the night's clouds. Turn the dial away from today and it goes, but its space stays, so nothing jumps under the finger.
- The sheet never says "it" for the moon.

### Dial

- Seven days fit the width, so a day is a seventh of it. A small tick every 6 hours, a tall one each day.
- Day names above the tall ticks, "Today" for today, and the phase's icon on days when a main phase begins.
- The center mark stays put (its color is open), and the days move under it. Today keeps its own mark, with an arrow at the edge once it's out of view. Tapping the arrow comes back (proposed as the Today control).
- Names fade toward the edges, like Apple's timer dial, which Marco used as the reference. Never copy its look exactly.
- It goes one month each way (proposed), which covers a full round of phases. The ends stretch and spring back.
- Phase, light, tilt and all three cards follow the dial live.
- The original ticked every 6 hours and bumped every day. Those vibrations need Marco's yes here.

### The moon's picture

Nothing from the original can be reused. Use NASA's CGI Moon Kit, a map of the moon made from its Lunar Reconnaissance Orbiter. Shade it from the sun's real angle, on the phone. On Android 13 and up a shader draws it. Below that, use a flat picture with the shadow drawn on top. NASA's guidelines say its pictures generally have no copyright in the United States, ask for credit, and bar its logos and any hint that it endorses the app. The kit asks for "NASA's Scientific Visualization Studio". Record the file and credit in the PR, and show the credit in the app's licenses.

## Movement

| What | How |
| --- | --- |
| Opening | The card or pill becomes the sheet: one piece of glass that grows, no fade between two |
| Dragging | Follows the finger. Past the top it stretches, and letting go settles on the nearest height in the direction of the throw |
| Catching it | Touch it while it moves and it stops there |
| Sun to moon, with the switch | The glass clears into the night sky, and the small moon grows into the big one |
| Phase changes | The words cross over without moving anything else |

- Springs come from the shared [motion tokens](LOOK_AND_FEEL.md). **Reduce Motion:** the sheet fades in place, the page doesn't step back, and the moon steps a day at a time.

## States

| State | What shows |
| --- | --- |
| No data for the timeline | The answer and one line saying the rest is missing. No empty graph |
| Old data | The time of the data, under the header |
| Moon with no weather | Everything but the tonight line. The moon is worked out on the phone |
| The moon doesn't rise or set that day | The card says so, instead of a time |

## Accessibility

- Focus goes to the header, and back to the card that opened it.
- The dial is one control. Swiping up or down with TalkBack moves a day, and it reads the date, phase and light.
- A timeline is read as one sentence, with its peak and when.
- At 200% text the three moon cards stack, and medium grows past half if it has to.

## Build

1. One sheet with two heights and the header, on the UV card.
2. The timeline, shared with the rain card.
3. The sun sheet, then the others as their words are confirmed.
4. Moon times and phases, tested against published ones. Then the sheet with a flat moon.
5. The dial, then the shaded moon.

Start from Material's bottom sheet and check that its two heights, its drag and the growing out of a card can work together. Write our own only for the part that can't.

## Other docs to change with this

- **LOOK_AND_FEEL.md:** the glass row for sheets, and the handles row.
- **FORECAST.md:** next phases in the moon sheet with one height.

## Done when

- It matches the picture on the Pixel 7, on a light and a dark sky.
- Moon fixtures cover every phase, both hemispheres, a day with no moonrise and a place far north.
- Phase and times match published tables for three places: rise and set to 2 minutes, light to 1%, since the tables round to 1.
- Opening, catching, closing with back and cancelling back never leave a stray sheet.
- TalkBack, 200% text, right to left and Reduce Motion pass. It has been seen on Android 10, 12, 13 and current.

## Sources

Decisions of Nov 21, 22 and 23 and Dec 17 in FORECAST.md, LOOK_AND_FEEL.md and the original's docs (docs only). Sizes from Material 3. NASA's [CGI Moon Kit](https://svs.gsfc.nasa.gov/4720) and [media guidelines](https://www.nasa.gov/nasa-brand-center/images-and-media/). UV levels from the WHO, as in COPY.md. The picture's moon times come from the ephem library.
