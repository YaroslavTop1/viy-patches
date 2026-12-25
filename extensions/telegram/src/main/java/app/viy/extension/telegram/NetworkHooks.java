package app.viy.extension.telegram;

import android.util.Log;

import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;

/**
 * Точки входу, які викликає змінений код Telegram.
 *
 * <p>Помилка в розширенні не повинна ламати месенджер, тому тут перехоплюється все,
 * а Telegram продовжує працювати так, ніби патча немає.
 */
@SuppressWarnings("unused")
public final class NetworkHooks {

    static final String TAG = "Viy";

    private static final OutgoingRequests OUTGOING = new OutgoingRequests(Settings.INSTANCE);

    private static final IncomingUpdates INCOMING = new IncomingUpdates(
            Settings.INSTANCE, new TelegramDatabase(), System::currentTimeMillis);

    private NetworkHooks() {
    }

    /** Викликається перед надсиланням кожного запиту. {@code true} скасовує надсилання. */
    public static boolean onSend(TLObject request, RequestDelegate onComplete) {
        try {
            ApiKeys.PATCHED.applyTo(request);
            return OUTGOING.intercept(request, onComplete);
        } catch (Throwable error) {
            Log.e(TAG, "Запит надіслано без змін", error);
            return false;
        }
    }

    /** Викликається перед запуском з'єднання: під цим номером Telegram знає застосунок. */
    public static int apiId(int original) {
        return ApiKeys.PATCHED.idOr(original);
    }

    /** Викликається, коли сервер сам надсилає оновлення. */
    public static void onUpdates(TLRPC.Updates updates, int account) {
        try {
            if (updates != null) {
                INCOMING.process(account, updates);
            }
        } catch (Throwable error) {
            Log.e(TAG, "Оновлення передано без змін", error);
        }
    }

    /** Викликається для кожної відповіді сервера. Цікавлять лише ті, де Telegram наздоганяє пропущене. */
    public static void onResponse(TLObject response, int account) {
        try {
            if (response instanceof TLRPC.updates_Difference difference) {
                INCOMING.process(account, difference.other_updates, difference.users, false);
            } else if (response instanceof TLRPC.updates_ChannelDifference difference) {
                INCOMING.process(account, difference.other_updates, difference.users, false);
            }
        } catch (Throwable error) {
            Log.e(TAG, "Пропущені оновлення передано без змін", error);
        }
    }
}
