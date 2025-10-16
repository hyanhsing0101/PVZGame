package com.pvz.game.entities.projectiles;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public abstract class Projectile {
    protected float x, y;
    protected float speed;
    protected int damage;
    protected int row;
    protected boolean active;
    protected Texture texture;

    protected float width, height;

    public Projectile(float x, float y, int row, float speed, int damage) {
        this.x = x;
        this.y = y;
        this.row = row;
        this.speed = speed;
        this.damage = damage;
        this.active = true;
    }

    public void update(float delta) {
        if (!active) return;

        // Move right
        x += speed * delta;

        // Check if off screen
        if (x > 1200) {
            active = false;
        }
    }

    public void render(SpriteBatch batch) {
        if (texture != null && active) {
            batch.draw(texture, x, y, width, height);
        }
    }

    public void dispose() {
        if (texture != null) {
            texture.dispose();
        }
    }

    // Collision detection
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        active = false;
    }

    // Getters
    public float getX() { return x; }
    public float getY() { return y; }
    public int getRow() { return row; }
    public int getDamage() { return damage; }
}