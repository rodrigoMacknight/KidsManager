package com.mygdx.kidsmanager.domain;

public class Player {
    public float salary = 2000;
    public float balance = 0;
    public float kidsBalance = 4000;
    public float kidsSalary = 2000;
    public TraitTree traitTree = new TraitTree();

    // Nurturer trait state
    public boolean miracleUsed = false;          // MIRACLE_WORKER: one revive per run

    // Schemer trait state
    public int blackMarketCd = 0;                // UNDERGROUND_NETWORK: days until the next item

    // Investor trait state (one-shot / cooldown flags, per run)
    public boolean internUsed = false;           // INTERN_PROGRAM: first hired babysitter is free
    public boolean hostileTakeoverUsed = false;  // HOSTILE_TAKEOVER: one free salary hire
    public boolean luckyBreakUsed = false;       // LUCKY_BREAK: first event forced positive
    public boolean friendsVetoUsed = false;      // FRIENDS_HIGH_PLACES: one event veto
    public int marketManipulationCd = 0;         // MARKET_MANIPULATION: days remaining on 90-day CD
}
