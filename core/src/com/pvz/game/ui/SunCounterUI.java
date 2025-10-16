package com.pvz.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class SunCounterUI {
    private Texture backgroundTexture;
    private float x;  // UI位置X
    private float y;  // UI位置Y
    private float width;   // UI宽度
    private float height;  // UI高度
    private float textOffsetX;  // 文字相对UI的X偏移
    private float textOffsetY;  // 文字相对UI的Y偏移

    public SunCounterUI() {
        // 默认位置在左上角
        this.x = 10f;
        this.y = 580f;  // 假设屏幕高度640，往下60像素
        this.width = 150f;
        this.height = 50f;

        // 文字偏移（可以调整让数字显示在合适位置）
        this.textOffsetX = 50f;
        this.textOffsetY = 30f;

        // 加载阳光UI背景
        try {
            backgroundTexture = new Texture(Gdx.files.internal("images/sunsum.png"));
            System.out.println("Sun counter UI texture loaded");
        } catch (Exception e) {
            System.err.println("Failed to load sunsum.png: " + e.getMessage());
        }
    }

    public void render(SpriteBatch batch, BitmapFont font, int sunCount) {
        // 渲染背景UI
        if (backgroundTexture != null) {
            batch.draw(backgroundTexture, x, y, width, height);
        }

        // 渲染白色数字
        font.getData().setScale(2f);  // 字体稍微大一点
        font.setColor(0,0,0,1);  // 黑色
        font.draw(batch, String.valueOf(sunCount), x + textOffsetX, y + textOffsetY);
        font.getData().setScale(1f);  // 恢复原始大小
    }

    // === 以下是调整位置和大小的方法 ===

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void setSize(float width, float height) {
        this.width = width;
        this.height = height;
    }

    public void setTextOffset(float offsetX, float offsetY) {
        this.textOffsetX = offsetX;
        this.textOffsetY = offsetY;
    }

    public void dispose() {
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }
    }
}