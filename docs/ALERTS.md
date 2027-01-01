# Alerts and proactive information

Solstice reaches out when something matters and then gets out of the way (see [What Solstice is for](PRODUCT.md)). Alerts work the Gradient Weather way (2026-11-22): the person chooses what to watch, each with its own threshold.

## Rules (2026-11-22)

- Alerts are opt-in watches, except official warnings, which show in the app regardless.
- Cooldowns mean the same thing never notifies twice.
- The rain countdown ends by itself when the rain starts or the chance passes.
- Because the person switches the countdown on, it qualifies as an Android Live Update under Google's rules, with a Stop button. Older Android versions get an ongoing notification with the same text.
- Official warnings open in full inside Solstice, colored by severity, using the agency's own title.
- Quiet hours follow the phone's Do Not Disturb, except extreme official warnings.
- Every notification opens the matching card's sheet.
- Notification permission is asked when the person first turns an alert on, never at launch.
- Alerts use the shared [rain rule](FORECAST.md#the-rain-rule-2026-11-22).

## First set (approved 2026-11-24)

| Alert | Default | Person sets | Ends or repeats |
| --- | --- | --- | --- |
| Precipitation soon, with a live countdown. After 1.0 (Marco, 2026-12-31) | Off | Heads-up 10, **15** or 20 minutes before; which places | Ends when it starts or the chance passes. Once per rain spell, then 3 hours quiet |
| Official warnings | **On**, severe and above | Minimum level: all, moderate, severe, extreme | Once per warning; again only when updated or upgraded |
| Tomorrow, in the evening | Off | Time (default 8:00 PM) | Once a day; skipped when nothing is worth saying |
| Very high UV | Off | Level (default 8, WHO "very high") | Once a day, in the morning before it gets there |
| Frost tonight | Off | Temperature (default 2°) | Once a night |

**Later**, each once its data exists: pollen per allergen, air quality dropping, rapid pressure changes, what to wear.

## Where people switch them on

- In the card's own sheet: the rain sheet has the countdown switch, the UV sheet the UV alert.
- All together in Settings › Notifications.
- For the other alerts, the first time someone opens a card that has an alert, a one-line hint under its title.
- In onboarding, once the countdown exists (after 1.0), the rain countdown only, as a small sheet after the forecast loads (2026-11-24, confirmed 2026-12-21). See [Settings and onboarding](SETTINGS_AND_ONBOARDING.md#onboarding).

## How it runs

Solstice owns scheduling. The phone's scheduled refresh checks minute data more often only while a rain alert is armed and rain is possible in the next 2 hours. Otherwise the normal schedule applies. Widgets and background work respect Android's refresh limits (2026-11-25).

## Coverage (2026-12-21)

Official warnings come through Meridian. For 1.0: all of Mexico from SMN (rain alerts only, as SMN publishes today) and the United States from the National Weather Service, which Meridian has since `v0.1.0-alpha.2`. Elsewhere, Solstice says official warnings aren't available for that place yet instead of showing nothing. The plan for showing them in the app is [Slice 10](SLICE_10.md), approved on 2027-01-01 and not built.

## Open

- Android Live Update eligibility on the exact target SDK, the fallback on older versions and notification channels.
- Battery cost of armed rain checks, measured on a device.
- Calendar-based reminders are not alerts. See [Outlook](OUTLOOK.md#calendar-weather).

Solstice must never present itself as a dependable emergency alert service without verified coverage. If warning delivery is limited for a place, say so.
