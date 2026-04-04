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

    // Global multiplier applied to all action durations — increase to make actions slower
    public static float actionTimeMultiplier = 1.2f;

    // Upgrade bonuses (modified by shop purchases)
    public static int   feedHungerBonus      = 0;  // extra hunger restored on feed
    public static int   feedHealthBonus      = 0;  // extra health on feed
    public static int   batheHappinessBonus  = 0;  // happiness bonus on bathe
    public static int   sleepHealthBonus     = 0;  // extra health on sleep
    public static int   spankSubmissionBonus = 0;  // extra submission on spank

    // How long each action takes once the babysitter is next to the kid (real seconds)
    public static float feedTime         = 2f  * actionTimeMultiplier;
    public static float batheTime        = 3f  * actionTimeMultiplier;
    public static float sleepTime        = 4f  * actionTimeMultiplier;
    public static float spankTime        = 1f  * actionTimeMultiplier;
    public static float playTime         = 3f  * actionTimeMultiplier;
    public static float socializeTime    = 3f  * actionTimeMultiplier;
    public static float exerciseTime     = 4f  * actionTimeMultiplier;
    public static float studyTime        = 4f  * actionTimeMultiplier;
    public static float musicTime        = 3f  * actionTimeMultiplier;
    public static float videogameTime    = 2f  * actionTimeMultiplier;
    public static float doctorTime       = 5f  * actionTimeMultiplier;
    public static float psychiatristTime = 5f  * actionTimeMultiplier;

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

        // Apply PENNY_PINCHER trait: 50% discount
        int finalPrice = price;
        if (PlayScreen.player.trait == com.mygdx.kidsmanager.domain.BabysitterTrait.PENNY_PINCHER) {
            finalPrice = price / 2;
        }

        if (PlayScreen.player.kidsBalance - finalPrice < 0) return "Not enough money.";

        PlayScreen.player.kidsBalance -= finalPrice;
        kid.submission -= 4;
        return null;
    }

    public static String feed(Kid kid) {
        String error = canPerformAction(kid, foodCost);
        if (error != null) return error;
        kid.hunger = Math.min(100, kid.hunger + 20 + feedHungerBonus);
        if (feedHealthBonus > 0)
            kid.health = Math.min(100, kid.health + feedHealthBonus);
        return null;
    }

    public static String bathe(Kid kid) {
        String error = canPerformAction(kid, bathCost);
        if (error != null) return error;
        kid.higiene = 100;
        if (batheHappinessBonus > 0)
            kid.happiness = Math.min(100, kid.happiness + batheHappinessBonus);
        return null;
    }

    public static String putToSleep(Kid kid) {
        if (kid == null || kid.dead) return "Invalid child.";
        if (kid.submission < 30) return "The child is not submissive enough.";
        kid.energy = 100;
        kid.submission = Math.max(0, kid.submission - 4);
        if (sleepHealthBonus > 0)
            kid.health = Math.min(100, kid.health + sleepHealthBonus);
        return null;
    }

    public static String spank(Kid kid) {
        // Spank has no cost check
        if (kid == null || kid.dead) return "Invalid child.";

        // DRILL_SERGEANT trait: double submission boost
        int submissionBoost = 20 + spankSubmissionBonus;
        if (PlayScreen.player.trait == com.mygdx.kidsmanager.domain.BabysitterTrait.DRILL_SERGEANT) {
            submissionBoost *= 2;
        }

        kid.submission = Math.min(100, kid.submission + submissionBoost);
        kid.mentalHealth -= 2;
        kid.health -= 2;
        return null;
    }

    public static String playWith(Kid kid) {
        String error = canPerformAction(kid, playWithPrice);
        if (error != null) return error;

        // FUN_AUNT trait: +50% happiness
        int happinessBoost = 20;
        if (PlayScreen.player.trait == com.mygdx.kidsmanager.domain.BabysitterTrait.FUN_AUNT) {
            happinessBoost = 30; // 20 * 1.5 = 30
        }

        kid.happiness = Math.min(100, kid.happiness + happinessBoost);
        return null;
    }

    public static String socialize(Kid kid) {
        String error = canPerformAction(kid, socializePrice);
        if (error != null) return error;
        kid.social = Math.min(100, kid.social + 40);

        // FUN_AUNT trait: also boosts happiness
        if (PlayScreen.player.trait == com.mygdx.kidsmanager.domain.BabysitterTrait.FUN_AUNT) {
            kid.happiness = Math.min(100, kid.happiness + 15);
        }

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
        // FORMER_EMT trait: doctor visits are free
        int cost = (PlayScreen.player.trait == com.mygdx.kidsmanager.domain.BabysitterTrait.FORMER_EMT) ? 0 : medicCost;
        String error = canPerformAction(kid, cost);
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

    /**
     * Gets the actual feed time, considering trait modifiers.
     * PROFESSIONAL_CHEF makes it instant.
     */
    public static float getModifiedFeedTime() {
        if (PlayScreen.player.trait == com.mygdx.kidsmanager.domain.BabysitterTrait.PROFESSIONAL_CHEF) {
            return 0.5f;
        }
        return feedTime;
    }

    /**
     * Gets the actual sleep time, considering trait modifiers.
     * INSOMNIAC makes it half time.
     */
    public static float getModifiedSleepTime() {
        if (PlayScreen.player.trait == com.mygdx.kidsmanager.domain.BabysitterTrait.INSOMNIAC) {
            return sleepTime / 2f;
        }
        return sleepTime;
    }

    /**
     * Gets the actual exercise time, considering trait modifiers.
     * YOGA_INSTRUCTOR makes it half time.
     */
    public static float getModifiedExerciseTime() {
        if (PlayScreen.player.trait == com.mygdx.kidsmanager.domain.BabysitterTrait.YOGA_INSTRUCTOR) {
            return exerciseTime / 2f;
        }
        return exerciseTime;
    }
}
