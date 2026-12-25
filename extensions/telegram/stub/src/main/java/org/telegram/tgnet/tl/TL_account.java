package org.telegram.tgnet.tl;

import org.telegram.tgnet.TLObject;

/** Заглушка для компіляції: справжній клас є в Telegram. */
public class TL_account {

    public static class updateStatus extends TLObject {
        public boolean offline;
    }

    public static class initPasskeyLogin extends TLObject {
        public int api_id;
        public String api_hash;
    }
}
