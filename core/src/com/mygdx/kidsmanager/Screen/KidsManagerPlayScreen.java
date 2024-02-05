package com.mygdx.kidsmanager.Screen;

import com.badlogic.gdx.*;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.mygdx.kidsmanager.domain.Kid;
import com.mygdx.kidsmanager.domain.KidsHolder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class KidsManagerPlayScreen extends ScreenAdapter {
    private Batch batch;
    private Stage stage;
    private Camera camera;
    private Viewport viewport;
    private Texture background;
    //private Image[][] frameImages = new Image[3][8];
    private KidsHolder[][] kidsHolders = new KidsHolder[3][8];
    private Label timeLabel;
    private float elapsedTime = 0;
    private LocalDate currentDate;
    Label.LabelStyle myLabelStyle;
    BitmapFont font;
    private float speedMultiplier = 1;
    Table upperTable;
    private boolean isMouseOverKid = false;
    private Kid lastHoveredKid;
    private Dialog popup;


    public KidsManagerPlayScreen() {
        // Initialize the all the dependencies
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new FitViewport(1200f, 720f);
        viewport.apply();
        camera.position.set(camera.viewportWidth / 2, camera.viewportHeight / 2, 0);
        camera.update();

        font = new BitmapFont(Gdx.files.internal("kids.fnt"));

        myLabelStyle = new Label.LabelStyle(font, Color.WHITE);

        stage = new Stage(viewport, batch);
        stage.setDebugUnderMouse(true);
        background = new Texture(Gdx.files.internal("room.png"));

        Table mainTable = getMainTable();

        stage.addActor(mainTable);
        buildFrames();

        currentDate = LocalDate.of(2000, 1, 1);

    }

    private Table getMainTable() {
        TextureRegionDrawable blue = getColorPixel(Color.BLUE);
        TextureRegionDrawable red = getColorPixel(Color.RED);

        // Create the main table
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.setBackground(red);

        // Create the right table and set its background color to blue
        Table lowertable = buildLowerTable(blue);

        // Create a Pixmap for the upper table and set its color
        TextureRegionDrawable green = getColorPixel(Color.BLACK);

        Table upperTable = buildUpperTable(green);

        mainTable.add(upperTable).height((float) (Gdx.graphics.getHeight() * 2) / 3).expandX().fillX().pad(10);
        mainTable.row();

        mainTable.add(lowertable).expand().fill().pad(10);
        return mainTable;
    }

    private void buildFrames() {
        float frameWidth = 130;
        float frameHeight = 130;
        float padding = 7;
        float xoffset = 40;
        float yoffset = -20;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 8; j++) {
                Texture frameTexture = new Texture(Gdx.files.internal("frame.png"));

                float x = j * (frameWidth + padding) + xoffset;
                float y = Gdx.graphics.getHeight() - ((i + 1) * (frameHeight + padding)) + yoffset;
                KidsHolder kidsHolder = new KidsHolder(frameTexture,x,y);
                kidsHolders[i][j] = kidsHolder;

                stage.addActor(kidsHolder);
            }
        }
    }

    private Table buildUpperTable(TextureRegionDrawable green) {
        upperTable = new Table();
        upperTable.setBackground(green);
        upperTable.pad(10);
        upperTable.align(Align.topLeft);

        return upperTable;
    }

    private Table buildLowerTable(TextureRegionDrawable blue) {
        Table lowertable = new Table();
        lowertable.setBackground(blue);
        lowertable.pad(10);

        // Create a TextButtonStyle
        timeLabel = new Label("Time: 0", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        timeLabel.setStyle(myLabelStyle);
        lowertable.add(timeLabel).expand().top().right();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.GRAY); // Set the color to gray
        pixmap.fill();

        // Create a TextureRegionDrawable from the Pixmap
        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(new Texture(pixmap)));

        // Create a TextButtonStyle
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font;
        textButtonStyle.up = drawable; // Set the up drawable to the created drawable

        // Create a TextButton
        TextButton normalSpeed = new TextButton("Normal Speed", textButtonStyle);
        lowertable.row();
        lowertable.add(normalSpeed).expand().top().right();

        TextButton _2x = new TextButton("2x", textButtonStyle);
        lowertable.row().padTop(2);
        lowertable.add(_2x).expand().top().right();

        TextButton _4x = new TextButton("4x", textButtonStyle);
        lowertable.row().padTop(2);
        lowertable.add(_4x).expand().top().right();

        TextButton _8x = new TextButton("8x", textButtonStyle);
        lowertable.row().padTop(2);
        lowertable.add(_8x).expand().top().right();

        normalSpeed.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("Normal speed");
                speedMultiplier = 1; // Set the speed multiplier to 1 when the normalSpeed button is clicked
            }
        });

        _2x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("2x");
                speedMultiplier = 2; // Set the speed multiplier to 2 when the _2x button is clicked
            }
        });

        _4x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("4x");
                speedMultiplier = 4; // Set the speed multiplier to 4 when the _4x button is clicked
            }
        });

        _8x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("8x");
                speedMultiplier = 8; // Set the speed multiplier to 4 when the _4x button is clicked
            }
        });

        return lowertable;
    }

    private static TextureRegionDrawable getColorPixel(Color blue) {
        Pixmap bgPixmap = new Pixmap(1, 1, Pixmap.Format.RGB565);
        bgPixmap.setColor(blue);
        bgPixmap.fill();
        return new TextureRegionDrawable(new TextureRegion(new Texture(bgPixmap)));
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        randomBabyBorn();
    }

