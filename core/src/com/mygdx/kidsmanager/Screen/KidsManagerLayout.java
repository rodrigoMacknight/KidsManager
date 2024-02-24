package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.Gdx;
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
import com.mygdx.kidsmanager.action.HireActions;
import com.mygdx.kidsmanager.action.KidsActions;
import com.mygdx.kidsmanager.domain.*;
import com.mygdx.kidsmanager.view.BabysitterButton;

import java.util.ArrayList;
import java.util.List;

public class KidsManagerLayout {

    public BabysitterButton reggaeBoyButton;
    public ImageButton emoGirlButton;
    public ImageButton babySitterWomanButton;
    public ImageButton babySitterManButton;


    public ImageButton blondyBtn;
    public ImageButton armyManBtn;
    public ImageButton punkmanButton;
    public ImageButton coachButton;
    public ImageButton grandmaButton;

    public ImageButton bathButton;
    public ImageButton foodButton;
    public ImageButton playButton;
    public ImageButton hitKidButton;
    public ImageButton medicButton;
    public ImageButton sleepButton;
    public ImageButton socializeButton;
    public ImageButton exerciseButton;
    public ImageButton studyButton;
    public ImageButton musicButton;
    public ImageButton playstationButton;

    public ImageButton psychatristButton;

    private Label timeLabel;
    BitmapFont font12;
    BitmapFont font10;
    BitmapFont font7;
    private Label salary;
    private Label kidsBalance;
    private Label kidsIncome;
    private Label playerBalance;
    private final Label.LabelStyle font12LabelStyle;
    private final Label.LabelStyle font10LabelStyle;
    private final Label.LabelStyle font7LabelStyle;
    private final List<Label> statusCellLabels = new ArrayList<>();
    private final Stage stage;
    public Label actionMenuLogLabel;
    private KidsActions actions;
    public HireActions hireActions;
    Texture reggaeBoyButtonUp = new Texture(Gdx.files.internal("hires/reggaeBoy.png"));
    Texture reggaeBoyButtonHired = new Texture(Gdx.files.internal("hires/grayButtons/hiredReggaeBtn.png"));
    Texture emoGirlButtonUp = new Texture(Gdx.files.internal("hires/emogirl.png"));
    Texture babySitterWomanButtonUp = new Texture(Gdx.files.internal("hires/babySitterMatureWoman.png"));
    Texture babySitterManButtonUp = new Texture(Gdx.files.internal("hires/babysitterMatureMan.png"));
    Texture blondyBtnUp = new Texture(Gdx.files.internal("hires/blondy.png"));
    Texture armyManUp = new Texture(Gdx.files.internal("hires/armyMan.png"));
    Texture coachUp = new Texture(Gdx.files.internal("hires/coach.png"));
    Texture veiaUp = new Texture(Gdx.files.internal("hires/veia.png"));
    Texture punkManUp = new Texture(Gdx.files.internal("hires/punkMan.png"));

    public KidsManagerLayout(Stage stage) {
        font12 = new BitmapFont(Gdx.files.internal("pressStart12.fnt"));
        font12LabelStyle = new Label.LabelStyle(font12, Color.WHITE);

        font10 = new BitmapFont(Gdx.files.internal("pressStart10.fnt"));
        font10LabelStyle = new Label.LabelStyle(font10, Color.WHITE);

        font7 = new BitmapFont(Gdx.files.internal("pressStart7.fnt"));
        font7LabelStyle = new Label.LabelStyle(font7, Color.WHITE);

        actionMenuLogLabel = new Label("", font12LabelStyle);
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
        return new Table();
    }

    private Table buildKidsPlaceBottom() {
        Table kidPlaceBottom = new Table();
        addActionMenuLog("", kidPlaceBottom);
        return kidPlaceBottom;
    }

