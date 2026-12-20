package com.mygdx.kidsmanager.service;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;

/**
 * Cute pixel-art UI palette + drawable factory.
 * Procedurally builds chunky nine-patch panels and buttons with cut corners.
 * Pixmaps are disposed; textures live for the app lifetime.
 */
public class UITheme {
    // --- Palette -----------------------------------------------------------
    public static final Color PANEL_BG     = rgb(0xFFF8F0); // cream
    public static final Color PANEL_BORDER = rgb(0xE8835A); // coral
    public static final Color TITLE_BG     = rgb(0xE8835A); // coral (matches border)
    public static final Color TITLE_TEXT   = Color.WHITE;
    public static final Color BTN_BG       = rgb(0xA8D8EA); // sky blue
    public static final Color BTN_BG_OVER  = rgb(0xC8EAF8); // light sky
    public static final Color BTN_BG_DOWN  = rgb(0x88BDD0); // deeper sky
    public static final Color BTN_BORDER   = rgb(0x5898AA); // teal
    public static final Color BODY_TEXT    = rgb(0x3D2416); // dark brown
    public static final Color SUBTLE_TEXT  = rgb(0x7A5A48); // muted brown
    public static final Color PRICE_TEXT   = rgb(0x6BCB77); // soft green
    public static final Color DISABLED     = rgb(0xAAAAAA);
    public static final Color DIVIDER      = rgb(0xF2C0A6); // pale coral
    public static final Color MINT_BG      = rgb(0xBEE3C9); // soft mint (F7 complement accent)
    public static final Color MINT_BG_OVER = rgb(0xD6EFDD);
    public static final Color MINT_BG_DOWN = rgb(0x9EC8AA);
    public static final Color DANGER_BG    = rgb(0xC75A4A); // muted brick red
    public static final Color DANGER_BG_OVER = rgb(0xE27567);
    public static final Color DANGER_BG_DOWN = rgb(0xA04335);
    public static final Color CORAL_OVER   = rgb(0xF0A488); // lighter coral for hover
    public static final Color CORAL_DOWN   = rgb(0xC86745); // darker coral for pressed
    public static final Color TAB_ACTIVE_BG   = rgb(0xFFF8F0); // cream
    public static final Color TAB_INACTIVE_BG = rgb(0xF2C0A6); // pale coral
    public static final Color OVERLAY_DIM     = new Color(0.08f, 0.06f, 0.04f, 0.72f); // warm dim

    // --- Cached drawables --------------------------------------------------
    public final NinePatchDrawable panel;
    public final NinePatchDrawable titleBar;
    public final NinePatchDrawable buttonUp;
    public final NinePatchDrawable buttonOver;
    public final NinePatchDrawable buttonDown;
    public final NinePatchDrawable descPanel;
    public final NinePatchDrawable iconPlate;       // soft cream-yellow plate for action icons
    public final NinePatchDrawable iconPlateOver;
    public final NinePatchDrawable iconPlateDown;
    public final NinePatchDrawable barTrack;        // status bar background (cream w/ brown border)
    public final NinePatchDrawable divider;
    public final NinePatchDrawable primaryBtn;      // coral bg, cream text
    public final NinePatchDrawable primaryBtnOver;
    public final NinePatchDrawable primaryBtnDown;
    public final NinePatchDrawable secondaryBtn;    // cream bg, coral border, brown text
    public final NinePatchDrawable secondaryBtnOver;
    public final NinePatchDrawable secondaryBtnDown;
    public final NinePatchDrawable mintBtn;         // mint bg (F7 accent)
    public final NinePatchDrawable mintBtnOver;
    public final NinePatchDrawable mintBtnDown;
    public final NinePatchDrawable dangerBtn;
    public final NinePatchDrawable dangerBtnOver;
    public final NinePatchDrawable dangerBtnDown;
    public final NinePatchDrawable tabActive;       // cream plate (matches panel)
    public final NinePatchDrawable tabInactive;     // pale coral plate
    public final NinePatchDrawable tabBarBg;        // coral strip under tabs
    public final NinePatchDrawable overlayDim;      // full-screen dim overlay
    public final NinePatchDrawable cardBg;          // subtle cream card inside panels
    public final NinePatchDrawable cardBgAlt;       // alt stripe
    public final NinePatchDrawable rowCell;         // stats row/cell bg
    public final NinePatchDrawable rowCellDark;     // alternating stripe

