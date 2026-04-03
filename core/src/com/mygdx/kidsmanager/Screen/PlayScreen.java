package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import com.mygdx.kidsmanager.action.KidsActions;
import com.mygdx.kidsmanager.domain.*;
import com.mygdx.kidsmanager.domain.BabysitterTrait;
import com.mygdx.kidsmanager.service.AudioManager;
import com.mygdx.kidsmanager.service.DialogObserver;
import com.mygdx.kidsmanager.service.Dialogs;
import com.mygdx.kidsmanager.view.Fonts;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PlayScreen extends ScreenAdapter implements DialogObserver {

    public static final int GROWTH_PERIOD = 5;
    public static final float WORLD_WIDTH = 1280f;
    public static final float WORLD_HEIGHT = 720f;

    // Nursery floor bounds (where kids/babysitters can walk)
    // Top 20% (y > WORLD_HEIGHT*0.8) is reserved (wall/shelves area)
    private static final float FLOOR_MIN_X = 50;
    private static final float FLOOR_MAX_X = WORLD_WIDTH - 100;
    private static final float FLOOR_MIN_Y = 100;
    private static final float FLOOR_MAX_Y = WORLD_HEIGHT * 0.8f;

    public static ImageButton selectedHireBtn;
    public static final List<Babysitter> hires = new ArrayList<>();
    public static float speedMultiplier = 1;
    public static Kid selectedKid;
    public static Babysitter selectedHire;
    public static Player player;
    public static BabysitterTrait selectedTrait;

    private final Batch batch;
    private final Stage stage;
    private final Texture background;
    private Camera camera;
    private Viewport viewport;

    private final Fonts fonts;
    private Label dateLabel;
    private Label balanceLabel;
    private Label kidsBalanceLabel;
    private Table hudTable;

    // Speed buttons
    private static final float[] SPEED_OPTIONS = {0, 1, 2, 4, 8};
    private static final String[] SPEED_LABELS = {"0x", "1x", "2x", "4x", "8x"};

    List<Kid> kids;
    private BabysitterActor babysitterActor;
    private Table actionPopup;
    private Table statsPopup;
    private Table hirePopup;
    private Kid statsKid;
    private final java.util.Map<String, Label> statValueLabels = new java.util.LinkedHashMap<>();
    private final java.util.Map<String, Label> statKeyLabels   = new java.util.LinkedHashMap<>();
    private static final int HUNGER_DANGER = 20; // Danger when hunger is LOW (near 0)

    // Action icon textures (loaded once, reused for ActionIndicator)
    private java.util.Map<String, com.badlogic.gdx.graphics.Texture> actionIcons;

    private float elapsedTime = 0;
    private LocalDate currentDate;

    // Baby spawn timer (2-3 minutes at 1x speed)
    private static final float MIN_SPAWN_INTERVAL = 120f; // 2 minutes at 1x speed
    private static final float MAX_SPAWN_INTERVAL = 180f; // 3 minutes at 1x speed
    private float nextBabySpawnTime;
    private float babySpawnTimer = 0;

    // Hired babysitter AI timer (check every 2 seconds)
    private float babysitterAITimer = 0;
    private static final float BABYSITTER_AI_INTERVAL = 2f;

    public boolean isPaused = false;

    Dialogs dialogs;
    Skin skin;
    private AudioManager audioManager;

    public PlayScreen() {
        skin = new Skin(Gdx.files.internal("skin/uiskin.json"));
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new ExtendViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);

        player = new Player();
        viewport.apply();
        camera.position.set(camera.viewportWidth / 2, camera.viewportHeight / 2, 0);
        camera.update();
        stage = new Stage(viewport, batch);

        fonts = new Fonts();
        currentDate = LocalDate.of(2000, 1, 1);
        loadActionIcons();
        dialogs = new Dialogs(skin, this);
        nextBabySpawnTime = getRandomSpawnInterval();
        background = new Texture(Gdx.files.internal("nursery_bg.png"));
        this.kids = new ArrayList<>();

        audioManager = new AudioManager();

        buildHud();

        // Babysitter placeholder in the nursery
        babysitterActor = new BabysitterActor(WORLD_WIDTH / 2, WORLD_HEIGHT / 2);
        babysitterActor.setObstacles(kids);

        // Apply MARATHON_RUNNER trait: 75% faster movement
        if (player.trait == com.mygdx.kidsmanager.domain.BabysitterTrait.MARATHON_RUNNER) {
            babysitterActor.setSpeedMultiplier(1.75f);
        }

        stage.addActor(babysitterActor);

        // Click on empty floor to move the babysitter
        stage.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Only move if the click didn't hit a kid or UI element
                if (event.getTarget() == stage.getRoot()) {
                    if (actionPopup != null) { actionPopup.remove(); actionPopup = null; }
                    // Stats popup stays open - must use X button to close
                    float clampedY = Math.min(y, FLOOR_MAX_Y);
                    babysitterActor.moveTo(x, clampedY);
                }
            }
        });
    }

    private void loadActionIcons() {
        actionIcons = new java.util.HashMap<>();
        actionIcons.put("Feed",        new Texture(Gdx.files.internal("buttons/foodBtnUp.png")));
        actionIcons.put("Bathe",       new Texture(Gdx.files.internal("buttons/bathBtnUp.png")));
        actionIcons.put("Sleep",       new Texture(Gdx.files.internal("buttons/napBtnUp.png")));
        actionIcons.put("Spank",       new Texture(Gdx.files.internal("buttons/slapBtnUp.png")));
        actionIcons.put("Play",        new Texture(Gdx.files.internal("buttons/playBtnUp.png")));
        actionIcons.put("Socialize",   new Texture(Gdx.files.internal("buttons/socializeBtnUp.png")));
        actionIcons.put("Exercise",    new Texture(Gdx.files.internal("buttons/exerciseBtnUp.png")));
        actionIcons.put("Study",       new Texture(Gdx.files.internal("buttons/studyBtnUp.png")));
        actionIcons.put("Music",       new Texture(Gdx.files.internal("buttons/musicBtnUp.png")));
        actionIcons.put("Videogame",   new Texture(Gdx.files.internal("buttons/videogameBtnUp.png")));
        actionIcons.put("Doctor",      new Texture(Gdx.files.internal("buttons/medicBtnUp.png")));
        actionIcons.put("Psychiatrist",new Texture(Gdx.files.internal("buttons/psychyatristBtn.png")));
    }

    private static Texture makeColorTexture(float r, float g, float b, float a) {
        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(r, g, b, a);
        p.fill();
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    private void buildHud() {
        hudTable = new Table();
        hudTable.setFillParent(true);
        hudTable.bottom().left().pad(10);

        Label.LabelStyle labelStyle = new Label.LabelStyle(fonts.font12, Color.WHITE);

        dateLabel        = new Label("01/01/2000",  labelStyle);
        balanceLabel     = new Label("$0",          labelStyle);
        kidsBalanceLabel = new Label("Kids: $8000", labelStyle);
        dateLabel.setColor(1f, 1f, 0f, 1f);
        balanceLabel.setColor(1f, 1f, 0f, 1f);
        kidsBalanceLabel.setColor(1f, 1f, 0f, 1f);

        // Border
        Table border = new Table();
        border.setBackground(new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(61/255f, 166/255f, 255/255f, 1f))));
        border.pad(2);

        // Body
        Table hudBar = new Table();
        hudBar.setBackground(new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(90/255f, 124/255f, 255/255f, 1f))));
        hudBar.pad(8, 14, 8, 14);

        hudBar.add(dateLabel).padRight(16).minWidth(160);
        hudBar.add(balanceLabel).padRight(16).minWidth(100);
        hudBar.add(kidsBalanceLabel).padRight(16).minWidth(160);

        // Hire button
        TextButton.TextButtonStyle hireStyle = new TextButton.TextButtonStyle();
        hireStyle.font      = fonts.font10;
        hireStyle.fontColor = new Color(1f, 1f, 0f, 1f);
        hireStyle.up   = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(45/255f, 100/255f, 220/255f, 1f)));
        hireStyle.down = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(20/255f,  60/255f, 160/255f, 1f)));

        TextButton hireBtn = new TextButton("Hire", hireStyle);
        hireBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showHireDialog();
            }
        });
        hudBar.add(hireBtn).padRight(12).width(60).height(32);

        // Speed buttons
        TextButton.TextButtonStyle speedStyle = new TextButton.TextButtonStyle();
        speedStyle.font      = fonts.font7;
        speedStyle.fontColor = new Color(1f, 1f, 0f, 1f);
        speedStyle.up   = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(45/255f, 100/255f, 220/255f, 1f)));
        speedStyle.down = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(20/255f,  60/255f, 160/255f, 1f)));

        for (int i = 0; i < SPEED_OPTIONS.length; i++) {
            final float speed = SPEED_OPTIONS[i];
            TextButton speedBtn = new TextButton(SPEED_LABELS[i], speedStyle);
            speedBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    speedMultiplier = speed;
                }
            });
            hudBar.add(speedBtn).padRight(4).width(34).height(24);
        }

        border.add(hudBar);
        hudTable.add(border);
        stage.addActor(hudTable);
    }

    private Kid spawnBaby() {
        Random random = new Random();
        float x = FLOOR_MIN_X + random.nextFloat() * (FLOOR_MAX_X - FLOOR_MIN_X);
        float y = FLOOR_MIN_Y + random.nextFloat() * (FLOOR_MAX_Y - FLOOR_MIN_Y);

        Kid newKid = new Kid(x, y);
        kids.add(newKid);

        if (selectedKid == null) {
            selectedKid = newKid;
            newKid.selected = true;
        }

        // Left click: select + action popup
        newKid.addListener(new ClickListener(com.badlogic.gdx.Input.Buttons.LEFT) {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null)
                    selectedKid.selected = false;

                selectedKid = (Kid) event.getListenerActor();
                selectedKid.selected = true;
                showActionPopup(selectedKid);
            }
        });
        // Right click: stats popup
        newKid.addListener(new ClickListener(com.badlogic.gdx.Input.Buttons.RIGHT) {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null)
                    selectedKid.selected = false;

                selectedKid = (Kid) event.getListenerActor();
                selectedKid.selected = true;
                showStatsPopup(selectedKid);
            }
        });

        stage.addActor(newKid);
        setupNecessityActions(newKid);
        newKid.addIconsToStage(stage);
        return newKid;
    }

    private void setupNecessityActions(Kid kid) {
        kid.foodIcon.setOnClick(() -> sendBabysitterToAction(kid, "Feed",  "Feed",  KidsActions.getModifiedFeedTime(),  () -> KidsActions.feed(kid)));
        kid.bathIcon.setOnClick(() -> sendBabysitterToAction(kid, "Bathe", "Bathe", KidsActions.batheTime, () -> KidsActions.bathe(kid)));
        kid.sleepIcon.setOnClick(() -> sendBabysitterToAction(kid, "Sleep","Sleep", KidsActions.getModifiedSleepTime(), () -> KidsActions.putToSleep(kid)));
        kid.spankIcon.setOnClick(() -> sendBabysitterToAction(kid, "Spank","Spank", KidsActions.spankTime, () -> KidsActions.spank(kid)));
    }

    /** Sends the babysitter to walk to a kid, then perform an action on arrival. */
    private void sendBabysitterToAction(Kid kid, String actionName, String iconKey, float actionTime, ActionOnKid action) {
        System.out.println("[ACTION] " + actionName + " clicked for " + kid.name);
        float kidCenterX = kid.getX() + kid.getWidth() / 2;
        float kidCenterY = kid.getY() + kid.getHeight() / 2;
        Texture icon = actionIcons.get(iconKey);
        babysitterActor.moveToAndDo(kidCenterX, kidCenterY, () -> {
            if (actionTime <= 0f) {
                // Instant action — no indicator, execute immediately
                String error = action.perform();
                if (error != null) System.out.println("[ACTION] Failed: " + error);
            } else if (icon != null) {
                kid.showActionIndicator(icon, stage, actionTime, () -> {
                    String error = action.perform();
                    if (error != null) System.out.println("[ACTION] Failed: " + error);
                });
            } else {
                String error = action.perform();
                if (error != null) System.out.println("[ACTION] Failed: " + error);
            }
        });
    }

    @FunctionalInterface
    private interface ActionOnKid {
        String perform();
    }

    /**
     * Builds a reusable styled panel.
     * Returns Table[]{outer, content}: add outer to stage; add rows/widgets to content.
     */
    private Table[] buildPanel(String title, Runnable onClose) {
        Color border = new Color( 61/255f, 166/255f, 255/255f, 1f);  // #3da6ff bright blue
        Color bg     = new Color( 90/255f, 124/255f, 255/255f, 1f);  // #5a7cff medium blue
        Color titleC = Color.WHITE;

        Table outer = new Table();
        outer.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(border.r, border.g, border.b, border.a))));
        outer.pad(2);

        Table inner = new Table();
        inner.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(bg.r, bg.g, bg.b, bg.a))));

        // Title bar — slightly lighter than body
        Table titleRow = new Table();
        titleRow.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(45/255f, 100/255f, 220/255f, 1f))));
        titleRow.pad(6, 12, 6, 10);
        titleRow.add(new Label(title, new Label.LabelStyle(fonts.font12, titleC))).expandX().left();
        if (onClose != null) {
            Label closeX = new Label("[X]", new Label.LabelStyle(fonts.font12, Color.WHITE));
            closeX.addListener(new ClickListener() {
                @Override public void clicked(InputEvent e, float x, float y) { onClose.run(); }
            });
            titleRow.add(closeX).right().padLeft(14);
        }
        inner.add(titleRow).fillX().row();

        // Separator
        Table sep = new Table();
        sep.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.30f, 0.30f, 0.30f, 1f))));
        inner.add(sep).fillX().height(1).row();

        // Content area
        Table content = new Table();
        content.defaults().left();
        content.pad(10, 14, 10, 14);
        inner.add(content).fill().row();

        outer.add(inner).fill();
        return new Table[]{outer, content};
    }

    private void showActionPopup(Kid kid) {
        if (actionPopup != null) actionPopup.remove();

        Table[] panel = buildPanel(kid.name, () -> { actionPopup.remove(); actionPopup = null; });
        Table content = panel[1];
        content.pad(4);

        // Grid layout matching the reference image (3 columns)
        // Row 1: Bathe, Feed, Sleep
        addImageAction(content, kid, "bathBtnUp.png",   "bathBtnDown.png",   "Bathe", KidsActions.batheTime, () -> KidsActions.bathe(kid));
        float feedTime = KidsActions.getModifiedFeedTime();
        boolean instantFeed = player.trait == BabysitterTrait.PROFESSIONAL_CHEF;
        if (instantFeed) {
            addConfirmAction(content, kid, "foodBtnUp.png", "Feed", feedTime, () -> KidsActions.feed(kid));
        } else {
            addImageAction(content, kid, "foodBtnUp.png", "foodBtnDown.png", "Feed", feedTime, () -> KidsActions.feed(kid));
        }
        addImageAction(content, kid, "napBtnUp.png",    "napBtnDown.png",    "Sleep", KidsActions.getModifiedSleepTime(), () -> KidsActions.putToSleep(kid));
        content.row();

        // Row 2: Play, Socialize, Exercise
        addImageAction(content, kid, "playBtnUp.png",      "playBtnDown.png",      "Play",      KidsActions.playTime,      () -> KidsActions.playWith(kid));
        addImageAction(content, kid, "socializeBtnUp.png", "socializeBtnDown.png", "Socialize", KidsActions.socializeTime, () -> KidsActions.socialize(kid));
        addImageAction(content, kid, "exerciseBtnUp.png",  "exerciseBtnDown.png",  "Exercise",  KidsActions.getModifiedExerciseTime(),  () -> KidsActions.exercise(kid));
        content.row();

        // Row 3: Study, Music, Videogame
        addImageAction(content, kid, "studyBtnUp.png",     "studyBtnDown.png",     "Study",     KidsActions.studyTime,     () -> KidsActions.study(kid));
        addImageAction(content, kid, "musicBtnUp.png",     "musicBtnDown.png",     "Music",     KidsActions.musicTime,     () -> KidsActions.playMusic(kid));
        addImageAction(content, kid, "videogameBtnUp.png", "videogameBtnDown.png", "Videogame", KidsActions.videogameTime, () -> KidsActions.playVideogame(kid));
        content.row();

        // Row 4: Spank, Doctor, Psychiatrist (locked unless LICENSED_THERAPIST)
        addImageAction(content, kid, "slapBtnUp.png",      "slapBtnDown.png",      "Spank",        KidsActions.spankTime,        () -> KidsActions.spank(kid));
        addImageAction(content, kid, "medicBtnUp.png",     "medicBtnDown.png",     "Doctor",       KidsActions.doctorTime,       () -> KidsActions.doctor(kid));
        boolean psychiatristUnlocked = player.trait == BabysitterTrait.LICENSED_THERAPIST;
        if (psychiatristUnlocked) {
            addImageAction(content, kid, "psychyatristBtn.png", "psychyatristBtn.png", "Psychiatrist", KidsActions.psychiatristTime, () -> KidsActions.psychiatrist(kid));
        } else {
            addLockedAction(content, "psychyatristBtn.png", "Psychiatrist\n(needs trait)");
        }

        actionPopup = panel[0];
        actionPopup.pack();
        float px = Math.min(kid.getX() + kid.getWidth() + 10, WORLD_WIDTH - actionPopup.getWidth());
        float py = Math.min(kid.getY(), WORLD_HEIGHT - actionPopup.getHeight());
        actionPopup.setPosition(Math.max(0, px), Math.max(0, py));
        stage.addActor(actionPopup);
    }

    private void addImageAction(Table content, Kid kid, String upImagePath, String downImagePath, String actionName, float actionTime, ActionOnKid action) {
        Texture upTexture = new Texture(Gdx.files.internal("buttons/" + upImagePath));
        Texture downTexture = new Texture(Gdx.files.internal("buttons/" + downImagePath));

        ImageButton.ImageButtonStyle btnStyle = new ImageButton.ImageButtonStyle();
        btnStyle.imageUp = new TextureRegionDrawable(new TextureRegion(upTexture));
        btnStyle.imageDown = new TextureRegionDrawable(new TextureRegion(downTexture));

        ImageButton btn = new ImageButton(btnStyle);
        btn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                sendBabysitterToAction(kid, actionName, actionName, actionTime, action);
                actionPopup.remove();
                actionPopup = null;
            }
        });
        content.add(btn).size(48, 48).pad(2);
    }

    private void addConfirmAction(Table content, Kid kid, String imagePath, String actionName, float actionTime, ActionOnKid action) {
        Texture tex = new Texture(Gdx.files.internal("buttons/" + imagePath));
        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
        style.imageUp   = new TextureRegionDrawable(new TextureRegion(tex));
        style.imageDown = new TextureRegionDrawable(new TextureRegion(tex));
        ImageButton btn = new ImageButton(style);
        btn.setColor(0.3f, 1f, 0.3f, 1f); // green tint = instant/confirm
        btn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                sendBabysitterToAction(kid, actionName, actionName, actionTime, action);
                actionPopup.remove();
                actionPopup = null;
            }
        });
        content.add(btn).size(48, 48).pad(2);
    }

    private void addLockedAction(Table content, String imagePath, String tooltip) {
        Texture tex = new Texture(Gdx.files.internal("buttons/" + imagePath));
        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
        style.imageUp = new TextureRegionDrawable(new TextureRegion(tex));
        ImageButton btn = new ImageButton(style);
        btn.setColor(0.35f, 0.35f, 0.35f, 1f); // dark grey tint = locked
        btn.setDisabled(true);
        content.add(btn).size(48, 48).pad(2);
    }

    private void showStatsPopup(Kid kid) {
        if (statsPopup != null) statsPopup.remove();
        if (actionPopup != null) { actionPopup.remove(); actionPopup = null; }

        statsKid = kid;
        statValueLabels.clear();
        statKeyLabels.clear();

        Label.LabelStyle plain = new Label.LabelStyle(fonts.font12, Color.WHITE);

        Table[] panel = buildPanel(kid.name, () -> { statsPopup.remove(); statsPopup = null; statsKid = null; });
        Table content = panel[1];
        content.defaults().padBottom(5);

        // Two columns: left 6 stats | right 6 stats
        String[][] left = {
            {"Age",        kid.age + " yrs " + kid.monthAge + " mo"},
            {"Health",     kid.health + ""},
            {"Hunger",     kid.hunger + ""},
            {"Hygiene",    kid.higiene + ""},
            {"Energy",     kid.energy + ""},
            {"Happiness",  kid.happiness + ""},
        };
        boolean helicopterParent = player.trait == BabysitterTrait.HELICOPTER_PARENT;
        String[][] right = {
            {"Submission",   kid.submission + ""},
            {"Social",       kid.social + ""},
            {"Mental Health", helicopterParent ? kid.mentalHealth + "" : "??"},
            {"Fitness",       helicopterParent ? kid.fitness      + "" : "??"},
            {"Intelligence",  helicopterParent ? kid.intelligence + "" : "??"},
            {"Creativity",    helicopterParent ? kid.creativity   + "" : "??"},
        };

        for (int i = 0; i < left.length; i++) {
            Label lk = new Label(left[i][0] + ": ", plain);
            lk.setColor(1f, 1f, 1f, 1f);
            statKeyLabels.put(left[i][0], lk);
            content.add(lk).left().padRight(8).minWidth(120);

            Label lv = new Label(left[i][1], plain);
            lv.setColor(1f, 1f, 0f, 1f);
            statValueLabels.put(left[i][0], lv);
            content.add(lv).left().minWidth(55).padRight(28);

            Label rk = new Label(right[i][0] + ": ", plain);
            rk.setColor(1f, 1f, 1f, 1f);
            statKeyLabels.put(right[i][0], rk);
            content.add(rk).left().padRight(8).minWidth(160);

            Label rv = new Label(right[i][1], plain);
            rv.setColor(1f, 1f, 0f, 1f);
            statValueLabels.put(right[i][0], rv);
            content.add(rv).left().minWidth(40);

            content.row();
        }

        statsPopup = panel[0];
        statsPopup.pack();
        statsPopup.setPosition(WORLD_WIDTH - statsPopup.getWidth() - 10, 10);
        stage.addActor(statsPopup);
    }

    private void updateStatsPanel() {
        statValueLabels.get("Age").setText(statsKid.age + " yrs " + statsKid.monthAge + " mo");
        statValueLabels.get("Health").setText(statsKid.health + "");
        statValueLabels.get("Hunger").setText(statsKid.hunger + "");
        statValueLabels.get("Hygiene").setText(statsKid.higiene + "");
        statValueLabels.get("Energy").setText(statsKid.energy + "");
        statValueLabels.get("Happiness").setText(statsKid.happiness + "");
        statValueLabels.get("Submission").setText(statsKid.submission + "");
        statValueLabels.get("Social").setText(statsKid.social + "");
        boolean heli = player.trait == BabysitterTrait.HELICOPTER_PARENT;
        statValueLabels.get("Mental Health").setText(heli ? statsKid.mentalHealth + "" : "??");
        statValueLabels.get("Fitness").setText(      heli ? statsKid.fitness      + "" : "??");
        statValueLabels.get("Intelligence").setText( heli ? statsKid.intelligence + "" : "??");
        statValueLabels.get("Creativity").setText(   heli ? statsKid.creativity   + "" : "??");

        setStatColor("Hunger",     statsKid.hunger  < HUNGER_DANGER);
        setStatColor("Hygiene",    statsKid.higiene  < 20);
        setStatColor("Energy",     statsKid.energy   < 30);
        setStatColor("Submission", statsKid.submission < 30);
    }

    private void setStatColor(String key, boolean danger) {
        Label keyLabel = statKeyLabels.get(key);
        Label valLabel = statValueLabels.get(key);
        if (keyLabel != null) keyLabel.setColor(danger ? 1f : 1f, danger ? 0f : 1f, danger ? 0f : 1f, 1f); // red or white
        if (valLabel != null) valLabel.setColor(danger ? 1f : 1f, danger ? 0f : 1f, danger ? 0f : 0f, 1f); // red or yellow
    }

    // Available babysitters for hire
    private static final Babysitter[] AVAILABLE_BABYSITTERS = {
        new Babysitter("Colley Marley", 20, 8, 2000, 2),
        new Babysitter("Anitta Chemical Romance", 20, 8, 2000, 80),
        new Babysitter("Charles Paulman", 20, 8, 2000, 80),
        new Babysitter("Carlita Karen", 20, 8, 2000, 80),
        new Babysitter("Lolita", 20, 8, 2000, 80),
        new Babysitter("Captain Bronson", 20, 8, 2000, 80),
        new Babysitter("Coach Carter", 20, 8, 2000, 80),
        new Babysitter("Grandma", 20, 8, 2000, 80),
        new Babysitter("Chucruts", 20, 8, 2000, 80)
    };

    private void showHireDialog() {
        if (hirePopup != null) hirePopup.remove();

        Table[] panel = buildPanel("Hire Babysitter", () -> { hirePopup.remove(); hirePopup = null; });
        Table content = panel[1];
        content.defaults().pad(8);

        Label.LabelStyle plain = new Label.LabelStyle(fonts.font10, Color.WHITE);
        Label.LabelStyle yellow = new Label.LabelStyle(fonts.font10, new Color(1f, 1f, 0f, 1f));

        // Grid: 3 columns of babysitters
        for (int i = 0; i < AVAILABLE_BABYSITTERS.length; i++) {
            Babysitter bs = AVAILABLE_BABYSITTERS[i];
            Table card = new Table();
            card.setBackground(new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(0.25f, 0.25f, 0.35f, 1f))));
            card.pad(10);

            card.add(new Label(bs.name, plain)).colspan(2).left().padBottom(6).row();
            card.add(new Label("Salary: ", plain)).left().padRight(4);
            card.add(new Label("$" + bs.salary, yellow)).left().expandX().row();
            card.add(new Label("Efficiency: ", plain)).left().padRight(4);
            card.add(new Label("" + bs.efficiency, yellow)).left().expandX().row();

            TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
            btnStyle.font = fonts.font10;
            btnStyle.fontColor = bs.hired ? Color.GRAY : Color.WHITE;
            btnStyle.up = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(0.2f, 0.4f, 0.8f, 1f)));
            btnStyle.down = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(0.15f, 0.3f, 0.6f, 1f)));

            TextButton hireBtn = new TextButton(bs.hired ? "Hired" : "Hire", btnStyle);
            if (!bs.hired) {
                hireBtn.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        hireBabysitter(bs);
                    }
                });
            }
            card.add(hireBtn).colspan(2).fillX().height(30).padTop(8).row();

            content.add(card).width(240).height(140).pad(6);
            if ((i + 1) % 3 == 0) content.row();
        }

        hirePopup = panel[0];
        hirePopup.pack();
        hirePopup.setPosition((WORLD_WIDTH - hirePopup.getWidth()) / 2, (WORLD_HEIGHT - hirePopup.getHeight()) / 2);
        stage.addActor(hirePopup);
    }

    private void hireBabysitter(Babysitter babysitter) {
        if (babysitter.hired) return;
        babysitter.hired = true;
        hires.add(babysitter);

        // Spawn the babysitter actor in the nursery
        Random random = new Random();
        float x = FLOOR_MIN_X + random.nextFloat() * (FLOOR_MAX_X - FLOOR_MIN_X);
        float y = FLOOR_MIN_Y + random.nextFloat() * (FLOOR_MAX_Y - FLOOR_MIN_Y);

        babysitter.actor = new BabysitterActor(x, y);
        babysitter.actor.setObstacles(kids);
        babysitter.actor.setAutonomous(true);
        babysitter.actor.setColor(randomTintColor(random));
        stage.addActor(babysitter.actor);

        // Refresh dialog to show "Hired" state
        showHireDialog();

        System.out.println("[HIRE] Hired " + babysitter.name);
    }

    @Override
    public void render(float delta) {
        audioManager.update(delta);

        if (!isPaused) {
            elapsedTime += delta * speedMultiplier;
            if (elapsedTime >= 1) {
                currentDate = currentDate.plusDays(1);
                elapsedTime = 0;
                updateDay();
                updateMonth();
            }

            // Baby spawn timer (affected by game speed) - max 10 babies
            babySpawnTimer += delta * speedMultiplier;
            if (babySpawnTimer >= nextBabySpawnTime && kids.size() < 10) {
                babySpawnTimer = 0;
                nextBabySpawnTime = getRandomSpawnInterval();
                Kid newBaby = spawnBaby();
                dialogs.showNewBabyDialog(stage, newBaby.name);
            }

            // Hired babysitter AI: check every 2 seconds if kids need help
            babysitterAITimer += delta * speedMultiplier;
            if (babysitterAITimer >= BABYSITTER_AI_INTERVAL) {
                babysitterAITimer = 0;
                makeHiresTakeCareOfKids();
            }
        }

        // Update HUD
        dateLabel.setText(currentDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        balanceLabel.setText("$" + (int) player.balance);
        kidsBalanceLabel.setText("Kids: $" + (int) player.kidsBalance);

        // Check win condition: $750k retirement fund
        if (player.balance >= 750000 && !isPaused) {
            isPaused = true;
            Game game = (Game) Gdx.app.getApplicationListener();
            dialogs.showWinDialog(stage, () -> game.setScreen(new MainMenuScreen(game)));
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(background, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
        batch.end();

        if (statsPopup != null && statsKid != null) updateStatsPanel();

        stage.act(delta);

        // Y-sort: babysitter and kids — lower Y = closer to camera = drawn on top
        stage.getRoot().getChildren().sort((a, b) -> {
            boolean aWorld = (a instanceof Kid || a instanceof BabysitterActor);
            boolean bWorld = (b instanceof Kid || b instanceof BabysitterActor);
            if (aWorld && bWorld) return Float.compare(b.getY(), a.getY());
            return 0;
        });

        stage.draw();
    }

    private void updateMonth() {
        if (currentDate.getDayOfMonth() == 1) {
            for (Kid kid : kids) {
                kid.monthAge++;
                if (kid.monthAge == 12) {
                    kid.monthAge = 0;
                    kid.age++;
                }
                if (kid.age != 0 && kid.age % GROWTH_PERIOD == 0 && kid.monthAge == 0) {
                    kid.grownTexture();
                }
            }

            for (Babysitter hire : hires) {
                player.kidsBalance -= hire.salary;
            }

            player.kidsBalance += player.kidsSalary;
            player.balance += player.salary;

            // Apply CREATIVE_ACCOUNTANT trait: steal $1k from kids budget to personal savings
            if (player.trait == com.mygdx.kidsmanager.domain.BabysitterTrait.CREATIVE_ACCOUNTANT) {
                float stolen = Math.min(1000f, player.kidsBalance); // Can't steal more than available
                player.kidsBalance -= stolen;
                player.balance += stolen;
            }
        }
    }

    private float getRandomSpawnInterval() {
        Random random = new Random();
        return MIN_SPAWN_INTERVAL + random.nextFloat() * (MAX_SPAWN_INTERVAL - MIN_SPAWN_INTERVAL);
    }

    private void updateDay() {
        // No longer spawn babies monthly - only via timer

        for (Babysitter hire : hires) {
            hire.resetStamina();
        }
        for (Kid kid : kids) {
            kid.passDay();

            // Apply SOCIAL_BUTTERFLY trait: +2 social per day
            if (!kid.dead && player.trait == com.mygdx.kidsmanager.domain.BabysitterTrait.SOCIAL_BUTTERFLY) {
                kid.social = Math.min(100, kid.social + 2);
            }

            checkOnlyChildDead(kid);
        }

        if (areAllKidsDead()) {
            dialogs.showEveryKidDiedDialog(stage,
                    () -> ((Game) Gdx.app.getApplicationListener()).setScreen(new GameOverScreen()));
        }
    }

    private Color randomTintColor(Random rng) {
        float hue = rng.nextFloat();
        float s = 0.5f, v = 1.0f;
        int h = (int)(hue * 6);
        float f = hue * 6 - h;
        float p = v * (1 - s);
        float q = v * (1 - f * s);
        float t = v * (1 - (1 - f) * s);
        float r, g, b;
        switch (h % 6) {
            case 0:  r=v; g=t; b=p; break;
            case 1:  r=q; g=v; b=p; break;
            case 2:  r=p; g=v; b=t; break;
            case 3:  r=p; g=q; b=v; break;
            case 4:  r=t; g=p; b=v; break;
            default: r=v; g=p; b=q; break;
        }
        return new Color(r, g, b, 1f);
    }

    private void makeHiresTakeCareOfKids() {
        for (Babysitter hire : hires) {
            if (hire.actor == null) continue;

            if (hire.actor.isMoving() || hire.actor.isPerformingAction()) continue;

            // Find most urgent kid that is neither being helped nor already claimed
            Kid targetKid = null;
            int maxUrgency = 0;

            for (Kid kid : kids) {
                if (kid.dead || kid.isBeingHelped() || kid.claimedBy != null) continue;

                int urgency = 0;
                if (kid.hunger < 60) urgency += 3;
                if (kid.energy < 50) urgency += 2;
                if (kid.higiene < 50) urgency += 2;

                if (urgency > maxUrgency) {
                    maxUrgency = urgency;
                    targetKid = kid;
                }
            }

            if (targetKid == null) continue;

            // Claim the kid immediately so no other babysitter picks the same target
            targetKid.claimedBy = hire;

            Kid kid = targetKid;
            float kidCenterX = kid.getX() + kid.getWidth() / 2;
            float kidCenterY = kid.getY() + kid.getHeight() / 2;

            hire.actor.moveToAndDo(kidCenterX, kidCenterY, () -> {
                // Release claim — we're here now
                kid.claimedBy = null;

                if (kid.isBeingHelped()) return;

                if (kid.hunger < 60) {
                    hire.actor.setPerformingAction(true);
                    kid.showActionIndicator(actionIcons.get("Feed"), stage, KidsActions.getModifiedFeedTime(), () -> {
                        kid.hunger = Math.min(100, kid.hunger + 40);
                        hire.actor.setPerformingAction(false);
                    });
                } else if (kid.energy < 50) {
                    hire.actor.setPerformingAction(true);
                    kid.showActionIndicator(actionIcons.get("Sleep"), stage, KidsActions.getModifiedSleepTime(), () -> {
                        kid.energy = 100;
                        hire.actor.setPerformingAction(false);
                    });
                } else if (kid.higiene < 50) {
                    hire.actor.setPerformingAction(true);
                    kid.showActionIndicator(actionIcons.get("Bathe"), stage, KidsActions.batheTime, () -> {
                        kid.higiene = 100;
                        hire.actor.setPerformingAction(false);
                    });
                }
            });
        }
    }

    private boolean areAllKidsDead() {
        if (kids.size() <= 1) return false;
        for (Kid kid : kids) {
            if (!kid.dead) return false;
        }
        return true;
    }

    private void checkOnlyChildDead(Kid kid) {
        if (kids.size() == 1 && kid.dead) {
            dialogs.showOnlyChildDeadDialog(stage,
                    () -> ((Game) Gdx.app.getApplicationListener()).setScreen(new GameOverScreen()));
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        isPaused = true;
        // First: choose trait, then spawn baby and show init dialog
        Gdx.app.postRunnable(() -> {
            dialogs.showTraitSelectionDialog(stage, (trait) -> {
                selectedTrait = trait;
                player.trait = trait;
                Kid genKid = spawnBaby();
                String kidName = genKid.name;
                dialogs.showInitDialog(stage, kidName);
            });
        });
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        stage.getViewport().update(width, height, true);
        camera.position.set(camera.viewportWidth / 2, camera.viewportHeight / 2, 0);
        camera.update();
    }

    public void setPaused(boolean paused) {
        this.isPaused = paused;
    }

    @Override
    public void onDialogShown() {
        setPaused(true);
    }

    @Override
    public void onDialogHidden() {
        setPaused(false);
    }

    @Override
    public void dispose() {
        audioManager.dispose();
        stage.dispose();
        batch.dispose();
        background.dispose();
    }
}
