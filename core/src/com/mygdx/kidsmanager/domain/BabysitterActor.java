package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;

/**
 * In-world placeholder for a babysitter. Renders as a colored rectangle
 * with a label until proper walking sprites are available.
 */
public class BabysitterActor extends Actor {
    private Texture texture;
    private String label;

    public BabysitterActor(float x, float y, String label, Color color) {
        this.label = label;
        setPosition(x, y);
        setSize(50, 70);

        // Create a solid-color placeholder texture
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        texture = new Texture(pixmap);
        pixmap.dispose();
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        batch.setColor(getColor());
        batch.draw(texture, getX(), getY(), getWidth(), getHeight());
        batch.setColor(Color.WHITE);
    }

    public void dispose() {
        texture.dispose();
    }
}
