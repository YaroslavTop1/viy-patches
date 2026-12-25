package org.telegram.SQLite;

/** Заглушка для компіляції: справжній клас є в Telegram. */
public class SQLiteDatabase {

    public SQLiteDatabase(String fileName) throws SQLiteException {
        throw new UnsupportedOperationException();
    }

    public SQLiteCursor queryFinalized(String sql, Object... args) throws SQLiteException {
        throw new UnsupportedOperationException();
    }

    public void close() {
        throw new UnsupportedOperationException();
    }
}
