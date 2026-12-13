package id.royan.latihantugasakhir;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class RatingActivity extends AppCompatActivity {
    private RatingBar ratingBar;
    private TextInputEditText etReview;
    private Button btnSubmitRating;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating);
        BackNavigation.configure(this);

        ratingBar = findViewById(R.id.ratingBar);
        etReview = findViewById(R.id.etReview);
        btnSubmitRating = findViewById(R.id.btnSubmitRating);
        btnSubmitRating.setOnClickListener(v -> submitRating());
    }

    private void submitRating() {
        float rating = ratingBar.getRating();
        if (rating == 0) {
            Toast.makeText(
                    this,
                    "Silakan pilih bintang terlebih dahulu",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Toast.makeText(
                this,
                "Terima kasih atas rating " + (int) rating + " bintang!",
                Toast.LENGTH_SHORT
        ).show();
        finish();
    }
}
