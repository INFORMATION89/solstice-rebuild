# Releases and 1.0

Release timing follows milestones, not dates. No public date until the work left has been audited against the gates below. Roadmap gate R6 in [ROADMAP](ROADMAP.md) covers release readiness.

## What 1.0 is

The smallest complete Solstice that can be recommended as a stable everyday weather app. Not a prototype, and not a promise to include every idea on the roadmap.

### 1.0 decisions (2026-12-21)

These override the baseline below where they differ.

- **Forecast cards:** the seven on by default: Alerts, Rain and snow, Hourly, What to wear, UV, Air quality, Wind. Feels-like detail, humidity and dew point, pressure, visibility and pollen come after 1.0.
- **Alerts:** the rain countdown, official warnings and the evening "tomorrow" note. Very high UV and frost tonight come after 1.0.
- **Widgets:** none in 1.0. The first Solstice widget is planned for 1.1.
- **Languages:** English and Mexican Spanish (tú). Marco reviews every string before release. Weblate opens for other languages after the first public release.
- **Official alert coverage:** Mexico (SMN, all of Mexico, rain alerts as published today) and the United States (National Weather Service). The US source is new Meridian work before 1.0. Everywhere else, the Alerts setting and the rain sheet say official warnings aren't available there yet.
- **Sync and contribution:** no PSC sync and no forecast data sharing in 1.0. Everything stays on the phone. Both can come in 1.x.
- **Outlook first version:** see [Outlook](OUTLOOK.md#first-version-for-10-2026-12-21).
- **Calendar advice (2026-12-27):** in 1.0, off until the person turns it on. This overrides the baseline's "1.1 candidate" below. See [Recommendations](RECOMMENDATIONS.md#the-calendar).

The exact 1.0 scope is being defined with Marco. The list below is the 2026-11-26 baseline from the original app, carried over as the starting point. It was written when 1.0 would ship on the inherited providers.

**Location and places:** first-run choice between location and search; approximate location is enough; manual search without location permission; preview, add, remove and reorder places; local time where it differs; denied permissions, travel and failed searches never block weather for saved places.

**Forecast:** current conditions, feels-like and actual temperature; hourly and daily forecast up to 10 days where supported; high and low; rain and snow timing, chance and amount at supported precision; sunrise, sunset and UV; freshness, source credit and stale, error and offline states; a fallback when one source fails or doesn't cover a place. Other metrics appear only when their data exists and helps.

**Outlook and guidance:** the first Outlook experience, a short summary of changes ahead, What to wear (clothing, footwear, rain and sun protection), sun and moon including the moon dial.

**Alerts:** official warnings with issuer, severity and validity where covered; notification controls with the permission explained first; only the rain heads-up and countdown from the proactive set; everything dismissible and nothing core depends on notifications.

**Settings, privacy and quality:** units, appearance, language where translations ship, notification controls; TalkBack, touch targets, contrast, large text and gesture alternatives; designed loading, empty, error, permission-denied and offline states; no ads, tracking, social features or accounts; no telemetry or contribution by default; complete source credits, license notices and a reviewed privacy notice.

**Outside 1.0 in that baseline:** calendar weather (1.1 candidate), Wear OS (later, starting with a Tile and complications), dedicated tablet and foldable layouts, a Solstice widget family, the full alert catalog and richer Live Updates, user accounts or mandatory cloud sync.

**Weather data for 1.0 (decided 2026-12-21):** 1.0 waits for a qualified Meridian Android package. Solstice calls no weather provider directly, as a fallback or otherwise. This replaces the old baseline, which shipped on the old app's providers. On 2026-12-21 Meridian's Android sample already showed live forecasts, search, location by coordinates, the last forecast offline and Mexico alerts on an API 35 emulator. Left on Meridian's side: the first version tag that builds the Android package, a check of that exact package in a standalone app on API 29 and current Android with its notices, and physical ARM64 devices.

## Stages

| Stage | Audience | Starts when |
| --- | --- | --- |
| Development builds | Marco and agents | Any commit. Never called a release. |
| Alpha | A small invited group (3 to 5 people to start) | The everyday loop works on live data: install, choose or search a place, see current, feels-like, hourly and daily weather, save and revisit places, survive restarts and updates, no crash or trap in loading, permission-denied, no-network or source-failure states, no known security or privacy blocker. Fixture builds are not an alpha. |
| Beta | A wider opt-in group | The 1.0 scope is feature complete. |
| Release candidate | Testers | Final candidate passes the regression pass. |
| 1.0 | Everyone | The candidate passes with no open release blocker and Marco gives the go-ahead. |

Testing focuses on three jobs: check the weather now and how it feels; decide whether rain or temperature changes affect plans; find and save a place and see its last forecast offline. Observe without coaching, ask what people understood and would do, and collect feedback by hand with consent. No mandatory telemetry.

Every pre-release says what changed, what is incomplete or unreliable, which devices were tested, whether upgrading from the last build works, and how to report an issue without sending private location or calendar data.

## Versions

- Semantic versioning: `MAJOR.MINOR.PATCH`. Before 1.0 the leading zero marks pre-stable work.
- Tags and `versionName`: `v0.1.0-alpha.1`, `v0.9.0-beta.1`, `v1.0.0-rc.1`, `v1.0.0`. Increment the pre-release number for each replacement build.
- Tags are immutable and prefixed with `v`, with a matching GitHub Release. Alpha, beta and RC are marked as pre-releases.
- **Application ID (decided 2026-12-21):** 1.0 takes over the old app's ID, `io.github.information89.solstice`, with a new signing key. People with the old app (likely only Marco) uninstall it once; its data doesn't carry over. Development builds use a separate ID suffix so they install beside it until then.
- `versionCode` only ever increases and is never reused. Start above the old app's `60203` so no device mistakes the rebuild for an older build.
- Signing material stays out of the repository. CI gets it only through protected secrets.
- Release metadata and asset names include the tested commit SHA.

## Bug reports (decided 2026-12-21)

GitHub issues on this repository, with an issue template that asks for the build, device and steps, and reminds people not to share their location or calendar data.

## Distribution (decided 2026-12-21)

Signed APKs on GitHub releases, installable and kept up to date through Obtainium. IzzyOnDroid can follow once 1.0 is stable. The Play Store needs its own decision.

## Definition of done for a release

- The exact source commit and version are recorded, and required CI passed on that commit.
- The production artifact is built, signed and installed through the intended release path.
- Core flows and release features pass automated tests and manual checks on a device matrix: Marco's phone, API 29 and the latest Android, small and large screens, light and dark, large text, TalkBack, Reduce Motion, RTL, keyboard and system back.
- A measured performance baseline: startup, frame timing, refresh time, background battery, cache size and requests per day.
- Forecast quality checked against observations for representative places and seasons, including Mexico.
- Known limitations are written down. No skipped or failed check is described as passing.
- Release notes, source credits, licenses and the privacy notice are present.
- Upgrading from the previous stable version loses no data.

## Open

- Launcher icon artwork.
- The first 3 to 5 alpha testers (Marco names them).
- Design items decided at each slice's phone review: card material, Outlook's visual design (from Marco's references), each card's sheet contents, final app text in both languages.
