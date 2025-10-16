package com.pvz.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.pvz.game.Constants;
import com.pvz.game.MusicManager;
import com.pvz.game.PVZGame;

public class MenuScreen implements Screen {
    private PVZGame game;
    private Texture backgroundTexture;
    private Texture buttonTexture;
    private Texture paperTexture;
    private ShapeRenderer shapeRenderer;

    private Rectangle startButton;
    private Rectangle almanacButton;
    private Rectangle exitButton;
    private Rectangle creditsButton;

    private boolean showPaper;
    private float paperTimer;

    public MenuScreen(PVZGame game) {
        this.game = game;
        this.shapeRenderer = new ShapeRenderer();

        // 加载背景
        try {
            backgroundTexture = new Texture(Gdx.files.internal("images/background.jpg"));
        } catch (Exception e) {
            System.err.println("Failed to load menu background: " + e.getMessage());
        }

        // 加载按钮纹理
        try {
            buttonTexture = new Texture(Gdx.files.internal("images/ui/button.png"));
        } catch (Exception e) {
            System.err.println("Failed to load button texture: " + e.getMessage());
        }

        // 加载制作人员纸张
        try {
            paperTexture = new Texture(Gdx.files.internal("images/paper.png"));
        } catch (Exception e) {
            System.err.println("Failed to load paper.png: " + e.getMessage());
        }

        // 创建按钮
        float buttonWidth = 240f;
        float buttonHeight = 80f;
        float centerX = Constants.SCREEN_WIDTH / 2f - buttonWidth / 2f;

        startButton = new Rectangle(centerX, 340, buttonWidth, buttonHeight);
        almanacButton = new Rectangle(centerX, 240, buttonWidth, buttonHeight);
        exitButton = new Rectangle(centerX, 140, buttonWidth, buttonHeight);
        creditsButton = new Rectangle(50, 50, 120, 60);

        showPaper = false;
        paperTimer = 0;
    }

    @Override
    public void render(float delta) {
        // 更新paper显示时间
        if (showPaper) {
            paperTimer += delta;
            if (paperTimer >= 5.0f) {
                showPaper = false;
                paperTimer = 0;
            }
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.begin();

        // 绘制背景
        if (backgroundTexture != null) {
            game.batch.draw(backgroundTexture, 0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        }

        // 绘制标题
        game.font.getData().setScale(3f);
        game.font.setColor(1f, 1f, 1f, 1f);
        String title = "Plants vs Zombies";
        game.font.draw(game.batch, title, Constants.SCREEN_WIDTH / 2f - 200, 520);
        game.font.getData().setScale(1f);

        game.batch.end();

        // 绘制按钮
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // 开始游戏按钮
        shapeRenderer.setColor(0.2f, 0.8f, 0.2f, 0.8f);
        shapeRenderer.rect(startButton.x, startButton.y, startButton.width, startButton.height);

        // 图鉴按钮
        shapeRenderer.setColor(0.8f, 0.6f, 0.2f, 0.8f);
        shapeRenderer.rect(almanacButton.x, almanacButton.y, almanacButton.width, almanacButton.height);

        // 退出按钮
        shapeRenderer.setColor(0.8f, 0.2f, 0.2f, 0.8f);
        shapeRenderer.rect(exitButton.x, exitButton.y, exitButton.width, exitButton.height);

        // 制作人员按钮
        shapeRenderer.setColor(0.6f, 0.4f, 0.8f, 0.8f);
        shapeRenderer.rect(creditsButton.x, creditsButton.y, creditsButton.width, creditsButton.height);

        shapeRenderer.end();

        // 绘制按钮文字
        game.batch.begin();
        game.font.getData().setScale(1.8f);
        game.font.setColor(1f, 1f, 1f, 1f);
        game.font.draw(game.batch, "START", startButton.x + 70, startButton.y + 50);
        game.font.draw(game.batch, "ALMANAC", almanacButton.x + 45, almanacButton.y + 50);
        game.font.draw(game.batch, "QUIT", exitButton.x + 75, exitButton.y + 50);

        game.font.getData().setScale(1.2f);
        game.font.draw(game.batch, "Credits", creditsButton.x + 15, creditsButton.y + 38);
        game.font.getData().setScale(1f);

        // 如果要显示paper，绘制在最上层
        if (showPaper && paperTexture != null) {
            game.batch.end();

            // 绘制半透明黑色背景
            Gdx.gl.glEnable(GL20.GL_BLEND);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0, 0, 0, 0.7f);
            shapeRenderer.rect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
            shapeRenderer.end();

            game.batch.begin();

            // 居中显示paper图片
            float paperWidth = 600;
            float paperHeight = 400;
            float paperX = (Constants.SCREEN_WIDTH - paperWidth) / 2f;
            float paperY = (Constants.SCREEN_HEIGHT - paperHeight) / 2f;

            game.batch.draw(paperTexture, paperX, paperY, paperWidth, paperHeight);
        }

        game.batch.end();

        handleInput();
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            int mouseX = Gdx.input.getX();
            int mouseY = Constants.SCREEN_HEIGHT - Gdx.input.getY();

            // 如果paper显示中，点击任意位置关闭
            if (showPaper) {
                showPaper = false;
                paperTimer = 0;
                return;
            }

            if (startButton.contains(mouseX, mouseY)) {
                System.out.println("Starting game...");
                game.setScreen(new LevelSelectScreen(game));
                dispose();
            } else if (almanacButton.contains(mouseX, mouseY)) {
                System.out.println("Opening almanac...");
                game.setScreen(new AlmanacScreen(game));
                dispose();
            } else if (creditsButton.contains(mouseX, mouseY)) {
                System.out.println("Showing credits...");
                showPaper = true;
                paperTimer = 0;
            } else if (exitButton.contains(mouseX, mouseY)) {
                System.out.println("Exiting game...");
                Gdx.app.exit();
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
        if (buttonTexture != null) {
            buttonTexture.dispose();
        }
        if (paperTexture != null) {
            paperTexture.dispose();
        }
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
    }
}