package com.escaperoom.game.activities;


import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.escaperoom.game.R;
import com.escaperoom.game.utils.PrefsManager;
import com.escaperoom.game.utils.ThemeManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button   btnLogin, btnSignUp, btnLeaderboard;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        prefs = new PrefsManager(this);
        ThemeManager.apply(this, prefs.getTheme());

        // Request notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1001);
            }
        }

        // Auto-login if already logged in
        if (prefs.isLoggedIn()) { goSetup(); return; }

        etEmail       = findViewById(R.id.etEmail);
        etPassword    = findViewById(R.id.etPassword);
        btnLogin      = findViewById(R.id.btnLogin);
        btnSignUp     = findViewById(R.id.btnSignUp);
        btnLeaderboard= findViewById(R.id.btnLeaderboard);

        btnLogin.setOnClickListener(v -> {
            if (!validate()) return;
            prefs.saveEmail(etEmail.getText().toString().trim());
            prefs.setLoggedIn(true);
            Toast.makeText(this, "Login successful! Welcome!", Toast.LENGTH_SHORT).show();
            goSetup();
        });

        btnSignUp.setOnClickListener(v -> {
            if (!validate()) return;
            prefs.saveEmail(etEmail.getText().toString().trim());
            prefs.setLoggedIn(true);
            Toast.makeText(this, "Account created! Welcome!", Toast.LENGTH_SHORT).show();
            goSetup();
        });

        btnLeaderboard.setOnClickListener(v ->
            startActivity(new Intent(this, RecordsActivity.class)));
    }

    // Input validation: empty check + email format
    private boolean validate() {
        String email = etEmail.getText().toString().trim();
        String pass  = etPassword.getText().toString();
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required"); etEmail.requestFocus(); return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email"); etEmail.requestFocus(); return false;
        }
        if (pass.length() < 4) {
            etPassword.setError("Min 4 characters"); etPassword.requestFocus(); return false;
        }
        return true;
    }

    private void goSetup() {
        Intent i = new Intent(this, SetupActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i); finish();
    }
}
