package id.royan.latihantugasakhir;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class ProfileActivity extends AppCompatActivity {
    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView btnEditProfile;
    private TextView btnDarkMode;
    private TextView btnLogoutProfile;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        BackNavigation.configure(this);
        AnalyticsHelper.logScreenView(this, "ProfileActivity");

        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnDarkMode = findViewById(R.id.btnDarkMode);
        btnLogoutProfile = findViewById(R.id.btnLogoutProfile);
        TextView btnRateApp = findViewById(R.id.btnRateApp);
        Button btnChooseTheme = findViewById(R.id.btnChooseTheme);
        Button btnExportData = findViewById(R.id.btnExportData);
        Button btnAboutApp = findViewById(R.id.btnAboutApp);

        session = new SessionManager(this);
        tvProfileName.setText(session.getUsername());

        btnEditProfile.setOnClickListener(v ->
                Toast.makeText(this, "Fitur edit profil segera hadir", Toast.LENGTH_SHORT).show());

        btnDarkMode.setOnClickListener(v -> {
            int currentMode = AppCompatDelegate.getDefaultNightMode();
            int newMode = currentMode == AppCompatDelegate.MODE_NIGHT_YES
                    ? AppCompatDelegate.MODE_NIGHT_NO
                    : AppCompatDelegate.MODE_NIGHT_YES;
            AppCompatDelegate.setDefaultNightMode(newMode);
            Toast.makeText(this, "Mode diubah", Toast.LENGTH_SHORT).show();
        });
        btnRateApp.setOnClickListener(v ->
                startActivity(new Intent(this, RatingActivity.class)));
        btnChooseTheme.setOnClickListener(v ->
                startActivity(new Intent(this, ThemeActivity.class)));
        btnExportData.setOnClickListener(v ->
                ExportHelper.exportTransactionsToFile(this, session.getTransactions()));
        btnAboutApp.setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));

        btnLogoutProfile.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setMessage("Yakin ingin keluar?")
                .setPositiveButton("Keluar", (dialog, which) -> {
                    session.logout();
                    startActivity(new Intent(this, MainActivity.class));
                    finishAffinity();
                })
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .show());
    }
}
