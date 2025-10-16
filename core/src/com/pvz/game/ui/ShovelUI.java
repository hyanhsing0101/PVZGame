package com.pvz.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class ShovelUI {
    private Texture holderTexture;
    private Texture shovelTexture;
    private Rectangle bounds;
    private boolean isSelected;

    private float x, y;
    private float width = 70;
    private float height = 70;

    public ShovelUI() {
        holderTexture = new Texture(Gdx.files.internal("images/shovelholder.png"));
        shovelTexture = new Texture(Gdx.files.internal("images/shovel.png"));

        // 左下角位置
        x = 20;
        y = 20;

        bounds = new Rectangle(x, y, width, height);
        isSelected = false;
    }

    public void render(SpriteBatch batch) {
        // 绘制底座
        batch.draw(holderTexture, x, y, width, height);

        // 只有未选中时才绘制铲子（选中时铲子跟随鼠标）
        if (!isSelected) {
            batch.draw(shovelTexture, x + 10, y + 10, width - 20, height - 20);
        }
    }

    public boolean handleClick(float mouseX, float mouseY) {
        if (bounds.contains(mouseX, mouseY)) {
            isSelected = !isSelected;
            return true;
        }
        return false;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void deselect() {
        isSelected = false;
    }

    public void dispose() {
        holderTexture.dispose();
        shovelTexture.dispose();
    }
}