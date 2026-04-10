package com.escaperoom.game.activities;


import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.escaperoom.game.R;
import com.escaperoom.game.database.GameDatabaseHelper;
import com.escaperoom.game.utils.*;

public class Level3Activity extends AppCompatActivity {

    private TextView    tvTimer, tvScore, tvResult;
    private EditText    etAnswer;
    private SeekBar     seekEnergy;
    private Button      btnEscape, btnHint, btnShare, btnRecords, btnReset;
    private ProgressBar pbTimer;

    private int   score, timeLimit, hintCount = 0, puzzleSet;
    private long  remaining;
    private boolean solved = false;
    private CountDownTimer timer;
    private String playerName, theme, diff;
    private long   dbId;

    private PrefsManager       prefs;
    private GameDatabaseHelper db;
    private FileStorageManager files;
    private NotificationHelper notif;

    private float getDiffMult() {
        if ("Hard".equals(diff)) return 2f;
        if ("Medium".equals(diff)) return 1.5f;
        return 1f;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level3);

        prefs = new PrefsManager(this);
        db    = new GameDatabaseHelper(this);
        files = new FileStorageManager(this);
        notif = new NotificationHelper(this);

        score      = getIntent().getIntExtra("SCORE", prefs.getScore());
        playerName = getIntent().getStringExtra("NAME");
        theme      = getIntent().getStringExtra("THEME");
        diff       = getIntent().getStringExtra("DIFF");
        timeLimit  = getIntent().getIntExtra("TIME", 60);
        puzzleSet  = getIntent().getIntExtra("PUZZLE_SET", 0);
        dbId       = getIntent().getLongExtra("DB_ID", prefs.getDbId());
        remaining  = timeLimit * 1000L;
        if (playerName == null) playerName = prefs.getPlayerName();
        if (theme == null) theme = prefs.getTheme();

        ThemeManager.apply(this, theme);

        tvTimer   = findViewById(R.id.tvTimer);
        tvScore   = findViewById(R.id.tvScore);
        tvResult  = findViewById(R.id.tvResult);
        etAnswer  = findViewById(R.id.etAnswer);
        seekEnergy= findViewById(R.id.seekEnergy);
        btnEscape = findViewById(R.id.btnEscape);
        btnHint   = findViewById(R.id.btnHint);
        btnShare  = findViewById(R.id.btnShare);
        btnRecords= findViewById(R.id.btnRecords);
        btnReset  = findViewById(R.id.btnReset);
        pbTimer   = findViewById(R.id.pbTimer);

        ((TextView) findViewById(R.id.tvQuestion)).setText(PuzzleData.L3_QUESTIONS[puzzleSet]);
        ((TextView) findViewById(R.id.tvClue)).setText(PuzzleData.L3_CLUES[puzzleSet]);
        tvScore.setText("Total Score: " + score);
        tvResult.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
        btnRecords.setVisibility(View.GONE);

        // SeekBar as read-only energy meter
        seekEnergy.setMax(100);
        seekEnergy.setProgress(Math.min(100, score / 4));
        seekEnergy.setEnabled(false);

        // Populate clues from internal storage
        java.util.List<String> clues = files.readClues();
        if (!clues.isEmpty()) {
            seekEnergy.setProgress(Math.min(100, score / 4 + clues.size() * 10));
        }

        btnEscape.setOnClickListener(v -> checkFinalAnswer());

        btnHint.setOnClickListener(v -> {
            if (!prefs.isHintsOn()) { Toast.makeText(this, "Hints disabled!", Toast.LENGTH_SHORT).show(); return; }
            hintCount++;
            new AlertDialog.Builder(this)
                .setTitle("Final Hint")
                .setMessage("You shout in a canyon and your voice comes back.\nWhat is it called?\n\nHints used: " + hintCount)
                .setPositiveButton("OK", null).show();
        });

        // IMPLICIT INTENT — share score
        btnShare.setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT,
                "I escaped the " + theme + " room! Score: " + score +
                " pts on " + diff + " difficulty! Can you beat me?");
            startActivity(Intent.createChooser(share, "Share score via..."));
        });

        btnRecords.setOnClickListener(v ->
            startActivity(new Intent(this, RecordsActivity.class)));

        btnReset.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Play Again?").setMessage("Restart from Setup?")
                .setPositiveButton("Yes", (d, w) -> {
                    if (timer != null) timer.cancel();
                    prefs.resetGame(); files.clearClues();
                    startActivity(new Intent(this, SetupActivity.class)
                        .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                    finish();
                }).setNegativeButton("No", null).show();
        });

        startTimer();
    }

    private void checkFinalAnswer() {
        String ans = etAnswer.getText().toString().trim().toLowerCase();
        if (ans.isEmpty()) { Toast.makeText(this, "Enter your answer!", Toast.LENGTH_SHORT).show(); return; }
        if (ans.equals(PuzzleData.L3_ANSWERS[puzzleSet])) {
            if (timer != null) timer.cancel(); solved = true;
            int pts = Math.round((100 + (int)(remaining / 1000) * 3 - hintCount * 5) * getDiffMult());
            score += Math.max(0, pts);
            tvScore.setText("Total Score: " + score);
            tvTimer.setText("ESCAPED!");
            seekEnergy.setProgress(100);
            btnEscape.setEnabled(false); btnEscape.setAlpha(0.4f);
            btnShare.setVisibility(View.VISIBLE);
            btnRecords.setVisibility(View.VISIBLE);
            tvResult.setText("YOU ESCAPED! Final Score: " + score + " pts");
            tvResult.setVisibility(View.VISIBLE);

            prefs.saveScore(score); prefs.saveLevel(3);
            db.update((int) dbId, score, 3);
            files.appendClue("ESCAPED! Final score: " + score);

            // WIN NOTIFICATION
            notif.sendWinNotification(this, playerName, score);

            new AlertDialog.Builder(this)
                .setTitle("MISSION COMPLETE!")
                .setMessage("Congratulations, " + playerName + "!\n\n" +
                            "Theme: " + theme + "\nDifficulty: " + diff +
                            "\nFinal Score: " + score + " pts!")
                .setPositiveButton("Leaderboard", (d, w) ->
                    startActivity(new Intent(this, RecordsActivity.class)))
                .setNegativeButton("Share", (d, w) -> btnShare.performClick())
                .setCancelable(false).show();
        } else {
            score = Math.max(0, score - 5);
            tvScore.setText("Total Score: " + score);
            Toast.makeText(this, "Wrong! Try again. (-5 pts)", Toast.LENGTH_SHORT).show();
        }
    }

    private void startTimer() {
        timer = new CountDownTimer(remaining, 1000) {
            @Override public void onTick(long ms) {
                remaining = ms; int s = (int)(ms / 1000);
                tvTimer.setText(s + "s");
                pbTimer.setProgress((int)((ms * 100) / (timeLimit * 1000L)));
                if (s <= 10) tvTimer.setTextColor(0xFFef4444);
            }
            @Override public void onFinish() {
                tvTimer.setText("Time's up!"); btnEscape.setEnabled(false);
                Toast.makeText(Level3Activity.this, "Time's up! Game over.", Toast.LENGTH_LONG).show();
            }
        }.start();
    }

    @Override protected void onPause()  { super.onPause();  if (timer != null && !solved) timer.cancel(); }
    @Override protected void onResume() { super.onResume(); if (!solved && remaining > 0) startTimer(); }
    @Override protected void onDestroy(){ super.onDestroy(); if (timer != null) timer.cancel(); }
}
