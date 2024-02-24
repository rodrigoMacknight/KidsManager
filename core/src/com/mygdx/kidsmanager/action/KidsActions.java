package com.mygdx.kidsmanager.action;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.mygdx.kidsmanager.Screen.KidsManagerLayout;
import com.mygdx.kidsmanager.Screen.PlayScreen;
import com.mygdx.kidsmanager.domain.Kid;

import static com.mygdx.kidsmanager.Screen.PlayScreen.selectedKid;

public class KidsActions {
    KidsManagerLayout kidsManagerLayout;
    public static int exercisePrice = 120;
    public static int studyPrice = 120;
    public static int guitarPrice = 120;
    public static int socializePrice = 80;
    public static int playWithPrice = 80;
    public static int playVideoGamePrice = 80;
    public static int sleepPrice = 80;
    public static int psychatristPrice = 2000;

    public static int foodCost = 20;
    public static int bathCost = 10;
    public static int medicCost = 2000;
    public static int psychatristCost = 2000;

    public KidsActions(KidsManagerLayout kidsManagerLayout) {
        this.kidsManagerLayout = kidsManagerLayout;
        //addActions();
    }

//    public ClickListener getBathBtnListener() {
//        return new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                if (!canPerformAction(selectedKid)) {
//                    return;
//                }
//                if (selectedKid != null) {
//                    takeBath(selectedKid);
//                    kidsManagerLayout.showActionMenuLogLabel("You bathed the child.");
//                    System.out.println("bath");
//                }
//            }
//        };
//    }

    private boolean canPerformAction(Kid selectedKid, float price) {

        if (selectedKid == null)
        {
            kidsManagerLayout.showActionMenuLogLabel("You need to select a child.");
            return false;
        }

        if (selectedKid.energy == 0) {
            kidsManagerLayout.showActionMenuLogLabel("The child is too tired.");
            return false;
        }

        if (selectedKid.submission < 30) {
            kidsManagerLayout.showActionMenuLogLabel("The child is not submissive enough.");
            return false;
        } else {
            if (PlayScreen.player.kidsBalance - price < 0) {
                kidsManagerLayout.showActionMenuLogLabel("You don't have enough money.");
                return false;
            } else {
                PlayScreen.player.kidsBalance -= price;
            }
            selectedKid.submission-=2;
            return true;
        }


    }

    public void takeBath(Kid selectedKid) {

            selectedKid.higiene = 100;
    }

    public void giveFood(Kid selectedKid) {
        if (!canPerformAction(selectedKid, foodCost)) {
            return;
        }

        selectedKid.hunger -= 20;
        if (selectedKid.hunger < 0) {
            selectedKid.hunger = 0;
            selectedKid.fitness-=2;

        }
    }

    public void playWith(Kid selectedKid) {
        if (!canPerformAction(selectedKid, playWithPrice)) {
            return;
        }

        selectedKid.happiness += 20;
        if (selectedKid.happiness > 100) {
            selectedKid.happiness = 100;
        }
    }

    public void addActions() {
        System.out.println("add actions");
        if (kidsManagerLayout.bathButton == null) {
            System.out.println("bath button is null");
            return;
        }

        kidsManagerLayout.bathButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!canPerformAction(selectedKid, bathCost)) {
                    return;
                }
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
                if (!canPerformAction(selectedKid, foodCost)) {
                    return;
                }

                if (selectedKid != null) {
                    giveFood(selectedKid);
                    kidsManagerLayout.showActionMenuLogLabel("You gave food to the child.");
                }
            }
        });

        kidsManagerLayout.playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!canPerformAction(selectedKid, playWithPrice)) {
                    return;
                }

                if (selectedKid != null) {
                    playWith(selectedKid);
                    kidsManagerLayout.showActionMenuLogLabel("You played with the child.");
                }
            }
        });

        kidsManagerLayout.hitKidButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    if (selectedKid.submission < 80) {
                        selectedKid.submission += 20;
                    } else {
                        selectedKid.submission = 100;
                    }
                    selectedKid.mentalHealth -= 2;
                    selectedKid.health -= 2;
                    kidsManagerLayout.showActionMenuLogLabel("You slapped the child.");
                }
            }
        });

        kidsManagerLayout.medicButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    if(!canPerformAction(selectedKid, medicCost)) {
                        return;
                    }
                    selectedKid.health = 100;

                    kidsManagerLayout.showActionMenuLogLabel("You took the child to the doctor.");
                }
            }
        });

        kidsManagerLayout.sleepButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    selectedKid.energy = 100;
                    kidsManagerLayout.showActionMenuLogLabel("You made the child sleep.");
                }
            }
        });

        kidsManagerLayout.socializeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {

                if (selectedKid != null) {
                    if(!canPerformAction(selectedKid, socializePrice)) {
                        return;
                    }
                    selectedKid.social += 40;
                    kidsManagerLayout.showActionMenuLogLabel("You made the child socialize.");
                }
            }
        });

        kidsManagerLayout.exerciseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    if(!canPerformAction(selectedKid, exercisePrice)) {
                        return;
                    }
                    selectedKid.energy -= 5;
                    selectedKid.happiness += 2;
                    selectedKid.fitness += 20;
                    kidsManagerLayout.showActionMenuLogLabel("You made the child exercise.");
                }
            }
        });

        kidsManagerLayout.studyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if(!canPerformAction(selectedKid, studyPrice)) {
                    return;
                }
                if (selectedKid != null) {
                    selectedKid.energy -= 5;
                    selectedKid.intelligence += 5;
                    kidsManagerLayout.showActionMenuLogLabel("You made the child study.");
                }
            }
        });
        kidsManagerLayout.musicButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if(!canPerformAction(selectedKid, guitarPrice)) {
                    return;
                }
                if (selectedKid != null) {
                    selectedKid.energy -= 5;
                    selectedKid.creativity += 5;
                    kidsManagerLayout.showActionMenuLogLabel("You made the child play an music instrument.");
                }
            }
        });
        kidsManagerLayout.playstationButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if(!canPerformAction(selectedKid, playVideoGamePrice)) {
                    return;
                }
                if (selectedKid != null) {
                    selectedKid.happiness += 5;
                    selectedKid.mentalHealth += 5;
                    kidsManagerLayout.showActionMenuLogLabel("You made the child play video game.");
                }
            }
        });

        kidsManagerLayout.psychatristButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    if(!canPerformAction(selectedKid, psychatristCost)) {
                        return;
                    }
                    selectedKid.mentalHealth = 100;

                    kidsManagerLayout.showActionMenuLogLabel("You took the child to the psychiatrist.");
                }
            }
        });
    }
}
