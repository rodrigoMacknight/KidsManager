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
            selectedKid.fitness-=2;
            player.kidsBalance -= 20;
        }
    }

    public void playWith(Kid selectedKid) {
        selectedKid.happiness += 20;
        if (selectedKid.happiness > 100) {
            selectedKid.happiness = 100;
        }
    }

    public void addActions(KidsManagerLayout kidsManagerLayout) {
        kidsManagerLayout.bathButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    takeBath(selectedKid);
                    kidsManagerLayout.showActionMenuLogLabel("You bathed the child.");
                    System.out.println("bath");
                }
            }
        });

        kidsManagerLayout.foodButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    giveFood(selectedKid, PlayScreen.player);
                    kidsManagerLayout.showActionMenuLogLabel("You gave food to the child.");
                }
            }
        });
//
//        kidsManagerLayout.playButton.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                if (selectedKid != null) {
//                    playWith(selectedKid);
//                    kidsManagerLayout.showActionMenuLogLabel("You played with the child.");
//                }
//            }
//        });
//
//        kidsManagerLayout.hitKidButton.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                if (selectedKid != null) {
//                    selectedKid.submission += 20;
//                    selectedKid.health-=5;
//                    kidsManagerLayout.showActionMenuLogLabel("You slapped the child.");
//                }
//            }
//        });
//
//        kidsManagerLayout.medicButton.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                if (selectedKid != null) {
//                    selectedKid.health = 100;
//                    PlayScreen.player.kidsBalance -= 2000;
//                    kidsManagerLayout.showActionMenuLogLabel("You took the child to the doctor.");
//                }
//            }
//        });
//
//        kidsManagerLayout.sleepButton.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                if (selectedKid != null) {
//                    selectedKid.energy = 100;
//                    kidsManagerLayout.showActionMenuLogLabel("You made the child sleep.");
//                }
//            }
//        });
//
//        kidsManagerLayout.socializeButton.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                if (selectedKid != null) {
//                    selectedKid.social += 40;
//                    kidsManagerLayout.showActionMenuLogLabel("You made the child socialize.");
//                }
//            }
//        });

        kidsManagerLayout.exerciseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    selectedKid.energy -= 5;
                    selectedKid.happiness += 2;
                    selectedKid.fitness += 20;
                    kidsManagerLayout.showActionMenuLogLabel("You made the child exercise.");
                }
            }
        });

//        kidsManagerLayout.studyButton.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                if (selectedKid != null) {
//                    selectedKid.energy -= 5;
//                    selectedKid.intelligence += 5;
//                    kidsManagerLayout.showActionMenuLogLabel("You made the child study.");
//                }
//            }
//        });
    }
}
