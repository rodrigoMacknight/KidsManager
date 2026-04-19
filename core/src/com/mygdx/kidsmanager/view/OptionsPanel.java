package com.mygdx.kidsmanager.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.mygdx.kidsmanager.KidsManagerGame;
import com.mygdx.kidsmanager.service.AudioManager;
import com.mygdx.kidsmanager.service.UITheme;

/**
 * Builds a Table with Audio, Video, and Gameplay option sections.
 * Used from both MainMenuScreen (audioManager == null) and the in-game options tab.
 * When audioManager is null, volume changes are persisted to prefs only and take
 * effect the next time AudioManager is constructed.
 */
public class OptionsPanel {

    private static final float[] SPEED_VALUES = {0f, 1f, 2f, 4f};
    private static final String[] SPEED_LABELS = {"0x", "1x", "2x", "4x"};

    /**
     * @param headerFont   font for section headers (displayed in yellow)
     * @param bodyFont     font for labels and buttons
     * @param audioManager live AudioManager; null when called from main menu
     * @param contentWidth width for sliders and rows (in world units / pixels)
     */
    public static Table build(BitmapFont headerFont, BitmapFont bodyFont,
                              AudioManager audioManager, float contentWidth) {

        Preferences audioPrefs    = Gdx.app.getPreferences("KidsManagerAudio");
        Preferences settingsPrefs = Gdx.app.getPreferences("KidsManagerSave");

        Label.LabelStyle headerStyle = new Label.LabelStyle(headerFont, UITheme.PANEL_BORDER);
        Label.LabelStyle bodyStyle   = new Label.LabelStyle(bodyFont, UITheme.BODY_TEXT);
        Color activeColor = UITheme.PANEL_BORDER; // coral for selected
        Color inactiveColor = UITheme.SUBTLE_TEXT;
        Slider.SliderStyle sliderStyle = makeSliderStyle();

        Table root = new Table();
        root.left().top().pad(8);

        // ── AUDIO ──────────────────────────────────────────────────────────
        root.add(new Label("AUDIO", headerStyle)).left().padTop(4).padBottom(8).row();

        // Music volume
        float initMusic = audioManager != null
                ? audioManager.getMusicVolume()
                : audioPrefs.getFloat("musicVolume", 1f);
        Label musicPct = new Label(pct(initMusic), bodyStyle);
        Table musicRow = new Table();
        musicRow.add(new Label("Music", bodyStyle)).left().expandX();
        musicRow.add(musicPct).right();
        root.add(musicRow).width(contentWidth).fillX().row();

        Slider musicSlider = new Slider(0, 100, 1, false, sliderStyle);
        musicSlider.setValue(initMusic * 100f);
        musicSlider.addListener(e -> {
            float v = musicSlider.getValue() / 100f;
            musicPct.setText(pct(v));
            if (audioManager != null) {
                audioManager.setMusicVolume(v);
            } else {
                audioPrefs.putFloat("musicVolume", v);
                audioPrefs.flush();
            }
            return false;
        });
        root.add(musicSlider).width(contentWidth).height(20).padBottom(10).row();

        // SFX volume
        float initSfx = audioManager != null
                ? audioManager.getSfxVolume()
                : audioPrefs.getFloat("sfxVolume", 1f);
        Label sfxPct = new Label(pct(initSfx), bodyStyle);
        Table sfxRow = new Table();
        sfxRow.add(new Label("SFX", bodyStyle)).left().expandX();
        sfxRow.add(sfxPct).right();
        root.add(sfxRow).width(contentWidth).fillX().row();

        Slider sfxSlider = new Slider(0, 100, 1, false, sliderStyle);
        sfxSlider.setValue(initSfx * 100f);
        sfxSlider.addListener(e -> {
            float v = sfxSlider.getValue() / 100f;
            sfxPct.setText(pct(v));
            if (audioManager != null) {
                audioManager.setSfxVolume(v);
            } else {
                audioPrefs.putFloat("sfxVolume", v);
                audioPrefs.flush();
            }
            return false;
        });
        root.add(sfxSlider).width(contentWidth).height(20).padBottom(10).row();

        // Dual song mode toggle
        boolean[] dual = { audioManager != null
                ? audioManager.dualSongMode
                : audioPrefs.getBoolean("dualSongMode", true) };
        TextButton dualBtn = new TextButton("Dual tracks: " + onOff(dual[0]), plainBtn(bodyFont));
        dualBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                dual[0] = !dual[0];
                dualBtn.setText("Dual tracks: " + onOff(dual[0]));
                if (audioManager != null) {
                    audioManager.setDualSongMode(dual[0]);
                } else {
                    audioPrefs.putBoolean("dualSongMode", dual[0]);
                    audioPrefs.flush();
                }
            }
        });
        root.add(dualBtn).left().padBottom(4).row();

        // ── VIDEO ──────────────────────────────────────────────────────────
        root.add(new Label("VIDEO", headerStyle)).left().padTop(16).padBottom(8).row();

        // Monitor selection (only shown when more than one monitor is connected)
        Graphics.Monitor[] monitors = Gdx.graphics.getMonitors();
        if (monitors.length > 1) {
            root.add(new Label("Monitor", bodyStyle)).left().padBottom(4).row();
            int[] curMon = { settingsPrefs.getInteger("settings.monitor", 0) };
            TextButton[] monBtns = new TextButton[monitors.length];
            Table monRow = new Table();
            for (int mi = 0; mi < monitors.length; mi++) {
                final int idx = mi;
                TextButton.TextButtonStyle ms = new TextButton.TextButtonStyle();
                ms.font      = bodyFont;
                ms.fontColor = (idx == curMon[0]) ? activeColor : inactiveColor;
                monBtns[mi]  = new TextButton("Monitor " + (mi + 1), ms);
                monBtns[mi].addListener(new ClickListener() {
                    @Override public void clicked(InputEvent e, float x, float y) {
                        settingsPrefs.putInteger("settings.monitor", idx);
                        settingsPrefs.flush();
                        curMon[0] = idx;
                        for (int j = 0; j < monBtns.length; j++)
                            monBtns[j].getStyle().fontColor = (j == idx) ? activeColor : inactiveColor;
                        KidsManagerGame.applyResolution(
                                settingsPrefs.getString("settings.resolution", "FULLSCREEN"));
                    }
                });
                monRow.add(monBtns[mi]).padRight(10);
            }
            root.add(monRow).left().padBottom(10).row();
        }

        // Resolution presets
        root.add(new Label("Resolution", bodyStyle)).left().padBottom(4).row();
        String[] curRes = { settingsPrefs.getString("settings.resolution", "FULLSCREEN") };
        String[][] resOpts = {
                {"Fullscreen",  "FULLSCREEN"},
                {"1920 x 1080", "1920x1080"},
                {"1600 x 900",  "1600x900"},
                {"1280 x 720",  "1280x720"},
        };
        TextButton[] resBtns = new TextButton[resOpts.length];
        for (int ri = 0; ri < resOpts.length; ri++) {
            final int ri2 = ri;
            final String rKey = resOpts[ri][1];
            TextButton.TextButtonStyle rs = new TextButton.TextButtonStyle();
            rs.font      = bodyFont;
            rs.fontColor = rKey.equals(curRes[0]) ? activeColor : inactiveColor;
            resBtns[ri]  = new TextButton(resOpts[ri][0], rs);
            resBtns[ri].addListener(new ClickListener() {
                @Override public void clicked(InputEvent e, float x, float y) {
                    settingsPrefs.putString("settings.resolution", rKey);
                    settingsPrefs.flush();
                    curRes[0] = rKey;
                    for (int j = 0; j < resBtns.length; j++)
                        resBtns[j].getStyle().fontColor =
                                resOpts[j][1].equals(rKey) ? activeColor : inactiveColor;
                    KidsManagerGame.applyResolution(rKey);
                }
            });
            root.add(resBtns[ri]).left().height(30).padBottom(2).row();
        }

        // ── GAMEPLAY ───────────────────────────────────────────────────────
        root.add(new Label("GAMEPLAY", headerStyle)).left().padTop(16).padBottom(8).row();

        // Default game speed (applied when a new game starts)
        root.add(new Label("Default speed", bodyStyle)).left().padBottom(4).row();
        float[] curSpeed = { settingsPrefs.getFloat("settings.defaultSpeed", 1f) };
        TextButton[] speedBtns = new TextButton[SPEED_VALUES.length];
        Table speedRow = new Table();
        for (int si = 0; si < SPEED_VALUES.length; si++) {
            final float sv = SPEED_VALUES[si];
            TextButton.TextButtonStyle ss = new TextButton.TextButtonStyle();
            ss.font      = bodyFont;
            ss.fontColor = (sv == curSpeed[0]) ? activeColor : inactiveColor;
            speedBtns[si] = new TextButton(SPEED_LABELS[si], ss);
            final int si2 = si;
            speedBtns[si].addListener(new ClickListener() {
                @Override public void clicked(InputEvent e, float x, float y) {
                    settingsPrefs.putFloat("settings.defaultSpeed", sv);
                    settingsPrefs.flush();
                    curSpeed[0] = sv;
                    for (int j = 0; j < speedBtns.length; j++)
                        speedBtns[j].getStyle().fontColor =
                                (SPEED_VALUES[j] == sv) ? activeColor : inactiveColor;
                }
            });
            speedRow.add(speedBtns[si]).padRight(10);
        }
        root.add(speedRow).left().padBottom(10).row();

        return root;
    }

    // ── helpers ────────────────────────────────────────────────────────────

    private static String pct(float v) {
        return Math.round(v * 100) + "%";
    }

    private static String onOff(boolean b) {
        return b ? "ON" : "OFF";
    }

    private static TextButton.TextButtonStyle plainBtn(BitmapFont font) {
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle();
        s.font      = font;
        s.fontColor = UITheme.BODY_TEXT;
        return s;
    }

    private static Slider.SliderStyle makeSliderStyle() {
        Pixmap bgPix = new Pixmap(1, 8, Pixmap.Format.RGBA8888);
        bgPix.setColor(UITheme.DIVIDER); // pale coral track
        bgPix.fill();
        Texture bgTex = new Texture(bgPix);
        bgPix.dispose();

        Pixmap knobPix = new Pixmap(12, 20, Pixmap.Format.RGBA8888);
        knobPix.setColor(UITheme.PANEL_BORDER); // coral knob
        knobPix.fill();
        Texture knobTex = new Texture(knobPix);
        knobPix.dispose();

        Slider.SliderStyle style = new Slider.SliderStyle();
        style.background = new TextureRegionDrawable(new TextureRegion(bgTex));
        style.knob       = new TextureRegionDrawable(new TextureRegion(knobTex));
        return style;
    }
}
