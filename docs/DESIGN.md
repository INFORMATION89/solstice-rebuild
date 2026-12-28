# Design docs

One page for each part of the app: how it looks and moves, with every value and where it comes from. They exist so a change doesn't undo a design that was already settled. [PLAN](PLAN.md)'s parts say what the app does. These say what it looks like.

| Page | Covers | Picture |
| --- | --- | --- |
| [Background](BACKGROUND.md) | The 17 skies, light, grain, movement | [Skies](references/background-skies.jpg) |
| [Glass and cards](GLASS_AND_CARDS.md) | Glass, cards, text on it | [Cards](references/glass-cards.jpg) |
| [Forecast screen](FORECAST_SCREEN.md) | Order, sizes, gaps, the sun and moon path | [Forecast](references/forecast-screen.jpg) |
| [Rain card](RAIN_CARD.md) | Its three sizes and its graph | [Sizes](references/rain-card.jpg), [graph](references/rain-card-data.jpg) |
| [Toolbar](TOOLBAR.md) | The pill, Search, moving between pages | [Toolbar](references/toolbar.jpg) |
| [Places and search](PLACES_AND_SEARCH.md) | Place cards, the search sheet, previews | [Places](references/places-and-search.jpg) |
| [Sheets and the moon](SHEETS_AND_MOON.md) | Every sheet, the sun sheet, the moon and its dial | [Sheets](references/sheets-and-moon.jpg) |
| [Outlook screen](OUTLOOK_SCREEN.md) | Advice on the line, then the week | [Outlook](references/outlook.jpg), [quiet week and calendar](references/outlook-states.jpg), [card colors](references/outlook-card-colors.jpg) |
| [Alerts and messages](ALERTS_AND_MESSAGES.md) | Official warnings, very high UV, messages from the toolbar | [Alerts](references/alerts.jpg) |
| [Settings and first screens](SETTINGS_SCREENS.md) | Settings, its sections, the first screen, the rain heads-up | [Settings](references/settings-and-first-screens.jpg) |

Every part of the app has its page.

[Recommendations](RECOMMENDATIONS.md) is a draft of how Solstice picks its advice.

## How to use them

- Before you change how something looks, read its page, starting with **Don't regress**. Then compare your screen with its picture.
- A line with a date or marked decided is in force. A line marked **proposed** or **open** waits for Marco, so don't build it.
- These pages don't start any work. A visible change still ships through an approved slice.
- Change a value here first, then in code. Say where the new value comes from.
- The pictures are mockups with sample data, not screenshots of the app. Where a picture and its page differ, the page wins.
- Marco edits the mockups on a private canvas. Agents can't rely on it, and it also holds drafts he turned down, so build from the page and picture here. When he changes a mockup, update its page and picture in the same pull request before anyone builds it.
- `references/options/` holds comparisons shown to Marco, including the ones he turned down. Never build from them. The page says which one was chosen.

## Where the parts are older

Marco's Dec 27 decisions changed these lines. Until each part is updated, the design page wins.

| Part | Line | Now |
| --- | --- | --- |
| [Forecast](FORECAST.md) | Rain card appears within 2 hours | Three sizes: [Rain card](RAIN_CARD.md) |
| [Text in the app](COPY.md) | Rain card says "no rain in the next 6 hours" | The card hides |
| [Look and feel](LOOK_AND_FEEL.md) | Glass from the theme on every page | On Forecast, glass [follows the sky](GLASS_AND_CARDS.md) |
| [Look and feel](LOOK_AND_FEEL.md) | Search on Home, Pin in a place window | [Search only on Places](TOOLBAR.md) |
| [Sky palettes](SKY_PALETTES.md) | Five skies with three color stops | The [17 skies](BACKGROUND.md) |
| [Outlook](OUTLOOK.md) | Card styling waits for references | Advice on a line, then the week's pills. The weather colors each card: [Outlook screen](OUTLOOK_SCREEN.md) |
