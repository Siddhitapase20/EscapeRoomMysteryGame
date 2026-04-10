package com.escaperoom.game.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.escaperoom.game.R;
import com.escaperoom.game.database.GameDatabaseHelper;
import com.escaperoom.game.utils.*;

public class Level2Activity extends AppCompatActivity {

    private TextView    tvTimer, tvScore;
    private EditText    etPassword, etAnswer;
    private Button      btnSubmit, btnHint, btnNext, btnReset;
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
        setContentView(R.layout.activity_level2);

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
        etPassword= findViewById(R.id.etPassword);
        etAnswer  = findViewById(R.id.etAnswer);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnHint   = findViewById(R.id.btnHint);
        btnNext   = findViewById(R.id.btnNext);
        btnReset  = findViewById(R.id.btnReset);
        pbTimer   = findViewById(R.id.pbTimer);

        ((TextView) findViewById(R.id.tvQuestion)).setText(PuzzleData.L2_QUESTIONS[puzzleSet]);
        ((TextView) findViewById(R.id.tvClue)).setText("Clue: " + PuzzleData.L2_CLUES[puzzleSet]);
        tvScore.setText("Score: " + score);

        btnNext.setEnabled(false); btnNext.setAlpha(0.4f);

        btnSubmit.setOnClickListener(v -> checkAnswers());

        btnHint.setOnClickListener(v -> {
            if (!prefs.isHintsOn()) { Toast.makeText(this, "Hints disabled!", Toast.LENGTH_SHORT).show(); return; }
            hintCount++;
            new AlertDialog.Builder(this)
                .setTitle("Hint - Level 2")
                .setMessage("Password: " + PuzzleData.L2_PASSWORDS[puzzleSet] +
                            "\nDecoded answer: " + PuzzleData.L2_ANSWERS[puzzleSet].toUpperCase() +
                            "\n\nHints used: " + hintCount)
                .setPositiveButton("OK", null).show();
        });

        btnNext.setOnClickListener(v -> {
            if (!solved) return;
            new AlertDialog.Builder(this)
                .setTitle("Enter Level 3?")
                .setMessage("Score: " + score + "\n\nReady for the Final Escape?")
                .setPositiveButton("Let's go!", (d, w) -> {
                    if (timer != null) timer.cancel();
                    Intent i = new Intent(this, Level3Activity.class);
                    i.putExtra("SCORE", score); i.putExtra("NAME", playerName);
                    i.putExtra("THEME", theme); i.putExtra("DIFF", diff);
                    i.putExtra("TIME", timeLimit); i.putExtra("PUZZLE_SET", puzzleSet);
                    i.putExtra("DB_ID", dbId);
                    startActivity(i); finish();
                })
                .setNegativeButton("Not yet", null).show();
        });

        btnReset.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Reset?").setMessage("Go back to Setup?")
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

    private void checkAnswers() {
        String pw  = etPassword.getText().toString().trim();
        String ans = etAnswer.getText().toString().trim().toLowerCase();
        if (pw.isEmpty() || ans.isEmpty()) {
            Toast.makeText(this, "Fill in both fields!", Toast.LENGTH_SHORT).show(); return;
        }
        boolean pwOk  = pw.equals(PuzzleData.L2_PASSWORDS[puzzleSet]);
        boolean ansOk = ans.equals(PuzzleData.L2_ANSWERS[puzzleSet]);
        if (pwOk && ansOk) {
            if (timer != null) timer.cancel(); solved = true;
            int pts = Math.round((80 + (int)(remaining / 1000) * 2 - hintCount * 5) * getDiffMult());
            score += Math.max(0, pts);
            tvScore.setText("Score: " + score);
            tvTimer.setText("SOLVED!");
            btnNext.setEnabled(true); btnNext.setAlpha(1f); btnSubmit.setEnabled(false);
            prefs.saveScore(score); prefs.saveLevel(2);
            db.update((int) dbId, score, 2);
            files.appendClue("Level 2 SOLVED! Score: " + score);
            notif.sendLevelUnlocked(this, 3, Level3Activity.class);
            Toast.makeText(this, "Both correct! +" + pts + " pts!", Toast.LENGTH_LONG).show();
        } else if (pwOk) {
            Toast.makeText(this, "Password ok but wrong decoded answer!", Toast.LENGTH_SHORT).show();
        } else if (ansOk) {
            Toast.makeText(this, "Cipher ok but wrong password!", Toast.LENGTH_SHORT).show();
        } else {
            score = Math.max(0, score - 3); tvScore.setText("Score: " + score);
            Toast.makeText(this, "Both wrong! (-3 pts)", Toast.LENGTH_SHORT).show();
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
                tvTimer.setText("Time's up!"); btnSubmit.setEnabled(false);
                Toast.makeText(Level2Activity.this, "Time's up!", Toast.LENGTH_LONG).show();
            }
        }.start();
    }

    @Override protected void onPause()  { super.onPause();  if (timer != null && !solved) timer.cancel(); }
    @Override protected void onResume() { super.onResume(); if (!solved && remaining > 0) startTimer(); }
    @Override protected void onDestroy(){ super.onDestroy(); if (timer != null) timer.cancel(); }
}
