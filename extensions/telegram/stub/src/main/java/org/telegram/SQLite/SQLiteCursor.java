package org.telegram.SQLite;

import org.telegram.tgnet.NativeByteBuffer;

/** Заглушка для компіляції: справжній клас є в Telegram. */
public class SQLiteCursor {

    public boolean next() throws SQLiteException {
        throw new UnsupportedOperationException();
    }

    public int intValue(int columnIndex) throws SQLiteException {
        throw new UnsupportedOperationException();
    }

    public long longValue(int columnIndex) throws SQLiteException {
        throw new UnsupportedOperationException();
    }

    public NativeByteBuffer byteBufferValue(int columnIndex) throws SQLiteException {
        throw new UnsupportedOperationException();
    }

    public void dispose() {
        throw new UnsupportedOperationException();
    }
}
