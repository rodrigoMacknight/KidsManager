# Archetype & Skill Tree System

Replaces the old single-trait-at-start system. Player chooses one of 3 archetypes at game start, then unlocks traits during the run.

---

## Core Rules

- **3 archetypes**, each with **21 traits** (7 early / 7 mid / 7 late).
- At game start: pick archetype + pick your **first trait** (from Tier 1).
- During the run: unlock **7 more traits** (8 total out of 21).
- **Tier gates:** Tier 1 is always available. Tier 2 unlocks after 3 traits. Tier 3 unlocks after 6 traits.
- You can always pick from any unlocked tier — don't have to exhaust Tier 1 before picking Tier 2.

## Unlock Mechanic — Happiness Bar

Each kid at 100% happiness contributes to a shared **"Fulfillment" bar**. More kids at max happiness = faster fill. When the bar fills, you pick a new trait from your archetype's available pool.

- The bar is visible on the HUD.
- Only living kids with exactly 100 happiness count.
- 1 kid at 100% = slow progress. 5 kids at 100% = 5x faster.
- Bar should take roughly ~60-90 in-game days with 1 happy kid to fill. Tunable.
- After picking a trait, the bar resets.

This creates a feedback loop: keeping kids happy is the key to getting stronger, which helps you keep kids happier. Neglectful players (especially Schemers) have to work harder for their unlocks — intentional tension.

---

## The Three Archetypes

---

### 1. THE NURTURER
*"Every child deserves to be loved."*

You genuinely care. Your strength is keeping kids alive, healthy, and happy. Three build paths: keep them healthy (Healer), keep them happy (Empath), or handle more of them (Multitasker).

#### Tier 1 — Early (available from start)

| # | Trait | Effect | Build |
|---|---|---|---|
| 1 | Gentle Hands | Bath action also heals +5 HP | Healer |
| 2 | Immune Boost | Kids lose health 30% slower per day | Healer |
| 3 | Home Remedies | Doctor visits cost 50% less | Healer |
| 4 | Warm Smile | New kids start with +20 happiness | Empath |
| 5 | Soft Touch | Play action gives +50% happiness | Empath |
| 6 | Quick Hands | All player actions take 20% less time | Multitasker |
| 7 | Double Shift | Hired babysitters take 20% less time per action | Multitasker |

#### Tier 2 — Mid (unlocks after 3 traits)

| # | Trait | Effect | Build |
|---|---|---|---|
| 8 | Diagnosis | See hidden stats without doctor exams (mental, fitness, int, creativity) | Healer |
| 9 | First Aid | Kids below 30 HP lose health 50% slower per day | Healer |
| 10 | Clean Freak | Hygiene degrades 50% slower | Healer |
| 11 | Safe Space | Self-harm status is completely blocked | Empath |
| 12 | Group Therapy | Socialize gives +10 extra happiness | Empath |
| 13 | Emotional Armor | Happiness degrades 30% slower per day | Empath |
| 14 | Efficient Routine | Feed and Bath take 30% less time, for you and babysitters | Multitasker |

#### Tier 3 — Late (unlocks after 6 traits)

| # | Trait | Effect | Build |
|---|---|---|---|
| 15 | Guardian Angel | Dark statuses take 20 more days of neglect to trigger | Empath |
| 16 | Miracle Worker | Revive one dead kid per run (one-time use) | Healer |
| 17 | Crowd Control | Max kids up to 13. Kids budget gets +$200/mo per living kid | Multitasker |
| 18 | Assembly Line | You and your babysitters walk 60% faster | Multitasker |
| 19 | Sanctuary | ALL stat degradation reduced by 25% globally | Healer |
| 20 | Unconditional Love | Kids with 80+ happiness lose no Submission when cared for | Empath |
| 21 | Second Wind | A dying kid bounces back with 25 HP, fed and calm (once per kid) | Healer |

---

### 2. THE INVESTOR
*"It's not about the kids — it's about the portfolio."*

