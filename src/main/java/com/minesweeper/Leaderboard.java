package com.minesweeper;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Leaderboard {
    public static class Entry {
        public String user;
        public String difficulty;
        public int timeSeconds;
        public long createdAt;
    }

    private static final Path dir = Path.of(System.getProperty("user.home"), ".minesweeper");
    private static final Path file = dir.resolve("leaderboard.json");
    private static final ObjectMapper M = new ObjectMapper();

    public static void add(String user, String difficulty, int timeSeconds) {
        try {
            Files.createDirectories(dir);
            List<Entry> list = load();
            Entry e = new Entry();
            e.user = user;
            e.difficulty = difficulty;
            e.timeSeconds = timeSeconds;
            e.createdAt = Instant.now().toEpochMilli();
            list.add(e);
            M.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), list);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public static List<Entry> load() {
        try {
            if (!Files.exists(file)) return new ArrayList<>();
            Entry[] arr = M.readValue(file.toFile(), Entry[].class);
            List<Entry> list = new ArrayList<>();
            for (Entry e: arr) list.add(e);
            list.sort(Comparator.comparingInt(a->a.timeSeconds));
            return list;
        } catch (IOException ex) {
            ex.printStackTrace();
            return new ArrayList<>();
        }
    }
}
