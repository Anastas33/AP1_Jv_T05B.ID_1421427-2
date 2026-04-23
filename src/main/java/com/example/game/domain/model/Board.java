package com.example.game.domain.model;

import java.util.Arrays;

public class Board {
    private final int[][] grid;
    private final int size;

    public Board(int size) {
        this.size = size;
        this.grid = new int[size][size];
    }

    public Board(int[][] grid) {
        this.size = grid.length;
        this.grid = new int[size][size];
        for (int i = 0; i < size; i++) {
            System.arraycopy(grid[i], 0, this.grid[i], 0, size);
        }
    }

    public int getSize() { return size; }

    public int getCell(int x, int y) {
        if (x < 0 || x >= size || y < 0 || y >= size) throw new IndexOutOfBoundsException();
        return grid[x][y];
    }

    public void setCell(int x, int y, int value) {
        if (x < 0 || x >= size || y < 0 || y >= size) throw new IndexOutOfBoundsException();
        grid[x][y] = value;
    }

    public int[][] getGrid() {
        int[][] copy = new int[size][size];
        for (int i = 0; i < size; i++) {
            System.arraycopy(grid[i], 0, copy[i], 0, size);
        }
        return copy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Board)) return false;
        Board board = (Board) o;
        return Arrays.deepEquals(grid, board.grid);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(grid);
    }
}
