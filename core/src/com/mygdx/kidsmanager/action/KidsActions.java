package com.mygdx.kidsmanager.action;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.mygdx.kidsmanager.view.ActionMenu;
import com.mygdx.kidsmanager.view.KidsManagerLayout;
import com.mygdx.kidsmanager.Screen.PlayScreen;
import com.mygdx.kidsmanager.domain.Kid;

import static com.mygdx.kidsmanager.Screen.PlayScreen.selectedKid;

public class KidsActions {
    private ActionMenu actions;
    private KidsManagerLayout kidsManagerLayout;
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

    public KidsActions(ActionMenu actionMenu, KidsManagerLayout kidsManagerLayout) {
        this.actions = actionMenu;
        this.kidsManagerLayout = kidsManagerLayout;
        //addActions();
    }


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
        if (actions.bathButton == null) {
            System.out.println("bath button is null");
            return;
        }

        actions.bathButton.addListener(new ClickListener() {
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

        actions.foodButton.addListener(new ClickListener() {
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

        actions.playButton.addListener(new ClickListener() {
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

        actions.hitKidButton.addListener(new ClickListener() {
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

        actions.medicButton.addListener(new ClickListener() {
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

        actions.sleepButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) {
                    selectedKid.energy = 100;
                    kidsManagerLayout.showActionMenuLogLabel("You made the child sleep.");
                }
            }
        });

        actions.socializeButton.addListener(new ClickListener() {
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

        actions.exerciseButton.addListener(new ClickListener() {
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

        actions.studyButton.addListener(new ClickListener() {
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
        actions.musicButton.addListener(new ClickListener() {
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
        actions.playstationButton.addListener(new ClickListener() {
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

        actions.psychatristButton.addListener(new ClickListener() {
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
