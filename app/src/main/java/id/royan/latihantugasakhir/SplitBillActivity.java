package id.royan.latihantugasakhir;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class SplitBillActivity extends AppCompatActivity {
    private TextInputEditText etTotalBill;
    private TextInputEditText etNumPeople;
    private Button btnPaySplit;
    private TextView tvSplitResult;
    private SessionManager session;
    private double splitAmount;
    private int numPeople;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_split_bill);
        BackNavigation.configure(this);

        session = new SessionManager(this);
        etTotalBill = findViewById(R.id.etTotalBill);
        etNumPeople = findViewById(R.id.etNumPeople);
        Button btnCalculateSplit = findViewById(R.id.btnCalculateSplit);
        btnPaySplit = findViewById(R.id.btnPaySplit);
        tvSplitResult = findViewById(R.id.tvSplitResult);

        TextWatcher invalidateCalculation = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                splitAmount = 0;
                btnPaySplit.setVisibility(View.GONE);
                tvSplitResult.setText("");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
        etTotalBill.addTextChangedListener(invalidateCalculation);
        etNumPeople.addTextChangedListener(invalidateCalculation);

        btnCalculateSplit.setOnClickListener(v -> calculateSplit());
        btnPaySplit.setOnClickListener(v -> paySplit());
    }

    private void calculateSplit() {
        String totalText = etTotalBill.getText() == null
                ? ""
                : etTotalBill.getText().toString().trim();
        String peopleText = etNumPeople.getText() == null
                ? ""
                : etNumPeople.getText().toString().trim();

        if (totalText.isEmpty() || peopleText.isEmpty()) {
            Toast.makeText(this, "Masukkan total tagihan dan jumlah orang", Toast.LENGTH_SHORT)
                    .show();
            btnPaySplit.setVisibility(View.GONE);
            return;
        }

        double totalBill;
        int people;
        try {
            totalBill = Double.parseDouble(totalText);
            people = Integer.parseInt(peopleText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Tagihan atau jumlah orang tidak valid", Toast.LENGTH_SHORT)
                    .show();
            btnPaySplit.setVisibility(View.GONE);
            return;
        }

        if (!Double.isFinite(totalBill) || totalBill <= 0 || people <= 0) {
            Toast.makeText(this, "Nilai harus lebih besar dari 0", Toast.LENGTH_SHORT).show();
            btnPaySplit.setVisibility(View.GONE);
            return;
        }

        splitAmount = totalBill / people;
        numPeople = people;
        tvSplitResult.setText(
                "Setiap orang bayar: " + CurrencyFormatter.formatRupiah(splitAmount)
        );
        btnPaySplit.setVisibility(View.VISIBLE);
    }

    private void paySplit() {
        if (splitAmount <= 0) {
            return;
        }
        if (!session.deductBalance(splitAmount)) {
            Toast.makeText(this, "Saldo tidak cukup", Toast.LENGTH_SHORT).show();
            return;
        }

        session.addTransaction("Split Bill", splitAmount, "Patungan " + numPeople + " orang");
        NotificationHelper.showNotification(
                this,
                "Split Bill Berhasil",
                "Kamu membayar " + CurrencyFormatter.formatRupiah(splitAmount)
        );
        Toast.makeText(this, "Pembayaran berhasil!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
