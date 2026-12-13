package id.royan.latihantugasakhir;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class TransferActivity extends AppCompatActivity {
    private TextInputEditText etReceiver;
    private TextInputEditText etAmount;
    private Button btnSubmitTransfer;
    private TextView tvSaldo;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transfer);
        BackNavigation.configure(this);
        AnalyticsHelper.logScreenView(this, "TransferActivity");

        session = new SessionManager(this);
        etReceiver = findViewById(R.id.etReceiver);
        etAmount = findViewById(R.id.etAmount);
        btnSubmitTransfer = findViewById(R.id.btnSubmitTransfer);
        tvSaldo = findViewById(R.id.tvSaldo);
        updateBalanceUI();

        String receiver = getIntent().getStringExtra("EXTRA_RECEIVER");
        if (receiver != null) {
            etReceiver.setText(receiver);
        }

        btnSubmitTransfer.setOnClickListener(v -> {
            AnalyticsHelper.logEvent(this, "Clicked_Transfer");
            submitTransfer();
        });
    }

    private void submitTransfer() {
        String receiver = etReceiver.getText() == null
                ? ""
                : etReceiver.getText().toString().trim();
        String rawAmount = etAmount.getText() == null
                ? ""
                : etAmount.getText().toString().trim();

        if (receiver.isEmpty()) {
            Toast.makeText(this, "Lengkapi semua data", Toast.LENGTH_SHORT).show();
            return;
        }

        String cleanAmount = rawAmount.replaceAll("[^\\d]", "");
        if (cleanAmount.isEmpty()) {
            etAmount.setError("Nominal tidak valid");
            return;
        }

        if (receiver.isEmpty()) {
            Toast.makeText(this, "Lengkapi semua data", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(cleanAmount);
        } catch (NumberFormatException e) {
            etAmount.setError("Nominal tidak valid");
            return;
        }
        if (!Double.isFinite(amount)) {
            etAmount.setError("Nominal tidak valid");
            return;
        }
        etAmount.setError(null);
        if (amount < 10000) {
            Toast.makeText(this, "Minimal Rp 10.000", Toast.LENGTH_SHORT).show();
            return;
        }

        if (session.isDemoMode()) {
            Toast.makeText(
                    this,
                    "Mode Demo aktif. Transaksi dibatasi!",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        if (!session.deductBalance(amount)) {
            Toast.makeText(this, "Saldo tidak cukup!", Toast.LENGTH_SHORT).show();
            return;
        }
        updateBalanceUI();
        session.addTransaction("Transfer Keluar", amount, "Ke " + receiver);

        btnSubmitTransfer.setEnabled(false);
        btnSubmitTransfer.setText("Memproses...");
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            String formattedAmount = CurrencyFormatter.formatRupiah(amount);
            Toast.makeText(
                    this,
                    "Transfer " + formattedAmount + " ke " + receiver + " Berhasil",
                    Toast.LENGTH_SHORT
            ).show();
            NotificationHelper.createNotificationChannel(this);
            NotificationHelper.showNotification(
                    this,
                    "Transfer Berhasil",
                    formattedAmount + " terkirim ke " + receiver
            );
            finish();
        }, 1500);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session != null && tvSaldo != null) {
            updateBalanceUI();
        }
    }

    private void updateBalanceUI() {
        tvSaldo.setText("Saldo: " + CurrencyFormatter.formatRupiah(session.getBalance()));
    }
}
