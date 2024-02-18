package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.mygdx.kidsmanager.Screen.KidsManagerLayout;
import com.mygdx.kidsmanager.Screen.PlayScreen;

public class HireActions {
    KidsManagerLayout kidsManagerLayout;

    Hires reggaeBoy = new Hires("Colley Marley", 20, 8, 2000, 80);
    Hires emoGirl = new Hires("Anitta Emo", 20, 8, 2000, 80);
    Hires babySitterMan = new Hires("John Doe", 20, 8, 2000, 80);
    Hires babySitterWoman = new Hires("Jane Doe", 20, 8, 2000, 80);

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
                System.out.println("clicked");

            }
        });

        kidsManagerLayout.emoGirlButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = emoGirl;

            }
        });

        kidsManagerLayout.babySitterManButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                //kidsManagerLayout.selectedHire =
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = babySitterMan;

            }
        });
        kidsManagerLayout.babySitterWomanButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = babySitterWoman;

            }
        });
    }
}