You're here for the money. Kids are assets, babysitters are employees. Three build paths: raw income (Tycoon), cheap labour (Optimizer), or exploiting Elon events (Gambler).

#### Tier 1 — Early (available from start)

| # | Trait | Effect | Build |
|---|---|---|---|
| 1 | Silver Tongue | Starting salary is +$500/mo | Tycoon |
| 2 | Side Hustle | Earn $200 per living kid per month | Tycoon |
| 3 | Penny Pincher | All paid actions cost 40% less | Tycoon |
| 4 | Bulk Discount | Babysitter salaries are 25% lower | Optimizer |
| 5 | Intern Program | First babysitter hired is free (no salary ever) | Optimizer |
| 6 | Budget Analyst | See full income/expense breakdown in HUD tooltip | Optimizer |
| 7 | Lucky Break | First Elon event of the run is always positive | Gambler |

#### Tier 2 — Mid (unlocks after 3 traits)

| # | Trait | Effect | Build |
|---|---|---|---|
| 8 | Portfolio Growth | Personal savings grow +3% per month (compound interest) | Tycoon |
| 9 | Golden Parachute | No money penalty when a kid dies | Tycoon |
| 10 | HR Expert | Babysitters start with +3 stamina | Optimizer |
| 11 | Performance Review | Babysitters gain +1 permanent stamina every 30 days | Optimizer |
| 12 | Outsource | Babysitters can handle 3 assigned kids instead of 2 | Optimizer |
| 13 | Inside Info | Preview Elon event outcomes before choosing | Gambler |
| 14 | Compound Interest | Unspent kids budget earns +5% per month | Tycoon |

#### Tier 3 — Late (unlocks after 6 traits)

| # | Trait | Effect | Build |
|---|---|---|---|
| 15 | Corner Office | All salary increases are +75% bigger | Tycoon |
| 16 | High Roller | Elon event rewards doubled (penalties doubled too) | Gambler |
| 17 | Market Manipulation | Trigger a favorable Elon event on demand (90-day cooldown) | Gambler |
| 18 | Trust Fund | Each living kid generates $500/mo passive income | Tycoon |
| 19 | Hostile Takeover | Instantly hire any babysitter for free (one-time use) | Optimizer |
| 20 | Friends in High Places | Veto any one Elon event per run (one-time use) | Gambler |
| 21 | Early Retirement | Win threshold reduced from $750k to $500k | Tycoon |

---

### 3. THE SCHEMER
*"Rules are for people who can't think of something better."*

You bend the system. Morally gray, manipulative, high-risk. Three build paths: control through submission (Manipulator), exploit the system for money (Hustler), or break game rules (Saboteur).

#### Tier 1 — Early (available from start)

| # | Trait | Effect | Build |
|---|---|---|---|
| 1 | Iron Fist | Spank gives +50% submission boost | Manipulator |
| 2 | Fear Factor | All kids gain +3 submission per day passively | Manipulator |
| 3 | Obedience Training | Kids with 70+ Submission: every action takes 25% less time | Manipulator |
| 4 | Creative Accounting | Skim $500/mo from kids budget to personal savings | Hustler |
| 5 | Fake References | Babysitters work for 25% less salary | Hustler |
| 6 | Thick Skin | Unpaid babysitters wait 1 extra month and never add a hiring fee | Saboteur |
| 7 | Shortcuts | Your actions take half the time, but have 20% less effect | Saboteur |

#### Tier 2 — Mid (unlocks after 3 traits)

| # | Trait | Effect | Build |
|---|---|---|---|
| 8 | Stockholm Syndrome | Spank doesn't hurt Health or Mental Health of kids with 50+ Submission | Manipulator |
| 9 | Broken Spirit | Kids with 90+ Submission never trigger dark statuses | Manipulator |
| 10 | Insurance Fraud | Collect $3,000 when a kid dies | Hustler |
| 11 | Phantom Employee | Add a fake babysitter to payroll — pocket $1k/mo | Hustler |
| 12 | Overcharge Elon | Kids budget income +20%, but action costs +10% | Hustler |
| 13 | Blackmail Material | Babysitters pay you $2k when fired (once each, after 1 month of work) | Saboteur |
| 14 | Puppet Master | Babysitters also play with kids whose Happiness is 80 or less | Saboteur |

