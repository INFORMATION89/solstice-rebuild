# Slice 09: The advice engine

Status: approved by Marco, 2027-01-01: "yes", with all nine choices ([D-062](DECISIONS.md)). Nothing here is built, and building starts when he says so. Numbers in parentheses point to [his choices](#marcos-choices). Building waits for his word. [Recommendations](RECOMMENDATIONS.md) owns the limits for each piece of advice. This page says how they become one engine, what it learns and how it feels to use.

## Outcome

Someone opens Solstice before leaving home and reads the one or two things to do about the weather until they're back in bed. Forecast, Outlook and the evening note say the same. They never had to answer a question first.

## Decided before this plan

- Solstice says what to take, what to wear and when to go, with the action first. It speaks ahead of time and again right before.
- Rain counts from a 40% chance and 0.2 mm in an hour. The limits for clothes, heat, cold and storms are set, and so is which one wins.
- Learning stays on the phone. The person can see it, correct it, pause it and erase it.
- The calendar is in 1.0, off until someone turns it on, and only read.

## Where it stands

Outlook's cards (Slice 04) and Forecast's card (Slice 02) are built, each with its own rules. Read from the code on Jan 1, not run, that gives these problems:

| Weather | Forecast says | Outlook says |
| --- | --- | --- |
| A storm this afternoon | Take an umbrella | Stay indoors from 4 to 7 PM |
| Snow in the next hours | Nothing | Wear boots |
| An evening that feels like 5° | Nothing | Take a coat if you go out, on the first such day |
| 7 AM, rain from 5 PM | Nothing until 11 AM, because it only looks six hours ahead | Take an umbrella |
| Rain from 2 to 4 AM | The umbrella, if you look at bedtime | Take an umbrella |

The fourth one matters most: you've left home by the time Forecast tells you.

## How it works

1. **Gather** the forecast by the hour, the days just before and, if it's on, the calendar.
2. **Keep the hours that count:** your day (below), longer if an event ends later.
3. **Match** those hours with the limits. A rule without the numbers it needs says nothing.
4. **Order and combine.** Official warnings, then the order in [Outlook's first cards](RECOMMENDATIONS.md#outlooks-first-cards). Two actions a day at most, in one sentence.
5. **Say it** with one set of sentences.

That gives one list, and each place reads a part of it:

| Where | What it takes |
| --- | --- |
| Forecast | Today's, from what's still ahead. After the evening switch (6 PM), if nothing is left, tomorrow's |
| Outlook | Today and the next four days, as now |
| Evening note | Tomorrow's, in its [approved words](COPY.md#alert-wording). With nothing to do, there's no note |

They can't contradict each other, because no screen has rules of its own. Forecast can still say more than Outlook: a jacket shows there on every cold day, and on Outlook only on the first.

## Your day

**Before it knows anything, your day runs from 6 AM to 11 PM.** Those are the hours when at least a third of people are awake in the [US time use survey of 2025](https://www.bls.gov/tus/tables/a3-2025.htm). We found no table like it for Mexico, and the third is our pick.

- **Rain and storms outside your day get no card (2).** The week still shows their icon, and official warnings show at any hour.
- **Forecast looks to the end of your day, not six hours ahead (1).** The hours card stays at six.
- **A jacket can show at any hour of your day,** not only in the evening (3).
- **If it rains twice with more dry hours than wet ones in between,** the card names both times. Today it joins them into one long stretch.
- **When Solstice is opened at 3 AM,** it shows the day ahead. Rain that's falling or starts within the hour still counts, because someone is up.

## What it learns

| What | Where it comes from | What is kept | See, correct, pause, erase |
| --- | --- | --- | --- |
| When your day starts | You set it, or it learns it from when you check the weather | One time a day, the first check after 5 AM, for ten weeks. No place, and nothing about what you looked at | **Your day** in Settings › Outlook shows the times. Tap to change, a switch stops learning, and a button erases it |
| When and where you'll be | The phone's calendar | Nothing. It's read again each time | The calendar switch, and which calendars count |
| Where an address is | The phone's address lookup | The result, until no event has used it for 30 days, the same as a place's highs and lows | Turning the calendar off erases it |
| What you're used to | The highs at Home | 30 days, as the app does now | Changing Home |
| What it already told you | The engine | Until that day is over | It goes by itself |

Only two things leave the phone: an event's address, as [already decided](RECOMMENDATIONS.md#finding-the-address), and the rough position of an event in another city, to get its weather. Phone backups skip it all, like the rest of the app's data.

### How it learns your day

- **Five mornings before it acts.** [Sleep researchers](https://acnpsearch.tweb-dev.unibo.it/singlejournalindex/63223185) measured children and teenagers, and found one or two nights unreliable and five enough to tell when someone falls asleep. We found no number for weather checks.
- **It uses the last ten and leans early:** one morning in five can be earlier. Counting an extra hour costs less than missing rain on the way to work.
- **Monday to Friday count together, and so do Saturday and Sunday.** One weekday gets its own time once five of them differ by an hour or more.
- **If half of the checks aren't within an hour of the middle one, it doesn't guess** and keeps 6 AM. An hour is also the forecast's own step.
- **Checks from midnight to 5 AM never count.** From 1 to 5 AM, more than nine in ten people are asleep in the same survey. Someone who starts before 5 sets it by hand.
- **Your day is 17 hours long,** like the one it starts with, and can cross midnight.
- **A time you set always wins.** Learning never moves it.

We tried this on 400 made-up people of each kind, over 12 weeks. They checked the weather on 7 of 10 mornings, and most varied by about an hour. The hours are counted from week five.

| Person | Awake hours it leaves out a day, without learning | With learning |
| --- | --- | --- |
| Starts in the morning | 0.7 | 0.6 |
| Also checks at 3 AM on many nights | 0.7 | 0.6 |
| Works nights | 6.7 | 2.8 |
| Changes shift every week | 4.3 | 4.3 |
| No pattern | 2.5 | 2.4 |

With a steady start, it acted after about nine days. Waiting for three or nine mornings was no more accurate.

**So learning matters for people who work nights, and barely changes anything for the rest.** The rest of the day on Forecast and the calendar help more people, so they come first. Nobody who changes shifts every week gets help from it: they set their day by hand.

## The calendar

- **Which calendars:** the ones you own start on. Shared ones and subscriptions, like holidays, start off.
- **Which events:** in the next five days, with a real address, and not cancelled or declined. Several days with an address in another city is a trip.
- **Same city:** if the address is in the city Forecast shows, it uses that weather and sends nothing to the weather source. Another city asks for its own forecast, after the cards on [Places](SLICE_07.md#whose-weather-comes-first) and inside the same limit.
- **Event names stay as you wrote them (6).** The approved "Take a jacket to dinner" only works if the event is called "dinner". With "Entrega final" or "Cena con Ana" the sentence breaks, above all in Spanish.
- **Notifications never name an event.**
- Times follow the event's own time zone. If access is taken away, its advice goes and the rest stays.

## When the forecast changes

Advice always follows the newest forecast. Solstice remembers what it showed you, and only explains a change to advice you saw (7):

- **It's gone:** a line in its place for the rest of that day.
- **It moved** to another part of the day, or past the time you could still go without it: the new time leads.
- **Anything smaller** just updates.

How sure it is stays as decided: the chance on rain, "may" from day 6, and nothing about models agreeing, because Meridian doesn't say.

## What someone notices

Sentences marked with * are new with this plan (9). The rest were approved before.

| When | What happens | English | Español |
| --- | --- | --- | --- |
| First hour | They pick a place. At 7 AM, Forecast already knows about the evening | Take an umbrella. Rain from 5 to 7 PM. 60% chance | Lleva paraguas. Lloverá de 5 a 7 PM. 60% de probabilidad |
| First hour | One line under Outlook's week, until they answer (5) | Get advice for the places on your calendar.* Use my calendar.* Not now | Recibe consejos para los lugares de tu calendario.* Usar mi calendario.* Ahora no |
| First week | The calendar is on, with an event across town | Take a jacket for "Cena con Ana" at 8 PM. It will feel like 14° there by 10 PM.* | Lleva chamarra para "Cena con Ana", a las 8 PM. Se sentirá como 14° a las 10 PM.* |
| First week | Rain just before a class | Leave before 8. Rain from 8 to 9 AM. "Clase de iluminación" starts at 9.* | Sal antes de las 8. Lloverá de 8 a 9 AM. "Clase de iluminación" empieza a las 9.* |
| First week | Monday's rain goes away | It won't rain on Monday after all.* | Al final no lloverá el lunes.* |
| First week | Today's rain comes later | The rain moved to 6 PM. You can go now without an umbrella.* | Lloverá más tarde, a las 6 PM. Puedes salir ahora sin paraguas.* |
| First month | Once, the first time what it learned changes a card (4). Most people would never see it | Your day seems to start around 3 PM, so advice now follows that.* Change. OK | Parece que tu día empieza cerca de las 3 PM. Los consejos ya lo toman en cuenta.* Cambiar. OK |
| Any dry, mild day | No card at all | | |

In the first three days fewer clothes cards show on Outlook, because they compare with the days before. Forecast's jacket works from the first day.

## Outlook's open points

| Open in [Outlook](OUTLOOK.md#open) | Pick |
| --- | --- |
| One time or a range | One time, when your day starts. Not asked at the start (4) |
| What signals count | Only the first check of the day. Not pages, taps or how long |
| How much evidence, how fast | Five mornings, then the last ten, so a new schedule takes over in two to three weeks |
| Nights and changing shifts | A day can cross midnight. Changing shifts are set by hand |
| How early clothes advice comes | The evening before. Five days for a trip |
| What counts as a real change | The limits Marco approved in [D-036](DECISIONS.md) |
| Ties and missing data | The order of the table decides. Missing numbers say nothing |
| Calendar | [Above](#the-calendar) |

## How we know it's good

Nothing is sent from anyone's phone. Three checks replace that:

1. **A replay.** The real rules run on old forecasts as they were given one to five days before, from [Open-Meteo's archive](https://open-meteo.com/en/docs/previous-runs-api) (since January 2024), and are compared with what happened in the [nine cities](RECOMMENDATIONS.md#how-often-they-would-show) used before. It counts wet days with no umbrella advice, umbrellas for nothing, and cards a week. The archive has no chance of rain, so it tests amounts and times only.
2. **A test that compares the screens** on the same forecast.
3. **Two questions for Marco and the first testers,** by hand, each week: "Was there a day you got wet, cold or hot and Solstice hadn't told you?" and "Did it tell you something you didn't need?"

**The bar:** it can't miss more wet days than a plain rule, "umbrella if the day's icon shows rain", and it has to give fewer umbrellas for nothing.

## How others do it

- **Pixel Weather** uses Calendar and Gmail for [tips about coming events](https://support.google.com/pixelphone/answer/15266029?hl=en), on the newest Pixels, in the US and Japan. Solstice does it from the phone's calendar alone, on any phone from Android 10 and in Spanish.
- **Weather Fit** has a slider for [running hot or cold](https://apps.apple.com/us/app/weather-fit-forecast-widget/id1194408342). Ours waits (8).
- **Nest's thermostat** changes its schedule after [two similar days in a row](https://support.google.com/googlehome/answer/9247510?hl=en), and the **iPhone's battery** waits [14 days and 9 charges](https://support.apple.com/122502). Five mornings sits between them.
- **Microsoft's [rules for apps that learn](https://www.microsoft.com/en-us/research/blog/guidelines-for-human-ai-interaction-design)** ask to do less when in doubt, say why, adapt with caution and make correcting easy. This plan follows those four.

## Build

Each step is one pull request, after [Places](SLICE_07.md) is finished, because both touch the weather code. Sonnet writes all of them.

| Step | What | Review by another session | Waits for |
| --- | --- | --- | --- |
| 1 | One engine and one set of sentences for Forecast and Outlook. [Slice 10](SLICE_10.md) builds the rain and storm part first | No. A test compares both | |
| 2 | Your day: the rest of the day on Forecast, no night rain, a jacket at any hour, rain twice a day. Slice 10 does this for rain | No | 1 |
| 3 | The replay, outside the app. Marco gets the result in a few lines | Opus reads the numbers | 2 |
| 4 | What changed since you last looked | No | 1 |
| 5 | The evening note: a switch, the permission, and one forecast a day in the background | Yes, Opus. Permission and a new library | 1, Settings |
| 6 | Reading the calendar, with nothing on screen | Yes, Opus. Private data | The written privacy review, and his yes to it |
| 7 | Addresses, their weather, the calendar cards, the switch and the line on Outlook | Yes, Opus. Private data leaves the phone | 6, Settings |
| 8 | Learning when your day starts, and **Your day** in Settings | Yes, Opus. Private data | 2, Settings |

Steps 1 to 4 need nothing else. Opus writes the privacy review for step 6, in [Data and privacy](DATA_AND_PRIVACY.md), like the two for Open-Meteo.

**Still to design:** the two lines on Outlook, a card with an event's name, and **Your day** in Settings.

## After 1.0

- **"I was cold" and "I was warm" (8),** to move your clothes limits a little.
- Sunscreen, once UV's design passes, and wind.
- Learning when you look at tomorrow, shifts from the calendar, and travel time.

## Limits

- No new notification, question at the start, or reading of other apps.
- Nothing learned or read from the calendar is sent anywhere, apart from what's decided above.
- Nothing goes on Marco's phone before "use my phone".

## Done when

1. Tests give Forecast, Outlook and the evening note the same forecast, and they agree: a storm, snow, heavy rain, 5° at night, rain at 3 AM, and nothing.
2. Each limit of **Your day** has a test just inside and just outside, with a day that crosses midnight and a clock change.
3. Learning is tested with a 3 AM check, a new schedule, changing shifts and a time set by hand.
4. Calendar tests cover access refused and taken away, a cancelled event, a repeated one, all day, another time zone, no address and no connection.
5. Erasing leaves nothing on the phone, checked in the files.
6. The replay passes its bar.
7. The help pages match.

## Stop and ask Marco when

- the replay misses the bar, or a limit he approved has to change
- something needs words, a button or a permission that isn't here
- a calendar or a learned time could reach anyone else

## Marco's choices

He said yes to all nine.

1. **Forecast covers the rest of your day.** You see the evening's rain before you leave. The other way is today's six hours.
2. **No cards for rain while you sleep,** from 11 PM to 6 AM until it knows your day.
3. **A jacket at any hour of your day.** A cold morning counts too.
4. **No questions at the start.** It learns by itself, on from the first day, and tells you once if that changes your advice. The other way is asking "When does your day start?" at the start.
5. **One line under Outlook's week offers the calendar,** until you answer. In Settings alone, few people would find it.
6. **Event names as you wrote them,** in place of "Take a jacket to dinner" and "Leave for class before 8".
7. **It tells you when advice you saw goes away.**
8. **No "I run cold" in 1.0.** Testers tell us first if it's needed.
9. **The new sentences,** marked * in [What someone notices](#what-someone-notices), in both languages.

His yes also covers two smaller lines that were waiting: clothes go by Home's weather, with [2° more in hot places](RECOMMENDATIONS.md#what-a-wider-study-changed-2026-12-28) (in step 2), and a saved address is erased when the calendar is turned off.

## Sources

- The app at `dc770cb`, read only: `Advice.kt`, `DayAdvice.kt`, `ForecastScreen.kt`, `MeridianMapping.kt`.
- Time use: US Bureau of Labor Statistics, table A-3, 2025. Nights needed: Acebo and others, 1999, read as an abstract.
- About an hour of change from day to day: the value used in a [2021 paper on sleep regularity](https://pmc.ncbi.nlm.nih.gov/articles/PMC8503839).
- Android: [calendar access](https://developer.android.com/identity/providers/calendar-provider) and [background work](https://developer.android.com/guide/background/persistent/getting-started/define-work), which runs at about the time asked for, not exactly.
- Why a morning check is a fair sign: in a [US survey](https://scispace.com/pdf/300-billion-served-sources-perceptions-uses-and-values-of-4kjmxfetzi.pdf), almost 70% of people usually get a forecast from 6 to 8 AM.
- The made-up people are a small calculation from Jan 1, not real use.
