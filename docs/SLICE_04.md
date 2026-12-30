# Slice 04: Advice cards on Outlook

Status: proposed, 2026-12-30. Marco approved the [limits and the words](RECOMMENDATIONS.md#outlooks-first-cards). Building waits for his yes. The code goes on a new branch on top of `claude/outlook` ([PR #34](https://github.com/INFORMATION89/solstice-rebuild/pull/34)).

## Outcome

Someone opens Outlook and sees what to do about the next five days, such as taking an umbrella on Monday, before the week's temperatures. It still uses sample data.

## What changes

1. **The cards:** one for each day that needs something, by the [limits](RECOMMENDATIONS.md#outlooks-first-cards). See [Advice cards](OUTLOOK_SCREEN.md#advice-cards).
2. **The line and the text beside it,** between cards. See [The line](OUTLOOK_SCREEN.md#the-line).
3. **The summary** stays under the title and never repeats a card.
4. **Bold** for the title of a storm, dangerous heat, a cold snap or heavy rain, and for that day in the week.
5. **Sample weather** with the hours these cards name. It's made up, like the rest.

## Needs Marco's yes with this slice

- **Color:** the cards are white or black with an outline, like the week card, because he chose white for now ([D-034](DECISIONS.md)). The [card colors](OUTLOOK_SCREEN.md#card-colors) come later.
- **Icons:** a house for a storm and a water bottle for dangerous heat, `home` and `water_bottle` from Material Symbols. Clothes and boots use the hanger, and rain the umbrella.
- **First coat of the season:** "Take a coat if you go out. It feels like 5° by 10 PM." In Spanish: "Lleva abrigo si vas a salir. Se sentirá como 5° a las 10 PM." It's the approved jacket sentence with a coat.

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
