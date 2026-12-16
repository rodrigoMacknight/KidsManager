package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.mygdx.kidsmanager.Screen.PlayScreen;
import com.mygdx.kidsmanager.service.KidNameGenerator;
import java.util.Random;

public class Kid extends Actor {
    public String name;
    public int age;
    public int monthAge;

    //stats
    public int health = 100;
    public int hunger = 100;
    public int higiene = 100;
    public int energy = 100;

    // Fractional decay accumulators
    private float hungerDecay  = 0f;
    private float higieneDecay = 0f;
    private float energyDecay  = 0f;

    // Natural healing: a well-fed, clean kid slowly recovers health
    private static final int   REGEN_MIN_HUNGER     = 50;
    private static final int   REGEN_MIN_HYGIENE    = 50;
    private static final float REGEN_HEALTH_PER_DAY = 0.5f;
    private float healthRegen = 0f; // fractional accumulator

    // Fractional accumulators for losses softened by Nurturer traits
    private float socialDecay   = 0f;
    private float healthLoss    = 0f;
    private float happinessLoss = 0f;
    public boolean secondWindUsed = false; // SECOND_WIND: once per kid
    public int happiness = 100;
    public int submission = 50;

    //attributes
    public int social = 50;
    public int mentalHealth = 50;
    public int intelligence = 50;
    public int fitness = 50;
    public int creativity = 50;

    // Layer 2 tracking — sustained neglect counters
    public int daysLowHappiness = 0;   // consecutive days happiness < 20
    public int daysVeryLow = 0;        // consecutive days happiness < 15 AND mentalHealth < 15
    public int daysLowSocial = 0;      // consecutive days social < 10
    public int videoGameUses = 0;      // total video game actions performed
    public KidStatus status = KidStatus.NONE;
    public int happinessCap = 100;     // max happiness (lowered by some statuses)

    public String textureName;
    public int textureVariant; // 0-3, original random index, never changes
    public Texture kidTexture;
    public Texture[] kidsTextures = new Texture[4];
    public boolean dead = false;
    public Babysitter claimedBy = null; // babysitter walking toward this kid
    public int spawnSlot = -1; // index into SPAWN_POSITIONS, freed on death

    public Texture selectorTexture = new Texture(Gdx.files.internal("selector.png"));
    public boolean selected;
    private int selectedSize;
    private int selectDelay = 2;

    // Necessity icons as clickable actors
    private static final float ICON_SIZE = 30;
    public NecessityIcon foodIcon;
    public NecessityIcon bathIcon;
    public NecessityIcon sleepIcon;
    public NecessityIcon spankIcon;
    private boolean iconsAddedToStage = false;
    private ActionIndicator actionIndicator;       // hired babysitter action
    private ActionIndicator playerActionIndicator; // player action

    private static final float INDICATOR_GAP = 6f;
    private static final float INDICATOR_SIZE = 44f; // must match ActionIndicator.SIZE

    public Kid(float x, float y) {
        this.name = KidNameGenerator.getRandomName();
        this.age = 0;
        getRandomBabyTextureArray();
        this.kidTexture = kidsTextures[0];
        this.setSize(60f, 76f);
        this.setPosition(x, y);
        this.setZIndex(0);

        // Create necessity icon actors (positioned relative to kid)
        Texture foodTex = new Texture(Gdx.files.internal("buttons/foodBtnUp.png"));
        Texture bathTex = new Texture(Gdx.files.internal("buttons/bathBtnUp.png"));
        Texture sleepTex = new Texture(Gdx.files.internal("buttons/napBtnUp.png"));
        Texture spankTex = new Texture(Gdx.files.internal("buttons/slapBtnUp.png"));

        foodIcon = new NecessityIcon(foodTex, this, 70, 35, ICON_SIZE);
        bathIcon = new NecessityIcon(bathTex, this, 70, 5, ICON_SIZE);
        sleepIcon = new NecessityIcon(sleepTex, this, 70, 65, ICON_SIZE);
        spankIcon = new NecessityIcon(spankTex, this, -25, 5, ICON_SIZE);
    }

    /** Show the hired-babysitter action indicator. */
    public void showActionIndicator(Texture icon, Stage stage, float duration, Runnable onComplete) {
        clearActionIndicator();
        Runnable wrapped = () -> {
            if (onComplete != null) onComplete.run();
            actionIndicator = null;
            refreshIndicatorOffsets();
        };
        actionIndicator = new ActionIndicator(icon, this, duration, wrapped);
        stage.addActor(actionIndicator);
        refreshIndicatorOffsets();
    }

