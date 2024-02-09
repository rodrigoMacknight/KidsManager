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
    public Kid kid;

    public KidsHolder(Texture kidPhoto, float x, float y) {
        this.kid = null;
        this.frameImages = kidPhoto;
        this.setSize(127, 127);
        this.setPosition(x,y);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        // Apply the actor's position and scaling to the batch
        batch.draw(frameImages, getX(), getY(), getWidth(), getHeight());
    }

    public void setKid(Kid kid) {
        this.kid = kid;
        //this.frameImages =  kid.kidTexture;
    }
    public void kidsAge() {
        if (kid != null && kid.age > 1 && !kid.isGrown()) {
            kid.kidsAge();  // Assuming this method modifies the Kid object
            kid.kidsFirstGrowth();  // Assuming this method modifies the Kid object
        }
    }
}
