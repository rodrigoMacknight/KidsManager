# Billionaires Kids Manager

A roguelike 2D simulation game built with LibGDX where you manage the children of billionaires. 
While you keep the kids fed, clean, and entertained,
their fathers run oil companies and empires — and events from that world spill into your nursery.

## Concept

You play as a babysitter hired to care for children of the ultra-rich. The kids have needs 
(food, bath, sleep, discipline) that degrade over time. You walk across the nursery, perform care actions, 
and try to keep everyone alive.

What sets it apart: the billionaire parents are active in the background. A dad's oil spill makes headlines, 
a hostile takeover closes a factory, a corruption scandal breaks — these events affect kid mood, stats,
and your available resources. You're managing children inside a world that doesn't care about them.

## Game Design Goals

### Core tension
Two kids hungry, one babysitter. 
Which do you save? The game is only interesting when you can't do everything 
— triage and prioritization are the core skill.

### Dad events
Each kid's parent belongs to an industry (oil, finance, media, etc.). 
Random world events tied to that industry create stat modifiers for the kid. 
This is the most original mechanic and the main differentiator from a standard caretaker sim.

### Roguelike structure
- Each run has distinct starting conditions
- Babysitter traits/perks selectable at run start
- Escalating difficulty as more kids arrive and parent events compound
- Meta-progression unlocks between runs

### Money decisions
Hiring a cheap babysitter vs. a reliable one. Spending on kid enrichment vs. saving for emergencies. 
Money should create meaningful tradeoffs, not just be a score.

## Current State (April 2, 2026)

### ✅ Recently Implemented
- **Player trait system** — 12 traits modify player abilities (speed, costs, action times, etc.)
- **Babysitter hiring** — "Hire" button opens dialog, 9 babysitters available with stats
- **Autonomous hired babysitters** — Hired babysitters spawn as AI agents that:
  - Walk around nursery autonomously when idle
  - Check kids every 2 seconds for urgent needs
  - Automatically perform care actions (feed, bathe, sleep)
  - Show action indicators above kids
  - Multiple babysitters coordinate (no duplicate actions on same kid)
  - Work continuously (no stamina limits for now)
- **Hunger system fix** — Flipped to match other stats (100=full → 0=starving)

### Core Gameplay Loop
- Kids spawn randomly every 2-3 minutes (max 10)
- Player-controlled main babysitter (click floor to move)
- Left-click kid → action popup / Right-click → stats popup
- Hired babysitters work autonomously in background
- HUD shows date, balance, speed controls, and Hire button
- Game over when all kids die; restart works correctly

See [`docs/nursery-rework.md`](docs/old/nursery-rework.md) for full technical history and [`memory/project_april2_traits_and_hiring.md`](.claude/projects/C--dev-KidsManager/memory/project_april2_traits_and_hiring.md) for today's implementation details.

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

## Win Condition

**Golden Parachute: Save $750k to Retire**

- **Career length:** 10 years (age 18-28) = 120 months
- **Monthly income (scales with baby count):**
  - Base salary: **$1,000/month**
  - Per-baby bonus: **$500 × number of babies**
  - With 10 babies: $1,000 + ($500 × 10) = **$6,000/month**
  - Total income over 10 years: **~$700k** (as babies ramp up from 1 to 10)
  - Kids allowance: $2,000/month (for kid expenses: doctor, psychiatrist, activities)
- **Win target:** $750,000 in personal savings
- **The challenge:** You need to save ~107% of your total income. Impossible without bonuses/risky plays.

