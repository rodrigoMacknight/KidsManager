package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;

/**
 * A semi-transparent "shadow" of a kid, shown at the target position
 * while the babysitter is on her way to relocate the kid.
 * Draws the kid's texture at 60% opacity with a dotted white border.
 */
public class KidGhost extends Actor {
    private final Texture kidTexture;
    private final Texture borderTexture;
    private static final float OPACITY = 0.6f;
    private static final int BORDER_THICKNESS = 2;
    private static final int DASH_LENGTH = 6;
    private static final int GAP_LENGTH = 4;

    public KidGhost(Texture kidTexture, float x, float y, float width, float height) {
        this.kidTexture = kidTexture;
        setPosition(x, y);
        setSize(width, height);
        // Only a marker: clicks and drags must reach whatever is underneath
        setTouchable(Touchable.disabled);
        this.borderTexture = createDottedBorder((int) width, (int) height);
    }

    private static Texture createDottedBorder(int w, int h) {
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        pm.setColor(1f, 1f, 1f, 0.9f);

        // Top and bottom edges
        for (int x = 0; x < w; x++) {
            boolean on = ((x / DASH_LENGTH) % 2 == 0);
            if (on) {
                for (int t = 0; t < BORDER_THICKNESS && t < h; t++) {
                    pm.drawPixel(x, t);         // top
                    pm.drawPixel(x, h - 1 - t); // bottom
                }
            }
        }
        // Left and right edges
        for (int y = 0; y < h; y++) {
            boolean on = ((y / DASH_LENGTH) % 2 == 0);
            if (on) {
                for (int t = 0; t < BORDER_THICKNESS && t < w; t++) {
                    pm.drawPixel(t, y);         // left
                    pm.drawPixel(w - 1 - t, y); // right
                }
            }
        }

        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        // Kid texture at 60% opacity
        batch.setColor(1f, 1f, 1f, OPACITY * parentAlpha);
        batch.draw(kidTexture, getX(), getY(), getWidth(), getHeight());
        // Dotted border at full white
        batch.setColor(1f, 1f, 1f, parentAlpha);
        batch.draw(borderTexture, getX(), getY(), getWidth(), getHeight());
        batch.setColor(Color.WHITE);
    }

    public void dispose() {
        if (borderTexture != null) borderTexture.dispose();
    }
}
