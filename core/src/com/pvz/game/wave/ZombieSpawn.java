package com.pvz.game.wave;

public class ZombieSpawn {
    public enum ZombieType {
        NORMAL,
        CONEHEAD,
        BUCKETHEAD,
        FOOTBALL,
        SCREENDOOR,
        FLAG
    }

    private float spawnTime;
    private ZombieType type;
    private int row;

    public ZombieSpawn(float spawnTime, ZombieType type, int row) {
        this.spawnTime = spawnTime;
        this.type = type;
        this.row = row;
    }

    public float getSpawnTime() {
        return spawnTime;
    }

    public ZombieType getType() {
        return type;
    }

    public int getRow() {
        return row;
    }
}