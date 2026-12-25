package app.viy.extension.telegram;

import android.content.Context;

/** Дає контекст застосунку там, куди Telegram його не передає. */
final class AppContext {

    private AppContext() {
    }

    static Context get() {
        try {
            return (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Android не віддав контекст застосунку", error);
        }
    }
}