**You MUST:**
- Save aggressively (don't spend on unnecessary kid activities)
- Take risky event choices that offer cash bonuses
- Embezzle from kids' budget when desperate (transfer to personal savings)
- Accept morally questionable deals from billionaire dads
- Find bonus income through blackmail, scandals, performance bonuses
- Balance keeping kids alive vs. personal profit

**Early runs are "learning runs"** — discover which choices pay off, which events are traps. Winning requires mastery + strategic risk-taking + a bit of luck.

**Baby spawn:** New baby every 2-3 minutes (game time), stops at 10 babies. You'll need to hire additional babysitters to manage the chaos.

---

## Babysitter Traits (Starting Perks)

At the start of each run, you choose **1 of 4 random traits** that define your babysitting style. Each trait offers a unique advantage:

1. **Professional Chef** - Feed action is instant (0 seconds)
2. **Social Butterfly** - Kids gain +2 Social per day automatically
3. **Marathon Runner** - Move 75% faster across the nursery
4. **Penny Pincher** - All paid actions cost 50% less
5. **Former EMT** - Doctor visits are free ($0)
6. **Insomniac** - Sleep action takes half the time
7. **Drill Sergeant** - Spank gives double submission boost
8. **Fun Aunt** - Play & Socialize give +50% happiness
9. **Licensed Therapist** - Psychiatrist unlocked from the start
10. **Creative Accountant** - Steal $1k from kids budget to personal savings monthly
11. **Yoga Instructor** - Exercise action takes half the time
12. **Helicopter Parent** - See hidden stats without exams (Mental Health, Fitness, Intelligence, Creativity)

**Strategic depth:** Different traits suit different strategies. Creative Accountant helps reach $750k faster but kids suffer. Marathon Runner enables faster triage. Helicopter Parent removes exam costs.

---

## Ascension Mode (Future Idea)

Inspired by Slay the Spire's ascension system — a difficulty ladder that modifies the base run:

| Ascension | Change |
|---|---|
| 1 | Start with 2 babies instead of 1 |
| 2 | Start with less money ($4000 kids budget instead of $8000) |
| 3 | First event fires at 30s (no grace period) |
| 4 | Stat decay rates increased across the board |
| 5 | Baby spawn interval reduced to 90s |
| ... | Escalating combinations of the above |

**Design goal:** Each ascension level adds exactly one modifier, stacking. Players unlock levels by winning at the previous one. Keeps the base game approachable while giving veterans a real challenge.

*Not implemented — save for after core loop is complete.*

---

## Roguelike Design Elements

### Meta-Progression (Deferred)
Unlock new babysitters, actions, starting perks, and kid types across runs. **For now: everything unlocked** to focus on core gameplay loop. Meta-progression system will be added later.

### Run-Based Structure (Clarification)
Each "career" is a complete run — starts when you're hired, ends on game over (all kids die) or retirement (you quit/get fired after X years). Between runs you'd see unlocks, stats, and start a fresh career with a new billionaire family. Think of it like a Slay the Spire run: self-contained, 30-60 minutes, permadeath within the run, but meta-unlocks persist.

### Meaningful Choices: Events & Dilemmas
**Inspired by Slay the Spire's question mark nodes** — random events that pause the game and force risk/reward decisions:

**Billionaire Dad Events** (industry-tied):
- "Dad's oil company had a spill. Kid is bullied at school. [Accept bad press coverage for $5k] or [Ignore it: -20 happiness for 7 days]"
- "Hostile takeover announced! Dad offers bonus if kids look happy on camera today. [Push kids hard: +$10k, -30 energy all kids] or [Decline]"
- "Corruption scandal broke. Feds might investigate the house. [Hide the pills: unlock Psychiatrist action] or [Don't risk it]"

**Nursery Events** (day-to-day chaos):
- "A kid found Dad's whiskey cabinet. [Let them drink: +50 happiness, -30 health] or [Confiscate: -20 happiness]"
- "Paparazzi outside offering $3k for photos. [Accept:![img.png](img.png) +$3k, random kid gets stressed] or [Refuse]"
- "Nanny agency offers an intern for free for 30 days. [Accept: low-skill helper] or [Decline: keep control]"

**Resource Scarcity Choices**:
- Emergency hospital visit: kid is sick. [Pay $8k for private doctor: instant cure] or [Wait 5 days: kid might die, save money]
- Babysitter salary negotiation: they threaten to quit. [Pay 50% raise] or [Let them leave, scramble solo for 2 weeks]

### Resource Scarcity
Money should be **tight, not abundant**. Key scarcity levers:

1. **Salary vs. Expenses** — Player earns fixed monthly salary, but kid needs cost money (doctor, psychiatrist, enrichment activities). Can't afford to do everything.
2. **Babysitter Hiring** — Cheap babysitters have low stamina/skills (might ignore a kid, act slowly). Expensive ones are reliable but drain your budget. Can only afford 1-2 at a time.
3. **Emergency Fund** — Unexpected events (kid hospitalized, lawsuit from a parent, broken equipment) cost $5k-$15k. Do you keep a reserve or spend on enrichment?
4. **Time Scarcity** — Only one babysitter, multiple kids with simultaneous needs. You physically can't reach everyone. Triage is forced, not optional.

### RNG with Agency
**Random, but you control the outcome:**

- **Event Choice Trees** — Random event pops up, but YOU decide the response. No "bad RNG screwed me" — you picked the risky option.
- **Kid Personality Traits** (rolled at spawn) — Kid might be "Bratty" (hunger decays faster) or "Sickly" (health fragile). You see the trait immediately and adapt strategy.
- **Babysitter Quirks** — When hiring, each babysitter has a random perk/flaw. "Fast Walker" (moves 50% faster) or "Lazy" (actions take 25% longer). You choose whether to hire them knowing the tradeoff.
- **Dad Industry Assignment** — Each kid's parent has a random industry (oil, finance, media, tech). You see it upfront and know what event types to expect.

### Real-Time Adaptation (Not Card-Based)
Unlike Slay the Spire's turn-based card combat, this is **real-time crisis management**:

- **Pause on Events** — When a dilemma pops up, game pauses (like current dialogs). You read the situation, pick an option, then resume the chaos.
- **Timed Consequences** — "Dad's bonus offer expires in 10 in-game days" — event creates a ticking clock, then resolves automatically if ignored.
- **Spatial Decisions** — Some events might be location-based: "A kid is throwing a tantrum in the playroom. [Go calm them: walk across nursery, spend 20s] or [Ignore: -10 happiness]"
- **Compound Chaos** — Multiple events can stack (oil spill + kid sick + babysitter threatens to quit) — managing overlapping crises is the core challenge.

### Escalating Difficulty
- **More kids over time** — New baby every 2-3 minutes (current system). 1 kid is easy, 5 kids is chaos.
- **Dad events increase** — Early game: 1 event per week. Late game: 3+ events per week, more severe consequences.
- **Stat decay accelerates** — Older kids have more complex needs (school stress, social pressure), not just hunger/bath.
- **Budget tightens** — Early salary is comfortable, but costs scale faster than income. Late game is constant financial stress.

---

## Next Steps: Implementation Roadmap

To make the full win condition work, implement these systems in order:

### Phase 1: Core Economy (Foundation)
1. **Player class initialization**
   - Set starting age to 18
   - Track age progression (increment yearly)
   - Game over at age 28 (10 year limit) if not won
2. **Monthly income system**
   - Player gets **$1k base + $500 per baby** each month (day 1 of month)
   - Kids budget gets $2k allowance each month
   - Add visual feedback when payments arrive
3. **Expense tracking**
   - Doctor, Psychiatrist, activities cost money
   - Deduct from kids budget first
   - Show "Insufficient funds" warning if kids budget depleted
   - Option to pay from personal savings (hurts win condition)

### Phase 2: Event System (Core Roguelike Loop)
1. **Event data structure**
   - Event text, choices (2-3 options per event)
   - Each choice has: money impact, stat changes, unlock conditions
2. **Billionaire dad events** (pause game, show dialog)
   - Oil spill, hostile takeover, corruption scandal
   - Choices offer money vs. kid happiness tradeoffs
   - Pool of 10-15 events, randomly triggered
3. **Event frequency system**
   - Week 1-4: 1 event per in-game week
   - Week 5-8: 2 events per week
   - Week 9+: 3+ events per week (escalating chaos)
4. **Bonus income opportunities**
   - Events that offer $5k-$20k for risky choices
   - "Embezzle from kids budget" option (transfer $5k to personal savings, -20 happiness all kids)
   - Performance bonuses (all kids alive at year-end = $10k)

### Phase 3: Babysitter Hiring System
1. **Hire menu** (accessible from HUD button)
   - Show available babysitters with stats
   - Salary cost (deducted monthly from kids budget)
   - Hire/fire functionality
2. **Multiple babysitters on screen**
   - Each babysitter is a BabysitterActor instance
   - Assign tasks independently
   - Different movement speeds, action times (based on hire stats)
3. **Babysitter AI** (if not player-controlled)
   - Auto-respond to urgent need icons
   - Prioritize kids below critical thresholds

### Phase 4: Kid Stat Unlocks (Exams)
1. **Exam action** (unlocked at age 5+)
   - Costs $500 from kids budget
   - Reveals Mental Health, Fitness, Intelligence, Creativity
   - One-time unlock per kid
2. **Update stats panel**
   - Show "??" until exam taken
   - After exam, show actual values

### Phase 5: Polish & Balance
1. **Win/lose screens**
   - Win: $750k retirement dialog ✓ (done)
   - Lose: All kids dead ✓ (done)
   - Lose: Age 28 reached without $750k (add this)
2. **Difficulty tuning**
   - Adjust event reward amounts
   - Balance stat decay rates vs. action costs
   - Playtest to ensure $750k is achievable but hard
3. **Meta-progression** (future)
   - Track total career wins
   - Unlock starting perks between runs
   - Unlock new babysitters, event types

### Quick Wins (Immediate Impact)
- ✓ Baby spawn stops at 10 kids
- ✓ Win condition check ($750k triggers victory)
- ✓ Babysitter trait effects (10/12 traits fully working)
- ✓ Babysitter hiring system with autonomous AI
- ✓ Hunger system fixed (100 → 0 direction)
- **TODO:** Trait selection UI at game start (currently hardcoded in PlayScreen)
- **TODO:** LICENSED_THERAPIST + HELICOPTER_PARENT traits (need UI changes)
- **TODO:** Add "Age 28 Game Over" check
- **TODO:** Add visual feedback for monthly salary (floating text "+$1k + $500 per baby")
- **TODO:** Add "Days until next payment" counter in HUD

---

## Build & Run

```bash
# Desktop (main dev target)
./gradlew desktop:run

# Android
./gradlew android:assembleDebug
```

## Distributable Executable (no Java required)

Produces `dist/KidsManager/KidsManager.exe` bundled with its own JRE — share the whole `dist/KidsManager/` folder.

Requires JDK 17 (Eclipse Adoptium). Run from repo root:

```powershell
# 1. Build fat JAR
$env:JAVA_HOME = "C:/Program Files/Eclipse Adoptium/jdk-17.0.17.10-hotspot"
./gradlew desktop:dist

# 2. Package with bundled JRE (delete old output first if it exists)
Remove-Item -Recurse -Force dist/KidsManager -ErrorAction SilentlyContinue
& "C:/Program Files/Eclipse Adoptium/jdk-17.0.17.10-hotspot/bin/jpackage" `
  --type app-image `
  --name "KidsManager" `
  --input desktop/build/libs `
  --main-jar desktop-1.0.jar `
  --main-class com.mygdx.kidsmanager.DesktopLauncher `
  --dest dist
```

Output: `dist/KidsManager/KidsManager.exe` (zip the `dist/KidsManager/` folder to share).

## Stack

- LibGDX 1.12.1 — Java, Scene2D for world entities
- Desktop (LWJGL3) and Android targets
- No persistence yet — state resets on close

---

## Ideas & Priorities

### Ideas
- Mexer na base (rework foundation/structure)
- Escolher bilionario com atributos diferentes (choose billionaire with different attributes)

### Completed
- ✅ Contratar babá (hired babysitters with AI) — April 2, 2026

### Next Priorities
1. **Trait selection UI** — Let player choose trait at game start (currently hardcoded)
2. **Event system** — Billionaire dad events (oil spill, scandals, etc.)
3. **Balance babysitter efficiency** — Most have efficiency=80, one has 2 (unbalanced)
4. **Age 28 game over** — End run when player reaches age limit
5. **Kid wandering** — Make kids walk around nursery (not just static)