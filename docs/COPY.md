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
- **The temperature that isn't feels-like is "Actual"**, and "Real" in Spanish, because "actual" means "current" there.
- **Advice leads with the action**, then the reason and the time (2026-11-25): "Lleva paraguas: se espera lluvia entre las 16:00 y las 18:00".
- **Facts, uncertainty and advice stay distinguishable.** Advice never claims personal certainty.
- **Units, times and language come from the system and settings.** 12 or 24 hour follows the phone. Placeholders: `{temp}`, `{time}`, `{minutes}`, `{hours}`, `{day}`, `{place}`.
- Every string is a resource. English first. Other languages are marked as needing an update and never machine-translated.

## Mexican Spanish (2026-11-23)

- Use **tú** (to review later).
- "Paraguas", not "sombrilla" (which is also a sun umbrella in Mexico City).
- "Chamarra" for a jacket, and "medio nublado" for partly cloudy.
- "Lloverá", not "va a llover": the short future for the weather (Marco, 2026-12-30). It replaces the opposite rule from 2026-11-23. Leave out words the sentence doesn't need, like "aquí" and "allá".
- "Bloqueador" for sunscreen, the everyday word in Mexico.
- Official warnings use the agency's own title.
- Weblate opens for community translations after the first public release (2026-11-24).

## Alert wording

