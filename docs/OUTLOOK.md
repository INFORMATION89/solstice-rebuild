# Outlook

Outlook replaces "This week" (2026-11-23). Marco confirmed the 2026-11-25 direction as written on 2026-12-21: Outlook is a readable, forward-looking weather timeline that helps people understand what's coming and prepare at useful moments. It complements Forecast and doesn't repeat it.

## Layout

A vertical sequence of cards joined by a line. The line shows continuity and that more follows below. How it looks is settled in [Outlook screen](OUTLOOK_SCREEN.md): advice on the line, then the week.

## Order of information

1. **The days ahead:** a card for each day that needs something, plain text for the weather in between, and the week's temperatures at the end (Marco, 2026-12-27).
2. **Relevant developments**, significant and everyday, ranked by importance: storms, heavy precipitation, extreme heat, snow, temperature changes, clearing skies, wind changes.

**Outlook only names hours when something is happening** (Marco, 2026-12-30), like "Heavy rain from 2 to 7 PM". It has no row of hours. Forecast shows the numbers for now, and [its hours card](FORECAST.md#sheets-2026-11-22-refined-2026-11-23) opens the later hours.

Cards and the text between them each add something different. Never repeat a fact across them to fill the timeline. On a quiet week, show the week and don't invent events.

The earlier Nov 23 ideas (Up next, Best time to be outside, a 10-day list with picks only in the first five days, Changes ahead, Evenings for the sky, activity planning) are research material for which cards the timeline can hold. They are not separate sections.

## Context and recommendations

How advice is chosen, ordered and timed is in [Recommendations](RECOMMENDATIONS.md), and the plan for building it in [Slice 09](SLICE_09.md). Marco decided on 2026-12-27 that Outlook leads with what to do and the weather data comes second, and that advice comes both in advance and right before.

- Outlook may explain what a change means when that helps someone decide.
- Recommendations show up at useful preparation moments, not all the time.
- Simple advice sits inside the relevant weather card. Advice that needs more attention gets its own card.
- Important weather events can be highlighted whenever the forecast calls for it. They don't wait for a preparation window.
- When several recommendations apply, show the most relevant and combine compatible actions.
- Wording leads with the action, then the reason and the time: "Lleva paraguas: se espera lluvia entre las 16:00 y las 18:00".
- Every answer shows how sure it is when Meridian supplies confidence ("models agree", "could change"). Never invent confidence.

## Adaptive daily preparation

The preparation system adapts to the person's real routine instead of assuming a daytime office schedule. Marco chose full adaptive learning.

**Preferences.** Onboarding may ask optional questions such as "At what time does your day start?" and "When do you usually leave home?". The departure answer may be a time or a range; pick the input through user research. Skipping them changes nothing in core weather. The person can set a preferred preparation range, and it stays theirs to change.

**Learning.**

- Learn separate routines per weekday, including weekends, rotating schedules and night shifts.
- Signals may include meaningful app opens and weather checks, the time of day, whether the person is looking at tomorrow, and the optional schedule.
- Not every launch starts the day. A 3:00 AM check doesn't move a chosen 6:00 AM start earlier. Tell overnight use apart from the start of the active day.
- Solstice may prepare tomorrow's clothing or preparation advice ahead of the usual departure. Eight hours ahead is an example to evaluate, not a rule. Advice sits at its place in the timeline even when it can be read earlier.

**Control.**

- Adjust preparation windows gradually from observed behavior and forecast relevance.
- Support night workers, rotating and remote schedules, irregular routines and days without a pattern. Don't invent a routine without enough evidence.
- Occasionally explain what was learned and how it changes the advice.
- The person can inspect and correct learned routines, keep their original preferences, switch learning off and go back to manual times.
- Learning is local. It never needs telemetry or a network service.

## First version for 1.0 (2026-12-21)

- **Span:** Forecast covers the next 6 hours, with 48 a tap away. Outlook covers what needs preparing from tonight on, and runs 10 days (Marco, 2026-12-30).
- **Event cards:** storms, heavy rain, heat, cold snaps, big temperature changes and clearing skies. Wind changes wait.
- **Advice:** what to take, what to wear and when to go (2026-12-27), placed at the person's preparation time.
- **Routine learning:** onboarding may ask when the day starts. Solstice then learns a start time for each weekday from morning weather checks. Settings › Outlook shows what it learned and lets the person correct, pause or reset it.
- **Calendar:** advice uses the phone's calendar in 1.0 (Marco, 2026-12-27), see [Calendar weather](#calendar-weather).
- **Later:** evenings for the sky, activity planning.

## Calendar weather

Decided direction (2026-11-26, placed in Outlook on 2026-12-17): optional, read-only weather for calendar events. A qualifying event appears in **Outlook** with weather for its physical location and scheduled time. An afternoon event in London can show expected rain during the event even when Forecast is set to Tijuana.

- Ask for `READ_CALENDAR` only after the person turns calendar weather on. Explain that Android grants broad read access and that Solstice filters by calendar and date itself.
- Use the phone's [Calendar Provider](https://developer.android.com/identity/providers/calendar-provider) only. No writes, email, account login, Microsoft Graph, Outlook SDK, OAuth or remote calendar connection. Outlook events appear only if they sync into Android's calendar.
- Use the event's own location field. Only a confidently resolved physical place qualifies. Never guess from the title, organizer, current location or a meeting link. Match the event interval in its own time zone.
- Turning it off, denying or revoking access leaves the rest of Solstice working. Calendar consent never turns on alerts, location tracking, telemetry, contribution or sync.
- Proposal: read upcoming occurrences through `CalendarContract.Instances` in a bounded window, with only times, all-day status, zone and location (title only if displayed). Exclude descriptions, attendees, attachments and reminders. Send the place text only to the [phone's address lookup](RECOMMENDATIONS.md#finding-the-address) (Marco, 2026-12-28), and only the resolved location to the weather source. Keep titles and calendar IDs private.
- Timing: in 1.0 (Marco, 2026-12-27). It replaces the old release plan, which had it as a 1.1 candidate. How advice uses it is in [Recommendations](RECOMMENDATIONS.md#the-calendar).

## Open

[Slice 09](SLICE_09.md#outlooks-open-points) answers these, approved by Marco on 2027-01-01 ([D-062](DECISIONS.md)). Where the list below differs, the slice wins.

- Single time or time range for the onboarding question, chosen through user research.
- Learning signals, confidence thresholds, minimum samples, adaptation speed and guards against accidental or unusual opens.
- Routines that cross midnight.
- Lead time for clothing advice and how it changes with forecast confidence and routine.
- How people inspect, edit, reset or pause learned routines.
- How "relevant" and "meaningful change" are judged against local conditions, plus ties, missing UV or air quality, and late forecast reversals. Test a steady week, a clear weekend winner, equally poor days and a late reversal.
- Calendar: placement and priority among timeline cards, whether events without a resolved place appear, which calendars count, retention, lock-screen redaction, and the tests for denial, revocation, recurring events, all-day dates, daylight saving, travel and offline.

Solstice owns ranking, advice and copy. Meridian supplies the weather evidence. Never manufacture certainty, treat missing readings as safe or promise an hourly window beyond reliable coverage.
