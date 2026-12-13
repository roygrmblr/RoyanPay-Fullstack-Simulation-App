package id.royan.latihantugasakhir;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class QrScanActivity extends AppCompatActivity {
    private ObjectAnimator scanAnimator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scan);
        BackNavigation.configure(this);

        FrameLayout scannerBox = findViewById(R.id.scannerBox);
        View scanLine = findViewById(R.id.scanLine);
        Button btnSimulateScan = findViewById(R.id.btnSimulateScan);
        scannerBox.post(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            float travelDistance = Math.max(
                    0,
                    scannerBox.getHeight() - scanLine.getHeight()
            );
            scanAnimator = ObjectAnimator.ofFloat(
                    scanLine,
                    View.TRANSLATION_Y,
                    0f,
                    travelDistance
            );
            scanAnimator.setDuration(1500);
            scanAnimator.setRepeatMode(ValueAnimator.REVERSE);
            scanAnimator.setRepeatCount(ValueAnimator.INFINITE);
            scanAnimator.start();
        });

        btnSimulateScan.setOnClickListener(v -> {
            if (scanAnimator != null) {
                scanAnimator.cancel();
            }
            String receiver = "Budi Santoso";
            Toast.makeText(
                    this,
                    "QR terdeteksi!",
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(this, TransferActivity.class);
            intent.putExtra("EXTRA_RECEIVER", receiver);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onDestroy() {
        if (scanAnimator != null) {
            scanAnimator.cancel();
        }
        super.onDestroy();
    }
}
