package id.royan.latihantugasakhir;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class AutoLogoutManager {
    private static final long TIMEOUT = 2L * 60 * 1000;
    private static final long WARNING_DELAY = TIMEOUT - 10_000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Context context;
    private final Runnable logoutRunnable;
    private final Runnable warningRunnable;

    public AutoLogoutManager(Context context) {
        this.context = context;
        logoutRunnable = () -> {
            Toast.makeText(
                    this.context,
                    "Sesi berakhir, silakan login kembali",
                    Toast.LENGTH_LONG
            ).show();
            new SessionManager(this.context).logout();
            Intent intent = new Intent(this.context, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            this.context.startActivity(intent);
        };
        warningRunnable = () -> {
            if (this.context instanceof AppCompatActivity) {
                AppCompatActivity activity = (AppCompatActivity) this.context;
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    new AlertDialog.Builder(activity)
                            .setTitle("Sesi Akan Berakhir")
                            .setMessage(
                                    "Anda akan logout dalam 10 detik karena tidak ada aktivitas."
                            )
                            .setPositiveButton("Tetap di Sini", (dialog, which) -> resetTimer())
                            .setCancelable(false)
                            .show();
                }
            }
        };
    }

    public void startTimer() {
        handler.removeCallbacks(logoutRunnable);
        handler.removeCallbacks(warningRunnable);
        handler.postDelayed(logoutRunnable, TIMEOUT);
        handler.postDelayed(warningRunnable, WARNING_DELAY);
    }

    public void stopTimer() {
        handler.removeCallbacks(logoutRunnable);
        handler.removeCallbacks(warningRunnable);
    }

    public void resetTimer() {
        startTimer();
    }
}
