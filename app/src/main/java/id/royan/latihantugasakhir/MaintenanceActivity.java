package id.royan.latihantugasakhir;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MaintenanceActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maintenance);
        BackNavigation.configure(this);

        Button btnRetryMaintenance = findViewById(R.id.btnRetryMaintenance);
        btnRetryMaintenance.setOnClickListener(v -> {
            new SessionManager(this).setMaintenanceMode(false);
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }
}
