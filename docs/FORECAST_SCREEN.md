# Forecast screen

Status: second pass, 2026-12-28, with his changes of Dec 29. **Marco called the second pass the final design.** On Dec 29 he moved the high and low, made the line fade at the marker, tilted the moon, and chose how cards are edited and how a place loads. This page owns how Forecast is laid out: the order, sizes and gaps. [Forecast](FORECAST.md) owns what it shows and when. Lines marked proposed or open wait for him. Don't build the second pass until he says so.

Forecast is one centered column over the [background](BACKGROUND.md), with [glass cards](GLASS_AND_CARDS.md) below the hero. One place at a time.

Pictures: [clear day, clear night and rain](references/forecast-screen.jpg). The sentences in them are samples. None shows the "Updated" line or the Edit cards button, because they sit lower on the page. The moon's tilt is a sample too.

## Don't regress

- Feels-like is the big number, with no label above it (Marco, 2026-12-31). The high and low sit beside the condition, and the actual temperature has the row below to itself.
- Never mix feels-like and actual on one screen without naming the second one. See [One kind of temperature](#one-kind-of-temperature).
- Advice is a card right under the sun path. Its title is the same size as the other cards' (Marco, 2026-12-30).
- The marker on the path has the same color as the part already gone. Never black on orange.
- No AM or PM on the path.
- "Sample data" is not part of the design, and the test build doesn't show it either (Marco, 2026-12-30). Forecast can't go to anyone outside testing until live weather replaces the samples.
- No clock when the place's time matches the phone's.
- A row with nothing to say leaves no gap.
- Every size and gap below is a token. Change it here first, then in code.

## Top to bottom

Line heights are Material's. "Gap" is the space above the row.

| # | Row | Style | Gap |
| --- | --- | --- | --- |
| 1 | [Clock with real hands](PLACES_AND_SEARCH.md#the-small-clock), time and difference: "11:00 PM, +8 h". Only for a place in another time zone. "Visiting" goes before it on the same line (Marco, 2026-12-30). Its 20 dp stay empty otherwise, so the place never jumps | 14 over 20 sp, weight 500 | 0 |
| 2 | Place, with a 20 dp location arrow before it when it's where you are, 8 dp apart | 24 over 32 sp, weight 500 | 24 dp |
| 3 | Region, or city under a neighborhood | 14 over 20 sp (Marco, 2026-12-30) | 4 dp |
| 4 | No row. "Feels like" went away (Marco, 2026-12-31) | | |
| 5 | The big number | 114 over 114 sp, weight 300 | 4 dp, so the region is about as far from the digits as the condition is |
| 6 | Condition, then high ↑ and low ↓ (Marco, 2026-12-29) | All three 20 over 28 sp, weight 500 (Marco, 2026-12-30). They always match (Marco, 2026-12-30, after a bold condition beside a small high and low looked weird). 16 dp before the high and 8 dp before the low. The arrows are drawn, 16 dp, because the font has none | -4 dp, so the space looks the same above and below the number |
| 7 | "Actual 20°C" | 14 over 20 sp (Marco, 2026-12-30) | 4 dp |
| 8 | Sun or moon path | See below | 24 dp |
| 9 | Times at both ends, UV or moon pill in the middle | See below | 0, and 4 dp above the pill |
| 10 | [Advice card](#advice-card), only when there's advice | See below | 24 dp |
| 11 | The other cards | [Glass and cards](GLASS_AND_CARDS.md) | 8 dp, or 24 dp when there's no advice |
| 12 | "Updated 12 min ago · {source}", always, under the last card (Marco, 2026-12-28) | 12 over 16 sp | 16 dp (proposed) |
| 13 | [Edit cards](#editing-cards) button (Marco, 2026-12-29) | Text button, 14 over 20 sp, weight 500, 48 dp touch area (proposed) | 8 dp (proposed) |

- "Visiting" stays for a place you haven't saved, as the [header table](PLACES.md#places-list) says. The second pass has no picture of it.
- **Where the sizes come from:** Material's type scale and the app's 4, 8 and 16 dp spacing. The big number is twice Material's largest style (57 sp).
- **Color:** everything outside a card uses the sky's text color at full strength. At 75% it would drop below 4.5:1 in rain by day, at twilight, and on snow and fog at night. Only text on glass may fade.
- **Side margin:** 16 dp. The column is 600 dp wide at most and stays centered.
- **Bottom:** the last row scrolls clear of the [toolbar](TOOLBAR.md), which floats over the page.
- **The big number shrinks** to 36 sp at the least when it doesn't fit, such as "-18°" at 200% text. It never wraps.
- **Long place names** wrap to two lines.
- **A long condition** that doesn't fit beside the high and low sends both to their own row under it, together (proposed).

## One kind of temperature

**The hours, the week and the high and low follow the big number (Marco, 2026-12-29).** They're feels-like by default. If someone picks actual in Settings, all of them are actual. The first hour then matches the big number.

- The row under the condition always shows the other kind, with its name: "Actual 20°C", or "Feels like 18°C" when actual is the big number (the second is proposed).
- Advice is always about how it feels, so its sentence says "feel like".
- If the hours or days come without feels-like, the whole card uses actual and says so. Never some hours of each (proposed, the words are open).
- This covers the week on [Outlook](OUTLOOK_SCREEN.md) too. Whether the evening notification's high follows is open.

## Sun and moon path

The sun's real height above the horizon (Marco, 2026-12-30: "refine the curve using real values and design guidelines"), as wide as the column and a fifth as tall, between 56 and 88 dp.

| Part | Value |
| --- | --- |
| Shape | The sine of the sun's angle above the horizon at the place, from sunrise to sunset, as for the [sky's light](BACKGROUND.md#light). At night, how far the sun is below it. Not where the moon is |
| Height | The top of the space is the sun straight overhead, so winter days are lower (Marco, 2026-12-30: "Change with the season"). Apple's [chart guidance](https://developer.apple.com/design/human-interface-guidelines/charts) suggests a fixed range when the limits have a meaning |
| Ends | No baseline. The curve is as wide as the column. Its line fades in over the first 16% of the width and out over the last 16% (Marco, 2027-01-01). The marker never fades |
| Part still to come | 2 dp, text color at 70%, for the 3:1 that [Android](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility) asks of lines and icons |
| Part already gone | 3 dp, full strength |
| Fill under the curve | 25% at the top, fading to nothing at the horizon |
| Marker | 16 dp. A plain dot by day, in the same color as the part already gone. The moon's phase at night, tilted like the real moon seen from that place at that time (Marco, 2026-12-29) |
| Line near the marker | It fades out on both sides (Marco, 2026-12-29). Full strength 32 dp from the marker's center, gone at 10 dp (values proposed). |

- By day it runs from sunrise to sunset, at night from sunset to sunrise.
- The marker sits at the share of that time already gone, left to right. The background's light uses the same position.
- **Times:** 16 over 24 sp at both ends, without AM or PM: "6:49". "Sunrise" or "Sunset" goes under them, 12 over 16 sp. Both at weight 400.
- **Middle button:** a glass pill, 32 dp tall with a 48 dp touch area, `labelLarge`. It says UV by day, in [glass with the color of its level](SHEETS_AND_MOON.md#the-uv-button-on-forecast) (Marco, 2027-01-01), time left in the hour before sunset or sunrise, and moon phase at night. The pill and the curve open the same sheet, on Sun by day and on Moon at night. A [switch at the top](SHEETS_AND_MOON.md#sun-and-moon-in-one-sheet) goes to the other one.
- With no sun times the whole block is left out.

**The part already gone has color when it's clear or partly cloudy (Marco, 2026-12-27).** Orange by day (Apricot Orange `#F68C50`, the sunset's own Wada orange) and pale blue at night (Pale King's Blue `#A7D4E4`, which passes 3:1 on both night skies). The original had this. Every other sky keeps the text color. The marker takes the same color (Marco, 2026-12-28: "Sun color should be same as in graph, so sun becomes orange"). The orange is below 3:1 on a day sky, so the marker's place is also given by the fade in the line, the times and what TalkBack reads.

## Advice card

The helpful text, on a [glass card](GLASS_AND_CARDS.md). Marco chose a card over plain text and a pill (2026-12-28), because the plain sentence looked "too plain".

| Part | Value |
| --- | --- |
| Icon | 24 dp, in a 40 dp circle in the sky's Side color, like the toolbar's selected tab (Marco, 2026-12-30). 16 dp before the text. A hanger for clothes, an umbrella for rain |
| Advice | `titleMedium`, 16 over 24 sp, weight 500 (Marco, 2026-12-30, 20 sp was "a bit too big") |
| Reason | 14 over 20 sp, at 85% |

It comes after an official warning and a full rain card, and before Hourly (proposed). [Recommendations](RECOMMENDATIONS.md) owns which advice shows. The sentences in the pictures are placeholders. A cool evening says "Take a jacket if you go out", the same as Outlook (Marco, 2026-12-30), not "Take a light layer".

## Cards

[Forecast](FORECAST.md#cards) sets which cards exist, their order and when one moves up. The [rain card](RAIN_CARD.md) has three sizes: hidden, one line below Hourly, and full with a graph at the top. Its graph uses thin lines for every kind of data.

Advice never repeats a card. If a card already says it, the advice goes away. Rain that's a few hours away is the exception: the umbrella advice stays and the one-line rain card goes (Marco, 2026-12-30).

## Editing cards

**Cards are edited on Forecast itself (Marco, 2026-12-29).** The Edit cards button under the last card starts it, and so does holding any card. The button is there because holding is hard to find on your own. Forecast's section in Settings opens the same thing.

Picture: [editing in light mode, and moving a card in dark mode](references/forecast-editing.jpg). It waits for Marco's check.

Decided (Marco, 2026-12-29):

- **The sky fades to a plain page,** white in light mode and black in dark mode. The cards follow it, with the [plain page's glass](DESIGN.md#shared-by-every-page). The sky fades back in at the end.
- **No heading.** The place and temperature fade out with the sky, and the list starts at the top.
- **Cards shrink to rows.** Each card shrinks to one glass row with its icon and name, so they all fit and moving one is a short drag. They grow back at the end.
- **Cards that aren't showing today are in the list too,** with "Shows when it matters" under the name. You can move or remove the rain card on a dry day.
- **More cards** sits below your list, with a plus on each. Removing a card sends its row there, and adding one brings it up to the end of your list. The group fades in with the first removed card and fades out when it's empty.
- **The toolbar becomes Done,** the way it becomes Cancel and Add in a preview. Back does the same. Every change is already saved, and removing a card shows a [message](ALERTS_AND_MESSAGES.md#messages) with Undo.
- **Removing several cards quickly:** each one goes right away. There's one message, and it counts: "Wind removed" becomes "2 cards removed", and its time starts over. Undo brings them all back to their old places. Once the message leaves, the plus still adds them, at the end of the list.

| Part | Value (proposed) |
| --- | --- |
| Top of the page | The first row is 16 dp under the status bar |
| Row | [Glass card](GLASS_AND_CARDS.md), at least 56 dp tall, 8 dp apart |
| In a row | Remove or add, the card's icon, its name, the handle. Icons 24 dp, 16 dp apart, each button with a 48 dp touch area |
| Name | 16 over 24 sp, weight 500 |
| Line under it | 14 over 20 sp, at 85% |
| Icons | `do_not_disturb_on` to remove, `add_circle` to add, `drag_handle` to move |
| More cards | A title like a card's, 24 dp above and 8 dp below |
| Done, and the message | The [toolbar's colors](TOOLBAR.md#color) on a plain page. Done is `secondaryContainer` |

Also proposed:

- TalkBack says "Edit cards" when editing starts, since the page has no heading.
- **Alerts** stays first, with no buttons and nothing under its name (Marco, 2027-01-01). It can't be moved or turned off.
- **Moving:** the handle drags at once, and holding anywhere on the row works too. It lifts and tilts like [a card on Places](PLACES_AND_SEARCH.md), and the others make room.
- **Starting by holding a card:** it shrinks under your finger, so you can drag it without letting go.
- Cards don't move to the top by themselves while you edit.
- The order you set is where a card lives. One that matters now still moves to the top afterwards, and then goes back.
- **TalkBack** has Move up, Move down, and Remove or Add on each row, and says the new position. People who can't drag need the same without TalkBack, and where it goes is open.
- **Reduce Motion:** cards fade into rows, and nothing tilts. The page still fades.
- At 200% text a row grows, and the list scrolls.

## States

| State | What the person sees |
| --- | --- |
| First load | The place name on a plain page, [white or black](DESIGN.md#shared-by-every-page). Nothing pretends to be a reading, and there are no gray shapes. Then it [develops](#first-load) |
| Opened before | The saved forecast at once, with its age under the cards |
| No forecast and no saved one | The place, one sentence and Try again |
| Old forecast | The same screen. How it says its age is [open](#open) |
| Feels-like is missing | Actual temperature becomes the big number, with no label (Marco, 2026-12-31). TalkBack says it's the actual one. The condition stays under it |
| Another value is missing | Its row goes away and the gap closes |
| Refresh | [Pull to refresh](PULL_TO_REFRESH.md) |

### First load

**The page develops like a photo (Marco, 2026-12-29).** When the weather arrives, the sky and everything on it go from faint to full strength where they are. Nothing slides or jumps.

- The place's name stays put the whole time. If the sky needs light text, the name changes color once, partway through.
- The [light's rise](BACKGROUND.md#movement) on a cold start happens in the same moment, not after it.
- It takes about a second (proposed). Taps and scrolling work from the start.
- Only a place with no saved forecast does this. Refreshing never does.
- Reduce Motion: a short fade, and the light doesn't rise.

## Reading order and size

- TalkBack reads top to bottom. The number is one item and says "Feels like 26°C" or "Actual 24°C", high and low are one item, and the path reads as one sentence with both times and where we are between them.
- The place is a heading. So is each card's title.
- At 200% text everything wraps and the page scrolls. The hourly strip scrolls sideways.
- In a short window the same column scrolls. There is no second layout.

## Open

- The setting that makes the actual temperature the big number. Marco wants it as an option, with feels-like as the default (2026-12-28). Its name and place in Settings aren't designed.
- How to move a card without dragging or TalkBack. On [Places](PLACES_AND_SEARCH.md#editing-places), tapping the handle opens a menu.
- How much slower the sky scrolls than the page.

## Build

1. Move the sizes and gaps above into the app's layout tokens, and use them in `ForecastScreen.kt`.
2. Split the path into gone and still to come, add the fade, the marker, the times and the pill. Until live data arrives, fixtures supply the times.
3. Hourly becomes the first `GlassCard`, with a sentence for a title in place of "Next six hours".

Each step is its own PR with a phone screenshot next to the picture.

## Done when

- Clear day, clear night and rain match the picture on the Pixel 7, in light and in dark mode.
- A long name, "-18°", 200% text, a missing feels-like and a short window all read well.
- The marker and the background's light line up at sunrise, midday and sunset.

## Sources

Marco's answers of Dec 29, his notes of Dec 28 on the second pass, his Dec 17 hierarchy and Dec 26 header rule, his screenshots of the original and current app, the sizes in the current build (`Theme.kt` and `ForecastScreen.kt` at `b506e9c`), and Material's type scale.
