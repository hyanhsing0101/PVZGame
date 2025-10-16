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

public class Sunflower extends Plant {
    private static final int SUN_COST = 50;
    private static final int MAX_HEALTH = 300;
    private static final float SUN_PRODUCTION_INTERVAL = 12f; // 12 seconds
    private static final float BLINK_START_TIME = 22f; // Start blinking 2 seconds before production

    private static final float RENDER_WIDTH = 80f;
    private static final float RENDER_HEIGHT = 80f;

    // Animation
    private Animation<TextureRegion> animation;
    private float animationTime;
    private Array<Texture> textures;

    // Sun production
    private float timeSinceLastSun;

    // Blink effect
    private float blinkTimer;

    public Sunflower(int row, int col, GridSystem gridSystem) {
        super(row, col, MAX_HEALTH, SUN_COST);

        this.attackCooldown = 0;
        this.timeSinceLastAttack = 0;
        this.animationTime = 0;
        this.textures = new Array<>();
        this.timeSinceLastSun = 0;
        this.blinkTimer = 0;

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

            // Load 18 frames from sunflower folder
            for (int i = 1; i <= 18; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/plants/sunflower/sunflower" + i + ".png"));
                textures.add(tex);
                frames.add(new TextureRegion(tex));
            }

            // Create animation with 0.1 second per frame
            animation = new Animation<>(0.1f, frames, Animation.PlayMode.LOOP);

            System.out.println("Sunflower animation loaded: 18 frames");
        } catch (Exception e) {
            System.err.println("Failed to load sunflower animation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update(float delta) {
        if (!alive) return;

        // Update animation
        animationTime += delta;

        // Update sun production timer
        timeSinceLastSun += delta;

        // Update blink timer
        if (timeSinceLastSun >= BLINK_START_TIME) {
            blinkTimer += delta;
        }

        if (timeSinceLastSun >= SUN_PRODUCTION_INTERVAL) {
            System.out.println("Sunflower ready to produce sun!");
        }
    }

    @Override
    protected void attack() {
        // Sunflower does not attack
    }

    @Override
    protected boolean canAttack() {
        return false;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (animation != null && alive) {
            TextureRegion currentFrame = animation.getKeyFrame(animationTime);

            // Apply blink effect when close to producing sun
            if (timeSinceLastSun >= BLINK_START_TIME) {
                // Blink every 0.2 seconds (5 times per second)
                float blinkCycle = blinkTimer % 0.4f;

                if (blinkCycle < 0.2f) {
                    // Bright white flash
                    batch.setColor(1.5f, 1.5f, 1.5f, 1f);
                } else {
                    // Normal color
                    batch.setColor(1f, 1f, 1f, 1f);
                }
            }

            batch.draw(currentFrame, x, y, RENDER_WIDTH, RENDER_HEIGHT);

            // Reset color
            batch.setColor(1f, 1f, 1f, 1f);
        }
    }

    @Override
    public void dispose() {
        // Dispose all textures
        for (Texture tex : textures) {
            tex.dispose();
        }
    }

    // Sun production methods
    public boolean shouldProduceSun() {
        return timeSinceLastSun >= SUN_PRODUCTION_INTERVAL;
    }

    public void resetSunProduction() {
        timeSinceLastSun = 0;
        blinkTimer = 0; // Reset blink timer too
        System.out.println("Sunflower sun production reset");
    }
}