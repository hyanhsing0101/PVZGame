package com.pvz.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Rectangle;

public class PlantCardUI {
    private String plantName;
    private int sunCost;
    private Texture plantTexture;
    private TextureRegion croppedRegion;

    private float x, y;
    private float width, height;
    private boolean selected;

    private Rectangle bounds;

    public PlantCardUI(String plantName, int sunCost, String texturePath, float x, float y, float width, float height) {
        this.plantName = plantName;
        this.sunCost = sunCost;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.selected = false;
        this.bounds = new Rectangle(x, y, width, height);

        try {
            plantTexture = new Texture(Gdx.files.internal(texturePath));

            int textureWidth = plantTexture.getWidth();
            int textureHeight = plantTexture.getHeight();
            int cropSize = Math.min(textureWidth, textureHeight);
            int cropX = (textureWidth - cropSize) / 2;
            int cropY = (textureHeight - cropSize) / 2;

            croppedRegion = new TextureRegion(plantTexture, cropX, cropY, cropSize, cropSize);

            System.out.println("Plant card loaded: " + plantName);
        } catch (Exception e) {
            System.err.println("Failed to load plant texture: " + texturePath + " - " + e.getMessage());
        }
    }

    public void render(SpriteBatch batch, BitmapFont font, int currentSun, ShapeRenderer shapeRenderer) {
        boolean canAfford = currentSun >= sunCost;

        if (croppedRegion != null) {
            if (!canAfford) {
                batch.setColor(0.5f, 0.5f, 0.5f, 1f);
            }
            batch.draw(croppedRegion, x, y, width, height);
            batch.setColor(1f, 1f, 1f, 1f);
        }

        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        if (selected) {
            shapeRenderer.setColor(1f, 1f, 0f, 1f);
            Gdx.gl.glLineWidth(3);
        } else {
            shapeRenderer.setColor(0.3f, 0.3f, 0.3f, 1f);
            Gdx.gl.glLineWidth(2);
        }
        shapeRenderer.rect(x, y, width, height);
        shapeRenderer.end();
        Gdx.gl.glLineWidth(1);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1f, 1f, 1f, 0.9f);
        float boxWidth = 35f;
        float boxHeight = 20f;
        shapeRenderer.rect(x + width - boxWidth - 2, y + 2, boxWidth, boxHeight);
        shapeRenderer.end();

        batch.begin();

        font.setColor(0f, 0f, 0f, 1f);
        font.getData().setScale(0.8f);
        String costText = String.valueOf(sunCost);
        font.draw(batch, costText, x + width - 30, y + 16);
        font.getData().setScale(1f);
        font.setColor(1f, 1f, 1f, 1f);
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isSelected() {
        return selected;
    }

    public boolean isClicked(int mouseX, int mouseY) {
        return bounds.contains(mouseX, mouseY);
    }

    public int getSunCost() {
        return sunCost;
    }

    public String getPlantName() {
        return plantName;
    }

    public void dispose() {
        if (plantTexture != null) {
            plantTexture.dispose();
        }
    }
}