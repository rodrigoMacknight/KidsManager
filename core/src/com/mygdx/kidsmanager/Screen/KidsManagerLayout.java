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
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.mygdx.kidsmanager.domain.*;

import java.util.ArrayList;
import java.util.List;

public class KidsManagerLayout {

    public ImageButton reggaeBoyButton;
    public ImageButton emoGirlButton;
    public ImageButton babySitterWomanButton;
    public ImageButton babySitterManButton;

    public ImageButton blondyBtn;
    public ImageButton armyManBtn;
    public ImageButton punkMan;
    public ImageButton coach;
    public ImageButton veia;

    public ImageButton bathButton;
    public ImageButton foodButton;
    public ImageButton playButton;
    public ImageButton hitKidButton;
    public ImageButton medicButton;
    public ImageButton sleepButton;
    public ImageButton socializeButton;
    public ImageButton exerciseButton;
    public ImageButton studyButton;
    public ImageButton guitarButton;
    public ImageButton playstationButton;

    public ImageButton psychatristButton;
    private Label timeLabel;
    BitmapFont font12;
    BitmapFont font10;
    private Label salary;
    private Label kidsBalance;
    private Label kidsIncome;
    private Label playerBalance;
    private final Label.LabelStyle myLabelStyle;
    private final Label.LabelStyle myLabelStyle2;
    private final List<Label> statusCellLabels = new ArrayList<>();
    private final Stage stage;
    public Label actionMenuLogLabel;
    private KidsActions actions;
    public HireActions hireActions;
    Texture reggaeBoyButtonUp = new Texture(Gdx.files.internal("hires/reggaeBoy.png"));
    Texture emoGirlButtonUp = new Texture(Gdx.files.internal("hires/emogirl.png"));
    Texture babySitterWomanButtonUp = new Texture(Gdx.files.internal("hires/babysitterMatureMan.png"));
    Texture babySitterManButtonUp = new Texture(Gdx.files.internal("hires/babySitterMatureWoman.png"));
    Texture blondyBtnUp = new Texture(Gdx.files.internal("hires/blondy.png"));
    Texture armyManUp = new Texture(Gdx.files.internal("hires/armyMan.png"));
    Texture coachUp = new Texture(Gdx.files.internal("hires/coach.png"));
    Texture veiaUp = new Texture(Gdx.files.internal("hires/veia.png"));
    Texture punkManUp = new Texture(Gdx.files.internal("hires/punkMan.png"));

    public KidsManagerLayout(Stage stage) {
        font12 = new BitmapFont(Gdx.files.internal("pressStart12.fnt"));
        myLabelStyle = new Label.LabelStyle(font12, Color.WHITE);

        font10 = new BitmapFont(Gdx.files.internal("pressStart10.fnt"));
        myLabelStyle2 = new Label.LabelStyle(font10, Color.WHITE);

        actionMenuLogLabel = new Label("", myLabelStyle);
        stage.addActor(actionMenuLogLabel);

        this.stage = stage;
    }

    private MenuState currentMenuState = MenuState.ACTION_MENU;

    public Table buildMainTable() {
        Table mainTable = new Table();
        mainTable.setFillParent(true);

        mainTable.setHeight(stage.getHeight());
        mainTable.setWidth(stage.getWidth());

        Table leftTable = buildLeftTable();
        Table rightTable = buildRightTable();

        mainTable.add(leftTable).left().expandY().fillY().width(leftTable.getWidth());
        mainTable.add(rightTable).right().expandY().fillY().width(rightTable.getWidth());

        return mainTable;
    }

