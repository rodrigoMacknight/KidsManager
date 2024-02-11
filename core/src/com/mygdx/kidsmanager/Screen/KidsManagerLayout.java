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
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.mygdx.kidsmanager.domain.Kid;

import java.util.ArrayList;
import java.util.List;

public class KidsManagerLayout extends ScreenAdapter {
    public ImageButton bathBottom;
    public ImageButton foodBottom;
    public ImageButton playBottom;
    public ImageButton diapersBottom;
    public ImageButton medicBottom;
    public ImageButton sleepBottom;
    public ImageButton socializeBottom;
    private  Label timeLabel;

    BitmapFont font16;
    BitmapFont font10;
   // private final Label totalMoney;
    private final Label salary;
    private final Label kidsBalance;
    private final Label kidsIncome;
    private final Label playerBalance;
    private final Label.LabelStyle myLabelStyle;
    private final Label.LabelStyle myLabelStyle2;
    private final List<Label> statusCellLabels = new ArrayList<>();
    Table leftTable;

    public KidsManagerLayout(Stage stage) {
        // Create  bitmapFont
        font16 = new BitmapFont(Gdx.files.internal("pressStart12.fnt"));
        myLabelStyle = new Label.LabelStyle(font16, Color.WHITE);

        font10 = new BitmapFont(Gdx.files.internal("pressStart10.fnt"));
        myLabelStyle2 = new Label.LabelStyle(font10, Color.WHITE);

        salary = new Label("Salary: 2000", myLabelStyle);
        kidsBalance = new Label("Kids $: 8000", myLabelStyle);
        kidsIncome = new Label("Kids Income: 4000", myLabelStyle);
        playerBalance = new Label("Player $: 0", myLabelStyle);

    }


    public Table buildMainTable() {
        // Create the main table
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.setHeight(Gdx.graphics.getHeight());
        mainTable.setWidth(Gdx.graphics.getWidth());

        System.out.println("mainTable height: " + mainTable.getHeight());
        System.out.println("mainTable width: " + mainTable.getWidth());

        Table leftTable = buildLeftTable();
        Table rightTable = buildRightTable();

        rightTable.setWidth((Gdx.graphics.getWidth() * 3) / 12);
        mainTable.add(leftTable).left().expandY().fillY().width(leftTable.getWidth());
        mainTable.add(rightTable).right().expandY().fillY().width(rightTable.getWidth());

        return mainTable;
    }


    private Table buildRightTable() {
        Table rightTable = new Table();
        TextureRegionDrawable blue = getColorPixel(Color.BLUE);

        Table menu = buildActionsMenu();
        Table menuSelector = buildMenuSelector();

        rightTable.setBackground(blue);

        rightTable.add(menu).expandX().fillX().height((Gdx.graphics.getHeight() * 15) / 20);
        rightTable.row();
        rightTable.add(menuSelector).expandX().fillX().height((Gdx.graphics.getHeight() * 5) / 20);

        return rightTable;
    }

