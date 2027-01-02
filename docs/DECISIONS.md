# Decisions

Only what Marco decided, newest first, each in Marco's own words. The commit check refuses an entry without them, or with words Marco didn't write in the same session. If it was said somewhere else, name the place and date. An agent's own choice goes in the pull request, not here.

Decisions up to 2026-12-29 are in the [plan](PLAN.md), one area per page, with their dates. A new product decision goes here and in its area's page, in the same pull request.

<!--
## D-001 (2027-01-10): Short title
Owner: "what Marco said"   or   Owner (chat, 2027-01-10): "what Marco said"
What it means for the app, and what was turned down.
-->

## D-077 (2027-01-01): The sun sheet, UV as bars by hour, and a colored UV button
Owner (software-work chat, 2027-01-01): "Add and merge it"
Before that: "No slider and no sun I am thinking", "Daylight card is perfect, the uv card I'm not convinced yet", and for UV "I like the thicker bars of the dark mode mockup and maybe I would like to try a gradient on the fill of the bars". This passes the [sun sheet](SHEETS_AND_MOON.md#sun-sheet) as drawn: daylight and UV, golden hour, and longer days. UV gets a color for each level. Lines marked proposed or open wait for him, and so does the UV card on Forecast. Turned down: a big sun with a dial for the hours, a shadow card, UV as a grid of dots, and UV as [a card that fills](references/options/sun-uv-fill.jpg). Building waits for his word.

A minute later he added, for "The uv chip in the forecast screen": "Colored with glass", and "make sure to set the colors in the docs for every element using real values from our wada pallettes". So [the button](SHEETS_AND_MOON.md#the-uv-button-on-forecast) gets the bars' colors as tinted glass, which changes the plain glass it had below 8, and [every color is listed](SHEETS_AND_MOON.md#colors-of-the-sun-sheet-and-the-uv-button) with its Wada swatch. He asked to see the button first ("Draw it first") and passed [the picture](references/uv-button.jpg) with "Merge both". Next to a severe or extreme warning the button is plain glass: "Plain during warnings".

## D-076 (2027-01-01): The rain card catches up with the newest decisions
Owner (moon and cards task, 2027-01-01): "Update and merge both"
He asked if the rain design followed what was decided for Solstice and Meridian. [The card's page](RAIN_CARD.md) didn't. It now works by the hour in 1.0, covers the rest of the day, uses the advice's words and has the words on the rain. Steps in minutes move to after 1.0. The [rain sheet](SHEETS_AND_MOON.md#rain-sheet) gains storms and warnings on a day our forecast is dry, and what it shows pulled up, described to him in words, goes in with it.

## D-075 (2027-01-01): The rain sheet says what to take, with the words on the rain
Owner (moon and cards task, 2027-01-01): "Only 2, the rain in words"
He chose it from [three ideas](SHEETS_AND_MOON.md#rain-sheet) drawn with a day like that one. This passes the sheet as it opens. What it shows pulled up is described in words, because he asked for no mockups without his word. Turned down: the day as a list beside a stream, and setting the hours you'll be out. Building waits for his word.

## D-074 (2027-01-01): The plan for the moving sky, with its seven choices
Owner (background motion task, 2027-01-01): "Merge the plan"
This approves [Slice 11](SLICE_11.md) and [its seven choices](SLICE_11.md#marcos-choices) as picked. He was told that a yes covers all seven, and that a cloud passing on partly cloudy days was the agent's idea. The colors float 25% of the width, in place of 8%. He asked for no videos or mockups without his word, so the next look is on his phone. Building waits for his word.

## D-073 (2027-01-01): The sky always moves a bit
Owner (background motion task, 2027-01-01): "yes, always a bit of motion even with no wind"
With no wind, or no wind reading, the colors drift at the slowest speed in [Slice 11](SLICE_11.md#the-wind). Replaced: "Still air is still" in [Forecast](FORECAST.md#living-sky). The Settings switch, Android's "Remove animations" and battery saver still stop it. Building waits for his word.

## D-072 (2027-01-01): The cards in Places move too
Owner (background motion task, 2027-01-01): "This background motion should also he present in places as well"
The sky on each card in Places moves like Forecast's. This replaces the still cards from 2026-12-27. The details are in [Slice 11](SLICE_11.md#the-cards-in-places). Building waits for his word.

## D-071 (2027-01-01): Where "It could rain hard" starts
Owner (software-work chat, 2027-01-01): "How do we fix the last inconsistency?"
Owner (software-work chat, 2027-01-01): "Yes, add and merge it"
SMN marked 50 to 75 mm severe for Sonora that day and moderate on Dec 2. So the sentence and the boots show when a notice states 50 mm or more, or when it's marked severe or extreme. A notice with no readable amount and the US warnings go by the level alone. This settles choice 11 of [Slice 10](SLICE_10.md#where-it-could-rain-hard-starts), left open in D-069. Replaced: starting at severe alone. Building waits for his word.

## D-070 (2027-01-01): The hourly sheet is a strip of skies, with one line as the backup
Owner (moon and cards task, 2027-01-01): "Yes to merging both but I also liked the one line idea for temperature graph, this on is more creative and interesting but not sure how it will work out in practice"
Earlier that day he picked idea 1 of three and said "I don't understand axis / graph", so each temperature is now on the line. This passes the [hourly sheet](SHEETS_AND_MOON.md#hourly-sheet) as drawn, except the lines marked proposed. If the skies don't work on his phone, the line goes on plain glass and the rest stays. It replaces the 48 hours with wind, feels-like and humidity planned on December 30: days have their own strip, and Meridian has no hourly humidity. Turned down: idea 2, a list of the hours with a bar for each. Building waits for his word.

## D-069 (2027-01-01): How warnings change the forecast, and "Rain likely"
Owner (software-work chat, 2027-01-01): "Merge the change"
He said it after the plan was checked against each source's terms. This approves choices 9, 10 and 12 of [Slice 10](SLICE_10.md#marcos-choices) with their sentences in both languages. Choice 11, the level where "It could rain hard" and the boots start, stays open until the slice's first step reads SMN's own notices. Turned down: keeping "Cloudy" above a card about rain this hour. Building waits for his word.

## D-068 (2027-01-01): Official warnings also show in the forecast
Owner (software-work chat, 2027-01-01): "I think official warnings should also reflect on the forecast we show, since those come from a source that has access to data we might not have."
Until now a warning only had its own card. How it changes the advice, which warnings count and the new sentences are in [Slice 10](SLICE_10.md#warnings-in-the-forecast), settled in D-069. He also said that minute by minute isn't realistic and that what matters is knowing ahead.

## D-067 (2027-01-01): The plan for official warnings and heavy rain, with its eight choices
Owner (software-work chat, 2027-01-01): "Merge the plan"
This approves [Slice 10](SLICE_10.md) and [its eight choices](SLICE_10.md#marcos-choices) as picked. He was told that a yes covers all eight, that the phone would contact the weather services of Mexico and the US, and that only the US one gets a rough location. It passes the warning card and its sheet, and the new sentences in both languages. Messages, UV and the rest of that page stay pending. Building waits for his word.

## D-066 (2027-01-01): The moon sheet on other nights
Owner (moon and cards task, 2027-01-01): "Yes, idea 1 and the moon"
He said it to six moon states, with the cards' Spanish: a growing moon, a full moon behind clouds, a moon that isn't up, another date, and 200% text. He was told that the path of a card he had passed changed, so that straight up is the top edge. "Idea 1" is the hourly sheet. In the chat he added that he didn't understand its graph, so it isn't here until he passes a clearer drawing.

## D-065 (2027-01-01): The main place can be changed on Places too
Owner: "On Places too"
He was asked whether people can change their main place on Places too, or only in Settings. Turned down: only in Settings. Where on Places, and the words, aren't picked. "Make this my main place" in Edit places was only an example. No code until he says so.

## D-064 (2027-01-01): The main place's card goes to Forecast, and Outlook always has its line
Owner: "Yes to forecast and record: always a line between cards"
Tapping the main place's card on Places goes to the Forecast tab, which already shows that place. It no longer opens a second page. On Outlook there is always a line between two cards, also when there's nothing to say between them. This replaces the gap without a line from 2026-12-30. Both settle questions from D-063. No code until he says so.

## D-063 (2027-01-01): First look at Places on his phone
Owner: "there's cards still in outlook that don't have that timeline line"
Owner: "way too soon, should be like a two stage spring"
Owner: "it's weird that you can open the card of the main location I guess, that thing is hardcoded and we haven't seen how we are gonna set the main place right?"
Owner: "If tijuana is my main place, that can be opened as if it was another random place, document, no code yet"
Swiping to remove gets two stages, because one short swipe removes a place too soon. The other two are problems he named, and how to solve them is open: the [missing line](OUTLOOK_SCREEN.md#the-line) between some Outlook cards, and the [main place](PLACES.md#the-main-place-open), whose card opens like any other and which nobody can choose yet. He hasn't picked the details of the swipe either. No code until he says so.

## D-062 (2027-01-01): The plan for the advice engine, with its nine choices
Owner (software-work chat, 2027-01-01, second of three answers): "yes, yes, 1 and the moon"
The second "yes" answers "Should I merge it with its nine picks?". It approves [Slice 09](SLICE_09.md) and [its nine choices](SLICE_09.md#marcos-choices) as picked. He was told that a yes covers the new sentences in English and Spanish, now in [Text in the app](COPY.md). This settles the jacket at any hour of the day, and replaces "Take a jacket to dinner" and "Leave for class before 8" with the event's own name. Building still waits for his word, and the calendar also for its written privacy review.

## D-061 (2027-01-01): The plan for building the moon sheet, with vibration on the dial
Owner (software-work chat, 2027-01-01): "Yes to all but I want haptic feedback"
This approves [Slice 08](SLICE_08.md) and [its other eight choices](SLICE_08.md#marcos-choices) as picked. He was told that a yes covers all nine, that one of them was no vibration for now, and that it includes downloading about 91 MB of NASA's moon maps. He turned down the dial without vibration. He didn't say what kind, so [the details](SLICE_08.md#what-you-feel) are the plan's starting point, to tune on his phone. Building still waits for his word.

## D-060 (2027-01-01): Places cards keep getting two forecasts a minute
Owner (Places building chat, 2027-01-01, one of two answers offered): "Keep two cards a minute"
He was told that a search can then wait up to a minute, when two cards, a newly opened place and a search for a town outside the phone's own list fall in the same minute. Turned down: one card a minute, which leaves room for that search but fills the cards about half as fast.

## D-059 (2027-01-01): The moon sheet passes, black with six glass cards
Owner (software-work chat, 2027-01-01): "maybe the mooncard background could be fully black, not sure if it would have a glass material or just plain dark, I think it would be a special exception"
Owner (software-work chat, 2027-01-01): "Black with glass, could we decide what and how the info is shown in the cards?"
Owner (moon task, 2027-01-01): "Keep 9 as well"
Owner (moon task, 2027-01-01): "Add it"
This passes the [moon sheet](SHEETS_AND_MOON.md#moon-sheet) and the text he was shown. He saw black with and without glass, and eleven ideas for the cards. He kept clouds, path, light, moonlight, 30 nights and light per night. Turned down: plain black with no cards, and the other five ideas. He was told that the stars are gone, that the moon is bigger, and that a cloudy night and large text aren't drawn yet. Some Spanish on two cards and the next phases was never shown to him, so it's marked as proposed in [Text in the app](COPY.md#moon-sheet). Building it waits for an approved slice.

## D-058 (2027-01-01): The plan for building Places, with its ten choices
Owner (Places plan task, 2027-01-01): "Home stays"
Owner (Places plan task, 2027-01-01): "Yes, with the other nine"
This approves [Slice 07](SLICE_07.md). The first is about the Forecast tab: a place opened from its card sits on top, with its own Outlook and Forecast and a ✕, and the tab keeps showing Home. He turned down the opened place taking over the tab, as in the app now. The second accepts the [other nine choices](SLICE_07.md#marcos-choices) as picked, their new words in English and Spanish included. He was told that the second one needs a small change in Meridian, that Open-Meteo gets every saved place's rough location, and that building and merging still wait for his word.

## D-057 (2027-01-01): The sun path goes back to its full width, with softly faded ends
Owner: "could we go back to the old sun and moon path shape?"
Owner: "B but without the gray line, Could you sketch a version with soft fade as well just to see?"
Owner: "2: soft fade (Recommended)"
B was the shape of Dec 30, before D-039: the sun's real height, as wide as the column. The [path](FORECAST_SCREEN.md#sun-and-moon-path) no longer goes flat or runs to the screen's edges. Turned down: the soft bell from before D-029, and solid ends.

## D-056 (2027-01-01): Places passes, with high and low, the day and Edit places
Owner (software-work chat, 2027-01-01): "Yes but keep the search where it is"
Owner (software-work chat, 2027-01-01): "Yes, add it"
The first answered a critique of the Dec 27 drawing, the second the new one. Each card shows high and low, and says "tomorrow" or "yesterday" when the date there isn't the phone's. **Edit places** turns the cards into rows to remove or move, with no swipe or drag needed. He was told that this also settles the Settings button beside the title, Home always staying first and a thin outline on the cards. The Search button stays in the toolbar and its field at the bottom. This passes [Places](PLACES_AND_SEARCH.md#places), not search or the preview.

Owner (Places task, 2027-01-01): "sounds like claude speak. Rest sounds fine"
That was about "Home, always first" and "Casa, siempre primero". Home's row says only "Home", or "Casa". The other Spanish words for Places are approved and are in [Text in the app](COPY.md).

Owner (Places task, 2027-01-01): "Take it off"
"Always first" goes away under Alerts in [Forecast's editing list](FORECAST_SCREEN.md#editing-cards) too.

## D-055 (2026-12-31): How search looks before typing, and its new words
Owner: "Build it (Recommended)"
Before typing, search shows two big cities from the person's country and two from a list of four: Paris, New York, Tokyo and London. Recent searches replace them. He passed three texts in English and Spanish: nothing found without a connection, the credit to GeoNames under Popular, and "Updated just now" in place of "Updated 0 min ago". He was told that city names are mostly in English, so "Londres" finds London but the row says London.

## D-054 (2026-12-31): Search any city, from a list on the phone first
Owner: "Search any city (Recommended)"
Owner: "List first (Recommended)"
He picked it over more hours on Forecast, the phone's location and the rain card. He was told that typed text can go to Open-Meteo. Search asks it only when the list on the phone has no match, because search and weather share one limit. This changes his choice of Dec 28, where online results joined after every pause. It includes his yes to download two files from GeoNames. He'll test on his phone once the base is built.

## D-053 (2026-12-31): Say when there may be a little rain between two cards
Owner: "Isn't this missing the line for the timeline?"
Owner: "Line with a sentence (Recommended)"
He saw no line between a Friday and Saturday card and a Monday card, because Sunday had a small chance of rain. The line now shows there, with a weather icon and "There may be a little rain on Sunday". He turned down a plain line between every pair of cards, and leaving it out. Cards on days right after each other still have no line.

## D-052 (2026-12-31): A cloud on the hourly card when rain is unlikely
Owner: "Yes!"
He said it when asked whether the hourly card should show a cloud when rain is unlikely. A rain icon there now means the [rain rule](FORECAST.md#the-rain-rule-2026-11-22) is met. He was told that a small chance of rain no longer shows on the card. When the chance isn't known, the rain icon stays. Storms and snow weren't part of the question, so they stay as they were.

## D-051 (2026-12-31): Rain advice only when rain is likely
Owner: "yeah, advice should only show up when it's likely"
The umbrella advice keeps following the [rain rule](FORECAST.md#the-rain-rule-2026-11-22), so it never appears for a small chance of rain.

## D-050 (2026-12-31): A thermometer when the weather isn't known
Owner: "A thermometer (Recommended)"
He picked it when asked what the Forecast tab should show without a forecast, in place of a sun. It shows while the first forecast loads, when there is none, and when the condition is missing. It changes to the real icon once the forecast arrives.

## D-049 (2026-12-31): Say how it will feel later
Owner: "I am not loving the: It feels like 13 by 10PM, could't we change that and other similar lines to: It will feel like 13 by 10PM instead?"
Sentences about later say "It will feel like". It changes the jacket and coat advice, and the calendar sentences that aren't built yet. The other sentences about later already said "will", and Spanish already used the future.

## D-048 (2026-12-31): Solstice checks whether the phone has a connection
Owner: "Yes, add the check"
The app gets one more Android permission, `ACCESS_NETWORK_STATE`. It only shows whether there's a connection, and Android gives it without asking. An old forecast can then say "You're offline. This forecast is from 11:20 PM."

## D-047 (2026-12-31): Build live weather
Owner: "Yes but also remove feels like text from the screen and adjust the layout from it"
The yes is to [Slice 05](SLICE_05.md), including sending each place's rounded location to Open-Meteo. He was told what Open-Meteo sees, that it's free only for non-commercial use, and that Meridian's file becomes public inside Solstice.

## D-046 (2026-12-31): No label over the big number
Owner: "remove feels like text from the screen and adjust the layout from it Same happen when using actual temp."
"Feels like" and "Actual" no longer sit above the number. TalkBack still says which one it is, and the row under the condition still says "Actual 20°C". This replaces the label in the [Forecast screen](FORECAST_SCREEN.md).

## D-045 (2026-12-31): Live weather starts from Meridian v0.1.0-alpha.2
Owner: "yes to both, and use my phone"
He was asked to confirm two things he had decided in another session. This is the second: Solstice 1.0 gets its weather from that version. First comes a short plan of what becomes real and what stays a sample, in [Slice 05](SLICE_05.md). He hasn't approved the plan or any merge.

## D-044 (2026-12-31): The rain countdown comes after 1.0
Owner: "yes to both, and use my phone"
The first of the two. This replaces the countdown in the [1.0 decisions](RELEASE.md#10-decisions-2026-12-21) of Dec 21. Official warnings and the evening "tomorrow" note stay in 1.0.

## D-043 (2026-12-31): Lighter cards and a fuller timeline on Outlook
Owner: "I think the glass is way too thick or the color too intense in the cards. Also I think the content of the timeline feels to empty. Maybe we could add icons to the conditions on the text"
From a drawing he picked 25% color, not 15% or color only on serious days. For the timeline he picked an icon and a second line, not only an icon. This changes the 50% of D-041, and weather icons now show on the line too.

## D-042 (2026-12-31): Outlook joins days with the same advice
Owner: "what if we consider combining cards when they show the same advice?"
Rain, snow or storms on days in a row share one card. Of the choices, he took "B with the font rules so Storms and more extreme situations have bolder text, also apply to other similar conditions". The sentences are in [Text in the app](COPY.md).

## D-041 (2026-12-31): Outlook gets a soft sky and one color in each card
Owner: "I want to do a monochrome tint like the alert tint we have in a canvas."
He then saw a drawing with the tint, Forecast's sky faded behind the page and rings in the cards' edges, and said "Build it". For the line he wanted "something like an insert, so the card's outline should also reflect that ring". This replaces the three-color cards, the plain page on Outlook and the line that never touches a card. [Outlook screen](OUTLOOK_SCREEN.md) has the values.

## D-040 (2026-12-31): Simpler hours on Forecast
Owner: "Also remove the PM/AM from the hourly card, and center the numbers, I think it would look nicer"
The hours show as "7", and TalkBack still reads AM and PM. The digits are centered over the icon, with the degree sign hanging outside, which is how the agent read "center the numbers".

## D-039 (2026-12-31): The sun path runs out to the edges
Owner: "the only think I'd change is removing the gray baseline we have below the sun path and also extending the edges a bit and fading them out."
He sent a reference where the path goes flat at both ends and fades out at the edge of the screen. The [path](FORECAST_SCREEN.md#sun-and-moon-path) keeps the sun's real height from D-029 and D-030. The dots at sunrise and sunset in the reference weren't asked for.

## D-038 (2026-12-31): Build Outlook's advice cards
Owner: "Start building"
He was asked whether to build the cards as in [Slice 04](SLICE_04.md). That covers white and black cards with an outline, a house for storms, a water bottle for dangerous heat, and "Take a coat if you go out" with its Spanish. Merging still waits for his word.

## D-037 (2026-12-30): The words for Outlook's cards
Owner: "They all sound right"
He was asked which sentences sound off: storm, heat, getting warmer, colder or warmer than the day before, or snow. This approves all nine, in both languages. They're in [Text in the app](COPY.md).

## D-036 (2026-12-30): The limits for Outlook's cards, with a warm step
Owner: "Approve but with a middle step when weather is getting warmer"
He approved the limits for [Outlook's cards](RECOMMENDATIONS.md#outlooks-first-cards). The step goes between no advice and hot: a high of 25° to 27° after three days under 25°. He asked for the step, and the agent picked those values from the scale in D-035. The words were approved after, in D-037. This doesn't start building.

## D-035 (2026-12-30): Heat starts at 28°, or lower in cooler places
Owner: "I would say more than 28/29 is already hot no? I would count something in that range as already heat, reevaluate your values"
Owner: "for your first question take this into account with your numbers"
With that he sent a picture: "25–29°C: Warm (can feel hot in direct sun or cooler climates)". On the question card he had marked 28° over 29°.
He turned down the first limits for [Outlook's cards](RECOMMENDATIONS.md#outlooks-first-cards), where heat only started at 39°. He approved the new ones in D-036. He first wanted some words changed, then approved them all in D-037.

## D-034 (2026-12-30): White cards for now, tinting stays open
Owner: "For now fine, leave open for future tinting of the cards, like in weather timeline"
Outlook's week card stays white. Tinting the cards can come back later. The [card colors](OUTLOOK_SCREEN.md#card-colors) for advice cards, passed on 2026-12-29, are a start.

## D-033 (2026-12-30): Outlook's words, and white cards without the sky
Owner: "Words sound right, but you see what's going on with the cards on outlook? They have the background from the forecast page, I want the white material we decided on"
This approves the summary's sentences in both languages, and "Próximos días", "Pronóstico" and "Hoy". The week card loses its piece of sky. It's white on the white page and black on the black one, with a thin outline.

## D-032 (2026-12-30): Outlook says the week in words, and its card looks like the others
Owner: "Week card doesn't repeat icons and shows a line, next six hours forecast does repeat icons"
Owner: "All cards in the app use the same look, so it's missing haze material like the other ones"
Owner: "I think the outlook heading needs to be bolder as well like in the original solstice"
Owner: "a paragraph in pain text summary of what is going on in the week. Having data is useful but paraprahg telling you so is more to me."
Owner: "I think the week card could be way shorter, too tall right now"
Forecast's hours get one icon for each stretch, like the week. The agent put a piece of the place's sky behind the week card, because on a plain page the glass had nothing to show. He turned the piece of sky down and approved the words in D-033.

## D-031 (2026-12-30): Build Outlook's week card
Owner: "Start building"
He was asked about Outlook's week card and its tab: seven days, a swipe for days 8 to 10, with made-up weather. The scope is in [Slice 03](SLICE_03.md).

## D-030 (2026-12-30): The sun path's height changes with the season
Owner: "Change with the season"
The top of the space is the sun straight overhead, so winter days are lower. The other choice was a curve that always fills the space.

## D-029 (2026-12-30): The sun path uses real values
Owner: "I think maybe refine the curve using real values and design guidelines, not copied directly from the reference"
The curve now follows the sun's real height at the place. This replaces the bell that flattens into the horizon. He picked the height in D-030.

## D-028 (2026-12-30): Forecast's clearer levels stay
Owner: "Yes"
He was asked if he wants to keep all three changes from D-027: smaller labels, a stronger condition line, and the advice icon in a colored circle.

## D-027 (2026-12-30): Trying clearer levels on Forecast
Owner: "Try all three"
The three are smaller labels (region, "Feels like", "Actual"), a stronger condition line, and the advice icon in a circle in the sky's accent color. It was a trial. They stay, see D-028.

## D-026 (2026-12-30): Bright white glass
Owner: "Bright white glass"
He chose it from four options pictured on his phone. On light skies the cards and the toolbar get 30% white over the blurred sky, in place of the sky's gray-blue Base. Dark skies get 30% Base. Small text on cards goes from 75% to 85% so it stays readable.

## D-025 (2026-12-30): A smaller advice title
Owner: "Take a jacket if you go out text feels a bit too big, right now, at least to me the text feels a bit too flat, I don't see a lot of hierchy."
The advice title goes from 20 sp to 16 sp, the size of the other card titles. The rest of the hierarchy waits for his answer to the critique. He also said "I think the haze material is too thick, could you give me options?", and that choice is open.

## D-024 (2026-12-30): Thinner glass, and icons that fade as they fill
Owner: "before I think the haze material might be set too thick because I don't see the transparency. Also, could the filling in transition have a fade in because right now it pops in"
The cards, and the toolbar over a sky, go from Haze's `thin` to `ultraThin`, its thinnest. The agent read "filling in" as the toolbar icons going from outlined to filled. He still has to check both on the phone.

## D-023 (2026-12-30): How the first toolbar feels
Owner: "yes!"
He was asked to swipe slowly between Forecast and Places on his phone and say whether the bar feels right. This doesn't approve merging. The Spanish name of the Forecast tab wasn't part of the question.

## D-022 (2026-12-30): The toolbar now, the search menu later
Owner: "Before, the search menu is missing the haze material as well, not sure if you rather do that later with a focused search menu batch. We can work on the toolbar"
The first toolbar has Forecast and Places, with taps and swipes. The search menu gets Haze in its own batch, because its design is still pending.

## D-021 (2026-12-30): The toolbar design, and Haze on Forecast's cards
Owner: "Pass toolbar and I do want that material in the forecast cards"
He passed the [toolbar](TOOLBAR.md) after seeing its picture. Lines marked proposed or open still wait. This doesn't start building it.
Forecast's cards use a [Haze](https://github.com/chrisbanes/haze) material instead of the app's own glass. He was told the cards didn't need it, and he wants it. He didn't pick which of Haze's materials. `thin` was the agent's choice and waits for his check.

## D-020 (2026-12-30): Forecast's new text sizes
Owner: "Looks right"
He was asked whether the condition and the high and low look right at one size, 20 over 28 sp. This doesn't approve merging.

## D-019 (2026-12-30): The top of Forecast and its text
Owner: "first off AM and PM weren't part of the design, remove that sample data thing because it's messing up our layout and we are treating it as part of the design which is not, for example the time and visiting text would go where sample data is right now."
Owner: "I also see some issues with text, including sunny being very bold and the high and low being smaller, looks kinda weird right now"
The sun and moon path shows times without AM or PM. "Sample data" is gone, and the time and Visiting take the first line. He didn't pick a size for the condition, high and low. He passed the new one in D-020.

## D-018 (2026-12-30): Start building Slice 02
Owner: "Also start building, my phone should be connected by wireless adb'"
He was asked whether to start building [Slice 02](SLICE_02.md) with just the jacket and umbrella for now. Merging still waits for his word.

## D-017 (2026-12-30): More kinds of advice come later
Owner: "For the advice card, we should contemplate more variables, those will be added later"
Forecast's advice card starts with the jacket and the umbrella in the proposed [Slice 02](SLICE_02.md). The card has to be ready for more kinds. Which ones come next, and in what order, isn't decided. This doesn't approve the slice.

## D-016 (2026-12-30): One jacket sentence
Owner: "Use it everywhere"
He was asked whether Forecast should say "Take a jacket if you go out" too. It replaces "Take a light layer for tonight" in the Forecast picture and "Take a light jacket if you'll be out this evening" in the test build. The Spanish is the one he already approved for Outlook.

## D-015 (2026-12-30): Rain that's a few hours away on Forecast
Owner: "The umbrella card (Recommended)"
He was asked which card should say when the rain starts, because two said "around 6 PM". The umbrella advice says it, and a tap on it opens the rain details. The one-line rain card only shows when there's no umbrella advice. The hours keep a title about temperature, with rain icons. He turned down moving the rain into that title, and keeping both.

## D-014 (2026-12-30): When Outlook names hours
Owner: "outlook could only surface certain hours when something is happening"
Owner, asked whether to make that the rule and remove the older line: "Make it the rule"
Outlook names hours only when something is happening, like "Heavy rain from 2 to 7 PM". This replaces the older line that put the next hours first on Outlook.

## D-013 (2026-12-30): Where the later hours are
Owner: "A but also, forecast shows you numbers right now, outlook could only surface certain hours when something is happening, is that how it is decided in the docs?"
"A" was "Tap the hours card". Forecast keeps its 6 hours. Tapping the card opens the next 12, and pulling it up shows 48. He turned down swiping the hours sideways and a row of hours at the top of Outlook.
His idea for Outlook came as a question, so it was confirmed separately, in D-014.

## D-012 (2026-12-30): Four small choices in Outlook
Owner: "We could review how the next few hours are gonna be displayed, first approve the rest of the choices."
He was shown five choices and approved four. Swipe the week card sideways for days 8 to 10. Tap a day for its details, and swipe there for the next day. Two cards with no text between them get a small gap and no line. With very large text the week becomes a list, a day on each row.
The fifth, leaving the next hours out of Outlook, is not approved. He wants to review it together with Forecast before any coding.

## D-011 (2026-12-30): The calendar design in Outlook
Owner: "I pass it"
He passed the calendar picture on the [Outlook screen](OUTLOOK_SCREEN.md), the last one waiting. Lines marked proposed still wait. This doesn't start any building.

## D-010 (2026-12-30): The waiting texts and how the Spanish sounds
Owner: "Save both lists"
Owner, on the first draft: "Could be: Lloverá cercas de las 6PM?", "remove allá" and "Dejará de llover el martes"
Owner, on "Ponte botas": "not sure about this one"
He was shown the whole set twice, the second time rewritten in the style of his edits. The first list is the texts that were still waiting. The second is Spanish he had approved before, changed to match. Both are in [Text in the app](COPY.md).
The Spanish now says "lloverá", not "va a llover". This replaces the rule from 2026-11-23 and the Spanish in D-002, D-003 and D-007.
The calendar titles stay short: "Leave for class before 8" and "Pack a coat for London". The calendar picture still waits for his pass.

## D-009 (2026-12-30): The calendar line above Outlook's week
Owner: "Change it"
He was asked whether to change "Here it stays dry from Tuesday, and warmest on Wednesday at 22°" to "It will stay dry here from Tuesday."
It no longer names the warmest day, like the other two screens. "Here" stays because the card above it is about London. The calendar picture still waits for his pass, and the line has no approved Spanish yet.

## D-008 (2026-12-30): The quiet week design in Outlook
Owner: "I pass it"
He passed the quiet week picture on the [Outlook screen](OUTLOOK_SCREEN.md) with the line "It will stay dry all week." The calendar picture and lines marked proposed still wait. This doesn't start any building.

## D-007 (2026-12-30): New words for the quiet week line
Owner: "not loving the nothing to prepare for line in english either"
Owner, picking from three options: "It will stay dry all week."
This replaces the line in D-006. The option he picked showed the Spanish "No va a llover en toda la semana." He turned down "You won't need an umbrella this week" and "No rain this week. Leave the umbrella at home".

## D-006 (2026-12-30): The quiet week line in Outlook
Owner: "Shorten it"
He was asked whether to shorten the line to "Nothing to prepare for. Dry all week", to match the line above the week on the main screen.
It no longer names the warmest day, because the week below shows it. The quiet week picture itself and the calendar line still wait for him.

## D-005 (2026-12-29): The light and dark Outlook design
Owner: "I pass it"
He passed the light and dark [Outlook screen](OUTLOOK_SCREEN.md) after seeing the updated picture. The quiet week and calendar pictures weren't part of the question, and lines marked proposed still wait. This doesn't start any building.

## D-004 (2026-12-29): A possible storm in Outlook's week
Owner: "Show the storm icon"
When the text says Friday may be stormy, Friday shows the storm icon in the week instead of rain. Its name and high stay in normal weight, because it isn't certain yet.

## D-003 (2026-12-29): The line above Outlook's week
Owner: "Write it down"
He was asked whether to record "Dry again from Tuesday. Friday may be stormy, but that could still change" as the new line.
The line no longer names the warmest day, because the week right below already shows it. The quiet week and calendar lines weren't part of the question.
For the Spanish he turned down "Desde el martes ya no va a llover" ("Change the wording") and picked "Deja de llover el martes. Puede haber tormenta el viernes, pero el pronóstico todavía puede cambiar." from three options.

## D-002 (2026-12-29): Outlook on a cool evening with no event
Owner: "when you have calendar access enabled with solstice it should be able to tell you"
Owner, asked whether to record "Take a jacket if you go out" for a cool evening with no event: "Write it down"
Outlook names a plan, like dinner, only when it's in the calendar. Otherwise the card says "Take a jacket if you go out", with the temperature under it.
Owner, asked about the Spanish "Lleva chamarra si vas a salir. Se va a sentir como 11° a las 10 PM": "Sounds right"

## D-001 (2026-12-29): Outlook's wording
Owner: "right now I like what outlook would say, at least according to the mockups"
He likes the wording on the Outlook mockups, listed in [Outlook screen](OUTLOOK_SCREEN.md#what-it-says). It is not a pass for the Outlook design, which stays pending.
