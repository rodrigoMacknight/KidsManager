# Gameplay Layers — Billionaires Kids Manager

A three-layer design where each layer builds on top of the previous.
Neglect a lower layer and the upper layers become impossible to maintain.

---

## Layer 1 — Survival Loop (Daily)
**Stats:** Health, Hunger, Hygiene, Energy, Submission

This is the core game. Runs every in-game day. If you fail here, the kid dies.

- **Hunger** decays daily. Low hunger drains health and happiness.
- **Hygiene** decays daily. Low hygiene drains health and happiness.
- **Energy** decays daily. Zero energy blocks all actions.
- **Submission** is required to perform any action. Decays when actions are done, restored by spanking.
- **Health** reaches 0 → kid dies.

Actions: Bathe, Feed, Sleep, Spank.

The game is already unforgiving at this layer. You must juggle multiple kids
with limited babysitter time and money.

---

## Layer 2 — Well-being Loop (Weekly pressure)
**Stats:** Happiness, Mental Health, Social

These stats don't kill the kid directly, but sustained neglect triggers dark events
and makes Layer 1 harder to manage.

- **Happiness** drains submission passively each day (unhappy kids misbehave more).
  Low happiness also speeds up energy decay.
  → Sustained low happiness: kid starts self-harming (extra health drain).
  → Sustained very low happiness + low mental health: suicide event.

- **Mental Health** when low doubles submission loss per action (kid is harder to control).
  Very low mental health: random tantrum events — kid refuses actions even with enough submission.
  → Sustained overdose on video games + no social: autism diagnosis (socialize costs 2x, half effect).

- **Social** decays 1 point per day passively.
  Low social makes happiness drain faster (loneliness compounds unhappiness).
  → Sustained very low social: incel pipeline status.
  → Incel reaching adulthood with low mental health: school shooting future event.

Actions: Play with Kid, Socialize, Play Video Game.
These are free or cheap at base, but shop upgrades raise cost and effectiveness.

---

## Layer 3 — Skills Loop (Long-term investment)
**Stats:** Intelligence, Fitness, Creativity

These don't affect survival. They are the payoff layer — the reason you keep kids alive.
High skills unlock better career outcomes, passive income events, and money returns.
Skills are raised slowly by their actions (Study, Exercise, Music) and can be boosted by
shop upgrades and random positive events.

---

### Intelligence

**Passive effects while growing:**
- Reduces study cost slightly per 20 points (smarter kids absorb more per session).
- Above 70: study gives +8 instead of +5 per session.

**Shop upgrades:**
- *Private Tutor* — study action time -30%, cost +$60/use.
- *Prep School Enrollment* — intelligence passively gains +1 every 3 days (monthly fee).
- *SAT Prep Course* — one-time purchase, +15 intelligence immediately.

**Triggered events (random, weighted by intelligence level):**
- *Science Fair Win* — small cash prize, +5 intelligence. "The judges were impressed. You were not."
- *Skipped a Grade* — intelligence +10, energy decay +10% (more pressure).
- *Academic Scholarship Offer* — player choice: accept (free tuition, steady future income) or decline.
- *Nervous Breakdown* (intelligence > 80, happiness < 30) — intelligence -20, big psychiatric bill.

**Intelligence Subtrees (chosen at adulthood or triggered by events):**

> The subtree is not chosen by the player directly — it emerges from the kid's full stat profile.
> Intelligence is the gate; the secondary stats determine which branch.

#### 🩺 Medicine
- Trigger: high intelligence + decent fitness + decent social.
- Career: Doctor. Slow start (years of residency = no income for a while), then steady monthly passive income.
- Events: *Malpractice Suit* (random money loss), *Celebrity Patient* (big payout).
- Flavor: *"[Name] became a doctor. You're not sure if that's impressive or just expensive."*

#### ⚖️ Law
- Trigger: high intelligence + high social + decent mental health.
- Career: Lawyer. Immediate income, lower ceiling than medicine.
- Special mechanic: **Tax Evasion Defense** — once per year, the lawyer kid can reduce your tax events by 50%.
  Also: if you get hit by a random money-loss event, small chance the lawyer "handles it" and negates it entirely.
- Events: *Big Case Win* (windfall), *Scandal* (reputation hit, income pause).
- Flavor: *"[Name] is a lawyer now. He calls every Sunday to remind you."*

#### 💼 Entrepreneurship
- Trigger: high intelligence + high creativity OR high intelligence + high social.
- Career: Entrepreneur. Requires upfront investment from the player (seed money event).
- High risk, highest ceiling. Monthly income wildly volatile — big wins and big crashes.
- Events: *Series A Funding* (huge windfall), *Startup Fails* (loses all invested seed money),
  *Acquihire* (medium payout, stable after), *IPO* (jackpot, rare).
- Flavor: *"[Name] is disrupting something. You're not sure what."*

