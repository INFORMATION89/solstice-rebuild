# What Solstice is for

Every screen, card, setting and sentence in Solstice has to pass the checks on this page. Put the answers in the proposal before you ask the owner to approve a visible change.

## The product's opinion

In Marco's words (2026-11-21):

> Solstice should be the most useful weather app imaginable. The priority of its design is to inform the user without inundating them with endless information and data. The data Solstice provides should be actionable, productive, and relevant to what an average person needs to know about the weather to prepare them for daily life. Part of this objective implies the use of proactive information channels, such as live activities, daily briefs and clothing recommendations, while also being a joy to use. Live updates are chosen because they get out of the way: they appear prominently and eventually disappear, without inundating the user with notifications that get buried in the notification panel and have to be constantly dismissed.

What follows from it:

- **Inform, don't inundate.** Show the least that answers the question. More only on demand.
- **Actionable over complete.** A value or sentence earns its place by changing what someone does today: umbrella, jacket, when to go out. Data that is merely available stays out or one tap away.
- **Proactive, then gone.** Solstice reaches out when something matters (a brief, rain soon, what to wear) through channels that appear prominently and go away on their own. Nothing piles up in the notification shade.
- **A joy to use.** Motion and touch follow [Look and feel](LOOK_AND_FEEL.md), never at the cost of the points above.

## Fixed product facts

| Topic | Decision |
| --- | --- |
| What | Independent, original Android weather app. Apache-2.0. This repository, with fresh history. |
| Money | Non-commercial (2026-11-27). No ads, subscriptions, paid features or in-app purchases. Provider terms are reviewed against this. |
| Accounts and servers | No account, no app server, no telemetry by default. Core weather works without any of them. |
| Minimum Android | Android 10 (API 29), decided 2026-11-21. Phone first; other sizes must not break. |
| Temperature | Feels-like is the primary reading, labeled, with actual temperature always visible (2026-11-25, confirmed 2026-12-17). |
| Weather engine | [Meridian](https://github.com/INFORMATION89/Meridian-Engine) supplies weather facts. Fixtures until it qualifies. See [Data and privacy](DATA_AND_PRIVACY.md). |
| Sync | [PSC](https://github.com/INFORMATION89/Personal-Systems-Coordinator) is optional and never a prerequisite. |
| Name and ID | Solstice. 1.0 takes over the old app's ID, `io.github.information89.solstice`, with a new signing key (2026-12-21, see [Release](RELEASE.md#versions)). |

## Who owns what

- **Solstice** owns screens, presentation, saved places, permissions, refresh scheduling, notifications, privacy choices and every piece of advice. "What to wear", umbrella and sunscreen advice, activity suggestions, daily planning, recommendation wording, alert thresholds and cooldowns are Solstice features (2026-11-26, matching [Meridian ADR-0002](https://github.com/INFORMATION89/Meridian-Engine/blob/c7ad3a9928ecf2bc9ac7b4a26e45f47312d0108e/docs/decisions/ADR-0002-application-owned-recommendations.md)).
- **Meridian** owns weather computation: forecasts, indices, detected events, provenance and uncertainty. Don't add product advice to Meridian, and don't rebuild Meridian inside Solstice.
- **PSC** owns sync mechanics. Solstice decides which of its fields may leave the device.
- A capability that belongs in Meridian or PSC is proposed and built there first. Solstice records only what it consumes.

## The design checks

Answer these for any new screen, card, button, text or piece of information.

1. **One screen, one job.** Name the job. If it does two, split it or move the second into a sheet.
2. **Someone needs it.** Say who and what they do with it. "Weather apps usually have it" is not a reason.
3. **The app carries the complexity.** It refreshes on its own, picks sensible defaults, works out the place. A setting exists only for a real choice people disagree on.
4. **Show, don't tell.** No explainer pop-ups or onboarding slides. A first use or empty state shows the thing working, with at most one short line.
5. **Every affordance matches what it does.** A chevron points where the thing opens. A sheet grows out of what was touched. An icon means one thing everywhere. Back goes where you came from.
6. **Connected, not siloed.** Information links to related information where it sits (a day in Outlook opens that day). No page you can only leave by backing out through levels.
7. **Essentials first, details on demand.** A card shows its title and the one value that matters. The rest is a tap away.
8. **Sized for a hand.** 48 dp touch targets, comfortable edge padding, hierarchy from the type scale only.
9. **Navigation people understand.** Three to five top destinations. A contained task opens in a sheet or window that keeps your place. Every pushed screen has a clear way back.
10. **Gestures, never gesture-only.** A swipe or long press can replace a button, but each also has a findable path and an accessibility action.
11. **Motion explains depth.** How a layer moves says where it came from and that you can go back.
12. **Every state is designed.** Loading, empty, error and offline, for every screen and card. An empty state says what will appear and offers the one action that gets there.
13. **Android first, iOS-quality feel.** Material structure (system back, system bars, Material controls, Material Symbols) with motion at iOS's level. iOS-only visuals only when agreed and adapted.
14. **Edge to edge.** Content runs behind system bars. Nothing tappable sits under system UI or the cutout.
15. **Any size and orientation.** Portrait phone is the main case. Landscape, foldables and tablets must not break.

These came from two talks Marco chose (Kole Jain on mobile app UIs, and on why apps feel "vibe coded"), checked against Solstice on 2026-11-21.

## Research that shaped the product

Public products and methods only, never their code:

- [Acme Weather](https://acmeweather.com/app): proactive guidance and honest uncertainty. Solstice shows uncertainty only when Meridian supplies it.
- [Gradient Weather](https://gradientweather.app/): user-chosen alerts and the rain countdown.
- Apple Weather and Apple's sheet guidelines: search preview with Cancel and Add, two-height sheets.
- [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations) and [offline-first](https://developer.android.com/topic/architecture/data-layer/offline-first).
- [Basecamp Shape Up](https://basecamp.com/shapeup/1.2-chapter-03): bound each slice by problem, appetite and exclusions.

The [product development audit](PRODUCT_DEVELOPMENT_AUDIT.md) has the rest of the Dec 7 research.
