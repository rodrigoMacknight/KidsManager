package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.*;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class KidsManagerLayout extends ScreenAdapter {
    private Batch batch;
    private Stage stage;
    private Camera camera;
    private Viewport viewport;
    BitmapFont font;
    public KidsManagerLayout() {
        // Initialize the all the dependencies
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new FitViewport(1200f, 720f);

        viewport.apply();
        camera.position.set(camera.viewportWidth / 2, camera.viewportHeight / 2, 0);
        camera.update();

        font = new BitmapFont(Gdx.files.internal("kids.fnt"));

        stage = new Stage(viewport, batch);
        stage.setDebugUnderMouse(true);

        Table mainTable = getMainTable();

        stage.addActor(mainTable);

    }

    public Table getMainTable() {

        // Create the main table
        Table mainTable = new Table();
        mainTable.setFillParent(true);

        Table leftTable = buildLeftTable();
        Table rightTable = buildRightTable();

        mainTable.add(leftTable).left().expandY().fillY().width((Gdx.graphics. getWidth() * 9) / 12);
        mainTable.add(rightTable).right().expandY().fillY().width((Gdx.graphics.getWidth() * 3) / 12);
//      mainTable.add(rightTable).height((float) (Gdx.graphics.getHeight() * 2) / 3).expandX().width(200).pad(28).fillY();

        return mainTable;
    }

    private Table buildRightTable() {
        Table rightTable = new Table();
        TextureRegionDrawable blue = getColorPixel(Color.BLUE);

        Table menuSelector = buildMenuSelector();
        Table menu = buildMenu();
//
        rightTable.setBackground(blue);

        rightTable.add(menu).expandX().fillX().height((Gdx.graphics.getHeight() * 15) / 20);
        rightTable.row();
        rightTable.add(menuSelector).expandX().fillX().height((Gdx.graphics.getHeight() * 5) / 20);

        return rightTable;
    }

    private Table buildMenu() {
        Table menuTable = new Table();
        TextureRegionDrawable red = getColorPixel(Color.RED);
        menuTable.setBackground(red);
        return menuTable;
    }

    private Table buildMenuSelector() {
        Table menuSelectorTable = new Table();
        TextureRegionDrawable yellow = getColorPixel(Color.YELLOW);
        menuSelectorTable.setBackground(yellow);
        return menuSelectorTable;
    }

    private Table buildLeftTable() {
        TextureRegionDrawable green = getColorPixel(Color.GREEN);
        Table leftTable = new Table();
        leftTable.setBackground(green);

        Table kidsPlace = buildKidsPlace();
        Table lowerMenu = buildLowerMenu();

        leftTable.add(kidsPlace).expand().fill().height((Gdx.graphics.getHeight() * 14) / 20);
        leftTable.row();
        leftTable.add(lowerMenu).expand().fill().height((Gdx.graphics.getHeight() * 6) / 20);

        return leftTable;
    }

    private Table buildLowerMenu() {
        Table lowerMenuTable = new Table();
        TextureRegionDrawable purple = getColorPixel(Color.PURPLE);
        lowerMenuTable.setBackground(purple);

        Table speedMenu = buildSpeedMenu();
        Table mainMenu = buildStatsMenu();
        lowerMenuTable.add(speedMenu).left().expandY().fillY().width((Gdx.graphics.getWidth() * 4) / 12);
        lowerMenuTable.add(mainMenu).right().expandY().fillY().width((Gdx.graphics.getWidth() * 8) / 12);

        return lowerMenuTable;
    }

    private Table buildStatsMenu() {
        Table mainMenuTable = new Table();
        TextureRegionDrawable white = getColorPixel(Color.WHITE);
        mainMenuTable.setBackground(white);
        return mainMenuTable;
    }

    private Table buildSpeedMenu() {
        Table speedMenuTable = new Table();
        TextureRegionDrawable cyan = getColorPixel(Color.CYAN);
        speedMenuTable.setBackground(cyan);
        return speedMenuTable;
    }

    private Table buildKidsPlace() {
        Table kidsPlaceTable = new Table();
        TextureRegionDrawable orange = getColorPixel(Color.ORANGE);
        kidsPlaceTable.setBackground(orange);
        return kidsPlaceTable;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);

    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1); // Set the clear color to black
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); // Clear the screen

        batch.begin();

        batch.end();

        stage.act();
        stage.draw();
    }