#### 💻 Tech / Engineer
- Trigger: high intelligence + low social.
- Career: Software Engineer. Reliable, boring, steady monthly income. No events, no drama.
- Special: if kid is also a cryptobro, monthly income is replaced by random volatile crypto swings.
- Flavor: *"[Name] works remotely. You haven't seen him in three years."*

---

### Fitness

**Passive effects while growing:**
- Above 40: energy decays 10% slower.
- Above 70: exercise action no longer drains energy.
- Above 85: kid can perform two actions per babysitter visit (has the stamina for it) — *not yet designed, flag for later.*

**Shop upgrades:**
- *Home Gym* — exercise action time -25%, cost +$50/use.
- *Personal Trainer* — fitness gains +50% per exercise session (monthly salary cost).
- *Protein Shakes* — passive +1 fitness every 5 days, but hunger decays slightly faster.

**Triggered events:**
- *Local Sports Podium* — small cash prize, +5 fitness. "He beat a kid half his size. You're proud."
- *Injury* (fitness > 60, random) — fitness -15, doctor visit mandatory. "He overtrained. Classic."
- *Talent Scout Visit* — player choice: sign with an agency (future career fast-tracked) or decline.
- *Gym Bro Status* (fitness > 85, intelligence < 20) — study permanently locked, energy never depletes.

**Career outcomes:**
- *Pro Athlete* — volatile income. Endorsement deal events (big) and injury events (lose income temporarily).
- *Personal Trainer* — steady low income, but very low overhead.
- *Fitness Influencer* — if social is also high, merges with influencer track (see Social).

---

### Creativity

**Passive effects while growing:**
- Above 30: generates +1 happiness/day passively.
- Above 60: music action also gives +5 happiness in addition to creativity.
- Above 80: happiness bonus from music doubles.

**Shop upgrades:**
- *Art Supplies* — music/play actions give +3 extra creativity per use.
- *Music Lessons* — music action time -25%, creativity gains +50%.
- *Recording Studio Session* — one-time purchase, triggers a creativity event immediately.

**Triggered events (the chaotic ones):**
- *TikTok Goes Viral* (creativity > 60, social > 50) — one-time big cash windfall.
  Flavor: *"[Name] posted a video. 40 million people watched. You still don't understand it."*
- *Trap Song Blows Up* (creativity > 70, social > 40, mental health low) —
  large payout, but mental health drops further. The music was about his pain.
  Flavor: *"The critics called it 'raw.' You called it 'concerning.'"*
- *Indie Movie — Weird French Award* (creativity > 80, social < 30) —
  zero money, but +prestige (future events have better outcomes). The movie is 4 hours long with no dialogue.
  Flavor: *"It won the Palme d'Or at a festival you've never heard of. The trophy is a fish."*
- *Art Gallery Exhibition* (creativity > 75) — moderate one-time payout, happiness boost.
- *Starts a Band* (creativity > 85, happiness < 40) — happiness +10 for the kid, noise penalty to others.
- *Gets Cancelled* (creativity > 80, social > 70) — income pause for 1 month, happiness drops.
  Flavor: *"[Name] said something. The internet did not approve."*

**Career outcomes:**
- *Artist / Painter* — low base income, occasional auction windfall events.
- *Musician* — irregular income, highest variance of all careers.
- *Director / Filmmaker* — medium income, prestige events that boost other kids' outcomes.
- *Content Creator* — if social is also high, merges into influencer track.

---

## Career Outcome Summary

| Intelligence | Fitness | Creativity | Social | Career |
|---|---|---|---|---|
| High | — | — | High | Lawyer |
| High | Medium | — | Medium | Doctor |
| High | — | High | — | Entrepreneur |
| High | — | — | Low | Tech Engineer |
| — | High | — | — | Pro Athlete |
| — | High | — | High | Fitness Influencer |
| — | — | High | Low | Filmmaker / Artist |
| — | — | High | High | Musician / Creator |
| High | — | — | High (+ low mental) | Influencer (chaos) |
| High (+ low social) | — | — | Low | Cryptobro |
| All low | — | — | — | NEET (costs you monthly) |
| Balanced all | — | Balanced | Balanced | Entrepreneur (best case) |

---

## Layer Interactions

- Layer 1 failure (kid dies) → all Layer 3 investment is lost.
- Layer 2 neglect makes Layer 1 harder (submission drops, energy decays faster).
- Layer 3 passively feeds back into Layer 1/2: fitness slows energy decay, creativity boosts happiness.
- Neglected Layer 2 can permanently cap Layer 3 outcomes — the incel, gym bro, and nervous breakdown
  paths lock out the high-value careers.
- The late game goal is having multiple kids with complementary careers:
  a lawyer reducing losses, a doctor providing steady income, an entrepreneur swinging for the jackpot.
