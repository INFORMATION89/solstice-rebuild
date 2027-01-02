# Outlook screen

Status: fifth version, 2026-12-31. **Marco approved the soft sky, one color a card, the rings and joined days from a drawing ("Build it").** They're on `claude/outlook-glass`, seen on the Pixel 7 in light and dark mode. Marco has not judged them there. The pictures below still show the fourth version. What follows is its history. **Marco passed the light and dark design on 2026-12-29 and the quiet week and calendar on 2026-12-30.** Every Outlook picture is passed. He picked the layout ("A: line, then the week") and the card colors ("A, soft areas") on Dec 27, and asked for fixes on Dec 28. On Dec 29 he settled some wording and the storm icon, and the light and dark mockups were updated. On Dec 30 he changed the quiet week line and the calendar line above the week, and those mockups were updated. The same day he approved the four choices still marked proposed: days 8 to 10, the day sheets, the gap between two cards and the week as rows. He also decided that Outlook only names hours when something is happening. The week card and the tab are on `claude/outlook` ([Slice 03](SLICE_03.md)). [Outlook](OUTLOOK.md) owns what the page is for and [Recommendations](RECOMMENDATIONS.md) owns which advice shows. This page owns how it looks and moves.

Outlook tells you what to do about the days ahead, then shows the week. A line beside the text leads from one card to the next. The week's temperatures close it.

Pictures: [Outlook in light and dark mode](references/outlook.jpg), [a quiet week and advice from the calendar](references/outlook-states.jpg), and [the card colors for every weather](references/outlook-card-colors.jpg). The weather and sentences in them are samples.

## Don't regress

