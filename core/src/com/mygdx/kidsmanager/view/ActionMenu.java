package com.mygdx.kidsmanager.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.mygdx.kidsmanager.action.KidsActions;

public class ActionMenu {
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
        medicButton = buildActionButtn(null, medicButtonUp, medicButtonDown);

        Texture hitKidButtonUp = new Texture(Gdx.files.internal("buttons/slapBtnUp.png"));
        Texture hitKidButtonDown = new Texture(Gdx.files.internal("buttons/slapBtnDown.png"));
        hitKidButton = buildActionButtn(null, hitKidButtonUp, hitKidButtonDown);

        Texture psychatristButtonUp = new Texture(Gdx.files.internal("buttons/psychyatristBtn.png"));
        psychatristButton = buildActionButtn(null, psychatristButtonUp, psychatristButtonUp);

        Label slap = new Label("Slap", fonts.font7LabelStyle);
        Label medic = new Label("Doctor", fonts.font7LabelStyle);
        Label psychiatrist = new Label("Psychiatrist", fonts.font7LabelStyle);
        Label hitKidPrice = new Label("$0", fonts.font12LabelStyle);
        Label medicPrice = new Label("$" + KidsActions.medicCost, fonts.font12LabelStyle);
        Label psychiatristPrice = new Label("$" + KidsActions.psychatristPrice, fonts.font12LabelStyle);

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

        Label exercise = new Label("Do exercises", fonts.font7LabelStyle);
        Label study = new Label("Study", fonts.font7LabelStyle);
        Label music = new Label("Play music", fonts.font7LabelStyle);
        Label exercisePrice = new Label("$" + KidsActions.exercisePrice, fonts.font12LabelStyle);
        Label studyPrice = new Label("$" + KidsActions.studyPrice, fonts.font12LabelStyle);
        Label musicPrice = new Label("$" + KidsActions.guitarPrice, fonts.font12LabelStyle);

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

        Label socialize = new Label("Socialize", fonts.font7LabelStyle);
        Label playWithKid = new Label("Play with", fonts.font7LabelStyle);
        Label playVideoGame = new Label("Play a game", fonts.font7LabelStyle);
        Label socializePrice = new Label("$" + KidsActions.socializePrice, fonts.font12LabelStyle);
        Label playWithKidPrice = new Label("$" + KidsActions.playWithPrice, fonts.font12LabelStyle);
        Label playVideoGamePrice = new Label("$" + KidsActions.playVideoGamePrice, fonts.font12LabelStyle);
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

        Label bath = new Label("Bath Kid", fonts.font7LabelStyle);
        Label food = new Label("Give food", fonts.font7LabelStyle);
        Label sleep = new Label("Take a nap", fonts.font7LabelStyle);
        Label bathPrice = new Label("$" + KidsActions.bathCost, fonts.font12LabelStyle);
        Label foodPrice = new Label("$" + KidsActions.foodCost, fonts.font12LabelStyle);
        Label sleepPrice = new Label("$" + KidsActions.sleepPrice, fonts.font12LabelStyle);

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




}
