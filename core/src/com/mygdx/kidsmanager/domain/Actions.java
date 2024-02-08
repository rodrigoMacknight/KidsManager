package com.mygdx.kidsmanager.domain;

import com.mygdx.kidsmanager.Screen.PlayScreen;

public class Actions {

    public void takeBath(Kid selectedKid, Player player) {
        selectedKid.health -= 20;
        player.kidsBalance -= 200;
        System.out.println("$-200");
    }
    public void giveFood(Kid selectedKid, Player player) {
        selectedKid.hunger -= 20;
        player.kidsBalance -= 200;
        System.out.println("$-200");
    }
    public void playWith(Kid selectedKid, Player player) {
        selectedKid.happiness -= 20;
        player.kidsBalance -= 200;
        System.out.println("$-200");
    }

}
