# Slice 03: The week ahead on Outlook

Status: approved by Marco, 2026-12-30: "Start building". The code is on `claude/outlook`, on top of the [toolbar](TOOLBAR.md). He still has to check it on his phone.

## Outcome

Someone opens Outlook from the toolbar and sees how warm the next days are and what the weather is. It still uses sample data.

## What changes

1. **The tab:** Outlook joins the toolbar, left of Forecast. The app still opens on Forecast.
2. **The week card:** seven days, and a swipe for days 8 to 10. See [The week card](OUTLOOK_SCREEN.md#the-week-card).
3. **The sentence above it:** "It will stay dry all week.", with its short line. It shows only when all seven days are known and none meets the [rain rule](FORECAST.md#the-rain-rule-2026-11-22)'s 40% chance. Other weeks show no sentence.
4. **Icons:** storm, snow and fog have their own, on Forecast too.

## Not in this slice

- Advice cards, and the line and text between them.
- Bold for a day with serious weather. What counts as serious isn't agreed.
- A day's details, pull to refresh and movement.
- Live weather.

## Accepted when

- One small test covers the kind of temperature, the stretches, the dry sentence and the pills' shared scale.
- The app builds in English and Spanish.
- Marco has seen it on his phone and approved "Próximos días" and "Hoy".
- The Outlook help page matches.

Stop there. Merging waits for his word.
