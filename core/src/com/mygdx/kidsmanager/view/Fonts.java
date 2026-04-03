package com.mygdx.kidsmanager.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

public class Fonts {
    public final Label.LabelStyle font12LabelStyle;
    public final Label.LabelStyle font10LabelStyle;
    public final Label.LabelStyle font7LabelStyle;
    public BitmapFont font12;
    public BitmapFont font10;
    public BitmapFont font7;

    public Fonts() {
        // Generate smooth TrueType fonts from Roboto (no pixelation, no shadow artifacts!)
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Roboto-Regular.ttf"));

        // font12 - main UI text
        FreeTypeFontGenerator.FreeTypeFontParameter params12 = new FreeTypeFontGenerator.FreeTypeFontParameter();
        params12.size = 18;
        params12.color = Color.WHITE;
        params12.minFilter = Texture.TextureFilter.Linear;
        params12.magFilter = Texture.TextureFilter.Linear;
        font12 = generator.generateFont(params12);
        font12LabelStyle = new Label.LabelStyle(font12, Color.WHITE);

        // font10 - smaller text
        FreeTypeFontGenerator.FreeTypeFontParameter params10 = new FreeTypeFontGenerator.FreeTypeFontParameter();
        params10.size = 15;
        params10.color = Color.WHITE;
        params10.minFilter = Texture.TextureFilter.Linear;
        params10.magFilter = Texture.TextureFilter.Linear;
        font10 = generator.generateFont(params10);
        font10LabelStyle = new Label.LabelStyle(font10, Color.WHITE);

        // font7 - tiny text
        FreeTypeFontGenerator.FreeTypeFontParameter params7 = new FreeTypeFontGenerator.FreeTypeFontParameter();
        params7.size = 12;
        params7.color = Color.WHITE;
        params7.minFilter = Texture.TextureFilter.Linear;
        params7.magFilter = Texture.TextureFilter.Linear;
        font7 = generator.generateFont(params7);
        font7LabelStyle = new Label.LabelStyle(font7, Color.WHITE);

        generator.dispose();
    }
}
