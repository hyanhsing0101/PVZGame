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

public class Screendoorzombie extends Zombie {
    // 两阶段属性
    private static final int MAX_HEALTH = 840;  // 总血量
    private static final int SCREENDOOR_HEALTH = 640;  // 铁门血量（失去铁门时还剩200血）
    private static final float NORMAL_SPEED = 30f;  // 有铁门时的速度
    private static final float ANGRY_SPEED = 60f;  // 失去铁门后的速度（愤怒）
    private static final int DAMAGE = 100;

    private static final float RENDER_WIDTH = 130f;
    private static final float RENDER_HEIGHT = 130f;

    // 状态枚举
    private enum ScreendoorState {
        WITH_SCREENDOOR,    // 有铁门
        WITHOUT_SCREENDOOR  // 失去铁门（愤怒，变成普通僵尸形态）
    }

    // Animations
    private Animation<TextureRegion> walkingWithScreendoorAnimation;
    private Animation<TextureRegion> walkingWithoutScreendoorAnimation;
    private Animation<TextureRegion> eatingWithScreendoorAnimation;
    private Animation<TextureRegion> eatingWithoutScreendoorAnimation;

    private float animationTime;
    private Array<Texture> textures;
    private ScreendoorState screendoorState;

    // Death animations (shared by all zombies)
    private static Animation<TextureRegion> sharedHeadAnimation;
    private static Animation<TextureRegion> sharedDeadAnimation;
    private static Array<Texture> sharedTextures;
    private static boolean sharedAnimationsLoaded = false;

    public Screendoorzombie(int row, float x) {
        super(row, x, MAX_HEALTH, NORMAL_SPEED, DAMAGE);

        this.animationTime = 0;
        this.textures = new Array<>();
        this.screendoorState = ScreendoorState.WITH_SCREENDOOR;

        // Load shared death animations (only once)
        if (!sharedAnimationsLoaded) {
            loadSharedDeathAnimations();
            sharedAnimationsLoaded = true;
        }

        // Load zombie-specific animations
        loadAnimations();

        // Calculate Y position based on row
        this.y = Constants.GRID_OFFSET_Y + row * Constants.CELL_HEIGHT + Constants.CELL_HEIGHT / 2f - RENDER_HEIGHT / 2f;
    }

