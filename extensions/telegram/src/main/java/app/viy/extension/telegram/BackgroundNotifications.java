package app.viy.extension.telegram;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.PowerManager;
import android.util.Log;

/**
 * Сповіщення без Google.
 *
 * <p>Google надсилає push лише застосунку з підписом Telegram, а пропатчений підписано інакше.
 * Тому вмикаємо власну фонову службу Telegram, яка сама тримає з'єднання із сервером.
 */
@SuppressWarnings("unused")
public final class BackgroundNotifications {

    private static final String ALREADY_ASKED = "BACKGROUND_NOTIFICATIONS_ASKED";

    private BackgroundNotifications() {
    }

    /** Викликається на самому початку роботи застосунку. */
    public static void start() {
        try {
            Application application = (Application) AppContext.get();
            enableTelegramService(application);
            if (!isAllowed(application) && !Settings.preferences().contains(ALREADY_ASKED)) {
                application.registerActivityLifecycleCallbacks(new AskOnFirstScreen());
            }
        } catch (Throwable error) {
            Log.e(NetworkHooks.TAG, "Фонову службу Telegram не ввімкнено", error);
        }
    }

    /** Ті самі перемикачі є в налаштуваннях сповіщень Telegram. Якщо їх уже чіпали, вибір не змінюємо. */
    private static void enableTelegramService(Context context) {
        SharedPreferences telegram = context.getSharedPreferences("Notifications", Context.MODE_PRIVATE);
        if (!telegram.contains("pushService") && !telegram.contains("pushConnection")) {
            telegram.edit().putBoolean("pushService", true).putBoolean("pushConnection", true).apply();
        }
    }

    /** Без цього дозволу Android зупиняє службу приблизно за хвилину після виходу із застосунку. */
    static boolean isAllowed(Context context) {
        return context.getSystemService(PowerManager.class).isIgnoringBatteryOptimizations(context.getPackageName());
    }

    /** Відкриває системний запит на роботу у фоні. */
    @SuppressLint("BatteryLife")
    static void ask(Activity activity) {
        activity.startActivity(new Intent(
                android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:" + activity.getPackageName())));
    }

    /** Відкриває список, де дозвіл можна забрати: зробити це сам застосунок не може. */
    static void openSystemSettings(Activity activity) {
        activity.startActivity(new Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
    }

    /** Один раз питає дозвіл, щойно з'явиться перший екран. */
    private static final class AskOnFirstScreen implements Application.ActivityLifecycleCallbacks {

        @Override
        public void onActivityResumed(Activity activity) {
            activity.getApplication().unregisterActivityLifecycleCallbacks(this);
            Settings.preferences().edit().putBoolean(ALREADY_ASKED, true).apply();
            try {
                ask(activity);
            } catch (Exception error) {
                Log.e(NetworkHooks.TAG, "Телефон не підтримує запит на роботу у фоні", error);
            }
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }
    }
}
