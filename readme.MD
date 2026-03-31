# Billionaires Kids Manager

A roguelike 2D simulation game built with LibGDX where you manage the children of billionaires. While you keep the kids fed, clean, and entertained, their fathers run oil companies and empires — and events from that world spill into your nursery.

## Concept

You play as a babysitter hired to care for children of the ultra-rich. The kids have needs (food, bath, sleep, discipline) that degrade over time. You walk across the nursery, perform care actions, and try to keep everyone alive.

What sets it apart: the billionaire parents are active in the background. A dad's oil spill makes headlines, a hostile takeover closes a factory, a corruption scandal breaks — these events affect kid mood, stats, and your available resources. You're managing children inside a world that doesn't care about them.

## Game Design Goals

### Core tension
Two kids hungry, one babysitter. Which do you save? The game is only interesting when you can't do everything — triage and prioritization are the core skill.

### Dad events
Each kid's parent belongs to an industry (oil, finance, media, etc.). Random world events tied to that industry create stat modifiers for the kid. This is the most original mechanic and the main differentiator from a standard caretaker sim.

### Roguelike structure
- Each run has distinct starting conditions
- Babysitter traits/perks selectable at run start
- Escalating difficulty as more kids arrive and parent events compound
- Meta-progression unlocks between runs

### Money decisions
Hiring a cheap babysitter vs. a reliable one. Spending on kid enrichment vs. saving for emergencies. Money should create meaningful tradeoffs, not just be a score.

## Current State

The nursery room is fully playable:
- Kids spawn and display need icons when stats drop
- Babysitter walks across the room and performs timed actions (circular countdown indicator)
- Left-click kid → action popup / Right-click → stats popup
- HUD shows date, balance, and speed controls
- Game over when all kids die; restart works correctly

See [`docs/nursery-rework.md`](docs/nursery-rework.md) for full technical history and roadmap.

## Design Feedback

The core loop is solid and the premise is genuinely funny/original.

### What works conceptually
- The absurdist contrast (billionaire neglect + you as the overwhelmed caretaker) is a strong hook
- The babysitter physically walking to act is already more engaging than most stat-manager games
- Roguelike framing gives natural replay

### What's missing for it to feel like a game, not a sim

**1. Player decisions with tradeoffs**
Right now you react to need icons. That's triage, not strategy. You need moments where you can't do everything — e.g. two kids hungry, one babysitter. Which kid do you save? That tension is what makes roguelikes fun.

**2. The billionaire dad events aren't in yet**
That's actually the most original idea and it doesn't exist in the code yet. "Dad's oil spill makes headlines → kid gets bullied → happiness drops faster for 3 days" — events like that would make this feel unique. Without them it's a reskinned Tamagotchi.

**3. Roguelike elements are absent**
- No runs with distinct starting conditions
- No unlockable babysitters/perks
- No meta-progression between runs
- No escalating difficulty curve

**4. Money has no interesting decisions**
You earn/pay but there's no "do I hire the expensive reliable babysitter or risk the cheap one?" type choice.

### Quick wins that would make it feel alive
- Kid wandering (already in the roadmap) — static kids feel dead
- One random event per in-game week tied to the dad's industry
- A simple perk system on game start (pick a babysitter trait)

The bones are good. The billionaire-world satire angle is what sets it apart — lean into it hard.

---

## Build & Run

```bash
# Desktop (main dev target)
./gradlew desktop:run

# Android
./gradlew android:assembleDebug
```

## Stack

- LibGDX 1.12.1 — Java, Scene2D for world entities
- Desktop (LWJGL3) and Android targets
- No persistence yet — state resets on close
