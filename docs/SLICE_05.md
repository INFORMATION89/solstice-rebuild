# Slice 05: Live weather

Status: approved by Marco, 2026-12-31 ([D-047](DECISIONS.md)). Built on `claude/live-weather`. It ran on Marco's phone on 2026-12-31, with and without a connection.

## Outcome

Someone opens Solstice and sees the real weather for their saved places, on Forecast and Outlook, with where it comes from and how old it is. Without a connection they see the last forecast, marked as old.

## What Meridian v0.1.0-alpha.2 gives

Read from its code at `7f98357`, not from a live test. Its Android package check passed on that commit.

| Solstice needs | In this version |
| --- | --- |
| Now, hours and 10 days, feels-like by the hour | Yes |
| Chance and amount of rain, by hour and day | Yes, in `forecast()`. Not in `blend()`, so Solstice uses `forecast()` |
| UV, wind, gusts, sunrise and sunset | Yes |
| Place search | Yes |
| Last forecast offline | Yes, up to 7 days, outside phone backups |
| Official alerts | Mexico and the United States |
| Feels-like high and low of a day | No. Solstice takes them from that day's hours, only when all of them are known |
| Weather of past days | No |
| Moon phase | No. Solstice can compute it from the date |
| Air quality | No |
| Rain by the minute | No |

## What changes

1. **Real weather** on Forecast and Outlook for the places the app already has. Samples stay in tests and previews only.
2. **Refresh:** when a place opens and its forecast is over 15 minutes old.
3. **States:** loading, no connection with an old forecast, and no connection with nothing saved, as in [Forecast screen](FORECAST_SCREEN.md#states) and [Outlook screen](OUTLOOK_SCREEN.md#states). Any sentence that isn't in [Copy](COPY.md) yet goes to Marco first.
4. **Credit:** the source and its link wherever the weather shows.
5. **Past days:** the app keeps each day's high and low for 30 days, on the phone only.

An hour's rain in Meridian covers the hour before its time. Solstice moves it, or every rain card would be an hour late.

## Filled in while building

- **A day's icon** comes from its own hours: a storm, snow or rain of at least 0.2 mm in an hour, or else the usual daytime weather. Open-Meteo names a day after its worst hour, so a sunny day said "Fog".
- **A day with real rain is never called dry,** even when the chance is low.
- **One request per refresh.** Meridian allows about three a minute and counts failed ones, so asking twice made "Try again" fail for up to a minute.
- **Meridian doesn't say why it returns saved data,** so the app asks Android whether there's a connection (Marco, 2026-12-31, D-048).
- **While the app is open,** the hour and the age move on each minute. It asks for new weather by itself after 15 minutes, or 5 after being offline.
- **Old means more than an hour old.** Until then, only the "Updated" line shows the age.
- **Today's dangerous heat card** goes away once no hour left feels like 39°.

## What people will notice

- Umbrella, storm and dangerous heat cards work from the first day.
- The clothes cards compare with the three days before. In the first days after installing, fewer of them show.
- Between 25° and 27°, no hot or warm card shows until the app has a month of highs for that place.

## Privacy and terms

- The app asks for internet access for the first time.
- **Open-Meteo** gets the place's coordinates, rounded to about 1 km, and the phone's internet address. Marco said yes, and the written review is in [Data and privacy](DATA_AND_PRIVACY.md#open-meteo-reviewed-2026-12-31).
- Open-Meteo is free only for non-commercial use. Subscriptions, ads or selling Solstice would need a paid plan or another source.

## Not in this slice

- Search for any city, the phone's location, and official alerts. Each comes after, in that order (proposed).
- Air quality, the rain countdown, and pull to refresh, which is still on hold.

## Risks

- Meridian's release is a draft. Its file would be copied into Solstice's public repository, so anyone could download it.
- Meridian says its shrunk release builds are untested. Solstice's release build has to be tried with it.

## Done when

- Tests with recorded answers cover missing hours, a place in another time zone, a clock change, no connection, an old forecast and rain moved to the right hour.
- The release build and lint pass, and another session has reviewed the permission, the network use and the new dependencies.
- Marco has seen real weather for Tijuana on his phone.

Stop if a card would need a number Meridian doesn't give. Leave it out and report it.
