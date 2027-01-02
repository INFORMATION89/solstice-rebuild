# Glass and cards

Status: draft for Marco, 2026-12-27. Decided: cards are glass with a thin outline ("Back to glass", Dec 26), and glass follows the sky (Dec 27). The values wait for his check on the phone. The app still has a solid hourly card.

A card is a pane of glass over the [background](BACKGROUND.md). The sky shows through it blurred, its grain and stars don't, and a thin white line marks its edge.

Picture: [cards on five skies](references/glass-cards.jpg). Card text in it is sample text.

## Don't regress

- No solid cards on the sky, in any theme.
- One recipe for every card. A card never gets its own tint, corner or outline. The only two with a tint are a serious official warning and very high UV, in [Alerts and messages](ALERTS_AND_MESSAGES.md). The [UV button](SHEETS_AND_MOON.md#the-uv-button-on-forecast) is a pill, not a card, and has its level's tint.
- Cards sit on the sky, never on another card or inside one.
- Change a value here first, then in code.

## The glass

| Value | Set to | Where it comes from |
| --- | --- | --- |
| Material | Haze: a 24 dp blur of the sky and a fine grain of its own | Marco, 2026-12-30: "I do want that material in the forecast cards" |
| Tint | 30% white on light skies, 30% of the sky's own Base on dark ones | Marco, 2026-12-30: "Bright white glass". All card text passes 4.5:1 on all 17 skies |
| Without blur (Android 10 and 11) | The same color at 75% | The same as the [toolbar](TOOLBAR.md#what-passes-underneath) |
| Outline | 1 dp, inside the edge, white | Width is Material's outlined card |
| Outline strength | 50% on skies with dark text, 25% on skies with light text | By eye, in quarter steps. Tune on the phone |
| Corners | 28 dp | Material's extra large shape |
| Shadow | None | The outline does the job |
| Text and icons | The sky's text color | [Background](BACKGROUND.md#skies) |
| Secondary text | The same color at 85% | The lowest contrast is 5.0:1, on rain |

This replaces options A to D in [Look and feel](LOOK_AND_FEEL.md#card-material-options-open-2026-11-24) and the 40% glass for cards.

**Glass follows the sky (Marco, 2026-12-27).** Day skies get light glass and night skies get dark glass, whatever the phone's theme or wallpaper. This replaces the original app's rule that glass follows the theme (its `docs/LOG.md`, round 4 plan, 2026-11-21). The rebuild's docs never carried that rule over. The current card follows the theme too, which is why it is nearly black on a day sky when the phone is in dark mode.

During a sky change the tint, text and outline change with the sky, in the same blend.

## Layout

| Part | Value | Where it comes from |
| --- | --- | --- |
| Side margin | 16 dp | The app's gutter, Material's compact margin |
| Between cards | 8 dp | Material's card spacing |
| Inside padding | 16 dp | The app's card inset |
| Between lines | 8 dp, 4 dp inside a group | The app's spacing scale |
| Widest card | 600 dp, centered | Material's compact width |
| Height | From its content. Never fixed | Text up to 200% |

## What's in a card

1. **Title.** A sentence that says what will happen: "It will drop to 18° in the next 6 hours". Never a label like "Hourly". `titleMedium`. It wraps, it never cuts off.
2. **Reading or detail.** `titleMedium` for numbers, `bodyMedium` for a detail line, `labelMedium` for times.
3. **Icon.** 24 dp, at the start, only when it helps tell cards apart.

Hourly is the one card with a strip: temperature, icon, time, in that order, for the next 6 hours. The time has no AM or PM, and the digits are centered with the degree sign outside (Marco, 2026-12-31). Hours in a row with the same weather share one icon, with a line to both sides, like [Outlook's week](OUTLOOK_SCREEN.md#the-week-card) (Marco, 2026-12-30). It scrolls sideways only when the text is large. The later hours are [in its sheet](FORECAST.md#sheets-2026-11-22-refined-2026-11-23), a tap away (Marco, 2026-12-30).

Which cards exist, their order and when they show is in [Forecast](FORECAST.md#cards). Every sentence follows [Text in the app](COPY.md).

## States

| State | What the person sees |
| --- | --- |
| Tap | The whole card is the button and opens its sheet. Material's pressed layer, inside the card's shape |
| Loading for the first time | The page's own loading state. No empty cards |
| Old data | The card stays. The "Updated" line at the bottom says how old it is |
| No data for a card | The card is not there |
| Appears, leaves or moves up | Grows, shrinks or slides in place. The other cards make room |
| Opens | The card becomes the sheet, one surface all the way |
| Reduce Motion | The same changes as a short fade |

TalkBack reads a card as one button: title, reading, detail.

## Off the sky

Places and Settings have no sky. Outlook has [a soft one](OUTLOOK_SCREEN.md#the-sky) since 2026-12-31. **The page is white in light mode and black in dark mode, and only glass gets a tint (Marco, 2026-12-28).** The values are in [Design docs](DESIGN.md#shared-by-every-page).

Cards keep the same shape, padding and 1 dp outline. They are filled with `surfaceContainer` and outlined with `outlineVariant`, in Settings. Outlook's week card is the white material with a thin outline, see [The week card](OUTLOOK_SCREEN.md#the-week-card) (Marco, 2026-12-30). Outlook's advice cards take three quiet colors from the weather instead, see [Outlook screen](OUTLOOK_SCREEN.md). A place's card is its sky, with the same `outlineVariant` outline.

The [toolbar](TOOLBAR.md), sheets and messages are glass too, but content moves under them, so they need real blur. Their docs own those values.

## Open

- Cards are faint on snow, the palest sky. Check snow, fog and cloudy on the phone. If the edge gets lost, tint with the sky's Upper color in place of Base on every sky with dark text, and measure contrast again.

## Build

1. **Haze blurs the sky behind the card (2026-12-30).** The sky is its own layer, marked as Haze's source. This replaces the app's own copy of the sky.
2. Read the scroll position while drawing, so a scroll doesn't rebuild the card.
3. One `GlassCard` for the app. Remove the theme colors and the night check from the hourly card.
4. The toolbar and sheets use Haze too. It blurs on Android 12 and up. Compose's own `backdropBlur` is only in the UI 1.14 beta.

Write it new. Don't open the original app's glass or card files (see [AGENTS](../AGENTS.md#engineering)).

## Done when

- The hourly card matches the picture on the Pixel 7, by day and at night, with the phone in light and in dark mode.
- Contrast passes on screenshots of all 17 skies with a card at the top and at the bottom of the screen.
- Text at 200% wraps with nothing cut off.
- Forecast with six cards scrolls within the frame budget on a release build. Record the numbers.

## Sources

Marco's decisions and screenshots, [Forecast](FORECAST.md), [Text in the app](COPY.md), Material's [outlined card](https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens/OutlinedCardTokens.kt) and [shape](https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens/ShapeTokens.kt) values, and Compose's [`backdropBlur`](https://composables.com/jetpack-compose/androidx.compose.ui/ui/modifiers/backdropBlur). The original's glass code was read to understand how it behaves. No code was taken from it.
