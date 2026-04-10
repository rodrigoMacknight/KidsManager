package com.mygdx.kidsmanager.domain;

/**
 * Dark comedy status effects that emerge from sustained neglect of Layer 2 stats.
 * A kid can only have one status at a time — the first one triggered sticks.
 */
public enum KidStatus {
    NONE("", ""),

    SELF_HARMING(
        "Going Through a Phase",
        " is going through a phase."
    ),

    DIAGNOSED_AUTISM(
        "Formally Assessed",
        " has been formally assessed. The iPad did not help."
    ),

    INCEL(
        "Radicalized",
        " has opinions about women now."
    ),

    SUICIDE(
        "Left a Note",
        " left a note. It was mostly complaints about you."
    );

    public final String title;
    /** Append kid name before this suffix for floating labels / dialogs. */
    public final String flavorSuffix;

    KidStatus(String title, String flavorSuffix) {
        this.title = title;
        this.flavorSuffix = flavorSuffix;
    }
}
