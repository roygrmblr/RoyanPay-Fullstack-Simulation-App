package id.royan.latihantugasakhir;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {
    private SwitchMaterial switchNotification;
    private SwitchMaterial switchBiometric;
    private RadioGroup rgLanguage;
    private Button btnSaveSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        BackNavigation.configure(this);

        switchNotification = findViewById(R.id.switchNotification);
        switchBiometric = findViewById(R.id.switchBiometric);
        rgLanguage = findViewById(R.id.rgLanguage);
        btnSaveSettings = findViewById(R.id.btnSaveSettings);

        SharedPreferences preferences = getSharedPreferences("RoyanPrefs", MODE_PRIVATE);
        switchNotification.setChecked(preferences.getBoolean("notifications_enabled", false));
        switchBiometric.setChecked(preferences.getBoolean("biometric_enabled", false));
        String language = preferences.getString("language", "Bahasa Indonesia");
        rgLanguage.check("English".equals(language)
                ? R.id.rbEnglish
                : R.id.rbBahasaIndonesia);

        btnSaveSettings.setOnClickListener(v -> {
            RadioButton selectedLanguage = findViewById(rgLanguage.getCheckedRadioButtonId());
            String languageText = selectedLanguage == null
                    ? "Bahasa Indonesia"
                    : selectedLanguage.getText().toString();

            preferences.edit()
                    .putBoolean("notifications_enabled", switchNotification.isChecked())
                    .putBoolean("biometric_enabled", switchBiometric.isChecked())
                    .putString("language", languageText)
                    .apply();

            if ("English".equals(languageText)) {
                Toast.makeText(
                        this,
                        "Language changed to English (Simulasi)",
                        Toast.LENGTH_SHORT
                ).show();
            }
            Toast.makeText(this, "Pengaturan disimpan", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
