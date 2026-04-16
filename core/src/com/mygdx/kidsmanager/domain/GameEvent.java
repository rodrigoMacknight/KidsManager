package com.mygdx.kidsmanager.domain;

public class GameEvent {
    public final String title;
    public final String description;
    public final EventChoice[] choices;

    public GameEvent(String title, String description, EventChoice... choices) {
        this.title = title;
        this.description = description;
        this.choices = choices;
    }
}
