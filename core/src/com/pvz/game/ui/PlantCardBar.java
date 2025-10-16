package com.pvz.game.ui;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;

public class PlantCardBar {
    private static final String[] PLANT_NAMES = {
            "Sunflower", "Peashooter", "Wallnut", "Cherrybomb",
            "Snowpea", "Doublepea", "Potatomine", "Spikeweed"
    };

    private static final int[] PLANT_COSTS = {
            50, 100, 50, 150, 175, 200, 25, 100
    };

    private static final String[] PLANT_TEXTURES = {
            "images/plants/sunflower.png", "images/plants/peashooter.png", "images/plants/wallnut.png", "images/plants/cherrybomb.png",
            "images/plants/snowpea.png", "images/plants/doublepea.png", "images/plants/potatomine.png", "images/plants/spikeweed.png"
    };

    private Array<PlantCardUI> cards;
    private Array<Integer> plantTypes;
    private int selectedCardIndex;
    private ShapeRenderer shapeRenderer;

    public PlantCardBar(Array<Integer> selectedPlantIndices) {
        cards = new Array<>();
        plantTypes = new Array<>(selectedPlantIndices);
        selectedCardIndex = -1;
        shapeRenderer = new ShapeRenderer();

        float startX = 10f;
        float startY = 520f;
        float cardWidth = 60f;
        float cardHeight = 60f;
        float spacing = 5f;

        for (int i = 0; i < 7 && i < plantTypes.size; i++) {
            int plantIndex = plantTypes.get(i);
            cards.add(new PlantCardUI(
                    PLANT_NAMES[plantIndex],
                    PLANT_COSTS[plantIndex],
                    PLANT_TEXTURES[plantIndex],
                    startX,
                    startY - i * (cardHeight + spacing),
                    cardWidth,
                    cardHeight
            ));
        }
    }

    public void render(SpriteBatch batch, BitmapFont font, int currentSun) {
        for (PlantCardUI card : cards) {
            card.render(batch, font, currentSun, shapeRenderer);
        }
    }

    public int handleClick(int mouseX, int mouseY, int currentSun) {
        int screenY = com.pvz.game.Constants.SCREEN_HEIGHT - mouseY;

        for (int i = 0; i < cards.size; i++) {
            PlantCardUI card = cards.get(i);
            if (card.isClicked(mouseX, screenY)) {
                if (currentSun >= card.getSunCost()) {
                    if (selectedCardIndex >= 0) {
                        cards.get(selectedCardIndex).setSelected(false);
                    }

                    selectedCardIndex = i;
                    card.setSelected(true);
                    System.out.println("Selected: " + card.getPlantName() + " (Cost: " + card.getSunCost() + ")");
                    return plantTypes.get(i);
                } else {
                    System.out.println("Not enough sun for " + card.getPlantName());
                }
            }
        }
        return -1;
    }

    public void deselectAll() {
        if (selectedCardIndex >= 0) {
            cards.get(selectedCardIndex).setSelected(false);
            selectedCardIndex = -1;
        }
    }

    public int getSelectedCardIndex() {
        return selectedCardIndex;
    }

    public void dispose() {
        try {
            for (PlantCardUI card : cards) {
                if (card != null) {
                    card.dispose();
                }
            }
            cards.clear();
        } catch (Exception e) {
            System.err.println("Error disposing cards: " + e.getMessage());
        }

        try {
            if (shapeRenderer != null) {
                shapeRenderer.dispose();
                shapeRenderer = null;
            }
        } catch (Exception e) {
            System.err.println("Error disposing PlantCardBar shapeRenderer: " + e.getMessage());
        }
    }
}