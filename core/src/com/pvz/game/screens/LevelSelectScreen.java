package com.pvz.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.pvz.game.Constants;
import com.pvz.game.screens.GameScreen;
import com.pvz.game.PVZGame;
import com.pvz.game.wave.Level;
import com.pvz.game.screens.MenuScreen;
import com.pvz.game.MusicManager;



public class LevelSelectScreen implements Screen {
    private PVZGame game;
    private Texture backgroundTexture;
    private Texture buttonTexture;
    private ShapeRenderer shapeRenderer;

    // 关卡按钮
    private Rectangle level1Button;
    private Rectangle level2Button;
    private Rectangle level3Button;
    private Rectangle backButton;

    public LevelSelectScreen(PVZGame game) {
        this.game = game;
        this.shapeRenderer = new ShapeRenderer();

        // 加载背景
        try {
            backgroundTexture = new Texture(Gdx.files.internal("images/ui/level.jpg"));
            System.out.println("Level select background loaded");
        } catch (Exception e) {
            System.err.println("Failed to load level.jpg: " + e.getMessage());
        }

        // 加载按钮纹理
        try {
            buttonTexture = new Texture(Gdx.files.internal("images/ui/button.png"));
            System.out.println("Button texture loaded");
        } catch (Exception e) {
            System.err.println("Failed to load button.png: " + e.getMessage());
        }

        // 创建3个关卡按钮（居中排列）
        float buttonWidth = 200f;
        float buttonHeight = 80f;
        float centerX = Constants.SCREEN_WIDTH / 2f - buttonWidth / 2f;
        float startY = 400f;
        float spacing = 100f;

        level1Button = new Rectangle(centerX, startY, buttonWidth, buttonHeight);
        level2Button = new Rectangle(centerX, startY - spacing, buttonWidth, buttonHeight);
        level3Button = new Rectangle(centerX, startY - 2 * spacing, buttonWidth, buttonHeight);

        // 返回主菜单按钮（左下角）
        backButton = new Rectangle(50, 50, 180, 60);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 渲染背景（拉伸适应窗口）
        game.batch.begin();
        if (backgroundTexture != null) {
            game.batch.draw(backgroundTexture, 0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        }

        // 渲染标题
        game.font.getData().setScale(2f);
        game.font.setColor(1f, 1f, 1f, 1f);
        String title = "Select Level";
        game.font.draw(game.batch, title, Constants.SCREEN_WIDTH / 2f - 80, 600);
        game.font.getData().setScale(1f);
        game.batch.end();

        // 渲染按钮
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // 关卡1按钮
        shapeRenderer.setColor(0.2f, 0.8f, 0.2f, 0.8f);
        shapeRenderer.rect(level1Button.x, level1Button.y, level1Button.width, level1Button.height);

        // 关卡2按钮
        shapeRenderer.setColor(0.8f, 0.6f, 0.2f, 0.8f);
        shapeRenderer.rect(level2Button.x, level2Button.y, level2Button.width, level2Button.height);

        // 关卡3按钮
        shapeRenderer.setColor(0.8f, 0.2f, 0.2f, 0.8f);
        shapeRenderer.rect(level3Button.x, level3Button.y, level3Button.width, level3Button.height);

        shapeRenderer.end();

        // 渲染按钮文字
        game.batch.begin();
        game.font.getData().setScale(1.5f);
        game.font.setColor(1f, 1f, 1f, 1f);
        game.font.draw(game.batch, "Level 1", level1Button.x + 60, level1Button.y + 50);
        game.font.draw(game.batch, "Level 2", level2Button.x + 60, level2Button.y + 50);
        game.font.draw(game.batch, "Level 3", level3Button.x + 60, level3Button.y + 50);
        game.font.getData().setScale(1f);

        // 渲染返回主菜单按钮
        if (buttonTexture != null) {
            game.batch.draw(buttonTexture, backButton.x, backButton.y, backButton.width, backButton.height);
        }
        game.font.getData().setScale(1.2f);
        game.font.draw(game.batch, "BACK", backButton.x + 20, backButton.y + 38);
        game.font.getData().setScale(1f);

        game.batch.end();

        handleInput();
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            int mouseX = Gdx.input.getX();
            int mouseY = Constants.SCREEN_HEIGHT - Gdx.input.getY();

            // 检查返回主菜单按钮
            if (backButton.contains(mouseX, mouseY)) {
                System.out.println("Returning to main menu");
                game.setScreen(new MenuScreen(game));
                dispose();
                return;
            }

            if (level1Button.contains(mouseX, mouseY)) {
                System.out.println("Selected Level 1");
                game.setScreen(new PlantSelectScreen(game, Level.createLevel1()));
                dispose();
            } else if (level2Button.contains(mouseX, mouseY)) {
                System.out.println("Selected Level 2");
                game.setScreen(new PlantSelectScreen(game, Level.createLevel2()));
                dispose();
            } else if (level3Button.contains(mouseX, mouseY)) {
                System.out.println("Selected Level 3");
                game.setScreen(new PlantSelectScreen(game, Level.createLevel3()));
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
    }
}