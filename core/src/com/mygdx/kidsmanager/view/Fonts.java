package com.mygdx.kidsmanager.view;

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
        font12 = new BitmapFont();
        font10 = new BitmapFont();
        font7 = new BitmapFont();
        font12LabelStyle = new Label.LabelStyle(font12, null);
        font10LabelStyle = new Label.LabelStyle(font10, null);
        font7LabelStyle = new Label.LabelStyle(font7, null);
    }
}
