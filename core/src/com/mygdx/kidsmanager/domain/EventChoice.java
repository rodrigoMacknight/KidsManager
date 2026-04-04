package com.mygdx.kidsmanager.domain;

public class EventChoice {
    public final String text;           // button label (includes consequence hint)
    public final String logMessage;     // recorded in run log when chosen (null = don't log)
    public final Runnable effect;

    public EventChoice(String text, String logMessage, Runnable effect) {
        this.text = text;
        this.logMessage = logMessage;
        this.effect = effect;
    }
}
