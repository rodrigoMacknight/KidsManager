package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.mygdx.kidsmanager.domain.Actions;
import com.mygdx.kidsmanager.domain.Kid;
import com.mygdx.kidsmanager.domain.KidsHolder;
import com.mygdx.kidsmanager.domain.Player;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PlayScreen extends ScreenAdapter {

    private final KidsManagerLayout kidsManagerLayout;
    private final Batch batch;
    private final Stage stage;
    private final Texture background;
    private static Actions actions;
    private final KidsHolder[][] kidsHolders = new KidsHolder[3][8];

    private float elapsedTime = 0;
    private LocalDate currentDate;
    Label.LabelStyle myLabelStyle;
    BitmapFont font;
    public static float speedMultiplier = 1;
    private Kid selectedKid;
    public Player player;

    public PlayScreen() {
        // Initialize all dependencies
        batch = new SpriteBatch();
        Camera camera = new OrthographicCamera();
        Viewport viewport = new FitViewport(1200f, 720f);
        actions = new Actions();
        player = new Player();
        viewport.apply();
        camera.position.set(camera.viewportWidth / 2, camera.viewportHeight / 2, 0);
        camera.update();
        stage = new Stage(viewport, batch);
        kidsManagerLayout = new KidsManagerLayout(stage);

        font = new BitmapFont(Gdx.files.internal("kids.fnt"));

        myLabelStyle = new Label.LabelStyle(font, Color.WHITE);
        stage.setDebugUnderMouse(true);
        Table mainTable = kidsManagerLayout.buildMainTable();
        stage.addActor(mainTable);

        buildFrames();
        currentDate = LocalDate.of(2000, 1, 1);

        background = new Texture(Gdx.files.internal("room.png"));
        setupActionButtons();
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
                KidsHolder kidsHolder = new KidsHolder(frameTexture,x,y);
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
        }

        // Update the Label and money
        kidsManagerLayout.setDate(currentDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        KidsManagerLayout.setTotalValue(String.valueOf(player.balance));

        batch.begin();
        batch.draw(background, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.end();

        stage.act();
        stage.draw();
    }

    private void updateDay() {
        if (currentDate.getDayOfMonth() == 1 && currentDate.getMonthValue() % 2 == 0) {
            randomBabyBorn(); // Replace with your row, col and newFramePath
        }
    }
    private void updateYear() {
        if (currentDate.getYear() == 1 && currentDate.getYear() % 2 == 0) {
            kidAge(); // Replace with your row, col and newFramePath
        }
    }

    public void setupActionButtons() {
        System.out.println("buttons");

        kidsManagerLayout.getBathBottom().addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("bath");
                if (selectedKid != null) {
                    actions.takeBath(selectedKid, player);
                    refreshKidsStats(selectedKid);
                }
            }
        });

        kidsManagerLayout.getFoodBottom().addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("food");
                if (selectedKid != null) {
                    actions.giveFood(selectedKid, player);
                    refreshKidsStats(selectedKid);
                }
            }
        });

        kidsManagerLayout.getPlayBottom().addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("play");
                if (selectedKid != null) {
                    actions.playWith(selectedKid, player);
                    refreshKidsStats(selectedKid);
                }
            }
        });
    }

    private void refreshKidsStats(Kid selectedKid) {
        kidsManagerLayout.refreshKidsStats(selectedKid);

    }
    private void kidAge() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 6; j++) {
                if (kidsHolders[i][j].kid != null) {
                    kidsHolders[i][j].kid.age += 1;
                    System.out.println("grown");
                    kidsHolders[i][j].kidsAge();
                }
            }
        }
    }
    private void randomBabyBorn() {
        boolean kidBorn = false; // This flag will be set to true when a new Kid is born
        System.out.println("randomBabyBorn called");

        for (int i = 0; i < 3 && !kidBorn; i++) { // The loop will exit if kidBorn is true
            for (int j = 0; j < 6 && !kidBorn; j++) { // The loop will exit if kidBorn is true
                if (kidsHolders[i][j].kid == null) {
                    float frameImageX = kidsHolders[i][j].getX();
                    float frameImageY = kidsHolders[i][j].getY();
                    System.out.println("Kid born at " + frameImageX + " " + frameImageY);
                    Kid newKid = new Kid(frameImageX, frameImageY);
                    kidsHolders[i][j].setKid(newKid);

                    kidBorn = true; // Set the flag to true to exit the loops

                    newKid.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            System.out.println("selected");
                            selectedKid = (Kid) event.getListenerActor();
                            refreshKidsStats(selectedKid);

                        }
                        @Override
                        public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                            System.out.println("enter");
                        }
                        @Override
                        public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                            System.out.println("exit");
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
