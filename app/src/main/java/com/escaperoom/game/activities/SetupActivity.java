package com.escaperoom.game.activities;


import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.escaperoom.game.R;
import com.escaperoom.game.utils.PrefsManager;
import com.escaperoom.game.utils.ThemeManager;
import java.util.Random;

public class SetupActivity extends AppCompatActivity {

    private EditText    etName;
    private RadioGroup  rgDiff;
    private SeekBar     seekTime;
    private TextView    tvTimeVal;
    private DatePicker  datePicker;
    private Button      btnStart, btnSettings;
    private ScrollView  setupRoot;
    private PrefsManager prefs;

    private String selectedTheme = "Mystery";
    private String selectedDiff  = "Easy";
    private int    timeLimit     = 60;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);
        prefs = new PrefsManager(this);

        setupRoot   = findViewById(R.id.setupRoot);
        etName      = findViewById(R.id.etName);
        rgDiff      = findViewById(R.id.rgDiff);
        seekTime    = findViewById(R.id.seekTime);
        tvTimeVal   = findViewById(R.id.tvTimeVal);
        datePicker  = findViewById(R.id.datePicker);
        btnStart    = findViewById(R.id.btnStart);
        btnSettings = findViewById(R.id.btnSettings);

        // Pre-fill from SharedPreferences
        etName.setText(prefs.getPlayerName().equals("Agent") ? "" : prefs.getPlayerName());

        // Set default background for Easy
        setupRoot.setBackgroundColor(Color.parseColor("#DCF2E9"));

        // ── RADIO BUTTONS — difficulty with background color change ──
        rgDiff.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbEasy) {
                selectedDiff = "Easy";
                setupRoot.setBackgroundColor(Color.parseColor("#DCF2E9"));
                Toast.makeText(this, "Easy mode selected", Toast.LENGTH_SHORT).show();
            } else if (checkedId == R.id.rbMedium) {
                selectedDiff = "Medium";
                setupRoot.setBackgroundColor(Color.parseColor("#FFF3E0"));
                Toast.makeText(this, "Medium mode selected", Toast.LENGTH_SHORT).show();
            } else if (checkedId == R.id.rbHard) {
                selectedDiff = "Hard";
                setupRoot.setBackgroundColor(Color.parseColor("#FCE4EC"));
                Toast.makeText(this, "Hard mode selected", Toast.LENGTH_SHORT).show();
            }
        });

        // ── SEEKBAR — time limit (30–180 s) ──────────────────────
        seekTime.setMax(150);
        seekTime.setProgress(timeLimit - 30);
        tvTimeVal.setText(timeLimit + " seconds");
        seekTime.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                timeLimit = p + 30;
                tvTimeVal.setText(timeLimit + " seconds");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {
                Toast.makeText(SetupActivity.this, "Time set: " + timeLimit + "s", Toast.LENGTH_SHORT).show();
            }
        });

        // ── START GAME ────────────────────────────────────────────
        btnStart.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (TextUtils.isEmpty(name)) {
                etName.setError("Enter your name!"); etName.requestFocus(); return;
            }
            // Read date from DatePicker
            String date = datePicker.getDayOfMonth() + "/" +
                          (datePicker.getMonth() + 1) + "/" + datePicker.getYear();
            // Pick random puzzle set
            int puzzleSet = new Random().nextInt(3);

            // SharedPreferences WRITE — save all settings
            prefs.savePlayerName(name);
            prefs.saveTheme(selectedTheme);
            prefs.saveDiff(selectedDiff);
            prefs.saveTime(timeLimit);
            prefs.saveDate(date);
            prefs.savePuzzleSet(puzzleSet);
            prefs.saveScore(0);
            prefs.saveLevel(1);

            // Explicit Intent with extras to GameActivity
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("NAME",       name);
            intent.putExtra("THEME",      selectedTheme);
            intent.putExtra("DIFF",       selectedDiff);
            intent.putExtra("TIME",       timeLimit);
            intent.putExtra("DATE",       date);
            intent.putExtra("PUZZLE_SET", puzzleSet);
            startActivity(intent);
        });

        btnSettings.setOnClickListener(v ->
            startActivity(new Intent(this, SettingsActivity.class)));
    }
}
