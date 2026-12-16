package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.mygdx.kidsmanager.domain.Kid;
import com.mygdx.kidsmanager.domain.KidStatus;
import com.mygdx.kidsmanager.domain.Player;
import com.mygdx.kidsmanager.domain.Trait;
import com.mygdx.kidsmanager.service.SoftwareCursor;
import com.mygdx.kidsmanager.view.Fonts;

import java.util.ArrayList;
import java.util.List;

public class GameOverScreen extends ScreenAdapter {
    private static final float WORLD_WIDTH = 1280f;
    private static final float WORLD_HEIGHT = 720f;

    // Snapshot of game state — copied in constructor before statics are cleared
    private final int daysSurvived;
    private final int totalKids;
    private final int kidsAlive;
    private final int kidsDead;
    private final float playerBalance;
    private final float kidsBalance;
    private final int babysittersHired;
    private final String archetypeName;
    private final List<String> unlockedTraitNames;
    private final List<KidSnapshot> kidSnapshots;
    private final List<String> runLog;

    private SpriteBatch batch;
    private Stage stage;
    private Viewport viewport;
    private OrthographicCamera camera;
    private SoftwareCursor softwareCursor;
    private Fonts fonts;

    // Colours — matching the rest of the game's UI
    private static final Color PANEL_BG    = new Color(90/255f, 124/255f, 255/255f, 1f);
    private static final Color TITLE_BG    = new Color(45/255f, 100/255f, 220/255f, 1f);
    private static final Color BORDER_COL  = new Color(61/255f, 166/255f, 255/255f, 1f);
    private static final Color ROW_EVEN    = new Color(70/255f, 104/255f, 235/255f, 0.95f);
    private static final Color ROW_ODD     = new Color(60/255f,  88/255f, 200/255f, 0.95f);
    private static final Color CELL_BORDER = new Color(0.06f, 0.10f, 0.22f, 1f);

    /** Lightweight snapshot of a Kid at game-over time. */
    private static class KidSnapshot {
        final String name;
        final int age, monthAge;
        final boolean dead;
        final int health, hunger, hygiene, energy, happiness;
        final int social, mentalHealth, fitness, intelligence, creativity;
        final KidStatus status;

        KidSnapshot(Kid k) {
            name = k.name; age = k.age; monthAge = k.monthAge; dead = k.dead;
            health = k.health; hunger = k.hunger; hygiene = k.higiene; energy = k.energy;
            happiness = k.happiness; social = k.social; mentalHealth = k.mentalHealth;
            fitness = k.fitness; intelligence = k.intelligence; creativity = k.creativity;
            // PLAUSIBLE_DENIABILITY: nothing on the record
            boolean hidden = PlayScreen.player != null && PlayScreen.player.traitTree.has(Trait.PLAUSIBLE_DENIABILITY);
            status = hidden ? KidStatus.NONE : k.status;
        }
    }

    public GameOverScreen() {
        // Snapshot everything from PlayScreen statics before they get cleared
        daysSurvived = PlayScreen.lastDaysPassed;
        totalKids = PlayScreen.kids != null ? PlayScreen.kids.size() : 0;
        kidsAlive = PlayScreen.kids != null ? (int) PlayScreen.kids.stream().filter(k -> !k.dead).count() : 0;
        kidsDead = totalKids - kidsAlive;
        playerBalance = PlayScreen.player != null ? PlayScreen.player.balance : 0;
        kidsBalance = PlayScreen.player != null ? PlayScreen.player.kidsBalance : 0;
        babysittersHired = PlayScreen.hires != null ? PlayScreen.hires.size() : 0;
        if (PlayScreen.player != null && PlayScreen.player.traitTree != null
                && PlayScreen.player.traitTree.archetype != null) {
            archetypeName = PlayScreen.player.traitTree.archetype.displayName;
        } else {
            archetypeName = "None";
        }
        unlockedTraitNames = new ArrayList<>();
        if (PlayScreen.player != null && PlayScreen.player.traitTree != null) {
            for (Trait t : PlayScreen.player.traitTree.unlocked) {
                unlockedTraitNames.add(t.displayName);
            }
        }

        kidSnapshots = new ArrayList<>();
        if (PlayScreen.kids != null) {
            for (Kid k : PlayScreen.kids) kidSnapshots.add(new KidSnapshot(k));
        }
        runLog = new ArrayList<>(PlayScreen.runLog);

        // Set up rendering
        batch = new SpriteBatch();
        fonts = new Fonts();

        camera = new OrthographicCamera();
        viewport = new ExtendViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        viewport.apply();
        camera.update();

        stage = new Stage(viewport, batch);
        Gdx.input.setInputProcessor(stage);

        buildScreen();
        softwareCursor = new SoftwareCursor();
    }

