package id.royan.latihantugasakhir;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SessionManager {
    private static final String PREFERENCES_NAME = "RoyanPrefs";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_BALANCE = "balance";
    private static final String KEY_BALANCE_VISIBLE = "is_balance_visible";
    private static final String KEY_HISTORY = "history";
    private static final String KEY_NOTIFICATION_HISTORY = "notif_history";
    private static final String KEY_THEME_COLOR = "theme_color";
    private static final String KEY_DEMO_MODE = "is_demo_mode";
    private static final String KEY_MAINTENANCE_MODE = "is_maintenance_mode";
    private static final double DEFAULT_BALANCE = 1500000.0;

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public void saveLogin(String username, String token) {
        preferences.edit()
                .putString(KEY_USERNAME, username)
                .putString(KEY_TOKEN, token)
                .apply();
    }

    public boolean isLoggedIn() {
        return !getToken().isEmpty();
    }

    public String getUsername() {
        return preferences.getString(KEY_USERNAME, "");
    }

    public String getToken() {
        return preferences.getString(KEY_TOKEN, "");
    }

    public void saveBalance(double balance) {
        preferences.edit()
                .putString(KEY_BALANCE, Double.toString(balance))
                .apply();
    }

    public double getBalance() {
        String balance = preferences.getString(KEY_BALANCE, Double.toString(DEFAULT_BALANCE));
        return Double.parseDouble(balance);
    }

    public boolean deductBalance(double amount) {
        double currentBalance = getBalance();
        if (currentBalance < amount) {
            return false;
        }

        saveBalance(currentBalance - amount);
        return true;
    }

    public void addBalance(double amount) {
        saveBalance(getBalance() + amount);
    }

    public void setBalanceVisible(boolean visible) {
        preferences.edit().putBoolean(KEY_BALANCE_VISIBLE, visible).apply();
    }

    public boolean isBalanceVisible() {
        return preferences.getBoolean(KEY_BALANCE_VISIBLE, true);
    }

    public void setThemeColor(String colorName) {
        preferences.edit().putString(KEY_THEME_COLOR, colorName).apply();
    }

    public String getThemeColor() {
        return preferences.getString(KEY_THEME_COLOR, "blue");
    }

    public void setDemoMode(boolean isDemo) {
        preferences.edit().putBoolean(KEY_DEMO_MODE, isDemo).apply();
    }

    public boolean isDemoMode() {
        return preferences.getBoolean(KEY_DEMO_MODE, false);
    }

    public void setMaintenanceMode(boolean enabled) {
        preferences.edit().putBoolean(KEY_MAINTENANCE_MODE, enabled).apply();
    }

    public boolean isMaintenanceMode() {
        return preferences.getBoolean(KEY_MAINTENANCE_MODE, false);
    }

    public void addNotification(String title, String message) {
        String notificationJson = preferences.getString(KEY_NOTIFICATION_HISTORY, null);
        try {
            JSONArray notifications = notificationJson == null
                    ? new JSONArray()
                    : new JSONArray(notificationJson);
            JSONObject notification = new JSONObject();
            notification.put("title", title);
            notification.put("message", message);
            notification.put("timestamp", System.currentTimeMillis());
            notifications.put(notification);
            preferences.edit()
                    .putString(KEY_NOTIFICATION_HISTORY, notifications.toString())
                    .apply();
        } catch (JSONException e) {
            throw new IllegalStateException("Could not save notification history", e);
        }
    }

    public List<String> getNotifications() {
        List<String> notifications = new ArrayList<>();
        String notificationJson = preferences.getString(KEY_NOTIFICATION_HISTORY, null);
        if (notificationJson == null) {
            return notifications;
        }

        try {
            JSONArray history = new JSONArray(notificationJson);
            for (int i = 0; i < history.length(); i++) {
                JSONObject notification = history.getJSONObject(i);
                notifications.add(
                        "[" + notification.getString("title") + "] - "
                                + notification.getString("message")
                );
            }
        } catch (JSONException e) {
            throw new IllegalStateException("Could not read notification history", e);
        }
        return notifications;
    }

    public void addTransaction(String type, double amount, String description) {
        String historyJson = preferences.getString(KEY_HISTORY, null);
        try {
            JSONArray history = historyJson == null
                    ? new JSONArray()
                    : new JSONArray(historyJson);
            JSONObject transaction = new JSONObject();
            transaction.put("type", type);
            transaction.put("amount", amount);
            transaction.put("description", description);
            transaction.put("date", System.currentTimeMillis());
            history.put(transaction);
            preferences.edit().putString(KEY_HISTORY, history.toString()).apply();
        } catch (JSONException e) {
            throw new IllegalStateException("Could not save transaction history", e);
        }
    }

    public List<Models.Transaction> getTransactions() {
        List<Models.Transaction> transactions = new ArrayList<>();
        String historyJson = preferences.getString(KEY_HISTORY, null);
        if (historyJson == null) {
            return transactions;
        }

        try {
            JSONArray history = new JSONArray(historyJson);
            for (int i = 0; i < history.length(); i++) {
                JSONObject transaction = history.getJSONObject(i);
                transactions.add(new Models.Transaction(
                        transaction.getString("type"),
                        transaction.getDouble("amount"),
                        String.valueOf(transaction.getLong("date")),
                        transaction.getString("description")
                ));
            }
        } catch (JSONException e) {
            throw new IllegalStateException("Could not read transaction history", e);
        }
        return transactions;
    }

    public void logout() {
        preferences.edit().clear().apply();
    }
}
