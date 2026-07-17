package com.minesweeper;

import javax.swing.SwingUtilities;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.AlphaComposite;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MinesweeperFrame frame = new MinesweeperFrame();
            // 生成并设置一个简单的应用图标（占位）
            BufferedImage icon = new BufferedImage(48,48,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = icon.createGraphics();
            g.setComposite(AlphaComposite.Src);
            g.setColor(new Color(0x2E8B57));
            g.fillRect(0,0,48,48);
            g.setColor(Color.BLACK);
            g.fillOval(10,10,28,28);
            g.setColor(Color.RED);
            g.fillOval(18,18,12,12);
            g.dispose();
            frame.setIconImage(icon);
            frame.setVisible(true);
        });
    }
}
