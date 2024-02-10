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
    public Texture kidTexture;
    public int hunger = 100;
    public int happiness = 100;
    public int health = 100;
    public String textureName;
    public  Texture[] kidsTextures = new Texture[4];
    public Kid(float x, float y) {
        this.name = getRandomName();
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
}
