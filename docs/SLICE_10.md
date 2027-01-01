# Slice 10: Official warnings and heavy rain

Status: approved by Marco, 2027-01-01: "Merge the plan", with all eight choices ([D-067](DECISIONS.md)). He asked for it after a downpour in Tijuana that Solstice called Cloudy, with "Take an umbrella". Nothing here is built, and building starts when he says so. Later that day he approved two additions, [warnings in the forecast](#warnings-in-the-forecast) and [one story on the screen](#one-story-on-the-screen), with choices 9, 10 and 12 ([D-069](DECISIONS.md)), and then choice 11 ([D-071](DECISIONS.md)). Numbers in parentheses point to [his choices](#marcos-choices).

## Outcome

On a morning like Jan 1, someone opens Solstice and reads the official warning first, and under it that the rain will be heavy and from when to when.

## What happened on Jan 1

- **Warnings:** the app never asks for them. Meridian `v0.1.0-alpha.2`, which is already in the app, can get SMN's rain warnings for Mexico and every NWS warning for the US.
- **Strength:** Forecast has one sentence for any rain. Outlook already says "Heavy rain" from 7.6 mm in an hour.
- **Hours:** Forecast reads the next six hours and skips the one under way. At 1:11 PM it couldn't say anything about rain from 1 to 2, even if the forecast had it. Rain from 2 PM couldn't show before 8 AM.

**SMN's feed had a warning for Tijuana.** Read on SMN's site that afternoon: marked extreme, 75 to 150 mm, in force from 4 AM on Jan 1 to 4 AM on Jan 2, Tijuana time. That's about nine hours before the downpour. Tijuana falls inside its area, checked by hand from the edges of its map and not yet with Meridian.

**Not known yet:** whether the app's forecast reached 7.6 mm that morning. Step 1 answers it.

**This plan only fixes "Cloudy" when our own forecast has rain for that hour.** What the sky is doing right now needs live rain data, which is being decided apart. At 2:53 AM the same day a light drizzle fell, and Gradient's hourly forecast gave that hour 28% and no amount. If ours was the same, nothing here would have caught it: rain counts from 40% and 0.2 mm.

## What changes

### Heavy rain on Forecast

1. **One rule for rain.** Forecast shows what Outlook says about today's rain or storm, from the same code and with the same words. So they can't disagree.
2. **The rest of the day, not six hours (3).** Rain before 11 PM shows from the morning. At night only rain that's falling or starts within the hour gets a card. Marco approved both in [Slice 09](SLICE_09.md#your-day).
3. **The hour under way counts,** on Forecast and Outlook. If the forecast has likely rain in it, the card covers it, as the [rain card](RAIN_CARD.md#when-the-full-card-shows) already decides. Whether it says "until" or "likely until" is in [one story on the screen](#one-story-on-the-screen).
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

### Warnings in the forecast

Marco: "official warnings should also reflect on the forecast we show, since those come from a source that has access to data we might not have" ([D-068](DECISIONS.md)).

**The stronger of the two sets the advice, in Solstice's own words, and points to the warning (9).** The sentence never says what an agency said: the warning card has the agency's name and its exact title. Forecast and Outlook get it from the same rule, and so will the evening note.

| Our forecast for today | Warning | The advice says |
| --- | --- | --- |
| No likely rain | Rain, below [the limit](#where-it-could-rain-hard-starts) (11) | Take an umbrella. An official rain warning covers this area |
| No likely rain | Rain, from the limit up | Take an umbrella. Wear boots. It could rain hard. An official rain warning covers this area |
| Rain from 2 to 7 PM | Rain, from the limit up | Take an umbrella. Wear boots. Rain from 2 to 7 PM. 60% chance. It could rain hard. An official rain warning covers this area |
| Rain from 2 to 7 PM | Flooding, below the limit | Take an umbrella. Wear boots. Rain from 2 to 7 PM. 60% chance. An official flood alert covers this area |
| Rain from 2 to 7 PM | Flooding, from the limit up | Take an umbrella. Wear boots. Rain from 2 to 7 PM. 60% chance. It could rain hard. An official flood alert covers this area |
| No likely rain | Flooding of any level | Nothing new. The warning card says it |
| Anything | Severe thunderstorm | Stay indoors during the storms. An official thunderstorm warning covers this area |
| Any rain | Rain, below the limit | What it says today. Nothing to add |
| Heavy rain or a storm already | Rain of any level | The same |

"Flood alert" covers NWS's watches as well as its warnings, which aren't the same thing. "It could rain hard" is our own reading of the warning's amount and level, so it says "could".

- **Which warnings count (10).** They go by the agency's own name for them. From SMN, "Aviso de Lluvias". From NWS, "Flood Watch", "Flood Warning" and "Flash Flood Warning" as flooding, and "Severe Thunderstorm Warning" as a storm, because [NWS uses it](https://www.weather.gov/lwx/warningsdefined) when the storm is there or about to be. Any other warning shows on its card and changes no advice.
- **Nothing is made up.** SMN gives no hours for the rain, and its amounts are for the wettest spots in the area. So the sentence has no hours, amount or chance from a warning. The temperature, the hours and the week's icons stay as our forecast has them.
- **A warning can cover a whole state.** The sentence says "in this area", never "here". Meridian only passes on the ones whose area includes the place.
- **Which day:** SMN's count for today, for as long as they're active. NWS's count for the days between the start and end it gives.
- **Credits:** Outlook has no warning card yet, so its credits line names the agency whenever its advice comes from a warning.
- **It only adds.** A weaker warning, an expired one or none at all never lowers our own forecast.
- **Nothing says "dry" against it.** While one of these warnings is active, Outlook's "It will stay dry all week" and "Dry until Monday" don't show for the days it covers.

#### Where "It could rain hard" starts

Marco: "Yes, add and merge it" ([D-071](DECISIONS.md)). A warning reaches the limit when either of these is true:

- **Amount:** the notice states 50 mm or more. That's where SMN's own scale goes from "fuertes" (25 to 50 mm) to "muy fuertes" (50 to 75 mm).
- **Level:** it's marked severe or extreme. A notice with no amount we can read, and every NWS warning, go by this alone.

The level isn't enough because SMN marks the same rain differently: 50 to 75 mm was moderate on Dec 2 and severe for Sonora on Jan 1.

How the amount is read, from the notice's description:

| The notice says | Counts as | Reaches the limit |
| --- | --- | --- |
| "(25 a 50 mm)" | 25, the lower figure | Only by its level |
| "(50 a 75 mm)" | 50 | Yes |
| "(mayores a 250 mm)" | 250 | Yes |
| Anything else | No amount | Only by its level |

- **The figure decides, not the word.** On Sep 21 a notice said "fuertes (50 a 75 mm)".
- **With two amounts in one notice,** one that reaches 50 is enough.
- **Other wordings are never guessed.** They fall back to the level, and a level that isn't given doesn't reach the limit.

Checked on Jan 1 against the five notices saved in Meridian's tests and about 40 in SMN's feed, from September to January. All fit one of the first three rows. The feed goes back further and wasn't read whole.

### One story on the screen

**The word, the sky and the toolbar's icon can't say one thing and the cards another (12).** Today the word comes from the source's current reading, and from the hour only if that's missing. So "Cloudy" can sit above advice about rain at this same hour. The current reading comes from a model too. It isn't someone looking at the sky.

| Current reading | This hour's forecast | Under the temperature | The card |
| --- | --- | --- | --- |
| Rain | Likely rain | Rain | Heavy rain until 7 PM |
| Rain | Dry or unlikely | Rain | Take an umbrella, with no end time |
| Dry | Likely rain | **Rain likely**, on the rainy sky | Heavy rain is likely until 7 PM |
| Dry | Unlikely rain | Cloudy, or what it is | Nothing about this hour |
| Missing | Any | As with a dry reading | The same |

- **"Likely" is the [rain rule](FORECAST.md#the-rain-rule-2026-11-22),** as on the hourly card. Storms work the same way, with "Storm likely".
- **The last row fixes a mistake:** without a current reading, the app says "Rain" today even with a 5% chance.
- **Lighter rain** says the same without "heavy": "Rain until 7 PM" or "Rain is likely until 7 PM".
- **A warning alone doesn't change the word.** It's about the day, not this minute, and the card on top already says it.

## What the code has to handle

Read in Meridian's code on Jan 1, not run.

- **SMN's list may need two readings.** Meridian reads the notices of the last 7 days, 20 at a time, and keeps them only while the app is open. SMN published 471 in the 146 days up to Dec 5, about 23 a week, so in a busy week the first reading after opening the app can fail. The app then asks once more, which covers 40. On Jan 1 the feed had 5 from the last 7 days, so one reading was enough.
- **Tijuana will always look half answered.** It's 0.7 km from the border, so Meridian asks both agencies, and NWS refuses points in Mexico. That's normal there and the app doesn't mention it. The credits show which agency answered.
- **Languages:** the official text stays in the agency's language. SMN writes in Spanish and NWS in English.

## Terms

Read on 2027-01-01, except SMN's. The plan fits them while Solstice stays [free, with no ads or subscriptions](PRODUCT.md).

| Source | What Solstice may do | Credit it shows |
| --- | --- | --- |
| [NWS](https://www.weather.gov/disclaimer) | Use its warnings freely, they're public domain. Its name goes only beside its unchanged text or a link. No logo, no changed text shown as official, and nothing that looks like an endorsement | "Alerts: US National Weather Service, public domain" |
| SMN. Its page couldn't be opened that day, so this comes from [Meridian's spec](https://github.com/INFORMATION89/Meridian-Engine/blob/v0.1.0-alpha.2/docs/specs/M3_ALERTS.md), read on 2026-12-06 | Use its notices under CC BY 4.0, always with credit. Never pose as an official channel, and no needless automatic requests | "Avisos: Servicio Meteorológico Nacional (SMN), CC BY 4.0" |
| [Open-Meteo](https://open-meteo.com/en/terms) | Already in [Data and privacy](DATA_AND_PRIVACY.md#open-meteo-reviewed-2026-12-31) | The same as today |
| [AccuWeather](https://developer.accuweather.com/documentation/terms-of-use) | Nothing in this plan. Section 7 forbids mixing its data with other weather data, rating it, or using it to improve any AI | None |

- **AccuWeather's data is never mixed in,** used as a yardstick or used to tune our forecast. Step 1 compares only free models with each other and with SMN's notices.
- **To ask Open-Meteo before release:** its limit of under 10,000 calls a day counts by internet address and by application. The page doesn't say if all of an app's phones count together.

## Build

Each step is its own pull request, on top of the newest app branch at that time. Sonnet writes steps 2 to 6. Stopping after any of them leaves a working app.

| Step | What | Review by another session | Waits for |
| --- | --- | --- | --- |
| 1 | The check, with no app code. Done on Jan 1: [SMN's notice for Tijuana](#what-happened-on-jan-1), how its notices word the amount, and how many the list holds in 7 days. Left: any notice for Tijuana on Jan 2, and the rain that Open-Meteo, and each free model behind it, forecast that morning for that afternoon. It shows if another model saw the heavy rain ours missed. Nothing goes into Meridian without passing a test and Marco's yes | No | |
| 2 | Heavy rain on Forecast, in `weather/` and the advice card, and one story on the screen. Update the wiki | No | |
| 3 | Getting the warnings, in `weather/`, with nothing on screen. The privacy page gets a table for each agency (2) | Yes, Opus. New recipients | 1 |
| 4 | The warning card. Update the wiki | No | 3 |
| 5 | Warnings in the forecast, on Forecast and Outlook. Update the wiki | No | 2, 4 |
| 6 | The warning sheet. It opens with a fade, like the moon's first version | No | 4 |

Step 2 is the smallest useful one and doesn't depend on the check.

**With [Slice 09](SLICE_09.md):** this goes first. Step 2 builds the rain and storm part of its steps 1 and 2, and that engine keeps it. Snow, clothes, rain twice a day and learning stay there. Its order already starts with official warnings.

**With [Slice 08](SLICE_08.md):** the two sheets share how they open, close and change height. Whichever comes first builds it.

## Limits

- No new permission, and no asking while the app is closed.
- SMN gets no location: the phone downloads the national list. NWS gets the place rounded to two decimals, in the US and within 5 km of the border.
- Solstice never rewords a warning and never presents itself as an emergency service.
- Nothing goes on Marco's phone before "use my phone".

## Not in this slice

- Radar, minute-by-minute rain, and "Cloudy" when our own forecast is dry too.
- Notifications. They need the background work of Slice 09's step 5.
- The warning card on Outlook and warnings on Places' cards, the switch in Settings, and very high UV.
- The rain card with its graph.

## Done when

1. Step 1's answers are written here.
2. `ForecastTest` covers 7.5 and 7.6 mm, rain in the hour under way, heavy rain seven hours away, rain at 3 AM, a storm, and Forecast and Outlook agreeing on today.
3. One test reads the amount from the five SMN notices saved in Meridian's tests, copied with their CC BY 4.0 credit: 50, 25, 75, 50 and 75 mm. It also has "mayores a 250 mm", a wording that doesn't match, and a notice that goes by its level alone.
4. One test uses Meridian's recorded SMN notice and made-up answers: each level, three at once, expired, offline, a first reading that fails, one agency silent, and a place with no coverage.
5. Previews show the card for each level, three at once and 200% text. Text keeps 4.5:1 on all 17 skies.
6. TalkBack reads the level first, and Reduce Motion fades.
7. `ForecastTest` has each row of the advice table in [warnings in the forecast](#warnings-in-the-forecast) and the one in [one story on the screen](#one-story-on-the-screen), and a warning that expires.

## Stop and ask Marco when

- that morning's forecast was under 7.6 mm, because then the heavy rain card would have missed it too
- something needs words, a color or a button that isn't here
- a source changes its terms, or the plan needs something they don't allow

## Marco's choices

He said yes to all twelve.

1. **The warning card and its sheet pass,** as drawn on [Dec 27](references/alerts.jpg). Messages and UV on that page stay pending.
2. **Two new places the phone connects to:** SMN, and NWS for the US and the border. As with any website, they see the phone's internet address. He had approved both for Meridian, and now for Solstice.
3. **Rain for the whole day on Forecast now,** without waiting for the rest of Slice 09.
4. **No "so go out before 2" while an official warning shows.** Telling someone to hurry out could go against the warning.
5. **New sentence:** "Heavy rain until 7 PM", "Lloverá fuerte hasta las 7 PM".
6. **No end time on SMN's warnings.** The card says only the level and the agency.
7. **New line:** "Couldn't check for official warnings", "No se pudo revisar si hay avisos oficiales".
8. **Words for the level:** "Extreme", "Severe", "Moderate", "Minor", "Level not given", and "Extremo", "Severo", "Moderado", "Menor", "Sin nivel". In the sheet, when the language isn't the app's: "The agency wrote this in Spanish", "La agencia escribió esto en inglés".
9. **A warning changes the advice,** in Solstice's own words. New sentences:

   | English | Español |
   | --- | --- |
   | An official rain warning covers this area | Hay un aviso oficial de lluvia en esta zona |
   | It could rain hard | Podría llover fuerte |
   | An official flood alert covers this area | Hay una alerta oficial de inundación en esta zona |
   | An official thunderstorm warning covers this area | Hay un aviso oficial de tormenta eléctrica en esta zona |

10. **Only rain, flood and storm warnings change it.** Wind, cold, heat and the rest show on their card.
11. **"It could rain hard" and the boots start at 50 mm, or at severe.** Either one is enough. Below both, only the umbrella. He first saw "severe and up" alone, and asked how to fix that SMN marks the same rain differently.
12. **"Rain likely" under the temperature** when the current reading is dry and this hour's rain is likely: "Rain likely", "Lluvia probable", "Storm likely", "Tormenta probable". On the card: "Heavy rain is likely until 7 PM", "Es probable que llueva fuerte hasta las 7 PM", "Rain is likely until 7 PM", "Es probable que llueva hasta las 7 PM", and "Rain until 7 PM", "Lloverá hasta las 7 PM". The other way is to keep "Cloudy" above that same card.

"2 more warnings", "2 avisos más" is already approved.

## Sources

- The app at `115d835`: `Advice.kt`, `DayAdvice.kt`, `Forecast.kt`, `MeridianSource.kt`, `MeridianMapping.kt`, `ForecastScreen.kt`, `AdviceTimeline.kt`.
- Meridian `v0.1.0-alpha.2`: its alert code, [alerts spec](https://github.com/INFORMATION89/Meridian-Engine/blob/v0.1.0-alpha.2/docs/specs/M3_ALERTS.md) and recorded SMN notice, from Dec 2. That one forecast 50 to 75 mm and was marked moderate.
- [SMN's feed](https://smn.conagua.gob.mx/tools/PHP/feedsmn/cap.php), read on Jan 1 at 2:43 and 2:50 PM in Tijuana, and its two notices for that day. Servicio Meteorológico Nacional, CC BY 4.0.
- Marco's screenshots of Solstice and Gradient from Jan 1, 2:53 AM and 1:11 PM.
- NWS: [what each watch and warning means](https://www.weather.gov/lwx/warningsdefined).
