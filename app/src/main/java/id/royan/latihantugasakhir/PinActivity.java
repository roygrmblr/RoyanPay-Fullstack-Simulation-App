package id.royan.latihantugasakhir;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class PinActivity extends AppCompatActivity {
    private static final int PIN_LENGTH = 6;
    private static final String DEFAULT_PIN = "123456";

    private TextView tvPinDots;
    private final StringBuilder enteredPin = new StringBuilder();
    private Button[] numberButtons;
    private Button btnDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin);

        tvPinDots = findViewById(R.id.tvPinDots);
        numberButtons = new Button[] {
                findViewById(R.id.btn0),
                findViewById(R.id.btn1),
                findViewById(R.id.btn2),
                findViewById(R.id.btn3),
                findViewById(R.id.btn4),
                findViewById(R.id.btn5),
                findViewById(R.id.btn6),
                findViewById(R.id.btn7),
                findViewById(R.id.btn8),
                findViewById(R.id.btn9)
        };
        btnDelete = findViewById(R.id.btnDelete);
        TextView tvForgotPin = findViewById(R.id.tvForgotPin);
        ImageView ivFingerprint = findViewById(R.id.ivFingerprint);
        BiometricManager biometricManager = BiometricManager.from(this);
        boolean biometricAvailable = biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
        ) == BiometricManager.BIOMETRIC_SUCCESS;
        ivFingerprint.setVisibility(biometricAvailable ? View.VISIBLE : View.GONE);

        for (int digit = 0; digit < numberButtons.length; digit++) {
            final String value = String.valueOf(digit);
            numberButtons[digit].setOnClickListener(v -> appendDigit(value));
            addPressAnimation(numberButtons[digit]);
        }

        btnDelete.setOnClickListener(v -> deleteLastDigit());
        addPressAnimation(btnDelete);
        tvForgotPin.setOnClickListener(v ->
                Toast.makeText(this, "Hubungi CS", Toast.LENGTH_SHORT).show());
        ivFingerprint.setOnClickListener(v -> authenticateBiometric());
        updatePinDots();
    }

    private void authenticateBiometric() {
        BiometricPrompt biometricPrompt = new BiometricPrompt(
                this,
                ContextCompat.getMainExecutor(this),
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(
                            BiometricPrompt.AuthenticationResult result
                    ) {
                        super.onAuthenticationSucceeded(result);
                        Toast.makeText(
                                PinActivity.this,
                                "Sidik jari dikenali!",
                                Toast.LENGTH_SHORT
                        ).show();
                        startActivity(new Intent(PinActivity.this, DashboardActivity.class));
                        finishAffinity();
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        Toast.makeText(
                                PinActivity.this,
                                "Gagal: " + errString,
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();
                        Toast.makeText(
                                PinActivity.this,
                                "Sidik jari tidak dikenali",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Login Biometrik")
                .setSubtitle("Gunakan sidik jari Anda")
                .setNegativeButtonText("Batal")
                .build();
        biometricPrompt.authenticate(promptInfo);
    }

    private void addPressAnimation(View view) {
        view.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).start();
            } else if (event.getAction() == MotionEvent.ACTION_UP
                    || event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
            }
            return false;
        });
    }

    private void appendDigit(String digit) {
        if (enteredPin.length() >= PIN_LENGTH) {
            return;
        }

        enteredPin.append(digit);
        updatePinDots();
        if (enteredPin.length() == PIN_LENGTH) {
            if (enteredPin.toString().equals(DEFAULT_PIN)) {
                Toast.makeText(this, "PIN Benar", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, DashboardActivity.class));
                finishAffinity();
            } else {
                Toast.makeText(this, "PIN Salah, coba lagi", Toast.LENGTH_SHORT).show();
                enteredPin.setLength(0);
                updatePinDots();
            }
        }
    }

    private void deleteLastDigit() {
        if (enteredPin.length() > 0) {
            enteredPin.deleteCharAt(enteredPin.length() - 1);
            updatePinDots();
        }
    }

    private void updatePinDots() {
        StringBuilder dots = new StringBuilder();
        for (int i = 0; i < PIN_LENGTH; i++) {
            if (i > 0) {
                dots.append(' ');
            }
            dots.append(i < enteredPin.length() ? '●' : '○');
        }
        tvPinDots.setText(dots);
    }
}
