package com.minesweeper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MinesweeperFrame extends JFrame {
    private BoardPanel boardPanel;
    private JLabel timerLabel;
    private JLabel minesLabel;
    private Timer gameTimer;
    private int seconds = 0;

    public MinesweeperFrame() {
        setTitle("扫雷");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel top = new JPanel();
        top.setLayout(new FlowLayout(FlowLayout.LEFT));

        String[] difficulties = {"初级 (9x9, 10雷)", "中级 (16x16, 40雷)", "高级 (16x30, 99雷)"};
        JComboBox<String> difficultyCombo = new JComboBox<>(difficulties);
        top.add(new JLabel("难度："));
        top.add(difficultyCombo);

        JButton resetBtn = new JButton("重置");
        top.add(resetBtn);

        timerLabel = new JLabel("用时：0s");
        top.add(timerLabel);

        minesLabel = new JLabel("剩余雷数：0");
        top.add(minesLabel);

        add(top, BorderLayout.NORTH);

        boardPanel = new BoardPanel(9,9,10, this::onGameOver, this::onWin, this::updateMinesLabel);
        add(boardPanel, BorderLayout.CENTER);

        difficultyCombo.addActionListener(e -> {
            int idx = difficultyCombo.getSelectedIndex();
            switch (idx) {
                case 0: boardPanel.resetBoard(9,9,10); break;
                case 1: boardPanel.resetBoard(16,16,40); break;
                case 2: boardPanel.resetBoard(16,30,99); break;
            }
            resetTimer();
            pack();
        });

        resetBtn.addActionListener(e -> {
            boardPanel.resetBoard(boardPanel.getRows(), boardPanel.getCols(), boardPanel.getMines());
            resetTimer();
        });

        // Timer
        gameTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                seconds++;
                timerLabel.setText("用时：" + seconds + "s");
            }
        });

        updateMinesLabel(boardPanel.getMines() - boardPanel.getFlagCount());

        pack();
        setLocationRelativeTo(null);
    }

    public void startTimer() {
        if (!gameTimer.isRunning()) gameTimer.start();
    }

    public void resetTimer() {
        gameTimer.stop();
        seconds = 0;
        timerLabel.setText("用时：0s");
    }

    private void onGameOver() {
        gameTimer.stop();
        Sound.playSound("boom.wav");
        JOptionPane.showMessageDialog(this, "踩到地雷，游戏结束！", "失败", JOptionPane.INFORMATION_MESSAGE);
    }

    private void onWin(int usedSeconds) {
        gameTimer.stop();
        Sound.playSound("win.wav");
        JOptionPane.showMessageDialog(this, "恭喜，你胜利了！用时：" + usedSeconds + "s", "胜利", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateMinesLabel(int remaining) {
        minesLabel.setText("剩余雷数：" + remaining);
    }
}
