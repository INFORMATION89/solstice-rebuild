# Delivery roadmap

One slice at a time. Gates describe evidence needed for adoption or release, not a waterfall requiring every later decision before any work. Keep the next deliverable in [CONTINUE](CONTINUE.md). No lab.

## Planning notes

- [Outlook and calendar weather](OUTLOOK.md) stay separate from the offline journey. Outlook must work without a calendar. Before proposing calendar delivery, settle consent, location resolution, data flows and revocation, independently of notification settings (2026-12-17).
- The 1.0 scope is being defined with Marco on top of the baseline in [Releases and 1.0](RELEASE.md). Earlier release numbers are historical candidates.

## Gates

| Gate | Deliverable and exit evidence |
| --- | --- |
| R0 preparation | Active plan, rules and handoff; approved behavior reference per current slice, provenance dispositions before any transfer; legacy freeze/compliance verification remains tracked separately. Do not mark complete just because docs exist. |
| R1 foundation | Review prototype #1 and retain only justified original work. Reproducible Kotlin/Compose build; approved scope; app-owned UI/data seam and deterministic fixtures; dependency inventory/notices; tested relevant API 29 and current Android paths. Do not adopt unreviewed prototype UI. |
| R2/R3 vertical slices | First approved actual-app journey (forecast/search/preview/save/revisit), then other agreed features. Use normal previews, state tests and end-to-end tests. Accept each visible experience on device; accessible, offline/error/restore and reduced-motion paths where relevant. No separate lab or component library. |
| R4 production data | Qualify exact Meridian Android artifact, contract, provider terms and coverage, cache/freshness, timezone/units, missing data, attribution, cancellation and privacy. Validate forecast behavior and device integration; no fixture-only weather release. |
| R5 optional sync | Explicitly defer or adopt PSC with consent, versioned schema, disconnect/conflict/deletion testing. Never block local app use or launch on sync. |
| R6 release | Approved alpha/beta/1.0 scope, signed artifact and upgrade/rollback, device and accessibility evidence, performance baseline, privacy and notices, source coverage, support and release approval. |

Use risk-based checks: technical choices may proceed independently within approved work; uncertain rights block only affected material; unavailable external integrations block adoption, not deterministic development. Avoid speculative preparation for later milestones. See [audit](PRODUCT_DEVELOPMENT_AUDIT.md) for historical evidence and candidate metrics.

## 17 December 2026 · OpenAI GPT-6 (Codex)

R1 and the first R2 journey have an implementation for evaluation. The device and owner gates are open. See [handoff](CONTINUE.md) for verification and scope.
