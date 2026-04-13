package com.mygdx.kidsmanager;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.mygdx.kidsmanager.Screen.MainMenuScreen;


public class KidsManagerGame extends Game {
    @Override
    public void create() {
        com.badlogic.gdx.Preferences prefs = Gdx.app.getPreferences("KidsManagerSave");
        String res = prefs.getString("settings.resolution", "FULLSCREEN");
        applyResolution(res);
        this.setScreen(new MainMenuScreen(this));
    }

    public static void applyResolution(String res) {
        com.badlogic.gdx.Preferences prefs = Gdx.app.getPreferences("KidsManagerSave");
        int monitorIdx = prefs.getInteger("settings.monitor", 0);
        Graphics.Monitor[] monitors = Gdx.graphics.getMonitors();
        Graphics.Monitor monitor = monitorIdx < monitors.length ? monitors[monitorIdx] : monitors[0];

        if ("FULLSCREEN".equals(res)) {
            setWindowDecorated(false);
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode(monitor));
        } else {
            String[] parts = res.split("x");
            int w = Integer.parseInt(parts[0]);
            int h = Integer.parseInt(parts[1]);
            Graphics.DisplayMode mode = Gdx.graphics.getDisplayMode(monitor);
            // Scale down to fit within the monitor — handles portrait monitors where
            // the preset width would exceed the monitor's narrower horizontal dimension.
            if (w > mode.width || h > mode.height) {
                float scale = Math.min((float) mode.width / w, (float) mode.height / h);
                w = Math.max(1, Math.round(w * scale));
                h = Math.max(1, Math.round(h * scale));
            }
            setWindowDecorated(true);
            Gdx.graphics.setWindowedMode(w, h);
            moveWindowToMonitor(monitor, w, h);
        }
    }

    /** Positions the window on the given monitor (centered). Uses reflection to avoid
     *  importing LWJGL3 classes in the core module. No-ops silently on other backends. */
    private static void moveWindowToMonitor(Graphics.Monitor monitor, int w, int h) {
        try {
            Object win = Gdx.graphics.getClass().getMethod("getWindow").invoke(Gdx.graphics);
            Graphics.DisplayMode mode = Gdx.graphics.getDisplayMode(monitor);
            int x = monitor.virtualX + (mode.width - w) / 2;
            int y = monitor.virtualY + (mode.height - h) / 2;
            win.getClass().getMethod("setPosition", int.class, int.class).invoke(win, x, y);
        } catch (Exception ignored) {}
    }

    /** Enables or disables the OS window title bar / decorations via GLFW reflection.
     *  No-ops silently on non-LWJGL3 backends (e.g. Android). */
    private static void setWindowDecorated(boolean decorated) {
        try {
            Object win = Gdx.graphics.getClass().getMethod("getWindow").invoke(Gdx.graphics);
            long handle = (Long) win.getClass().getMethod("getWindowHandle").invoke(win);
            Class<?> glfw = Class.forName("org.lwjgl.glfw.GLFW");
            int GLFW_DECORATED = 0x00020005;
            glfw.getMethod("glfwSetWindowAttrib", long.class, int.class, int.class)
                .invoke(null, handle, GLFW_DECORATED, decorated ? 1 : 0);
        } catch (Exception ignored) {}
    }
}