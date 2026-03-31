package com.mygdx.kidsmanager.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

public class OutlinedLabel extends Label {
    private static final float OFFSET = 1.5f;
    private Color outlineColor = Color.BLACK;

    public OutlinedLabel(CharSequence text, LabelStyle style) {
        super(text, style);
    }

    public void setOutlineColor(Color color) {
        this.outlineColor = color;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        Color original = getStyle().fontColor;

        // Draw outline (8 directions)
        getStyle().fontColor = outlineColor;
        float x = getX(), y = getY();

        setPosition(x - OFFSET, y); super.draw(batch, parentAlpha);
        setPosition(x + OFFSET, y); super.draw(batch, parentAlpha);
        setPosition(x, y - OFFSET); super.draw(batch, parentAlpha);
        setPosition(x, y + OFFSET); super.draw(batch, parentAlpha);
        setPosition(x - OFFSET, y - OFFSET); super.draw(batch, parentAlpha);
        setPosition(x + OFFSET, y - OFFSET); super.draw(batch, parentAlpha);
        setPosition(x - OFFSET, y + OFFSET); super.draw(batch, parentAlpha);
        setPosition(x + OFFSET, y + OFFSET); super.draw(batch, parentAlpha);

        // Draw main text
        setPosition(x, y);
        getStyle().fontColor = original;
        super.draw(batch, parentAlpha);
    }
}
