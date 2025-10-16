package com.pvz.game.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public abstract class Zombie extends GameObject {
    protected int row;
    protected float speed;
    protected int damage;
    protected ZombieState state;
    protected Plant targetPlant;
    protected float attackTimer;
    protected boolean isSlowed;
    protected float slowTimer;
    protected float normalSpeed;
    protected float slowedSpeed;

    public enum ZombieState {
        WALKING,
        EATING,
        DYING
    }

    public Rectangle getBounds() {
        // 默认碰撞盒大小，子类可以重写
        return new Rectangle(x, y, 80, 100);
    }

    public Zombie(int row, float x, int maxHealth, float speed, int damage) {
        super(x, 0, maxHealth);
        this.row = row;
        this.speed = speed;
        this.normalSpeed = speed;
        this.alive = true;
        this.damage = damage;
        this.state = ZombieState.WALKING;
        this.attackTimer = 0;
        this.isSlowed = false;
        this.slowTimer = 0;
    }

    @Override
    public void update(float delta) {
        if (!alive) return;

        // Update slow timer
        if (isSlowed) {
            slowTimer -= delta;
            if (slowTimer <= 0) {
                isSlowed = false;
                speed = normalSpeed;
                System.out.println("Zombie slow ended! Speed restored to: " + speed);
            }
        }

        if (state == ZombieState.WALKING) {
            x -= speed * delta;

            if (x <= 0) {
                onReachEnd();
            }
        } else if (state == ZombieState.EATING) {
            attackTimer += delta;
            if (attackTimer >= 1.0f) {
                eatPlant();
                attackTimer = 0;
            }
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (texture != null && alive) {
            batch.draw(texture, x, y);
        }
    }

    protected void eatPlant() {
        if (targetPlant != null && targetPlant.isAlive()) {
            targetPlant.takeDamage(damage);
        } else {
            targetPlant = null;
            state = ZombieState.WALKING;
        }
    }

    protected abstract void onReachEnd();

    public void setTargetPlant(Plant plant) {
        this.targetPlant = plant;
        this.state = ZombieState.EATING;
        this.attackTimer = 0;
    }

    public int getRow() { return row; }
    public ZombieState getState() { return state; }
    public float getSpeed() { return speed; }

    // 减速相关方法
    public void applySlow(float duration, float slowPercentage) {
        isSlowed = true;
        slowTimer = duration;
        slowedSpeed = normalSpeed * (1 - slowPercentage);
        speed = slowedSpeed;
        System.out.println("Zombie slowed! Speed: " + normalSpeed + " -> " + speed);
    }

    public boolean isSlowed() {
        return isSlowed;
    }

    // 在Zombie类中添加这个方法，供子类调用
    protected void applySlowTint(SpriteBatch batch) {
        if (isSlowed) {
            batch.setColor(0.5f, 0.5f, 1f, 1f); // Blue tint
        }
    }

    protected void resetColor(SpriteBatch batch) {
        if (isSlowed) {
            batch.setColor(1f, 1f, 1f, 1f);
        }
    }

}