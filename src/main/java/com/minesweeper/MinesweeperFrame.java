package com.minesweeper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class MinesweeperFrame extends JFrame {
    private BoardPanel boardPanel;
    private JLabel timerLabel;
    private JLabel minesLabel;
    private Timer gameTimer;
    int seconds = 0;
    private boolean soundEnabled = true;
    private String currentUser = "玩家";

    public MinesweeperFrame() {
        setTitle("扫雷");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 菜单
        JMenuBar menuBar = new JMenuBar();
        JMenu menuGame = new JMenu("游戏");
        JMenuItem loginItem = new JMenuItem("登录");
        JMenuItem leaderboardItem = new JMenuItem("排行榜");
        JMenuItem exitItem = new JMenuItem("退出");
        menuGame.add(loginItem);
        menuGame.add(leaderboardItem);
        menuGame.addSeparator();
        menuGame.add(exitItem);

        JMenu menuSettings = new JMenu("设置");
        JCheckBoxMenuItem soundItem = new JCheckBoxMenuItem("启用音效", true);
        JMenuItem customDifficulty = new JMenuItem("自定义难度...");
        menuSettings.add(soundItem);
        menuSettings.add(customDifficulty);

        menuBar.add(menuGame);
        menuBar.add(menuSettings);
        setJMenuBar(menuBar);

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

        // 菜单动作
        soundItem.addActionListener(ev -> {
            soundEnabled = soundItem.isSelected();
            Sound.setEnabled(soundEnabled);
        });
        loginItem.addActionListener(ev -> doLogin());
        leaderboardItem.addActionListener(ev -> showLeaderboard());
        customDifficulty.addActionListener(ev -> showCustomDifficulty());
        exitItem.addActionListener(ev -> System.exit(0));

        pack();
        setLocationRelativeTo(null);

        // 首次登录
        SwingUtilities.invokeLater(this::doLogin);
    }

    private void showCustomDifficulty() {
        CustomDifficultyDialog dlg = new CustomDifficultyDialog(this);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            boardPanel.resetBoard(dlg.getRows(), dlg.getCols(), dlg.getMines());
            resetTimer();
            pack();
        }
    }

    private void doLogin() {
        LoginDialog dlg = new LoginDialog(this, currentUser);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            currentUser = dlg.getUserName();
        }
    }

    private void showLeaderboard() {
        java.util.List<Leaderboard.Entry> list = Leaderboard.load();
        StringBuilder sb = new StringBuilder();
        int i=1;
        for (Leaderboard.Entry e: list) {
            sb.append(i++).append(". ").append(e.user).append("  ").append(e.difficulty).append("  ").append(e.timeSeconds).append("s\n");
            if (i>20) break;
        }
        if (sb.length()==0) sb.append("暂无排行\n");
        JOptionPane.showMessageDialog(this, sb.toString(), "排行榜（按时间升序）", JOptionPane.INFORMATION_MESSAGE);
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
        if (soundEnabled) Sound.playSound("boom.wav");
        JOptionPane.showMessageDialog(this, "踩到地雷，游戏结束！", "失败", JOptionPane.INFORMATION_MESSAGE);
    }

    private void onWin(int usedSeconds) {
        gameTimer.stop();
        if (soundEnabled) Sound.playSound("win.wav");
        // 保存成绩
        String diff = boardPanel.getRows()+"x"+boardPanel.getCols()+" "+boardPanel.getMines()+"雷";
        Leaderboard.add(currentUser, diff, usedSeconds);
        JOptionPane.showMessageDialog(this, "恭喜，你胜利了！用时：" + usedSeconds + "s", "胜利", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateMinesLabel(int remaining) {
        minesLabel.setText("剩余雷数：" + remaining);
    }

    public String getCurrentUser() { return currentUser; }
}
