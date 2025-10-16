package com.pvz.game.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.pvz.game.Constants;

public class Lawnmower {
    private float x;
    private float y;
    private int row;
    private boolean active;      // 是否还在等待触发
    private boolean triggered;   // 是否已被触发
    private boolean finished;    // 是否已完成使命（飞出屏幕）

    private static final float IDLE_X = 220f;  // 待机位置X
    private static final float SPEED = 400f;  // 冲刺速度
    private static final float WIDTH = 60f;
    private static final float HEIGHT = 60f;

    private Texture texture;

    public Lawnmower(int row) {
        this.row = row;
        this.x = IDLE_X;
        this.y = Constants.GRID_OFFSET_Y + row * Constants.CELL_HEIGHT + Constants.CELL_HEIGHT / 2f - HEIGHT / 2f;
        this.active = true;
        this.triggered = false;
        this.finished = false;

        // 加载小推车图片
        try {
            texture = new Texture(Gdx.files.internal("images/lawnmower.png"));
            System.out.println("Lawnmower texture loaded");
        } catch (Exception e) {
            System.err.println("Failed to load lawnmower texture: " + e.getMessage());
        }
    }

    public void update(float delta) {
        if (triggered && !finished) {
            // 向右冲刺
            x += SPEED * delta;

            // 飞出屏幕右侧，标记为完成
            if (x > Constants.SCREEN_WIDTH + 100) {
                finished = true;
            }
        }
    }

    public void render(SpriteBatch batch) {
        if (!finished && texture != null) {
            batch.draw(texture, x, y, WIDTH, HEIGHT);
        }
    }

    // 触发小推车
    public void trigger() {
        if (active && !triggered) {
            triggered = true;
            active = false;
            System.out.println("Lawnmower triggered at row " + row + "!");
        }
    }

    // 检测是否与僵尸碰撞（僵尸碰到待机的小推车）
    public boolean checkCollision(Rectangle zombieBounds) {
        if (active && !triggered) {
            Rectangle mowerBounds = new Rectangle(x, y, WIDTH, HEIGHT);
            return mowerBounds.overlaps(zombieBounds);
        }
        return false;
    }

    // 检测小推车是否碰到僵尸（冲刺中）
    public boolean isHittingZombie(Rectangle zombieBounds) {
        if (triggered && !finished) {
            Rectangle mowerBounds = new Rectangle(x, y, WIDTH, HEIGHT);
            return mowerBounds.overlaps(zombieBounds);
        }
        return false;
    }

    public int getRow() {
        return row;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isTriggered() {
        return triggered;
    }

    public boolean isFinished() {
        return finished;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    public void dispose() {
        if (texture != null) {
            texture.dispose();
        }
    }
}