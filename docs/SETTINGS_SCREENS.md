# Settings and first screens

Status: draft for Marco, 2026-12-27. [Settings and onboarding](SETTINGS_AND_ONBOARDING.md) owns which settings exist and what the first steps ask. [Alerts](ALERTS.md) owns the alerts. This page owns how these screens look and move. Lines marked proposed or open wait for him. Nothing here is built.

Settings is a plain page of grouped rows that follows the phone's theme. The first screen is the opposite: one of our skies, the app's name and two buttons.

Picture: [the first screens and Settings](references/settings-and-first-screens.jpg). The weather, places and chosen options in them are samples.

## Don't regress

- No slides and no screens that explain the app. The first screen asks for a place, and then it's Forecast.
- The first screen has a sky. Settings never does.
- Permission prompts come only after the person taps something that needs them.
- Icon badges only on the first page of Settings. The rest of the app keeps plain icons.
- "Not now" is as big and as easy to read as "Turn on".
- One job per screen. No setting hides under a long press.

## Settings, first page

| Part | Value | Where it comes from |
| --- | --- | --- |
| Way in | A `settings` button at the end of the Places title | The original app, Nov 22. Proposed for the rebuild |
| Page | White, or black in dark mode | [Marco, 2026-12-28](DESIGN.md#shared-by-every-page) |
| Title | "Settings", `headlineLarge`, 72 dp row. It shrinks into the bar on scroll | Same as [Places](PLACES_AND_SEARCH.md). Shrinking decided Nov 22 |
| Close | ✕ at the end, 48 dp | [Look and feel](LOOK_AND_FEEL.md), Nov 22 |
| Search | 56 dp tall, fully round, under the title | Material search bar. Place decided Nov 24 |
| Groups | Cards with 28 dp corners and a 1 dp outline, `surfaceContainer`, 16 dp apart and from the edges | Same cards as Places and Outlook |
| Row | 72 dp at least, 16 dp inside | Material two-line list |
| Badge | 40 dp circle, 24 dp icon, 16 dp before the text | Material list avatar |
| Name | `titleMedium` | Same as our cards |
| Line under it | `bodyMedium`, `onSurfaceVariant` | Material |

- **Three groups (proposed):** what the app shows and tells you, how it looks and reads, and what's behind it. The order is the one in [Settings and onboarding](SETTINGS_AND_ONBOARDING.md#settings).
- **The line under a name says what's set now**, like "Home follows this phone", so you can check a setting without opening it. That example is out of date: since Dec 28 [Home is a remembered place](PLACES.md#home-2026-11-22-changed-2026-12-28), and its new words are open.
- No lines between rows. The space does it.

| Section | Icon |
| --- | --- |
| Places | `location_on` |
| Forecast | `sunny` |
| Outlook | `calendar_month` |
| Notifications | `notifications` |
| Units and language | `straighten` |
| Appearance | `palette` |
| Data and sources | `database` |
| Privacy | `lock` |
| About | `info` |

### Badge color

Decided Dec 27: each group has its own color, all from the phone's theme. Marco chose it over [one color for every badge](references/options/settings-badges-option.jpg).

| Group | Badge | Icon |
| --- | --- | --- |
| Places, Forecast, Outlook, Notifications | `primaryContainer` | `onPrimaryContainer` |
| Units and language, Appearance | `tertiaryContainer` | `onTertiaryContainer` |
| Data and sources, Privacy, About | `secondaryContainer` | `onSecondaryContainer` |

- On some wallpapers the first and last look alike. That's fine, because the color only groups rows and never means something by itself.
- A color belongs to its group. A new row takes its group's color.

## Inside a section

| Part | Value | Where it comes from |
| --- | --- | --- |
| Header | Back at the start, the section's name under it in `headlineLarge` | Material large app bar |
| On or off | Material's switch. The whole row is the target | Material |
| Two or three options | A row of connected buttons, 48 dp tall, 4 dp apart. The chosen one is `secondaryContainer` and fully round, the others 12 dp corners | Inline choice decided Nov 22. Material button group |
| More options | The row opens a sheet with the list and a check on the chosen one | Decided Nov 22 |
| A row with a switch and options | The text opens its options, the switch turns it on. A thin line sits between them | Android's own Settings |
| Extra explanation | One `bodyMedium` line under the group, never a pop-up | [Product](PRODUCT.md#the-design-checks), check 4 |
| Advanced | The last row. It opens its own page | Decided Nov 22 |

- A change applies at once. No Save or Done.
- The first choice is always "System" where the phone has an opinion, and it says what that means now: "System, km/h".
- **Notifications:** official warnings stand alone at the top. The other alerts are one group, in the order of [Alerts](ALERTS.md#first-set-approved-2026-11-24).
- **Permission off:** a card at the top of Notifications says so, with a button to the phone's settings. The switches keep what was chosen.
- **No official warnings for this place:** the line under the row says it, and the switch stays.

## Searching settings

- Tapping the field opens the keyboard and the groups give way to results as you type.
- A result is the same row, with its section under the name.
- Opening one scrolls to the row and fills it with `secondaryContainer`, which then fades (decided Nov 24).
- Nothing found: 'No settings match "{text}"', and the word stays in the field.

## First screen

| Part | Value | Where it comes from |
| --- | --- | --- |
| Sky | Clear day from 6 AM to 10 PM, clear night after that | [Background](BACKGROUND.md). There's no place yet, so no sun position. Android uses [these hours](https://github.com/androidx/androidx/blob/androidx-main/appcompat/appcompat/src/main/java/androidx/appcompat/app/TwilightManager.java) when it has no location |
| Name | "Solstice", `displayLarge`, centered, a third of the way down | Material's largest text |
| Line | "Where do you want to see the weather?", `bodyLarge` | Draft words |
| Buttons | Full width, 56 dp tall, fully round, 8 dp apart, at the bottom | Material medium button, near the thumb |
| Main button | "Use my location", in the sky's Side color | Same as the selected tab in the [toolbar](TOOLBAR.md) |
| Second button | "Choose a place", glass at 50% with the outline | [Glass and cards](GLASS_AND_CARDS.md) |
| Small line | "Your approximate location is enough.", `bodyMedium` | Proposed |

- **Use my location** opens Android's own prompt. On yes, the name shrinks into the place's name, the buttons sink, and Forecast is there, already loading.
- **Choose a place** opens the [search sheet](PLACES_AND_SEARCH.md). The preview's button says "Use this place" (proposed), and that place becomes Home.
- **Location denied:** a glass card above the buttons says it in one line. "Choose a place" becomes the main button, and "Open the phone's settings" the second.
- **Offline:** both buttons still work for what the phone knows. The message comes from the bottom, like [any other](ALERTS_AND_MESSAGES.md#messages).
- No logo animation and no loading screen of our own. Android's splash uses the Solstice symbol on the sky's Base color.

## The rain heads-up

Decided: it's the second step, after the forecast has loaded. It's a [glass sheet](SHEETS_AND_MOON.md) as tall as its text.

- Title in `headlineSmall` at weight 500, one `bodyLarge` line, then two buttons of the same size side by side.
- **Turn on** asks for Android's permission, and the message "You'll get a notification 15 minutes before it rains." confirms it.
- **Not now**, ✕ and swiping down all do the same. It never comes back by itself. The switch stays in the rain sheet and in Settings.
- At large text the buttons stack, "Turn on" first.
- It waits until the person has stopped scrolling, and it doesn't show while a warning is active (proposed).

The routine questions for Outlook and the data contribution step will use this same sheet once they're decided.

## Movement

- Settings slides in from the side and Back slides it out, with predictive back.
- A chosen option's corners grow round on a spring while the old one's shrink.
- The title shrinks with the finger as you scroll.
- Springs come from the shared [motion tokens](LOOK_AND_FEEL.md). **Reduce Motion:** pages and the first screen fade, and highlights don't fade.

## Accessibility

- A row reads as one thing: "Rain coming soon. 15 minutes before, at Home. Switch, on."
- Badges are decoration and TalkBack skips them.
- Connected buttons read as one group with a position: "Celsius, 2 of 3".
- At 200% text rows grow, buttons stack when a word doesn't fit, and the first screen scrolls.
- Both buttons in every pair are at least 48 dp.

## Build

1. The first screen, because the app needs a place before anything else.
2. The Settings page with Units, Notifications and About, and only rows that already work.
3. The rain sheet, once the countdown works. That's after 1.0 (Marco, 2026-12-31).
4. Settings search, once there are enough rows to need it.

An empty section never ships. Its row shows up with its first working setting.

## Done when

- It matches the pictures on the Pixel 7, in light and dark mode.
- Tests cover location allowed, approximate only, denied, denied for good and offline, and permission for notifications refused.
- Text passes 4.5:1 with several wallpaper themes, not only the sample one.
- TalkBack, 200% text, right to left, Spanish and Reduce Motion pass.

## Open

- The words on the first screen, in both languages.

## Sources

Decisions of Nov 22 to 24 and Dec 21 in SETTINGS_AND_ONBOARDING.md, ALERTS.md and LOOK_AND_FEEL.md. Sizes from Material 3. Colors from the phone's theme and the [17 skies](BACKGROUND.md). Icons from Material Symbols.
