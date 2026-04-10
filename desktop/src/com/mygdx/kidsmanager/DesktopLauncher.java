package com.mygdx.kidsmanager;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import org.lwjgl.glfw.GLFW;

// Please note that on macOS your application needs to be started with the -XstartOnFirstThread JVM argument
public class DesktopLauncher {
	public static void main (String[] arg) {
		Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
		config.setForegroundFPS(60);
		config.setTitle("Billionaires Kids Manager");
		config.useVsync(true);
		// Windowed borderless: undecorated window sized to full display
		config.setDecorated(false);
		config.setWindowedMode(
			Lwjgl3ApplicationConfiguration.getDisplayMode().width,
			Lwjgl3ApplicationConfiguration.getDisplayMode().height
		);
		config.setWindowPosition(0, 0);
		// Always on top so the game stays visible when clicking other windows
		GLFW.glfwWindowHint(GLFW.GLFW_FLOATING, GLFW.GLFW_TRUE);
		new Lwjgl3Application(new KidsManagerGame(), config);
	}
}
