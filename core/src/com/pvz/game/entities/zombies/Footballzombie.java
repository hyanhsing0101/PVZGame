package com.pvz.game.entities.zombies;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.pvz.game.Constants;
import com.pvz.game.entities.Zombie;

public class Footballzombie extends Zombie {
    private static final int MAX_HEALTH = 1400;
    private static final float SPEED = 60f; // 速度是普通僵尸的2倍
    private static final int DAMAGE = 100;

    private static final float RENDER_WIDTH = 130f;
    private static final float RENDER_HEIGHT = 130f;

    // Animations
    private Animation<TextureRegion> walkingAnimation;
    private Animation<TextureRegion> eatingAnimation;
    private Animation<TextureRegion> deadAnimation; // 橄榄球僵尸专用的死亡动画
    private float animationTime;
    private Array<Texture> textures;

    // Head animation (shared by all zombies)
    private static Animation<TextureRegion> sharedHeadAnimation;
    private static Array<Texture> sharedHeadTextures;
    private static boolean sharedHeadAnimationLoaded = false;

    public Footballzombie(int row, float x) {
        super(row, x, MAX_HEALTH, SPEED, DAMAGE);

        this.animationTime = 0;
        this.textures = new Array<>();

        // Load shared head animation (only once)
        if (!sharedHeadAnimationLoaded) {
            loadSharedHeadAnimation();
            sharedHeadAnimationLoaded = true;
        }

        // Load zombie-specific animations
        loadAnimations();

        // Calculate Y position based on row
        this.y = Constants.GRID_OFFSET_Y + row * Constants.CELL_HEIGHT + Constants.CELL_HEIGHT / 2f - RENDER_HEIGHT / 2f;
    }

    private static void loadSharedHeadAnimation() {
        sharedHeadTextures = new Array<>();
        try {
            // Load head animation (12 frames) - 共享的头部动画
            Array<TextureRegion> headFrames = new Array<>();
            for (int i = 1; i <= 12; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/zombies/head/head" + i + ".png"));
                sharedHeadTextures.add(tex);
                headFrames.add(new TextureRegion(tex));
            }
            sharedHeadAnimation = new Animation<>(0.1f, headFrames, Animation.PlayMode.NORMAL);

            System.out.println("Shared head animation loaded");
        } catch (Exception e) {
            System.err.println("Failed to load shared head animation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadAnimations() {
        try {
            // Load walking animation (18 frames)
            Array<TextureRegion> walkingFrames = new Array<>();
            for (int i = 1; i <= 11; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/zombies/footballzombie/walking/walking" + i + ".png"));
                textures.add(tex);
                walkingFrames.add(new TextureRegion(tex));
            }
            walkingAnimation = new Animation<>(0.1f, walkingFrames, Animation.PlayMode.LOOP);

            // Load eating animation (21 frames)
            Array<TextureRegion> eatingFrames = new Array<>();
            for (int i = 1; i <= 10; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/zombies/footballzombie/eating/eating" + i + ".png"));
                textures.add(tex);
                eatingFrames.add(new TextureRegion(tex));
            }
            eatingAnimation = new Animation<>(0.1f, eatingFrames, Animation.PlayMode.LOOP);

            // Load football zombie's own dead animation (10 frames)
            Array<TextureRegion> deadFrames = new Array<>();
            for (int i = 1; i <= 7; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/zombies/footballzombie/dead/dead" + i + ".png"));
                textures.add(tex);
                deadFrames.add(new TextureRegion(tex));
            }
            deadAnimation = new Animation<>(0.1f, deadFrames, Animation.PlayMode.NORMAL);

            System.out.println("Footballzombie animations loaded: walking(11), eating(10), dead(7)");
        } catch (Exception e) {
            System.err.println("Failed to load footballzombie animations: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update(float delta) {
        if (!alive && state != ZombieState.DYING) return;

        // Update animation
        animationTime += delta;

        // Check if death animation finished
        if (state == ZombieState.DYING) {
            if (deadAnimation.isAnimationFinished(animationTime) &&
                    sharedHeadAnimation.isAnimationFinished(animationTime)) {
                // Both animations finished, remove zombie
                alive = false;
            }
            return;
        }

        // Call parent update (handles movement and state)
        super.update(delta);
    }

    @Override
    public void takeDamage(int damage) {
        super.takeDamage(damage);
        // Start death animation when health reaches 0
        if (health <= 0 && state != ZombieState.DYING) {
            state = ZombieState.DYING;
            animationTime = 0; // Reset animation time for death
            System.out.println("Footballzombie is dying!");
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!alive && state != ZombieState.DYING) return;

        if (state == ZombieState.DYING) {
            // Render football zombie's own dead animation
            if (deadAnimation != null) {
                TextureRegion deadFrame = deadAnimation.getKeyFrame(animationTime);
                batch.draw(deadFrame, x, y, RENDER_WIDTH, RENDER_HEIGHT);
            }
            // Render shared head animation
            if (sharedHeadAnimation != null) {
                TextureRegion headFrame = sharedHeadAnimation.getKeyFrame(animationTime);
                batch.draw(headFrame, x, y + 20, RENDER_WIDTH, RENDER_HEIGHT);
            }
        } else if (state == ZombieState.WALKING) {
            if (walkingAnimation != null) {
                TextureRegion currentFrame = walkingAnimation.getKeyFrame(animationTime);
                applySlowTint(batch); // 应用减速颜色
                batch.draw(currentFrame, x, y, RENDER_WIDTH, RENDER_HEIGHT);
                resetColor(batch); // 重置颜色
            }
        } else if (state == ZombieState.EATING) {
            if (eatingAnimation != null) {
                TextureRegion currentFrame = eatingAnimation.getKeyFrame(animationTime);
                applySlowTint(batch); // 应用减速颜色
                batch.draw(currentFrame, x, y, RENDER_WIDTH, RENDER_HEIGHT);
                resetColor(batch); // 重置颜色
            }
        }
    }

    @Override
    protected void onReachEnd() {
        System.out.println("Footballzombie reached the end! Game Over!");
        // TODO: Trigger game over
    }

    @Override
    public void dispose() {
        for (Texture tex : textures) {
            tex.dispose();
        }
    }

    // Static method to dispose shared textures when game ends
    public static void disposeShared() {
        if (sharedHeadTextures != null) {
            for (Texture tex : sharedHeadTextures) {
                tex.dispose();
            }
            sharedHeadAnimationLoaded = false;
        }
    }

    // Collision detection
    public Rectangle getBounds() {
        return new Rectangle(x, y, RENDER_WIDTH, RENDER_HEIGHT);
    }
}