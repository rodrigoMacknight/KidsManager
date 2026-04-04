package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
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
    public int happiness = 100;
    public int submission = 50;

    //attributes
    public int social = 50;
    public int mentalHealth = 50;
    public int intelligence = 50;
    public int fitness = 50;
    public int creativity = 50;

    public String textureName;
    public int textureVariant; // 0-3, original random index, never changes
    public Texture kidTexture;
    public Texture[] kidsTextures = new Texture[4];
    public boolean dead = false;
    public Babysitter claimedBy = null; // babysitter walking toward this kid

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
    private ActionIndicator actionIndicator;

    public Kid(float x, float y) {
        this.name = KidNameGenerator.getRandomName();
        this.age = 0;
        getRandomBabyTextureArray();
        this.kidTexture = kidsTextures[0];
        this.setSize(67.5f, 85.5f); // 10% smaller (was 75x95)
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

    public void showActionIndicator(Texture icon, Stage stage, float duration, Runnable onComplete) {
        clearActionIndicator();
        System.out.println("[INDICATOR] Starting action on " + this.name + " for " + duration + "s");

        // Wrap the completion callback to ensure we clear the indicator
        Runnable wrappedCallback = () -> {
            System.out.println("[INDICATOR] Action completed on " + this.name);
            if (onComplete != null) onComplete.run();
            actionIndicator = null; // Clear reference
        };

        actionIndicator = new ActionIndicator(icon, this, duration, wrappedCallback);
        stage.addActor(actionIndicator);
    }

    public void clearActionIndicator() {
        if (actionIndicator != null) {
            System.out.println("[INDICATOR] Clearing action indicator on " + this.name);
            ActionIndicator temp = actionIndicator;
            actionIndicator = null; // Clear reference first to avoid recursion
            temp.remove();
        }
    }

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
        batch.draw(kidTexture, getX(), getY(), getWidth(), getHeight());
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

    public void passDay() {
        subtractDailyStats();
        checkKidsHealth();
        if (this.health <= 0) {
            killKid();
        }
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
        if (this.happiness < 0) {
            this.happiness = 0;
        }
    }

    private void subtractDailyStats() {
        hungerDecay  += 1.8f;
        higieneDecay += 0.75f;
        energyDecay  += 0.5f;

        int hungerLost  = (int) hungerDecay;
        int hygieneLost = (int) higieneDecay;
        int energyLost  = (int) energyDecay;

        hungerDecay  -= hungerLost;
        higieneDecay -= hygieneLost;
        energyDecay  -= energyLost;

        this.hunger  = Math.max(0, this.hunger  - hungerLost);
        this.higiene = Math.max(0, this.higiene - hygieneLost);
        this.energy  = Math.max(0, this.energy  - energyLost);
        if (this.social > 0) this.social -= 1;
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
