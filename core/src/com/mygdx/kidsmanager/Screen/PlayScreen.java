package com.mygdx.kidsmanager.Screen;

import com.mygdx.kidsmanager.GameLog;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.DragListener;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import com.mygdx.kidsmanager.KidsManagerGame;
import com.mygdx.kidsmanager.action.KidsActions;
import com.mygdx.kidsmanager.service.SoftwareCursor;
import com.mygdx.kidsmanager.domain.*;
import com.mygdx.kidsmanager.service.ElonEvents;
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

    // Nursery floor bounds (where kids/babysitters can spawn/walk)
    // Measured from nursery_bg.png: baseboard ~35% from top (y≈468),
    // HUD bar ~45px from bottom. Kid sprite is 67.5x85.5.
    private static final float FLOOR_MIN_X = 30;
    private static final float FLOOR_MAX_X = WORLD_WIDTH - 80;   // 1200 — room for kid sprite near right furniture
    private static final float FLOOR_MIN_Y = 55;                 // above HUD bar (~45px)
    private static final float FLOOR_MAX_Y = 400;                // kid feet on floor, head (~485) near baseboard

    // 15 fixed spawn positions (5 columns x 3 rows), well-spaced within the floor area
    private static final float[][] SPAWN_POSITIONS = {
        // Row 1 (back, y=340)
        {120, 340}, {360, 340}, {600, 340}, {840, 340}, {1080, 340},
        // Row 2 (middle, y=210)
        {180, 210}, {420, 210}, {660, 210}, {900, 210}, {1120, 210},
        // Row 3 (front, y=90)
        {100, 90},  {340, 90},  {580, 90},  {820, 90},  {1060, 90},
    };
    private final boolean[] spawnSlotUsed = new boolean[SPAWN_POSITIONS.length];

    public static final List<String> runLog = new ArrayList<>();
    public static ImageButton selectedHireBtn;
    public static final List<Babysitter> hires = new ArrayList<>();
    public static float speedMultiplier = 1;
    public static Kid selectedKid;
    public static Babysitter selectedHire;
    public static Player player;
    public static int hiringCostPenalty = 0; // increases when babysitters are fired for non-payment
    public static int lastDaysPassed = 0; // snapshot for game-over screen
    public static final java.util.Set<Kid> performanceAssessedKids = new java.util.HashSet<>();

    private final Batch batch;
    private final Stage stage;
    private final Texture background;
    private Camera camera;
    private Viewport viewport;
    private SoftwareCursor softwareCursor;
    private SpriteBatch popupBatch;
    private FrameBuffer popupFbo;
    private float popupAlpha = 1f;

    private final Fonts fonts;
    private static final int TOTAL_DAYS = 10_000;
    private int daysPassed = 0;

    private Label dayLabel;
    private Label progressLabel;
    private Label kidsBalanceLabel;
    private Table kidsBudgetTooltip;
    private Label tooltipIncomeLabel;
    private Label tooltipOutcomeLabel;
    private Table commandBar;
    private Label fulfillmentLabel;
    private Label nextEventLabel;   // INSIDE_INFO: shows the upcoming Elon event title
    private com.badlogic.gdx.scenes.scene2d.ui.Container<Table> fulfillmentFillContainer;
    private Table fulfillmentFill;
    private static final float FULFILLMENT_BAR_WIDTH = 140f;
    private static final float FULFILLMENT_BAR_HEIGHT = 10f;
    private final List<TextButton> speedButtons = new ArrayList<>();
    private TextureRegionDrawable speedBgNormal;
    private TextureRegionDrawable speedBgActive;

    // Speed buttons
    private static final float[] SPEED_OPTIONS = {0, 1, 2, 4};
    private static final String[] SPEED_LABELS = {"0x", "1x", "2x", "4x"};

    public static List<Kid> kids;
    private BabysitterActor babysitterActor;
    private Table actionPopup;
    private Table statsPopup;
    private ImageButton currentSpankBtn;
    private Table hirePopup;
    private boolean hireDialogWasRunning = false;
    private Kid statsKid;
    private final java.util.Map<String, Label> statValueLabels = new java.util.LinkedHashMap<>();
    private final java.util.Map<String, Label> statKeyLabels   = new java.util.LinkedHashMap<>();
    private final java.util.Map<String, ProgressBarWidget> statBars = new java.util.LinkedHashMap<>();
    private static final int HUNGER_DANGER = 20; // Danger when hunger is LOW (near 0)

    // Action icon textures (loaded once, reused for ActionIndicator)
    private java.util.Map<String, com.badlogic.gdx.graphics.Texture> actionIcons;

    // Action queue: per-kid queue of actions the player has lined up
    private static class QueuedAction {
        final Kid kid;
        final String actionName;
        final float actionTime;
        final ActionOnKid action;
        final boolean repeat;
        QueuedAction(Kid kid, String actionName, float actionTime, ActionOnKid action, boolean repeat) {
            this.kid = kid; this.actionName = actionName; this.actionTime = actionTime; this.action = action; this.repeat = repeat;
        }
        QueuedAction(Kid kid, String actionName, float actionTime, ActionOnKid action) {
            this(kid, actionName, actionTime, action, false);
        }
    }
    private final java.util.LinkedList<QueuedAction> actionQueue = new java.util.LinkedList<>();
    private final java.util.Map<Kid, String> autoRepeatAction = new java.util.HashMap<>();
    private boolean babysitterBusy = false;
    private Table queueDisplay;       // visual queue row shown below action popup
    private Kid actionPopupKid;       // which kid the action popup is currently showing for
    private ImageButton socializeBtn; // tracked for live locked/unlocked tint
    private ImageButton videogameBtn;

    private float elapsedTime = 0;
    private LocalDate currentDate;

    // Baby spawn timer (2-3 minutes at 1x speed)
    private static final float MIN_SPAWN_INTERVAL = 120f; // 2 minutes at 1x speed
    private static final float MAX_SPAWN_INTERVAL = 180f; // 3 minutes at 1x speed
    private float nextBabySpawnTime;
    private float babySpawnTimer = 0;

    // Hired babysitter AI timer (check every 2 seconds)
    private float babysitterAITimer = 0;
    private static final float BABYSITTER_AI_INTERVAL = 1f;

    // Random event timer (real seconds, unaffected by game speed)
    private float eventTimer = 0f;
    private float nextEventTime;
    private static final float EVENT_MIN_INTERVAL = 60f;
    private static final float EVENT_MAX_INTERVAL = 120f;
    private List<GameEvent> eventPool;
    private int eventPoolIndex = 0;

    public static boolean isPaused = false;
    public static boolean shouldLoad = false;
    private boolean escMenuOpen = false;

    Dialogs dialogs;
    Skin skin;
    public static AudioManager audioManager;
    private List<com.mygdx.kidsmanager.domain.Upgrade> upgrades;

    public PlayScreen() {
        // Reset all static state so a new instance starts clean
        hires.clear();
        runLog.clear();
        performanceAssessedKids.clear();
        for (Babysitter bs : AVAILABLE_BABYSITTERS) bs.resetForNewRun();
        KidsActions.resetForNewRun();
        speedMultiplier = Gdx.app.getPreferences("KidsManagerSave").getFloat("settings.defaultSpeed", 1f);
        isPaused = false;
        selectedKid = null;
        selectedHire = null;
        hiringCostPenalty = 0;

        skin = new Skin(Gdx.files.internal("skin/uiskin.json"));
        batch = new SpriteBatch();
        popupBatch = new SpriteBatch();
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
        upgrades = Dialogs.buildUpgradeList();
        nextBabySpawnTime = getRandomSpawnInterval();
        eventPool = ElonEvents.buildPool();
        java.util.Collections.shuffle(eventPool);
        nextEventTime = EVENT_MIN_INTERVAL + new Random().nextFloat() * (EVENT_MAX_INTERVAL - EVENT_MIN_INTERVAL);
        background = new Texture(Gdx.files.internal("nursery_bg.png"));
        this.kids = new ArrayList<>();

        audioManager = new AudioManager();

        buildCommandBar();

        // Babysitter placeholder in the nursery
        babysitterActor = new BabysitterActor(WORLD_WIDTH / 2, WORLD_HEIGHT / 2);
        babysitterActor.setObstacles(kids);

        stage.addActor(babysitterActor);

        // Click on empty floor to move the babysitter
        stage.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Move unless the click landed on a kid or UI element
                Actor tgt = event.getTarget();
                boolean isFloor = tgt == stage.getRoot();
                if (isFloor) {
                    // Action popup and stats popup stay open — must use X button to close
                    float clampedX = Math.max(FLOOR_MIN_X, Math.min(x, FLOOR_MAX_X));
                    float clampedY = Math.max(FLOOR_MIN_Y, Math.min(y, FLOOR_MAX_Y));
                    if (babysitterBusy) {
                        // Babysitter is mid-dispatch — walk to floor first, then resume queue
                        // (an interrupted relocate is resumed, otherwise its ghost and kid would be stranded)
                        final RelocateTask interrupted = activeRelocate;
                        babysitterActor.moveToAndDo(clampedX, clampedY, () -> {
                            if (interrupted != null) interrupted.action.run();
                            else dispatchNextAction();
                        });
                    } else {
                        babysitterActor.moveTo(clampedX, clampedY);
                    }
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

    private void buildCommandBar() {
        commandBar = new Table();
        commandBar.setFillParent(true);
        commandBar.top().left().pad(10, 2, 10, 10);

        Label.LabelStyle labelStyle = new Label.LabelStyle(fonts.font10, Color.WHITE);

        dayLabel         = new Label("Day 0 / 10,000", labelStyle);
        progressLabel    = new Label("Retire at: $0 / $750k", labelStyle);
        kidsBalanceLabel = new Label("Budget: $8000",   labelStyle);
        dayLabel.setColor(1f, 1f, 0f, 1f);
        progressLabel.setColor(1f, 1f, 0f, 1f);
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

        hudBar.add(dayLabel).padRight(16).minWidth(140);
        hudBar.add(progressLabel).padRight(40).minWidth(170);
        hudBar.add(kidsBalanceLabel).padRight(8).minWidth(110);

        // Fulfillment bar — shows progress toward next trait unlock.
        Table fulfillmentCol = new Table();
        fulfillmentLabel = new Label("Fulfillment 0/8", labelStyle);
        fulfillmentLabel.setColor(1f, 1f, 0f, 1f);
        fulfillmentCol.add(fulfillmentLabel).left().row();

        Table barTrack = new Table();
        barTrack.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.12f, 0.14f, 0.25f, 1f))));

        fulfillmentFill = new Table();
        fulfillmentFill.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(1f, 0.85f, 0.2f, 1f))));

        fulfillmentFillContainer = new com.badlogic.gdx.scenes.scene2d.ui.Container<>(fulfillmentFill);
        fulfillmentFillContainer.align(com.badlogic.gdx.utils.Align.left);
        fulfillmentFillContainer.size(FULFILLMENT_BAR_WIDTH, FULFILLMENT_BAR_HEIGHT);
        fulfillmentFillContainer.fill(false, true);
        fulfillmentFill.setWidth(0f);

        Stack barStack = new Stack();
        barStack.add(barTrack);
        barStack.add(fulfillmentFillContainer);
        fulfillmentCol.add(barStack).width(FULFILLMENT_BAR_WIDTH).height(FULFILLMENT_BAR_HEIGHT).left();

        hudBar.add(fulfillmentCol).padRight(16);

        // INSIDE_INFO: shows the next Elon event title (and MARKET_MANIPULATION CD).
        nextEventLabel = new Label("", new Label.LabelStyle(fonts.font7, new Color(0.75f, 0.9f, 1f, 1f)));
        hudBar.add(nextEventLabel).padRight(16);

        hudBar.add().expandX(); // spacer — pushes buttons to the right

        // Budget tooltip (hidden by default, shown on hover)
        Label.LabelStyle greenTip = new Label.LabelStyle(fonts.font7, new Color(0.3f, 1f, 0.4f, 1f));
        Label.LabelStyle redTip   = new Label.LabelStyle(fonts.font7, new Color(1f, 0.35f, 0.35f, 1f));
        tooltipIncomeLabel  = new Label("Income   +$0/mo", greenTip);
        tooltipOutcomeLabel = new Label("Sitters  -$0/mo", redTip);

        kidsBudgetTooltip = new Table();
        kidsBudgetTooltip.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.08f, 0.08f, 0.15f, 0.92f))));
        kidsBudgetTooltip.pad(6, 10, 6, 10);
        kidsBudgetTooltip.add(tooltipIncomeLabel).left().row();
        kidsBudgetTooltip.add(tooltipOutcomeLabel).left();
                    kidsBudgetTooltip.setVisible(false);
                    stage.addActor(kidsBudgetTooltip);

                    kidsBalanceLabel.addListener(new InputListener() {
                        @Override public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                            if (pointer == -1) { // mouse hover, not drag
                    updateBudgetTooltip();
                    kidsBudgetTooltip.setVisible(true);
                }
            }
            @Override public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (pointer == -1) {
                    kidsBudgetTooltip.setVisible(false);
                }
            }
        });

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
        hudBar.add(hireBtn).padRight(4).width(60).height(32);

        TextButton shopBtn = new TextButton("Shop", hireStyle);
        shopBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialogs.showShopDialog(stage, upgrades);
            }
        });
        hudBar.add(shopBtn).padRight(4).width(60).height(32);

        TextButton statusBtn = new TextButton("Status", hireStyle);
        statusBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showStatusScreen();
            }
        });
        hudBar.add(statusBtn).padRight(12).width(70).height(32);

        // Speed buttons
        speedBgNormal = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(45/255f, 100/255f, 220/255f, 1f)));
        speedBgActive = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(255/255f, 210/255f, 0/255f, 1f)));
        TextureRegionDrawable speedBgDown = new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(20/255f, 60/255f, 160/255f, 1f)));

        for (int i = 0; i < SPEED_OPTIONS.length; i++) {
            final float speed = SPEED_OPTIONS[i];
            TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
            btnStyle.font      = fonts.font7;
            btnStyle.fontColor = new Color(1f, 1f, 0f, 1f);
            btnStyle.up        = speedBgNormal;
            btnStyle.down      = speedBgDown;
            TextButton speedBtn = new TextButton(SPEED_LABELS[i], btnStyle);
            speedBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    speedMultiplier = speed;
                }
            });
            speedButtons.add(speedBtn);
            hudBar.add(speedBtn).padRight(4).width(34).height(24);
        }

        border.add(hudBar).fillX().expandX();
        commandBar.add(border).fillX().expandX();
        stage.addActor(commandBar);
    }

    /** Monthly salary of a babysitter after discounts. */
    private static int salaryOf(Babysitter bs) {
        float pay = bs.salary;
        // Investor T1 — BULK_DISCOUNT: babysitter salaries are 25% lower.
        if (player.traitTree.has(Trait.BULK_DISCOUNT)) pay *= 0.75f;
        // Schemer T1 — FAKE_REFERENCES: babysitter salaries are 25% lower.
        if (player.traitTree.has(Trait.FAKE_REFERENCES)) pay *= 1f - player.traitTree.schemer(0.25f);
        return (int) pay;
    }

    /** Monthly kids budget income. Schemer T2 — OVERCHARGE_ELON: +20%. */
    private static float kidsBudgetIncome() {
        float bonus = player.traitTree.has(Trait.OVERCHARGE_ELON) ? player.traitTree.schemer(0.2f) : 0f;
        return player.kidsSalary * (1f + bonus);
    }

    private void updateBudgetTooltip() {
        int income = (int) kidsBudgetIncome();
        int outcome = 0;
        for (Babysitter bs : hires) outcome += salaryOf(bs);

        tooltipIncomeLabel.setText("Income   +$" + income + "/mo");
        tooltipOutcomeLabel.setText("Sitters  -$" + outcome + "/mo");
    }

    private Kid spawnBaby() {
        // Pick a free spawn slot; if all used, pick a random one
        List<Integer> free = new ArrayList<>();
        for (int i = 0; i < SPAWN_POSITIONS.length; i++) {
            if (!spawnSlotUsed[i]) free.add(i);
        }
        int slot;
        if (!free.isEmpty()) {
            slot = free.get(new Random().nextInt(free.size()));
            spawnSlotUsed[slot] = true;
        } else {
            slot = new Random().nextInt(SPAWN_POSITIONS.length);
        }
        float x = SPAWN_POSITIONS[slot][0];
        float y = SPAWN_POSITIONS[slot][1];
        Kid newKid = new Kid(x, y);
        newKid.spawnSlot = slot;
        // Warm Smile: new kids start with +20 happiness.
        if (player != null && player.traitTree != null && player.traitTree.has(Trait.WARM_SMILE)) {
            newKid.happiness = Math.min(100, newKid.happiness + 20);
        }
        kids.add(newKid);
        if (selectedKid == null) { selectedKid = newKid; newKid.selected = true; }
        addKidToStage(newKid);
        assignKidToBabysitter(newKid);
        return newKid;
    }

    /** Attaches listeners and adds a Kid actor to the stage (used for both new and loaded kids). */
    private void addKidToStage(Kid kid) {
        kid.addListener(new ClickListener(com.badlogic.gdx.Input.Buttons.LEFT) {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) selectedKid.selected = false;
                selectedKid = (Kid) event.getListenerActor();
                selectedKid.selected = true;
                showActionPopup(selectedKid);
            }
        });
        kid.addListener(new ClickListener(com.badlogic.gdx.Input.Buttons.RIGHT) {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null) selectedKid.selected = false;
                selectedKid = kid;
                selectedKid.selected = true;
                showStatsPopup(selectedKid);
            }
        });
        kid.addListener(new ActorGestureListener() {
            @Override
            public boolean longPress(com.badlogic.gdx.scenes.scene2d.Actor actor, float x, float y) {
                if (selectedKid != null) selectedKid.selected = false;
                selectedKid = kid;
                selectedKid.selected = true;
                showStatsPopup(selectedKid);
                return true;
            }
        });
        // Drag to relocate: creates a ghost at the target, babysitter carries the kid there
        kid.addListener(new DragListener() {
            private KidGhost ghost;
            { setTapSquareSize(12f); } // require a small drag distance before triggering

            @Override
            public void dragStart(InputEvent event, float x, float y, int pointer) {
                if (kid.dead) return;
                ghost = new KidGhost(kid.kidTexture, kid.getX(), kid.getY(), kid.getWidth(), kid.getHeight());
                stage.addActor(ghost);
            }

            @Override
            public void drag(InputEvent event, float x, float y, int pointer) {
                if (ghost == null) return;
                // Convert local kid coords to stage coords
                float stageX = kid.getX() + x - kid.getWidth() / 2;
                float stageY = kid.getY() + y - kid.getHeight() / 2;
                float clampedX = Math.max(FLOOR_MIN_X, Math.min(stageX, FLOOR_MAX_X));
                float clampedY = Math.max(FLOOR_MIN_Y, Math.min(stageY, FLOOR_MAX_Y));
                ghost.setPosition(clampedX, clampedY);
            }

            @Override
            public void dragStop(InputEvent event, float x, float y, int pointer) {
                if (ghost == null) return;
                float targetX = ghost.getX();
                float targetY = ghost.getY();
                // Keep ghost visible until babysitter completes the move
                enqueueRelocate(kid, targetX, targetY, ghost);
                ghost = null; // hand off ownership to the relocate action
            }
        });
        stage.addActor(kid);
        setupNecessityActions(kid);
        kid.addIconsToStage(stage);
    }
    
    private void setupNecessityActions(Kid kid) {
        kid.foodIcon.setOnClick(() -> enqueueAction(kid, "Feed",  KidsActions.getModifiedFeedTime(),  () -> KidsActions.feed(kid)));
        kid.bathIcon.setOnClick(() -> enqueueAction(kid, "Bathe", KidsActions.batheTime, () -> KidsActions.bathe(kid)));
        kid.sleepIcon.setOnClick(() -> enqueueAction(kid, "Sleep", KidsActions.getModifiedSleepTime(), () -> KidsActions.putToSleep(kid)));
        kid.spankIcon.setOnClick(() -> enqueueAction(kid, "Spank", KidsActions.spankTime, () -> KidsActions.spank(kid)));
    }

    /** Queues an action. If babysitter is idle, dispatches immediately. */
    private void enqueueAction(Kid kid, String actionName, float actionTime, ActionOnKid action) {
        enqueueAction(kid, actionName, actionTime, action, false);
    }

    private void enqueueAction(Kid kid, String actionName, float actionTime, ActionOnKid action, boolean repeat) {
        actionTime = KidsActions.playerActionTime(kid, actionName, actionTime);
        if (player.traitTree.has(Trait.SHORTCUTS)) action = weakenGains(kid, action);
        actionQueue.add(new QueuedAction(kid, actionName, actionTime, action, repeat));
        GameLog.queue("Added " + actionName + " for " + kid.name + " (queue size: " + actionQueue.size() + ")");
        refreshQueueDisplay();
        if (!babysitterBusy) dispatchNextAction();
    }

    /** SHORTCUTS: whatever the action improves, it improves 20% less. Costs stay the same. */
    private static ActionOnKid weakenGains(Kid kid, ActionOnKid action) {
        return () -> {
            int health = kid.health, hunger = kid.hunger, higiene = kid.higiene, energy = kid.energy;
            int happiness = kid.happiness, submission = kid.submission, social = kid.social, mental = kid.mentalHealth;
            int intelligence = kid.intelligence, fitness = kid.fitness, creativity = kid.creativity;
            String error = action.perform();
            kid.health       = weaker(health, kid.health);
            kid.hunger       = weaker(hunger, kid.hunger);
            kid.higiene      = weaker(higiene, kid.higiene);
            kid.energy       = weaker(energy, kid.energy);
            kid.happiness    = weaker(happiness, kid.happiness);
            kid.submission   = weaker(submission, kid.submission);
            kid.social       = weaker(social, kid.social);
            kid.mentalHealth = weaker(mental, kid.mentalHealth);
            kid.intelligence = weaker(intelligence, kid.intelligence);
            kid.fitness      = weaker(fitness, kid.fitness);
            kid.creativity   = weaker(creativity, kid.creativity);
            return error;
        };
    }

    private static int weaker(int before, int after) {
        return after > before ? before + Math.round((after - before) * 0.8f) : after;
    }

    /** Dispatches the next action from the queue to the babysitter. */
    private void dispatchNextAction() {
        if (actionQueue.isEmpty()) {
            babysitterBusy = false;
            refreshQueueDisplay();
            return;
        }
        babysitterBusy = true;
        QueuedAction qa = actionQueue.poll();
        refreshQueueDisplay();

        // Relocate actions are handled by their own multi-step logic
        if ("Relocate".equals(qa.actionName)) {
            RelocateTask rt = pendingRelocates.remove(qa.kid);
            if (rt != null) {
                GameLog.action("Dispatching Relocate for " + qa.kid.name);
                activeRelocate = rt;
                rt.action.run();
            } else {
                // Stale relocate entry — skip
                dispatchNextAction();
            }
            return;
        }

        GameLog.action("Dispatching " + qa.actionName + " for " + qa.kid.name);
        float kidCenterX = qa.kid.getX() + qa.kid.getWidth() / 2;
        float kidCenterY = qa.kid.getY() + qa.kid.getHeight() / 2;
        Texture icon = actionIcons.get(qa.actionName);
        babysitterActor.moveToAndDo(kidCenterX, kidCenterY, () -> {
            if (qa.actionTime <= 0f) {
                String error = qa.action.perform();
                if (error != null) { GameLog.action("Failed: " + error); showFloatingLabel(qa.kid, error); }
                maybeRequeue(qa);
                dispatchNextAction();
            } else if (icon != null) {
                // Use player indicator slot — safe to run alongside a hired babysitter indicator.
                qa.kid.showPlayerActionIndicator(icon, stage, qa.actionTime, () -> {
                    String error = qa.action.perform();
                    if (error != null) { GameLog.action("Failed: " + error); showFloatingLabel(qa.kid, error); }
                    maybeRequeue(qa);
                    dispatchNextAction();
                });
            } else {
                String error = qa.action.perform();
                if (error != null) { GameLog.action("Failed: " + error); showFloatingLabel(qa.kid, error); }
                maybeRequeue(qa);
                dispatchNextAction();
            }
        });
    }

    private void maybeRequeue(QueuedAction qa) {
        if (qa.repeat && !qa.kid.dead && qa.actionName.equals(autoRepeatAction.get(qa.kid))) {
            actionQueue.addLast(new QueuedAction(qa.kid, qa.actionName, qa.actionTime, qa.action, true));
        }
    }

    /**
     * Queues a relocate action: babysitter walks to kid, picks them up,
     * walks to the target position, and puts them down. Ghost stays visible until done.
     */
    private void enqueueRelocate(Kid kid, float targetX, float targetY, KidGhost ghost) {
        // Build the multi-step relocate as a Runnable stored in pendingRelocates
        Runnable relocateAction = () -> {
            babysitterBusy = true;
            Runnable carryToTarget = () -> {
                float dropCX = targetX + kid.getWidth() / 2;
                float dropCY = targetY + kid.getHeight() / 2;
                babysitterActor.moveToAndDo(dropCX, dropCY, () -> {
                    // Phase 3: put down — 0.25s slide-down animation to final position
                    cleanupGhost(ghost);
                    activeRelocate = null;
                    babysitterActor.putDownKid(targetX, targetY, () -> dispatchNextAction());
                });
            };

            // Resuming after a floor click with the kid already in her arms
            if (babysitterActor.isCarrying()) { carryToTarget.run(); return; }

            float kidCX = kid.getX() + kid.getWidth() / 2;
            float kidCY = kid.getY() + kid.getHeight() / 2;

            // Phase 1: walk to the kid
            babysitterActor.moveToAndDo(kidCX, kidCY, () -> {
                if (kid.dead) { cleanupGhost(ghost); activeRelocate = null; dispatchNextAction(); return; }
                // Phase 2: pick up kid — kid attaches above babysitter
                babysitterActor.pickUpKid(kid);
                carryToTarget.run();
            });
        };

        // Dragging the same kid again replaces the previous destination
        cancelPendingRelocate(kid);
        pendingRelocates.put(kid, new RelocateTask(targetX, targetY, ghost, relocateAction));
        actionQueue.add(new QueuedAction(kid, "Relocate", -1f, () -> null));
        GameLog.queue("Added Relocate for " + kid.name);
        refreshQueueDisplay();
        if (!babysitterBusy) dispatchNextAction();
    }

    private final java.util.Map<Kid, RelocateTask> pendingRelocates = new java.util.LinkedHashMap<>();
    /** Relocate being carried out right now, or null. */
    private RelocateTask activeRelocate = null;

    /** Drops a relocate that has not started yet, along with its ghost. */
    private void cancelPendingRelocate(Kid kid) {
        RelocateTask old = pendingRelocates.remove(kid);
        if (old == null) return;
        cleanupGhost(old.ghost);
        actionQueue.removeIf(qa -> qa.kid == kid && "Relocate".equals(qa.actionName));
    }

    private static class RelocateTask {
        final float targetX, targetY;
        final KidGhost ghost;
        final Runnable action;
        RelocateTask(float tx, float ty, KidGhost ghost, Runnable action) {
            this.targetX = tx; this.targetY = ty; this.ghost = ghost; this.action = action;
        }
    }

    private void cleanupGhost(KidGhost ghost) {
        if (ghost != null) {
            ghost.remove();
            ghost.dispose();
        }
    }

    @FunctionalInterface
    private interface ActionOnKid {
        String perform();
    }

    /** A simple progress bar widget drawn with pre-colored textures (no setColor to avoid batch bleed). */
    private static class ProgressBarWidget extends Table {
        private static final TextureRegionDrawable GREEN_DRAW  = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.2f, 0.85f, 0.3f, 1f)));
        private static final TextureRegionDrawable YELLOW_DRAW = new TextureRegionDrawable(new TextureRegion(makeColorTexture(1f, 0.85f, 0.1f, 1f)));
        private static final TextureRegionDrawable RED_DRAW    = new TextureRegionDrawable(new TextureRegion(makeColorTexture(1f, 0.25f, 0.2f, 1f)));

        private final com.badlogic.gdx.scenes.scene2d.ui.Image fillImage;
        @SuppressWarnings("rawtypes")
        private final com.badlogic.gdx.scenes.scene2d.ui.Cell fillCell;
        private final float maxWidth;
        private final float barHeight;
        private int value;

        ProgressBarWidget(float barWidth, float barHeight) {
            this.maxWidth = barWidth;
            this.barHeight = barHeight;
            this.value = 100;

            // Background (dark)
            Texture bgTex = makeColorTexture(0.15f, 0.15f, 0.15f, 1f);
            this.setBackground(new TextureRegionDrawable(new TextureRegion(bgTex)));

            // Fill — use a pre-colored drawable, no setColor needed
            this.left(); // align contents to left edge
            fillImage = new com.badlogic.gdx.scenes.scene2d.ui.Image(GREEN_DRAW);
            fillCell = this.add(fillImage).size(barWidth, barHeight).left();
            this.setSize(barWidth, barHeight);
        }

        void setValue(int val) {
            this.value = Math.max(0, Math.min(100, val));
            float ratio = this.value / 100f;
            float w = Math.max(1, maxWidth * ratio);
            fillCell.size(w, barHeight);

            // Swap drawable based on value range
            TextureRegionDrawable draw;
            if (value > 60)      draw = GREEN_DRAW;
            else if (value > 30) draw = YELLOW_DRAW;
            else                 draw = RED_DRAW;
            fillImage.setDrawable(draw);

            this.invalidate();
        }
    }

    private void shakeActor(ImageButton btn) {
        btn.clearActions();
        btn.addAction(Actions.sequence(
            Actions.moveBy(-5, 0, 0.04f),
            Actions.moveBy(10, 0, 0.04f),
            Actions.moveBy(-10, 0, 0.04f),
            Actions.moveBy(10, 0, 0.04f),
            Actions.moveBy(-5, 0, 0.04f)
        ));
    }

    private String formatMoney(float amount) {
        if (amount >= 1_000_000) return String.format("$%.1fM", amount / 1_000_000f);
        if (amount >= 1_000)    return String.format("$%.1fk", amount / 1_000f);
        return "$" + (int) amount;
    }

    private void showFloatingLabel(Kid kid, String text) {
        Label.LabelStyle style = new Label.LabelStyle(fonts.font12, new Color(1f, 0.35f, 0.35f, 1f));
        Label lbl = new Label(text, style);
        lbl.setPosition(kid.getX(), kid.getY() + kid.getHeight() + 5);
        lbl.addAction(Actions.sequence(
            Actions.parallel(
                Actions.moveBy(0, 40, 2f),
                Actions.sequence(Actions.delay(0.5f), Actions.fadeOut(1.5f))
            ),
            Actions.removeActor()
        ));
        stage.addActor(lbl);
    }

    private void showMisbehavingLabel(Kid kid) {
        showFloatingLabel(kid, kid.name + " is misbehaving!");
    }

    private void fireBabysittersForNonPayment(List<Babysitter> unpaid) {
        for (Babysitter bs : unpaid) {
            // Reassign this babysitter's kids to others with capacity
            List<Kid> orphanedKids = new ArrayList<>(bs.assignedKids);
            bs.assignedKids.clear();
            hires.remove(bs);
            bs.hired = false;
            if (bs.currentTarget != null) { bs.currentTarget = null; }
            if (bs.actor != null) { bs.actor.remove(); bs.actor = null; }
            // THICK_SKIN: no bad reputation
            if (!player.traitTree.has(Trait.THICK_SKIN)) hiringCostPenalty += 500;
            runLog.add(bs.name + " left — couldn't pay salary. Word is getting around.");
            for (Kid kid : orphanedKids) { assignKidToBabysitter(kid); }
        }
        showNextLeavingDialog(unpaid, 0);
    }

    private void showNextLeavingDialog(List<Babysitter> unpaid, int index) {
        if (index >= unpaid.size()) return;
        Babysitter bs = unpaid.get(index);
        dialogs.showBabysitterLeavingDialog(stage, bs, () -> showNextLeavingDialog(unpaid, index + 1));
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
        Label titleLabel = new Label(title, new Label.LabelStyle(fonts.font12, titleC));
        titleRow.add(titleLabel).expandX().fillX().left();
        if (onClose != null) {
            Label closeX = new Label("[X]", new Label.LabelStyle(fonts.font12, Color.WHITE));
            closeX.addListener(new ClickListener() {
                @Override public void clicked(InputEvent e, float x, float y) { onClose.run(); }
            });
            titleRow.add(closeX).right().padLeft(14);
        }

        // Drag the panel by clicking anywhere in the title bar.
        // titleRow listener handles clicks on the empty bar area.
        // titleLabel listener handles clicks on the title text (InputEvents don't bubble in LibGDX).
        titleRow.addListener(new com.badlogic.gdx.scenes.scene2d.InputListener() {
            float grabX, grabY;
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                grabX = x; grabY = y;
                return true;
            }
            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                outer.moveBy(x - grabX, y - grabY);
            }
        });
        titleLabel.addListener(new com.badlogic.gdx.scenes.scene2d.InputListener() {
            float lastSX, lastSY;
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                lastSX = event.getStageX(); lastSY = event.getStageY();
                return true;
            }
            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                outer.moveBy(event.getStageX() - lastSX, event.getStageY() - lastSY);
                lastSX = event.getStageX(); lastSY = event.getStageY();
            }
        });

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

    private void closeActionPopup() {
        if (actionPopup != null) { actionPopup.remove(); actionPopup = null; }
        if (queueDisplay != null) { queueDisplay.remove(); queueDisplay = null; }
        actionPopupKid = null;
        socializeBtn = null;
        videogameBtn = null;
    }

    /** Rebuilds the visual queue row below the action popup. */
    private void refreshQueueDisplay() {
        if (queueDisplay != null) { queueDisplay.remove(); queueDisplay = null; }
        if (actionPopup == null || actionPopupKid == null) return;

        // Collect only this kid's pending actions
        java.util.List<QueuedAction> kidActions = new java.util.ArrayList<>();
        for (QueuedAction qa : actionQueue) {
            if (qa.kid == actionPopupKid) kidActions.add(qa);
        }
        if (kidActions.isEmpty()) return;

        Table row = new Table();
        row.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(30/255f, 30/255f, 30/255f, 0.85f))));
        row.pad(3);

        int iconSize = 28;

        for (QueuedAction qa : kidActions) {
            Texture icon = actionIcons.get(qa.actionName);
            if (icon != null) {
                com.badlogic.gdx.scenes.scene2d.ui.Image img = new com.badlogic.gdx.scenes.scene2d.ui.Image(icon);
                img.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        actionQueue.remove(qa);
                        GameLog.queue("Removed " + qa.actionName + " for " + qa.kid.name);
                        refreshQueueDisplay();
                    }
                });
                row.add(img).size(iconSize, iconSize).pad(1);
            }
        }

        // Clear queue button — only clears this kid's actions
        Label.LabelStyle clearStyle = new Label.LabelStyle(fonts.font7, new Color(1f, 0.4f, 0.4f, 1f));
        Label clearBtn = new Label("X", clearStyle);
        clearBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                cancelPendingRelocate(actionPopupKid);
                actionQueue.removeIf(qa -> qa.kid == actionPopupKid);
                GameLog.queue("Cleared queue for " + actionPopupKid.name);
                refreshQueueDisplay();
            }
        });
        row.add(clearBtn).size(iconSize, iconSize).pad(1);

        row.pack();
        // Position above the action popup
        float qx = actionPopup.getX();
        float qy = actionPopup.getY() + actionPopup.getHeight() + 2;
        row.setPosition(qx, qy);
        queueDisplay = row;
        stage.addActor(queueDisplay);
    }

    private void showActionPopup(Kid kid) {
        if (actionPopup != null) actionPopup.remove();
        if (queueDisplay != null) { queueDisplay.remove(); queueDisplay = null; }
        actionPopupKid = kid;
        currentSpankBtn = null;

        Table[] panel = buildPanel(kid.name, () -> closeActionPopup());
        Table content = panel[1];
        content.pad(4);

        // Button grid (left)
        Table buttonGrid = new Table();

        // Description panel (right)
        Label.LabelStyle nameStyle  = new Label.LabelStyle(fonts.font10, new Color(1f, 1f, 0.4f, 1f));
        Label.LabelStyle bodyStyle  = new Label.LabelStyle(fonts.font7,  Color.WHITE);
        Label.LabelStyle priceStyle = new Label.LabelStyle(fonts.font10, new Color(0.4f, 1f, 0.4f, 1f));

        Label descName  = new Label("", nameStyle);
        Label descBody  = new Label("", bodyStyle);
        Label descPrice = new Label("", priceStyle);
        descBody.setWrap(true);

        Table descPanel = new Table();
        descPanel.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.12f, 0.12f, 0.22f, 1f))));
        descPanel.pad(8).top().left();
        descPanel.add(descName).left().padBottom(4).row();
        descPanel.add(descBody).left().width(120).padBottom(4).row();
        descPanel.add(descPrice).left().row();

        // Row 1: Bathe, Feed, Sleep
        addImageAction(buttonGrid, kid, "bathBtnUp.png", "bathBtnDown.png", "Bathe", KidsActions.batheTime, true, KidsActions.bathCost, () -> KidsActions.bathe(kid))
            .addListener(makeHoverListener("Bathe", "Restores hygiene.\nPrevents sickness.\n+hygiene 100", KidsActions.bathCost, descName, descBody, descPrice));
        float feedTime = KidsActions.getModifiedFeedTime();
        addImageAction(buttonGrid, kid, "foodBtnUp.png", "foodBtnDown.png", "Feed", feedTime, true, KidsActions.foodCost, () -> KidsActions.feed(kid))
            .addListener(makeHoverListener("Feed", "Reduces hunger.\nKeeps kids healthy.\n+hunger " + (20 + KidsActions.feedHungerBonus), KidsActions.foodCost, descName, descBody, descPrice));
        addImageAction(buttonGrid, kid, "napBtnUp.png", "napBtnDown.png", "Sleep", KidsActions.getModifiedSleepTime(), true, 0, () -> KidsActions.putToSleep(kid))
            .addListener(makeHoverListener("Sleep", "Restores energy.\nEssential for growth.\n+energy 100", 0, descName, descBody, descPrice));
        buttonGrid.row();

        // Row 2: Play, Socialize, Videogame
        addImageAction(buttonGrid, kid, "playBtnUp.png", "playBtnDown.png", "Play", KidsActions.playTime, true, KidsActions.playWithPrice, () -> KidsActions.playWith(kid))
            .addListener(makeHoverListener("Play", "Boosts happiness.\nKids need fun too.\n+happy " + (20 + KidsActions.playHappinessBonus), KidsActions.playWithPrice, descName, descBody, descPrice));
        socializeBtn = addConditionalAction(buttonGrid, kid, "socializeBtnUp.png", "socializeBtnDown.png", "Socialize", KidsActions.socializeTime, true, KidsActions.socializePrice,
            () -> KidsActions.socialize(kid),
            () -> kids.stream().filter(k -> !k.dead).count() >= 2,
            "Need 2+ kids");
        socializeBtn.addListener(makeHoverListener("Socialize", "Builds social skills.\nNeeds 2+ kids.\n+social 40", KidsActions.socializePrice, descName, descBody, descPrice));
        videogameBtn = addConditionalAction(buttonGrid, kid, "videogameBtnUp.png", "videogameBtnDown.png", "Videogame", KidsActions.videogameTime, true, KidsActions.playVideoGamePrice,
            () -> KidsActions.playVideogame(kid),
            () -> KidsActions.videoGameUnlocked,
            "Buy console in shop");
        videogameBtn.addListener(makeHoverListener("Videogame", "Boosts happiness.\nRequires console.\n+happy 15 +mental 10", KidsActions.playVideoGamePrice, descName, descBody, descPrice));
        buttonGrid.row();

        // Row 3: Study, Music, Exercise
        addImageAction(buttonGrid, kid, "studyBtnUp.png", "studyBtnDown.png", "Study", KidsActions.studyTime, true, KidsActions.studyPrice, () -> KidsActions.study(kid))
            .addListener(makeHoverListener("Study", "Boosts intelligence\nand discipline.\n+intel 5", KidsActions.studyPrice, descName, descBody, descPrice));
        addImageAction(buttonGrid, kid, "musicBtnUp.png", "musicBtnDown.png", "Music", KidsActions.musicTime, true, KidsActions.guitarPrice, () -> KidsActions.playMusic(kid))
            .addListener(makeHoverListener("Music", "Boosts creativity.\n+creat 5", KidsActions.guitarPrice, descName, descBody, descPrice));
        addImageAction(buttonGrid, kid, "exerciseBtnUp.png", "exerciseBtnDown.png", "Exercise", KidsActions.getModifiedExerciseTime(), true, KidsActions.exercisePrice, () -> KidsActions.exercise(kid))
            .addListener(makeHoverListener("Exercise", "Builds fitness.\n+fitness 20 +happy 2", KidsActions.exercisePrice, descName, descBody, descPrice));
        buttonGrid.row();

        // Row 4: Spank, Doctor, Psychiatrist
        currentSpankBtn = addImageAction(buttonGrid, kid, "slapBtnUp.png", "slapBtnDown.png", "Spank", KidsActions.spankTime, false, 0, () -> KidsActions.spank(kid));
        currentSpankBtn.addListener(makeHoverListener("Spank", "Raises submission.\nInstant.\n+subm 20 -mental 2", 0, descName, descBody, descPrice));
        int doctorPrice = player.traitTree.has(Trait.HOME_REMEDIES) ? KidsActions.medicCost / 2 : KidsActions.medicCost;
        addImageAction(buttonGrid, kid, "medicBtnUp.png", "medicBtnDown.png", "Doctor", KidsActions.doctorTime, true, doctorPrice, () -> KidsActions.doctor(kid))
            .addListener(makeHoverListener("Doctor", "Restores health.\n+health 100", doctorPrice, descName, descBody, descPrice));
        addImageAction(buttonGrid, kid, "psychyatristBtn.png", "psychyatristBtn.png", "Psychiatrist", KidsActions.psychiatristTime, true, KidsActions.psychatristCost, () -> KidsActions.psychiatrist(kid))
            .addListener(makeHoverListener("Psychiatrist", "Restores mental health.\n+mental 100", KidsActions.psychatristCost, descName, descBody, descPrice));

        content.add(buttonGrid).top().padRight(6);
        content.add(descPanel).top().width(140).fillY();

        actionPopup = panel[0];
        actionPopup.pack();
        actionPopup.setPosition(10, 10);
        stage.addActor(actionPopup);
        refreshQueueDisplay();

        if (statsPopup != null) showStatsPopup(kid);
    }

    private com.badlogic.gdx.scenes.scene2d.InputListener makeHoverListener(
            String name, String desc, int price,
            Label nameLabel, Label bodyLabel, Label priceLabel) {
        String priceText = price > 0 ? "$" + price : "Free";
        return new com.badlogic.gdx.scenes.scene2d.InputListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, com.badlogic.gdx.scenes.scene2d.Actor from) {
                nameLabel.setText(name);
                bodyLabel.setText(desc);
                priceLabel.setText(priceText);
            }
            @Override
            public void exit(InputEvent event, float x, float y, int pointer, com.badlogic.gdx.scenes.scene2d.Actor to) {
                if (pointer != -1) return; // ignore click-triggered exit, only clear on real mouse leave
                nameLabel.setText("");
                bodyLabel.setText("");
                priceLabel.setText("");
            }
        };
    }

    private ImageButton addImageAction(Table content, Kid kid, String upImagePath, String downImagePath, String actionName, float actionTime, boolean requiresSubmission, int price, ActionOnKid action) {
        Texture upTexture = new Texture(Gdx.files.internal("buttons/" + upImagePath));
        Texture downTexture = new Texture(Gdx.files.internal("buttons/" + downImagePath));

        ImageButton.ImageButtonStyle btnStyle = new ImageButton.ImageButtonStyle();
        btnStyle.imageUp = new TextureRegionDrawable(new TextureRegion(upTexture));
        btnStyle.imageDown = new TextureRegionDrawable(new TextureRegion(downTexture));

        ImageButton btn = new ImageButton(btnStyle);
        btn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                int effectivePrice = KidsActions.applyCostTraits(price);
                if (price > 0 && player.kidsBalance < effectivePrice) {
                    showFloatingLabel(kid, "Not enough money!");
                    return;
                }
                if (requiresSubmission && kid.submission < 30) {
                    if (currentSpankBtn != null) shakeActor(currentSpankBtn);
                    showMisbehavingLabel(kid);
                    return;
                }
                enqueueAction(kid, actionName, actionTime, action);
            }
        });
        btn.addListener(new ClickListener(com.badlogic.gdx.Input.Buttons.RIGHT) {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (actionName.equals(autoRepeatAction.get(kid))) {
                    autoRepeatAction.remove(kid);
                    actionQueue.removeIf(qa -> qa.kid == kid && qa.actionName.equals(actionName) && qa.repeat);
                    btn.setColor(Color.WHITE);
                } else {
                    autoRepeatAction.put(kid, actionName);
                    btn.setColor(new Color(1f, 0.85f, 0f, 1f));
                    enqueueAction(kid, actionName, actionTime, action, true);
                }
            }
        });
        if (actionName.equals(autoRepeatAction.get(kid))) btn.setColor(new Color(1f, 0.85f, 0f, 1f));
        content.add(btn).size(48, 48).pad(2);
        return btn;
    }

    /** Like addImageAction but checks a condition — grayed out when locked, colorful when available. */
    private ImageButton addConditionalAction(Table content, Kid kid, String upImagePath, String downImagePath,
            String actionName, float actionTime, boolean requiresSubmission, int price,
            ActionOnKid action, java.util.function.BooleanSupplier unlocked, String lockedMsg) {
        Texture upTexture = new Texture(Gdx.files.internal("buttons/" + upImagePath));
        Texture downTexture = new Texture(Gdx.files.internal("buttons/" + downImagePath));

        ImageButton.ImageButtonStyle btnStyle = new ImageButton.ImageButtonStyle();
        btnStyle.imageUp = new TextureRegionDrawable(new TextureRegion(upTexture));
        btnStyle.imageDown = new TextureRegionDrawable(new TextureRegion(downTexture));

        ImageButton btn = new ImageButton(btnStyle);
        btn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!unlocked.getAsBoolean()) {
                    showFloatingLabel(kid, lockedMsg);
                    return;
                }
                int effectivePrice = KidsActions.applyCostTraits(price);
                if (price > 0 && player.kidsBalance < effectivePrice) {
                    showFloatingLabel(kid, "Not enough money!");
                    return;
                }
                if (requiresSubmission && kid.submission < 30) {
                    if (currentSpankBtn != null) shakeActor(currentSpankBtn);
                    showMisbehavingLabel(kid);
                    return;
                }
                enqueueAction(kid, actionName, actionTime, action);
            }
        });
        content.add(btn).size(48, 48).pad(2);
        return btn;
    }

    private ImageButton addConfirmAction(Table content, Kid kid, String imagePath, String actionName, float actionTime, ActionOnKid action) {
        Texture tex = new Texture(Gdx.files.internal("buttons/" + imagePath));
        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
        style.imageUp   = new TextureRegionDrawable(new TextureRegion(tex));
        style.imageDown = new TextureRegionDrawable(new TextureRegion(tex));
        ImageButton btn = new ImageButton(style);
        btn.setColor(0.3f, 1f, 0.3f, 1f); // green tint = instant/confirm
        btn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                int effectivePrice = KidsActions.applyCostTraits(KidsActions.foodCost);
                if (player.kidsBalance < effectivePrice) {
                    showFloatingLabel(kid, "Not enough money!");
                    return;
                }
                if (kid.submission < 30) {
                    if (currentSpankBtn != null) shakeActor(currentSpankBtn);
                    showMisbehavingLabel(kid);
                    return;
                }
                enqueueAction(kid, actionName, actionTime, action);
            }
        });
        content.add(btn).size(48, 48).pad(2);
        return btn;
    }

    private ImageButton addLockedAction(Table content, String imagePath, String tooltip) {
        Texture tex = new Texture(Gdx.files.internal("buttons/" + imagePath));
        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
        style.imageUp = new TextureRegionDrawable(new TextureRegion(tex));
        ImageButton btn = new ImageButton(style);
        btn.setColor(0.35f, 0.35f, 0.35f, 1f); // dark grey tint = locked
        btn.setDisabled(true);
        content.add(btn).size(48, 48).pad(2);
        return btn;
    }

    private void showStatsPopup(Kid kid) {
        if (statsPopup != null) statsPopup.remove();

        statsKid = kid;
        statValueLabels.clear();
        statKeyLabels.clear();
        statBars.clear();

        Label.LabelStyle headerStyle = new Label.LabelStyle(fonts.font7, new Color(0.7f, 0.8f, 1f, 1f));
        Label.LabelStyle labelStyle  = new Label.LabelStyle(fonts.font10, Color.WHITE);
        Label.LabelStyle numStyle    = new Label.LabelStyle(fonts.font10, new Color(1f, 1f, 0.6f, 1f));

        Table[] panel = buildPanel(kid.name, () -> { statsPopup.remove(); statsPopup = null; statsKid = null; });
        Table content = panel[1];
        content.pad(8, 12, 8, 12);

        // --- Age row (centered, prominent) ---
        Label ageLabel = new Label(kid.age + " yrs " + kid.monthAge + " mo", numStyle);
        statValueLabels.put("Age", ageLabel);
        content.add(new Label("Age: ", labelStyle)).left();
        content.add(ageLabel).left().colspan(3).padBottom(6);
        content.row();

        // --- Section: Vitals (progress bars) ---
        Label vitalsHeader = new Label("VITALS", headerStyle);
        content.add(vitalsHeader).left().colspan(4).padTop(4).padBottom(2);
        content.row();

        float barWidth = 80f;
        float barHeight = 10f;

        // Bar stats: two columns of (label + bar)
        String[] barStatsLeft  = {"Health", "Hunger", "Hygiene", "Energy"};
        int[]    barValsLeft   = {kid.health, kid.hunger, kid.higiene, kid.energy};
        String[] barStatsRight = {"Happiness", "Submission", "Social", "Mental Health"};
        boolean diagnosis = player.traitTree.has(Trait.DIAGNOSIS);
        boolean revealPerf = diagnosis || performanceAssessedKids.contains(kid);
        int[]    barValsRight  = {kid.happiness, kid.submission, kid.social, revealPerf ? kid.mentalHealth : -1};

        for (int i = 0; i < barStatsLeft.length; i++) {
            // Left column
            Label lk = new Label(barStatsLeft[i], labelStyle);
            statKeyLabels.put(barStatsLeft[i], lk);
            content.add(lk).left().padRight(6).minWidth(80);

            ProgressBarWidget lBar = new ProgressBarWidget(barWidth, barHeight);
            lBar.setValue(barValsLeft[i]);
            statBars.put(barStatsLeft[i], lBar);
            content.add(lBar).left().size(barWidth, barHeight).padRight(16);

            // Right column
            Label rk = new Label(barStatsRight[i], labelStyle);
            statKeyLabels.put(barStatsRight[i], rk);
            content.add(rk).left().padRight(6).minWidth(100);

            if (barValsRight[i] >= 0) {
                ProgressBarWidget rBar = new ProgressBarWidget(barWidth, barHeight);
                rBar.setValue(barValsRight[i]);
                statBars.put(barStatsRight[i], rBar);
                content.add(rBar).left().size(barWidth, barHeight);
            } else {
                Label ql = new Label("??", numStyle);
                statValueLabels.put(barStatsRight[i], ql);
                content.add(ql).left();
            }

            content.row().padTop(3);
        }

        // --- Section: Skills (numbers) ---
        Label skillsHeader = new Label("SKILLS", headerStyle);
        content.add(skillsHeader).left().colspan(4).padTop(8).padBottom(2);
        content.row();

        String[] skillNames = {"Fitness", "Intelligence", "Creativity"};
        int[]    skillVals  = {kid.fitness, kid.intelligence, kid.creativity};

        Table skillRow = new Table();
        for (int i = 0; i < skillNames.length; i++) {
            Label sk = new Label(skillNames[i] + ": ", labelStyle);
            Label sv = new Label(revealPerf ? skillVals[i] + "" : "??", numStyle);
            statValueLabels.put(skillNames[i], sv);
            skillRow.add(sk).left();
            skillRow.add(sv).left().padRight(16);
        }
        content.add(skillRow).left().colspan(4);
        content.row();

        statsPopup = panel[0];
        statsPopup.pack();
        statsPopup.setPosition(10, WORLD_HEIGHT - statsPopup.getHeight() - 65);
        stage.addActor(statsPopup);
        statsPopup.toFront();
    }

    private void updateStatsPanel() {
        statValueLabels.get("Age").setText(statsKid.age + " yrs " + statsKid.monthAge + " mo");

        // Update progress bars
        updateBar("Health",  statsKid.health);
        updateBar("Hunger",  statsKid.hunger);
        updateBar("Hygiene", statsKid.higiene);
        updateBar("Energy",  statsKid.energy);
        updateBar("Happiness",  statsKid.happiness);
        updateBar("Submission", statsKid.submission);
        updateBar("Social",     statsKid.social);

        boolean diagnosis = player.traitTree.has(Trait.DIAGNOSIS);
        boolean revealPerf = diagnosis || performanceAssessedKids.contains(statsKid);
        if (revealPerf) {
            if (statBars.containsKey("Mental Health")) {
                updateBar("Mental Health", statsKid.mentalHealth);
            } else if (statValueLabels.containsKey("Mental Health")) {
                statValueLabels.get("Mental Health").setText(statsKid.mentalHealth + "");
            }
        }
        statValueLabels.get("Fitness").setText(      revealPerf ? statsKid.fitness      + "" : "??");
        statValueLabels.get("Intelligence").setText( revealPerf ? statsKid.intelligence + "" : "??");
        statValueLabels.get("Creativity").setText(   revealPerf ? statsKid.creativity   + "" : "??");
    }

    private void updateBar(String key, int value) {
        ProgressBarWidget bar = statBars.get(key);
        if (bar != null) bar.setValue(value);
    }

    // Available babysitters for hire
    private static final Babysitter[] AVAILABLE_BABYSITTERS = buildBabysitters();

    private static Babysitter[] buildBabysitters() {
        Babysitter colley = new Babysitter("Colley Marley", 20, 8, 1000, 2, "hires/reggaeBoy.png");
        colley.spritePaths = new String[][] {
            { "babysitters/colley_marley/south/idle.png", "babysitters/colley_marley/south/walk_0.png", "babysitters/colley_marley/south/walk_1.png", "babysitters/colley_marley/south/walk_2.png", "babysitters/colley_marley/south/walk_3.png", "babysitters/colley_marley/south/walk_4.png", "babysitters/colley_marley/south/walk_5.png" },
            { "babysitters/colley_marley/north/idle.png", "babysitters/colley_marley/north/walk_0.png", "babysitters/colley_marley/north/walk_1.png", "babysitters/colley_marley/north/walk_2.png", "babysitters/colley_marley/north/walk_3.png", "babysitters/colley_marley/north/walk_4.png", "babysitters/colley_marley/north/walk_5.png" },
            { "babysitters/colley_marley/west/idle.png",  "babysitters/colley_marley/west/walk_0.png",  "babysitters/colley_marley/west/walk_1.png",  "babysitters/colley_marley/west/walk_2.png",  "babysitters/colley_marley/west/walk_3.png",  "babysitters/colley_marley/west/walk_4.png",  "babysitters/colley_marley/west/walk_5.png"  },
            { "babysitters/colley_marley/east/idle.png",  "babysitters/colley_marley/east/walk_0.png",  "babysitters/colley_marley/east/walk_1.png",  "babysitters/colley_marley/east/walk_2.png",  "babysitters/colley_marley/east/walk_3.png",  "babysitters/colley_marley/east/walk_4.png",  "babysitters/colley_marley/east/walk_5.png"  },
        };
        colley.spriteDrawSize = 250f;
        colley.spriteVisualHalfWidth = 56f;
        colley.spriteBottomPadding = 50f;

        Babysitter anitta = new Babysitter("Anitta Chemical Romance", 20, 8, 1500, 80, "hires/emogirl.png");
        anitta.spritePaths = new String[][] {
            { "babysitters/anitta/south/idle.png", "babysitters/anitta/south/walk_0.png", "babysitters/anitta/south/walk_1.png", "babysitters/anitta/south/walk_2.png", "babysitters/anitta/south/walk_3.png", "babysitters/anitta/south/walk_4.png", "babysitters/anitta/south/walk_5.png" },
            { "babysitters/anitta/north/idle.png", "babysitters/anitta/north/walk_0.png", "babysitters/anitta/north/walk_1.png", "babysitters/anitta/north/walk_2.png", "babysitters/anitta/north/walk_3.png", "babysitters/anitta/north/walk_4.png", "babysitters/anitta/north/walk_5.png" },
            { "babysitters/anitta/west/idle.png",  "babysitters/anitta/west/walk_0.png",  "babysitters/anitta/west/walk_1.png",  "babysitters/anitta/west/walk_2.png",  "babysitters/anitta/west/walk_3.png",  "babysitters/anitta/west/walk_4.png",  "babysitters/anitta/west/walk_5.png"  },
            { "babysitters/anitta/east/idle.png",  "babysitters/anitta/east/walk_0.png",  "babysitters/anitta/east/walk_1.png",  "babysitters/anitta/east/walk_2.png",  "babysitters/anitta/east/walk_3.png",  "babysitters/anitta/east/walk_4.png",  "babysitters/anitta/east/walk_5.png"  },
        };
        anitta.spriteDrawSize = 250f;
        anitta.spriteVisualHalfWidth = 56f;
        anitta.spriteBottomPadding = 50f;

        Babysitter bronson = new Babysitter("Captain Bronson", 20, 8, 2000, 80, "hires/armyMan.png");
        bronson.spritePaths = new String[][] {
            { "babysitters/bronson/south/idle.png", "babysitters/bronson/south/walk_0.png", "babysitters/bronson/south/walk_1.png", "babysitters/bronson/south/walk_2.png", "babysitters/bronson/south/walk_3.png", "babysitters/bronson/south/walk_4.png", "babysitters/bronson/south/walk_5.png" },
            { "babysitters/bronson/north/idle.png", "babysitters/bronson/north/walk_0.png", "babysitters/bronson/north/walk_1.png", "babysitters/bronson/north/walk_2.png", "babysitters/bronson/north/walk_3.png", "babysitters/bronson/north/walk_4.png", "babysitters/bronson/north/walk_5.png" },
            { "babysitters/bronson/west/idle.png",  "babysitters/bronson/west/walk_0.png",  "babysitters/bronson/west/walk_1.png",  "babysitters/bronson/west/walk_2.png",  "babysitters/bronson/west/walk_3.png",  "babysitters/bronson/west/walk_4.png",  "babysitters/bronson/west/walk_5.png"  },
            { "babysitters/bronson/east/idle.png",  "babysitters/bronson/east/walk_0.png",  "babysitters/bronson/east/walk_1.png",  "babysitters/bronson/east/walk_2.png",  "babysitters/bronson/east/walk_3.png",  "babysitters/bronson/east/walk_4.png",  "babysitters/bronson/east/walk_5.png"  },
        };
        bronson.spriteDrawSize = 250f;
        bronson.spriteVisualHalfWidth = 56f;
        bronson.spriteBottomPadding = 50f;

        Babysitter carlita = new Babysitter("Carlita Karen", 20, 8, 2000, 80, "hires/babySitterMatureWoman.png");
        carlita.spritePaths = new String[][] {
            { "babysitters/carlita/south/idle.png", "babysitters/carlita/south/walk_0.png", "babysitters/carlita/south/walk_1.png", "babysitters/carlita/south/walk_2.png", "babysitters/carlita/south/walk_3.png", "babysitters/carlita/south/walk_4.png", "babysitters/carlita/south/walk_5.png" },
            { "babysitters/carlita/north/idle.png", "babysitters/carlita/north/walk_0.png", "babysitters/carlita/north/walk_1.png", "babysitters/carlita/north/walk_2.png", "babysitters/carlita/north/walk_3.png", "babysitters/carlita/north/walk_4.png", "babysitters/carlita/north/walk_5.png" },
            { "babysitters/carlita/west/idle.png",  "babysitters/carlita/west/walk_0.png",  "babysitters/carlita/west/walk_1.png",  "babysitters/carlita/west/walk_2.png",  "babysitters/carlita/west/walk_3.png",  "babysitters/carlita/west/walk_4.png",  "babysitters/carlita/west/walk_5.png"  },
            { "babysitters/carlita/east/idle.png",  "babysitters/carlita/east/walk_0.png",  "babysitters/carlita/east/walk_1.png",  "babysitters/carlita/east/walk_2.png",  "babysitters/carlita/east/walk_3.png",  "babysitters/carlita/east/walk_4.png",  "babysitters/carlita/east/walk_5.png"  },
        };
        carlita.spriteDrawSize = 250f;
        carlita.spriteVisualHalfWidth = 56f;
        carlita.spriteBottomPadding = 50f;

        Babysitter lolita = new Babysitter("Lolita", 20, 8, 2000, 80, "hires/blondy.png");
        lolita.spritePaths = new String[][] {
            { "babysitters/lolita/south/idle.png", "babysitters/lolita/south/walk_0.png", "babysitters/lolita/south/walk_1.png", "babysitters/lolita/south/walk_2.png", "babysitters/lolita/south/walk_3.png", "babysitters/lolita/south/walk_4.png", "babysitters/lolita/south/walk_5.png" },
            { "babysitters/lolita/north/idle.png", "babysitters/lolita/north/walk_0.png", "babysitters/lolita/north/walk_1.png", "babysitters/lolita/north/walk_2.png", "babysitters/lolita/north/walk_3.png", "babysitters/lolita/north/walk_4.png", "babysitters/lolita/north/walk_5.png" },
            { "babysitters/lolita/west/idle.png",  "babysitters/lolita/west/walk_0.png",  "babysitters/lolita/west/walk_1.png",  "babysitters/lolita/west/walk_2.png",  "babysitters/lolita/west/walk_3.png",  "babysitters/lolita/west/walk_4.png",  "babysitters/lolita/west/walk_5.png"  },
            { "babysitters/lolita/east/idle.png",  "babysitters/lolita/east/walk_0.png",  "babysitters/lolita/east/walk_1.png",  "babysitters/lolita/east/walk_2.png",  "babysitters/lolita/east/walk_3.png",  "babysitters/lolita/east/walk_4.png",  "babysitters/lolita/east/walk_5.png"  },
        };
        lolita.spriteDrawSize = 250f;
        lolita.spriteVisualHalfWidth = 56f;
        lolita.spriteBottomPadding = 50f;

        Babysitter carter = new Babysitter("Coach Carter", 20, 8, 2000, 80, "hires/coach.png");
        carter.spritePaths = new String[][] {
            { "babysitters/carter/south/idle.png", "babysitters/carter/south/walk_0.png", "babysitters/carter/south/walk_1.png", "babysitters/carter/south/walk_2.png", "babysitters/carter/south/walk_3.png", "babysitters/carter/south/walk_4.png", "babysitters/carter/south/walk_5.png" },
            { "babysitters/carter/north/idle.png", "babysitters/carter/north/walk_0.png", "babysitters/carter/north/walk_1.png", "babysitters/carter/north/walk_2.png", "babysitters/carter/north/walk_3.png", "babysitters/carter/north/walk_4.png", "babysitters/carter/north/walk_5.png" },
            { "babysitters/carter/west/idle.png",  "babysitters/carter/west/walk_0.png",  "babysitters/carter/west/walk_1.png",  "babysitters/carter/west/walk_2.png",  "babysitters/carter/west/walk_3.png",  "babysitters/carter/west/walk_4.png",  "babysitters/carter/west/walk_5.png"  },
            { "babysitters/carter/east/idle.png",  "babysitters/carter/east/walk_0.png",  "babysitters/carter/east/walk_1.png",  "babysitters/carter/east/walk_2.png",  "babysitters/carter/east/walk_3.png",  "babysitters/carter/east/walk_4.png",  "babysitters/carter/east/walk_5.png"  },
        };
        carter.spriteDrawSize = 250f;
        carter.spriteVisualHalfWidth = 56f;
        carter.spriteBottomPadding = 50f;

        Babysitter grandma = new Babysitter("Grandma", 20, 8, 2000, 80, "hires/veia.png");
        grandma.spritePaths = new String[][] {
            { "babysitters/grandma/south/idle.png", "babysitters/grandma/south/walk_0.png", "babysitters/grandma/south/walk_1.png", "babysitters/grandma/south/walk_2.png", "babysitters/grandma/south/walk_3.png", "babysitters/grandma/south/walk_4.png", "babysitters/grandma/south/walk_5.png" },
            { "babysitters/grandma/north/idle.png", "babysitters/grandma/north/walk_0.png", "babysitters/grandma/north/walk_1.png", "babysitters/grandma/north/walk_2.png", "babysitters/grandma/north/walk_3.png", "babysitters/grandma/north/walk_4.png", "babysitters/grandma/north/walk_5.png" },
            { "babysitters/grandma/west/idle.png",  "babysitters/grandma/west/walk_0.png",  "babysitters/grandma/west/walk_1.png",  "babysitters/grandma/west/walk_2.png",  "babysitters/grandma/west/walk_3.png",  "babysitters/grandma/west/walk_4.png",  "babysitters/grandma/west/walk_5.png"  },
            { "babysitters/grandma/east/idle.png",  "babysitters/grandma/east/walk_0.png",  "babysitters/grandma/east/walk_1.png",  "babysitters/grandma/east/walk_2.png",  "babysitters/grandma/east/walk_3.png",  "babysitters/grandma/east/walk_4.png",  "babysitters/grandma/east/walk_5.png"  },
        };
        grandma.spriteDrawSize = 250f;
        grandma.spriteVisualHalfWidth = 56f;
        grandma.spriteBottomPadding = 50f;

        Babysitter chucruts = new Babysitter("Chucruts", 20, 8, 2000, 80, "hires/punkMan.png");
        chucruts.spritePaths = new String[][] {
            { "babysitters/chucruts/south/idle.png", "babysitters/chucruts/south/walk_0.png", "babysitters/chucruts/south/walk_1.png", "babysitters/chucruts/south/walk_2.png", "babysitters/chucruts/south/walk_3.png", "babysitters/chucruts/south/walk_4.png", "babysitters/chucruts/south/walk_5.png" },
            { "babysitters/chucruts/north/idle.png", "babysitters/chucruts/north/walk_0.png", "babysitters/chucruts/north/walk_1.png", "babysitters/chucruts/north/walk_2.png", "babysitters/chucruts/north/walk_3.png", "babysitters/chucruts/north/walk_4.png", "babysitters/chucruts/north/walk_5.png" },
            { "babysitters/chucruts/west/idle.png",  "babysitters/chucruts/west/walk_0.png",  "babysitters/chucruts/west/walk_1.png",  "babysitters/chucruts/west/walk_2.png",  "babysitters/chucruts/west/walk_3.png",  "babysitters/chucruts/west/walk_4.png",  "babysitters/chucruts/west/walk_5.png"  },
            { "babysitters/chucruts/east/idle.png",  "babysitters/chucruts/east/walk_0.png",  "babysitters/chucruts/east/walk_1.png",  "babysitters/chucruts/east/walk_2.png",  "babysitters/chucruts/east/walk_3.png",  "babysitters/chucruts/east/walk_4.png",  "babysitters/chucruts/east/walk_5.png"  },
        };
        chucruts.spriteDrawSize = 250f;
        chucruts.spriteVisualHalfWidth = 56f;
        chucruts.spriteBottomPadding = 50f;

        Babysitter charles = new Babysitter("Charles Paulman", 20, 8, 2000, 80, "hires/babysitterMatureMan.png");
        charles.spritePaths = new String[][] {
            { "babysitters/charles/south/idle.png", "babysitters/charles/south/walk_0.png", "babysitters/charles/south/walk_1.png", "babysitters/charles/south/walk_2.png", "babysitters/charles/south/walk_3.png", "babysitters/charles/south/walk_4.png", "babysitters/charles/south/walk_5.png" },
            { "babysitters/charles/north/idle.png", "babysitters/charles/north/walk_0.png", "babysitters/charles/north/walk_1.png", "babysitters/charles/north/walk_2.png", "babysitters/charles/north/walk_3.png", "babysitters/charles/north/walk_4.png", "babysitters/charles/north/walk_5.png" },
            { "babysitters/charles/west/idle.png",  "babysitters/charles/west/walk_0.png",  "babysitters/charles/west/walk_1.png",  "babysitters/charles/west/walk_2.png",  "babysitters/charles/west/walk_3.png",  "babysitters/charles/west/walk_4.png",  "babysitters/charles/west/walk_5.png"  },
            { "babysitters/charles/east/idle.png",  "babysitters/charles/east/walk_0.png",  "babysitters/charles/east/walk_1.png",  "babysitters/charles/east/walk_2.png",  "babysitters/charles/east/walk_3.png",  "babysitters/charles/east/walk_4.png",  "babysitters/charles/east/walk_5.png"  },
        };
        charles.spriteDrawSize = 250f;
        charles.spriteVisualHalfWidth = 56f;
        charles.spriteBottomPadding = 50f;

        return new Babysitter[]{
        colley,
        anitta,
        charles,
        carlita,
        lolita,
        bronson,
        carter,
        grandma,
        chucruts
        };
    }

    private int hireDialogTab = 0; // 0 = Hire, 1 = Strategy

    private void showHireDialog() {
        showHireDialog(hireDialogTab);
    }

    private void showHireDialog(int tab) {
        hireDialogTab = tab;
        if (hirePopup == null) {
            hireDialogWasRunning = !isPaused;
            isPaused = true;
        } else {
            hirePopup.remove();
        }

        Color borderCol = new Color(61/255f, 166/255f, 255/255f, 1f);
        Color panelBg   = new Color(90/255f, 124/255f, 255/255f, 1f);
        Color titleBg   = new Color(45/255f, 100/255f, 220/255f, 1f);

        Table outer = new Table();
        outer.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(borderCol.r, borderCol.g, borderCol.b, 1f))));
        outer.pad(3);

        Table inner = new Table();
        inner.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(panelBg.r, panelBg.g, panelBg.b, 1f))));

        // Title bar
        Table titleBar = new Table();
        titleBar.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(titleBg.r, titleBg.g, titleBg.b, 1f))));
        titleBar.pad(8, 12, 8, 12);
        titleBar.add(new Label("Babysitters", new Label.LabelStyle(fonts.font12, Color.WHITE))).expandX().left();

        TextButton.TextButtonStyle closeStyle = new TextButton.TextButtonStyle();
        closeStyle.font = fonts.font12;
        closeStyle.fontColor = Color.WHITE;
        closeStyle.up = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.7f,0.1f,0.1f,1f)));
        TextButton closeBtn = new TextButton("X", closeStyle);
        closeBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                if (hirePopup != null) hirePopup.remove();
                hirePopup = null;
                if (hireDialogWasRunning) isPaused = false;
            }
        });
        titleBar.add(closeBtn).width(28).height(28);
        inner.add(titleBar).fillX().row();

        // ── Tab bar (shop style) ──
        Table tabBarRow = new Table();
        tabBarRow.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.18f, 0.22f, 0.50f, 1f))));
        tabBarRow.pad(4, 12, 4, 12);

        TextButton.TextButtonStyle activeTabStyle = new TextButton.TextButtonStyle();
        activeTabStyle.font = fonts.font12;
        activeTabStyle.fontColor = new Color(1f, 1f, 0f, 1f);
        activeTabStyle.up = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(titleBg.r, titleBg.g, titleBg.b, 1f)));

        TextButton.TextButtonStyle inactiveTabStyle = new TextButton.TextButtonStyle();
        inactiveTabStyle.font = fonts.font12;
        inactiveTabStyle.fontColor = new Color(0.7f, 0.7f, 0.7f, 1f);
        inactiveTabStyle.up = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.22f, 0.28f, 0.55f, 1f)));

        TextButton hireTabBtn = new TextButton("Hire", tab == 0 ? activeTabStyle : inactiveTabStyle);
        hireTabBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                if (hireDialogTab != 0) showHireDialog(0);
            }
        });
        TextButton stratTabBtn = new TextButton("Strategy", tab == 1 ? activeTabStyle : inactiveTabStyle);
        stratTabBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                if (hireDialogTab != 1) showHireDialog(1);
            }
        });

        tabBarRow.add(hireTabBtn).width(90).height(28).padRight(4);
        tabBarRow.add(stratTabBtn).width(90).height(28);
        tabBarRow.add().expandX();
        inner.add(tabBarRow).fillX().row();

        // Separator
        Table sep = new Table();
        sep.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.2f, 0.2f, 0.2f, 1f))));
        inner.add(sep).fillX().height(2).row();

        // Content (scrollable)
        Table content = new Table();
        content.top();
        content.defaults().pad(8);
        if (tab == 0) {
            buildHireTab(content);
        } else {
            buildStrategyTab(content);
        }
        com.badlogic.gdx.scenes.scene2d.ui.ScrollPane hireScroll =
            new com.badlogic.gdx.scenes.scene2d.ui.ScrollPane(content);
        hireScroll.setScrollingDisabled(false, false);
        hireScroll.setFadeScrollBars(false);
        inner.add(hireScroll).grow().top().pad(8, 12, 12, 12).row();

        outer.add(inner).grow();

        // Fixed-size overlay (same approach as status screen)
        Table overlay = new Table();
        overlay.setFillParent(true);
        overlay.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0f, 0f, 0f, 0.85f))));
        overlay.add(outer).width(WORLD_WIDTH * 0.95f).height(WORLD_HEIGHT * 0.92f);

        hirePopup = overlay;
        stage.addActor(hirePopup);
        hirePopup.toFront();
    }

    private void buildHireTab(Table content) {
        content.top().left().pad(8);

        Label.LabelStyle nameStyle   = new Label.LabelStyle(fonts.font10, Color.WHITE);
        Label.LabelStyle salaryStyle = new Label.LabelStyle(fonts.font7, new Color(1f, 1f, 0f, 1f));
        Label.LabelStyle effStyle    = new Label.LabelStyle(fonts.font7, new Color(0.7f, 0.85f, 1f, 1f));
        Label.LabelStyle redStyle    = new Label.LabelStyle(fonts.font7, new Color(1f, 0.35f, 0.35f, 1f));
        Label.LabelStyle hiredLabel  = new Label.LabelStyle(fonts.font7, new Color(0.3f, 1f, 0.4f, 1f));

        Color cardBg     = new Color(0.18f, 0.24f, 0.52f, 1f);
        Color cardHiredBg = new Color(0.14f, 0.30f, 0.22f, 1f);

        TextButton.TextButtonStyle hireBtnStyle = new TextButton.TextButtonStyle();
        hireBtnStyle.font = fonts.font7;
        hireBtnStyle.fontColor = Color.WHITE;
        hireBtnStyle.up   = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.15f, 0.45f, 0.2f, 1f)));
        hireBtnStyle.down = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.1f, 0.35f, 0.15f, 1f)));

        TextButton.TextButtonStyle dismissBtnStyle = new TextButton.TextButtonStyle();
        dismissBtnStyle.font = fonts.font7;
        dismissBtnStyle.fontColor = new Color(1f, 0.7f, 0.7f, 1f);
        dismissBtnStyle.up   = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.5f, 0.12f, 0.12f, 1f)));
        dismissBtnStyle.down = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.4f, 0.08f, 0.08f, 1f)));

        for (int i = 0; i < AVAILABLE_BABYSITTERS.length; i++) {
            Babysitter bs = AVAILABLE_BABYSITTERS[i];
            Color bg = bs.hired ? cardHiredBg : cardBg;

            Table card = new Table();
            card.setBackground(new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(bg.r, bg.g, bg.b, bg.a))));
            card.pad(10);

            // Portrait
            Texture portrait = new Texture(Gdx.files.internal(bs.portraitFile));
            com.badlogic.gdx.scenes.scene2d.ui.Image portraitImg = new com.badlogic.gdx.scenes.scene2d.ui.Image(portrait);
            Table portraitFrame = new Table();
            portraitFrame.setBackground(new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(0.1f, 0.1f, 0.18f, 1f))));
            portraitFrame.pad(3);
            portraitFrame.add(portraitImg).width(64).height(100);
            card.add(portraitFrame).padRight(10).top();

            // Info column
            Table info = new Table();
            info.top().left();
            info.add(new Label(bs.name, nameStyle)).left().padBottom(4).row();
            info.add(new Label("Salary: $" + salaryOf(bs) + "/mo", salaryStyle)).left().padBottom(2).row();
            info.add(new Label("Efficiency: " + bs.efficiency + "  |  Hours: " + bs.workHours, effStyle)).left().padBottom(2).row();

            if (bs.hired) {
                info.add(new Label("ACTIVE", hiredLabel)).left().padBottom(4).row();
            }
            if (!bs.hired && hiringCostPenalty > 0) {
                info.add(new Label("Hiring fee: $" + hiringCostPenalty, redStyle)).left().padBottom(2).row();
            }

            // Buttons
            Table btnRow = new Table();
            if (bs.hired) {
                TextButton dismissBtn = new TextButton("Dismiss", dismissBtnStyle);
                dismissBtn.addListener(new ClickListener() {
                    @Override public void clicked(InputEvent event, float x, float y) {
                        dismissBabysitter(bs);
                        showHireDialog();
                    }
                });
                btnRow.add(dismissBtn).width(90).height(26).padRight(4);
            } else {
                TextButton hireBtn = new TextButton("Hire", hireBtnStyle);
                hireBtn.addListener(new ClickListener() {
                    @Override public void clicked(InputEvent event, float x, float y) {
                        if (player.kidsBalance < hiringCostPenalty) return;
                        player.kidsBalance -= hiringCostPenalty;
                        hireBabysitterAndRefresh(bs);
                    }
                });
                btnRow.add(hireBtn).width(90).height(26);
            }
            info.add(btnRow).left().padTop(4).row();

            card.add(info).top().expandX().fillX();
            content.add(card).expandX().fillX().pad(4);
            if ((i + 1) % 3 == 0) content.row();
        }
    }

    /** Dismiss a hired babysitter voluntarily (no penalty). */
    private void dismissBabysitter(Babysitter bs) {
        // Schemer T2 — BLACKMAIL_MATERIAL: they pay to leave quietly (once each, after a month of work)
        if (player.traitTree.has(Trait.BLACKMAIL_MATERIAL) && bs.monthsWorked >= 1 && !bs.blackmailed) {
            bs.blackmailed = true;
            int hush = (int) player.traitTree.schemer(2000);
            player.balance += hush;
            runLog.add(bs.name + " paid you $" + hush + " to leave quietly.");
        }
        List<Kid> orphanedKids = new ArrayList<>(bs.assignedKids);
        bs.assignedKids.clear();
        hires.remove(bs);
        bs.hired = false;
        bs.currentTarget = null;
        if (bs.actor != null) {
            bs.actor.cancelMovement();
            bs.actor.remove();
            bs.actor = null;
        }
        runLog.add(bs.name + " was dismissed.");
        for (Kid kid : orphanedKids) { assignKidToBabysitter(kid); }
    }

    /** Strategy tab: matrix of babysitter × kid assignments + task toggles per babysitter. */
    private void buildStrategyTab(Table content) {
        content.top().left().pad(12);

        Label.LabelStyle white10 = new Label.LabelStyle(fonts.font10, Color.WHITE);
        Label.LabelStyle white7  = new Label.LabelStyle(fonts.font7,  Color.WHITE);
        Label.LabelStyle yellow10 = new Label.LabelStyle(fonts.font10, new Color(1f, 1f, 0f, 1f));
        Label.LabelStyle headerStyle = new Label.LabelStyle(fonts.font7, new Color(0.75f, 0.82f, 1f, 1f));

        Color cardBg     = new Color(0.18f, 0.24f, 0.52f, 1f);
        Color cardBgAlt  = new Color(0.15f, 0.20f, 0.46f, 1f);
        Color sectionBg  = new Color(0.12f, 0.18f, 0.42f, 1f);

        if (hires.isEmpty()) {
            content.add(new Label("No babysitters hired yet.", white10)).pad(20);
            return;
        }

        java.util.List<Kid> aliveKids = new java.util.ArrayList<>();
        for (Kid kid : kids) { if (!kid.dead) aliveKids.add(kid); }

        if (aliveKids.isEmpty()) {
            content.add(new Label("No kids alive.", white10)).pad(20);
            return;
        }

        // One card per babysitter
        boolean even = false;
        for (Babysitter bs : hires) {
            even = !even;
            Color bg = even ? cardBg : cardBgAlt;

            Table card = new Table();
            card.setBackground(new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(bg.r, bg.g, bg.b, bg.a))));
            card.pad(10, 14, 10, 14);

            // ── Row 1: Name + stamina bar ──
            Table nameRow = new Table();
            nameRow.add(new Label(bs.name, yellow10)).left().expandX();

            // Stamina bar
            float maxStamina = bs.workHours * bs.efficiency;
            float ratio = maxStamina > 0 ? (float) bs.stamina / maxStamina : 0f;
            Table stamBar = new Table();
            Table stamBg = new Table();
            stamBg.setBackground(new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(0.1f, 0.1f, 0.15f, 1f))));
            Color barColor = ratio > 0.5f ? new Color(0.2f, 0.85f, 0.3f, 1f)
                           : ratio > 0.2f ? new Color(1f, 0.85f, 0.1f, 1f)
                           : new Color(1f, 0.25f, 0.2f, 1f);
            Table stamFill = new Table();
            stamFill.setBackground(new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(barColor.r, barColor.g, barColor.b, 1f))));
            stamBg.add(stamFill).width((int)(80 * ratio)).height(8).left().expand().fill();

            Label.LabelStyle stamLblStyle = new Label.LabelStyle(fonts.font7,
                ratio > 0.2f ? Color.WHITE : new Color(1f, 0.3f, 0.3f, 1f));
            nameRow.add(new Label("Stamina " + bs.stamina + "/" + (int)maxStamina, stamLblStyle)).padRight(6);
            nameRow.add(stamBg).width(80).height(8);
            card.add(nameRow).expandX().fillX().padBottom(8).row();

            // ── Row 2: Assigned Babies section ──
            Table assignSection = new Table();
            assignSection.setBackground(new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(sectionBg.r, sectionBg.g, sectionBg.b, 1f))));
            assignSection.pad(6, 10, 6, 10);

            assignSection.add(new Label("ASSIGNED BABIES", headerStyle)).left().expandX().colspan(99).padBottom(4).row();

            Table kidRow = new Table();
            for (Kid kid : aliveKids) {
                boolean assigned = bs.assignedKids.contains(kid);
                String shortName = kid.name.length() > 10 ? kid.name.substring(0, 9) + "." : kid.name;

                TextButton.TextButtonStyle cbStyle = new TextButton.TextButtonStyle();
                cbStyle.font = fonts.font7;
                cbStyle.up = new TextureRegionDrawable(new TextureRegion(
                    makeColorTexture(assigned ? 0.15f : 0.25f, assigned ? 0.40f : 0.25f, assigned ? 0.20f : 0.35f, 1f)));
                cbStyle.down = new TextureRegionDrawable(new TextureRegion(
                    makeColorTexture(0.3f, 0.3f, 0.45f, 1f)));
                cbStyle.fontColor = assigned ? new Color(0.3f, 1f, 0.4f, 1f) : new Color(0.5f, 0.5f, 0.5f, 1f);

                TextButton cb = new TextButton(shortName, cbStyle);
                Kid capturedKid = kid;
                cb.addListener(new ClickListener() {
                    @Override public void clicked(InputEvent e, float x, float y) {
                        if (bs.assignedKids.contains(capturedKid)) {
                            bs.unassignKid(capturedKid);
                        } else {
                            bs.assignKid(capturedKid);
                        }
                        showHireDialog(); // refresh
                    }
                });
                kidRow.add(cb).width(100).height(26).pad(2);
            }
            assignSection.add(kidRow).left().row();
            card.add(assignSection).expandX().fillX().padBottom(6).row();

            // ── Row 3: Task toggles ──
            Table taskSection = new Table();
            taskSection.setBackground(new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(sectionBg.r, sectionBg.g, sectionBg.b, 1f))));
            taskSection.pad(6, 10, 6, 10);

            taskSection.add(new Label("ALLOWED TASKS", headerStyle)).left().expandX().colspan(99).padBottom(4).row();

            Table taskRow = new Table();
            addStyledTaskToggle(taskRow, bs, "taskFeed",  bs.taskFeed,  "Feed");
            addStyledTaskToggle(taskRow, bs, "taskBathe", bs.taskBathe, "Bathe");
            addStyledTaskToggle(taskRow, bs, "taskSleep", bs.taskSleep, "Sleep");
            addStyledTaskToggle(taskRow, bs, "taskSpank", bs.taskSpank, "Spank");
            taskSection.add(taskRow).left().row();

            card.add(taskSection).expandX().fillX().row();

            content.add(card).expandX().fillX().padBottom(8).row();
        }
    }

    /** Adds a styled toggle button for a babysitter task. */
    private void addStyledTaskToggle(Table row, Babysitter bs, String taskField, boolean enabled, String label) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = fonts.font7;
        style.up = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(enabled ? 0.15f : 0.30f, enabled ? 0.40f : 0.15f, enabled ? 0.20f : 0.15f, 1f)));
        style.down = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.3f, 0.3f, 0.45f, 1f)));
        style.fontColor = enabled ? new Color(0.3f, 1f, 0.4f, 1f) : new Color(0.6f, 0.3f, 0.3f, 1f);

        TextButton btn = new TextButton(label + (enabled ? ": ON" : ": OFF"), style);
        btn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                switch (taskField) {
                    case "taskFeed":  bs.taskFeed  = !bs.taskFeed;  break;
                    case "taskBathe": bs.taskBathe = !bs.taskBathe; break;
                    case "taskSleep": bs.taskSleep = !bs.taskSleep; break;
                    case "taskSpank": bs.taskSpank = !bs.taskSpank; break;
                }
                showHireDialog(); // refresh
            }
        });
        row.add(btn).width(100).height(26).pad(2);
    }

    private void hireBabysitterAndRefresh(Babysitter babysitter) {
        hireBabysitterInternal(babysitter);
        showHireDialog(); // refresh dialog
    }

    private void hireBabysitterInternal(Babysitter babysitter) {
        if (babysitter.hired) return;
        babysitter.hired = true;
        babysitter.monthsWorked = 0;
        babysitter.unpaidLastMonth = false;

        // Investor T1 — INTERN_PROGRAM: first babysitter hired works for free, forever.
        // Investor T3 — HOSTILE_TAKEOVER: next babysitter hired also works for free (one-time).
        if (!player.internUsed && player.traitTree.has(Trait.INTERN_PROGRAM)) {
            babysitter.salary = 0;
            player.internUsed = true;
            runLog.add("Intern Program: " + babysitter.name + " works for free.");
        } else if (!player.hostileTakeoverUsed && player.traitTree.has(Trait.HOSTILE_TAKEOVER)) {
            babysitter.salary = 0;
            player.hostileTakeoverUsed = true;
            runLog.add("Hostile Takeover: " + babysitter.name + " works for free.");
        }

        hires.add(babysitter);
        Random random = new Random();
        float x = FLOOR_MIN_X + random.nextFloat() * (FLOOR_MAX_X - FLOOR_MIN_X);
        float y = FLOOR_MIN_Y + random.nextFloat() * (FLOOR_MAX_Y - FLOOR_MIN_Y);
        babysitter.actor = (babysitter.spritePaths != null)
            ? new BabysitterActor(x, y, babysitter.spritePaths[0], babysitter.spritePaths[1],
                                        babysitter.spritePaths[2], babysitter.spritePaths[3])
            : new BabysitterActor(x, y);
        if (babysitter.spriteDrawSize > 0) babysitter.actor.setSize(babysitter.spriteDrawSize, babysitter.spriteDrawSize);
        if (babysitter.spriteVisualHalfWidth > 0) babysitter.actor.setVisualHalfWidth(babysitter.spriteVisualHalfWidth);
        if (babysitter.spriteBottomPadding > 0) babysitter.actor.setVisualBottomPadding(babysitter.spriteBottomPadding);
        babysitter.actor.setOwner(babysitter);
        babysitter.actor.setObstacles(kids);
        babysitter.actor.setAutonomous(true);
        // Don't tint PixelLab sprites — they have their own intentional colours.
        if (babysitter.spritePaths == null) babysitter.actor.setColor(randomTintColor(random));
        stage.addActor(babysitter.actor);
        updateWalkSpeeds();
        // Auto-assign unassigned kids to this babysitter
        assignUnassignedKids(babysitter);
        GameLog.hire("Hired " + babysitter.name + " — assigned: " + babysitter.assignedKids.size() + " kids");
    }

    /** Assigns unassigned kids to the given babysitter (up to 2 by default, 3 with OUTSOURCE). */
    private void assignUnassignedKids(Babysitter babysitter) {
        int assigned = 0;
        int cap = player.traitTree.has(Trait.OUTSOURCE) ? 3 : 2;
        for (Kid kid : kids) {
            if (assigned >= cap) break;
            if (kid.dead) continue;
            boolean alreadyAssigned = false;
            for (Babysitter bs : hires) {
                if (bs.assignedKids.contains(kid)) { alreadyAssigned = true; break; }
            }
            if (!alreadyAssigned) {
                babysitter.assignKid(kid);
                assigned++;
            }
        }
    }

    /** Assigns a kid to the first hired babysitter with capacity (2 default, 3 with OUTSOURCE). */
    private void assignKidToBabysitter(Kid kid) {
        int cap = player.traitTree.has(Trait.OUTSOURCE) ? 3 : 2;
        for (Babysitter bs : hires) {
            if (bs.assignedKids.size() < cap) {
                bs.assignKid(kid);
                GameLog.ai("Assigned " + kid.name + " to " + bs.name);
                return;
            }
        }
    }

    @Override
    public void render(float delta) {
        if (audioManager != null) audioManager.update(delta);

        if ((Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.BACK)) && !escMenuOpen) {
            showEscMenu();
        }

        // Event timer — scaled by game speed
        if (!isPaused) {
            eventTimer += delta * speedMultiplier;
            if (eventTimer >= nextEventTime && !eventPool.isEmpty()) {
                eventTimer = 0f;
                nextEventTime = EVENT_MIN_INTERVAL + new Random().nextFloat() * (EVENT_MAX_INTERVAL - EVENT_MIN_INTERVAL);
                GameEvent event;
                // Investor T1 — LUCKY_BREAK: first Elon event of the run is always positive.
                if (!player.luckyBreakUsed && player.traitTree.has(Trait.LUCKY_BREAK)) {
                    player.luckyBreakUsed = true;
                    event = buildLuckyBreakEvent();
                } else {
                    event = eventPool.get(eventPoolIndex % eventPool.size());
                    eventPoolIndex++;
                }
                dialogs.showEventDialog(stage, applyEventTraits(event));
            }
        }

        // Investor T3 — MARKET_MANIPULATION: press M to trigger a favorable event (90-day CD).
        if (!isPaused
                && player.traitTree.has(Trait.MARKET_MANIPULATION)
                && Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.M)) {
            if (player.marketManipulationCd <= 0) {
                player.marketManipulationCd = 90;
                dialogs.showEventDialog(stage, applyEventTraits(buildMarketManipulationEvent()));
                runLog.add("Market Manipulation: triggered a favorable event (90d CD).");
            } else {
                runLog.add("Market Manipulation on cooldown: " + player.marketManipulationCd + "d left.");
            }
        }

        if (!isPaused) {
            elapsedTime += delta * speedMultiplier;
            if (elapsedTime >= 1) {
                currentDate = currentDate.plusDays(1);
                daysPassed++;
                elapsedTime = 0;
                updateDay();
                updateMonth();
                if (daysPassed >= TOTAL_DAYS) {
                    lastDaysPassed = daysPassed;
                    ((Game) Gdx.app.getApplicationListener()).setScreen(new GameOverScreen());
                }
            }

            // Baby spawn timer (affected by game speed) - max 10 babies
            babySpawnTimer += delta * speedMultiplier;
            if (babySpawnTimer >= nextBabySpawnTime && kids.size() < maxKids()) {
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

        // Update Command Bar
        int dayOfMonth = currentDate.getDayOfMonth();
        boolean isPayday = dayOfMonth == 1;
        boolean isPaydayEve = dayOfMonth >= 28;
        if (isPayday) {
            dayLabel.setText("PAYDAY!  Day " + daysPassed + " / " + TOTAL_DAYS);
            dayLabel.setColor(0.2f, 1f, 0.3f, 1f);
        } else if (isPaydayEve) {
            dayLabel.setText("Day " + daysPassed + " / " + TOTAL_DAYS + "  $soon");
            dayLabel.setColor(1f, 0.85f, 0.1f, 1f);
        } else {
            dayLabel.setText("Day " + daysPassed + " / " + TOTAL_DAYS);
            dayLabel.setColor(1f, 1f, 0f, 1f);
        }
        boolean earlyRetirement = player.traitTree.has(Trait.EARLY_RETIREMENT);
        String goalLabel = earlyRetirement ? "$500k" : "$750k";
        progressLabel.setText("Retire at: " + formatMoney(player.balance) + " / " + goalLabel);
        kidsBalanceLabel.setText("Budget: " + formatMoney(player.kidsBalance));
        updateFulfillmentBar();
        updateNextEventLabel();

        // Position budget tooltip above the HUD bar and bring to front
        if (kidsBudgetTooltip != null && kidsBudgetTooltip.isVisible()) {
            updateBudgetTooltip();
            com.badlogic.gdx.math.Vector2 pos = kidsBalanceLabel.localToStageCoordinates(new com.badlogic.gdx.math.Vector2(0, 0));
            kidsBudgetTooltip.pack();
            kidsBudgetTooltip.setPosition(pos.x, pos.y - kidsBudgetTooltip.getHeight() - 6);
            kidsBudgetTooltip.toFront();
        }

        // Highlight active speed button
        for (int i = 0; i < speedButtons.size(); i++) {
            boolean active = SPEED_OPTIONS[i] == speedMultiplier;
            speedButtons.get(i).getStyle().up = active ? speedBgActive : speedBgNormal;
            speedButtons.get(i).getLabel().setColor(active ? new Color(0.1f, 0.1f, 0.1f, 1f) : new Color(1f, 1f, 0f, 1f));
        }

        // Check win condition: retirement fund (750k default, 500k with EARLY_RETIREMENT)
        int winThreshold = player.traitTree.has(Trait.EARLY_RETIREMENT) ? 500000 : 750000;
        if (player.balance >= winThreshold && !isPaused) {
            isPaused = true;
            Game game = (Game) Gdx.app.getApplicationListener();
            dialogs.showWinDialog(stage, () -> game.setScreen(new MainMenuScreen(game)));
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        float bgX = camera.position.x - camera.viewportWidth / 2;
        float bgY = camera.position.y - camera.viewportHeight / 2;
        batch.draw(background, bgX, bgY, camera.viewportWidth, camera.viewportHeight);
        batch.end();

        if (statsPopup != null && statsKid != null) updateStatsPanel();

        // Update conditional button tints (locked = dark, unlocked = normal)
        if (socializeBtn != null) {
            boolean canSocialize = kids.stream().filter(k -> !k.dead).count() >= 2;
            Color tint = canSocialize ? Color.WHITE : new Color(0.3f, 0.3f, 0.3f, 1f);
            socializeBtn.getImage().setColor(tint);
        }
        if (videogameBtn != null) {
            Color tint = KidsActions.videoGameUnlocked ? Color.WHITE : new Color(0.3f, 0.3f, 0.3f, 1f);
            videogameBtn.getImage().setColor(tint);
        }

        // Keep queue display anchored below action popup when dragged
        if (queueDisplay != null && actionPopup != null) {
            queueDisplay.setPosition(
                Math.max(0, actionPopup.getX()),
                Math.max(0, actionPopup.getY() - queueDisplay.getHeight() - 2));
        }

        // Keep action popup on top — but yield to modals (hire/stats)
        boolean modalOpen = hirePopup != null || statsPopup != null;
        if (actionPopup != null && !modalOpen) {
            actionPopup.toFront();
            if (queueDisplay != null) queueDisplay.toFront();

            // Reduce opacity when a kid or babysitter is underneath the popup
            float px = actionPopup.getX(), py = actionPopup.getY();
            float pw = actionPopup.getWidth(), ph = actionPopup.getHeight();
            boolean overlaps = false;
            for (Kid k : kids) {
                if (!k.dead && rectsOverlap(px, py, pw, ph, k.getX(), k.getY(), k.getWidth(), k.getHeight())) {
                    overlaps = true;
                    break;
                }
            }
            if (!overlaps && babysitterActor != null) {
                overlaps = rectsOverlap(px, py, pw, ph,
                    babysitterActor.getX(), babysitterActor.getY(),
                    babysitterActor.getWidth(), babysitterActor.getHeight());
            }
            if (!overlaps) {
                for (Babysitter bs : hires) {
                    if (bs.actor != null && rectsOverlap(px, py, pw, ph,
                            bs.actor.getX(), bs.actor.getY(),
                            bs.actor.getWidth(), bs.actor.getHeight())) {
                        overlaps = true;
                        break;
                    }
                }
            }
            popupAlpha = overlaps ? 0.8f : 1.0f;
        }

        stage.act(delta);

        // Y-sort world actors; push UI overlays (Tables) to the top of the draw order
        stage.getRoot().getChildren().sort((a, b) -> {
            boolean aWorld = (a instanceof Kid || a instanceof KidGhost || a instanceof BabysitterActor || a instanceof ActionIndicator || a instanceof NecessityIcon);
            boolean bWorld = (b instanceof Kid || b instanceof KidGhost || b instanceof BabysitterActor || b instanceof ActionIndicator || b instanceof NecessityIcon);
            // UI overlays always draw on top of world actors
            if (aWorld && !bWorld) return -1;
            if (!aWorld && bWorld) return 1;
            // Among world actors: lower Y = closer to camera = drawn later (on top)
            if (aWorld && bWorld) return Float.compare(b.getY(), a.getY());
            return 0;
        });

        if (popupAlpha < 1f && actionPopup != null) {
            actionPopup.setVisible(false);
            if (queueDisplay != null) queueDisplay.setVisible(false);
        }
        stage.draw();
        if (popupAlpha < 1f && actionPopup != null) {
            actionPopup.setVisible(true);
            if (queueDisplay != null) queueDisplay.setVisible(true);
            drawPopupWithFbo();
        }

        if (softwareCursor != null) softwareCursor.render(camera);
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

            // Income first, then pay salaries
            player.kidsBalance += kidsBudgetIncome();
            player.balance += player.salary;

            List<Babysitter> unpaid = new ArrayList<>();
            for (Babysitter hire : hires) {
                hire.monthsWorked++;
                int pay = salaryOf(hire);
                if (player.kidsBalance >= pay) {
                    player.kidsBalance -= pay;
                    hire.unpaidLastMonth = false;
                } else if (player.traitTree.has(Trait.THICK_SKIN) && !hire.unpaidLastMonth) {
                    // Schemer T1 — THICK_SKIN: they wait one more month
                    hire.unpaidLastMonth = true;
                    runLog.add(hire.name + " wasn't paid, but agreed to wait one more month.");
                } else {
                    unpaid.add(hire);
                }
            }
            if (!unpaid.isEmpty()) {
                fireBabysittersForNonPayment(unpaid);
            }

            // Creative Accounting (Schemer): skim $500/mo from kids budget to personal savings
            // Embezzlement Ring scales this to $2k/mo.
            if (player.traitTree.has(Trait.CREATIVE_ACCOUNTING)) {
                float skim = player.traitTree.schemer(player.traitTree.has(Trait.EMBEZZLEMENT_RING) ? 2000f : 500f);
                float stolen = Math.min(skim, player.kidsBalance);
                player.kidsBalance -= stolen;
                player.balance += stolen;
            }

            // Side Hustle (Investor): earn $400 per living kid per month
            if (player.traitTree.has(Trait.SIDE_HUSTLE)) {
                int living = 0;
                for (Kid k : kids) if (!k.dead) living++;
                player.balance += 400 * living;
            }

            // Trust Fund (Investor Tier 3): each living kid generates $500/mo passive income
            if (player.traitTree.has(Trait.TRUST_FUND)) {
                int living = 0;
                for (Kid k : kids) if (!k.dead) living++;
                player.balance += 500 * living;
            }

            // Crowd Control (Nurturer Tier 3): each living kid adds $200/mo to the kids budget
            if (player.traitTree.has(Trait.CROWD_CONTROL)) {
                for (Kid k : kids) if (!k.dead) player.kidsBalance += 200;
            }

            // Phantom Employee: fake payroll pockets $1k/mo
            if (player.traitTree.has(Trait.PHANTOM_EMPLOYEE)) {
                player.balance += player.traitTree.schemer(1000);
            }

            // Investor T2 — PERFORMANCE_REVIEW: each babysitter gains +1 permanent stamina/month.
            if (player.traitTree.has(Trait.PERFORMANCE_REVIEW)) {
                for (Babysitter hire : hires) hire.permanentStaminaBonus += 1;
            }

            // Child Labor: kids with >80 submission generate $300/mo
            if (player.traitTree.has(Trait.CHILD_LABOR)) {
                for (Kid k : kids) if (!k.dead && k.submission > 80) player.balance += player.traitTree.schemer(300);
            }

            // Budget Analyst: unspent kids budget grows +8%/mo
            if (player.traitTree.has(Trait.BUDGET_ANALYST) && player.kidsBalance > 0) {
                player.kidsBalance *= 1.08f;
            }

            // Compound Interest: unspent kids budget earns +5%/mo
            if (player.traitTree.has(Trait.COMPOUND_INTEREST) && player.kidsBalance > 0) {
                player.kidsBalance *= 1.05f;
            }

            // Portfolio Growth: personal savings grow +3%/mo
            if (player.traitTree.has(Trait.PORTFOLIO_GROWTH) && player.balance > 0) {
                player.balance *= 1.03f;
            }
        }
    }

    private float getRandomSpawnInterval() {
        Random random = new Random();
        return MIN_SPAWN_INTERVAL + random.nextFloat() * (MAX_SPAWN_INTERVAL - MIN_SPAWN_INTERVAL);
    }

    /** CROWD_CONTROL raises the kid limit from 10 to 13. */
    private int maxKids() {
        return player.traitTree.has(Trait.CROWD_CONTROL) ? 13 : 10;
    }

    /** ASSEMBLY_LINE: player and hired babysitters walk 60% faster. */
    private void updateWalkSpeeds() {
        float speed = player.traitTree.has(Trait.ASSEMBLY_LINE) ? 1.6f : 1f;
        babysitterActor.setSpeedMultiplier(speed);
        for (Babysitter hire : hires) {
            if (hire.actor != null) hire.actor.setSpeedMultiplier(speed);
        }
    }

    /** MIRACLE_WORKER: asks whether to spend the run's only revive on this kid. */
    private void offerMiracle(Kid kid) {
        dialogs.showEventDialog(stage, new GameEvent(
            "Miracle Worker",
            kid.name + " is gone.\n\n" +
            "You can bring one kid back per run.\n" +
            "Is this the one?",
            new EventChoice("Bring " + kid.name + " back", kid.name + " came back. Nobody asks how.", () -> {
                player.miracleUsed = true;
                kid.revive();
                boolean assigned = false;
                for (Babysitter bs : hires) if (bs.assignedKids.contains(kid)) assigned = true;
                if (!assigned) assignKidToBabysitter(kid);
            }),
            new EventChoice("Save it for another kid", null, () -> onKidDied(kid))
        ));
    }

    private void updateDay() {
        // No longer spawn babies monthly - only via timer

        // Investor T3 — MARKET_MANIPULATION cooldown ticks down once per in-game day.
        if (player.marketManipulationCd > 0) player.marketManipulationCd--;

        if (player.blackMarketCd > 0) player.blackMarketCd--;

        boolean hrExpert = player.traitTree.has(Trait.HR_EXPERT);
        for (Babysitter hire : hires) {
            hire.resetStamina();
            // Investor T2 — HR_EXPERT: babysitters start with +3 stamina each day.
            if (hrExpert) hire.stamina += 3;
        }
        boolean miracleOffered = false; // holds back the game-over checks until the player answers
        for (Kid kid : kids) {
            boolean wasDeadBefore = kid.dead;
            boolean hadSecondWind = kid.secondWindUsed;
            KidStatus triggered = kid.passDay();

            // Fear Factor (Schemer): +3 submission per day passively
            if (!kid.dead && player.traitTree.has(Trait.FEAR_FACTOR)) {
                kid.submission = Math.min(100, kid.submission + Math.round(player.traitTree.schemer(3)));
            }

            // Show dark comedy events when a new status is triggered
            if (triggered != null) {
                handleStatusTrigger(kid, triggered);
            }

            if (kid.secondWindUsed && !hadSecondWind) {
                showFloatingLabel(kid, kid.name + " got a second wind!");
                runLog.add(kid.name + " nearly died, but got a second wind.");
            }

            if (!wasDeadBefore && kid.dead && !miracleOffered && !player.miracleUsed
                    && player.traitTree.has(Trait.MIRACLE_WORKER)) {
                miracleOffered = true;
                offerMiracle(kid);
                continue;
            }

            // Kid just died this day — apply trait-based money effects.
            if (!wasDeadBefore && kid.dead) {
                onKidDied(kid);
            }

            // Free spawn slot when kid dies
            if (kid.dead && kid.spawnSlot >= 0 && kid.spawnSlot < spawnSlotUsed.length && spawnSlotUsed[kid.spawnSlot]) {
                spawnSlotUsed[kid.spawnSlot] = false;
            }

            checkOnlyChildDead(kid);
        }

        if (!miracleOffered && areAllKidsDead()) {
            lastDaysPassed = daysPassed;
            dialogs.showEveryKidDiedDialog(stage,
                    () -> ((Game) Gdx.app.getApplicationListener()).setScreen(new GameOverScreen()));
        }

        // Fulfillment bar fill: based on living kids at 100% happiness.
        player.traitTree.advanceFulfillment(countMaxHappyKids());
        if (player.traitTree.isFull() && player.traitTree.canPickMore()) {
            player.traitTree.fulfillment = 0f;
            openTraitUnlockDialog();
        }
    }

    private void handleStatusTrigger(Kid kid, KidStatus triggered) {
        switch (triggered) {
            case SELF_HARMING:
                showFloatingLabel(kid, kid.name + triggered.flavorSuffix);
                runLog.add(kid.name + " started self-harming (happiness too low for too long).");
                break;

            case DIAGNOSED_AUTISM:
                dialogs.showEventDialog(stage, new GameEvent(
                    triggered.title,
                    kid.name + triggered.flavorSuffix + "\n\n" +
                    "Socialize now costs 2x and gives\n" +
                    "half the social bonus.\n" +
                    "Mental health stays high though —\n" +
                    "they're fine, just unreachable.",
                    new EventChoice("\"He lined up all his toys by color.\"", null, () -> {})
                ));
                runLog.add(kid.name + " has been formally assessed. The iPad did not help.");
                break;

            case INCEL:
                dialogs.showEventDialog(stage, new GameEvent(
                    triggered.title,
                    kid.name + triggered.flavorSuffix + "\n\n" +
                    "Happiness is now permanently\n" +
                    "capped at 40. Submission randomly\n" +
                    "spikes — obedient but seething.",
                    new EventChoice("\"I didn't say anything.\"", null, () -> {})
                ));
                runLog.add(kid.name + " has opinions about women now. Happiness capped at 40.");
                break;

            case SUICIDE:
                dialogs.showEventDialog(stage, new GameEvent(
                    triggered.title,
                    kid.name + triggered.flavorSuffix + "\n\n" +
                    "Babysitter comment:\n" +
                    "\"I saw the signs. I just didn't\n" +
                    "care enough.\"",
                    new EventChoice("...", null, () -> {})
                ));
                runLog.add(kid.name + " left a note. It was mostly complaints about you.");
                break;

            default:
                break;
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

    // Smart thresholds: act when the stat drops by the amount the action restores
    // Feed: +20 hunger → act at 80.  Spank: +20 submission → act at 80.
    // Bathe: sets hygiene=100 → act at 60.  Sleep: sets energy=100 → act at 50.
    private static final int THRESH_HUNGER     = 80;
    private static final int THRESH_SUBMISSION = 80;
    private static final int THRESH_HYGIENE    = 60;
    private static final int THRESH_ENERGY     = 50;

    private void makeHiresTakeCareOfKids() {
        for (Babysitter hire : hires) {
            if (hire.actor == null) continue;

            // Clean up dead kids from assignments
            hire.cleanupAssignments();

            // Already doing something — don't interrupt (but detect stuck state)
            if (hire.actor.isPerformingAction()) {
                // Safety net: if no assigned kid actually has an action indicator running,
                // the babysitter got stuck (e.g. indicator was cleared by another babysitter).
                boolean anyKidHasAction = false;
                for (Kid k : hire.assignedKids) {
                    if (!k.dead && k.isBeingHelped()) { anyKidHasAction = true; break; }
                }
                if (!anyKidHasAction) {
                    GameLog.ai(hire.name + " — UNSTUCK (was performing but no kid has active indicator)");
                    hire.actor.setPerformingAction(false);
                } else {
                    GameLog.ai(hire.name + " — busy (performing action)");
                    continue;
                }
            }
            if (hire.actor.isMoving()) {
                GameLog.ai(hire.name + " — busy (walking to " + (hire.currentTarget != null ? hire.currentTarget.name : "target") + ")");
                continue;
            }

            // Out of stamina — idle until next day
            if (!hire.hasStamina()) {
                GameLog.ai(hire.name + " — no stamina (" + hire.stamina + ")");
                continue;
            }

            GameLog.ai(hire.name + " — idle, stamina=" + hire.stamina + ", assigned=" + hire.assignedKids.size() + " kids");

            // Find the most urgent assigned kid that needs help
            Kid targetKid = null;
            int maxUrgency = 0;

            for (Kid kid : hire.assignedKids) {
                if (kid.dead || kid.isBeingHelped()) continue;
                int urgency = hireUrgency(hire, kid);
                GameLog.ai("  " + kid.name + ": hunger=" + kid.hunger + " energy=" + kid.energy
                    + " hygiene=" + kid.higiene + " submission=" + kid.submission + " health=" + kid.health + " → urgency=" + urgency);
                if (urgency > maxUrgency) {
                    maxUrgency = urgency;
                    targetKid = kid;
                }
            }

            if (targetKid == null || maxUrgency == 0) {
                GameLog.ai(hire.name + " — no kid needs help");
                continue;
            }

            hire.currentTarget = targetKid;

            Kid kid = targetKid;
            float kidCenterX = kid.getX() + kid.getWidth() / 2;
            float kidCenterY = kid.getY() + kid.getHeight() / 2;

            hire.actor.moveToAndDo(kidCenterX, kidCenterY, () -> {
                hire.currentTarget = null;
                if (kid.dead || kid.isBeingHelped()) return;
                if (!hire.hasStamina()) return; // ran out while walking
                hireBestAction(hire, kid);
            });
        }
    }

    /** Urgency score based on smart thresholds and enabled tasks. Returns 0 if kid needs nothing. */
    private int hireUrgency(Babysitter hire, Kid kid) {
        int u = 0;
        // Energy 0 is an emergency — blocks all other actions
        if (hire.taskSleep && kid.energy == 0) u += 50;
        // Submission below 30 blocks actions — also urgent
        if (hire.taskSpank && kid.submission < 30) u += 40;
        // Normal thresholds — all weighted equally (deficit below threshold)
        if (hire.taskFeed  && kid.hunger     <= THRESH_HUNGER)     u += (THRESH_HUNGER - kid.hunger);
        if (hire.taskBathe && kid.higiene    <= THRESH_HYGIENE)    u += (THRESH_HYGIENE - kid.higiene);
        if (hire.taskSleep && kid.energy     <= THRESH_ENERGY && kid.energy > 0)
            u += (THRESH_ENERGY - kid.energy);
        if (hire.taskSpank && kid.submission <= THRESH_SUBMISSION && kid.submission >= 30)
            u += (THRESH_SUBMISSION - kid.submission);
        u += playUrgency(kid);
        return u;
    }

    /** Schemer T2 — PUPPET_MASTER: babysitters also play with kids at 80 happiness or less. */
    private int playUrgency(Kid kid) {
        if (!player.traitTree.has(Trait.PUPPET_MASTER)) return 0;
        if (kid.happiness > 80 || kid.happiness >= kid.happinessLimit()) return 0;
        if (kid.energy == 0 || kid.submission < 30) return 0; // the kid would refuse
        if (player.kidsBalance < KidsActions.applyCostTraits(KidsActions.playWithPrice)) return 0;
        return (100 - kid.happiness) / 2;
    }

    /** Picks the most critical enabled action for the kid and performs it. Consumes 1 stamina.
     *  Emergencies (energy=0, submission<30) are handled first.
     *  Otherwise, picks the stat that's furthest below its threshold. */
    private void hireBestAction(Babysitter hire, Kid kid) {
        // Emergency: exhausted blocks all other actions
        if (hire.taskSleep && kid.energy == 0) {
            doHireAction(hire, kid, "Sleep", KidsActions.sleepTime, () -> KidsActions.putToSleep(kid));
            return;
        }
        // Emergency: too rebellious to cooperate
        if (hire.taskSpank && kid.submission < 30) {
            doHireAction(hire, kid, "Spank", KidsActions.spankTime, () -> KidsActions.spank(kid));
            return;
        }

        // Normal: pick the stat furthest below its threshold
        String bestAction = null;
        int worstDeficit = 0;

        if (hire.taskFeed && kid.hunger <= THRESH_HUNGER) {
            int deficit = THRESH_HUNGER - kid.hunger;
            if (deficit > worstDeficit) { worstDeficit = deficit; bestAction = "feed"; }
        }
        if (hire.taskBathe && kid.higiene <= THRESH_HYGIENE) {
            int deficit = THRESH_HYGIENE - kid.higiene;
            if (deficit > worstDeficit) { worstDeficit = deficit; bestAction = "bathe"; }
        }
        if (hire.taskSleep && kid.energy <= THRESH_ENERGY) {
            int deficit = THRESH_ENERGY - kid.energy;
            if (deficit > worstDeficit) { worstDeficit = deficit; bestAction = "sleep"; }
        }
        if (hire.taskSpank && kid.submission <= THRESH_SUBMISSION) {
            int deficit = THRESH_SUBMISSION - kid.submission;
            if (deficit > worstDeficit) { worstDeficit = deficit; bestAction = "spank"; }
        }
        if (playUrgency(kid) > worstDeficit) bestAction = "play";

        if (bestAction == null) return;

        switch (bestAction) {
            case "feed":
                doHireAction(hire, kid, "Feed", KidsActions.feedTime, () -> KidsActions.feed(kid));
                break;
            case "bathe":
                doHireAction(hire, kid, "Bathe", KidsActions.batheTime, () -> KidsActions.bathe(kid));
                break;
            case "sleep":
                doHireAction(hire, kid, "Sleep", KidsActions.sleepTime, () -> KidsActions.putToSleep(kid));
                break;
            case "play":
                doHireAction(hire, kid, "Play", KidsActions.playTime, () -> KidsActions.playWith(kid));
                break;
            case "spank":
                doHireAction(hire, kid, "Spank", KidsActions.spankTime, () -> KidsActions.spank(kid));
                break;
        }
    }

    /** Helper: performs a hired babysitter action with indicator, stamina cost, and cleanup.
     *  When the action completes, immediately triggers a new AI evaluation so there's no idle gap. */
    private void doHireAction(Babysitter hire, Kid kid, String iconKey, float duration, Runnable action) {
        GameLog.ai(hire.name + " → " + iconKey + " on " + kid.name + " (stamina left: " + (hire.stamina - 1) + ")");
        hire.actor.setPerformingAction(true);
        hire.useStamina();
        duration = KidsActions.hireActionTime(kid, iconKey, duration);
        kid.showActionIndicator(actionIcons.get(iconKey), stage, duration, () -> {
            action.run();
            if (hire.actor != null) hire.actor.setPerformingAction(false);
            // Immediately re-evaluate so this babysitter picks up next task with zero delay
            makeHiresTakeCareOfKids();
        });
    }

    private boolean rectsOverlap(float ax, float ay, float aw, float ah,
                                  float bx, float by, float bw, float bh) {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by;
    }

    /** Renders the action popup (and queue) to an FBO at full opacity, then blits
     *  it to the screen at {@code popupAlpha}. This avoids the nested-Table alpha
     *  compounding that occurs with Scene2D's setColor propagation. */
    private void drawPopupWithFbo() {
        float fx = actionPopup.getX();
        float fy = actionPopup.getY();
        float fw = actionPopup.getWidth();
        float fh = actionPopup.getHeight();
        if (queueDisplay != null) {
            float qh = queueDisplay.getHeight();
            fy -= qh + 2;
            fh += qh + 2;
        }
        int iw = Math.max(1, Math.round(fw));
        int ih = Math.max(1, Math.round(fh));

        if (popupFbo == null || popupFbo.getWidth() != iw || popupFbo.getHeight() != ih) {
            if (popupFbo != null) popupFbo.dispose();
            popupFbo = new FrameBuffer(Pixmap.Format.RGBA8888, iw, ih, false);
        }

        // Render popup + queue into FBO at full opacity
        popupFbo.begin();
        Gdx.gl.glClearColor(0, 0, 0, 0);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        popupBatch.setProjectionMatrix(new Matrix4().setToOrtho2D(fx, fy, fw, fh));
        popupBatch.begin();
        if (queueDisplay != null) queueDisplay.draw(popupBatch, 1f);
        actionPopup.draw(popupBatch, 1f);
        popupBatch.end();
        popupFbo.end();

        // Blit FBO to screen at target alpha (Y-flip: OpenGL FBO origin is bottom-left)
        TextureRegion region = new TextureRegion(popupFbo.getColorBufferTexture());
        region.flip(false, true);
        popupBatch.setProjectionMatrix(camera.combined);
        popupBatch.begin();
        popupBatch.setColor(1f, 1f, 1f, popupAlpha);
        popupBatch.draw(region, fx, fy, fw, fh);
        popupBatch.setColor(Color.WHITE);
        popupBatch.end();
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
            lastDaysPassed = daysPassed;
            dialogs.showOnlyChildDeadDialog(stage,
                    () -> ((Game) Gdx.app.getApplicationListener()).setScreen(new GameOverScreen()));
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        softwareCursor = new SoftwareCursor();
        if (shouldLoad) {
            shouldLoad = false;
            isPaused = false;
            loadGame();
        } else {
            isPaused = true;
            Gdx.app.postRunnable(() -> {
                dialogs.showArchetypeSelectionDialog(stage, (arc) -> {
                    player.traitTree.archetype = arc;
                    applyArchetypeStartEffects();
                    // Show 3 randomized Tier-1 options instead of all 7.
                    List<Trait> starterOptions = pickRandomTraits(player.traitTree.tierOneOptions(), 3);
                    dialogs.showTraitPickerDialog(stage, "Pick Your Starter Trait",
                            starterOptions, (trait) -> {
                        player.traitTree.pick(trait);
                        applyInstantTraitEffects(trait);
                        Kid genKid = spawnBaby();
                        dialogs.showInitDialog(stage, genKid.name);
                    });
                });
            });
        }
    }

    /** One-shot effects applied when an archetype is chosen (before traits). */
    private void applyArchetypeStartEffects() {
        applyArchetypeSprite(player.traitTree.archetype);
    }

    private void applyArchetypeSprite(Archetype arc) {
        if (arc == null) return;
        String[][] paths = archetypeSpritePaths(arc);
        if (paths == null) return;
        float cx = babysitterActor.getX() + babysitterActor.getWidth() / 2f;
        float cy = babysitterActor.getY() + babysitterActor.getHeight() / 2f;
        stage.getRoot().removeActor(babysitterActor);
        babysitterActor = new BabysitterActor(cx - 125f, cy - 125f, paths[0], paths[1], paths[2], paths[3]);
        babysitterActor.setSize(250f, 250f);
        babysitterActor.setVisualHalfWidth(56f);
        babysitterActor.setVisualBottomPadding(50f);
        babysitterActor.setObstacles(kids);
        stage.addActor(babysitterActor);
    }

    private static String[][] archetypeSpritePaths(Archetype arc) {
        switch (arc) {
            case INVESTOR:
                return new String[][] {
                    { "babysitters/investor/south/idle.png", "babysitters/investor/south/walk_0.png", "babysitters/investor/south/walk_1.png", "babysitters/investor/south/walk_2.png", "babysitters/investor/south/walk_3.png", "babysitters/investor/south/walk_4.png", "babysitters/investor/south/walk_5.png" },
                    { "babysitters/investor/north/idle.png", "babysitters/investor/north/walk_0.png", "babysitters/investor/north/walk_1.png", "babysitters/investor/north/walk_2.png", "babysitters/investor/north/walk_3.png", "babysitters/investor/north/walk_4.png", "babysitters/investor/north/walk_5.png" },
                    { "babysitters/investor/west/idle.png",  "babysitters/investor/west/walk_0.png",  "babysitters/investor/west/walk_1.png",  "babysitters/investor/west/walk_2.png",  "babysitters/investor/west/walk_3.png",  "babysitters/investor/west/walk_4.png",  "babysitters/investor/west/walk_5.png"  },
                    { "babysitters/investor/east/idle.png",  "babysitters/investor/east/walk_0.png",  "babysitters/investor/east/walk_1.png",  "babysitters/investor/east/walk_2.png",  "babysitters/investor/east/walk_3.png",  "babysitters/investor/east/walk_4.png",  "babysitters/investor/east/walk_5.png"  },
                };
            default:
                return null; // use default hand-drawn sprite
        }
    }


    /** Shuffle + take up to N from the given trait list (leaves the input untouched). */
    private static List<Trait> pickRandomTraits(List<Trait> pool, int n) {
        List<Trait> copy = new ArrayList<>(pool);
        java.util.Collections.shuffle(copy);
        return copy.subList(0, Math.min(n, copy.size()));
    }

    /** LUCKY_BREAK: always-positive event shown as the very first event of the run. */
    private static GameEvent buildLuckyBreakEvent() {
        return new GameEvent(
            "Lucky Break",
            "An old college friend calls with a hot\n" +
            "investment tip. They owe you one.\n" +
            "Either way, you come out ahead.",
            new EventChoice("Pocket the gains  [+$5,000 savings]",
                "Lucky Break: pocketed $5,000 savings.",
                () -> PlayScreen.player.balance += 5000),
            new EventChoice("Reinvest in the kids  [+$3,000 budget]",
                "Lucky Break: reinvested, +$3,000 budget.",
                () -> PlayScreen.player.kidsBalance += 3000)
        );
    }

    /** MARKET_MANIPULATION: on-demand favorable event (90-day cooldown). */
    private static GameEvent buildMarketManipulationEvent() {
        return new GameEvent(
            "Market Manipulation",
            "A whisper in the right ear moves the tape.\n" +
            "You've timed a trade perfectly.\n" +
            "The SEC is... looking elsewhere.",
            new EventChoice("Cash out  [+$6,000 savings]",
                "Market Manipulation: cashed out $6,000.",
                () -> PlayScreen.player.balance += 6000),
            new EventChoice("Funnel it through the kids budget  [+$4,000 budget]",
                "Market Manipulation: $4,000 into kids budget.",
                () -> PlayScreen.player.kidsBalance += 4000)
        );
    }

    /**
     * Wrap event choices with Investor trait effects:
     *  - HIGH_ROLLER (T3): double net balance / kidsBalance delta of each choice.
     *  - FRIENDS_HIGH_PLACES (T3): prepend a one-time "veto" choice.
     */
    private GameEvent applyEventTraits(GameEvent e) {
        EventChoice[] choices = e.choices;

        if (player.traitTree.has(Trait.HIGH_ROLLER)) {
            EventChoice[] doubled = new EventChoice[choices.length];
            for (int i = 0; i < choices.length; i++) {
                final EventChoice c = choices[i];
                doubled[i] = new EventChoice(c.text + "  (HR x2)", c.logMessage, () -> {
                    float balBefore = player.balance;
                    float budBefore = player.kidsBalance;
                    c.effect.run();
                    player.balance     += (player.balance     - balBefore);
                    player.kidsBalance += (player.kidsBalance - budBefore);
                });
            }
            choices = doubled;
        }

        if (!player.friendsVetoUsed && player.traitTree.has(Trait.FRIENDS_HIGH_PLACES)) {
            EventChoice[] extended = new EventChoice[choices.length + 1];
            final String eventTitle = e.title;
            extended[0] = new EventChoice("[Veto: Friends in High Places]",
                "Vetoed event: " + eventTitle + ".",
                () -> player.friendsVetoUsed = true);
            System.arraycopy(choices, 0, extended, 1, choices.length);
            choices = extended;
        }

        return new GameEvent(e.title, e.description, choices);
    }

    /** Apply effects from a trait that should fire immediately on pick. */
    private void applyInstantTraitEffects(Trait trait) {
        switch (trait) {
            case SILVER_TONGUE:
                // CORNER_OFFICE: salary increases are +75% bigger (1000 → 1750).
                player.kidsSalary += player.traitTree.has(Trait.CORNER_OFFICE) ? 1750 : 1000;
                break;
            case CORNER_OFFICE:
                // Retroactively apply the +75% buff if SILVER_TONGUE was already picked.
                if (player.traitTree.has(Trait.SILVER_TONGUE)) player.kidsSalary += 750;
                break;
            case ASSEMBLY_LINE:
                updateWalkSpeeds();
                break;
            case INTERN_PROGRAM:
                // Flag checked in hireBabysitterInternal on first hire.
                break;
            default:
                break;
        }
    }

    /** Count of living kids currently at 100% happiness — feeds the fulfillment bar. */
    private int countMaxHappyKids() {
        int n = 0;
        for (Kid k : kids) {
            if (!k.dead && k.happiness >= 100) n++;
        }
        return n;
    }

    /**
     * Renders the INSIDE_INFO preview label and the MARKET_MANIPULATION cooldown.
     * Stays empty when neither trait is owned.
     */
    private void updateNextEventLabel() {
        if (nextEventLabel == null) return;
        StringBuilder sb = new StringBuilder();
        if (player.traitTree.has(Trait.INSIDE_INFO) && eventPool != null && !eventPool.isEmpty()) {
            GameEvent next;
            if (!player.luckyBreakUsed && player.traitTree.has(Trait.LUCKY_BREAK)) {
                next = buildLuckyBreakEvent();
            } else {
                next = eventPool.get(eventPoolIndex % eventPool.size());
            }
            sb.append("Next: ").append(next.title);
        }
        if (player.traitTree.has(Trait.MARKET_MANIPULATION)) {
            if (sb.length() > 0) sb.append("  |  ");
            if (player.marketManipulationCd > 0) {
                sb.append("[M] Market CD: ").append(player.marketManipulationCd).append("d");
            } else {
                sb.append("[M] Market: READY");
            }
        }
        nextEventLabel.setText(sb.toString());
    }

    private void updateFulfillmentBar() {
        if (fulfillmentLabel == null) return;
        TraitTree tree = player.traitTree;
        if (!tree.canPickMore()) {
            fulfillmentLabel.setText("Traits " + tree.totalPicks() + "/" + tree.maxTraits() + " (MAX)");
            if (fulfillmentFill != null) fulfillmentFill.setWidth(FULFILLMENT_BAR_WIDTH);
            return;
        }
        int happy = countMaxHappyKids();
        String suffix = happy > 0 ? " (x" + happy + ")" : " (need 100% happy kid)";
        fulfillmentLabel.setText("Traits " + tree.totalPicks() + "/" + tree.maxTraits() + suffix);
        if (fulfillmentFill != null) {
            fulfillmentFill.setWidth(FULFILLMENT_BAR_WIDTH * Math.min(1f, tree.fulfillment));
        }
    }

    /**
     * Called the first time a kid transitions to dead. Applies trait effects:
     *  - Default: Elon's insurance premium takes -$2,000 from kids budget.
     *  - GOLDEN_PARACHUTE (Investor T2): waives that penalty.
     *  - SCAPEGOAT (Schemer T3): a babysitter is fired instead, and Elon pays +$2,000 to the kids budget.
     *  - INSURANCE_FRAUD (Schemer T2): +$3,000 to personal savings.
     */
    private void onKidDied(Kid kid) {
        autoRepeatAction.remove(kid);
        cancelPendingRelocate(kid);
        actionQueue.removeIf(qa -> qa.kid == kid);
        runLog.add(kid.name + " died on day " + daysPassed + ".");
        if (player.traitTree.has(Trait.SCAPEGOAT) && !hires.isEmpty()) {
            Babysitter blamed = hires.get(0);
            for (Babysitter bs : hires) if (bs.assignedKids.contains(kid)) blamed = bs;
            runLog.add(blamed.name + " took the blame for " + kid.name + ".");
            dismissBabysitter(blamed);
            player.kidsBalance += player.traitTree.schemer(2000);
        } else if (!player.traitTree.has(Trait.GOLDEN_PARACHUTE)) {
            player.kidsBalance = Math.max(0, player.kidsBalance - 2000);
        }
        if (player.traitTree.has(Trait.INSURANCE_FRAUD)) {
            player.balance += player.traitTree.schemer(3000);
        }
    }

    /** Open the mid-run trait-pick dialog. Called when fulfillment bar fills. */
    private void openTraitUnlockDialog() {
        if (!player.traitTree.canPickMore()) return;
        java.util.List<Trait> options = player.traitTree.availableOptions();
        if (options.isEmpty()) return;
        dialogs.showTraitPickerDialog(stage, "New Trait Unlocked!", options, (trait) -> {
            player.traitTree.pick(trait);
            applyInstantTraitEffects(trait);
            runLog.add("Unlocked trait: " + trait.displayName + ".");
            if (trait == Trait.MASTER_PLAN) openMasterPlanPick(2);
        });
    }

    /** Schemer T3 — MASTER_PLAN: extra Tier 1-2 picks, one dialog at a time. */
    private void openMasterPlanPick(int remaining) {
        if (remaining <= 0) return;
        dialogs.showTraitPickerDialog(stage, "Master Plan: " + remaining + " to pick",
                player.traitTree.masterPlanOptions(), (trait) -> {
            player.traitTree.pick(trait);
            applyInstantTraitEffects(trait);
            runLog.add("Master Plan: picked " + trait.displayName + ".");
            openMasterPlanPick(remaining - 1);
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

    private int statusTab = 1; // 0=Run Info, 1=Babies (default to Babies)

    private void showStatusScreen() {
        showStatusScreen(statusTab);
    }

    private void showStatusScreen(int tab) {
        statusTab = tab;
        boolean wasRunning = !isPaused;
        isPaused = true;

        Color darkBg    = new Color(0f, 0f, 0f, 0.85f);
        Color panelBg   = new Color(90/255f, 124/255f, 255/255f, 1f);
        Color titleBg   = new Color(45/255f, 100/255f, 220/255f, 1f);
        Color borderCol = new Color(61/255f, 166/255f, 255/255f, 1f);
        Color rowBg     = new Color(70/255f, 104/255f, 235/255f, 1f);

        Label.LabelStyle white12 = new Label.LabelStyle(fonts.font12, Color.WHITE);
        Label.LabelStyle white7  = new Label.LabelStyle(fonts.font7,  Color.WHITE);
        Label.LabelStyle yellow12 = new Label.LabelStyle(fonts.font12, new Color(1f,1f,0f,1f));

        // Full-screen dark overlay
        Table overlay = new Table();
        overlay.setFillParent(true);
        overlay.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(darkBg.r, darkBg.g, darkBg.b, darkBg.a))));

        // Outer border
        Table outer = new Table();
        outer.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(borderCol.r, borderCol.g, borderCol.b, 1f))));
        outer.pad(3);

        // Inner panel
        Table inner = new Table();
        inner.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(panelBg.r, panelBg.g, panelBg.b, 1f))));

        // Title bar
        Table titleBar = new Table();
        titleBar.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(titleBg.r, titleBg.g, titleBg.b, 1f))));
        titleBar.pad(8, 16, 8, 16);
        titleBar.add(new Label("RUN STATUS", white12)).expandX().left();

        TextButton.TextButtonStyle closeStyle = new TextButton.TextButtonStyle();
        closeStyle.font = fonts.font12;
        closeStyle.fontColor = Color.WHITE;
        closeStyle.up = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.7f,0.1f,0.1f,1f)));
        TextButton closeBtn = new TextButton("X", closeStyle);
        closeBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                overlay.remove();
                if (wasRunning) isPaused = false;
            }
        });
        titleBar.add(closeBtn).width(28).height(28);
        inner.add(titleBar).fillX().row();

        // ── Tab bar (shop style) ──
        Table tabBarRow = new Table();
        tabBarRow.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.18f, 0.22f, 0.50f, 1f))));
        tabBarRow.pad(4, 12, 4, 12);

        TextButton.TextButtonStyle activeTabStyle = new TextButton.TextButtonStyle();
        activeTabStyle.font = fonts.font12;
        activeTabStyle.fontColor = new Color(1f, 1f, 0f, 1f);
        activeTabStyle.up = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(titleBg.r, titleBg.g, titleBg.b, 1f)));

        TextButton.TextButtonStyle inactiveTabStyle = new TextButton.TextButtonStyle();
        inactiveTabStyle.font = fonts.font12;
        inactiveTabStyle.fontColor = new Color(0.7f, 0.7f, 0.7f, 1f);
        inactiveTabStyle.up = new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(0.22f, 0.28f, 0.55f, 1f)));

        TextButton babiesBtn = new TextButton("Babies", tab == 1 ? activeTabStyle : inactiveTabStyle);
        babiesBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                if (statusTab != 1) { overlay.remove(); showStatusScreen(1); }
            }
        });
        TextButton runInfoBtn = new TextButton("Run Info", tab == 0 ? activeTabStyle : inactiveTabStyle);
        runInfoBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                if (statusTab != 0) { overlay.remove(); showStatusScreen(0); }
            }
        });

        tabBarRow.add(babiesBtn).width(90).height(28).padRight(4);
        tabBarRow.add(runInfoBtn).width(90).height(28);
        tabBarRow.add().expandX();
        inner.add(tabBarRow).fillX().row();

        // Separator
        Table sep = new Table();
        sep.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.2f, 0.2f, 0.2f, 1f))));
        inner.add(sep).fillX().height(2).row();

        // Content (scrollable)
        Table content = (tab == 1) ? buildBabiesTab(white12, white7, yellow12, rowBg)
                                   : buildRunTab(white12, white7, yellow12, rowBg);
        com.badlogic.gdx.scenes.scene2d.ui.ScrollPane scroll =
            new com.badlogic.gdx.scenes.scene2d.ui.ScrollPane(content);
        scroll.setScrollingDisabled(true, false); // horizontal disabled so cells fill the full panel width
        scroll.setFadeScrollBars(false);
        inner.add(scroll).grow().top().pad(8, 12, 12, 12).row();

        outer.add(inner).grow();
        overlay.add(outer).width(WORLD_WIDTH * 0.88f).height(WORLD_HEIGHT * 0.88f);
        stage.addActor(overlay);
    }

    private Table buildRunTab(Label.LabelStyle white12, Label.LabelStyle white7, Label.LabelStyle yellow12, Color rowBg) {
        Label.LabelStyle green12 = new Label.LabelStyle(fonts.font12, new Color(0.3f, 1f, 0.3f, 1f));
        Label.LabelStyle red12   = new Label.LabelStyle(fonts.font12, new Color(1f, 0.35f, 0.35f, 1f));

        // ── Left column: Trait + Income ──
        Table leftCol = new Table();
        leftCol.top().left();

        Archetype arc = player.traitTree.archetype;
        leftCol.add(new Label("ARCHETYPE", white12)).left().expandX().fillX().padBottom(6).row();
        Table archetypeCard = new Table();
        archetypeCard.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(rowBg.r, rowBg.g, rowBg.b, 1f))));
        archetypeCard.pad(10, 14, 10, 14);
        if (arc != null) {
            archetypeCard.add(new Label(arc.displayName, yellow12)).left().expandX().fillX().row();
            Label flavor = new Label("\"" + arc.flavor + "\"", white7);
            flavor.setWrap(true);
            archetypeCard.add(flavor).left().expandX().fillX();
        } else {
            archetypeCard.add(new Label("None selected", white7)).left();
        }
        leftCol.add(archetypeCard).expandX().fillX().padBottom(16).row();

        leftCol.add(new Label("UNLOCKED TRAITS (" + player.traitTree.totalPicks() + "/" +
                              player.traitTree.maxTraits() + ")", white12))
            .left().expandX().fillX().padBottom(6).row();
        Table traitsCard = new Table();
        traitsCard.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(rowBg.r, rowBg.g, rowBg.b, 1f))));
        traitsCard.pad(10, 14, 10, 14);
        if (player.traitTree.unlocked.isEmpty()) {
            traitsCard.add(new Label("None yet.", white7)).left();
        } else {
            for (Trait t : player.traitTree.unlocked) {
                Table row = new Table();
                row.add(new Label("- " + t.displayName, yellow12)).left().padRight(8);
                Label d = new Label(t.description, white7);
                d.setWrap(true);
                row.add(d).left().expandX().fillX();
                traitsCard.add(row).expandX().fillX().padBottom(3).row();
            }
        }
        leftCol.add(traitsCard).expandX().fillX().padBottom(16).row();

        leftCol.add(new Label("MONTHLY INCOME", white12)).left().expandX().fillX().padBottom(6).row();
        Table incomeCard = new Table();
        incomeCard.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(rowBg.r, rowBg.g, rowBg.b, 1f))));
        incomeCard.pad(10, 14, 10, 14);
        incomeCard.defaults().padBottom(4);

        int totalSalaryCost = 0;
        for (Babysitter bs : hires) totalSalaryCost += salaryOf(bs);
        int netKidsBudget = (int) kidsBudgetIncome() - totalSalaryCost;

        incomeCard.add(new Label("Personal salary:", white12)).left().expandX();
        incomeCard.add(new Label("+$" + (int) player.salary, green12)).right().row();
        incomeCard.add(new Label("Kids budget income:", white12)).left().expandX();
        incomeCard.add(new Label("+$" + (int) kidsBudgetIncome(), green12)).right().row();
        if (totalSalaryCost > 0) {
            incomeCard.add(new Label("Babysitter salaries (" + hires.size() + "):", white12)).left().expandX();
            incomeCard.add(new Label("-$" + totalSalaryCost, red12)).right().row();
        }
        Table divider = new Table();
        divider.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(1f, 1f, 1f, 0.2f))));
        incomeCard.add(divider).colspan(2).expandX().fillX().height(1).padTop(4).padBottom(4).row();
        Label.LabelStyle netStyle = new Label.LabelStyle(fonts.font12,
            netKidsBudget >= 0 ? new Color(0.3f, 1f, 0.3f, 1f) : new Color(1f, 0.35f, 0.35f, 1f));
        incomeCard.add(new Label("Net kids budget / month:", white12)).left().expandX();
        incomeCard.add(new Label((netKidsBudget >= 0 ? "+$" : "-$") + Math.abs(netKidsBudget), netStyle)).right().row();
        if (hiringCostPenalty > 0) {
            incomeCard.add(new Label("Bad rep hiring fee:", white12)).left().expandX();
            incomeCard.add(new Label("$" + hiringCostPenalty, red12)).right().row();
        }
        leftCol.add(incomeCard).expandX().fillX().row();

        // ── Right column: Upgrades + Event log ──
        Table rightCol = new Table();
        rightCol.top().left();

        rightCol.add(new Label("UPGRADES PURCHASED", white12)).left().expandX().fillX().padBottom(6).row();
        boolean anyUpgrade = false;
        for (com.mygdx.kidsmanager.domain.Upgrade u : upgrades) {
            if (!u.purchased) continue;
            anyUpgrade = true;
            Table uRow = new Table();
            uRow.setBackground(new TextureRegionDrawable(new TextureRegion(makeColorTexture(rowBg.r, rowBg.g, rowBg.b, 1f))));
            uRow.pad(6, 14, 6, 14);
            uRow.add(new Label(u.name, yellow12)).left().expandX();
            uRow.add(new Label(u.description, white7)).right();
            rightCol.add(uRow).expandX().fillX().padBottom(4).row();
        }
        if (!anyUpgrade) {
            rightCol.add(new Label("No upgrades purchased yet.", white7)).left().padBottom(16).row();
        } else {
            rightCol.add(new Label("", white7)).padBottom(10).row();
        }

        rightCol.add(new Label("EVENT HISTORY", white12)).left().expandX().fillX().padBottom(6).row();
        if (runLog.isEmpty()) {
            rightCol.add(new Label("No events yet.", white7)).left().row();
        } else {
            for (String entry : runLog) {
                Label lbl = new Label("• " + entry, white7);
                lbl.setWrap(true);
                rightCol.add(lbl).expandX().fillX().left().padBottom(3).row();
            }
        }

        // ── Outer 2-column layout ──
        Table tab = new Table();
        tab.top().pad(16);
        tab.add(leftCol).top().expandX().fillX().padRight(24);
        tab.add(rightCol).top().expandX().fillX();
        return tab;
    }

    private Table buildBabiesTab(Label.LabelStyle white12, Label.LabelStyle white7, Label.LabelStyle yellow12, Color rowBg) {
        Table tab = new Table();
        tab.top();

        if (kids.isEmpty()) {
            tab.add(new Label("No babies yet.", white7)).left();
            return tab;
        }

        boolean heli = player.traitTree.has(Trait.DIAGNOSIS);

        // Tab background = the border/grid colour — 1-2 px gaps between cells expose it
        Color borderCol = new Color(0.06f, 0.10f, 0.22f, 1f);
        Color headerCol = new Color(0.15f, 0.22f, 0.50f, 1f);
        tab.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(borderCol.r, borderCol.g, borderCol.b, 1f))));
        tab.pad(1);

        String[] cols = {"Name","Age","HP","Food","Bath","Zzz","Happy",
                         "Subm","Soc","Mental","Fit","Intel","Create"};
        // Minimum widths — cells will expand beyond these to fill the panel
        int[] minW = {150, 48, 38, 48, 48, 48, 54, 54, 48, 64, 48, 58, 58};

        // ── Header ──
        Table header = new Table();
        for (int i = 0; i < cols.length; i++) {
            Table cellBox = new Table();
            cellBox.setBackground(new TextureRegionDrawable(new TextureRegion(
                makeColorTexture(headerCol.r, headerCol.g, headerCol.b, 1f))));
            cellBox.pad(9, i == 0 ? 14 : 2, 9, 2);
            Label.LabelStyle hs = new Label.LabelStyle(fonts.font7, new Color(0.8f, 0.85f, 1f, 1f));
            Label hLabel = new Label(cols[i], hs);
            if (i != 0) hLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
            cellBox.add(hLabel).minWidth(minW[i]).expandX().fillX();
            header.add(cellBox).expandX().fillX().expandY().fillY()
                .padRight(i < cols.length - 1 ? 1 : 0);
        }
        tab.add(header).expandX().fillX().padBottom(2).row();

        // ── Data rows ──
        boolean even = false;
        for (Kid k : kids) {
            even = !even;
            Color bg = k.dead ? new Color(0.4f, 0.1f, 0.1f, 1f)
                : even ? new Color(rowBg.r, rowBg.g, rowBg.b, 0.95f)
                : new Color(rowBg.r * 0.85f, rowBg.g * 0.85f, rowBg.b * 0.85f, 0.95f);
            boolean revealPerf = heli || performanceAssessedKids.contains(k);

            int[] statVals = {
                -1, -1, k.health, k.hunger, k.higiene, k.energy, k.happiness,
                k.submission, k.social,
                revealPerf ? k.mentalHealth : -1,
                revealPerf ? k.fitness : -1,
                revealPerf ? k.intelligence : -1,
                revealPerf ? k.creativity : -1
            };
            String[] displayVals = {
                k.dead ? k.name + " X" : k.name,
                k.age + "y " + k.monthAge + "m",
                k.health + "", k.hunger + "", k.higiene + "", k.energy + "",
                k.happiness + "", k.submission + "", k.social + "",
                revealPerf ? k.mentalHealth + "" : "??",
                revealPerf ? k.fitness + "" : "??",
                revealPerf ? k.intelligence + "" : "??",
                revealPerf ? k.creativity + "" : "??"
            };

            Table row = new Table();
            for (int i = 0; i < displayVals.length; i++) {
                Color textColor;
                if (k.dead) {
                    textColor = new Color(0.5f, 0.5f, 0.5f, 1f);
                } else if (i <= 1 || statVals[i] < 0) {
                    textColor = Color.WHITE;
                } else {
                    textColor = statColor(statVals[i]);
                }

                Label lbl = new Label(displayVals[i], new Label.LabelStyle(fonts.font10, textColor));
                if (i != 0) lbl.setAlignment(com.badlogic.gdx.utils.Align.center);

                Table cellBox = new Table();
                cellBox.setBackground(new TextureRegionDrawable(new TextureRegion(
                    makeColorTexture(bg.r, bg.g, bg.b, bg.a))));
                cellBox.pad(11, i == 0 ? 14 : 2, 11, 2);
                cellBox.add(lbl).minWidth(minW[i]).expandX().fillX();

                row.add(cellBox).expandX().fillX().expandY().fillY()
                    .padRight(i < displayVals.length - 1 ? 1 : 0);
            }
            tab.add(row).expandX().fillX().padBottom(2).row();
        }
        return tab;
    }

    /** Returns a colour for a 0–100 stat value: green > yellow > orange > red. */
    private Color statColor(int value) {
        if (value >= 70) return new Color(0.3f, 1f, 0.4f, 1f);   // green
        if (value >= 45) return new Color(1f, 0.9f, 0.2f, 1f);   // yellow
        if (value >= 25) return new Color(1f, 0.6f, 0.15f, 1f);  // orange
        return new Color(1f, 0.25f, 0.2f, 1f);                   // red
    }

    /** Returns a stat label, coloured red if below the danger threshold. */
    private Label statLabel(int value, int danger, Label.LabelStyle base) {
        Label lbl = new Label(value + "", base);
        if (value < danger) lbl.setColor(1f, 0.2f, 0.2f, 1f);
        return lbl;
    }

    private void showEscMenu() {
        escMenuOpen = true;
        boolean wasRunning = !isPaused;
        isPaused = true;

        Color darkBg = new Color(0f, 0f, 0f, 0.75f);
        Label.LabelStyle white12 = new Label.LabelStyle(fonts.font12, Color.WHITE);

        Table overlay = new Table();
        overlay.setFillParent(true);
        overlay.setBackground(new TextureRegionDrawable(new TextureRegion(
            makeColorTexture(darkBg.r, darkBg.g, darkBg.b, darkBg.a))));

        Table[] panel = buildPanel("PAUSED", null);
        Table content = panel[1];
        content.defaults().width(240).height(40).pad(6);

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font = fonts.font12;
        btnStyle.fontColor = Color.WHITE;
        btnStyle.up   = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.2f, 0.4f, 0.8f, 1f)));
        btnStyle.down = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.15f, 0.3f, 0.6f, 1f)));

        TextButton.TextButtonStyle dangerStyle = new TextButton.TextButtonStyle();
        dangerStyle.font = fonts.font12;
        dangerStyle.fontColor = new Color(1f, 0.6f, 0.6f, 1f);
        dangerStyle.up   = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.5f, 0.1f, 0.1f, 1f)));
        dangerStyle.down = new TextureRegionDrawable(new TextureRegion(makeColorTexture(0.4f, 0.05f, 0.05f, 1f)));

        TextButton resumeBtn = new TextButton("Resume", btnStyle);
        resumeBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                overlay.remove();
                escMenuOpen = false;
                if (wasRunning) isPaused = false;
            }
        });

        TextButton saveMenuBtn = new TextButton("Save & Main Menu", btnStyle);
        saveMenuBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                saveGame();
                overlay.remove();
                escMenuOpen = false;
                ((Game) Gdx.app.getApplicationListener()).setScreen(new MainMenuScreen((Game) Gdx.app.getApplicationListener()));
            }
        });

        TextButton saveExitBtn = new TextButton("Save & Quit", btnStyle);
        saveExitBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                saveGame();
                Gdx.app.exit();
            }
        });

        TextButton abandonBtn = new TextButton("Abandon Run", dangerStyle);
        abandonBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                deleteSave();
                overlay.remove();
                escMenuOpen = false;
                ((Game) Gdx.app.getApplicationListener()).setScreen(new MainMenuScreen((Game) Gdx.app.getApplicationListener()));
            }
        });

        TextButton optionsBtn = new TextButton("Options", btnStyle);

        // Build the options sub-view (defined after optionsBtn so Back can reference it)
        Runnable showOptionsView = () -> {
            content.clearChildren();
            content.defaults().reset();

            Label.LabelStyle white12opts = new Label.LabelStyle(fonts.font12, Color.WHITE);

            // Slider style
            Pixmap bgPix = new Pixmap(1, 6, Pixmap.Format.RGBA8888);
            bgPix.setColor(0.15f, 0.15f, 0.15f, 1f);
            bgPix.fill();
            Texture bgTex = new Texture(bgPix);
            bgPix.dispose();

            Pixmap knobPix = new Pixmap(12, 20, Pixmap.Format.RGBA8888);
            knobPix.setColor(0.9f, 0.9f, 0.9f, 1f);
            knobPix.fill();
            Texture knobTex = new Texture(knobPix);
            knobPix.dispose();

            Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
            sliderStyle.background = new TextureRegionDrawable(new TextureRegion(bgTex));
            sliderStyle.knob       = new TextureRegionDrawable(new TextureRegion(knobTex));

            // Music volume
            int initMusic = audioManager != null ? Math.round(audioManager.getMusicVolume() * 100f) : 100;
            Label musicValLbl = new Label(String.valueOf(initMusic), white12opts);
            Table musicRow = new Table();
            musicRow.add(new Label("MUSIC", white12opts)).left().expandX();
            musicRow.add(musicValLbl).right();
            content.add(musicRow).width(240).fillX().padBottom(2).row();

            Slider musicSlider = new Slider(0, 100, 1, false, sliderStyle);
            musicSlider.setValue(initMusic);
            musicSlider.addListener(event -> {
                int v = (int) musicSlider.getValue();
                musicValLbl.setText(String.valueOf(v));
                if (audioManager != null) audioManager.setMusicVolume(v / 100f);
                return false;
            });
            content.add(musicSlider).width(240).height(20).padBottom(12).row();

            // SFX (giggles) volume
            int initSfx = audioManager != null ? Math.round(audioManager.getSfxVolume() * 100f) : 100;
            Label sfxValLbl = new Label(String.valueOf(initSfx), white12opts);
            Table sfxRow = new Table();
            sfxRow.add(new Label("SFX", white12opts)).left().expandX();
            sfxRow.add(sfxValLbl).right();
            content.add(sfxRow).width(240).fillX().padBottom(2).row();

            Slider sfxSlider = new Slider(0, 100, 1, false, sliderStyle);
            sfxSlider.setValue(initSfx);
            sfxSlider.addListener(event -> {
                int v = (int) sfxSlider.getValue();
                sfxValLbl.setText(String.valueOf(v));
                if (audioManager != null) audioManager.setSfxVolume(v / 100f);
                return false;
            });
            content.add(sfxSlider).width(240).height(20).padBottom(12).row();

            // Resolution
            com.badlogic.gdx.Preferences settingsPrefs = Gdx.app.getPreferences("KidsManagerSave");
            String currentRes = settingsPrefs.getString("settings.resolution", "FULLSCREEN");
            content.add(new Label("RESOLUTION", white12opts)).width(240).fillX().padBottom(4).row();
            String[][] resOptions = {
                {"Fullscreen",  "FULLSCREEN"},
                {"1920 x 1080", "1920x1080"},
                {"1600 x 900",  "1600x900"},
                {"1280 x 720",  "1280x720"},
            };
            for (String[] opt : resOptions) {
                String resLabel = opt[0];
                String resKey   = opt[1];
                TextButton.TextButtonStyle resStyle = new TextButton.TextButtonStyle();
                resStyle.font = fonts.font12;
                resStyle.fontColor = resKey.equals(currentRes) ? Color.YELLOW : Color.WHITE;
                TextButton resBtn = new TextButton(resLabel, resStyle);
                resBtn.addListener(new ClickListener() {
                    @Override public void clicked(InputEvent e, float x, float y) {
                        settingsPrefs.putString("settings.resolution", resKey);
                        settingsPrefs.flush();
                        KidsManagerGame.applyResolution(resKey);
                    }
                });
                content.add(resBtn).width(240).height(30).padBottom(2).row();
            }

            // Monitor selection (only shown when more than one monitor is connected)
            Graphics.Monitor[] monitors = Gdx.graphics.getMonitors();
            if (monitors.length > 1) {
                int currentMonitor = settingsPrefs.getInteger("settings.monitor", 0);
                content.add(new Label("MONITOR", white12opts)).width(240).fillX().padBottom(4).padTop(8).row();
                for (int mi = 0; mi < monitors.length; mi++) {
                    final int monIdx = mi;
                    TextButton.TextButtonStyle mStyle = new TextButton.TextButtonStyle();
                    mStyle.font = fonts.font12;
                    mStyle.fontColor = (mi == currentMonitor) ? Color.YELLOW : Color.WHITE;
                    TextButton monBtn = new TextButton("Monitor " + (mi + 1), mStyle);
                    monBtn.addListener(new ClickListener() {
                        @Override public void clicked(InputEvent e, float x, float y) {
                            settingsPrefs.putInteger("settings.monitor", monIdx);
                            settingsPrefs.flush();
                            KidsManagerGame.applyResolution(settingsPrefs.getString("settings.resolution", "FULLSCREEN"));
                        }
                    });
                    content.add(monBtn).width(240).height(30).padBottom(2).row();
                }
            }

            // Back button
            TextButton backBtn = new TextButton("Back", btnStyle);
            backBtn.addListener(new ClickListener() {
                @Override public void clicked(InputEvent e, float x, float y) {
                    content.clearChildren();
                    content.defaults().width(240).height(40).pad(6);
                    content.add(resumeBtn).row();
                    content.add(optionsBtn).row();
                    content.add(saveMenuBtn).row();
                    content.add(saveExitBtn).row();
                    content.add(abandonBtn).row();
                }
            });
            content.add(backBtn).width(240).height(40).padTop(4).row();
        };

        optionsBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                showOptionsView.run();
            }
        });

        content.add(resumeBtn).row();
        content.add(optionsBtn).row();
        content.add(saveMenuBtn).row();
        content.add(saveExitBtn).row();
        content.add(abandonBtn).row();

        panel[0].pack();
        overlay.add(panel[0]);
        stage.addActor(overlay);
    }

    private void saveGame() {
        com.badlogic.gdx.Preferences prefs = Gdx.app.getPreferences("KidsManagerSave");
        prefs.putBoolean("save.exists", true);
        prefs.putString("save.date", currentDate.toString());
        prefs.putInteger("save.daysPassed", daysPassed);
        prefs.putFloat("save.speedMultiplier", speedMultiplier);
        prefs.putInteger("save.eventPoolIndex", eventPoolIndex);
        // The pool is shuffled every run, so the index only makes sense with its order
        StringBuilder eventOrder = new StringBuilder();
        for (GameEvent e : eventPool) {
            if (eventOrder.length() > 0) eventOrder.append("|");
            eventOrder.append(e.title);
        }
        prefs.putString("save.eventOrder", eventOrder.toString());
        prefs.putFloat("save.eventTimer", eventTimer);
        prefs.putFloat("save.nextEventTime", nextEventTime);
        prefs.putFloat("save.babySpawnTimer", babySpawnTimer);
        prefs.putFloat("save.nextBabySpawnTime", nextBabySpawnTime);
        prefs.putInteger("save.hiringCostPenalty", hiringCostPenalty);

        prefs.putFloat("save.player.balance", player.balance);
        prefs.putFloat("save.player.kidsBalance", player.kidsBalance);
        prefs.putFloat("save.player.salary", player.salary);
        prefs.putFloat("save.player.kidsSalary", player.kidsSalary);
        prefs.putBoolean("save.player.luckyBreakUsed", player.luckyBreakUsed);
        prefs.putBoolean("save.player.friendsVetoUsed", player.friendsVetoUsed);
        prefs.putInteger("save.player.marketManipulationCd", player.marketManipulationCd);
        prefs.putString("save.player.archetype",
            player.traitTree.archetype != null ? player.traitTree.archetype.name() : "");
        StringBuilder traitsCsv = new StringBuilder();
        for (Trait t : player.traitTree.unlocked) {
            if (traitsCsv.length() > 0) traitsCsv.append(",");
            traitsCsv.append(t.name());
        }
        prefs.putString("save.player.traits", traitsCsv.toString());
        prefs.putFloat("save.player.fulfillment", player.traitTree.fulfillment);
        prefs.putBoolean("save.player.miracleUsed", player.miracleUsed);
        prefs.putInteger("save.player.blackMarketCd", player.blackMarketCd);
        prefs.putBoolean("save.player.internUsed", player.internUsed);
        prefs.putBoolean("save.player.hostileTakeoverUsed", player.hostileTakeoverUsed);
        for (Babysitter bs : AVAILABLE_BABYSITTERS) prefs.putBoolean("save.blackmailed." + bs.name, bs.blackmailed);

        prefs.putInteger("save.kids.count", kids.size());
        for (int i = 0; i < kids.size(); i++) {
            Kid k = kids.get(i);
            String pre = "save.kid." + i + ".";
            prefs.putString(pre + "name",        k.name);
            prefs.putInteger(pre + "age",         k.age);
            prefs.putInteger(pre + "monthAge",    k.monthAge);
            prefs.putFloat(pre + "x",             k.getX());
            prefs.putFloat(pre + "y",             k.getY());
            prefs.putInteger(pre + "health",      k.health);
            prefs.putInteger(pre + "hunger",      k.hunger);
            prefs.putInteger(pre + "higiene",     k.higiene);
            prefs.putInteger(pre + "energy",      k.energy);
            prefs.putInteger(pre + "happiness",   k.happiness);
            prefs.putInteger(pre + "submission",  k.submission);
            prefs.putInteger(pre + "social",      k.social);
            prefs.putInteger(pre + "mentalHealth",k.mentalHealth);
            prefs.putInteger(pre + "intelligence",k.intelligence);
            prefs.putInteger(pre + "fitness",     k.fitness);
            prefs.putInteger(pre + "creativity",  k.creativity);
            prefs.putInteger(pre + "daysLowHappiness", k.daysLowHappiness);
            prefs.putInteger(pre + "daysVeryLow",      k.daysVeryLow);
            prefs.putInteger(pre + "daysLowSocial",    k.daysLowSocial);
            prefs.putInteger(pre + "videoGameUses",    k.videoGameUses);
            prefs.putString(pre + "status",            k.status.name());
            prefs.putInteger(pre + "happinessCap",     k.happinessCap);
            prefs.putBoolean(pre + "dead",        k.dead);
            prefs.putBoolean(pre + "secondWindUsed", k.secondWindUsed);
            prefs.putBoolean(pre + "assessed", performanceAssessedKids.contains(k));
            prefs.putInteger(pre + "spawnSlot", k.spawnSlot);
            prefs.putInteger(pre + "textureVariant", k.textureVariant);
            String stage;
            if (k.textureName.contains("baby"))       stage = "baby";
            else if (k.textureName.contains("child")) stage = "child";
            else if (k.textureName.contains("teen"))  stage = "teen";
            else                                       stage = "adult";
            prefs.putString(pre + "stage", stage);
        }

        prefs.putInteger("save.hires.count", hires.size());
        for (int i = 0; i < hires.size(); i++) {
            Babysitter bs = hires.get(i);
            String hPre = "save.hire." + i + ".";
            prefs.putString(hPre + "name", bs.name);
            prefs.putInteger(hPre + "monthsWorked", bs.monthsWorked);
            prefs.putInteger(hPre + "salary", bs.salary);
            prefs.putInteger(hPre + "staminaBonus", bs.permanentStaminaBonus);
            prefs.putBoolean(hPre + "unpaidLastMonth", bs.unpaidLastMonth);
            prefs.putBoolean(hPre + "taskFeed",  bs.taskFeed);
            prefs.putBoolean(hPre + "taskBathe", bs.taskBathe);
            prefs.putBoolean(hPre + "taskSleep", bs.taskSleep);
            prefs.putBoolean(hPre + "taskSpank", bs.taskSpank);
            // Save assigned kid indices
            StringBuilder kidIndices = new StringBuilder();
            for (Kid ak : bs.assignedKids) {
                int idx = kids.indexOf(ak);
                if (idx >= 0) { if (kidIndices.length() > 0) kidIndices.append(","); kidIndices.append(idx); }
            }
            prefs.putString(hPre + "assignedKids", kidIndices.toString());
        }

        List<String> purchased = new ArrayList<>();
        for (com.mygdx.kidsmanager.domain.Upgrade u : upgrades) {
            if (u.purchased) purchased.add(u.name);
        }
        prefs.putInteger("save.upgrades.count", purchased.size());
        for (int i = 0; i < purchased.size(); i++) {
            prefs.putString("save.upgrade." + i, purchased.get(i));
        }

        prefs.putInteger("save.log.count", runLog.size());
        for (int i = 0; i < runLog.size(); i++) {
            prefs.putString("save.log." + i, runLog.get(i));
        }

        prefs.flush();
        GameLog.save("Game saved.");
    }

    private void loadGame() {
        com.badlogic.gdx.Preferences prefs = Gdx.app.getPreferences("KidsManagerSave");

        currentDate = java.time.LocalDate.parse(prefs.getString("save.date", "2000-01-01"));
        daysPassed  = prefs.getInteger("save.daysPassed", 0);
        speedMultiplier = prefs.getFloat("save.speedMultiplier", 1f);
        eventPoolIndex  = prefs.getInteger("save.eventPoolIndex", 0);
        // Events missing from the saved order go to the end
        List<String> eventOrder = java.util.Arrays.asList(prefs.getString("save.eventOrder", "").split("\\|"));
        eventPool.sort(java.util.Comparator.comparingInt(e -> {
            int pos = eventOrder.indexOf(e.title);
            return pos >= 0 ? pos : Integer.MAX_VALUE;
        }));
        eventTimer        = prefs.getFloat("save.eventTimer", 0f);
        nextEventTime     = prefs.getFloat("save.nextEventTime", nextEventTime);
        babySpawnTimer    = prefs.getFloat("save.babySpawnTimer", 0f);
        nextBabySpawnTime = prefs.getFloat("save.nextBabySpawnTime", nextBabySpawnTime);
        hiringCostPenalty = prefs.getInteger("save.hiringCostPenalty", 0);

        player.balance      = prefs.getFloat("save.player.balance", 0);
        player.kidsBalance  = prefs.getFloat("save.player.kidsBalance", 4000);
        String archetypeName = prefs.getString("save.player.archetype", "");
        if (!archetypeName.isEmpty()) {
            try {
                player.traitTree.archetype = Archetype.valueOf(archetypeName);
                applyArchetypeSprite(player.traitTree.archetype);
            }
            catch (Exception ignored) {}
        }
        String traitsCsv = prefs.getString("save.player.traits", "");
        if (!traitsCsv.isEmpty()) {
            for (String name : traitsCsv.split(",")) {
                if (name.isEmpty()) continue;
                try { player.traitTree.unlocked.add(Trait.valueOf(name)); }
                catch (Exception ignored) {}
            }
        }
        player.traitTree.fulfillment = prefs.getFloat("save.player.fulfillment", 0f);
        player.miracleUsed = prefs.getBoolean("save.player.miracleUsed", false);
        player.luckyBreakUsed = prefs.getBoolean("save.player.luckyBreakUsed", false);
        player.friendsVetoUsed = prefs.getBoolean("save.player.friendsVetoUsed", false);
        player.marketManipulationCd = prefs.getInteger("save.player.marketManipulationCd", 0);
        player.salary = prefs.getFloat("save.player.salary", player.salary);
        // Saves from before this field existed: rebuild the income from the traits
        float incomeFromTraits = player.kidsSalary;
        if (player.traitTree.has(Trait.SILVER_TONGUE))
            incomeFromTraits += player.traitTree.has(Trait.CORNER_OFFICE) ? 1750 : 1000;
        player.kidsSalary = prefs.getFloat("save.player.kidsSalary", incomeFromTraits);
        player.blackMarketCd = prefs.getInteger("save.player.blackMarketCd", 0);
        for (Babysitter bs : AVAILABLE_BABYSITTERS) bs.blackmailed = prefs.getBoolean("save.blackmailed." + bs.name, false);
        updateWalkSpeeds();

        int kidCount = prefs.getInteger("save.kids.count", 0);
        for (int i = 0; i < kidCount; i++) {
            String pre = "save.kid." + i + ".";
            float x = prefs.getFloat(pre + "x", 400);
            float y = prefs.getFloat(pre + "y", 300);
            Kid k = new Kid(x, y);
            k.name        = prefs.getString(pre + "name", k.name);
            k.age         = prefs.getInteger(pre + "age", 0);
            k.monthAge    = prefs.getInteger(pre + "monthAge", 0);
            k.health      = prefs.getInteger(pre + "health", 100);
            k.hunger      = prefs.getInteger(pre + "hunger", 100);
            k.higiene     = prefs.getInteger(pre + "higiene", 100);
            k.energy      = prefs.getInteger(pre + "energy", 100);
            k.happiness   = prefs.getInteger(pre + "happiness", 100);
            k.submission  = prefs.getInteger(pre + "submission", 80);
            k.social      = prefs.getInteger(pre + "social", 50);
            k.mentalHealth = prefs.getInteger(pre + "mentalHealth", 50);
            k.intelligence = prefs.getInteger(pre + "intelligence", 50);
            k.fitness      = prefs.getInteger(pre + "fitness", 50);
            k.creativity   = prefs.getInteger(pre + "creativity", 50);
            k.daysLowHappiness = prefs.getInteger(pre + "daysLowHappiness", 0);
            k.daysVeryLow      = prefs.getInteger(pre + "daysVeryLow", 0);
            k.daysLowSocial    = prefs.getInteger(pre + "daysLowSocial", 0);
            k.videoGameUses    = prefs.getInteger(pre + "videoGameUses", 0);
            k.happinessCap     = prefs.getInteger(pre + "happinessCap", 100);
            String statusName  = prefs.getString(pre + "status", "NONE");
            try { k.status = KidStatus.valueOf(statusName); } catch (Exception e) { k.status = KidStatus.NONE; }
            int variant    = prefs.getInteger(pre + "textureVariant", 0);
            String stage   = prefs.getString(pre + "stage", "baby");
            k.restoreTextures(variant, stage);
            k.secondWindUsed = prefs.getBoolean(pre + "secondWindUsed", false);
            if (prefs.getBoolean(pre + "dead", false)) k.forceDead();
            if (prefs.getBoolean(pre + "assessed", false)) performanceAssessedKids.add(k);
            k.spawnSlot = prefs.getInteger(pre + "spawnSlot", -1);
            if (!k.dead && k.spawnSlot >= 0 && k.spawnSlot < spawnSlotUsed.length) spawnSlotUsed[k.spawnSlot] = true;

            kids.add(k);
            if (selectedKid == null && !k.dead) { selectedKid = k; k.selected = true; }
            addKidToStage(k);
        }

        int hiresCount = prefs.getInteger("save.hires.count", 0);
        for (int i = 0; i < hiresCount; i++) {
            String hPre = "save.hire." + i + ".";
            String hireName = prefs.getString(hPre + "name", prefs.getString("save.hire." + i, ""));
            for (Babysitter bs : AVAILABLE_BABYSITTERS) {
                if (bs.name.equals(hireName)) {
                    hireBabysitterInternal(bs);
                    bs.monthsWorked = prefs.getInteger(hPre + "monthsWorked", 0);
                    bs.salary = prefs.getInteger(hPre + "salary", bs.salary);
                    bs.permanentStaminaBonus = prefs.getInteger(hPre + "staminaBonus", 0);
                    bs.unpaidLastMonth = prefs.getBoolean(hPre + "unpaidLastMonth", false);
                    // Restore task toggles
                    bs.taskFeed  = prefs.getBoolean(hPre + "taskFeed",  true);
                    bs.taskBathe = prefs.getBoolean(hPre + "taskBathe", true);
                    bs.taskSleep = prefs.getBoolean(hPre + "taskSleep", true);
                    bs.taskSpank = prefs.getBoolean(hPre + "taskSpank", true);
                    // Restore kid assignments (overwrite auto-assign from hireBabysitterInternal)
                    String kidStr = prefs.getString(hPre + "assignedKids", "");
                    if (!kidStr.isEmpty()) {
                        bs.assignedKids.clear();
                        for (String idx : kidStr.split(",")) {
                            try {
                                int ki = Integer.parseInt(idx.trim());
                                if (ki >= 0 && ki < kids.size()) bs.assignKid(kids.get(ki));
                            } catch (NumberFormatException ignored) {}
                        }
                    }
                    break;
                }
            }
        }

        // Re-hiring above may have spent the free hires again: restore the saved state
        player.internUsed = prefs.getBoolean("save.player.internUsed", player.internUsed);
        player.hostileTakeoverUsed = prefs.getBoolean("save.player.hostileTakeoverUsed", player.hostileTakeoverUsed);

        int upgradeCount = prefs.getInteger("save.upgrades.count", 0);
        for (int i = 0; i < upgradeCount; i++) {
            String upgName = prefs.getString("save.upgrade." + i, "");
            for (com.mygdx.kidsmanager.domain.Upgrade u : upgrades) {
                if (u.name.equals(upgName) && !u.purchased) {
                    u.purchased = true;
                    u.effect.run();
                    break;
                }
            }
        }

        runLog.clear(); // re-hiring above logs again what the saved log already has
        int logCount = prefs.getInteger("save.log.count", 0);
        for (int i = 0; i < logCount; i++) {
            runLog.add(prefs.getString("save.log." + i, ""));
        }

        GameLog.load("Game loaded. Kids: " + kids.size() + ", Hires: " + hires.size());
    }

    private void deleteSave() {
        com.badlogic.gdx.Preferences prefs = Gdx.app.getPreferences("KidsManagerSave");
        prefs.putBoolean("save.exists", false);
        prefs.flush();
    }

    @Override
    public void hide() {
        if (audioManager != null) {
            audioManager.dispose();
            audioManager = null;
        }
    }

    @Override
    public void dispose() {
        if (audioManager != null) audioManager.dispose();
        if (softwareCursor != null) softwareCursor.dispose();
        if (popupBatch != null) popupBatch.dispose();
        if (popupFbo != null) popupFbo.dispose();
        stage.dispose();
        batch.dispose();
        background.dispose();
    }
}
