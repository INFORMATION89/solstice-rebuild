# Slice 11: The moving sky

Status: waiting for Marco. He asked for this plan on Jan 1: "Static base looks good, how do we animate it?" Nothing here is built, and building starts when he says so. Numbers in parentheses point to [his choices](#marcos-choices).

The colors, the light's place and the times of day stay as [Background](BACKGROUND.md) has them. This page says how they move. Numbers marked "worked out" come from drawing the skies on a computer with [these scripts](references/source/sky-motion/), for a screen 412 dp wide. None was seen on a phone.

Picture: [a day, the wind and a weather change](references/background-motion.jpg). The card text in it is sample text. It was made before he chose [motion without wind](#the-wind), so the foggy one says that it's still.

## Outcome

Someone leaves Solstice open and the sky is alive, slowly, like the one outside. When it starts to rain, the sky turns into the rainy one in front of them. Text stays readable, and the phone doesn't get slower or warmer for it.

## What moves

The same rules work for every sky. What makes each one different is its wind, its clouds and the time.

| What | How it moves | When |
| --- | --- | --- |
| The three color fields | Each one floats around the spot it has today, on a loop of its own, so they never line up | Always, faster with wind |
| The light | With the sun by day, with the night path after dark | Always |
| A cloud passing | The light gets weaker and wider, and comes back | Partly cloudy, by day (2) |
| Stars | They twinkle, out of step | Clear nights, and half as many when partly cloudy (6) |
| Grain | Stands still, so it reads as paper and not as TV noise | Never |

So a foggy morning with no wind barely moves, and a storm is the fastest sky. Rain, snow and storms have no drops, flakes or flashes ([decided](FORECAST.md#living-sky) on Dec 17 and 21).

### The wind

| Value | Set to | Where it comes from |
| --- | --- | --- |
| How far a field floats (1) | A quarter of the width to each side, and a quarter of that up and down | The [quarter steps](BACKGROUND.md#where-the-values-come-from) every other size in the sky uses |
| No wind | The slowest loop | Marco, 2027-01-01: "always a bit of motion even with no wind" ([D-073](DECISIONS.md)). Under 1 km/h is "calm" on the [Beaufort scale](https://www.canada.ca/en/environment-climate-change/services/general-marine-weather-information/understanding-forecasts/beaufort-wind-scale-table.html) |
| Slowest loop | 90 s, up to 1 km/h | The range in [Background](BACKGROUND.md#movement) |
| Fastest loop | 40 s, from 50 km/h (3) | The same range. 50 km/h is "near gale", whole trees moving, and where the [wind card](FORECAST.md#cards) starts for gusts |
| Between them | In step with the wind | |
| The three loops | The accent field as above, the upper one a quarter longer, the low one half longer | Quarter steps |
| A cloud passing (2) | One per loop. The light goes from the partly cloudy strength and size to the cloudy ones | Both are in [Skies](BACKGROUND.md#skies) |
| Twinkle (6) | Up to 30% dimmer, 4 to 9 s each | By eye. A tenth of the fields' loops, to tune on the phone |

Background says 8% of the width. Worked out, that changes most of the sky by about 5 steps of color out of 255, over 20 seconds or more. The grain alone varies by 8 by day, so the movement would barely be seen. With a quarter it's about 15.

When the wind changes, the speed changes and the fields go on from where they are. With no wind reading it moves as with no wind.

## When the weather changes

1. **It blends for 3 seconds (5):** colors, light, glass, grain and stars together. It starts and ends slowly.
2. **The word, the sky and the toolbar's icon change together.** They come from the same rule, in [one story on the screen](SLICE_10.md#one-story-on-the-screen).
3. **Text and status bar icons switch once,** at the moment both colors read equally well. That's 1.5 to 2 seconds in, depending on the two skies.
4. **If it changes again meanwhile,** it goes on from the colors on screen.
5. **The fields and the light don't jump.** They keep their spot while the colors change under them.

Worked out for every pair that switches text: small text is under 4.5:1 for less than one second, and never under 3:1. That's why it can't be slower.

It blends only if you're looking. If you come back to the app hours later, the right sky is there at once, as with [temperatures](PULL_TO_REFRESH.md#edge-cases). Another place has its own sky, with no blend between them.

## The light through the day

This already works in the newest build. It moves once a minute, and the evening switches at once.

| In Tijuana on Jan 1 | The sky |
| --- | --- |
| 5:53 to 6:23 AM | Night turns into twilight, and the stars fade out |
| 6:34 AM | Twilight to sunrise, a 3 second blend |
| 6:55 to 7:28 AM | Sunrise turns into day |
| Until 4:17 PM | The light goes from the left edge to the right one, highest at noon |
| 4:17 to 4:50 PM | Day turns into sunset |
| 5:11 PM | Sunset to twilight, a 3 second blend |
| 5:21 to 5:52 PM | The sun's light fades out on the right. The moon glow fades in on the left, and so do the stars |
| The rest of the night | The glow crosses to the right, highest in the middle of the night |

Two things change:

- **Between minutes it glides.** At dusk one minute changes the sky by up to 4 steps of color. That's little, but a glide costs nothing extra.
- **The two blends happen in front of you** if the app is open, like a weather change. They last 3 seconds because no text color reads well [between a light and a dark sky](BACKGROUND.md#time-of-day).

Other weather has only a day sky and a night sky, and makes that one change at the same time as 5:11 PM and 6:34 AM here.

## When you touch it

| Moment | The sky |
| --- | --- |
| The app starts (4) | The light rises once from the horizon to its place, in 3 seconds. Everything else is there and works from the start. Coming back to the app doesn't repeat it |
| Swiping to another page | The light moves 4% of the width against the swipe, in step with the finger |
| Scrolling (7) | The sky moves up 4% of what the cards move |
| Pulling down | Later, with [Pull to refresh](PULL_TO_REFRESH.md), which is on hold. The light is built so that page can lower, dim and pulse it |

While a finger moves the page, the fields wait where they are. Nobody notices, and the finger gets all of the phone's speed.

## Where it moves

On Forecast, an opened place, the preview and the cards in Places, and only what's on screen. The [first screen](SETTINGS_SCREENS.md) will use the same sky when it's built. Outlook stands still, as [decided](OUTLOOK_SCREEN.md#the-sky). While you swipe between Outlook and Forecast, both draw from the same numbers, so they still meet as one sky.

### The cards in Places

Marco wants them to move too ([D-072](DECISIONS.md)). Until now they stood still, to save battery and so that they don't compete.

- **Each card moves with its own wind, clouds and sun,** so a windy place moves faster than a calm one. Weather and evening changes blend there too.
- **The colors float sideways only,** up to a quarter of the card's width. A card is so short that floating up and down would put lighter colors behind the text. Worked out, sideways keeps 4.5:1 on all 17 skies. Floating both ways doesn't.
- **They wait while you scroll, swipe or edit the list.** With six cards moving at once, that's when it would distract and slow things down.
- **No stars and no rise at the start.** Stars would sit behind the text, and the rise belongs to Forecast.
- **A card that opens goes on moving from where it was,** because its page uses the same numbers.

**What it costs:** six cards together are about one screen of sky, so it's close to the work of Forecast. They have no glass over them, so only the toolbar has to blur again. Cards that aren't on screen draw nothing.

## When it stands still

| Case | What happens |
| --- | --- |
| The [Moving sky](SETTINGS_AND_ONBOARDING.md) switch is off, Android's "Remove animations" or battery saver | A still sky, with the fields at their usual spot. The light moves once a minute, weather changes fade in 150 ms, and the light is in place from the start |
| Another page, a sheet or search covers it, another app is open, or the screen is off | Nothing is drawn. It goes on from there when you come back |

Settings isn't built yet, so the switch comes with it. Until then the phone's two settings do the job. The fade is the one [Pull to refresh](PULL_TO_REFRESH.md#reduce-motion-and-accessibility) has for Reduce Motion.

## How it stays fast

**It draws 10 times a second, not 90.** At the strongest wind, a tenth of a second changes any point by about half a step of color at most, less than a screen can show. So the sky looks the same and the phone does a ninth of the work. Blends, the light's rise and anything under your finger get every frame, for a few seconds.

**A frame moves four soft shapes.** The three fields and the light are drawn by the graphics chip, with the numbers of today's picture. No card, text or layout is built again.

**One way for every phone.** Background planned a small graphics program for Android 13 and up, and a still sky for older phones. Soft shapes don't need it, so Android 10 to 12 move too. The rounding error is under 2 steps of color, and the grain hides it. If a dark sky shows bands on the phone, that program is the way out.

**The glass is the expensive part.** Cards and the toolbar blur what's behind them, so each new drawing of the sky makes them blur again. Haze's own [test](https://chrisbanes.github.io/haze/latest/benchmark-results/) on a Pixel 8a stays well inside the time for a frame with a moving background, but it doesn't measure the graphics chip. If it's too much on the Pixel 7, cards can skip the blur: the sky is so soft that blurring it changes less than 2 steps of color. They keep Haze's grain and tint, and look the same. The toolbar always needs the blur, because cards pass under it.

**How we check it,** once, at the end, after "use my phone":

1. Record the phone's own frame times while scrolling, swiping and changing weather, on a release build. The Pixel 7 shows 90 frames a second, so each has 11 milliseconds. Pass: 95 of 100 frames make it.
2. Leave Forecast open for 10 minutes moving and 10 minutes still, and compare. Pixel phones from the 6 on [report the power](https://developer.android.com/studio/profile/power-profiler) of the graphics chip and the screen. Marco gets the difference in plain words and decides if it's worth it.

Places is checked the same way, with six cards on screen.

If it fails, in this order: cards skip the blur, scrolling stops moving the sky, the fields draw 5 times a second.

## Build

Each step is its own pull request, on top of the newest app branch at that time. Sonnet writes all of them.

| Step | What | Review by another session | Waits for |
| --- | --- | --- | --- |
| 1 | The sky drawn from live numbers instead of one picture, equal to today's. Weather and evening changes blend, and text switches once | No | His word |
| 2 | Keep the wind Meridian already sends, now and for each hour. The app drops it today | Yes, Opus. Weather data | His word |
| 3 | The fields, the passing cloud and the stars, and everything in [When it stands still](#when-it-stands-still) | No. Marco tries it | 1, 2 |
| 4 | The light rises at the start, glides between minutes and answers a page swipe | No. Marco tries it | 1 |
| 5 | The cards in Places | No. Marco tries it | 3, 4 |
| 6 | Scrolling, then the check on his phone | No | 3, 4, 5 |

Step 1 fixes what you see today, a sky that switches at once. It can go first and alone.

With his yes, these pages change in the same pull request: [Background](BACKGROUND.md) (8%, the graphics program and the open lines under Movement), and [Pull to refresh](PULL_TO_REFRESH.md), whose blend is shorter than 3 seconds.

## Limits

- No new colors, shapes, text or settings, and no vibration.
- No rain, snow, clouds or lightning drawn on the sky.
- The premium feel of the rest of the app, buttons, cards and vibration included, has its own plan. The two meet in one place: the light answering a touch.
- Nothing goes on Marco's phone before "use my phone".

## Done when

1. With the movement off, all 17 skies match [their picture](references/background-skies.jpg).
2. A small test with a made-up clock shows that the fields keep the slowest loop without wind and change speed without a jump, that a second change starts from the colors on screen, and that nothing is drawn while the sky is covered.
3. Text passes on screenshots of every sky with the fields at their farthest. Worked out, contrast drops by 0.05 at most, and 0.06 on the cards in Places. Clear night is still the tight one, 4.47 in its top left corner.
4. **Marco tries three things on the Pixel 7:** leave Forecast and Places open for a minute on a windy day, watch a weather change, and watch the light at 5:11 PM or 6:34 AM. A debug build can play the last two at any time. Nothing should jump, flicker or pull your eyes off the temperature.
5. The [check](#how-it-stays-fast) is done and its numbers are in the pull request.

## Stop and ask Marco when

- it looks worse than the still sky he likes
- it can't pass the check without removing something he'd see
- something needs a color, text or motion that isn't here

## Marco's choices

He decided on Jan 1 that [the cards in Places](#the-cards-in-places) move too. The rest wait for his yes, each with the pick first.

1. **How far the colors float:** a quarter of the width. The other way is 8%, as written before, which can barely be seen.
2. **A cloud passing on partly cloudy days:** yes, the light softens and comes back. It's the only new idea here. The other way is that partly cloudy moves like the rest.
3. **Wind:** fastest at 50 km/h. He already chose that the sky moves a bit with no wind.
4. **When the app starts:** the light rises once, in 3 seconds. At night the moon glow does it.
5. **A weather change:** 3 seconds, and only if you're looking.
6. **Stars:** they twinkle slowly, with half as many on partly cloudy nights.
7. **Scrolling:** the sky follows a little, 4%, the same as with a swipe. It's the first thing to go if scrolling isn't smooth.

## Sources

- App code at `claude/places-opening`, read only: `ForecastSky.kt`, `GlassCard.kt`, `ForecastScreen.kt`, `Sun.kt`, `MainActivity.kt`, and the public classes of Meridian `v0.1.0-alpha.2`. The original Solstice wasn't opened.
- The Beaufort scale, from Environment and Climate Change Canada.
- Haze's [benchmark results](https://chrisbanes.github.io/haze/latest/benchmark-results/) and Android's [Power Profiler](https://developer.android.com/studio/profile/power-profiler), read on Jan 1.
- Contrast: [WCAG 1.4.3](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html), as in Background.
