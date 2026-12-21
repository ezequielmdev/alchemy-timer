# Alchemy Timer

**Alchemy Timer** is a lightweight RuneLite plugin developed by **CK8** that displays a minimal in-game tick indicator, helping you time consecutive High Level Alchemy and Low Level Alchemy casts without losing game ticks.

## Overview

When casting **High Level Alchemy** or **Low Level Alchemy** consecutively, **Alchemy Timer** displays a compact 3-tick indicator directly above your character (by default) with no side-panel clutter:

- **Cast tick (Tick 0):** `□□□`
- **Tick 1:** `■□□` *(yellow)*
- **Tick 2:** `■■□` *(yellow)*
- **Tick 3 (Ready to click next Alchemy):** `■■■` *(green)*

Turning green on Tick 3 matches Old School RuneScape's spell-queuing window so you can click your next High Level Alchemy cast smoothly without dropping ticks.

## Features

- **Server-Tick Synchronized:** Tracks progress strictly using in-game ticks (600 ms nominal per tick) rather than frame-rate timers.
- **Automatic Cast Detection:** Automatically detects valid **High Level Alchemy** and **Low Level Alchemy** casts, including standard spellbook, cosmetic fire variants, and Explorer's Ring casts.
- **No False Positives:** Clicking during cooldown, attempting to cast without runes, or clicking invalid items will not trigger or reset the indicator.
- **Minimal By Default:** Displays directly in-game with no background box, no text clutter, no extra icon, and no sidebar button unless you opt in.
- **Smart Auto-Visibility:** Appears automatically on a valid cast, hides after configurable inactivity (default: 10 seconds), clears cleanly on logout or world hop, and can optionally hide as soon as the next cast is ready.
- **Optional Side Panel:** Disabled by default. Enable it in plugin settings if you want to track session High and Low Alchemy cast counts.

## Display Modes

1. **Tick Segments** *(default)* — Compact horizontal tick segments (`□□□ → ■□□ → ■■□ → ■■■`).
2. **Tick Countdown** — Remaining ticks (`3t → 2t → 1t → Ready!`).
3. **Circular Progress** — Minimal circular ring synchronized to game ticks.
4. **Progress Bar** — Compact horizontal bar.
5. **Minimal Indicator** — Single status dot (yellow during cooldown, green when ready).
6. **Seconds Countdown** — Tick-derived remaining seconds (`1.8s → 1.2s → 0.6s → Ready!`).

## Overlay Positions

- **Above Player** *(default)* — Follows your character across movement, camera rotation, zoom, and window resizing.
- **Below Player** — Anchored beneath your character.
- **Near Spell** — Displayed cleanly above the active Alchemy spell icon without covering or altering its click zone.
- **Fixed Position** — Movable anywhere on screen (`Alt + Drag`) with fine horizontal and vertical pixel offsets.

## Configuration

All options are available under **Alchemy Timer** in the RuneLite configuration panel:

### General
| Option | Default | Description |
| --- | --- | --- |
| Enable High Alchemy | `true` | Track High Level Alchemy casts (3-tick ready window for tick-perfect consecutive casting). |
| Enable Low Alchemy | `true` | Track Low Level Alchemy casts (3 ticks). |
| Enable Side Panel | `false` | Optionally add a compact status side panel to the RuneLite sidebar. |
| Enable In-Game Overlay | `true` | Display the lightweight cooldown indicator in-game. |
| Hide When Inactive | `true` | Automatically hide the overlay after no new valid casts occur. |
| Inactivity Timeout | `10s` | Seconds after the last valid cast before hiding (`1`–`300`). |
| Hide When Ready | `false` | Immediately hide the overlay when the next cast becomes available. |

### Display
| Option | Default | Description |
| --- | --- | --- |
| Display Mode | `Tick Segments` | Visual style (`Tick Segments`, `Tick Countdown`, `Circular Progress`, `Progress Bar`, `Minimal Indicator`, `Seconds Countdown`). |
| Overlay Position | `Above Player` | Screen anchor (`Above Player`, `Below Player`, `Near Spell`, `Fixed Position`). |
| Show Ready Text | `false` | Show `Ready!` alongside graphical display modes. |
| Show Spell Icon | `false` | Display the High/Low Alchemy spell icon beside the indicator. |
| Show Tick Counter | `false` | Show remaining ticks (`2t`) beside graphical modes during cooldown. |
| Show Background | `false` | Draw a subtle translucent rounded backdrop behind the indicator. |
| Overlay Scale | `100%` | Scale multiplier (`50%`–`250%`). |
| Overlay Opacity | `100%` | Overall overlay opacity (`10%`–`100%`). |
| Horizontal Offset | `0 px` | Horizontal pixel adjustment (`-500` to `500`). |
| Vertical Offset | `0 px` | Vertical pixel adjustment (`-500` to `500`). |
| Segment Width | `6 px` | Width of each tick segment (`2`–`30`). |
| Segment Height | `4 px` | Height of each tick segment (`2`–`20`). |
| Segment Spacing | `2 px` | Spacing between tick segments (`0`–`15`). |

### Colors
- **Cooldown Color** *(default: Yellow `#FFCC00`)*
- **Ready Color** *(default: Green `#2ED573`)*
- **Empty Segment Color** *(default: Dark Gray `#282828`)*
- **Border Color** *(default: Black `#000000`)*
- **Background Color** *(default: Translucent Dark Gray `#141414`)*

### Notifications
- **Enable Sound Notification** *(default: `false`)* — Plays a subtle in-game UI sound on the tick Alchemy becomes available.
- **Sound Volume** *(default: `50%`)* — Volume percentage (`1%`–`100%`).
- **Flash When Ready** *(default: `false`)* — Brief visual pulse on transitioning to Ready.
- **Enable Visual Ready Indicator** *(default: `true`)* — Switches indicator to Ready Color when available.

### Advanced
- **Enable Debug Mode** *(default: `false`)* — Logs cast detection and tick synchronization events.
- **Show Debug Information** *(default: `false`)* — Displays compact diagnostics beneath the overlay (requires Debug Mode).

## Client Layout Support

Supports **Fixed Classic**, **Resizable Classic**, and **Resizable Modern** game layouts.

## Privacy & Fair Play

**Alchemy Timer** is purely informational: it performs no gameplay automation, never blocks or modifies clicks, makes zero external network requests, and collects no player data.

## License

Licensed under the [BSD 2-Clause "Simplified" License](LICENSE).  
Copyright (c) 2026, **CK8**.