    public UITheme() {
        panel         = makeCutCornerPanel(PANEL_BG, PANEL_BORDER, 2);
        titleBar      = makeCutCornerPanel(TITLE_BG, PANEL_BORDER, 2);
        buttonUp      = makeCutCornerPanel(BTN_BG, BTN_BORDER, 2);
        buttonOver    = makeCutCornerPanel(BTN_BG_OVER, BTN_BORDER, 2);
        buttonDown    = makeCutCornerPanel(BTN_BG_DOWN, BTN_BORDER, 2);
        descPanel     = makeCutCornerPanel(rgb(0xFFEFE0), PANEL_BORDER, 2);
        iconPlate     = makeSquareBorder(rgb(0xFFE9CC), PANEL_BORDER, 1); // butter w/ coral border
        iconPlateOver = makeSquareBorder(rgb(0xFFF4DA), PANEL_BORDER, 1);
        iconPlateDown = makeSquareBorder(rgb(0xF2C99B), PANEL_BORDER, 1);
        barTrack      = makeSquareBorder(rgb(0xFFEFE0), BODY_TEXT, 1);
        divider       = makeCutCornerPanel(DIVIDER, DIVIDER, 0);
        primaryBtn       = makeCutCornerPanel(PANEL_BORDER, rgb(0xB85E3C), 2);
        primaryBtnOver   = makeCutCornerPanel(CORAL_OVER,   rgb(0xB85E3C), 2);
        primaryBtnDown   = makeCutCornerPanel(CORAL_DOWN,   rgb(0x8C4530), 2);
        secondaryBtn     = makeCutCornerPanel(PANEL_BG,     PANEL_BORDER, 2);
        secondaryBtnOver = makeCutCornerPanel(rgb(0xFFEFE0), PANEL_BORDER, 2);
        secondaryBtnDown = makeCutCornerPanel(rgb(0xF2C99B), PANEL_BORDER, 2);
        mintBtn          = makeCutCornerPanel(MINT_BG,      rgb(0x6FA383), 2);
        mintBtnOver      = makeCutCornerPanel(MINT_BG_OVER, rgb(0x6FA383), 2);
        mintBtnDown      = makeCutCornerPanel(MINT_BG_DOWN, rgb(0x4F7A61), 2);
        dangerBtn        = makeCutCornerPanel(DANGER_BG,      rgb(0x8B3A2E), 2);
        dangerBtnOver    = makeCutCornerPanel(DANGER_BG_OVER, rgb(0x8B3A2E), 2);
        dangerBtnDown    = makeCutCornerPanel(DANGER_BG_DOWN, rgb(0x6B2A20), 2);
        tabActive        = makeCutCornerPanel(TAB_ACTIVE_BG,   PANEL_BORDER, 2);
        tabInactive      = makeCutCornerPanel(TAB_INACTIVE_BG, PANEL_BORDER, 1);
        tabBarBg         = makeCutCornerPanel(rgb(0xF5D2BF),   rgb(0xF5D2BF), 0);
        overlayDim       = makeCutCornerPanel(OVERLAY_DIM, OVERLAY_DIM, 0);
        cardBg           = makeCutCornerPanel(rgb(0xFFEFE0), PANEL_BORDER, 1);
        cardBgAlt        = makeCutCornerPanel(rgb(0xFEE4CF), PANEL_BORDER, 1);
        rowCell          = makeSquareBorder(rgb(0xFFEFE0), DIVIDER, 1);
        rowCellDark      = makeSquareBorder(rgb(0xFAD8BD), DIVIDER, 1);
    }

    public TextButton.TextButtonStyle primaryButtonStyle(BitmapFont font) {
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle();
        s.font = font;
        s.fontColor = TITLE_TEXT;
        s.up   = primaryBtn;
        s.over = primaryBtnOver;
        s.down = primaryBtnDown;
        return s;
    }

