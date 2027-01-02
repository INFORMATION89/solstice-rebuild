# Design docs

One page for each part of the app: how it looks and moves, with every value and where it comes from. They exist so a change doesn't undo a design that was already settled. [PLAN](PLAN.md)'s parts say what the app does. These say what it looks like.

| Page | Covers | Picture |
| --- | --- | --- |
| [Background](BACKGROUND.md) | The 17 skies, light, grain, movement | [Skies](references/background-skies.jpg) |
| [Glass and cards](GLASS_AND_CARDS.md) | Glass, cards, text on it | [Cards](references/glass-cards.jpg) |
| [Forecast screen](FORECAST_SCREEN.md) | Order, sizes, gaps, the sun and moon path | [Forecast](references/forecast-screen.jpg), [editing cards](references/forecast-editing.jpg) |
| [Rain card](RAIN_CARD.md) | Its three sizes and its graph | [Sizes](references/rain-card.jpg), [graph](references/rain-card-data.jpg) |
| [Toolbar](TOOLBAR.md) | The pill, Search, moving between pages | [Toolbar](references/toolbar.jpg) |
| [Places and search](PLACES_AND_SEARCH.md) | Place cards, the search sheet, previews | [Places](references/places.jpg), [editing places](references/places-editing.jpg), [search](references/search.jpg) |
| [Sheets and the moon](SHEETS_AND_MOON.md) | Every sheet, the hourly, rain and sun sheets, the moon and its dial | [The moon](references/moon.jpg), [scrolled](references/moon-scrolled.jpg), [other](references/moon-growing-and-full.jpg) [nights](references/moon-not-up-and-dates.jpg), [the hours](references/hourly.jpg), [pulled up](references/hourly-pulled-up.jpg), [the rain](references/rain-sheet.jpg), [the sun](references/sun.jpg), [the UV button](references/uv-button.jpg) |
| [Outlook screen](OUTLOOK_SCREEN.md) | Advice on the line, then the week | [Outlook](references/outlook.jpg), [quiet week and calendar](references/outlook-states.jpg), [card colors](references/outlook-card-colors.jpg) |
| [Alerts and messages](ALERTS_AND_MESSAGES.md) | Official warnings, very high UV, messages from the toolbar | [Alerts](references/alerts.jpg) |
| [Settings and first screens](SETTINGS_SCREENS.md) | Settings, its sections, the first screen, the rain heads-up | [Settings](references/settings-and-first-screens.jpg) |

Every part of the app has its page.

[Recommendations](RECOMMENDATIONS.md) is a draft of how Solstice picks its advice.

## Which source to follow

Marco, 2026-12-28: agents follow the written design and real design guidelines first, and never copy a canvas exactly. When two sources disagree, the higher one wins.