    private Table buildRightTable() {
        Table rightTable = new Table();
        rightTable.setName("menuTable");

        rightTable.setWidth((stage.getWidth() * 3) / 12);

        Table menu;
        Table menuSelector = buildMenuSelector();

        if (currentMenuState == MenuState.HIRE_MENU) {
            menu = buildHiresMenu();
            rightTable.add(menu).expandX().fillX().height((stage.getHeight() * 15) / 20);
        } else if (currentMenuState == MenuState.ACTION_MENU) {
            menu = buildActionsMenu();
            rightTable.add(menu).expandX().fillX().height((stage.getHeight() * 15) / 20);
        } else if (currentMenuState == MenuState.COURSE_MENU) {
            menu = buildCoursesMenu();
            rightTable.add(menu).expandX().fillX().height((stage.getHeight() * 15) / 20);
        } else if (currentMenuState == MenuState.OPTIONS_MENU) {
            menu = buildOptionsMenu();
            rightTable.add(menu).expandX().fillX().height((stage.getHeight() * 15) / 20);
        }
        rightTable.row();
        rightTable.add(menuSelector).expandX().fillX().height((stage.getHeight() * 5) / 20);

        return rightTable;
    }

    private Table buildLeftTable() {
        Table leftTable = new Table();
//        TextureRegionDrawable green = getColorPixel(Color.GREEN);
//        leftTable.setBackground(green);

        leftTable.setWidth((stage.getWidth() * 9) / 12);

        Table kidsPlace = buildKidsPlace();
        Table lowerMenu = buildLowerMenu(leftTable);

        leftTable.add(kidsPlace).expand().fill().height((stage.getHeight() * 14) / 20);
        leftTable.row();
        leftTable.add(lowerMenu).expand().fill().height((stage.getHeight() * 6) / 20);

        return leftTable;
    }

    private Table buildKidsPlace() {
        Table kidsPlaceTable = new Table();

        Table kidsPlaceTableTop = buildKidPlacTop();
        Table kidsPlaceTableBottom = buildKidsPlaceBottom();
        kidsPlaceTable.add(kidsPlaceTableTop).height(420);
        kidsPlaceTable.row();
        kidsPlaceTable.add(kidsPlaceTableBottom);

        return kidsPlaceTable;
    }

    private Table buildKidPlacTop() {
        Table kidPlaceTop = new Table();
        return kidPlaceTop;
    }

    private Table buildKidsPlaceBottom() {
        Table kidPlaceBottom = new Table();
        addActionMenuLog("", kidPlaceBottom);
        return kidPlaceBottom;
    }

    public void addActionMenuLog(String action, Table table) {
        String logMessage = "" + action;
        actionMenuLogLabel = new Label(logMessage, myLabelStyle);
        table.add(actionMenuLogLabel).expandX().bottom().padTop(10);
    }

    public void showActionMenuLogLabel(String text) {
        actionMenuLogLabel.clearActions();
        actionMenuLogLabel.setText(text);

        actionMenuLogLabel.addAction(Actions.sequence(
                Actions.fadeIn(0.7f),
                Actions.delay(1.5f),
                Actions.fadeOut(0.7f),
                Actions.run(() -> {
                    actionMenuLogLabel.setText("");
                })
        ));
    }

    private Table buildLowerMenu(Table leftTable) {
        Table lowerMenuTable = new Table();

        Table speedMenu = buildSpeedMenu();
        Table statsMenu = buildStatsMenu();

        lowerMenuTable.add(statsMenu).left().expandY().fillY().width((leftTable.getWidth() * 8) / 12);
        lowerMenuTable.add(speedMenu).right().expandY().fillY().width((leftTable.getWidth() * 4) / 12);

        return lowerMenuTable;
    }

    private Table buildActionsMenu() {
        Table menuTable = new Table();
//        TextureRegionDrawable red = getColorPixel(Color.RED);
//        menuTable.setBackground(red);
        buildActionMenu(menuTable);
        actions = new KidsActions(this);
        actions.addActions();
        return menuTable;
    }

    private Table buildHiresMenu() {
        Table menuTable = new Table();
        buildHireMenu(menuTable);
        hireActions = new HireActions(this);
        hireActions.addHiresActions();
        return menuTable;
    }

    private Table buildCoursesMenu() {
        Table menuTable = new Table();
        buildCourseMenu(menuTable);
        return menuTable;
    }

