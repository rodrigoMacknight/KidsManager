package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public class NecessityIcon extends Actor {
    private Texture texture;
    private Kid kid;
    private float offsetX, offsetY;

    public NecessityIcon(Texture texture, Kid kid, float offsetX, float offsetY, float size) {
        this.texture = texture;
        this.kid = kid;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        setSize(size, size);
        updatePosition();
    }

    public void setOnClick(Runnable action) {
        addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        });
    }

    public void updatePosition() {
        setPosition(kid.getX() + offsetX, kid.getY() + offsetY);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        updatePosition();
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (!isVisible()) return;
        batch.draw(texture, getX(), getY(), getWidth(), getHeight());
    }
}
