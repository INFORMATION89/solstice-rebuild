# Solstice product decisions and research

17 December 2026 · OpenAI GPT-6 (Codex) · Copyright 2026 Marco García

**Decided** records the owner's direction. **Proposal** means a candidate worth testing. **Open** identifies choices still requiring design or evidence. None schedules development. [Rebuild rules](../AGENTS.md), the [active plan](PLAN.md) and each approved slice govern scope. [Slice 01](SLICE_01.md) excludes Outlook, calendar permissions, live weather and alerts.

This consolidates the [original plan][plan], its [decision history][history], the [proposal record][proposals] and the [former release plan][release]. Later owner clarifications on 17 December govern the supplied screenshots. They document visual intent and interactions. Rebuild sizing, spacing, radii and adaptive behavior independently. Preserve the clean-room boundary. The owner supplied the daylight capture for documentation only. Keep legacy code, artwork and screenshots out of the app.

## Outlook

**Decided on 23 November.** Replace This Week with a proactive planning page. Help someone decide when to go out and what to prepare for while retaining access to the individual days. Keep a dedicated Outlook section in Settings. Forecast answers the immediate question about today or tonight. Outlook compares the days ahead.

The [original plan's open question][plan] overlaps a specific dated decision in [PROPOSALS §1][proposals] and the matching requirements in [RELEASE_PLAN §3.3][release]. Carry forward the agreed sequence and horizon. Leave exact answers, ranking, wording and layout open.

| Sequence | Decided purpose | Research examples and proposals |
| --- | --- | --- |
| First · Up next | Prioritize notable weather in the coming days. | Show up to three items, ranked by impact. Highlight the first wet afternoon or coldest morning. Use a short quiet-week line when nothing stands out. |
| First · Best time to be outside | Identify favorable outdoor periods. | Compare morning, afternoon and evening using temperature, precipitation, wind, UV and air quality. Favor one weekend day only with a meaningful advantage. Explain the choice and link to the day. |
| First · Day list | Keep daily forecasts for up to ten days when supported. Limit specific picks to roughly the first five. | Emphasize trends farther out. Show uncertainty where the data supports it. |
| Then · Changes ahead | Give significant shifts their own treatment. | Cold fronts, unusually large temperature changes, onset or end of a wet spell. A short change summary can already appear in Up next. |
| Later · Evenings for the sky | Help plan sky viewing. | Combine evening cloud cover, darkness and moon phase. |

**Research.** The [Acme Weather reference](https://acmeweather.com/app) informed proactive guidance and uncertainty. The [legacy canvas notes][canvas] distinguish the existing weekly summary, the Seoul reference and attribution ideas. These images do not prescribe a layout. Activity planning for a run, laundry, a picnic or photography remains a proposal. So do warmer/cooler comfort preferences, configurable horizons and converting individual picks to optional alerts.

**Open design and evaluation.** Define meaningful changes relative to local conditions, comfort ranges, weights, minimum coverage, ties, overnight periods, confidence language and handling of conflicting signals. Test a steady week, a clear weekend winner, equally poor days, a late forecast reversal and missing UV or air quality. Solstice owns ranking, advice and copy. Meridian supplies weather evidence. Never manufacture certainty, infer safety from missing readings or promise an hourly window beyond reliable coverage.

## Calendar weather

**Decided direction.** Optional, read-only Android calendar weather. The owner clarified on 17 December that a qualifying event belongs in **Solstice Outlook**, with proactive information for its physical location and scheduled time. For example, an afternoon event in London could surface expected rain during the event even when the selected Forecast is Tijuana. This example does not approve copy, a layout, background monitoring or notifications.

**Evidence and timing.** The [merged legacy release plan][release] placed this after 1.0, with 1.1 a candidate. The [closed, unmerged PR #18][calendar] records the November 26 decision and detailed proposal. The merged text confirms the provider boundary. The placement in Solstice Outlook comes from the latest owner clarification. No rebuild version is committed. Only events exposed by Android’s native provider are in scope. No provider-specific support is planned.

- Ask for [READ_CALENDAR](https://developer.android.com/reference/android/Manifest.permission#READ_CALENDAR) only after the person enables calendar weather. Explain that Android grants broad calendar read access. Filtering by calendar or date is Solstice's responsibility. No writes, email access, provider account login, Microsoft Graph, Outlook SDK, OAuth or remote calendar connection.
- Use the phone's [Calendar Provider](https://developer.android.com/identity/providers/calendar-provider). Ordinary Outlook must work without any calendar data.
- Use the event's own location field. Only a confidently resolved physical place qualifies. Never guess from the title, organizer, current location or a virtual meeting link. Missing, ambiguous or unresolved locations get no event weather. Match the event interval in its correct time zone. A resolvable venue alone cannot supply a forecast outside available coverage.
- Turning the feature off, denying access or revoking permission must leave the rest of Solstice working. Calendar consent does not enable push alerts, location tracking, telemetry, public contributions or PSC sync.

**Proposal from PR #18.** Read upcoming visible occurrences through [CalendarContract.Instances](https://developer.android.com/reference/android/provider/CalendarContract.Instances) within a bounded forecast window. Minimize fields to times, all-day status, zone and location, with title only if needed for display. Exclude descriptions, attendees, attachments and reminders. Handle recurring instances separately and preserve the intended calendar date for all-day events. Send only the necessary resolved location to the weather source. Keep titles and calendar identifiers private.

**Open before implementation.** Decide event placement and priority relative to Up next, whether to show unresolved events without weather, which calendars to include, how to confirm ambiguous venues, and whether to surface changes or preparation advice. Review on-device versus external geocoding, address disclosure and consent, retention, deletion and lock-screen redaction. No external address lookup is authorized here. Verify denial, revocation, sync unavailable, edits, exceptions, cancellation, deletion, travel, daylight saving, all-day dates, stale weather and offline behavior. Separate in-app guidance from any later notification proposal.

## Forecast and place windows

**[Original Solstice daylight background](references/forecast-daylight.jpg)** · Owner-supplied reference for atmosphere only. The notification bar and location were cropped for privacy. Use Material 3 Expressive and the rebuild’s design tokens for sizing and margins. Notice the cool blue along the left edge, the broad warm light toward the upper right, the soft overlap of cream and blue, and the fine grain. Recreate that depth with the [Wada sky roles](SKY_PALETTES.md) and the solar lighting rules below.

Rebuild layout, margins, spacing, typography and shapes using Material 3 Expressive guidance, Solstice tokens, Google Sans Flex and Material Symbols. Do not sample dimensions or colors from the image. Its actual-temperature-first hierarchy and old cards do not override the decisions below.

**Owner review · 17 December 2026.** The following decisions supersede the earlier temperature hierarchy and static atmosphere direction for future Forecast work. The existing offline slice keeps its static fixtures until separately authorized.

- **Location.** For the actual current location, show the neighborhood first and city below when available. Reserve the location indicator for that context. Lead with the city for manually selected cities. Omit redundant secondary names.
- **Temperature.** Make feels-like the large primary reading and label it explicitly. Keep actual temperature and condition readily visible together below it. Directly below that row, show the daily high (↑) followed by the daily low (↓) on their own centered line in the hero, before the sun/moon path. If feels-like is unavailable, promote and clearly label actual temperature.
- **Sun and moon.** Keep the separate low bell curve that flattens into the horizon, soft gradient below, elapsed highlight and time-positioned marker. Label sunrise to sunset by day and sunset to sunrise by night. Center information adapts to context, such as UV, the next solar transition or moon phase and illumination. Open the corresponding detail sheet on tap.
- **Living sky.** Preserve overlapping Wada-derived color fields, fine grain and subtle movement. The light itself represents the sun. Use the selected place’s real solar elevation, sunrise, solar noon and sunset to guide its height, intensity and warmth. Keep a consistent left-to-right screen trajectory synchronized with the path. Avoid a second sun disc. Provide a static reduced-motion presentation and evaluate battery cost.
- **Forecast scrolling.** Use subtle parallax so the atmospheric background moves more slowly than the content. Keep the toolbar floating above the scrolling content with progressive haze behind it. With reduced motion, keep the background stationary. Leave the amount of movement and haze open for readability and scrolling performance checks on representative devices. This future direction does not expand Slice 01.
- **Weather response (B).** Diffuse the light under cloud cover, cool and soften the sky for rain, reduce background depth in fog, deepen storm colors and reveal subtle stars on clear nights. Preserve foreground contrast. Animated precipitation, drifting cloud objects and lightning are outside this direction.

**Open design.** Establish consistent responsive spacing, sizing, typography and shape tokens from layout needs. Validate against long names, large fonts and short windows. Exact lighting blends, timing, fallbacks for unusual daylight cycles and card designs remain open.

**Decided · Adaptive Forecast summary.** Give every weather card a descriptive heading. Show a short standalone summary below the sun/moon path and before the cards only when it adds a particularly useful takeaway or connects multiple conditions. Avoid repeating facts already visible in the cards. Otherwise go straight to the cards without reserving space for a summary.

**Forecast content.** Preserve high/low and the six-hour anchor. Explain apparent temperature when evidence permits. Keep source, freshness and offline status honest. A sample snapshot cannot claim a live update.

**Owner references, 17 December.** The Azcona screen shows a light numeral, secondary locality, condition above feels-like, a separate low curve with elapsed progress, endpoint times and a central note. London shows the night counterpart from sunset to sunrise, a phase marker and illumination, plus a trailing close control. The top line combines Visiting, local time and the signed offset from the phone. Preserve fractional offsets. Use one place-time presentation across windows, search and saved places. The exact type scale, path geometry, rendering and weather cards remain open.

- **Places.** The long-term home defaults to current location with permission, otherwise a chosen home. A fixed home is supported in the plan. Travel temporarily shows the current place, retains Home at the top with its time and restores it on return. Keep a plain reorderable saved list without stars. Automatic switching remains outside Slice 01.
- **Search.** Preserve bottom entry, keyboard handoff, clear, disambiguation, Back and restoration. The capture shows recents, Clear, local clocks and offsets above the field. Recents retention and suggestions require separate decisions. Mark only unsaved previews Visiting. Show local time when different even for saved places. Cancel returns to search, Add saves once without replacing Home. Reconcile the historical window Pin accessory with the approved preview actions before designing that window.
- **Sun and moon.** Both belong in the hero with their own entry points. Sun detail includes daylight, rise/set and UV. Keep the interactive moon date dial. The references show a fixed center marker, Today and changing illumination. Evaluate the moon renderer independently. Phase presentation, information grouping, moon sheet layout and exact transition remain open. No legacy texture or renderer is cleared.

## Weather cards and summaries

**Decided behavior.** Optional cards can be reordered and switched off or shown according to relevance. Default order starts with official warnings, precipitation and hourly, then personal order. Promote important cards temporarily by default and restore their position afterward. Promotion can be disabled. Simultaneous priority runs from warnings through precipitation, wind, UV and air quality. Omit unavailable metrics without implying normal conditions.

| Original catalog | Default and initial promotion rule |
| --- | --- |
| Official warnings | Always show active warnings with issuer, severity and validity. The in-app warning is independent of notification consent. |
| Rain and snow | When relevant within two hours. Give timing, probability and amount only at supported precision. |
| Hourly | Always the six-hour anchor with temperature and condition. No automatic promotion. |
| UV, air quality, wind | Relevant by default at UV 6+, air quality worse than good or gusts of at least 50 km/h respectively. |
| Feels-like detail, humidity, pressure, visibility, pollen | Optional, initially off. Original triggers are a 4°C difference or 35°C apparent temperature, 20°C dew point, 3 hPa change over three hours, visibility below 1 km or high pollen. The prominent hero reading stays. |
| What to wear | Always present when supported. Address today, then tomorrow morning after the evening switch. Consider layers, footwear, rain and sun protection. |

These are tunable product thresholds from the [catalog][plan]. Share the rain rule across cards, watches and countdowns. Hourly requires both 40% probability and 0.2 mm or more. Minute data requires at least 0.1 mm/h for two consecutive steps. Include snow and limit the same rain to one alert per three hours. Share UV guidance with clothing advice. At UV 8+, pair red emphasis with words or an icon. The UV card opens sun detail with UV first.

**Decided interaction.** One sheet per card, medium first for the answer and timeline, expandable for details, explanation and attribution. Support drag, scroll, grabber tap and TalkBack resizing, swipe down and trailing Close. Avoid nested sheets. Apply immediate settings without Done. Maps stay full screen. Whole places use windows. The [per-card contents][proposals] remain proposals. The old rain graphs, controls, card dimensions and moon text boxes are examples only.

**Writing.** Follow the [writing research][writing]. Use plain future tense and descriptive headings. Answer one question with the most useful one or two facts. Give warnings and precipitation timing priority, then meaningful highs or extremes. Around 6 PM, adjustable, shift to tonight and tomorrow. Use rain or snow when known and precipitation when either is possible. Respect system units, clock and language preferences. Review final copy with the owner.

## Shared design and remaining research

- **Identity.** Material You with sky-blue fallback, [Wada atmospheric roles](SKY_PALETTES.md), Google Sans Flex with named hero styles and Material Symbols Rounded at weight 500. Reserve fill for selected states. Outlined and Sharp are planned choices. Use static condition symbols with moon phases treated separately. The Forecast review above sets the atmospheric direction. Test contrast over each actual sky.
- **Surfaces.** The historical toolbar, controls and sheets use a 40% high-container tint over glass. Preserve legibility with appropriate backing or fallback. Cards use a thicker material. [Material comparisons][material] are proposals. Opacity, blur, spacing, corner shapes and adaptive sizing require real-screen review. Keep physical feedback in motion and touch rather than decorative postcards.
- **Shell.** One navigation pill and a contextual accessory. Preserve Search and the recognizable pop-out interaction, progressive page blur, interruption and reversal. Close at the trailing edge by default, mirrored in RTL, with alternative placement planned. General detail grabbers resize sheets. Reconcile the earlier passive search and moon handles separately. Provide 48 dp targets, accessible gesture alternatives, reduced motion, large text, edge-to-edge safe areas and responsive layouts. See [behavior evidence][behavior] and [phone checks][phone]. No lab or shared motion framework.
- **Messages.** Use a semantic icon and up to two lines with the action below if needed. Respect accessibility timeouts and keep actionable messages available with TalkBack. Queue and merge versus stacking is open.
- **Alerts.** User-chosen watches, cooldowns, dismissible countdowns and full official warning details are the direction. Gradient Weather informed the countdown research. The [proposed alert set][proposals] includes precipitation, frost, UV, an evening brief, pollen, air quality, pressure and clothing. Exact defaults, timing, permission flow, Android Live Update eligibility, fallback, channels and wording remain open.
- **Settings and data.** Preserve a separate Outlook section and advanced placement for technical controls. The nine-section navigation, onboarding and settings search are proposals. Legacy regional sources were to be built in and offered only where relevant. Production requires Meridian qualification, coverage, terms and attribution review. Keep local recommendations, weather learning, optional PSC preferences and any public contribution separate. See [integration research][integration]. No account requirement, ads or default telemetry.
- **Later decisions.** Widgets remain a direction. Wear OS, activity planning, distribution, icon artwork, licensing, wider device targets and release milestones require separate scope. Keep [historical research](PRODUCT_DEVELOPMENT_AUDIT.md) for context. The current rebuild removes the historical lab and framework plans.

[plan]: https://github.com/INFORMATION89/Solstice/blob/9b20e5d7577b79b093b1e15b09980989a9801c40/docs/PLAN.md
[history]: https://github.com/INFORMATION89/Solstice/blob/9b20e5d7577b79b093b1e15b09980989a9801c40/docs/LOG.md#L1421-L1447
[proposals]: https://github.com/INFORMATION89/Solstice/blob/9b20e5d7577b79b093b1e15b09980989a9801c40/docs/PROPOSALS.md
[release]: https://github.com/INFORMATION89/Solstice/blob/9b20e5d7577b79b093b1e15b09980989a9801c40/docs/RELEASE_PLAN.md
[calendar]: https://github.com/INFORMATION89/Solstice/pull/18/files
[canvas]: https://github.com/INFORMATION89/Solstice/blob/9b20e5d7577b79b093b1e15b09980989a9801c40/docs/research/CANVAS_COMMENTS.md
[writing]: https://github.com/INFORMATION89/Solstice/blob/9b20e5d7577b79b093b1e15b09980989a9801c40/docs/WRITING.md
[material]: https://github.com/INFORMATION89/Solstice/blob/9b20e5d7577b79b093b1e15b09980989a9801c40/docs/research/CARD_MATERIAL.md
[behavior]: https://github.com/INFORMATION89/Solstice/blob/9b20e5d7577b79b093b1e15b09980989a9801c40/docs/BEHAVIOR_CATALOG.md
[phone]: https://github.com/INFORMATION89/Solstice/blob/9b20e5d7577b79b093b1e15b09980989a9801c40/docs/research/PHONE_PASS.md
[integration]: https://github.com/INFORMATION89/Solstice/blob/9b20e5d7577b79b093b1e15b09980989a9801c40/docs/INTEGRATIONS.md
