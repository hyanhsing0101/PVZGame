package com.pvz.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.pvz.game.*;
import com.pvz.game.entities.Lawnmower;
import com.pvz.game.entities.Plant;
import com.pvz.game.entities.Zombie;
import com.pvz.game.entities.Sun;
import com.pvz.game.entities.plants.*;
import com.pvz.game.entities.zombies.*;
import com.pvz.game.entities.projectiles.Projectile;
import com.pvz.game.wave.*;
import com.pvz.game.ui.*;

public class GameScreen implements Screen {
    private PVZGame game;
    private ShapeRenderer shapeRenderer;
    private Texture background;
    private GridSystem gridSystem;
    private Array<Plant> plants;
    private Array<Zombie> zombies;
    private Array<Projectile> projectiles;
    private Array<Lawnmower> lawnmowers;
    private CombatSystem combatSystem;
    private SunSystem sunSystem;
    private WaveManager waveManager;
    private WaveProgressUI waveProgressUI;
    private WaveAnimationUI waveAnimationUI;
    private boolean firstWaveStarted = false;

    // UI组件
    private GameOverUI gameOverUI;
    private VictoryUI victoryUI;
    private SunCounterUI sunCounterUI;
    private PlantCardBar plantCardBar;
    private ShovelUI shovelUI;
    private PauseMenu pauseMenu;

    private boolean showGrid = true;
    private Vector2 hoveredCell = null;
    private int selectedPlantType = -1;
    private Level currentLevel;
    private Array<Integer> currentSelectedPlants;
    private float gameSpeed = 1.0f;
    private boolean disposed = false;

    public GameScreen(PVZGame game, Level level, Array<Integer> selectedPlants) {
        this.game = game;
        shapeRenderer = new ShapeRenderer();
        background = new Texture(Gdx.files.internal("images/background.jpg"));
        gridSystem = new GridSystem();
        plants = new Array<>();
        zombies = new Array<>();
        projectiles = new Array<>();
        combatSystem = new CombatSystem(plants, zombies, projectiles);
        sunSystem = new SunSystem(plants);
        waveManager = new WaveManager(level);
        lawnmowers = new Array<>();

        // 初始化UI组件
        gameOverUI = new GameOverUI();
        victoryUI = new VictoryUI();
        sunCounterUI = new SunCounterUI();
        plantCardBar = new PlantCardBar(selectedPlants);
        shovelUI = new ShovelUI();
        pauseMenu = new PauseMenu();
        waveProgressUI = new WaveProgressUI();
        waveAnimationUI = new WaveAnimationUI();

        for (int row = 0; row < Constants.ROWS; row++) {
            lawnmowers.add(new Lawnmower(row));
        }

        this.currentLevel = level;
        this.currentSelectedPlants = new Array<>(selectedPlants);

        waveManager.setListener(new WaveManager.GameStateListener() {
            @Override
            public void onGameWon() {
                System.out.println("🎉 VICTORY! You defended your lawn!");
                victoryUI.show();
            }

            @Override
            public void onGameLost() {
                System.out.println("💀 GAME OVER! Zombies ate your brains!");
                gameOverUI.show();
            }

            @Override
            public void onWaveStart(int waveNumber) {
                System.out.println("🌊 Wave " + waveNumber + " is coming!");

                // 播放第一波动画
                if (waveNumber == 1 && !firstWaveStarted) {
                    waveAnimationUI.playFirstWave();
                    firstWaveStarted = true;
                }

                // 播放最后一波动画
                if (waveNumber == waveManager.getTotalWaves()) {
                    waveAnimationUI.playFinalWave();
                }
            }
        });
    }

    @Override
    public void render(float delta) {
        if (disposed) {
            return;
        }

        handleInput();

        // 应用游戏速度
        float adjustedDelta = delta * gameSpeed;

        // Update all entities
        updateEntities(adjustedDelta);

        // Update UI animations（UI动画不加速）
        if (gameOverUI != null) gameOverUI.update(delta);
        if (victoryUI != null) victoryUI.update(delta);

        // Update combat system
        combatSystem.update(adjustedDelta);

        // Update sun system
        sunSystem.update(adjustedDelta);

        // Remove dead/inactive entities
        cleanupEntities();

        // Render everything
        renderScene();
    }

