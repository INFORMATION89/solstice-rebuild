# Solstice product plan

Active baseline, 2026-12-07. Read [working rules](../AGENTS.md), [roadmap](ROADMAP.md), [handoff](CONTINUE.md). The [product audit](PRODUCT_DEVELOPMENT_AUDIT.md) records the prior research and proposals; this baseline supersedes conflicting historical workflow instructions. Technical decisions are delegated; product/design decisions remain with the owner.

## Product decisions recovered 17 December 2026

Use the [decision register](PRODUCT_DECISIONS.md) for approved behavior, evidence, proposals and open design questions. [Outlook](PRODUCT_DECISIONS.md#outlook) brings together Up next, Best time to be outside and up to ten daily forecasts. [Calendar weather](PRODUCT_DECISIONS.md#calendar-weather) is a later opt-in extension for events with a resolvable physical location. These decisions grant no development, permission or release authorization. [Slice 01](SLICE_01.md) remains offline.

OpenAI GPT-6 (Codex)

## Product direction
- Independent, original Apache-2.0 Android weather application, non-monetized. Help people prepare for the next hours and days; feels-like temperature prominent, reliable weather with context, uncertainty where available. No compulsory account, app server or monetization.
- Android 10/API 29 minimum per prior decision; phone first. Use Compose and Material 3 Expressive where appropriate; preserve distinctive search, moon dial, contextual pop-out toolbar and progressive page blur through original implementations. No Motion-UI dependency, no lab. Preserve approved visual decisions from the [pinned legacy plan](https://github.com/INFORMATION89/Solstice/blob/e635d370d689ac3bbd913711387a46910d8641d9/docs/PLAN.md) as reference; never copy legacy code or uncleared assets. Conflicts with this baseline are resolved here.
- Forecast and Places, proactive Outlook, practical recommendations and widgets remain product directions; exact alpha/1.0 boundaries and visible designs are not silently approved by this file. A first vertical slice should be small and usable; no all-feature design freeze required.
- Meridian is the intended weather engine; deterministic fixtures allow app work independently. Qualify exact Android release, contract, coverage, terms and device behavior before production use. PSC optional and local-only preferences remain the default; no sync prerequisite. Source and freshness disclosed; permission denial and offline last-known forecasts handled. No provider detour without reviewing impact on product direction.

- Atmospheric colors use the [Wada sky palette catalog](SKY_PALETTES.md): sourced swatches, documented derived tokens, Material You for functional colors. Use the initial candidates in Slice 01, refine during device review. This small side task does not block implementation or create a new milestone.

## Technical defaults (delegated, amend with rationale)
Start with one Android app module, packages for UI/features and data, a small app-owned weather boundary, immutable screen state and lifecycle-aware state holders where needed. Introduce persistence, repositories and adapters only as the current slice requires. No direct fixture coupling in production paths. Stable place identity, timestamps/timezone, units, missing data and freshness/provenance belong at the weather boundary. Select exact dependencies based on verified APIs and license evidence, not speculative needs. Keep standard Material/theme roles and approved app-owned tokens. Record choices in the relevant PR; add a brief decision note only for durable cross-cutting changes. No mandatory planning document per tiny implementation detail.

## Product questions at the appropriate slice
First user journey and visible design; alpha vs 1.0 scope; release signing/distribution; provider terms/privacy and optional sync. Bring these to the owner when needed, with recommendations. Do not block foundation planning or independent technical work on later features.

No implementation authorization for unapproved visible features follows from this baseline. Owner can approve a slice and allow engineering to carry it through to audited merge.
