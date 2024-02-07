package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.*;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.mygdx.kidsmanager.domain.Actions;
import com.mygdx.kidsmanager.domain.Kid;
import com.mygdx.kidsmanager.domain.KidsHolder;
import com.mygdx.kidsmanager.domain.Player;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class KidsManagerPlayScreen extends ScreenAdapter {
    private Batch batch;
    private Stage stage;
    private Camera camera;
    private Viewport viewport;
    private Texture background;
    //private Image[][] frameImages = new Image[3][8];
    private Actions actions;
    private Label totalMoney;
    private KidsHolder[][] kidsHolders = new KidsHolder[3][8];
    private Label timeLabel;
    private float elapsedTime = 0;
    private LocalDate currentDate;
    Label.LabelStyle myLabelStyle;
    BitmapFont font;
    private float speedMultiplier = 1;

    Table upperTable;
    private boolean isMouseOverKid = false;
    private Kid lastHoveredKid;
    private Dialog popup;
    private Label[] leftCellLabels = new Label[5];
    private Kid selectedKid;
    public static Player player;

    public KidsManagerPlayScreen() {
        // Initialize the all the dependencies
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new FitViewport(1200f, 720f);
        actions = new Actions();
        player = new Player();
        viewport.apply();
        camera.position.set(camera.viewportWidth / 2, camera.viewportHeight / 2, 0);
        camera.update();


        font = new BitmapFont(Gdx.files.internal("kids.fnt"));

        myLabelStyle = new Label.LabelStyle(font, Color.WHITE);

        stage = new Stage(viewport, batch);
        stage.setDebugUnderMouse(true);
        background = new Texture(Gdx.files.internal("room.png"));

        Table mainTable = getMainTable();

        stage.addActor(mainTable);
        buildFrames();
        currentDate = LocalDate.of(2000, 1, 1);

    }

    private Table getMainTable() {
        TextureRegionDrawable blue = getColorPixel(Color.BLUE);
        TextureRegionDrawable red = getColorPixel(Color.BLACK);

        // Create the main table
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.setBackground(red);

        // Create the right table and set its background color to blue
        Table lowertable = buildLowerTable(blue);

        // Create a Pixmap for the upper table and set its color
        TextureRegionDrawable green = getColorPixel(Color.GRAY);

        Table upperTable = buildUpperTable(green);

        mainTable.add(upperTable).height((float) (Gdx.graphics.getHeight() * 2) / 3).expandX().fillX().pad(28);
        mainTable.row();

        mainTable.add(lowertable).expand().fill();
        return mainTable;
    }

    private void buildFrames() {
        float frameWidth = 130;
        float frameHeight = 130;
        float padding = 7;
        float xoffset = 40;
        float yoffset = -20;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 8; j++) {
                Texture frameTexture = new Texture(Gdx.files.internal("frame.png"));

                float x = j * (frameWidth + padding) + xoffset;
                float y = Gdx.graphics.getHeight() - ((i + 1) * (frameHeight + padding)) + yoffset;
                KidsHolder kidsHolder = new KidsHolder(frameTexture,x,y);
                kidsHolders[i][j] = kidsHolder;

                stage.addActor(kidsHolder);
            }
        }
    }

    private Table buildUpperTable(TextureRegionDrawable green) {
        upperTable = new Table();
        upperTable.setBackground(green);
        upperTable.pad(10);
        upperTable.align(Align.topLeft);

        return upperTable;
    }

    private Table buildLowerTable(TextureRegionDrawable blue) {
        Table lowertable = new Table();
        lowertable.setBackground(blue);
        lowertable.pad(10).padTop(10).padBottom(50);

        // Create a Pixmap for each section and set its color
        Pixmap pixmapLeft = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapLeft.setColor(Color.RED);
        pixmapLeft.fill();

        Pixmap pixmapCenter = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapCenter.setColor(Color.GREEN);
        pixmapCenter.fill();

        Pixmap pixmapRight = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapRight.setColor(Color.BLUE);
        pixmapRight.fill();

        // Create a TextureRegionDrawable from each Pixmap
        TextureRegionDrawable drawableLeft = new TextureRegionDrawable(new TextureRegion(new Texture(pixmapLeft)));
        TextureRegionDrawable drawableCenter = new TextureRegionDrawable(new TextureRegion(new Texture(pixmapCenter)));
        TextureRegionDrawable drawableRight = new TextureRegionDrawable(new TextureRegion(new Texture(pixmapRight)));

        // Create the left, center, and right section tables and set their background colors
        Table leftSection = new Table();
        leftSection.setBackground(drawableLeft);
        leftSection.add(new Label("Left", new Label.LabelStyle(new BitmapFont(), Color.BLACK)));

        // Add 5 cells to the left section
        for (int i = 0; i < 5; i++) {
            leftSection.row();
            leftCellLabels[i] = new Label("cell" + i, new Label.LabelStyle(new BitmapFont(), Color.BLACK));
            leftSection.add(leftCellLabels[i]).expand().fill().pad(10);
        }

        Table centerSection = new Table();
        centerSection.setBackground(drawableCenter);
        centerSection.add(new Label("Center", new Label.LabelStyle(new BitmapFont(), Color.BLACK)));

        Table rightSection = new Table();
        rightSection.setBackground(drawableRight);


        // Add the sections to the lower table with the specified width ratios
        lowertable.add(leftSection).width(Gdx.graphics.getWidth() / 5).expand().fillY().pad(-10);
        lowertable.add(centerSection).width((Gdx.graphics.getWidth() * 3) / 5).expand().fillY().pad(-10);
        lowertable.add(rightSection).width(Gdx.graphics.getWidth() / 5).expand().fillY().pad(-10);

        // Rest of your code...
        buildTimeMenu(rightSection);
        buildActions(centerSection);
        return lowertable;
    }

    private void buildTimeMenu(Table lowertable) {
        // Create a TextButtonStyle
        timeLabel = new Label("Time: 0", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        timeLabel.setStyle(myLabelStyle);
        lowertable.add(timeLabel).expand().top();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.GRAY); // Set the color to gray
        pixmap.fill();

        // Create a TextureRegionDrawable from the Pixmap
        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(new Texture(pixmap)));

        // Create a TextButtonStyle
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font;
        textButtonStyle.up = drawable; // Set the up drawable to the created drawable

        // Create a TextButton
        TextButton normalSpeed = new TextButton("Normal Speed", textButtonStyle);
        lowertable.row();
        lowertable.add(normalSpeed).expand().top().right();

        TextButton _2x = new TextButton("2x", textButtonStyle);
        lowertable.row().padTop(2);
        lowertable.add(_2x).expand().top().right();

        TextButton _4x = new TextButton("4x", textButtonStyle);
        lowertable.row().padTop(2);
        lowertable.add(_4x).expand().top().right();

        TextButton _8x = new TextButton("8x", textButtonStyle);
        lowertable.row().padTop(2);
        lowertable.add(_8x).expand().top().right();

        normalSpeed.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("Normal speed");
                speedMultiplier = 1; // Set the speed multiplier to 1 when the normalSpeed button is clicked
            }
        });

        _2x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("2x");
                speedMultiplier = 2; // Set the speed multiplier to 2 when the _2x button is clicked
            }
        });

        _4x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("4x");
                speedMultiplier = 4; // Set the speed multiplier to 4 when the _4x button is clicked
            }
        });

        _8x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("8x");
                speedMultiplier = 8; // Set the speed multiplier to 4 when the _4x button is clicked
            }
        });
    }

    private static TextureRegionDrawable getColorPixel(Color blue) {
        Pixmap bgPixmap = new Pixmap(1, 1, Pixmap.Format.RGB565);
        bgPixmap.setColor(blue);
        bgPixmap.fill();
        return new TextureRegionDrawable(new TextureRegion(new Texture(bgPixmap)));
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        randomBabyBorn();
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
        timeLabel.setText("Date: " + currentDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        totalMoney.setText("Money: " + player.balance);

        Vector2 mouseScreenPosition = new Vector2(Gdx.input.getX(),Gdx.graphics.getHeight() - Gdx.input.getY());
        if (lastHoveredKid != null && lastHoveredKid.hit(mouseScreenPosition.x, mouseScreenPosition.y , false) != null) {
            isMouseOverKid = true;
        } else {
            isMouseOverKid = false;
        }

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

    private void buildActions(Table lowertable) {
        // money
        totalMoney = new Label("Money: $20000", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        totalMoney.setStyle(myLabelStyle);
        lowertable.add(totalMoney).expand().right().padRight(20);

        // actions
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.GRAY); // Set the color to gray
        pixmap.fill();

        // Create a TextureRegionDrawable from the Pixmap
        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(new Texture(pixmap)));

        // Create a TextButtonStyle
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font;
        textButtonStyle.up = drawable; // Set the up drawable to the created drawable

        // Create a TextButton
        TextButton bath = new TextButton("Bath the child", textButtonStyle);
        lowertable.row();
        lowertable.add(bath).expand().top().left().padLeft(10);

        TextButton food = new TextButton("Give food to the child", textButtonStyle);
        lowertable.row().padTop(2);
        lowertable.add(food).expand().top().left().padLeft(10);

        TextButton play = new TextButton("Play with the child", textButtonStyle);
        lowertable.row().padTop(2);
        lowertable.add(play).expand().top().left().padLeft(10);

        bath.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("bath");
                actions.takeBath(selectedKid);
                refreshKidsStats(selectedKid);
            }
        });
        food.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("food");
                actions.giveFood(selectedKid);
                refreshKidsStats(selectedKid);
            }
        });
        play.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("play");
                actions.playWith(selectedKid);
                refreshKidsStats(selectedKid);
            }
        });
    }

    private void refreshKidsStats(Kid selectedKid) {
        leftCellLabels[0].setText("Name: " + selectedKid.name);
        leftCellLabels[1].setText("Age: " + selectedKid.age);
        leftCellLabels[2].setText("Hunger: " + selectedKid.hunger);
        leftCellLabels[3].setText("Happiness: " + selectedKid.happiness);
        leftCellLabels[4].setText("Health: " + selectedKid.health);
    }

    private void randomBabyBorn() {
        boolean kidBorn = false; // This flag will be set to true when a new Kid is born
        System.out.println("randomBabyBorn called");

        for (int i = 0; i < 3 && !kidBorn; i++) { // The loop will exit if kidBorn is true
            for (int j = 0; j < 8 && !kidBorn; j++) { // The loop will exit if kidBorn is true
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
                            System.out.println("play");
                            selectedKid = (Kid) event.getListenerActor();
                            refreshKidsStats(selectedKid);
                        }
                        @Override
                        public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
//                            if (popup == null || !popup.isVisible()) {
//                                Kid hoveredKid = (Kid) event.getListenerActor();
//                                lastHoveredKid = hoveredKid;
//                                showPopup(hoveredKid);
//                                isMouseOverKid = true;
//                            }
                            System.out.println("enter");
                        }
                        @Override
                        public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                            if (!isMouseOverKid && popup != null && popup.isVisible()) {
                                Gdx.app.postRunnable(new Runnable() {
                                    @Override
                                    public void run() {

                                    }
                                });
                            }
                            System.out.println("exit");
                        }
                    });
                    stage.addActor(newKid);
                    break;
                }
            }
        }
    }


    private void showPopup(Kid hoveredKid) {
        System.out.println("showPopup called");
        // Create a new Dialog or Window object
        Window.WindowStyle windowStyle = new Window.WindowStyle();
        windowStyle.titleFont = font;
        popup = new Dialog(hoveredKid.name, windowStyle);

        // Create a white Pixmap
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();

        // Create a TextureRegionDrawable from the Pixmap
        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(new Texture(pixmap)));

        // Set the background of the popup to the created drawable
        popup.setBackground(drawable);

        // Set the position of the popup to the current mouse position
        popup.setPosition(40, 45);

        // Set the name of the popup to the kid's name
        popup.setName(hoveredKid.name);

        // Add the popup to the stage
        stage.addActor(popup);
    }


    private void hidePopup() {
        System.out.println("hidePopup called");
        popup.remove();
        popup = null;
    }
}
