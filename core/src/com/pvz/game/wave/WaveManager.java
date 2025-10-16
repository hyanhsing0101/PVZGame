package com.pvz.game.wave;

import com.badlogic.gdx.utils.Array;
import com.pvz.game.entities.Zombie;

public class WaveManager {
    private Array<Wave> waves;
    private int currentWaveIndex;
    private float timer;
    private boolean allWavesStarted;
    private boolean gameWon;
    private Level currentLevel;

    public interface GameStateListener {
        void onGameWon();
        void onGameLost();
        void onWaveStart(int waveNumber);
    }

    private GameStateListener listener;

    public WaveManager(Level level) {
        this.currentLevel = level;
        this.waves = level.getWaves();
        this.currentWaveIndex = 0;
        this.timer = 0;
        this.allWavesStarted = false;
        this.gameWon = false;
        System.out.println("WaveManager initialized: " + level.getName() + " with " + waves.size + " waves");
    }

    public void setListener(GameStateListener listener) {
        this.listener = listener;
    }

    public Array<Zombie> update(float delta) {
        Array<Zombie> zombiesToSpawn = new Array<>();
        if (gameWon) return zombiesToSpawn;

        timer += delta;

        for (int i = 0; i < waves.size; i++) {
            Wave wave = waves.get(i);
            Array<Zombie> newZombies = wave.update(timer);
            if (newZombies.size > 0 && i == currentWaveIndex) {
                if (listener != null) {
                    listener.onWaveStart(i + 1);
                }
                currentWaveIndex++;
            }
            zombiesToSpawn.addAll(newZombies);
        }

        if (!allWavesStarted) {
            allWavesStarted = true;
            for (Wave wave : waves) {
                if (!wave.isCompleted()) {
                    allWavesStarted = false;
                    break;
                }
            }
            if (allWavesStarted) {
                System.out.println("🎉 All waves have started and completed!");
            }
        }

        return zombiesToSpawn;
    }

    public void checkVictory(int aliveZombieCount) {
        if (aliveZombieCount == 0 && allWavesStarted) {
            System.out.println("Debug: checkVictory - zombies: " + aliveZombieCount
                    + ", allWavesStarted: " + allWavesStarted + ", gameWon: " + gameWon);
        }
        if (!gameWon && allWavesStarted && aliveZombieCount == 0) {
            gameWon = true;
            if (listener != null) {
                listener.onGameWon();
            }
            System.out.println("🎉 Victory! All waves completed!");
        }
    }

    public void gameLost() {
        if (listener != null) {
            listener.onGameLost();
        }
        System.out.println("💀 Game Over! Zombies reached your house!");
    }

    public String getProgressText() {
        int totalZombies = 0;
        int spawnedZombies = 0;
        for (Wave wave : waves) {
            totalZombies += wave.getTotalZombies();
            spawnedZombies += wave.getSpawnedCount();
        }
        return spawnedZombies + "/" + totalZombies + " zombies";
    }

    public int getCurrentWave() {
        return currentWaveIndex;
    }

    public int getTotalWaves() {
        return waves.size;
    }

    public boolean isGameWon() {
        return gameWon;
    }

    public float getTimer() {
        return timer;
    }

    public Level getCurrentLevel() {
        return currentLevel;
    }

    public float getProgress() {
        if (waves.size == 0) return 0;

        // 计算已经生成的僵尸数量 / 总僵尸数量
        int totalZombies = 0;
        int spawnedZombies = 0;

        for (Wave wave : waves) {
            totalZombies += wave.getTotalZombies();
            spawnedZombies += wave.getSpawnedCount();
        }

        if (totalZombies == 0) return 0;
        return (float) spawnedZombies / totalZombies;
    }
}