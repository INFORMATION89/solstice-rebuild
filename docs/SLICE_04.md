# Slice 04: Advice cards on Outlook

Status: approved by Marco, 2026-12-31: "Start building". The [limits and the words](RECOMMENDATIONS.md#outlooks-first-cards) were approved the day before. The code is on `claude/outlook-advice`, on top of `claude/outlook` ([PR #34](https://github.com/INFORMATION89/solstice-rebuild/pull/34)).

## Outcome

Someone opens Outlook and sees what to do about the next five days, such as taking an umbrella on Monday, before the week's temperatures. It still uses sample data.

## What changes

1. **The cards:** one for each day that needs something, by the [limits](RECOMMENDATIONS.md#outlooks-first-cards). See [Advice cards](OUTLOOK_SCREEN.md#advice-cards).
2. **The line and the text beside it,** between cards. See [The line](OUTLOOK_SCREEN.md#the-line).
3. **The summary** stays under the title and never repeats a card.
4. **Bold** for the title of a storm, dangerous heat, a cold snap or heavy rain, and for that day in the week.
5. **Sample weather** with the hours these cards name. It's made up, like the rest.

## Approved with this slice

- **Color:** the cards are white or black with an outline, like the week card, because he chose white for now ([D-034](DECISIONS.md)). The [card colors](OUTLOOK_SCREEN.md#card-colors) come later.
- **Icons:** a house for a storm and a water bottle for dangerous heat, `home` and `water_bottle` from Material Symbols. Clothes and boots use the hanger, and rain the umbrella.
- **First coat of the season:** "Take a coat if you go out. It will feel like 5° by 10 PM." In Spanish: "Lleva abrigo si vas a salir. Se sentirá como 5° a las 10 PM." It's the approved jacket sentence with a coat.

## Filled in while building

Marco hasn't seen these yet.

- **Cards with rain:** each rainy day keeps its own card, even in a row, because the hours differ.
- **Hours:** a card names the first and last hour of rain that day, even if it stops in between. "Go out before" only shows for heavy rain that starts at 10 AM or later.
- **Avoid the sun:** the hours within 2° of the day's high.
- **Jacket and coat:** the day's low decides whether a day needs one, and the card names the coldest hour from 6 PM. With a cold morning only, there's no card.
- **"Yesterday" and "today"** take the day's name in "colder than Tuesday" ("ayer" and "hoy").
- **"Monday morning" and "Monday evening"** follow the approved "Monday afternoon" ("en la mañana", "en la noche").
- **No words, no card:** a colder day that needs neither jacket nor coat, a warmer day under 24°, and temperature advice where feels-like is missing.

## Not in this slice

- Opening a card or a day, movement, and pull to refresh.
- Calendar advice, and advice timed to the person's routine.
- Clothing limits that change in hot places, wind and sunscreen.
- Official warnings and live weather.
- Forecast's own advice card. Whether its jacket shows at any time of day is a separate question in [STATUS](STATUS.md#waiting-for-the-owner).

## Accepted when

- One small test covers each limit just below and just above it, the three days before, which card wins, several days in a row, and missing data.
- The app builds in English and Spanish.
- Marco has seen it on his phone: a week with rain, a hot week and a quiet week.
- The Outlook help page matches.

Stop there. Merging waits for his word.
