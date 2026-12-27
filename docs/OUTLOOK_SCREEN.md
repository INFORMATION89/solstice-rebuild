# Outlook screen

Status: draft for Marco, 2026-12-27. [Outlook](OUTLOOK.md) owns what this page says and when. This page owns how it looks and moves. Outlook was waiting for Marco's visual references, so this is a first proposal, built from decisions he made for the other pages. Lines marked proposed or open wait for him. Nothing here is built.

Outlook is the days ahead as one vertical line you read downward. Quiet days stay small. The days that need you stand out.

Pictures: [Outlook in light and dark mode](references/outlook.jpg) and [two ways to use color](references/options/outlook-color-option.jpg). The weather and sentences in them are samples.

## Don't regress

- One line joins everything, from the hours after Forecast to day 10.
- Never repeat a fact in two cards. A day card gives its condition in a word or two and its temperatures. The event says what that word can't: when, how much, how long or what to do.
- A quiet week stays quiet. No event is made up to fill the page.
- Advice leads with what to do, then why and when.
- Each day keeps its temperature pill, on one scale for all 10 days, as in the original week view.
- No activity picks, calendar or evening sky cards in 1.0.

## The page

| Part | Value | Where it comes from |
| --- | --- | --- |
| Page | Theme `surface` | Same as [Places](PLACES_AND_SEARCH.md) |
| Title | "Outlook", `headlineLarge`, 72 dp row | Same |
| Under it | The place and how far it goes, `bodyMedium` | Proposed. Says which place without opening Forecast |
| Line | 2 dp, `outlineVariant`, through the center of the circles | Material |
| Circle | 40 dp, that day's sky and its icon at 20 dp | Material list avatar, [17 skies](BACKGROUND.md) |
| Small dot | 8 dp, where an event card joins the line | Proposed |
| Cards | From 8 dp after the circles to 16 dp from the edge, 8 dp apart, 28 dp corners | Glass and cards |

- The line breaks around each circle and dot, so they look threaded on it.
- It fades out under the toolbar and ends at day 10 with the time of the last update.
- While the title shows, the toolbar's tab is only an icon.

## Cards

### Later tonight, or Later today

The hours between Forecast's 6 and the next day, in one sentence. When fewer than 3 hours are left, skip it, because the sentence would repeat Forecast (proposed).

### A day

| Part | Value |
| --- | --- |
| Day and date | `titleMedium` |
| Condition | `bodyMedium`, `onSurfaceVariant` |
| Low | `bodyMedium`, left of the pill |
| Pill | 88 by 8 dp, fully round, on a track of `onSurface` at 12% |
| High | `titleMedium`, at the end |
| Advice | One line under it, only when it helps |

- The track runs from the lowest low to the highest high of the 10 days, so a cold day sits to the left and a warm one to the right.
- The pill goes from Pale King's Blue to Apricot Orange along the track. They're the same two colors as the sun path. The numbers say the same thing, so color is never the only sign.
- 72 dp tall, or 100 with advice. The text sets the height.

### An event

Storms, heavy rain, heat, cold snaps, big temperature changes and clearing skies.

- It comes right after its day. An event that lasts several days comes after the first and says when it ends.
- It fills with that weather's sky, uses its text color at full strength, and passes 4.5:1.
- A title says what and which day. Then when and how much, what to do, and how sure it is when Meridian says so.
- An official warning shows here too, with its own look. The alerts doc owns that.
- At most one event for each day. If two apply, show the one that matters more and mention the other in its sentence (proposed).

**Open: how much color.**

1. **Only where something happens (recommended):** days are plain, with their sky in the circle, and events fill with color. You find the rainy Monday without reading.
2. **Every day in its own sky:** matches the Places cards and is livelier, but a storm looks like any other day and ten skies compete.

## What you can do

| Action | Result |
| --- | --- |
| Tap a day | Its sheet: the day's hours, rain, wind and sun times. The next day opens with a swipe inside it (proposed) |
| Tap an event | The sheet for that weather, at that day |
| Tap "Outlook" in the toolbar | Back to the top |
| Pull down | Refreshes, as on Forecast |

Sheets here follow [Sheets](SHEETS_AND_MOON.md), with theme glass, because this page has no sky.

## Preparation time

- Advice sits on the day it's for. When that day's preparation time is near, its card moves up a level: the advice becomes the title and the day goes under it (proposed).
- When Solstice learned the time, the sheet says so in one line, with a way to correct it.

## Movement

- Cards come in along the line, top to bottom, only the first time the page opens.
- When a new forecast changes the order, cards slide to their new place and the line stretches with them. Nothing moves while a finger is on the screen.
- A day's circle grows into the sheet's header when it opens.
- Springs come from the shared [motion tokens](LOOK_AND_FEEL.md). **Reduce Motion:** no entrance, and cards fade to their new place.

## States

| State | What shows |
| --- | --- |
| Loading | The line with ten empty day cards, no made-up values |
| Offline or old data | The days still ahead, and the time of the data under the title |
| Fewer than 10 days | The line ends where the data ends, and the subtitle gives the real number |
| A day with missing parts | What there is. No pill without both temperatures |
| A quiet week | Days only |

## Accessibility

- The line and circles are decoration. TalkBack reads each card as one item: "Tuesday 29, rain, low 12, high 17".
- Days and events are headings, so you can jump between them.
- At 200% text the temperatures go under the condition and the pill takes the full width.
- Right to left, the line moves to the right edge and the pill's scale flips.

## Build

1. Day cards with the pill, for 10 days. Then the Outlook tab joins the toolbar.
2. The line and circles, and Later tonight.
3. Event cards, once their rules are agreed.
4. Advice, first at a time the person sets, then learned.
5. Day sheets.

Still to agree before step 3, in OUTLOOK.md: what counts as a big temperature change, heat or a cold snap in each place.

## Done when

- It matches the pictures on the Pixel 7, in light and dark mode.
- Fixtures cover a quiet week, a storm, two events on one day, a heat wave across days, below zero, 5 days only, and a forecast that reverses.
- No fact shows up in two cards in any of them.
- TalkBack, 200% text, right to left and Reduce Motion pass.

## Sources

Decisions of Nov 23 and 25 and Dec 21 in OUTLOOK.md and RELEASE.md. Marco's old week screenshot, for the temperature pills. Sizes from Material 3.
