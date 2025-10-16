package com.pvz.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.pvz.game.entities.Sun;
import com.pvz.game.entities.Plant;
import com.pvz.game.entities.plants.Sunflower;

public class SunSystem {
    private Array<Sun> suns;
    private Array<Plant> plants;

    private int sunCount;
    private static final int STARTING_SUN = 100;
    private static final int SUN_VALUE = 25;

    // Sky sun spawn
    private float skySpawnTimer;
    private static final float SKY_SPAWN_INTERVAL = 5f; // Every 10 seconds

    // Sun counter position (top left corner)
    private static final float SUN_COUNTER_X = 50f;
    private static final float SUN_COUNTER_Y = Constants.SCREEN_HEIGHT - 50f;

    public SunSystem(Array<Plant> plants) {
        this.suns = new Array<>();
        this.plants = plants;
        this.sunCount = STARTING_SUN;
        this.skySpawnTimer = 0;
    }

    public void update(float delta) {
        // Update all suns
        for (Sun sun : suns) {
            sun.update(delta);
        }

        // Remove inactive suns and add collected sun value
        Array<Sun> inactiveSuns = new Array<>();
        for (Sun sun : suns) {
            if (!sun.isActive()) {
                if (sun.isCollected()) {
                    sunCount += SUN_VALUE;
                    System.out.println("Sun collected! Total sun: " + sunCount);
                }
                inactiveSuns.add(sun);
            }
        }

        for (Sun sun : inactiveSuns) {
            suns.removeValue(sun, true);
            sun.dispose();
        }

        // Check if sunflowers should produce sun
        checkSunflowerProduction();

        // Sky sun spawn timer
        skySpawnTimer += delta;
        if (skySpawnTimer >= SKY_SPAWN_INTERVAL) {
            spawnSkySun();
            skySpawnTimer = 0;
        }
    }

    private void checkSunflowerProduction() {
        for (Plant plant : plants) {
            if (plant instanceof Sunflower) {
                Sunflower sunflower = (Sunflower) plant;

                // Check if sunflower should produce sun
                if (sunflower.shouldProduceSun()) {
                    produceSunFromPlant(sunflower);
                    sunflower.resetSunProduction();
                }
            }
        }
    }

    private void produceSunFromPlant(Plant plant) {
        // Create sun at plant position
        float sunX = plant.getX() + 40; // Center of plant
        float sunY = plant.getY() + 40;
        float targetY = plant.getY() + 20; // Fall a little bit

        Sun sun = new Sun(sunX, sunY, targetY);
        suns.add(sun);

        System.out.println("Sunflower produced sun at (" + plant.getRow() + ", " + plant.getCol() + ")");
    }

    private void spawnSkySun() {
        // Random X position within the lawn
        float randomX = Constants.GRID_OFFSET_X + (float)Math.random() * (Constants.COLS * Constants.CELL_WIDTH);

        // Random row
        int randomRow = (int)(Math.random() * Constants.ROWS);
        float targetY = Constants.GRID_OFFSET_Y + randomRow * Constants.CELL_HEIGHT + Constants.CELL_HEIGHT / 2f;

        // Start from top of screen
        float startY = Constants.SCREEN_HEIGHT + 50;

        Sun sun = new Sun(randomX, startY, targetY);
        suns.add(sun);

        System.out.println("Sky sun spawned!");
    }

    public boolean handleClick(int mouseX, int mouseY) {
        // Check if clicked on any sun
        for (Sun sun : suns) {
            if (sun.canBeClicked()) {
                Vector2 clickPos = new Vector2(mouseX, Constants.SCREEN_HEIGHT - mouseY);
                if (sun.getBounds().contains(clickPos.x, clickPos.y)) {
                    sun.collect(SUN_COUNTER_X, SUN_COUNTER_Y);
                    System.out.println("Sun clicked!");
                    return true; // 收集到阳光了
                }
            }
        }
        return false; // 没有收集到阳光
    }

    public boolean canAfford(int cost) {
        return sunCount >= cost;
    }

    public void spend(int cost) {
        sunCount -= cost;
        System.out.println("Spent " + cost + " sun. Remaining: " + sunCount);
    }

    public Array<Sun> getSuns() {
        return suns;
    }

    public int getSunCount() {
        return sunCount;
    }

    public void addSun(int amount) {
        sunCount += amount;
    }
}