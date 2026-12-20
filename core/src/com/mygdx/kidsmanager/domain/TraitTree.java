package com.mygdx.kidsmanager.domain;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Holds the player's chosen archetype, unlocked traits, and fulfillment bar state.
 *
 * Tier gates:
 *  - Tier 1 always available
 *  - Tier 2 unlocks after 3 total trait picks
 *  - Tier 3 unlocks after 6 total trait picks
 *
 * The fulfillment bar fills based on the count of living kids at 100% happiness.
 * When full, the player picks another trait (up to MAX_TRAITS total).
 */
public class TraitTree {
    public static final int MAX_TRAITS = 8;                // 1 starter + 7 unlocked during run
    public static final float FULFILLMENT_FILL_PER_HAPPY_KID_PER_DAY = 1f / 80f;  // ~80 days with 1 kid
    public static final float FULFILLMENT_FULL = 1f;

    public Archetype archetype;
    public final EnumSet<Trait> unlocked = EnumSet.noneOf(Trait.class);

    /** Progress [0..1] toward the next trait pick. */
    public float fulfillment = 0f;

    public boolean has(Trait t) {
        return unlocked.contains(t);
    }

    public int totalPicks() {
        return unlocked.size();
    }

    public boolean canPickMore() {
        return totalPicks() < maxTraits();
    }

    /** Trait limit. MASTER_PLAN's two extra picks don't use up regular slots. */
    public int maxTraits() {
        return MAX_TRAITS + (has(Trait.MASTER_PLAN) ? 2 : 0);
    }

    /** A Schemer trait bonus, 50% bigger with KINGPIN. */
    public float schemer(float bonus) {
        return has(Trait.KINGPIN) ? bonus * 1.5f : bonus;
    }

    /** Tier 1-2 options offered by MASTER_PLAN. */
    public List<Trait> masterPlanOptions() {
        List<Trait> opts = availableOptions();
        opts.removeIf(t -> t.tier > 2);
        return opts;
    }

    /** Highest tier currently unlocked given total picks so far. */
    public int highestTierUnlocked() {
        int picks = totalPicks();
        if (picks >= 6) return 3;
        if (picks >= 3) return 2;
        return 1;
    }

    /** All traits of the chosen archetype at or below the currently unlocked tier, not yet picked. */
    public List<Trait> availableOptions() {
        List<Trait> opts = new ArrayList<>();
        if (archetype == null) return opts;
        int maxTier = highestTierUnlocked();
        for (Trait t : Trait.values()) {
            if (t.archetype != archetype) continue;
            if (t.tier > maxTier) continue;
            if (unlocked.contains(t)) continue;
            opts.add(t);
        }
        return opts;
    }

    /** Tier-1 options only (used for the pre-game first pick). */
    public List<Trait> tierOneOptions() {
        List<Trait> opts = new ArrayList<>();
        if (archetype == null) return opts;
        for (Trait t : Trait.values()) {
            if (t.archetype == archetype && t.tier == 1 && !unlocked.contains(t)) {
                opts.add(t);
            }
        }
        return opts;
    }

    public void pick(Trait t) {
        unlocked.add(t);
        fulfillment = 0f;
    }

    /** Advance the fulfillment bar for one in-game day given N kids at 100 happiness. */
    public void advanceFulfillment(int happyKids) {
        if (happyKids <= 0) return;
        if (!canPickMore()) { fulfillment = 0f; return; }
        fulfillment = Math.min(FULFILLMENT_FULL,
            fulfillment + happyKids * FULFILLMENT_FILL_PER_HAPPY_KID_PER_DAY);
    }

    public boolean isFull() {
        return fulfillment >= FULFILLMENT_FULL;
    }
}
