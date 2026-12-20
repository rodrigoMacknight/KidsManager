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
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.mygdx.kidsmanager.action.KidsActions;
import com.mygdx.kidsmanager.domain.Archetype;
import com.mygdx.kidsmanager.domain.EventChoice;
import com.mygdx.kidsmanager.domain.GameEvent;
import com.mygdx.kidsmanager.domain.Trait;
import com.mygdx.kidsmanager.domain.Upgrade;
import com.mygdx.kidsmanager.Screen.PlayScreen;
import com.mygdx.kidsmanager.view.AudioVisual;
import com.mygdx.kidsmanager.view.Fonts;
import com.mygdx.kidsmanager.view.PanelFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Dialogs {

    private final List<DialogObserver> observers = new ArrayList<>();
    private final Skin skin;
    private final Fonts fonts;
    private final UITheme theme;

    private boolean isDialogShown;
    private boolean gameOverDialogShown;
    Image elon = AudioVisual.elon;

    public Dialogs(Skin skin, DialogObserver observer) {
        this.observers.add(observer);
        this.isDialogShown = false;
        this.skin = skin;
        this.fonts = new Fonts();
        this.theme = new UITheme();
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
        stage.addActor(dialog);
    }

    public void showArchetypeSelectionDialog(Stage stage, ArchetypeSelectionCallback callback) {
        notifyDialogShown();

        Color cardBgColor   = new Color(0.98f, 0.91f, 0.84f, 1f);
        Color cardHoverColor= new Color(1f, 0.95f, 0.90f, 1f);

        Table overlay = PanelFactory.createOverlay(theme);
        PanelFactory.PanelRefs panel = PanelFactory.createPanel(theme, fonts.font12, "Choose Your Archetype", null);
        Table content = panel.content;
        content.pad(16, 20, 18, 20);

        Table cards = new Table();
        for (Archetype arc : Archetype.values()) {
            cards.add(buildArchetypeCard(arc, cardBgColor, cardHoverColor, overlay, callback))
                .width(300).pad(10).top();
        }
        content.add(cards).row();

        panel.root.pack();
        overlay.add(panel.root).center();
        stage.addActor(overlay);
    }

    private Table buildArchetypeCard(Archetype arc, Color bgColor, Color hoverColor,
                                     Table rootToRemove, ArchetypeSelectionCallback callback) {
        final Table card = new Table();
        final TextureRegionDrawable bgDrawable = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(bgColor.r, bgColor.g, bgColor.b, 1f)));
        final TextureRegionDrawable hoverDrawable = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(hoverColor.r, hoverColor.g, hoverColor.b, 1f)));
        final TextureRegionDrawable pressDrawable = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(hoverColor.r * 0.7f, hoverColor.g * 0.7f, hoverColor.b * 0.7f, 1f)));
        card.setBackground(bgDrawable);
        card.pad(14, 14, 12, 14);
        card.top();
        card.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.enabled);
        card.setTransform(true);

        // Archetype portrait — top-square crop of the source image (avoids pillarboxing).
        // Images are 512x1024; we take the top 512x512 to show head + upper body.
        // Ideal source format: 512x512 square (see image prompt below).
        Texture portraitTex = getArchetypePortrait(arc);
        if (portraitTex != null) {
            int side = portraitTex.getWidth();
            TextureRegion squareCrop = new TextureRegion(portraitTex, 0, 0, side, side);
            Image portrait = new Image(new TextureRegionDrawable(squareCrop));
            portrait.setScaling(com.badlogic.gdx.utils.Scaling.stretch);
            card.add(portrait).size(260, 260).padBottom(12).row();
        }

        Label name = new Label(arc.displayName, new Label.LabelStyle(fonts.font12, new Color(0.72f, 0.36f, 0.22f, 1f)));
        card.add(name).center().padBottom(10).row();

        Label flavor = new Label("\"" + arc.flavor + "\"", theme.subtleStyle(fonts.font10));
        flavor.setWrap(true);
        flavor.setAlignment(com.badlogic.gdx.utils.Align.center);
        flavor.setColor(new Color(0.48f, 0.34f, 0.26f, 1f));
        card.add(flavor).width(258).padBottom(10).row();

        Label desc = new Label(arc.description, theme.bodyStyle(fonts.font10));
        desc.setWrap(true);
        desc.setAlignment(com.badlogic.gdx.utils.Align.center);
        desc.setColor(new Color(0.30f, 0.20f, 0.14f, 1f));
        card.add(desc).width(258).padBottom(8).row();

        card.addListener(new ClickListener() {
            @Override public void enter(InputEvent event, float x, float y, int pointer, com.badlogic.gdx.scenes.scene2d.Actor fromActor) {
                if (pointer == -1) card.setBackground(hoverDrawable);
            }
            @Override public void exit(InputEvent event, float x, float y, int pointer, com.badlogic.gdx.scenes.scene2d.Actor toActor) {
                if (pointer == -1) card.setBackground(bgDrawable);
            }
            @Override public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                card.setBackground(pressDrawable);
                card.setOrigin(com.badlogic.gdx.utils.Align.center);
                card.addAction(com.badlogic.gdx.scenes.scene2d.actions.Actions.scaleTo(0.96f, 0.96f, 0.06f));
                return super.touchDown(event, x, y, pointer, button);
            }
            @Override public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                super.touchUp(event, x, y, pointer, button);
                card.addAction(com.badlogic.gdx.scenes.scene2d.actions.Actions.scaleTo(1f, 1f, 0.06f));
                boolean overCard = x >= 0 && y >= 0 && x <= card.getWidth() && y <= card.getHeight();
                card.setBackground(overCard ? hoverDrawable : bgDrawable);
            }
            @Override public void clicked(InputEvent event, float x, float y) {
                rootToRemove.remove();
                notifyDialogHidden();
                callback.onArchetypeSelected(arc);
            }
        });

        return card;
    }

    private static Texture nurturerTex, investorTex, hackerTex;

    private static Texture getArchetypePortrait(Archetype arc) {
        try {
            switch (arc) {
                case NURTURER:
                    if (nurturerTex == null) nurturerTex = new Texture(Gdx.files.internal("archetypes/nurturer.png"));
                    return nurturerTex;
                case INVESTOR:
                    if (investorTex == null) investorTex = new Texture(Gdx.files.internal("archetypes/investor.png"));
                    return investorTex;
                case HACKER:
                    if (hackerTex == null) hackerTex = new Texture(Gdx.files.internal("archetypes/schemer.png"));
                    return hackerTex;
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    @SuppressWarnings("unused") // keep for reference: original crop logic removed — images are 512x1024 (1:2 ratio)
    private static TextureRegion cropArchetypePortrait(Texture portraitTex) {
        int insetX = Math.max(10, portraitTex.getWidth() / 26);
        int insetTop = Math.max(10, portraitTex.getHeight() / 46);
        int insetBottom = Math.max(22, portraitTex.getHeight() / 19);
        int width = portraitTex.getWidth() - insetX * 2;
        int height = portraitTex.getHeight() - insetTop - insetBottom;
        return new TextureRegion(portraitTex, insetX, insetTop, width, height);
    }

    /**
     * Shows the trait picker. If {@code options} is empty, nothing is shown.
     * The dialog is modal (game paused). Used both for pre-game starter pick
     * and mid-run unlock picks.
     */
    public void showTraitPickerDialog(Stage stage, String title, java.util.List<Trait> options,
                                      TraitSelectionCallback callback) {
        if (options == null || options.isEmpty()) return;
        notifyDialogShown();

        Color cardBgColor   = new Color(0.98f, 0.91f, 0.84f, 1f);
        Color cardHoverColor= new Color(1f, 0.95f, 0.90f, 1f);

        Table overlay = PanelFactory.createOverlay(theme);
        PanelFactory.PanelRefs panel = PanelFactory.createPanel(theme, fonts.font12, title, null);
        Table content = panel.content;
        content.pad(16);
        content.top();

        // Group by tier for clarity
        int lastTier = -1;
        Label.LabelStyle tierStyle = new Label.LabelStyle(fonts.font10, UITheme.PANEL_BORDER);
        final TextureRegionDrawable cardUpDraw   = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(cardBgColor.r, cardBgColor.g, cardBgColor.b, 1f)));
        final TextureRegionDrawable cardOverDraw = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(cardHoverColor.r, cardHoverColor.g, cardHoverColor.b, 1f)));
        Label.LabelStyle textStyle = theme.bodyStyle(fonts.font12);
        Table grid = new Table();
        grid.top();
        for (Trait t : options) {
            if (t.tier != lastTier) {
                lastTier = t.tier;
                grid.add(new Label("Tier " + lastTier, tierStyle)).left().colspan(2).padTop(8).padBottom(4).row();
            }

            String iconPath = traitIconPath(t);
            final Texture iconTex = (iconPath != null && Gdx.files.internal(iconPath).exists())
                ? new Texture(Gdx.files.internal(iconPath)) : null;

            final Table card = new Table();
            card.setBackground(cardUpDraw);
            card.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.enabled);
            card.pad(10, 14, 10, 14);

            if (iconTex != null) {
                card.add(new com.badlogic.gdx.scenes.scene2d.ui.Image(iconTex)).size(64, 64).padRight(12);
            }

            Label textLabel = new Label("[" + t.build + "] " + t.displayName + "\n" + t.description, textStyle);
            textLabel.setWrap(true);
            textLabel.setAlignment(com.badlogic.gdx.utils.Align.left);
            card.add(textLabel).expandX().fillX();

            final Trait picked = t;
            card.addListener(new ClickListener() {
                @Override public void clicked(InputEvent event, float x, float y) {
                    overlay.remove();
                    notifyDialogHidden();
                    callback.onTraitSelected(picked);
                }
                @Override public void enter(InputEvent event, float x, float y, int pointer, com.badlogic.gdx.scenes.scene2d.Actor from) {
                    card.setBackground(cardOverDraw);
                }
                @Override public void exit(InputEvent event, float x, float y, int pointer, com.badlogic.gdx.scenes.scene2d.Actor to) {
                    card.setBackground(cardUpDraw);
                }
            });
            grid.add(card).width(620).height(68).padBottom(6).colspan(2).row();
        }

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setScrollingDisabled(true, false);
        scroll.setFadeScrollBars(false);
        content.add(scroll).width(660).height(Math.min(440, 80 + options.size() * 82f)).row();

        panel.root.pack();
        overlay.add(panel.root).center();
        stage.addActor(overlay);
    }

    public void showEventDialog(Stage stage, GameEvent event) {
        notifyDialogShown();

        Table overlay = PanelFactory.createOverlay(theme);
        PanelFactory.PanelRefs panel = PanelFactory.createPanel(theme, fonts.font12, "EVENT: " + event.title, null);
        Table content = panel.content;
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
        portraitInner.add(elon).size(120, 140);
        portraitFrame.add(portraitInner);
        content.add(portraitFrame).padBottom(12).row();

        // Description
        Label desc = new Label(event.description, theme.bodyStyle(fonts.font12));
        desc.setWrap(true);
        desc.setAlignment(com.badlogic.gdx.utils.Align.center);
        content.add(desc).center().width(480).padBottom(16).row();

        // Choice buttons
        for (EventChoice choice : event.choices) {
            TextButton btn = new TextButton(choice.text, theme.secondaryButtonStyle(fonts.font12));
            btn.getLabel().setWrap(true);
            btn.getLabel().setAlignment(com.badlogic.gdx.utils.Align.left);
            btn.pad(10, 14, 10, 14);
            btn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event2, float x, float y) {
                    choice.effect.run();
                    if (choice.logMessage != null)
                        PlayScreen.runLog.add(choice.logMessage);
                    overlay.remove();
                    notifyDialogHidden();
                }
            });
            content.add(btn).width(500).padBottom(8).row();
        }

        panel.root.pack();
        overlay.add(panel.root).center();
        stage.addActor(overlay);
    }

    public static List<Upgrade> buildUpgradeList() {
        List<Upgrade> list = new ArrayList<>();

        // ── Survival upgrades ──
        list.add(new Upgrade("Better Food", "Feed restores +10 extra hunger", 1600,
            Upgrade.CAT_SURVIVAL, () -> KidsActions.feedHungerBonus += 10));

        list.add(new Upgrade("Quick Feeding", "Feed action time -25%", 1200,
            Upgrade.CAT_SURVIVAL, () -> KidsActions.feedTime *= 0.75f));

        list.add(new Upgrade("Organic Meals", "Feed also gives +5 health", 2000,
            Upgrade.CAT_SURVIVAL, () -> KidsActions.feedHealthBonus += 5));

        list.add(new Upgrade("Bulk Food Order", "Feed cost halved", 2400,
            Upgrade.CAT_SURVIVAL, () -> KidsActions.foodCost /= 2));

        list.add(new Upgrade("Premium Soap", "Bathe also gives +10 happiness", 1000,
            Upgrade.CAT_SURVIVAL, () -> KidsActions.batheHappinessBonus += 10));

        list.add(new Upgrade("Quick Bath", "Bathe action time -25%", 1400,
            Upgrade.CAT_SURVIVAL, () -> KidsActions.batheTime *= 0.75f));

        list.add(new Upgrade("Sleep Training", "Sleep action time -30%", 1800,
            Upgrade.CAT_SURVIVAL, () -> KidsActions.sleepTime *= 0.7f));

        list.add(new Upgrade("Energy Tonic", "Sleep also gives +10 health", 1400,
            Upgrade.CAT_SURVIVAL, () -> KidsActions.sleepHealthBonus += 10));

        list.add(new Upgrade("Disciplinary Manual", "Spank gives +10 extra submission", 1000,
            Upgrade.CAT_SURVIVAL, () -> KidsActions.spankSubmissionBonus += 10));

        list.add(new Upgrade("Express Doctor", "Doctor action time -50%", 4000,
            Upgrade.CAT_SURVIVAL, () -> KidsActions.doctorTime *= 0.5f));

        list.add(new Upgrade("Psych Discount", "Psychiatrist cost -50%", 3000,
            Upgrade.CAT_SURVIVAL, () -> KidsActions.psychatristCost /= 2));

        // ── Well-being upgrades ──
        list.add(new Upgrade("Toy Box", "Play costs $40/use, gives +10 happiness & +5 creativity", 1200,
            Upgrade.CAT_WELLBEING, () -> { KidsActions.playWithPrice += 40; KidsActions.playHappinessBonus += 10; KidsActions.playCreativityBonus += 5; }));

        list.add(new Upgrade("Premium Toys", "Play costs +$60/use, gives +10 extra happiness", 2000,
            Upgrade.CAT_WELLBEING, () -> { KidsActions.playWithPrice += 60; KidsActions.playHappinessBonus += 10; }));

        list.add(new Upgrade("Game Console", "Unlocks video game action (+15 happiness, +10 mental health)", 900,
            Upgrade.CAT_WELLBEING, () -> KidsActions.videoGameUnlocked = true));

        list.add(new Upgrade("New Game Bundle", "Video game gives +5 extra happiness & mental health", 1400,
            Upgrade.CAT_WELLBEING, () -> { KidsActions.videoGameHappinessBonus += 5; KidsActions.videoGameMentalBonus += 5; }));

        return list;
    }

    public void showBabysitterLeavingDialog(Stage stage, com.mygdx.kidsmanager.domain.Babysitter bs, Runnable onContinue) {
        com.badlogic.gdx.graphics.Texture portrait = new com.badlogic.gdx.graphics.Texture(
            com.badlogic.gdx.Gdx.files.internal(bs.portraitFile));

        String message = "I'm done! You didn't pay me this month.\n" +
            "Don't worry, I'll make sure everyone knows\nyou don't pay your staff.";

        Table overlay = PanelFactory.createOverlay(theme);
        PanelFactory.PanelRefs panel = PanelFactory.createPanel(theme, fonts.font12, bs.name + " is leaving!", null);
        Table content = panel.content;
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

        Label msgLabel = new Label(message, theme.bodyStyle(fonts.font12));
        msgLabel.setWrap(true);
        msgLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        content.add(msgLabel).center().width(400).row();

        // Button
        Table buttonArea = new Table();
        buttonArea.pad(0, 20, 16, 20);
        TextButton btn = new TextButton("Understood", theme.primaryButtonStyle(fonts.font12));
        btn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                overlay.remove();
                portrait.dispose();
                notifyDialogHidden();
                if (onContinue != null) onContinue.run();
            }
        });
        buttonArea.add(btn).width(160).height(32);
        content.add(buttonArea).fillX().center().padTop(8).row();

        panel.root.pack();
        overlay.add(panel.root).center();
        stage.addActor(overlay);
    }

    public void showShopDialog(Stage stage, List<Upgrade> upgrades) {
        showShopDialog(stage, upgrades, false);
    }

    private void showShopDialog(Stage stage, List<Upgrade> upgrades, boolean showServices) {
        notifyDialogShown();

        Color rowBg        = new Color(0.98f, 0.91f, 0.84f, 1f);
        Color purchasedBg  = new Color(40/255f,   70/255f, 160/255f, 0.6f);

        Table overlay = PanelFactory.createOverlay(theme);
        PanelFactory.PanelRefs panel = PanelFactory.createPanel(theme, fonts.font12, "Shop", () -> {
            overlay.remove();
            notifyDialogHidden();
        });
        Table content = panel.content;

        // ── Tab bar ──
        Table tabBar = new Table();
        tabBar.setBackground(theme.cardBgAlt);
        tabBar.pad(4, 12, 4, 12);

        TextButton.TextButtonStyle activeTabStyle = theme.tabStyle(fonts.font12, true);
        TextButton.TextButtonStyle inactiveTabStyle = theme.tabStyle(fonts.font12, false);

        TextButton upgradesTab = new TextButton("Upgrades", showServices ? inactiveTabStyle : activeTabStyle);
        upgradesTab.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                if (showServices) {
                    overlay.remove();
                    notifyDialogHidden();
                    showShopDialog(stage, upgrades, false);
                }
            }
        });
        TextButton servicesTab = new TextButton("Services", showServices ? activeTabStyle : inactiveTabStyle);
        servicesTab.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                if (!showServices) {
                    overlay.remove();
                    notifyDialogHidden();
                    showShopDialog(stage, upgrades, true);
                }
            }
        });
        tabBar.add(upgradesTab).width(90).height(28).padRight(4);
        tabBar.add(servicesTab).width(90).height(28);
        tabBar.add().expandX(); // push tabs left
        content.add(tabBar).fillX().padBottom(8).row();

        // Balance label
        Label.LabelStyle plain = theme.bodyStyle(fonts.font12);
        Label balanceLbl = new Label("Kids budget: $" + (int) PlayScreen.player.kidsBalance, plain);
        balanceLbl.setColor(UITheme.PANEL_BORDER);
        content.add(balanceLbl).left().padBottom(8).row();

        Label.LabelStyle nameStyle = theme.bodyStyle(fonts.font12);
        Label.LabelStyle descStyle = theme.subtleStyle(fonts.font7);

        // Fixed content area size so both tabs have the same window dimensions
        float contentWidth = 700;
        float contentHeight = 400;

        if (!showServices) {
            // ── UPGRADES TAB ──
            String[] categories = { Upgrade.CAT_SURVIVAL, Upgrade.CAT_WELLBEING, Upgrade.CAT_GROWTH };
            Label.LabelStyle sectionStyle = new Label.LabelStyle(fonts.font12, UITheme.PANEL_BORDER);

            Table grid = new Table();
            grid.pad(4, 12, 12, 12);
            grid.top();

            for (String category : categories) {
                java.util.List<Upgrade> catUpgrades = new java.util.ArrayList<>();
                for (Upgrade u : upgrades) {
                    if (u.category.equals(category)) catUpgrades.add(u);
                }
                if (catUpgrades.isEmpty()) continue;

                // Section header
                grid.add(new Label(category, sectionStyle)).left().padTop(8).padBottom(4).row();

                // Section separator
                Table catSep = new Table();
                catSep.setBackground(new TextureRegionDrawable(new TextureRegion(
                    makeColorTexture(1f, 1f, 0.4f, 0.3f))));
                grid.add(catSep).fillX().height(1).padBottom(6).row();

                for (Upgrade upgrade : catUpgrades) {
                    Table row = buildUpgradeRow(upgrade, nameStyle, descStyle, plain, rowBg, purchasedBg,
                        overlay, stage, upgrades, showServices);
                    grid.add(row).fillX().expandX().padBottom(6).row();
                }
            }

            ScrollPane scrollPane = new ScrollPane(grid);
            scrollPane.setScrollingDisabled(true, false);
            scrollPane.setFadeScrollBars(false);
            content.add(scrollPane).width(contentWidth).height(contentHeight).row();
        } else {
            // ── SERVICES TAB ──
            Table servicesGrid = new Table();
            servicesGrid.pad(8, 12, 12, 12);
            servicesGrid.top();

            final int PERF_DOCTOR_COST = 500;
            Table serviceRow = new Table();
            serviceRow.setBackground(new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(rowBg.r, rowBg.g, rowBg.b, 1f))));
            serviceRow.pad(8, 12, 8, 12);

            Table serviceInfo = new Table();
            serviceInfo.add(new Label("Performance Doctor Visit", nameStyle)).left().row();
            Label serviceDesc = new Label("Reveals Intelligence, Fitness & Creativity of all kids", descStyle);
            serviceDesc.setColor(UITheme.SUBTLE_TEXT);
            serviceInfo.add(serviceDesc).left();
            serviceRow.add(serviceInfo).expandX().left().padRight(8);

            boolean canAffordService = PlayScreen.player.kidsBalance >= PERF_DOCTOR_COST;
            Label serviceCostLbl = new Label("$" + PERF_DOCTOR_COST, plain);
            serviceCostLbl.setColor(canAffordService ? UITheme.PRICE_TEXT : UITheme.DISABLED);
            serviceRow.add(serviceCostLbl).width(60).right().padRight(6);

            if (!canAffordService) {
                TextButton svcBtn = new TextButton("Buy", theme.secondaryButtonStyle(fonts.font12));
                svcBtn.setDisabled(true);
                svcBtn.getLabel().setColor(UITheme.DISABLED);
                serviceRow.add(svcBtn).width(70).height(28);
            } else {
                TextButton svcBtn = new TextButton("Buy", theme.mintButtonStyle(fonts.font12));
                svcBtn.addListener(new ClickListener() {
                    @Override public void clicked(InputEvent event, float x, float y) {
                        PlayScreen.player.kidsBalance -= PERF_DOCTOR_COST;
                        PlayScreen.performanceAssessedKids.addAll(PlayScreen.kids);
                        overlay.remove();
                        notifyDialogHidden();
                        showPerformanceReport(stage, upgrades);
                    }
                });
                serviceRow.add(svcBtn).width(70).height(28);
            }

            servicesGrid.add(serviceRow).fillX().row();
            content.add(servicesGrid).width(contentWidth).height(contentHeight).row();
        }

        panel.root.pack();
        overlay.add(panel.root).center();
        stage.addActor(overlay);
        overlay.toFront();
    }

    /** Builds a single upgrade row widget used by the shop Upgrades tab. */
    private Table buildUpgradeRow(Upgrade upgrade, Label.LabelStyle nameStyle, Label.LabelStyle descStyle,
            Label.LabelStyle plain, Color rowBg, Color purchasedBg,
            Table overlay, Stage stage, List<Upgrade> upgrades, boolean showServices) {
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
        descLbl.setColor(UITheme.SUBTLE_TEXT);
        info.add(nameLbl).left().row();
        info.add(descLbl).left();
        row.add(info).expandX().left().padRight(8);

        Label costLbl = new Label("$" + upgrade.cost, plain);
        costLbl.setColor(canAfford && !upgrade.purchased ? UITheme.PRICE_TEXT : UITheme.DISABLED);
        row.add(costLbl).width(60).right().padRight(6);

        if (upgrade.purchased) {
            TextButton btn = new TextButton("Bought", theme.secondaryButtonStyle(fonts.font12));
            btn.setDisabled(true);
            btn.getLabel().setColor(UITheme.DISABLED);
            row.add(btn).width(70).height(28);
        } else if (!canAfford) {
            TextButton btn = new TextButton("Buy", theme.secondaryButtonStyle(fonts.font12));
            btn.setDisabled(true);
            btn.getLabel().setColor(UITheme.DISABLED);
            row.add(btn).width(70).height(28);
        } else {
            TextButton btn = new TextButton("Buy", theme.mintButtonStyle(fonts.font12));
            btn.addListener(new ClickListener() {
                @Override public void clicked(InputEvent event, float x, float y) {
                    PlayScreen.player.kidsBalance -= upgrade.cost;
                    upgrade.purchased = true;
                    upgrade.effect.run();
                    overlay.remove();
                    notifyDialogHidden();
                    showShopDialog(stage, upgrades, showServices);
                }
            });
            row.add(btn).width(70).height(28);
        }
        return row;
    }

    private void showPerformanceReport(Stage stage, List<Upgrade> upgrades) {
        notifyDialogShown();

        Color rowBg        = new Color(70/255f,  104/255f, 235/255f, 1f);

        Table overlay = PanelFactory.createOverlay(theme);
        PanelFactory.PanelRefs panel = PanelFactory.createPanel(theme, fonts.font12, "Performance Report", () -> {
            overlay.remove();
            notifyDialogHidden();
            showShopDialog(stage, upgrades);
        });
        Table content = panel.content;

        // Stats table
        Label.LabelStyle header = new Label.LabelStyle(fonts.font12, UITheme.PANEL_BORDER);
        Label.LabelStyle plain  = theme.bodyStyle(fonts.font12);
        Label.LabelStyle small  = theme.subtleStyle(fonts.font7);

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
                Color bg = k.dead ? new Color(0.70f, 0.42f, 0.38f, 1f) : new Color(rowBg.r, rowBg.g, rowBg.b, 1f);
                Label.LabelStyle rowStyle = k.dead
                    ? new Label.LabelStyle(fonts.font12, UITheme.SUBTLE_TEXT)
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

        content.add(statsTable).fill().minWidth(640).row();
        panel.root.pack();
        overlay.add(panel.root).center();
        stage.addActor(overlay);
    }

    private Label statCell(int value, Label.LabelStyle base) {
        Color color = value >= 70 ? new Color(0.3f, 1f, 0.3f, 1f)
                    : value >= 40 ? UITheme.BODY_TEXT
                    :               new Color(1f, 0.35f, 0.35f, 1f);
        Label lbl = new Label(value + "", base);
        lbl.setColor(color);
        return lbl;
    }

    @FunctionalInterface
    public interface TraitSelectionCallback {
        void onTraitSelected(Trait trait);
    }

    @FunctionalInterface
    public interface ArchetypeSelectionCallback {
        void onArchetypeSelected(Archetype archetype);
    }

    /**
     * Builds a styled dialog with consistent blue theme.
     * Returns a Table ready to add to stage.
     */
    private Table buildStyledDialog(String title, String message, String buttonText, Runnable onClose) {
        Table overlay = PanelFactory.createOverlay(theme);
        PanelFactory.PanelRefs panel = PanelFactory.createPanel(theme, fonts.font12, title, null);
        Table content = panel.content;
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
        portraitInner.add(elon).size(150, 175).center();

        portraitFrame.add(portraitInner);
        content.add(portraitFrame).center().padBottom(16).row();

        Label messageLabel = new Label(message, theme.bodyStyle(fonts.font12));
        messageLabel.setWrap(true);
        messageLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        content.add(messageLabel).center().width(480).row();

        // Button area
        Table buttonArea = new Table();
        buttonArea.pad(0, 20, 16, 20);

        TextButton button = new TextButton(buttonText, theme.primaryButtonStyle(fonts.font12));
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                overlay.remove();
                if (onClose != null) onClose.run();
            }
        });
        buttonArea.add(button).width(140).height(32);
        content.add(buttonArea).center().padTop(8).row();

        panel.root.pack();
        overlay.add(panel.root).center();
        return overlay;
    }

    private static String traitIconPath(Trait t) {
        if (t.archetype != Archetype.INVESTOR) return null;
        return "traits/investor/" + t.name().toLowerCase() + ".png";
    }

}
