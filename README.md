# Alchemy Timer

**Alchemy Timer** is a lightweight RuneLite plugin developed by **CK8** that displays a minimal in-game tick indicator, allowing players to easily identify when their next High or Low Level Alchemy cast is available.

> **Author / Developer / Maintainer:** CK8  
> **Platform:** RuneLite (Old School RuneScape)  
> **Category:** Quality of Life (QoL)  
> **License:** BSD 2-Clause "Simplified" License

---

## Overview

Consecutive High Level Alchemy (5-tick cast cadence with a **3-tick ready/queue window**) and Low Level Alchemy (3 game ticks) require tracking server game ticks without losing rhythm. **Alchemy Timer** removes the mental math by rendering a tiny, unobtrusive 3-tick indicator directly in-game—above your character by default—turning green right on Tick 3 so you can click your next Alchemy cast smoothly without dropping any ticks, with zero side-panel clutter and zero automation.

### Key Features

- **Server-Tick Synchronized:** Tracks cooldowns strictly via authoritative Old School RuneScape `GameTick` events (600 ms nominal per tick) rather than frame-rate timers.
- **Automatic Cast Detection:** Detects valid **High Level Alchemy** (3-tick ready window for tick-perfect consecutive queuing) and **Low Level Alchemy** (3 ticks) casts using server-confirmed animation and spotanim events—including standard spellbook, cosmetic fire variants, and Explorer's Ring casts.
- **Zero False Positives:** Clicking during cooldown, attempting to alch without runes, or clicking invalid items never resets or falsely triggers the timer.
- **Minimal In-Game Overlay First:**
  - Displays directly inside the game viewport with no background box, no text clutter, no extra icon, and no sidebar button by default.
  - Renders **3 compact tick segments** synchronized to server game ticks:
    - Cast tick (Tick 0): `□□□`
    - Tick 1: `■□□` (yellow)
    - Tick 2: `■■□` (yellow)
    - Tick 3 (Ready to click next cast without losing ticks): `■■■` (green)
- **Six Display Modes:**
  1. **Tick Segments** *(default)* — compact horizontal tick segments.
  2. **Tick Countdown** — remaining ticks (`3t → 2t → 1t → Ready!`).
  3. **Circular Progress** — minimal ring synchronized to game ticks.
  4. **Progress Bar** — compact horizontal bar.
  5. **Minimal Indicator** — single status dot (yellow on cooldown, green when ready).
  6. **Seconds Countdown** — tick-derived remaining seconds (`1.8s → 1.2s → 0.6s → Ready!`).
- **Four Overlay Positions:**
  - **Above Player** *(default)* — follows your character's head across movement, camera rotation, zoom, and window resizing.
  - **Below Player** — anchored beneath your character.
  - **Near Spell** — displayed cleanly adjacent to the active Alchemy spell icon without covering or altering its click zone.
  - **Fixed Position** — draggable anywhere on screen (`Alt + Drag`) with fine pixel offset controls.
- **Smart Auto-Visibility:** Appears automatically upon a valid cast, hides after configurable inactivity (default: 10 seconds), clears cleanly on logout/world hop, and optionally hides immediately when ready.
- **Optional Side Panel:** Disabled by default. Can be toggled on in settings to view session cast counts without affecting any core overlay functionality.

---

## Screenshots

*Real in-game screenshots taken on RuneLite (cooldown progression and ready state) will be added here upon completion of live in-game validation.*

---

## Configuration

All settings are available through the standard RuneLite configuration panel under **Alchemy Timer**:

### General
| Option | Default | Description |
| --- | --- | --- |
| Enable High Alchemy | `true` | Track High Level Alchemy casts (3-tick ready window for tick-perfect consecutive casting). |
| Enable Low Alchemy | `true` | Track Low Level Alchemy casts (3 ticks). |
| Enable Side Panel | `false` | Optionally register a compact status side panel in the RuneLite sidebar. |
| Enable In-Game Overlay | `true` | Render the lightweight cooldown indicator in-game. |
| Hide When Inactive | `true` | Automatically hide the overlay after no new valid casts occur. |
| Inactivity Timeout | `10s` | Seconds after the last valid cast before hiding (`1`–`300`). |
| Hide When Ready | `false` | Immediately hide the overlay when the next cast becomes available. |

