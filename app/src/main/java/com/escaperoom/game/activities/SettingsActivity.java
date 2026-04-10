package com.escaperoom.game.activities;


import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.escaperoom.game.R;
import com.escaperoom.game.utils.PrefsManager;
import com.escaperoom.game.utils.ThemeManager;

public class SettingsActivity extends AppCompatActivity {

    private Switch  switchSound, switchHints, switchNotif;
    private Button  btnSave, btnLogout, btnBack;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = new PrefsManager(this);
        ThemeManager.apply(this, prefs.getTheme());

        switchSound = findViewById(R.id.switchSound);
        switchHints = findViewById(R.id.switchHints);
        switchNotif = findViewById(R.id.switchNotif);
        btnSave     = findViewById(R.id.btnSave);
        btnLogout   = findViewById(R.id.btnLogout);
        btnBack     = findViewById(R.id.btnBack);

        // Load saved switch states from SharedPreferences
        switchSound.setChecked(prefs.isSoundOn());
        switchHints.setChecked(prefs.isHintsOn());
        switchNotif.setChecked(prefs.isNotifOn());

        // Live feedback when toggling
        switchSound.setOnCheckedChangeListener((btn, on) ->
            Toast.makeText(this, "Sound: " + (on ? "ON" : "OFF"), Toast.LENGTH_SHORT).show());
        switchHints.setOnCheckedChangeListener((btn, on) ->
            Toast.makeText(this, "Hints: " + (on ? "ON" : "OFF"), Toast.LENGTH_SHORT).show());
        switchNotif.setOnCheckedChangeListener((btn, on) ->
            Toast.makeText(this, "Notifications: " + (on ? "ON" : "OFF"), Toast.LENGTH_SHORT).show());

        // Save button — writes all switch states to SharedPreferences
        btnSave.setOnClickListener(v -> {
            prefs.setSoundOn(switchSound.isChecked());
            prefs.setHintsOn(switchHints.isChecked());
            prefs.setNotifOn(switchNotif.isChecked());
            Toast.makeText(this, "Settings saved!", Toast.LENGTH_SHORT).show();
            finish();
        });

        // Logout — clears SharedPreferences and goes back to Login
        btnLogout.setOnClickListener(v -> {
            prefs.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnBack.setOnClickListener(v -> finish());
    }
}
