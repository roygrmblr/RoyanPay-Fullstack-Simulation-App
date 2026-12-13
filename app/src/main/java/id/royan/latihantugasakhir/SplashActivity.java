package id.royan.latihantugasakhir;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView imgLogo = findViewById(R.id.imgLogo);
        OvershootInterpolator interpolator = new OvershootInterpolator();

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(imgLogo, "scaleX", 0f, 1f);
        scaleX.setDuration(1000);
        scaleX.setInterpolator(interpolator);
        scaleX.start();

        ObjectAnimator scaleY = ObjectAnimator.ofFloat(imgLogo, "scaleY", 0f, 1f);
        scaleY.setDuration(1000);
        scaleY.setInterpolator(interpolator);
        scaleY.start();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Class<?> destination = new SessionManager(this).isMaintenanceMode()
                    ? MaintenanceActivity.class
                    : MainActivity.class;
            Intent intent = new Intent(SplashActivity.this, destination);
            startActivity(intent);
            finish();
        }, 2500);
    }
}
