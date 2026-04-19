package com.mygdx.kidsmanager.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;

/**
 * Post-process color grader. Renders the world into an FBO, then blits
 * to screen through a saturation/contrast/tint shader.
 *
 * Usage:
 *   grader.begin();
 *   stage.draw();                  // everything renders into the grade FBO
 *   grader.end();
 *   grader.apply();                // blits to screen, graded
 */
public class CameraGrader {
    private static final String VERT = ""
        + "attribute vec4 a_position;\n"
        + "attribute vec4 a_color;\n"
        + "attribute vec2 a_texCoord0;\n"
        + "uniform mat4 u_projTrans;\n"
        + "varying vec4 v_color;\n"
        + "varying vec2 v_texCoords;\n"
        + "void main() {\n"
        + "    v_color = a_color;\n"
        + "    v_texCoords = a_texCoord0;\n"
        + "    gl_Position = u_projTrans * a_position;\n"
        + "}\n";

    private static final String FRAG = ""
        + "#ifdef GL_ES\n"
        + "precision mediump float;\n"
        + "#endif\n"
        + "varying vec4 v_color;\n"
        + "varying vec2 v_texCoords;\n"
        + "uniform sampler2D u_texture;\n"
        + "uniform vec3  u_tintColor;\n"
        + "uniform float u_tintStrength;\n"
        + "uniform vec3  u_shadowColor;\n"
        + "uniform float u_shadowStrength;\n"
        + "uniform float u_saturation;\n"
        + "uniform float u_contrast;\n"
        + "uniform float u_brightness;\n"
        + "uniform float u_blackLift;\n"
        + "uniform float u_vignette;\n"
        + "void main() {\n"
        + "    vec4 c = texture2D(u_texture, v_texCoords);\n"
        + "    float luma = dot(c.rgb, vec3(0.299, 0.587, 0.114));\n"
        + "    // saturation — blend toward luminance\n"
        + "    c.rgb = mix(vec3(luma), c.rgb, u_saturation);\n"
        + "    // contrast — pull away from 0.5\n"
        + "    c.rgb = (c.rgb - 0.5) * u_contrast + 0.5;\n"
        + "    // brightness\n"
        + "    c.rgb = c.rgb * u_brightness;\n"
        + "    // black lift — raises darker pixels toward a floor\n"
        + "    c.rgb = c.rgb + (1.0 - c.rgb) * u_blackLift * (1.0 - luma);\n"
        + "    // split tone — shadow tint on darker pixels, highlight tint on brighter\n"
        + "    c.rgb = c.rgb * mix(vec3(1.0), u_shadowColor, u_shadowStrength * (1.0 - luma));\n"
        + "    c.rgb = c.rgb * mix(vec3(1.0), u_tintColor,   u_tintStrength   * (0.35 + 0.65 * luma));\n"
        + "    // vignette\n"
        + "    vec2 p = v_texCoords - 0.5;\n"
        + "    float vig = 1.0 - u_vignette * clamp(dot(p, p) * 3.2, 0.0, 1.0);\n"
        + "    c.rgb = c.rgb * vig;\n"
        + "    gl_FragColor = vec4(c.rgb, c.a) * v_color;\n"
        + "}\n";

    // Tweakable grade settings — public so you can tune live from PlayScreen
    public Color tintColor       = new Color(1.00f, 0.82f, 0.72f, 1f);
    public float tintStrength    = 0.45f;
    public Color shadowColor     = new Color(0.85f, 1.00f, 0.92f, 1f);
    public float shadowStrength  = 0.45f;
    public float saturation      = 0.92f;
    public float contrast        = 1.02f;
    public float brightness      = 1.00f;
    public float blackLift       = 0.00f;
    public float vignette        = 0.00f;
    public String activePresetName = "F7: Coral-mint split [DEFAULT]";

    /** 12 presets for F1..F12 live comparison. F3 = keeper (strong peach); F12 = off. */
    public static class Preset {
        public final String name;
        public final float tR, tG, tB, tStr;
        public final float sR, sG, sB, sStr;       // shadow tint
        public final float saturation, contrast, brightness;
        public final float blackLift, vignette;
        public Preset(String name,
                      float tR, float tG, float tB, float tStr,
                      float sR, float sG, float sB, float sStr,
                      float sat, float con, float bri,
                      float blk, float vig) {
            this.name = name;
            this.tR = tR; this.tG = tG; this.tB = tB; this.tStr = tStr;
            this.sR = sR; this.sG = sG; this.sB = sB; this.sStr = sStr;
            this.saturation = sat; this.contrast = con; this.brightness = bri;
            this.blackLift = blk; this.vignette = vig;
        }
    }

