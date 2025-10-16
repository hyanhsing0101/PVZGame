package com.pvz.game.entities.plants;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.pvz.game.Constants;
import com.pvz.game.GridSystem;
import com.pvz.game.entities.Plant;

public class Peashooter extends Plant {
    private static final int SUN_COST = 100;
    private static final int MAX_HEALTH = 300;
    private static final float ATTACK_COOLDOWN = 3.0f;
    private static final int DAMAGE = 20;

    private static final float RENDER_WIDTH = 80f;
    private static final float RENDER_HEIGHT = 80f;

    // Animation
    private Animation<TextureRegion> animation;
    private float animationTime;
    private Array<Texture> textures;

    public Peashooter(int row, int col, GridSystem gridSystem) {
        super(row, col, MAX_HEALTH, SUN_COST);

        this.attackCooldown = ATTACK_COOLDOWN;
        this.timeSinceLastAttack = 0;
        this.animationTime = 0;
        this.textures = new Array<>();

        // Load animation frames
        loadAnimation();

        // Calculate position based on grid
        float centerX = Constants.GRID_OFFSET_X + col * Constants.CELL_WIDTH + Constants.CELL_WIDTH / 2f;
        float centerY = Constants.GRID_OFFSET_Y + row * Constants.CELL_HEIGHT + Constants.CELL_HEIGHT / 2f;

        this.x = centerX - RENDER_WIDTH / 2f;
        this.y = centerY - RENDER_HEIGHT / 2f;
    }

    private void loadAnimation() {
        try {
            Array<TextureRegion> frames = new Array<>();

            // Load 13 frames from peashooter folder
            for (int i = 1; i <= 13; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/plants/peashooter/peashooter" + i + ".png"));
                textures.add(tex);
                frames.add(new TextureRegion(tex));
            }

            // Create animation with 0.1 second per frame
            animation = new Animation<>(0.1f, frames, Animation.PlayMode.LOOP);

            System.out.println("Peashooter animation loaded: 13 frames");
        } catch (Exception e) {
            System.err.println("Failed to load peashooter animation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update(float delta) {
        if (!alive) return;

        // Update animation
        animationTime += delta;

        // Call parent update (handles attack cooldown)
        super.update(delta);
    }

    @Override
    protected void attack() {
        // TODO: Shoot pea projectile
        System.out.println("Peashooter at (" + row + ", " + col + ") shoots a pea!");
    }

    @Override
    protected boolean canAttack() {
        // TODO: Check if there are zombies in this row
        // For now, always return false (will implement later)
        return false;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (animation != null && alive) {
            // Get current frame
            TextureRegion currentFrame = animation.getKeyFrame(animationTime);
            batch.draw(currentFrame, x, y, RENDER_WIDTH, RENDER_HEIGHT);
        }
    }

    @Override
    public void dispose() {
        // Dispose all textures
        for (Texture tex : textures) {
            tex.dispose();
        }
    }

    // Getter for damage (will be used when implementing projectiles)
    public int getDamage() {
        return DAMAGE;
    }
}