    /** Show the player action indicator alongside any active hired-babysitter indicator. */
    public void showPlayerActionIndicator(Texture icon, Stage stage, float duration, Runnable onComplete) {
        clearPlayerActionIndicator();
        Runnable wrapped = () -> {
            if (onComplete != null) onComplete.run();
            playerActionIndicator = null;
            refreshIndicatorOffsets();
        };
        playerActionIndicator = new ActionIndicator(icon, this, duration, wrapped);
        stage.addActor(playerActionIndicator);
        refreshIndicatorOffsets();
    }

    private void refreshIndicatorOffsets() {
        boolean hasHire   = actionIndicator != null;
        boolean hasPlayer = playerActionIndicator != null;
        if (hasHire && hasPlayer) {
            float offset = INDICATOR_SIZE / 2f + INDICATOR_GAP / 2f;
            actionIndicator.setXOffset(-offset);
            playerActionIndicator.setXOffset(offset);
        } else {
            if (hasHire)   actionIndicator.setXOffset(0f);
            if (hasPlayer) playerActionIndicator.setXOffset(0f);
        }
    }

    public void clearActionIndicator() {
        if (actionIndicator != null) {
            ActionIndicator temp = actionIndicator;
            actionIndicator = null;
            temp.remove();
            refreshIndicatorOffsets();
        }
    }

    public void clearPlayerActionIndicator() {
        if (playerActionIndicator != null) {
            ActionIndicator temp = playerActionIndicator;
            playerActionIndicator = null;
            temp.remove();
            refreshIndicatorOffsets();
        }
    }

    /** True if a hired babysitter is actively performing an action on this kid. */
    public boolean isBeingHelped() {
        return actionIndicator != null;
    }

    public void addIconsToStage(Stage stage) {
        if (!iconsAddedToStage) {
            stage.addActor(foodIcon);
            stage.addActor(bathIcon);
            stage.addActor(sleepIcon);
            stage.addActor(spankIcon);
            iconsAddedToStage = true;
        }
    }

    private void getRandomBabyTextureArray() {
        int index = new Random().nextInt(4);
        this.textureVariant = index;
        loadTextureArray(index);
        this.textureName = "baby" + (index + 1) + ".png";
    }

    private void loadTextureArray(int index) {
        kidsTextures[0] = new Texture(Gdx.files.internal("kids/baby"  + (index + 1) + ".png"));
        kidsTextures[1] = new Texture(Gdx.files.internal("kids/child" + (index + 1) + ".png"));
        kidsTextures[2] = new Texture(Gdx.files.internal("kids/teen"  + (index + 1) + ".png"));
        kidsTextures[3] = new Texture(Gdx.files.internal("kids/adult" + (index + 1) + ".png"));
    }

    /** Restores textures after loading from save. stage = "baby"/"child"/"teen"/"adult". */
    public void restoreTextures(int idx, String stage) {
        this.textureVariant = idx;
        loadTextureArray(idx);
        switch (stage) {
            case "child": this.kidTexture = kidsTextures[1]; this.textureName = "child" + (char)('0' + idx + 1); break;
            case "teen":  this.kidTexture = kidsTextures[2]; this.textureName = "teen"  + (char)('0' + idx + 1); break;
            case "adult": this.kidTexture = kidsTextures[3]; this.textureName = "adult" + (char)('0' + idx + 1); break;
            default:      this.kidTexture = kidsTextures[0]; this.textureName = "baby" + (idx + 1) + ".png"; break;
        }
    }

    /** Sets dead state directly (used when loading a save). */
    public void forceDead() {
        this.dead = true;
        this.health = 0;
        this.kidTexture = new Texture(Gdx.files.internal("deadKids/grave.png"));
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        showSelector(batch);
        // Tint red as HP drops: full white at 100 HP, deep red at 0 HP
        float hpRatio = Math.max(0f, Math.min(1f, this.health / 100f));
        batch.setColor(1f, hpRatio, hpRatio, parentAlpha);
        batch.draw(kidTexture, getX(), getY(), getWidth(), getHeight());
        batch.setColor(1f, 1f, 1f, parentAlpha);
        updateIconVisibility();
    }

