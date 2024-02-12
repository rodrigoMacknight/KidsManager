package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.mygdx.kidsmanager.domain.Actions;
import com.mygdx.kidsmanager.domain.Kid;
import com.mygdx.kidsmanager.domain.KidsHolder;
import com.mygdx.kidsmanager.domain.Player;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class PlayScreen extends ScreenAdapter {

    public static final int GROWTH_PERIOD = 3;
    private final KidsManagerLayout kidsManagerLayout;
    private boolean isDialogShown = false;

    private final Batch batch;
    private final Stage stage;
    private final Texture background;
    private final Actions actions;
    private final KidsHolder[][] kidsHolders = new KidsHolder[3][6];

    java.util.List<Kid> kids;

    private float elapsedTime = 0;
    private LocalDate currentDate;

    public static float speedMultiplier = 1;
    public static Kid selectedKid;
    public static Player player;
    Skin skin;
    public PlayScreen() {

        // Initialize all dependencies
        skin = new Skin(Gdx.files.internal("skin/uiskin.json"));
        batch = new SpriteBatch();
        Camera camera = new OrthographicCamera();
        Viewport viewport = new FitViewport(1280f, 720f);
        actions = new Actions();
        player = new Player();
        viewport.apply();
        camera.position.set(camera.viewportWidth / 2, camera.viewportHeight / 2, 0);
        camera.update();
        stage = new Stage(viewport, batch);
        kidsManagerLayout = new KidsManagerLayout(stage);

        stage.setDebugUnderMouse(true);
        Table mainTable = kidsManagerLayout.buildMainTable();

        stage.addActor(mainTable);
        currentDate = LocalDate.of(2000, 1, 1);

        Actions actions = new Actions();
        actions.addActions(kidsManagerLayout);

        background = new Texture(Gdx.files.internal("room.png"));
        this.kids = new ArrayList<>();
        buildFrames();
    }

    private void showInitDialog() {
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
    private void buildFrames() {
        float frameWidth = 130;
        float frameHeight = 130;
        float padding = 7;
        float xoffset = 40;
        float yoffset = -20;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 6; j++) {
                Texture frameTexture = new Texture(Gdx.files.internal("frame.png"));

                float x = j * (frameWidth + padding) + xoffset;
                float y = Gdx.graphics.getHeight() - ((i + 1) * (frameHeight + padding)) + yoffset;

                KidsHolder kidsHolder = new KidsHolder(frameTexture, x, y);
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
        elapsedTime += delta * speedMultiplier;
        // Draw the background image
        if (elapsedTime >= 1) {
            currentDate = currentDate.plusDays(1);
            elapsedTime = 0;
            updateDay();
            updateMonth();
        }
        showInitDialog();
        // Update the Label and money
        kidsManagerLayout.setDate(currentDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        kidsManagerLayout.updateGoldStatus(player);

        if (selectedKid != null) {
            refreshKidsStats(selectedKid);
        }

        batch.begin();
        batch.draw(background, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.end();

        stage.act();
        stage.draw();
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

           player.kidsBalance += player.kidsSalary;
           player.balance += player.salary;
        }
    }

    private void updateDay() {
        if (currentDate.getDayOfMonth() == 1 && currentDate.getMonthValue() % 6 == 0) {
            randomBabyBorn(); // Replace with your row, col and newFramePath
        }

        for (Kid kid: kids) {
            kid.passDay();
        }


    }

    private void refreshKidsStats(Kid selectedKid) {
        kidsManagerLayout.refreshKidsStats(selectedKid);
    }
    private void randomBabyBorn() {
        boolean kidBorn = false;

        for (int i = 0; i < 3 && !kidBorn; i++) {
            for (int j = 0; j < 6 && !kidBorn; j++) {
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

                    kidBorn = true;
                    newKid.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            selectedKid = (Kid) event.getListenerActor();
                            refreshKidsStats(selectedKid);
                        }
                    });

                    stage.addActor(newKid);
                    break;
                }
            }
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);

        randomBabyBorn();
    }

}
