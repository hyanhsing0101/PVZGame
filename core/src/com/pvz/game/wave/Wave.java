package com.pvz.game.wave;

import com.badlogic.gdx.utils.Array;
import com.pvz.game.Constants;
import com.pvz.game.entities.Zombie;
import com.pvz.game.entities.zombies.*;

public class Wave {
    private Array<ZombieSpawn> spawns;
    private Array<Boolean> spawnedFlags;
    private boolean completed;

    public Wave() {
        this.spawns = new Array<>();
        this.spawnedFlags = new Array<>();
        this.completed = false;
    }

    public void addSpawn(float spawnTime, ZombieSpawn.ZombieType type, int row) {
        spawns.add(new ZombieSpawn(spawnTime, type, row));
        spawnedFlags.add(false);
    }

    public Array<Zombie> update(float timer) {
        Array<Zombie> zombiesToSpawn = new Array<>();

        for (int i = 0; i < spawns.size; i++) {
            if (!spawnedFlags.get(i)) {
                ZombieSpawn spawn = spawns.get(i);

                if (timer >= spawn.getSpawnTime()) {
                    Zombie zombie = createZombie(spawn.getType(), spawn.getRow());
                    if (zombie != null) {
                        zombiesToSpawn.add(zombie);
                    }
                    spawnedFlags.set(i, true);
                }
            }
        }

        if (!completed) {
            completed = true;
            for (Boolean spawned : spawnedFlags) {
                if (!spawned) {
                    completed = false;
                    break;
                }
            }
        }

        return zombiesToSpawn;
    }

    private Zombie createZombie(ZombieSpawn.ZombieType type, int row) {
        float spawnX = Constants.SCREEN_WIDTH + 50;

        switch (type) {
            case NORMAL:
                return new Normalzombie(row, spawnX);
            case CONEHEAD:
                return new Coneheadzombie(row, spawnX);
            case BUCKETHEAD:
                return new Bucketheadzombie(row, spawnX);
            case FOOTBALL:
                return new Footballzombie(row, spawnX);
            case SCREENDOOR:
                return new Screendoorzombie(row, spawnX);
            case FLAG:
                return new Flagzombie(row, spawnX);
            default:
                return null;
        }
    }

    public boolean isCompleted() {
        return completed;
    }

    public int getTotalZombies() {
        return spawns.size;
    }

    public int getSpawnedCount() {
        int count = 0;
        for (Boolean spawned : spawnedFlags) {
            if (spawned) count++;
        }
        return count;
    }
}