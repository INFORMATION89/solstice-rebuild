# Places and search: design

Status: **Marco passed the Places page on 2027-01-01**, its cards and how the list is edited ([D-056](DECISIONS.md)). Search and the preview still wait for him, and [Slice 07](SLICE_07.md) is the approved plan for building it. [Places](PLACES.md) owns what these screens do. This page owns how they look and move. Lines marked proposed or open wait for him. Search's look is on `claude/search-look`. The Places page is on `claude/places-cards`, `claude/places-editing` and `claude/places-opening`, without the Settings button, and nobody has seen it on a phone yet.

Places is a list of cards on a plain page. Search is a sheet that grows from the toolbar, with the field at the bottom, next to the thumb.

Pictures: [Places](references/places.jpg), [editing places](references/places-editing.jpg) and [search](references/search.jpg). Their weather is sample data. [A script](references/source/places.py) draws the first two.

## Don't regress

- The search field is at the bottom, above the keyboard. The best match sits right above it.
- Search and the preview grow out of what was tapped. They don't just appear.
- A clock shows only when the place's time differs from the phone's, always with the difference, and with the day when it's already tomorrow or still yesterday there.
- High and low are on every card, beside the temperature.
- Removing and moving a place never needs a swipe or a drag.
- No star. No postcards, stamps or paper.
- Picking a result previews it. It never saves on its own and never changes Home.

The current build lists places in a sheet, as text. The page below replaces it.

## Places

