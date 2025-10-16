package com.pvz.game.entities.projectiles;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;

public class Pea extends Projectile {
    private static final float SPEED = 300f;
    private static final float WIDTH = 28f;
    private static final float HEIGHT = 28f;

    public Pea(float x, float y, int row, int damage) {
        super(x, y, row, SPEED, damage);

        this.width = WIDTH;
        this.height = HEIGHT;

        // Load texture
        try {
            texture = new Texture(Gdx.files.internal("images/projectiles/pea.png"));
        } catch (Exception e) {
            System.err.println("Failed to load pea texture: " + e.getMessage());
        }
    }
}