package com.pvz.game.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class Sun {
    private float x, y;
    private float targetY;
    private float speed;
    private boolean active;
    private boolean collected;

    private static final float SIZE = 60f;
    private static final float FALL_SPEED = 50f;
    private static final float COLLECT_SPEED = 500f;
    private static final float LIFETIME = 10f; // Disappear after 10 seconds

    private float lifeTimer;
    private float alpha; // For fade out effect

    // Collection animation
    private boolean isBeingCollected;
    private float collectTargetX;
    private float collectTargetY;

    // Animation
    private Animation<TextureRegion> animation;
    private float animationTime;
    private Array<Texture> textures;

    public Sun(float x, float y, float targetY) {
        this.x = x;
        this.y = y;
        this.targetY = targetY;
        this.speed = FALL_SPEED;
        this.active = true;
        this.collected = false;
        this.isBeingCollected = false;
        this.lifeTimer = 0;
        this.alpha = 1.0f;
        this.animationTime = 0;
        this.textures = new Array<>();

        // Load animation
        loadAnimation();
    }

    private void loadAnimation() {
        try {
            Array<TextureRegion> frames = new Array<>();

            // Load 29 frames
            for (int i = 1; i <= 29; i++) {
                Texture tex = new Texture(Gdx.files.internal("images/sun/sun" + i + ".png"));
                textures.add(tex);
                frames.add(new TextureRegion(tex));
            }

            // Create animation with 0.05 second per frame (faster for sun sparkle effect)
            animation = new Animation<>(0.05f, frames, Animation.PlayMode.LOOP);

            System.out.println("Sun animation loaded: 29 frames");
        } catch (Exception e) {
            System.err.println("Failed to load sun animation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void update(float delta) {
        if (!active) return;

        // Update animation
        animationTime += delta;

        if (isBeingCollected) {
            // Move towards collection target (sun counter position)
            float dx = collectTargetX - x;
            float dy = collectTargetY - y;
            float distance = (float)Math.sqrt(dx * dx + dy * dy);

            if (distance < 10) {
                // Reached target
                active = false;
                collected = true;
            } else {
                // Move towards target
                x += (dx / distance) * COLLECT_SPEED * delta;
                y += (dy / distance) * COLLECT_SPEED * delta;
            }
        } else {
            // Falling animation
            if (y > targetY) {
                y -= speed * delta;
                if (y <= targetY) {
                    y = targetY;
                }
            } else {
                // Sitting on ground, count lifetime
                lifeTimer += delta;

                // Fade out in last 3 seconds
                if (lifeTimer > LIFETIME - 3) {
                    alpha = (LIFETIME - lifeTimer) / 3f;
                }

                // Disappear after lifetime
                if (lifeTimer >= LIFETIME) {
                    active = false;
                }
            }
        }
    }

    public void collect(float targetX, float targetY) {
        if (!isBeingCollected) {
            isBeingCollected = true;
            collectTargetX = targetX;
            collectTargetY = targetY;
        }
    }

    public void render(SpriteBatch batch) {
        if (animation != null && active) {
            TextureRegion currentFrame = animation.getKeyFrame(animationTime);
            batch.setColor(1, 1, 1, alpha);
            batch.draw(currentFrame, x - SIZE/2, y - SIZE/2, SIZE, SIZE);
            batch.setColor(1, 1, 1, 1); // Reset color
        }
    }

    public void dispose() {
        for (Texture tex : textures) {
            tex.dispose();
        }
    }

    public boolean isActive() {
        return active;
    }

    public boolean isCollected() {
        return collected;
    }

    public boolean canBeClicked() {
        return active && !isBeingCollected;
    }

    public Rectangle getBounds() {
        return new Rectangle(x - SIZE/2, y - SIZE/2, SIZE, SIZE);
    }

    public float getX() { return x; }
    public float getY() { return y; }
}