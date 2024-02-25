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
import com.mygdx.kidsmanager.view.AudioVisual;

import java.util.ArrayList;
import java.util.List;

import static com.badlogic.gdx.scenes.scene2d.actions.Actions.sequence;

public class Dialogs {

    private final List<DialogObserver> observers = new ArrayList<>();
    private final Skin skin;

    private boolean isDialogShown;
    private boolean gameOverDialogShown;
    Image elon = AudioVisual.elon;

    public Dialogs(Skin skin, DialogObserver observer) {
        this.observers.add(observer);
        this.isDialogShown = false;
        this.skin = skin;
    }

    private void notifyDialogShown() {
        for (DialogObserver observer : observers) {
            observer.onDialogShown();
        }
    }
    private void notifyDialogHidden() {
        for (DialogObserver observer : observers) {
            observer.onDialogHidden();
        }
    }
    public void showInitDialog(Stage stage, String name) {
        if (!isDialogShown) {

            Dialog dialog = new Dialog("hello", skin) {
                @Override
                protected void result(Object object) {
                    if ((Boolean) object) {
                        this.hide();
                        notifyDialogHidden();
                    }
                }
            };

            dialog.getContentTable().add(elon).pad(10);
            dialog.getContentTable().row();
            dialog.text("I have had my new kid " +  name + ". \n" +
                    "Im a very busy businessman as you must know. \n" +
                    "I have no time to take care of him \n so I need you to take care of him for me. \n");
            dialog.button("Continue", true);
            dialog.show(stage);


            // Set the flag to true so the dialog doesn't show again
            isDialogShown = true;
        }
    }

    public void showKidSuicideDialog(Stage stage, String kidsName) {
        Dialog dialog = new Dialog("hello", skin) {
            @Override
            protected void result(Object object) {
                if ((Boolean) object) {
                    this.hide();
                    notifyDialogHidden();
                }
            }
        };

        dialog.getContentTable().add(elon).pad(10);
        dialog.getContentTable().row();
        dialog.text("My son " + kidsName + " has committed suicide, I can't believe you were so imcompetent");
        dialog.button("Continue", true);
        dialog.show(stage);

        gameOverDialogShown = true;
        notifyDialogShown();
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
        notifyDialogShown();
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
        notifyDialogShown();
    }





    private void showDialog(Dialog dialog, Stage stage) {
        dialog.setX(Gdx.graphics.getWidth() / 2 - dialog.getWidth() / 2);
        dialog.setY(Gdx.graphics.getHeight() / 2 - dialog.getHeight() / 2);
        dialog.show(stage,null);
    }

}