    private void updateEntities(float delta) {
        if (disposed) {
            return;
        }

        // 如果游戏暂停，暂停音乐并不更新
        if (pauseMenu.isPaused()) {
            MusicManager.getInstance().pauseMusic();
            return;
        } else {
            // 如果不是暂停状态，恢复音乐
            MusicManager.getInstance().resumeMusic();
        }

        // 如果游戏暂停，不更新
        if (pauseMenu.isPaused()) {
            return;
        }

        // 如果游戏结束，停止更新
        if (gameOverUI != null && victoryUI != null &&
                (gameOverUI.isVisible() || victoryUI.isVisible())) {
            return;
        }

        if (gameOverUI == null || victoryUI == null) {
            return;
        }

        for (Plant plant : plants) {
            plant.update(delta);
        }

        for (Zombie zombie : zombies) {
            zombie.update(delta);
        }

        for (Projectile projectile : projectiles) {
            projectile.update(delta);
        }

        for (Lawnmower mower : lawnmowers) {
            mower.update(delta);
        }

        // 检测小推车触发
        for (Lawnmower mower : lawnmowers) {
            if (mower.isActive()) {
                for (Zombie zombie : zombies) {
                    if (zombie.getRow() == mower.getRow() && mower.checkCollision(zombie.getBounds())) {
                        mower.trigger();
                        break;
                    }
                }
            }
        }

        // 小推车秒杀僵尸
        for (Lawnmower mower : lawnmowers) {
            if (mower.isTriggered() && !mower.isFinished()) {
                for (Zombie zombie : zombies) {
                    if (zombie.getRow() == mower.getRow() && mower.isHittingZombie(zombie.getBounds())) {
                        zombie.takeDamage(99999);
                    }
                }
            }
        }

        // 判断失败条件：僵尸到达终点且没有小推车
        for (Zombie zombie : zombies) {
            if (zombie.getX() < 190) {
                boolean rowHasMower = false;
                for (Lawnmower mower : lawnmowers) {
                    if (mower.getRow() == zombie.getRow() && mower.isActive()) {
                        rowHasMower = true;
                        break;
                    }
                }
                if (!rowHasMower) {
                    waveManager.gameLost();
                }
            }
        }

        // 更新波次系统
        Array<Zombie> newZombies = waveManager.update(delta);
        for (Zombie z : newZombies) {
            zombies.add(z);
        }

        // 更新波次动画
        waveAnimationUI.update(delta);

        // 更新进度条
        float progress = waveManager.getProgress();
        waveProgressUI.setProgress(progress);

        // 检查胜利条件
        int aliveZombieCount = 0;
        for (Zombie zombie : zombies) {
            if (zombie.isAlive()) {
                aliveZombieCount++;
            }
        }
        waveManager.checkVictory(aliveZombieCount);
    }

    private void cleanupEntities() {
        if (disposed) {
            return;
        }

        // Remove dead plants
        Array<Plant> deadPlants = new Array<>();
        for (Plant plant : plants) {
            if (!plant.isAlive()) {
                deadPlants.add(plant);
                gridSystem.removePlant(plant.getRow(), plant.getCol());
            }
        }
        for (Plant plant : deadPlants) {
            plants.removeValue(plant, true);
            plant.dispose();
        }

        // Remove dead zombies
        Array<Zombie> deadZombies = new Array<>();
        for (Zombie zombie : zombies) {
            if (!zombie.isAlive() && zombie.getState() != Zombie.ZombieState.DYING) {
                deadZombies.add(zombie);
            }
        }
        for (Zombie zombie : deadZombies) {
            zombies.removeValue(zombie, true);
            zombie.dispose();
        }

        // Remove inactive projectiles
        Array<Projectile> inactiveProjectiles = new Array<>();
        for (Projectile projectile : projectiles) {
            if (!projectile.isActive()) {
                inactiveProjectiles.add(projectile);
            }
        }
        for (Projectile projectile : inactiveProjectiles) {
            projectiles.removeValue(projectile, true);
            projectile.dispose();
        }
    }

