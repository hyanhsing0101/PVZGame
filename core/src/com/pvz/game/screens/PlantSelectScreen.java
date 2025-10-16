package com.pvz.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.pvz.game.Constants;
import com.pvz.game.screens.GameScreen;
import com.pvz.game.PVZGame;
import com.pvz.game.wave.Level;
import com.pvz.game.MusicManager;



public class PlantSelectScreen implements Screen {
    private PVZGame game;
    private Level selectedLevel;
    private Texture backgroundTexture;
    private Texture buttonTexture;
    private ShapeRenderer shapeRenderer;

    // 所有植物信息
    private static class PlantInfo {
        String name;
        String texturePath;
        int cost;
        Texture texture;
        TextureRegion croppedRegion;
        Rectangle bounds;

        public PlantInfo(String name, String texturePath, int cost) {
            this.name = name;
            this.texturePath = texturePath;
            this.cost = cost;
        }
    }

    private Array<PlantInfo> allPlants;
    private Array<Integer> selectedPlantIndices;  // 已选中的植物索引（最多7个）
    private Rectangle[] slots;  // 7个卡槽
    private Rectangle startButton;  // 开始按钮
    private Rectangle backButton;   // 返回按钮

    public PlantSelectScreen(PVZGame game, Level level) {
        this.game = game;
        this.selectedLevel = level;
        this.shapeRenderer = new ShapeRenderer();
        this.selectedPlantIndices = new Array<>();

        // 加载背景
        try {
            backgroundTexture = new Texture(Gdx.files.internal("images/ui/level.jpg"));
            System.out.println("Plant selection background loaded");
        } catch (Exception e) {
            System.err.println("Failed to load level.jpg: " + e.getMessage());
        }

        // 加载按钮纹理
        try {
            buttonTexture = new Texture(Gdx.files.internal("images/ui/button.png"));
        } catch (Exception e) {
            System.err.println("Failed to load button.png: " + e.getMessage());
        }

        // 初始化所有植物
        initPlants();

        // 创建7个卡槽（中间区域）
        slots = new Rectangle[7];
        float slotSize = 70f;
        float slotSpacing = 10f;
        float slotStartX = Constants.SCREEN_WIDTH / 2f - (7 * slotSize + 6 * slotSpacing) / 2f;
        float slotY = 500f;

        for (int i = 0; i < 7; i++) {
            slots[i] = new Rectangle(slotStartX + i * (slotSize + slotSpacing), slotY, slotSize, slotSize);
        }

        // 创建开始按钮
        startButton = new Rectangle(Constants.SCREEN_WIDTH / 2f - 100, 50, 200, 60);

        // 创建返回按钮（左下角）
        backButton = new Rectangle(50, 500, 150, 60);
    }

