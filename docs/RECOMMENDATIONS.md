# Recommendations and how Outlook uses them

Status: draft for Marco, 2026-12-27. Only lines marked decided are in force. The rest is proposed. Nothing here is built.

## Decided

- **What it advises in 1.0:** what to take, what to wear and when to go (Marco, Dec 27). Activity ideas come later.
- **When it speaks:** in advance and also right before (Marco, Dec 27).
- **Calendar:** it uses the calendar on the phone to know where and when you'll be out (Marco, Dec 27). It's in 1.0.
- **Outlook leads with the action.** The weather data comes second (Marco, Dec 27).
- **The look:** the condition tints the card, and the card stays glass with no grain (Marco, Dec 27).
- **The page:** plain white in light mode and plain black in dark mode, no sky (Marco, Dec 27).
- **The layout:** advice on a line, then the week's temperatures (Marco, Dec 27).

## What was already written

| Question | Answer today | Where |
| --- | --- | --- |
| Who gives advice | Solstice. Meridian only supplies weather facts and events (decided Nov 26) | [PRODUCT](PRODUCT.md), [Meridian ADR-0002](https://github.com/INFORMATION89/Meridian-Engine/blob/main/docs/decisions/ADR-0002-application-owned-recommendations.md) |
| Where it shows | What to wear on Forecast, and days ahead on Outlook (decided) | [FORECAST](FORECAST.md), [OUTLOOK](OUTLOOK.md) |
| How it's worded | Action, then reason, then time (decided Nov 25) | [COPY](COPY.md) |
| When it shows | Around the person's own routine, learned on the phone (decided) | [OUTLOOK](OUTLOOK.md) |
| When rain counts | 40% chance and 0.2 mm in an hour (decided Nov 22) | [FORECAST](FORECAST.md) |
| Which clothes at which temperature | Not written | |
| Which advice wins | "The most relevant", with no order given | [OUTLOOK](OUTLOOK.md) |
| How far ahead advice goes | Not decided | |
| Calendar | Optional and read-only, filtered on the phone (decided Nov 26) | [OUTLOOK](OUTLOOK.md) |

There is no code for it in the rebuild yet.

## Outlook in one line

Each card says what to do about the days ahead. The weather that explains it comes second.

## What a card says

1. **What to do**, as the title: "Take an umbrella".
2. **Why and when**, one or two lines: "Heavy rain from 2 to 7 PM, so go out before 2".
3. **The chance**, on rain advice: "80% chance" (Marco, 2026-12-28). It comes from the forecast. With no chance in the data, leave it out.

The rest of the data sits in the week card at the end of the page. A day with nothing to do gets no card. The plain text beside the line covers it: "Dry until Monday afternoon". How it looks is in [Outlook screen](OUTLOOK_SCREEN.md).

### A sample week

| When | On the page | Why and when |
| --- | --- | --- |
| Tonight | Card: Take a jacket to dinner, or "Take a jacket if you go out" with no event | It feels like 11° by 10 PM |
| Until Monday | Beside the line: Dry until Monday afternoon | |
| Monday | Card: Take an umbrella | Wear boots. Heavy rain from 2 to 7 PM, so go out before 2 |
| The rest | Beside the line: Dry again from Tuesday. Friday may be stormy, but that could still change | |
| The week | Temperatures and weather for each day | |

## How the advice is chosen

1. **Collect.** Meridian's facts for when and where you'll be out: feels-like, rain, UV, gusts and official warnings. Calendar events come first, then your usual routine, then the whole day.
2. **Match.** Each rule below that fires makes one piece of advice.
3. **Order.** Safety first, then what to take, what to wear, protection from the sun, and the best time to go.
4. **Combine.** Things that go together become one sentence: "Take a jacket and an umbrella". One card for each day, two actions at most.
5. **Soften or stay quiet.** If the forecast is unsure or far away, say less. If nothing fires, say nothing.

The same rules feed What to wear on Forecast and the evening note, so the three never disagree.

## Starting rules

| Advice | When | Where the value comes from |
| --- | --- | --- |
| Official warning | From severe up | Decided, [ALERTS](ALERTS.md) |
| Umbrella or rain jacket | The rain rule is met while you're out | Decided, [FORECAST](FORECAST.md) |
| Boots too | The rain is heavy | Starting value, to confirm with Marco |
| Short sleeves | Feels like 24° or more | [Research](#where-the-clothing-temperatures-come-from), Marco's pick, Dec 28 |
| Long sleeves | Feels under 24° | Same |
| Jacket | Feels under 18° at any time you're out | Same |
| Winter coat | Feels under 8° | Same |
| Sunscreen | UV 3 or above | Decided by Marco, Dec 28. The WHO advises protection from 3 |
| Watch the wind | Gusts of 50 km/h or more | [FORECAST](FORECAST.md) |
| Go before or after | Part of the day is dry and part isn't | Kind of advice decided Dec 27, timing from the rain rule |

### Where the clothing temperatures come from

- **Sleeves and jacket:** a [Weathernews survey](https://weathernews.jp/news/202610/060141/) with 58,000 answers across Japan. Half chose short sleeves from 24°, and 75% chose a jacket below 18°.
- **Coat:** Weathernews' [clothing guide](https://weathernews.jp/news/202610/280271/) starts winter coats at 8°. The [UTCI scale](https://climate-adapt.eea.europa.eu/en/metadata/indicators/thermal-comfort-indices-universal-thermal-climate-index-1979-2019) puts the start of cold stress close by, at 9°.
- **Limits:** the survey used the average daytime air temperature in autumn, and Solstice uses feels-like. No garment numbers for Mexico or the United States turned up. Check them with testers there.
- Name only the warmest thing needed. Under 8° it's the coat, not the coat and the jacket.

### What a wider study changed (2026-12-28)

Marco asked to check more places and climates, then adjust. The biggest new source is [RUROS](https://zenodo.org/records/14275070), an open survey (CC BY 4.0) of people outdoors in seven European cities in 2001 and 2002. We worked out ourselves when people there wore more, from 9,145 answers. "Jacket" below means clothes about as warm as a shirt and a jacket together, which is 1.0 on the survey's scale.

| Place | Half wear a jacket or more below | Source |
| --- | --- | --- |
| Japan | 18° (75% below it, 48% above it) | Weathernews |
| Greece | 16° | RUROS |
| Italy, Milan | 19° | RUROS |
| United Kingdom | 17 to 18° | RUROS |
| Germany, Kassel | 18° | RUROS |
| Switzerland, Fribourg | 3° | RUROS. Far from the rest, and we don't know why |

- **Jacket under 18° stays.** Five of the six places land within 2° of it.
- **Winter coat under 8° stays, with less certainty.** Half of the people wore clothes clearly warmer than a jacket (1.3 or more) below 5° in the United Kingdom, 8° in Greece, 10° in Germany and 15° in Italy.
- **No different advice for men and women.** At the same temperature they wore almost the same amount. This corrects the reason given in the [first review](DESIGN_REVIEW.md).
- **Hot places get 2° more (proposed).** In Mérida, people were comfortable outdoors from 21.8°. In Ensenada, it was from 19.4° ([Mexican study, 2022](https://www.redalyc.org/journal/404/40475446006/)). So where Home has averaged 25° or more for the last 30 days, the jacket starts under 20° and long sleeves under 26°. The 25° is a starting value.
- **It goes by Home, not by where you are (proposed).** What someone is used to travels with them.
- **Season matters too.** Between 15° and 21°, people wore more in autumn than in summer in the three countries with both. No rule for it yet, because the size of the change isn't clear.
- **A "feel the cold more" setting stays out of 1.0 (proposed).** Testers will show if it's needed.
- **Limits:** the clothing numbers use air temperature, and Solstice uses feels-like. They're from Europe and Japan, and the European ones are 25 years old. No count of what people wear turned up for Mexico or the United States.

## Outlook's first cards

**Limits approved by Marco, 2026-12-30** ([D-036](DECISIONS.md)), with a middle step for when it's getting warmer. The exact values of that step are our pick. The [words](#words-to-approve) wait for him, and building waits for an approved slice. Every temperature is feels-like, or actual when that's the big number on Forecast.

| Card | When it shows | Bold | Where the limit comes from |
| --- | --- | --- | --- |
| Storm | A storm with at least a 40% chance | Yes | The rain rule's chance |
| Dangerous heat | The high is 39° or more | Yes | The US weather service calls [103°F and up](https://www.weather.gov/ama/heatindex) dangerous, which is 39.4° |
| Cold snap | The high drops 10° or more from the day before, and the low is under 8° | Yes | Our pick, from the count below. 8° is the coat's limit |
| Heavy rain | The rain rule, with 7.6 mm or more in an hour | Yes | The same step as the [rain card](RAIN_CARD.md) |
| Rain or snow | The rain rule | No | Decided, [FORECAST](FORECAST.md) |
| Hot | The high is 28° or more, or 25° or more in a cooler place, on the first day after three that weren't hot | No | Marco picked 28° and sent a scale that calls 25 to 29° warm, "can feel hot in direct sun or cooler climates" ([D-035](DECISIONS.md)). What counts as cooler is our pick |
| Big change | The high moves 6° or more from the day before, and what to wear changes with it | No | Our pick, from the count below |
| Getting warmer | The high is 25° to 27°, on the first day after three under 25°. In a cooler place that's already hot | No | Marco asked for the step. The values come from the scale he sent and the hot card's three days |
| Jacket or coat | The first day that needs it, when none of the three days before did | No | The clothing limits above. Three days is our pick |

- **Which one wins:** the order of the table. One card for each day, and a second piece of advice opens the sentence.
- **A cooler place** is one where the highs of the last 30 days average under 20°. It uses the place on screen.
- **Direct sun** doesn't lower the limit. From 25° on any sunny day, Ciudad de México would go from 8 hot cards a year to 14, and Mérida would get none, because it would never stop counting as hot.
- **Several days in a row** get one card, on the first day, that says until when. Rain on separate days keeps separate cards.
- **How far:** cards reach five days ahead, today included. Days 6 to 10 only get text with "may".
- **Missing data:** a rule that lacks a number it needs says nothing.
- **No card, only text:** clearing skies, and a change that doesn't change what to wear, such as 38° to 30°.
- **Later:** wind, and sunscreen, because UV's design is pending and UV 3 would give a card on most days.

### How often they would show

Counted from [Open-Meteo's past weather](https://open-meteo.com/en/docs/historical-weather-api), 2023 to 2025, as an average for one year. These are model values for the city, not a station's, and they are what happened, not what was forecast.

| Place | Days at 28° or more | Hot cards | Days at 39° or more | Cold snaps | Big changes | First jacket | First coat | Getting warmer |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Tijuana | 33 | 9 | 0 | 0 | 4 | 5 | 9 | 6 |
| Ciudad de México | 45 | 8 | 0 | 0 | 5 | 0 | 11 | 13 |
| Monterrey | 241 | 15 | 33 | 5 | 39 | 8 | 10 | 4 |
| Mérida | 346 | 2 | 143 | 0 | 1 | 5 | 0 | 0 |
| Mexicali | 203 | 7 | 99 | 1 | 10 | 5 | 9 | 4 |
| Phoenix | 189 | 6 | 86 | 1 | 10 | 4 | 4 | 4 |
| New York | 78 | 12 | 3 | 10 | 47 | 7 | 5 | 3 |
| Chicago | 50 | 13 | 1 | 13 | 50 | 6 | 5 | 3 |
| Paris | 33 | 8 | 0 | 1 | 17 | 3 | 8 | 3 |

- **Hot needs the three days before.** Without them, Mérida would get a card 346 days a year. Hot cards include the 25° limit for cooler places.
- **Big change at 8°** would come once a year in Tijuana and in Ciudad de México. At 6° it's 4 and 5.
- **A cold snap stays at 10°.** Smaller drops already get the big change card.
- Big changes can fall on the same day as another card, so the columns don't add up to a total.
- Storms and heavy rain weren't counted. The first and last days of the three years can miss a run.
- **Limit:** the US limit is for its own heat index in the shade. Feels-like can use another formula, so check Meridian's before release.

### Words to approve

Texts already approved in [Text in the app](COPY.md) stay as they are. Numbers, days and hours are samples.

| Card | English | Español (México) |
| --- | --- | --- |
| Storm | Stay indoors from 4 to 7 PM. A storm is likely. 60% chance | Quédate bajo techo de 4 a 7 PM. Es probable que haya tormenta. 60% de probabilidad |
| Dangerous heat | Avoid the sun from 1 to 5 PM. It will feel like 41°, so drink plenty of water. | Evita el sol de 1 a 5 PM. Se sentirá como 41°, así que toma mucha agua. |
| Dangerous heat, several days | Avoid the afternoon sun. It will feel like 39° or more until Friday. | Evita el sol de la tarde. Se sentirá como 39° o más hasta el viernes. |
| Hot | Wear something light. It will feel like 30°. | Usa ropa ligera. Se sentirá como 30°. |
| Getting warmer | Wear short sleeves. It's getting warmer, up to 26°. | Usa manga corta. Subirá la temperatura y se sentirá como 26°. |
| Cold snap | Take a coat. It will feel 12° colder than Tuesday. | Lleva abrigo. Se sentirá 12° más frío que el martes. |
| Big change, colder | Take a jacket. It will feel 9° colder than Tuesday. | Lleva chamarra. Se sentirá 9° más frío que el martes. |
| Big change, warmer | Wear something light. It will feel 9° warmer than Tuesday. | Usa ropa ligera. Se sentirá 9° más cálido que el martes. |
| Snow | Wear boots. Snow from 8 to 11 AM. 70% chance | Usa botas. Nevará de 8 a 11 AM. 70% de probabilidad |

## In advance and right before

The same advice comes twice at most, and the second time it's more exact.

| | In advance | Right before |
| --- | --- | --- |
| For | Planning and packing | Leaving, or changing plans |
| When | From five days ahead until the evening before | In the last hour before you leave, before an event, or before the weather changes |
| Where | Outlook, and the 8 PM note about tomorrow | The top of Forecast, and the rain countdown if it's on |
| Says | "Take an umbrella on Monday. Rain from 2 to 7 PM" | "Take your umbrella now. Rain starts at 2:10 PM" |

- The hour matches the rain card, which opens fully when rain is within an hour. The 8 PM note and the 15-minute countdown are the ones in [ALERTS](ALERTS.md).
- **If the forecast changed, say what's different:** "The rain moved to 6 PM. You can go now without an umbrella".
- If nothing changed and you already saw it, the second one stays off notifications and only shows in the app.
- Nothing new is sent on its own. Notifications stay the ones the person turned on.

## The calendar

It answers two things: when you'll be out, and where. An event at 6 PM across town beats a guess from your routine.

| Your calendar has | Solstice can say |
| --- | --- |
| Dinner at 8 PM, with an address | "Take a jacket to dinner. It feels like 14° there by 10 PM" |
| Class at 9 AM, rain from 8 to 9 AM | "Leave for class before 8. Rain from 8 to 9 AM" (Marco, 2026-12-30) |
| A hotel in London from Friday, with its address | "Pack a coat for London. It feels like 4° there in the afternoon" (Marco, 2026-12-30) |
| A video call, or an event with no place | Nothing. It never guesses a place from the title |

- **Off until the person turns it on.** Only then does Android ask for calendar access. Without it, advice works from the routine as before.
- **No event, or the calendar is off:** a cool evening says "Take a jacket if you go out" (Marco, 2026-12-29). It never names a plan that isn't in the calendar.
- It reads only times, all-day status, time zone, place, and the title when a card shows it. Never guests, notes or attachments.
- Only the place leaves the phone, to find it on the map and get its weather. Titles stay on the phone. [Finding the address](#finding-the-address) says how.
- A title can show on an Outlook card. A notification on a locked screen says "your 8 PM event" instead (proposed).
- The rest of the privacy rules are in [OUTLOOK](OUTLOOK.md), under Calendar weather.
- "Leave for class before 8" uses the event's start time. Travel time needs a route service, so it isn't promised here.

### Finding the address

Decided by Marco, 2026-12-28: Solstice uses the phone's own address lookup, Android's `Geocoder`. The alternative was asking the person to pick each place once.

- **Who gets it:** the event's place text goes to the phone's address service, which is Google's on most phones. The screen that turns the calendar on says so before anything is sent. The weather source gets only the coordinates it needs.
- **When it's sent:** once for each new place text, only from the calendars the person chose. The result is kept on the phone, so the same address isn't looked up again (proposed).
- **Results are guesses.** Android says so itself. With one clear match, use it and show the place's name on the card. With several matches or a vague one, ask which. With none, say nothing about that event.
- Skip video links and room names such as "Room 204". Never add the title or the current location to help the search.
- **Some phones have no address service.** Check with `isPresent()`. There, let the person pick the city by hand.
- Turning the calendar off deletes the saved results (proposed).
- Not used: OpenStreetMap's public search. Its [rules](https://operations.osmfoundation.org/policies/nominatim/) allow one request a second for all of an app's users together, and no personal data.

## How far ahead

| Days | What a card may say |
| --- | --- |
| Tonight and tomorrow | Exact things to take, with hours |
| Days 3 to 5 | What to expect and plan around, by part of the day. Clothes only when a trip needs packing |
| Days 6 to 10 | Only big changes and temperature ranges, always as "may" |

Five days comes from the Nov 23 idea of giving picks only in the first five days.

## The glass tint

- Each card is the same [glass](GLASS_AND_CARDS.md) with no grain, stars or moving light.
- Three quiet colors from one Wada combination for each weather, mixed as soft areas (Marco, Dec 27). The table is in [Outlook screen](OUTLOOK_SCREEN.md#card-colors). Never the whole sky, which he turned down.
- Tonight's card uses the night colors.
- A severe or extreme warning keeps its [orange or red](ALERTS_AND_MESSAGES.md), because safety comes before the condition.
- The condition is always written too, and text stays at 4.5:1.
- On a plain page there's nothing to see through, so the glass reads as a soft tint with a thin outline.
