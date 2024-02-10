package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.mygdx.kidsmanager.domain.Kid;

public class KidsManagerLayout extends ScreenAdapter {
    private TextButton bathBottom;
    public TextButton foodBottom;
    public TextButton playBottom;

    private  Label timeLabel;

    BitmapFont font;
    private final Label totalMoney;
    private final Label.LabelStyle myLabelStyle;
    private final Label[] statusCellLabels = new Label[5];
    Table leftTable;

    public KidsManagerLayout(Stage stage) {
        // Initialize all the dependencies

        font = new BitmapFont(Gdx.files.internal("kids.fnt"));
        myLabelStyle = new Label.LabelStyle(font, Color.WHITE);

        Table mainTable = buildMainTable();
        totalMoney = new Label("", myLabelStyle);

       // menuTable = buildMenu();

        stage.addActor(mainTable);
    }


    public Table buildMainTable() {
        // Create the main table
        Table mainTable = new Table();
        mainTable.setFillParent(true);

        leftTable = buildLeftTable();
        Table rightTable = buildRightTable();

        rightTable.setWidth((Gdx.graphics.getWidth() * 3) / 12);
        mainTable.add(leftTable).left().expandY().fillY().width(leftTable.getWidth());
        mainTable.add(rightTable).right().expandY().fillY().width(rightTable.getWidth());

        return mainTable;
    }


    private Table buildRightTable() {
        Table rightTable = new Table();
        TextureRegionDrawable blue = getColorPixel(Color.BLUE);

        Table menu = buildMenu();
        Table menuSelector = buildMenuSelector();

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
        leftTable = new Table();
        leftTable.setBackground(green);
        leftTable.setWidth((Gdx.graphics. getWidth() * 9) / 12);

        Table kidsPlace = buildKidsPlace();
        Table lowerMenu = buildLowerMenu();

        leftTable.add(kidsPlace).expand().fill().height((Gdx.graphics.getHeight() * 14) / 20);
        leftTable.row();
        leftTable.add(lowerMenu).expand().fill().height((Gdx.graphics.getHeight() * 6) / 20);

        return leftTable;
    }



    private Table buildStatsMenu() {
        Table mainMenuTable = new Table();
        TextureRegionDrawable white = getColorPixel(Color.WHITE);
        mainMenuTable.setBackground(white);
        buildStatus(mainMenuTable);
        return mainMenuTable;
    }

    private Table buildSpeedMenu() {
        Table speedMenuTable = new Table();
        TextureRegionDrawable cyan = getColorPixel(Color.CYAN);
        speedMenuTable.setBackground(cyan);

        buildTimeMenu(speedMenuTable);
        return speedMenuTable;
    }