### Display
| Option | Default | Description |
| --- | --- | --- |
| Display Mode | `Tick Segments` | Visual style (`Tick Segments`, `Tick Countdown`, `Circular Progress`, `Progress Bar`, `Minimal Indicator`, `Seconds Countdown`). |
| Overlay Position | `Above Player` | Screen anchor (`Above Player`, `Below Player`, `Near Spell`, `Fixed Position`). |
| Show Ready Text | `false` | Show `Ready!` alongside graphical display modes. |
| Show Spell Icon | `false` | Display the High/Low Alchemy spell sprite beside the indicator. |
| Show Tick Counter | `false` | Show remaining ticks (`3t`) beside graphical modes during cooldown. |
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
- **Enable Debug Mode** *(default: `false`)* — Logs cast detection and tick sync events.
- **Show Debug Information** *(default: `false`)* — Displays compact debug diagnostics beneath the overlay (requires Debug Mode).

---

## Building from Source

### Prerequisites
- **Java 11+** JDK (compiles to Java 11 bytecode via `options.release.set(11)`)
- **Gradle Wrapper** (included: `./gradlew` / `gradlew.bat`)

### Build & Run Unit Tests

```bash
./gradlew clean test build
```

On Windows PowerShell:

```powershell
.\gradlew.bat clean test build
```

---

## Running Locally & Testing with a Jagex Account

The official Jagex Launcher launches the signed production RuneLite binary without developer-mode sideloading. To test local plugins safely with a **Jagex Account**, use RuneLite's officially supported developer-mode workflow:

1. Launch the local RuneLite development client with **Alchemy Timer** loaded:
   ```powershell
   .\gradlew.bat run
   ```
2. Open the built-in **Jagex Auth** panel in the RuneLite developer sidebar.
3. Click **Add Jagex Account** and complete the official Jagex login flow manually.
4. Select your character and click **Play Now**.
5. Open RuneLite **Configuration**, search for **Alchemy Timer**, and verify it is enabled.

> **Security Notice:** Never share or commit `.runelite/credentials.properties`, session tokens, or logs containing account data.

---

## Compatibility

- **RuneLite Version:** Built and verified against RuneLite `latest.release` (`1.13.10`).
- **Java Bytecode Target:** Java 11 (`options.release.set(11)`).
- **Client Modes:** Supports Fixed Classic, Resizable Classic, and Resizable Modern layouts.

---

## RuneLite & Jagex Rules Compliance

**Alchemy Timer** is strictly informational and designed in full accordance with Jagex's Third-Party Client Guidelines and RuneLite Plugin Hub standards:

- Performs **no** gameplay automation, auto-alching, auto-clicking, macros, or input simulation.
- Does **not** block clicks, modify player actions, alter spell cooldowns, or resize/move spellbook click zones.
- Uses exclusively public RuneLite APIs (`net.runelite.api.*` and `net.runelite.client.*`).
- Makes **zero** external network requests and collects **zero** personal or telemetry data.

*Note: This plugin is prepared for future submission to the RuneLite Plugin Hub and has not yet been submitted or officially approved.*

---

## Publishing to GitHub & RuneLite Plugin Hub

1. **Create a public GitHub repository** (e.g. `alchemy-timer`) and push this project:
   ```bash
   git init
   git add .
   git commit -m "Initial release of Alchemy Timer by CK8"
   git branch -M main
   git remote add origin https://github.com/<your-username>/alchemy-timer.git
   git push -u origin main
   ```
2. **Fork [`runelite/plugin-hub`](https://github.com/runelite/plugin-hub)** and add a manifest file at `plugins/alchemy-timer`:
   ```properties
   repository=https://github.com/<your-username>/alchemy-timer.git
   commit=<full-40-char-commit-sha>
   ```
3. **Open a Pull Request** against `runelite/plugin-hub` following the official Plugin Hub review checklist.

---

## License

Licensed under the [BSD 2-Clause "Simplified" License](LICENSE).  
Copyright (c) 2026, **CK8**.
