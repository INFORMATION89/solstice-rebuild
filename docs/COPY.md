# Text in the app

Rules for every sentence Solstice shows. [WRITING.md](WRITING.md) covers prose in general (docs, commits, READMEs); this page adds what is specific to app text. Every new sentence the app shows goes to Marco before it ships.

## Rules (2026-11-21 unless noted)

- **Say what's happening, not the numbers.** A title makes sense without the data: "Going down to 16° in the next 3 hours", not "Hourly".
- **Short and plain.** One idea per sentence. No "successfully", no exclamation marks.
- **Natural, not generated.** Forecasts are about the future, so use "will", in sentences a person would say, one fact each. Not "Monday is the warmest at 35°, and the coldest night is Friday at 21°" but "Monday will be the warmest day, at 35°. The coldest night will be on Friday, at 21°." Read every text aloud.
- **Only what helps decide something:** an umbrella, a jacket, when it's nicer out.
- **One question per summary**, answered with the top one or two facts. If nothing is especially useful, say nothing extra. Humidity, pressure and wind only when extreme. See [Forecast](FORECAST.md#summary-under-the-hero-2026-12-17).
- **Rain, snow or precipitation.** Rain only says "rain", snow only says "snow", either says "precipitation". Same on every screen.
- **Same voice everywhere:** calm, a little warm, never alarmist, except real alerts.
- **The moon is "the moon"**, never "it".
- **Advice leads with the action**, then the reason and the time (2026-11-25): "Lleva paraguas: se espera lluvia entre las 16:00 y las 18:00".
- **Facts, uncertainty and advice stay distinguishable.** Advice never claims personal certainty.
- **Units, times and language come from the system and settings.** 12 or 24 hour follows the phone. Placeholders: `{temp}`, `{time}`, `{minutes}`, `{hours}`, `{day}`, `{place}`.
- Every string is a resource. English first. Other languages are marked as needing an update and never machine-translated.

## Mexican Spanish (2026-11-23)

- Use **tú** (to review later).
- "Paraguas", not "sombrilla" (which is also a sun umbrella in Mexico City).
- "Bloqueador" for sunscreen, the everyday word in Mexico.
- Official warnings use the agency's own title.
- Weblate opens for community translations after the first public release (2026-11-24).

## Alert wording (draft)

Proposal from 2026-11-23, not yet approved.

| Alert | English | Español (México) |
| --- | --- | --- |
| Countdown, title | Rain in {minutes} min | Lluvia en {minutes} min |
| Countdown, text | It should start around {time} and last about {duration}. | Debería empezar cerca de las {time} y durar unos {duration}. |
| Countdown, snow or mixed | Precipitation in {minutes} min | Precipitación en {minutes} min |
| Countdown, starting | Rain is starting now | Ya está empezando a llover |
| Countdown, passed | The rain went around you | La lluvia ya no pasará por aquí |
| Countdown, stop button | Stop | Detener |
| Official warning, title | {agency title} | {título de la agencia} |
| Official warning, text | From {agency}, until {time}. {first instruction} | De {agency}, hasta las {time}. {primera instrucción} |
| Warning updated | {agency title}, updated | {título de la agencia}, actualizado |
| Tomorrow, title | Tomorrow: {high}°, {condition} | Mañana: {high}°, {condition} |
| Tomorrow, rain | You'll need an umbrella in the {part of day}. | Vas a necesitar paraguas en la {parte del día}. |
| Tomorrow, colder | It will be {difference}° colder than today. | Va a hacer {difference}° menos que hoy. |
| Tomorrow, warmer | It will be {difference}° warmer than today. | Va a hacer {difference}° más que hoy. |
| Very high UV, title | Very high UV from {time} | UV muy alto desde las {time} |
| Very high UV, text | Wear sunscreen and look for shade around midday. | Usa bloqueador y busca sombra cerca del mediodía. |
| Frost, title | Frost possible tonight | Posible helada esta noche |
| Frost, text | It will go down to {temp} around {time}. Cover your plants. | Bajará a {temp} cerca de las {time}. Cubre tus plantas. |
| First-time hint | Get a heads-up before it rains. | Recibe un aviso antes de que llueva. |
| Permission reason | To tell you before it rains, Solstice needs to send notifications. | Para avisarte antes de que llueva, Solstice necesita enviar notificaciones. |

## Conditional texts (reference)

The original app picked these texts by checking conditions top to bottom. The conditions are useful; the old wording was never approved and needs Marco's review before reuse.

| Where | Conditions, in order |
| --- | --- |
| Sun path center | Within 1 hour of sunset or sunrise: time until it. By day: UV in four bands (under 3, 3 to 5, 6 to 7, 8 and above). At night: moon phase. Idea: daylight length. |
| Hourly card title | Rain, snow or storms within 6 hours: what and from when. Drop or rise of 2° or more within 6 hours: going down or up to a temperature. Otherwise: steady. |
| Rain card header | Raining and stops within the hour; raining all hour; starts within the hour; starts within 6 hours; no rain in the next 6 hours. |
| Messages | Opening a place from search; a place removed (with Undo). |
| Place window label | Visiting for unsaved previews only. Include the clock and signed offset only for a different local time. See [Forecast header](PLACES.md#forecast-header). |
| Moon | Phase name; ideas such as "Full moon in 5 days" and moonrise time. |
