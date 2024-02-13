package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;

import java.util.Random;

public class Kid extends Actor {


    public String name;
    public int age;
    public int monthAge;

    public int hunger = 10;
    public int happiness = 100;
    public int health = 100;

    public int higiene = 100;
    public int submission = 80;
    public  int energy = 100;
    public int fitness = 50;
    public  int social = 50;
    public  int education = 50;
    public int intelligence = 50;

    public String textureName;
    public Texture kidTexture;
    public  Texture[] kidsTextures = new Texture[4];
    public boolean dead = false;

    public Kid(float x, float y) {
        this.name = KidsNames.getRandomName();
        this.age = 0;
        getRandomBabyTextureArray();
        this.kidTexture = kidsTextures[0];
        this.setSize(75, 95);
        this.setPosition(x + 25, y + 10);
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

    private String getRandomName() {
        return "Kid";
    }

//    private Texture getRandomBabyTexture() {
//        String[] babyImages = {"kids/baby1.png", "kids/baby2.png", "kids/baby3.png", "kids/baby4.png"};
//        Random random = new Random();
//        int index = random.nextInt(babyImages.length);
//        this.textureName = babyImages[index];
//        return new Texture(Gdx.files.internal(textureName));
//    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        batch.draw(kidTexture, getX(), getY(), getWidth(), getHeight());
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

    public void passDay() {
//        System.out.println("Passing day");
        subtractDailyStats();

        checkKidsHealth();

        if (this.health <= 0) {
            killKid();
        }

    }

    private void checkKidsHealth() {
        if (this.hunger > 80) {
            this.happiness -= 5;
            this.health -= 3;
        }
        if (this.higiene < 20) {
            this.happiness -= 5;
            this.health -= 1;
        }
    }

    private void subtractDailyStats() {
        if (this.hunger < 100) {
            this.hunger += 1;
        }
        if (this.higiene > 0) {
            this.higiene -= 2;
        }
        if (this.energy > 0) {
            this.energy -= 2;
        }
        if (this.social > 0) {
            this.social -= 2;
        }
        if (this.education > 0) {
            this.education -= 1;
        }
    }

    private void killKid() {
        this.health = 0;
        this.happiness = 0;
        this.hunger = 0;
        this.higiene = 0;
        this.energy = 0;
        this.social = 0;
        this.education = 0;
        this.kidTexture = new Texture(Gdx.files.internal("deadKids/grave.png"));
        this.dead = true;
    }
}
