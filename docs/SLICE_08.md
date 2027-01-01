# Slice 08: The moon sheet

Status: proposed, 2027-01-01. Marco hasn't approved it, and nothing here is built. Numbers in parentheses point to [his choices](#marcos-choices). The look is in [Moon sheet](SHEETS_AND_MOON.md#moon-sheet), which he passed in [D-059](DECISIONS.md). This page only says how it works.

## Outcome

Someone opens the moon at night, turns the dial, and the moon's light moves with their finger. However hard they flick, the dial only slows down, lands on a day and shows that night's answers.

## How the moon moves

The dial picks a moment. Four things about the moon depend on it.

| What | How it changes | Over a month |
| --- | --- | --- |
| Light | The sun lights a round moon from its real direction. The phase is the part we see lit, so no picture is swapped for another | One full round in 29.5 days |
| Lean | How far the moon is turned in your sky | See below |
| Rocking | The real moon shows a little more of one side, then of the other (3) | About 8° each way |
| Dark side | The faint light from Earth, brightest near new moon | Fades out by full moon |

When the sheet opens, the app works all of this out once, for every 6 hours on the dial. While the dial turns, it only reads between two of those values, which was off by less than 0.1° in a test. The cards use the same numbers, so they can't disagree with the moon.

The maths comes from [Astronomy Engine](https://github.com/cosinekitty/astronomy) 2.1.19 (MIT license, December 2023), which its author tests against NASA's JPL Horizons. We copy its one Kotlin file into the app, so the build needs no new download site. Its rise and set times matched a second library to the minute, for 58 days in Tijuana, Mexico City and Buenos Aires.

## How the moon leans

Today it leans exactly as it does in the sky now. If it isn't up, it leans as it will at its highest point.

The real lean follows the hour. In Tijuana it swings about 127° on a typical day, and about 164° in Mexico City. If the dial followed that, a slow turn through one week would rock the moon back and forth seven times.

So other dates **keep today's lean (2)**, as if you looked when the moon is back in the same part of the sky. Only its own axis still shifts, by up to 22° each way across a month. Without coordinates, the moon stands upright.

## How it looks good

- **Surface:** NASA's color map, 4,096 pixels wide. The moon is 811 pixels across on the Pixel 7, and the next size down would look a little soft. We keep only the side that can face Earth.
- **Craters:** NASA's height map gives each slope its own light. They show most along the edge of the light, where shadows are long, as in the real one.
- **Shading:** a full moon is about as bright at its rim as in the middle. Ordinary 3D shading darkens the rim and makes it look like a plastic ball, so we use a formula made for the moon's dust (Lommel-Seeliger).
- **Dark side:** never pure black. Its strength is set by eye on the phone.
- **Android 13 and up** draws this with a shader, a small program on the phone's graphics chip. **Android 10 to 12** gets the same face as a flat picture with a soft shadow. It moves just as smoothly, without crater shadows or rocking.
- **Small moons** on the dial and the cards are drawn once, not live.

## How it stays smooth

Motion's dial picks the day a flick would reach, then a spring pulls it there in about half a second, however far that is. By its numbers, it goes up to 3.7 times faster after you let go than your finger did. On the moon, that's weeks of light in a few frames.

| Moment | The dial | The moon |
| --- | --- | --- |
| Slow drag | Stays under the finger | Exactly with the dial |
| Flick | Android's own scrolling. It only slows down, then lands on a day (1) | With the dial, up to one full round of phases per second (4). If it falls behind, it catches up as the dial slows |
| Touch while it moves | Stops under the finger | Finishes the little it was behind |
| The ends | Stretch and come back | Stays on the last day |
| At rest | Still | Nothing is redrawn, except today's lean once a minute |

A hard flick (3,000 dp a second) crosses 22 days in 1.1 seconds. The moon is at most 4 days behind, and both stop together. These numbers are calculated, not seen on a phone.

Three ways for the moon to follow:

- **Tied to the dial:** exact, but at the start of that flick the edge of the light jumps about 48 pixels per frame, which can look like flicker.
- **Skip to the landing day:** calm, but you no longer see the phases pass.
- **Tied, with a top speed (pick).** One round per second is a starting point, tuned by eye on the phone. It stays well under the three flashes a second that accessibility rules allow.

Each frame only hands the graphics chip a few numbers. No card or layout is rebuilt for it.

**The cards (4).** During a drag they change one day at a time, and the next change waits for the last one to finish. After letting go they go straight to the landing day, which is known at once. The date follows live, without an animation. 30 nights and Light per night stay on today, because they already show the month (5).

**Near the edge of the screen,** a swipe on the dial moves the dial, not Android's Back.

**Reduce Motion:** the moon steps a day at a time, with no catching up.

## From Motion's dial

| | What |
| --- | --- |
| **Keep** | The dial stays under the finger, a touch catches it, it lands without a bounce, and its ends are visible. An arrow points to today. TalkBack moves it and reads it |
| **Change** | The landing, so it only slows down. It rests on days, not every 6 hours (1). Seven flat days across, as drawn, with names that fade |
| **Leave** | The curved look and the blurred edges, which aren't in the design. Vibration (8). The library itself |

We take how it behaves, not its code. Its history shows it was written on Nov 21 inside the original Solstice project and moved to its own repository later that day. The [clean-room rule](../AGENTS.md#engineering) bars that code, even though it's Marco's. The toolbar was different, because it was written after the move. Nothing is lost: Android's scrolling already does the drag, the catch and the stretch, and we write the landing and the ticks.

## Build

Each step is its own pull request, on top of the newest app branch at that time. Sonnet writes all of them.

| Step | What | Review by another session | Waits for |
| --- | --- | --- | --- |
| 1 | The moon's maths, tested against published tables | Yes, Opus. New code from outside | |
| 2 | The black sheet and the dial, with a flat moon. Opens from the night button with a fade | No | 1 |
| 3 | NASA's maps, cut to size, with the credit. The report says how much bigger the app gets | Yes, Opus. Files and license | His yes to the download (9) |
| 4 | The shaded moon, and the flat one for Android 10 to 12 | Yes, Opus. The shading | 2, 3 |
| 5 | The moon follows the dial: top speed, catching, ends, Reduce Motion | No. Marco tries it | 4 |
| 6 | Path, Light, Moonlight, 30 nights and Light per night | No | The missing designs below |
| 7 | Clouds, once Solstice keeps Meridian's hourly clouds | Yes, Opus. Weather data | 6 |
| 8 | The button grows into the sheet, and back | No | 5 |

Steps 1 to 5 need nothing else from the design.

**Still to design, and what it blocks**

- Step 6: a growing moon, a night with a lot of moonlight, a moon that isn't up, and the path on another date. Half of every month is a growing moon, so this step can't start without it.
- Step 6: the Spanish for Moonlight, Light per night and the directions, still proposed in [Text in the app](COPY.md#moon-sheet).
- Step 7: a cloudy night.
- The dial and cards at 200% text, still proposed in the design.

## Limits

- Only what D-059 passed. No other button, text, motion or vibration.
- The sheet has no Sun and Moon switch, and opens only at night, until the sun sheet is designed.
- Nothing goes on Marco's phone before "use my phone".

## Done when

1. The maths passes the [tests in the design](SHEETS_AND_MOON.md#done-when): phases, both hemispheres, a day with no moonrise, and a place far north.
2. Tests with a made-up clock show that the dial never speeds up after a flick, that it always lands on a day, and that the moon never passes its top speed.
3. TalkBack moves the dial a day at a time and reads the date, phase and light.
4. **Marco tries three things on the Pixel 7:** turn slowly through a week, flick hard and catch it, and flick into an end. Nothing should jump, flicker or trail.
5. Only if something feels off, we record the phone's own frame times for those moves. The Pixel 7 shows 90 frames a second, so each one has 11 milliseconds.

## Stop and ask Marco when

- the moon looks worse than the picture he passed
- it can't keep up on the phone without removing something he'd see
- something needs words, a button or motion that isn't in the design

## Marco's choices

1. **Where the dial stops:** on a day, at the same time as when you opened it. Motion's stops every 6 hours, so one date could give four different answers.
2. **The moon's lean on other dates:** it keeps today's. The other way is the real lean for each hour, which swings a lot.
3. **The moon's slow rocking:** yes. It's real, and it's what makes it look like a globe.
4. **A hard flick:** the moon goes through at most one round a second, and the cards wait for the landing day.
5. **30 nights and Light per night:** they stay on today.
6. **Back to today:** the arrow at the edge. No double tap, because nothing shows that it's there. TalkBack says "Back to today", "Volver a hoy".
7. **How far it goes:** one month each way.
8. **Vibration:** none in this plan. My idea is one light tick per day, decided with the rest of the app's vibration.
9. **NASA's files:** download the color map (59 MB) and the height map (32 MB) once. The app gets small cut versions.

## Sources

- Motion UI at `63fcc51`, read only: `Dial.kt`, `MotionValue.kt`, `MotionPhysics.kt`, `Motion.kt` and its history (`a1107fd`, `f849e26`).
- Android: [snapping after a flick](https://developer.android.com/reference/kotlin/androidx/compose/foundation/gestures/snapping/package-summary), its source in androidx, and [RuntimeShader](https://developer.android.com/reference/android/graphics/RuntimeShader).
- NASA's [CGI Moon Kit](https://svs.gsfc.nasa.gov/4720): `lroc_color_16bit_srgb_4k.tif` and `ldem_16_uint.tif`. Credit: NASA's Scientific Visualization Studio.
- The moon's brightness: V. Toth, [on the full moon's rim](https://www.vttoth.com/CMS/physics-notes/336), and a [University of Colorado paper](https://www.colorado.edu/ness/sites/default/files/attached-files/efficient_photometric_models_of_the_lunar_regolith_for_virtual_reality_simulation.pdf) on drawing it live.
- Flashes: [WCAG 2.3.1](https://www.w3.org/WAI/WCAG22/Understanding/three-flashes-or-below-threshold.html).
- Lean, rocking, flick and speed numbers: worked out on Jan 1 with Astronomy Engine 2.1.19, ephem, and Android's and Motion's own formulas, for a screen 412 dp wide.
