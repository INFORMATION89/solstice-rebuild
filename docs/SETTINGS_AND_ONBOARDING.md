# Settings and onboarding

## Settings

Rules: a setting exists only for a real choice people disagree on ([design check 3](PRODUCT.md#the-design-checks)). Settings are shaped like Apple's and Google's weather apps, with technical controls under "Advanced" (2026-11-22). Inline choice buttons for two or three options, choice sheets for lists, a large title that shrinks on scroll, one job per screen.

**Structure (proposal, 2026-11-23; the Outlook section is decided):**

1. **Places:** Home (current location or a fixed place), the saved list.
2. **Forecast:** a way into [editing the cards](FORECAST_SCREEN.md#editing-cards) on the page (2026-12-29), each card on, off or "when it matters", whether important cards move to the top, the evening switch time, feels-like or actual as the big number.
3. **Outlook** (its own section, decided 2026-11-23): preparation times, learned routines (inspect, correct, pause, reset), the calendar switch and which calendars count (in 1.0, 2026-12-27).
4. **Notifications:** rain, official warnings, the evening brief, UV, frost, Live Updates. Each opens its own options.
5. **Units and language:** follow the system by default.
6. **Appearance:** theme, the moving sky on or off (decided 2026-12-29, its place here is proposed), icon style (Rounded, Outlined, Sharp), close button side.
7. **Data and sources:** which sources Meridian uses and their credits (Automatic only, no picker), background refresh.
8. **Privacy:** contribution choice (same screen as onboarding, only once it exists), what's stored on the phone, clearing it.
9. **About:** version, credits and licenses, required source credits, source code link.

Debug tools exist only in debug builds.

**Search (decided 2026-11-24, confirmed 2026-12-21).** A search field at the top of Settings, like Android's and iOS's. It finds every setting by its title and a few keywords per row, in English and Mexican Spanish, lists matches with their section, and opening one scrolls to the row and highlights it briefly.

**Colored icon badges (2026-12-21):** each Settings section gets a tinted icon badge, like Pixel's Settings (from Marco's Nov 24 canvas note). Colors come from the theme. The rest of the app keeps single-color Material Symbols.

## Onboarding

Status: steps 1 and 2 decided (2026-11-23 and 2026-11-24, confirmed 2026-12-21). The rest is a proposal. No slides, no explainer screens ([design check 4](PRODUCT.md#the-design-checks)).

**Step 1: Where are you?** A separate first screen over Forecast's sky, with the app's name, one short line and two choices:

- "Use my location" (primary) opens Android's prompt for approximate and precise together. Approximate is enough.
- "Choose a place" (secondary) opens search. The place picked becomes Home.
- Once a place exists, the screen morphs into Forecast, already loading.

**Possible later steps,** each a small sheet after the forecast has loaded so nothing stands between the person and the weather:

- **Step 2, the rain heads-up (decided, but after 1.0 with the countdown it turns on).** A sheet: "Get a heads-up before it rains?" with Turn on and Not now. Turn on switches on the 15-minute countdown for this place and only then asks for notification permission. Wording is in [Copy](COPY.md#alert-wording) (first-time hint, permission reason).
- Optional routine questions for Outlook: when the day starts and when the person usually leaves home ([Outlook](OUTLOOK.md#adaptive-daily-preparation)).
- Contribution opt-in, only once a contribution service exists ([Data and privacy](DATA_AND_PRIVACY.md#data-contribution-and-transparency-2026-11-25)). It shows a real example of what would be sent and the path it takes, with equal "Share" and "Not now" buttons.

**Asked later, in context, never in onboarding:** notification permission (when the person turns on an alert), evening time, units and sources (sensible defaults from the system and place).

**Every state:** location denied keeps step 1 on "Choose a place" with a link explaining how to allow location later. Offline keeps the chosen place and fills in when back online. No search results suggests a nearby city or typing coordinates. TalkBack reads each sheet's title first, any diagram has a text description, and both buttons are 48 dp.
