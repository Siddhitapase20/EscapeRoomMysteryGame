package com.escaperoom.game.utils;


import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {

    private static final String PREFS = "EscapeRoomPrefs";

    private static final String KEY_NAME    = "player_name";
    private static final String KEY_EMAIL   = "email";
    private static final String KEY_LOGGED  = "logged_in";
    private static final String KEY_LEVEL   = "current_level";
    private static final String KEY_SCORE   = "score";
    private static final String KEY_THEME   = "room_theme";
    private static final String KEY_DIFF    = "difficulty";
    private static final String KEY_TIME    = "time_limit";
    private static final String KEY_DATE    = "mission_date";
    private static final String KEY_SET     = "puzzle_set";
    private static final String KEY_SOUND   = "sound_on";
    private static final String KEY_HINTS   = "hints_on";
    private static final String KEY_NOTIF   = "notif_on";
    private static final String KEY_DB_ID   = "db_record_id";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public PrefsManager(Context ctx) {
        prefs  = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    // ── Player ──
    public void savePlayerName(String n) { editor.putString(KEY_NAME, n).apply(); }
    public String getPlayerName()        { return prefs.getString(KEY_NAME, "Agent"); }
    public void saveEmail(String e)      { editor.putString(KEY_EMAIL, e).apply(); }
    public String getEmail()             { return prefs.getString(KEY_EMAIL, ""); }
    public void setLoggedIn(boolean b)   { editor.putBoolean(KEY_LOGGED, b).apply(); }
    public boolean isLoggedIn()          { return prefs.getBoolean(KEY_LOGGED, false); }

    // ── Game state ──
    public void saveLevel(int l)    { editor.putInt(KEY_LEVEL, l).apply(); }
    public int  getLevel()          { return prefs.getInt(KEY_LEVEL, 1); }
    public void saveScore(int s)    { editor.putInt(KEY_SCORE, s).apply(); }
    public int  getScore()          { return prefs.getInt(KEY_SCORE, 0); }
    public void saveTheme(String t) { editor.putString(KEY_THEME, t).apply(); }
    public String getTheme()        { return prefs.getString(KEY_THEME, "Mystery"); }
    public void saveDiff(String d)  { editor.putString(KEY_DIFF, d).apply(); }
    public String getDiff()         { return prefs.getString(KEY_DIFF, "Easy"); }
    public void saveTime(int t)     { editor.putInt(KEY_TIME, t).apply(); }
    public int  getTime()           { return prefs.getInt(KEY_TIME, 60); }
    public void saveDate(String d)  { editor.putString(KEY_DATE, d).apply(); }
    public String getDate()         { return prefs.getString(KEY_DATE, ""); }
    public void savePuzzleSet(int s){ editor.putInt(KEY_SET, s).apply(); }
    public int  getPuzzleSet()      { return prefs.getInt(KEY_SET, 0); }
    public void saveDbId(long id)   { editor.putLong(KEY_DB_ID, id).apply(); }
    public long getDbId()           { return prefs.getLong(KEY_DB_ID, -1); }

    // ── Settings (Switch toggles) ──
    public void setSoundOn(boolean b) { editor.putBoolean(KEY_SOUND, b).apply(); }
    public boolean isSoundOn()        { return prefs.getBoolean(KEY_SOUND, true); }
    public void setHintsOn(boolean b) { editor.putBoolean(KEY_HINTS, b).apply(); }
    public boolean isHintsOn()        { return prefs.getBoolean(KEY_HINTS, true); }
    public void setNotifOn(boolean b) { editor.putBoolean(KEY_NOTIF, b).apply(); }
    public boolean isNotifOn()        { return prefs.getBoolean(KEY_NOTIF, true); }

    // ── Reset ──
    public void resetGame() {
        editor.remove(KEY_LEVEL).remove(KEY_SCORE).remove(KEY_DB_ID).apply();
    }
    public void logout() { editor.clear().apply(); }
}
