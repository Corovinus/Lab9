package com.example.lab9;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etValue;
    private RadioButton rbRadToUnit;
    private Spinner spUnit;
    private TextView tvResult, tvCoeff;
    private CheckBox cbShowCoeff;
    private ImageView imgArrow;

    private GestureDetector gestureDetector;

    private boolean allowNegative = true;
    private int mils = 6000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etValue = findViewById(R.id.etValue);
        rbRadToUnit = findViewById(R.id.rbRadToUnit);
        spUnit = findViewById(R.id.spUnit);
        tvResult = findViewById(R.id.tvResult);
        tvCoeff = findViewById(R.id.tvCoeff);
        cbShowCoeff = findViewById(R.id.cbShowCoeff);
        imgArrow = findViewById(R.id.imgArrow);

        // Spinner (ComboBox)
        ArrayAdapter<AngleUnit> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, AngleUnit.values());
        spUnit.setAdapter(adapter);

        Button btnConvert = findViewById(R.id.btnConvert);
        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnSettings = findViewById(R.id.btnSettings);

        btnConvert.setOnClickListener(v -> convertWithAnimation());
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        // Жесты: свайп влево/вправо
        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            private static final int SWIPE_THRESHOLD = 100;
            private static final int SWIPE_VELOCITY = 100;

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                float dx = e2.getX() - e1.getX();
                if (Math.abs(dx) > Math.abs(e2.getY() - e1.getY())
                        && Math.abs(dx) > SWIPE_THRESHOLD
                        && Math.abs(velocityX) > SWIPE_VELOCITY) {

                    if (dx < 0) startActivity(new Intent(MainActivity.this, HistoryActivity.class));
                    else startActivity(new Intent(MainActivity.this, SettingsActivity.class));
                    return true;
                }
                return false;
            }
        });

        View root = findViewById(R.id.rootMain);
        root.setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSettings();
    }

    private void loadSettings() {
        SharedPreferences sp = getSharedPreferences(Prefs.PREF_NAME, MODE_PRIVATE);
        allowNegative = sp.getBoolean(Prefs.KEY_ALLOW_NEG, true);
        mils = sp.getInt(Prefs.KEY_MILS, 6000);
    }

    private void convertWithAnimation() {
        // анимация: поворот иконки
        ObjectAnimator anim = ObjectAnimator.ofFloat(imgArrow, "rotation", 0f, 360f);
        anim.setDuration(450);
        anim.start();

        doConvert();
    }

    private void doConvert() {
        String raw = etValue.getText().toString().trim();
        tvCoeff.setText("");

        if (raw.isEmpty()) {
            toast("Введите число.");
            return;
        }

        double x;
        try {
            x = Double.parseDouble(raw.replace(',', '.'));
        } catch (Exception e) {
            toast("Недопустимый ввод данных (не число).");
            return;
        }

        // Требование: 0/отрицательные если не предусмотрены
        if (!allowNegative && x <= 0) {
            tvResult.setText("Результат: недопустимый ввод данных (<= 0 запрещено).");
            return;
        }

        AngleUnit unit = (AngleUnit) spUnit.getSelectedItem();
        boolean radToUnit = rbRadToUnit.isChecked();

        double out;
        if (radToUnit) out = AngleConverter.radToUnit(x, unit, mils);
        else out = AngleConverter.unitToRad(x, unit, mils);

        tvResult.setText("Результат: " + String.format(Locale.US, "%.10f", out));

        // Требование про деление на 0: делаем коэффициент output/input
        if (cbShowCoeff.isChecked()) {
            if (x == 0.0) {
                tvCoeff.setText("Коэффициент: недопустимая операция (деление на 0).");
            } else {
                double k = out / x;
                tvCoeff.setText("Коэффициент output/input: " + String.format(Locale.US, "%.10f", k));
            }
        }

        // JSON история
        String dir = radToUnit ? "rad → " : unit.title + " → rad";
        String rec = dir + " : " + x + " => " + out + (unit == AngleUnit.MIL ? (" (mils=" + mils + ")") : "");
        HistoryStore.add(this, rec);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
