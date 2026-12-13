package id.royan.latihantugasakhir;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.animation.ValueAnimator;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.viewpager2.widget.ViewPager2;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {
    private TextView tvUserName;
    private TextView tvBalance;
    private View btnTransfer;
    private View btnTopup;
    private View btnPayment;
    private View btnHistory;
    private Button btnLogout;
    private ImageView ivToggleBalance;
    private BottomNavigationView bottomNav;
    private SwipeRefreshLayout swipeRefresh;
    private ViewPager2 viewPagerPromo;
    private TextView tvRekening;
    private SessionManager session;
    private AutoLogoutManager autoLogoutManager;
    private final String accountNumber = "1234567890";
    private long backPressedTime;
    private Toast backToast;
    private final Handler autoSlideHandler = new Handler(Looper.getMainLooper());
    private final Runnable autoSlide = new Runnable() {
        @Override
        public void run() {
            if (viewPagerPromo == null || viewPagerPromo.getAdapter() == null) {
                return;
            }
            int itemCount = viewPagerPromo.getAdapter().getItemCount();
            if (itemCount == 0) {
                return;
            }
            int nextItem = (viewPagerPromo.getCurrentItem() + 1) % itemCount;
            viewPagerPromo.setCurrentItem(nextItem, true);
            autoSlideHandler.postDelayed(this, 3000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        AnalyticsHelper.logScreenView(this, "DashboardActivity");
        // Secure account information from screenshots and Recent Apps previews.
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
        );

        View dashboardRoot = findViewById(R.id.dashboardRoot);
        View dashboardContent = findViewById(R.id.dashboardContent);
        int nightModeFlags = getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        int backgroundColor = nightModeFlags == Configuration.UI_MODE_NIGHT_YES
                ? Color.parseColor("#121212")
                : Color.parseColor("#F5F7FA");
        dashboardRoot.setBackgroundColor(backgroundColor);
        dashboardContent.setBackgroundColor(backgroundColor);

        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        autoLogoutManager = new AutoLogoutManager(this);
        autoLogoutManager.startTimer();

        tvUserName = findViewById(R.id.tvUserName);
        tvBalance = findViewById(R.id.tvBalance);
        tvRekening = findViewById(R.id.tvRekening);
        ivToggleBalance = findViewById(R.id.ivToggleBalance);
        btnTransfer = findViewById(R.id.btnTransfer);
        btnTopup = findViewById(R.id.btnTopup);
        btnPayment = findViewById(R.id.btnPayment);
        btnHistory = findViewById(R.id.btnHistory);
        btnLogout = findViewById(R.id.btnLogout);
        ImageView btnSettings = findViewById(R.id.btnSettings);
        ImageView ivNotifIcon = findViewById(R.id.ivNotifIcon);
        TextView tvMutasi = findViewById(R.id.tvMutasi);
        TextView tvRekeningLain = findViewById(R.id.tvRekeningLain);
        View menuSplitBill = findViewById(R.id.menuSplitBill);
        View btnVirtualCard = findViewById(R.id.btnVirtualCard);
        bottomNav = findViewById(R.id.bottomNav);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        viewPagerPromo = findViewById(R.id.viewPagerPromo);
        FloatingActionButton fabQris = findViewById(R.id.fabQris);
        List<PromoItem> promoItems = Arrays.asList(
                new PromoItem("Total 600.000+ Hadiah Siap Dimenangkan!", Color.parseColor("#0066AE")),
                new PromoItem("Nikmati Promo RoyanPay Hari Ini", Color.parseColor("#00875A")),
                new PromoItem("Transaksi Mudah dan Aman", Color.parseColor("#6200EE"))
        );
        viewPagerPromo.setAdapter(new PromoAdapter(promoItems));

        String username = session.getUsername();
        tvUserName.setText(username.toUpperCase(Locale.ROOT));
        tvRekening.setText("Rekening: " + accountNumber);
        applyThemeColor();
        updateBalanceUI();
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        tvBalance.startAnimation(slideUp);
        btnTransfer.startAnimation(slideUp);

        ivToggleBalance.setOnClickListener(v -> {
            session.setBalanceVisible(!session.isBalanceVisible());
            updateBalanceUI();
        });
        btnTransfer.setOnClickListener(v -> {
            AnalyticsHelper.logEvent(this, "Clicked_Transfer");
            navigateTo(TransferActivity.class);
        });
        tvRekening.setOnClickListener(v -> copyAccountNumber());
        btnTopup.setOnClickListener(v -> {
            AnalyticsHelper.logEvent(this, "Clicked_Topup");
            navigateTo(TopupActivity.class);
        });
        btnPayment.setOnClickListener(v -> navigateTo(PaymentActivity.class));
        tvMutasi.setOnClickListener(v -> navigateTo(HistoryActivity.class));
        tvRekeningLain.setOnClickListener(v -> navigateTo(PaymentActivity.class));
        menuSplitBill.setOnClickListener(v -> navigateTo(SplitBillActivity.class));
        btnVirtualCard.setOnClickListener(v -> navigateTo(VirtualCardActivity.class));
        ivNotifIcon.setOnClickListener(v -> navigateTo(NotificationActivity.class));
        btnSettings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
        btnHistory.setOnClickListener(v -> navigateTo(HistoryActivity.class));
        fabQris.setOnClickListener(v -> navigateTo(QrScanActivity.class));
        swipeRefresh.setOnRefreshListener(() -> new Handler(Looper.getMainLooper())
                .postDelayed(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    updateBalanceUI();
                    swipeRefresh.setRefreshing(false);
                    Toast.makeText(this, "Data diperbarui", Toast.LENGTH_SHORT).show();
                }, 1500));
        btnLogout.setOnClickListener(v -> {
            session.logout();
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_beranda) {
                return true;
            } else if (itemId == R.id.nav_aktivitas) {
                navigateTo(HistoryActivity.class);
                return true;
            } else if (itemId == R.id.nav_qris) {
                navigateTo(QrScanActivity.class);
                return true;
            } else if (itemId == R.id.nav_akun) {
                navigateTo(ProfileActivity.class);
                return true;
            }
            return false;
        });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    1001
            );
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewPagerPromo != null) {
            autoSlideHandler.removeCallbacks(autoSlide);
            autoSlideHandler.postDelayed(autoSlide, 3000);
        }
        if (session != null && tvBalance != null) {
            applyThemeColor();
            updateBalanceUI();
        }
        if (autoLogoutManager != null) {
            autoLogoutManager.startTimer();
        }
    }

    @Override
    protected void onPause() {
        autoSlideHandler.removeCallbacks(autoSlide);
        if (autoLogoutManager != null) {
            autoLogoutManager.stopTimer();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        autoSlideHandler.removeCallbacks(autoSlide);
        super.onDestroy();
    }

    @Override
    public void onUserInteraction() {
        super.onUserInteraction();
        if (autoLogoutManager != null) {
            autoLogoutManager.resetTimer();
        }
    }

    @Override
    public void onBackPressed() {
        if (backPressedTime + 2000 > System.currentTimeMillis()) {
            if (backToast != null) {
                backToast.cancel();
            }
            super.onBackPressed();
            return;
        }

        backToast = Toast.makeText(
                getBaseContext(),
                "Tekan sekali lagi untuk keluar",
                Toast.LENGTH_SHORT
        );
        backToast.show();
        backPressedTime = System.currentTimeMillis();
    }

    private void updateBalanceUI() {
        if (session.isBalanceVisible()) {
            animateBalance(session.getBalance());
        } else {
            tvBalance.setText("IDR **** ****");
        }
    }

    private void copyAccountNumber() {
        ClipboardManager clipboard = (ClipboardManager)
                getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) {
            Toast.makeText(this, "Tidak dapat menyalin nomor rekening", Toast.LENGTH_SHORT).show();
            return;
        }

        ClipData clip = ClipData.newPlainText("Nomor Rekening", accountNumber);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(
                this,
                "Nomor rekening disalin: " + accountNumber,
                Toast.LENGTH_SHORT
        ).show();
    }

    private void applyThemeColor() {
        int color;
        switch (session.getThemeColor()) {
            case "green":
                color = Color.parseColor("#00875A");
                break;
            case "purple":
                color = Color.parseColor("#6200EE");
                break;
            case "dark":
                color = Color.parseColor("#1A1A1A");
                break;
            case "blue":
            default:
                color = Color.parseColor("#0066AE");
                break;
        }
        getWindow().setStatusBarColor(color);
    }

    private void animateBalance(double targetBalance) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) targetBalance);
        animator.setDuration(1000);
        animator.addUpdateListener(animation -> {
            float animatedBalance = (float) animation.getAnimatedValue();
            tvBalance.setText(CurrencyFormatter.formatRupiah(animatedBalance));
        });
        animator.start();
    }

    private void navigateTo(Class<?> destination) {
        Intent intent = new Intent(this, destination);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private static class PromoItem {
        final String title;
        final int color;

        PromoItem(String title, int color) {
            this.title = title;
            this.color = color;
        }
    }

    private static class PromoAdapter extends RecyclerView.Adapter<PromoViewHolder> {
        private final List<PromoItem> items;

        PromoAdapter(List<PromoItem> items) {
            this.items = items;
        }

        @androidx.annotation.NonNull
        @Override
        public PromoViewHolder onCreateViewHolder(
                @androidx.annotation.NonNull ViewGroup parent,
                int viewType
        ) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_promo, parent, false);
            return new PromoViewHolder(view);
        }

        @Override
        public void onBindViewHolder(PromoViewHolder holder, int position) {
            PromoItem item = items.get(position);
            holder.card.setCardBackgroundColor(item.color);
            holder.title.setText(item.title);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }

    private static class PromoViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final TextView title;

        PromoViewHolder(View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardPromo);
            title = itemView.findViewById(R.id.tvPromoTitle);
        }
    }
}
