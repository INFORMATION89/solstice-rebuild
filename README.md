# Solstice

An Android weather app that helps people prepare for the next hours and days, with feels-like temperature up front. This repository is the independent rebuild of [the original Solstice](https://github.com/INFORMATION89/Solstice).

**Status:** in development, with no code on `main` yet. Slice 01, the first usable journey, was approved on 2026-12-07 and is in review as [PR #8](https://github.com/INFORMATION89/solstice-rebuild/pull/8) (forecast and Android foundation) and [PR #9](https://github.com/INFORMATION89/solstice-rebuild/pull/9) (search and saved places). It runs on sample data and is not a public weather release.

## What it does

Slice 01 covers:

- **Forecast:** place, current and feels-like temperature, condition, sun and moon path, local time, daily high and low, the next six hours and a short weather summary. A sample-data label is always visible.
- **Search:** find a place from the toolbar, with clear and no-results states.
- **Preview:** see a place's forecast before saving it, marked as Visiting.
- **Places:** a saved list that reopens a place and survives an app restart.

Later directions include Outlook, alerts, practical recommendations and widgets. Their design direction is in the [product plan](docs/PLAN.md); none is scheduled yet.

## Platforms

Android 10 (API 29) and later, phone first.

## Documentation

| If you want to… | Read |
| --- | --- |
| Understand the product | [Product plan](docs/PLAN.md), which links each area: [Forecast](docs/FORECAST.md), [Outlook](docs/OUTLOOK.md), [Places](docs/PLACES.md), [Alerts](docs/ALERTS.md), [Look and motion](docs/LOOK_AND_FEEL.md) and more |
| See what is being built | [Slice 01](docs/SLICE_01.md) · [Roadmap](docs/ROADMAP.md) · [Handoff](docs/CONTINUE.md) |
| See releases and 1.0 | [Releases and 1.0](docs/RELEASE.md) |
| See the history | [Decision history](docs/PLAN.md#decision-history) · [Product development audit](docs/PRODUCT_DEVELOPMENT_AUDIT.md) |
| Change the code | [AGENTS.md](AGENTS.md) |

## Development

Meridian is the planned weather engine. Until it is qualified for production, the app uses fixed sample data, so app work doesn't depend on it. Sync through PSC is optional and not planned for the first slices.

## License

Apache-2.0. See [LICENSE](LICENSE).
