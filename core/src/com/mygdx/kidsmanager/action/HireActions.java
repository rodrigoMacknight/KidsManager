package com.mygdx.kidsmanager.action;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.mygdx.kidsmanager.Screen.KidsManagerLayout;
import com.mygdx.kidsmanager.Screen.PlayScreen;
import com.mygdx.kidsmanager.domain.Hires;

public class HireActions {
    KidsManagerLayout kidsManagerLayout;

    Hires reggaeBoy = new Hires("Colley Marley", 20, 8, 2000, 2);
    Hires emoGirl = new Hires("Anitta Chemical Romance", 20, 8, 2000, 80);
    Hires babySitterMan = new Hires("Charles Paulman", 20, 8, 2000, 80);
    Hires babySitterWoman = new Hires("Carlita Karen", 20, 8, 2000, 80);
    Hires blondChick = new Hires("Lolita", 20, 8, 2000, 80);
    Hires armyMan = new Hires("Captain Bronson", 20, 8, 2000, 80);
    Hires coach = new Hires("Coach Carter", 20, 8, 2000, 80);
    Hires grandma = new Hires("Grandma", 20, 8, 2000, 80);
    Hires punk = new Hires("Chucruts", 20, 8, 2000, 80);

    public HireActions(KidsManagerLayout kidsManagerLayout) {

        this.kidsManagerLayout = kidsManagerLayout;

    }

    public void addHiresActions() {
        if (  kidsManagerLayout.reggaeBoyButton == null) {

           return;
        }

        kidsManagerLayout.reggaeBoyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = reggaeBoy;
                PlayScreen.selectedHireBtn =  kidsManagerLayout.reggaeBoyButton;

                System.out.println("clicked");

            }
        });

        kidsManagerLayout.emoGirlButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = emoGirl;
                PlayScreen.selectedHireBtn =  kidsManagerLayout.emoGirlButton;

            }
        });

        kidsManagerLayout.babySitterManButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                //kidsManagerLayout.selectedHire =
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = babySitterMan;
                PlayScreen.selectedHireBtn =  kidsManagerLayout.babySitterManButton;

            }
        });
        kidsManagerLayout.babySitterWomanButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = babySitterWoman;
                PlayScreen.selectedHireBtn =  kidsManagerLayout.babySitterWomanButton;

            }
        });
        kidsManagerLayout.blondyBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = blondChick;
                PlayScreen.selectedHireBtn =  kidsManagerLayout.blondyBtn;

            }
        });
        kidsManagerLayout.armyManBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = armyMan;
                PlayScreen.selectedHireBtn =  kidsManagerLayout.armyManBtn;

            }
        });
        kidsManagerLayout.coachButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = coach;
                PlayScreen.selectedHireBtn =  kidsManagerLayout.coachButton;

            }
        });
        kidsManagerLayout.grandmaButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = grandma;
                PlayScreen.selectedHireBtn =  kidsManagerLayout.grandmaButton;

            }
        });
        kidsManagerLayout.punkmanButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = punk;
                PlayScreen.selectedHireBtn =  kidsManagerLayout.punkmanButton;

            }
        });

    }
}
