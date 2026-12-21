# Pull to refresh: build spec

Status: proposed build spec, 2026-12-21. Not approved and not built. The behavior comes from Marco's pick (ideas A and C together, 2026-12-21), recorded in [Forecast, living sky](FORECAST.md#living-sky). This file turns that decision into states, starting values, edge cases and a build order so the first device build is close to right. The numbers are starting points for tuning on Marco's phone, not final values. Links to FORECAST.md and LOOK_AND_FEEL.md resolve once PR #12 merges.

## What the person sees

1. With Forecast scrolled to the top, they drag down. The sun's light slides down toward the horizon under the finger and dims a little. The page itself moves down a short way and resists more the farther they pull.
2. At the threshold they feel one haptic tick. Pulling back above the threshold before letting go cancels.
3. They let go past the threshold. The page settles back, the light springs back up to its place with a small overshoot, and the refresh starts.
4. While loading, the light breathes slowly. There's no spinner.
5. When data arrives, the light pulses once. The hero temperature's digits that changed roll to the new value. The "Updated" line at the bottom changes. If the condition changed, the sky blends to the new palette over a few seconds.

Reduce Motion, TalkBack, failure and the other edge cases are below.

## References and what to take from each

| Reference | What works | What to avoid |
| --- | --- | --- |
| [Yalantis Phoenix](https://github.com/wuseal/Phoenix) (Android, Apache-2.0, 2015): a sun rises over a city as you pull | The pull moves something that belongs to the screen's subject, so it explains itself | Bitmap layers and a sun that spins while loading, which reads as a spinner in disguise. Solstice's light has no disc and doesn't spin |
| Apple's numeric text transition ([`ContentTransition.numericText`](https://developer.apple.com/documentation/swiftui/contenttransition)): only the characters that change move, up or down by direction | Unchanged digits stay still, the direction carries meaning, and the move is short with a fade, so it reads as a change and not a slot machine | Copying its look exactly. Use the idea: changed digits only, direction by sign, short travel with a fade |
| [compose-rolling-text](https://dev.to/morozione_e85f4e0ed33e002/i-couldnt-find-a-rolling-text-library-for-compose-so-i-built-one-306b) (Compose): one clipped text per digit moved with `graphicsLayer` | Moving glyphs in the draw phase avoids layout on every frame. A column of 0 to 9 per digit jittered and dropped frames, and animating offset or padding caused layout passes | Its tween easing and its roll through every in-between digit. A temperature changes by a few degrees, so a short spring move reads better |
| iOS rubber band, offset = (1 − 1 / (x·c/d + 1))·d with c = 0.55 ([explanation](https://medium.com/@esskeetit/how-uiscrollview-works-e418adc47060)) | Never stops dead and never leaves the screen. Motion-UI used the same 0.55 (`MotionPhysics.RUBBER_BAND`), and Marco approved that feel in November | |
| Material 3 [pull to refresh](https://developer.android.com/develop/ui/compose/components/pull-to-refresh) and [`PullToRefreshState`](https://kotlinlang.org/api/compose-multiplatform/material3/androidx.compose.material3.pulltorefresh/-pull-to-refresh-state/) | Handles nested scroll and release. `distanceFraction` passes 1.0 when pulled past the threshold. The state is an interface, so Solstice can supply its own animations | Its model keeps an indicator parked at the threshold while refreshing. Solstice has no indicator, so check the fit first (see Build approach) |
| Android [haptics UX principles](https://source.android.com/devices/input/haptics/haptics-ux-foundation) | One clear effect per event, not a buzz | Repeated ticks while dragging |
| Compose [performance best practices](https://developer.android.com/develop/ui/compose/performance/bestpractices) | Read fast-changing state inside lambda modifiers (`offset {}`, `graphicsLayer {}`, `drawBehind {}`) so a frame skips composition | Passing animated values as plain parameters |

## Facts about the current code (Slice 01 branch, checked 2026-12-21)

- The sky is a three-stop `Brush.verticalGradient` from [Sky palettes](SKY_PALETTES.md). There is no light renderer yet, so the light this spec moves is new work. The living-sky slice owns where the light rests (solar elevation, sun path). This spec only adds an offset and an intensity on top of it.
- The hero is a `BasicText` at 92 sp in Google Sans Flex with `TextAutoSize.StepBased(36.sp, 92.sp)` and one content description for the whole reading.
- Google Sans Flex in the repo has proportional digits by default (the "1" is 735 units wide, the "0" is 1290, out of 2000) and a `tnum` feature that makes every digit 1290. At rest the hero keeps proportional digits, so a roll has to animate each slot's width.
- Compose BOM 2026.11.01, Material 3 1.5.0, minSdk 29.

## States

| State | Enters when | Light | Page | Hero |
| --- | --- | --- | --- | --- |
| Idle | Start, or any end below | At rest | At rest | Shows the value |
| Pulling | A downward drag reaches the top of the scroll content | Follows the finger, dims | Follows with resistance | Unchanged |
| Armed | Pull distance reaches the threshold (one haptic tick) | Same | Same | Unchanged |
| Disarmed | An armed pull goes back below 85% of the threshold | Same | Same | Unchanged |
| Returning | Release while not armed | Settles to rest, no bounce | Settles | Unchanged |
| Refreshing | Release while armed, or the TalkBack action | Springs back up with an overshoot, then breathes after 300 ms | Settles | Unchanged |
| Arrived | Data arrives with a new value | Breathing fades, one pulse | At rest | Changed digits roll |
| Arrived, same | Data arrives and the hero value is the same | Breathing fades, one pulse | At rest | No roll |
| Failed | The refresh ends with an error or no connection | Breathing fades, no pulse | At rest | No roll |

Arrived, same and Failed all end in Idle. A new drag can start in any state and takes the light from wherever it is.

## Starting values

All values become named tokens in the app's theme (AGENTS: no typed-in springs or sizes). `d` is the finger's travel in dp since the content reached the top. Springs are written as response (seconds) and damping ratio, the way Motion-UI wrote them; Compose stiffness = (2π / response)².

### Pull

| Token | Value | Notes |
| --- | --- | --- |
| Threshold | `d` = 120 dp | Tuning parameter 1. Range 100 to 140 dp |
| Page offset | rubber band, c = 0.55, dimension 300 dp | 54 dp at the threshold, 97 dp at 260 dp of travel, never more than 300 dp |
| Light drop | rubber band, c = 1.0, dimension 260 dp | Moves 1:1 with the finger at first, 82 dp at the threshold, 130 dp at 260 dp, never more than 260 dp |
| Light dimming | intensity × (1 − 0.35 × drop / 260 dp) | 0.89 at the threshold |
| Disarm point | 85% of the threshold | Stops the tick from chattering at the edge |
| Haptic | one tick on arming, at most once per 150 ms | Only on arming, never on disarming. No tick while a refresh is already running |

Resulting curve:

| Finger travel | 40 dp | 80 dp | 120 dp (threshold) | 200 dp | 340 dp |
| --- | --- | --- | --- | --- | --- |
| Page moves | 21 dp | 38 dp | 54 dp | 81 dp | 115 dp |
| Light drops | 35 dp | 61 dp | 82 dp | 113 dp | 147 dp |
| Light intensity | 0.95 | 0.92 | 0.89 | 0.85 | 0.80 |

The light leads the page on purpose: the sky follows the finger and the page resists.

### Release and loading

| Token | Value | Notes |
| --- | --- | --- |
| Light return, armed | response 0.5 s, damping 0.7 | About 5% overshoot, settles in about 0.45 s. Tuning parameter 2. Starts with the finger's release velocity |
| Light return, not armed | response 0.31 s, damping 1.0 | Motion-UI's `settle`. No bounce, so nothing seems to have happened |
| Page return | response 0.31 s, damping 1.0 | Same as `settle` in both cases |
| Breathing delay | 300 ms after refreshing starts | A fast refresh skips breathing and goes straight to the pulse |
| Breathing | intensity × (1 + 0.06 · sin(2πt / 1.8 s)), radius × (1 + 0.03 · sin) | The amplitude fades in and out over 0.4 s instead of starting at full |

### Arrival

| Token | Value | Notes |
| --- | --- | --- |
| Pulse | intensity +30%, radius +10% at the peak | Up: response 0.15 s, damping 1. Down: response 0.7 s, damping 1. Effects springs never bounce |
| Pulse contrast cap | Lower the peak if hero text contrast would drop below 3:1 or body text below 4.5:1 | Night skies with white text are the risk |
| Roll start | 60 ms after the pulse starts | The light leads, the numbers follow |
| Digit roll | response 0.45 s, damping 0.86 | Under 1% overshoot. Tuning parameter 3 |
| Roll stagger | 35 ms between changed digits, left to right | Only digits that change move |
| Roll travel | 0.6 × the hero's line height | Shorter than a full line, with a fade, so the move stays crisp |
| Direction | Warmer: digits move up. Colder: digits move down | Matches a temperature rising or falling |
| Old and new glyph fade | Old fades out over the first half of the move, new fades in over the second half | The two never read as two numbers at once |
| Edge fade | 18% of the line height at the top and bottom of each slot | Soft edges instead of a hard clip |
| Slot width | response 0.4 s, damping 1 (Motion-UI's `smooth`) | Proportional digits change width, for example 1 to 0 |
| Palette blend | effects spring, response 1.5 s, damping 1 | Already decided: "blends over a few seconds" |

## Edge cases

- **Refresh fails** (server error or timeout): breathing fades out, the light stays at rest, no pulse, no roll. The bottom line shows "Couldn't update · Try again" (already decided) and the old forecast stays with its true age.
- **No connection when the pull is released:** the same as a failure, at once, with no breathing. The offline wording for that line isn't in [Copy](COPY.md) yet, so it's an open item there and not something to invent while building.
- **Nothing changed:** the light still pulses, because the pulse confirms the update. The digits don't move.
- **Pulling again while refreshing:** the light and page follow the finger as usual, but release doesn't start a second request and gives no haptic tick. Breathing continues after release.
- **New data arrives during a roll:** each slot retargets from where it is to the newest digit. No restart from the old value.
- **Pulling during the pulse or roll:** the finger owns the light's position. The pulse (intensity) and the roll keep running underneath.
- **Digit count or sign changes** (9 → 10, −1 → 2): digits align on the right. A new leading slot grows from zero width while its digit rolls in. A removed slot shrinks to zero while its digit rolls out. The minus sign fades in or out in its own slot.
- **The value appears or disappears** (missing ↔ a number): cross-fade, no roll.
- **Unit change in Settings or a different place:** no roll. A unit change cross-fades, and each place's page has its own hero.
- **Large text (up to 200%):** autosize picks the font size from the wider of the old and new strings before the roll starts and keeps it until the roll ends, so the size never jumps mid-roll.
- **Right-to-left languages:** the pull is vertical and unaffected. The number keeps its own left-to-right order, as numbers do in Arabic and Hebrew layouts.
- **Locale digits:** split the formatted string from the app's number formatter, not the raw value, so other digit systems roll correctly.
- **Place window:** in a place opened as a window, pulling down keeps closing the window (LOOK_AND_FEEL: "pull-down still closes"). That Forecast has no pull to refresh, as in the original app.
- **Fling into the top:** only a finger drag can start a pull. A fling that reaches the top stops there.
- **System gestures:** a drag that the system takes (the notification shade, for example) cancels the pull like a release below the threshold.
- **Data that arrives while the app is in the background:** show the new value without a roll when the person comes back. Motion that replays old changes looks like a glitch.
- **Automatic refreshes** (cold start, scheduled): they have no pull, but their data still arrives with the pulse and the roll, because that is the decided data transition.
- **Sample data:** sample data never claims a live update. Pull to refresh ships with the first slice that has real refresh (R4, Meridian). Until then it only exists in the debug prototype below.

## Reduce Motion and accessibility

Reduce Motion follows Android's "Remove animations" (`Settings.Global.ANIMATOR_DURATION_SCALE` is 0, read with a fallback to 1 when missing and watched for changes). Branch on it explicitly instead of relying on Compose's scale-0 behavior, since the breathing loop needs a defined still form.

| Moment | Normal | Reduce Motion |
| --- | --- | --- |
| Pulling | Light drops and dims, page moves | Light only dims, following the finger, to 0.7 at the threshold. Nothing moves |
| Threshold | Haptic tick | Same tick |
| Loading | Breathing | Light stays dimmed at 0.85, still |
| Arrival | Pulse and roll | Light fades back to full. New digits cross-fade in 150 ms |
| Failure | Light settles | Light fades back to full |

- **TalkBack and Switch Access:** a custom "Refresh" action on the Forecast page runs the same refresh. The hero keeps one content description and updates it once to the new value, never reading in-between digits. The "Updated" line is a polite live region, so the result ("Updated just now" or "Couldn't update") is read once.
- **Touch targets and contrast:** the gesture adds no controls. Check contrast at the pulse peak and with the light at its lowest, on every sky.
- The rest of the checklist in [Look, motion and interaction](LOOK_AND_FEEL.md#motion-rules) applies: follows the finger, interruptible, text readable, reduced form keeps the meaning, smooth on a physical phone.

## Build approach

### Gesture

Material comes first (AGENTS), so start with Material 3's `Modifier.pullToRefresh` and a Solstice implementation of `PullToRefreshState` that runs the springs above. Spend at most half a day on it. Keep it only if all of these hold on a device:

1. The finger travel can be recovered from `distanceFraction` and the threshold, so the curves above apply unchanged.
2. Grabbing the page again during a refresh starts from the light's and page's current position, without a jump.
3. The page and the light can return to rest while refreshing, with no indicator held at the threshold.
4. A fling into the top never triggers a refresh.

If any fails, write a small app-owned `NestedScrollConnection` instead (about 100 lines): consume downward `onPostScroll` deltas from user input when the content is at the top, give back upward deltas in `onPreScroll` while pulled, and decide on `onPreFling`. Record the result as an engineering decision in the PR.

I couldn't read Material 3's source for this spec, so its internal drag multiplier is unverified. Check it in the source before step 1.

### Light

- The renderer exposes one small input: a vertical offset in dp, an intensity multiplier and a radius multiplier. The pull, breathing and pulse write to it. The living sky decides the rest position. This keeps the pull independent of how the sky is drawn later.
- Draw the glow once with `drawWithCache` and move it with `graphicsLayer { translationY; scaleX; scaleY; alpha }`, reading the animated values inside the lambda. A frame then only updates layer properties, with no recomposition and no redraw.
- No shader is needed for this feature. When the living sky adds color fields and grain, AGSL `RuntimeShader` needs Android 13 (API 33), so it needs a fallback for 29 to 32 anyway. The pull only feeds uniforms or layer properties, so it works with either.
- Check for banding in the glow on dark skies. Fix it with the planned grain or with dithering, never by dropping the glow.

### Rolling number

- An app-owned `RollingNumber` composable, reused for every number that rolls (the hero first, then the other numbers in [Forecast](FORECAST.md#living-sky) "Numbers roll to new values").
- Diff the old and new formatted strings into right-aligned slots. A slot holds an outgoing and an incoming glyph, each a cached `TextLayoutResult` from `TextMeasurer`.
- Move glyphs with `graphicsLayer { translationY; alpha }`. Apply the edge fade by drawing the slot offscreen (`CompositingStrategy.Offscreen`) and masking it with a vertical gradient using `BlendMode.DstIn`.
- One `Animatable` per slot, so a new value retargets each slot without restarting.

### Haptic

Use Compose's haptic API with the gesture-threshold type where the Compose version has it. Otherwise `View.performHapticFeedback` with `GESTURE_THRESHOLD_ACTIVATE` on Android 14+, `CONFIRM` on 11 to 13 and `CLOCK_TICK` on 10. Check these names against the current docs before coding. `performHapticFeedback` already follows the system haptics setting.

### Performance budget

On a 120 Hz phone, a frame has 8.3 ms. During a pull, a pulse and a roll, no frame should recompose the Forecast screen. Measure with a frame-timing benchmark or `adb shell dumpsys gfxinfo` on Marco's phone and on an API 29 device, and record the results in the PR.

## Prototype first

No lab (AGENTS). The prototype is the real Forecast screen in a debug build.

1. **Scripted refresh, debug build only.** Each refresh returns the next outcome from a fixed script, with a visible sample label: +2° (21 → 23), no change, failure, slow (4 s) and +1°, digit count change (9 → 10), sign change (−1 → 2), no connection. This exercises every edge case in seven pulls and keeps fixtures out of the production path.
2. **Pull only.** Page offset, light drop with a placeholder glow at a fixed rest height, threshold, haptic. Check on the phone that it follows the finger and the threshold feels right.
3. **Release, breathing, pulse.**
4. **Rolling number** on the hero.
5. **Reduce Motion, TalkBack and failure paths.**
6. **Tuning builds.** Three debug builds that install side by side (different application ID suffixes), so Marco can switch between them on his phone:

| Parameter | Light | Default | Heavy |
| --- | --- | --- | --- |
| 1. Threshold (how far to pull) | 100 dp | 120 dp | 140 dp |
| 2. Spring back (light return damping) | 0.85, almost no bounce | 0.7, small bounce | 0.6, visible bounce |
| 3. Roll pace (digit response, stagger) | 0.35 s, 25 ms | 0.45 s, 35 ms | 0.6 s, 50 ms |

Marco picks per parameter, the values go into the tokens, and the tuning builds are deleted.

## Tests

- **Unit:** both rubber-band curves are monotonic and bounded; arming and disarming at 100% and 85%; the state machine for every outcome in the script; the slot diff for 9 → 10, −1 → 2, 21 → 21 and a non-Latin digit system; roll direction by sign.
- **Compose UI tests** with the test clock paused: a short pull doesn't refresh, a pull past the threshold does once, a second pull while refreshing doesn't start another, the Refresh action exists and works, Reduce Motion takes the still path, the content description changes once.
- **Device:** the LOOK_AND_FEEL checklist, frame timing, contrast at the pulse peak on day, sunset and night skies, 200% text, TalkBack.

## Choices for Marco

1. **Does the page move with the pull?** The default here is yes, a short resisting move (54 dp at the threshold), with the light moving more. Without it the only feedback is the light, which is faint on overcast and foggy days.
2. **At night**, when the sun is below the horizon, what does the pull lower? The default here is the night sky's faint glow and the stars, a little. The other option is the moon's light when the moon is up.
3. **The three tuning parameters**, picked on the phone from the tuning builds.
