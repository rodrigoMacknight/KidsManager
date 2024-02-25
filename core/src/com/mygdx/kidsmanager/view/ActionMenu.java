package com.mygdx.kidsmanager.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;

import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.mygdx.kidsmanager.action.KidsActions;

public class ActionMenu {
    public static final int HEIGHT = 80;
    public static final int HEIGHT_LOW = 15;
    public static final int PAD_TOP = 10;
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
    Fonts fonts;


    public ActionMenu(Fonts fonts) {
        this.fonts = fonts;
    }

    public void buildActionMenu(Table table) {
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = fonts.font12;

        buildBasicActions(table);

        buildWellBeingActions(table);

        buildSkillsActions(table);

        buildOtherActions(table);

    }

    private void buildOtherActions(Table table) {

        Texture medicButtonUp = new Texture(Gdx.files.internal("buttons/medicBtnUp.png"));
        Texture medicButtonDown = new Texture(Gdx.files.internal("buttons/medicBtnDown.png"));
        medicButton = buildActionButtn( medicButtonUp, medicButtonDown);

        Texture hitKidButtonUp = new Texture(Gdx.files.internal("buttons/slapBtnUp.png"));
        Texture hitKidButtonDown = new Texture(Gdx.files.internal("buttons/slapBtnDown.png"));
        hitKidButton = buildActionButtn( hitKidButtonUp, hitKidButtonDown);

        Texture psychatristButtonUp = new Texture(Gdx.files.internal("buttons/psychyatristBtn.png"));
        psychatristButton = buildActionButtn( psychatristButtonUp, psychatristButtonUp);

        Label slap = new Label("Slap", fonts.font7LabelStyle);
        Label medic = new Label("Doctor", fonts.font7LabelStyle);
        Label psychiatrist = new Label("Psychiatrist", fonts.font7LabelStyle);
        Label hitKidPrice = new Label("$0", fonts.font12LabelStyle);
        Label medicPrice = new Label("$" + KidsActions.medicCost, fonts.font12LabelStyle);
        Label psychiatristPrice = new Label("$" + KidsActions.psychatristPrice, fonts.font12LabelStyle);

        table.row();
        table.add(hitKidButton).height(HEIGHT).expandX().top().center().padTop(PAD_TOP);
        table.add(medicButton).height(HEIGHT).expandX().top().center().padTop(PAD_TOP);
        table.add(psychatristButton).height(HEIGHT).expandX().top().center().padTop(PAD_TOP);
        table.row();
        table.add(slap).height(HEIGHT_LOW).top().center();
        table.add(medic).height(HEIGHT_LOW).top().center();
        table.add(psychiatrist).height(HEIGHT_LOW).top().center();
        table.row();
        table.add(hitKidPrice).height(HEIGHT_LOW).top().center();
        table.add(medicPrice).height(HEIGHT_LOW).top().center();
        table.add(psychiatristPrice).height(HEIGHT_LOW).top().center();
    }
    private void buildSkillsActions(Table table) {
        Texture musicButtonUp = new Texture(Gdx.files.internal("buttons/musicBtnUp.png"));
        Texture musicButtonDown = new Texture(Gdx.files.internal("buttons/musicBtnDown.png"));
        musicButton = buildActionButtn( musicButtonUp, musicButtonDown);

        Texture exerciseButtonUp = new Texture(Gdx.files.internal("buttons/exerciseBtnUp.png"));
        Texture exerciseBtnDown = new Texture(Gdx.files.internal("buttons/exerciseBtnDown.png"));
        exerciseButton = buildActionButtn( exerciseButtonUp, exerciseBtnDown);

        Texture studyButtonUp = new Texture(Gdx.files.internal("buttons/studyBtnUp.png"));
        Texture studyButtonDown = new Texture(Gdx.files.internal("buttons/studyBtnDown.png"));
        studyButton = buildActionButtn( studyButtonUp, studyButtonDown);

        Label exercise = new Label("Do exercises", fonts.font7LabelStyle);
        Label study = new Label("Study", fonts.font7LabelStyle);
        Label music = new Label("Play music", fonts.font7LabelStyle);
        Label exercisePrice = new Label("$" + KidsActions.exercisePrice, fonts.font12LabelStyle);
        Label studyPrice = new Label("$" + KidsActions.studyPrice, fonts.font12LabelStyle);
        Label musicPrice = new Label("$" + KidsActions.guitarPrice, fonts.font12LabelStyle);

        table.row();
        table.add(exerciseButton).height(HEIGHT).expandX().top().center().padTop(PAD_TOP);
        table.add(studyButton).height(HEIGHT).expandX().top().center().padTop(PAD_TOP);
        table.add(musicButton).height(HEIGHT).expandX().top().center().padTop(PAD_TOP);
        table.row();
        table.add(exercise).height(HEIGHT_LOW).top().center();
        table.add(study).height(HEIGHT_LOW).top().center();
        table.add(music).height(HEIGHT_LOW).top().center();
        table.row();
        table.add(exercisePrice).height(HEIGHT_LOW).top().center();
        table.add(studyPrice).height(HEIGHT_LOW).top().center();
        table.add(musicPrice).height(HEIGHT_LOW).top().center();
    }
    private void buildWellBeingActions(Table table) {

        Texture socializeButtonUp = new Texture(Gdx.files.internal("buttons/socializeBtnUp.png"));
        Texture socializeButtonDown = new Texture(Gdx.files.internal("buttons/socializeBtnDown.png"));
        socializeButton = buildActionButtn(socializeButtonUp, socializeButtonDown);
        Texture playButtonUp = new Texture(Gdx.files.internal("buttons/playBtnUp.png"));
        Texture playButtonDown = new Texture(Gdx.files.internal("buttons/playBtnDown.png"));
        playButton = buildActionButtn( playButtonUp, playButtonDown);
        Texture playVideogameButtonUp = new Texture(Gdx.files.internal("buttons/videogameBtnUp.png"));
        Texture playVideogameButtonDown = new Texture(Gdx.files.internal("buttons/videogameBtnDown.png"));
        playstationButton = buildActionButtn( playVideogameButtonUp, playVideogameButtonDown);

        Label socialize = new Label("Socialize", fonts.font7LabelStyle);
        Label playWithKid = new Label("Play with", fonts.font7LabelStyle);
        Label playVideoGame = new Label("Play a game", fonts.font7LabelStyle);
        Label socializePrice = new Label("$" + KidsActions.socializePrice, fonts.font12LabelStyle);
        Label playWithKidPrice = new Label("$" + KidsActions.playWithPrice, fonts.font12LabelStyle);
        Label playVideoGamePrice = new Label("$" + KidsActions.playVideoGamePrice, fonts.font12LabelStyle);
        table.row();
        table.add(socializeButton).height(HEIGHT).expandX().top().center().padTop(PAD_TOP);
        table.add(playButton).height(HEIGHT).expandX().top().center().padTop(PAD_TOP);
        table.add(playstationButton).height(HEIGHT).expandX().top().center().padTop(PAD_TOP);
        table.row();
        table.add(socialize).height(HEIGHT_LOW).top().center();
        table.add(playWithKid).height(HEIGHT_LOW).top().center();
        table.add(playVideoGame).height(HEIGHT_LOW).top().center();
        table.row();
        table.add(socializePrice).height(HEIGHT_LOW).top().center();
        table.add(playWithKidPrice).height(HEIGHT_LOW).top().center();
        table.add(playVideoGamePrice).height(HEIGHT_LOW).top().center();
    }
    private void buildBasicActions(Table table) {
        Texture bathButtonUp = new Texture(Gdx.files.internal("buttons/bathBtnUp.png"));
        Texture bathButtonDown = new Texture(Gdx.files.internal("buttons/bathBtnDown.png"));
        bathButton = buildActionButtn( bathButtonUp, bathButtonDown);
        Texture foodButtonUp = new Texture(Gdx.files.internal("buttons/foodBtnUp.png"));
        Texture foodButtonDown = new Texture(Gdx.files.internal("buttons/foodBtnDown.png"));
        foodButton = buildActionButtn( foodButtonUp, foodButtonDown);
        Texture sleepButtonUp = new Texture(Gdx.files.internal("buttons/napBtnUp.png"));
        Texture sleepButtonDown = new Texture(Gdx.files.internal("buttons/napBtnDown.png"));
        sleepButton = buildActionButtn( sleepButtonUp, sleepButtonDown);

        Label bath = new Label("Bath Kid", fonts.font7LabelStyle);
        Label food = new Label("Give food", fonts.font7LabelStyle);
        Label sleep = new Label("Take a nap", fonts.font7LabelStyle);
        Label bathPrice = new Label("$" + KidsActions.bathCost, fonts.font12LabelStyle);
        Label foodPrice = new Label("$" + KidsActions.foodCost, fonts.font12LabelStyle);
        Label sleepPrice = new Label("$" + KidsActions.sleepPrice, fonts.font12LabelStyle);

        table.row();
        table.add(bathButton).height(HEIGHT).expandX().top().center().padTop(PAD_TOP);
        table.add(foodButton).height(HEIGHT).expandX().top().center().padTop(PAD_TOP);
        table.add(sleepButton).height(HEIGHT).expandX().top().center().padTop(PAD_TOP);
        table.row();
        table.add(bath).height(HEIGHT_LOW).top().center();
        table.add(food).height(HEIGHT_LOW).top().center();
        table.add(sleep).height(HEIGHT_LOW).top().center();
        table.row();
        table.add(bathPrice).height(HEIGHT_LOW).top().center();
        table.add(foodPrice).height(HEIGHT_LOW).top().center();
        table.add(sleepPrice).height(HEIGHT_LOW).top().center();
    }
    private ImageButton buildActionButtn(Texture defaultTexture, Texture downTexture) {
        float buttonSize = 110f;
        TextureRegionDrawable btnUpDrawable = new TextureRegionDrawable(new TextureRegion(defaultTexture));
        TextureRegionDrawable btnDownDrawable = new TextureRegionDrawable(new TextureRegion(downTexture));

        btnUpDrawable.setMinSize(buttonSize, buttonSize);
        btnDownDrawable.setMinSize(buttonSize, buttonSize);

        ImageButton button = new ImageButton(btnUpDrawable, btnDownDrawable);
        button.setSize(buttonSize, buttonSize);


        return button;
    }




}
