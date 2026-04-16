package com.mygdx.kidsmanager.domain;

public class Upgrade {
    /** Category labels for shop sections. */
    public static final String CAT_SURVIVAL    = "Survival";
    public static final String CAT_WELLBEING   = "Well-being";
    public static final String CAT_GROWTH      = "Growth";

    public final String name;
    public final String description;
    public final int cost;
    public final String category;
    public boolean purchased = false;
    public final Runnable effect;

    public Upgrade(String name, String description, int cost, String category, Runnable effect) {
        this.name = name;
        this.description = description;
        this.cost = cost;
        this.category = category;
        this.effect = effect;
    }
}
