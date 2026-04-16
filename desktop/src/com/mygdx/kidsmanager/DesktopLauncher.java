package com.mygdx.kidsmanager;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import org.lwjgl.glfw.GLFW;

import java.io.FileOutputStream;
import java.io.PrintStream;

// Please note that on macOS your application needs to be started with the -XstartOnFirstThread JVM argument
public class DesktopLauncher {
	public static void main (String[] arg) {
		// Redirect stdout + stderr to docs/last_run.log (also keep console output)
		try {
			FileOutputStream fos = new FileOutputStream("docs/last_run.log", false);
			PrintStream filePrint = new PrintStream(fos, true);
			PrintStream originalOut = System.out;
			PrintStream originalErr = System.err;
			// Tee: write to both file and console
			System.setOut(new PrintStream(originalOut) {
				@Override public void println(String s) { originalOut.println(s); filePrint.println(s); }
				@Override public void print(String s)   { originalOut.print(s);   filePrint.print(s);   }
			});
			System.setErr(new PrintStream(originalErr) {
				@Override public void println(String s) { originalErr.println(s); filePrint.println(s); }
				@Override public void print(String s)   { originalErr.print(s);   filePrint.print(s);   }
			});
		} catch (Exception e) {
			System.err.println("Could not create docs/last_run.log: " + e.getMessage());
		}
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
		// Note: GLFW_FLOATING (always-on-top) breaks Discord screen share — removed
		new Lwjgl3Application(new KidsManagerGame(), config);
	}
}
