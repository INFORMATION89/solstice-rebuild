# Places and search: design

Status: draft for Marco, 2026-12-27. Sky cards and Search only on Places were decided that day. [Places](PLACES.md) owns what these screens do. This page owns how they look and move. Lines marked proposed or open wait for him. Nothing here is built.

Places is a list of cards on a plain page. Search is a sheet that grows from the toolbar, with the field at the bottom, next to the thumb.

Picture: [Places and search](references/places-and-search.jpg). Its weather is sample data.

## Don't regress

- The search field is at the bottom, above the keyboard. The best match sits right above it.
- Search and the preview grow out of what was tapped. They don't just appear.
- A clock shows only when the place's time differs from the phone's, always with the difference.
- No star. No postcards, stamps or paper.
- Picking a result previews it. It never saves on its own and never changes Home.

The current build lists places in a sheet, as text. The page below replaces it.

## Places

| Part | Value | Where it comes from |
| --- | --- | --- |
| Page | White, or black in dark mode | [Marco, 2026-12-28](DESIGN.md#shared-by-every-page) |
| Title | "Places", 32 over 40 sp, weight 700, 72 dp row | [The same on every page](DESIGN.md#shared-by-every-page) |
| Settings | A `settings` button at the end of the title, 48 dp (proposed) | The original app. [Settings](SETTINGS_SCREENS.md) |
| Card | Full width, 16 dp at the sides, 8 dp apart, 28 dp corners | Same as [glass cards](GLASS_AND_CARDS.md) |
| Inside | 16 dp on every side | Same |
| Name | 20 over 28 sp, weight 500 | [Shared sizes](DESIGN.md#shared-by-every-page) |
| Region or country, or "Home" | `bodyMedium`, under the name | Material |
| Clock and difference | `bodyMedium`, bottom left: "5:00 PM, +2 h". The [small clock](#the-small-clock) before it isn't in the picture yet | PLACES.md, Dec 17 |
| Condition | 20 dp icon, 8 dp, and `bodyMedium`, bottom right | Material |
| Temperature | 32 over 40 sp, top right | [Shared sizes](DESIGN.md#shared-by-every-page) |

- The text sets the height, about 108 dp at normal size. Nothing has a fixed height.
- The temperature is feels-like, the same number Forecast leads with, so it doesn't change when the card opens (proposed).
- Home comes first, also while you travel (Marco, 2026-12-28). It can't be moved or removed here (proposed). See [Travel](PLACES.md#travel-2026-11-22-confirmed-2026-12-28).
- Long names shrink to fit once, then end in "…".

**Sky cards (2026-12-27).** Each card is that place's own sky right now, from the [17 skies](BACKGROUND.md). You see day, night and rain before you read, and the card can grow straight into Forecast. Text uses the sky's color at full strength, and every sky passes 4.5:1 inside a card. The skies stand still here, because moving ones cost battery and compete.

### The small clock

The clock icon before a place's time shows the real time there: at 2:33 PM its hands point to 2:33 (Marco, 2026-12-28). It's the same on Forecast, on a place's card and in search. TalkBack skips it, because the time is written beside it.

### What you can do

| Action | Result | Status |
| --- | --- | --- |
| Tap | The card grows into that place's Forecast. Back or ✕ shrinks it into the same card | Decided for the original, adapted |
| Hold, then drag | The card lifts a little larger and tilts with your speed. The others move out of its way before it arrives, then settle | Decided, tilt and size confirmed Dec 28 |
| Swipe toward the start | Removes the place, with Undo in the message | Decided for the original, minus the star |
| Move up, Move down, Remove | The same actions for TalkBack | Decided for reorder, added for remove |

- A swipe follows the finger and springs back if you let go early. The point where it removes is set on Marco's phone.
- Undo puts the place back in the same spot.

### States

| State | What shows |
| --- | --- |
| Loading a place | The card with its name and no weather, on theme `surfaceContainerLow` |
| Old data | The last weather, with its time in place of the condition |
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

- A card reads as one item: "Tokyo, Japan, 8:00 AM, 17 hours ahead, 9 degrees, rain".
- Focus goes to the field when search opens, and back to the Search button when it closes.
- The number of results is announced once typing stops.
- At 200% text the temperature moves under the name, and rows put the clock on its own line.

## Build

1. The Places page with its cards, tap to open, and the pill's third tab.
2. Each place's sky on its card.
3. Reorder, remove and Undo, with the TalkBack actions.
4. Search's new look and best match. Recents if approved.
5. Growing from the button, the card and the result.

Drawing five or more skies at once is the risk. Draw each one once as a picture and redraw it only when its weather or hour changes. Check scrolling on the Pixel 7 before keeping it.

## Done when

- It matches the pictures on the Pixel 7, in light and dark mode.
- Fixtures cover same time, a half-hour difference, next day, a long name, two places with one name, old data and no data.
- Cancel keeps the typed words. Add never makes a duplicate and never changes Home.
- TalkBack can reorder and remove without a drag.
- It works at 200% text, right to left, and with Reduce Motion.

## Sources

Decisions of Nov 18, 22 and 25 and Dec 17 and 26 in [Places](PLACES.md) and the original's docs (docs only). Marco's old search screenshots. Sizes from Material 3.
