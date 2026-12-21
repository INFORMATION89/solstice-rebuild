# Solstice working rules

Owner decision, 2026-12-07: technical decisions are delegated to engineering; audit work before merging. Do not stall the project waiting for owner approval of routine technical details. Read [PLAN](docs/PLAN.md), [ROADMAP](docs/ROADMAP.md) and [CONTINUE](docs/CONTINUE.md) before work. These active documents supersede conflicting historical planning, including the proposal in [the audit](docs/PRODUCT_DEVELOPMENT_AUDIT.md).

## Authority and execution
- Owner controls product goals, visual identity, user-facing behavior, release scope, privacy/consent, monetization and public distribution. Ask when a change materially affects these, rights or external commitments. Present a recommendation with concrete impact, not a technical questionnaire.
- Engineering chooses architecture, ordinary refactors, dependencies, tooling, data models, testing, CI and implementation details within the approved product direction. Record rationale and tradeoffs for significant decisions before implementation; reversible local decisions belong in PR notes. No new approval gate for technical changes within scope. Architectural departures from the product boundaries below, destructive operations, unresolved licensing/security or meaningful costs require escalation.
- Prefer Sonnet for bounded coding, Opus for coordination/architecture/complex diagnosis and independent review when available. Never claim a model was used if unavailable.
- Shape one meaningful vertical slice with scope, acceptance tests, exclusions and stop condition. Start when that slice is clear; other undecided product features are not blockers. Research only to answer a material uncertainty. If blocked, record evidence, pick a safe alternative or continue independent work. Do not build unapproved user-facing designs.
- No Motion Lab, Solstice Lab, Component Lab, separate playground, debug lab screen or substitute custom framework. Use real app screens, standard Compose previews and focused tests.

## Engineering constraints
- Kotlin and Jetpack Compose/Material 3 first. Use maintained public APIs. Prefer one app module and simple packages until a real boundary justifies another. No speculative abstractions, duplicate components, custom frameworks, or unmeasured custom animation primitives. Use approved theme roles and design tokens; do not hardcode production UI styles in feature code. Strings are resources; fixture and test constants are explicit exceptions.
- Choose maintained dependencies after verifying exact versions, API fit, security, transitive licensing and distribution obligations; pin and document them. Do not import Breezy or legacy implementation/assets without exact written rights clearance. Independently implement from approved behavior/specifications. Preserve legacy history and licensing; no changes to legacy repo under rebuild authority.
- Solstice owns presentation, state, refresh, permissions, saved places, privacy and advice. Meridian owns weather computation; PSC is optional sync. No mandatory server or account. Keep fixtures visibly labeled, deterministic and isolated. Never present missing or stale data as current or fabricate certainty.
- No secrets in source or artifacts; least privilege; no unapproved network destinations or telemetry. Never reduce tests to get green.

## Before merging
1. Inspect the complete diff against current base; verify scope, design acceptance where applicable, dependencies/rights, data/error paths and rollback. Verify existing decisions and relevant acceptance criteria; correct any gaps or keep the PR open.
2. Run proportionate local checks and relevant CI against the exact current head; batch changes and avoid unnecessary full reruns. No merging on failed, stale or required pending checks. Documentation-only changes need content/link/scope review and applicable repository checks, not a meaningless Android build.
3. Record exact tested SHA, commands or workflow links, results, unresolved limitations and what was not tested. Seek independent review for complex/security/licensing changes; disclose if only self-review was possible. Physical-device evidence is required when claiming device behavior or accepting visible interactions, not to approve unrelated documentation.
4. Merge only in-scope work after checks and required review/protection requirements are satisfied; never bypass controls. No public release, user-facing change outside approved design, or destructive action by this delegation. Leave uncertain PRs open. Update the handoff and sign agent-authored PRs/commits “Made by ChatGPT”.

Successful experiments are not production adoption. Draft #1 remains reference evidence until explicitly evaluated against the foundation criteria.

## Writing

Before writing any prose (README, docs, comments, commit messages, PR descriptions, app text), read [docs/WRITING.md](docs/WRITING.md) and follow it. A README follows [docs/README_TEMPLATE.md](docs/README_TEMPLATE.md). Both files are copies from INFORMATION89/writing-guide; change them there, not here.
