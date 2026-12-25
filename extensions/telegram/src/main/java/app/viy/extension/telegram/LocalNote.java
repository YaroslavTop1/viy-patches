package app.viy.extension.telegram;

import org.telegram.tgnet.TLRPC;

/** Дописує примітку в кінець повідомлення. Її видно лише на цьому телефоні. */
final class LocalNote {

    static final String SEPARATOR = "\n\n";

    /** Ознака того, що в повідомлення є оформлення тексту. */
    private static final int FLAG_HAS_ENTITIES = 1 << 7;

    private LocalNote() {
    }

    /** @param style оформлення примітки; місце в тексті визначається тут */
    static void append(TLRPC.Message message, String note, TLRPC.MessageEntity style) {
        String text = message.message == null ? "" : message.message;
        String separator = text.isEmpty() ? "" : SEPARATOR;

        style.offset = text.length() + separator.length();
        style.length = note.length();

        message.message = text + separator + note;
        message.entities.add(style);
        message.flags |= FLAG_HAS_ENTITIES;
    }
}
