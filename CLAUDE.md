# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

KidsManager ("Billionaires Kids Manager") is a LibGDX 2D simulation game (Java) where the player manages children — feeding, playing, hiring babysitters, etc. Cross-platform: Desktop (LWJGL3) and Android.

## Build & Run Commands

```bash
# Run desktop (main development target)
./gradlew desktop:run

# Build desktop JAR
./gradlew desktop:dist

# Android
./gradlew android:assembleDebug
./gradlew android:run          # requires ADB
```

No test suite exists. No linter configured.

## Module Structure

Three Gradle modules:
- **core/** — All game logic, rendering, and assets (`com.mygdx.kidsmanager`)
- **desktop/** — LWJGL3 launcher (1280x720, 60 FPS)
- **android/** — Android launcher (minSdk 26, targetSdk 33)

All source code lives in `core/src/com/mygdx/kidsmanager/`. Platform launchers are thin wrappers.

## Architecture

**Entry flow:** `DesktopLauncher`/`AndroidLauncher` → `KidsManagerGame` → `PlayScreen`

**Global state:** `PlayScreen` holds static fields for player, selected kid, hired babysitters, and game speed. This is the central hub — most classes reference it directly.

**Key layers:**

| Layer | Files | Role |
|-------|-------|------|
| Domain | `Kid`, `Babysitter`, `BabysitterActor`, `Player`, `NecessityIcon` | Game entities, stats, in-world rendering |
| Screens | `PlayScreen`, `MainMenuScreen`, `GameOverScreen` | Game states and core loop |
| Actions | `KidsActions`, `HireActions` | Game logic (KidsActions is static, returns null/error string) |
| Services | `Dialogs` (Observer pattern), `KidNameGenerator`, `Fonts`, `AudioVisual` | Shared utilities |

**Game loop (PlayScreen):** Simulates day/night cycles (~1 real second = 1 in-game day, adjustable via `speedMultiplier`). Daily: kid stat degradation + babysitter care. Monthly: player aging, salary payments. Game over when all kids die.

**UI layout:** Full-screen nursery room. Kids are free-roaming `Actor`s on the Stage. Babysitter walks across the room to perform actions. Minimal HUD bar at bottom-left (date, money, speed). Left-click kid = action popup, right-click = stats popup. Top 20% of screen is a no-walk/no-spawn zone.

> **Active rework in progress** — see [`docs/nursery-rework.md`](docs/old/nursery-rework.md) for full history, current state, and next steps.

## Key Patterns

- Heavy use of static state on `PlayScreen` — no dependency injection
- LibGDX Scene2D `Stage`/`Actor` for world entities; `Table` only for HUD and popups
- `Dialogs` uses Observer pattern (`DialogObserver`) to pause game during popups
- Babysitter presets are hardcoded in `HireActions` (9 babysitters)
- No persistence — game state resets on close
- Assets: PNG sprites in `core/assets/`, bitmap fonts (PressStart 7/10/12pt)

## Character Sprite Pipeline (PixelLab MCP)

For every new character: **pro mode → walking-6-frames → 250×250 draw size**. Full steps in memory file `project_pixellab_character_framework.md`.

Quick reference:
1. `create_character`: `mode=pro`, `view=low top-down`, `size=48`, description includes "chibi proportions, big head small body"
2. `animate_character`: `template=walking-6-frames`, directions `[south, north, east, west]`
3. Download ZIP → extract to `assets/babysitters/{name}/{dir}/` (idle.png + walk_0-5.png)
4. Wire via `archetypeSpritePaths()` in `PlayScreen`; draw size `250×250`, offset `cx-125, cy-125`

## Build Config

- LibGDX 1.12.1, Java 1.8 compatibility
- Gradle wrapper included, JVM max heap 1500m (`gradle.properties`)
