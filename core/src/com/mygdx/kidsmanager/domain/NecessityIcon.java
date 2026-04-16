package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public class NecessityIcon extends Actor {
    private Texture texture;
    private Kid kid;
    private float offsetX, offsetY;
    private float urgency = 0f; // 0=none, 0.5=warning, 1.0=critical

    private static ShapeRenderer shapeRenderer;

    public NecessityIcon(Texture texture, Kid kid, float offsetX, float offsetY, float size) {
        this.texture = texture;
        this.kid = kid;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        setSize(size, size);
        updatePosition();
        if (shapeRenderer == null) {
            shapeRenderer = new ShapeRenderer();
        }
    }

    public void setUrgency(float urgency) {
        this.urgency = urgency;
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

        if (urgency > 0f) {
            batch.end();

            shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(1f, 0f, 0f, urgency * 0.65f);
            shapeRenderer.rect(getX(), getY(), getWidth(), getHeight());
            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);

            batch.begin();
        }
    }
}
