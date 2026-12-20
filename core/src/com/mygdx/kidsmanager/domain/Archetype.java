package com.mygdx.kidsmanager.domain;

public enum Archetype {
    NURTURER(
        "The Caregiver",
        "Every child deserves to be loved.",
        "You genuinely care. Your strength is keeping kids alive, healthy, and happy.\n" +
        "Three builds: Healer, Empath, Multitasker."
    ),
    INVESTOR(
        "The Investor",
        "It's not about the kids — it's about the portfolio.",
        "You're here for the money. Kids are assets, babysitters are employees.\n" +
        "Three builds: Tycoon, Optimizer, Gambler."
    ),
    HACKER(
        "The Hacker",
        "The system is just code. Code can be exploited.",
        "You find the edge cases in every system — kids, money, babysitters.\n" +
        "Three builds: Social Engineer, Exploit, Zero Day."
    );

    public final String displayName;
    public final String flavor;
    public final String description;

    Archetype(String displayName, String flavor, String description) {
        this.displayName = displayName;
        this.flavor = flavor;
        this.description = description;
    }
}
