# The forecast

Solstice opens on your home place, with the current weather at the top and the next hours below it.

## The top of the screen

- **Place and local time.** The city, its region and the time there, so you can tell when a saved place is in another time zone.
- **Temperature.** The large number is the temperature now.
- **Feels like.** Right under it: how warm it feels once wind and humidity are counted. This is often the number that decides what you wear.
- **Conditions.** Sunny, cloudy, rain and so on.
- **Sky path.** The arc behind the temperature shows where the sun or moon is between rising and setting. The background follows the time of day at that place: day, sunset, twilight or night.
- **High and low.** Today's highest and lowest temperatures.

When there is no feels-like value, Solstice says so instead of repeating the temperature. Any other value it doesn't have reads **Unavailable**.

## Next six hours

One row per hour with the conditions and temperature, so you can see whether it gets colder before you head home.

## The summary

One or two sentences about what changes next, for example "Showers in the next few hours. Bring an umbrella." The summary only says what the forecast supports.

## Sample data

The label **Sample data** at the top means the forecast is built into the app for testing. It doesn't change with the real weather. Live forecasts come later, from Meridian, the weather engine Solstice is built on.

In a debug build, pull down from the top of Forecast and release after the tick to try the sample refresh. The page and the sky glow move as you pull. Each refresh advances a seven-step script that includes changed readings, an unchanged reading, a slow response, a failure and a simulated loss of connection.
