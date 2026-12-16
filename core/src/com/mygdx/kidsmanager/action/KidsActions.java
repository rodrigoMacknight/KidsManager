package com.mygdx.kidsmanager.action;

import com.mygdx.kidsmanager.Screen.PlayScreen;
import com.mygdx.kidsmanager.domain.Kid;
import com.mygdx.kidsmanager.domain.KidStatus;
import com.mygdx.kidsmanager.domain.Trait;

import java.util.Random;

public class KidsActions {
    private static final Random rng = new Random();

    public static int exercisePrice;
    public static int studyPrice;
    public static int guitarPrice;
    public static int socializePrice;
    public static int playWithPrice;
    public static int playVideoGamePrice;
    public static int sleepPrice;
    public static int spankPrice;
    public static int foodCost;
    public static int bathCost;
    public static int medicCost;
    public static int psychatristCost;

    // Global multiplier applied to all action durations — increase to make actions slower
    public static float actionTimeMultiplier = 1.2f;

    // Upgrade bonuses (modified by shop purchases)
    public static int   feedHungerBonus;  // extra hunger restored on feed
    public static int   feedHealthBonus;  // extra health on feed
    public static int   batheHappinessBonus;  // happiness bonus on bathe
    public static int   sleepHealthBonus;  // extra health on sleep
    public static int   spankSubmissionBonus;  // extra submission on spank
    public static int   playHappinessBonus;  // extra happiness on play
    public static int   playCreativityBonus;  // creativity gained on play (0 = none)
    public static boolean videoGameUnlocked; // requires Game Console from shop
    public static int   videoGameHappinessBonus;  // extra happiness on videogame
    public static int   videoGameMentalBonus;  // extra mental health on videogame

    // How long each action takes once the babysitter is next to the kid (real seconds)
    public static float feedTime;
    public static float batheTime;
    public static float sleepTime;
    public static float spankTime;
    public static float playTime;
    public static float socializeTime;
    public static float exerciseTime;
    public static float studyTime;
    public static float musicTime;
    public static float videogameTime;
    public static float doctorTime;
    public static float psychiatristTime;

    static { resetForNewRun(); }

    /** Base values. Shop upgrades change these fields, so every run must start from here. */
    public static void resetForNewRun() {
        exercisePrice = 120;
        studyPrice = 120;
        guitarPrice = 120;
        socializePrice = 80;
        playWithPrice = 0;
        playVideoGamePrice = 80;
        sleepPrice = 0;
        spankPrice = 0;
        foodCost = 20;
        bathCost = 10;
        medicCost = 2000;
        psychatristCost = 2000;
        feedHungerBonus = 0;
        feedHealthBonus = 0;
        batheHappinessBonus = 0;
        sleepHealthBonus = 0;
        spankSubmissionBonus = 0;
        playHappinessBonus = 0;
        playCreativityBonus = 0;
        videoGameUnlocked = false;
        videoGameHappinessBonus = 0;
        videoGameMentalBonus = 0;
        feedTime = 3f * actionTimeMultiplier;
        batheTime = 4f * actionTimeMultiplier;
        sleepTime = 5f * actionTimeMultiplier;
        spankTime = 2f * actionTimeMultiplier;
        playTime = 4f * actionTimeMultiplier;
        socializeTime = 4f * actionTimeMultiplier;
        exerciseTime = 5f * actionTimeMultiplier;
        studyTime = 5f * actionTimeMultiplier;
        musicTime = 4f * actionTimeMultiplier;
        videogameTime = 3f * actionTimeMultiplier;
        doctorTime = 6f * actionTimeMultiplier;
        psychiatristTime = 6f * actionTimeMultiplier;
    }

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

        // Mental health tantrum: very low mental health = random refusal even with submission
        if (kid.mentalHealth < 20 && rng.nextInt(100) < 25) {
            return kid.name + " is having a tantrum!";
        }

        int finalPrice = applyCostTraits(price);

        if (PlayScreen.player.kidsBalance - finalPrice < 0) return "Not enough money.";

        PlayScreen.player.kidsBalance -= finalPrice;