1. **The written design.** Marco's dated decisions, these pages and the shared rules in [Look and feel](LOOK_AND_FEEL.md). The newer decision wins.
2. **Official guidelines,** for anything the pages leave open: [Material 3](https://m3.material.io/), [Android's design and accessibility guides](https://developer.android.com/design/ui/mobile) and, for feel, [Apple's Human Interface Guidelines](https://developer.apple.com/design/human-interface-guidelines/). Read the real page and link it. Don't quote a guideline from memory.
3. **The pictures in `references/`.** They show the idea with sample data. They aren't screenshots of the app.
4. **A canvas or mockup.** It may be out of date. Use it only to understand the idea, and never as the design to build.

- **Take values from the pages.** Sizes, gaps, colors and words come from the written page and the app's tokens. Don't measure them from a picture or copy a mockup's code.
- **Build it to adapt.** A mockup is one phone, one language and one text size. The app has to work at every size, at 200% text, in both languages, in light and dark mode and right to left.
- **If a picture or the canvas shows something the page doesn't say,** don't build it. Ask Marco whether it's new or left over.
- **If a picture is out of date,** follow the page and say so in the pull request, so the picture gets fixed.
- **If Marco's decision goes against a guideline,** his decision wins, and it's listed under [Decided exceptions](LOOK_AND_FEEL.md#platform-and-accessibility). If it breaks an accessibility rule there, stop and tell him before building.

## How to use them

- Before you change how something looks, read its page, starting with **Don't regress**. Then compare your screen with its picture.
- **A page waits until Marco passes it** (Marco, 2026-12-28: "anything that hasn't been passed by me is pending"). Check [What Marco has passed](#what-marco-has-passed) before you build. A dated decision inside a pending page is where its design starts from, and it still waits with the rest of the page.
- A line marked **proposed** or **open** waits for him too, even on a page he passed.
- Don't fill a gap with your own design. Ask Marco how he wants it first.
- These pages don't start any work. A visible change still ships through an approved slice.
- Change a value here first, then in code. Say where the new value comes from.
- Marco edits the mockups on a private canvas, which also holds drafts he turned down. When he changes a mockup, update its page and picture in the same pull request before anyone builds it.
- `references/options/` holds comparisons shown to Marco, including the ones he turned down. Never build from them. The page says which one was chosen.

Design and behavior work from the original app that may come back is listed in [Work from the original](ORIGINAL_WORK.md). Marco goes through it piece by piece.

[Design review](DESIGN_REVIEW.md) checks the main decisions against studies. Its suggestions wait for Marco.

## What Marco has passed

| Design | State on 2027-01-01 |
| --- | --- |
| [Forecast screen](FORECAST_SCREEN.md), second pass | Passed. He called it the final design, then changed parts of it on Dec 29. The new pictures, editing cards included, wait for his check, and building waits for his word |
| White and black pages, tint only on glass | [Decided](#shared-by-every-page) |
| [Outlook screen](OUTLOOK_SCREEN.md) | Light and dark passed on Dec 29, the quiet week, the calendar and the choices marked proposed on Dec 30. Building waits for an approved slice |
| [Sun sheet](SHEETS_AND_MOON.md#sun-sheet) | Passed on Jan 1. Lines marked proposed or open still wait, like the header on other days and the yellow's contrast. Building waits for an approved slice |
| [UV button](SHEETS_AND_MOON.md#the-uv-button-on-forecast) on Forecast | "Colored with glass", Jan 1. How it looks next to a warning is open |
| UV card on Forecast | Pending |
| [Moon sheet](SHEETS_AND_MOON.md#moon-sheet) | Passed on Jan 1, other nights and 200% text included. Lines marked proposed or open still wait. [Slice 08](SLICE_08.md) is the approved plan. Building starts on his word |
| [Hourly sheet](SHEETS_AND_MOON.md#hourly-sheet) | Passed on Jan 1, to judge on his phone. Its backup is one line on plain glass. Its Spanish and the lines marked proposed still wait. Building waits for an approved slice |
| [Rain sheet](SHEETS_AND_MOON.md#rain-sheet) | Passed on Jan 1 as it opens. Pulled up, it's described in words and not drawn. Building waits for an approved slice |
| [Toolbar](TOOLBAR.md) | Passed on Dec 30. Lines marked proposed or open still wait. Building waits for an approved slice |
| [Places](PLACES_AND_SEARCH.md#places): the page, its cards and editing | Passed on Jan 1. [Slice 07](SLICE_07.md) is the approved plan. Building starts on his word |
| [Search](PLACES_AND_SEARCH.md#search) and the preview | Pending |
| The [warning card](ALERTS_AND_MESSAGES.md#the-warning-card) and its sheet | Passed on Jan 1. [Slice 10](SLICE_10.md) is the approved plan. Building starts on his word |
| [How the sky moves](SLICE_11.md) | Passed on Jan 1, on Forecast and on Places' cards. Building starts on his word |
| [Rain card](RAIN_CARD.md) | Its sizes, lines, hours and words are decided, updated on Jan 1. Its pictures are older. Lines marked proposed still wait |
| The background's still look, glass and cards, the rest of alerts and messages, settings and first screens | Pending |

## Shared by every page

**Plain pages are white in light mode and black in dark mode (Marco, 2026-12-28).** That's `#FFFFFF` and `#000000`, on Places and Settings. Outlook had it too until 2026-12-31, and now shows [a soft sky](OUTLOOK_SCREEN.md#the-sky). Only things made of glass get a tint: cards, the toolbar, sheets and messages. The wallpaper's color never tints a page. The [moon sheet](SHEETS_AND_MOON.md#moon-sheet) is black in both modes (2027-01-01). Pages with a sky keep their sky, except while you [edit Forecast's cards](FORECAST_SCREEN.md#editing-cards) (2026-12-29).

| Glass on a plain page | Light sample | Dark sample | From the theme |
| --- | --- | --- | --- |
| Cards | `#ECF1FA` | `#1C2025` | `surfaceContainer` |
| Toolbar, 75% over a blur | `#E6EEF7` | `#272A2F` | `surfaceContainerHigh` |
| Outline, 1 dp | `#C3C7CF` | `#43474E` | `outlineVariant` |

The samples come from one wallpaper, so the phone's own colors differ. Text on these pages is `#111314` on white and `#FFFFFF` on black.

**One set of text sizes (2026-12-28).** It comes from Forecast's second pass, and every page uses it.

| Used for | Size and line height, sp | Weight |
| --- | --- | --- |
| The big temperature | 114 / 114 | 300 |
| A page's title: Outlook, Places, Settings | 32 / 40 | 700 (Marco, 2026-12-30: "bolder") |
| A place's temperature on its card | 32 / 40 | 400 |
| The place on Forecast, a sheet's title | 24 / 32 | 500 |
| The condition, high and low on Forecast | 20 / 28 | 400 |
| Advice, a place's name on its card | 20 / 28 | 500 |
| A card's title, hourly temperatures | 16 / 24 | 500 |
| Sentences and other text outside cards | 16 / 24 | 400 |
| The reason under advice, a detail line | 14 / 20 | 400 |
| Buttons, the toolbar's name | 14 / 20 | 500 |
| Labels and times | 12 / 16 | 400 or 500 |

**How the letters are drawn:** Google Sans Flex at the optical size of the text, with the font's own letter spacing. Without that, large text looks bolder and wider than in the pictures.

The app's name on the first screen, 57 sp, is the one exception.

**Spacing:** 24 dp between sections, 4 dp inside a group, 8 dp between cards, 16 dp at the sides and inside a card.

**Advice icons:** `checkroom` (a hanger) for clothes and `beach_access` for an umbrella, on Forecast and on Outlook.

## Where the parts are older

Marco's Dec 27 and 28 decisions changed these lines. Until each part is updated, the design page wins.

| Part | Line | Now |
| --- | --- | --- |
| [Look and feel](LOOK_AND_FEEL.md) | Glass from the theme on every page | On Forecast, glass [follows the sky](GLASS_AND_CARDS.md) |
| [Look and feel](LOOK_AND_FEEL.md) | Search on Home, Pin in a place window | [Search only on Places](TOOLBAR.md) |
| [Look and feel](LOOK_AND_FEEL.md) | Material You color everywhere but the sky | [Plain pages are white or black](#shared-by-every-page), and only glass takes the color |
| [Forecast](FORECAST.md) | A summary below the sun path | An [advice card](FORECAST_SCREEN.md#advice-card) |
| [Forecast](FORECAST.md) | Feels-like is always the big number | It is by default, and a [setting](FORECAST_SCREEN.md#open) can swap it for the actual temperature |
| [Sky palettes](SKY_PALETTES.md) | Five skies with three color stops | The [17 skies](BACKGROUND.md) |
| [Outlook](OUTLOOK.md) | Card styling waits for references | Advice on a line, then the week's pills. The weather colors each card: [Outlook screen](OUTLOOK_SCREEN.md) |
