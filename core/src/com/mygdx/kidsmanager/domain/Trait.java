package com.mygdx.kidsmanager.domain;

/**
 * All 63 archetype traits (21 per archetype, 7 per tier).
 * Tier 1 available at start, Tier 2 unlocks after 3 picks, Tier 3 after 6 picks.
 */
public enum Trait {
    // ── NURTURER — Tier 1 ──
    GENTLE_HANDS   (Archetype.NURTURER, 1, "Healer",       "Gentle Hands",   "Bath action also heals +5 HP."),
    IMMUNE_BOOST   (Archetype.NURTURER, 1, "Healer",       "Immune Boost",   "Kids lose health 30% slower per day."),
    HOME_REMEDIES  (Archetype.NURTURER, 1, "Healer",       "Home Remedies",  "Doctor visits cost 50% less."),
    WARM_SMILE     (Archetype.NURTURER, 1, "Empath",       "Warm Smile",     "New kids start with +20 happiness."),
    SOFT_TOUCH     (Archetype.NURTURER, 1, "Empath",       "Soft Touch",     "Play action gives +50% happiness."),
    QUICK_HANDS    (Archetype.NURTURER, 1, "Multitasker",  "Quick Hands",    "All player actions take 20% less time."),
    DOUBLE_SHIFT   (Archetype.NURTURER, 1, "Multitasker",  "Double Shift",   "Babysitters get +2 stamina per day."),

    // ── NURTURER — Tier 2 ──
    DIAGNOSIS      (Archetype.NURTURER, 2, "Healer",       "Diagnosis",      "See hidden stats without doctor exams."),
    FIRST_AID      (Archetype.NURTURER, 2, "Healer",       "First Aid",      "Kid health can never drop below 10."),
    CLEAN_FREAK    (Archetype.NURTURER, 2, "Healer",       "Clean Freak",    "Hygiene degrades 50% slower."),
    SAFE_SPACE     (Archetype.NURTURER, 2, "Empath",       "Safe Space",     "Self-harm status is completely blocked."),
    GROUP_THERAPY  (Archetype.NURTURER, 2, "Empath",       "Group Therapy",  "Socialize gives +10 extra happiness."),
    EMOTIONAL_ARMOR(Archetype.NURTURER, 2, "Empath",       "Emotional Armor","Happiness degrades 30% slower per day."),
    EFFICIENT_ROUTINE(Archetype.NURTURER, 2, "Multitasker","Efficient Routine","Feed + Bath combo costs 30% less money."),

    // ── NURTURER — Tier 3 ──
    GUARDIAN_ANGEL (Archetype.NURTURER, 3, "Empath",       "Guardian Angel", "Dark status triggers delayed by 20 extra days."),
    MIRACLE_WORKER (Archetype.NURTURER, 3, "Healer",       "Miracle Worker", "Revive one dead kid per run (one-time use)."),
    CROWD_CONTROL  (Archetype.NURTURER, 3, "Multitasker",  "Crowd Control",  "Max kids increased from 10 to 13."),
    ASSEMBLY_LINE  (Archetype.NURTURER, 3, "Multitasker",  "Assembly Line",  "Action queue holds 3 extra slots."),
    SANCTUARY      (Archetype.NURTURER, 3, "Healer",       "Sanctuary",      "ALL stat degradation reduced by 25% globally."),
    UNCONDITIONAL_LOVE(Archetype.NURTURER, 3, "Empath",    "Unconditional Love","No action you perform can reduce happiness."),
    SECOND_WIND    (Archetype.NURTURER, 3, "Healer",       "Second Wind",    "When a kid would die, they survive at 1 HP (once per kid)."),

    // ── INVESTOR — Tier 1 ──
    SILVER_TONGUE  (Archetype.INVESTOR, 1, "Tycoon",       "Silver Tongue",  "Kids budget salary is +$1000/mo."),
    SIDE_HUSTLE    (Archetype.INVESTOR, 1, "Tycoon",       "Side Hustle",    "Earn $400 per living kid per month."),
    PENNY_PINCHER  (Archetype.INVESTOR, 1, "Tycoon",       "Penny Pincher",  "All paid actions cost 40% less."),
    BULK_DISCOUNT  (Archetype.INVESTOR, 1, "Optimizer",    "Bulk Discount",  "Babysitter salaries are 25% lower."),
    INTERN_PROGRAM (Archetype.INVESTOR, 1, "Optimizer",    "Intern Program", "First babysitter hired is free (no salary ever)."),
    BUDGET_ANALYST (Archetype.INVESTOR, 1, "Optimizer",    "Budget Analyst", "Unspent kids budget grows +8% per month."),
    LUCKY_BREAK    (Archetype.INVESTOR, 1, "Gambler",      "Lucky Break",    "First Elon event of the run is always positive."),

    // ── INVESTOR — Tier 2 ──
    PORTFOLIO_GROWTH(Archetype.INVESTOR, 2, "Tycoon",      "Portfolio Growth","Personal savings grow +3% per month."),
    GOLDEN_PARACHUTE(Archetype.INVESTOR, 2, "Tycoon",      "Golden Parachute","No money penalty when a kid dies."),
    HR_EXPERT      (Archetype.INVESTOR, 2, "Optimizer",    "HR Expert",      "Babysitters start with +3 stamina."),
    PERFORMANCE_REVIEW(Archetype.INVESTOR, 2, "Optimizer", "Performance Review","Babysitters gain +1 permanent stamina every 30 days."),
    OUTSOURCE      (Archetype.INVESTOR, 2, "Optimizer",    "Outsource",      "Babysitters handle 3 assigned kids instead of 2."),
    INSIDE_INFO    (Archetype.INVESTOR, 2, "Gambler",      "Inside Info",    "Preview Elon event outcomes before choosing."),
    COMPOUND_INTEREST(Archetype.INVESTOR, 2, "Tycoon",     "Compound Interest","Unspent kids budget earns +5% per month."),

