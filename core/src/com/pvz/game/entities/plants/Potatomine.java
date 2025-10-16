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

public class Potatomine extends Plant {
    private static final int SUN_COST = 25;
    private static final int MAX_HEALTH = 300;
    private static final int DAMAGE = 1800;
    private static final float ARM_TIME = 15f; // Time to prepare (15 seconds)

    private static final float RENDER_WIDTH = 80f;
    private static final float RENDER_HEIGHT = 80f;

    private static final float EXPLOSION_DURATION = 0.3f;
    private static final float EXPLOSION_MAX_SCALE = 2f;

    // State machine
    private enum State {
        UNDERGROUND,  // Preparing
        ARMED,        // Ready to explode
        EXPLODING,    // Explosion animation playing
        DEAD          // Already exploded
    }

    private State state;
    private float armTimer;

    // Textures
    private Texture undergroundTexture;
    private Animation<TextureRegion> armedAnimation;
    private Texture explosionTexture;
    private float animationTime;
    private float explosionTimer;
    private Array<Texture> textures;

    public Potatomine(int row, int col, GridSystem gridSystem) {
        super(row, col, MAX_HEALTH, SUN_COST);

        this.attackCooldown = 0;
        this.timeSinceLastAttack = 0;
        this.animationTime = 0;
        this.armTimer = 0;
        this.explosionTimer = 0;
        this.textures = new Array<>();
        this.state = State.UNDERGROUND;

        // Load textures
        loadTextures();

        // Calculate position based on grid
        float centerX = Constants.GRID_OFFSET_X + col * Constants.CELL_WIDTH + Constants.CELL_WIDTH / 2f;
        float centerY = Constants.GRID_OFFSET_Y + row * Constants.CELL_HEIGHT + Constants.CELL_HEIGHT / 2f;

        this.x = centerX - RENDER_WIDTH / 2f;
        this.y = centerY - RENDER_HEIGHT / 2f;
    }

    private void loadTextures() {
        try {
            // Load underground texture
            undergroundTexture = new Texture(Gdx.files.internal("images/plants/potatomine/underground.png"));

            // Load 8 frames for armed animation
            Array<TextureRegion> frames = new Array<>();
            for (int i = 1; i <= 8; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/plants/potatomine/potatomine" + i + ".png"));
                textures.add(tex);
                frames.add(new TextureRegion(tex));
            }

            // Create animation with 0.1 second per frame
            armedAnimation = new Animation<>(0.1f, frames, Animation.PlayMode.LOOP);

            // Load explosion texture
            explosionTexture = new Texture(Gdx.files.internal("images/plants/potatomine/explosion.png"));

            System.out.println("Potatomine textures loaded: underground + 8 frames + explosion");
        } catch (Exception e) {
            System.err.println("Failed to load potatomine textures: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update(float delta) {
        if (!alive && state == State.DEAD) return;

        switch (state) {
            case UNDERGROUND:
                // Count up to arm time
                armTimer += delta;
                if (armTimer >= ARM_TIME) {
                    state = State.ARMED;
                    System.out.println("Potatomine at (" + row + ", " + col + ") is now armed!");
                }
                break;

            case ARMED:
                // Update animation
                animationTime += delta;
                // Collision check is done by CombatSystem
                break;

            case EXPLODING:
                explosionTimer += delta;
                if (explosionTimer >= EXPLOSION_DURATION) {
                    state = State.DEAD;
                    alive = false; // Explosion animation finished
                }
                break;

            case DEAD:
                // Will be cleaned up
                break;
        }
    }

    @Override
    protected void attack() {
        // Potatomine doesn't attack normally
    }

    @Override
    protected boolean canAttack() {
        return false;
    }

    public void explode() {
        if (state == State.ARMED) {
            System.out.println("Potatomine at (" + row + ", " + col + ") explodes!");
            state = State.EXPLODING;
            explosionTimer = 0;
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (state == State.DEAD) return;

        switch (state) {
            case UNDERGROUND:
                if (undergroundTexture != null) {
                    batch.draw(undergroundTexture, x, y, RENDER_WIDTH, RENDER_HEIGHT);
                }
                break;

            case ARMED:
                if (armedAnimation != null) {
                    TextureRegion currentFrame = armedAnimation.getKeyFrame(animationTime);
                    batch.draw(currentFrame, x, y, RENDER_WIDTH, RENDER_HEIGHT);
                }
                break;

            case EXPLODING:
                if (explosionTexture != null) {
                    float progress = explosionTimer / EXPLOSION_DURATION;
                    float scale = 0.5f + progress * (EXPLOSION_MAX_SCALE - 0.5f);
                    float alpha = 1.0f - (progress * 0.5f);

                    batch.setColor(1, 1, 1, alpha);
                    float explosionSize = RENDER_WIDTH * scale;
                    float offsetX = (explosionSize - RENDER_WIDTH) / 2f;
                    float offsetY = (explosionSize - RENDER_HEIGHT) / 2f;
                    batch.draw(explosionTexture, x - offsetX, y - offsetY, explosionSize, explosionSize);
                    batch.setColor(1, 1, 1, 1);
                }
                break;

            case DEAD:
                // Don't render
                break;
        }
    }

    @Override
    public void dispose() {
        // Dispose underground texture
        if (undergroundTexture != null) {
            undergroundTexture.dispose();
        }

        // Dispose explosion texture
        if (explosionTexture != null) {
            explosionTexture.dispose();
        }

        // Dispose all animation textures
        for (Texture tex : textures) {
            tex.dispose();
        }
    }

    public int getDamage() {
        return DAMAGE;
    }

    public boolean isArmed() {
        return state == State.ARMED;
    }

    public float getArmProgress() {
        return Math.min(armTimer / ARM_TIME, 1.0f);
    }
}