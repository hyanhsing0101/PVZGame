package com.pvz.game;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public class DesktopLauncher {
	public static void main(String[] arg) {
		Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
		config.setForegroundFPS(60);
		config.setTitle("PVZGame");

		// Set window size
		config.setWindowedMode(1138, 640);

		config.setTitle("PVZ Game");

		new Lwjgl3Application(new PVZGame(), config);
	}
}