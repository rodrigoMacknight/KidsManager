package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.mygdx.kidsmanager.service.KidNameGenerator;

import java.util.Random;

public class Kid extends Actor {
    public static final int necessityRatio = 3;
    public String name;
    public int age;
    public int monthAge;

    //stats
    public int health = 100;
    public int hunger = 10;
    public int higiene = 100;
    public  int energy = 100;

    public int submission = 80;


    public  int social = 100;
    public int affection = 100;
    public  int mentalHealth = 100;

    //attributes
    public int intelligence = 0;
    public int fitness = 0;
    public int creativity = 0;

    public String textureName;
    public Texture kidTexture;
    public  Texture[] kidsTextures = new Texture[4];
    public boolean dead = false;

    private int suicidalTendency = 0;

    public Texture selectorTexture = new Texture(Gdx.files.internal("selector.png"));
    public Texture needFood = new Texture(Gdx.files.internal("buttons/foodBtnUp.png"));
    public Texture needBath = new Texture(Gdx.files.internal("buttons/bathBtnUp.png"));
    public Texture needSleep = new Texture(Gdx.files.internal("buttons/napBtnUp.png"));
    public Texture needSpanking = new Texture(Gdx.files.internal("buttons/slapBtnUp.png"));
    public Texture needSocial = new Texture(Gdx.files.internal("buttons/socializeBtnUp.png"));
    public Texture needAffection = new Texture(Gdx.files.internal("buttons/playBtnUp.png"));
    public boolean selected;
    private int selectedSize;
    private int selectDelay = 2;

    public Kid(float x, float y) {
        this.name = KidNameGenerator.getRandomName();
        this.age = 0;
        getRandomBabyTextureArray();
        this.kidTexture = kidsTextures[0];
        this.setSize(75, 95);
        this.setPosition(x + 25, y + 10);
        this.setZIndex(0);
    }

    private void getRandomBabyTextureArray() {
        String baby = "baby";
        String child = "child";
        String teen = "teen";
        String adult = "adult";
        Random random = new Random();
        int index = random.nextInt(4); //theres 4 childs for now'
        kidsTextures[0] = new Texture(Gdx.files.internal("kids/" + baby + (index + 1) + ".png"));
        kidsTextures[1] = new Texture(Gdx.files.internal("kids/" + child + (index + 1) + ".png"));
        kidsTextures[2] = new Texture(Gdx.files.internal("kids/" + teen + (index + 1) + ".png"));
        kidsTextures[3] = new Texture(Gdx.files.internal("kids/" + adult + (index + 1) + ".png"));
        this.textureName ="baby" + (index + 1) + ".png";

    }


    @Override
    public void draw(Batch batch, float parentAlpha) {
        showSelector(batch);

        batch.draw(kidTexture, getX(), getY(), getWidth(), getHeight());
        showNecessities(batch);
    }

    private void showNecessities(Batch batch) {
        if (this.dead) {
            return;
        }
        if(this.higiene < 20) {
            batch.draw(needBath, getX() + 70, getY() + 5  , getWidth() / necessityRatio
                 ,getHeight() / necessityRatio );
        }
        if(this.hunger > 70 ) {
            batch.draw(needFood, getX() + 70, getY() + 35 , getWidth() / necessityRatio
                    , getHeight() / necessityRatio);
        }
        if(this.energy < 30) {
            batch.draw(needSleep, getX() + 70, getY() + 65 , getWidth() / necessityRatio
                    , getHeight() / necessityRatio);
        }
        if (this.submission  < 30) {
            batch.draw(needSpanking, getX() - 20 , getY() + 5 , getWidth() / necessityRatio
                    , getHeight() / necessityRatio);
        }
        if (this.social < 30) {
            batch.draw(needSocial, getX() - 20 , getY() + 35 , getWidth() / necessityRatio
                    , getHeight() / necessityRatio);
        }
        if (this.affection < 30) {
            batch.draw(needAffection, getX() - 20 , getY() + 65 , getWidth() / necessityRatio
                    , getHeight() / necessityRatio);
        }



    }

    private void showSelector(Batch batch) {
        if(this.selected){
            batch.draw(selectorTexture, getX() - 5, getY() - 5, getWidth() + 10 +
                    this.selectedSize, getHeight() + selectedSize);
        }

        if (selectDelay == 0) {
            selectDelay = 3;
            if(this.selectedSize > 5) {
                this.selectedSize = 0;
            } else {
                selectedSize++;
            }
        } else {
            selectDelay--;
        }
    }

    public void grownTexture() {

        if (this.textureName.contains("baby")){
            this.kidTexture = this.kidsTextures[1];
            this.textureName = "child" + this.textureName.charAt(textureName.length() -1);
        }
        else if (this.textureName.contains("child")) {
            this.kidTexture = this.kidsTextures[2];
            this.textureName = "teen" + this.textureName.charAt(textureName.length() -1);
        }
        else if (this.textureName.contains("teen")) {
            this.kidTexture = this.kidsTextures[3];
            this.textureName = "adult" + this.textureName.charAt(textureName.length() -1);
        }

    }

    public KidStatus passDay() {
//        System.out.println("Passing day");
        subtractDailyStats();

        checkKidsHealth();

        checkKidsSecondaryStatus();

        if (suicidalTendency > 200) {
            killKid();
            return KidStatus.SUICIDED;
        }


        if (this.health <= 0) {
            killKid();
            return KidStatus.DEAD;
        }

        return KidStatus.ALIVE;

    }

    private void checkKidsSecondaryStatus() {
        if (this.affection < 30) {
            this.suicidalTendency++;
        }
        if (this.mentalHealth < 30) {
            this.suicidalTendency++;
        }
        if (this.social < 30) {
            this.suicidalTendency++;
        }

    }

    private void checkKidsHealth() {
        if (this.hunger > 80) {
//            this.affection -= 5;
            this.health -= 4;
        }
        if (this.higiene < 20) {
//            this.affection -= 5;
            this.health -= 1;
        }
//        if ( this.affection < 0) {
//            this.affection = 0;
//        }

    }

    private void subtractDailyStats() {
        if (this.hunger < 100) {
            this.hunger += 1;
        }
        if (this.higiene > 0) {
            this.higiene -= 1 ;
        }
        if (this.energy > 0) {
            this.energy -= 1;
        }
        if (this.social > 0) {
            this.social -= 1;
        }
        if (this.affection > 0) {
            this.affection -= 1;
        }
//        if (this.mentalHealth > 0) {
//            this.mentalHealth -= 1;
//        }
    }

    private void killKid() {
        this.health = 0;
        this.affection = 0;
        this.hunger = 0;
        this.higiene = 0;
        this.energy = 0;
        this.social = 0;
        this.mentalHealth = 0;
        this.kidTexture = new Texture(Gdx.files.internal("deadKids/grave.png"));
        this.dead = true;
    }
}
