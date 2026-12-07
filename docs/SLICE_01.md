# Slice 01 — Forecast and place search

Status: owner-approved first development target, 2026-12-07. Implementation authorized within this scope; technical decisions delegated. Actual visual acceptance and release approval remain pending.

## Outcome
A person can open Solstice, understand the weather at a selected place, search for another place, preview its forecast, add it and reopen it from Places. This is an offline, fixture-backed development slice, not a public weather release.

## Approved visible scope
- Forecast: preserve the established hero layout (place, current and prominent feels-like temperature, condition, sun/moon path and local time), daily high/low, next six hours and a brief useful weather summary. A sample-data label is always visible. Do not introduce unrelated cards or redesign the approved identity.
- Search: contextual toolbar entry, bottom search field, keyboard/focus behavior, results including disambiguating location, clear/no-results states. Retain the original interaction's feel through a new implementation; standard Material sheet/Compose behavior first.
- Preview: show the same forecast content for the selected result, mark unsaved places as Visiting, Cancel/Back restores the query or prior page as appropriate, Add saves without duplication. Previewing must not silently replace the home place.
- Places: minimal saved list; reopen a saved place and restore saved selection after process restart. No automatic travel/location switching yet.
- Preserve approved Material You, sky-blue fallback, Google Sans Flex direction, Material Symbols, contextual toolbar, close-at-end and accessibility conventions. Exact font/icon/assets require rights evidence; do not import legacy files. Reference original behavior using approved recordings when available; do not claim visual equivalence without device review.

## Technical decision and prototype disposition
Keep #1 open as an experiment. Start the production foundation on current main, selectively reproduce/reuse only verified original bootstrap patterns. The prototype's wrapper checksum, single-app Gradle structure, least-privilege manifest, offline fixtures and search test are useful evidence. Exact toolchain/dependencies and wrapper binary still require verification before adoption. Replace the hardcoded theme/forecast UI, direct fixture coupling, display-name keys, sample icon assets without verified provenance, and monolithic activity. No wholesale merge or cherry-pick of #1.

One app module with feature/UI and data packages. Use Compose Material public APIs, an app theme, stable location IDs and an app-owned forecast boundary with a deterministic fixture adapter. Persist selected/saved place IDs locally using a maintained Android persistence API; no network permission, location permission, accounts, Meridian runtime or PSC needed for this slice. State holder owns query, selected preview, saved places and restoration; UI consumes state. Weather data carries place, time zone, valid time, units, source, freshness and explicit missing values; never label sample data as live. Decide specific dependency versions and persistence API at implementation after checking current compatibility and licenses. No speculative modules, custom navigation/animation framework or lab.

## Acceptance and stop conditions
- Build reproducibly; unit tests verify stable IDs, case/accent-insensitive matching, ambiguous/empty queries, duplicate prevention, forecast mapping and missing values. UI tests exercise forecast → search → preview → cancel → search → add → saved place → reopen. Validate state restoration and persistence; no network calls.
- Use standard Compose previews for light/dark and font scaling, and test actual screen navigation, keyboard, system Back, rotation, TalkBack and reduced motion where applicable. API 29 and a recent Android configuration must be covered before claiming compatibility. Physical-device owner acceptance of appearance/interaction remains required before claiming visual approval.
- Inspect exact diff, dependency inventory, license and asset provenance, test results, fixture labeling, accessibility and failure paths before merge. Record actual evidence and gaps; no passing claim based on planned tests. Revert the slice PR if needed; #1 stays untouched.
- Stop after this journey is working and reviewed; do not implement Outlook, full moon dial, progressive page blur, final toolbar morph, notifications, widgets, GPS, calendar, sync, live forecast integration or final release packaging. These remain product directions, not discarded features. Sun/moon path may be static/fixture-driven in this slice; no astronomy algorithm until needed.
- The owner approved this visible scope on 2026-12-07. Implement and audit without additional technical approval gates; material scope or design changes still require owner input.
