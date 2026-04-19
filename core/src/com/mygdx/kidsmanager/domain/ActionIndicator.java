package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;

public class ActionIndicator extends Actor {

    private static final float SIZE   = 44f;
    private static final float BORDER = 3f;

    private static ShapeRenderer shapeRenderer;

    private final Texture iconTexture;
    private final Kid kid;
    private final float duration;
    private final Runnable onComplete;
    private float elapsed = 0f;
    private boolean completed = false;
    private float xOffset = 0f; // set by Kid to arrange indicators side-by-side

    public ActionIndicator(Texture iconTexture, Kid kid, float duration, Runnable onComplete) {
        this.iconTexture = iconTexture;
        this.kid = kid;
        this.duration = duration;
        this.onComplete = onComplete;
        setSize(SIZE, SIZE);
        updatePosition();
        if (shapeRenderer == null) {
            shapeRenderer = new ShapeRenderer();
        }
    }

    public void setXOffset(float offset) { this.xOffset = offset; }

    private void updatePosition() {
        setPosition(
            kid.getX() + kid.getWidth() / 2f - SIZE / 2f + xOffset,
            kid.getY() + kid.getHeight() + 6f
        );
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        updatePosition();
        if (completed) return;
        if (com.mygdx.kidsmanager.Screen.PlayScreen.isPaused) return;
        elapsed += delta * com.mygdx.kidsmanager.Screen.PlayScreen.speedMultiplier;
        if (elapsed >= duration) {
            com.mygdx.kidsmanager.GameLog.indicatorAct("Action countdown finished for " + kid.name + " after " + elapsed + "s");
            completed = true;
            if (onComplete != null) {
                com.mygdx.kidsmanager.GameLog.indicatorAct("Running completion callback for " + kid.name);
                onComplete.run();
            }
            // Clear the kid's reference to this indicator
            kid.clearActionIndicator();
            remove();
            com.mygdx.kidsmanager.GameLog.indicatorAct("Removed indicator from stage for " + kid.name);
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        float x  = getX();
        float y  = getY();
        float bx = x - BORDER;
        float by = y - BORDER;
        float bw = SIZE + 2 * BORDER;
        float bh = SIZE + 2 * BORDER;

        // Centre-lines of each border side
        float top = by + bh - BORDER / 2f;
        float bot = by       + BORDER / 2f;
        float lft = bx       + BORDER / 2f;
        float rgt = bx + bw  - BORDER / 2f;
        float cx  = bx + bw  / 2f;

        float progress = (duration > 0) ? Math.min(elapsed / duration, 1f) : 1f;

        // Clockwise segments from top-center: [x1, y1, x2, y2]
        float[][] segs = {
            {cx,  top, rgt,  top},  // top  → top-right corner
            {rgt, top, rgt,  bot},  // right side down
            {rgt, bot, lft,  bot},  // bottom right → left
            {lft, bot, lft,  top},  // left side up
            {lft, top, cx,   top},  // top-left → top-center (close)
        };

        float totalPerimeter = 0;
        for (float[] seg : segs) totalPerimeter += segLen(seg);
        float target = progress * totalPerimeter;

        batch.end();
        shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Dark square border background
        shapeRenderer.setColor(0f, 0f, 0f, 0.60f);
        shapeRenderer.rect(bx,            by + bh - BORDER, bw,    BORDER); // top
        shapeRenderer.rect(bx,            by,                bw,    BORDER); // bottom
        shapeRenderer.rect(bx,            by,                BORDER, bh);   // left
        shapeRenderer.rect(bx + bw - BORDER, by,            BORDER, bh);   // right

        // Yellow progress border, traces clockwise
        shapeRenderer.setColor(1f, 0.88f, 0.2f, 0.95f);
        float drawn = 0;
        for (float[] seg : segs) {
            if (drawn >= target) break;
            float len     = segLen(seg);
            float drawLen = Math.min(target - drawn, len);
            drawPartialSeg(shapeRenderer, seg, drawLen / len);
            drawn += len;
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
        batch.begin();

        batch.draw(iconTexture, x, y, SIZE, SIZE);
    }

    private static float segLen(float[] seg) {
        return Math.abs(seg[2] - seg[0]) + Math.abs(seg[3] - seg[1]);
    }

    private static void drawPartialSeg(ShapeRenderer sr, float[] seg, float t) {
        float ex = seg[0] + (seg[2] - seg[0]) * t;
        float ey = seg[1] + (seg[3] - seg[1]) * t;
        boolean horizontal = Math.abs(seg[2] - seg[0]) > Math.abs(seg[3] - seg[1]);
        if (horizontal) {
            float minX = Math.min(seg[0], ex);
            sr.rect(minX, seg[1] - BORDER / 2f, Math.abs(ex - seg[0]), BORDER);
        } else {
            float minY = Math.min(seg[1], ey);
            sr.rect(seg[0] - BORDER / 2f, minY, BORDER, Math.abs(ey - seg[1]));
        }
    }
}
