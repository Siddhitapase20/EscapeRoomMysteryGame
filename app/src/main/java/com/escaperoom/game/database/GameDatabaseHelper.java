package com.escaperoom.game.database;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.escaperoom.game.models.GameRecord;
import java.util.ArrayList;
import java.util.List;

public class GameDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME  = "escape_room.db";
    private static final int    DB_VER   = 1;
    public  static final String TABLE    = "game_records";
    public  static final String COL_ID   = "id";
    public  static final String COL_NAME = "player_name";
    public  static final String COL_LVL  = "level";
    public  static final String COL_SC   = "score";
    public  static final String COL_THM  = "theme";
    public  static final String COL_DATE = "date_played";

    private static final String CREATE_TABLE =
        "CREATE TABLE " + TABLE + " (" +
        COL_ID   + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COL_NAME + " TEXT NOT NULL, " +
        COL_LVL  + " INTEGER DEFAULT 1, " +
        COL_SC   + " INTEGER DEFAULT 0, " +
        COL_THM  + " TEXT, " +
        COL_DATE + " TEXT)";

    public GameDatabaseHelper(Context ctx) { super(ctx, DB_NAME, null, DB_VER); }

    @Override public void onCreate(SQLiteDatabase db) { db.execSQL(CREATE_TABLE); }
    @Override public void onUpgrade(SQLiteDatabase db, int o, int n) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE); onCreate(db);
    }

    // INSERT
    public long insert(String name, int level, int score, String theme, String date) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name); cv.put(COL_LVL, level);
        cv.put(COL_SC, score);  cv.put(COL_THM, theme); cv.put(COL_DATE, date);
        long id = db.insert(TABLE, null, cv);
        db.close(); return id;
    }

    // SELECT all
    public List<GameRecord> getAll() {
        List<GameRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY " + COL_SC + " DESC", null);
        if (c.moveToFirst()) do {
            list.add(new GameRecord(
                c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_NAME)),
                c.getInt(c.getColumnIndexOrThrow(COL_LVL)),
                c.getInt(c.getColumnIndexOrThrow(COL_SC)),
                c.getString(c.getColumnIndexOrThrow(COL_THM)),
                c.getString(c.getColumnIndexOrThrow(COL_DATE))));
        } while (c.moveToNext());
        c.close(); db.close(); return list;
    }

    // UPDATE score and level
    public void update(int id, int score, int level) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_SC, score); cv.put(COL_LVL, level);
        db.update(TABLE, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // DELETE single row
    public void delete(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // DELETE all rows
    public void deleteAll() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE, null, null);
        db.close();
    }
}