    // ── Screen build ────────────────────────────────────────────────────

    private void buildScreen() {
        // Dark background
        Table root = new Table();
        root.setFillParent(true);
        root.setBackground(makeDrawable(0.04f, 0.04f, 0.10f, 1f));

        // Outer border
        Table outer = new Table();
        outer.setBackground(makeDrawable(BORDER_COL));
        outer.pad(3);

        // Inner panel
        Table inner = new Table();
        inner.setBackground(makeDrawable(PANEL_BG));

        // ── Title bar ──
        Table titleBar = new Table();
        titleBar.setBackground(makeDrawable(TITLE_BG));
        titleBar.pad(12, 20, 12, 20);

        boolean allDead = kidsAlive == 0;
        String titleText = allDead ? "GAME OVER" : "TIME'S UP";
        Label titleLabel = new Label(titleText, new Label.LabelStyle(fonts.font12, Color.WHITE));
        titleBar.add(titleLabel).expandX().left();

        Label dayLbl = new Label("Day " + daysSurvived + " / 10,000", new Label.LabelStyle(fonts.font10, new Color(1f, 1f, 0f, 1f)));
        titleBar.add(dayLbl).right();

        inner.add(titleBar).fillX().row();

        // ── Content (scrollable) ──
        Table content = new Table();
        content.top().pad(16, 20, 20, 20);

        // Sub-title / flavour
        String subtitle = allDead
                ? "All the children have died. Elon is... disappointed."
                : "Your contract has ended. Time to review your performance.";
        Label subLbl = new Label(subtitle, new Label.LabelStyle(fonts.font10, new Color(0.85f, 0.85f, 1f, 1f)));
        subLbl.setWrap(true);
        content.add(subLbl).expandX().fillX().padBottom(20).row();

        // ── Summary cards (two columns) ──
        Table cards = new Table();

        Table leftCard = buildSummaryCard();
        Table rightCard = buildKidsCard();

        cards.add(leftCard).expandX().fillX().top().padRight(12);
        cards.add(rightCard).expandX().fillX().top();
        content.add(cards).expandX().fillX().padBottom(16).row();

        // ── Kids detail table ──
        Label kidsTitle = new Label("CHILDREN DETAILS", new Label.LabelStyle(fonts.font10, Color.WHITE));
        content.add(kidsTitle).left().padBottom(6).row();
        content.add(buildKidsTable()).expandX().fillX().padBottom(16).row();

        // ── Run log ──
        if (!runLog.isEmpty()) {
            Label logTitle = new Label("RUN LOG", new Label.LabelStyle(fonts.font10, Color.WHITE));
            content.add(logTitle).left().padBottom(6).row();
            content.add(buildRunLog()).expandX().fillX().padBottom(16).row();
        }

        // ── Buttons ──
        Table buttons = new Table();

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font = fonts.font12;
        btnStyle.fontColor = Color.WHITE;
        btnStyle.up   = makeDrawable(0.2f, 0.4f, 0.8f, 1f);
        btnStyle.down = makeDrawable(0.15f, 0.3f, 0.6f, 1f);
        btnStyle.over = makeDrawable(0.25f, 0.45f, 0.85f, 1f);

        TextButton playAgainBtn = new TextButton("Play Again", btnStyle);
        playAgainBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = null;
                PlayScreen.hires.clear();
                PlayScreen.speedMultiplier = 3;
                ((Game) Gdx.app.getApplicationListener()).setScreen(new PlayScreen());
            }
        });

        TextButton mainMenuBtn = new TextButton("Main Menu", btnStyle);
        mainMenuBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Game game = (Game) Gdx.app.getApplicationListener();
                game.setScreen(new MainMenuScreen(game));
            }
        });

        buttons.add(playAgainBtn).width(200).height(44).padRight(16);
        buttons.add(mainMenuBtn).width(200).height(44);
        content.add(buttons).padTop(8).row();

        // Wrap in scroll pane
        ScrollPane scroll = new ScrollPane(content);
        scroll.setScrollingDisabled(true, false);
        scroll.setFadeScrollBars(false);

        inner.add(scroll).grow().pad(0);
        outer.add(inner).grow();
        root.add(outer).width(WORLD_WIDTH * 0.92f).height(WORLD_HEIGHT * 0.92f);

        stage.addActor(root);
    }

    // ── Summary card (left) ──────────────────────────────────────────────

    private Table buildSummaryCard() {
        Table card = new Table();
        card.setBackground(makeDrawable(TITLE_BG));
        card.pad(14, 18, 14, 18);
        card.top().left();

        Label.LabelStyle header = new Label.LabelStyle(fonts.font10, Color.WHITE);
        Label.LabelStyle value  = new Label.LabelStyle(fonts.font12, new Color(1f, 1f, 0f, 1f));
        Label.LabelStyle valueGreen = new Label.LabelStyle(fonts.font12, new Color(0.3f, 1f, 0.4f, 1f));
        Label.LabelStyle valueRed   = new Label.LabelStyle(fonts.font12, new Color(1f, 0.35f, 0.35f, 1f));

        card.add(new Label("SUMMARY", new Label.LabelStyle(fonts.font12, Color.WHITE))).left().colspan(2).padBottom(12).row();

        addRow(card, "Days survived", daysSurvived + " / 10,000", header, value);
        addRow(card, "Retirement fund", formatMoney(playerBalance), header,
                playerBalance >= 750000 ? valueGreen : value);
        addRow(card, "Kids budget left", formatMoney(kidsBalance), header, value);
        addRow(card, "Babysitters hired", babysittersHired + "", header, value);
        addRow(card, "Archetype", archetypeName, header, new Label.LabelStyle(fonts.font10, new Color(0.7f, 0.9f, 1f, 1f)));

        // Traits: title row + one line per unlocked trait.
        card.add(new Label("Traits (" + unlockedTraitNames.size() + ")", header))
                .left().expandX().padRight(16).padTop(6).padBottom(4).colspan(2).row();
        Label.LabelStyle traitStyle = new Label.LabelStyle(fonts.font7, new Color(0.85f, 0.95f, 1f, 1f));
        if (unlockedTraitNames.isEmpty()) {
            card.add(new Label("- None", traitStyle)).left().colspan(2).padBottom(2).row();
        } else {
            for (String name : unlockedTraitNames) {
                card.add(new Label("- " + name, traitStyle)).left().colspan(2).padBottom(2).row();
            }
        }

        return card;
    }

    // ── Kids overview card (right) ───────────────────────────────────────

    private Table buildKidsCard() {
        Table card = new Table();
        card.setBackground(makeDrawable(TITLE_BG));
        card.pad(14, 18, 14, 18);
        card.top().left();

        Label.LabelStyle header = new Label.LabelStyle(fonts.font10, Color.WHITE);
        Label.LabelStyle value  = new Label.LabelStyle(fonts.font12, new Color(1f, 1f, 0f, 1f));
        Label.LabelStyle green  = new Label.LabelStyle(fonts.font12, new Color(0.3f, 1f, 0.4f, 1f));
        Label.LabelStyle red    = new Label.LabelStyle(fonts.font12, new Color(1f, 0.35f, 0.35f, 1f));

        card.add(new Label("CHILDREN", new Label.LabelStyle(fonts.font12, Color.WHITE))).left().colspan(2).padBottom(12).row();

        addRow(card, "Total managed", totalKids + "", header, value);
        addRow(card, "Alive", kidsAlive + "", header, kidsAlive > 0 ? green : red);
        addRow(card, "Dead", kidsDead + "", header, kidsDead > 0 ? red : green);

        // Count statuses
        int selfHarming = 0, diagnosed = 0, incel = 0, suicide = 0;
        for (KidSnapshot ks : kidSnapshots) {
            switch (ks.status) {
                case SELF_HARMING: selfHarming++; break;
                case DIAGNOSED_AUTISM: diagnosed++; break;
                case INCEL: incel++; break;
                case SUICIDE: suicide++; break;
                default: break;
            }
        }
        if (selfHarming > 0) addRow(card, "Self-harming", selfHarming + "", header, red);
        if (diagnosed > 0)   addRow(card, "Formally assessed", diagnosed + "", header, red);
        if (incel > 0)       addRow(card, "Radicalized", incel + "", header, red);
        if (suicide > 0)     addRow(card, "Left a note", suicide + "", header, red);

        return card;
    }

    // ── Kids detail table ────────────────────────────────────────────────

    private Table buildKidsTable() {
        Table tab = new Table();
        tab.setBackground(makeDrawable(CELL_BORDER));
        tab.pad(1);

        if (kidSnapshots.isEmpty()) {
            tab.add(new Label("No children.", new Label.LabelStyle(fonts.font7, Color.WHITE))).pad(10);
            return tab;
        }

        String[] cols = {"Name", "Age", "HP", "Food", "Bath", "Zzz", "Happy", "Soc", "Mental", "Fit", "Intel", "Create", "Status"};
        int[] minW = {140, 50, 38, 48, 48, 48, 54, 48, 64, 48, 58, 58, 100};

        // Header
        Table header = new Table();
        Color headerCol = new Color(0.15f, 0.22f, 0.50f, 1f);
        for (int i = 0; i < cols.length; i++) {
            Table cellBox = new Table();
            cellBox.setBackground(makeDrawable(headerCol));
            cellBox.pad(8, i == 0 ? 12 : 2, 8, 2);
            Label hLabel = new Label(cols[i], new Label.LabelStyle(fonts.font7, new Color(0.8f, 0.85f, 1f, 1f)));
            if (i != 0) hLabel.setAlignment(Align.center);
            cellBox.add(hLabel).minWidth(minW[i]).expandX().fillX();
            header.add(cellBox).expandX().fillX().expandY().fillY()
                    .padRight(i < cols.length - 1 ? 1 : 0);
        }
        tab.add(header).expandX().fillX().padBottom(2).row();

        // Data rows
        boolean even = false;
        for (KidSnapshot k : kidSnapshots) {
            even = !even;
            Color bg = k.dead ? new Color(0.4f, 0.1f, 0.1f, 1f)
                    : even ? ROW_EVEN : ROW_ODD;

            String statusText = (k.status != null && k.status != KidStatus.NONE) ? k.status.title : "-";
            String[] vals = {
                    k.dead ? k.name + " X" : k.name,
                    k.age + "y " + k.monthAge + "m",
                    k.health + "", k.hunger + "", k.hygiene + "", k.energy + "",
                    k.happiness + "", k.social + "",
                    k.mentalHealth + "", k.fitness + "",
                    k.intelligence + "", k.creativity + "",
                    statusText
            };
            int[] statVals = {-1, -1, k.health, k.hunger, k.hygiene, k.energy, k.happiness,
                    k.social, k.mentalHealth, k.fitness, k.intelligence, k.creativity, -1};

            Table row = new Table();
            for (int i = 0; i < vals.length; i++) {
                Color textColor;
                if (k.dead) {
                    textColor = new Color(0.5f, 0.5f, 0.5f, 1f);
                } else if (i <= 1 || statVals[i] < 0) {
                    textColor = Color.WHITE;
                } else {
                    textColor = statColor(statVals[i]);
                }
                Label lbl = new Label(vals[i], new Label.LabelStyle(fonts.font10, textColor));
                if (i != 0) lbl.setAlignment(Align.center);

                Table cellBox = new Table();
                cellBox.setBackground(makeDrawable(bg));
                cellBox.pad(10, i == 0 ? 12 : 2, 10, 2);
                cellBox.add(lbl).minWidth(minW[i]).expandX().fillX();

                row.add(cellBox).expandX().fillX().expandY().fillY()
                        .padRight(i < vals.length - 1 ? 1 : 0);
            }
            tab.add(row).expandX().fillX().padBottom(2).row();
        }
        return tab;
    }

    // ── Run log ──────────────────────────────────────────────────────────

    private Table buildRunLog() {
        Table log = new Table();
        log.top().left();
        log.setBackground(makeDrawable(TITLE_BG));
        log.pad(12, 16, 12, 16);

        Label.LabelStyle style = new Label.LabelStyle(fonts.font7, new Color(0.85f, 0.9f, 1f, 1f));
        for (String entry : runLog) {
            Label lbl = new Label("- " + entry, style);
            lbl.setWrap(true);
            log.add(lbl).expandX().fillX().padBottom(4).row();
        }
        return log;
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private void addRow(Table table, String label, String val, Label.LabelStyle labelStyle, Label.LabelStyle valStyle) {
        table.add(new Label(label, labelStyle)).left().expandX().padRight(16).padBottom(6);
        table.add(new Label(val, valStyle)).right().padBottom(6).row();
    }

    private Color statColor(int value) {
        if (value >= 70) return new Color(0.3f, 1f, 0.4f, 1f);
        if (value >= 45) return new Color(1f, 0.9f, 0.2f, 1f);
        if (value >= 25) return new Color(1f, 0.6f, 0.15f, 1f);
        return new Color(1f, 0.25f, 0.2f, 1f);
    }

    private String formatMoney(float amount) {
        if (amount >= 1_000_000) return String.format("$%.1fM", amount / 1_000_000f);
        if (amount >= 1_000)    return String.format("$%.1fk", amount / 1_000f);
        return "$" + (int) amount;
    }

    private TextureRegionDrawable makeDrawable(float r, float g, float b, float a) {
        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(r, g, b, a);
        p.fill();
        Texture t = new Texture(p);
        p.dispose();
        return new TextureRegionDrawable(new TextureRegion(t));
    }

    private TextureRegionDrawable makeDrawable(Color c) {
        return makeDrawable(c.r, c.g, c.b, c.a);
    }

    // ── Screen lifecycle ─────────────────────────────────────────────────

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.04f, 0.04f, 0.10f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();

        if (softwareCursor != null) softwareCursor.render(camera);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        camera.position.set(WORLD_WIDTH / 2, WORLD_HEIGHT / 2, 0);
        camera.update();
    }

    @Override
    public void dispose() {
        batch.dispose();
        if (softwareCursor != null) softwareCursor.dispose();
        stage.dispose();
    }
}
