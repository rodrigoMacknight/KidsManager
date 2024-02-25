package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

import com.badlogic.gdx.utils.viewport.Viewport;
import com.mygdx.kidsmanager.domain.*;
import com.mygdx.kidsmanager.service.DialogObserver;
import com.mygdx.kidsmanager.service.Dialogs;
import com.mygdx.kidsmanager.view.KidsManagerLayout;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PlayScreen extends ScreenAdapter implements DialogObserver {

    public static final int GROWTH_PERIOD = 4;
    public static ImageButton selectedHireBtn;
    private final KidsManagerLayout kidsManagerLayout;
    private final Batch batch;
    private final Stage stage;
    private final Texture background;
    private Camera camera;
    private Viewport viewport; // Declare viewport at the class level

    private final KidsHolder[][] kidsHolders = new KidsHolder[3][6];
    public static  final List<Babysitter> hires = new ArrayList<>();

    List<Kid> kids;

    private float elapsedTime = 0;
    private LocalDate currentDate;

    public static float speedMultiplier = 3;
    public static Kid selectedKid;
    public static Babysitter selectedHire;

    public static Player player;
    Dialogs dialogs;

    private boolean isPaused = false;

    Skin skin;
    public PlayScreen() {

        // Initialize all dependencies
        skin = new Skin(Gdx.files.internal("skin/uiskin.json"));
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new ExtendViewport(1280f, 720f, camera);

        player = new Player();
        viewport.apply();
        camera.position.set(camera.viewportWidth / 2, camera.viewportHeight / 2, 0);
        camera.update();
        stage = new Stage(viewport, batch);
        kidsManagerLayout = new KidsManagerLayout(stage);

        //stage.setDebugUnderMouse(true);
        Table mainTable = kidsManagerLayout.buildMainTable();

        stage.addActor(mainTable);
        currentDate = LocalDate.of(2000, 1, 1);

//        KidsActions actions = new KidsActions(kidsManagerLayout);
//        actions.addActions();

        dialogs = new Dialogs(skin, this);

        background = new Texture(Gdx.files.internal("room.png"));
        this.kids = new ArrayList<>();
        buildFrames();
    }
    private void buildFrames() {
        float frameWidth = 130;
        float frameHeight = 130;
        float padding = 7;
        float xoffset = 40;
        float yoffset = -20;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 6; j++) {

                Texture frameTexture = new Texture(Gdx.files.internal("frame.png"));
                Texture healthBar = new Texture(Gdx.files.internal("healthBar.png"));
                Texture redHealthBar = new Texture(Gdx.files.internal("redHealthBar.png"));

                float x = j * (frameWidth + padding) + xoffset;
                float y = stage.getHeight() - ((i + 1) * (frameHeight + padding)) + yoffset;

                KidsHolder kidsHolder = new KidsHolder(frameTexture, x, y, healthBar, redHealthBar);
                kidsHolder.setKid(null);
                kidsHolders[i][j] = kidsHolder;


                stage.addActor(kidsHolder);
            }
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1); // Set the clear color to black
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); // Clear the screen

        if (!isPaused) {
            elapsedTime += delta * speedMultiplier;
            // Draw the background image
            if (elapsedTime >= 1) {
                currentDate = currentDate.plusDays(1);
                elapsedTime = 0;
                updateDay();
                updateMonth();
            }
        }


        kidsManagerLayout.setDate(currentDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        kidsManagerLayout.updateGoldStatus(player);

        drawStatusMenu();

        batch.begin();
        batch.draw(background, 0, 0, stage.getWidth(), stage.getHeight());
        batch.end();

        stage.act();
        stage.draw();
    }

    private void drawStatusMenu() {
        if (selectedKid != null) {
            refreshKidsStats(selectedKid);
            return;
        }
        if (selectedHire != null) {
            kidsManagerLayout.refreshHiresStats(selectedHire);
        }
    }

    private void updateMonth() {
        if (currentDate.getDayOfMonth() == 1) {
           for (Kid kid: kids) {
               kid.monthAge++;
               if (kid.monthAge == 12) {
                   kid.monthAge = 0;
                   kid.age++;
               }
               //check if kids should grow
               if (kid.age != 0 && kid.age % GROWTH_PERIOD == 0 && kid.monthAge == 0) {
                   kid.grownTexture();
               }

           }

           for(Babysitter hire: hires) {
               player.kidsBalance -= hire.salary;
               System.out.println("payed salary to " + hire.name + " " + hire.salary);
           }
            for (Babysitter hire: hires) {
                hire.resetStamina();
            }

           player.kidsBalance += player.kidsSalary;
           player.balance += player.salary;
        }
    }

    private void updateDay() {
        if (currentDate.getDayOfMonth() == 1 && currentDate.getMonthValue() % 7 == 0) {
            randomBabyBorn(); // Replace with your row, col and newFramePath
        }


        for (Kid kid: kids) {
            if (kid.dead) {
                continue;
            }

            KidStatus kidstatus = kid.passDay();

            if (kidstatus == KidStatus.SUICIDED) {
                dialogs.showKidSuicideDialog(stage, kid.name);
            }
        }
        checkOnlyChildDead();

        makeHiresTakeCareOfKids();

        if(areAllKidsDead()) {
            dialogs.showEveryKidDiedDialog(stage,
                    () -> ((Game) Gdx.app.getApplicationListener()).setScreen(new GameOverScreen()));
        }

    }

    private void makeHiresTakeCareOfKids() {
        for (Babysitter hire: hires) {
            StringBuilder actions = new StringBuilder();
            while (hire.stamina >= 0) {
                for (Kid kid: kids) {
                    if (kid.dead) {
                        continue;
                    }
                    if (kid.energy < 70) {
                        hire.stamina -= 1;
                        kid.energy = 100;
                        actions.append(hire.name).append(" put kid to sleep: ").append(kid.name).append("\n");
                    }
                   if (kid.hunger > 40) {
                      hire.stamina -= 1;
                      kid.hunger -= 20;
                      actions.append(hire.name).append(" feed kid: ").append(kid.name).append("\n");
                   }
                   if (kid.higiene < 50) {
                      hire.stamina -= 1;
                      kid.higiene = 100;
                      actions.append(hire.name).append("  bath kid: ").append(kid.name).append("\n");
                   }

                }

                hire.stamina = -1;
            }
            if (actions.length() > 0)
                kidsManagerLayout.showActionMenuLogLabel(actions.toString());
        }
    }

    private boolean areAllKidsDead() {
        if (kids.size() <= 1) {
            return false;
        }
        for (Kid kid: kids) {
            if (!kid.dead) {
                return false;
            }
        }
        return true;
    }
    private void checkOnlyChildDead() {
        if (kids.size() == 1 ) {
            if (kids.get(0).dead) {
                dialogs.showOnlyChildDeadDialog(stage,
                        () -> ((Game) Gdx.app.getApplicationListener()).setScreen(new GameOverScreen()));
            }
        }
    }

    private void refreshKidsStats(Kid selectedKid) {
        kidsManagerLayout.refreshKidsStats(selectedKid);
    }
    private Kid randomBabyBorn() {
        
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 6; j++) {
                if (kidsHolders[i][j].kid == null) {
                    float frameImageX = kidsHolders[i][j].getX();
                    float frameImageY = kidsHolders[i][j].getY();

                    Kid newKid = new Kid(frameImageX, frameImageY);
                    kidsHolders[i][j].setKid(newKid);
                    kids.add(newKid);

                    // Set the first kid as the selected kid
                    if (selectedKid == null) {
                        selectedKid = newKid;
                        refreshKidsStats(selectedKid);
                    }


                    newKid.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            if (selectedKid != null)
                                selectedKid.selected = false;

                            selectedKid = (Kid) event.getListenerActor();

                            selectedKid.selected = true;

                            refreshKidsStats(selectedKid);
                        }
                    });

                    stage.addActor(newKid);

                    return newKid;
                }
            }
        }
        return null;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        isPaused = true;
        Kid genKid = randomBabyBorn();
        dialogs.showInitDialog(stage, genKid.name);
        //resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override
    public void resize(int width, int height) {
        System.out.println("Resizing to " + width + "x" + height);
//        super.resize(width, height);
        // Update the viewport to the new screen size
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