    private Table buildOptionsMenu() {
        Table menuTable = new Table();
        buildOptionMenu(menuTable);
        return menuTable;
    }

    private Table buildMenuSelector() {
        Table menuSelectorTable = new Table();
//        TextureRegionDrawable yellow = getColorPixel(Color.YELLOW);
//        menuSelectorTable.setBackground(yellow);
        buildMenuSelectorButtons(menuSelectorTable);
        return menuSelectorTable;
    }

    private Table buildStatsMenu() {
        Table mainMenuTable = new Table();

        buildStatus(mainMenuTable);
        return mainMenuTable;
    }

    private Table buildSpeedMenu() {
        Table speedMenuTable = new Table();

        buildTimeMenu(speedMenuTable);
        return speedMenuTable;
    }

    public void buildTimeMenu(Table lowertable) {
        buildGoldStatus();
        lowertable.top().left();

        timeLabel = new Label("Time: 0", new Label.LabelStyle(font12, Color.WHITE));
        timeLabel.setStyle(myLabelStyle);
        Label multiplierText = new Label("Time multiplier", new Label.LabelStyle(font10, Color.WHITE));
        multiplierText.setStyle(myLabelStyle2);

        lowertable.row().top().left();
        lowertable.add(playerBalance).fill().height((stage.getHeight() * 2) / 28).padTop(5).padLeft(10);
        lowertable.add(timeLabel).right().padTop(20).padRight(15);
        lowertable.row();

        // Multiplier buttonStyle
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font12;
        textButtonStyle.up = getColorPixel(Color.GRAY); // Set the up drawable to the created drawable


        TextButton pause = new TextButton("0x", textButtonStyle);
        TextButton normalSpeed = new TextButton("1x", textButtonStyle);
        TextButton _2x = new TextButton("2x", textButtonStyle);
        TextButton _4x = new TextButton("4x", textButtonStyle);
        TextButton _8x = new TextButton("8x", textButtonStyle);

        lowertable.row();
        lowertable.add(kidsBalance).fill().height((stage.getHeight() * 2) / 28).padLeft(10);
        lowertable.row();
        lowertable.add(kidsIncome).fill().height((stage.getHeight() * 2) / 28).padLeft(10);
        lowertable.row();
        lowertable.add(salary).fill().height((stage.getHeight() * 2) / 28).padLeft(10);

        // Create a Table for multiplier buttons
        Table multiplierTable = new Table();
        multiplierTable.add(pause).expandX().left().padRight(8);
        multiplierTable.add(normalSpeed).expandX().left().padRight(8);
        multiplierTable.add(_2x).expandX().left().padRight(8);
        multiplierTable.add(_4x).expandX().left().padRight(8);
        multiplierTable.add(_8x).expandX().left();

        Table multiplierTable2 = new Table();
        multiplierTable2.add(multiplierText).fill().right().bottom().padBottom(10);
        multiplierTable2.row();
        multiplierTable2.add(multiplierTable).fill().right();

        lowertable.add(multiplierTable2).expandX().right().fill();

        pause.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("Pause");
                PlayScreen.speedMultiplier = 0;
            }
        });

        normalSpeed.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("Normal speed");
                PlayScreen.speedMultiplier = 1;
            }
        });

        _2x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("2x");
                PlayScreen.speedMultiplier = 2;
            }
        });

        _4x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("4x");
                PlayScreen.speedMultiplier = 4;
            }
        });

        _8x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("16x");
                PlayScreen.speedMultiplier = 16;
            }
        });
    }

    public void buildGoldStatus() {
        salary = new Label("Salary: \n" + PlayScreen.player.salary, myLabelStyle2);
        kidsBalance = new Label("Kids $: \n" + PlayScreen.player.kidsBalance, myLabelStyle2);
        kidsIncome = new Label("Kids Income: \n" + PlayScreen.player.kidsSalary, myLabelStyle2);
        playerBalance = new Label("Player $: \n" + PlayScreen.player.balance, myLabelStyle2);
    }

    public void updateGoldStatus(Player player) {
        salary.setText("Salary: \n" + player.salary);
        kidsBalance.setText("Kids $: \n" + player.kidsBalance);
        kidsIncome.setText("Kids Income: \n" + player.kidsSalary);
        playerBalance.setText("Player $: \n" + player.balance);
    }

    private static TextureRegionDrawable getColorPixel(Color blue) {
        Pixmap bgPixmap = new Pixmap(1, 1, Pixmap.Format.RGB565);
        bgPixmap.setColor(blue);
        bgPixmap.fill();
        return new TextureRegionDrawable(new TextureRegion(new Texture(bgPixmap)));
    }

    public void refreshMenu() {
        Table menuTable = (Table) stage.getRoot().findActor("menuTable");
        menuTable.clearChildren();

        Table updatedRightTable = buildRightTable();

        menuTable.add(updatedRightTable).width(updatedRightTable.getWidth());
    }

    public void buildActionMenu(Table table) {
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font12;

        buildBasicActions(table);

        buildWellBeingActions(table);

        buildSkillsActions(table);

        buildOtherActions(table);

    }

    private void buildOtherActions(Table table) {

        Texture medicButtonUp = new Texture(Gdx.files.internal("buttons/medicBtnUp.png"));
        Texture medicButtonDown = new Texture(Gdx.files.internal("buttons/medicBtnDown.png"));
        medicButton = buildActionButtn(null, medicButtonUp, medicButtonDown);

        Texture hitKidButtonUp = new Texture(Gdx.files.internal("buttons/slapBtn.png"));
        Texture hitKidButtonDown = new Texture(Gdx.files.internal("buttons/slapBtn.png"));
        hitKidButton = buildActionButtn(null, hitKidButtonUp, hitKidButtonDown);

        Texture psychatristButtonUp = new Texture(Gdx.files.internal("buttons/psychyatristBtn.png"));
        psychatristButton = buildActionButtn(null, psychatristButtonUp, psychatristButtonUp);

        table.row();
        table.add(hitKidButton).height(70).expandX().top().center().padTop(15);
        table.add(medicButton).height(70).expandX().top().center().padTop(15);
        table.add(psychatristButton).height(70).expandX().top().center().padTop(15);
        table.row();


        Label hitKidPrice = new Label("$0", myLabelStyle);
        Label medicPrice = new Label("$" + actions.medicCost, myLabelStyle);
        Label psychiatristPrice = new Label("$" + actions.psychatristPrice, myLabelStyle);

        table.add(hitKidPrice).height(40).top().center();
        table.add(medicPrice).height(40).top().center();
        table.add(psychiatristPrice).height(40).top().center();
    }

    private void buildSkillsActions(Table table) {
        Texture guitarButtonUp = new Texture(Gdx.files.internal("buttons/guitarBtn.png"));
        Texture guitarButtonDown = new Texture(Gdx.files.internal("buttons/guitarBtn.png"));
        guitarButton = buildActionButtn(null, guitarButtonUp, guitarButtonDown);

        Texture exerciseButtonUp = new Texture(Gdx.files.internal("buttons/exerciseBtnUp.png"));
        Texture exerciseBtnDown = new Texture(Gdx.files.internal("buttons/exerciseBtnDown.png"));
        exerciseButton = buildActionButtn(null, exerciseButtonUp, exerciseBtnDown);

        Texture studyButtonUp = new Texture(Gdx.files.internal("buttons/studyBtnUp.png"));
        Texture studyButtonDown = new Texture(Gdx.files.internal("buttons/studyBtnDown.png"));
        studyButton = buildActionButtn(null, studyButtonUp, studyButtonDown);

        table.row();
        table.add(exerciseButton).height(70).expandX().top().center().padTop(15);
        table.add(studyButton).height(70).expandX().top().center().padTop(15);
        table.add(guitarButton).height(70).expandX().top().center().padTop(15);
        table.row();

        Label exercisePrice = new Label("$" + actions.exercisePrice, myLabelStyle);
        Label studyPrice = new Label("$" + actions.studyPrice, myLabelStyle);
        Label guitarPrice = new Label("$" + actions.guitarPrice, myLabelStyle);

        table.add(exercisePrice).height(40).top().center();
        table.add(studyPrice).height(40).top().center();
        table.add(guitarPrice).height(40).top().center();
    }

    private void buildWellBeingActions(Table table) {

        Texture socializeButtonUp = new Texture(Gdx.files.internal("buttons/socializeBtnUp.png"));
        Texture socializeButtonDown = new Texture(Gdx.files.internal("buttons/socializeBtnDown.png"));
        socializeButton = buildActionButtn(null, socializeButtonUp, socializeButtonDown);
        Texture playButtonUp = new Texture(Gdx.files.internal("buttons/playBtnUp.png"));
        Texture playButtonDown = new Texture(Gdx.files.internal("buttons/playBtnDown.png"));
        playButton = buildActionButtn(null, playButtonUp, playButtonDown);
        Texture playVideogameButtonUp = new Texture(Gdx.files.internal("buttons/playstationBtnUp.png"));
        Texture playVideogameButtonDown = new Texture(Gdx.files.internal("buttons/playstationBtnDown.png"));
        playstationButton = buildActionButtn(null, playVideogameButtonUp, playVideogameButtonDown);

        Label socializePrice = new Label("$" + actions.socializePrice, myLabelStyle);
        Label playWithKidPrice = new Label("$" + actions.playWithPrice, myLabelStyle);
        Label playVideoGamePrice = new Label("$" + actions.playVideoGamePrice, myLabelStyle);
        table.row();
        table.add(socializeButton).height(70).expandX().top().center().padTop(15);
        table.add(playButton).height(70).expandX().top().center().padTop(15);
        table.add(playstationButton).height(70).expandX().top().center().padTop(15);
        table.row();
        table.add(socializePrice).height(40).top().center();
        table.add(playWithKidPrice).height(40).top().center();
        table.add(playVideoGamePrice).height(40).top().center();
    }

    private void buildBasicActions(Table table) {
        Texture bathButtonUp = new Texture(Gdx.files.internal("buttons/bathBtnUp.png"));
        Texture bathButtonDown = new Texture(Gdx.files.internal("buttons/bathBtnDown.png"));
        bathButton = buildActionButtn(null, bathButtonUp, bathButtonDown);
        Texture foodButtonUp = new Texture(Gdx.files.internal("buttons/foodBtnUp.png"));
        Texture foodButtonDown = new Texture(Gdx.files.internal("buttons/foodBtnDown.png"));
        foodButton = buildActionButtn(null, foodButtonUp, foodButtonDown);
        Texture sleepButtonUp = new Texture(Gdx.files.internal("buttons/napBtnUp.png"));
        Texture sleepButtonDown = new Texture(Gdx.files.internal("buttons/napBtnDown.png"));
        sleepButton = buildActionButtn(null, sleepButtonUp, sleepButtonDown);

        table.row();
        table.add(bathButton).height(70).expandX().top().center().padTop(15);
        table.add(foodButton).height(70).expandX().top().center().padTop(15);
        table.add(sleepButton).height(70).expandX().top().center().padTop(15);
        table.row();
        Label bathPrice = new Label("$" + actions.bathCost, myLabelStyle);
        Label foodPrice = new Label("$" + actions.foodCost, myLabelStyle);
        Label sleepPrice = new Label("$" + actions.sleepPrice, myLabelStyle);
        table.add(bathPrice).height(40).top().center();
        table.add(foodPrice).height(40).top().center();
        table.add(sleepPrice).height(40).top().center();
    }

    private ImageButton buildActionButtn(ClickListener clickListener, Texture defaultTexture, Texture downTexture) {
        float buttonSize = 90f;
        TextureRegionDrawable btnUpDrawable = new TextureRegionDrawable(new TextureRegion(defaultTexture));
        TextureRegionDrawable btnDownDrawable = new TextureRegionDrawable(new TextureRegion(downTexture));

        btnUpDrawable.setMinSize(buttonSize, buttonSize);
        btnDownDrawable.setMinSize(buttonSize, buttonSize);

        ImageButton button = new ImageButton(btnUpDrawable, btnDownDrawable);
        button.setSize(buttonSize, buttonSize);


        return button;
    }

    private void buildHireMenu(Table table) {

        reggaeBoyButton = buildActionButtn(null, reggaeBoyButtonUp, reggaeBoyButtonUp);
        emoGirlButton = buildActionButtn(null, emoGirlButtonUp, emoGirlButtonUp);
        babySitterWomanButton = buildActionButtn(null, babySitterWomanButtonUp, babySitterWomanButtonUp);
        babySitterManButton = buildActionButtn(null, babySitterManButtonUp, babySitterManButtonUp);
        blondyBtn = buildActionButtn(null, blondyBtnUp, blondyBtnUp);
        armyManBtn = buildActionButtn(null, armyManUp, armyManUp);
        coach = buildActionButtn(null, coachUp, coachUp);
        veia = buildActionButtn(null, veiaUp, veiaUp);
        punkMan = buildActionButtn(null, punkManUp, punkManUp);

        table.row();
        table.add(reggaeBoyButton).expand().top().center().padTop(5);
        table.add(emoGirlButton).expand().top().center().padTop(5);
        table.add(babySitterWomanButton).expand().top().center().padTop(5);
        table.row();
        table.add(babySitterManButton).expand().top().center().padTop(5);
        table.add(blondyBtn).expand().top().center().padTop(5);
        table.add(armyManBtn).expand().top().center().padTop(5);
        table.row();
        table.add(coach).expand().top().center().padTop(5);
        table.add(veia).expand().top().center().padTop(5);
        table.add(punkMan).expand().top().center().padTop(5);


    }

    private void buildCourseMenu(Table table) {
        table.row();
        table.add(bathButton).expand().top().center().padTop(5);
        table.add(foodButton).expand().top().center().padTop(5);
        table.add(playButton).expand().top().center().padTop(5);
    }

    private void buildOptionMenu(Table table) {
        table.row();
        table.add(bathButton).expand().top().center().padTop(5);
        table.add(foodButton).expand().top().center().padTop(5);
        table.add(playButton).expand().top().center().padTop(5);
    }

    private void buildStatus(Table table) {
        for (int i = 0; i < 11; i++) {
            Label newLabel = new Label("cell" + i, myLabelStyle2);
            statusCellLabels.add(newLabel);
            table.add(newLabel).expandX().fillX().padLeft(30).height(37).width(90).left();
            if (i != 0) { // If it's not the first row
                // Add two more statusCellLabels to the row
                Label newLabel1 = new Label("cell" + (++i), myLabelStyle2);
                statusCellLabels.add(newLabel1);
                table.add(newLabel1).expandX().fillX().height(37).width(90).left();

                Label newLabel2 = new Label("cell" + (++i), myLabelStyle2);
                statusCellLabels.add(newLabel2);
                table.add(newLabel2).expandX().fillX().height(37).width(90).left();

            }
            table.row();
        }
        System.out.println("statusCellLabels" + statusCellLabels.size());
    }

    private void buildMenuSelectorButtons(Table table) {
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font12;

        TextureRegionDrawable upTexture = new TextureRegionDrawable(new TextureRegion(new Texture(Gdx.files.internal("buttonMenu.png"))));
        TextureRegionDrawable downTexture = new TextureRegionDrawable(new TextureRegion(new Texture(Gdx.files.internal("buttonMenu2.png"))));
        textButtonStyle.up = upTexture;
        textButtonStyle.down = downTexture;

        TextButton button1 = new TextButton("", textButtonStyle);
        TextButton button2 = new TextButton("", textButtonStyle);
        TextButton button3 = new TextButton("", textButtonStyle);
        TextButton button4 = new TextButton("", textButtonStyle);

        Label label1 = new Label("Actions", new Label.LabelStyle(font12, Color.WHITE));
        Label label2 = new Label("Hire", new Label.LabelStyle(font12, Color.WHITE));
        Label label3 = new Label("Courses", new Label.LabelStyle(font12, Color.WHITE));
        Label label4 = new Label("Options", new Label.LabelStyle(font12, Color.WHITE));

        button1.add(label1).expand().bottom().padBottom(17).padRight(14);
        button2.add(label2).expand().bottom().padBottom(17).padRight(24);
        button3.add(label3).expand().bottom().padBottom(17).padRight(14);
        button4.add(label4).expand().bottom().padBottom(17).padRight(14);

        Table buttonTable = new Table();
        buttonTable.add(button1).expandX().left().pad(5).center();
        buttonTable.add(button2).expandX().left().pad(5).center();
        buttonTable.row();
        buttonTable.add(button3).expandX().left().pad(5).center();
        buttonTable.add(button4).expandX().left().pad(5).center();

        table.add(buttonTable).center();

        button1.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("button1 clicked");
                setActionMenu();
            }
        });

        button2.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("button2 clicked");
                setHireMenu();
            }
        });

        button3.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("button3 clicked");
                setCoursesMenu();
            }
        });

        button4.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("button4 clicked");
                setOptionsMenu();
            }
        });
    }

    public void refreshKidsStats(Kid selectedKid) {
        statusCellLabels.get(0).setText("Name: " + selectedKid.name);
        statusCellLabels.get(1).setText("Age: " + selectedKid.age);
        statusCellLabels.get(2).setText("Health: " + selectedKid.health);

        statusCellLabels.get(3).setText("Hunger: " + selectedKid.hunger);
        statusCellLabels.get(4).setText("Hygiene: " + selectedKid.higiene);
        statusCellLabels.get(5).setText("Energy: " + selectedKid.energy);

        statusCellLabels.get(6).setText("Happiness: " + selectedKid.happiness);
        statusCellLabels.get(7).setText("Social: " + selectedKid.social);
        statusCellLabels.get(8).setText("Mental Health: " + selectedKid.mentalHealth);
        statusCellLabels.get(9).setText("Submission: " + selectedKid.submission);

        statusCellLabels.get(10).setText("Fitness: " + selectedKid.fitness);
        statusCellLabels.get(11).setText("Intelligence: " + selectedKid.intelligence);
        statusCellLabels.get(12).setText("Creativity: " + selectedKid.creativity);
    }

    public void refreshHiresStats(Hires selectedHire) {
        statusCellLabels.get(0).setText("Name: " + selectedHire.name);
        statusCellLabels.get(1).setText("Age: " + selectedHire.age);
        statusCellLabels.get(2).setText("Work Hours: " + selectedHire.workHours);
        statusCellLabels.get(3).setText("Salary: " + selectedHire.salary);
        statusCellLabels.get(4).setText("Efficiency: " + selectedHire.efficiency);

        statusCellLabels.get(5).setText("");

        statusCellLabels.get(6).setText("");
        statusCellLabels.get(7).setText("");
        statusCellLabels.get(8).setText("");
        statusCellLabels.get(9).setText("");
        statusCellLabels.get(10).setText("");
        statusCellLabels.get(11).setText("");
        statusCellLabels.get(12).setText("");
    }

    public void setDate(String format) {
        if (this.timeLabel != null) {
            this.timeLabel.setText(format);
        }
    }

    private void setActionMenu() {
        currentMenuState = MenuState.ACTION_MENU;
        refreshMenu();
    }

    private void setHireMenu() {
        currentMenuState = MenuState.HIRE_MENU;
        refreshMenu();
    }

    private void setCoursesMenu() {
        currentMenuState = MenuState.COURSE_MENU;
        refreshMenu();
    }

    private void setOptionsMenu() {
        currentMenuState = MenuState.OPTIONS_MENU;
        refreshMenu();
    }

    private enum MenuState {
        ACTION_MENU,
        HIRE_MENU,
        COURSE_MENU,
        OPTIONS_MENU
    }

}
