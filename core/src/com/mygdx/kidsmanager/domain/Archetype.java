package com.mygdx.kidsmanager.domain;

public enum Archetype {
    NURTURER(
        "The Nurturer",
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
    SCHEMER(
        "The Schemer",
        "Rules are for people who can't think of something better.",
        "You bend the system. Morally gray, manipulative, high-risk.\n" +
        "Three builds: Manipulator, Hustler, Saboteur."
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
