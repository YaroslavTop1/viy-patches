package org.telegram.tgnet;

/** Заглушка для компіляції: справжній клас є в Telegram. */
public class NativeByteBuffer extends AbstractSerializedData {

    public int readInt32(boolean exception) {
        throw new UnsupportedOperationException();
    }

    public void reuse() {
        throw new UnsupportedOperationException();
    }
}
