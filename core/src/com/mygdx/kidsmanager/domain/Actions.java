package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.mygdx.kidsmanager.Screen.KidsManagerLayout;
import com.mygdx.kidsmanager.Screen.PlayScreen;

import static com.mygdx.kidsmanager.Screen.PlayScreen.selectedKid;

public class Actions {

    public void takeBath(Kid selectedKid) {
        selectedKid.higiene = 100;
    }
    public void giveFood(Kid selectedKid, Player player) {
        selectedKid.hunger -= 20;
        if (selectedKid.hunger < 0) {
            selectedKid.hunger = 0;
        }
        player.kidsBalance -= 20;
        System.out.println("$-200");
    }
    public void playWith(Kid selectedKid) {
        selectedKid.happiness += 20;
        if (selectedKid.happiness > 100) {
            selectedKid.happiness = 100;
        }
    }

    public void addActions(KidsManagerLayout kidsManagerLayout) {
        kidsManagerLayout.bathBottom.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    takeBath(selectedKid);
                }
            }
        });

        kidsManagerLayout.foodBottom.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    giveFood(selectedKid, PlayScreen.player);
                }
            }
        });

        kidsManagerLayout.playBottom.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    playWith(selectedKid);
                }
            }
        });

        kidsManagerLayout.diapersBottom.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    selectedKid.higiene += 40;
                }
            }
        });

        kidsManagerLayout.medicBottom.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    selectedKid.health = 120;
                }
            }
        });

        kidsManagerLayout.sleepBottom.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    selectedKid.energy = 100;
                }
            }
        });

        kidsManagerLayout.socializeBottom.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    selectedKid.social += 40;
                }
            }
        });



    }
}
