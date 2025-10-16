package com.pvz.game.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public abstract class Plant extends GameObject {
    protected int row, col;
    protected int sunCost;
    protected float cooldown;
    protected float attackCooldown;
    protected float timeSinceLastAttack;

    public Plant(int row, int col, int maxHealth, int sunCost) {
        super(0, 0, maxHealth);
        this.row = row;
        this.col = col;
        this.sunCost = sunCost;
        this.timeSinceLastAttack = 0;
    }

    @Override
    public void update(float delta) {
        if (!alive) return;

        timeSinceLastAttack += delta;

        if (canAttack() && timeSinceLastAttack >= attackCooldown) {
            attack();
            timeSinceLastAttack = 0;
        }
    }

    protected abstract void attack();
    protected abstract boolean canAttack();

    @Override
    public void render(SpriteBatch batch) {
        if (texture != null && alive) {
            batch.draw(texture, x, y);
        }
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getSunCost() { return sunCost; }

    public void updateAttackCooldown(float delta) {
        timeSinceLastAttack += delta;
    }

    public boolean canAttackNow() {
        return timeSinceLastAttack >= attackCooldown;
    }

    public void resetAttackCooldown() {
        timeSinceLastAttack = 0;
    }

    public float getTimeSinceLastAttack() {
        return timeSinceLastAttack;
    }

    public float getAttackCooldown() {
        return attackCooldown;
    }
}