    public static final Preset[] PRESETS = new Preset[] {
        // F1: Cool complement — opposite direction from F3, teal/blue wash
        new Preset("F1: Cool teal wash",
            0.82f, 0.95f, 1.05f, 0.55f,   1f, 1f, 1f, 0.00f,
            0.82f, 1.02f, 1.00f,   0.00f, 0.00f),
        // F2: Teal-orange cinematic (cool shadows + warm highlights)
        new Preset("F2: Teal-orange split",
            1.00f, 0.86f, 0.68f, 0.45f,   0.82f, 0.95f, 1.05f, 0.55f,
            0.88f, 1.05f, 1.00f,   0.00f, 0.00f),
        // F3: KEEPER — strong peach wash
        new Preset("F3: Strong peach [SAVED]",
            1.00f, 0.84f, 0.68f, 0.65f,   1f, 1f, 1f, 0.00f,
            0.80f, 1.03f, 1.00f,   0.00f, 0.00f),
        // F4: Storybook paper — lifted blacks + soft peach (picture-book feel)
        new Preset("F4: Storybook paper",
            1.00f, 0.92f, 0.82f, 0.30f,   1f, 1f, 1f, 0.00f,
            0.88f, 0.95f, 1.00f,   0.18f, 0.00f),
        // F5: Pastel pop — low contrast, boosted saturation
        new Preset("F5: Pastel pop",
            1.00f, 0.96f, 0.90f, 0.18f,   1f, 1f, 1f, 0.00f,
            1.15f, 0.92f, 1.02f,   0.06f, 0.00f),
        // F6: F3 + vignette — focuses the room
        new Preset("F6: Peach + vignette",
            1.00f, 0.84f, 0.68f, 0.60f,   1f, 1f, 1f, 0.00f,
            0.82f, 1.03f, 1.00f,   0.00f, 0.38f),
        // F7: Coral-mint complementary split [DEFAULT]
        new Preset("F7: Coral-mint split [DEFAULT]",
            1.00f, 0.82f, 0.72f, 0.45f,   0.85f, 1.00f, 0.92f, 0.45f,
            0.92f, 1.02f, 1.00f,   0.00f, 0.00f),
        // F8: Moody warm — darker + heavy peach
        new Preset("F8: Moody warm",
            1.00f, 0.80f, 0.62f, 0.60f,   1f, 1f, 1f, 0.00f,
            0.75f, 1.06f, 0.88f,   0.00f, 0.25f),
        // F9: Airy bright — warm lift, brightened
        new Preset("F9: Airy bright",
            1.00f, 0.93f, 0.86f, 0.30f,   1f, 1f, 1f, 0.00f,
            0.95f, 0.98f, 1.10f,   0.10f, 0.00f),
        // F10: Golden hour — warm highlights, slightly dim shadows
        new Preset("F10: Golden hour",
            1.00f, 0.86f, 0.70f, 0.55f,   0.95f, 0.88f, 0.82f, 0.25f,
            0.85f, 1.08f, 1.02f,   0.00f, 0.18f),
        // F11: Cool cinematic — cool shadows, warm mids, mild
        new Preset("F11: Cool cinematic",
            1.00f, 0.90f, 0.78f, 0.40f,   0.85f, 0.95f, 1.05f, 0.40f,
            0.90f, 1.04f, 1.00f,   0.00f, 0.15f),
        // F12: OFF — passthrough for A/B compare
        new Preset("F12: Off (raw)",
            1f, 1f, 1f, 0.00f,            1f, 1f, 1f, 0.00f,
            1.00f, 1.00f, 1.00f,   0.00f, 0.00f),
    };

    public void applyPreset(int i) {
        if (i < 0 || i >= PRESETS.length) return;
        Preset p = PRESETS[i];
        tintColor.set(p.tR, p.tG, p.tB, 1f);
        tintStrength   = p.tStr;
        shadowColor.set(p.sR, p.sG, p.sB, 1f);
        shadowStrength = p.sStr;
        saturation     = p.saturation;
        contrast       = p.contrast;
        brightness     = p.brightness;
        blackLift      = p.blackLift;
        vignette       = p.vignette;
        activePresetName = p.name;
    }

    private final SpriteBatch batch;
    private final ShaderProgram shader;
    private FrameBuffer fbo;
    private int fboW = -1, fboH = -1;

    public CameraGrader() {
        ShaderProgram.pedantic = false;
        shader = new ShaderProgram(VERT, FRAG);
        if (!shader.isCompiled()) {
            throw new RuntimeException("CameraGrader shader failed:\n" + shader.getLog());
        }
        batch = new SpriteBatch();
        batch.setShader(shader);
    }

    /** Bind the world FBO. All subsequent draws land in it. Resizes if needed. */
    public void begin() {
        int w = Math.max(1, Gdx.graphics.getBackBufferWidth());
        int h = Math.max(1, Gdx.graphics.getBackBufferHeight());
        if (fbo == null || w != fboW || h != fboH) {
            if (fbo != null) fbo.dispose();
            fbo = new FrameBuffer(Pixmap.Format.RGBA8888, w, h, false);
            fbo.getColorBufferTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            fboW = w; fboH = h;
        }
        fbo.begin();
        Gdx.gl.glClearColor(0f, 0f, 0f, 0f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    /** Unbind — returns rendering to the default framebuffer. */
    public void end() {
        if (fbo != null) fbo.end();
    }

    /** Blit the FBO to screen, graded through the shader. */
    public void apply() {
        if (fbo == null) return;
        int w = Gdx.graphics.getBackBufferWidth();
        int h = Gdx.graphics.getBackBufferHeight();
        TextureRegion region = new TextureRegion(fbo.getColorBufferTexture());
        region.flip(false, true);

        batch.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, w, h));
        batch.begin();
        shader.setUniformf("u_tintColor", tintColor.r, tintColor.g, tintColor.b);
        shader.setUniformf("u_tintStrength", tintStrength);
        shader.setUniformf("u_shadowColor", shadowColor.r, shadowColor.g, shadowColor.b);
        shader.setUniformf("u_shadowStrength", shadowStrength);
        shader.setUniformf("u_saturation", saturation);
        shader.setUniformf("u_contrast", contrast);
        shader.setUniformf("u_brightness", brightness);
        shader.setUniformf("u_blackLift", blackLift);
        shader.setUniformf("u_vignette", vignette);
        batch.draw(region, 0, 0, w, h);
        batch.end();
    }

    public void dispose() {
        if (fbo != null) fbo.dispose();
        batch.dispose();
        shader.dispose();
    }
}
