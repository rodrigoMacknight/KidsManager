package com.mygdx.kidsmanager.view;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.mygdx.kidsmanager.domain.Kid;

public class KidsHolder extends Actor {
    public Image frameImages;
    public Kid kid;


    public KidsHolder(Image kidPhoto, float x, float y) {
        this.kid = null;
        this.frameImages = kidPhoto;
        this.frameImages.setSize(130, 130);
        this.frameImages.setPosition(x, y);

        this.setPosition(x,y);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        frameImages.draw(batch, parentAlpha);
    }

    public void setKid(Kid kid) {
        this.kid = kid;
        this.frameImages =  new Image(kid.kidTexture);
        this.frameImages.setSize(130, 130);
        this.frameImages.setPosition(this.getX(), this.getY());
    }
}
