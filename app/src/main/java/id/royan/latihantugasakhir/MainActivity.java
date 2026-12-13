package id.royan.latihantugasakhir;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {
    private static final long LOADING_DELAY_MS = 1500;

    private SessionManager session;
    private Button btnLogin;
    private TextInputEditText etUsername;
    private TextInputEditText etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        session = new SessionManager(this);
        btnLogin = findViewById(R.id.btnLogin);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        TextView tvRegister = findViewById(R.id.tvRegister);

        if (session.isLoggedIn()) {
            openPinScreen();
            return;
        }

        btnLogin.setOnClickListener(v -> login());
        tvRegister.setOnClickListener(v ->
                Toast.makeText(
                        this,
                        "Silakan hubungi CS untuk pendaftaran",
                        Toast.LENGTH_SHORT
                ).show());
    }

    private void login() {
        String username = etUsername.getText() == null
                ? ""
                : etUsername.getText().toString().trim();
        String password = etPassword.getText() == null
                ? ""
                : etPassword.getText().toString();

        boolean isValid = true;
        if (username.isEmpty()) {
            etUsername.setError("Username wajib diisi");
            isValid = false;
        } else {
            etUsername.setError(null);
        }
        if (password.isEmpty()) {
            etPassword.setError("Password wajib diisi");
            isValid = false;
        } else {
            etPassword.setError(null);
        }
        if (!isValid) {
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Memproses...");
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            btnLogin.setEnabled(true);
            btnLogin.setText("Login");
            session.saveLogin(username, "dummy_token_123");
            if ("demo".equalsIgnoreCase(username)) {
                session.setDemoMode(true);
                session.saveBalance(1000000.0);
            } else {
                session.setDemoMode(false);
                session.saveBalance(1500000.0);
            }
            Toast.makeText(this, "Login Berhasil", Toast.LENGTH_SHORT).show();
            openPinScreen();
        }, LOADING_DELAY_MS);
    }

    private void openPinScreen() {
        startActivity(new Intent(this, PinActivity.class));
        finish();
    }
}
