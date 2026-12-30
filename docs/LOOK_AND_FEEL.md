# Look, motion and interaction

How Solstice looks and moves. Skeuomorphism lives in interaction, not in looks (2026-11-22): physical feel comes from springs, drag, press and haptics, while visuals stay clean and standard. Atmospheric color is in [Sky palettes](SKY_PALETTES.md) and the living sky in [Forecast](FORECAST.md#living-sky).

## Identity

| Topic | Decision |
| --- | --- |
| Color | Material You (wallpaper) color. Sky-blue seed when it's off. Sky colors only drive the atmosphere and what sits directly on it. Plain pages are white or black and only glass gets a tint (Marco, 2026-12-28), see [Design docs](DESIGN.md#shared-by-every-page). |
| Type | Google Sans Flex, the Material type scale, named hero styles. Font files need rights evidence before they ship. |
| Interface icons | Material Symbols, one catalog, weight 500, fill only for on or selected. Rounded by default, with a setting for Rounded, Outlined or Sharp (2026-11-22). |
| Weather icons | Material Symbols for now, static, no animated icons (2026-11-23). Moon phases are the one exception. Later option: a Solstice set built from Material Symbols' weather shapes with a two or three tone color layer. Check contrast on every sky. |
| Glass | `surfaceContainerHigh` at 40% for the toolbar, buttons and sheets. Cards get a thicker material (values open). Always keep a readable backing or fallback. |
| Toolbar | One toolbar at shell level: a pages pill (navigation only) plus one contextual accessory (Search on Home, Pin in a place window). Contexts are data. Its animation stays (2026-11-22). |
| Close button | ✕ at the **end** of the header by default (2026-11-22, easier to reach), mirrored for right-to-left. A Motion setting swaps it to the start. Back, predictive back and pull-down still close. |
| Handles | On the moon card and search, without tap actions. Sheet grabbers are different: they resize and have a TalkBack action. Reconcile the two before building (open). |
| Cards | Standard, readable design. The old postcards go first. |

### Weather icon gaps

Material Symbols has no glyph for: sun or moon with rain, mostly clear (same as partly cloudy), drizzle, freezing rain or ice, heavy thunderstorm, storm with hail and rain together, haze, dust, smoke, UV index, separate sunrise and sunset, moon phases, pressure, pollen. Keep the condition-to-icon mapping in app data so a Solstice set can replace it later. `uv_index`, `sunrise`, `sunset`, `haze` and `wildfire` returned 404 when checked on 2026-11-23.

### Card material options (open, 2026-11-24)

| Option | Tint | Blur | Edge |
| --- | --- | --- | --- |
| A. Frosted | `surfaceContainerHigh` 60% | 40 dp | white 18% |
| B. Milky | `surfaceContainerHigh` 75% | 24 dp | soft shadow |
| C. Sky-tinted | sky color mixed 50/50 with `surfaceContainerHigh`, 65% | 32 dp | white 14% |
| D. Solid | `surfaceContainer` 94% | none | `outlineVariant` |

Pick on a real phone over a clear day, a night sky and a storm, with 4.5:1 body text and measured scroll frame time.

## Motion rules

- **Springs, from tokens.** Movement and size use spatial springs. Opacity, color and blur use effects springs, which never bounce. Short opacity or color changes may be direct.
- **Things morph, they never pop.** A sheet, card, menu or window grows out of what opened it and closes back into it. One material through a morph: the button becomes the card, without a crossfade between two layers.
- **Choreography.** Content appears when the container can hold it. Text and icons never stretch. Old and new labels never overlap as two readable texts.
- **Nothing blocks input.** Drags follow the finger and hand their velocity to the release. A new touch can catch, reverse or redirect any animation. No action waits for an animation to finish. Every gesture has one owner, and nested scrolling keeps working.
- **Reduce Motion.** Every motion has a reduced form: fades instead of moves, no blur handoffs, no depth, less bounce, still following the finger. It keeps the meaning of the change. Respect Android's "Remove animations".
- **Haptics** come from tokens, follow the system setting, and are never the only feedback. No new haptic without the owner's yes.
- Any new or changed visible motion is proposed with options and agreed before it ships.

Check before calling an interaction done: it follows the finger, it can be interrupted, the source stays connected, the selected page is always clear, text stays readable, the reduced form keeps the meaning, TalkBack, focus, RTL and text scaling work, and it is smooth on a physical phone.

These rules come from Apple's fluid-interface sessions (WWDC18 "Designing Fluid Interfaces", WWDC23 "Animate with springs") and Material's motion guidance, checked on 2026-11-21.

## Signature interactions

These make Solstice recognizable. Rebuild each from observed behavior and approved recordings, never from legacy code. Acceptance below is what the owner reviews on a device.

| Interaction | What it does | Acceptance |
| --- | --- | --- |
| Search | Opens from the toolbar, focus and keyboard handoff, recents, animated results, local-time labels | One connected transition from source to search, predictable focus and restore, visible loading, empty and error states, gesture alternatives |
| Moon dial | Moon button grows into a card with a date dial; rendered phase with a fallback on older Android | Deterministic time and phase fixtures, accessible step actions, stable orientation, fallback rendering, matching open and close |
| Toolbar and bud | A pill with a connected bud that separates, wobbles and responds to Pin | Recognizable pop-out and return, responsive touch and Back, clear context labels, a reduced form |
| Page blur | Pages blur with pager progress (API 31+) | The active page ends sharp, blur follows the finger with no stale frames, a dim-only fallback and reduced form keep navigation clear |
| Floating Places | Neighbors nudge by distance while dragging, then bump and settle | The dragged card stays under the finger, neighbors settle in order without jumps, accessible reorder |
| Icon messages | Rise from the toolbar with an icon, sink, swipe sideways to dismiss | Icon and meaning follow the message kind, timeouts respect accessibility settings, actions stay usable |
| Outlook | See [Outlook](OUTLOOK.md) | Facts, uncertainty and Solstice advice stay distinguishable |

**Toolbar details (proposal, 2026-11-28).** A long press and drag across tabs follows the finger and settles on the intended page. A quick drag may travel farther but never skips pages unexpectedly. The selection indicator moves and resizes as one surface and continues from where it is when retargeted. Search and Pin grow from the toolbar's end. Any new haptic needs approval.

**Capturing the original.** For each interaction, record a normal run, an interruption and the accessible alternative, with the build, device and API, refresh rate, locale, theme, font scale, TalkBack and Reduce Motion noted. Use sample places and mask personal data. Measure timing from the capture and leave unknowns open.

## Messages (2026-11-22)

- Up to two lines. The action moves below when it doesn't fit. Always an icon, chosen by the message's kind, never matched from its text.
- Follow Android's "Time to take action" timeout. With TalkBack on, a message with an action waits until dismissed.
- **Several at once: queue and merge** (2026-12-21). One message at a time above the toolbar, in priority order. Repeats merge, and each message morphs into the next.

## Platform and accessibility

Android first in structure, iOS quality in feel. Check both before proposing anything, and bring disagreements between Apple's, Google's and Solstice's rules to the owner.

- **Material 3:** system back and predictive back everywhere, edge to edge, Material Symbols, the type scale, dynamic color roles, Material components where they exist, `MotionScheme` fed by Solstice tokens.
- **Apple HIG for feel:** respond at once, interrupt and redirect, hand over velocity, project flings, rubber-band. A sheet keeps its source and closes with a swipe. Glass is for controls and navigation. Frequent actions get brief motion.
- **Accessibility is not negotiable:** 48 dp targets with room between them, text up to 200%, contrast 4.5:1 for body text and 3:1 for large text on every sky, never color alone, every gesture also has a button or TalkBack action, nothing disappears on a timer alone, RTL mirrored.
- **Decided exceptions:** ✕ at the end of headers, the toolbar keeps its animation, and only the selected page shows its name in the toolbar (Marco, 2026-12-28, knowing that Apple and Google advise showing all the names). Exceptions are listed here and nowhere else.

## Implementation notes

Research from 2026-12-04, to verify against current releases before use:

- Compose UI 1.13 documents progressive blur, with uniform layer blur on API 31+ and spatially varying blur on API 33+. Start with dim, uniform or progressive treatment per device and test on API 29, 31, 33 and current.
- Haze (`dev.chrisbanes.haze`) draws the glass (Marco, 2026-12-30), starting with [Forecast's cards](GLASS_AND_CARDS.md#the-glass).
- Navigation 3 is the candidate for the shell and settings. Check return, cancel, overlays, focus and restoration.
- No reorder or astronomy library has been chosen.
