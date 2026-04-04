package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
public class MainMenuScreen extends ScreenAdapter {
	private static final float WORLD_WIDTH = 1280f;
	private static final float WORLD_HEIGHT = 720f;

	private Game game;
	private SpriteBatch batch;
	private Texture menuBackground;
	private Texture menuLogo;
	private Viewport viewport;
	private OrthographicCamera camera;
	private Stage stage;
	private BitmapFont menuFont;

	public MainMenuScreen(Game game) {
		this.game = game;
		batch = new SpriteBatch();

		// Generate smooth TrueType font from Roboto
		FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Roboto-Regular.ttf"));
		FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
		parameter.size = 24;
		parameter.color = Color.WHITE;
		parameter.minFilter = Texture.TextureFilter.Linear;
		parameter.magFilter = Texture.TextureFilter.Linear;
		menuFont = generator.generateFont(parameter);
		generator.dispose();

		// Load menu assets
		menuBackground = new Texture("menu_background_transparent.png");
		menuLogo = new Texture("menu_logo.png");

		camera = new OrthographicCamera();
		viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
		viewport.apply();
		camera.update();

		stage = new Stage(viewport, batch);
		buildMenu();
		Gdx.input.setInputProcessor(stage);
	}

	@Override
	public void show() {

	}

	private void buildMenu() {
		// Background image (nursery scene) with transparent background - scale to fit screen
		Image bg = new Image(menuBackground);
		float bgScale = Math.min(WORLD_WIDTH / bg.getWidth(), WORLD_HEIGHT / bg.getHeight()) * 0.85f; // Scale down to 85% to leave margin
		bg.setSize(bg.getWidth() * bgScale, bg.getHeight() * bgScale);
		bg.setPosition((WORLD_WIDTH - bg.getWidth()) / 2, (WORLD_HEIGHT - bg.getHeight()) / 2 - 20); // Slightly lower
		stage.addActor(bg);

		// Logo at top center - moved down 50px total
		Image logo = new Image(menuLogo);
		float logoScale = 0.3f; // Smaller
		logo.setSize(logo.getWidth() * logoScale, logo.getHeight() * logoScale);
		float logoX = (WORLD_WIDTH - logo.getWidth()) / 2;
		float logoY = WORLD_HEIGHT - logo.getHeight() / 2 - 70; // Moved down another 20px (was -50, now -70)
		logo.setPosition(logoX, logoY);
		stage.addActor(logo);

		// Button table
		Table buttonTable = new Table();
		buttonTable.setFillParent(true);
		buttonTable.center();

		// Create button styles
		TextButton.TextButtonStyle buttonStyle = createButtonStyle();
		TextButton.TextButtonStyle disabledStyle = createDisabledStyle();

		// Start Game button
		TextButton startBtn = new TextButton("Start Game", buttonStyle);
		startBtn.addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				System.out.println("[MENU] Start Game clicked!");
				game.setScreen(new PlayScreen());
			}
		});
		addHoverEffect(startBtn);
		buttonTable.add(startBtn).width(240).height(50).pad(6).row();

		// Continue button (enabled only when a save exists)
		boolean hasSave = Gdx.app.getPreferences("KidsManagerSave").getBoolean("save.exists", false);
		TextButton continueBtn = new TextButton("Continue", hasSave ? buttonStyle : disabledStyle);
		if (hasSave) {
			continueBtn.addListener(new ClickListener() {
				@Override
				public void clicked(InputEvent event, float x, float y) {
					PlayScreen.shouldLoad = true;
					game.setScreen(new PlayScreen());
				}
			});
			addHoverEffect(continueBtn);
		}
		buttonTable.add(continueBtn).width(240).height(50).pad(6).row();

		// Options button (disabled)
		TextButton optionsBtn = new TextButton("Options", disabledStyle);
		buttonTable.add(optionsBtn).width(240).height(50).pad(6).row();

		// Stats button (disabled)
		TextButton statsBtn = new TextButton("Stats", disabledStyle);
		buttonTable.add(statsBtn).width(240).height(50).pad(6).row();

		// Exit button
		TextButton exitBtn = new TextButton("Exit", buttonStyle);
		exitBtn.addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				System.out.println("[MENU] Exit clicked!");
				Gdx.app.exit();
			}
		});
		addHoverEffect(exitBtn);
		buttonTable.add(exitBtn).width(240).height(50).pad(6).row();

		stage.addActor(buttonTable);
	}

	private TextButton.TextButtonStyle createButtonStyle() {
		TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
		style.font = menuFont;
		style.fontColor = Color.WHITE;

		// Blue rounded buttons
		style.up = new TextureRegionDrawable(new TextureRegion(makeRoundedButton(0.3f, 0.5f, 0.85f, 0.9f)));
		style.down = new TextureRegionDrawable(new TextureRegion(makeRoundedButton(0.25f, 0.45f, 0.75f, 1f)));
		style.over = new TextureRegionDrawable(new TextureRegion(makeRoundedButton(0.35f, 0.55f, 0.9f, 0.9f)));

		return style;
	}

	private TextButton.TextButtonStyle createDisabledStyle() {
		TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
		style.font = menuFont;
		style.fontColor = new Color(0.6f, 0.6f, 0.6f, 1f);
		style.up = new TextureRegionDrawable(new TextureRegion(makeRoundedButton(0.5f, 0.5f, 0.5f, 0.5f)));
		return style;
	}

	private Texture makeRoundedButton(float r, float g, float b, float a) {
		int width = 240;
		int height = 50;
		int radius = 12;

		Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
		pixmap.setColor(r, g, b, a);

		// Draw rounded rectangle
		pixmap.fillRectangle(radius, 0, width - 2 * radius, height);
		pixmap.fillRectangle(0, radius, width, height - 2 * radius);
		pixmap.fillCircle(radius, radius, radius);
		pixmap.fillCircle(width - radius, radius, radius);
		pixmap.fillCircle(radius, height - radius, radius);
		pixmap.fillCircle(width - radius, height - radius, radius);

		Texture texture = new Texture(pixmap);
		pixmap.dispose();
		return texture;
	}

	private void addHoverEffect(TextButton button) {
		button.addListener(new ClickListener() {
			@Override
			public void enter(InputEvent event, float x, float y, int pointer, com.badlogic.gdx.scenes.scene2d.Actor fromActor) {
				button.addAction(Actions.scaleTo(1.05f, 1.05f, 0.1f));
				System.out.println("[MENU] Hover entered");
			}

			@Override
			public void exit(InputEvent event, float x, float y, int pointer, com.badlogic.gdx.scenes.scene2d.Actor toActor) {
				button.addAction(Actions.scaleTo(1f, 1f, 0.1f));
				System.out.println("[MENU] Hover exited");
			}
		});
	}

	@Override
	public void render(float delta) {
		// Background color #eedacb (warm beige)
		// ee=238, da=218, cb=203 in hex -> divide by 255 for GL
		Gdx.gl.glClearColor(238f/255f, 218f/255f, 203f/255f, 1.0f); // #eedacb
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

		stage.act(delta);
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
		if (menuBackground != null) menuBackground.dispose();
		if (menuLogo != null) menuLogo.dispose();
		if (menuFont != null) menuFont.dispose();
		stage.dispose();
	}
}
