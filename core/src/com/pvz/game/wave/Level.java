package com.pvz.game.wave;

import com.badlogic.gdx.utils.Array;

public class Level {
    private Array<Wave> waves;
    private String name;
    private int levelId;

    public Level(int levelId, String name) {
        this.levelId = levelId;
        this.name = name;
        this.waves = new Array<>();
    }

    public Array<Wave> getWaves() {
        return waves;
    }

    public String getName() {
        return name;
    }

    public int getLevelId() {
        return levelId;
    }

    // 添加一个波次
    public Level addWave(Wave wave) {
        waves.add(wave);
        return this; // 链式调用
    }

    // 创建并添加一个空波次（之后可以往里加僵尸）
    public Wave createWave() {
        Wave wave = new Wave();
        waves.add(wave);
        return wave;
    }

    // === 预设关卡 ===

    // 第1关：新手关卡
    public static Level createLevel1() {
        Level level = new Level(1, "Level 1 - Tutorial");

        // 第一波：10秒后，2个普通僵尸
        Wave wave1 = level.createWave();
        wave1.addSpawn(10f, ZombieSpawn.ZombieType.NORMAL, 2);
        wave1.addSpawn(16f, ZombieSpawn.ZombieType.NORMAL, 0);

        // 第二波：30秒后，混合僵尸（举旗领队）
        Wave wave2 = level.createWave();
        wave2.addSpawn(30f, ZombieSpawn.ZombieType.FLAG, 2);
        wave2.addSpawn(32f, ZombieSpawn.ZombieType.NORMAL, 1);
        wave2.addSpawn(34f, ZombieSpawn.ZombieType.CONEHEAD, 3);
        wave2.addSpawn(36f, ZombieSpawn.ZombieType.NORMAL, 0);

        // 第三波：50秒后
        Wave wave3 = level.createWave();
        wave3.addSpawn(50f, ZombieSpawn.ZombieType.FLAG, 2);
        wave3.addSpawn(52f, ZombieSpawn.ZombieType.CONEHEAD, 0);
        wave3.addSpawn(54f, ZombieSpawn.ZombieType.CONEHEAD, 4);
        wave3.addSpawn(56f, ZombieSpawn.ZombieType.BUCKETHEAD, 1);
        wave3.addSpawn(58f, ZombieSpawn.ZombieType.NORMAL, 3);

        // 第四波：80秒后
        Wave wave4 = level.createWave();
        wave4.addSpawn(80f, ZombieSpawn.ZombieType.FLAG, 2);
        wave4.addSpawn(82f, ZombieSpawn.ZombieType.BUCKETHEAD, 0);
        wave4.addSpawn(84f, ZombieSpawn.ZombieType.FOOTBALL, 4);
        wave4.addSpawn(86f, ZombieSpawn.ZombieType.CONEHEAD, 1);
        wave4.addSpawn(88f, ZombieSpawn.ZombieType.BUCKETHEAD, 3);
        wave4.addSpawn(90f, ZombieSpawn.ZombieType.CONEHEAD, 2);

        // 最终波：110秒后
        Wave wave5 = level.createWave();
        wave5.addSpawn(110f, ZombieSpawn.ZombieType.FLAG, 2);
        wave5.addSpawn(112f, ZombieSpawn.ZombieType.BUCKETHEAD, 0);
        wave5.addSpawn(114f, ZombieSpawn.ZombieType.BUCKETHEAD, 4);
        wave5.addSpawn(116f, ZombieSpawn.ZombieType.FOOTBALL, 1);
        wave5.addSpawn(118f, ZombieSpawn.ZombieType.FOOTBALL, 3);
        wave5.addSpawn(120f, ZombieSpawn.ZombieType.SCREENDOOR, 2);
        wave5.addSpawn(122f, ZombieSpawn.ZombieType.BUCKETHEAD, 0);
        wave5.addSpawn(124f, ZombieSpawn.ZombieType.CONEHEAD, 4);

        return level;
    }

