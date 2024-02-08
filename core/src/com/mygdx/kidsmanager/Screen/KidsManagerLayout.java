package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.*;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class KidsManagerLayout extends ScreenAdapter {
    private Batch batch;
    private Stage stage;
    private Camera camera;
    private Viewport viewport;
    static BitmapFont font;
    private static Label totalMoney;
    private static Label.LabelStyle myLabelStyle;
    public KidsManagerLayout(PlayScreen playScreen) {
        // Initialize the all the dependencies
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new FitViewport(1200f, 720f);

        viewport.apply();
        camera.position.set(camera.viewportWidth / 2, camera.viewportHeight / 2, 0);
        camera.update();

        font = new BitmapFont(Gdx.files.internal("kids.fnt"));
        myLabelStyle = new Label.LabelStyle(font, Color.WHITE);

        stage = new Stage(viewport, batch);
        stage.setDebugUnderMouse(true);

        Table mainTable = buildMainTable();
        totalMoney = new Label("", myLabelStyle);
        stage.addActor(mainTable);
//        this.playScreen = playScreen;
    }

    public static void setTotalValue(String totalMoneyText) {
        totalMoney.setText(totalMoneyText);
    }

    public Table buildMainTable() {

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
        buildActionButtons(menuTable);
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
        PlayScreen.buildStatus(mainMenuTable);
        return mainMenuTable;
    }

    private Table buildSpeedMenu() {
        Table speedMenuTable = new Table();
        TextureRegionDrawable cyan = getColorPixel(Color.CYAN);
        speedMenuTable.setBackground(cyan);

        PlayScreen.buildTimeMenu(speedMenuTable);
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

    private static TextureRegionDrawable getColorPixel(Color blue) {
        Pixmap bgPixmap = new Pixmap(1, 1, Pixmap.Format.RGB565);
        bgPixmap.setColor(blue);
        bgPixmap.fill();
        return new TextureRegionDrawable(new TextureRegion(new Texture(bgPixmap)));
    }
    public static TextButton[] buildActionButtons(Table table) {
        TextButton[] buttons = new TextButton[3];

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.GRAY);
        pixmap.fill();

        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(new Texture(pixmap)));
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font;
        textButtonStyle.up = drawable;

        buttons[0] = new TextButton("Bath the child", textButtonStyle);
        table.row();
        table.add(buttons[0]).expand().top().center().padLeft(0);

        buttons[1] = new TextButton("Give food to the child", textButtonStyle);
        table.row().padTop(2);
        table.add(buttons[1]).expand().top().center().padLeft(0);

        buttons[2] = new TextButton("Play with the child", textButtonStyle);
        table.row().padTop(2);
        table.add(buttons[2]).expand().top().center().padLeft(0);

        return buttons;
    }
}
