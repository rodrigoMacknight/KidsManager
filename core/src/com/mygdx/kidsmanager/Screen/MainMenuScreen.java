package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.*;

public class MainMenuScreen extends ScreenAdapter {
	private static final float WORLD_WIDTH = 1600f;
	private static final float WORLD_HEIGHT = 720f;
	private Game game;
	private SpriteBatch batch;
	private Texture img;
	private Viewport viewport;
	private OrthographicCamera camera;
	private Stage stage;

	public MainMenuScreen(Game game) { // Constructor with a Game reference
		this.game = game;
		batch = new SpriteBatch();
		img = new Texture("logo.png");
		Image logo = new Image(img);
		logo.setFillParent(true);

		camera = new OrthographicCamera();
		viewport = new StretchViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
		viewport.apply();
		//update the camera
		camera.update();

		stage = new Stage(viewport, batch);

		Button button = createPlayButton();
		stage.addActor(logo);
		stage.addActor(button);
		Gdx.input.setInputProcessor(stage);
	}

	@Override
	public void show() {

	}

	private Button createPlayButton() {
		Button.ButtonStyle buttonStyle = new Button.ButtonStyle();
		buttonStyle.up = new TextureRegionDrawable(new Texture(Gdx.files.internal("playBtn.png")));
		buttonStyle.down = new TextureRegionDrawable(new Texture(Gdx.files.internal("playBtn.png")));

		Button button = new Button(buttonStyle);
		button.setSize(350, 100);
		button.setPosition((stage.getWidth() - button.getWidth()) / 2, 20);

		// Add a listener to the button to switch screens when pressed
		button.addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				// Replace `YourGameScreen.class` with your actual game screen class
				game.setScreen(new KidsManagerPlayScreen());
			}
		});

		return button;
	}

	@Override
	public void render(float delta) {
		Gdx.gl.glClearColor(0, 0, 0, 1);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

//		camera.update();
//		viewport.apply();
//		batch.setProjectionMatrix(camera.combined);
//
//		batch.begin();
//		batch.draw(img, (viewport.getWorldWidth() - img.getWidth()) / 2, (viewport.getWorldHeight() - img.getHeight()) / 2);
//		batch.end();

		stage.act();
		stage.draw();
	}

	@Override
	public void resize(int width, int height) {
		viewport.update(width, height, true);
		camera.position.set(camera.viewportWidth / 2, camera.viewportHeight / 2, 0);
		camera.update();
		stage.getViewport().update(width, height, true);
	}

	@Override
	public void dispose() {
		batch.dispose();
		img.dispose();
		stage.dispose();
	}
}
