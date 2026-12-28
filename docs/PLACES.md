# Places, search and travel

## Home (2026-11-22, refined 2026-11-25)

- Home is the current device location by default. Without location access, Solstice asks the person to choose a place, which becomes Home. A fixed Home is a choice in Settings › Places.
- Two modes, kept separate from travel:
  - **Follow device location:** Forecast follows the device's reliable location.
  - **Fixed place:** Forecast stays on the chosen Home wherever the phone is.
- If location permission is denied or revoked, keep the Home setting and the last known forecast, and say that location isn't updating. Never switch "follow device location" to a fixed place on the person's behalf. Resume following when permission and a reliable location return. With no known place at all, ask the person to choose one.
- Approximate location is enough. Ask for approximate and precise together, work with approximate only, and never ask again for precise. No background location for basic weather.
- If no reliable locality name exists, show "Current location". Never show coordinates or guess a name.

## Places list

- A plain saved list the person can reorder. No star (2026-11-22).
- Reorder works by drag with an accessible alternative (move up, move down). Floating Places motion is in [Look and feel](LOOK_AND_FEEL.md#signature-interactions).
- Show the place's local time and signed offset together only when its local time differs from the phone's. Compare both at the same instant and keep fractional offsets. Use one shared place-time component for saved places and previews (2026-12-17, confirmed by Marco 2026-12-26).

### Forecast header

| Place | Same time as the phone | Different time from the phone |
| --- | --- | --- |
| Home, saved place or preview of a saved place | Omit the time row | Local time and signed offset |
| Unsaved preview | Visiting alone | Visiting, local time and signed offset |

Different time zones can share an offset. A sample's timestamp can differ from the phone's current clock even in the same city. Compare offsets at the sample instant. With no valid instant, omit the clock and keep Visiting for an unsaved preview. Leave no gap for an omitted row. Hourly forecast labels still use the place's time.

## Travel (2026-11-25)

- Travel changes only how Places looks. It never decides what Forecast shows.
- Away from Home, the current location appears at the top of Places for the time being. Home stays in the list, marked "Home", with its local time. Other places keep their order. This doesn't change the saved order, and the temporary entry disappears on return.
- The current location is never saved on its own. The person can choose Add to Places. If an equivalent place is already saved, open that one instead of adding a duplicate.
- Open: distance and time thresholds, and hysteresis, for deciding the person is travelling. Research and agree them before building.
- Slice 01 has no automatic location switching.

## Search (2026-11-22 and 2026-12-17)

- Search opens from the toolbar's contextual button, with the field at the bottom and a smooth keyboard handoff.
- Results disambiguate places (city, region, country). Clear and no-results states are designed. No results suggests a nearby city or typing coordinates.
- The reference capture shows recents with Clear, local clocks and offsets above the field. Keeping recents and offering suggestions each need their own decision (open).
- Choosing a result opens a **preview** with Cancel and Add, like Apple Weather. "Visiting" marks only a preview of a place that isn't saved. Cancel returns to the search with the query intact. Add saves once, never replaces Home and never duplicates.
- Back and pull-to-dismiss restore where the person came from.
- Open: the old place window had a Pin accessory in the toolbar. Reconcile it with Cancel and Add before designing the place window.

## Calendar weather

Lives in Outlook. See [Outlook](OUTLOOK.md#calendar-weather).
