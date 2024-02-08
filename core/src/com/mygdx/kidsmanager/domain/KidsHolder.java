package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.graphics.Color;

public class KidsHolder extends Actor {
    public Texture frameImages;
    public Kid kid;
    private ShapeRenderer shapeRenderer;

    public KidsHolder(Texture kidPhoto, float x, float y) {
        this.kid = null;
        this.frameImages = kidPhoto;
        this.setSize(127, 127);
        this.setPosition(x, y);
        shapeRenderer = new ShapeRenderer();
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);

        // Draw the frame image
        batch.draw(frameImages, getX(), getY(), getOriginX(), getOriginY(), getWidth(), getHeight(),
                getScaleX(), getScaleY());

        // Draw the selection square if the kid is selected
        if (kid != null && kid.isSelected) {
            drawSelectionSquare(batch);
        }
    }

    private void drawSelectionSquare(Batch batch) {
        float borderWidth = 2f;
        float x = getX() - borderWidth;
        float y = getY() - borderWidth;
        float width = getWidth() + 2 * borderWidth;
        float height = getHeight() + 2 * borderWidth;

        batch.end();
        shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.GREEN);
        shapeRenderer.rect(x, y, width, height);
        shapeRenderer.end();
        batch.begin();
    }

    public void setKid(Kid kid) {
        this.kid = kid;
        //this.frameImages =  kid.kidTexture;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        // Update the actor logic here
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
