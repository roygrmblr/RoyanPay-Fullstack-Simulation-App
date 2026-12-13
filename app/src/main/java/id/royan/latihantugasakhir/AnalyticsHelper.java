package id.royan.latihantugasakhir;

import android.content.Context;
import android.util.Log;

public final class AnalyticsHelper {
    private AnalyticsHelper() {
    }

    public static void logEvent(Context context, String eventName) {
        Log.d(
                "RoyanPayAnalytics",
                "Event: " + eventName + " at " + System.currentTimeMillis()
        );
        // A production analytics provider can be connected here.
    }

    public static void logScreenView(Context context, String screenName) {
        logEvent(context, "Screen_View: " + screenName);
    }
}
