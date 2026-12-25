package app.viy.extension.telegram;

import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Не дає видаленим повідомленням зникнути й позначає їх. */
final class DeletedMessages {

    static final String MARK = "🗑 Видалено";

    /** На скільки секунд годинник телефону може відставати від серверного. */
    private static final int CLOCK_DRIFT = 60;

    private final StoredMessages stored;

    DeletedMessages(StoredMessages stored) {
        this.stored = stored;
    }

    /**
     * Прибирає зі списку видалення все, що треба зберегти.
     *
     * @param ids  що велів видалити сервер; після виклику тут лишається тільки те, що справді треба видалити
     * @param note позначка для збережених повідомлень
     * @param now  поточний час у секундах
     * @return повідомлення з позначкою, які Telegram має перемалювати
     */
    List<TLRPC.Message> keep(int account, long channelId, Collection<Integer> ids, String note, int now) {
        List<TLRPC.Message> kept = new ArrayList<>();
        Set<Integer> letGo = new HashSet<>();
        for (TLRPC.Message message : stored.find(account, channelId, ids)) {
            if (mustGo(message, now)) {
                letGo.add(message.id);
            } else {
                kept.add(message);
            }
        }

        // Повідомлення, яких немає в базі, теж не видаляємо: вони могли щойно надійти й ще не зберегтися.
        ids.retainAll(letGo);

        List<TLRPC.Message> marked = new ArrayList<>();
        for (TLRPC.Message message : oneFromEachAlbum(kept)) {
            if (!isMarked(message)) {
                LocalNote.append(message, note, new TLRPC.TL_messageEntityItalic());
                marked.add(message);
            }
        }
        return marked;
    }

    private static boolean mustGo(TLRPC.Message message, int now) {
        return message instanceof TLRPC.TL_messageService
                || isAutoDeleted(message, now)
                || isSavedMessage(message);
    }

    /** Таймер автовидалення вмикають свідомо, тож його не обходимо. */
    private static boolean isAutoDeleted(TLRPC.Message message, int now) {
        return message.ttl_period != 0 && message.date + message.ttl_period <= now + CLOCK_DRIFT;
    }

    /** У «Збережених» усе видаляє сам власник, просто з іншого пристрою. */
    private static boolean isSavedMessage(TLRPC.Message message) {
        return message.out && message.from_id != null && message.from_id.user_id == message.dialog_id;
    }

    private static boolean isMarked(TLRPC.Message message) {
        String text = message.message;
        if (text == null) {
            return false;
        }
        return text.startsWith(MARK, text.lastIndexOf('\n') + 1);
    }

    /** Telegram показує підпис альбому, лише коли він один, тому позначку отримує одне повідомлення. */
    private static Collection<TLRPC.Message> oneFromEachAlbum(List<TLRPC.Message> messages) {
        Map<Object, TLRPC.Message> result = new LinkedHashMap<>();
        for (TLRPC.Message message : messages) {
            Object key = message.grouped_id == 0 ? message : (Object) message.grouped_id;
            TLRPC.Message chosen = result.get(key);
            if (chosen == null || (hasNoText(chosen) && !hasNoText(message))) {
                result.put(key, message);
            }
        }
        return result.values();
    }

    private static boolean hasNoText(TLRPC.Message message) {
        return message.message == null || message.message.isEmpty();
    }
}
