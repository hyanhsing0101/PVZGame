package com.pvz.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Rectangle;
import com.pvz.game.Constants;

public class VictoryUI {
    private Texture victoryTexture;
    private ShapeRenderer shapeRenderer;
    private boolean visible;
    private float animationTime;
    private static final float ANIMATION_DURATION = 1.0f;

    // 两个按钮
    private Rectangle nextLevelButton;
    private Rectangle backToMenuButton;

    public VictoryUI() {
        this.visible = false;
        this.animationTime = 0;
        this.shapeRenderer = new ShapeRenderer();

        // 创建按钮（屏幕中央下方）
        float buttonWidth = 200f;
        float buttonHeight = 60f;
        float centerX = Constants.SCREEN_WIDTH / 2f;
        float buttonY = 200f;

        nextLevelButton = new Rectangle(centerX - buttonWidth - 20, buttonY, buttonWidth, buttonHeight);
        backToMenuButton = new Rectangle(centerX + 20, buttonY, buttonWidth, buttonHeight);

        // 加载胜利图片
        try {
            victoryTexture = new Texture(Gdx.files.internal("images/victory.png"));
            System.out.println("Victory texture loaded");
        } catch (Exception e) {
            System.err.println("Failed to load victory texture: " + e.getMessage());
        }
    }

    public void show() {
        visible = true;
        animationTime = 0;
    }

    public void hide() {
        visible = false;
    }

    public boolean isVisible() {
        return visible;
    }

    public void update(float delta) {
        if (visible && animationTime < ANIMATION_DURATION) {
            animationTime += delta;
            if (animationTime > ANIMATION_DURATION) {
                animationTime = ANIMATION_DURATION;
            }
        }
    }

    public void render(SpriteBatch batch, BitmapFont font) {
        if (!visible) return;

        // 先结束batch，渲染背景遮罩
        batch.end();

        // 渲染亮色背景遮罩
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1f, 1f, 1f, 0.3f);
        shapeRenderer.rect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        shapeRenderer.end();

        // 重新开始batch渲染图片
        batch.begin();

        if (victoryTexture != null) {
            float progress = Math.min(animationTime / ANIMATION_DURATION, 1.0f);
            float scale = progress < 1.0f ? progress * progress * (2.70158f * progress - 1.70158f) + 1.0f : 1.0f;

            float imgWidth = 400f * scale;
            float imgHeight = 300f * scale;
            float imgX = (Constants.SCREEN_WIDTH - imgWidth) / 2f;
            float imgY = (Constants.SCREEN_HEIGHT - imgHeight) / 2f;

            batch.draw(victoryTexture, imgX, imgY, imgWidth, imgHeight);
        }

        batch.end();

        // 渲染按钮（动画完成后才显示）
        if (animationTime >= ANIMATION_DURATION) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

            // 下一关按钮（绿色）
            shapeRenderer.setColor(0.2f, 0.8f, 0.2f, 0.9f);
            shapeRenderer.rect(nextLevelButton.x, nextLevelButton.y, nextLevelButton.width, nextLevelButton.height);

            // 返回菜单按钮（蓝色）
            shapeRenderer.setColor(0.2f, 0.5f, 0.9f, 0.9f);
            shapeRenderer.rect(backToMenuButton.x, backToMenuButton.y, backToMenuButton.width, backToMenuButton.height);

            shapeRenderer.end();

            // 渲染按钮文字
            batch.begin();
            font.getData().setScale(1.2f);
            font.setColor(1f, 1f, 1f, 1f);
            font.draw(batch, "Next Level", nextLevelButton.x + 45, nextLevelButton.y + 38);
            font.draw(batch, "Select Level", backToMenuButton.x + 35, backToMenuButton.y + 38);
            font.getData().setScale(1f);
        } else {
            batch.begin();
        }
    }

    // 检测按钮点击，返回：0=无点击, 1=下一关, 2=返回菜单
    public int handleClick(int mouseX, int mouseY) {
        if (!visible || animationTime < ANIMATION_DURATION) {
            return 0;
        }

        if (nextLevelButton.contains(mouseX, mouseY)) {
            return 1;  // 下一关
        } else if (backToMenuButton.contains(mouseX, mouseY)) {
            return 2;  // 返回菜单
        }
        return 0;
    }

    public void dispose() {
        try {
            if (victoryTexture != null) {
                victoryTexture.dispose();
                victoryTexture = null;
            }
        } catch (Exception e) {
            System.err.println("Error disposing victoryTexture: " + e.getMessage());
        }

        try {
            if (shapeRenderer != null) {
                shapeRenderer.dispose();
                shapeRenderer = null;
            }
        } catch (Exception e) {
            System.err.println("Error disposing VictoryUI shapeRenderer: " + e.getMessage());
        }
    }
}