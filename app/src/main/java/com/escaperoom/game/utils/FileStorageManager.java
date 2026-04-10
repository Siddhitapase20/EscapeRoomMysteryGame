package com.escaperoom.game.utils;

// FileStorageManager.java
// Internal Storage: write/read clues and game progress to private files.

import android.content.Context;
import android.util.Log;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileStorageManager {

    private static final String CLUES_FILE    = "clues.txt";
    private static final String PROGRESS_FILE = "progress.txt";
    private final Context ctx;

    public FileStorageManager(Context ctx) { this.ctx = ctx; }

    // Append a clue line (MODE_APPEND keeps previous lines)
    public void appendClue(String clue) {
        try {
            FileOutputStream fos = ctx.openFileOutput(CLUES_FILE, Context.MODE_APPEND);
            fos.write((clue + "\n").getBytes());
            fos.close();
        } catch (IOException e) { Log.e("FileStorage", e.getMessage()); }
    }

    // Read all saved clues as a list
    public List<String> readClues() {
        List<String> list = new ArrayList<>();
        try {
            FileInputStream fis = ctx.openFileInput(CLUES_FILE);
            BufferedReader br = new BufferedReader(new InputStreamReader(fis));
            String line;
            while ((line = br.readLine()) != null) if (!line.isEmpty()) list.add(line);
            br.close();
        } catch (IOException e) { /* no file yet */ }
        return list;
    }

    // Save game progress (overwrites)
    public void saveProgress(String name, int level, int score, String theme) {
        String content = "Player:" + name + "\nLevel:" + level +
                         "\nScore:" + score + "\nTheme:" + theme + "\n";
        try {
            FileOutputStream fos = ctx.openFileOutput(PROGRESS_FILE, Context.MODE_PRIVATE);
            fos.write(content.getBytes());
            fos.close();
        } catch (IOException e) { Log.e("FileStorage", e.getMessage()); }
    }

    // Clear clues file on reset
    public void clearClues() {
        try {
            FileOutputStream fos = ctx.openFileOutput(CLUES_FILE, Context.MODE_PRIVATE);
            fos.write("".getBytes());
            fos.close();
        } catch (IOException e) { Log.e("FileStorage", e.getMessage()); }
    }
}