    // ── INVESTOR — Tier 3 ──
    CORNER_OFFICE  (Archetype.INVESTOR, 3, "Tycoon",       "Corner Office",  "All salary increases are +75% bigger."),
    HIGH_ROLLER    (Archetype.INVESTOR, 3, "Gambler",      "High Roller",    "Elon event rewards doubled (penalties too)."),
    MARKET_MANIPULATION(Archetype.INVESTOR, 3, "Gambler",  "Market Manipulation","Trigger a favorable Elon event on demand (90-day CD)."),
    TRUST_FUND     (Archetype.INVESTOR, 3, "Tycoon",       "Trust Fund",     "Each living kid generates $500/mo passive income."),
    HOSTILE_TAKEOVER(Archetype.INVESTOR, 3, "Optimizer",   "Hostile Takeover","Instantly hire any babysitter for free (one-time)."),
    FRIENDS_HIGH_PLACES(Archetype.INVESTOR, 3, "Gambler",  "Friends in High Places","Veto any one Elon event per run."),
    EARLY_RETIREMENT(Archetype.INVESTOR, 3, "Tycoon",      "Early Retirement","Win threshold reduced from $750k to $500k."),

    // ── HACKER — Tier 1 ──
    IRON_FIST      (Archetype.HACKER, 1, "Social Engineer", "Iron Fist",      "Spank gives +50% submission boost."),
    FEAR_FACTOR    (Archetype.HACKER, 1, "Social Engineer", "Fear Factor",    "All kids gain +3 submission per day passively."),
    OBEDIENCE_TRAINING(Archetype.HACKER,1,"Social Engineer","Obedience Training","Kids with >70 submission: actions 25% faster."),
    CREATIVE_ACCOUNTING(Archetype.HACKER,1,"Exploit",       "Creative Accounting","Skim $500/mo from kids budget to personal savings."),
    FAKE_REFERENCES(Archetype.HACKER, 1, "Exploit",         "Fake References","Hire babysitters at 30% discount."),
    THICK_SKIN     (Archetype.HACKER, 1, "Zero Day",        "Thick Skin",     "Firing a babysitter has no hiring cost penalty."),
    SHORTCUTS      (Archetype.HACKER, 1, "Zero Day",        "Shortcuts",      "Skip action animations for instant results (20% less effect)."),

    // ── HACKER — Tier 2 ──
    STOCKHOLM_SYNDROME(Archetype.HACKER,2,"Social Engineer","Stockholm Syndrome","Kids >70 submission don't lose happiness from spanks."),
    BROKEN_SPIRIT  (Archetype.HACKER, 2, "Social Engineer", "Broken Spirit",  "Kids >90 submission never trigger dark statuses."),
    INSURANCE_FRAUD(Archetype.HACKER, 2, "Exploit",         "Insurance Fraud","Collect $3,000 when a kid dies."),
    PHANTOM_EMPLOYEE(Archetype.HACKER, 2, "Exploit",        "Phantom Employee","Add a fake babysitter to payroll — pocket $1k/mo."),
    OVERCHARGE_ELON(Archetype.HACKER, 2, "Exploit",         "Overcharge Elon","Kids budget income +20%, but action costs +10%."),
    BLACKMAIL_MATERIAL(Archetype.HACKER,2,"Zero Day",       "Blackmail Material","When you fire a babysitter, they pay YOU $2k."),
    PUPPET_MASTER  (Archetype.HACKER, 2, "Zero Day",        "Puppet Master",  "Manually pick a hired babysitter's next 10 actions."),

    // ── HACKER — Tier 3 ──
    SCAPEGOAT      (Archetype.HACKER, 3, "Zero Day",        "Scapegoat",      "When a kid dies, blame a babysitter — no penalty."),
    EMBEZZLEMENT_RING(Archetype.HACKER,3, "Exploit",        "Embezzlement Ring","Creative Accounting scales to $2k/mo."),
    CHILD_LABOR    (Archetype.HACKER, 3, "Social Engineer", "Child Labor",    "Kids with >80 submission generate $300/mo income."),
    MASTER_PLAN    (Archetype.HACKER, 3, "Zero Day",        "Master Plan",    "Pick 2 traits on your next unlock instead of 1."),
    PLAUSIBLE_DENIABILITY(Archetype.HACKER,3,"Zero Day",    "Plausible Deniability","Dark statuses are hidden from game-over screen."),
    UNDERGROUND_NETWORK(Archetype.HACKER,3,"Zero Day",      "Underground Network","Unlock black market shop: powerful one-use items."),
    KINGPIN        (Archetype.HACKER, 3, "Exploit",         "Kingpin",        "All Hacker trait effects are +50% stronger.");

    public final Archetype archetype;
    public final int tier;                // 1, 2, or 3
    public final String build;            // "Healer", "Tycoon", etc.
    public final String displayName;
    public final String description;

    Trait(Archetype archetype, int tier, String build, String displayName, String description) {
        this.archetype = archetype;
        this.tier = tier;
        this.build = build;
        this.displayName = displayName;
        this.description = description;
    }
}
