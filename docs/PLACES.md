# Places, search and travel

## Home (2026-11-22, changed 2026-12-28)

- **Solstice remembers Home as a real place** (Marco, 2026-12-28). It stays the same when you travel.
- **How it learns it:** the first place it finds becomes Home. If you spend a long time somewhere else, it asks once whether you moved. You can change Home in Settings › Places, and on Places itself (Marco, 2027-01-01, [D-065](DECISIONS.md)). How long that is, and the words it uses, are open.
- Without location access, Solstice asks the person to choose a place, which becomes Home.
- **What Forecast shows:**
  - **Where you are**, by default. It follows the device's reliable location.
  - **Always Home**, as a choice in Settings › Places. Forecast stays there wherever the phone is.
- If location permission is denied or revoked, keep Home and the last known forecast, and say that location isn't updating. Never switch Forecast to always Home on the person's behalf. Resume following when permission and a reliable location return. With no known place at all, ask the person to choose one.
- Approximate location is enough. Ask for approximate and precise together, work with approximate only, and never ask again for precise. No background location for basic weather.
- If no reliable locality name exists, show "Current location". Never show coordinates or guess a name.

### The main place, open

Marco, 2027-01-01 ([D-063](DECISIONS.md)): "we haven't seen how we are gonna set the main place right?"

- **In the app today** the main place is fixed to Tijuana in the code, for everyone. It can't be found, chosen or changed.
- **Written down, but never drawn for him:** the first place found or picked becomes Home, and Settings › Places changes it. That needs the [first screen](SETTINGS_AND_ONBOARDING.md#onboarding) and [Settings](SETTINGS_SCREENS.md), and neither is built.
- **Tapping its card on Places goes to the Forecast tab,** which already shows it (Marco, 2027-01-01, [D-064](DECISIONS.md)). The build still opens a second page, as for any other place.
- **It can be changed on Places too,** not only in Settings (Marco, 2027-01-01, [D-065](DECISIONS.md)).
- **Left open for a design session** (Marco, 2027-01-01): "Leave open for design session on how current location and main place behave in the places tab". Don't decide or build these before it:
  - What happens to the old main place when you pick a new one. An idea to bring: it stays in the list, right under the new one, so no place is lost.
  - Where the choice sits on Places, and its words. An idea to bring: the menu in [Edit places](PLACES_AND_SEARCH.md#editing-places).
  - How the place you're in shows on Places, at home, [away](#travel-2026-11-22-confirmed-2026-12-28), and with Forecast set to always Home.
  - What tapping the main place's card does while you're away, because Forecast then shows where you are. At home it goes to the Forecast tab ([D-064](DECISIONS.md)).

## Places list

- A plain saved list the person can reorder. No star (2026-11-22).
- A place's local time shows wherever it differs from the phone's, saved or previewed, from one shared place-time component. The top line of a window combines Visiting, local time and the signed offset from the phone. Keep fractional offsets (2026-12-17).
- Opening a place from its card doesn't change the Forecast tab, which stays on Home (Marco, 2027-01-01).
- Places opens at the top every time you come back to it (Marco, 2026-12-28).
- Each place shows its high and low, and says "tomorrow" or "yesterday" when its date isn't the phone's (Marco, 2027-01-01).
- Home always stays first and can't be moved or removed from the list (Marco, 2027-01-01).
- **Edit places** lets anyone remove and move places without a swipe or a drag ([how](PLACES_AND_SEARCH.md#editing-places), Marco, 2027-01-01). Swiping to remove and holding to drag stay. Floating Places motion is in [Look and feel](LOOK_AND_FEEL.md#signature-interactions).

## Travel (2026-11-22, confirmed 2026-12-28)

- Away from Home, Forecast switches to where you are by itself. Home goes to the top of Places, marked "Home", with its local time. It all goes back when you return.
- The place you're in has no card in Places, because Forecast already shows it. If you had saved it, its card stays in its usual spot.
- Other places keep their order, and the saved order never changes.
- With Forecast set to always Home, how Places shows where you are is open.
- This replaces the Nov 25 rule that put the current location on top.
- The current location is never saved on its own. The person can choose Add to Places. If an equivalent place is already saved, open that one instead of adding a duplicate.
- **Away means a different city** (Marco, 2026-12-28). Moving around your own city changes nothing. It switches after a little while in another city, so driving through one doesn't count. The exact time and distance are open. Research and agree them before building.
- Slice 01 has no automatic location switching.

## Search (2026-11-22 and 2026-12-17)

- Search opens from the toolbar's contextual button, with the field at the bottom and a smooth keyboard handoff.
- Results disambiguate places (city, region, country). Clear and no-results states are designed. No results suggests a nearby city or typing coordinates.
- The reference capture shows recents with Clear, local clocks and offsets above the field. Solstice keeps recents and offers popular cities ([decided 2026-12-28](PLACES_AND_SEARCH.md#before-typing)).
- Choosing a result opens a **preview** with Cancel and Add, like Apple Weather. "Visiting" marks only a preview of a place that isn't saved. Cancel returns to the search with the query intact. Add saves once, never replaces Home and never duplicates.
- Back and pull-to-dismiss restore where the person came from.
- Open: the old place window had a Pin accessory in the toolbar. Reconcile it with Cancel and Add before designing the place window.

## Calendar weather

Lives in Outlook. See [Outlook](OUTLOOK.md#calendar-weather).
