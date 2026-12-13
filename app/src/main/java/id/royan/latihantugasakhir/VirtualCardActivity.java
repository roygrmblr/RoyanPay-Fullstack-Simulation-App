package id.royan.latihantugasakhir;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class VirtualCardActivity extends AppCompatActivity {
    private MaterialCardView cardFront;
    private MaterialCardView cardBack;
    private Button btnFlipCard;
    private boolean isFront = true;
    private boolean isAnimating;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_virtual_card);
        BackNavigation.configure(this);

        cardFront = findViewById(R.id.cardFront);
        cardBack = findViewById(R.id.cardBack);
        btnFlipCard = findViewById(R.id.btnFlipCard);
        float cameraDistance = getResources().getDisplayMetrics().density * 8000;
        cardFront.setCameraDistance(cameraDistance);
        cardBack.setCameraDistance(cameraDistance);
        btnFlipCard.setOnClickListener(v -> flipCard());
    }

    private void flipCard() {
        if (isAnimating) {
            return;
        }

        isAnimating = true;
        btnFlipCard.setEnabled(false);
        MaterialCardView outgoing = isFront ? cardFront : cardBack;
        MaterialCardView incoming = isFront ? cardBack : cardFront;

        ObjectAnimator hideOutgoing = ObjectAnimator.ofFloat(outgoing, View.ROTATION_Y, 0f, 90f);
        hideOutgoing.setDuration(250);
        hideOutgoing.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                outgoing.setVisibility(View.GONE);
                outgoing.setRotationY(0f);
                incoming.setRotationY(-90f);
                incoming.setVisibility(View.VISIBLE);

                ObjectAnimator showIncoming =
                        ObjectAnimator.ofFloat(incoming, View.ROTATION_Y, -90f, 0f);
                showIncoming.setDuration(250);
                showIncoming.addListener(new Animator.AnimatorListener() {
                    @Override
                    public void onAnimationStart(Animator animator) {
                    }

                    @Override
                    public void onAnimationEnd(Animator animator) {
                        isFront = !isFront;
                        isAnimating = false;
                        btnFlipCard.setEnabled(true);
                    }

                    @Override
                    public void onAnimationCancel(Animator animator) {
                        isAnimating = false;
                        btnFlipCard.setEnabled(true);
                    }

                    @Override
                    public void onAnimationRepeat(Animator animator) {
                    }
                });
                showIncoming.start();
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                isAnimating = false;
                btnFlipCard.setEnabled(true);
            }

            @Override
            public void onAnimationRepeat(Animator animation) {
            }
        });
        hideOutgoing.start();
    }
}
