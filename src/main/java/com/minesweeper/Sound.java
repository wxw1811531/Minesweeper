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
            if (is == null) {
                // 如果没有资源，使用合成音作为占位音效
                playToneByName(resourceName);
                return;
            }
            AudioInputStream ais = AudioSystem.getAudioInputStream(new java.io.BufferedInputStream(is));
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            // 如果资源播放失败，尝试合成音
            System.err.println("播放音效失败，改用合成音: " + e.getMessage());
            playToneByName(resourceName);
        }
    }

    private static void playToneByName(String name) {
        switch (name) {
            case "click.wav":
                playTone(800, 80);
                break;
            case "flag.wav":
                playTone(600, 120);
                break;
            case "boom.wav":
                playTone(120, 400);
                break;
            case "win.wav":
                playTone(1000, 300);
                break;
            default:
                playTone(700, 100);
        }
    }

    private static void playTone(int hz, int msecs) {
        final int SAMPLE_RATE = 16_000;
        byte[] buf = new byte[SAMPLE_RATE * msecs / 1000 * 2]; // 16-bit
        for (int i = 0; i < buf.length / 2; i++) {
            double angle = 2.0 * Math.PI * i * hz / SAMPLE_RATE;
            short val = (short) (Math.sin(angle) * Short.MAX_VALUE * 0.6);
            buf[i*2] = (byte) (val & 0xFF);
            buf[i*2+1] = (byte) ((val >> 8) & 0xFF);
        }
        AudioFormat af = new AudioFormat((float)SAMPLE_RATE, 16, 1, true, false);
        try {
            SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
            sdl.open(af);
            sdl.start();
            sdl.write(buf, 0, buf.length);
            sdl.drain();
            sdl.stop();
            sdl.close();
        } catch (LineUnavailableException e) {
            System.err.println("无法播放合成音: " + e.getMessage());
        }
    }
}
