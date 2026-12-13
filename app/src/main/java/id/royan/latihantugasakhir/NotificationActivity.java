package id.royan.latihantugasakhir;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NotificationActivity extends AppCompatActivity {
    private RecyclerView rvNotifications;
    private List<String> notifList;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);
        BackNavigation.configure(this);

        session = new SessionManager(this);
        rvNotifications = findViewById(R.id.rvNotifications);
        notifList = session.getNotifications();
        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        rvNotifications.setAdapter(new NotificationsAdapter(notifList));

        if (notifList.isEmpty()) {
            Toast.makeText(this, "Belum ada notifikasi", Toast.LENGTH_SHORT).show();
        }
    }

    private static class NotificationsAdapter
            extends RecyclerView.Adapter<NotificationsAdapter.NotificationViewHolder> {
        private final List<String> notifications;

        NotificationsAdapter(List<String> notifications) {
            this.notifications = notifications;
        }

        @NonNull
        @Override
        public NotificationViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent,
                int viewType
        ) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_1, parent, false);
            return new NotificationViewHolder(view);
        }

        @Override
        public void onBindViewHolder(
                @NonNull NotificationViewHolder holder,
                int position
        ) {
            holder.notificationText.setText(notifications.get(position));
        }

        @Override
        public int getItemCount() {
            return notifications.size();
        }

        private static class NotificationViewHolder extends RecyclerView.ViewHolder {
            final TextView notificationText;

            NotificationViewHolder(@NonNull View itemView) {
                super(itemView);
                notificationText = itemView.findViewById(android.R.id.text1);
            }
        }
    }
}
