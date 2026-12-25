package org.telegram.tgnet;

/** Заглушка для компіляції: справжній інтерфейс є в Telegram. */
public interface RequestDelegate {
    void run(TLObject response, TLRPC.TL_error error);
}
