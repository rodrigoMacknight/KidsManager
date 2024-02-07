package com.mygdx.kidsmanager.domain;

import com.mygdx.kidsmanager.Screen.KidsManagerPlayScreen;

public class Actions {

    public void takeBath(Kid selectedKid) {
        selectedKid.health -= 20;
        KidsManagerPlayScreen.player.kidsBalance -= 200;
        System.out.println("$-200");
    }
    public void giveFood(Kid selectedKid) {
        selectedKid.hunger -= 20;
        KidsManagerPlayScreen.player.kidsBalance -= 200;
        System.out.println("$-200");
    }
    public void playWith(Kid selectedKid) {
        selectedKid.happiness -= 20;
        KidsManagerPlayScreen.player.kidsBalance -= 200;
        System.out.println("$-200");
    }

}
