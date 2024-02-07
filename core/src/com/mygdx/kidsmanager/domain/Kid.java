package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;

import java.util.Random;

public class Kid extends Actor {
    public String name;
    public int age;
    public Texture kidTexture;
    public int hunger = 100;
    public int happiness = 100;
    public int health = 100;
    public boolean isPopupVisible = false;
    public Kid(float x, float y) {
        this.name = getRandomName();
        this.age = 0;
        this.kidTexture = getRandomBabyTexture();
        this.setSize(75, 95);
        this.setPosition(x + 25, y + 10);
    }

    private String getRandomName() {
        return "Kid";
    }


    private Texture getRandomBabyTexture() {
        String[] babyImages = {"kids/baby1.png", "kids/baby2.png", "kids/baby3.png", "kids/baby4.png"};
        Random random = new Random();
        int index = random.nextInt(babyImages.length);
        return new Texture(Gdx.files.internal(babyImages[index]));
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        batch.draw(kidTexture, getX(), getY(), getWidth(), getHeight());
    }
}