| Part | Value | Where it comes from |
| --- | --- | --- |
| Page | White, or black in dark mode | [Marco, 2026-12-28](DESIGN.md#shared-by-every-page) |
| Title | "Places", 32 over 40 sp, weight 700, 72 dp row | [The same on every page](DESIGN.md#shared-by-every-page) |
| Settings | A `settings` button at the end of the title, 48 dp, its 24 dp icon in line with the cards' edge | The original app, passed 2027-01-01. [Settings](SETTINGS_SCREENS.md) |
| Card | Full width, 16 dp at the sides, 8 dp apart, 28 dp corners | Same as [glass cards](GLASS_AND_CARDS.md) |
| Outline | 1 dp, inside the edge, `outlineVariant`, on every card | [Glass on a plain page](DESIGN.md#shared-by-every-page). Without it, snow fades into the white page and a night storm into the black one |
| Inside | 16 dp on every side | Same |
| Name | 20 over 28 sp, weight 500 | [Shared sizes](DESIGN.md#shared-by-every-page) |
| Region or country, or "Home" | `bodyMedium`, under the name | Material |
| Clock, day and difference | 20 dp [small clock](#the-small-clock), 8 dp, and `bodyMedium`, bottom left: "5:00 PM, +2 h", or "8:00 AM tomorrow, +17 h" | PLACES.md, Dec 17. The icon and gap match the condition |
| Condition | 20 dp icon, 8 dp, and `bodyMedium`, bottom right. Fog has its own icon, `foggy` | Material |
| Temperature | 32 over 40 sp, top right | [Shared sizes](DESIGN.md#shared-by-every-page) |
| High and low | `bodyMedium`, high over low, 16 dp before the temperature, each after a 16 dp arrow | Two lines of 20 sp are as tall as the temperature. Arrows and the 16 dp as on [Forecast](FORECAST_SCREEN.md#top-to-bottom) |
| Edit places | Text button, 14 over 20 sp, weight 500, 48 dp touch area, centered, 8 dp under the last card | The same as [Edit cards](FORECAST_SCREEN.md#editing-cards) |

- The text sets the height, about 108 dp at normal size. Nothing has a fixed height.
- The temperature is feels-like, the same number Forecast leads with, so it doesn't change when the card opens (Marco, 2027-01-01). High and low follow it, as on [Forecast](FORECAST_SCREEN.md#one-kind-of-temperature), and are for the day it is there.
- **The day** is "tomorrow" or "yesterday", right after the time, seen from the phone's own date.
- When the time and the condition don't fit on one line, the condition goes under the time (Marco, 2027-01-01). The longest in English fits a 411 dp phone. Spanish doesn't always.
- Home comes first, also while you travel (Marco, 2026-12-28). It always stays first, and can't be moved or removed here (Marco, 2027-01-01). See [Travel](PLACES.md#travel-2026-11-22-confirmed-2026-12-28).
- Long names shrink once, to 16 over 24 sp, then end in "…" (Marco, 2027-01-01).

**Sky cards (2026-12-27).** Each card is that place's own sky right now, from the [17 skies](BACKGROUND.md). You see day, night and rain before you read, and the card can grow straight into Forecast. Text uses the sky's color at full strength. Marco wants them to move like Forecast's (2027-01-01, [D-072](DECISIONS.md)). How is in [Slice 11](SLICE_11.md#the-cards-in-places). The build still has them standing still.

**Grain on a card only moves away from the text color.** It's darker than the sky under light text and lighter under dark text, in the same amount as [the sky's](BACKGROUND.md#layers-bottom-to-top). Small text then keeps at least 4.7:1 on all 17 skies, grain included. Grain in both directions left specks as low as 2.5:1 on a clear night.

### The small clock

The clock icon before a place's time shows the real time there: at 2:33 PM its hands point to 2:33 (Marco, 2026-12-28). It's the same on Forecast, on a place's card and in search. TalkBack skips it, because the time is written beside it.

### What you can do

| Action | Result | Status |
| --- | --- | --- |
| Tap | The card grows into that place's Forecast. Back or ✕ shrinks it into the same card. The Forecast tab stays on Home. Home's own card goes to the Forecast tab instead ([D-064](DECISIONS.md)) | Marco, 2027-01-01 |
| Hold, then drag | The card lifts a little larger and tilts with your speed. The others move out of its way before it arrives, then settle | Decided, tilt and size confirmed Dec 28 |
| Swipe toward the start | Removes the place, in [two stages](#swiping-in-two-stages), with Undo in the message | Two stages: Marco, 2027-01-01 ([D-063](DECISIONS.md)) |
| Edit places | The cards shrink to rows, with [buttons to remove and move](#editing-places) | Passed 2027-01-01 |
| Move up, Move down, Remove | The same actions for TalkBack | Decided for reorder, added for remove |

- Undo puts the place back in the same spot.

### Swiping in two stages

Marco, 2027-01-01, after trying it: "way too soon, should be like a two stage spring" ([D-063](DECISIONS.md)). The build removes a place after one pull of 56 dp.

Proposed, none of it picked by him yet:

- **First stage:** the card pulls against a spring, so it moves less than the finger. Letting go here always puts it back.
- **Second stage:** past a clear point the spring gives way and the card comes free. Letting go here removes the place. Pulling back returns it to the first stage.
- A quick flick alone never skips the first stage.
- Both distances and how stiff the spring is are set on his phone. What shows behind the card, if anything, is open. A vibration when it comes free needs his yes.
- **Reduce Motion:** the same two points, with no bounce.

### Editing places

For anyone who doesn't find the swipe or can't drag. It works like [editing Forecast's cards](FORECAST_SCREEN.md#editing-cards), and the **Edit places** button starts it.

Picture: [moving without a drag, after removing Tokyo, and dragging London](references/places-editing.jpg).

| Part | Value | Where it comes from |
| --- | --- | --- |
| Title | Stays, so Home's card shrinks where it is. The Settings button fades out | The page is already plain, unlike Forecast's |
| Row | At least 56 dp tall, 8 dp apart, 28 dp corners, with the card's own sky and outline | Forecast's rows. The sky shows which place it is |
| In a row | Remove, the name over its region, the handle. Icons 24 dp, 16 dp apart, 16 dp from the edge, each button with a 48 dp touch area | Same |
| Name, region | 16 over 24 sp, weight 500, and 14 over 20 sp, both at full strength | Same sizes. Only text on glass may fade |
| Icons | `do_not_disturb_on` to remove, `drag_handle` to move | Same |
| Home | A `home` icon in place of remove, no handle, and "Home" under the name, as on its card | Marco, 2027-01-01. He turned down "Home, always first". The missing buttons show that it stays |
| Done, and the message | The [toolbar](TOOLBAR.md#color) becomes Done. Back does the same | Same |

- **Moving without a drag:** tapping the handle opens a menu with **Move up** and **Move down**. The first and last places that can move show only the one that works (Marco, 2027-01-01).
- **Moving with a drag:** the handle drags at once, and holding anywhere on the row works too. It lifts and tilts like a card.
- **Removing:** the place goes right away, with Undo in the message. Every change is already saved.
- Several removed quickly share one message that counts, as on Forecast: "2 places removed" (Marco, 2027-01-01).
- The button hides when Home is the only place (Marco, 2027-01-01).
- TalkBack says "Edit places" when it starts. Each row has Move up, Move down and Remove, and says the new position.
- At 200% text a row grows, and the list scrolls. **Reduce Motion:** cards fade into rows, and nothing tilts.

| Menu | Value | Where it comes from |
| --- | --- | --- |
| Place | 4 dp under the row, its end in line with the handle | The app's spacing |
| Shape and color | 16 dp corners, `surfaceContainerHigh`, 1 dp `outlineVariant`, no shadow | Material's [menu](https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens/SegmentedMenuTokens.kt) corners, the toolbar's color |
| Item | 48 dp tall, 16 dp inside, 8 dp above the first and under the last | Android touch size, Material's menu |
| Text | 14 over 20 sp, weight 500, no icons | [Shared sizes](DESIGN.md#shared-by-every-page) for buttons. Arrows already mean high and low |

### States

| State | What shows |
| --- | --- |
| Loading a place | The card with its name and no weather, on theme `surfaceContainerLow` |
| Old data | The last weather, with its age in place of the condition: "Updated 3 h ago" (Marco, 2027-01-01) |
| No data | "There's no forecast for this place" |
| Only Home | Home's card alone. No empty message, because the Search button is right there |
| Couldn't save | The message from the toolbar, with Try again |

## Search

| Part | Value | Where it comes from |
| --- | --- | --- |
| Sheet | Theme glass at 75%, blurred, 28 dp top corners | [Toolbar](TOOLBAR.md) glass, Material sheet |
| Behind it | Darkened 32%, not blurred | Material scrim, Marco's note of Nov 18 |
| Handle | 32 by 4 dp | Material |
| Field | 56 dp tall, fully round, 16 dp at the sides and above the keyboard | Material search bar |
| Row | 72 dp, 16 dp inside, white or black like the page | Material two-line and segmented list |
| Between rows | 2 dp, small corners between rows and 28 dp at the ends of the group | Material segmented list |
| Name, region and country | `titleMedium`, `bodyMedium` | Material |
| Clock, difference | `labelLarge`, `bodyMedium`, on the right | Same rule as the cards |
| Best match | `secondaryContainer`, nearest the field, with "· Select" after its name in `bodyMedium` | Decided Nov 18, Select on Dec 28 |

- Rows fade out under the handle and above the field. No hard cut.
- The keyboard's action key shows a check mark and opens the best match (Marco, 2026-12-28). The phone's keyboard draws the key, so its look varies.
- **Already saved places** say "Saved" in place of the clock's difference, and open instead of previewing.

### Cities show at once

**Search never looks like it's loading (Marco, 2026-12-28).** The app ships a list of cities, so matches show with the first letters, even offline. Solstice asks Open-Meteo only when the list has no match (Marco, 2026-12-31, [D-054](DECISIONS.md)).

- A row that's still a match keeps its place or slides to its new one. New rows fade in with a small rise. Rows that no longer match fade out. The sheet's height eases with them. The original did this and Marco wants it back.
- When an online result is the same city as a built-in one, it takes over that row. The city never shows twice, and the row doesn't blink.
- **The list:** [GeoNames](https://download.geonames.org/export/dump/readme.txt) cities over 15,000 people, about 32,000 of them without neighborhoods, under CC BY 4.0. Credit GeoNames in About. The download is 3.4 MB compressed with columns we don't need. The original's trimmed copy was about 0.7 MB. Make a new one from GeoNames, don't reuse that file.
- Accents don't matter, and names in Spanish have to work too. GeoNames keeps those in a separate, bigger file, so check the size before adding it.
- **Reduce Motion:** rows fade in place, with no rise or slide.

### Before typing

**Popular cities make room for recent searches (Marco, 2026-12-28).**

- The first time, the list is all popular cities, from the person's own country and from the rest of the world. Each recent search then takes one of their spots, so the list stays short.
- **How many (Marco, 2026-12-31):** four rows in all, two from the person's country and two from the world, which fit above the keyboard on a Pixel 7. With four or more recents, popular is gone and the list scrolls.
- Recent sits nearest the field, newest at the bottom, with Clear. Popular sits above it.
- Recents stay on the phone. A city never shows in both groups, and one that's already saved doesn't show under Popular.
- The world cities are Paris, New York, Tokyo and London, two at a time (Marco, 2026-12-31), and the ones from the person's country from the [built-in list](#cities-show-at-once), the biggest first.
- **Compared with other apps:** Google's [Material search pattern](https://m1.material.io/patterns/search.html) shows past searches when the field opens. OPPO's weather app offers popular cities from home and abroad, according to a search summary of its help page.

### States

| State | What shows |
| --- | --- |
| No recents yet | Popular cities |
| Searching | Cities from the [built-in list](#cities-show-at-once) show at once. No progress sign |
| No results | "No places called …", then try a nearby city or coordinates. Only once the search has answered |
| Offline, nothing found | "No places called … on your phone. Connect to the internet to search for more." Built-in cities and recents still show |

## Preview

- Picking a result grows the sheet into that place's Forecast, on its own sky. The toolbar becomes Cancel and Add.
- "Visiting" and the clock follow the [header table](PLACES.md#places-list).
- **Cancel or back** returns to search with the same words typed. **Add** saves once and lands on Places, with the new card in view (proposed).

## Movement

| What | How |
| --- | --- |
| Search opens | It grows out of the Search button while the keyboard rises. One movement, and it can reverse at any point |
| Results change | Rows that stay slide to their new spot, new ones fade in with a small rise, old ones fade out. [Decided Dec 28](#cities-show-at-once) |
| Sheet drag | Pull up to grow it, pull down to close. The list scrolls once the sheet is full |
| Place opens and closes | The card's sky becomes the page's sky, then the forecast fades in |

- Springs come from the shared [motion tokens](LOOK_AND_FEEL.md). **Reduce Motion:** fades instead of growing, and rows change in place.
- The original ticked while swiping and reordering. Bringing those vibrations back needs Marco's yes.

## Accessibility

- A card reads as one item: "Tokyo, Japan, 8:00 AM tomorrow, 17 hours ahead, 6 degrees, high 9, low 4, rain".
- Focus goes to the field when search opens, and back to the Search button when it closes.
- The number of results is announced once typing stops.
- At 200% text the temperature moves under the name with the high and low beside it, the time and the condition get their own lines, and rows put the clock on its own line.

## Build

1. The Places page with its cards, tap to open, and the pill's third tab.
2. Each place's sky on its card.
3. Reorder, remove and Undo, with the TalkBack actions and Edit places.
4. Search's new look and best match. Recents if approved.
5. Growing from the button, the card and the result.

Drawing five or more skies at once is the risk. Draw each one once as a picture and redraw it only when its weather or hour changes. Check scrolling on the Pixel 7 before keeping it.

## Done when

- It matches the pictures on the Pixel 7, in light and dark mode.
- Fixtures cover same time, a half-hour difference, next day, the day before, a long name, two places with one name, old data and no data.
- Cancel keeps the typed words. Add never makes a duplicate and never changes Home.
- Anyone can reorder and remove without a swipe or a drag, with TalkBack on or off.
- It works at 200% text, right to left, and with Reduce Motion.

## Sources

Marco's answers of Jan 1, 2027 on the second drawing. Decisions of Nov 18, 22 and 25 and Dec 17 and 26 in [Places](PLACES.md) and the original's docs (docs only). Marco's old search screenshots. Sizes from Material 3.
