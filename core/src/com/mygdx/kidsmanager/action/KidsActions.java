package com.mygdx.kidsmanager.action;

import com.mygdx.kidsmanager.Screen.PlayScreen;
import com.mygdx.kidsmanager.domain.Kid;

public class KidsActions {
    public static int exercisePrice = 120;
    public static int studyPrice = 120;
    public static int guitarPrice = 120;
    public static int socializePrice = 80;
    public static int playWithPrice = 80;
    public static int playVideoGamePrice = 80;
    public static int sleepPrice = 0;
    public static int spankPrice = 0;
    public static int foodCost = 20;
    public static int bathCost = 10;
    public static int medicCost = 2000;
    public static int psychatristCost = 2000;

    // How long each action takes once the babysitter is next to the kid (real seconds)
    public static float feedTime        = 2f;
    public static float batheTime       = 3f;
    public static float sleepTime       = 4f;
    public static float spankTime       = 1f;
    public static float playTime        = 3f;
    public static float socializeTime   = 3f;
    public static float exerciseTime    = 4f;
    public static float studyTime       = 4f;
    public static float musicTime       = 3f;
    public static float videogameTime   = 2f;
    public static float doctorTime      = 5f;
    public static float psychiatristTime= 5f;

    /**
     * Checks if the babysitter can perform a paid action on the kid.
     * Deducts cost from kidsBalance if valid.
     * Returns null on success, or an error message string on failure.
     */
    public static String canPerformAction(Kid kid, int price) {
        if (kid == null) return "No child selected.";
        if (kid.dead) return "The child is dead.";
        if (kid.energy == 0) return "The child is too tired.";
        if (kid.submission < 30) return "The child is not submissive enough.";
        if (PlayScreen.player.kidsBalance - price < 0) return "Not enough money.";

        PlayScreen.player.kidsBalance -= price;
        kid.submission -= 2;
        return null;
    }

    public static String feed(Kid kid) {
        String error = canPerformAction(kid, foodCost);
        if (error != null) return error;
        kid.hunger -= 20;
        if (kid.hunger < 0) {
            kid.hunger = 0;
            kid.fitness -= 2;
        }
        return null;
    }

    public static String bathe(Kid kid) {
        String error = canPerformAction(kid, bathCost);
        if (error != null) return error;
        kid.higiene = 100;
        return null;
    }

    public static String putToSleep(Kid kid) {
        // Sleep has no cost/submission check
        if (kid == null || kid.dead) return "Invalid child.";
        kid.energy = 100;
        return null;
    }

    public static String spank(Kid kid) {
        // Spank has no cost check
        if (kid == null || kid.dead) return "Invalid child.";
        kid.submission = Math.min(100, kid.submission + 20);
        kid.mentalHealth -= 2;
        kid.health -= 2;
        return null;
    }

    public static String playWith(Kid kid) {
        String error = canPerformAction(kid, playWithPrice);
        if (error != null) return error;
        kid.happiness = Math.min(100, kid.happiness + 20);
        return null;
    }

    public static String socialize(Kid kid) {
        String error = canPerformAction(kid, socializePrice);
        if (error != null) return error;
        kid.social = Math.min(100, kid.social + 40);
        return null;
    }

    public static String exercise(Kid kid) {
        String error = canPerformAction(kid, exercisePrice);
        if (error != null) return error;
        kid.energy = Math.max(0, kid.energy - 5);
        kid.happiness = Math.min(100, kid.happiness + 2);
        kid.fitness = Math.min(100, kid.fitness + 20);
        return null;
    }

    public static String study(Kid kid) {
        String error = canPerformAction(kid, studyPrice);
        if (error != null) return error;
        kid.energy = Math.max(0, kid.energy - 5);
        kid.intelligence = Math.min(100, kid.intelligence + 5);
        return null;
    }

    public static String playMusic(Kid kid) {
        String error = canPerformAction(kid, guitarPrice);
        if (error != null) return error;
        kid.energy = Math.max(0, kid.energy - 5);
        kid.creativity = Math.min(100, kid.creativity + 5);
        return null;
    }

    public static String playVideogame(Kid kid) {
        String error = canPerformAction(kid, playVideoGamePrice);
        if (error != null) return error;
        kid.happiness = Math.min(100, kid.happiness + 5);
        kid.mentalHealth = Math.min(100, kid.mentalHealth + 5);
        return null;
    }

    public static String doctor(Kid kid) {
        String error = canPerformAction(kid, medicCost);
        if (error != null) return error;
        kid.health = 100;
        return null;
    }

    public static String psychiatrist(Kid kid) {
        String error = canPerformAction(kid, psychatristCost);
        if (error != null) return error;
        kid.mentalHealth = 100;
        return null;
    }
}