//    private void buildFrames() {
//        float frameWidth = 130;
//        float frameHeight = 130;
//        float padding = 7;
//        float xoffset = 40;
//        float yoffset = -20;
//
//        for (int i = 0; i < 3; i++) {
//            for (int j = 0; j < 6; j++) {
//                Texture frameTexture = new Texture(Gdx.files.internal("frame.png"));
//
//                float x = j * (frameWidth + padding) + xoffset;
//                float y = Gdx.graphics.getHeight() - ((i + 1) * (frameHeight + padding)) + yoffset;
//                KidsHolder kidsHolder = new KidsHolder(frameTexture,x,y);
//                kidsHolders[i][j] = kidsHolder;
//
//                stage.addActor(kidsHolder);
//            }
//        }
//    }
//
//    private Table buildLeftTable(TextureRegionDrawable colour) {
//        leftTable = new Table();
//        leftTable.setBackground(colour);
//        leftTable.pad(0);
//        leftTable.align(Align.bottomLeft);
//
//        Pixmap pixmapRight = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
//        pixmapRight.setColor(Color.GREEN);
//        pixmapRight.fill();
//
//        Pixmap pixmapLeft = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
//        pixmapLeft.setColor(Color.WHITE);
//        pixmapLeft.fill();
//
//        TextureRegionDrawable drawableRight = new TextureRegionDrawable(new TextureRegion(new Texture(pixmapRight)));
//        TextureRegionDrawable drawableLeft = new TextureRegionDrawable(new TextureRegion(new Texture(pixmapLeft)));
//
//        Table leftSection = new Table();
//        leftSection.setBackground(drawableLeft);
//
//        Table rightSection = new Table();
//        rightSection.setBackground(drawableRight);
//        rightSection.add(new Label("status", new Label.LabelStyle(new BitmapFont(), Color.BLACK)));
//        for (int i = 0; i < 5; i++) {
//            rightSection.row();
//            statusCellLabels[i] = new Label("cell" + i, new Label.LabelStyle(new BitmapFont(), Color.BLACK));
//            rightSection.add(statusCellLabels[i]).expand().fill().pad(10);
//        }
//
//        leftTable.add(leftSection).width(Gdx.graphics.getWidth() / 5).bottom().left().expand();
//        leftTable.add(rightSection).width((Gdx.graphics.getWidth() / 5) * 3).bottom().expand().right();
//
//        buildTimeMenu(leftSection);
//
//        return leftTable;
//    }
//
//    private Table buildRightTable(TextureRegionDrawable colour) {
////        leftTable = new Table();
////        leftTable.setBackground(colour);
////        leftTable.pad(0);
////        leftTable.align(Align.bottomLeft);
//        Table rightTable = new Table();
//        rightTable.setBackground(colour);
//        rightTable.align(Align.topLeft);
//
//        // Create a Pixmap for each section and set its color
//        Pixmap pixmapBottom = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
//        pixmapBottom.setColor(Color.RED);
//        pixmapBottom.fill();
//
//        // Create a TextureRegionDrawable from each Pixmap
//        TextureRegionDrawable drawableTop = new TextureRegionDrawable(new TextureRegion(new Texture(pixmapBottom)));
//
//        Table topSection = new Table();
//        topSection.add(new Label("actions", new Label.LabelStyle(new BitmapFont(), Color.BLACK)));
//        rightTable.add(topSection).width(200).expand().fillY();
//
//        Table bottomSection = new Table();
//        bottomSection.setBackground(drawableTop);
//        rightTable.add(bottomSection).height(200).width(200).expand().bottom();
//
//        buildActions(topSection);
//        return rightTable;
//    }
//
//    private void buildTimeMenu(Table lowertable) {
//        // Create a TextButtonStyle
//        timeLabel = new Label("Time: 0", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
//        timeLabel.setStyle(myLabelStyle);
//        lowertable.add(timeLabel).expand().top();
//
//        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
//        pixmap.setColor(Color.GRAY); // Set the color to gray
//        pixmap.fill();
//
//        // Create a TextureRegionDrawable from the Pixmap
//        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(new Texture(pixmap)));
//
//        // Create a TextButtonStyle
//        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
//        textButtonStyle.font = font;
//        textButtonStyle.up = drawable; // Set the up drawable to the created drawable
//
//        // Create a TextButton
//        TextButton normalSpeed = new TextButton("Normal Speed", textButtonStyle);
//        lowertable.row();
//        lowertable.add(normalSpeed).expand().top().center();
//
//        TextButton _2x = new TextButton("2x", textButtonStyle);
//        lowertable.row().padTop(2);
//        lowertable.add(_2x).expand().top().center();
//
//        TextButton _4x = new TextButton("4x", textButtonStyle);
//        lowertable.row().padTop(2);
//        lowertable.add(_4x).expand().top().center();
//
//        TextButton _8x = new TextButton("8x", textButtonStyle);
//        lowertable.row().padTop(2);
//        lowertable.add(_8x).expand().top().center();
//
//        normalSpeed.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                System.out.println("Normal speed");
//                speedMultiplier = 1; // Set the speed multiplier to 1 when the normalSpeed button is clicked
//            }
//        });
//
//        _2x.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                System.out.println("2x");
//                speedMultiplier = 2; // Set the speed multiplier to 2 when the _2x button is clicked
//            }
//        });
//
//        _4x.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                System.out.println("4x");
//                speedMultiplier = 4; // Set the speed multiplier to 4 when the _4x button is clicked
//            }
//        });
//
//        _8x.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                System.out.println("8x");
//                speedMultiplier = 8; // Set the speed multiplier to 4 when the _4x button is clicked
//            }
//        });
//    }
//
//    private static TextureRegionDrawable getColorPixel(Color blue) {
//        Pixmap bgPixmap = new Pixmap(1, 1, Pixmap.Format.RGB565);
//        bgPixmap.setColor(blue);
//        bgPixmap.fill();
//        return new TextureRegionDrawable(new TextureRegion(new Texture(bgPixmap)));
//    }
//
//    @Override
//    public void show() {
//        Gdx.input.setInputProcessor(stage);
//        randomBabyBorn();
//    }
//
//
//    @Override
//    public void render(float delta) {
//        Gdx.gl.glClearColor(0, 0, 0, 1); // Set the clear color to black
//        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); // Clear the screen
//        elapsedTime += delta * speedMultiplier;
//        // Draw the background image
//        if (elapsedTime >= 1) {
//            currentDate = currentDate.plusDays(1);
//            elapsedTime = 0;
//            updateDay();
//        }
//
//        // Update the Label and money
//        timeLabel.setText("Date: " + currentDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
//        totalMoney.setText("Money: " + player.balance);
//
//        Vector2 mouseScreenPosition = new Vector2(Gdx.input.getX(),Gdx.graphics.getHeight() - Gdx.input.getY());
//        if (lastHoveredKid != null && lastHoveredKid.hit(mouseScreenPosition.x, mouseScreenPosition.y , false) != null) {
//            isMouseOverKid = true;
//        } else {
//            isMouseOverKid = false;
//        }
//
//        batch.begin();
//        batch.draw(background, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
//        batch.end();
//
//        stage.act();
//        stage.draw();
//    }
//
//    private void updateDay() {
//        if (currentDate.getDayOfMonth() == 1 && currentDate.getMonthValue() % 2 == 0) {
//            randomBabyBorn(); // Replace with your row, col and newFramePath
//        }
//    }
//
//    private void buildActions(Table topTable) {
//
//        // money
//        totalMoney = new Label("Money: $20000", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
//        totalMoney.setStyle(myLabelStyle);
//        topTable.add(totalMoney).expand().top();
//
//        // actions
//        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
//        pixmap.setColor(Color.GRAY); // Set the color to gray
//        pixmap.fill();
//
//        // Create a TextureRegionDrawable from the Pixmap
//        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(new Texture(pixmap)));
//
//        // Create a TextButtonStyle
//        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
//        textButtonStyle.font = font;
//        textButtonStyle.up = drawable; // Set the up drawable to the created drawable
//
//        // Create a TextButton
//        TextButton bath = new TextButton("Bath the child", textButtonStyle);
//        topTable.row();
//        topTable.add(bath).expand().top().center().padLeft(0);
//
//        TextButton food = new TextButton("Give food to the child", textButtonStyle);
//        topTable.row().padTop(2);
//        topTable.add(food).expand().top().center().padLeft(0);
//
//        TextButton play = new TextButton("Play with the child", textButtonStyle);
//        topTable.row().padTop(2);
//        topTable.add(play).expand().top().center().padLeft(0);
//
//        bath.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                System.out.println("bath");
//                if (selectedKid != null) {
//                    actions.takeBath(selectedKid);
//                    refreshKidsStats(selectedKid);
//                }
//            }
//        });
//        food.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                System.out.println("food");
//                if (selectedKid != null) {
//                    actions.giveFood(selectedKid);
//                    refreshKidsStats(selectedKid);
//                }
//            }
//        });
//        play.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                System.out.println("play");
//                if (selectedKid != null) {
//                    actions.playWith(selectedKid);
//                    refreshKidsStats(selectedKid);
//                }
//            }
//        });
//    }
//
//    private void refreshKidsStats(Kid selectedKid) {
//        statusCellLabels[0].setText("Name: " + selectedKid.name);
//        statusCellLabels[1].setText("Age: " + selectedKid.age);
//        statusCellLabels[2].setText("Hunger: " + selectedKid.hunger);
//        statusCellLabels[3].setText("Happiness: " + selectedKid.happiness);
//        statusCellLabels[4].setText("Health: " + selectedKid.health);
//    }
//
//    private void randomBabyBorn() {
//        boolean kidBorn = false; // This flag will be set to true when a new Kid is born
//        System.out.println("randomBabyBorn called");
//
//        for (int i = 0; i < 3 && !kidBorn; i++) { // The loop will exit if kidBorn is true
//            for (int j = 0; j < 6 && !kidBorn; j++) { // The loop will exit if kidBorn is true
//                if (kidsHolders[i][j].kid == null) {
//                    float frameImageX = kidsHolders[i][j].getX();
//                    float frameImageY = kidsHolders[i][j].getY();
//                    System.out.println("Kid born at " + frameImageX + " " + frameImageY);
//                    Kid newKid = new Kid(frameImageX, frameImageY);
//                    kidsHolders[i][j].setKid(newKid);
//
//                    kidBorn = true; // Set the flag to true to exit the loops
//
//                    newKid.addListener(new ClickListener() {
//                        @Override
//                        public void clicked(InputEvent event, float x, float y) {
//                            System.out.println("play");
//                            Kid clickedKid = (Kid) event.getListenerActor();
//                            if (selectedKid == clickedKid) {
//                                selectedKid = null;
//                            } else {
//                                selectedKid = clickedKid;
//                            }
//                            if (selectedKid != null) {
//                                refreshKidsStats(selectedKid);
//                            }
//                        }
//                        @Override
//                        public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
////                            if (popup == null || !popup.isVisible()) {
////                                Kid hoveredKid = (Kid) event.getListenerActor();
////                                lastHoveredKid = hoveredKid;
////                                showPopup(hoveredKid);
////                                isMouseOverKid = true;
////                            }
//                            System.out.println("enter");
//                        }
//                        @Override
//                        public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
//                            if (!isMouseOverKid && popup != null && popup.isVisible()) {
//                                Gdx.app.postRunnable(new Runnable() {
//                                    @Override
//                                    public void run() {
//
//                                    }
//                                });
//                            }
//                            System.out.println("exit");
//                        }
//                    });
//                    stage.addActor(newKid);
//                    break;
//                }
//            }
//        }
//    }
//
//
//    private void showPopup(Kid hoveredKid) {
//        System.out.println("showPopup called");
//        // Create a new Dialog or Window object
//        Window.WindowStyle windowStyle = new Window.WindowStyle();
//        windowStyle.titleFont = font;
//        popup = new Dialog(hoveredKid.name, windowStyle);
//
//        // Create a white Pixmap
//        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
//        pixmap.setColor(Color.WHITE);
//        pixmap.fill();
//
//        // Create a TextureRegionDrawable from the Pixmap
//        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(new Texture(pixmap)));
//
//        // Set the background of the popup to the created drawable
//        popup.setBackground(drawable);
//
//        // Set the position of the popup to the current mouse position
//        popup.setPosition(40, 45);
//
//        // Set the name of the popup to the kid's name
//        popup.setName(hoveredKid.name);
//
//        // Add the popup to the stage
//        stage.addActor(popup);
//    }
//
//
//    private void hidePopup() {
//        System.out.println("hidePopup called");
//        popup.remove();
//        popup = null;
//    }
    private static TextureRegionDrawable getColorPixel(Color blue) {
        Pixmap bgPixmap = new Pixmap(1, 1, Pixmap.Format.RGB565);
        bgPixmap.setColor(blue);
        bgPixmap.fill();
        return new TextureRegionDrawable(new TextureRegion(new Texture(bgPixmap)));
    }
}
