package com.pvz.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.pvz.game.Constants;
import com.pvz.game.PVZGame;
import com.pvz.game.almanac.AlmanacData;
import com.pvz.game.almanac.AlmanacEntry;
import com.pvz.game.MusicManager;



public class AlmanacScreen implements Screen {
    private PVZGame game;
    private ShapeRenderer shapeRenderer;
    private Texture backgroundTexture;

    private Rectangle plantButton;
    private Rectangle zombieButton;
    private Rectangle backButton;

    private Array<Rectangle> entryButtons;
    private Array<Texture> entryTextures;

    private String currentType; // "plant" or "zombie"
    private Array<AlmanacEntry> currentEntries;
    private int selectedIndex;
    private Texture selectedTexture;

    public AlmanacScreen(PVZGame game) {
        this.game = game;
        this.shapeRenderer = new ShapeRenderer();
        this.entryButtons = new Array<>();
        this.entryTextures = new Array<>();

        // 加载背景
        try {
            backgroundTexture = new Texture(Gdx.files.internal("images/background.jpg"));
        } catch (Exception e) {
            System.err.println("Failed to load almanac background: " + e.getMessage());
        }

        // 左上角切换按钮
        plantButton = new Rectangle(50, 560, 120, 50);
        zombieButton = new Rectangle(180, 560, 120, 50);

        // 返回按钮
        backButton = new Rectangle(50, 30, 120, 50);

        // 默认显示植物
        currentType = "plant";
        loadEntries();
    }

    private void loadEntries() {
        // 清理旧数据
        for (Texture tex : entryTextures) {
            if (tex != null) tex.dispose();
        }
        entryTextures.clear();
        entryButtons.clear();

        // 加载数据
        if (currentType.equals("plant")) {
            currentEntries = AlmanacData.getPlants();
        } else {
            currentEntries = AlmanacData.getZombies();
        }

        // 创建左侧列表按钮（2列）
        float buttonWidth = 70;
        float buttonHeight = 70;
        float startX = 50;
        float startY = 450;
        float spacingX = 80;
        float spacingY = 80;

        for (int i = 0; i < currentEntries.size; i++) {
            int col = i % 2;
            int row = i / 2;
            float x = startX + col * spacingX;
            float y = startY - row * spacingY;

            entryButtons.add(new Rectangle(x, y, buttonWidth, buttonHeight));

            // 加载缩略图
            try {
                Texture tex = new Texture(Gdx.files.internal(currentEntries.get(i).getImagePath()));
                entryTextures.add(tex);
            } catch (Exception e) {
                entryTextures.add(null);
                System.err.println("Failed to load: " + currentEntries.get(i).getImagePath());
            }
        }

        // 默认选中第一个
        selectedIndex = 0;
        loadSelectedTexture();
    }

