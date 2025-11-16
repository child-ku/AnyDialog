package pers.goweii.sudoku.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SudokuGame {
    private static final int SIZE = 9;
    private static final int SUB_SIZE = 3;
    private int[][] grid;
    private int[][] solution;
    private int[][] userGrid;
    private List<Move> moves;
    private boolean isGameOver;
    private long startTime;
    private long endTime;
    private boolean isWon;

    public SudokuGame() {
        grid = new int[SIZE][SIZE];
        solution = new int[SIZE][SIZE];
        userGrid = new int[SIZE][SIZE];
        moves = new ArrayList<>();
        isGameOver = false;
        isWon = false;
    }

    public void generateGame(int difficulty) {
        // 生成数独棋盘
        generateSolution();
        copyGrid(solution, grid);
        copyGrid(solution, userGrid);
        
        // 根据难度移除数字
        int cellsToRemove = getCellsToRemove(difficulty);
        Random random = new Random();
        
        while (cellsToRemove > 0) {
            int row = random.nextInt(SIZE);
            int col = random.nextInt(SIZE);
            if (grid[row][col] != 0) {
                grid[row][col] = 0;
                cellsToRemove--;
            }
        }
        
        startTime = System.currentTimeMillis();
    }

    private void generateSolution() {
        // 使用回溯法生成数独解决方案
        fillGrid(solution);
    }

    private boolean fillGrid(int[][] grid) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (grid[row][col] == 0) {
                    for (int num = 1; num <= SIZE; num++) {
                        if (isValidMove(grid, row, col, num)) {
                            grid[row][col] = num;
                            if (fillGrid(grid)) {
                                return true;
                            }
                            grid[row][col] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isValidMove(int[][] grid, int row, int col, int num) {
        // 检查行
        for (int i = 0; i < SIZE; i++) {
            if (grid[row][i] == num) {
                return false;
            }
        }
        
        // 检查列
        for (int i = 0; i < SIZE; i++) {
            if (grid[i][col] == num) {
                return false;
            }
        }
        
        // 检查3x3宫格
        int startRow = row - row % SUB_SIZE;
        int startCol = col - col % SUB_SIZE;
        
        for (int i = 0; i < SUB_SIZE; i++) {
            for (int j = 0; j < SUB_SIZE; j++) {
                if (grid[startRow + i][startCol + j] == num) {
                    return false;
                }
            }
        }
        
        return true;
    }

    public boolean makeMove(int row, int col, int num) {
        if (isGameOver || grid[row][col] != 0) {
            return false;
        }
        
        moves.add(new Move(row, col, userGrid[row][col], num));
        userGrid[row][col] = num;
        
        if (isWin()) {
            endTime = System.currentTimeMillis();
            isGameOver = true;
            isWon = true;
            return true;
        }
        
        return true;
    }

    public boolean undoMove() {
        if (moves.isEmpty() || isGameOver) {
            return false;
        }
        
        Move lastMove = moves.remove(moves.size() - 1);
        userGrid[lastMove.getRow()][lastMove.getCol()] = lastMove.getOldValue();
        
        return true;
    }

    public boolean isWin() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (userGrid[row][col] != solution[row][col]) {
                    return false;
                }
            }
        }
        return true;
    }

    private void copyGrid(int[][] source, int[][] destination) {
        for (int row = 0; row < SIZE; row++) {
            System.arraycopy(source[row], 0, destination[row], 0, SIZE);
        }
    }

    private int getCellsToRemove(int difficulty) {
        // 简单：30-40个空
        // 中等：40-50个空
        // 困难：50-60个空
        Random random = new Random();
        switch (difficulty) {
            case 1: // 简单
                return random.nextInt(11) + 30;
            case 2: // 中等
                return random.nextInt(11) + 40;
            case 3: // 困难
                return random.nextInt(11) + 50;
            default:
                return 40;
        }
    }

    public int[][] getGrid() {
        return grid;
    }

    public int[][] getSolution() {
        return solution;
    }

    public int[][] getUserGrid() {
        return userGrid;
    }

    public List<Move> getMoves() {
        return moves;
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public long getStartTime() {
        return startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public boolean isWon() {
        return isWon;
    }

    public long getElapsedTime() {
        if (isGameOver) {
            return endTime - startTime;
        }
        return System.currentTimeMillis() - startTime;
    }

    public static class Move {
        private int row;
        private int col;
        private int oldValue;
        private int newValue;

        public Move(int row, int col, int oldValue, int newValue) {
            this.row = row;
            this.col = col;
            this.oldValue = oldValue;
            this.newValue = newValue;
        }

        public int getRow() {
            return row;
        }

        public int getCol() {
            return col;
        }

        public int getOldValue() {
            return oldValue;
        }

        public int getNewValue() {
            return newValue;
        }
    }
}
