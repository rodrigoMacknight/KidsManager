package com.mygdx.kidsmanager.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

public class Fonts {
    public final Label.LabelStyle font12LabelStyle;
    public final Label.LabelStyle font10LabelStyle;
    public final Label.LabelStyle font7LabelStyle;
    BitmapFont font12;
    BitmapFont font10;
    BitmapFont font7;


    public Fonts() {

        font12 = new BitmapFont(Gdx.files.internal("pressStart12.fnt"));
        font12LabelStyle = new Label.LabelStyle(font12, Color.BLACK);

        font10 = new BitmapFont(Gdx.files.internal("pressStart10.fnt"));
        font10LabelStyle = new Label.LabelStyle(font10, Color.WHITE);

        font7 = new BitmapFont(Gdx.files.internal("pressStart7.fnt"));
        font7LabelStyle = new Label.LabelStyle(font7, Color.WHITE);

    }
}