    private void loadSelectedTexture() {
        if (selectedTexture != null) {
            selectedTexture.dispose();
        }
        try {
            selectedTexture = new Texture(Gdx.files.internal(currentEntries.get(selectedIndex).getImagePath()));
        } catch (Exception e) {
            selectedTexture = null;
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.begin();

        // 绘制背景
        if (backgroundTexture != null) {
            game.batch.draw(backgroundTexture, 0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        }

        // 绘制标题
        game.font.getData().setScale(2.5f);
        game.font.setColor(1f, 1f, 1f, 1f);
        game.font.draw(game.batch, "Almanac", 450, 600);
        game.font.getData().setScale(1f);

        game.batch.end();

        // 绘制按钮
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // 切换按钮
        if (currentType.equals("plant")) {
            shapeRenderer.setColor(0.2f, 0.8f, 0.2f, 0.9f);
        } else {
            shapeRenderer.setColor(0.5f, 0.5f, 0.5f, 0.7f);
        }
        shapeRenderer.rect(plantButton.x, plantButton.y, plantButton.width, plantButton.height);

        if (currentType.equals("zombie")) {
            shapeRenderer.setColor(0.8f, 0.2f, 0.2f, 0.9f);
        } else {
            shapeRenderer.setColor(0.5f, 0.5f, 0.5f, 0.7f);
        }
        shapeRenderer.rect(zombieButton.x, zombieButton.y, zombieButton.width, zombieButton.height);

        // 返回按钮
        shapeRenderer.setColor(0.3f, 0.3f, 0.8f, 0.8f);
        shapeRenderer.rect(backButton.x, backButton.y, backButton.width, backButton.height);

        // 左侧列表按钮
        for (int i = 0; i < entryButtons.size; i++) {
            Rectangle btn = entryButtons.get(i);
            if (i == selectedIndex) {
                shapeRenderer.setColor(1f, 1f, 0f, 0.5f);
            } else {
                shapeRenderer.setColor(0.3f, 0.3f, 0.3f, 0.7f);
            }
            shapeRenderer.rect(btn.x, btn.y, btn.width, btn.height);
        }

        // 右侧详情框
        shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 0.8f);
        shapeRenderer.rect(350, 100, 700, 450);

        shapeRenderer.end();

        // 绘制文字和图片
        game.batch.begin();

        game.font.getData().setScale(1.3f);
        game.font.draw(game.batch, "Plants", plantButton.x + 20, plantButton.y + 32);
        game.font.draw(game.batch, "Zombies", zombieButton.x + 10, zombieButton.y + 32);
        game.font.getData().setScale(1f);
        game.font.draw(game.batch, "Back", backButton.x + 30, backButton.y + 32);

        // 绘制左侧缩略图
        for (int i = 0; i < entryButtons.size; i++) {
            Rectangle btn = entryButtons.get(i);
            Texture tex = entryTextures.get(i);
            if (tex != null) {
                game.batch.draw(tex, btn.x + 5, btn.y + 5, btn.width - 10, btn.height - 10);
            }
        }

        // 绘制右侧详细信息
        if (selectedIndex >= 0 && selectedIndex < currentEntries.size) {
            AlmanacEntry entry = currentEntries.get(selectedIndex);

            // 名字
            game.font.getData().setScale(2f);
            game.font.setColor(1f, 1f, 1f, 1f);
            game.font.draw(game.batch, entry.getName(), 400, 520);

            // 图片
            if (selectedTexture != null) {
                game.batch.draw(selectedTexture, 450, 320, 150, 150);
            }

            // 描述
            game.font.getData().setScale(1.2f);
            game.font.setColor(0.9f, 0.9f, 0.9f, 1f);

            // 自动换行
            String desc = entry.getDescription();
            String[] words = desc.split(" ");
            StringBuilder line = new StringBuilder();
            float y = 280;
            float maxWidth = 600;

            for (String word : words) {
                String testLine = line + word + " ";
                float width = game.font.getData().getGlyph(testLine.charAt(0)).width * testLine.length() * 1.2f;

                if (width > maxWidth && line.length() > 0) {
                    game.font.draw(game.batch, line.toString(), 400, y);
                    y -= 30;
                    line = new StringBuilder(word + " ");
                } else {
                    line.append(word).append(" ");
                }
            }
            if (line.length() > 0) {
                game.font.draw(game.batch, line.toString(), 400, y);
            }

            game.font.getData().setScale(1f);
        }

        game.batch.end();

        handleInput();
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            int mouseX = Gdx.input.getX();
            int mouseY = Constants.SCREEN_HEIGHT - Gdx.input.getY();

            // 切换植物/僵尸
            if (plantButton.contains(mouseX, mouseY)) {
                if (!currentType.equals("plant")) {
                    currentType = "plant";
                    loadEntries();
                }
            } else if (zombieButton.contains(mouseX, mouseY)) {
                if (!currentType.equals("zombie")) {
                    currentType = "zombie";
                    loadEntries();
                }
            } else if (backButton.contains(mouseX, mouseY)) {
                game.setScreen(new MenuScreen(game));
                dispose();
            } else {
                // 点击列表项
                for (int i = 0; i < entryButtons.size; i++) {
                    if (entryButtons.get(i).contains(mouseX, mouseY)) {
                        selectedIndex = i;
                        loadSelectedTexture();
                        break;
                    }
                }
            }
        }
    }

    @Override
    public void show() {
        MusicManager.getInstance().playStartMusic();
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
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
        for (Texture tex : entryTextures) {
            if (tex != null) tex.dispose();
        }
        if (selectedTexture != null) {
            selectedTexture.dispose();
        }
    }
}