Proposal from 2026-11-23, rewritten on 2026-12-28 with [WRITING.md](WRITING.md). **Approved by Marco, 2026-12-28.** This covers the words only. A design that is [still pending](DESIGN.md#what-marco-has-passed), such as UV, stays pending.

| Alert | English | Español (México) |
| --- | --- | --- |
| Countdown, title | Rain in {minutes} min, or Rain around {time} when the data isn't that exact | Lluvia en {minutes} min, o Lluvia cerca de las {time} |
| Countdown, text | It should start around {time} and last about {duration}. | Debería empezar cerca de las {time} y durar unos {duration}. |
| Countdown, snow or mixed | Precipitation in {minutes} min | Precipitación en {minutes} min |
| Countdown, starting | Rain is starting now | Ya está empezando a llover |
| Countdown, passed | It won't rain here after all | Al final no lloverá aquí |
| Countdown, stop button | Stop | Detener |
| Official warning, title | {agency title} | {título de la agencia} |
| Official warning, text | From {agency}, until {time}. {first instruction} | De {agency}, hasta las {time}. {primera instrucción} |
| Warning updated | {agency title}, updated | {título de la agencia}, actualizado |
| Tomorrow, title | Tomorrow: {high}°, {condition} | Mañana: {high}°, {condition} |
| Tomorrow, rain | Take an umbrella in the {part of day}. | Lleva paraguas en la {parte del día}. |
| Tomorrow, colder | It will be {difference}° colder than today. | Hará {difference}° menos que hoy. |
| Tomorrow, warmer | It will be {difference}° warmer than today. | Hará {difference}° más que hoy. |
| Very high UV, title | Very high UV from {time} | UV muy alto desde las {time} |
| Very high UV, text | Wear sunscreen and look for shade around midday. | Usa bloqueador y busca sombra cerca del mediodía. |
| Frost, title | There may be frost tonight | Puede helar esta noche |
| Frost, text | Cover your plants. It will go down to {temp} around {time}. | Cubre tus plantas. Bajará a {temp} cerca de las {time}. |
| First-time hint | Get a heads-up before it rains. | Recibe un aviso antes de que llueva. |
| Permission reason | To tell you before it rains, Solstice needs to send notifications. | Para avisarte antes de que llueva, Solstice necesita enviar notificaciones. |

## Everything else the app says

Rewritten and **approved by Marco, 2026-12-28**. On 2026-12-30 he approved the rest of this table, and the Spanish moved to the short future ("lloverá"). "In the app" means the test build in the open Forecast pull request, which still has the older Spanish.

| Where | English | Español (México) | |
| --- | --- | --- | --- |
| Forecast, showers | Take an umbrella. It will rain on and off in the next few hours. | Lleva paraguas. Lloverá a ratos en las próximas horas. | In the app |
| Forecast, warmer | It will get warmer through the morning. | Subirá la temperatura durante la mañana. | In the app |
| Hourly title | It will drop to {temp} in the next {hours} hours | Bajará a {temp} en las próximas {hours} horas | In the app |
| Age of the forecast | Updated {minutes} min ago | Actualizado hace {minutes} min | Marco, Dec 28. It replaces "This forecast is out of date", which the test build still has but never shows |
| No forecast | There's no forecast for this place | No hay pronóstico para este lugar | In the app |
| One value missing | No data | Sin datos | In the app |
| Places didn't load | Couldn't load your places. Button: Try again | No se pudieron cargar tus lugares. Botón: Intentar de nuevo | In the app |
| Outlook, rain advice | Take an umbrella. Heavy rain from 2 to 7 PM, so go out before 2. 80% chance. | Lleva paraguas. Lloverá fuerte de 2 a 7 PM, así que sal antes de las 2. 80% de probabilidad. | |
| Forecast and Outlook, cool evening with no event (Marco, 2026-12-30). The test build still says "light jacket" | Take a jacket if you go out. It will feel like 11° by 10 PM. | Lleva chamarra si vas a salir. Se sentirá como 11° a las 10 PM. | |
| Outlook, above the week (Marco, 2026-12-29) | Dry again from Tuesday. Friday may be stormy, but that could still change. | Dejará de llover el martes. Puede haber tormenta el viernes, pero el pronóstico todavía puede cambiar. | |
| Outlook, quiet week (Marco, 2026-12-30) | It will stay dry all week. | No lloverá en toda la semana. | |
| Outlook, week with a little rain and no advice | There will be a little rain on Thursday | Lloverá un poco el jueves | |
| Outlook, between two cards, a small chance of rain | There may be a little rain on Sunday | Puede que llueva un poco el domingo | Marco passed the English on 2026-12-31, not the Spanish |
| Toolbar and page names (Marco, 2026-12-30) | Outlook, Forecast | Próximos días, Pronóstico | |
| Outlook, first day of the week (Marco, 2026-12-30) | Today | Hoy | |
| Outlook, summary (Marco, 2026-12-30) | Rain is likely on Saturday. | Es probable que llueva el sábado. | |
| Outlook, summary (Marco, 2026-12-30) | Snow is likely from Wednesday to Friday. | Es probable que nieve del miércoles al viernes. | |
| Outlook, summary (Marco, 2026-12-30) | Storms are possible on Monday. | Puede haber tormenta el lunes. | |
| Outlook, summary (Marco, 2026-12-30) | The rest of the week will be dry. | No lloverá el resto de la semana. | |
| Outlook, summary (Marco, 2026-12-30) | Highs will drop from 27° today to 20° on Monday. | La máxima bajará de 27° hoy a 20° el lunes. | |
| Outlook, summary (Marco, 2026-12-30) | Highs will climb from 21° on Thursday to 28° on Sunday. | La máxima subirá de 21° el jueves a 28° el domingo. | |
| Outlook, summary (Marco, 2026-12-30) | Highs will stay around 24°. | La máxima se mantendrá cerca de 24°. | |
| Outlook, above the week, after a trip card | It will stay dry here from Tuesday. | Dejará de llover el martes. | |
| Outlook, beside the line | Dry until Monday afternoon | No lloverá hasta el lunes en la tarde | |
| Outlook, beside the line, second line (Marco, 2026-12-31) | Partly cloudy, up to 19° | Medio nublado, hasta 19° | |
| Outlook, beside the line | Dry again after 9 AM | Dejará de llover a las 9 AM | |
| Outlook, heavy rain | Wear boots. | Usa botas. | |
| Outlook, an event in the calendar (Marco, 2027-01-01) | Take a jacket for "{event}" at 8 PM. It will feel like 14° there by 10 PM. | Lleva chamarra para "{event}", a las 8 PM. Se sentirá como 14° a las 10 PM. | The name as written. It replaces "Take a jacket to dinner" |
| Outlook, rain before an event (Marco, 2027-01-01) | Leave before 8. Rain from 8 to 9 AM. "{event}" starts at 9. | Sal antes de las 8. Lloverá de 8 a 9 AM. "{event}" empieza a las 9. | It replaces "Leave for class before 8" |
| Outlook, offering the calendar (Marco, 2027-01-01) | Get advice for the places on your calendar. Buttons: Use my calendar. Not now | Recibe consejos para los lugares de tu calendario. Botones: Usar mi calendario. Ahora no | |
| Advice you saw goes away (Marco, 2027-01-01) | It won't rain on Monday after all. | Al final no lloverá el lunes. | |
| Rain comes later than you saw (Marco, 2027-01-01) | The rain moved to 6 PM. You can go now without an umbrella. | Lloverá más tarde, a las 6 PM. Puedes salir ahora sin paraguas. | |
| Outlook, it learned when your day starts (Marco, 2027-01-01) | Your day seems to start around 3 PM, so advice now follows that. Buttons: Change. OK | Parece que tu día empieza cerca de las 3 PM. Los consejos ya lo toman en cuenta. Botones: Cambiar. OK | |
| Outlook, trip in the calendar | Pack a coat for London. It will feel like 4° there in the afternoon. | Lleva un abrigo a Londres. Se sentirá como 4° en la tarde. | |
| Outlook card, storm (Marco, 2026-12-30) | Stay indoors from 4 to 7 PM. A storm is likely. 60% chance | Quédate bajo techo de 4 a 7 PM. Es probable que haya tormenta. 60% de probabilidad | |
| Outlook card, dangerous heat (Marco, 2026-12-30) | Avoid the sun from 1 to 5 PM. It will feel like 41°, so drink plenty of water. | Evita el sol de 1 a 5 PM. Se sentirá como 41°, así que toma mucha agua. | |
| Outlook card, dangerous heat, several days (Marco, 2026-12-30) | Avoid the afternoon sun. It will feel like 39° or more until Friday. | Evita el sol de la tarde. Se sentirá como 39° o más hasta el viernes. | |
| Outlook card, hot (Marco, 2026-12-30) | Wear something light. It will feel like 30°. | Usa ropa ligera. Se sentirá como 30°. | |
| Outlook card, getting warmer (Marco, 2026-12-30) | Wear short sleeves. It's getting warmer, up to 26°. | Usa manga corta. Subirá la temperatura y se sentirá como 26°. | |
| Outlook card, cold snap (Marco, 2026-12-30) | Take a coat. It will feel 12° colder than Tuesday. | Lleva abrigo. Se sentirá 12° más frío que el martes. | |
| Outlook card, big change, colder (Marco, 2026-12-30) | Take a jacket. It will feel 9° colder than Tuesday. | Lleva chamarra. Se sentirá 9° más frío que el martes. | |
| Outlook card, big change, warmer (Marco, 2026-12-30) | Wear something light. It will feel 9° warmer than Tuesday. | Usa ropa ligera. Se sentirá 9° más cálido que el martes. | |
| Outlook card, snow (Marco, 2026-12-30) | Wear boots. Snow from 8 to 11 AM. 70% chance | Usa botas. Nevará de 8 a 11 AM. 70% de probabilidad | |
| Outlook card, first coat (Marco, 2026-12-31) | Take a coat if you go out. It will feel like 5° by 10 PM. | Lleva abrigo si vas a salir. Se sentirá como 5° a las 10 PM. | |
| Outlook card, joined, rain, two days (Marco, 2026-12-31) | Take an umbrella. Rain today from 7 to 9 PM and Wednesday from 2 to 7 PM. | Lleva paraguas. Lloverá hoy de 7 a 9 p.m. y el miércoles de 2 a 7 p.m. | |
| Outlook card, joined, rain, three days or more (Marco, 2026-12-31) | Rain every day, mostly in the afternoon. | Lloverá todos los días, sobre todo en la tarde. | |
| Outlook card, joined, the day of heavy rain, in bold (Marco, 2026-12-31) | Thursday will be the heaviest, so wear boots. | El jueves lloverá más fuerte, así que usa botas. | |
| Outlook card, joined, snow, three days or more (Marco, 2026-12-31) | Snow every day, mostly in the morning. | Nevará todos los días, sobre todo en la mañana. | |
| Outlook card, joined, storms, two days (Marco, 2026-12-31) | Stay indoors during the storms. Friday from 4 to 7 PM and Saturday from 2 to 5 PM. | Quédate bajo techo durante las tormentas. El viernes de 4 a 7 p.m. y el sábado de 2 a 5 p.m. | |
| Outlook card, joined, chance over several days (Marco, 2026-12-31) | Up to 80% chance | Hasta 80% de probabilidad | |
| Outlook card, joined, two days (Marco, 2026-12-31) | Today and Wednesday | Hoy y el miércoles | |
| Outlook card, joined, three days or more (Marco, 2026-12-31) | Monday through Wednesday | Del lunes al miércoles | |
| Rain card, one line | Rain will start around 6 PM | Lloverá cerca de las 6 PM | |
| Rain card, raining but the forecast is dry | It's raining now | Está lloviendo | |
| Rain alert switch | Tell me before it rains | Avísame antes de que llueva | |
| Forecast, raining and it will be heavy (Marco, 2027-01-01) | Heavy rain until 7 PM | Lloverá fuerte hasta las 7 PM | |
| Official warning, level (Marco, 2027-01-01) | Extreme. Severe. Moderate. Minor. Level not given | Extremo. Severo. Moderado. Menor. Sin nivel | |
| Official warning, in another language (Marco, 2027-01-01) | The agency wrote this in Spanish | La agencia escribió esto en inglés | |
| Forecast, no answer from the agency (Marco, 2027-01-01) | Couldn't check for official warnings | No se pudo revisar si hay avisos oficiales | |
| Advice, a rain warning (Marco, 2027-01-01) | An official rain warning covers this area | Hay un aviso oficial de lluvia en esta zona | |
| Advice, a warning of 50 mm or more, or severe and up ([Slice 10](SLICE_10.md#where-it-could-rain-hard-starts)) (Marco, 2027-01-01) | It could rain hard | Podría llover fuerte | |
| Advice, a flood watch or warning (Marco, 2027-01-01) | An official flood alert covers this area | Hay una alerta oficial de inundación en esta zona | |
| Advice, a severe thunderstorm warning (Marco, 2027-01-01) | An official thunderstorm warning covers this area | Hay un aviso oficial de tormenta eléctrica en esta zona | |
| Forecast, under the temperature, likely this hour (Marco, 2027-01-01) | Rain likely. Storm likely | Lluvia probable. Tormenta probable | |
| Forecast, likely this hour (Marco, 2027-01-01) | Heavy rain is likely until 7 PM. Rain is likely until 7 PM | Es probable que llueva fuerte hasta las 7 PM. Es probable que llueva hasta las 7 PM | |
| Forecast, raining (Marco, 2027-01-01) | Rain until 7 PM | Lloverá hasta las 7 PM | |
| Several warnings | 2 more warnings | 2 avisos más | |
| Offline | You're offline. This forecast is from {time}. | No tienes conexión. Este pronóstico es de las {time}. | |
| Place removed | {place} removed. Button: Undo | Quitaste {place}. Botón: Deshacer | Spanish changed Dec 29. Marco found "Se quitó" weird |
| Location is off | Location is off. Button: Turn on | La ubicación está apagada. Botón: Activar | |
| Rain alert on | You'll get a notification 15 minutes before it rains. | Te llegará un aviso 15 minutos antes de que llueva. | |
| Search, nothing found | No places called "{text}". Try a nearby city. | No hay lugares con el nombre "{text}". Prueba con una ciudad cercana. | |
| Search, nothing found and no connection (Marco, 2026-12-31) | No places called "{text}" on your phone. Connect to the internet to search for more. | No hay lugares con el nombre "{text}" en tu teléfono. Conéctate a internet para buscar más. | |
| Search, credit under Popular (Marco, 2026-12-31) | Cities from GeoNames, CC BY 4.0 | Ciudades de GeoNames, CC BY 4.0 | |
| Age of the forecast, under a minute (Marco, 2026-12-31) | Updated just now | Actualizado hace un momento | |
| Settings search, nothing found | No settings match "{text}" | Ningún ajuste coincide con "{text}" | |
| First screen | Where do you want to see the weather? | ¿De dónde quieres ver el clima? | |
| First screen, buttons | Use my location. Choose a place | Usar mi ubicación. Elegir un lugar | |
| First screen, small line | Your approximate location is enough. | Basta con tu ubicación aproximada. | |
| First screen, place preview button | Use this place | Usar este lugar | |
| First screen, location denied | Solstice can't see your location. Choose a place instead. | Solstice no puede ver tu ubicación. Elige un lugar. | |
| Edit cards | Edit cards. More cards. Shows when it matters. Done | Editar tarjetas. Más tarjetas. Aparece cuando importa. Listo | "Always first" taken out (Marco, 2027-01-01) |
| Edit places (Marco, 2027-01-01) | Edit places. Move up. Move down. Done | Editar lugares. Subir. Bajar. Listo | Home's row says only "Home" or "Casa" |
| A place's time on another day (Marco, 2027-01-01) | {time} tomorrow, {difference}. {time} yesterday, {difference} | {time} de mañana, {difference}. {time} de ayer, {difference} | "8:00 a.m. mañana" could be read as the morning |
| Cards removed | {card} removed. {count} cards removed | Quitaste {card}. Quitaste {count} tarjetas | |
| Places removed (Marco, 2027-01-01) | {count} places removed | Quitaste {count} lugares | |
| Places, a change that didn't save (Marco, 2027-01-01) | Couldn't save your places. Button: Try again | No se pudieron guardar tus lugares. Botón: Intentar de nuevo | |
| Places, old weather on a card (Marco, 2027-01-01) | Updated {hours} h ago | Actualizado hace {hours} h | |
| Edit places, read by TalkBack (Marco, 2027-01-01) | Move {place}. Remove {place}. {place}, {position} of {count} | Mover {place}. Quitar {place}. {place}, {position} de {count} | |
| Places card, read by TalkBack | {hours} hours {minutes} minutes ahead. {hours} hours behind. {time} tomorrow. {time} yesterday | {hours} horas {minutes} minutos adelante. {hours} horas atrás. {time} de mañana. {time} de ayer | Proposed, in the app |
| Opened place, ✕ read by TalkBack | Close | Cerrar | Proposed, in the app |
| Search labels | Popular. Recent. Clear. Select | Populares. Recientes. Borrar. Elegir | |
| Settings, sky | Moving sky | Cielo en movimiento | |
| Sheet switch | Sun. Moon | Sol. Luna | |

## Moon sheet

Marco passed these on 2027-01-01 ([D-059](DECISIONS.md) and [D-066](DECISIONS.md)), except the lines marked proposed. The phase names are the ones already in the app.

| Where | English | Español (México) | |
| --- | --- | --- | --- |
| Clouds, clear later | The moon will be easiest to see after {time}. The sky will be clear by then. | La luna se verá mejor después de las {time}. Ya estará despejado a esa hora. | |
| Clouds, clear until moonset | The moon will be easy to see until {time}. The sky will stay clear. | La luna se verá bien hasta las {time}. El cielo seguirá despejado. | |
| Clouds, clear until sunrise | The moon will be easy to see until sunrise. The sky will be clear. | La luna se verá bien hasta el amanecer. Estará despejado. | Spanish proposed |
| Clouds, cloudy all night | Clouds will hide the moon tonight. The sky will stay cloudy until morning. | Las nubes taparán la luna esta noche. Estará nublado hasta la mañana. | |
| Clouds, clear only at first | The moon will be easiest to see before {time}. Clouds will cover it after that. | La luna se verá mejor antes de las {time}. Después la taparán las nubes. | Proposed |
| Clouds, clear in the middle | The moon will be easiest to see from {time} to {time}. The clouds will clear for a while. | La luna se verá mejor de {time} a {time}. Se despejará por un rato. | Proposed |
| Path | Look {direction} to find the moon | Mira hacia el {direction} para ver la luna | |
| Path, cloudy | The moon is in the {direction}, behind the clouds | La luna está al {direction}, detrás de las nubes | |
| Path, not up yet | The moon will rise in the {direction} at {time} | La luna saldrá por el {direction} a las {time} | |
| Path, another date | The moon will be highest at {time} | La luna estará en lo más alto a las {time} | |
| Path, almost overhead | Look almost straight up to find the moon | Mira casi directo hacia arriba para ver la luna | Proposed |
| Path, new moon | You can't see a new moon | La luna nueva no se ve | Proposed |
| Path, no moonrise | The moon won't rise today | Hoy no saldrá la luna | Proposed |
| Path, labels | Rises. Sets. East. South. West | Sale. Se mete. Este. Sur. Oeste | |
| Light, shrinking | The moon is shrinking. {percent} lit, {percent} on {day} | La luna está menguando. {percent} iluminada, {percent} el {day} | |
| Light, growing | The moon is growing | La luna está creciendo | |
| Light, full | The moon is full | Hay luna llena | |
| Light, new | The moon is new | Hay luna nueva | Proposed |
| Moonlight | Little moonlight. {percent} of a full moon's | Poca luz de luna. {percent} de la que da una luna llena | |
| Moonlight, half the moon or more | Some moonlight | Algo de luz de luna | Spanish proposed |
| Moonlight, near full | Bright moonlight | Mucha luz de luna | |
| Moonlight, cloudy | Bright moonlight above the clouds | Mucha luz de luna sobre las nubes | |
| 30 nights, in the ring | New moon on {day} | Luna nueva el {day} | |
| 30 nights, beside the ring | First quarter. Full moon. Last quarter, each with its date | Cuarto creciente. Luna llena. Cuarto menguante | The names already in the app |
| Light per night | The moon will give the most light on {date} | La noche con más luz de luna será el {date} | |
| Light per night, on that night | The moon gives the most light tonight | Esta es la noche con más luz de luna | Spanish proposed |

## Hourly sheet

Marco passed the English on 2027-01-01 ([D-070](DECISIONS.md)), except the lines marked proposed. He was shown [the Spanish](references/hourly-spanish.jpg) that day and hasn't passed it yet, so all of it is proposed.

| Where | English | Español (México) | |
| --- | --- | --- | --- |
| Header | It will drop to {temp} by {time} | Bajará a {temp} a las {time} | |
| Header | It will rise to {temp} by {time} | Subirá a {temp} a las {time} | |
| Header, under 2° of change | It will stay around {temp} | Se mantendrá cerca de {temp} | Proposed |
| Line under it | Mostly clear. There may be a little rain before {time}. | Casi todo despejado. Puede que llueva un poco antes de las {time}. | |
| Line under it, likely rain | Rain from {time} to {time}, then sunny. | Lloverá de {time} a {time} y luego saldrá el sol. | |
| While sliding | {temp} at {time} | {temp} a las {time} | |
| While sliding, the line | Cloudy. Wind {speed}, {percent} chance of rain. | Nublado. Viento de {speed} y {percent} de lluvia. | |
| A day | Tomorrow will be sunny, up to {temp} | Mañana hará sol, con hasta {temp} | |
| A day that changes | {day} will start with fog and reach {temp} | El {day} empezará con niebla y llegará a {temp} | |
| Rain | Rain from {time} to {time}. Up to {percent} chance, about {amount} in all | Lloverá de {time} a {time}. Hasta {percent} de probabilidad, unos {amount} en total | Two lines |
| Rain, unlikely | There may be a little rain before {time}. {percent} chance now, under {percent} from {time} | Puede que llueva un poco antes de las {time}. {percent} ahora, menos de {percent} desde las {time} | Two lines |
| Wind | Light wind, strongest at {time}. {speed}, with gusts of {speed} | Viento ligero, más fuerte a las {time}. {speed}, con ráfagas de {speed} | Two lines. The words for stronger wind come with the wind sheet |

One o'clock takes "a la" and "de la" in Spanish.

## Rain sheet

The header and the line under it are the advice's own words, [above](#everything-else-the-app-says). Marco passed the English on the graph on 2027-01-01 ([D-075](DECISIONS.md)). He hasn't seen the Spanish. The lines marked proposed wait in both languages.

| Where | English | Español (México) | |
| --- | --- | --- | --- |
| On the graph, the heaviest stretch | Heavy, {time} to {time} | Fuerte, de {time} a {time} | Two lines |
| On the graph, the rest | Light. Lighter until {time} | Ligera. Más ligera hasta las {time} | |
| While sliding | Rain likely at {time}. {percent} chance, about {amount} | Lluvia probable a las {time}. {percent} de probabilidad, unos {amount} | Proposed |
| Pulled up, the total | About {amount} today | Unos {amount} hoy | Spanish proposed |
| Pulled up, a day with rain | Light rain tomorrow until {time}. {percent} chance, about {amount} | Mañana lloverá poco hasta las {time}. {percent} de probabilidad, unos {amount} | Spanish proposed |
| Pulled up, a day without | Rain isn't likely on {day} | No es probable que llueva el {day} | Proposed |
| Pulled up, the rule | Solstice says rain is likely from a {percent} chance and {amount} in an hour. | Para Solstice es probable que llueva desde {percent} de probabilidad y {amount} en una hora. | Proposed |

## Sun sheet

Marco passed the English on 2027-01-01 ([D-077](DECISIONS.md)), except the lines marked proposed. He hasn't seen the Spanish, so all of it is proposed.

| Where | English | Español (México) | |
| --- | --- | --- | --- |
| Header | Wear sunscreen until {time} | Usa bloqueador hasta las {time} | |
| Header, later today | Wear sunscreen from {time} to {time} | Usa bloqueador de {time} a {time} | Proposed |
| Header, over for today | You don't need sunscreen anymore today | Hoy ya no necesitas bloqueador | Proposed |
| Header, low all day | You don't need sunscreen today | Hoy no necesitas bloqueador | Proposed |
| Header, UV 8 or more | Wear sunscreen and look for shade around midday | Usa bloqueador y busca sombra cerca del mediodía | Proposed here, approved for the alert |
| Header, after sunset | Wear sunscreen tomorrow from {time} to {time} | Mañana usa bloqueador de {time} a {time} | Proposed |
| Line under it | UV {index}, {level} | UV {index}, {level} | |
| Levels | Low. Moderate. High. Very high. Extreme | Bajo. Moderado. Alto. Muy alto. Extremo | |
| Daylight | {hours} h {minutes} min of light left. Sunset {time} | {hours} h {minutes} min de luz. Atardecer {time} | Three lines |
| Daylight, at night | {hours} h {minutes} min until sunrise. Sunrise {time} | {hours} h {minutes} min para el amanecer. Amanecer {time} | Three lines |
| UV card | {level} UV. Strongest until {time} | UV {level}. Más fuerte hasta las {time} | Two lines |
| UV card, after sunset | {level} UV. Tomorrow until {time} | UV {level}. Mañana hasta las {time} | Two lines |
| UV card, strongest hours over | Low UV. For the rest of the day | UV bajo. Por el resto del día | Proposed |
| Golden hour | Golden hour will start at {time} | La hora dorada empezará a las {time} | |
| Longer days | The days are getting longer. {minutes} minutes more than a week ago | Los días se están alargando. {minutes} minutos más que hace una semana | Two lines |
| Longer days, after June | The days are getting shorter. {minutes} minutes less than a week ago | Los días se están acortando. {minutes} minutos menos que hace una semana | Proposed |

## Conditional texts (reference)

The original app picked these texts by checking conditions top to bottom. The conditions are useful; the old wording was never approved and needs Marco's review before reuse.

| Where | Conditions, in order |
| --- | --- |
| Sun path center | Within 1 hour of sunset or sunrise: time until it. By day: UV in four bands (under 3, 3 to 5, 6 to 7, 8 and above). At night: moon phase. Idea: daylight length. |
| Hourly card title | About temperature only (Marco, 2026-12-30). Rain shows as icons under the hours, and the umbrella advice or the rain card says when. Drop or rise of 2° or more within 6 hours: going down or up to a temperature. Otherwise: steady. |
| Rain card header | The advice's own sentence: [Rain card](RAIN_CARD.md#words-2027-01-01). |
| Messages | Opening a place from search; a place removed (with Undo). |
| Place window label | Visiting · local time, offset from the phone. |
| Moon | Phase name; ideas such as "Full moon in 5 days" and moonrise time. |
