# Current handoff — 2026-12-07

Active repo: INFORMATION89/solstice-rebuild. [PR #3](https://github.com/INFORMATION89/solstice-rebuild/pull/3) merged at 2dfc0fe2666b2bd66057fd5b29c984a9269bf6ec; no Motion Lab. [PR #1](https://github.com/INFORMATION89/solstice-rebuild/pull/1) remains draft at e00b5428eafcb948a60caf0ecf95e73f339eee17 with successful Android workflow 47480444182. It is a feasibility spike, not accepted product code. APK/device testing may be deferred until the owner has a reason to evaluate the intended experience. Slice 01 scope approved by the owner on 2026-12-07; implementation has not yet started.

## Next bounded task
[Slice 01](SLICE_01.md) defines the approved first visible forecast/search/save/revisit journey and the delegated technical foundation decision. Keep #1 open as a feasibility spike; start on current main with only verified bootstrap patterns, not a wholesale merge. Begin implementation directly in the application, verify exact toolchain/dependency and asset provenance, run relevant checks and audit the PR. Deliver one coherent batch: foundation, fixture data and local persistence, Forecast, Search/Preview/Save/Revisit, then technical audit and an installable APK for owner device review. No lab, no separate framework, no unrelated feature design prerequisite.

Open evidence: actual physical-device behavior, exact rights/asset disposition, legacy freeze/compliance status, dependency licenses, branch protections, production Meridian availability and provider terms, eventual app signing/distribution. No live weather or release without qualification. Legacy [PR #26](https://github.com/INFORMATION89/Solstice/pull/26) is historical planning context; do not modify it from this repo. PSC is optional. Later product decisions are not blockers for independent work.

Made by ChatGPT

## 17 December update · OpenAI GPT-6 (Codex)

The foundation branch supersedes the initial implementation status above. It starts from f05eb89 and opens the sample forecast. Review the dependent places journey for owner evaluation. Keep #1 separate.
