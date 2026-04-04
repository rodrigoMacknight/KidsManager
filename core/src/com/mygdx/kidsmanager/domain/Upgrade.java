package com.mygdx.kidsmanager.domain;

public class Upgrade {
    public final String name;
    public final String description;
    public final int cost;
    public boolean purchased = false;
    public final Runnable effect;

    public Upgrade(String name, String description, int cost, Runnable effect) {
        this.name = name;
        this.description = description;
        this.cost = cost;
        this.effect = effect;
    }
}
