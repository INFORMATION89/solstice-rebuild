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

The rest of the data sits in the week card at the end of the page. A day with nothing to do gets no card. The plain text beside the line covers it: "Dry until Monday afternoon". How it looks is in [Outlook screen](OUTLOOK_SCREEN.md).

### A sample week

| When | On the page | Why and when |
| --- | --- | --- |
| Tonight | Card: Take a jacket to dinner | It feels like 11° by 10 PM |
| Until Monday | Beside the line: Dry until Monday afternoon | |
| Monday | Card: Take an umbrella | Wear boots. Heavy rain from 2 to 7 PM, so go out before 2 |
| The rest | Beside the line: Dry again from Tuesday, and warmest on Wednesday at 22°. Friday may be stormy, but that could still change | |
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

One set of temperatures won't suit everyone, so an "I feel the cold more" choice in Settings is an idea for later.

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
| Class at 9 AM, rain from 8 to 9 AM | "Leave before 8 AM to stay dry" |
| A hotel in London from Friday, with its address | "Pack a warm coat for London. It feels like 4° there on Friday" |
| A video call, or an event with no place | Nothing. It never guesses a place from the title |

- **Off until the person turns it on.** Only then does Android ask for calendar access. Without it, advice works from the routine as before.
- It reads only times, all-day status, time zone, place, and the title when a card shows it. Never guests, notes or attachments.
- Only the place leaves the phone, to find it on the map and get its weather. Titles stay on the phone. [Finding the address](#finding-the-address) says how.
- A title can show on an Outlook card. A notification on a locked screen says "your 8 PM event" instead (proposed).
- The rest of the privacy rules are in [OUTLOOK](OUTLOOK.md), under Calendar weather.
- "Leave before 8 AM" uses the event's start time. Travel time needs a route service, so it isn't promised here.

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
