package com.pvz.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

public class PauseMenu {
    private Texture buttonTexture;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;

    private Rectangle pauseButtonBounds;
    private Rectangle resumeButtonBounds;
    private Rectangle menuButtonBounds;

    private boolean isPaused;

    public PauseMenu() {
        buttonTexture = new Texture(Gdx.files.internal("images/ui/button.png"));
        font = new BitmapFont();
        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);

        shapeRenderer = new ShapeRenderer();

        // 右上角暂停按钮（小）
        pauseButtonBounds = new Rectangle(1050, 580, 80, 50);

        // 暂停菜单按钮（大）
        resumeButtonBounds = new Rectangle(450, 400, 240, 80);
        menuButtonBounds = new Rectangle(450, 280, 240, 80);

        isPaused = false;
    }

    public void render(SpriteBatch batch) {
        if (!isPaused) {
            // 绘制右上角的暂停按钮
            batch.draw(buttonTexture, pauseButtonBounds.x, pauseButtonBounds.y,
                    pauseButtonBounds.width, pauseButtonBounds.height);
            font.draw(batch, "PAUSE", pauseButtonBounds.x + 15, pauseButtonBounds.y + 32);
        } else {
            // 绘制半透明遮罩
            batch.end();
            Gdx.gl.glEnable(Gdx.gl.GL_BLEND);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0, 0, 0, 0.7f);
            shapeRenderer.rect(0, 0, 1138, 640);
            shapeRenderer.end();
            batch.begin();

            // 绘制"继续游戏"按钮
            batch.draw(buttonTexture, resumeButtonBounds.x, resumeButtonBounds.y,
                    resumeButtonBounds.width, resumeButtonBounds.height);
            font.draw(batch, "CONTINUE", resumeButtonBounds.x + 60, resumeButtonBounds.y + 50);

            // 绘制"返回主菜单"按钮
            batch.draw(buttonTexture, menuButtonBounds.x, menuButtonBounds.y,
                    menuButtonBounds.width, menuButtonBounds.height);
            font.draw(batch, "MENU", menuButtonBounds.x + 40, menuButtonBounds.y + 50);
        }
    }

    public boolean handleClick(float mouseX, float mouseY) {
        if (!isPaused) {
            if (pauseButtonBounds.contains(mouseX, mouseY)) {
                isPaused = true;
                return true;
            }
        } else {
            if (resumeButtonBounds.contains(mouseX, mouseY)) {
                isPaused = false;
                return true;
            }
            if (menuButtonBounds.contains(mouseX, mouseY)) {
                return true; // GameScreen会处理返回主菜单
            }
        }
        return false;
    }

    public boolean clickedReturnToMenu(float mouseX, float mouseY) {
        return isPaused && menuButtonBounds.contains(mouseX, mouseY);
    }

    public boolean isPaused() {
        return isPaused;
    }

    public void setPaused(boolean paused) {
        isPaused = paused;
    }

    public void dispose() {
        buttonTexture.dispose();
        font.dispose();
        shapeRenderer.dispose();
    }
}