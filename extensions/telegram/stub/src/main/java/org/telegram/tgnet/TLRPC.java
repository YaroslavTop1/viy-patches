package org.telegram.tgnet;

import java.util.ArrayList;

/**
 * Заглушка для компіляції. Тут оголошено лише ті типи й поля Telegram, які використовує розширення.
 * Чи справді вони є в застосунку, перевіряє патч під час застосування.
 */
public class TLRPC {

    public static class TL_error extends TLObject {
        public int code;
        public String text;
    }

    // Позначки про прочитання.

    public static class TL_messages_readHistory extends TLObject {
    }

    public static class TL_channels_readHistory extends TLObject {
    }

    public static class TL_messages_readDiscussion extends TLObject {
    }

    public static class TL_messages_readSavedHistory extends TLObject {
    }

    public static class TL_messages_readMessageContents extends TLObject {
    }

    public static class TL_channels_readMessageContents extends TLObject {
    }

    public static class TL_messages_readEncryptedHistory extends TLObject {
    }

    // Набір тексту.

    public static class TL_messages_setTyping extends TLObject {
    }

    public static class TL_messages_setEncryptedTyping extends TLObject {
    }

    // Реклама.

    public static class TL_messages_getSponsoredMessages extends TLObject {
    }

    public static class messages_SponsoredMessages extends TLObject {
    }

    public static class TL_messages_sponsoredMessagesEmpty extends messages_SponsoredMessages {
    }

    public static class TL_contacts_getSponsoredPeers extends TLObject {
    }

    public static class contacts_SponsoredPeers extends TLObject {
    }

    public static class TL_contacts_sponsoredPeersEmpty extends contacts_SponsoredPeers {
    }

    // Вхідні оновлення.

    public static abstract class Update extends TLObject {
    }

    public static abstract class Updates extends TLObject {
        public Update update;
        public ArrayList<Update> updates = new ArrayList<>();
        public ArrayList<User> users = new ArrayList<>();
    }

    public static abstract class updates_Difference extends TLObject {
        public ArrayList<Update> other_updates = new ArrayList<>();
        public ArrayList<User> users = new ArrayList<>();
    }

    public static abstract class updates_ChannelDifference extends TLObject {
        public ArrayList<Update> other_updates = new ArrayList<>();
        public ArrayList<User> users = new ArrayList<>();
    }

    // Повідомлення.

    public static class User extends TLObject {
        public long id;
        public boolean bot;
    }

    public static abstract class Peer extends TLObject {
        public long user_id;
        public long chat_id;
        public long channel_id;
    }

    public static abstract class ReplyMarkup extends TLObject {
    }

    public static class Message extends TLObject {
        public int id;
        public Peer from_id;
        public Peer peer_id;
        public int date;
        public int edit_date;
        public String message;
        public ArrayList<MessageEntity> entities = new ArrayList<>();
        public ReplyMarkup reply_markup;
        public int flags;
        public boolean out;
        public long via_bot_id;
        public long grouped_id;
        public int ttl_period;
        public long dialog_id;

        public static Message TLdeserialize(InputSerializedData stream, int constructor, boolean exception) {
            throw new UnsupportedOperationException();
        }

        public void readAttachPath(InputSerializedData stream, long currentUserId) {
            throw new UnsupportedOperationException();
        }
    }

    /** Службове повідомлення: «приєднався», «змінив назву» тощо. */
    public static class TL_messageService extends Message {
    }

    public static abstract class MessageEntity extends TLObject {
        public int flags;
        public int offset;
        public int length;
        public boolean collapsed;
    }

    public static class TL_messageEntityItalic extends MessageEntity {
    }

    public static class TL_messageEntityBlockquote extends MessageEntity {
    }

    public static class TL_codeSettings extends TLObject {
        public boolean allow_firebase;
    }

    public static class TL_auth_sendCode extends TLObject {
        public int api_id;
        public String api_hash;
        public TL_codeSettings settings;
    }

    public static class TL_auth_exportLoginToken extends TLObject {
        public int api_id;
        public String api_hash;
    }

    public static class TL_auth_initFirebasePnvLogin extends TLObject {
        public int api_id;
        public String api_hash;
    }

    public static class TL_help_getAppUpdate extends TLObject {
    }

    public static class TL_help_noAppUpdate extends TLObject {
    }
}
