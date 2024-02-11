package com.mygdx.kidsmanager;

import com.badlogic.gdx.Game;
import com.mygdx.kidsmanager.Screen.KidsManagerLayout;
import com.mygdx.kidsmanager.Screen.MainMenuScreen;
import com.mygdx.kidsmanager.Screen.PlayScreen;
import com.mygdx.kidsmanager.domain.Tabela;


public class KidsManagerGame extends Game {
    @Override
    public void create() {
        // Set the initial screen to your MainMenuScreen (previously KidsManager)
        this.setScreen(new PlayScreen());
    }
}