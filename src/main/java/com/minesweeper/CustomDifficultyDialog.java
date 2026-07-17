package com.minesweeper;

import javax.swing.*;
import java.awt.*;

public class CustomDifficultyDialog extends JDialog {
    private boolean confirmed = false;
    private JSpinner rowsSpinner, colsSpinner, minesSpinner;

    public CustomDifficultyDialog(Frame owner) {
        super(owner, "自定义难度", true);
        setLayout(new GridLayout(4,2));
        add(new JLabel("行：")); rowsSpinner = new JSpinner(new SpinnerNumberModel(9,5,50,1)); add(rowsSpinner);
        add(new JLabel("列：")); colsSpinner = new JSpinner(new SpinnerNumberModel(9,5,50,1)); add(colsSpinner);
        add(new JLabel("地雷数：")); minesSpinner = new JSpinner(new SpinnerNumberModel(10,1,500,1)); add(minesSpinner);
        JButton ok = new JButton("确定");
        JButton cancel = new JButton("取消");
        ok.addActionListener(e -> { confirmed=true; setVisible(false); });
        cancel.addActionListener(e -> { confirmed=false; setVisible(false); });
        add(ok); add(cancel);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isConfirmed(){return confirmed;}
    public int getRows(){return (int)rowsSpinner.getValue();}
    public int getCols(){return (int)colsSpinner.getValue();}
    public int getMines(){return (int)minesSpinner.getValue();}
}
