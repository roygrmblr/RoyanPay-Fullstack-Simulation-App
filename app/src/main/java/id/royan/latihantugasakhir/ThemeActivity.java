package id.royan.latihantugasakhir;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class ThemeActivity extends AppCompatActivity {
    private SessionManager session;
    private int selectedThemeColor = 0;
    private String selectedThemeName = "";

    private MaterialCardView cardBlue;
    private MaterialCardView cardGreen;
    private MaterialCardView cardPurple;
    private MaterialCardView cardDark;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_theme);
        BackNavigation.configure(this);

        session = new SessionManager(this);
        cardBlue = findViewById(R.id.cardBlue);
        cardGreen = findViewById(R.id.cardGreen);
        cardPurple = findViewById(R.id.cardPurple);
        cardDark = findViewById(R.id.cardDark);
        Button btnApplyTheme = findViewById(R.id.btnApplyTheme);

        cardBlue.setOnClickListener(v -> selectTheme(cardBlue, "blue", Color.parseColor("#0066AE")));
        cardGreen.setOnClickListener(v ->
                selectTheme(cardGreen, "green", Color.parseColor("#00875A")));
        cardPurple.setOnClickListener(v ->
                selectTheme(cardPurple, "purple", Color.parseColor("#6200EE")));
        cardDark.setOnClickListener(v ->
                selectTheme(cardDark, "dark", Color.parseColor("#1A1A1A")));

        restoreSelection();
        btnApplyTheme.setOnClickListener(v -> applyTheme());
    }

    private void restoreSelection() {
        switch (session.getThemeColor()) {
            case "green":
                selectTheme(cardGreen, "green", Color.parseColor("#00875A"));
                break;
            case "purple":
                selectTheme(cardPurple, "purple", Color.parseColor("#6200EE"));
                break;
            case "dark":
                selectTheme(cardDark, "dark", Color.parseColor("#1A1A1A"));
                break;
            case "blue":
            default:
                selectTheme(cardBlue, "blue", Color.parseColor("#0066AE"));
                break;
        }
    }

    private void selectTheme(MaterialCardView selectedCard, String name, int color) {
        for (MaterialCardView card : new MaterialCardView[]{
                cardBlue, cardGreen, cardPurple, cardDark
        }) {
            card.setStrokeWidth(0);
        }
        selectedCard.setStrokeColor(ColorStateList.valueOf(Color.WHITE));
        selectedCard.setStrokeWidth((int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                4,
                getResources().getDisplayMetrics()
        ));
        selectedThemeName = name;
        selectedThemeColor = color;
    }

    private void applyTheme() {
        if (selectedThemeName.isEmpty() || selectedThemeColor == 0) {
            Toast.makeText(this, "Pilih tema terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        session.setThemeColor(selectedThemeName);
        getWindow().setStatusBarColor(selectedThemeColor);
        Toast.makeText(this, "Tema berhasil diubah!", Toast.LENGTH_SHORT).show();
        recreate();
    }
}
