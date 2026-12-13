package id.royan.latihantugasakhir;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class PaymentActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);
        BackNavigation.configure(this);

        Button btnBackPayment = findViewById(R.id.btnBackPayment);
        CardView cardListrik = findViewById(R.id.cardListrik);
        CardView cardPulsa = findViewById(R.id.cardPulsa);
        CardView cardBpjs = findViewById(R.id.cardBpjs);
        CardView cardPaketData = findViewById(R.id.cardPaketData);

        btnBackPayment.setOnClickListener(v -> finish());
        setPaymentConfirmation(cardListrik, "Listrik PLN");
        setPaymentConfirmation(cardPulsa, "Pulsa & Data");
        setPaymentConfirmation(cardBpjs, "BPJS Kesehatan");
        setPaymentConfirmation(cardPaketData, "Paket Data Internet");
    }

    private void setPaymentConfirmation(View card, String serviceName) {
        card.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Konfirmasi Pembayaran")
                .setMessage("Anda akan membayar tagihan " + serviceName + ". Lanjutkan?")
                .setPositiveButton("Ya", (dialog, which) ->
                        Toast.makeText(
                                this,
                                "Pembayaran " + serviceName + " Berhasil (Simulasi)",
                                Toast.LENGTH_SHORT
                        ).show())
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .show());
    }
}