    private Table buildActionsMenu() {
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
        leftTable.setWidth((Gdx.graphics. getWidth() * 9) / 12);

        Table kidsPlace = buildKidsPlace();
        Table lowerMenu = buildLowerMenu(leftTable);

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
//        lowertable.debugTable();

        lowertable.top().left();


        // Time label
        timeLabel = new Label("Time: 0", new Label.LabelStyle(font16, Color.WHITE));
        timeLabel.setStyle(myLabelStyle);

        // First row for playerBalance and timeLabel
        lowertable.row().top().left();
        lowertable.add(playerBalance).pad(2).top().left();
        lowertable.add(timeLabel).expandX().top().left();
        lowertable.row();

        // Multiplier buttonStyle
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font16;
        textButtonStyle.up = getColorPixel(Color.GRAY);; // Set the up drawable to the created drawable

        // Create a TextButton
        TextButton normalSpeed = new TextButton("1x", textButtonStyle);
        TextButton _2x = new TextButton("2x", textButtonStyle);
        TextButton _4x = new TextButton("4x", textButtonStyle);
        TextButton _8x = new TextButton("8x", textButtonStyle);


        lowertable.row();
        lowertable.add(kidsBalance).pad(2);
        lowertable.row();
        lowertable.add(kidsIncome).fillX().pad(2);
        lowertable.row();
        lowertable.add(salary).pad(2);
        lowertable.row();

        lowertable.add(normalSpeed).bottom();
        lowertable.add(_2x).bottom();
        lowertable.add(_4x).bottom();
        lowertable.add(_8x).bottom();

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

    private Table buildLowerMenu(Table leftTable) {
        Table lowerMenuTable = new Table();
        TextureRegionDrawable purple = getColorPixel(Color.PURPLE);
        lowerMenuTable.setBackground(purple);

        Table speedMenu = buildSpeedMenu();
        Table statsMenu = buildStatsMenu();

        System.out.println("speedMenuTable width: " + speedMenu.getWidth());
        System.out.println("statsMenuTable width: " + statsMenu.getWidth());
        System.out.println("leftTable.getWidth() " + leftTable.getWidth());
        //speedMenu.setFillParent(true);
        //3 of 12 is the right table

        lowerMenuTable.add(statsMenu).left().expandY().fillY().width((leftTable.getWidth() * 8) / 12);
        lowerMenuTable.add(speedMenu).right().expandY().fillY().width((leftTable.getWidth() * 4) / 12);

        return lowerMenuTable;
    }

    private static TextureRegionDrawable getColorPixel(Color blue) {
        Pixmap bgPixmap = new Pixmap(1, 1, Pixmap.Format.RGB565);
        bgPixmap.setColor(blue);
        bgPixmap.fill();
        return new TextureRegionDrawable(new TextureRegion(new Texture(bgPixmap)));
    }
    public void buildActionButtons(Table table) {
        TextureRegionDrawable grayTexture = getColorPixel(Color.GRAY);
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font16;
        textButtonStyle.up = grayTexture;

        bathBottom = buildButton("buttons/bathBtn.png" );
        foodBottom = buildButton("buttons/foodBtn.png");
        playBottom = buildButton("buttons/playBtn.png");

        diapersBottom = buildButton("buttons/diapersBtn.png");
        medicBottom = buildButton("buttons/medicBtn.png");
        sleepBottom = buildButton("buttons/napBtn.png");

        socializeBottom = buildButton("buttons/socializeBtn.png");

        TextButton button8 = new TextButton("Btn 8", textButtonStyle);
        TextButton button9 = new TextButton("Btn 9", textButtonStyle);

        // Set the width and height of the buttons to be the same to make them square
         // You can adjust this value as needed
        float buttonSize = 75f;


        button8.setSize(buttonSize, buttonSize);
        button9.setSize(buttonSize, buttonSize);
        // Add three buttons to each row
        table.row();
        table.add(bathBottom).top().center().padLeft(0);
        table.add(foodBottom).top().center().padLeft(0);
        table.add(playBottom).top().center().padLeft(0);

        table.row().padTop(2);
        table.add(diapersBottom).expand().top().center().padLeft(0);
        table.add(medicBottom).expand().top().center().padLeft(0);
        table.add(sleepBottom).expand().top().center().padLeft(0);

        table.row().padTop(2);
        table.add(socializeBottom).expand().top().center().padLeft(0);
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

    private ImageButton buildButton(String path) {
        float buttonSize = 75f;
        Texture bathBtnTexture = new Texture(Gdx.files.internal(path));
        TextureRegionDrawable bathBtnDrawable = new TextureRegionDrawable(new TextureRegion(bathBtnTexture));
        bathBtnDrawable.setMinSize(75,75);
        ImageButton button1 = new ImageButton(bathBtnDrawable);
        button1.setSize(buttonSize, buttonSize);
        return button1;
    }

    private void buildStatus(Table table) {
        for (int i = 0; i < 11; i++) {
            Label newLabel = new Label("cell" + i, myLabelStyle2);
            statusCellLabels.add(newLabel);
            table.add(newLabel).expand().fill().pad(10);
            if (i != 0) { // If it's not the first row
                // Add two more statusCellLabels to the row
                Label newLabel1 = new Label("cell" + (++i), myLabelStyle2);
                statusCellLabels.add(newLabel1);
                table.add(newLabel1).expand().fill().pad(10);
                Label newLabel2 = new Label("cell" + (++i), myLabelStyle2);
                statusCellLabels.add(newLabel2);
                table.add(newLabel2).expand().fill().pad(10);
            }
            table.row();
        }
        System.out.println("statusCellLabels" + statusCellLabels.size());
    }

    public ImageButton getBathBottom() {
        return bathBottom;
    }

    public ImageButton getFoodBottom() {
        return foodBottom;
    }

    public ImageButton getPlayBottom() {
        return playBottom;
    }

    public void refreshKidsStats(Kid selectedKid) {
        statusCellLabels.get(0).setText("Name: " + selectedKid.name);
        statusCellLabels.get(1).setText("Age: " + selectedKid.age);
        statusCellLabels.get(2).setText("Hunger: " + selectedKid.hunger);
        statusCellLabels.get(3).setText("Happiness: " + selectedKid.happiness);
        statusCellLabels.get(4).setText("Health: " + selectedKid.health);
        statusCellLabels.get(5).setText("Higiene: " + selectedKid.higiene);
        statusCellLabels.get(6).setText("Energy: " + selectedKid.energy);
        statusCellLabels.get(7).setText("Social: " + selectedKid.social);
        statusCellLabels.get(8).setText("Education: " + selectedKid.education);
    }

    public void setTotalValue(String totalMoneyText) {
        kidsBalance.setText(totalMoneyText);
    }


    public void setDate(String format) {
        if(this.timeLabel != null) {
            this.timeLabel.setText(format);
        }
    }
}
