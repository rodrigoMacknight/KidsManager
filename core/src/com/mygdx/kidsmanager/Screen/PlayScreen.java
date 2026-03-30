package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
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

import com.badlogic.gdx.graphics.Color;
import com.mygdx.kidsmanager.domain.*;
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
    private static final float FLOOR_MIN_X = 50;
    private static final float FLOOR_MAX_X = WORLD_WIDTH - 100;
    private static final float FLOOR_MIN_Y = 100;
    private static final float FLOOR_MAX_Y = WORLD_HEIGHT - 100;

    public static ImageButton selectedHireBtn;
    public static final List<Babysitter> hires = new ArrayList<>();
    public static float speedMultiplier = 3;
    public static Kid selectedKid;
    public static Babysitter selectedHire;
    public static Player player;

    private final Batch batch;
    private final Stage stage;
    private Camera camera;
    private Viewport viewport;

    private final Fonts fonts;
    private Label dateLabel;
    private Label balanceLabel;
    private Label kidsBalanceLabel;
    private Table hudTable;

    // Speed buttons
    private static final float[] SPEED_OPTIONS = {0, 3, 6, 9, 16};
    private static final String[] SPEED_LABELS = {"0x", "1x", "2x", "4x", "8x"};

    List<Kid> kids;
    private BabysitterActor babysitterActor;

    private float elapsedTime = 0;
    private LocalDate currentDate;

    public boolean isPaused = false;

    Dialogs dialogs;
    Skin skin;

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
        dialogs = new Dialogs(skin, this);
        this.kids = new ArrayList<>();

        buildHud();

        // Babysitter placeholder in the nursery
        babysitterActor = new BabysitterActor(
                WORLD_WIDTH / 2, WORLD_HEIGHT / 2,
                "Sitter", Color.CYAN
        );
        babysitterActor.setObstacles(kids);
        stage.addActor(babysitterActor);

        // Click on empty floor to move the babysitter
        stage.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Only move if the click didn't hit a kid or UI element
                if (event.getTarget() == stage.getRoot()) {
                    // Convert stage coords to world coords
                    babysitterActor.moveTo(x, y);
                }
            }
        });
    }

    private void buildHud() {
        hudTable = new Table();
        hudTable.setFillParent(true);
        hudTable.top().left().pad(10);

        dateLabel = new Label("01/01/2000", fonts.font10LabelStyle);
        balanceLabel = new Label("$0", fonts.font7LabelStyle);
        kidsBalanceLabel = new Label("Kids: $8000", fonts.font7LabelStyle);

        Table topBar = new Table();
        topBar.add(dateLabel).padRight(20);
        topBar.add(balanceLabel).padRight(20);
        topBar.add(kidsBalanceLabel).padRight(20);

        // Speed buttons
        for (int i = 0; i < SPEED_OPTIONS.length; i++) {
            final float speed = SPEED_OPTIONS[i];
            TextButton speedBtn = new TextButton(SPEED_LABELS[i], skin);
            speedBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    speedMultiplier = speed;
                }
            });
            topBar.add(speedBtn).padRight(5).width(45).height(30);
        }

        hudTable.add(topBar).left().row();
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

        newKid.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedKid != null)
                    selectedKid.selected = false;

                selectedKid = (Kid) event.getListenerActor();
                selectedKid.selected = true;
            }
        });

        stage.addActor(newKid);
        return newKid;
    }

    @Override
    public void render(float delta) {
        if (!isPaused) {
            elapsedTime += delta * speedMultiplier;
            if (elapsedTime >= 1) {
                currentDate = currentDate.plusDays(1);
                elapsedTime = 0;
                updateDay();
                updateMonth();
            }
        }

        // Update HUD
        dateLabel.setText(currentDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        balanceLabel.setText("$" + (int) player.balance);
        kidsBalanceLabel.setText("Kids: $" + (int) player.kidsBalance);

        // Draw solid nursery background (room.png was designed for old grid layout)
        Gdx.gl.glClearColor(0.45f, 0.28f, 0.15f, 1); // Brown nursery floor color
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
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
        }
    }

    private void updateDay() {
        if (currentDate.getDayOfMonth() == 1 && currentDate.getMonthValue() % 7 == 0) {
            spawnBaby();
        }

        for (Babysitter hire : hires) {
            hire.resetStamina();
        }
        for (Kid kid : kids) {
            kid.passDay();
            checkOnlyChildDead(kid);
        }

        makeHiresTakeCareOfKids();

        if (areAllKidsDead()) {
            dialogs.showEveryKidDiedDialog(stage,
                    () -> ((Game) Gdx.app.getApplicationListener()).setScreen(new GameOverScreen()));
        }
    }

    private void makeHiresTakeCareOfKids() {
        for (Babysitter hire : hires) {
            while (hire.stamina >= 0) {
                for (Kid kid : kids) {
                    if (kid.dead) continue;
                    if (kid.energy < 70) {
                        hire.stamina -= 1;
                        kid.energy = 100;
                    }
                    if (kid.hunger > 40) {
                        hire.stamina -= 1;
                        kid.hunger -= 20;
                    }
                    if (kid.higiene < 50) {
                        hire.stamina -= 1;
                        kid.higiene = 100;
                    }
                }
                hire.stamina = -1;
            }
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
        Kid genKid = spawnBaby();
        dialogs.showInitDialog(stage, genKid.name);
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
}