    private void renderScene() {
        if (disposed) {
            return;
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        game.batch.begin();



        game.batch.draw(background, 0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);

        // Render all lawnmowers
        for (Lawnmower mower : lawnmowers) {
            mower.render(game.batch);
        }

        // Render all plants
        for (Plant plant : plants) {
            plant.render(game.batch);
        }

        // Render all zombies
        for (Zombie zombie : zombies) {
            zombie.render(game.batch);
        }

        // Render all projectiles
        for (Projectile projectile : projectiles) {
            projectile.render(game.batch);
        }

        // Render all suns
        for (Sun sun : sunSystem.getSuns()) {
            sun.render(game.batch);
        }

        // Render sun counter UI
        sunCounterUI.render(game.batch, game.font, sunSystem.getSunCount());

        // Render plant card bar
        plantCardBar.render(game.batch, game.font, sunSystem.getSunCount());

        // 渲染小铲子和暂停菜单
        shovelUI.render(game.batch);
        pauseMenu.render(game.batch);

        waveProgressUI.render(game.batch);
        waveAnimationUI.render(game.batch);

        // 渲染结束UI界面
        if (gameOverUI != null) {
            gameOverUI.render(game.batch, game.font);
        }
        if (victoryUI != null) {
            victoryUI.render(game.batch, game.font);
        }

        game.batch.end();

        if (showGrid) {
            drawGrid();
        }

        if (hoveredCell != null) {
            drawHoveredCell();
        }
    }

    private void handleInput() {
        if (gameOverUI == null || victoryUI == null) {
            return;
        }

        // 检测鼠标点击
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mouseX = Gdx.input.getX();
            int mouseY = Constants.SCREEN_HEIGHT - Gdx.input.getY();

            // 1. 处理暂停菜单点击
            if (pauseMenu.handleClick(mouseX, mouseY)) {
                if (pauseMenu.clickedReturnToMenu(mouseX, mouseY)) {
                    game.setScreen(new com.pvz.game.screens.LevelSelectScreen(game));
                    dispose();
                    return;
                }
                return;
            }

            // 2. 检查铲子点击
            if (shovelUI.handleClick(mouseX, mouseY)) {
                selectedPlantType = -1;
                plantCardBar.deselectAll();
                return;
            }

            // 3. 如果铲子被选中，点击植物则移除
            if (shovelUI.isSelected()) {
                Vector2 cell = gridSystem.screenToGrid(mouseX, mouseY);
                if (cell != null) {
                    int col = (int)cell.x;
                    int row = (int)cell.y;
                    if (row >= 0 && row < Constants.ROWS && col >= 0 && col < Constants.COLS) {
                        Plant plant = gridSystem.getPlantAt(row, col);
                        if (plant != null) {
                            plants.removeValue(plant, true);
                            gridSystem.removePlant(row, col);
                            plant.dispose();
                            System.out.println("Plant removed!");
                        }
                        shovelUI.deselect();
                    }
                }
                return;
            }
        }

        // 如果游戏暂停，不处理其他输入
        if (pauseMenu.isPaused()) {
            return;
        }

        // 检测游戏结束后的点击
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (gameOverUI == null || victoryUI == null) {
                return;
            }

            int mouseX = Gdx.input.getX();
            int mouseY = Constants.SCREEN_HEIGHT - Gdx.input.getY();

            // 胜利界面的按钮
            if (victoryUI.isVisible()) {
                int result = victoryUI.handleClick(mouseX, mouseY);
                if (result == 1) {
                    System.out.println("Going to next level...");
                    Level nextLevel = getNextLevel(currentLevel);
                    if (nextLevel != null) {
                        game.setScreen(new com.pvz.game.screens.PlantSelectScreen(game, nextLevel));
                    } else {
                        System.out.println("No more levels! Going back to menu...");
                        game.setScreen(new com.pvz.game.screens.LevelSelectScreen(game));
                    }
                    dispose();
                    return;
                } else if (result == 2) {
                    System.out.println("Back to level select...");
                    game.setScreen(new com.pvz.game.screens.LevelSelectScreen(game));
                    dispose();
                    return;
                }
            }

            // 失败界面的按钮
            if (gameOverUI.isVisible()) {
                int result = gameOverUI.handleClick(mouseX, mouseY);
                if (result == 1) {
                    System.out.println("Restarting game...");
                    game.setScreen(new GameScreen(game, currentLevel, currentSelectedPlants));
                    dispose();
                    return;
                } else if (result == 2) {
                    System.out.println("Back to level select...");
                    game.setScreen(new com.pvz.game.screens.LevelSelectScreen(game));
                    dispose();
                    return;
                }
            }
        }

