package com.escaperoom.game.activities;


import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.escaperoom.game.R;
import com.escaperoom.game.database.GameDatabaseHelper;
import com.escaperoom.game.models.GameRecord;
import com.escaperoom.game.utils.PrefsManager;
import com.escaperoom.game.utils.ThemeManager;
import java.util.List;

public class RecordsActivity extends AppCompatActivity {

    private ListView listView;
    private GameDatabaseHelper db;
    private List<GameRecord> records;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);
        prefs = new PrefsManager(this);
        db    = new GameDatabaseHelper(this);
        ThemeManager.apply(this, prefs.getTheme());

        listView = findViewById(R.id.listView);
        loadRecords();

        // Long-press: update or delete a single record
        listView.setOnItemLongClickListener((parent, view, pos, id) -> {
            GameRecord r = records.get(pos);
            String[] opts = {"Update Score", "Delete This Record"};
            new AlertDialog.Builder(this)
                .setTitle(r.getPlayerName())
                .setItems(opts, (d, which) -> {
                    if (which == 0) showUpdateDialog(r, pos);
                    else confirmDelete(r, pos);
                }).show();
            return true;
        });

        // Delete All button
        findViewById(R.id.btnDeleteAll).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Delete All?")
                .setMessage("Remove all " + records.size() + " records?")
                .setPositiveButton("Yes", (d, w) -> {
                    db.deleteAll(); records.clear();
                    loadRecords();
                    Toast.makeText(this, "All records deleted!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null).show();
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadRecords() {
        records = db.getAll();
        ArrayAdapter<GameRecord> adapter = new ArrayAdapter<GameRecord>(
            this, android.R.layout.simple_list_item_2,
            android.R.id.text1, records) {
            @Override public View getView(int pos, View cv, ViewGroup parent) {
                View v = super.getView(pos, cv, parent);
                GameRecord r = records.get(pos);
                ((TextView) v.findViewById(android.R.id.text1))
                    .setText(r.getPlayerName() + "  |  Level " + r.getLevel());
                ((TextView) v.findViewById(android.R.id.text2))
                    .setText("Score: " + r.getScore() + "  |  " + r.getDate());
                return v;
            }
        };
        listView.setAdapter(adapter);
    }

    private void showUpdateDialog(GameRecord r, int pos) {
        final EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(r.getScore()));
        new AlertDialog.Builder(this)
            .setTitle("New score for " + r.getPlayerName())
            .setView(input)
            .setPositiveButton("Update", (d, w) -> {
                int newScore = Integer.parseInt(input.getText().toString().trim());
                db.update(r.getId(), newScore, r.getLevel());
                loadRecords();
                Toast.makeText(this, "Score updated!", Toast.LENGTH_SHORT).show();
            }).setNegativeButton("Cancel", null).show();
    }

    private void confirmDelete(GameRecord r, int pos) {
        new AlertDialog.Builder(this)
            .setTitle("Delete?").setMessage("Delete record for " + r.getPlayerName() + "?")
            .setPositiveButton("Yes", (d, w) -> {
                db.delete(r.getId()); records.remove(pos); loadRecords();
                Toast.makeText(this, "Deleted!", Toast.LENGTH_SHORT).show();
            }).setNegativeButton("No", null).show();
    }
}
