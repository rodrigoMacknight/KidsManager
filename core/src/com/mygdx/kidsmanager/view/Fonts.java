package com.mygdx.kidsmanager.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

public class Fonts {
    public final Label.LabelStyle font12LabelStyle;
    public final Label.LabelStyle font10LabelStyle;
    public final Label.LabelStyle font7LabelStyle;
    public BitmapFont font12;
    public BitmapFont font10;
    public BitmapFont font7;

    public Fonts() {
        font12 = loadWhiteFont("pressStart12.fnt", "pressStart12.png");
        font12LabelStyle = new Label.LabelStyle(font12, Color.WHITE);

        font10 = loadWhiteFont("pressStart10.fnt", "pressStart10.png");
        font10LabelStyle = new Label.LabelStyle(font10, Color.WHITE);

        font7 = loadWhiteFont("pressStart7.fnt", "pressStart7.png");
        font7LabelStyle = new Label.LabelStyle(font7, Color.WHITE);
    }

    /**
     * Loads a BitmapFont and replaces all glyph pixels with white (preserving alpha).
     * This allows the font to be tinted to any color via setColor() or LabelStyle.
     */
    private static BitmapFont loadWhiteFont(String fntFile, String pngFile) {
        Pixmap src = new Pixmap(Gdx.files.internal(pngFile));
        Pixmap white = new Pixmap(src.getWidth(), src.getHeight(), Pixmap.Format.RGBA8888);
        white.setBlending(Pixmap.Blending.None);
        for (int x = 0; x < src.getWidth(); x++) {
            for (int y = 0; y < src.getHeight(); y++) {
                int p = src.getPixel(x, y);
                int a = p & 0xFF;
                white.drawPixel(x, y, a > 10 ? (0xFFFFFF00 | a) : 0);
            }
        }
        Texture tex = new Texture(white);
        white.dispose();
        src.dispose();
        return new BitmapFont(Gdx.files.internal(fntFile), new TextureRegion(tex), false);
    }
}
