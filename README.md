# Alchemy Timer

**Alchemy Timer** is a lightweight RuneLite plugin developed by **CK8** that displays a minimal in-game tick indicator showing when your next High Level Alchemy or Low Level Alchemy cast is ready.

## How It Works

1. Cast **High Level Alchemy** or **Low Level Alchemy** as usual (standard spellbook or Explorer's Ring).
2. A small 3-tick indicator automatically appears above your character (by default).
3. Watch the segments fill on each server game tick:
   - **Cast tick:** `□□□`
   - **Tick 1:** `■□□` *(yellow)*
   - **Tick 2:** `■■□` *(yellow)*
   - **Tick 3 (Ready):** `■■■` *(green)*
4. As soon as it turns **green**, click your next Alchemy cast and item to queue it seamlessly without losing ticks.
5. Clicking early during cooldown, clicking without runes, or clicking an invalid item will not reset the timer.
6. After you stop casting, the indicator automatically hides after 10 seconds of inactivity (configurable).

## Display Modes

- **Tick Segments** *(default)* — Compact horizontal tick segments (`□□□ → ■□□ → ■■□ → ■■■`).
- **Tick Countdown** — Remaining ticks (`3t → 2t → 1t → Ready!`).
- **Circular Progress** — Small ring synced to game ticks.
- **Progress Bar** — Compact horizontal bar.
- **Minimal Indicator** — Single colored dot (yellow on cooldown, green when ready).
- **Seconds Countdown** — Remaining time in seconds (`1.8s → 1.2s → 0.6s → Ready!`).

## Overlay Positions

- **Above Player** *(default)* — Follows your character's head as you move or rotate the camera.
- **Below Player** — Appears beneath your character.
- **Near Spell** — Appears neatly above the active Alchemy spell icon without blocking clicks.
- **Fixed Position** — Movable anywhere on screen with `Alt + Drag` and pixel offsets.

## Settings

Customize **Alchemy Timer** anytime in RuneLite's plugin settings:

- **General:** Toggle High Alchemy, Low Alchemy, In-Game Overlay, optional Side Panel (session cast counter, off by default), Hide When Inactive, Inactivity Timeout (`10s` default), and Hide When Ready.
- **Display:** Choose Display Mode, Overlay Position, Scale, Opacity, Horizontal/Vertical Offsets, Segment Width/Height/Spacing, and optional Spell Icon, Tick Counter, Ready Text, or Background.
- **Colors:** Customize Cooldown, Ready, Empty Segment, Border, and Background colors.
- **Notifications:** Optionally enable a ready sound notification (with volume control) or visual ready flash.

## License

BSD 2-Clause "Simplified" License — Copyright (c) 2026, **CK8**.
