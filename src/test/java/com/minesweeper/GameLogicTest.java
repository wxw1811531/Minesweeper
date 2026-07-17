package com.minesweeper;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class GameLogicTest {
    @Test
    public void testPlaceMinesAvoidsFirstClick() {
        int rows=9, cols=9, mines=10;
        Cell[][] cells = new Cell[rows][cols];
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) cells[r][c]=new Cell();
        GameLogic.placeMinesAndCompute(cells, mines, 4,4, new Random(123));
        assertFalse(cells[4][4].mine, "首次点击位置不应为雷");
    }

    @Test
    public void testMineCount() {
        int rows=9, cols=9, mines=10;
        Cell[][] cells = new Cell[rows][cols];
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) cells[r][c]=new Cell();
        GameLogic.placeMinesAndCompute(cells, mines, 0,0, new Random(42));
        int cnt=0;
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) if (cells[r][c].mine) cnt++;
        assertEquals(mines, cnt);
    }

    @Test
    public void testAdjacentCountsAreConsistent() {
        int rows=5, cols=5, mines=5;
        Cell[][] cells = new Cell[rows][cols];
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) cells[r][c]=new Cell();
        GameLogic.placeMinesAndCompute(cells, mines, 2,2, new Random(7));
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) {
            if (cells[r][c].mine) continue;
            int calc=0;
            for (int dr=-1; dr<=1; dr++) for (int dc=-1; dc<=1; dc++) {
                int nr=r+dr, nc=c+dc;
                if (nr<0||nr>=rows||nc<0||nc>=cols) continue;
                if (cells[nr][nc].mine) calc++;
            }
            assertEquals(calc, cells[r][c].adjacent);
        }
    }
}
