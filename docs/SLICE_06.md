# Slice 06: Search any city

Status: approved by Marco, 2026-12-31: "Build it" ([D-054](DECISIONS.md), [D-055](DECISIONS.md)).

## Outcome

Someone types the name of any city in the world, sees it at once, looks at its weather and saves it. It works without a connection for about 32,000 cities.

## What changes

1. **The list:** cities over 15,000 people and capitals, from [GeoNames](https://download.geonames.org/export/dump/readme.txt), trimmed to name, other names in Latin letters for cities over 100,000, region, country, time zone and a position rounded to two decimals. Neighborhoods and the numbered districts of Paris and Marseille are left out. It adds about 1 MB.
2. **Matching** starts with the first letter, ignores accents and puts the biggest city first when several fit equally well. Country names follow the phone's language.
3. **Open-Meteo's search** is asked only when the list has no match, after a pause in typing and from three letters on.
4. **Any city can be saved.** The app keeps what it needs to show it again without the list. Places saved by older versions stay.
5. **The look** in [Places and search](PLACES_AND_SEARCH.md#search): glass, rows with the clock, the best match by the field with "Select", and the keyboard's action key opening it.
6. **Before typing:** Popular and Recent, four rows in all.
7. **"Updated just now"** in place of "Updated 0 min ago".

## Limits

- City names show as GeoNames writes them, mostly in English. "Londres" finds London, but the row says London. GeoNames keeps names by language in a 205 MB file, so that's a separate decision.
- Meridian shares one limit, ten units a minute, between weather and search. A forecast takes about three and a search one, so search asks at most twice a minute.
- Phones with old time zone data can find Kyiv, but Meridian may refuse its forecast there, because it reads the time zone itself. That needs a fix in Meridian.

## Not in this slice

- Places' sky cards, removing and reordering places. Removing comes next, because a place added by mistake can't be taken out yet.
- The sheet growing out of the Search button, the phone's location, and typing coordinates.

## Build

Each step is its own pull request, on top of #43.

1. The list, matching, and saving any city. Saved places are at risk, so another session reviews it.
2. The online search, with its entry in [Data and privacy](DATA_AND_PRIVACY.md). Another session reviews it.
3. The look, Popular and Recent, and the words.

## Done when

- Tests: an old file of saved places opens with every place, a saved city survives a restart and a damaged file, two cities with one name stay apart, and a name in Spanish finds its city. No test uses the network.
- The release build runs with the list inside.
- Marco has tried it on his phone.
