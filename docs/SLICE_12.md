# Slice 12: How Solstice feels

Status: **plan, waiting for Marco's yes.** He asked for it on Jan 1: "I want to feel premium, luxurious. What will we animate? How do we animate? How will we incorporate haptic feedback?" He also asked what sets Solstice apart from normal apps. Nothing here is built, and building starts when he says so. Numbers in parentheses point to [his choices](#marcos-choices).

Most of the movement is already decided, one page per part. This page adds what was missing: one set of speeds for the whole app, what a touch does, where the phone vibrates and what stays still. The sky has [its own plan](SLICE_11.md) and so does [the moon](SLICE_08.md). Numbers marked "worked out" were calculated, not seen on a phone.

## Outcome

Someone picks up the phone to check the rain. The glass lights up where they touch it, the card opens out from under their finger, and it closes back into the same place. Nothing makes them wait. They may not be able to say why, but they'd notice if it were gone.

## What makes it feel different

1. **The light answers you.** Buttons and cards light up under your finger in the color of the sky behind them: warm at sunset, pale blue at night. A weather app is the one place where that light means something.
2. **It's true.** The sun, the moon's face, the wind in the sky and the hands of the small clock all show the real thing. Nothing moves only for decoration.
3. **Everything comes from somewhere.** A card becomes its page and goes back to its spot.
4. **It keeps your speed.** Throw something and it leaves at the speed of your finger. Touch it on the way and it stops.
5. **Three vibrations, each with one meaning.** After a few days you know them without looking.
6. **The rest is quiet.** What you see ten times a day is quick and small. Only five moments get more.

The five moments are the light rising when the app starts, a card opening, a place growing into its page, the weather changing in the sky, and the moon.

Google's and Apple's guides agree on the last two points. Android says that with vibration "less is more", and Apple says to avoid adding motion to what people do often.

## Where the app is today

| | In the newest build |
| --- | --- |
| **Good already** | A place's card grows into its page and follows the Back gesture. A dragged card lifts and tilts. Cards, rows and messages move to their spot |
| **Flat** | The app uses Material's "standard" springs, because nobody picked any. They go 0.2% past the end, so you never see them settle. Our rule asks for a bit of bounce |
| **Loses your speed** | A card you swipe or drop starts again from standing still when you let go |
| **Missing** | Any vibration. Any answer to a touch beyond Material's gray ripple. Holding and dragging along the toolbar |

Design pages point to "shared motion tokens" that were never written. They are in the next section.

## How things move (1)

A spring moves like a real object: it speeds up, arrives and settles, and you can catch it halfway. Solstice uses Material's own "expressive" springs, the set its makers recommend for the parts people notice. The normal one is nearly the spring his Motion library uses for things that open.

| Speed | For | Goes past the end by | Rests after |
| --- | --- | --- | --- |
| Quick | Buttons, tabs, icons, a card lifting | 10% | 0.2 s |
| Normal | Cards, messages, sheets, the toolbar's shape | 1.5% | 0.3 s |
| Calm | A whole page: swiping, a place opening | 1.5% | 0.5 s |
| No bounce | Color, light, blur and fades, at the same three speeds | Nothing | 0.1 to 0.2 s |

