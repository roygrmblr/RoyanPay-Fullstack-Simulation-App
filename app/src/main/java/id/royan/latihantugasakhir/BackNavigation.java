package id.royan.latihantugasakhir;

import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public final class BackNavigation {
    private BackNavigation() {
    }

    public static void configure(AppCompatActivity activity) {
        ImageView btnBack = activity.findViewById(R.id.btnBack);
        if (btnBack == null) {
            throw new IllegalStateException("Secondary screen is missing its back button");
        }
        btnBack.setOnClickListener(v -> activity.finish());
    }
}
