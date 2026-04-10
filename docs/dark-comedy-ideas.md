# Dark Comedy Ideas — Billionaires Kids Manager

> This is a living doc for dark humor mechanics, events, and outcomes.
> Nothing here is implemented yet. Add freely.

---

## Unhappiness Spiral

### Self-Harm
- If `happiness < 20` for several consecutive days, the kid starts hurting itself.
- Mechanically: passive health drain on top of normal decay.
- Floating label: *"[Name] is going through a phase."*
- Visual cue: kid sprite gets a bandage or emo haircut overlay.

### Suicide
- If `happiness < 15` AND `mentalHealth < 15` sustained for long enough, the kid ends itself.
- Not just death — a specific death type with its own flavor text and tombstone variant.
- Event dialog: *"[Name] left a note. It was mostly complaints about you."*
- Babysitter comment: *"I saw the signs. I just didn't care enough."*

---

## Video Game Overdose

### Autism (Too Much Screen Time)
- If the kid plays video games excessively (action spammed repeatedly) AND `social < 20`:
- Status: **DIAGNOSED** — flavor text: *"[Name] has been formally assessed. The iPad did not help."*
- Mechanic: socialize action now costs 2x and gives half the social bonus. Mental health stays high though — they're fine, just unreachable.
- Babysitter comment: *"He lined up all his toys by color. I didn't say anything."*
- Visual: kid sprite gets noise-cancelling headphones overlay.

---

## Social Deprivation

### Incel Pipeline
- If `social < 10` for a long time (weeks of in-game time), the kid enters the **Incel State**.
- Mechanically: submission randomly spikes (obedient but seething), happiness permanently capped at 40.
- Visual: fedora overlay on the kid sprite.
- Flavor text on hover: *"[Name] has opinions about women now."*

### School Shooting (Future Event)
- If the kid reaches adulthood as an incel with low mental health, a **Future Event** fires.
- Screen goes dark. Text: *"[Name] came back to visit. He brought friends."*
- Game consequence: random money penalty, reputation hit, one babysitter quits immediately.
- Newspaper headline style popup: *"Local Billionaire's Child 'Seemed Fine,' Say Parents Who Never Checked."*

---

## Intelligence Gone Wrong

### Nervous Breakdown (Gifted Kid)
- If `intelligence > 80` but `happiness < 30` for sustained period:
- Event: *"[Name] had a breakdown at their prep school. The tutor is suing."*
- Consequence: intelligence drops 20, big money penalty, psychiatric cost doubles temporarily.

### Cryptobro
- If `intelligence > 70` AND `social < 20` AND kid reaches teen stage:
- Status: **CRYPTOBRO** — happiness high, but passively drains your `kidsBalance` on random days.
- Flavor text: *"[Name] just explained blockchain to the babysitter for 45 minutes."*

### Techbro (Silicon Valley Pipeline)
- High intelligence, low creativity, low social → adult outcome.
- Event: *"[Name] dropped out of college to 'disrupt the industry.' He needs seed money."*
- Player choice: fund him (chance of big payout OR big loss) or ignore him (he cuts you off).

---

## Fitness Gone Wrong

### Gym Bro / Meathead
- If `fitness > 85` AND `intelligence < 20`:    
- Status: **GYM BRO** — energy never depletes, but study action is permanently locked.
- Floating label when trying to study: *"[Name] doesn't skip leg day, or books."*
- Babysitter comment: *"I tried reading to him. He asked if books had protein."*

### Obesity Event
- If `hunger` is kept constantly at 100 AND `fitness < 20` for too long:
- Event: *"[Name] can no longer reach the floor."*
- Penalty: bathe and exercise actions take 2x longer. Kid sprite gets wider.

---

## Social Overload

### Influencer (Too Social, Not Smart)
- If `social > 90` AND `intelligence < 30`:
- Status: **INFLUENCER** — happiness high, but monthly expenses increase (sponsorship deals, ring lights, etc.)
- Flavor text: *"[Name] has 2 million followers and nothing to say."*
- Mechanic: once per month, chance of a "brand deal" that gives money, OR a "cancel event" that costs reputation and money.

---

## Submission Gone Wrong

### Yes-Man
- If `submission` is kept at 100 for too long (never allowed to disobey):
- Status: **YES-MAN** — can no longer refuse ANY action, but actions cost more (kid doesn't push back, just breaks).
- Flavor text: *"[Name] agrees with everything. Even that. Even THIS."*

### Stockholm Syndrome
- If the kid is spanked more than N times AND submission stays high:
- Event: *"[Name] has started to enjoy it."*
- Mechanic: spank now raises happiness slightly. Just a little. Just enough to be disturbing.

---

## Hygiene Gone Wrong

### Untouchable
- If `hygiene < 5` for too long:
- Event: *"The babysitter refuses to go near [Name]."*
- Mechanic: babysitter skips this kid entirely for one in-game week. All their stats decay unchecked.
- Floating label on the babysitter: *"Not worth the hazard pay."*

---

## Creativity Gone Wrong

### Starts a Band
- If `creativity > 85` AND `happiness < 40`:
- Event: *"[Name] started a band. They practice at 2am."*
- Mechanic: random happiness boost to the kid, but random happiness penalty to OTHER kids (noise).
- Player can pay to "soundproof the room" — one-time shop upgrade.

---

## Meta / Fourth Wall

- If you let ALL kids die: game over screen reads *"You've done it. A completely child-free household. Congratulations, I guess."*
- If you hire every babysitter at once: one of them quits immediately. Dialog: *"There's not enough kids for all of us. I have dignity."*
- If you buy every shop upgrade: a new one appears called **"More Stuff"**. It does nothing. It costs $10,000.

---

## Ideas Backlog (Unpolished)

- Psychiatrist used too many times → kid becomes the psychiatrist (role reversal event)
- Kid with max creativity and max intelligence → writes a tell-all memoir about you
- Kid raised with zero play → becomes a hedge fund manager (ambiguous ending: good or bad?)
- If you never feed a kid but they somehow survive → they become a breatharian influencer
- "Participation trophy" shop item → boosts happiness but reduces submission and intelligence
