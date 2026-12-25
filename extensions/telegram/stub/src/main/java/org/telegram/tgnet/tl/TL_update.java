package org.telegram.tgnet.tl;

import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;

/** Заглушка для компіляції: справжній клас є в Telegram. */
public class TL_update {

    public static class TL_updateDeleteMessages extends TLRPC.Update {
        public ArrayList<Integer> messages = new ArrayList<>();
        public int pts;
        public int pts_count;
    }

    public static class TL_updateDeleteChannelMessages extends TLRPC.Update {
        public long channel_id;
        public ArrayList<Integer> messages = new ArrayList<>();
        public int pts;
        public int pts_count;
    }

    public static class TL_updateEditMessage extends TLRPC.Update {
        public TLRPC.Message message;
        public int pts;
        public int pts_count;
    }

    public static class TL_updateEditChannelMessage extends TLRPC.Update {
        public TLRPC.Message message;
        public int pts;
        public int pts_count;
    }
}