    // 第2关：进阶挑战
    public static Level createLevel2() {
        Level level = new Level(2, "Level 2 - Challenge");

        // 第一波：8秒后，路障开场
        Wave wave1 = level.createWave();
        wave1.addSpawn(8f, ZombieSpawn.ZombieType.CONEHEAD, 1);
        wave1.addSpawn(10f, ZombieSpawn.ZombieType.NORMAL, 3);
        wave1.addSpawn(12f, ZombieSpawn.ZombieType.CONEHEAD, 0);
        wave1.addSpawn(14f, ZombieSpawn.ZombieType.NORMAL, 4);

        // 第二波：22秒后，铁桶登场
        Wave wave2 = level.createWave();
        wave2.addSpawn(22f, ZombieSpawn.ZombieType.FLAG, 2);
        wave2.addSpawn(24f, ZombieSpawn.ZombieType.BUCKETHEAD, 1);
        wave2.addSpawn(26f, ZombieSpawn.ZombieType.CONEHEAD, 0);
        wave2.addSpawn(28f, ZombieSpawn.ZombieType.CONEHEAD, 4);
        wave2.addSpawn(30f, ZombieSpawn.ZombieType.NORMAL, 3);
        wave2.addSpawn(32f, ZombieSpawn.ZombieType.CONEHEAD, 2);

        // 第三波：45秒后，橄榄球来袭
        Wave wave3 = level.createWave();
        wave3.addSpawn(45f, ZombieSpawn.ZombieType.FLAG, 2);
        wave3.addSpawn(47f, ZombieSpawn.ZombieType.FOOTBALL, 0);
        wave3.addSpawn(49f, ZombieSpawn.ZombieType.BUCKETHEAD, 4);
        wave3.addSpawn(51f, ZombieSpawn.ZombieType.CONEHEAD, 1);
        wave3.addSpawn(53f, ZombieSpawn.ZombieType.BUCKETHEAD, 3);
        wave3.addSpawn(55f, ZombieSpawn.ZombieType.SCREENDOOR, 2);

        // 第四波：70秒后，高强度混合
        Wave wave4 = level.createWave();
        wave4.addSpawn(70f, ZombieSpawn.ZombieType.FLAG, 2);
        wave4.addSpawn(72f, ZombieSpawn.ZombieType.BUCKETHEAD, 0);
        wave4.addSpawn(74f, ZombieSpawn.ZombieType.BUCKETHEAD, 4);
        wave4.addSpawn(76f, ZombieSpawn.ZombieType.FOOTBALL, 1);
        wave4.addSpawn(78f, ZombieSpawn.ZombieType.FOOTBALL, 3);
        wave4.addSpawn(80f, ZombieSpawn.ZombieType.CONEHEAD, 2);
        wave4.addSpawn(82f, ZombieSpawn.ZombieType.SCREENDOOR, 0);
        wave4.addSpawn(84f, ZombieSpawn.ZombieType.CONEHEAD, 4);

        // 最终波：100秒后，全力冲锋
        Wave wave5 = level.createWave();
        wave5.addSpawn(100f, ZombieSpawn.ZombieType.FLAG, 2);
        wave5.addSpawn(102f, ZombieSpawn.ZombieType.FOOTBALL, 0);
        wave5.addSpawn(104f, ZombieSpawn.ZombieType.FOOTBALL, 4);
        wave5.addSpawn(106f, ZombieSpawn.ZombieType.BUCKETHEAD, 1);
        wave5.addSpawn(108f, ZombieSpawn.ZombieType.BUCKETHEAD, 3);
        wave5.addSpawn(110f, ZombieSpawn.ZombieType.SCREENDOOR, 2);
        wave5.addSpawn(112f, ZombieSpawn.ZombieType.BUCKETHEAD, 0);
        wave5.addSpawn(114f, ZombieSpawn.ZombieType.BUCKETHEAD, 4);
        wave5.addSpawn(116f, ZombieSpawn.ZombieType.FOOTBALL, 1);
        wave5.addSpawn(118f, ZombieSpawn.ZombieType.SCREENDOOR, 3);

        return level;
    }