    private void updateIconVisibility() {
        if (this.dead) {
            foodIcon.setVisible(false);
            bathIcon.setVisible(false);
            sleepIcon.setVisible(false);
            spankIcon.setVisible(false);
            return;
        }
        foodIcon.setVisible(this.hunger < 30);
        foodIcon.setUrgency(urgencyBelow(this.hunger, 15, 5));

        bathIcon.setVisible(this.higiene < 20);
        bathIcon.setUrgency(urgencyBelow(this.higiene, 10, 3));

        sleepIcon.setVisible(this.energy < 30);
        sleepIcon.setUrgency(urgencyBelow(this.energy, 15, 5));

        spankIcon.setVisible(this.submission < 30);
        spankIcon.setUrgency(urgencyBelow(this.submission, 15, 5));
    }

    /** Returns urgency (0/0.5/1.0) when a stat increasing past thresholds is bad. */
    private static float urgencyAbove(int val, int warnThreshold, int critThreshold) {
        if (val >= critThreshold) return 1.0f;
        if (val >= warnThreshold) return 0.5f;
        return 0f;
    }

    /** Returns urgency (0/0.5/1.0) when a stat decreasing below thresholds is bad. */
    private static float urgencyBelow(int val, int warnThreshold, int critThreshold) {
        if (val <= critThreshold) return 1.0f;
        if (val <= warnThreshold) return 0.5f;
        return 0f;
    }

    private void showSelector(Batch batch) {
        if (this.selected) {
            batch.draw(selectorTexture, getX() - 5, getY() - 5, getWidth() + 10 +
                    this.selectedSize, getHeight() + selectedSize);
        }

        if (selectDelay == 0) {
            selectDelay = 3;
            if (this.selectedSize > 5) {
                this.selectedSize = 0;
            } else {
                selectedSize++;
            }
        } else {
            selectDelay--;
        }
    }

    public void grownTexture() {
        if (this.textureName.contains("baby")) {
            this.kidTexture = this.kidsTextures[1];
            this.textureName = "child" + this.textureName.charAt(textureName.length() - 1);
        } else if (this.textureName.contains("child")) {
            this.kidTexture = this.kidsTextures[2];
            this.textureName = "teen" + this.textureName.charAt(textureName.length() - 1);
        } else if (this.textureName.contains("teen")) {
            this.kidTexture = this.kidsTextures[3];
            this.textureName = "adult" + this.textureName.charAt(textureName.length() - 1);
        }
    }

    /**
     * Called once per in-game day. Applies Layer 1 decay, Layer 2 well-being effects,
     * and tracks sustained neglect counters for dark comedy status triggers.
     * Returns a KidStatus if a NEW status was just triggered this tick, or null.
     */
    public KidStatus passDay() {
        if (dead) return null;

        int healthBefore = this.health;
        int happinessBefore = this.happiness;

        subtractDailyStats();
        applyLayer2Effects();
        checkKidsHealth();
        softenDailyLosses(healthBefore, happinessBefore);

        KidStatus triggered = trackSustainedNeglect();

        if (!this.dead && this.health <= 0 && !trySecondWind()) {
            killKid();
        }

        return triggered;
    }

    private static boolean hasTrait(Trait t) {
        return PlayScreen.player != null && PlayScreen.player.traitTree.has(t);
    }

    /** True if the kid has this status and feels its side effects (PLAUSIBLE_DENIABILITY cancels them). */
    public boolean suffers(KidStatus s) {
        return this.status == s && !hasTrait(Trait.PLAUSIBLE_DENIABILITY);
    }

    /** Max happiness right now, considering statuses. */
    public int happinessLimit() {
        return hasTrait(Trait.PLAUSIBLE_DENIABILITY) ? 100 : this.happinessCap;
    }

    /** SANCTUARY: every daily stat loss is 25% smaller. */
    private static float sanctuaryRate() {
        return hasTrait(Trait.SANCTUARY) ? 0.75f : 1f;
    }

    /** Scales down today's health and happiness losses (IMMUNE_BOOST, FIRST_AID, EMOTIONAL_ARMOR, SANCTUARY). */
    private void softenDailyLosses(int healthBefore, int happinessBefore) {
        float healthRate = sanctuaryRate() * (hasTrait(Trait.IMMUNE_BOOST) ? 0.7f : 1f);
        if (healthBefore < 30 && hasTrait(Trait.FIRST_AID)) healthRate *= 0.5f;
        if (healthRate < 1f && this.health < healthBefore) {
            healthLoss += (healthBefore - this.health) * healthRate;
            int lost = (int) healthLoss;
            healthLoss -= lost;
            this.health = healthBefore - lost;
        }
        float happinessRate = sanctuaryRate() * (hasTrait(Trait.EMOTIONAL_ARMOR) ? 0.7f : 1f);
        if (happinessRate < 1f && this.happiness < happinessBefore) {
            happinessLoss += (happinessBefore - this.happiness) * happinessRate;
            int lost = (int) happinessLoss;
            happinessLoss -= lost;
            this.happiness = Math.min(happinessLimit(), happinessBefore - lost);
        }
    }

