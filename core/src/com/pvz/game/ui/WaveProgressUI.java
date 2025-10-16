package com.pvz.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class WaveProgressUI {
    private Texture emptyTexture;
    private Texture fullTexture;
    private Texture indicatorTexture;

    private float x, y;
    private float width, height;
    private float progress; // 0.0 到 1.0

    public WaveProgressUI() {
        emptyTexture = new Texture(Gdx.files.internal("images/ui/FlagMeterEmpty.png"));
        fullTexture = new Texture(Gdx.files.internal("images/ui/FlagMeterFull.png"));
        indicatorTexture = new Texture(Gdx.files.internal("images/ui/FlagMeterParts1.png"));

        // 测试位置：屏幕正中间
        width = 200;
        height = 20;
        x = 900;
        y = 10;

        progress = 0;
    }

    public void render(SpriteBatch batch) {
        // 计算已填充的宽度
        float filledWidth = width * progress;

        // 1. 绘制已填充部分（full）
        if (progress > 0) {
            batch.draw(fullTexture, x, y, filledWidth, height,
                    0, 0, (int)(fullTexture.getWidth() * progress), fullTexture.getHeight(),
                    false, false);
        }

        // 2. 绘制未填充部分（empty）
        if (progress < 1.0f) {
            batch.draw(emptyTexture, x + filledWidth, y, width - filledWidth, height,
                    (int)(emptyTexture.getWidth() * progress), 0,
                    emptyTexture.getWidth(), emptyTexture.getHeight(),
                    false, false);
        }

        // 3. 绘制指示器
        float indicatorX = x + filledWidth - 10;
        batch.draw(indicatorTexture, indicatorX, y - 5, 20, height + 10);
    }

    public void setProgress(float progress) {
        this.progress = Math.max(0, Math.min(1, progress));
    }

    public void dispose() {
        emptyTexture.dispose();
        fullTexture.dispose();
        indicatorTexture.dispose();
    }
}