    private void initPlants() {
        allPlants = new Array<>();

        // 添加8种植物
        allPlants.add(new PlantInfo("Sunflower", "images/plants/sunflower.png", 50));
        allPlants.add(new PlantInfo("Peashooter", "images/plants/peashooter.png", 100));
        allPlants.add(new PlantInfo("Wallnut", "images/plants/wallnut.png", 50));
        allPlants.add(new PlantInfo("Cherrybomb", "images/plants/cherrybomb.png", 150));
        allPlants.add(new PlantInfo("Snowpea", "images/plants/snowpea.png", 175));
        allPlants.add(new PlantInfo("Doublepea", "images/plants/doublepea.png", 200));
        allPlants.add(new PlantInfo("Potatomine", "images/plants/potatomine.png", 25));
        allPlants.add(new PlantInfo("Spikeweed", "images/plants/spikeweed.png", 100));

        // 加载植物纹理并裁剪（左侧显示）
        float plantSize = 70f;
        float plantStartX = 50f;
        float plantStartY = 400f;
        float plantSpacing = 40f;

        for (int i = 0; i < allPlants.size; i++) {
            PlantInfo plant = allPlants.get(i);
            try {
                plant.texture = new Texture(Gdx.files.internal(plant.texturePath));

                // 裁剪中间正方形
                int texWidth = plant.texture.getWidth();
                int texHeight = plant.texture.getHeight();
                int cropSize = Math.min(texWidth, texHeight);
                int cropX = (texWidth - cropSize) / 2;
                int cropY = (texHeight - cropSize) / 2;
                plant.croppedRegion = new TextureRegion(plant.texture, cropX, cropY, cropSize, cropSize);

                // 设置位置（左侧2列排列）
                int col = i % 2;
                int row = i / 2;
                float x = plantStartX + col * (plantSize + plantSpacing);
                float y = plantStartY - row * (plantSize + plantSpacing);
                plant.bounds = new Rectangle(x, y, plantSize, plantSize);
            } catch (Exception e) {
                System.err.println("Failed to load plant: " + plant.texturePath);
            }
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.begin();

        // 渲染背景
        if (backgroundTexture != null) {
            game.batch.draw(backgroundTexture, 0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        }

        // 渲染标题
        game.font.getData().setScale(1.8f);
        game.font.setColor(1f, 1f, 1f, 1f);
        game.font.draw(game.batch, "Choose Your Plants (" + selectedPlantIndices.size + "/7)",
                Constants.SCREEN_WIDTH / 2f - 150, 600);
        game.font.getData().setScale(1f);

        // 渲染左侧所有植物
        for (int i = 0; i < allPlants.size; i++) {
            PlantInfo plant = allPlants.get(i);
            if (plant.croppedRegion != null) {
                // 如果已选中，变暗
                if (selectedPlantIndices.contains(i, false)) {
                    game.batch.setColor(0.5f, 0.5f, 0.5f, 1f);
                }
                game.batch.draw(plant.croppedRegion, plant.bounds.x, plant.bounds.y,
                        plant.bounds.width, plant.bounds.height);
                game.batch.setColor(1f, 1f, 1f, 1f);

                // 显示名称和消耗
                game.font.getData().setScale(1f);
                game.font.draw(game.batch, plant.name, plant.bounds.x, plant.bounds.y - 5);
                game.font.draw(game.batch, "Sun: " + plant.cost, plant.bounds.x, plant.bounds.y - 20);
                game.font.getData().setScale(1f);
            }
        }

        game.batch.end();

        // 渲染中间7个卡槽
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < slots.length; i++) {
            if (i < selectedPlantIndices.size) {
                shapeRenderer.setColor(0.3f, 0.8f, 0.3f, 0.6f);  // 已填充
            } else {
                shapeRenderer.setColor(0.3f, 0.3f, 0.3f, 0.6f);  // 空槽
            }
            shapeRenderer.rect(slots[i].x, slots[i].y, slots[i].width, slots[i].height);
        }
        shapeRenderer.end();

        // 渲染槽位里的植物
        game.batch.begin();
        for (int i = 0; i < selectedPlantIndices.size; i++) {
            int plantIndex = selectedPlantIndices.get(i);
            PlantInfo plant = allPlants.get(plantIndex);
            if (plant.croppedRegion != null) {
                game.batch.draw(plant.croppedRegion, slots[i].x + 5, slots[i].y + 5,
                        slots[i].width - 10, slots[i].height - 10);
            }
        }

        // 渲染返回按钮
        if (buttonTexture != null) {
            game.batch.draw(buttonTexture, backButton.x, backButton.y, backButton.width, backButton.height);
        }
        game.font.getData().setScale(1.2f);
        game.font.draw(game.batch, "Back", backButton.x + 45, backButton.y + 38);
        game.font.getData().setScale(1f);

        game.batch.end();

        // 渲染右侧僵尸信息
        game.batch.begin();
        game.font.getData().setScale(1.2f);
        game.font.draw(game.batch, "Enemy Info:", Constants.SCREEN_WIDTH - 200, 500);
        game.font.getData().setScale(0.8f);
        game.font.draw(game.batch, selectedLevel.getName(), Constants.SCREEN_WIDTH - 200, 470);
        game.font.draw(game.batch, "Waves: " + selectedLevel.getWaves().size, Constants.SCREEN_WIDTH - 200, 450);

        // 显示僵尸种类
        game.font.draw(game.batch, "Zombies:", Constants.SCREEN_WIDTH - 200, 420);
        game.font.draw(game.batch, "- Normal", Constants.SCREEN_WIDTH - 190, 400);
        game.font.draw(game.batch, "- Conehead", Constants.SCREEN_WIDTH - 190, 380);
        game.font.draw(game.batch, "- Buckethead", Constants.SCREEN_WIDTH - 190, 360);
        game.font.draw(game.batch, "- Football", Constants.SCREEN_WIDTH - 190, 340);
        game.font.getData().setScale(1f);

        game.batch.end();

        // 渲染开始按钮
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (selectedPlantIndices.size == 7) {
            shapeRenderer.setColor(0.2f, 0.8f, 0.2f, 0.9f);  // 绿色（可点击）
        } else {
            shapeRenderer.setColor(0.5f, 0.5f, 0.5f, 0.5f);  // 灰色（不可点击）
        }
        shapeRenderer.rect(startButton.x, startButton.y, startButton.width, startButton.height);
        shapeRenderer.end();

        game.batch.begin();
        game.font.getData().setScale(1.5f);
        game.font.setColor(1f, 1f, 1f, 1f);
        game.font.draw(game.batch, "START!", startButton.x + 55, startButton.y + 40);
        game.font.getData().setScale(1f);
        game.batch.end();

        handleInput();
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            int mouseX = Gdx.input.getX();
            int mouseY = Constants.SCREEN_HEIGHT - Gdx.input.getY();

            // 检查返回按钮
            if (backButton.contains(mouseX, mouseY)) {
                System.out.println("Returning to level select...");
                game.setScreen(new LevelSelectScreen(game));
                dispose();
                return;
            }

            // 点击植物选择/取消
            for (int i = 0; i < allPlants.size; i++) {
                PlantInfo plant = allPlants.get(i);
                if (plant.bounds.contains(mouseX, mouseY)) {
                    if (selectedPlantIndices.contains(i, false)) {
                        // 取消选择
                        selectedPlantIndices.removeValue(i, false);
                        System.out.println("Deselected: " + plant.name);
                    } else if (selectedPlantIndices.size < 7) {
                        // 选择
                        selectedPlantIndices.add(i);
                        System.out.println("Selected: " + plant.name);
                    }
                    return;
                }
            }

            // 点击卡槽移除
            for (int i = 0; i < slots.length; i++) {
                if (i < selectedPlantIndices.size && slots[i].contains(mouseX, mouseY)) {
                    int removedIndex = selectedPlantIndices.get(i);
                    selectedPlantIndices.removeIndex(i);
                    System.out.println("Removed: " + allPlants.get(removedIndex).name);
                    return;
                }
            }

            // 点击开始按钮
            if (startButton.contains(mouseX, mouseY) && selectedPlantIndices.size == 7) {
                System.out.println("Starting game with selected plants!");
                game.setScreen(new GameScreen(game, selectedLevel, selectedPlantIndices));
                dispose();
            }
        }
    }

    @Override
    public void show() {
        MusicManager.getInstance().playSelectMusic();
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
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }
        if (buttonTexture != null) {
            buttonTexture.dispose();
        }
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
        for (PlantInfo plant : allPlants) {
            if (plant.texture != null) {
                plant.texture.dispose();
            }
        }
    }
}