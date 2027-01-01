# Weather data, privacy and sync

## Weather data

Meridian is the intended engine. Until it qualifies, Solstice runs on deterministic fixtures behind an app-owned weather boundary, so app work never waits on Meridian.

**The boundary carries:** stable place identity, coordinates only as needed, time zone, issue, valid and expiry times, units, explicit missing values, source and attribution, freshness, and uncertainty only when supplied. Current, hourly and daily forecasts, place search and alerts all pass through it, along with empty, stale, partial, offline and failure states.

**Rules:**

- Never show missing or stale data as current, unknown precipitation as zero, expired alerts as current or fixtures as live.
- Every result shows where it comes from and how fresh it is. What the app says about sources comes from that data, never from guesses.
- Required credits appear wherever a source's data appears.
- Each source's coverage and terms are read in full before it is used. Provider keys belong to the person and stay on the phone, never in the repository or the build.
- Test sources offline with recorded or fixture responses.
- Solstice calls no weather provider directly. All weather comes through Meridian, and 1.0 waits for it (2026-12-21).

- **Sources are Automatic only** (2026-11-24, confirmed 2026-12-21). There is no per-feature source pick. Meridian chooses and blends sources (Meridian's own rule since 2026-11-28: sources come only from Meridian, with no app plug-ins in its first version). Solstice shows which sources were used and their credits in each card's sheet.

**Before Meridian goes live (roadmap R4):** an exact Android artifact and public API, a sample and physical-device evidence, cancellation and error mapping, offline last-known weather, storage, deletion and backup behavior, coverage, provider terms and notices. As of 2026-12-31 Meridian has a tag, `v0.1.0-alpha.2`, with an Android package in a draft release. [Slice 05](SLICE_05.md) says what it covers.

## Privacy rules

- Don't claim that no personal data is processed, that everything stays on the device or that providers don't keep requests unless complete, current evidence supports that exact claim.
- Keep these apart: device location, IP-derived location, search and reverse-geocoding requests, weather requests, update checks, local sharing with other apps and exported logs. Local sharing is not telemetry.
- A provider gets only the fields its feature needs, plus ordinary network metadata. Document the endpoint, payload, purpose, recipient, provider policy and known retention before saying anything more specific in public.
- No analytics, tracking, ads, social features or new data recipients without Marco's approval and a written privacy review.
- **Calendar addresses (2026-12-28):** Marco approved sending an event's place text to the phone's own address service, Google's on most phones, once the person turns the calendar on. The written review comes before it's built. See [Finding the address](RECOMMENDATIONS.md#finding-the-address).
- Permissions and exported Android components are disclosure boundaries. Their prompts and labels describe exactly what they expose.
- Keep the public privacy notice in step with every change to a data flow, provider, permission, build variant or sharing feature.
- Lessons from the old app's audit (2026-11-27): Android Auto Backup copies preferences and databases by default unless backup rules say otherwise, deleting a place doesn't clear separate location preferences or the HTTP cache, and a 50 MiB HTTP cache keeps responses. Decide each of these on purpose in the rebuild.

### Open-Meteo, reviewed 2026-12-31

Marco approved this recipient for [Slice 05](SLICE_05.md). The facts come from Meridian `v0.1.0-alpha.2`'s code and [Open-Meteo's terms and privacy page](https://open-meteo.com/en/terms), read that day.

| | |
| --- | --- |
| Why | The forecast for the place that is open or being previewed, and for each saved place's card on Places |
| Where it goes | `api.open-meteo.com`, over HTTPS, straight from the phone. OpenMeteo GmbH, under Swiss law |
| What is sent | The place's coordinates, rounded to two decimals (about 1 km), and which weather values are wanted. No name, account or identifier |
| What it also sees | The phone's internet address, as with any website. Its page says it may collect addresses for maintenance and misuse |
| When | When a place opens or the app comes back, and while it stays open. While Places is on screen, also for every saved place, without opening them, at most two a minute and 21 an hour. After an answer, not again for 15 minutes for that place. After a failure it may ask again sooner, up to about three times a minute |
| Kept by Open-Meteo | Server logs that can include coordinates, for troubleshooting. Its page says it deletes them after 90 days and doesn't share them |
| Kept on the phone | The last forecast, 7 days at most, and each day's high and low for 30 days. Neither goes into phone backups. Removing a place doesn't delete them: they go when that time is up |
| Connection check | After a refresh fails or gives saved data, the app asks Android whether the phone has a connection, to say "You're offline" (D-048). Nothing about it is kept or sent |
| Terms | Free for non-commercial use, under 10,000 calls a day. Apps with subscriptions or ads don't count as non-commercial. Donations are fine |
| Credit | A link next to the data and a link to the CC BY 4.0 license |

### Open-Meteo's place search, reviewed 2026-12-31

Marco approved this for [Slice 06](SLICE_06.md) (D-054). The facts come from Meridian `v0.1.0-alpha.2`'s code. Open-Meteo's terms above cover it too.

| | |
| --- | --- |
| Why | Finding a place that isn't in the city list on the phone, such as a small town |
| Where it goes | `geocoding-api.open-meteo.com`, over HTTPS, straight from the phone |
| What is sent | The text typed in search and the app's language. No location, name, account or identifier |
| When | Only when the list has no match, from three letters on and after a pause of one second. At most two questions a minute, and one that fails may be sent again by Meridian |
| Kept on the phone | The typed text is never written to disk. Answers stay in memory until the app closes. A place that is opened stays in Recent, and its name and position stay about 30 days with its daily highs and lows |

Put both tables in the public privacy notice before release. Never say that nothing leaves the phone.

## Data contribution and transparency (2026-11-25)

The same principles apply to Solstice and Meridian, with separate consent for each.

- Contributing data is **off by default**. Onboarding may invite the person to opt in. Declining or skipping changes nothing in core weather, and the choice can be changed later.
- Solstice consent never implies Meridian consent, and a host app never turns on Meridian contribution silently.
- Don't show an opt-in for a service that doesn't exist yet.
- **What people can inspect:** a readable summary of data categories, purposes, recipients and destinations, plus a technical history of each transmission with its date, destination and content. Examples follow the real payload and are marked as samples.
- Prefer processing and learning on the device. Minimize data before sending. No identifiers or precise location unless a separately consented feature needs them.
- Offer a way to withdraw, and say what deletion can and cannot guarantee for data already sent.
- Never call data anonymous just because direct identifiers were removed. Tell anonymous, pseudonymous and aggregated apart, and back any anonymity claim technically.
- Document retention, access, processing and server handling before any collection service runs, and get legal and privacy review first.

## Personal data categories

Keep separate: explicit preferences, derived personalization (such as learned routines), Meridian's local learning records, and optional public weather contribution. Linking a sync provider never turns on telemetry or contribution.

## Sync through PSC (optional)

- Default to local preferences with no account, provider calls or sync setup.
- If approved (roadmap R5), start with a minimal versioned payload of explicitly chosen recommendation preferences. Saved places, derived personalization, forecasts and Meridian learning each need their own decision.
- Never include precise location or history, logs, raw observations, credentials or device identifiers in the first payload.
- Sync consent stays separate from weather-data contribution.
- Solstice owns field meaning, migrations and which records may leave the device. PSC owns provider access and sync mechanics.
- A disconnected, paused or failed provider leaves the app fully usable. Marco can defer PSC without blocking launch.
- As of 2026-12-04 PSC had an Android AAR from its PR #52 but no published release and no approved Solstice schema.
