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

public class Spikeweed extends Plant {
    private static final int SUN_COST = 100;
    private static final int MAX_HEALTH = 300;
    private static final int DAMAGE = 20;
    private static final float DAMAGE_INTERVAL = 1.0f; // Damage every 1 second

    private static final float RENDER_WIDTH = 80f;
    private static final float RENDER_HEIGHT = 80f;

    // Animation
    private Animation<TextureRegion> animation;
    private float animationTime;
    private Array<Texture> textures;

    private float damageTimer;

    public Spikeweed(int row, int col, GridSystem gridSystem) {
        super(row, col, MAX_HEALTH, SUN_COST);

        this.attackCooldown = DAMAGE_INTERVAL;
        this.timeSinceLastAttack = 0;
        this.animationTime = 0;
        this.damageTimer = 0;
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

            // Load 19 frames from spikeweed folder
            for (int i = 1; i <= 19; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/plants/spikeweed/spikeweed" + i + ".png"));
                textures.add(tex);
                frames.add(new TextureRegion(tex));
            }

            // Create animation with 0.1 second per frame
            animation = new Animation<>(0.1f, frames, Animation.PlayMode.LOOP);

            System.out.println("Spikeweed animation loaded: 19 frames");
        } catch (Exception e) {
            System.err.println("Failed to load spikeweed animation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update(float delta) {
        if (!alive) return;

        // Update animation
        animationTime += delta;

        // Damage timing is handled by CombatSystem via shouldDealDamage()
    }

    @Override
    protected void attack() {
        // Spikeweed doesn't shoot, it damages on contact
    }

    @Override
    protected boolean canAttack() {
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

    // Check if it's time to deal damage (called by CombatSystem)
    public boolean shouldDealDamage(float delta) {
        damageTimer += delta;
        if (damageTimer >= DAMAGE_INTERVAL) {
            damageTimer = 0;
            return true;
        }
        return false;
    }

    // Getter for damage
    public int getDamage() {
        return DAMAGE;
    }
}