package app.viy.extension.telegram;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Пункт «Viy» у налаштуваннях Telegram.
 *
 * <p>Методи викликає код, доданий у {@code SettingsEntryPatch.kt}.
 */
@SuppressWarnings("unused")
public final class SettingsEntry {

    private static final String TITLE = "Viy";
    private static final int ID = 0x566979;
    private static final int TOP_COLOR = 0xFFA27BFF;
    private static final int BOTTOM_COLOR = 0xFF7350E8;

    /** Telegram створює пункти заново під час кожного оновлення списку, тому пам'ятаємо всі чинні. */
    private static final Set<Object> CREATED = Collections.newSetFromMap(new WeakHashMap<>());

    private SettingsEntry() {
    }

    /** Викликається, коли Telegram складає список налаштувань. */
    public static void addTo(ArrayList<Object> items) {
        try {
            Object item = create(ID, TOP_COLOR, BOTTOM_COLOR, icon(), TITLE, "Невидимість, видалені, реклама", null);
            CREATED.add(item);
            items.add(item);
        } catch (Throwable error) {
            Log.e(NetworkHooks.TAG, "Пункт у налаштуваннях не додано", error);
        }
    }

    /** Викликається після натискання на будь-який пункт. {@code true} означає, що пункт наш. */
    public static boolean onClick(Activity activity, Object item) {
        if (!CREATED.contains(item)) {
            return false;
        }
        SettingsActivity.open(activity, isDark(activity));
        return true;
    }

    /** Тіло замінює патч: пункт створює сам Telegram, тож він виглядає так само, як решта. */
    private static Object create(int id, int topColor, int bottomColor, int icon,
                                 CharSequence title, CharSequence subtitle, CharSequence value) {
        return null;
    }

    private static int icon() {
        Context context = AppContext.get();
        Resources resources = context.getResources();
        // Окрема копія має іншу назву пакета, ніж її ресурси.
        String resourcePackage = resources.getResourcePackageName(context.getApplicationInfo().icon);
        return resources.getIdentifier("viy_eye", "drawable", resourcePackage);
    }

    /** Світлий текст нашого пункту означає, що в Telegram темна тема. */
    private static boolean isDark(Activity activity) {
        ArrayList<View> found = new ArrayList<>();
        activity.getWindow().getDecorView().findViewsWithText(found, TITLE, View.FIND_VIEWS_WITH_TEXT);
        for (View view : found) {
            // Android шукає частину тексту, тож ім'я на зразок «Matviy» теж сюди потрапить.
            if (view instanceof TextView title && TITLE.contentEquals(title.getText())) {
                int color = title.getCurrentTextColor();
                return Color.red(color) + Color.green(color) + Color.blue(color) > 3 * 128;
            }
        }
        return false;
    }
}
