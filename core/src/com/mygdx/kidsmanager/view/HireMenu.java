package com.mygdx.kidsmanager.view;

import com.mygdx.kidsmanager.GameLog;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.mygdx.kidsmanager.Screen.PlayScreen;

public class HireMenu {
    public BabysitterButton reggaeBoyButton;
    public BabysitterButton emoGirlButton;
    public BabysitterButton babySitterWomanButton;
    public BabysitterButton babySitterManButton;
    public BabysitterButton blondyBtn;
    public BabysitterButton armyManBtn;
    public BabysitterButton punkmanButton;
    public BabysitterButton coachButton;
    public BabysitterButton grandmaButton;

    private Fonts fonts;

    public HireMenu(Fonts fonts) {
        this.fonts = fonts;
    }

    public void buildHireMenu(Table table) {

        reggaeBoyButton = buildBabysitterButton(AudioVisual.reggaeBoyButtonUp, AudioVisual.reggaeBoyButtonUp, AudioVisual.reggaeBoyButtonHired);
        emoGirlButton = buildBabysitterButton(AudioVisual.emoGirlButtonUp, AudioVisual.emoGirlButtonUp, AudioVisual.reggaeBoyButtonHired);
        babySitterWomanButton = buildBabysitterButton(AudioVisual.babySitterWomanButtonUp, AudioVisual.babySitterWomanButtonUp, AudioVisual.reggaeBoyButtonHired);
        babySitterManButton = buildBabysitterButton(AudioVisual.babySitterManButtonUp, AudioVisual.babySitterManButtonUp, AudioVisual.reggaeBoyButtonHired);
        blondyBtn = buildBabysitterButton(AudioVisual.blondyBtnUp, AudioVisual.blondyBtnUp, AudioVisual.reggaeBoyButtonHired);
        armyManBtn = buildBabysitterButton(AudioVisual.armyManUp, AudioVisual.armyManUp, AudioVisual.reggaeBoyButtonHired);
        coachButton = buildBabysitterButton(AudioVisual.coachUp, AudioVisual.coachUp, AudioVisual.reggaeBoyButtonHired);
        grandmaButton = buildBabysitterButton(AudioVisual.veiaUp, AudioVisual.veiaUp, AudioVisual.reggaeBoyButtonHired);
        punkmanButton = buildBabysitterButton(AudioVisual.punkManUp, AudioVisual.punkManUp, AudioVisual.reggaeBoyButtonHired);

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
        textButtonStyle.font = fonts.font12;

        TextureRegionDrawable upTexture = new TextureRegionDrawable(new TextureRegion(new Texture(Gdx.files.internal("buttonMenu.png"))));
        TextureRegionDrawable downTexture = new TextureRegionDrawable(new TextureRegion(new Texture(Gdx.files.internal("buttonMenu2.png"))));
        textButtonStyle.up = upTexture;
        textButtonStyle.down = downTexture;

        TextButton hireConfirm = new TextButton("", textButtonStyle);

        Label hireLabel = new Label("Hire", fonts.font12LabelStyle);
        hireConfirm.add(hireLabel).expand().bottom().padBottom(17).padRight(20);


        hireConfirm.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameLog.hire("Hire button clicked");
                hireBabysitter();
            }
        });

        table.row();
        table.add(hireConfirm).center().padBottom(10).colspan(3);

    }

    private BabysitterButton buildBabysitterButton(Texture defaultTexture,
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

    private void hireBabysitter() {

        if (PlayScreen.selectedHire != null && PlayScreen.selectedHireBtn != null) {
            if (PlayScreen.selectedHire.hired) {
                return;
            }

            GameLog.hire("Confirming hire for " + PlayScreen.selectedHire.name);
            PlayScreen.hires.add(PlayScreen.selectedHire);

            if (PlayScreen.selectedHireBtn instanceof BabysitterButton) {
                BabysitterButton babysitterButton = (BabysitterButton) PlayScreen.selectedHireBtn;
                babysitterButton.hired = true;
                PlayScreen.selectedHire.hired = true;
            }

        }
    }
}
