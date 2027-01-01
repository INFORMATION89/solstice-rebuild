# Slice 02: Forecast says each thing once

Status: approved by Marco, 2026-12-30: "Also start building". The code is on `claude/forecast-advice`. Marco checked it on his phone the same day: "Looks right".

## Outcome

Someone opening Forecast sees one kind of temperature everywhere, one piece of advice on its own card, and nothing said twice. It still uses sample data.

It goes on top of [PR #25](https://github.com/INFORMATION89/solstice-rebuild/pull/25), which already has the skies, the glass and the sun and moon path.

## What changes

1. **Under the big number:** the condition with the high and low beside it, and the actual temperature on its own row. See [Top to bottom](FORECAST_SCREEN.md#top-to-bottom).
2. **One kind of temperature:** the hours, the high and the low are feels-like, like the big number. If any hour comes without it, the whole card uses actual and says so. See [One kind of temperature](FORECAST_SCREEN.md#one-kind-of-temperature).
3. **Advice card:** the plain sentence becomes a [card](FORECAST_SCREEN.md#advice-card) with a hanger or an umbrella.
   - Cool evening: "Take a jacket if you go out", then "It will feel like 11° by 10 PM".
   - Rain in a few hours: "Take an umbrella", then "Rain will start around 6 PM".
   - These two are only the start. Marco (2026-12-30): "we should contemplate more variables, those will be added later". Choosing the advice stays apart from drawing the card, so a new kind doesn't change the card.
4. **The hours' title** talks about temperature only. Rain shows as icons.
5. **The line on the sun and moon path** fades at the marker.
6. **Spanish** moves to the approved list in [Text in the app](COPY.md).

## Not in this slice

- Opening the hours card for 12 and 48 hours. That's the next slice, with the first sheet.
- The rain graph and the one-line rain card, Outlook, editing cards, the new toolbar, movement and live weather.
- The setting for actual temperature.
- More kinds of advice: coat, sleeves, boots, sunscreen, wind, the best time to go, the calendar and the person's routine. Their [starting rules](RECOMMENDATIONS.md#starting-rules) exist, and each one needs its words approved first.

## Before building

- The words for a card that has to use actual temperatures aren't written. Until Marco approves them, sample data has feels-like for every hour.
- The rain line in step 3 needs the start time from the hours, following the [rain rule](FORECAST.md#the-rain-rule-2026-11-22).

## Accepted when

- One small test shows that the hours, the high, the low and the title use the same kind of temperature, and that the advice picks the right sentence.
- The app builds, in English and Spanish.
- Marco has seen it on his phone: a cool evening, rain in a few hours, and a day with no advice.
- The [Forecast help page](../wiki/The-forecast.md) matches.

Stop there. Merging waits for his word.
