package com.mygdx.kidsmanager.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class Dialogs {
    private final Skin skin;

    public Dialogs(Skin skin) {
        this.isDialogShown = false;
        this.skin = skin;
    }

    private boolean isDialogShown;

    public void showInitDialog(Stage stage) {
        if (!isDialogShown) {
            // Ensure this path is correct
            Image myImage = new Image(new Texture(Gdx.files.internal("elon.png"))); // Adjust the path as needed

            Dialog dialog = new Dialog("hello", skin) {
                @Override
                protected void result(Object object) {
                    if ((Boolean) object) {
                        this.hide();
                    }
                }
            };

            dialog.getContentTable().add(myImage).pad(10);
            dialog.getContentTable().row();
            dialog.text("I have had my new kid XT4 Jordan. \n" +
                    "Im a very busy business as you must know. \n" +
                    "I have no time to take care of him \n so I need you to take care of him for me. \n");
            dialog.button("Continue", true);
            dialog.show(stage);

            // Set the flag to true so the dialog doesn't show again
            isDialogShown = true;
        }
    }

    public void showOnlyChildDeadDialog(Stage stage) {

        Image myImage = new Image(new Texture(Gdx.files.internal("elon.png"))); // Adjust the path as needed

        Dialog dialog = new Dialog("hello", skin) {
            @Override
            protected void result(Object object) {
                if ((Boolean) object) {
                    this.hide();
                }
            }
        };

        dialog.getContentTable().add(myImage).pad(10);
        dialog.getContentTable().row();
        dialog.text("You have let my only child die. \n" +
                "I guess we have no choice but to let you go.\n" +
                "let's hope my next employee is more responsible. \n");
        dialog.button("Continue", true);
        dialog.show(stage);

        // Set the flag to true so the dialog doesn't show again
        isDialogShown = true;
    }
}
