# Sheets and the moon

Status: **Marco passed the moon sheet on 2027-01-01** ([D-059](DECISIONS.md)), and its other nights the same day ([D-066](DECISIONS.md)). **He passed the [hourly sheet](#hourly-sheet) that day too** ([D-070](DECISIONS.md)), the [rain sheet](#rain-sheet) as it opens ([D-075](DECISIONS.md)), and the [sun sheet](#sun-sheet) ([D-077](DECISIONS.md)). Everything else here is pending since 2026-12-28, and **the UV card on Forecast isn't designed yet**. What sheets do comes from [Forecast](FORECAST.md#sheets-2026-11-22-refined-2026-11-23). This page owns how they look and move. Lines marked proposed or open wait for him, on those sheets as well. Nothing here is built.

A sheet is what a card says next. It grows out of the card, answers first and explains if you pull it up. The moon has its own sheet, black, with a dial for the date.

Pictures: [the moon sheet](references/moon.jpg), [all of it, scrolled](references/moon-scrolled.jpg), [a growing moon and a full one behind clouds](references/moon-growing-and-full.jpg), [a moon that isn't up, and another date](references/moon-not-up-and-dates.jpg), [200% text](references/moon-large-text.jpg), [the cards in Spanish](references/moon-spanish.jpg), [the hourly sheet](references/hourly.jpg), [the same pulled up](references/hourly-pulled-up.jpg), [in Spanish](references/hourly-spanish.jpg), [the rain sheet](references/rain-sheet.jpg), and [the sun sheet](references/sun.jpg). The moon's light, tilt, times and dates are real for Tijuana in January 2027. Its surface is a drawing, and the clouds and the sun sheet's UV are samples. The sun's times are real for Tijuana. The hourly sheet shows a real forecast for Mexico City, from November 29, 2026. The rain sheet's hours are made up, for a day like January 1, 2027 in Tijuana. That day's official warning was real.

## Don't regress

- A sheet grows out of what was tapped and closes back into it.
- The answer comes first, then a timeline, then what to do. Explanations only at the large height.
- One sheet at a time, never one on top of another.
- ✕ at the end of the header. Back and a pull down close it too.
- The moon sheet is plain black from edge to edge, with no stars and no sky color. The moon is the only bright thing on it.
- The moon moves with the dial, and the dial has visible ends.

## Every sheet

| Part | Value | Where it comes from |
| --- | --- | --- |
| Glass | The page's sky, blurred 24 dp, with its Base at 75% | [Toolbar](TOOLBAR.md): 75% stays readable even without blur |
| Outline | White, as on [glass cards](GLASS_AND_CARDS.md) | Same |
| Top corners | 28 dp | Material |
| Behind it | Darkened 32%, and the page steps back | Material scrim, decided Nov 22 |
| Grabber | 32 by 4 dp, 16 dp from the top | Material |
| Header | `headlineSmall` at weight 500, and a 48 dp ✕ | Material, Android touch size |
| Cards inside | The same glass card, 16 dp at the sides, 8 dp apart | Glass and cards |
| Medium | As tall as its content, up to half the screen | Material's half height |
| Large | Up to the status bar, then it scrolls | Decided |

- A sheet follows the sky, like everything on Forecast. Secondary text at 75% is at least 5.3:1 on all 17 skies.
- **Order:** the answer as the header, one line on what to do, the timeline, then at the large height the details, a short explanation with Read more, and where it comes from.
- **A grabber means two heights.** Tapping it switches between them, and TalkBack has the same action. A sheet with one height has no grabber, only ✕. This settles LOOK_AND_FEEL.md's open item on handles (proposed).
- How far the page steps back is set on the Pixel 7. If it drops frames, keep the darkening alone.
- Timelines look like the [rain graph](RAIN_CARD.md#graph): thin pills, with the words on them. Bars use the sky's text color at 60%, and now is at full strength. That's at least 4:1.

The moon sheet is the exception to the glass and the page's sky: [it's black](#moon-sheet).

On Places and Outlook, sheets use the theme glass from [Toolbar](TOOLBAR.md).

[Forecast's table](FORECAST.md#sheets-2026-11-22-refined-2026-11-23) lists what each sheet holds. This layout fits all of them, so each one still needs only its words and data confirmed.

## Hourly sheet

**Passed (Marco, 2027-01-01).** It opens from the Hourly card. The next 12 hours are a strip of Solstice's own skies, one blending into the next, and the temperature is a line across them. He chose it from [three](references/options/hourly-ideas.jpg) [ideas](references/options/hourly-ideas-pulled-up.jpg). The first drawing had the temperatures in a row above, and he couldn't tell what the line meant. Now each number sits on the line, at its hour.

| Part | Medium | Large adds |
| --- | --- | --- |
| Header | Where the temperature is going, and by when: "It will drop to 6° by 3 AM" | |
| Line under it | The sky, and rain if there is any: "Rain from 3 to 8 AM, then sunny." | |
| Strips | The next 12 hours, with a number every 3 | One per day, from midnight to midnight, with only the day's low and high. The title is a sentence: "Tomorrow will be sunny, up to 19°" |
| Rain | | When, then the chance and the amount |
| Wind | | How strong and when it peaks, then the speed and gusts |

- **Temperatures are feels-like,** the same as the big number, or actual if the person [picked that](FORECAST_SCREEN.md#one-kind-of-temperature).
- **No scale and no graph to read.** Rain and wind are two sentences each. Every strip on the sheet shares one temperature scale, so a line that's higher is warmer.
- **Days:** tomorrow is always there. The day after shows when the sheet opens after noon, since 48 hours then reach past its own noon (proposed).
- **No humidity.** Meridian gives it for now only, not for each hour.
- Chance, amount and icons follow the [rain rule](FORECAST.md#the-rain-rule-2026-11-22), so an hour with unlikely rain shows a cloud.
- **Heavy rain and warnings** use the same rule and words as the advice on Forecast, from [Slice 10](SLICE_10.md). While a warning changes that advice, the line under the header ends with its sentence (proposed).

### The strip

| Part | Value | Where it comes from |
| --- | --- | --- |
| Place | In a glass card, 16 dp from its edges | [Glass and cards](GLASS_AND_CARDS.md#layout) |
| Height | 132 dp: 42 above the line for a number, 42 between the coldest and the warmest, 48 below for the icons | As drawn. To check on the Pixel 7 |
| Corners | 18 dp | The strip in the moon's Clouds card |
| Skies | The [17 skies](BACKGROUND.md), by each hour's weather and the sun's height, blended across the change of hour | Background |
| Line | 2.5 dp, in the text color of the sky behind it | As drawn. Between the 2 and 3 dp of Forecast's path |
| Dots | 8 dp, one under each number | As drawn |
| Numbers | 16 sp, weight 500 | [Hourly temperatures](DESIGN.md#shared-by-every-page) |
| Icons | 20 dp, one for each stretch of the same weather, 12 dp from the bottom. The highest chance goes beside the rain icon | Hourly card. Icons under Material's 24 dp, so the line stays first |
| Hours | 12 sp, under the strip. AM or PM on the first one, at noon and at midnight | The card's times |

- **Contrast:** a number beside a change of sky moves sideways until it has 4.5:1, and no more than it needs. In the pictures the lowest is 4.8:1.
- A stretch too short for its icon goes without one. Sliding a finger still names it.

### Sliding a finger

- The header becomes that hour, "11° at 7 PM", and the line under it gives the rest: "Cloudy. Wind 12 km/h, 4% chance of rain." Nothing else moves.
- A thin line marks the hour, and the dot on it grows to 16 dp.
- It moves hour by hour. Lifting the finger brings the first header back (proposed).
- An hour with likely rain says "Rain likely", as on [the page](SLICE_10.md#one-story-on-the-screen) (proposed).
- Vibration on each hour isn't decided. He only asked for it on the moon's dial.

### If the skies don't work on a phone

Marco likes this idea and isn't sure it will work in practice. He also liked [the third idea, One line](references/options/hourly-ideas.jpg): the same line from warm orange to cool blue on the plain glass card, with the icons and hours under it. **That's the backup.** The header, the numbers, the sliding, the days and the sentences stay the same, so only the line's color and what's behind it change. He decides after seeing the skies on his Pixel 7. Look at these first:

- a day with many changes, like showers on and off
- the numbers on every pair of skies, outdoors
- whether it's clear at a glance that the colors are the sky and not the temperature

## Rain sheet

**Passed as it opens (Marco, 2027-01-01): "Only 2, the rain in words".** It's the second of [three ideas](references/options/rain-sheet-ideas.jpg). It opens from the [rain card](RAIN_CARD.md), and from the umbrella advice when that takes the card's place. It says what to take first, and when the rain comes second. Marco: "what matters is that it let's you know to be prepared ahead".

| Order | What shows | Where it comes from |
| --- | --- | --- |
| Header | What to take: "Take an umbrella. Wear boots." | The advice on Forecast, with the same rule and words ([Slice 10](SLICE_10.md)) |
| Line under it | When and how likely: "Heavy rain from 1 to 4 PM. 90% chance." | Same |
| Official warning | [The warning card](ALERTS_AND_MESSAGES.md#the-warning-card), only while there is one. A tap changes this sheet into the warning's (proposed) | Alerts |
| The rain | The rain card's thin lines for the rest of the day, in a glass card, with the words written on them | Below |

### The words on the rain

- The heaviest stretch gets its level and its hours above it, "Heavy" and "1 to 4 PM", and its lines are at full strength. The rest are at 55%.
- Lighter stretches get a word if there's room, like "Light" or "Lighter until 9".
- There are no level names on the left and no lines across, so there's no scale to read. The [rain card](RAIN_CARD.md#graph) has the words too.
- Everything else about the lines is the rain card's: color, width, smoothing, heights and dots for dry hours. They're 116 dp tall here, against 80 dp on the card.
- It runs from now to 11 PM, where [today's rain](SLICE_10.md#heavy-rain-on-forecast) ends. Opened later than 5 PM it covers the next 6 hours, like the card's hourly graph (proposed).
- **Sliding a finger** gives the real hour behind the drawing, as on the [hourly sheet](#sliding-a-finger): "Rain likely at 2 PM", then "90% chance, about 12 mm". This replaces the amount or chance switch. The first sentence is proposed.

### Pulled up

Described to Marco in words on 2027-01-01 and not drawn. In sentences, with no more graphs:

1. **How much in all:** "About 50 mm today". If a warning gives an amount, that number stays in the warning's own sheet.
2. **The next two days,** one sentence each: "Light rain tomorrow until 11 AM. 60% chance, about 4 mm", or "Rain isn't likely on Sunday".
3. **What counts as rain:** "Solstice says rain is likely from a 40% chance and 0.2 mm in an hour."
4. **Where this comes from,** and when it was updated.

### Other days

- **A storm:** "Stay indoors from 4 to 7 PM." Then "A storm is likely. 60% chance." On the lines, those hours say "Storm" (proposed).
- **A warning, and our forecast is dry:** "Take an umbrella. Wear boots." Then "It could rain hard. An official rain warning covers this area", and the warning card. There are no lines, because we have no hours to show. Below [the limit](SLICE_10.md#where-it-could-rain-hard-starts), without boots or "It could rain hard".
- **A warning, and our forecast has lighter rain:** the line gives our hours, then adds "It could rain hard" from the limit up. The lines stay as our forecast has them.

- **Light rain:** only "Take an umbrella." The sheet is shorter, because it's as tall as its content.
- **Raining with a dry forecast:** "It's raining now", with no end time and no lines (proposed).
- **Snow:** the same sheet with snow's words and advice (proposed, not drawn).

## Sun sheet

**Passed (Marco, 2027-01-01): "Add and merge it".** [The picture](references/sun.jpg) shows it pulled up in winter, and its cards on a summer day and after sunset. It opens from the sun path, and from the UV card on Forecast, which isn't designed yet. It's glass on the page's sky, like the hourly and rain sheets. It has no big sun and no dial: the moon changes every day, but the sun looks the same and Forecast already has its path.

| Order | What shows |
| --- | --- |
| Header | What to do: "Wear sunscreen until 1 PM". Under it, the index and its level: "UV 3, moderate" |
| Switch | [Sun and Moon](#sun-and-moon-in-one-sheet) |
| [Daylight](#daylight) and [UV](#uv-by-hour) | Side by side, 184 dp tall |
| Golden hour | When it starts, over a strip of that evening's own skies, with the sun in the middle of it |
| Longer days | "The days are getting longer", how much in a week, and a bar for each month with this one in orange |

- **Medium** holds the header, the switch and the first two cards. Large adds the rest (proposed, the halfway view isn't drawn with the bars).
- **Every value is also in words.** The sun's Apricot Orange is only 1.8:1 on light glass, so no one should have to read it from the color.

### Daylight

Marco: "Daylight card is perfect".

- "4 h 55 min", "of light left". A sun 76 dp across sinks behind a horizon as the light runs out. What's still above it is the share of the day that's left: all of it at sunrise, half at midday, none at sunset. The time of sunset goes under the horizon.
- After sunset the horizon is empty: "9 h 51 min", "until sunrise", with that time under it.
- On a day when the sun doesn't set or rise, it says so and has no time (proposed, words open).

### UV by hour

One bar for each hour. Marco sent a picture of another app's card with bars by hour, "Something like this could be more useful", then asked for thicker bars and a gradient. Ours keeps that form and takes its colors, words and sizes from Solstice.

| Part | Value | Where it comes from |
| --- | --- | --- |
| Hours | 11, with the strongest one in the middle | Keeps the bars one width all year. To check on his phone |
| Bars | About 12 dp wide on the Pixel 7, 2 dp apart, 80 dp tall, round ends | The width that 11 bars leave in half a row. The rest is as drawn |
| Full bar | UV 11, and anything above it | The WHO's last level starts there |
| Track | Text color at 10% | As drawn |
| Color | Each bar climbs through the scale: pale yellow at 0, yellow at 3, orange at 6, red at 8, purple at 11 | The WHO's levels, in Wada colors |
| Gray bars | Hours that round to less than 3 | No sunscreen needed under 3, [by the WHO](RECOMMENDATIONS.md) |
| This hour | Full color and its time in weight 500. The others at 72% | As drawn. To check on his phone |

The color of each level is in [Colors](#colors-of-the-sun-sheet-and-the-uv-button). The UV button on Forecast uses the same ones.

- **Words:** the day's highest level, "Moderate UV", and until when it lasts, "Strongest until 1 PM". That's the end of the last hour at that level. After sunset, tomorrow's bars with "Tomorrow until 1 PM".
- An hour with no UV is an empty track. Under about UV 1.7 a bar is as short as its round ends allow, so those hours look the same. They're all gray.
- An hour of 3 or more may never be left out. In the summer sample the first hours outside reach 0.9 and 2.2. If a place has more, the card needs more bars (proposed).
- The index already counts clouds. It comes from Open-Meteo through Meridian, for each hour.
- **Open, contrast:** the yellow is 1:1 against the light track and the orange 1.8:1, so the bars stand out by color alone. Someone who doesn't see those colors well only has the words. Red is 3.6:1 and purple 4.1:1. Settle it on his phone, for example with a darker yellow or a thin edge.

### Golden hour and longer days

- Golden hour is drawn from when the sun is 6° above the horizon until sunset, a common measure among photographers (proposed). The strip covers 3 hours. Whether it also shows the one after sunrise is open.
- Each month's bar is the daylight on its 15th. The bars don't start at zero, so the change can be seen. The scale has to fit other latitudes, which isn't worked out.
- From June's solstice it says "The days are getting shorter". When a week changes less than a minute, it says they're about the same (proposed).

### Colors of the sun sheet and the UV button

Marco, 2027-01-01: "make sure to set the colors in the docs for every element using real values from our wada pallettes". Values come from the [same dataset as the skies](SKY_PALETTES.md#provenance), checked on 2027-01-01. `A + B 50%` is `Mix(A, B, .50)` from there.

**UV levels.** The colors come from several combinations, so the scale as a whole isn't one of Wada's.

| Level | Swatch | Value | Wada combinations |
| --- | --- | --- | --- |
| Low, under 3 | None | | |
| Moderate, from 3 | Yellow Orange `#F99D1B` + Sulpher Yellow `#F5ECC2` 50% | `#F7C56F` | Both in 151 |
| High, from 6 | Orange | `#F37420` | 272, the one Outlook's pills use |
| Very high, from 8 | Carmine | `#CC1236` | 39, 117, 122 and 5 more |
| Extreme, from 11 | Blue Violet | `#6450A1` | 196 |

**Every element**

| Element | Color | Wada |
| --- | --- | --- |
| Sheet and cards | The [glass](GLASS_AND_CARDS.md#the-glass) over the sky | The sky's own, [by combination](BACKGROUND.md#skies). The white in the glass isn't from Wada |
| Text | `#111314` by day, `#FFFFFF` at night. Secondary text at 85% | Not from Wada. The app's text colors |
| Switch | The side that's on is the text color, with the card's color for its words. The other is the text color at 12% | Not from Wada |
| Horizon line | Text color at 45% | Not from Wada |
| Sun | Apricot Orange `#F68C50`, as on [the sun path](FORECAST_SCREEN.md) | 309, the sunset's |
| The sun's edge | It goes to English Red `#D96629` | 1, 131, 190, 308 and 339. Not in the sun's own combination |
| UV bars | The levels above. At 0 the color is the yellow mixed 55% into the card | As above |
| UV bars under 3 | Text color, from 14% at UV 0 to 39% at 2.5 | Not from Wada |
| UV tracks | Text color at 10% | Not from Wada |
| Golden hour strip | The average of the Clear day, Sunset, Twilight and Clear night skies, one into the next | 294, 309, 205 and 331. Averages, so no swatch has these values |
| Month bars | This month in Apricot Orange `#F68C50`. The others are the text color at 45% | 309 |
| [UV button](#the-uv-button-on-forecast) | The glass + the level's color 50%. Yellow 25% on rain and storm | As above |

Proposed for the strip, so it also uses exact values, one from each of those skies: Sulpher Yellow + white 25% `#F8F1D1`, Golden Yellow `#F3A257`, Violet + Vinaceous Cinnamon 25% `#775A88`, and Violet + Deep Lyons Blue 50% `#364186`. They're close to the averages in the picture, but it isn't drawn with them.

### The UV button on Forecast

**Passed (Marco, 2027-01-01): "Colored with glass", and "Merge both" once he saw it.** The pill in the middle of the sun path, "UV 3, moderate", takes the color of its level. It's the recipe of [a serious warning](ALERTS_AND_MESSAGES.md#colors): half glass, half color, with the text at full strength and the cards' outline. Under 3 it's plain glass. The words are always there. [The picture](references/uv-button.jpg) shows it on Forecast, and every level on three skies.

The lowest contrast of its text, with the light anywhere the sun can be ([script](references/source/sun/pill_contrast.py)). It should be 4.5:1 or more.

| Sky | Low | Moderate | High | Very high | Extreme |
| --- | --- | --- | --- | --- | --- |
| Clear | 13.2 | 12.3 | 9.0 | 5.9 | 6.6 |
| Partly cloudy | 13.3 | 12.3 | 9.1 | 6.0 | 6.6 |
| Cloudy | 14.4 | 12.8 | 9.4 | 6.2 | 7.0 |
| Rain | 6.5 | **4.4** | 4.6 | 7.5 | 6.6 |
| Storm | 9.1 | 5.5 | 5.1 | 8.0 | 7.7 |
| Snow | 16.7 | 13.9 | 10.3 | 6.8 | 7.7 |
| Fog | 15.0 | 13.1 | 9.7 | 6.4 | 7.2 |
| Sunrise | 12.5 | 12.0 | 8.8 | 5.8 | 6.4 |
| Sunset | 10.5 | 11.0 | 8.2 | 5.5 | 5.7 |

- **Rain and storm:** yellow is mixed at 25% there, because at 50% the white text drops to 3.1:1 on rain. At 25% rain's worst case is still just under 4.5:1, and the yellow looks a bit gray over the blue. Check both on his phone.
- **Plain during warnings (Marco, 2027-01-01).** While a severe or extreme warning shows, the pill goes back to plain glass and keeps its words. Its orange from 6 looks almost like a severe warning's English Red, and its red from 8 is an extreme warning's Carmine. The strong color on the page stays with the warning.
- The UV card on Forecast isn't designed yet.

### Other days (proposed)

| Day | Header |
| --- | --- |
| UV will reach 3 later | Wear sunscreen from 11 AM to 1 PM |
| UV is under 3 for the rest of the day | You don't need sunscreen anymore today |
| UV never reaches 3, as on a cloudy winter day | You don't need sunscreen today |
| UV 8 or more | Wear sunscreen and look for shade around midday |
| After sunset | Wear sunscreen tomorrow from 11 AM to 1 PM |

- When the strongest hours are over but it's still day, the UV card gives the current level, "Low UV", and "For the rest of the day".

### Sun and moon in one sheet

**A switch at the top goes between Sun and Moon (Marco, 2026-12-29).** The sheet opens on whichever is up: Sun by day, Moon at night. It replaces the Moon tonight row of Dec 27. The hero gets no extra button.

- The switch is Material's connected buttons, two halves of the same width, under the ✕ (proposed).
- From the UV card it always opens on Sun.
- The moon sheet keeps 48 dp free for the switch, with 24 dp above and below.
- **Heights:** Sun has two and Moon is full screen. Going to Moon, the sheet rises and darkens to black. Going back, it returns to the height it had (proposed).

## Moon sheet

**Passed (Marco, 2027-01-01).** One height, full screen under the status bar, with ✕ and no grabber. It scrolls. From the top: the phase, the date, room for the switch, the moon, the dial and six cards.

| Part | Value | Where it comes from |
| --- | --- | --- |
| Background | `#000000`, by day too | Marco: "a special exception". The same black as [plain pages](DESIGN.md#shared-by-every-page) in dark mode |
| Edge of the sheet | 1 dp, white at 25% | The outline of [glass cards](GLASS_AND_CARDS.md#the-glass) on dark skies. It shows the edge on Storm night too, whose top is black |
| Phase | `headlineSmall`, weight 500 | A sheet's title, in the [shared sizes](DESIGN.md#shared-by-every-page) |
| Date | 16 over 24 sp, 4 dp under the phase | Shared sizes |
| Moon | Three quarters of the sheet's width, lit and tilted as in the sky right now | Tilt decided Nov 21. The size follows the skies' [rule of quarters](BACKGROUND.md#where-the-values-come-from) |
| Dark side | Faint, never pure black. Brightest at new moon, gone at full, like the light the real one gets from Earth | How strong is by eye. Tune on the phone (proposed) |
| Between the moon, the dial and the first card | 24 dp | Shared spacing, between sections |

He compared [plain black and black with glass](references/options/moon-black-or-glass.jpg) and chose glass. He turned down the original moon card's three sentences and its colors on 2026-12-28.

### Dial

- Seven days fit the width, so a day is a seventh of it. Each day has a tall tick, 2 by 16 dp, and every 6 hours a small one, 1 by 8 dp.
- Day names above the tall ticks, `labelLarge`, and "Today" for today. The phase's icon, 16 dp like [Forecast's marker](FORECAST_SCREEN.md#sun-and-moon-path), goes over the [date of a main phase](#which-date-a-phase-belongs-to).
- **The center mark is white and stays put, 4 by 32 dp,** the size of Material's grabber. The days move under it.
- **"Today" is pale blue** (Pale King's Blue `#A7D4E4`, the night color of Forecast's path). On the cards, that blue marks today or now as well. Nothing else uses it.
- Names fade toward the edges: 100, 85, 70 and 55%. The faintest is 6.2:1 on black.
- Marco's reference is Apple's timer dial. Apple Weather's moon page also has a week ruler with a blue mark, so never make the center mark blue.
- Once today is out of view, an arrow at the edge points to it. Tapping the arrow comes back to today ([D-061](DECISIONS.md)). It's pale blue, on a 40 dp glass circle with a 48 dp touch area (size proposed).
- It goes one month each way (D-061), which covers a full round of phases. The ends stretch and spring back.
- It rests on days. Phase and light follow it live. Other dates keep today's tilt, and the cards go straight to the day where a flick lands (D-061).
- It vibrates (Marco, 2027-01-01): one light tick per day, never a buzz. [The details](SLICE_08.md#what-you-feel) are tuned on his phone. The original ticked every 6 hours and bumped every day.

### Cards

Six [glass cards](GLASS_AND_CARDS.md#the-glass), chosen by Marco from [eleven](references/options/moon-cards-1.jpg) [ideas](references/options/moon-cards-2.jpg): numbers 2, 3, 6, 7, 9 and 10. Same corners, padding, gaps and outline as every card. On black there's nothing to blur, so the tint is 30% of Clear night's Base over black, `#0C0A14`. Its secondary text is at least 13.9:1. The words are in [Text in the app](COPY.md#moon-sheet).

| Card | Shows | Drawn as |
| --- | --- | --- |
| Clouds | When the moon is easiest to see | A strip of the hours when it's dark and the moon is up, 36 dp tall. Clouds cover it hour by hour, and the moon sits in the clearest part |
| Path | Where to look, and when the moon rises and sets | The moon's arc over a horizon from east to west, 88 dp tall like Forecast's path. [Straight up is the top edge](#the-path). The part already gone is pale blue and 3 dp, the rest white at 70% and 2 dp, as on Forecast's path |
| Light | How much is lit, and how fast that changes | A flat moon, tilted like the big one. Each shade is the part that goes dark, or lights up, by the next day, in four steps |
| Moonlight | How bright the night will be | 100 dots. The lit ones are the share of a full moon's light |
| 30 nights | The next phases | A ring of small moons, one per night, clockwise from today at the top. The next main phase is in the middle and the three after it are beside the ring |
| Light per night | How the light grows and fades over the month | One bar per night, 4 dp wide. Today is pale blue and the full moon is white |

- In that order, each full width, except Light and Moonlight, which share a row.
- The strip and the path need a place. Without coordinates, those two cards aren't there.
- The app has hourly clouds for 10 days. On a date past that, or with no weather, the Clouds card isn't there.
- The forecast only has the sky's total cloud. Thin, high clouds may not hide the moon, so the title says "easiest to see" and never promises.
- Moonlight isn't the lit share: at 33% lit, the moon gives 5% of a full moon's light. The card leaves out clouds and how high the moon is.

### Which date a phase belongs to

New moon, first quarter, full moon and last quarter belong to the calendar date when they're exact, in the place's time zone. The sheet's title, the dial, the ring and the bars all use that date. The full moon of January 22, 2027 is exact at 4:17 AM in Tijuana, so the whole of January 22 says "Full moon", also in the evening.

- Each bar in Light per night is the most of the moon that's lit on that date.
- Moonlight is the brightest the moon gets while it's dark that night. 100% is the night of the full moon's date.

### The path

- **Height:** the sine of the moon's height above the horizon, with straight up at the top edge, as on [Forecast's path](FORECAST_SCREEN.md#sun-and-moon-path). **Sideways:** how far east or west the moon is. Until January 1 both had one scale, and a high moon ran off the card. The full moon climbs to 79° in Tijuana in January, and it passes almost overhead in Mexico City.
- The title names the closest of eight directions. Higher than 67.5°, which is half of one of those steps from straight up, a direction doesn't help. The title says to look almost straight up (proposed).
- In the south, the moon crosses the north side of the sky. The middle label says North, and east is on the right (proposed).

### Other nights

| Night | What changes |
| --- | --- |
| Growing moon | The Light card says so, and its shades go the other way |
| Full or new moon | Light says "The moon is full" or "The moon is new". On the full moon's date, Light per night says "tonight", and its white bar is today's |
| A lot of moonlight | Little is less than half the moon lit. Some is half or more. Bright is at least half of a full moon's light |
| Clear all night | Clouds says until when: moonset or sunrise, whichever comes first |
| Cloudy all night | Clouds says they'll hide the moon, and it shows faintly behind them. Path names the direction and the clouds. Moonlight says it's above the clouds |
| The moon isn't up | Path says when and where it rises. The whole arc is white, and half of the moon shows at the horizon where it will come up. The big moon leans as it will at its highest |
| The moon isn't up while it's dark | The Clouds card isn't there (proposed) |
| Another date on the dial | The path is the one that starts on that date, all white, with the moon at its highest point and that time as the title. Light and Moonlight follow the dial. 30 nights and Light per night stay on today |
| New moon | You can't see it, so Path says that (proposed) |

On a date when the moon doesn't rise before midnight, Path shows the arc that's already under way.

### Where the data comes from

| Data | Source | In the app today |
| --- | --- | --- |
| Phase | Worked out on the phone from the date | Yes |
| Share lit on any day, position, rise, set and tilt | The same, with the place's coordinates | Not yet |
| Moonlight | From the phase, with the formula of Krisciunas and Schaefer (1991) | Not yet |
| Hourly clouds | Meridian v0.1.0-alpha.2 | It arrives, and Solstice drops it |
| The moon's face | NASA's map, below | Not yet |

Nothing here needs a new service.

### The moon's picture

Nothing from the original can be reused. Use NASA's CGI Moon Kit, a map of the moon made from its Lunar Reconnaissance Orbiter. Shade it from the sun's real angle, on the phone. On Android 13 and up a shader draws it. Below that, use a flat picture with the shadow drawn on top. NASA's guidelines say its pictures generally have no copyright in the United States, ask for credit, and bar its logos and any hint that it endorses the app. The kit asks for "NASA's Scientific Visualization Studio". Record the file and credit in the PR, and show the credit in the app's licenses.

## Movement

| What | How |
| --- | --- |
| Opening | The card or pill becomes the sheet: one piece of glass that grows, no fade between two |
| Dragging | Follows the finger. Past the top it stretches, and letting go settles on the nearest height in the direction of the throw |
| Catching it | Touch it while it moves and it stops there |
| Sun to moon, with the switch | The glass darkens to black, and the small moon grows into the big one |
| Phase changes | The words cross over without moving anything else |

- Springs come from the shared [motion tokens](LOOK_AND_FEEL.md). **Reduce Motion:** the sheet fades in place, the page doesn't step back, and the moon steps a day at a time.

## States

| State | What shows |
| --- | --- |
| No data for the timeline | The answer and one line saying the rest is missing. No empty graph |
| Old data | The time of the data, under the header |
| Moon with no weather | Everything but the Clouds card. The moon is worked out on the phone |
| The moon doesn't rise at all, far north or south | The path's card says so, with no arc (proposed) |

## Accessibility

- Focus goes to the header, and back to the card that opened it.
- The dial is one control. Swiping up or down with TalkBack moves a day, and it reads the date, phase and light.
- A timeline is read as one sentence, with its peak and when.
- At 200% text, Light and Moonlight stack, and every other day on the dial loses its name. The ring goes above its dates, and Rises and Sets go to the sides of the path (passed with D-066). On other sheets, medium grows past half if it has to (proposed).
- The hourly strip is one control (proposed). Swiping up or down with TalkBack moves an hour, and it reads what sliding shows. Its 200% text isn't drawn yet.
- Each moon card is read as one sentence: its title and its values. The drawings aren't read on their own.

## Build

1. One sheet with two heights and the header, on the UV card.
2. The timeline, shared with the rain card.
3. The sun sheet, then the others as their words are confirmed.
4. Moon times and phases, tested against published ones. Then the black sheet with a flat moon and the cards that need no weather.
5. The dial, then the shaded moon.
6. The Clouds card, once Solstice keeps Meridian's hourly clouds.

How the moon sheet works and its own steps, in place of 4 to 6, are in [Slice 08](SLICE_08.md), which Marco approved on 2027-01-01. Building waits for his word.

Start from Material's bottom sheet and check that its two heights, its drag and the growing out of a card can work together. Write our own only for the part that can't.

## Other docs to change with this

- **LOOK_AND_FEEL.md:** the glass row for sheets, and the handles row.

## Done when

- It matches the picture on the Pixel 7, on a light and a dark sky.
- Moon fixtures cover every phase, both hemispheres, a day with no moonrise and a place far north.
- Phase and times match published tables for three places: rise and set to 2 minutes, light to 1%, since the tables round to 1.
- Opening, catching, closing with back and cancelling back never leave a stray sheet.
- TalkBack, 200% text, right to left and Reduce Motion pass. It has been seen on Android 10, 12, 13 and current.

## Sources

Decisions of Nov 21, 22 and 23 and Dec 17 in FORECAST.md, LOOK_AND_FEEL.md and the original's docs (docs only). Sizes from Material 3. NASA's [CGI Moon Kit](https://svs.gsfc.nasa.gov/4720) and [media guidelines](https://www.nasa.gov/nasa-brand-center/images-and-media/). UV levels from the WHO, as in COPY.md. The moon's times in the picture come from the ephem library, and [the script that draws them](references/source/moon/states.py) is here too, like [the hourly sheet's](references/source/hourly/sheet.py) and [the rain sheet's](references/source/rain/ideas.py). The hourly sheet's forecast is Open-Meteo's, as recorded for Meridian's tests. Moonlight: K. Krisciunas and B. E. Schaefer, "A model of the brightness of moonlight", PASP 103, 1033 (1991). How other apps show the moon, seen in screenshots only: Apple Weather, Samsung Weather, Moonlitt and MOON.
