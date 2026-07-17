package com.minesweeper;

import javax.sound.sampled.*;
import java.io.IOException;
import java.io.InputStream;

public class Sound {
    private static boolean enabled = true;

    public static void setEnabled(boolean v) { enabled = v; }

    public static void playSound(String resourceName) {
        if (!enabled) return;
        try (InputStream is = Sound.class.getResourceAsStream("/sounds/" + resourceName)) {
            if (is == null) return; // 没有音频资源则静默
            AudioInputStream ais = AudioSystem.getAudioInputStream(new java.io.BufferedInputStream(is));
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            // 忽略播放错误
            System.err.println("播放音效失败: " + e.getMessage());
        }
    }
}
