package com.mygdx.kidsmanager;

import com.badlogic.gdx.Game;
import com.mygdx.kidsmanager.Screen.KidsManagerLayout;
import com.mygdx.kidsmanager.Screen.MainMenuScreen;

public class KidsManagerGame extends Game {
    @Override
    public void create() {
        // Set the initial screen to your MainMenuScreen (previously KidsManager)
        this.setScreen(new MainMenuScreen(this));
    }
}