//    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
//        System.out.println("x: " + Gdx.input.getX());
//        System.out.println("y: " + Gdx.input.getY());
//        return false;
//    }
    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1); // Set the clear color to black
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); // Clear the screen
        elapsedTime += delta * speedMultiplier;
        // Draw the background image
        if (elapsedTime >= 1) {
            currentDate = currentDate.plusDays(1);
            elapsedTime = 0;
            updateDay();
        }

        // Update the Label
        timeLabel.setText("Date: " + currentDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));

        Vector2 mouseScreenPosition = new Vector2(Gdx.input.getX(),Gdx.graphics.getHeight() - Gdx.input.getY());
        if (lastHoveredKid != null && lastHoveredKid.hit(mouseScreenPosition.x, mouseScreenPosition.y , false) != null) {
            isMouseOverKid = true;
        } else {
            isMouseOverKid = false;
        }

//        System.out.println("x: " + Gdx.input.getX());
//        System.out.println("y: " + Gdx.input.getY());

        batch.begin();
        batch.draw(background, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.end();

        stage.act();
        stage.draw();
    }

    private void updateDay() {
        if (currentDate.getDayOfMonth() == 1 && currentDate.getMonthValue() % 2 == 0) {
            randomBabyBorn(); // Replace with your row, col and newFramePath
        }
    }


    private void randomBabyBorn() {
        boolean kidBorn = false; // This flag will be set to true when a new Kid is born
        System.out.println("randomBabyBorn called");

        for (int i = 0; i < 3 && !kidBorn; i++) { // The loop will exit if kidBorn is true
            for (int j = 0; j < 8 && !kidBorn; j++) { // The loop will exit if kidBorn is true
                if (kidsHolders[i][j].kid == null) {
                    float frameImageX = kidsHolders[i][j].getX();
                    float frameImageY = kidsHolders[i][j].getY();
                    System.out.println("Kid born at " + frameImageX + " " + frameImageY);
                    Kid newKid = new Kid(frameImageX, frameImageY);
                    kidsHolders[i][j].setKid(newKid);

                    kidBorn = true; // Set the flag to true to exit the loops


                    newKid.addListener(new ClickListener() {

                        @Override
                        public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
//                            Kid hoveredKid = (Kid) event.getListenerActor();
//                            lastHoveredKid = hoveredKid;
//                            showPopup(hoveredKid);
//                            isMouseOverKid = true;
                            System.out.println("enter");
                        }
                        @Override
                        public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
//                            if (!isMouseOverKid) {
//                                hidePopup();
//                                isMouseOverKid = false;
//                            }
                            System.out.println("exit");
                        }
                    });
                    stage.addActor(newKid);
                    break;
                }
            }
        }
    }


    private void showPopup(Kid hoveredKid) {
        System.out.println("showPopup called");
        // Create a new Dialog or Window object
        Window.WindowStyle windowStyle = new Window.WindowStyle();
        windowStyle.titleFont = font;
        popup = new Dialog(hoveredKid.name, windowStyle);
        popup.setColor(Color.WHITE);

        // Set the position of the popup to the current mouse position
        popup.setPosition(Gdx.input.getX() + 40, Gdx.graphics.getHeight() - Gdx.input.getY() + 10);

        // Set the name of the popup to the kid's name
        popup.setName(hoveredKid.name);

        // Add the popup to the stage
        stage.addActor(popup);
    }


    private void hidePopup() {
        System.out.println("hidePopup called");
        popup.remove();
    }
}
