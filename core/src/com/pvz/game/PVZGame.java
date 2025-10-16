package com.pvz.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.pvz.game.screens.LevelSelectScreen;  // 添加这个导入
import com.pvz.game.screens.MenuScreen;

public class PVZGame extends Game {
	public SpriteBatch batch;
	public BitmapFont font;

	@Override
	public void create() {
		batch = new SpriteBatch();
		font = new BitmapFont();

		// 初始化音乐管理器并播放开始音乐
		MusicManager.getInstance().playStartMusic();

		this.setScreen(new MenuScreen(this));  // 改成这样
	}

	@Override
	public void render() {
		super.render();
	}

	/*
	@Override
	public void dispose() {
		batch.dispose();
		font.dispose();
		// 清理僵尸静态资源（只在游戏完全退出时）
		try {
			com.pvz.game.entities.zombies.Normalzombie.disposeShared();
			com.pvz.game.entities.zombies.Coneheadzombie.disposeShared();
			com.pvz.game.entities.zombies.Bucketheadzombie.disposeShared();
			com.pvz.game.entities.zombies.Footballzombie.disposeShared();
			com.pvz.game.entities.zombies.Screendoorzombie.disposeShared();
			com.pvz.game.entities.zombies.Flagzombie.disposeShared();
		} catch (Exception e) {
			System.err.println("Error disposing zombie resources: " + e.getMessage());
		}
	}*/

	@Override
	public void dispose() {
		batch.dispose();
		font.dispose();
		MusicManager.getInstance().dispose();
	}
}