package com.mygdx.kidsmanager.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;

import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

public class BabysitterButton extends ImageButton {
    Texture hiredTexture;
    public boolean hired = false;
    public BabysitterButton(TextureRegionDrawable imageUp,
                            TextureRegionDrawable imageDown,
                            Texture imageHired) {
        super(imageUp, imageDown);
        this.hiredTexture = imageHired;
    }


    @Override
    public void draw(Batch batch, float parentAlpha) {
        updateImage();

        if (hired) {
            batch.draw(hiredTexture, getX(), getY(), getWidth(), getHeight());
        } else {
            super.draw(batch, parentAlpha);
        }
    }


}
