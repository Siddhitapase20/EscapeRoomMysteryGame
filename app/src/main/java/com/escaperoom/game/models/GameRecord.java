package com.escaperoom.game.models;

public class GameRecord {
    private int id;
    private String playerName, theme, date;
    private int level, score;

    public GameRecord(int id, String playerName, int level,
                      int score, String theme, String date) {
        this.id = id; this.playerName = playerName;
        this.level = level; this.score = score;
        this.theme = theme; this.date = date;
    }

    public int    getId()         { return id; }
    public String getPlayerName() { return playerName; }
    public int    getLevel()      { return level; }
    public int    getScore()      { return score; }
    public String getTheme()      { return theme; }
    public String getDate()       { return date; }
    public void   setScore(int s) { this.score = s; }
    public void   setLevel(int l) { this.level = l; }
}
