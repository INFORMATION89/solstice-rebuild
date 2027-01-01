# Design review against studies

Status: review by Claude, 2026-12-28, asked for by Marco. These are suggestions. A decision changes only when Marco says so, and then in the page that owns it.

It checks our main decisions against published studies and platform guidance. It isn't a test of Solstice with people. No one outside the project has tried these designs yet.

## Worth changing

| Our decision | What the evidence says | Suggestion | Marco's answer |
| --- | --- | --- | --- |
| Outlook's advice gives the action, the reason and the time, with no chance | In three experiments, advice alone didn't improve decisions. Advice with the chance beside it gave the best ones ([Joslyn and LeClerc, 2012](https://pubmed.ncbi.nlm.nih.gov/21875244/)). The task was salting roads, not umbrellas | Add the chance to rain advice: "80% chance, 2 to 7 PM" | Yes, on the card (Dec 28) |
| Only the selected page shows its name in the toolbar | Nielsen Norman Group says icon labels should always be visible, above all in navigation ([icon usability](https://www.nngroup.com/articles/icon-usability/)). Apple says to include tab labels ([tab bars](https://developer.apple.com/design/human-interface-guidelines/tab-bars)) | Show all three names, small, under the icons | No. He keeps his design (Dec 28) |
| The most important Forecast card moves to the top | Moving things makes people lose their place. Studies of menus and toolbars got better results from copying an item to the top and leaving the rest still ([Findlater and Gajos, 2009](https://kgajos.seas.harvard.edu/papers/AIMag09-AUIs.pdf)) | Keep it, but cards only change places when Forecast opens, never while someone is reading. An official warning can still come in at once | No. Cards can move any time (Dec 28) |
| One set of clothing temperatures for everyone | Clothing differed by gender and age among 563 tourists in Porto, and people switched to lighter clothes around 22° ([Lopes and others, 2024](https://pubmed.ncbi.nlm.nih.gov/?term=10.1007/s00484-024-02753-y)). Our numbers come from Japan | One question in Settings: do you feel the cold more, less or about the same? | Study more places and climates first, then adjust (Dec 28). Done: [the results](RECOMMENDATIONS.md#what-a-wider-study-changed-2026-12-28) don't support this setting |
| Moving a place needs a drag. Move up and Move down are only for TalkBack | The web's accessibility rules ask for a way to do it without dragging, for people who can't drag ([WCAG 2.5.7](https://www.w3.org/WAI/WCAG22/Understanding/dragging-movements.html)). They're written for the web, and the need is the same here | Offer Move up, Move down and Remove to everyone. Where they go needs a design | Yes, on Places (Jan 1): [Edit places](PLACES_AND_SEARCH.md#editing-places). Forecast is still open |

## Keep, with care

| Our decision | What the evidence says | What to watch |
| --- | --- | --- |
| Feels-like is the big number | In United States focus groups with 121 people, "feels like" was clearer than "heat index" or "apparent temperature". Some wanted the real temperature first: "don't hide the real temp" ([Olson, 2026](https://library.oarcloud.noaa.gov/noaa_documents.lib/NWS/Improving_Public_Understanding_of_Heat_Terminology.pdf)) | "Actual 20°C" always stays under it. Since Dec 29 the hours, the week and the high and low are feels-like too, so that row is the only actual temperature on the page |
| Black pages in dark mode | People read dark text on white better, and the gap grows as text gets smaller ([Piepenbrock and others, 2014](https://pubmed.ncbi.nlm.nih.gov/25141597/)). At a glance, light text on dark was slowest to read in a dark room ([Dobres and others, 2017](https://pubmed.ncbi.nlm.nih.gov/28166901/)). Some people with cataracts read better in dark mode ([NN/g](https://www.nngroup.com/articles/dark-mode/)) | Follow the phone's setting. On black, don't fade the smallest text |
| A thin big number | Apple advises against light weights, above all in small text ([typography](https://developer.apple.com/design/human-interface-guidelines/typography)) | Fine at 114 sp. Nothing small goes below regular weight |
| Rain as a percentage | Only 43% of students in one test understood what a chance of rain does and doesn't say. Adding the chance of no rain cut mistakes ([University of Washington, 2009](https://www.washington.edu/news/2009/04/14/peoples-misperceptions-cloud-their-understanding-of-rainy-weather-forecasts)) | The rain sheet explains it in one line, such as "80% chance of rain, 20% chance it stays dry" (proposed) |
| Sunscreen from UV 3 | The WHO recommends protection from 3 ([UV index](https://www.who.int/news-room/questions-and-answers/item/radiation-the-ultraviolet-(uv)-index)) | Nothing |

**For UV, which is still pending:** a review of 31 studies found that many people know the index and far fewer understand or use it ([Heckman and others, 2019](https://pubmed.ncbi.nlm.nih.gov/30844501/)). When we design it, what to do should come before the number.

## No evidence found

These stay a matter of taste and testing: Home above the current location while travelling, the line between Outlook's cards, tilt while moving a card, the clock with real hands, and going back to the top of Places. The best check is watching a few people use them.

## How it was checked

The European clothing survey was analyzed from its own data. The studies in PubMed were read as abstracts, and the two papers in part. Platform guidance was read on its own page.
