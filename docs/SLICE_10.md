# Slice 10: Official warnings and heavy rain

Status: approved by Marco, 2027-01-01: "Merge the plan", with all eight choices ([D-066](DECISIONS.md)). He asked for it after a downpour in Tijuana that Solstice called Cloudy, with "Take an umbrella". Nothing here is built, and building starts when he says so. Numbers in parentheses point to [his choices](#marcos-choices).

## Outcome

On a morning like Jan 1, someone opens Solstice and reads the official warning first, and under it that the rain will be heavy and from when to when.

## What happened on Jan 1

- **Warnings:** the app never asks for them. Meridian `v0.1.0-alpha.2`, which is already in the app, can get SMN's rain warnings for Mexico and every NWS warning for the US.
- **Strength:** Forecast has one sentence for any rain. Outlook already says "Heavy rain" from 7.6 mm in an hour.
- **Hours:** Forecast reads the next six hours and skips the one under way. At 1:11 PM it couldn't say anything about rain from 1 to 2, even if the forecast had it. Rain from 2 PM couldn't show before 8 AM.

**Not known yet:** whether SMN's feed had a warning for Tijuana that day, and whether the app's forecast reached 7.6 mm. The weather sites can't be reached from where this was written. Press that morning said SMN rated the storm [extreme, with 75 to 150 mm](https://puntonorte.info/2027/01/01/gobierno-de-sheinbaum-advierte-severidad-extrema-en-la-tormenta-de-hoy-en-bc/), which isn't proof that the feed had it. Step 1 answers both.

**This plan doesn't fix "Cloudy".** What the sky is doing right now needs live rain data, which is being decided apart.

## What changes

### Heavy rain on Forecast

1. **One rule for rain.** Forecast shows what Outlook says about today's rain or storm, from the same code and with the same words. So they can't disagree.
2. **The rest of the day, not six hours (3).** Rain before 11 PM shows from the morning. At night only rain that's falling or starts within the hour gets a card. Marco approved both in [Slice 09](SLICE_09.md#your-day).
3. **The hour under way counts,** on Forecast and Outlook. If the forecast has rain in it, the card treats it as raining, as the [rain card](RAIN_CARD.md#when-the-full-card-shows) already decides.
4. **The limit stays 7.6 mm in an hour,** the AMS value the [rain card](RAIN_CARD.md#graph) uses.

| Forecast, when | It says | Words |
| --- | --- | --- |
| Heavy rain later today | Take an umbrella. Wear boots. Heavy rain from 2 to 7 PM, so go out before 2. 80% chance | Approved |
| The same, with an official warning showing (4) | Take an umbrella. Wear boots. Heavy rain from 2 to 7 PM. 80% chance | Approved, without "so go out before 2" |
| Raining, and it will be heavy (5) | Take an umbrella. Wear boots. Heavy rain until 7 PM | Approved with this plan |
| Lighter rain later today | Take an umbrella. Rain from 2 to 7 PM. 60% chance | Approved |
| A storm | Stay indoors from 4 to 7 PM. A storm is likely. 60% chance | Approved |

### Official warnings

1. **Forecast asks for warnings** together with the forecast, for the open place and the preview. Places' cards don't ask.
2. **The card and its sheet** follow [Alerts and messages](ALERTS_AND_MESSAGES.md#the-warning-card): first under the sun path, tinted glass from severe up, plain glass below that. It can't be turned off (1).
3. **The title is the agency's own:** "Aviso de Lluvias" from SMN, "Flood Watch" from NWS. SMN gives every warning that same title, so its amounts and its advice are in the sheet.
4. **An end time only when the agency gives one (6).** SMN says when its message expires, not when the rain ends.
5. **A warning leaves when it expires,** also without a connection. If its agency doesn't answer, it stays until then.
6. **If the agency of the place's own country doesn't answer,** a line by the credits says so (7). No warnings and no answer never look the same.

## What the code has to handle

Read in Meridian's code on Jan 1, not run.

- **SMN's list may need two readings.** Meridian reads the notices of the last 7 days, 20 at a time, and keeps them only while the app is open. SMN published 471 in the 146 days up to Dec 5, about 23 a week, so the first reading after opening the app can fail. The app then asks once more, which covers 40. Step 1 measures it.
- **Tijuana will always look half answered.** It's 0.7 km from the border, so Meridian asks both agencies, and NWS refuses points in Mexico. That's normal there and the app doesn't mention it. The credits show which agency answered.
- **Languages:** the official text stays in the agency's language. SMN writes in Spanish and NWS in English.

## Build

Each step is its own pull request, on top of the newest app branch at that time. Sonnet writes steps 2 to 5. Stopping after any of them leaves a working app.

| Step | What | Review by another session | Waits for |
| --- | --- | --- | --- |
| 1 | The check, with no app code: SMN's notices for Tijuana from Dec 31 to Jan 2, their level and size, how many the list holds in 7 days, and the rain Open-Meteo forecast that morning for that afternoon | No | |
| 2 | Heavy rain on Forecast, in `weather/` and the advice card. Update the wiki | No | |
| 3 | Getting the warnings, in `weather/`, with nothing on screen. The privacy page gets a table for each agency (2) | Yes, Opus. New recipients | 1 |
| 4 | The warning card. Update the wiki | No | 3 |
| 5 | The warning sheet. It opens with a fade, like the moon's first version | No | 4 |

Step 2 is the smallest useful one and doesn't depend on the check.

**With [Slice 09](SLICE_09.md):** this goes first. Step 2 builds the rain and storm part of its steps 1 and 2, and that engine keeps it. Snow, clothes, rain twice a day and learning stay there. Its order already starts with official warnings.

**With [Slice 08](SLICE_08.md):** the two sheets share how they open, close and change height. Whichever comes first builds it.

## Limits

- No new permission, and no asking while the app is closed.
- SMN gets no location: the phone downloads the national list. NWS gets the place rounded to two decimals, in the US and within 5 km of the border.
- Solstice never rewords a warning and never presents itself as an emergency service.
- Nothing goes on Marco's phone before "use my phone".

## Not in this slice

- Radar, minute-by-minute rain and "Cloudy" during a downpour.
- Notifications. They need the background work of Slice 09's step 5.
- Warnings on Outlook and on Places' cards, the switch in Settings, and very high UV.
- The rain card with its graph.

## Done when

1. Step 1's answers are written here.
2. `ForecastTest` covers 7.5 and 7.6 mm, rain in the hour under way, heavy rain seven hours away, rain at 3 AM, a storm, and Forecast and Outlook agreeing on today.
3. One test uses Meridian's recorded SMN notice and made-up answers: each level, three at once, expired, offline, a first reading that fails, one agency silent, and a place with no coverage.
4. Previews show the card for each level, three at once and 200% text. Text keeps 4.5:1 on all 17 skies.
5. TalkBack reads the level first, and Reduce Motion fades.

## Stop and ask Marco when

- the check finds no warning for Tijuana on Jan 1, or a level that would have shown as plain glass
- that morning's forecast was under 7.6 mm, because then the heavy rain card would have missed it too
- something needs words, a color or a button that isn't here

## Marco's choices

He said yes to all eight.

1. **The warning card and its sheet pass,** as drawn on [Dec 27](references/alerts.jpg). Messages and UV on that page stay pending.
2. **Two new places the phone connects to:** SMN, and NWS for the US and the border. As with any website, they see the phone's internet address. He had approved both for Meridian, and now for Solstice.
3. **Rain for the whole day on Forecast now,** without waiting for the rest of Slice 09.
4. **No "so go out before 2" while an official warning shows.** Telling someone to hurry out could go against the warning.
5. **New sentence:** "Heavy rain until 7 PM", "Lloverá fuerte hasta las 7 PM".
6. **No end time on SMN's warnings.** The card says only the level and the agency.
7. **New line:** "Couldn't check for official warnings", "No se pudo revisar si hay avisos oficiales".
8. **Words for the level:** "Extreme", "Severe", "Moderate", "Minor", "Level not given", and "Extremo", "Severo", "Moderado", "Menor", "Sin nivel". In the sheet, when the language isn't the app's: "The agency wrote this in Spanish", "La agencia escribió esto en inglés".

"2 more warnings", "2 avisos más" is already approved.

## Sources

- The app at `115d835`: `Advice.kt`, `DayAdvice.kt`, `Forecast.kt`, `MeridianSource.kt`, `MeridianMapping.kt`, `ForecastScreen.kt`, `AdviceTimeline.kt`.
- Meridian `v0.1.0-alpha.2`: its alert code, [alerts spec](https://github.com/INFORMATION89/Meridian-Engine/blob/v0.1.0-alpha.2/docs/specs/M3_ALERTS.md) and recorded SMN notice, from Dec 2. That one forecast 50 to 75 mm and was marked moderate.
- Marco's screenshots from Jan 1, 1:11 PM.
