package com.example.lab9;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private CheckBox cbAllowNeg;
    private RadioButton rb6000, rb6400;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        cbAllowNeg = findViewById(R.id.cbAllowNegative);
        rb6000 = findViewById(R.id.rb6000);
        rb6400 = findViewById(R.id.rb6400);
        Button btnSave = findViewById(R.id.btnSave);

        load();

        btnSave.setOnClickListener(v -> {
            int mils = rb6400.isChecked() ? 6400 : 6000;
            boolean allow = cbAllowNeg.isChecked();

            SharedPreferences sp = getSharedPreferences(Prefs.PREF_NAME, MODE_PRIVATE);
            sp.edit()
                    .putBoolean(Prefs.KEY_ALLOW_NEG, allow)
                    .putInt(Prefs.KEY_MILS, mils)
                    .apply();

            Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void load() {
        SharedPreferences sp = getSharedPreferences(Prefs.PREF_NAME, MODE_PRIVATE);
        boolean allow = sp.getBoolean(Prefs.KEY_ALLOW_NEG, true);
        int mils = sp.getInt(Prefs.KEY_MILS, 6000);

        cbAllowNeg.setChecked(allow);
        if (mils == 6400) rb6400.setChecked(true); else rb6000.setChecked(true);
    }
}
