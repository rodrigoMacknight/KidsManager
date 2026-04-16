package com.mygdx.kidsmanager.action;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.mygdx.kidsmanager.GameLog;
import com.mygdx.kidsmanager.view.HireMenu;
import com.mygdx.kidsmanager.Screen.PlayScreen;
import com.mygdx.kidsmanager.domain.Babysitter;

public class HireActions {
    HireMenu hireMenu;
    Babysitter reggaeBoy      = new Babysitter("Colley Marley",           20, 8, 2000, 2,  "hires/reggaeBoy.png");
    Babysitter emoGirl        = new Babysitter("Anitta Chemical Romance", 20, 8, 2000, 80, "hires/emogirl.png");
    Babysitter babySitterMan  = new Babysitter("Charles Paulman",         20, 8, 2000, 80, "hires/babysitterMatureMan.png");
    Babysitter babySitterWoman= new Babysitter("Carlita Karen",           20, 8, 2000, 80, "hires/babySitterMatureWoman.png");
    Babysitter blondChick     = new Babysitter("Lolita",                  20, 8, 2000, 80, "hires/blondy.png");
    Babysitter armyMan        = new Babysitter("Captain Bronson",         20, 8, 2000, 80, "hires/armyMan.png");
    Babysitter coach          = new Babysitter("Coach Carter",            20, 8, 2000, 80, "hires/coach.png");
    Babysitter grandma        = new Babysitter("Grandma",                 20, 8, 2000, 80, "hires/veia.png");
    Babysitter punk           = new Babysitter("Chucruts",                20, 8, 2000, 80, "hires/punkMan.png");

    public HireActions(HireMenu hireMenu) {

      this.hireMenu = hireMenu;

    }

    public void addHiresActions() {
        if (  hireMenu.reggaeBoyButton == null) {

           return;
        }

        hireMenu.reggaeBoyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = reggaeBoy;
                PlayScreen.selectedHireBtn =  hireMenu.reggaeBoyButton;

                GameLog.ui("Babysitter button clicked");

            }
        });

        hireMenu.emoGirlButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = emoGirl;
                PlayScreen.selectedHireBtn =  hireMenu.emoGirlButton;

            }
        });

        hireMenu.babySitterManButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                //hireMenu.selectedHire =
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = babySitterMan;
                PlayScreen.selectedHireBtn =  hireMenu.babySitterManButton;

            }
        });
        hireMenu.babySitterWomanButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = babySitterWoman;
                PlayScreen.selectedHireBtn =  hireMenu.babySitterWomanButton;

            }
        });
        hireMenu.blondyBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = blondChick;
                PlayScreen.selectedHireBtn =  hireMenu.blondyBtn;

            }
        });
        hireMenu.armyManBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = armyMan;
                PlayScreen.selectedHireBtn =  hireMenu.armyManBtn;

            }
        });
        hireMenu.coachButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = coach;
                PlayScreen.selectedHireBtn =  hireMenu.coachButton;

            }
        });
        hireMenu.grandmaButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = grandma;
                PlayScreen.selectedHireBtn =  hireMenu.grandmaButton;

            }
        });
        hireMenu.punkmanButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = punk;
                PlayScreen.selectedHireBtn =  hireMenu.punkmanButton;

            }
        });

    }
}
