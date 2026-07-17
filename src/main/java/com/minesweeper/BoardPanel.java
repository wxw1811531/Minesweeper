package com.minesweeper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import java.util.Stack;

public class BoardPanel extends JPanel {
    private int rows, cols, mines;
    private Cell[][] cells;
    private int cellSize = 30;
    private boolean firstClick = true;
    private boolean gameOver = false;
    private MinesweeperFrame callbackFrame;
    private int flags = 0;
    private Point mousePos = new Point(0,0);

    private Runnable onLose;
    private java.util.function.Consumer<Integer> onWin;
    private java.util.function.IntConsumer onMinesChanged;

    public BoardPanel(int rows, int cols, int mines, Runnable onLose, java.util.function.Consumer<Integer> onWin, java.util.function.IntConsumer onMinesChanged) {
        this.onLose = onLose;
        this.onWin = onWin;
        this.onMinesChanged = onMinesChanged;
        setFocusable(true);
        resetBoard(rows, cols, mines);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (gameOver) return;
                int r = e.getY() / cellSize;
                int c = e.getX() / cellSize;
                if (r < 0 || r >= BoardPanel.this.rows || c < 0 || c >= BoardPanel.this.cols) return;
                if (SwingUtilities.isRightMouseButton(e)) {
                    toggleFlag(r,c);
                } else if (SwingUtilities.isLeftMouseButton(e)) {
                    revealCell(r,c);
                }
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mousePos.setLocation(e.getPoint());
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mousePos.setLocation(e.getPoint());
            }
        });

        // 快捷键 F 标记
        getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke('F'), "toggleFlagKey");
        getActionMap().put("toggleFlagKey", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int r = mousePos.y / cellSize;
                int c = mousePos.x / cellSize;
                if (r < 0 || r >= BoardPanel.this.rows || c < 0 || c >= BoardPanel.this.cols) return;
                toggleFlag(r,c);
                repaint();
            }
        });
    }

    public void resetBoard(int rows, int cols, int mines) {
        this.rows = rows;
        this.cols = cols;
        this.mines = mines;
        this.cells = new Cell[rows][cols];
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) cells[r][c]=new Cell();
        this.firstClick = true;
        this.gameOver = false;
        this.flags = 0;
        setPreferredSize(new Dimension(cols*cellSize, rows*cellSize));
        onMinesChanged.accept(this.mines - this.flags);
        repaint();
    }

    public int getRows(){return rows;}
    public int getCols(){return cols;}
    public int getMines(){return mines;}
    public int getFlagCount(){return flags;}

    private void placeMines(int avoidR, int avoidC) {
        Random rand = new Random();
        int placed = 0;
        while (placed < mines) {
            int r = rand.nextInt(rows);
            int c = rand.nextInt(cols);
            if (cells[r][c].mine) continue;
            if (r==avoidR && c==avoidC) continue; // 保证第一步安全
            cells[r][c].mine = true;
            placed++;
        }
        // 计算相邻雷数
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) {
            if (cells[r][c].mine) continue;
            int cnt=0;
            for (int dr=-1;dr<=1;dr++) for (int dc=-1;dc<=1;dc++) {
                int nr=r+dr, nc=c+dc;
                if (nr<0||nr>=rows||nc<0||nc>=cols) continue;
                if (cells[nr][nc].mine) cnt++;
            }
            cells[r][c].adjacent = cnt;
        }
    }

    private void revealCell(int r, int c) {
        if (cells[r][c].flagged || cells[r][c].revealed) return;
        if (firstClick) {
            placeMines(r,c);
            firstClick = false;
            // 启动计时器
            Container top = getTopLevelAncestor();
            if (top instanceof MinesweeperFrame) ((MinesweeperFrame) top).startTimer();
        }
        Sound.playSound("click.wav");
        if (cells[r][c].mine) {
            // 踩雷
            cells[r][c].revealed = true;
            gameOver = true;
            revealAllMines();
            onLose.run();
            return;
        }
        floodReveal(r,c);
        if (checkWin()) {
            gameOver = true;
            int usedSeconds = 0;
            Container top = getTopLevelAncestor();
            if (top instanceof MinesweeperFrame) usedSeconds = ((MinesweeperFrame) top).seconds;
            onWin.accept(usedSeconds);
        }
    }

    private void floodReveal(int r, int c) {
        Stack<Point> stack = new Stack<>();
        stack.push(new Point(r,c));
        while (!stack.isEmpty()) {
            Point p = stack.pop();
            int rr = p.x, cc = p.y;
            if (cells[rr][cc].revealed || cells[rr][cc].flagged) continue;
            cells[rr][cc].revealed = true;
            if (cells[rr][cc].adjacent == 0) {
                for (int dr=-1;dr<=1;dr++) for (int dc=-1;dc<=1;dc++) {
                    int nr=rr+dr, nc=cc+dc;
                    if (nr<0||nr>=rows||nc<0||nc>=cols) continue;
                    if (!cells[nr][nc].revealed && !cells[nr][nc].mine) stack.push(new Point(nr,nc));
                }
            }
        }
    }

    private void revealAllMines() {
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) {
            if (cells[r][c].mine) cells[r][c].revealed = true;
        }
        repaint();
    }

    private void toggleFlag(int r, int c) {
        if (cells[r][c].revealed) return;
        cells[r][c].flagged = !cells[r][c].flagged;
        flags += cells[r][c].flagged ? 1 : -1;
        onMinesChanged.accept(mines - flags);
        Sound.playSound("flag.wav");
    }

    private boolean checkWin() {
        int revealedCount = 0;
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) {
            if (!cells[r][c].mine && cells[r][c].revealed) revealedCount++;
        }
        return revealedCount == rows*cols - mines;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        for (int r=0;r<rows;r++) for (int c=0;c<cols;c++) {
            int x = c*cellSize;
            int y = r*cellSize;
            Cell cell = cells[r][c];
            // 背景
            if (cell.revealed) {
                g2.setColor(Color.LIGHT_GRAY);
                g2.fillRect(x,y,cellSize,cellSize);
            } else {
                g2.setColor(new Color(200,200,200));
                g2.fillRect(x,y,cellSize,cellSize);
            }
            // 边框
            g2.setColor(Color.DARK_GRAY);
            g2.drawRect(x,y,cellSize,cellSize);

            if (cell.revealed) {
                if (cell.mine) {
                    g2.setColor(Color.RED);
                    g2.fillOval(x+6,y+6,cellSize-12,cellSize-12);
                } else if (cell.adjacent > 0) {
                    g2.setColor(getNumberColor(cell.adjacent));
                    g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                    String s = String.valueOf(cell.adjacent);
                    FontMetrics fm = g2.getFontMetrics();
                    int tx = x + (cellSize - fm.stringWidth(s))/2;
                    int ty = y + (cellSize - fm.getHeight())/2 + fm.getAscent();
                    g2.drawString(s, tx, ty);
                }
            } else {
                if (cell.flagged) {
                    g2.setColor(Color.BLACK);
                    int[] xs = {x+6, x+6, x+22};
                    int[] ys = {y+22, y+8, y+15};
                    g2.fillPolygon(xs, ys, 3);
                    g2.setColor(Color.RED);
                    g2.fillRect(x+10, y+10, 2, 10);
                }
            }
        }
    }

    private Color getNumberColor(int n) {
        switch (n) {
            case 1: return Color.BLUE;
            case 2: return new Color(0,128,0);
            case 3: return Color.RED;
            case 4: return new Color(0,0,128);
            case 5: return new Color(128,0,0);
            case 6: return new Color(0,128,128);
            case 7: return Color.BLACK;
            case 8: return Color.GRAY;
            default: return Color.BLACK;
        }
    }
}
