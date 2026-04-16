# KidsManager — Nursery Rework

## What Was Here Before

The original game had a **static grid + side-panel layout**:
- Left 75%: a 3×6 slot grid (`KidsHolder`) where each kid occupied a fixed cell
- Right 25%: a scrollable menu panel with tabs (Actions, Hire, Course, Options) — `KidsManagerLayout`
- All UI was Scene2D `Table`-based, stacked in rows and columns
- Babysitters existed only as data objects (`Babysitter`), never rendered in the world

It worked but felt like a spreadsheet. No sense of a physical space, no character movement, nothing to watch.

---

## The Rework Goal

Turn the game into a **visual nursery room** where:
- The room background fills the whole screen
- Kids wander freely as sprites, not locked to grid slots
- The babysitter physically walks across the room to perform care actions
- Clicking a kid opens a contextual popup
- The HUD is minimal — just date, money, and speed controls in a corner

---

## What Was Done

### PlayScreen
- Removed `KidsManagerLayout` and all grid/table layout code
- Background (`nursery_bg.png`) now fills the entire viewport (1280×720, `ExtendViewport`)
- Kids spawn at random positions within floor bounds and are `Actor`s on the `Stage`
- Clicking the floor moves the babysitter to that point (obstacle-avoiding steering)
- Left-click a kid → action popup (Play, Feed, Study, etc.)
- Right-click a kid → stats popup (all kid stats in a small window)
- HUD bar at bottom-left: date (white), balance (green), kids balance (green), speed buttons (0x/1x/2x/4x/8x)
- Top 20% of the room is a no-spawn, no-walk zone (reserved for wall/shelf area of the background)

### BabysitterActor
- New `Actor` subclass with 12-sprite animation (4 directions × idle/walk1/walk2)
- Smooth movement: acceleration → cruise → deceleration near target (`SLOW_DOWN_RADIUS`)
- Obstacle avoidance around kids (steers around them when roaming)
- `moveTo(x, y)` — free roam with avoidance
- `moveToAndDo(x, y, Runnable)` — disables avoidance, stops 60px from target, runs callback on arrival

### Kid
- Removed grid offset dependency
- Added 4 `NecessityIcon` actors (food/bath/sleep/spank) that float above the kid when a stat is low
- Icons are clickable — clicking one sends the babysitter to walk over and perform the action
- Position updated in `act()` so hit detection stays correct

### KidsActions
- Refactored to a static utility class
- All actions return `null` on success or an error `String` on failure
- Validation (balance checks, stat checks) centralized here
- Each action has an `*Time` field (e.g. `feedTime = 2f`) — real seconds the action takes once babysitter is next to the kid

### Sprites
- Babysitter sprites extracted from a spritesheet using Python/PIL with numpy bounding-box detection
- White→transparent conversion applied
- Left-facing sprites horizontally mirrored from right-facing source

### GameOverScreen
- Fixed restart bug: now creates a fresh `PlayScreen` and clears all static state on restart

---

## Current State (as of 2026-03-31)

The game is **playable end-to-end**:
- Nursery room renders full-screen with warm wood background
- One baby spawns at game start (more spawn every 7 months)
- Babysitter walks to kid, then a **circular countdown indicator** appears above the kid showing the action icon and filling over `actionTime` seconds; stat effect fires when it completes
- Each action has its own icon (all `buttons/*BtnUp.png`) and its own `actionTime` in `KidsActions`
- `ActionIndicator` uses `ShapeRenderer` for the arc (ends SpriteBatch, draws, resumes)
- Action popup (left-click) and stats popup (right-click, font10, padded) work
- HUD: snow-white background, light green text, speed buttons, bottom-left
- Top 20% of room is no-spawn / no-walk zone
- Game over and restart work correctly

**Known rough edges:**
- Only one babysitter is rendered; hiring a second adds to the data list but no second `BabysitterActor` spawns
- Kids don't wander — they sit at their spawn position
- All 4 necessity icons can show at once with no priority ordering
- Failed actions only log to console, no in-world feedback

---

## Where We're Heading

### Short term
- **Kid wandering AI** — kids slowly drift around the room on their own
- **Multiple babysitter actors** — when you hire a second babysitter, a second `BabysitterActor` spawns
- **Action feedback** — small floating text or color flash when an action succeeds/fails
- **Hire UI** — replace old `HireMenu` with an in-world panel or popup

### Medium term
- **Kid growth visuals** — kids should visually change as they age (already has `grownTexture()` hook)
- **Babysitter assignment** — assign a specific babysitter to a specific kid
- **Sound/music** — `AudioVisual` class exists but is barely used

### Long term
- **Persistence** — save/load game state (currently resets on close)
- **Mobile input** — touch-friendly sizing and tap targets for Android
- **More room areas** — separate zones (sleep corner, play corner, dining area)

---

## Key Files to Know

| File | What it does |
|------|-------------|
| `Screen/PlayScreen.java` | Central hub. Game loop, HUD, popup logic, babysitter movement dispatch |
| `domain/BabysitterActor.java` | In-world babysitter rendering + steering movement |
| `domain/Kid.java` | Kid actor, necessity icons, stat tracking |
| `domain/NecessityIcon.java` | Clickable floating icon above kids |
| `domain/ActionIndicator.java` | Circular countdown arc shown above kid during an action |
| `action/KidsActions.java` | All kid action logic (static methods + `*Time` fields) |
| `view/Fonts.java` | BitmapFont wrappers (PressStart 7/10/12pt) |
| `assets/nursery_bg.png` | Nursery room background |
| `assets/hires/sitter_*.png` | 12 babysitter sprites (4 dirs × 3 frames) |
