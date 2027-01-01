# Slice 07: The Places page

Status: approved by Marco, 2027-01-01: "Yes, with the other nine" ([D-058](DECISIONS.md)). All five steps are built, in #51, #53, #54, #56 and #57. His look on the phone is left. Numbers in parentheses point to [his choices](#marcos-choices).

## Outcome

Someone opens Places and sees the weather in every saved place, each on its own sky. They can reorder places, remove one and undo that, and open a card into its full forecast.

## What changes

1. **Order:** places stay where the person puts them. Home is always first and a new place goes last. Nothing moves when the app updates.
2. **The file** gets one new line with the order and its own checksum. The list, its checksum and the format number stay, so older versions still read it and keep the line. The second copy lists its places in order and is rewritten when only the order changes.
3. **Damage never costs a place.** Without a good order line, the order comes from the second copy, then from today's sorting. Places missing from the line go last, and ones this version can't read keep their spot. A newer file is never written, whatever the change.
4. **Removing** saves at once. Undo returns the place to its spot while the message shows. Quick changes wait their turn. Today a second tap is ignored.
5. **Removing the open place** opens Home and stays on Places. Undo opens the place again. After step 5 a place closes before its card can be removed.
6. **The page, Edit places and movement** follow [Places](PLACES_AND_SEARCH.md#places), passed in [D-056](DECISIONS.md). An opened place sits over Places with its own Outlook and Forecast and a ✕, and the Forecast tab stays on Home (1).

## Whose weather comes first

Meridian `v0.1.0-alpha.2` allows the whole app 10 units a minute, 100 an hour and 1,000 a day. A forecast costs 3.1 and a search 1, so 3 forecasts a minute and 32 an hour.

- **Order:** the open place or preview, search, then cards. Empty cards go first, starting with those on screen, then the oldest.
- **Cards get two of every three forecasts:** 2 a minute, 21 an hour, 214 a day. Each goes out only if one more forecast still fits in that minute. If none fits, an opened place waits for the next free spot instead of failing. In one rare case a search for a town outside the phone's list waits too, up to a minute ([D-060](DECISIONS.md)).
- **Filling in:** Home and five new places fill in about two minutes, nine new ones in about four.
- **Meanwhile** a card shows its last weather (2), or only its name.
- **Cards ask** only while Places is on screen and their weather is over 15 minutes old, the app's rule today. They stop for a minute after a failed request, because Meridian's retries count too, and for 5 minutes without a connection.
- **Old weather:** after an hour the card says how old it is in place of the condition (3). After 7 days it's gone.
- **Air quality,** in Meridian's next version, shares this limit. Cards never ask for it, and the room kept free has to cover it too.

## Build

Each step is its own pull request on the one before, starting from [#46](https://github.com/INFORMATION89/solstice-rebuild/pull/46), whose checks passed at `7dd2649`.

1. **Order, remove and undo,** in `places/`. Another session reviews it.
2. **Weather for every place,** in `weather/`, with one count of requests kept beside the Meridian engine. [Data and privacy](DATA_AND_PRIVACY.md) then says that Open-Meteo gets every saved place's rounded position while Places is open. Another session reviews it.
3. **The cards** and their states, on the skies the app already draws, each drawn once as a picture. Update the wiki.
4. **Edit places,** the Undo message, swipe, drag and the TalkBack actions. Update the wiki.
5. **A card grows into its forecast** and shrinks back.

## Limits

- Only what D-056 passed. No other screen, button, text or motion.
- Home can't be moved or removed. Nothing needs a swipe or a drag.
- Nothing goes on Marco's phone before "use my phone". The swipe's removal point and the tilt are set there, after step 5.
- A removed place's last forecast stays on the phone up to 7 days and its highs and lows about 30. The privacy page says so.

## Not in this slice

- The Settings button, the preview after search, travel and vibration. Adding a place still opens it.
- Warnings on a card and the fade above the toolbar, both still proposed, and the new [background](BACKGROUND.md), still pending.

## Done when

1. `PlacesTest` and `PlaceRecoveryTest` pass, with tests for an old file, a damaged order line, a damaged file, a newer file, a removal with Undo, and removing the open place.
2. A test with six places and a made-up clock shows cards taking turns inside all three limits, an opened place going first, and weather over an hour old marked as old.
3. It builds, text keeps 4.5:1 on all 17 skies, and previews cover the [design's cases](PLACES_AND_SEARCH.md#done-when).
4. One test removes a place, undoes it and moves it with buttons only.
5. `JourneyTest` passes, with its reopening part changed to match (1). Back can reverse halfway, and Reduce Motion fades.

## Stop and ask Marco when

- a saved place could be lost, or the file needs a new format number
- cards make Forecast or search wait
- something needs words, a button or motion that isn't in the design
- scrolling isn't smooth, or the same problem survives two tries

## Marco's choices

1. **The Forecast tab after opening another place:** it stays on Home.
2. **Last weather right after the app starts:** a small addition to Meridian, which can't give saved weather without asking online too. Merging and tagging it there wait for his word. Until then, cards start with only the name.
3. **An old card:** "Updated 3 h ago", "Actualizado hace 3 h".
4. **Temperature:** feels-like, as on Forecast.
5. **Time and condition don't fit on one line:** the condition goes under.
6. **A long name:** smaller once, then "…".
7. **Move menu on the first and last place:** only the move that works.
8. **Several removed quickly:** one message, "2 places removed", "Quitaste 2 lugares".
9. **Only Home saved:** no Edit places button.
10. **New words:** "Couldn't save your places", "No se pudieron guardar tus lugares". For TalkBack: "Move Tokyo", "Remove Tokyo", "Tokyo, 2 of 5", and "Mover Tokyo", "Quitar Tokyo", "Tokyo, 2 de 5".

Two lines still marked proposed are already in the app, and this slice doesn't change them: Back from Places goes to Forecast, and the toolbar's glass is 75% solid over cards.