    // 第3关：疯狂模式
    public static Level createLevel3() {
        Level level = new Level(3, "Level 3 - Insane Mode");

        // 第一波：5秒后，快速开局
        Wave wave1 = level.createWave();
        wave1.addSpawn(5f, ZombieSpawn.ZombieType.CONEHEAD, 0);
        wave1.addSpawn(6f, ZombieSpawn.ZombieType.CONEHEAD, 2);
        wave1.addSpawn(7f, ZombieSpawn.ZombieType.CONEHEAD, 4);
        wave1.addSpawn(9f, ZombieSpawn.ZombieType.BUCKETHEAD, 1);
        wave1.addSpawn(11f, ZombieSpawn.ZombieType.CONEHEAD, 3);

        // 第二波：18秒后，铁桶潮
        Wave wave2 = level.createWave();
        wave2.addSpawn(18f, ZombieSpawn.ZombieType.FLAG, 2);
        wave2.addSpawn(20f, ZombieSpawn.ZombieType.BUCKETHEAD, 0);
        wave2.addSpawn(21f, ZombieSpawn.ZombieType.BUCKETHEAD, 4);
        wave2.addSpawn(23f, ZombieSpawn.ZombieType.FOOTBALL, 1);
        wave2.addSpawn(25f, ZombieSpawn.ZombieType.SCREENDOOR, 3);
        wave2.addSpawn(27f, ZombieSpawn.ZombieType.BUCKETHEAD, 2);
        wave2.addSpawn(29f, ZombieSpawn.ZombieType.CONEHEAD, 0);
        wave2.addSpawn(30f, ZombieSpawn.ZombieType.CONEHEAD, 4);

        // 第三波：38秒后，橄榄球狂潮
        Wave wave3 = level.createWave();
        wave3.addSpawn(38f, ZombieSpawn.ZombieType.FLAG, 2);
        wave3.addSpawn(40f, ZombieSpawn.ZombieType.FOOTBALL, 0);
        wave3.addSpawn(41f, ZombieSpawn.ZombieType.FOOTBALL, 4);
        wave3.addSpawn(43f, ZombieSpawn.ZombieType.BUCKETHEAD, 1);
        wave3.addSpawn(45f, ZombieSpawn.ZombieType.BUCKETHEAD, 3);
        wave3.addSpawn(47f, ZombieSpawn.ZombieType.SCREENDOOR, 2);
        wave3.addSpawn(49f, ZombieSpawn.ZombieType.FOOTBALL, 0);
        wave3.addSpawn(50f, ZombieSpawn.ZombieType.FOOTBALL, 4);
        wave3.addSpawn(52f, ZombieSpawn.ZombieType.BUCKETHEAD, 1);
        wave3.addSpawn(54f, ZombieSpawn.ZombieType.BUCKETHEAD, 3);

        // 第四波：60秒后，全员出击
        Wave wave4 = level.createWave();
        wave4.addSpawn(60f, ZombieSpawn.ZombieType.FLAG, 2);
        wave4.addSpawn(62f, ZombieSpawn.ZombieType.BUCKETHEAD, 0);
        wave4.addSpawn(63f, ZombieSpawn.ZombieType.BUCKETHEAD, 4);
        wave4.addSpawn(65f, ZombieSpawn.ZombieType.FOOTBALL, 1);
        wave4.addSpawn(66f, ZombieSpawn.ZombieType.FOOTBALL, 3);
        wave4.addSpawn(68f, ZombieSpawn.ZombieType.SCREENDOOR, 2);
        wave4.addSpawn(70f, ZombieSpawn.ZombieType.BUCKETHEAD, 0);
        wave4.addSpawn(71f, ZombieSpawn.ZombieType.BUCKETHEAD, 4);
        wave4.addSpawn(73f, ZombieSpawn.ZombieType.SCREENDOOR, 1);
        wave4.addSpawn(75f, ZombieSpawn.ZombieType.SCREENDOOR, 3);

        // 最终波：85秒后，终极考验（五行同时冲击）
        Wave wave5 = level.createWave();
        wave5.addSpawn(85f, ZombieSpawn.ZombieType.FLAG, 2);
        wave5.addSpawn(87f, ZombieSpawn.ZombieType.FOOTBALL, 0);
        wave5.addSpawn(87f, ZombieSpawn.ZombieType.FOOTBALL, 1);
        wave5.addSpawn(87f, ZombieSpawn.ZombieType.FOOTBALL, 3);
        wave5.addSpawn(87f, ZombieSpawn.ZombieType.FOOTBALL, 4);
        wave5.addSpawn(90f, ZombieSpawn.ZombieType.BUCKETHEAD, 0);
        wave5.addSpawn(90f, ZombieSpawn.ZombieType.BUCKETHEAD, 1);
        wave5.addSpawn(90f, ZombieSpawn.ZombieType.BUCKETHEAD, 3);
        wave5.addSpawn(90f, ZombieSpawn.ZombieType.BUCKETHEAD, 4);
        wave5.addSpawn(93f, ZombieSpawn.ZombieType.SCREENDOOR, 0);
        wave5.addSpawn(93f, ZombieSpawn.ZombieType.SCREENDOOR, 1);
        wave5.addSpawn(93f, ZombieSpawn.ZombieType.SCREENDOOR, 3);
        wave5.addSpawn(93f, ZombieSpawn.ZombieType.SCREENDOOR, 4);
        wave5.addSpawn(96f, ZombieSpawn.ZombieType.BUCKETHEAD, 0);
        wave5.addSpawn(96f, ZombieSpawn.ZombieType.BUCKETHEAD, 2);
        wave5.addSpawn(96f, ZombieSpawn.ZombieType.BUCKETHEAD, 4);
        wave5.addSpawn(99f, ZombieSpawn.ZombieType.FOOTBALL, 1);
        wave5.addSpawn(99f, ZombieSpawn.ZombieType.FOOTBALL, 3);

        return level;
    }
}