    private static void loadSharedDeathAnimations() {
        sharedTextures = new Array<>();
        try {
            // Load head animation (12 frames)
            Array<TextureRegion> headFrames = new Array<>();
            for (int i = 1; i <= 12; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/zombies/head/head" + i + ".png"));
                sharedTextures.add(tex);
                headFrames.add(new TextureRegion(tex));
            }
            sharedHeadAnimation = new Animation<>(0.1f, headFrames, Animation.PlayMode.NORMAL);

            // Load dead animation (10 frames)
            Array<TextureRegion> deadFrames = new Array<>();
            for (int i = 1; i <= 10; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/zombies/dead/dead" + i + ".png"));
                sharedTextures.add(tex);
                deadFrames.add(new TextureRegion(tex));
            }
            sharedDeadAnimation = new Animation<>(0.1f, deadFrames, Animation.PlayMode.NORMAL);

            System.out.println("Shared death animations loaded");
        } catch (Exception e) {
            System.err.println("Failed to load shared death animations: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadAnimations() {
        try {
            // Load walking WITH screendoor animation (18 frames)
            Array<TextureRegion> walkingWithFrames = new Array<>();
            for (int i = 1; i <= 23; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/zombies/screendoorzombie/walking/walking" + i + ".png"));
                textures.add(tex);
                walkingWithFrames.add(new TextureRegion(tex));
            }
            walkingWithScreendoorAnimation = new Animation<>(0.1f, walkingWithFrames, Animation.PlayMode.LOOP);

            // Load eating WITH screendoor animation (21 frames)
            Array<TextureRegion> eatingWithFrames = new Array<>();
            for (int i = 1; i <= 12; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/zombies/screendoorzombie/eating/eating" + i + ".png"));
                textures.add(tex);
                eatingWithFrames.add(new TextureRegion(tex));
            }
            eatingWithScreendoorAnimation = new Animation<>(0.1f, eatingWithFrames, Animation.PlayMode.LOOP);

            // Load walking WITHOUT screendoor animation (normal zombie, 18 frames)
            Array<TextureRegion> walkingWithoutFrames = new Array<>();
            for (int i = 1; i <= 18; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/zombies/normalzombie/walking/walking" + i + ".png"));
                textures.add(tex);
                walkingWithoutFrames.add(new TextureRegion(tex));
            }
            walkingWithoutScreendoorAnimation = new Animation<>(0.1f, walkingWithoutFrames, Animation.PlayMode.LOOP);

            // Load eating WITHOUT screendoor animation (normal zombie, 21 frames)
            Array<TextureRegion> eatingWithoutFrames = new Array<>();
            for (int i = 1; i <= 21; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/zombies/normalzombie/eating/eating" + i + ".png"));
                textures.add(tex);
                eatingWithoutFrames.add(new TextureRegion(tex));
            }
            eatingWithoutScreendoorAnimation = new Animation<>(0.1f, eatingWithoutFrames, Animation.PlayMode.LOOP);

            System.out.println("Screendoorzombie animations loaded");
        } catch (Exception e) {
            System.err.println("Failed to load screendoorzombie animations: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update(float delta) {
        if (!alive && state != ZombieState.DYING) return;

        // Check if screendoor is destroyed
        if (screendoorState == ScreendoorState.WITH_SCREENDOOR && health <= (MAX_HEALTH - SCREENDOOR_HEALTH)) {
            screendoorState = ScreendoorState.WITHOUT_SCREENDOOR;
            speed = ANGRY_SPEED;  // 变快！愤怒！
            normalSpeed = ANGRY_SPEED;
            System.out.println("Screendoor zombie lost screendoor! Getting angry!");
        }

        // Update animation
        animationTime += delta;

        // Check if death animation finished
        if (state == ZombieState.DYING) {
            if (sharedDeadAnimation.isAnimationFinished(animationTime) &&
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
            System.out.println("Screendoorzombie is dying!");
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!alive && state != ZombieState.DYING) return;

        if (state == ZombieState.DYING) {
            // Render both death animations simultaneously
            if (sharedDeadAnimation != null) {
                TextureRegion deadFrame = sharedDeadAnimation.getKeyFrame(animationTime);
                batch.draw(deadFrame, x, y, RENDER_WIDTH, RENDER_HEIGHT);
            }
            if (sharedHeadAnimation != null) {
                TextureRegion headFrame = sharedHeadAnimation.getKeyFrame(animationTime);
                batch.draw(headFrame, x, y + 20, RENDER_WIDTH, RENDER_HEIGHT);
            }
        } else if (state == ZombieState.WALKING) {
            Animation<TextureRegion> currentAnimation = screendoorState == ScreendoorState.WITH_SCREENDOOR
                    ? walkingWithScreendoorAnimation
                    : walkingWithoutScreendoorAnimation;

            if (currentAnimation != null) {
                TextureRegion currentFrame = currentAnimation.getKeyFrame(animationTime);
                applySlowTint(batch); // 应用减速颜色
                batch.draw(currentFrame, x, y, RENDER_WIDTH, RENDER_HEIGHT);
                resetColor(batch); // 重置颜色
            }
        } else if (state == ZombieState.EATING) {
            Animation<TextureRegion> currentAnimation = screendoorState == ScreendoorState.WITH_SCREENDOOR
                    ? eatingWithScreendoorAnimation
                    : eatingWithoutScreendoorAnimation;

            if (currentAnimation != null) {
                TextureRegion currentFrame = currentAnimation.getKeyFrame(animationTime);
                applySlowTint(batch); // 应用减速颜色
                batch.draw(currentFrame, x, y, RENDER_WIDTH, RENDER_HEIGHT);
                resetColor(batch); // 重置颜色
            }
        }
    }

    @Override
    protected void onReachEnd() {
        System.out.println("Screendoorzombie reached the end! Game Over!");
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
        if (sharedTextures != null) {
            for (Texture tex : sharedTextures) {
                tex.dispose();
            }
            sharedAnimationsLoaded = false;
        }
    }

    // Collision detection
    public Rectangle getBounds() {
        return new Rectangle(x, y, RENDER_WIDTH, RENDER_HEIGHT);
    }
}