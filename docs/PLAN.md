# Solstice product plan

This is the hub for Solstice's product decisions. Each part below holds the decisions for one area, with the date each was made. When a decision changes, edit it in its part, keep the date, and add a line to [Decision history](#decision-history). If two documents disagree, the part wins over older material and the conflict gets fixed, not worked around.

Product and design decisions belong to Marco. Technical decisions are delegated to engineering (see [AGENTS.md](../AGENTS.md)). Nothing here authorizes building a visible feature: each one ships through an approved slice like [Slice 01](SLICE_01.md).

## Must stay true

Going against one of these is always Marco's decision. The details and dates are in [the fixed product facts](PRODUCT.md#fixed-product-facts).

- **Inform, don't inundate.** Show the least that answers the question ([Marco's words](PRODUCT.md#the-products-opinion)).
- **Native Android.** Jetpack Compose and Material 3, Android 10 and newer, phone first.
- **Original.** Nothing copied from Breezy Weather or the old Solstice.
- **Non-commercial.** No ads, subscriptions, paid features or in-app purchases.
- **No account, no app server, no telemetry.** The weather works without any of them.
- **Meridian computes the weather, Solstice gives the advice.** PSC is optional.
- **Honest data.** Missing or old weather is never shown as current ([data and privacy](DATA_AND_PRIVACY.md)).

## Parts

| Part | What it decides |
| --- | --- |
| [What Solstice is for](PRODUCT.md) | The product's opinion, fixed facts, who owns what, the 15 design checks |
| [Forecast](FORECAST.md) | Hero, sun and moon, living sky, summary, cards, the rain rule, sheets, freshness |
| [Outlook](OUTLOOK.md) | The timeline, recommendations, adaptive daily preparation, calendar weather |
| [Places, search and travel](PLACES.md) | Home modes, saved places, travel, search and preview |
| [Alerts](ALERTS.md) | Opt-in watches, the first alert set, countdown and Live Updates, official warnings |
| [Settings and onboarding](SETTINGS_AND_ONBOARDING.md) | Settings structure, the first-run flow |
| [Look, motion and interaction](LOOK_AND_FEEL.md) | Identity, motion rules, signature interactions, messages, platform and accessibility |
| [Sky palettes](SKY_PALETTES.md) | Wada-derived atmospheric colors and contrast checks |
| [Text in the app](COPY.md) | App copy rules, Mexican Spanish, alert wording |
| [Weather data, privacy and sync](DATA_AND_PRIVACY.md) | The weather boundary, source and privacy rules, contribution, PSC |
| [Releases and 1.0](RELEASE.md) | 1.0 scope, stages, versions, definition of done |

Delivery order lives in [ROADMAP](ROADMAP.md), the current state in [CONTINUE](CONTINUE.md).

## Decision history

Where these decisions came from, so an agent can check a source:

- **Original Solstice repository**, pinned at [`9b20e5d`](https://github.com/INFORMATION89/Solstice/tree/9b20e5d7577b79b093b1e15b09980989a9801c40): `docs/PLAN.md`, `RULES.md`, `DESIGN.md`, `MOTION.md`, `BEHAVIOR_CATALOG.md`, `PROPOSALS.md`, `ONBOARDING.md`, `WRITING.md`, `RELEASE_PLAN.md`, `INTEGRATIONS.md`, `research/` and the dated `LOG.md`. Reference only. Never copy its code or assets.
- **Decisions on original branches that never merged**, recovered on 2026-12-21:
  - [`docs/sky-ideas`](https://github.com/INFORMATION89/Solstice/tree/bc7ec544eee051e40d22e7a71933892d6adfd49f) (2026-11-24): sky motion, twinkling stars, alerts approved, sources, settings search, rain heads-up in onboarding, Weblate after the first public release.
  - [`docs/solstice-reconstruction-audit`](https://github.com/INFORMATION89/Solstice/tree/647561b42c447322e81072f09e85cd426aee5377) (2026-11-25): Outlook timeline and adaptive preparation, travel refinements, data transparency, feels-like as the primary temperature.
  - [`docs/solstice-owned-weather-recommendations`](https://github.com/INFORMATION89/Solstice/tree/5b5fad08ad97075cf5add684629bf8a7a78af1d7) (2026-11-26): Solstice owns advice, Meridian owns facts.
- **Rebuild decisions:** no lab (2026-12-07), delegated engineering and Slice 01 (2026-12-07), Wada palettes (2026-12-07), Marco's Forecast review and calendar placement (2026-12-17, first written up in PR #10).
- **2026-12-21, conflicts settled with Marco:** Outlook follows the Nov 25 timeline as written, with adaptive preparation; no animated rain in the sky; Settings gets search; sources are Automatic only; onboarding offers the rain heads-up; 1.0 waits for Meridian's Android package; agents sign with the actual model that did the work.
- The [product development audit](PRODUCT_DEVELOPMENT_AUDIT.md) records the Dec 7 review of the rebuild.

### Superseded

These older decisions no longer apply. Don't bring them back without Marco:

- Building interactions in a Solstice Lab or Component Lab first (removed 2026-12-07).
- Motion-UI as a dependency or milestone.
- Asking the owner before every token, setting or technical choice (replaced by delegated engineering, 2026-12-07). Visible changes still need Marco.
- Feels-like as an optional card that is off by default (replaced by feels-like as the primary reading, 2026-11-25 and 2026-12-17).
- Outlook as separate sections for Up next, Best time to be outside and the day list (replaced by the 2026-11-25 timeline, confirmed 2026-12-21).
- Rain streaks in the sky (2026-11-24, replaced 2026-12-17, confirmed 2026-12-21).
- The old app's providers and source catalog, Breezy-specific rules and the old app's build commands.
- Signing all agent work "Made by ChatGPT" (replaced 2026-12-21).
- A per-feature source picker in Settings (replaced by Automatic only, 2026-11-24, confirmed 2026-12-21).
