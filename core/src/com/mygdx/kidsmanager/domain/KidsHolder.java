package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.mygdx.kidsmanager.domain.Kid;

import java.util.Random;

public class KidsHolder extends Actor {
    public Texture frameImages;
    public Texture healthBar;
    public Texture redHealthBar;
    public Kid kid;

    public KidsHolder(Texture kidPhoto, float x, float y, Texture healthBar, Texture redHealthBar) {
        this.kid = null;
        this.healthBar = healthBar;
        this.redHealthBar = redHealthBar;
        this.frameImages = kidPhoto;
        this.setSize(127, 127);
        this.setPosition(x,y);
        this.setZIndex(1);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        // Apply the actor's position and scaling to the batch
        batch.draw(frameImages, getX(), getY(), getWidth(), getHeight());


        if (kid != null) {
            if (kid.health >= 30) {
                float widthPercentage = (getWidth() - 30) / 100 * kid.health;
                batch.draw(healthBar, getX() + 15, getY() + 45, widthPercentage, getHeight());
            } else {
                float widthPercentage = (getWidth() - 30) / 100 * kid.health;
                batch.draw(redHealthBar, getX() + 15, getY() + 45, widthPercentage, getHeight());
            }
        }
    }
    public void setKid(Kid kid) {
        this.kid = kid;
    }
}
