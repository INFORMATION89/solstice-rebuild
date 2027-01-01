# Toolbar and navigation

Status: **Marco passed the design on 2026-12-30.** The toolbar's shape, its parts and its animation are decided (Nov 21 and 22). Glass follows the sky, Search shows only on Places, and the build starts from the Motion UI toolbar (Dec 27). Sizes come from Material. Lines marked proposed or open wait for him. The first version, with Forecast and Places, is on `claude/toolbar`.

One toolbar floats at the bottom of every page. It has a pill with the three pages and room for one round button beside it.

Picture: [the toolbar on each page](references/toolbar.jpg). Its weather is sample data.

## Don't regress

- One toolbar for the whole app, never a second one in a window or sheet.
- The pill only changes pages. Actions go in the button beside it.
- Three pages in this order: Outlook, Forecast, Places. The app opens on Forecast.
- Only the selected page shows its name.
- It never shrinks or hides on scroll.
- On Forecast it takes the sky's colors, not the phone's theme.
- The button grows out of the pill. It doesn't fade in on its own.

## Parts

| Where you are | Pill | Button |
| --- | --- | --- |
| Outlook, Forecast | Outlook, Forecast, Places | None |
| Places | Outlook, Forecast, Places | Search |
| Previewing a place | Cancel | Add, or Open if it's already saved |
| Editing Forecast's cards (Marco, 2026-12-29) | None | [Done](FORECAST_SCREEN.md#editing-cards), in the center |
| Editing places (Marco, 2027-01-01) | None | [Done](PLACES_AND_SEARCH.md#editing-places), in the center |
| A saved place, opened from Places | Outlook, Forecast (Marco, 2027-01-01) | None. ✕ is at the end of the header |

- Each row is data: tabs plus one button. The toolbar has no special cases in code.
- The original had Pin in a place's window. A preview has Cancel and Add since Dec 17, so Pin goes away (proposed).
- **Icons:** calendar for Outlook, the current condition for Forecast, map for Places. Forecast's icon changes with the weather and with day and night. It's a thermometer when the weather isn't known (Marco, 2026-12-31). Outlined normally, filled when selected. The filled icon fades in with the swipe, it never pops in (Marco, 2026-12-30).
- **Names:** Forecast always shows its name while selected. On Outlook and Places the page's big title is the name, so the tab is icon only until that title scrolls away. Then the name unfolds with the scroll.

**Search is only on Places (Dec 27).** It grows out of the pill as you swipe there and goes back in as you leave. From Forecast, that's a swipe or a tap on Places first.

## Sizes

| Part | Value | Where it comes from |
| --- | --- | --- |
| Height | 64 dp | Material floating toolbar |
| Corners | Fully round | Same |
| Space inside, at each end | 8 dp | Same |
| Space between tabs | 4 dp | Same |
| Distance to the system bar and the sides | 16 dp | Same |
| Tab | 48 dp tall, at least 48 dp wide | Android touch size |
| Icon | 24 dp | Material |
| Selected tab | 16 dp at each end, 8 dp between icon and name | Material button with an icon |
| Name | `labelLarge` | Material |
| Round button | 64 dp, 8 dp from the pill | The toolbar's own height and spacing |

- With Search it is about 312 dp wide, so it fits a 360 dp phone with 16 dp at each side.
- If it doesn't fit, hide the selected name first. Measure the real width, never go by text size alone.
- The pill and button are centered as one group.
- Lists end 16 dp above the toolbar, so the last row scrolls clear.

## Color

| | Forecast | Outlook and Places |
| --- | --- | --- |
| Glass tint | 30% white on light skies, 30% of the sky's Base on dark ones, as on [cards](GLASS_AND_CARDS.md#the-glass) (Marco, 2026-12-30) | Theme `surfaceContainerHigh`, 75% |
| Outline, 1 dp | White, 50% on dark-text skies and 25% on light-text skies | Theme `outlineVariant` |
| Selected tab | The sky's Side color | Theme `secondaryContainer` |
| Icons and names | The sky's text color | Theme `onSurface`, `onSecondaryContainer` when selected |
| Add | The sky's Side color | |

- Base and Side are in the [sky table](BACKGROUND.md). Side is the warm yellow of a clear day and the blue of a clear night.
- Between pages the colors follow the swipe.
- Outlook and Places have a white or black page, and the toolbar keeps its tint because it's glass ([Marco, 2026-12-28](DESIGN.md#shared-by-every-page)).
- **Why 75% on Outlook and Places.** LOOK_AND_FEEL.md says 40%. If a weather-colored card passes under it, icons drop to 1.8:1 in dark mode and 2.8:1 in light. At 75% the worst case is 4.8:1. Proposed.
- Checked on all 17 skies: a selected name on Side is at least 5.6:1. Icons on the blurred glass were at least 6.4:1 at the earlier 50% tint. Measure again at 30%.
- Side is close to Base on some skies, such as Clear day and Cloudy night. The filled icon and the name also mark the selected tab, so color is never the only sign.

## What passes underneath

Pages scroll under the toolbar, so its glass is blurred, unlike cards.

| Android | Treatment |
| --- | --- |
| 12 and up | Blur of 24 dp, with the tints above |
| 10 and 11, or blur off | No blur. Tint 75% on every page |

- 24 dp is the line height of the cards' titles, the biggest text that passes under. At that size letters dissolve.
- Without blur, 50% isn't enough: a letter right behind an icon leaves it at 2.6:1. At 75% it is at least 5:1.
- **Fade (proposed):** content fades into the sky, or the page color, from 24 dp above the toolbar to its bottom edge. Half-cut words don't show around the pill, and it works on every Android version. This is the haze FORECAST.md asks for.

## Movement

| What | How | Status |
| --- | --- | --- |
| Swipe between pages | The page and the selected shape follow the finger. The shape moves and resizes as one piece | Decided |
| Tap a tab | The same movement on its own. A new tap or swipe takes over at once | Decided |
| Press | The tab squeezes a little. No square ripple | Decided Nov 18 |
| Hold and drag along the pill | The selected shape lifts, follows the finger, and the page follows. Letting go settles on the nearest page | Decided Nov 18 |
| Quick drag | May go farther, never skips a page | Proposed Nov 28 |
| Search appears | It swells out of the pill's end as you swipe, joined by a neck that stretches, thins and snaps. Halfway through the swipe it's half out. Going back reverses it | Decided Nov 18 |
| Preview opens and closes | Tabs and Search turn into Cancel and Add in time with the window, back gesture included | Decided Nov 21 for Pin, adapted |
| Page blur | The page you leave blurs as you swipe, and the new one ends sharp. Android 12 and up. Before that it only dims | Decided |
| Messages | Rise from behind the toolbar and sink back | Decided. The messages doc owns them |

- Springs come from the shared [motion tokens](LOOK_AND_FEEL.md). Color and blur never bounce.
- How strong the lift, the squeeze and the neck are is set on Marco's phone, not here. Don't copy numbers from the old code.
- **Reduce Motion:** the shape and page slide without bounce, Search fades in place with no neck, and there is no page blur.
- No new vibration without Marco's yes.

## Behavior

- Tapping the selected tab scrolls that page to the top (proposed).
- Back from Outlook or Places goes to Forecast, then leaves the app (proposed).
- Outlook and Forecast keep their scroll position. Places goes back to the top (Marco, 2026-12-28).
- Refresh is a pull on Forecast. The toolbar has no refresh button.
- When the keyboard or a sheet is open, the toolbar stays behind it.
- Portrait only on phones under 600 dp. On wider screens the toolbar keeps its size and stays centered.

## Accessibility

- TalkBack reads "Forecast, tab, 2 of 3, selected". The name is always there, even when only the icon shows.
- Search, Cancel and Add are buttons, after the tabs in reading order.
- Everything the drag does, a tap does too.
- Right to left, the order and the side Search grows from flip.

## Start from the Motion UI toolbar (2026-12-27)

Marco asked to refine the toolbar he already has in Motion UI, not to build a new one. It's a working sample in `INFORMATION89/Motion-UI`, under `motion-lab`: `ToolbarPrototype.kt` and `ToolbarGeometry.kt`, with tests.

Adapt it into Solstice's own code. Don't add Motion UI as a library: it has been frozen since Dec 7 and PLAN.md rules it out.

| | What |
| --- | --- |
| **Keep** | The selected shape that follows the swipe and changes width. Names that unfold. Hold and drag. The button that comes out joined by a neck, as one button for touch and TalkBack. The app owns the pages, the toolbar only asks. Arrow keys and right to left. The geometry tests |
| **Change** | See the list below |
| **Drop** | Scrolling sideways and scrolling at the edges, because three tabs always fit. Arrow keys that wrap from the last tab to the first. Pin and Unpin. The two sample styles, the letter symbols used as icons, the Motion library's springs and vibrations |

What to change, in order:

1. **While dragging, the shape jumps from tab to tab.** It has to stay under the finger and lift a little.
2. **After letting go, the shape jumps back** to the old tab and sweeps across again. It has to continue from where it is.
3. **It trails by one frame** while names change width. Measure the tabs and place the shape in the same layout step.
4. **The button comes out on a switch.** Tie it to the swipe toward Places, so half a swipe is half out, and turn it into Search. While it's tucked in it must not take taps meant for Places.
5. **The neck fades and pinches.** Make the pill, neck and button one glass outline that thins and snaps.
6. Give it this page's sizes, sky colors, blur and fade, and Solstice's motion tokens.

Items 1 to 3 come from the code and from Motion UI's own review of Nov 28. Its checks on a real phone and with TalkBack were never done, so do them here.

### Can Solstice use this code?

Yes, as far as the files show. The clean-room rule bars code from Breezy Weather and the original Solstice.

- Motion UI is Marco's, under Apache-2.0, the same license as Solstice.
- Its toolbar was written on Nov 26 from a written contract that bans copying app code. An older lab with the original app's license had been removed that same day.
- Compared with the original Solstice toolbar, 18 of its 532 longer lines match, all of them common Compose calls. No run of 20 code tokens matches.
- What the files can't show is what its author had open at the time.

Keep the Apache header on adapted files and record the source in the PR. The original app's toolbar stays a reference for how it feels, never for code.

## Build

1. Bring in the geometry and its tests, trimmed to three tabs that don't scroll.
2. The pill with taps and swipes, replacing the two buttons, with fixes 2 and 3. Solid 75% tint.
3. Sky colors, blur and the fade.
4. Search growing out with the swipe, then the preview change.
5. Hold and drag that follows the finger.

Step 3 uses Haze, like [Forecast's cards](GLASS_AND_CARDS.md#the-glass). Compose's `backdropBlur` is only in a beta. Outlook joins the pill when that page exists. No empty tab before then.

## Other docs to change with this

- **LOOK_AND_FEEL.md:** the glass row (40%) and the toolbar row (Pin, Search on Home).
- **PLACES.md:** close the open item about Pin.

## Done when

- It matches the pictures on the Pixel 7: Forecast on a light and a dark sky, and Places in light and dark mode.
- It fits at 320, 360 and 412 dp, in English and Mexican Spanish, at 100% and 200% text.
- Dragging along the pill keeps the shape under the finger, and letting go never makes it jump back.
- A swipe, a tap in the middle of a swipe and a cancelled back gesture never leave the wrong tab selected.
- It has been seen on Android 10, 12, 13 and current.
- TalkBack, right to left and Reduce Motion pass.

## Sources

Decisions of Nov 18, 21, 22 and 28 in the original's docs (docs only) and in LOOK_AND_FEEL.md. Marco's old screenshots. Motion UI's toolbar code, its contract (`MOT0.3B_TOOLBAR_PLAN.md`), spike notes and review of Nov 28. Sizes from Material 3's floating toolbar in androidx. Contrast limits from WCAG 2.2.
