package com.pvz.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;

public class MusicManager {
    private static MusicManager instance;

    private Music startMusic;
    private Music selectMusic;
    private Music gameMusic;

    private Music currentMusic;

    private MusicManager() {
        try {
            startMusic = Gdx.audio.newMusic(Gdx.files.internal("sounds/start.mp3"));
            startMusic.setLooping(true);
            System.out.println("Loaded start.mp3");
        } catch (Exception e) {
            System.err.println("Failed to load start.mp3: " + e.getMessage());
        }

        try {
            selectMusic = Gdx.audio.newMusic(Gdx.files.internal("sounds/select.mp3"));
            selectMusic.setLooping(true);
            System.out.println("Loaded select.mp3");
        } catch (Exception e) {
            System.err.println("Failed to load select.mp3: " + e.getMessage());
        }

        try {
            gameMusic = Gdx.audio.newMusic(Gdx.files.internal("sounds/game.mp3"));
            gameMusic.setLooping(true);
            System.out.println("Loaded game.mp3");
        } catch (Exception e) {
            System.err.println("Failed to load game.mp3: " + e.getMessage());
        }
    }

    public static MusicManager getInstance() {
        if (instance == null) {
            instance = new MusicManager();
        }
        return instance;
    }

    public void playStartMusic() {
        switchMusic(startMusic);
    }

    public void playSelectMusic() {
        switchMusic(selectMusic);
    }

    public void playGameMusic() {
        switchMusic(gameMusic);
    }

    private void switchMusic(Music newMusic) {
        if (currentMusic == newMusic && currentMusic != null && currentMusic.isPlaying()) {
            return; // 已经在播放这首音乐
        }

        stopAll();

        if (newMusic != null) {
            currentMusic = newMusic;
            currentMusic.play();
            System.out.println("Now playing: " + getMusicName(currentMusic));
        }
    }

    public void pauseMusic() {
        if (currentMusic != null && currentMusic.isPlaying()) {
            currentMusic.pause();
            System.out.println("Music paused");
        }
    }

    public void resumeMusic() {
        if (currentMusic != null && !currentMusic.isPlaying()) {
            currentMusic.play();
            System.out.println("Music resumed");
        }
    }

    public void stopAll() {
        if (startMusic != null) startMusic.stop();
        if (selectMusic != null) selectMusic.stop();
        if (gameMusic != null) gameMusic.stop();
        currentMusic = null;
    }

    private String getMusicName(Music music) {
        if (music == startMusic) return "start.mp3";
        if (music == selectMusic) return "select.mp3";
        if (music == gameMusic) return "game.mp3";
        return "unknown";
    }

    public void dispose() {
        if (startMusic != null) startMusic.dispose();
        if (selectMusic != null) selectMusic.dispose();
        if (gameMusic != null) gameMusic.dispose();
    }
}