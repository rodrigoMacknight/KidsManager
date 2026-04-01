package com.mygdx.kidsmanager.domain;

public enum BabysitterTrait {
    PROFESSIONAL_CHEF(
        "Professional Chef",
        "Feed action is instant.\nNo waiting time."
    ),
    SOCIAL_BUTTERFLY(
        "Social Butterfly",
        "Kids gain +2 Social per day\nautomatically."
    ),
    MARATHON_RUNNER(
        "Marathon Runner",
        "Move 75% faster\nacross the nursery."
    ),
    PENNY_PINCHER(
        "Penny Pincher",
        "All paid actions\ncost 50% less."
    ),
    FORMER_EMT(
        "Former EMT",
        "Doctor visits are free.\nStill takes time."
    ),
    INSOMNIAC(
        "Insomniac",
        "Sleep action takes\nhalf the time."
    ),
    DRILL_SERGEANT(
        "Drill Sergeant",
        "Spank gives double\nsubmission boost."
    ),
    FUN_AUNT(
        "Fun Aunt",
        "Play & Socialize give\n+50% happiness."
    ),
    LICENSED_THERAPIST(
        "Licensed Therapist",
        "Psychiatrist unlocked\nfrom the start."
    ),
    CREATIVE_ACCOUNTANT(
        "Creative Accountant",
        "Steal $1k from kids budget\nto personal savings monthly."
    ),
    YOGA_INSTRUCTOR(
        "Yoga Instructor",
        "Exercise action takes\nhalf the time."
    ),
    HELICOPTER_PARENT(
        "Helicopter Parent",
        "See hidden stats without exams.\n(Mental Health, Fitness, Int, Creativity)"
    );

    public final String displayName;
    public final String description;

    BabysitterTrait(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
}