    /** SECOND_WIND: the first time this kid would die, they recover instead. */
    private boolean trySecondWind() {
        if (secondWindUsed || !hasTrait(Trait.SECOND_WIND)) return false;
        secondWindUsed = true;
        this.health       = Math.max(this.health, 25);
        this.hunger       = Math.max(this.hunger, 50);
        this.higiene      = Math.max(this.higiene, 50);
        this.happiness    = Math.min(happinessLimit(), Math.max(this.happiness, 40));
        this.mentalHealth = Math.max(this.mentalHealth, 40);
        this.daysVeryLow = 0;
        this.daysLowHappiness = 0;
        return true;
    }

    /** MIRACLE_WORKER: brings a dead kid back with average stats. */
    public void revive() {
        this.dead = false;
        this.health = 50;
        this.hunger = 60;
        this.higiene = 60;
        this.energy = 60;
        this.happiness = 50;
        this.social = 50;
        this.mentalHealth = 50;
        this.status = KidStatus.NONE;
        this.happinessCap = 100;
        this.daysLowHappiness = 0;
        this.daysVeryLow = 0;
        this.daysLowSocial = 0;
        this.videoGameUses = 0;
        if (textureName.contains("child"))      this.kidTexture = kidsTextures[1];
        else if (textureName.contains("teen"))  this.kidTexture = kidsTextures[2];
        else if (textureName.contains("adult")) this.kidTexture = kidsTextures[3];
        else                                    this.kidTexture = kidsTextures[0];
    }

    private void checkKidsHealth() {
        if (this.hunger < 20) {
            this.happiness -= 5;
            this.health -= 4;
        }
        if (this.higiene < 20) {
            this.happiness -= 5;
            this.health -= 1;
        }

        // Self-harm: extra health drain when status is active
        if (suffers(KidStatus.SELF_HARMING)) {
            this.health -= 2;
        }

        regenerateHealth();

        // Enforce happiness cap (set by statuses like INCEL)
        if (this.happiness > happinessLimit()) {
            this.happiness = happinessLimit();
        }
        if (this.happiness < 0) {
            this.happiness = 0;
        }
    }

    /** Heals slowly while fed and clean. Self-harming kids don't heal on their own. */
    private void regenerateHealth() {
        boolean wellCared = this.hunger >= REGEN_MIN_HUNGER && this.higiene >= REGEN_MIN_HYGIENE
                && !suffers(KidStatus.SELF_HARMING);
        if (!wellCared || this.health <= 0 || this.health >= 100) {
            healthRegen = 0f;
            return;
        }
        healthRegen += REGEN_HEALTH_PER_DAY;
        int healed = (int) healthRegen;
        healthRegen -= healed;
        this.health = Math.min(100, this.health + healed);
    }

    /** Layer 2: Well-being effects that make Layer 1 harder when neglected. */
    private void applyLayer2Effects() {
        // --- Happiness effects ---
        // Low happiness drains submission passively (unhappy kids misbehave more)
        if (this.happiness < 40) {
            this.submission = Math.max(0, this.submission - 2);
        }
        if (this.happiness < 20) {
            this.submission = Math.max(0, this.submission - 3); // stacks: total -5/day
        }

        // Low happiness speeds up energy decay
        if (this.happiness < 30) {
            this.energy = Math.max(0, this.energy - 1); // extra energy drain
        }

        // --- Social effects ---
        // Low social makes happiness drain faster (loneliness compounds unhappiness)
        if (this.social < 20) {
            this.happiness = Math.max(0, this.happiness - 2);
        }
        if (this.social < 10) {
            this.happiness = Math.max(0, this.happiness - 3); // stacks: total -5/day from loneliness
        }

        // --- Mental Health effects ---
        // Very low mental health: passive happiness drain (despair)
        if (this.mentalHealth < 20) {
            this.happiness = Math.max(0, this.happiness - 2);
        }
    }