        int mouseX = Gdx.input.getX();
        int mouseY = Constants.SCREEN_HEIGHT - Gdx.input.getY();
        hoveredCell = gridSystem.screenToGrid(mouseX, mouseY);

        // Plant selection (1-8)
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
            selectedPlantType = 0;
            plantCardBar.deselectAll();
            System.out.println("Selected: Sunflower (Cost: 50)");
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
            selectedPlantType = 1;
            plantCardBar.deselectAll();
            System.out.println("Selected: Peashooter (Cost: 100)");
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) {
            selectedPlantType = 2;
            plantCardBar.deselectAll();
            System.out.println("Selected: Wallnut (Cost: 50)");
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) {
            selectedPlantType = 3;
            plantCardBar.deselectAll();
            System.out.println("Selected: Cherrybomb (Cost: 150)");
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5)) {
            selectedPlantType = 4;
            plantCardBar.deselectAll();
            System.out.println("Selected: Snowpea (Cost: 175)");
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_6)) {
            selectedPlantType = 5;
            plantCardBar.deselectAll();
            System.out.println("Selected: Doublepea (Cost: 200)");
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_7)) {
            selectedPlantType = 6;
            plantCardBar.deselectAll();
            System.out.println("Selected: Potatomine (Cost: 25)");
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_8)) {
            selectedPlantType = 7;
            plantCardBar.deselectAll();
            System.out.println("Selected: Spikeweed (Cost: 100)");
        }

        // Press ESC to deselect
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            selectedPlantType = -1;
            plantCardBar.deselectAll();
            System.out.println("Deselected plant");
        }

        // Left click - collect sun, select card, or plant
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            boolean sunCollected = sunSystem.handleClick(Gdx.input.getX(), Gdx.input.getY());
            if (!sunCollected) {
                int clickedCard = plantCardBar.handleClick(Gdx.input.getX(), Gdx.input.getY(), sunSystem.getSunCount());
                if (clickedCard >= 0) {
                    selectedPlantType = clickedCard;
                } else if (selectedPlantType >= 0) {
                    plantAtHoveredCell();
                }
            }
        }

        // Manual zombie spawning for testing
        if (Gdx.input.isKeyJustPressed(Input.Keys.Z)) {
            int randomRow = (int)(Math.random() * Constants.ROWS);
            float spawnX = Constants.SCREEN_WIDTH + 50;
            zombies.add(new Normalzombie(randomRow, spawnX));
            System.out.println("Spawned Normalzombie at row " + randomRow);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.X)) {
            int randomRow = (int)(Math.random() * Constants.ROWS);
            float spawnX = Constants.SCREEN_WIDTH + 50;
            zombies.add(new Coneheadzombie(randomRow, spawnX));
            System.out.println("Spawned Coneheadzombie at row " + randomRow);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            int randomRow = (int)(Math.random() * Constants.ROWS);
            float spawnX = Constants.SCREEN_WIDTH + 50;
            zombies.add(new Bucketheadzombie(randomRow, spawnX));
            System.out.println("Spawned Bucketheadzombie at row " + randomRow);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.V)) {
            int randomRow = (int)(Math.random() * Constants.ROWS);
            float spawnX = Constants.SCREEN_WIDTH + 50;
            zombies.add(new Footballzombie(randomRow, spawnX));
            System.out.println("Spawned Footballzombie at row " + randomRow);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            int randomRow = (int)(Math.random() * Constants.ROWS);
            float spawnX = Constants.SCREEN_WIDTH + 50;
            zombies.add(new Screendoorzombie(randomRow, spawnX));
            System.out.println("Spawned Screendoorzombie at row " + randomRow);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.N)) {
            int randomRow = (int)(Math.random() * Constants.ROWS);
            float spawnX = Constants.SCREEN_WIDTH + 50;
            zombies.add(new Flagzombie(randomRow, spawnX));
            System.out.println("Spawned Flagzombie at row " + randomRow);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.G)) {
            showGrid = !showGrid;
        }

        /*

        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            sunSystem.addSun(1000);
            System.out.println("Added 1000 sun! Total: " + sunSystem.getSunCount());
        }

         */

        // 按S键切换游戏速度
        if (Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            if (gameSpeed == 1.0f) {
                gameSpeed = 3.0f;
                System.out.println("⚡ Game Speed: 3x");
            } else if (gameSpeed == 3.0f) {
                gameSpeed = 6.0f;
                System.out.println("⚡⚡ Game Speed: 6x");
            } else {
                gameSpeed = 1.0f;
                System.out.println("▶ Game Speed: 1x (Normal)");
            }
        }
    }

    private void plantAtHoveredCell() {
        if (hoveredCell == null) return;

        int col = (int)hoveredCell.x;
        int row = (int)hoveredCell.y;

        if (!gridSystem.isEmpty(row, col)) {
            System.out.println("Cell already occupied!");
            return;
        }

        Plant plant = null;
        int cost = 0;

        switch (selectedPlantType) {
            case 0:
                cost = 50;
                if (sunSystem.canAfford(cost)) {
                    plant = new Sunflower(row, col, gridSystem);
                    System.out.println("Sunflower planted!");
                }
                break;
            case 1:
                cost = 100;
                if (sunSystem.canAfford(cost)) {
                    plant = new Peashooter(row, col, gridSystem);
                    System.out.println("Peashooter planted!");
                }
                break;
            case 2:
                cost = 50;
                if (sunSystem.canAfford(cost)) {
                    plant = new Wallnut(row, col, gridSystem);
                    System.out.println("Wallnut planted!");
                }
                break;
            case 3:
                cost = 150;
                if (sunSystem.canAfford(cost)) {
                    plant = new Cherrybomb(row, col, gridSystem);
                    System.out.println("Cherrybomb planted!");
                }
                break;
            case 4:
                cost = 175;
                if (sunSystem.canAfford(cost)) {
                    plant = new Snowpea(row, col, gridSystem);
                    System.out.println("Snowpea planted!");
                }
                break;
            case 5:
                cost = 200;
                if (sunSystem.canAfford(cost)) {
                    plant = new Doublepea(row, col, gridSystem);
                    System.out.println("Doublepea planted!");
                }
                break;
            case 6:
                cost = 25;
                if (sunSystem.canAfford(cost)) {
                    plant = new Potatomine(row, col, gridSystem);
                    System.out.println("Potatomine planted!");
                }
                break;
            case 7:
                cost = 100;
                if (sunSystem.canAfford(cost)) {
                    plant = new Spikeweed(row, col, gridSystem);
                    System.out.println("Spikeweed planted!");
                }
                break;
        }

        if (plant != null) {
            sunSystem.spend(cost);
            plants.add(plant);
            gridSystem.plantAt(row, col, plant);
        } else if (cost > 0) {
            System.out.println("Not enough sun! Need: " + cost + ", Have: " + sunSystem.getSunCount());
        }
    }

    private void drawGrid() {
        // 删除红色网格线 - 方法保留但不绘制任何内容
    }

    private void drawHoveredCell() {
        int col = (int)hoveredCell.x;
        int row = (int)hoveredCell.y;
        int x = Constants.GRID_OFFSET_X + col * Constants.CELL_WIDTH;
        int y = Constants.GRID_OFFSET_Y + row * Constants.CELL_HEIGHT;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (gridSystem.isEmpty(row, col)) {
            shapeRenderer.setColor(0, 1, 0, 0.3f);
        } else {
            shapeRenderer.setColor(1, 0, 0, 0.3f);
        }
        shapeRenderer.rect(x, y, Constants.CELL_WIDTH, Constants.CELL_HEIGHT);
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    @Override
    public void show() {
        MusicManager.getInstance().playGameMusic();
    }

    @Override
    public void resize(int width, int height) {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        disposed = true;
        MusicManager.getInstance().stopAll();

        try {
            if (shapeRenderer != null) {
                shapeRenderer.dispose();
                shapeRenderer = null;
            }
        } catch (Exception e) {
            System.err.println("Error disposing shapeRenderer: " + e.getMessage());
        }

        try {
            if (background != null) {
                background.dispose();
                background = null;
            }
        } catch (Exception e) {
            System.err.println("Error disposing background: " + e.getMessage());
        }

        try {
            for (Plant plant : plants) {
                if (plant != null) plant.dispose();
            }
            plants.clear();
        } catch (Exception e) {
            System.err.println("Error disposing plants: " + e.getMessage());
        }

        try {
            for (Zombie zombie : zombies) {
                if (zombie != null) zombie.dispose();
            }
            zombies.clear();
        } catch (Exception e) {
            System.err.println("Error disposing zombies: " + e.getMessage());
        }

        try {
            for (Projectile projectile : projectiles) {
                if (projectile != null) projectile.dispose();
            }
            projectiles.clear();
        } catch (Exception e) {
            System.err.println("Error disposing projectiles: " + e.getMessage());
        }

        try {
            for (Sun sun : sunSystem.getSuns()) {
                if (sun != null) sun.dispose();
            }
        } catch (Exception e) {
            System.err.println("Error disposing suns: " + e.getMessage());
        }

        try {
            for (Lawnmower mower : lawnmowers) {
                if (mower != null) mower.dispose();
            }
            lawnmowers.clear();
        } catch (Exception e) {
            System.err.println("Error disposing lawnmowers: " + e.getMessage());
        }

        try {
            if (gameOverUI != null) {
                gameOverUI.dispose();
                gameOverUI = null;
            }
        } catch (Exception e) {
            System.err.println("Error disposing gameOverUI: " + e.getMessage());
        }

        try {
            if (victoryUI != null) {
                victoryUI.dispose();
                victoryUI = null;
            }
        } catch (Exception e) {
            System.err.println("Error disposing victoryUI: " + e.getMessage());
        }

        try {
            if (sunCounterUI != null) {
                sunCounterUI.dispose();
                sunCounterUI = null;
            }
        } catch (Exception e) {
            System.err.println("Error disposing sunCounterUI: " + e.getMessage());
        }

        try {
            if (plantCardBar != null) {
                plantCardBar.dispose();
                plantCardBar = null;
            }
        } catch (Exception e) {
            System.err.println("Error disposing plantCardBar: " + e.getMessage());
        }

        try {
            if (shovelUI != null) {
                shovelUI.dispose();
                shovelUI = null;
            }
        } catch (Exception e) {
            System.err.println("Error disposing shovelUI: " + e.getMessage());
        }

        try {
            if (pauseMenu != null) {
                pauseMenu.dispose();
                pauseMenu = null;
            }
        } catch (Exception e) {
            System.err.println("Error disposing pauseMenu: " + e.getMessage());
        }

        try {
            if (waveProgressUI != null) {
                waveProgressUI.dispose();
                waveProgressUI = null;
            }
        } catch (Exception e) {
            System.err.println("Error disposing waveProgressUI: " + e.getMessage());
        }

        try {
            if (waveAnimationUI != null) {
                waveAnimationUI.dispose();
                waveAnimationUI = null;
            }
        } catch (Exception e) {
            System.err.println("Error disposing waveAnimationUI: " + e.getMessage());
        }

        System.out.println("GameScreen disposed successfully");
    }

    private Level getNextLevel(Level current) {
        int currentId = current.getLevelId();
        switch (currentId) {
            case 1:
                return Level.createLevel2();
            case 2:
                return Level.createLevel3();
            case 3:
                return null;
            default:
                return null;
        }
    }
}