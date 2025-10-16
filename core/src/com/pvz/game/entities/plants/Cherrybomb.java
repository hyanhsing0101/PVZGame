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

public class Cherrybomb extends Plant {
    private static final int SUN_COST = 150;
    private static final int MAX_HEALTH = 300;
    private static final int DAMAGE = 1800;
    private static final int EXPLOSION_RADIUS = 1; // 1 cell radius

    private static final float RENDER_WIDTH = 80f;
    private static final float RENDER_HEIGHT = 80f;
    private static final int EXPLOSION_DAMAGE = 1800;

    // Animation
    private Animation<TextureRegion> cherryAnimation;
    private float animationTime;
    private Array<Texture> textures;

    // Explosion effect
    private Texture explosionTexture;
    private float explosionTimer;
    private static final float EXPLOSION_DURATION = 0.2f; // 0.5 seconds
    private static final float EXPLOSION_MAX_SCALE = 3.0f; // Scale up to 3x
    private boolean hasExploded = false;

    // State machine
    private enum State {
        CHERRY_ANIMATING,
        EXPLODING,
        DEAD
    }
    private State state;

    public Cherrybomb(int row, int col, GridSystem gridSystem) {
        super(row, col, MAX_HEALTH, SUN_COST);

        this.attackCooldown = 0;
        this.timeSinceLastAttack = 0;
        this.animationTime = 0;
        this.explosionTimer = 0;
        this.textures = new Array<>();
        this.state = State.CHERRY_ANIMATING;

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

            // Load 7 frames for cherry animation
            for (int i = 1; i <= 7; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/plants/cherrybomb/cherrybomb" + i + ".png"));
                textures.add(tex);
                frames.add(new TextureRegion(tex));
            }

            // Create animation (play once)
            cherryAnimation = new Animation<>(0.1f, frames, Animation.PlayMode.NORMAL);

            // Load explosion texture
            explosionTexture = new Texture(Gdx.files.internal("images/plants/cherrybomb/explosion.png"));

            System.out.println("Cherrybomb animation loaded: 7 frames + explosion");
        } catch (Exception e) {
            System.err.println("Failed to load cherrybomb animation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update(float delta) {
        if (!alive) return;

        switch (state) {
            case CHERRY_ANIMATING:
                animationTime += delta;
                // Check if cherry animation finished
                if (cherryAnimation.isAnimationFinished(animationTime)) {
                    state = State.EXPLODING;
                    explosionTimer = 0;
                    explode();
                }
                break;

            case EXPLODING:
                explosionTimer += delta;
                if (explosionTimer >= EXPLOSION_DURATION) {
                    state = State.DEAD;
                    alive = false;
                }
                break;

            case DEAD:
                // Do nothing
                break;
        }
    }

    private void explode() {
        System.out.println("Cherrybomb at (" + row + ", " + col + ") explodes!");
        // TODO: Deal damage to zombies in radius
        // Will implement when we have zombie system
    }

    @Override
    protected void attack() {
        // Cherrybomb doesn't attack, it explodes
    }

    @Override
    protected boolean canAttack() {
        return false;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!alive && state == State.DEAD) return;

        switch (state) {
            case CHERRY_ANIMATING:
                if (cherryAnimation != null) {
                    TextureRegion currentFrame = cherryAnimation.getKeyFrame(animationTime);
                    batch.draw(currentFrame, x, y, RENDER_WIDTH, RENDER_HEIGHT);
                }
                break;

            case EXPLODING:
                if (explosionTexture != null) {
                    // Calculate scale (from 0.5 to EXPLOSION_MAX_SCALE)
                    float progress = explosionTimer / EXPLOSION_DURATION;
                    float scale = 0.5f + progress * (EXPLOSION_MAX_SCALE - 0.5f);

                    // Calculate alpha (fade out at the end)
                    float alpha = 1.0f - (progress * 0.5f);

                    float scaledWidth = RENDER_WIDTH * scale;
                    float scaledHeight = RENDER_HEIGHT * scale;

                    // Center the explosion
                    float explosionX = x + RENDER_WIDTH / 2f - scaledWidth / 2f;
                    float explosionY = y + RENDER_HEIGHT / 2f - scaledHeight / 2f;

                    batch.setColor(1, 1, 1, alpha);
                    batch.draw(explosionTexture, explosionX, explosionY, scaledWidth, scaledHeight);
                    batch.setColor(1, 1, 1, 1); // Reset color
                }
                break;

            case DEAD:
                // Don't render
                break;
        }
    }

    @Override
    public void dispose() {
        // Dispose all textures
        for (Texture tex : textures) {
            tex.dispose();
        }
        if (explosionTexture != null) {
            explosionTexture.dispose();
        }
    }

    public int getDamage() {
        return DAMAGE;
    }

    public int getExplosionRadius() {
        return EXPLOSION_RADIUS;
    }

    // 添加公共方法供CombatSystem调用
    public boolean shouldExplode() {
        return state == State.EXPLODING && !hasExploded;
    }

    public void markExploded() {
        hasExploded = true;
    }

    public int getExplosionDamage() {
        return EXPLOSION_DAMAGE;
    }
}