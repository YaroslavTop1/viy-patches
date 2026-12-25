package app.viy.extension.telegram;

import android.util.Log;

import org.telegram.SQLite.SQLiteCursor;
import org.telegram.SQLite.SQLiteDatabase;
import org.telegram.tgnet.NativeByteBuffer;
import org.telegram.tgnet.TLRPC;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Читає повідомлення з бази Telegram.
 *
 * <p>Базу відкриває власна бібліотека Telegram, а не системна: дві різні копії SQLite
 * в одному процесі можуть пошкодити файл. З'єднання лише читає й одразу закривається.
 */
final class TelegramDatabase implements StoredMessages {

    @Override
    public List<TLRPC.Message> find(int account, long channelId, Collection<Integer> ids) {
        try {
            return read(account, channelId, ids);
        } catch (Exception error) {
            Log.e(NetworkHooks.TAG, "Не вдалося прочитати базу Telegram", error);
            return Collections.emptyList();
        }
    }

    private static List<TLRPC.Message> read(int account, long channelId, Collection<Integer> ids) throws Exception {
        File file = databaseFile(account);
        if (ids.isEmpty() || !file.exists()) {
            return Collections.emptyList();
        }

        String chat = channelId == 0 ? "is_channel = 0" : "uid = " + -channelId;
        String query = "SELECT uid, mid, data FROM messages_v2 WHERE mid IN(" + join(ids) + ") AND " + chat;

        List<TLRPC.Message> messages = new ArrayList<>();
        SQLiteDatabase database = new SQLiteDatabase(file.getPath());
        try {
            SQLiteCursor cursor = database.queryFinalized(query);
            try {
                while (cursor.next()) {
                    TLRPC.Message message = readMessage(cursor);
                    if (message != null) {
                        messages.add(message);
                    }
                }
            } finally {
                cursor.dispose();
            }
        } finally {
            database.close();
        }
        return messages;
    }

    private static TLRPC.Message readMessage(SQLiteCursor cursor) throws Exception {
        NativeByteBuffer data = cursor.byteBufferValue(2);
        if (data == null) {
            return null;
        }
        try {
            TLRPC.Message message = TLRPC.Message.TLdeserialize(data, data.readInt32(false), false);
            if (message != null) {
                message.readAttachPath(data, 0);
                message.dialog_id = cursor.longValue(0);
                message.id = cursor.intValue(1);
            }
            return message;
        } finally {
            data.reuse();
        }
    }

    /** Перший акаунт зберігає базу просто в теці застосунку, решта — у власних підтеках. */
    private static File databaseFile(int account) {
        File directory = AppContext.get().getFilesDir();
        if (account != 0) {
            directory = new File(directory, "account" + account);
        }
        return new File(directory, "cache4.db");
    }

    private static String join(Collection<Integer> ids) {
        StringBuilder result = new StringBuilder();
        for (Iterator<Integer> iterator = ids.iterator(); iterator.hasNext(); ) {
            result.append(iterator.next().intValue());
            if (iterator.hasNext()) {
                result.append(',');
            }
        }
        return result.toString();
    }
}
