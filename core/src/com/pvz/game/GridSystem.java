package com.pvz.game;

import com.badlogic.gdx.math.Vector2;
import com.pvz.game.entities.Plant;

public class GridSystem {
    private static final int ROWS = 5;
    private static final int COLS = 9;

    private Plant[][] grid;

    public GridSystem() {
        grid = new Plant[ROWS][COLS];
    }

    public boolean isEmpty(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return false;
        }
        return grid[row][col] == null;
    }

    public boolean plantAt(int row, int col, Plant plant) {
        if (isEmpty(row, col)) {
            grid[row][col] = plant;
            return true;
        }
        return false;
    }

    public void removePlant(int row, int col) {
        if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
            grid[row][col] = null;
        }
    }

    // 🆕 添加这个方法
    public Plant getPlantAt(int row, int col) {
        if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
            return grid[row][col];
        }
        return null;
    }

    public Vector2 screenToGrid(float screenX, float screenY) {
        int col = (int) ((screenX - Constants.GRID_OFFSET_X) / Constants.CELL_WIDTH);
        int row = (int) ((screenY - Constants.GRID_OFFSET_Y) / Constants.CELL_HEIGHT);

        if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
            return new Vector2(col, row);
        }
        return null;
    }
}