        // Low mental health doubles submission loss per action
        int submissionLoss = (kid.mentalHealth < 30) ? 8 : 4;
        loseSubmission(kid, submissionLoss);
        return null;
    }

    /** UNCONDITIONAL_LOVE: happy kids don't resent being cared for. */
    private static void loseSubmission(Kid kid, int amount) {
        if (kid.happiness >= 80 && PlayScreen.player.traitTree.has(Trait.UNCONDITIONAL_LOVE)) return;
        kid.submission = Math.max(0, kid.submission - amount);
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
        // Gentle Hands: bathe also heals +5 HP
        if (PlayScreen.player.traitTree.has(Trait.GENTLE_HANDS)) {
            kid.health = Math.min(100, kid.health + 5);
        }
        return null;
    }

    public static String putToSleep(Kid kid) {
        if (kid == null || kid.dead) return "Invalid child.";
        if (kid.submission < 30) return "The child is not submissive enough.";
        kid.energy = 100;
        loseSubmission(kid, 4);
        if (sleepHealthBonus > 0)
            kid.health = Math.min(100, kid.health + sleepHealthBonus);
        return null;
    }

    public static String spank(Kid kid) {
        // Spank has no cost check
        if (kid == null || kid.dead) return "Invalid child.";

        // Iron Fist: +50% submission boost
        int submissionBoost = 20 + spankSubmissionBonus;
        if (PlayScreen.player.traitTree.has(Trait.IRON_FIST)) {
            submissionBoost = (int)(submissionBoost * (1f + PlayScreen.player.traitTree.schemer(0.5f)));
        }

        // Stockholm Syndrome: no damage to kids who already had 50+ submission
        boolean unharmed = kid.submission >= 50 && PlayScreen.player.traitTree.has(Trait.STOCKHOLM_SYNDROME);
        kid.submission = Math.min(100, kid.submission + submissionBoost);
        if (!unharmed) {
            kid.mentalHealth -= 2;
            kid.health -= 2;
        }
        return null;
    }

    public static String playWith(Kid kid) {
        String error = canPerformAction(kid, playWithPrice);
        if (error != null) return error;

        // Soft Touch: +50% happiness
        int happinessBoost = 20 + playHappinessBonus;
        if (PlayScreen.player.traitTree.has(Trait.SOFT_TOUCH)) {
            happinessBoost = (int)(happinessBoost * 1.5f);
        }

        kid.happiness = Math.min(100, kid.happiness + happinessBoost);
        kid.mentalHealth = Math.min(100, kid.mentalHealth + 10);
        if (playCreativityBonus > 0)
            kid.creativity = Math.min(100, kid.creativity + playCreativityBonus);
        return null;
    }

    public static String socialize(Kid kid) {
        // Requires at least 2 alive kids
        long aliveCount = PlayScreen.kids == null ? 0 :
            PlayScreen.kids.stream().filter(k -> !k.dead).count();
        if (aliveCount < 2) return "Need 2+ kids to socialize!";

        // DIAGNOSED_AUTISM: socialize costs 2x
        int cost = socializePrice;
        if (kid.suffers(KidStatus.DIAGNOSED_AUTISM)) {
            cost *= 2;
        }

        String error = canPerformAction(kid, cost);
        if (error != null) return error;

        // Scale social boost: +40 base at 2 kids, +15 per extra kid
        int socialBoost = (int)(40 + (aliveCount - 2) * 15);

        // DIAGNOSED_AUTISM: socialize gives half the social bonus
        if (kid.suffers(KidStatus.DIAGNOSED_AUTISM)) {
            socialBoost /= 2;
        }

        kid.social = Math.min(100, kid.social + socialBoost);

        // Group Therapy: socialize gives +10 extra happiness
        if (PlayScreen.player.traitTree.has(Trait.GROUP_THERAPY)) {
            kid.happiness = Math.min(100, kid.happiness + 10);
        }

        return null;
    }

    public static String exercise(Kid kid) {
        String error = canPerformAction(kid, exercisePrice);
        if (error != null) return error;
        kid.energy = Math.max(0, kid.energy - 6);
        kid.happiness = Math.min(100, kid.happiness + 2);
        kid.fitness = Math.min(100, kid.fitness + 20);
        return null;
    }

    public static String study(Kid kid) {
        String error = canPerformAction(kid, studyPrice);
        if (error != null) return error;
        kid.energy = Math.max(0, kid.energy - 3);
        kid.intelligence = Math.min(100, kid.intelligence + 5);
        return null;
    }

    public static String playMusic(Kid kid) {
        String error = canPerformAction(kid, guitarPrice);
        if (error != null) return error;
        kid.energy = Math.max(0, kid.energy - 3);
        kid.creativity = Math.min(100, kid.creativity + 5);
        return null;
    }

    public static String playVideogame(Kid kid) {
        if (!videoGameUnlocked) return "No console! Buy one in the shop.";
        String error = canPerformAction(kid, playVideoGamePrice);
        if (error != null) return error;
        kid.happiness = Math.min(100, kid.happiness + 15 + videoGameHappinessBonus);
        kid.mentalHealth = Math.min(100, kid.mentalHealth + 10 + videoGameMentalBonus);
        kid.videoGameUses++;  // tracked for autism diagnosis trigger
        return null;
    }

    public static String doctor(Kid kid) {
        // Home Remedies: doctor visits cost 50% less
        int cost = medicCost;
        if (PlayScreen.player.traitTree.has(Trait.HOME_REMEDIES)) {
            cost = medicCost / 2;
        }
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

    /** Final duration of an action done by the player. */
    public static float playerActionTime(Kid kid, String actionName, float time) {
        // Shortcuts: half the time (the 20% weaker effect is applied by PlayScreen.weakenGains)
        if (PlayScreen.player.traitTree.has(Trait.SHORTCUTS)) time *= 0.5f;
        // Quick Hands: all player actions take 20% less time
        if (PlayScreen.player.traitTree.has(Trait.QUICK_HANDS)) time *= 0.8f;
        return time * routineRate(actionName) * obedienceRate(kid);
    }

    /** Final duration of an action done by a hired babysitter. */
    public static float hireActionTime(Kid kid, String actionName, float time) {
        // Double Shift: hired babysitters take 20% less time
        if (PlayScreen.player.traitTree.has(Trait.DOUBLE_SHIFT)) time *= 0.8f;
        return time * routineRate(actionName) * obedienceRate(kid);
    }

    /** Obedience Training: kids with 70+ submission cooperate, so actions take 25% less time. */
    private static float obedienceRate(Kid kid) {
        boolean obedient = kid.submission >= 70 && PlayScreen.player.traitTree.has(Trait.OBEDIENCE_TRAINING);
        return obedient ? 1f - PlayScreen.player.traitTree.schemer(0.25f) : 1f;
    }

    /** Black market items (UNDERGROUND_NETWORK). Share one cooldown. */
    public static final int BLACK_MARKET_COOLDOWN = 30;
    public static final String[][] BLACK_MARKET = {
        {"Miracle Syrup",     "All kids +50 Health. Don't read the label", "1500"},
        {"Sugar Rush",        "All kids +50 Happiness. Contains some sugar", "1500"},
        {"Offshore Transfer", "Moves $3000 to your personal savings. Bank keeps $1000", "4000"},
    };

    public static void buyBlackMarketItem(int index) {
        PlayScreen.player.kidsBalance -= Integer.parseInt(BLACK_MARKET[index][2]);
        PlayScreen.player.blackMarketCd = BLACK_MARKET_COOLDOWN;
        PlayScreen.runLog.add("Black market: bought " + BLACK_MARKET[index][0] + ".");
        if (index == 2) { PlayScreen.player.balance += 3000; return; }
        for (Kid k : PlayScreen.kids) {
            if (k.dead) continue;
            if (index == 0) k.health = Math.min(100, k.health + 50);
            else            k.happiness = Math.min(k.happinessLimit(), k.happiness + 50);
        }
    }

    /** Efficient Routine: Feed and Bath take 30% less time for everyone. */
    private static float routineRate(String actionName) {
        boolean routine = "Feed".equals(actionName) || "Bathe".equals(actionName);
        return routine && PlayScreen.player.traitTree.has(Trait.EFFICIENT_ROUTINE) ? 0.7f : 1f;
    }

    /** Apply trait-based cost modifiers to an action price. */
    public static int applyCostTraits(int basePrice) {
        if (basePrice <= 0) return basePrice;
        float p = basePrice;
        // Penny Pincher (Investor): 40% off paid actions
        if (PlayScreen.player.traitTree.has(Trait.PENNY_PINCHER)) {
            p *= 0.6f;
        }
        // Overcharge Elon: action costs +10%
        if (PlayScreen.player.traitTree.has(Trait.OVERCHARGE_ELON)) {
            p *= 1.1f;
        }
        return (int) p;
    }

    public static float getModifiedFeedTime()    { return feedTime; }
    public static float getModifiedSleepTime()   { return sleepTime; }
    public static float getModifiedExerciseTime(){ return exerciseTime; }
}
