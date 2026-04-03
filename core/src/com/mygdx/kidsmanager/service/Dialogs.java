package com.mygdx.kidsmanager.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.mygdx.kidsmanager.domain.BabysitterTrait;
import com.mygdx.kidsmanager.view.AudioVisual;
import com.mygdx.kidsmanager.view.Fonts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Dialogs {

    private final List<DialogObserver> observers = new ArrayList<>();
    private final Skin skin;
    private final Fonts fonts;

    private boolean isDialogShown;
    private boolean gameOverDialogShown;
    Image elon = AudioVisual.elon;

    public Dialogs(Skin skin, DialogObserver observer) {
        this.observers.add(observer);
        this.isDialogShown = false;
        this.skin = skin;
        this.fonts = new Fonts();
    }

    private static Texture makeColorTexture(float r, float g, float b, float a) {
        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(r, g, b, a);
        p.fill();
        Texture t = new Texture(p);
        p.dispose();
        return t;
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
            String message = "I have had my new kid " + name + ".\n" +
                    "Im a very busy businessman as you must know.\n" +
                    "I have no time to take care of him\nso I need you to take care of him for me.";

            Table dialog = buildStyledDialog("Welcome", message, "Continue", () -> notifyDialogHidden());
            dialog.setPosition(
                (stage.getWidth() - dialog.getWidth()) / 2,
                (stage.getHeight() - dialog.getHeight()) / 2
            );
            stage.addActor(dialog);
            isDialogShown = true;
        }
    }

    public void showOnlyChildDeadDialog(Stage stage, Runnable onContinue) {
        String message = "You have let my only child die.\n" +
                "I guess we have no choice but to let you go.\n" +
                "Let's hope my next employee is more responsible.";

        notifyDialogShown();
        Table dialog = buildStyledDialog("Game Over", message, "Continue", () -> {
            notifyDialogHidden();
            onContinue.run();
        });
        dialog.setPosition(
            (stage.getWidth() - dialog.getWidth()) / 2,
            (stage.getHeight() - dialog.getHeight()) / 2
        );
        stage.addActor(dialog);
        isDialogShown = true;
    }

    public void showEveryKidDiedDialog(Stage stage, Runnable onContinue) {
        String message = "You have let all my childs die.\n" +
                "I should have trusted the shareholders\n" +
                "and not hire any latinos";

        notifyDialogShown();
        Table dialog = buildStyledDialog("Game Over", message, "Continue", () -> {
            notifyDialogHidden();
            onContinue.run();
        });
        dialog.setPosition(
            (stage.getWidth() - dialog.getWidth()) / 2,
            (stage.getHeight() - dialog.getHeight()) / 2
        );
        stage.addActor(dialog);
        gameOverDialogShown = true;
    }

    public void showNewBabyDialog(Stage stage, String name) {
        String[] messages = {
            "Another one! Meet " + name + ".\n" +
                "The lawyers say I need to spend\n" +
                "quality time with my kids... so here you go!",
            "Surprise! " + name + " just arrived.\n" +
                "I was at a conference and... well,\n" +
                "these things happen. Take care of this one too!",
            name + " is here!\n" +
                "My accountant says kids are great for taxes.\n" +
                "Make sure this investment pays off!",
            "Good news! " + name + " just showed up.\n" +
                "I have absolutely no idea how this keeps happening.\n" +
                "Anyway, that's your problem now!",
            "Meet " + name + "!\n" +
                "My PR team says having kids\n" +
                "makes me look more relatable. Don't mess this up!"
        };

        int randomIndex = (int) (Math.random() * messages.length);

        notifyDialogShown();
        Table dialog = buildStyledDialog("New Baby!", messages[randomIndex], "OK", () -> notifyDialogHidden());
        dialog.setPosition(
            (stage.getWidth() - dialog.getWidth()) / 2,
            (stage.getHeight() - dialog.getHeight()) / 2
        );
        stage.addActor(dialog);
    }

    public void showWinDialog(Stage stage, Runnable onContinue) {
        String message = "Congratulations!\n" +
                "You've saved $750,000 for retirement.\n" +
                "Time to escape to Bali and never babysit again!\n" +
                "\nYOU WIN!";

        notifyDialogShown();
        Table dialog = buildStyledDialog("Victory!", message, "Retire in Glory", () -> {
            notifyDialogHidden();
            onContinue.run();
        });
        dialog.setPosition(
            (stage.getWidth() - dialog.getWidth()) / 2,
            (stage.getHeight() - dialog.getHeight()) / 2
        );
        stage.addActor(dialog);
    }

    public void showTraitSelectionDialog(Stage stage, TraitSelectionCallback callback) {
        notifyDialogShown();

        // Pick 4 traits: Professional Chef is always available, rest are random
        List<BabysitterTrait> pool = new ArrayList<>();
        Collections.addAll(pool, BabysitterTrait.values());
        pool.remove(BabysitterTrait.PROFESSIONAL_CHEF);
        Collections.shuffle(pool);
        List<BabysitterTrait> options = new ArrayList<>();
        options.add(BabysitterTrait.PROFESSIONAL_CHEF);
        options.addAll(pool.subList(0, 3));

        Color borderColor = new Color(61/255f, 166/255f, 255/255f, 1f);
        Color bgColor = new Color(90/255f, 124/255f, 255/255f, 1f);
        Color titleBgColor = new Color(45/255f, 100/255f, 220/255f, 1f);
        Color cardBgColor = new Color(70/255f, 104/255f, 235/255f, 1f);
        Color cardHoverColor = new Color(50/255f, 84/255f, 215/255f, 1f);

        // Outer border
        Table outer = new Table();
        outer.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(borderColor.r, borderColor.g, borderColor.b, borderColor.a))));
        outer.pad(3);

        // Inner container
        Table inner = new Table();
        inner.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(bgColor.r, bgColor.g, bgColor.b, bgColor.a))));

        // Title bar
        Table titleBar = new Table();
        titleBar.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(titleBgColor.r, titleBgColor.g, titleBgColor.b, 1f))));
        titleBar.pad(8, 12, 8, 12);
        Label titleLabel = new Label("Choose Your Specialty", new Label.LabelStyle(fonts.font12, Color.WHITE));
        titleBar.add(titleLabel).expandX().center();
        inner.add(titleBar).fillX().row();

        // Separator
        Table separator = new Table();
        separator.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.2f, 0.2f, 0.2f, 1f))));
        inner.add(separator).fillX().height(2).row();

        // Content area - vertical list layout
        Table content = new Table();
        content.pad(20);

        Label.LabelStyle instructionStyle = new Label.LabelStyle(fonts.font12, Color.WHITE);
        Label instructionLabel = new Label("Select a trait that will define your babysitting style:",
            instructionStyle);
        content.add(instructionLabel).center().padBottom(20).row();

        // Vertical list of trait cards
        for (int i = 0; i < 4; i++) {
            final BabysitterTrait trait = options.get(i);

            // Use TextButton for proper hover handling
            TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
            btnStyle.font = fonts.font12;
            btnStyle.fontColor = new Color(1f, 1f, 0f, 1f);
            btnStyle.up = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(cardBgColor.r, cardBgColor.g, cardBgColor.b, 1f)));
            btnStyle.over = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(cardHoverColor.r, cardHoverColor.g, cardHoverColor.b, 1f)));

            String buttonText = trait.displayName + "\n" + trait.description.replace("\n", " ");
            TextButton btn = new TextButton(buttonText, btnStyle);
            btn.getLabel().setWrap(true);
            btn.getLabel().setAlignment(com.badlogic.gdx.utils.Align.left);
            btn.pad(12, 16, 12, 16);

            btn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    outer.remove();
                    callback.onTraitSelected(trait);
                    notifyDialogHidden();
                }
            });

            content.add(btn).width(560).height(80).padBottom(8).row();
        }

        inner.add(content).fill().row();
        outer.add(inner).fill();
        outer.pack();

        outer.setPosition(
            (stage.getWidth() - outer.getWidth()) / 2,
            (stage.getHeight() - outer.getHeight()) / 2
        );
        stage.addActor(outer);
    }

    @FunctionalInterface
    public interface TraitSelectionCallback {
        void onTraitSelected(BabysitterTrait trait);
    }

    /**
     * Builds a styled dialog with consistent blue theme.
     * Returns a Table ready to add to stage.
     */
    private Table buildStyledDialog(String title, String message, String buttonText, Runnable onClose) {
        Color borderColor = new Color(61/255f, 166/255f, 255/255f, 1f);
        Color bgColor = new Color(90/255f, 124/255f, 255/255f, 1f);
        Color titleBgColor = new Color(45/255f, 100/255f, 220/255f, 1f);

        // Outer border
        Table outer = new Table();
        outer.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(borderColor.r, borderColor.g, borderColor.b, borderColor.a))));
        outer.pad(3);

        // Inner container
        Table inner = new Table();
        inner.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(bgColor.r, bgColor.g, bgColor.b, bgColor.a))));

        // Title bar
        Table titleBar = new Table();
        titleBar.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(titleBgColor.r, titleBgColor.g, titleBgColor.b, 1f))));
        titleBar.pad(8, 12, 8, 12);
        Label titleLabel = new Label(title, new Label.LabelStyle(fonts.font12, Color.WHITE));
        titleBar.add(titleLabel).expandX().center();
        inner.add(titleBar).fillX().row();

        // Separator
        Table separator = new Table();
        separator.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.2f, 0.2f, 0.2f, 1f))));
        inner.add(separator).fillX().height(2).row();

        // Content area with Elon image
        Table content = new Table();
        content.pad(16, 20, 12, 20);

        // Styled frame for the billionaire portrait
        Table portraitFrame = new Table();
        portraitFrame.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.15f, 0.15f, 0.15f, 1f)))); // dark frame
        portraitFrame.pad(2);

        Table portraitInner = new Table();
        portraitInner.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.25f, 0.25f, 0.35f, 1f)))); // slightly lighter inner
        portraitInner.pad(5);
        portraitInner.add(elon);

        portraitFrame.add(portraitInner);
        content.add(portraitFrame).padBottom(16).row();

        Label messageLabel = new Label(message, new Label.LabelStyle(fonts.font12, Color.WHITE));
        messageLabel.setWrap(true);
        messageLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        content.add(messageLabel).center().width(480).row();

        inner.add(content).fillX().minWidth(530).row();

        // Button area
        Table buttonArea = new Table();
        buttonArea.pad(0, 20, 16, 20);

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font = fonts.font12;
        btnStyle.fontColor = new Color(1f, 1f, 0f, 1f);
        btnStyle.downFontColor = Color.WHITE;
        btnStyle.up = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(45/255f, 100/255f, 220/255f, 1f)));
        btnStyle.down = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(30/255f, 70/255f, 180/255f, 1f)));

        TextButton button = new TextButton(buttonText, btnStyle);
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                outer.remove();
                if (onClose != null) onClose.run();
            }
        });
        buttonArea.add(button).width(140).height(32);
        inner.add(buttonArea).fillX().row();

        outer.add(inner).fill();
        outer.pack();
        return outer;
    }

}
