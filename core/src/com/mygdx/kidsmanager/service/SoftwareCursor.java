package com.mygdx.kidsmanager.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.graphics.Camera;

/**
 * Software-rendered cursor that appears in screen recordings.
 * Call {@link #render(Camera)} after stage.draw() in each screen.
 */
public class SoftwareCursor {
    private static Texture texture;
    private static TextureRegion region;
    private static Texture texturePressed;
    private static TextureRegion regionPressed;
    private static final int SIZE = 64;
    private static final int HOTSPOT_X = 32; // offset so the "finger tip" is at click point
    private static final int HOTSPOT_Y = 0;
    private static final float ROTATION = 40f; // degrees counter-clockwise
    private final Vector3 tmp = new Vector3();
    private final SpriteBatch batch;

    public SoftwareCursor() {
        if (texture == null) {
            texture = new Texture(Gdx.files.internal("babyhand.png"));
            texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            region = new TextureRegion(texture);
        }
        if (texturePressed == null) {
            texturePressed = new Texture(Gdx.files.internal("babyCursorHandPressed.png"));
            texturePressed.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            regionPressed = new TextureRegion(texturePressed);
        }
        batch = new SpriteBatch();
        // Hide the OS cursor
        Gdx.input.setCursorCatched(false);
        // Set an empty/invisible system cursor
        com.badlogic.gdx.graphics.Pixmap empty = new com.badlogic.gdx.graphics.Pixmap(2, 2, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        Gdx.graphics.setCursor(Gdx.graphics.newCursor(empty, 0, 0));
        empty.dispose();
    }

    public void render(Camera camera) {
        // Unproject screen mouse coords to world coords
        tmp.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(tmp);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        boolean pressed = Gdx.input.isButtonPressed(com.badlogic.gdx.Input.Buttons.LEFT);
        TextureRegion active = pressed ? regionPressed : region;
        // Draw rotated 40° CCW around the hotspot (origin = hotspot relative to bottom-left of sprite)
        float originX = HOTSPOT_X;
        float originY = SIZE - HOTSPOT_Y; // hotspot from bottom-left
        batch.draw(active,
                tmp.x - originX - 5, tmp.y - originY + 8, // position (nudged left 5, up 8)
                originX, originY,                   // origin for rotation
                SIZE, SIZE,                          // width, height
                1f, 1f,                              // scale
                ROTATION);                           // rotation degrees CCW
        batch.end();
    }

    public void dispose() {
        batch.dispose();
        // Don't dispose texture — it's shared/static
    }
}