    /**
     * Tracks consecutive days of low stats and triggers dark comedy statuses.
     * Returns a newly triggered KidStatus, or null if nothing new happened.
     */
    private KidStatus trackSustainedNeglect() {
        // Already has a terminal status — don't overwrite
        if (this.status == KidStatus.SUICIDE) return null;

        // BROKEN_SPIRIT: very submissive kids don't accumulate neglect
        if (this.submission >= 90 && hasTrait(Trait.BROKEN_SPIRIT)) return null;

        KidStatus newlyTriggered = null;

        // GUARDIAN_ANGEL: neglect has to last 20 days longer
        int extraDays = hasTrait(Trait.GUARDIAN_ANGEL) ? 20 : 0;
        // SAFE_SPACE: no self-harm, and kids already affected recover
        boolean safeSpace = hasTrait(Trait.SAFE_SPACE);
        if (safeSpace && this.status == KidStatus.SELF_HARMING) this.status = KidStatus.NONE;

        // --- Track low happiness for self-harm ---
        if (this.happiness < 20) {
            this.daysLowHappiness++;
        } else {
            this.daysLowHappiness = Math.max(0, this.daysLowHappiness - 1); // slow recovery
        }

        // Self-harm triggers after 7 consecutive days of low happiness
        if (!safeSpace && this.daysLowHappiness >= 7 + extraDays && this.status == KidStatus.NONE) {
            this.status = KidStatus.SELF_HARMING;
            newlyTriggered = KidStatus.SELF_HARMING;
        }

        // --- Track very low happiness + mental health for suicide ---
        if (this.happiness < 15 && this.mentalHealth < 15) {
            this.daysVeryLow++;
        } else {
            this.daysVeryLow = Math.max(0, this.daysVeryLow - 1);
        }

        // Suicide triggers after 14 days of sustained crisis
        if (this.daysVeryLow >= 14 + extraDays && this.status != KidStatus.SUICIDE && !trySecondWind()) {
            this.status = KidStatus.SUICIDE;
            newlyTriggered = KidStatus.SUICIDE;
            killKid();
        }

        // --- Track low social for incel pipeline ---
        if (this.social < 10) {
            this.daysLowSocial++;
        } else {
            this.daysLowSocial = Math.max(0, this.daysLowSocial - 1);
        }

        // Incel triggers after 21 days (3 weeks) of social deprivation
        if (this.daysLowSocial >= 21 + extraDays && this.status == KidStatus.NONE) {
            this.status = KidStatus.INCEL;
            this.happinessCap = 40;
            newlyTriggered = KidStatus.INCEL;
        }

        // --- Autism diagnosis: tracked via videoGameUses + low social ---
        // (videoGameUses incremented in KidsActions.playVideogame)
        if (this.videoGameUses >= 15 && this.social < 20 && this.status == KidStatus.NONE) {
            this.status = KidStatus.DIAGNOSED_AUTISM;
            newlyTriggered = KidStatus.DIAGNOSED_AUTISM;
        }

        return newlyTriggered;
    }

    private void subtractDailyStats() {
        float rate = sanctuaryRate();
        hungerDecay  += 1.8f * rate;
        higieneDecay += 0.75f * rate * (hasTrait(Trait.CLEAN_FREAK) ? 0.5f : 1f);
        energyDecay  += 0.5f * rate;

        int hungerLost  = (int) hungerDecay;
        int hygieneLost = (int) higieneDecay;
        int energyLost  = (int) energyDecay;

        hungerDecay  -= hungerLost;
        higieneDecay -= hygieneLost;
        energyDecay  -= energyLost;

        this.hunger  = Math.max(0, this.hunger  - hungerLost);
        this.higiene = Math.max(0, this.higiene - hygieneLost);
        this.energy  = Math.max(0, this.energy  - energyLost);
        // Social only decays after age 3 — babies/toddlers don't need socialization
        if (this.social > 0 && this.age >= 3) {
            socialDecay += rate;
            int socialLost = (int) socialDecay;
            socialDecay -= socialLost;
            this.social = Math.max(0, this.social - socialLost);
        }
    }

    private void killKid() {
        this.health = 0;
        this.happiness = 0;
        this.hunger = 0;
        this.higiene = 0;
        this.energy = 0;
        this.social = 0;
        this.mentalHealth = 0;
        this.kidTexture = new Texture(Gdx.files.internal("deadKids/grave.png"));
        this.dead = true;
    }
}
