package app.viy.extension.telegram;

import org.telegram.tgnet.TLRPC;

import java.util.Collections;
import java.util.List;

/**
 * Лишає під зміненим повідомленням його попередній текст.
 *
 * <p>Попередні версії зберігаються в самому повідомленні згорнутою цитатою, тож їх видно просто в чаті.
 */
final class EditHistory {

    static final String MARK = "✏️ до ";

    /** Довші версії обрізаємо, щоб повідомлення лишалося зручним для читання. */
    private static final int MAX_VERSION_LENGTH = 1000;
    private static final int MAX_HISTORY_LENGTH = 3000;

    private final StoredMessages stored;

    EditHistory(StoredMessages stored) {
        this.stored = stored;
    }

    /** @param editedAt час правки, готовий для показу */
    void keepPreviousText(int account, TLRPC.Message edited, String editedAt) {
        long channelId = edited.peer_id == null ? 0 : edited.peer_id.channel_id;
        List<TLRPC.Message> found = stored.find(account, channelId, Collections.singletonList(edited.id));
        if (found.isEmpty()) {
            return;
        }

        TLRPC.Message previous = found.get(0);
        String previousText = textOf(previous);
        String history = "";
        int historyStart = historyStart(previous);
        if (historyStart >= 0) {
            history = previousText.substring(historyStart);
            previousText = previousText.substring(0, Math.max(0, historyStart - LocalNote.SEPARATOR.length()));
        }

        // Telegram надсилає «правку» й тоді, коли змінилися лише кнопки, реакції чи перегляд посилання.
        if (!previousText.isEmpty() && !previousText.equals(textOf(edited))) {
            String version = MARK + editedAt + "\n" + shorten(previousText);
            history = history.isEmpty() ? version : history + "\n" + version;
            history = dropOldest(history);
        }

        if (!history.isEmpty()) {
            TLRPC.MessageEntity quote = new TLRPC.TL_messageEntityBlockquote();
            quote.collapsed = true;
            quote.flags |= 1;
            LocalNote.append(edited, history, quote);
        }
    }

    /** @return де починається наша цитата, або {@code -1} */
    private static int historyStart(TLRPC.Message message) {
        String text = textOf(message);
        for (int i = message.entities.size() - 1; i >= 0; i--) {
            TLRPC.MessageEntity entity = message.entities.get(i);
            if (entity instanceof TLRPC.TL_messageEntityBlockquote
                    && entity.collapsed
                    && entity.offset >= 0
                    && entity.offset + entity.length <= text.length()
                    && text.startsWith(MARK, entity.offset)) {
                return entity.offset;
            }
        }
        return -1;
    }

    private static String dropOldest(String history) {
        while (history.length() > MAX_HISTORY_LENGTH) {
            int next = history.indexOf("\n" + MARK, 1);
            if (next < 0) {
                return history;
            }
            history = history.substring(next + 1);
        }
        return history;
    }

    private static String shorten(String text) {
        if (text.length() <= MAX_VERSION_LENGTH) {
            return text;
        }
        // Емодзі займає два символи, тож не розрізаємо його навпіл.
        int end = Character.isHighSurrogate(text.charAt(MAX_VERSION_LENGTH - 1))
                ? MAX_VERSION_LENGTH - 1
                : MAX_VERSION_LENGTH;
        return text.substring(0, end) + "…";
    }

    private static String textOf(TLRPC.Message message) {
        return message.message == null ? "" : message.message;
    }
}
