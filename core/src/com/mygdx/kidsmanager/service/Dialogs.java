package com.mygdx.kidsmanager.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.mygdx.kidsmanager.Screen.PlayScreen;

import static com.badlogic.gdx.scenes.scene2d.actions.Actions.sequence;

public class Dialogs {
    private final Skin skin;
    Image elon = new Image(new Texture(Gdx.files.internal("elon.png")));
    private boolean isDialogShown;
    private boolean gameOverDialogShown;
    private final PlayScreen playScreen;

    public Dialogs(Skin skin, PlayScreen playScreen) {
        this.playScreen = playScreen;
        this.isDialogShown = false;
        this.skin = skin;
    }



    public void showInitDialog(Stage stage, String name) {
        if (!isDialogShown) {

            Dialog dialog = new Dialog("hello", skin) {
                @Override
                protected void result(Object object) {
                    if ((Boolean) object) {
                        this.hide();
                        playScreen.setPaused(false);
                    }
                }
            };

            dialog.getContentTable().add(elon).pad(10);
            dialog.getContentTable().row();
            dialog.text("I have had my new kid " +  name + ". \n" +
                    "Im a very busy business as you must know. \n" +
                    "I have no time to take care of him \n so I need you to take care of him for me. \n");
            dialog.button("Continue", true);
            dialog.show(stage);


            // Set the flag to true so the dialog doesn't show again
            isDialogShown = true;
        }
    }

    public void showOnlyChildDeadDialog(Stage stage, Runnable onContinue) {
        Dialog dialog = new Dialog("hello", skin) {
            @Override
            protected void result(Object object) {
                if ((Boolean) object) {
                    this.hide();
                    onContinue.run();
                }
            }
        };

        dialog.getContentTable().add(elon).pad(10);
        dialog.getContentTable().row();
        dialog.text("You have let my only child die. \n" +
                "I guess we have no choice but to let you go.\n" +
                "let's hope my next employee is more responsible. \n");
        dialog.button("Continue", true);
        dialog.show(stage);

        // Set the flag to true so the dialog doesn't show again
        isDialogShown = true;
        playScreen.setPaused(true);
    }

    public void showEveryKidDiedDialog(Stage stage,Runnable onContinue) {
        Dialog dialog = new Dialog("hello", skin) {
            @Override
            protected void result(Object object) {
                if ((Boolean) object) {
                    this.hide();
                    onContinue.run();
                }
            }
        };

        dialog.getContentTable().add(elon).pad(10);
        dialog.getContentTable().row();
        dialog.text("You have let all my childs die. \n" +
                "I should have trusted the shareholders \n "+
                "and not hire any latinos" );
        dialog.button("Continue", true);
        showDialog(dialog, stage);

        gameOverDialogShown = true;
        playScreen.setPaused(true);
    }


    private void showDialog(Dialog dialog, Stage stage) {
        dialog.setX(Gdx.graphics.getWidth() / 2 - dialog.getWidth() / 2);
        dialog.show(stage,null);
    }

}
