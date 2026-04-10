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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class GameActivity extends AppCompatActivity {

    private TextView   tvTimer, tvScore, tvLevel;
    private EditText   etAnswer;
    private Button     btnSubmit, btnHint, btnNext, btnReset;
    private ProgressBar pbTimer;

    private int    score = 0, timeLimit = 60, hintCount = 0;
    private boolean solved = false;
    private long    remaining;
    private CountDownTimer timer;

    private String playerName, theme, diff, date;
    private int    puzzleSet;
    private long   dbId = -1;

    private PrefsManager       prefs;
    private GameDatabaseHelper db;
    private FileStorageManager files;
    private NotificationHelper notif;

    // Difficulty multipliers
    private float getDiffMult() {
        if ("Hard".equals(diff))   return 2f;
        if ("Medium".equals(diff)) return 1.5f;
        return 1f;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        prefs = new PrefsManager(this);
        db    = new GameDatabaseHelper(this);
        files = new FileStorageManager(this);
        notif = new NotificationHelper(this);

        // Read Intent extras
        playerName = getIntent().getStringExtra("NAME");
        theme      = getIntent().getStringExtra("THEME");
        diff       = getIntent().getStringExtra("DIFF");
        timeLimit  = getIntent().getIntExtra("TIME", 60);
        date       = getIntent().getStringExtra("DATE");
        puzzleSet  = getIntent().getIntExtra("PUZZLE_SET", 0);
        remaining  = timeLimit * 1000L;

        ThemeManager.apply(this, theme);

        // Bind views
        tvTimer  = findViewById(R.id.tvTimer);
        tvScore  = findViewById(R.id.tvScore);
        tvLevel  = findViewById(R.id.tvLevel);
        etAnswer = findViewById(R.id.etAnswer);
        btnSubmit= findViewById(R.id.btnSubmit);
        btnHint  = findViewById(R.id.btnHint);
        btnNext  = findViewById(R.id.btnNext);
        btnReset = findViewById(R.id.btnReset);
        pbTimer  = findViewById(R.id.pbTimer);

        tvLevel.setText("Level 1  |  " + diff + "  |  " + theme);
        tvScore.setText("Score: 0");


        // Show puzzle question from the chosen set
        ((TextView) findViewById(R.id.tvQuestion))
            .setText(PuzzleData.L1_QUESTIONS[puzzleSet]);

        // SQLite INSERT — create new record at start
        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        dbId = db.insert(playerName, 1, 0, theme, today);
        prefs.saveDbId(dbId);

        // Submit
        btnSubmit.setOnClickListener(v -> checkAnswer());

        // Hint — AlertDialog
        btnHint.setOnClickListener(v -> {
            if (!prefs.isHintsOn()) { Toast.makeText(this, "Hints disabled in Settings!", Toast.LENGTH_SHORT).show(); return; }
            hintCount++;
            new AlertDialog.Builder(this)
                .setTitle("Hint - Level 1")
                .setMessage(PuzzleData.L1_CLUES[puzzleSet] + "\n\nHints used: " + hintCount + " (-5 pts each)")
                .setPositiveButton("OK", null).show();
        });

        // Next Level — confirmation dialog
        btnNext.setEnabled(false);
        btnNext.setAlpha(0.4f);
        btnNext.setOnClickListener(v -> {
            if (!solved) return;
            new AlertDialog.Builder(this)
                .setTitle("Enter Level 2?")
                .setMessage("Score so far: " + score + "\n\nReady for the Cipher Vault?")
                .setPositiveButton("Yes!", (d2, w) -> {
                    if (timer != null) timer.cancel();
                    Intent i = new Intent(this, Level2Activity.class);
                    i.putExtra("SCORE", score); i.putExtra("NAME", playerName);
                    i.putExtra("THEME", theme); i.putExtra("DIFF", diff);
                    i.putExtra("TIME", timeLimit); i.putExtra("PUZZLE_SET", puzzleSet);
                    i.putExtra("DB_ID", dbId);
                    startActivity(i); finish();
                })
                .setNegativeButton("Not yet", null).show();
        });

        // Reset — confirmation dialog
        btnReset.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Reset Game?")
                .setMessage("This will wipe your progress. Are you sure?")
                .setPositiveButton("Yes", (d2, w) -> {
                    if (timer != null) timer.cancel();
                    prefs.resetGame(); files.clearClues();
                    startActivity(new Intent(this, SetupActivity.class)
                        .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                    finish();
                })
                .setNegativeButton("No", null).show();
        });

        startTimer();
    }

    private void checkAnswer() {
        String ans = etAnswer.getText().toString().trim().toLowerCase();
        if (ans.isEmpty()) { Toast.makeText(this, "Type your answer!", Toast.LENGTH_SHORT).show(); return; }
        String correct = PuzzleData.L1_ANSWERS[puzzleSet];
        if (ans.equals(correct)) {
            if (timer != null) timer.cancel();
            solved = true;
            int timeBonus = (int)(remaining / 1000) * 2;
            int pts = Math.round((50 - hintCount * 5 + timeBonus) * getDiffMult());
            score += Math.max(0, pts);
            tvScore.setText("Score: " + score);
            tvTimer.setText("SOLVED!");
            btnNext.setEnabled(true); btnNext.setAlpha(1f);
            btnSubmit.setEnabled(false);
            prefs.saveScore(score); prefs.saveLevel(1);
            db.update((int) dbId, score, 1);
            files.appendClue("Level 1 SOLVED! Score: " + score);
            notif.sendLevelUnlocked(this, 2, Level2Activity.class);
            Toast.makeText(this, "Correct! +" + pts + " pts!", Toast.LENGTH_LONG).show();
        } else {
            score = Math.max(0, score - 2);
            tvScore.setText("Score: " + score);
            etAnswer.setText("");
            Toast.makeText(this, "Wrong! Try again. (-2 pts)", Toast.LENGTH_SHORT).show();
        }
    }

    private void startTimer() {
        timer = new CountDownTimer(remaining, 1000) {
            @Override public void onTick(long ms) {
                remaining = ms;
                int secs = (int)(ms / 1000);
                tvTimer.setText(secs + "s");
                pbTimer.setProgress((int)((ms * 100) / (timeLimit * 1000L)));
                if (secs <= 10) tvTimer.setTextColor(0xFFef4444);
            }
            @Override public void onFinish() {
                tvTimer.setText("Time's up!");
                btnSubmit.setEnabled(false);
                Toast.makeText(GameActivity.this, "Time ran out!", Toast.LENGTH_LONG).show();
            }
        }.start();
    }

    @Override protected void onPause()  { super.onPause();  if (timer != null && !solved) timer.cancel(); }
    @Override protected void onResume() { super.onResume(); if (!solved && remaining > 0) startTimer(); }
    @Override protected void onDestroy(){ super.onDestroy(); if (timer != null) timer.cancel(); }
}
