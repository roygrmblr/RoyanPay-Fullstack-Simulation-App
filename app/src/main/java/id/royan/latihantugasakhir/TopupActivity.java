package id.royan.latihantugasakhir;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class TopupActivity extends AppCompatActivity {
    private TextInputEditText etTopupAmount;
    private Button btnTopup;
    private TextView tvSaldo;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_topup);
        BackNavigation.configure(this);
        AnalyticsHelper.logScreenView(this, "TopupActivity");

        etTopupAmount = findViewById(R.id.etTopupAmount);
        btnTopup = findViewById(R.id.btnTopup);
        tvSaldo = findViewById(R.id.tvSaldo);
        session = new SessionManager(this);
        updateBalanceUI();

        btnTopup.setOnClickListener(v -> {
            AnalyticsHelper.logEvent(this, "Clicked_Topup");
            confirmTopup();
        });
    }

    private void confirmTopup() {
        String rawAmount = etTopupAmount.getText() == null
                ? ""
                : etTopupAmount.getText().toString().trim();
        String cleanAmount = rawAmount.replaceAll("[^\\d]", "");
        if (cleanAmount.isEmpty()) {
            etTopupAmount.setError("Nominal tidak valid");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(cleanAmount);
        } catch (NumberFormatException e) {
            etTopupAmount.setError("Nominal tidak valid");
            return;
        }
        if (!Double.isFinite(amount)) {
            etTopupAmount.setError("Nominal tidak valid");
            return;
        }
        etTopupAmount.setError(null);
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

        btnTopup.setEnabled(false);
        btnTopup.setText("Memproses...");
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            session.addBalance(amount);
            updateBalanceUI();
            session.addTransaction("Top Up", amount, "Via Bank");
            String formattedAmount = CurrencyFormatter.formatRupiah(amount);
            Toast.makeText(
                    this,
                    "Top Up " + formattedAmount + " Berhasil",
                    Toast.LENGTH_SHORT
            ).show();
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
