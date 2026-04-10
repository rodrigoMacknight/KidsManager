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
import com.mygdx.kidsmanager.action.KidsActions;
import com.mygdx.kidsmanager.domain.BabysitterTrait;
import com.mygdx.kidsmanager.domain.EventChoice;
import com.mygdx.kidsmanager.domain.GameEvent;
import com.mygdx.kidsmanager.domain.Upgrade;
import com.mygdx.kidsmanager.Screen.PlayScreen;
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

    public void showEventDialog(Stage stage, GameEvent event) {
        notifyDialogShown();

        Color borderColor  = new Color(61/255f,  166/255f, 255/255f, 1f);
        Color bgColor      = new Color(90/255f,  124/255f, 255/255f, 1f);
        Color titleBgColor = new Color(45/255f,  100/255f, 220/255f, 1f);
        Color choiceBg     = new Color(70/255f,  104/255f, 235/255f, 1f);
        Color choiceHover  = new Color(50/255f,   84/255f, 215/255f, 1f);

        Table outer = new Table();
        outer.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(borderColor.r, borderColor.g, borderColor.b, 1f))));
        outer.pad(3);

        Table inner = new Table();
        inner.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(bgColor.r, bgColor.g, bgColor.b, 1f))));

        // Title bar
        Table titleBar = new Table();
        titleBar.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(titleBgColor.r, titleBgColor.g, titleBgColor.b, 1f))));
        titleBar.pad(8, 12, 8, 12);
        titleBar.add(new Label("EVENT: " + event.title,
            new Label.LabelStyle(fonts.font12, Color.WHITE))).expandX().center();
        inner.add(titleBar).fillX().row();

        // Separator
        Table sep = new Table();
        sep.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.2f, 0.2f, 0.2f, 1f))));
        inner.add(sep).fillX().height(2).row();

        // Content
        Table content = new Table();
        content.pad(16, 20, 8, 20);

        // Elon portrait
        Table portraitFrame = new Table();
        portraitFrame.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.15f, 0.15f, 0.15f, 1f))));
        portraitFrame.pad(2);
        Table portraitInner = new Table();
        portraitInner.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.25f, 0.25f, 0.35f, 1f))));
        portraitInner.pad(5);
        portraitInner.add(elon);
        portraitFrame.add(portraitInner);
        content.add(portraitFrame).padBottom(12).row();

        // Description
        Label desc = new Label(event.description, new Label.LabelStyle(fonts.font12, Color.WHITE));
        desc.setWrap(true);
        desc.setAlignment(com.badlogic.gdx.utils.Align.center);
        content.add(desc).center().width(480).padBottom(16).row();

        // Choice buttons
        for (EventChoice choice : event.choices) {
            TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
            btnStyle.font      = fonts.font12;
            btnStyle.fontColor = new Color(1f, 1f, 0f, 1f);
            btnStyle.up   = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(choiceBg.r, choiceBg.g, choiceBg.b, 1f)));
            btnStyle.over = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(choiceHover.r, choiceHover.g, choiceHover.b, 1f)));
            btnStyle.down = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(0.2f, 0.5f, 0.2f, 1f)));

            TextButton btn = new TextButton(choice.text, btnStyle);
            btn.getLabel().setWrap(true);
            btn.getLabel().setAlignment(com.badlogic.gdx.utils.Align.left);
            btn.pad(10, 14, 10, 14);
            btn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event2, float x, float y) {
                    choice.effect.run();
                    if (choice.logMessage != null)
                        PlayScreen.runLog.add(choice.logMessage);
                    outer.remove();
                    notifyDialogHidden();
                }
            });
            content.add(btn).width(500).padBottom(8).row();
        }

        inner.add(content).fill().row();
        outer.add(inner).fill();
        outer.pack();
        outer.setPosition(
            (stage.getWidth()  - outer.getWidth())  / 2,
            (stage.getHeight() - outer.getHeight()) / 2
        );
        stage.addActor(outer);
    }

    public static List<Upgrade> buildUpgradeList() {
        List<Upgrade> list = new ArrayList<>();

        list.add(new Upgrade("Better Food", "Feed restores +10 extra hunger", 1600,
            () -> KidsActions.feedHungerBonus += 10));

        list.add(new Upgrade("Quick Feeding", "Feed action time -25%", 1200,
            () -> KidsActions.feedTime *= 0.75f));

        list.add(new Upgrade("Organic Meals", "Feed also gives +5 health", 2000,
            () -> KidsActions.feedHealthBonus += 5));

        list.add(new Upgrade("Bulk Food Order", "Feed cost halved", 2400,
            () -> KidsActions.foodCost /= 2));

        list.add(new Upgrade("Premium Soap", "Bathe also gives +10 happiness", 1000,
            () -> KidsActions.batheHappinessBonus += 10));

        list.add(new Upgrade("Quick Bath", "Bathe action time -25%", 1400,
            () -> KidsActions.batheTime *= 0.75f));

        list.add(new Upgrade("Sleep Training", "Sleep action time -30%", 1800,
            () -> KidsActions.sleepTime *= 0.7f));

        list.add(new Upgrade("Energy Tonic", "Sleep also gives +10 health", 1400,
            () -> KidsActions.sleepHealthBonus += 10));

        list.add(new Upgrade("Disciplinary Manual", "Spank gives +10 extra submission", 1000,
            () -> KidsActions.spankSubmissionBonus += 10));

        list.add(new Upgrade("Toy Box", "Play costs $40/use, gives +10 happiness & +5 creativity", 1200,
            () -> { KidsActions.playWithPrice += 40; KidsActions.playHappinessBonus += 10; KidsActions.playCreativityBonus += 5; }));

        list.add(new Upgrade("Premium Toys", "Play costs +$60/use, gives +10 extra happiness", 2000,
            () -> { KidsActions.playWithPrice += 60; KidsActions.playHappinessBonus += 10; }));

        list.add(new Upgrade("Game Console", "Unlocks video game action (+15 happiness, +10 mental health)", 900,
            () -> KidsActions.videoGameUnlocked = true));

        list.add(new Upgrade("New Game Bundle", "Video game gives +5 extra happiness & mental health", 1400,
            () -> { KidsActions.videoGameHappinessBonus += 5; KidsActions.videoGameMentalBonus += 5; }));

        list.add(new Upgrade("Express Doctor", "Doctor action time -50%", 4000,
            () -> KidsActions.doctorTime *= 0.5f));

        list.add(new Upgrade("Psych Discount", "Psychiatrist cost -50%", 3000,
            () -> KidsActions.psychatristCost /= 2));

        return list;
    }

    public void showBabysitterLeavingDialog(Stage stage, com.mygdx.kidsmanager.domain.Babysitter bs, Runnable onContinue) {
        com.badlogic.gdx.graphics.Texture portrait = new com.badlogic.gdx.graphics.Texture(
            com.badlogic.gdx.Gdx.files.internal(bs.portraitFile));

        String message = "I'm done! You didn't pay me this month.\n" +
            "Don't worry, I'll make sure everyone knows\nyou don't pay your staff.";

        Color borderColor = new Color(61/255f, 166/255f, 255/255f, 1f);
        Color bgColor     = new Color(90/255f, 124/255f, 255/255f, 1f);
        Color titleBgColor = new Color(45/255f, 100/255f, 220/255f, 1f);

        Table outer = new Table();
        outer.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(borderColor.r, borderColor.g, borderColor.b, 1f))));
        outer.pad(3);

        Table inner = new Table();
        inner.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(bgColor.r, bgColor.g, bgColor.b, 1f))));

        // Title bar
        Table titleBar = new Table();
        titleBar.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(titleBgColor.r, titleBgColor.g, titleBgColor.b, 1f))));
        titleBar.pad(8, 12, 8, 12);
        titleBar.add(new Label(bs.name + " is leaving!", new Label.LabelStyle(fonts.font12, Color.WHITE))).expandX().center();
        inner.add(titleBar).fillX().row();

        Table sep = new Table();
        sep.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.2f, 0.2f, 0.2f, 1f))));
        inner.add(sep).fillX().height(2).row();

        Table content = new Table();
        content.pad(16, 20, 12, 20);

        // Babysitter portrait
        Table portraitFrame = new Table();
        portraitFrame.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.15f, 0.15f, 0.15f, 1f))));
        portraitFrame.pad(2);
        Table portraitInner = new Table();
        portraitInner.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.25f, 0.25f, 0.35f, 1f))));
        portraitInner.pad(5);
        com.badlogic.gdx.scenes.scene2d.ui.Image portraitImg = new com.badlogic.gdx.scenes.scene2d.ui.Image(portrait);
        portraitImg.setSize(80, 80);
        portraitInner.add(portraitImg).size(80, 80);
        portraitFrame.add(portraitInner);
        content.add(portraitFrame).padBottom(12).row();

        Label msgLabel = new Label(message, new Label.LabelStyle(fonts.font12, Color.WHITE));
        msgLabel.setWrap(true);
        msgLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        content.add(msgLabel).center().width(400).row();

        inner.add(content).fillX().minWidth(460).row();

        // Button
        Table buttonArea = new Table();
        buttonArea.pad(0, 20, 16, 20);
        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font = fonts.font12;
        btnStyle.fontColor = new Color(1f, 1f, 0f, 1f);
        btnStyle.up   = new TextureRegionDrawable(new TextureRegion(makeColorTexture(45/255f, 100/255f, 220/255f, 1f)));
        btnStyle.down = new TextureRegionDrawable(new TextureRegion(makeColorTexture(30/255f,  70/255f, 180/255f, 1f)));
        TextButton btn = new TextButton("Understood", btnStyle);
        btn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                outer.remove();
                portrait.dispose();
                notifyDialogHidden();
                if (onContinue != null) onContinue.run();
            }
        });
        buttonArea.add(btn).width(160).height(32);
        inner.add(buttonArea).fillX().row();

        outer.add(inner).fill();
        outer.pack();
        outer.setPosition(
            (stage.getWidth()  - outer.getWidth())  / 2,
            (stage.getHeight() - outer.getHeight()) / 2
        );
        stage.addActor(outer);
    }

    public void showShopDialog(Stage stage, List<Upgrade> upgrades) {
        notifyDialogShown();

        Color borderColor  = new Color(61/255f,  166/255f, 255/255f, 1f);
        Color bgColor      = new Color(90/255f,  124/255f, 255/255f, 1f);
        Color titleBgColor = new Color(45/255f,  100/255f, 220/255f, 1f);
        Color rowBg        = new Color(70/255f,  104/255f, 235/255f, 1f);
        Color purchasedBg  = new Color(40/255f,   70/255f, 160/255f, 0.6f);

        Table outer = new Table();
        outer.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(borderColor.r, borderColor.g, borderColor.b, 1f))));
        outer.pad(3);

        Table inner = new Table();
        inner.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(bgColor.r, bgColor.g, bgColor.b, 1f))));

        // Title bar with close button
        Table titleBar = new Table();
        titleBar.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(titleBgColor.r, titleBgColor.g, titleBgColor.b, 1f))));
        titleBar.pad(8, 12, 8, 12);
        titleBar.add(new Label("Shop — Upgrades",
            new Label.LabelStyle(fonts.font12, Color.WHITE))).expandX().left();

        TextButton.TextButtonStyle closeStyle = new TextButton.TextButtonStyle();
        closeStyle.font = fonts.font12;
        closeStyle.fontColor = Color.WHITE;
        closeStyle.up = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.7f, 0.1f, 0.1f, 1f)));
        TextButton closeBtn = new TextButton("X", closeStyle);
        closeBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                outer.remove();
                notifyDialogHidden();
            }
        });
        titleBar.add(closeBtn).width(28).height(28);
        inner.add(titleBar).fillX().row();

        // Separator
        Table sep = new Table();
        sep.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.2f, 0.2f, 0.2f, 1f))));
        inner.add(sep).fillX().height(2).row();

        // Balance label (live reference — rebuilt on reopen)
        Label.LabelStyle plain = new Label.LabelStyle(fonts.font12, Color.WHITE);
        Label balanceLbl = new Label("Kids budget: $" + (int) PlayScreen.player.kidsBalance, plain);
        balanceLbl.setColor(1f, 1f, 0f, 1f);
        inner.add(balanceLbl).padTop(8).padLeft(16).left().row();

        // Upgrade grid — 2 columns
        Label.LabelStyle nameStyle = new Label.LabelStyle(fonts.font12, Color.WHITE);
        Label.LabelStyle descStyle = new Label.LabelStyle(fonts.font7,  Color.WHITE);

        Table grid = new Table();
        grid.pad(8, 12, 12, 12);
        grid.defaults().padBottom(6).padRight(8);

        int col = 0;
        for (Upgrade upgrade : upgrades) {
            Table row = new Table();
            boolean canAfford = PlayScreen.player.kidsBalance >= upgrade.cost;

            Color bg = upgrade.purchased ? purchasedBg : rowBg;
            row.setBackground(new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(bg.r, bg.g, bg.b, bg.a))));
            row.pad(8, 12, 8, 12);

            Table info = new Table();
            Label nameLbl = new Label(upgrade.name, nameStyle);
            nameLbl.setColor(upgrade.purchased ? new Color(0.6f, 0.6f, 0.6f, 1f) : Color.WHITE);
            Label descLbl = new Label(upgrade.description, descStyle);
            descLbl.setColor(0.85f, 0.85f, 0.85f, 1f);
            info.add(nameLbl).left().row();
            info.add(descLbl).left();
            row.add(info).expandX().left().padRight(8);

            Label costLbl = new Label("$" + upgrade.cost, plain);
            costLbl.setColor(canAfford && !upgrade.purchased ? new Color(0.3f, 1f, 0.3f, 1f) : new Color(0.6f, 0.6f, 0.6f, 1f));
            row.add(costLbl).width(60).right().padRight(6);

            TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
            btnStyle.font = fonts.font12;
            if (upgrade.purchased) {
                btnStyle.fontColor = new Color(0.5f, 0.5f, 0.5f, 1f);
                btnStyle.up = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.3f, 0.3f, 0.3f, 1f)));
                TextButton btn = new TextButton("Bought", btnStyle);
                btn.setDisabled(true);
                row.add(btn).width(70).height(28);
            } else if (!canAfford) {
                btnStyle.fontColor = new Color(0.5f, 0.5f, 0.5f, 1f);
                btnStyle.up = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.3f, 0.3f, 0.3f, 1f)));
                TextButton btn = new TextButton("Buy", btnStyle);
                btn.setDisabled(true);
                row.add(btn).width(70).height(28);
            } else {
                btnStyle.fontColor = new Color(1f, 1f, 0f, 1f);
                btnStyle.up   = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.2f, 0.6f, 0.2f, 1f)));
                btnStyle.down = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.1f, 0.4f, 0.1f, 1f)));
                TextButton btn = new TextButton("Buy", btnStyle);
                btn.addListener(new ClickListener() {
                    @Override public void clicked(InputEvent event, float x, float y) {
                        PlayScreen.player.kidsBalance -= upgrade.cost;
                        upgrade.purchased = true;
                        upgrade.effect.run();
                        outer.remove();
                        notifyDialogHidden();
                        showShopDialog(stage, upgrades);
                    }
                });
                row.add(btn).width(70).height(28);
            }

            grid.add(row).fillX().expandX();
            col++;
            if (col % 2 == 0) { grid.row(); }
        }
        // Close last row if odd number of upgrades
        if (col % 2 != 0) grid.row();

        inner.add(grid).fill().minWidth(700).row();

        // ── Services section ──
        Table servicesSep = new Table();
        servicesSep.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.2f, 0.2f, 0.2f, 1f))));
        inner.add(servicesSep).fillX().height(2).row();

        Label servicesTitle = new Label("Services", new Label.LabelStyle(fonts.font12, new Color(1f, 1f, 0.4f, 1f)));
        inner.add(servicesTitle).left().padLeft(16).padTop(8).padBottom(6).row();

        final int PERF_DOCTOR_COST = 500;
        Table serviceRow = new Table();
        serviceRow.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(rowBg.r, rowBg.g, rowBg.b, 1f))));
        serviceRow.pad(8, 12, 8, 12);

        Table serviceInfo = new Table();
        serviceInfo.add(new Label("Performance Doctor Visit", nameStyle)).left().row();
        Label serviceDesc = new Label("Reveals Intelligence, Fitness & Creativity of all kids", descStyle);
        serviceDesc.setColor(0.85f, 0.85f, 0.85f, 1f);
        serviceInfo.add(serviceDesc).left();
        serviceRow.add(serviceInfo).expandX().left().padRight(8);

        boolean canAffordService = PlayScreen.player.kidsBalance >= PERF_DOCTOR_COST;
        Label serviceCostLbl = new Label("$" + PERF_DOCTOR_COST, plain);
        serviceCostLbl.setColor(canAffordService ? new Color(0.3f, 1f, 0.3f, 1f) : new Color(0.6f, 0.6f, 0.6f, 1f));
        serviceRow.add(serviceCostLbl).width(60).right().padRight(6);

        TextButton.TextButtonStyle svcBtnStyle = new TextButton.TextButtonStyle();
        svcBtnStyle.font = fonts.font12;
        if (!canAffordService) {
            svcBtnStyle.fontColor = new Color(0.5f, 0.5f, 0.5f, 1f);
            svcBtnStyle.up = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.3f, 0.3f, 0.3f, 1f)));
            TextButton svcBtn = new TextButton("Buy", svcBtnStyle);
            svcBtn.setDisabled(true);
            serviceRow.add(svcBtn).width(70).height(28);
        } else {
            svcBtnStyle.fontColor = new Color(1f, 1f, 0f, 1f);
            svcBtnStyle.up   = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.2f, 0.6f, 0.2f, 1f)));
            svcBtnStyle.down = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.1f, 0.4f, 0.1f, 1f)));
            TextButton svcBtn = new TextButton("Buy", svcBtnStyle);
            svcBtn.addListener(new ClickListener() {
                @Override public void clicked(InputEvent event, float x, float y) {
                    PlayScreen.player.kidsBalance -= PERF_DOCTOR_COST;
                    PlayScreen.performanceAssessedKids.addAll(PlayScreen.kids);
                    outer.remove();
                    notifyDialogHidden();
                    showPerformanceReport(stage, upgrades);
                }
            });
            serviceRow.add(svcBtn).width(70).height(28);
        }

        inner.add(serviceRow).fillX().pad(0, 12, 12, 12).row();

        outer.add(inner).fill();
        outer.pack();
        outer.setPosition(
            (stage.getWidth()  - outer.getWidth())  / 2,
            (stage.getHeight() - outer.getHeight()) / 2
        );
        stage.addActor(outer);
    }

    private void showPerformanceReport(Stage stage, List<Upgrade> upgrades) {
        notifyDialogShown();

        Color borderColor  = new Color(61/255f,  166/255f, 255/255f, 1f);
        Color bgColor      = new Color(90/255f,  124/255f, 255/255f, 1f);
        Color titleBgColor = new Color(45/255f,  100/255f, 220/255f, 1f);
        Color rowBg        = new Color(70/255f,  104/255f, 235/255f, 1f);

        Table outer = new Table();
        outer.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(borderColor.r, borderColor.g, borderColor.b, 1f))));
        outer.pad(3);

        Table inner = new Table();
        inner.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(bgColor.r, bgColor.g, bgColor.b, 1f))));

        // Title bar
        Table titleBar = new Table();
        titleBar.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(titleBgColor.r, titleBgColor.g, titleBgColor.b, 1f))));
        titleBar.pad(8, 12, 8, 12);
        titleBar.add(new Label("Performance Report", new Label.LabelStyle(fonts.font12, Color.WHITE))).expandX().left();

        TextButton.TextButtonStyle closeStyle = new TextButton.TextButtonStyle();
        closeStyle.font = fonts.font12;
        closeStyle.fontColor = Color.WHITE;
        closeStyle.up = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.7f, 0.1f, 0.1f, 1f)));
        TextButton closeBtn = new TextButton("X", closeStyle);
        closeBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                outer.remove();
                notifyDialogHidden();
                showShopDialog(stage, upgrades);
            }
        });
        titleBar.add(closeBtn).width(28).height(28);
        inner.add(titleBar).fillX().row();

        Table sep = new Table();
        sep.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.2f, 0.2f, 0.2f, 1f))));
        inner.add(sep).fillX().height(2).row();

        // Stats table
        Label.LabelStyle header = new Label.LabelStyle(fonts.font12, new Color(1f, 1f, 0.4f, 1f));
        Label.LabelStyle plain  = new Label.LabelStyle(fonts.font12, Color.WHITE);
        Label.LabelStyle small  = new Label.LabelStyle(fonts.font7,  Color.WHITE);

        Table statsTable = new Table();
        statsTable.pad(16, 20, 16, 20);
        statsTable.defaults().padBottom(6);

        // Header row
        statsTable.add(new Label("Kid", header)).expandX().left().minWidth(160).padRight(16);
        statsTable.add(new Label("Mental Health", header)).expandX().center().minWidth(110).padRight(16);
        statsTable.add(new Label("Intelligence", header)).expandX().center().minWidth(110).padRight(16);
        statsTable.add(new Label("Fitness", header)).expandX().center().minWidth(90).padRight(16);
        statsTable.add(new Label("Creativity", header)).expandX().center().minWidth(90);
        statsTable.row();

        Table divider = new Table();
        divider.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(1f, 1f, 1f, 0.2f))));
        statsTable.add(divider).colspan(5).fillX().height(1).padBottom(8).row();

        List<com.mygdx.kidsmanager.domain.Kid> kids = PlayScreen.kids;
        if (kids == null || kids.isEmpty()) {
            statsTable.add(new Label("No kids yet.", small)).colspan(5).center().row();
        } else {
            for (com.mygdx.kidsmanager.domain.Kid k : kids) {
                Color bg = k.dead ? new Color(0.4f, 0.1f, 0.1f, 1f) : new Color(rowBg.r, rowBg.g, rowBg.b, 1f);
                Label.LabelStyle rowStyle = k.dead
                    ? new Label.LabelStyle(fonts.font12, new Color(0.6f, 0.6f, 0.6f, 1f))
                    : plain;

                Table kidRow = new Table();
                kidRow.setBackground(new TextureRegionDrawable(new TextureRegion(
                    makeColorTexture(bg.r, bg.g, bg.b, 1f))));
                kidRow.pad(8, 12, 8, 12);
                kidRow.add(new Label(k.dead ? k.name + " †" : k.name, rowStyle)).expandX().left().minWidth(160).padRight(16);
                kidRow.add(statCell(k.mentalHealth, rowStyle)).expandX().center().minWidth(110).padRight(16);
                kidRow.add(statCell(k.intelligence, rowStyle)).expandX().center().minWidth(110).padRight(16);
                kidRow.add(statCell(k.fitness,      rowStyle)).expandX().center().minWidth(90).padRight(16);
                kidRow.add(statCell(k.creativity,   rowStyle)).expandX().center().minWidth(90);

                statsTable.add(kidRow).fillX().colspan(5).padBottom(4).row();
            }
        }

        inner.add(statsTable).fill().minWidth(640).row();
        outer.add(inner).fill();
        outer.pack();
        outer.setPosition(
            (stage.getWidth()  - outer.getWidth())  / 2,
            (stage.getHeight() - outer.getHeight()) / 2
        );
        stage.addActor(outer);
    }

    private Label statCell(int value, Label.LabelStyle base) {
        Color color = value >= 70 ? new Color(0.3f, 1f, 0.3f, 1f)
                    : value >= 40 ? Color.WHITE
                    :               new Color(1f, 0.35f, 0.35f, 1f);
        Label lbl = new Label(value + "", base);
        lbl.setColor(color);
        return lbl;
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
