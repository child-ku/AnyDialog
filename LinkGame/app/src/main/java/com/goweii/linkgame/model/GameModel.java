package com.goweii.linkgame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameModel {
    private static final int ROW = 8;
    private static final int COL = 8;
    private static final int TOTAL = ROW * COL;
    private static final int EMPTY = -1;

    private int[][] grid;
    private List<Integer> selected;

    public GameModel() {
        grid = new int[ROW][COL];
        selected = new ArrayList<>();
        initGrid();
    }

    private void initGrid() {
        // 创建配对的图标数组
        List<Integer> icons = new ArrayList<>();
        int totalPairs = TOTAL / 2;
        for (int i = 0; i < totalPairs; i++) {
            icons.add(i % 10); // 使用10种不同的图标
            icons.add(i % 10);
        }
        // 打乱图标顺序
        Collections.shuffle(icons);
        // 填充到网格中
        int index = 0;
        for (int i = 0; i < ROW; i++) {
            for (int j = 0; j < COL; j++) {
                grid[i][j] = icons.get(index++);
            }
        }
    }

    public int getItem(int position) {
        int row = position / COL;
        int col = position % COL;
        return grid[row][col];
    }

    public int getTotalCount() {
        return TOTAL;
    }

    public boolean select(int position) {
        int row = position / COL;
        int col = position % COL;
        if (grid[row][col] == EMPTY) {
            return false;
        }

        if (selected.size() == 0) {
            selected.add(position);
            return false;
        } else if (selected.size() == 1) {
            int firstPosition = selected.get(0);
            if (firstPosition == position) {
                selected.clear();
                return false;
            }
            selected.add(position);
            // 检查是否可以消除
            if (canEliminate(firstPosition, position)) {
                // 消除两个方块
                eliminate(firstPosition);
                eliminate(position);
                selected.clear();
                return true;
            } else {
                // 不能消除，清除选择
                selected.clear();
                return false;
            }
        }
        return false;
    }

    private boolean canEliminate(int pos1, int pos2) {
        // 简单的连连看消除逻辑，这里只实现基本的直接相邻或中间有一个空格的情况
        // 实际需要更复杂的路径查找算法
        int row1 = pos1 / COL;
        int col1 = pos1 % COL;
        int row2 = pos2 / COL;
        int col2 = pos2 % COL;

        // 检查是否是相同的图标
        if (grid[row1][col1] != grid[row2][col2]) {
            return false;
        }

        // 检查是否在同一行
        if (row1 == row2) {
            // 检查中间是否有障碍物
            int minCol = Math.min(col1, col2);
            int maxCol = Math.max(col1, col2);
            boolean clear = true;
            for (int i = minCol + 1; i < maxCol; i++) {
                if (grid[row1][i] != EMPTY) {
                    clear = false;
                    break;
                }
            }
            return clear;
        }

        // 检查是否在同一列
        if (col1 == col2) {
            // 检查中间是否有障碍物
            int minRow = Math.min(row1, row2);
            int maxRow = Math.max(row1, row2);
            boolean clear = true;
            for (int i = minRow + 1; i < maxRow; i++) {
                if (grid[i][col1] != EMPTY) {
                    clear = false;
                    break;
                }
            }
            return clear;
        }

        return false;
    }

    private void eliminate(int position) {
        int row = position / COL;
        int col = position % COL;
        grid[row][col] = EMPTY;
    }

    public boolean isGameOver() {
        // 检查是否所有方块都已消除
        for (int i = 0; i < ROW; i++) {
            for (int j = 0; j < COL; j++) {
                if (grid[i][j] != EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }
}