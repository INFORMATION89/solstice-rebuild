# Outlook screen

Status: 2026-12-27, second version. **The layout is the base. Color is still open:** Marco wants room to bring more of it in, see [Open: color](#open-color). [Outlook](OUTLOOK.md) owns what this page says and when. This page owns how it looks and moves. Lines marked proposed wait for him. Nothing here is built.

Marco's words on the first version: "more plain. No circles with color. More plain cards inspired by weather timeline LAYOUT. More restrained color + don't repeat icons". And: "Don't copy design, work with that style of layout but with the design of Solstice".

Outlook is the days ahead as one column you read downward. Cards say what each day is like. The plain text between them says what changes on the way.

Picture: [Outlook in light and dark mode](references/outlook.jpg). The weather and sentences in it are samples.

## Don't regress

- Plain cards. No colored circles.
- Until Marco settles the color, one tint at most: only a day with a serious event gets it. Don't add more on your own.
- An icon shows once for each stretch of the same weather, never on every day.
- Cards and open text take turns, joined by one line, from the hours after Forecast to day 10.
- Never repeat a fact. A card gives the condition in a word or two and the temperatures. The text above it says what that can't: when, how much or what to do.
- A quiet week stays quiet. No change is made up to fill the page.
- Each day keeps its temperature pill, on one scale for all 10 days.
- No activity picks or evening sky cards in 1.0. Calendar advice is in 1.0 (2026-12-27).

## From Weather Timeline, and what stays ours

| The idea we use | How Solstice does it |
| --- | --- |
| Full-width cards in one stack | Material theme cards with 28 dp corners, like the other pages |
| Text straight on the page between cards | The change that comes next, or advice |
| Cards joined on the left | A thin 2 dp line, not its thick black and white links |
| Days with the same weather sit together | One card, one icon, a row for each day |
| A color for every kind of weather | Not used for now. Theme colors, one tint. [Color is open](#open-color) |

Use the layout as an idea only. Don't copy its colors, icons, links or wording.

## The page

| Part | Value | Where it comes from |
| --- | --- | --- |
| Page | Theme `surface` | Same as [Places](PLACES_AND_SEARCH.md) |
| Title | "Outlook", `headlineLarge`, 72 dp row | Same |
| Under it | The place and how far it goes, `bodyMedium` | Proposed. Says which place without opening Forecast |
| Cards | `surfaceContainer`, 1 dp `outlineVariant` outline, 28 dp corners, 16 dp from the edges | [Glass and cards](GLASS_AND_CARDS.md) |
| Tinted card | `secondaryContainer` | The toolbar's selected tab, so the page has one accent |
| Icons | 24 dp, `onSurface`, 16 dp inside the card | Material list icon |
| Text | Starts 72 dp from the screen edge, in cards and between them | Card edge 16, inset 16, icon 24, space 16 |
| Line | 2 dp, `outlineVariant`, under the center of the icons | Material |

- The line runs from the bottom of one card to the top of the next, never behind a card.
- With nothing to say between two cards, the line is 16 dp long.
- It fades out under the toolbar and ends at day 10 with the time of the last update.
- While the title shows, the toolbar's tab is only an icon.

## Cards

### Later tonight, or Later today

The hours between Forecast's 6 and the next day, in one sentence. When fewer than 3 hours are left, skip it, because the sentence would repeat Forecast (proposed).

### Days

| Part | Value |
| --- | --- |
| Day and date | `titleMedium` |
| Condition | `bodyMedium`, `onSurfaceVariant` |
| Low | `bodyMedium`, left of the pill |
| Pill | 88 by 8 dp, fully round, `outline`, on a track of `onSurface` at 12% |
| High | `titleMedium`, at the end |

- One day is 72 dp tall. The text sets the height.
- Days in a row with the same condition share a card. The first has the icon and condition. Each day after it adds a 48 dp row with its name and temperatures.
- The track runs from the lowest low to the highest high of the 10 days, so a cold day sits to the left and a warm one to the right.
- The pill is one plain color. The numbers carry the meaning.
- On a tinted card the pill is `onSurfaceVariant`, because `outline` falls under 3:1 there in dark mode.

### A serious day

Storms, heavy rain, dangerous heat and cold snaps tint the day's card. A clearing sky or a milder change only gets text. A tinted day never shares a card, even when the next day has the same condition. An official warning has its own look, which the alerts doc owns.

## Open: color

Marco, 2026-12-27: "leave outlook design open for more incorporation of color". The plain version is where to start, not the final look. Nothing is picked yet.

Already turned down: colored circles, and cards filled with a sky, on every day or only on events. More color has to stay restrained.

**Direction (Marco, 2026-12-27):** the condition tints the card, and the card stays glass with no grain. He wants to settle how Outlook works before anything is drawn: action first, data second. See [Recommendations](RECOMMENDATIONS.md). The layout above gets redrawn after that, so don't build it yet.

Ideas from before that direction:

- The temperature pills, from cold to warm, in the sun path's two colors.
- The icons, in a color from that weather's sky.
- The joining line, shifting with the weather it passes.
- A quieter tint for each kind of serious weather instead of one blue.

Whatever is chosen takes its colors from the [17 skies](BACKGROUND.md) or the theme, keeps text at 4.5:1, and never makes color the only sign. Show him a picture before building it.

## Text between cards

- It sits right before the day it leads to.
- A title in `titleMedium`, then one or two lines in `bodyMedium`: when, how much, what to do, and how sure it is when Meridian says so.
- No card, icon or color. 16 dp from the card above, 12 dp to the one below.
- Advice leads with what to do: "Take a jacket before 9 AM".
- One for each day at most. If two apply, show the one that matters more and mention the other in its sentence (proposed).
- Tap area is the full width and at least 48 dp tall.

## What you can do

| Action | Result |
| --- | --- |
| Tap a day | Its sheet: the day's hours, rain, wind and sun times. The next day opens with a swipe inside it (proposed) |
| Tap the text between cards | The sheet for that weather, at that day |
| Tap "Outlook" in the toolbar | Back to the top |
| Pull down | Refreshes, as on Forecast |

Sheets here follow [Sheets](SHEETS_AND_MOON.md), with theme glass, because this page has no sky.

## Preparation time

- Advice sits on the day it's for. When its preparation time is near, the advice goes to the top of the page, right under the title (proposed).
- When Solstice learned the time, the sheet says so in one line, with a way to correct it.

## Movement

- Cards come in along the line, top to bottom, only the first time the page opens.
- When a new forecast changes the order, cards slide to their new place and the line stretches with them. Nothing moves while a finger is on the screen.
- A day's card grows into its sheet when it opens.
- Springs come from the shared [motion tokens](LOOK_AND_FEEL.md). **Reduce Motion:** no entrance, and cards fade to their new place.

## States

| State | What shows |
| --- | --- |
| Loading | Empty day cards joined by the line, no made-up values |
| Offline or old data | The days still ahead, and the time of the data under the title |
| Fewer than 10 days | The line ends where the data ends, and the subtitle gives the real number |
| A day with missing parts | What there is. No pill without both temperatures |
| A quiet week | Days only |

## Accessibility

- The line and icons are decoration. TalkBack reads each card as one item: "Monday 28, rain, low 13, high 18".
- Days and the titles between them are headings, so you can jump between them.
- At 200% text the temperatures go under the condition and the pill takes the full width.
- Right to left, the line moves to the right edge and the pill's scale flips.

## Build

1. Day cards with the pill, for 10 days. Then the Outlook tab joins the toolbar.
2. Days grouped by weather, the line, and Later tonight.
3. The text between cards and the serious tint, once their rules are agreed.
4. Advice, first at a time the person sets, then learned.
5. Day sheets.

Still to agree before step 3, in OUTLOOK.md: what counts as a big temperature change, heat or a cold snap in each place.

## Done when

- It matches the pictures on the Pixel 7, in light and dark mode.
- Fixtures cover a quiet week, a storm, two events on one day, a heat wave across days, below zero, 5 days only, and a forecast that reverses.
- No fact shows up twice, and no icon repeats inside a stretch of the same weather, in any of them.
- TalkBack, 200% text, right to left and Reduce Motion pass.

## Sources

Decisions of Nov 23 and 25 and Dec 21 in OUTLOOK.md and RELEASE.md. Marco's old week screenshot, for the temperature pills. His notes on the first version, and the Weather Timeline screenshot he sent for the layout. Sizes and colors from Material 3.
