package app.viy.extension.telegram;

import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_update;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.LongSupplier;

/**
 * Змінює оновлення від сервера, перш ніж їх побачить Telegram.
 *
 * <p>Видалення перетворюється на правку, яка додає до повідомлення позначку. Telegram сам
 * перемальовує його в чаті й записує в базу, тому втручатися в інтерфейс не потрібно.
 */
final class IncomingUpdates {

    private final Features features;
    private final DeletedMessages deletedMessages;
    private final EditHistory editHistory;
    private final LongSupplier clock;

    /** @param clock поточний час у мілісекундах */
    IncomingUpdates(Features features, StoredMessages stored, LongSupplier clock) {
        this.features = features;
        this.deletedMessages = new DeletedMessages(stored);
        this.editHistory = new EditHistory(stored);
        this.clock = clock;
    }

    /** Обробляє оновлення, які сервер щойно надіслав сам. */
    void process(int account, TLRPC.Updates updates) {
        process(account, updates.updates, updates.users, true);

        if (updates.update != null) {
            // Коротке оновлення вміщує лише одну подію. Якщо разом видалено кілька повідомлень,
            // вони лишаться всі, але позначку отримає тільки перше.
            ArrayList<TLRPC.Update> single = new ArrayList<>(Collections.singletonList(updates.update));
            process(account, single, updates.users, true);
            updates.update = single.get(0);
        }
    }

    /**
     * @param live {@code true}, якщо оновлення щойно надійшли; {@code false}, якщо застосунок
     *             наздоганяє пропущене і справжній час видалення невідомий
     */
    void process(int account, ArrayList<TLRPC.Update> updates, List<TLRPC.User> users, boolean live) {
        for (int i = 0; i < updates.size(); i++) {
            TLRPC.Update update = updates.get(i);

            if (update instanceof TL_update.TL_updateDeleteMessages deletion
                    && features.isOn(Feature.KEEP_DELETED)) {
                List<TLRPC.Message> marked = keep(account, 0, deletion.messages, live);
                i += insertEdits(updates, i, marked, deletion.messages.isEmpty(), deletion.pts, deletion.pts_count);
            } else if (update instanceof TL_update.TL_updateDeleteChannelMessages deletion
                    && features.isOn(Feature.KEEP_DELETED)) {
                List<TLRPC.Message> marked = keep(account, deletion.channel_id, deletion.messages, live);
                i += insertEdits(updates, i, marked, deletion.messages.isEmpty(), deletion.pts, deletion.pts_count);
            } else if (update instanceof TL_update.TL_updateEditMessage edit
                    && features.isOn(Feature.KEEP_EDITS)) {
                keepPreviousText(account, edit.message, users);
            } else if (update instanceof TL_update.TL_updateEditChannelMessage edit
                    && features.isOn(Feature.KEEP_EDITS)) {
                keepPreviousText(account, edit.message, users);
            }
        }
    }

    private List<TLRPC.Message> keep(int account, long channelId, ArrayList<Integer> ids, boolean live) {
        long now = clock.getAsLong();
        String note = live ? DeletedMessages.MARK + " " + format(now) : DeletedMessages.MARK;
        return deletedMessages.keep(account, channelId, ids, note, (int) (now / 1000));
    }

    /**
     * Додає правки одразу за видаленням.
     *
     * <p>Telegram рахує події: кожне оновлення збільшує лічильник {@code pts} на {@code pts_count},
     * і будь-яка розбіжність змушує його завантажувати пропущене заново. Тому всю кількість
     * лишаємо в одному оновленні, а решта її не змінює.
     *
     * @return скільки оновлень додано до списку
     */
    private static int insertEdits(ArrayList<TLRPC.Update> updates, int index, List<TLRPC.Message> messages,
                                   boolean nothingToDelete, int pts, int ptsCount) {
        if (messages.isEmpty()) {
            return 0;
        }

        List<TLRPC.Update> edits = new ArrayList<>();
        for (TLRPC.Message message : messages) {
            boolean takesCount = nothingToDelete && edits.isEmpty();
            edits.add(edit(message, pts, takesCount ? ptsCount : 0));
        }

        if (nothingToDelete) {
            updates.remove(index);
            updates.addAll(index, edits);
            return edits.size() - 1;
        }
        updates.addAll(index + 1, edits);
        return edits.size();
    }

    private static TLRPC.Update edit(TLRPC.Message message, int pts, int ptsCount) {
        if (message.peer_id != null && message.peer_id.channel_id != 0) {
            TL_update.TL_updateEditChannelMessage edit = new TL_update.TL_updateEditChannelMessage();
            edit.message = message;
            edit.pts = pts;
            edit.pts_count = ptsCount;
            return edit;
        }
        TL_update.TL_updateEditMessage edit = new TL_update.TL_updateEditMessage();
        edit.message = message;
        edit.pts = pts;
        edit.pts_count = ptsCount;
        return edit;
    }

    private void keepPreviousText(int account, TLRPC.Message message, List<TLRPC.User> users) {
        // Свої правки ви й так знаєте, а боти змінюють повідомлення постійно.
        if (message == null || message.out || isFromBot(message, users)) {
            return;
        }
        long editedAt = message.edit_date != 0 ? message.edit_date * 1000L : clock.getAsLong();
        editHistory.keepPreviousText(account, message, format(editedAt));
    }

    private static boolean isFromBot(TLRPC.Message message, List<TLRPC.User> users) {
        if (message.via_bot_id != 0 || message.reply_markup != null) {
            return true;
        }
        // У приватному чаті сервер не вказує автора: ним є сам співрозмовник.
        TLRPC.Peer author = message.from_id != null ? message.from_id : message.peer_id;
        if (author == null || author.user_id == 0) {
            return false;
        }
        for (TLRPC.User user : users) {
            if (user.id == author.user_id) {
                return user.bot;
            }
        }
        return false;
    }

    private static String format(long timeMillis) {
        return new SimpleDateFormat("dd.MM, HH:mm", Locale.ROOT).format(new Date(timeMillis));
    }
}