- **Which speed** follows [Material's rule](https://github.com/material-components/material-components-android/blob/master/docs/theming/Motion.md#springs): small parts quick, a full screen calm, the rest normal. Times and distances are worked out from its published values.
- **Opening settles, closing just arrives.** In November Marco asked for "a little bit of bounce" when something finishes opening. Closing uses the same speed without it.
- **Letting go keeps your speed,** everywhere.
- **The exceptions** are in their own pages: the sky, the moon's dial, and the sun's light and the numbers in [Pull to refresh](PULL_TO_REFRESH.md#starting-values).

## When you touch something (2)

| Moment | What happens |
| --- | --- |
| The finger lands | The glass sinks: each edge moves in 2 dp. A soft light in the sky's Light color spreads from the finger |
| It stays | The light stays under it and follows small movements |
| It lifts | The glass comes back with the quick spring, the light fades, and what you tapped opens without waiting for either |
| It slides away to scroll | Both go away, and nothing opens |

| Value | Set to | Where it comes from |
| --- | --- | --- |
| How far it sinks | 2 dp on each side, whatever the size | Half of Material's 4 dp step. By eye, to tune on the phone |
| The light | 10% of the sky's [Light color](BACKGROUND.md) | What Material uses for a pressed button |
| Text on it | 4.6:1 or more on all 17 skies, in the smallest text on a card | Worked out. Rain by day is the lowest |

- It replaces the gray ripple on glass cards, the toolbar, round buttons and a place's card. The selected tab sinks inside the toolbar, as [decided](TOOLBAR.md#movement).
- Pages without a sky, such as Settings, keep Material's own.
- Forecast's cards get it when they have a sheet to open. Something that lights up has to do something.

## What moves, moment by moment

"Decided" means it's in the page linked. This plan only gives it a speed.

| Moment | What moves | Speed | Vibrates |
| --- | --- | --- | --- |
| Swipe or tap to another page (5) | The pages and the toolbar's shape move as one. A tap moves like a swipe. Past the first and last page they give a little and come back | Calm | No |
| Tap Places from Outlook (6) | Places comes in directly. Forecast doesn't flash by | Calm | No |
| Hold and drag along the toolbar | The shape lifts and follows ([decided](TOOLBAR.md#movement)) | Quick | Pick up, and a step at each tab |
| A card opens its sheet | One piece of glass that grows ([decided](SHEETS_AND_MOON.md#movement)) | Normal | No |
| A place opens | Its card becomes the page ([built](PLACES_AND_SEARCH.md#movement)). Its corners end as the phone screen's own | Calm | No |
| Search opens | It swells out of its button ([decided](PLACES_AND_SEARCH.md#movement)) | Normal | No |
| Moving a card | It lifts and tilts, and the others make room ([built](PLACES_AND_SEARCH.md#what-you-can-do)) | Quick, and normal for the others | Pick up, and a step at each spot |
| Swiping a place to remove it | Two stages ([his idea](PLACES_AND_SEARCH.md#swiping-in-two-stages), details open) | Normal | When it comes free |
| Sliding along the hours (4) | The line and the dot ([passed](SHEETS_AND_MOON.md#sliding-a-finger)) | With the finger | A soft step at each hour |
| The moon's dial | The moon's light ([approved](SLICE_08.md)) | Its own | A step at each day |
| Pulling to refresh | The sun's light sinks ([approved](PULL_TO_REFRESH.md), on hold) | Its own | When it's ready |
| New weather arrives | The sky blends, the digits that changed roll, card text cross-fades ([decided](FORECAST.md#living-sky)) | Its own | No |
| A message | It rises from behind the toolbar ([decided](ALERTS_AND_MESSAGES.md#movement)) | Normal | No |

## What you feel (3)

Three feelings for the whole app. Each one is Android's own type for that event, so the phone plays it the way its maker tuned it. Android asks apps to do it this way.

| Feeling | Means | Where | Android's type |
| --- | --- | --- | --- |
| **Pick up** | You're holding it | A card on Places, a row while editing, the toolbar's shape | `DRAG_START` |
| **Step** | You passed one | Each spot a card moves, each tab, each day on the moon's dial. Each hour uses the softer one | `SEGMENT_TICK`, and `SEGMENT_FREQUENT_TICK` for hours |
| **Point of no return** | Let go now and it happens | Removing a place, refreshing | `GESTURE_THRESHOLD_ACTIVATE` |

- **Only while your finger is on it.** The one exception is the moon's dial, which keeps stepping as it slows down.
- **Steps never buzz.** Two are at least 150 ms apart, the limit in [Pull to refresh](PULL_TO_REFRESH.md). Faster ones are silent.
- **At the same instant as the picture.** A late vibration feels like a broken phone.
- **The phone decides.** With touch feedback off, Solstice never vibrates. There's no switch of our own, and no permission to ask for.
- **Never the only sign.** Everything it says also shows.
- Android 10 to 13 don't have these types and play their closest one. If a phone can't do the hour's step softly, it skips it.

**Silent on purpose (7):** taps, changing pages, opening and closing, scrolling, dropping a card, errors, new weather, rain and warnings on the screen, and the app starting. Notifications use the phone's own.

## What stays still (7)

- Cards don't slide or fade in as you scroll.
- Weather icons don't move ([decided](LOOK_AND_FEEL.md#identity)), and nothing pulses or shakes to get attention.
- No sounds.
- One thing at a time gets the attention. While a card opens, the sky under it waits.
- No entrance plays twice. Outlook's line draws itself the first time only.

## With less motion

With Android's "Remove animations" on, movement becomes the 150 ms fade other pages use, and things still follow the finger. A touch lights the glass without sinking it. Vibration stays, because it isn't movement and has its own setting. TalkBack's actions, such as Move up, are silent, because TalkBack already speaks.

## How it stays fast

Any of this feels cheap if it stutters.

- **Judge it on a release build.** The builds we check looks and movement with are debug builds, and Android says those [run slower](https://developer.android.com/develop/ui/compose/performance). Some of what looks rough today may be that.
- **Prepare the release build.** Android can get an app's main paths ready when it's installed, which Google says makes that code run [about 30% faster](https://developer.android.com/topic/performance/baselineprofiles/overview) from the first opening. We also turn on Android's tool that removes unused code. Neither is set up today.
- **A touch only redraws what you touch.** Sinking and lighting up change no text and no layout.
- **The check** is the one in [Slice 11](SLICE_11.md#how-it-stays-fast), done once for both: 95 of 100 frames within 11 milliseconds on the Pixel 7.

## Build

Each step is its own pull request, on top of the newest app branch at that time. Sonnet writes all of them.

| Step | What | Review by another session | Waits for |
| --- | --- | --- | --- |
| 1 | The speeds, in the one file that holds our values. Letting go keeps your speed | No. Marco tries it | His word |
| 2 | Touch: the glass sinks and lights up | No. Marco tries it | 1 |
| 3 | The three vibrations, on what's already built: moving a card, and removing a place | No. Marco tries it | 1. Removing also waits for the [two stages](PLACES_AND_SEARCH.md#swiping-in-two-stages) |
| 4 | Pages: one movement for swipes and taps, the give at the ends, Outlook to Places | No. `JourneyTest` covers the pages | 1 |
| 5 | The rest of the toolbar as designed: hold and drag, and the neck that Search comes out of | No. Marco tries it | 3, 4 |
| 6 | The release build, with the time to open the app measured before and after | Yes, Opus. Build files | Before the first testers |

Step 1 is small and changes how the whole app feels. It can go first and alone. Sheets, hours, moon and refresh take their speeds and steps from here when they're built.

## Limits

- No new screens, text, settings, icons or colors.
- Nothing here changes a design Marco passed. It adds how it moves and feels.
- No code from the original Solstice or from the Motion library.
- Nothing goes on Marco's phone before "use my phone".

## Done when

1. Every spring in the app comes from the table above or from a page it links.
2. A small test with a made-up clock shows that steps keep their 150 ms and that passing the point of no return vibrates once.
3. Text passes on a pressed card, on screenshots of every sky.
4. With "Remove animations" on, nothing bounces or sinks.
5. **Marco tries three things on the Pixel 7:** tap around for a minute, move a card past three others, and throw a page hard. Nothing should feel slow, loose or buzzy. How far things sink and the strength of the light are set then.

## Stop and ask Marco when

- the bounce makes something feel slower than today
- the light makes a card harder to read outdoors
- Outlook to Places can't skip Forecast without a jump
- something needs a movement or vibration that isn't here

## Marco's choices

A yes covers all seven as picked. Any of them can change on its own.

1. **How lively things move:** Material's livelier springs, which go a hair past and settle. The other way is today's, which stop flat.
2. **What a touch does:** the glass sinks a little and lights up in the sky's color. The other way is Material's gray ripple, as now. This is the newest idea here.
3. **Vibration:** three feelings, and only the places in [the table](#what-you-feel-3). New ones are picking up a card, each spot it passes, the toolbar, and the moment a place comes free. Refresh and the moon's dial were already approved.
4. **The hours:** a very soft step at each one, like the moon's days. The other way is silent.
5. **Pages:** swipes and taps move the same way and give a little at the first and last page. He picked this in November for the original, and the rebuild never got it.
6. **Outlook to Places:** a tap goes straight there, without passing Forecast. A swipe still goes through it.
7. **What stays quiet:** no vibration on ordinary taps, no sounds, and no cards that animate while you scroll.

## Sources

- App code at `claude/places-opening` (`115d835`), read only: `Theme.kt`, `Toolbar.kt`, `PlacesPage.kt`, `PlacesEditing.kt`, `OpenedPlace.kt`, `SearchSheet.kt` and `MainActivity.kt`. The original Solstice wasn't opened. What it did comes from [Work from the original](ORIGINAL_WORK.md).
- Motion UI at `d68a61e`, read only, for the feel Marco agreed on in November: `Motion.kt`, `PageSpring.kt` and `Haptics.kt`.
- Material's springs and pressed strength: its source in [androidx](https://github.com/androidx/androidx/tree/androidx-main/compose/material3/material3) (`ExpressiveMotionTokens`, `StandardMotionTokens`, `MotionScheme`, `StateLayerTokens`), read on Jan 1, and its [motion guide](https://github.com/material-components/material-components-android/blob/master/docs/theming/Motion.md). To check against the version the app uses in step 1.
- Vibration: Android's [principles](https://developer.android.com/develop/ui/views/haptics/haptics-principles) and [types](https://developer.android.com/reference/android/view/HapticFeedbackConstants), and Apple's [Playing haptics](https://developer.apple.com/design/human-interface-guidelines/playing-haptics).
- Motion: Apple's [Motion](https://developer.apple.com/design/human-interface-guidelines/motion). Google's [study of expressive design](https://design.google/library/expressive-material-design-google-research) found that people of all ages preferred it, and that it did worse where it broke familiar patterns. That's why the lists and controls stay standard.
- No other app was tested or copied for this plan.
