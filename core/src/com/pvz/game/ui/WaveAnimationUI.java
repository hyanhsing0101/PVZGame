package com.pvz.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class WaveAnimationUI {
    private Texture start1Texture;
    private Texture start2Texture;
    private Texture start3Texture;
    private Texture finTexture;

    private boolean isPlaying;
    private boolean isFirstWave;
    private float timer;
    private int currentFrame;

    public WaveAnimationUI() {
        start1Texture = new Texture(Gdx.files.internal("images/ui/start1.png"));
        start2Texture = new Texture(Gdx.files.internal("images/ui/start2.png"));
        start3Texture = new Texture(Gdx.files.internal("images/ui/start3.png"));
        finTexture = new Texture(Gdx.files.internal("images/ui/fin.png"));

        isPlaying = false;
        isFirstWave = true;
        timer = 0;
        currentFrame = 0;
    }

    public void playFirstWave() {
        isPlaying = true;
        isFirstWave = true;
        timer = 0;
        currentFrame = 0;
    }

    public void playFinalWave() {
        isPlaying = true;
        isFirstWave = false;
        timer = 0;
        currentFrame = 0;
    }

    public void update(float delta) {
        if (!isPlaying) return;

        timer += delta;

        if (isFirstWave) {
            // 第一波：3张图，每张1秒
            if (timer >= 3.0f) {
                isPlaying = false;
            } else if (timer >= 2.0f) {
                currentFrame = 2;
            } else if (timer >= 1.0f) {
                currentFrame = 1;
            } else {
                currentFrame = 0;
            }
        } else {
            // 最后一波：1张图，1秒
            if (timer >= 1.0f) {
                isPlaying = false;
            }
        }
    }

    public void render(SpriteBatch batch) {
        if (!isPlaying) return;

        // 居中显示
        float x = 400;
        float y = 300;
        float width = 338;
        float height = 140;

        if (isFirstWave) {
            switch (currentFrame) {
                case 0:
                    batch.draw(start1Texture, x, y, width, height);
                    break;
                case 1:
                    batch.draw(start2Texture, x, y, width, height);
                    break;
                case 2:
                    batch.draw(start3Texture, x, y, width, height);
                    break;
            }
        } else {
            batch.draw(finTexture, x, y, width, height);
        }
    }

    public boolean isPlaying() {
        return isPlaying;
    }

    public void dispose() {
        start1Texture.dispose();
        start2Texture.dispose();
        start3Texture.dispose();
        finTexture.dispose();
    }
}