    public void buildTimeMenu(Table lowertable) {
        lowertable.debugTable();
        // Create a TextButtonStyle
        timeLabel = new Label("Time: 0", new Label.LabelStyle(font, Color.WHITE));
        timeLabel.setStyle(myLabelStyle);
        lowertable.add(timeLabel).expandX().top();
        lowertable.row();

        // Create a TextButtonStyle
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font;
        textButtonStyle.up = getColorPixel(Color.GRAY);; // Set the up drawable to the created drawable

        // Create a TextButton
        TextButton normalSpeed = new TextButton("1x", textButtonStyle);
        TextButton _2x = new TextButton("2x", textButtonStyle);
        TextButton _4x = new TextButton("4x", textButtonStyle);
        TextButton _8x = new TextButton("8x", textButtonStyle);

        lowertable.add(normalSpeed).center();
        lowertable.add(_2x).center();
        lowertable.add(_4x).center();
        lowertable.add(_8x).center();


        normalSpeed.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("Normal speed");
                PlayScreen.speedMultiplier = 1; // Set the speed multiplier to 1 when the normalSpeed button is clicked
            }
        });

        _2x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("2x");
                PlayScreen.speedMultiplier = 2; // Set the speed multiplier to 2 when the _2x button is clicked
            }
        });

        _4x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("4x");
                PlayScreen.speedMultiplier = 4; // Set the speed multiplier to 4 when the _4x button is clicked
            }
        });

        _8x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("8x");
                PlayScreen.speedMultiplier = 48; // Set the speed multiplier to 4 when the _4x button is clicked
            }
        });
    }

    private Table buildKidsPlace() {
        Table kidsPlaceTable = new Table();
        TextureRegionDrawable orange = getColorPixel(Color.ORANGE);
        kidsPlaceTable.setBackground(orange);
        return kidsPlaceTable;
    }

    private Table buildLowerMenu() {
        Table lowerMenuTable = new Table();
        TextureRegionDrawable purple = getColorPixel(Color.PURPLE);
        lowerMenuTable.setBackground(purple);

        Table speedMenu = buildSpeedMenu();
        Table statsMenu = buildStatsMenu();
        System.out.println("leftTable.getWidth() " + leftTable.getWidth());
        //speedMenu.setFillParent(true);
        //3 of 12 is the right table
        lowerMenuTable.add(speedMenu).left().expandY().fillY().width((leftTable.getWidth() * 4) / 12);
        lowerMenuTable.add(statsMenu).right().expandY().fillY().width((leftTable.getWidth() * 8) / 12);

        return lowerMenuTable;
    }

    private static TextureRegionDrawable getColorPixel(Color blue) {
        Pixmap bgPixmap = new Pixmap(1, 1, Pixmap.Format.RGB565);
        bgPixmap.setColor(blue);
        bgPixmap.fill();
        return new TextureRegionDrawable(new TextureRegion(new Texture(bgPixmap)));
    }
    public void buildActionButtons(Table table) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.GRAY);
        pixmap.fill();

        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(new Texture(pixmap)));
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font;
        textButtonStyle.up = drawable;

        // Create buttons
        TextButton button1 = new TextButton("Btn 1", textButtonStyle);
        TextButton button2 = new TextButton("Btn 2", textButtonStyle);
        TextButton button3 = new TextButton("Btn 3", textButtonStyle);
        TextButton button4 = new TextButton("Btn 4", textButtonStyle);
        TextButton button5 = new TextButton("Btn 5", textButtonStyle);
        TextButton button6 = new TextButton("Btn 6", textButtonStyle);
        TextButton button7 = new TextButton("Btn 7", textButtonStyle);
        TextButton button8 = new TextButton("Btn 8", textButtonStyle);
        TextButton button9 = new TextButton("Btn 9", textButtonStyle);

        // Set the width and height of the buttons to be the same to make them square
        float buttonSize = 75f; // You can adjust this value as needed
        button1.setSize(buttonSize, buttonSize);
        button2.setSize(buttonSize, buttonSize);
        button3.setSize(buttonSize, buttonSize);
        button4.setSize(buttonSize, buttonSize);
        button5.setSize(buttonSize, buttonSize);
        button6.setSize(buttonSize, buttonSize);
        button7.setSize(buttonSize, buttonSize);
        button8.setSize(buttonSize, buttonSize);
        button9.setSize(buttonSize, buttonSize);
        // Add three buttons to each row
        table.row();
        table.add(button1).expand().top().center().padLeft(0);
        table.add(button2).expand().top().center().padLeft(0);
        table.add(button3).expand().top().center().padLeft(0);

        table.row().padTop(2);
        table.add(button4).expand().top().center().padLeft(0);
        table.add(button5).expand().top().center().padLeft(0);
        table.add(button6).expand().top().center().padLeft(0);

        table.row().padTop(2);
        table.add(button7).expand().top().center().padLeft(0);
        table.add(button8).expand().top().center().padLeft(0);
        table.add(button9).expand().top().center().padLeft(0);

//        bathBottom = new TextButton("Bath the child", textButtonStyle);
//        table.row();
//        table.add(bathBottom).expand().top().center().padLeft(0);
//
//        foodBottom = new TextButton("Give food to the child", textButtonStyle);
//        table.row().padTop(2);
//        table.add(foodBottom).expand().top().center().padLeft(0);
//
//        playBottom = new TextButton("Play with the child", textButtonStyle);
//        table.row().padTop(2);
//        table.add(playBottom).expand().top().center().padLeft(0);
    }

    private void buildStatus(Table table){
        for (int i = 0; i < 5; i++) {
            table.row();
            statusCellLabels[i] = new Label("cell" + i, new Label.LabelStyle(new BitmapFont(), Color.BLACK));
            table.add(statusCellLabels[i]).expand().fill().pad(10);
        }
    }
    public TextButton getBathBottom() {
        return bathBottom;
    }

    public TextButton getFoodBottom() {
        return foodBottom;
    }

    public TextButton getPlayBottom() {
        return playBottom;
    }



    public void refreshKidsStats(Kid selectedKid) {
        statusCellLabels[0].setText("Name: " + selectedKid.name);
        statusCellLabels[1].setText("Age: " + selectedKid.age);
        statusCellLabels[2].setText("Hunger: " + selectedKid.hunger);
        statusCellLabels[3].setText("Happiness: " + selectedKid.happiness);
        statusCellLabels[4].setText("Health: " + selectedKid.health);
    }

    public void setTotalValue(String totalMoneyText) {
        totalMoney.setText(totalMoneyText);
    }


    public void setDate(String format) {
        this.timeLabel.setText(format);
    }
}
