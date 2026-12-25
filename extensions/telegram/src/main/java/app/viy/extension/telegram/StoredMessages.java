package app.viy.extension.telegram;

import org.telegram.tgnet.TLRPC;

import java.util.Collection;
import java.util.List;

/** Повідомлення, які Telegram уже зберіг на телефоні. */
interface StoredMessages {

    /**
     * @param account   номер акаунта в застосунку, від нуля
     * @param channelId канал або супергрупа; {@code 0} — приватні чати та звичайні групи
     * @return знайдені повідомлення із заповненими {@code id} та {@code dialog_id};
     * порожній список, якщо їх немає або базу не вдалося прочитати
     */
    List<TLRPC.Message> find(int account, long channelId, Collection<Integer> ids);
}