- Action first, data second. A card's title says what to do.
- The line stays between the cards and ends in a ring set into each card's edge (Marco, 2026-12-31). It never runs through a card.
- A card only for a day that needs something. The pills cover the rest.
- Forecast's sky, faded into white in light mode and black in dark mode, see [The sky](#the-sky). No stars, no grain.
- The line is quieter than the advice. It was 4 dp in full ink, and it was the first thing you saw.
- The weather tints the card with one color, as on alerts, see [Card colors](#card-colors). No colored circles.
- Never a straight fade, corner to corner or top to bottom, and never violet into blue. Marco turned both down for looking like AI design.
- A card's icon is what to take, wear or do, never the weather.
- Weather icons show under the pills, once for each stretch of the same weather, and on the line. Never on a card.
- The pills stand upright and go from orange to blue.
- Bold is only for a day with serious weather: its title, and its high and name in the week. Numbers in a sentence are never bold.
- A quiet week stays quiet. No advice is made up to fill the page.
- No activity picks or evening sky cards in 1.0.

## What it says

The wording on the mockups, checked on 2026-12-29 against the canvas pages Outlook light, dark, quiet week and calendar. Light and dark were updated that day, and the quiet week and calendar on 2026-12-30. The canvas and the pictures say the same. Marco (2026-12-29): "right now I like what outlook would say, at least according to the mockups". He passed the light and dark design later that day. The weather in these sentences is sample data. The Spanish is in [Copy](COPY.md), approved on 2026-12-30.

| Where | What it says |
| --- | --- |
| Title | Outlook |
| Tonight, with a dinner in the calendar (no longer on a mockup) | Take a jacket to dinner. It will feel like 11° by 10 PM. |
| Tonight, with no event (Marco, 2026-12-29) | Take a jacket if you go out. It will feel like 11° by 10 PM. |
| Beside the line | Dry until Monday afternoon |
| Monday | Take an umbrella. Wear boots. Heavy rain from 2 to 7 PM, so go out before 2. 80% chance |
| Above the week (Marco, 2026-12-29) | Dry again from Tuesday. Friday may be stormy, but that could still change. |
| Quiet week (Marco, 2026-12-30) | It will stay dry all week. |
| Quiet week with a little rain (Marco, 2026-12-30) | There will be a little rain on Thursday |
| Calendar, Monday | Leave for class before 8. Rain from 8 to 9 AM. Class starts at 9. 80% chance |
| Calendar, beside the line | Dry again after 9 AM |
| Calendar, Friday | Pack a coat for London. It will feel like 4° there in the afternoon. |
| Calendar, above the week (Marco, 2026-12-30) | It will stay dry here from Tuesday. |

Outlook only names hours when something is happening, inside a card or the text beside the line. It never has a row of hours (Marco, 2026-12-30).

## Each part's job

| Part | Its job |
| --- | --- |
| Line | Time passing, from one piece of advice to the next |
| Card | A moment to do something |
| Text beside the line | The weather in between, when there's nothing to do |
| Tint | The weather at that moment |
| Week card | The data: temperatures and weather for each day |

## Where the ideas come from

| Reference | What we use | What stays theirs |
| --- | --- | --- |
| [Weather Timeline](https://www.ghacks.net/2014/09/23/weather-timeline-forecast-is-a-great-weather-app-for-android/) | A line in the icon column, cards for the key moments, and plain text beside the line | Its solid colors, the dots at the ends of its lines, its icons and wording |
| [Dark Sky](https://nightingaledvs.com/dark-sky-weather-data-viz/) | The weather is named only when it changes. All pills share one scale | Its colored bar |
| Marco's old "This week" page | Upright pills | Its bold and underlined numbers |

Use them as ideas only. Don't copy their colors, icons or text.

## The page

| Part | Value | Where it comes from |
| --- | --- | --- |
| Page | [Forecast's sky](#the-sky) faded into white `#FFFFFF` or black `#000000` | Marco, 2026-12-31 |
| Text | `#111314` on white, `#FFFFFF` on black | The two ink colors of the [skies](BACKGROUND.md) |
| Quieter text | The same ink at 85% | The same as [every card](GLASS_AND_CARDS.md#the-glass) since 2026-12-30 |
| Title | "Outlook", 32 over 40 sp, weight 700, 16 dp above the summary | The same as Places and Settings |
| Edges | 16 dp | Same as the other pages |
| Text column | 72 dp from the screen edge, in cards and beside the line | Edge 16, inset 16, icon 24, space 16 |
| Line | 2 dp, ink at 50%, under the center of the icons | [The line](#the-line) |

Letters are Google Sans Flex, like the rest of the app.

### The sky

- It's the part of the sky to the left of Forecast, made from the same colors, so it fits any screen size.
- **Strength:** 50% over the page. 25% when the sky's brightness goes against the theme's, such as a night sky in light mode, so text stays readable.
- While you swipe to Forecast, its right side gets the full color and Forecast's grain in the first tenth of the swipe, so the two pages meet as one sky.
- It doesn't move. When Forecast's real background is built, this part should come from it.
- With no sky known, the page is plain white or black.

## Advice cards

| Part | Value |
| --- | --- |
| Shape | 28 dp corners, 16 dp inside, and the outline of [every glass card](GLASS_AND_CARDS.md#the-glass) |
| Fill | Glass with one color for that weather, see [Card colors](#card-colors) |
| Icon | 24 dp, ink color, at the top left |
| When | 14 over 20 sp, weight 500, quieter text: "Tonight", "Monday" |
| What to do | 20 over 28 sp, weight 500, two lines at most |
| Why and when | 14 over 20 sp, quieter text |
| Chance, on rain advice | The same style, on its own line: "80% chance" (Marco, 2026-12-28) |

- **Glass:** the card blurs the soft sky behind it.
- **Weight 700 for the title** only on a day with heavy rain, a storm, dangerous heat or a cold snap. Everything else is 500.
- **Days in a row with rain, snow or storms share a card** (Marco, 2026-12-31): "Today and Wednesday", "Monday through Wednesday". Two days name their hours. Three or more say which part of the day, when more than half of the hours are in it. The chance is the highest, as "Up to 80% chance". A day of heavy rain gets its own bold sentence. A day with a second piece of advice keeps its own card.
- **One card for each other day.** Two pieces of advice for the same day become one: the bigger one is the title and the other opens the sentence, "Wear boots. Heavy rain from 2 to 7 PM".
- **No data row,** apart from the chance of rain. The other numbers that matter are already in the sentence. The rest is under the pills or a tap away.
- **Too far to be sure:** no card. It goes beside the line as "may", like Friday's storm in the picture.
- **An official warning** keeps its [own look](ALERTS_AND_MESSAGES.md) and comes first on the line.

### Card colors

One color for each card, mixed into the glass, like on [alerts](ALERTS_AND_MESSAGES.md#colors) but lighter (Marco, 2026-12-31). It comes from that weather's own [sky](BACKGROUND.md), so a rain card matches a rainy sky.

| Advice | Color | From the sky of |
| --- | --- | --- |
| Rain | `#446286` | Rain by day |
| Storm | `#5F386F` | Storm by day |
| Snow, cold snap, colder | `#B3D6DE` | Snow by day |
| Jacket or coat in the evening | `#364186` | Clear night |
| Heat, hot, warmer | `#F9D695` | Clear day |

- **How strong:** 25%, half of an alert, so the sky shows through (Marco, 2026-12-31). He found 50% too intense on his phone.
- Text is at full strength, at least 4.5:1 on every sky in both themes. A test checks it.
- On these cards, orange and red are only for official warnings and very high UV. The UV scale on [Forecast's button and the sun sheet](SHEETS_AND_MOON.md#colors-of-the-sun-sheet-and-the-uv-button) doesn't color them. Dangerous heat uses the same yellow as heat, with a bold title.
- The week card has no color.

### Card icons

| Advice | Material Symbol |
| --- | --- |
| Wear something | `checkroom`, the hanger on Forecast's advice card |
| Umbrella | `beach_access` |
| Go before or after | `schedule` |
| Pack for a trip | `luggage` |

Sunscreen, wind and the others get theirs when their rules are settled.

## The line

- It runs in the gaps, beside the text, and lines up with the center of the icons.
- It ends in a ring at both ends, centered on the card's edge. The ring is 12 dp across, and the card's outline curves around it with 4 dp between them (Marco, 2026-12-31).
- 2 dp, ink at 50%, so the rings stay visible over the sky.
- **There is always a line between two cards**, with its rings, also when there's no text beside it (Marco, 2027-01-01, [D-064](DECISIONS.md)). It replaces the 8 dp gap without a line from 2026-12-30. How tall that gap is isn't picked. The two rings need more than 8 dp.
- It's decoration. It never carries a meaning the text doesn't.

## Text beside the line

Marco, 2026-12-31: "the content of the timeline feels to empty".

| Part | Value |
| --- | --- |
| Icon | The weather, 24 dp, on the line. The line stops 4 dp before it and starts again 4 dp after |
| First line | 16 over 24 sp, weight 500, ink: "Dry until Friday afternoon" |
| Second line | 14 over 20 sp, quieter text: "Partly cloudy, up to 19°" |
| Space | 16 dp above and below |

- **Between two cards:** the most common weather in the dry hours from 7 AM to 7 PM, and the warmest of them. If one of those hours isn't known, or it's only dry overnight, only the first line shows.
- **A small chance of rain between two cards:** "There may be a little rain on Sunday", with that day's weather icon and no second line (Marco, 2026-12-31). It's for days that don't meet the [rain rule](FORECAST.md#the-rain-rule-2026-11-22) but aren't dry either. Possible snow, storms or heavy rain have no sentence yet, so the line has no text there.
- **Above the week:** "Dry again from Saturday", then the usual weather of those days and the [summary](#the-summary) without what the cards say. It leaves out the warmest day on its own, because the week shows it (Marco, 2026-12-29).
- It never repeats a card.

## The summary

A short text under the title says what the week is like (Marco, 2026-12-30: "Having data is useful but paraprahg telling you so is more to me"). It's 16 over 24 sp in ink, with no card or line, and 16 dp above what follows. It replaces the lone sentence for a quiet week.

1. **Rain, snow and storms:** the days with at least a 40% chance, by name. Three or more in a row become "from Wednesday to Friday".
2. **The rest:** dry, only when every other day is known to be.
3. **Highs:** the warmest and the coldest, in the order they come, when they're 4° or more apart. Otherwise, about how warm it stays.

It covers seven days and leaves out anything unknown. The sentences are in [Text in the app](COPY.md), approved on 2026-12-30.

## The week card

| Part | Value | Where it comes from |
| --- | --- | --- |
| Fill | The white material, as glass over the soft sky, with no color of its own | Marco, 2026-12-30: "I want the white material we decided on". Never a piece of the sky. A tint like Weather Timeline's is open for later (Marco, 2026-12-30) |
| Outline | The outline of every glass card | The same as the advice cards |
| Days | Seven, today first, in equal columns | Marco's old page |
| High | 16 over 24 sp, weight 500 | |
| Pill | 22 dp wide, fully round | Measured on the old page |
| Temperatures | Feels-like, or actual if that's the big number on Forecast (Marco, 2026-12-29) | [Forecast screen](FORECAST_SCREEN.md#one-kind-of-temperature) |
| Pill area | 56 dp tall (Marco, 2026-12-30: "way shorter"), from the week's lowest low to its highest high | 8 dp grid |
| Pill color | Orange `#F37420` to Salvia Blue `#97ACC8`, by temperature on the same scale | Both from Wada 272, picked by eye as the pair closest to the old page |
| Low | 14 over 20 sp, quieter text | |
| Weather icon | 24 dp, once for each stretch, centered under the part of it you can see | |
| Stretch line | 2 dp, text color at 25%, on both sides of the icon when a stretch has two days or more | Same as the main line |
| Day | 14 over 20 sp | |

- A pill is never shorter than half its width, so a day with one steady temperature still shows.
- A day with serious weather has its high and its name in bold. Everyday advice, or a storm that may still change, doesn't.
- When the text says a day may be stormy, that day shows the storm icon in the week (Marco, 2026-12-29).
- The numbers carry the meaning. The colors only help.
- **Days 8 to 10** are a swipe to the side in the same card (Marco, 2026-12-30). Ten columns don't fit at a readable size. A swipe that starts on the week card moves the days, and anywhere else it [changes the page](TOOLBAR.md).

## What you can do

| Action | Result |
| --- | --- |
| Tap a card | The sheet for that weather, at that day |
| Tap a day in the week card | Its sheet: hours, rain, wind and sun times. The next day opens with a swipe inside it (Marco, 2026-12-30) |
| Tap "Outlook" in the toolbar | Back to the top |
| Pull down | Refreshes, as on Forecast |

Sheets follow [Sheets](SHEETS_AND_MOON.md), with theme glass, because this page has no sky. A day's column is 49 dp wide and its full height is the tap area.

## Preparation time

- Cards stay in the order of time. When advice is about to be needed, Forecast shows it too, see [In advance and right before](RECOMMENDATIONS.md#in-advance-and-right-before).
- When Solstice learned the time, the sheet says so in one line, with a way to correct it.

## Movement

- The first time the page opens, each piece of the line draws itself down and the next card comes in as it arrives.
- When a new forecast changes the order, cards slide to their new place and the line stretches with them. Nothing moves while a finger is on the screen.
- A card grows into its sheet when it opens.
- Springs come from the shared [motion tokens](LOOK_AND_FEEL.md). **Reduce Motion:** no entrance, and cards fade to their new place.

## States

| State | What shows |
| --- | --- |
| Quiet week | "It will stay dry all week", or "There will be a little rain on Thursday", beside a short line, then the week card |
| Loading | The week card's outline, no made-up values |
| Offline or old data | The days still ahead, and the time of the data under the title |
| Fewer than 7 days | Only the days there are |
| A day with missing parts | What there is. No pill without both temperatures |
| Calendar off | Same page. Advice works from the routine |

## Accessibility

- TalkBack reads each card as one item, in the order of the page: "Monday. Take an umbrella. Wear boots. Heavy rain from 2 to 7 PM, so go out before 2".
- It reads each day of the week card as one item: "Tuesday, partly cloudy, high 20, low 12", even where the icon is shared.
- Cards are headings, so you can jump between them.
- From 150% text, the week card turns into rows, a day on each, with the pill lying flat (Marco, 2026-12-30).
- Right to left, the line moves to the right edge and the days run from the right.

## Build

1. The week card with pills and weather stretches. Then the Outlook tab joins the toolbar.
2. The line and the text beside it.
3. Advice cards, once their rules in Recommendations are agreed. First at a time the person sets, then learned.
4. Calendar advice.
5. Day sheets.

The limits and words for step 3 are [agreed](RECOMMENDATIONS.md#outlooks-first-cards). Steps 2 and 3 are in [Slice 04](SLICE_04.md), on `claude/outlook-advice`.

## Done when

- It matches the pictures on the Pixel 7, in light and dark mode.
- Fixtures cover a quiet week, a storm, two pieces of advice on one day, advice every day, a heat wave across days, below zero, 5 days only, and a forecast that reverses.
- No weather icon repeats inside a stretch, and no card icon shows weather, in any of them.
- TalkBack, 200% text, right to left and Reduce Motion pass.

## Turned down

- A piece of the place's sky inside the week card (Dec 30: "They have the background from the forecast page").
- The line running through the cards, from icon to icon (Dec 28: "don't like lines bleeding into the cards").
- A thick line in full ink, bold numbers in every sentence, and a title bigger than on the other pages (Dec 28).
- Cards with a colored circle, or filled with a sky.
- A plain first version with a card for every day and one blue tint.
- A page with the pills but no line.
- The whole week on the line, with flat pills. Nothing showed twice, but advice and data mixed.
- One flat tint a card: "it's too plain" (Dec 27, on a plain page). Marco chose one color on Dec 31, on glass over the sky.
- Two colors blended corner to corner, violet to blue: "Subtler so it doesn't look too much like ai design".
- One color fading down the card: "Not too to bottom gradient, mix three colors from wada, now it looks even more like ai".
- The three colors as flat shapes with clean edges, drawn next to the soft areas.
- Three Wada colors in each card as soft areas, until Dec 31: "maybe we should change the tinting idea".

## Sources

Decisions of Nov 23 and 25 and Dec 21, 27 and 28 in OUTLOOK.md, RECOMMENDATIONS.md and RELEASE.md. Marco's old week screenshot and the Weather Timeline screenshot he sent. The two pages linked above, both with pictures. Sizes from Material 3.
