package com.minesweeper;

import java.util.Random;

public class GameLogic {
    public static void placeMinesAndCompute(Cell[][] cells, int mines, int avoidR, int avoidC, Random rand) {
        int rows = cells.length;
        int cols = cells[0].length;
        // clear
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) {
            cells[r][c].mine = false;
            cells[r][c].adjacent = 0;
            cells[r][c].revealed = false;
            cells[r][c].flagged = false;
        }
        int placed = 0;
        while (placed < mines) {
            int r = rand.nextInt(rows);
            int c = rand.nextInt(cols);
            if (cells[r][c].mine) continue;
            if (r==avoidR && c==avoidC) continue;
            cells[r][c].mine = true;
            placed++;
        }
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) {
            if (cells[r][c].mine) continue;
            int cnt = 0;
            for (int dr=-1; dr<=1; dr++) for (int dc=-1; dc<=1; dc++) {
                int nr=r+dr, nc=c+dc;
                if (nr<0||nr>=rows||nc<0||nc>=cols) continue;
                if (cells[nr][nc].mine) cnt++;
            }
            cells[r][c].adjacent = cnt;
        }
    }

    public static boolean checkWin(Cell[][] cells, int mines) {
        int rows = cells.length;
        int cols = cells[0].length;
        int revealedCount = 0;
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) {
            if (!cells[r][c].mine && cells[r][c].revealed) revealedCount++;
        }
        return revealedCount == rows*cols - mines;
    }
}
