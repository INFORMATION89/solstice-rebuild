# Alerts and messages

Status: draft for Marco, 2026-12-27. [Alerts](ALERTS.md) owns what alerts exist and when they fire. [Text in the app](COPY.md) owns their words. This page owns how alerts and messages look. **Marco passed the warning card and the warning sheet on 2027-01-01** ([D-067](DECISIONS.md)), and [Slice 10](SLICE_10.md) is the plan for building them. Everything else here is pending. Lines marked proposed or open wait for him. Nothing here is built.

An alert is about the weather and stays while it matters. A message is about something the app just did, and leaves.

Pictures: [a severe warning, an extreme one, very high UV and a message](references/alerts.jpg), [two strengths of color](references/options/alerts-color-option.jpg), and [moderate warnings with and without yellow](references/options/alerts-moderate-option.jpg). The weather, titles and agency in them are samples.

## Don't regress

- Every alert is a glass card. No card is filled with solid orange or red: Marco found that too strong (Dec 27).
- Among alerts, only official warnings from severe up and very high UV get color. Moderate and minor ones stay plain glass (Marco, Dec 27). The [UV button](SHEETS_AND_MOON.md#the-uv-button-on-forecast) isn't an alert, and takes its level's color from 3 (Marco, 2027-01-01).
- The level is always written. Color is never the only sign.
- A warning keeps the agency's own title. Solstice never rewords or softens it.
- One warning card, always the first one, and it can't be turned off while a warning is active.
- Messages rise from the toolbar. No banner drops from the top, and nothing covers the page to say something small.
- The sky never changes because of an alert.

## Colors

Decided Dec 27: a serious alert is tinted glass. It's the same glass as [any card](GLASS_AND_CARDS.md), with one color mixed in at 50%. Marco chose it over a colored edge and icon.

| Use | Color mixed in, 50% | Where it comes from |
| --- | --- | --- |
| Severe warning | English Red `#D96629`, an orange | Wada |
| Extreme warning, UV 8 and above | Carmine `#CC1236` | Wada |
| Moderate or minor warning | None. Plain glass | Decided Dec 27 |

- **Text and icons** use the sky's text color at full strength, no 75%. On all 17 skies the lowest contrast is 4.5:1 on severe and 4.8:1 on extreme.
- **Why this orange:** the sun path's Apricot Orange drops text to 3.5:1 on rain.
- The white outline stays as on every card.
- The tint mixes with the sky, so orange turns brownish over blue. The written level and the icon carry the meaning.
- On plain pages, mix the same color at 50% into the theme's card color, and check the text there.
- The four levels are the ones official warnings carry in the CAP format: minor, moderate, severe, extreme. Orange, then red for the worst, is the order of [Meteoalarm](https://meteoalarm.readthedocs.io/en/latest/warnings.html), Europe's shared warnings.
- An unknown level is written as "Level not given" (CAP calls it unknown) and stays plain glass.
- **Red means one thing at a time (proposed).** While an extreme warning shows, very high UV stays plain glass with its words. Since the UV button also has an orange, its proposal [covers severe warnings too](SHEETS_AND_MOON.md#the-uv-button-on-forecast).

## The warning card

| Part | Value |
| --- | --- |
| Place | First card, above rain. In Outlook, below |
| Icon | `warning`, 24 dp. Filled from severe up, outlined for the rest |
| Title | The agency's title, `titleMedium`. It wraps, it never cuts off |
| Under it | Level, until when, and the agency, `bodyMedium` |
| Size, corners, padding | The same as every [card](GLASS_AND_CARDS.md) |

- **Several at once:** one card with the most severe, then "2 more warnings" as a last line (proposed). The sheet lists them all, worst first.
- **Updated:** the text changes in place. It only moves if the level goes up.
- **Ended:** the card shrinks away. A warning past its end time never stays up because data is late.
- **No coverage:** nothing on Forecast. Settings and the sheet say warnings aren't available for that place yet.

## The warning sheet

Same [glass sheet](SHEETS_AND_MOON.md) as the others, so a long text stays easy to read.

- **Medium:** the title as the header, the level with its icon, when it starts and ends, and what the agency says to do.
- **Large adds:** the full official text, the area, the issuing office and a link to the original.
- The official text stays in the agency's language, and the sheet says so when it isn't the app's.
- Nothing from Solstice mixes with the official text. Our own advice stays on its own cards.

## Very high UV

**The card is pending (Marco, 2026-12-28).** He hasn't passed its design or its red. The button is settled: it takes [the color of each level](SHEETS_AND_MOON.md#the-uv-button-on-forecast) from 3 (Marco, 2027-01-01).

- From 8 up, the UV card gets the red tint, with the words. Below 8 it's plain glass.
- It goes back when the index drops under 8, in the same blend as a sky change.

## Outside Forecast

| Where | What shows |
| --- | --- |
| Outlook, warning active now | The warning card first, under the title |
| Outlook, later warning | The card in place of the text before its day, and that day isn't tinted too |
| Places | The warning icon and its level on that place's card, in the card's text color (proposed) |

## Switching alerts on

- The switch is a row in the card's own sheet: "Tell me before it rains", with Material's switch, on a glass card.
- The one-line hint under a card's title is `bodyMedium`. It shows once for each alert and leaves after a tap or the next day (proposed).
- Android's permission comes only after the switch is turned on. If the answer is no, the switch goes back off and a line under it opens the phone's settings.

## Notifications

Android draws them, so they use its standard layout: no custom views, colors or pictures.

| Part | Value |
| --- | --- |
| Icon | The Solstice symbol, one color. Warnings use the warning icon |
| Title and text | From the table in [Text in the app](COPY.md#alert-wording) |
| Rain countdown | A Live Update with the minutes, a progress line and Stop. An ongoing notification on older Android |
| Channels | One for each alert, so each can be silenced in the phone's settings |
| Tap | Opens that card's sheet |

## Messages

A glass pill that rises from behind the toolbar and sinks back.

| Part | Value | Where it comes from |
| --- | --- | --- |
| Place | 8 dp above the toolbar, centered | The app's spacing |
| Size | At least 48 dp tall, as wide as its text, with 16 dp at each side of the screen | Android touch size |
| Corners | 24 dp, half its height. The same 24 dp on two lines | Matches the toolbar's round ends |
| Glass | The page's toolbar glass, but at 75% | Cards pass behind it. The lowest text contrast is 5:1 |
| Icon | 24 dp, 16 dp from the edge | Material |
| Text | `bodyMedium`, two lines at most | Decided Nov 22 |
| Action | `labelLarge`, one at most, 48 dp to touch. It moves below when it doesn't fit | Decided Nov 22 |

| Kind | Icon | Example | Action |
| --- | --- | --- | --- |
| Place removed | `delete` | "Tokyo removed" | Undo |
| Card removed | `delete` | "Wind removed", or "2 cards removed" | Undo, for all of them |
| Offline | `cloud_off` | "You're offline. This forecast is from 11:20 PM." | Try again |
| Location is off | `location_off` | "Location is off." | Turn on |
| Alert switched on | `notifications` | "You'll get a notification 15 minutes before it rains." | None |

- **Order when several wait:** something broke, then something you can undo, then a confirmation. One shows at a time, repeats merge, and each morphs into the next.
- It leaves by itself, with Android's accessibility timeout, or with a swipe to either side. With TalkBack on, a message with an action waits.
- Never use a message for weather, for something the page already shows, or to say that a tap worked.
- An old forecast also has its own line on the page, so the information isn't lost when the message leaves.
- Marco approved these words on 2026-12-28. [Text in the app](COPY.md) has them in Spanish too.

## Movement

- A warning card grows in at the top and the others make room. It doesn't flash, pulse or shake.
- A message comes up from behind the toolbar on a spring and goes back the same way. It never pushes the page.
- Springs come from the shared [motion tokens](LOOK_AND_FEEL.md). **Reduce Motion:** both fade.
- No new vibration without Marco's yes. Notifications use the phone's own.

## Accessibility

- TalkBack reads the level first: "Severe warning. Heavy rain warning. Until 8 PM. Sample agency."
- A new extreme warning is announced while the app is open. The rest are read in order.
- At 200% text the warning card and the message grow taller. Nothing cuts off.

## Build

1. Messages, starting with offline and Undo, because Places needs them.
2. The tinted card, on the UV card and button, with fixtures.
3. The warning card and sheet, with fixtures for each level. Real warnings wait for Meridian.
4. Notifications, one alert at a time, rain first.

## Done when

- It matches the pictures on the Pixel 7, by day and at night.
- Fixtures cover each level, no level, three warnings at once, a long Spanish title, an expired warning, a place without coverage, and an extreme warning with UV 9.
- All text passes 4.5:1 on all 17 skies, in light and dark mode.
- TalkBack, 200% text, right to left and Reduce Motion pass.

## Sources

Decisions of Nov 21 to 24 and Dec 21 in ALERTS.md, FORECAST.md and LOOK_AND_FEEL.md. Severity levels from the [Common Alerting Protocol](https://developers.google.com/public-alerts/guides/cap-requirements/enumerations/severity). UV levels from the WHO, as in COPY.md. Icons from Material Symbols.
