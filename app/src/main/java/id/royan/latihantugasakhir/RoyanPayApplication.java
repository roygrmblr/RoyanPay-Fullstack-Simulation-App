package id.royan.latihantugasakhir;

import android.app.Application;
import android.util.Log;

public class RoyanPayApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        Thread.UncaughtExceptionHandler previousHandler =
                Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, exception) -> {
            Log.e("RoyanPayCrash", "Uncaught exception: " + exception.getMessage(), exception);
            if (previousHandler != null) {
                previousHandler.uncaughtException(thread, exception);
            } else {
                android.os.Process.killProcess(android.os.Process.myPid());
                System.exit(10);
            }
        });
    }
}
