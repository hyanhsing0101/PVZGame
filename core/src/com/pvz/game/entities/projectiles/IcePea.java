package com.pvz.game.entities.projectiles;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;

public class IcePea extends Projectile {
    private static final float SPEED = 300f;
    private static final float WIDTH = 28f;
    private static final float HEIGHT = 28f;
    private static final float SLOW_DURATION = 3f;
    private static final float SLOW_PERCENTAGE = 0.5f;

    public IcePea(float x, float y, int row, int damage) {
        super(x, y, row, SPEED, damage);

        this.width = WIDTH;
        this.height = HEIGHT;

        // Load texture
        try {
            texture = new Texture(Gdx.files.internal("images/projectiles/peawithsnow.png"));
        } catch (Exception e) {
            System.err.println("Failed to load ice pea texture: " + e.getMessage());
        }
    }

    public float getSlowDuration() {
        return SLOW_DURATION;
    }

    public float getSlowPercentage() {
        return SLOW_PERCENTAGE;
    }
}