    public void addActionMenuLog(String action, Table table) {
        actionMenuLogLabel = new Label(action, font12WhiteLabelStyle);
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

        timeLabel = new Label("Time: 0", font12LabelStyle);
        timeLabel.setStyle(font12LabelStyle);
        Label multiplierText = new Label("Time multiplier", font10LabelStyle);
        multiplierText.setStyle(font10LabelStyle);

        lowertable.row().top().left();
        lowertable.add(playerBalance).fill().height((stage.getHeight() * 2) / 28).padTop(5).padLeft(10);
        lowertable.add(timeLabel).right().padTop(20).padRight(15);
        lowertable.row();

        // Multiplier buttonStyle
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font12;
        textButtonStyle.up = getColorPixel(); // Set the up drawable to the created drawable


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
        multiplierTable.add(pause).expandX().left().padRight(8).padBottom(10);
        multiplierTable.add(normalSpeed).expandX().left().padRight(8).padBottom(10);
        multiplierTable.add(_2x).expandX().left().padRight(8).padBottom(10);
        multiplierTable.add(_4x).expandX().left().padRight(8).padBottom(10);
        multiplierTable.add(_8x).expandX().left().padRight(8).padBottom(10);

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
                PlayScreen.speedMultiplier = 3;
            }
        });

        _2x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("2x");
                PlayScreen.speedMultiplier = 6;
            }
        });

        _4x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("4x");
                PlayScreen.speedMultiplier = 9;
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
        salary = new Label("Salary: \n" + PlayScreen.player.salary, font10LabelStyle);
        kidsBalance = new Label("Kids $: \n" + PlayScreen.player.kidsBalance, font10LabelStyle);
        kidsIncome = new Label("Kids Income: \n" + PlayScreen.player.kidsSalary, font10LabelStyle);
        playerBalance = new Label("Player $: \n" + PlayScreen.player.balance, font10LabelStyle);
    }

    public void updateGoldStatus(Player player) {
        salary.setText("Salary: \n" + player.salary);
        kidsBalance.setText("Kids $: \n" + player.kidsBalance);
        kidsIncome.setText("Kids Income: \n" + player.kidsSalary);
        playerBalance.setText("Player $: \n" + player.balance);
    }

    private static TextureRegionDrawable getColorPixel() {
        Pixmap bgPixmap = new Pixmap(1, 1, Pixmap.Format.RGB565);
        bgPixmap.setColor(Color.GRAY);
        bgPixmap.fill();
        return new TextureRegionDrawable(new TextureRegion(new Texture(bgPixmap)));
    }

    public void refreshMenu() {
        Table menuTable = stage.getRoot().findActor("menuTable");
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

        Texture hitKidButtonUp = new Texture(Gdx.files.internal("buttons/slapBtnUp.png"));
        Texture hitKidButtonDown = new Texture(Gdx.files.internal("buttons/slapBtnDown.png"));
        hitKidButton = buildActionButtn(null, hitKidButtonUp, hitKidButtonDown);

        Texture psychatristButtonUp = new Texture(Gdx.files.internal("buttons/psychyatristBtn.png"));
        psychatristButton = buildActionButtn(null, psychatristButtonUp, psychatristButtonUp);

        Label slap = new Label("Slap", font7LabelStyle);
        Label medic = new Label("Doctor", font7LabelStyle);
        Label psychiatrist = new Label("Psychiatrist", font7LabelStyle);
        Label hitKidPrice = new Label("$0", font12LabelStyle);
        Label medicPrice = new Label("$" + actions.medicCost, font12LabelStyle);
        Label psychiatristPrice = new Label("$" + actions.psychatristPrice, font12LabelStyle);

        table.row();
        table.add(hitKidButton).height(70).expandX().top().center().padTop(15);
        table.add(medicButton).height(70).expandX().top().center().padTop(15);
        table.add(psychatristButton).height(70).expandX().top().center().padTop(15);
        table.row();
        table.add(slap).height(20).top().center();
        table.add(medic).height(20).top().center();
        table.add(psychiatrist).height(20).top().center();
        table.row();
        table.add(hitKidPrice).height(20).top().center();
        table.add(medicPrice).height(20).top().center();
        table.add(psychiatristPrice).height(20).top().center();
    }

    private void buildSkillsActions(Table table) {
        Texture musicButtonUp = new Texture(Gdx.files.internal("buttons/musicBtnUp.png"));
        Texture musicButtonDown = new Texture(Gdx.files.internal("buttons/musicBtnDown.png"));
        musicButton = buildActionButtn(null, musicButtonUp, musicButtonDown);

        Texture exerciseButtonUp = new Texture(Gdx.files.internal("buttons/exerciseBtnUp.png"));
        Texture exerciseBtnDown = new Texture(Gdx.files.internal("buttons/exerciseBtnDown.png"));
        exerciseButton = buildActionButtn(null, exerciseButtonUp, exerciseBtnDown);

        Texture studyButtonUp = new Texture(Gdx.files.internal("buttons/studyBtnUp.png"));
        Texture studyButtonDown = new Texture(Gdx.files.internal("buttons/studyBtnDown.png"));
        studyButton = buildActionButtn(null, studyButtonUp, studyButtonDown);

        Label exercise = new Label("Do exercises", font7LabelStyle);
        Label study = new Label("Study", font7LabelStyle);
        Label music = new Label("Play music", font7LabelStyle);
        Label exercisePrice = new Label("$" + actions.exercisePrice, font12LabelStyle);
        Label studyPrice = new Label("$" + actions.studyPrice, font12LabelStyle);
        Label musicPrice = new Label("$" + actions.guitarPrice, font12LabelStyle);

        table.row();
        table.add(exerciseButton).height(70).expandX().top().center().padTop(15);
        table.add(studyButton).height(70).expandX().top().center().padTop(15);
        table.add(musicButton).height(70).expandX().top().center().padTop(15);
        table.row();
        table.add(exercise).height(20).top().center();
        table.add(study).height(20).top().center();
        table.add(music).height(20).top().center();
        table.row();
        table.add(exercisePrice).height(20).top().center();
        table.add(studyPrice).height(20).top().center();
        table.add(musicPrice).height(20).top().center();
    }

    private void buildWellBeingActions(Table table) {

        Texture socializeButtonUp = new Texture(Gdx.files.internal("buttons/socializeBtnUp.png"));
        Texture socializeButtonDown = new Texture(Gdx.files.internal("buttons/socializeBtnDown.png"));
        socializeButton = buildActionButtn(null, socializeButtonUp, socializeButtonDown);
        Texture playButtonUp = new Texture(Gdx.files.internal("buttons/playBtnUp.png"));
        Texture playButtonDown = new Texture(Gdx.files.internal("buttons/playBtnDown.png"));
        playButton = buildActionButtn(null, playButtonUp, playButtonDown);
        Texture playVideogameButtonUp = new Texture(Gdx.files.internal("buttons/videogameBtnUp.png"));
        Texture playVideogameButtonDown = new Texture(Gdx.files.internal("buttons/videogameBtnDown.png"));
        playstationButton = buildActionButtn(null, playVideogameButtonUp, playVideogameButtonDown);

        Label socialize = new Label("Socialize", font7LabelStyle);
        Label playWithKid = new Label("Play with", font7LabelStyle);
        Label playVideoGame = new Label("Play a game", font7LabelStyle);
        Label socializePrice = new Label("$" + actions.socializePrice, font12LabelStyle);
        Label playWithKidPrice = new Label("$" + actions.playWithPrice, font12LabelStyle);
        Label playVideoGamePrice = new Label("$" + actions.playVideoGamePrice, font12LabelStyle);
        table.row();
        table.add(socializeButton).height(70).expandX().top().center().padTop(15);
        table.add(playButton).height(70).expandX().top().center().padTop(15);
        table.add(playstationButton).height(70).expandX().top().center().padTop(15);
        table.row();
        table.add(socialize).height(20).top().center();
        table.add(playWithKid).height(20).top().center();
        table.add(playVideoGame).height(20).top().center();
        table.row();
        table.add(socializePrice).height(20).top().center();
        table.add(playWithKidPrice).height(20).top().center();
        table.add(playVideoGamePrice).height(20).top().center();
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

        Label bath = new Label("Bath Kid", font7LabelStyle);
        Label food = new Label("Give food", font7LabelStyle);
        Label sleep = new Label("Take a nap", font7LabelStyle);
        Label bathPrice = new Label("$" + actions.bathCost, font12LabelStyle);
        Label foodPrice = new Label("$" + actions.foodCost, font12LabelStyle);
        Label sleepPrice = new Label("$" + actions.sleepPrice, font12LabelStyle);

        table.row();
        table.add(bathButton).height(70).expandX().top().center().padTop(15);
        table.add(foodButton).height(70).expandX().top().center().padTop(15);
        table.add(sleepButton).height(70).expandX().top().center().padTop(15);
        table.row();
        table.add(bath).height(20).top().center();
        table.add(food).height(20).top().center();
        table.add(sleep).height(20).top().center();
        table.row();
        table.add(bathPrice).height(20).top().center();
        table.add(foodPrice).height(20).top().center();
        table.add(sleepPrice).height(20).top().center();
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

    private BabysitterButton buildBabysitterButton(ClickListener clickListener, Texture defaultTexture,
                                                   Texture downTexture, Texture hiredTexture) {
        float buttonSize = 90f;
        TextureRegionDrawable btnUpDrawable = new TextureRegionDrawable(new TextureRegion(defaultTexture));
        TextureRegionDrawable btnDownDrawable = new TextureRegionDrawable(new TextureRegion(downTexture));

        btnUpDrawable.setMinSize(buttonSize, buttonSize);
        btnDownDrawable.setMinSize(buttonSize, buttonSize);

        BabysitterButton button = new BabysitterButton(btnUpDrawable,
                btnDownDrawable, hiredTexture);
        button.setSize(buttonSize, buttonSize);


        return button;
    }



    private void buildHireMenu(Table table) {

        reggaeBoyButton = buildBabysitterButton(null, reggaeBoyButtonUp, reggaeBoyButtonUp, reggaeBoyButtonHired);
        emoGirlButton = buildActionButtn(null, emoGirlButtonUp, emoGirlButtonUp);
        babySitterWomanButton = buildActionButtn(null, babySitterWomanButtonUp, babySitterWomanButtonUp);
        babySitterManButton = buildActionButtn(null, babySitterManButtonUp, babySitterManButtonUp);
        blondyBtn = buildActionButtn(null, blondyBtnUp, blondyBtnUp);
        armyManBtn = buildActionButtn(null, armyManUp, armyManUp);
        coachButton = buildActionButtn(null, coachUp, coachUp);
        grandmaButton = buildActionButtn(null, veiaUp, veiaUp);
        punkmanButton = buildActionButtn(null, punkManUp, punkManUp);


        table.row();
        table.add(reggaeBoyButton).expand().top().center().padTop(5);
        table.add(emoGirlButton).expand().top().center().padTop(5);
        table.add(babySitterWomanButton).expand().top().center().padTop(5);
        table.row();
        table.add(babySitterManButton).expand().top().center().padTop(5);
        table.add(blondyBtn).expand().top().center().padTop(5);
        table.add(armyManBtn).expand().top().center().padTop(5);
        table.row();
        table.add(coachButton).expand().top().center().padTop(5);
        table.add(grandmaButton).expand().top().center().padTop(5);
        table.add(punkmanButton).expand().top().center().padTop(5);
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font12;

        TextureRegionDrawable upTexture = new TextureRegionDrawable(new TextureRegion(new Texture(Gdx.files.internal("buttonMenu.png"))));
        TextureRegionDrawable downTexture = new TextureRegionDrawable(new TextureRegion(new Texture(Gdx.files.internal("buttonMenu2.png"))));
        textButtonStyle.up = upTexture;
        textButtonStyle.down = downTexture;

        TextButton hireConfirm = new TextButton("", textButtonStyle);

        Label hireLabel = new Label("Hire", font12LabelStyle);
        hireConfirm.add(hireLabel).expand().bottom().padBottom(17).padRight(20);


        hireConfirm.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("Hire");
                hireBabysitter();
            }
        });

        table.row();
        table.add(hireConfirm).center().padBottom(10).colspan(3);

    }

    private void hireBabysitter() {

        if (PlayScreen.selectedHire != null && PlayScreen.selectedHireBtn != null) {
            if (PlayScreen.selectedHire.hired) {
                return;
            }

            System.out.println("hiring");
            PlayScreen.hires.add(PlayScreen.selectedHire);

            if (PlayScreen.selectedHireBtn instanceof BabysitterButton) {
                BabysitterButton babysitterButton = (BabysitterButton) PlayScreen.selectedHireBtn;
                babysitterButton.hired = true;
                PlayScreen.selectedHire.hired = true;
            }




        }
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
            Label newLabel = new Label("cell" + i, font10LabelStyle);
            statusCellLabels.add(newLabel);
            table.add(newLabel).expandX().fillX().padLeft(30).height(37).width(90).left();
            if (i != 0) { // If it's not the first row
                // Add two more statusCellLabels to the row
                Label newLabel1 = new Label("cell" + (++i), font10LabelStyle);
                statusCellLabels.add(newLabel1);
                table.add(newLabel1).expandX().fillX().height(37).width(90).left();

                Label newLabel2 = new Label("cell" + (++i), font10LabelStyle);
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

        TextButton actionsMenuSelector = new TextButton("", textButtonStyle);
        TextButton hireMenuSelector = new TextButton("", textButtonStyle);
        TextButton shopSelector = new TextButton("", textButtonStyle);
        TextButton optionsSelector = new TextButton("", textButtonStyle);

        Label actionsLabel = new Label("Actions", font12LabelStyle);
        Label hireLabel = new Label("Hire", font12LabelStyle);
        Label shopLabel = new Label("Shop", font12LabelStyle);
        Label optionsLabel = new Label("Options", font12LabelStyle);

        actionsMenuSelector.add(actionsLabel).expand().bottom().padBottom(17).padRight(14);
        hireMenuSelector.add(hireLabel).expand().bottom().padBottom(17).padRight(24);
        shopSelector.add(shopLabel).expand().bottom().padBottom(17).padRight(24);
        optionsSelector.add(optionsLabel).expand().bottom().padBottom(17).padRight(14);

        Table buttonTable = new Table();
        buttonTable.add(actionsMenuSelector).expandX().left().pad(5).center();
        buttonTable.add(hireMenuSelector).expandX().left().pad(5).center();
        buttonTable.row();
        buttonTable.add(shopSelector).expandX().left().pad(5).center();
        buttonTable.add(optionsSelector).expandX().left().pad(5).center();

        table.add(buttonTable).center();

        actionsMenuSelector.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("actionsMenuSelector clicked");
                setActionMenu();
            }
        });

        hireMenuSelector.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("hireMenuSelector clicked");
                setHireMenu();
            }
        });

        shopSelector.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("shopSelector clicked");
                setCoursesMenu();
            }
        });

        optionsSelector.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("optionsSelector clicked");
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
    public Label createHiredLabel() {
        Label hiredLabel = new Label("Hired", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        hiredLabel.setVisible(false); // Initially set the label to invisible
        return hiredLabel;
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