#### Tier 3 — Late (unlocks after 6 traits)

| # | Trait | Effect | Build |
|---|---|---|---|
| 15 | Scapegoat | When a kid dies, a babysitter takes the blame and Elon pays you $2k | Saboteur |
| 16 | Embezzlement Ring | Creative Accounting scales to $2k/mo | Hustler |
| 17 | Child Labor | Kids with >80 submission generate $300/mo income | Manipulator |
| 18 | Master Plan | Pick 2 more Tier 1 or 2 traits right now, above the limit | Saboteur |
| 19 | Plausible Deniability | Dark statuses have no side effects and never reach your record | Saboteur |
| 20 | Underground Network | Opens a black market in Shop > Services (1 item every 30 days) | Saboteur |
| 21 | Kingpin | Money and bonuses from your Schemer traits are 50% bigger | Hustler |

---

## Game Flow

```
Game Start
    |
    v
[Choose Archetype] — 3 big cards: Nurturer / Investor / Schemer
    |
    v
[Choose First Trait] — pick 1 from Tier 1 (7 options)
    |
    v
[Game Begins] — first kid spawns, happiness bar appears on HUD
    |
    v
[During Play] — keep kids at 100% happiness to fill the bar
    |
    v
[Bar Full] — pick next trait from unlocked tiers
    |                Tier 1: always available
    |                Tier 2: after 3 total traits
    |                Tier 3: after 6 total traits
    |
    v
[Repeat 7 more times] — 8 traits total per run
    |
    v
[Game Over / Win] — final stats show archetype + all unlocked traits
```

## Happiness Bar Tuning

| Happy kids | Approx. days to fill | Notes |
|---|---|---|
| 1 kid at 100% | ~80 days | Slow — early game with 1 kid |
| 2 kids at 100% | ~40 days | Reasonable early pace |
| 3 kids at 100% | ~27 days | Mid-game sweet spot |
| 5 kids at 100% | ~16 days | Fast — reward for good play |
| 0 kids at 100% | never | Bar doesn't move — forces you to care |

---

## Image Generation Plan

Use **Stable Diffusion locally** (ComfyUI or A1111/Forge) with the RTX 5070. Download a pixel art LoRA from CivitAI for consistent game icon style. A1111/Forge has built-in batch prompt mode — paste all prompts and generate in one go. See `docs/chatgptImagePrompt.md` for all prompts.

Total images needed: 3 archetype cards + 63 trait icons = 66 images.

## Implementation Plan

### New files needed:
- `domain/Archetype.java` — enum: NURTURER, INVESTOR, SCHEMER (with display name, description, flavor)
- `domain/Trait.java` — enum or class: all 63 traits, each with archetype, tier, name, description, build tag
- `domain/TraitTree.java` — holds player's archetype + unlocked traits + happiness bar state

### Files to modify:
- `Player.java` — replace `BabysitterTrait trait` with `TraitTree traitTree`
- `PlayScreen.java` — replace all `player.trait == BabysitterTrait.X` checks with `player.traitTree.has(Trait.X)`
- `PlayScreen.java` — add happiness bar to HUD, add bar fill logic to daily update
- `PlayScreen.java` — show() flow: archetype selection → first trait → game start
- `Dialogs.java` — replace `showTraitSelectionDialog` with archetype selection + trait picker
- `GameOverScreen.java` — show archetype + all unlocked traits in summary
- `KidsActions.java` — update all trait checks
- Save/load — serialize archetype + unlocked trait list + bar progress
- `BabysitterTrait.java` — DELETE (replaced by new Trait system)