    public TextButton.TextButtonStyle secondaryButtonStyle(BitmapFont font) {
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle();
        s.font = font;
        s.fontColor = BODY_TEXT;
        s.up   = secondaryBtn;
        s.over = secondaryBtnOver;
        s.down = secondaryBtnDown;
        return s;
    }

    public TextButton.TextButtonStyle mintButtonStyle(BitmapFont font) {
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle();
        s.font = font;
        s.fontColor = rgb(0x1F3D2B);
        s.up   = mintBtn;
        s.over = mintBtnOver;
        s.down = mintBtnDown;
        return s;
    }

    public TextButton.TextButtonStyle dangerButtonStyle(BitmapFont font) {
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle();
        s.font = font;
        s.fontColor = Color.WHITE;
        s.up   = dangerBtn;
        s.over = dangerBtnOver;
        s.down = dangerBtnDown;
        return s;
    }

    public TextButton.TextButtonStyle tabStyle(BitmapFont font, boolean active) {
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle();
        s.font = font;
        s.fontColor = active ? PANEL_BORDER : SUBTLE_TEXT;
        s.up = active ? tabActive : tabInactive;
        return s;
    }

    public Label.LabelStyle titleStyle(BitmapFont font) {
        return new Label.LabelStyle(font, TITLE_TEXT);
    }

    public Label.LabelStyle bodyStyle(BitmapFont font) {
        return new Label.LabelStyle(font, BODY_TEXT);
    }

    public Label.LabelStyle subtleStyle(BitmapFont font) {
        return new Label.LabelStyle(font, SUBTLE_TEXT);
    }

    public Label.LabelStyle priceStyle(BitmapFont font) {
        return new Label.LabelStyle(font, PRICE_TEXT);
    }

    // --- Internals ---------------------------------------------------------

    /** Hex 0xRRGGBB → Color (alpha 1). */
    private static Color rgb(int hex) {
        return new Color(((hex >> 16) & 0xFF) / 255f,
                         ((hex >>  8) & 0xFF) / 255f,
                         ( hex        & 0xFF) / 255f,
                         1f);
    }

    /**
     * Builds an 8x8 nine-patch with a chunky pixel border and 1px-cut corners.
     * Stretches the inner 2x2.
     */
    private static NinePatchDrawable makeCutCornerPanel(Color fill, Color border, int borderPx) {
        int size = 8;
        int b = Math.max(1, borderPx);
        Pixmap p = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        p.setColor(0, 0, 0, 0);
        p.fill();

        // Interior fill
        p.setColor(fill);
        p.fillRectangle(b, b, size - 2 * b, size - 2 * b);

        if (borderPx > 0) {
            p.setColor(border);
            // Top, bottom, left, right strips (corners stay transparent → cute cut-corner look)
            p.fillRectangle(b,        0,         size - 2 * b, b);
            p.fillRectangle(b,        size - b,  size - 2 * b, b);
            p.fillRectangle(0,        b,         b,            size - 2 * b);
            p.fillRectangle(size - b, b,         b,            size - 2 * b);
        }

        Texture t = new Texture(p);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        p.dispose();

        int patch = 3; // non-stretched border on each side
        return new NinePatchDrawable(new NinePatch(new TextureRegion(t), patch, patch, patch, patch));
    }

    /**
     * Builds a 6x6 nine-patch with a solid (no cut corners) thin border.
     * Used for status bars and tight icon plates.
     */
    private static NinePatchDrawable makeSquareBorder(Color fill, Color border, int borderPx) {
        int size = 6;
        int b = Math.max(1, borderPx);
        Pixmap p = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        p.setColor(border); p.fill();
        p.setColor(fill);
        p.fillRectangle(b, b, size - 2 * b, size - 2 * b);

        Texture t = new Texture(p);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        p.dispose();

        return new NinePatchDrawable(new NinePatch(new TextureRegion(t), 2, 2, 2, 2));
    }
}
