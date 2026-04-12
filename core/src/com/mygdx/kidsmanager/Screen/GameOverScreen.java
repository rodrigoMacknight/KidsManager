package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.mygdx.kidsmanager.service.SoftwareCursor;

public class GameOverScreen extends ScreenAdapter {
    private static final float WORLD_WIDTH = 1280f;
    private static final float WORLD_HEIGHT = 720f;

    private SpriteBatch batch;
    private BitmapFont font;
    private Stage stage;
    private TextButton playAgainButton;
    private Viewport viewport;
    private OrthographicCamera camera;
    private SoftwareCursor softwareCursor;

    public GameOverScreen() {
        batch = new SpriteBatch();
        font = new BitmapFont();

        camera = new OrthographicCamera();
        viewport = new ExtendViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        stage = new Stage(viewport, batch);
        Gdx.input.setInputProcessor(stage);

        TextButtonStyle textButtonStyle = new TextButtonStyle();
        textButtonStyle.font = font;
        textButtonStyle.fontColor = Color.WHITE;

        playAgainButton = new TextButton("Play Again", textButtonStyle);
        playAgainButton.setPosition(WORLD_WIDTH / 2 - 100, WORLD_HEIGHT / 2 - 50);
        playAgainButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Change to PlayScreen
                // Reset static state and restart
                PlayScreen.selectedKid = null;
                PlayScreen.selectedHire = null;
                PlayScreen.hires.clear();
                PlayScreen.speedMultiplier = 3;
                ((Game) Gdx.app.getApplicationListener()).setScreen(new PlayScreen());
            }
        });

        stage.addActor(playAgainButton);
        softwareCursor = new SoftwareCursor();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        font.draw(batch, "Game Over", WORLD_WIDTH / 2 - 50, WORLD_HEIGHT / 2);
        batch.end();

        stage.act();
        stage.draw();

        if (softwareCursor != null) softwareCursor.render(camera);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        camera.position.set(WORLD_WIDTH / 2, WORLD_HEIGHT / 2, 0);
        camera.update();
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        if (softwareCursor != null) softwareCursor.dispose();
        stage.dispose();
    }
}