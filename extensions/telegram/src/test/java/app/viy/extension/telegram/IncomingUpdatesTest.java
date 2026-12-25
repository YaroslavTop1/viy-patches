package app.viy.extension.telegram;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_update;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class IncomingUpdatesTest {

    private static final long NOW = 1_800_000_000_000L;
    private static final int NOW_SECONDS = (int) (NOW / 1000);
    private static final long FRIEND = 100;
    private static final long ME = 1;
    private static final long CHANNEL = 555;

    private final FakeDatabase database = new FakeDatabase();

    // Видалені повідомлення.

    @Test
    public void deletedMessageIsKeptAndMarked() {
        database.add(message(10, "Привіт"));
        TL_update.TL_updateDeleteMessages deletion = deletion(50, 1, 10);

        List<TLRPC.Update> result = process(true, Feature.KEEP_DELETED, deletion);

        assertEquals(1, result.size());
        TL_update.TL_updateEditMessage edit = (TL_update.TL_updateEditMessage) result.get(0);
        assertTrue(edit.message.message, edit.message.message.startsWith("Привіт\n\n🗑 Видалено "));
        assertEquals(50, edit.pts);
        assertEquals(1, edit.pts_count);
        TLRPC.MessageEntity style = edit.message.entities.get(0);
        assertTrue(style instanceof TLRPC.TL_messageEntityItalic);
        assertEquals("🗑 Видалено", edit.message.message.substring(style.offset).substring(0, 11));
        assertEquals(edit.message.message.length(), style.offset + style.length);
        assertEquals(1 << 7, edit.message.flags & (1 << 7));
    }

    @Test
    public void severalDeletedMessagesKeepTheEventCounterRight() {
        database.add(message(10, "Перше"));
        database.add(message(11, "Друге"));
        database.add(message(12, "Третє"));

        List<TLRPC.Update> result = process(true, Feature.KEEP_DELETED, deletion(53, 3, 10, 11, 12));

        assertEquals(3, result.size());
        int total = 0;
        for (TLRPC.Update update : result) {
            TL_update.TL_updateEditMessage edit = (TL_update.TL_updateEditMessage) update;
            assertEquals(53, edit.pts);
            total += edit.pts_count;
        }
        assertEquals(3, total);
        assertEquals(3, ((TL_update.TL_updateEditMessage) result.get(0)).pts_count);
    }

    @Test
    public void unknownMessageIsNotDeletedAndCounterStillMoves() {
        TL_update.TL_updateDeleteMessages deletion = deletion(50, 1, 77);

        List<TLRPC.Update> result = process(true, Feature.KEEP_DELETED, deletion);

        assertEquals(1, result.size());
        assertSame(deletion, result.get(0));
        assertTrue(deletion.messages.isEmpty());
        assertEquals(1, deletion.pts_count);
    }

    @Test
    public void serviceMessageIsDeletedAsUsual() {
        TLRPC.Message service = new TLRPC.TL_messageService();
        fill(service, 10, null);
        database.add(service);
        database.add(message(11, "Текст"));
        TL_update.TL_updateDeleteMessages deletion = deletion(52, 2, 10, 11);

        List<TLRPC.Update> result = process(true, Feature.KEEP_DELETED, deletion);

        assertEquals(2, result.size());
        assertSame(deletion, result.get(0));
        assertEquals(Collections.singletonList(10), deletion.messages);
        assertEquals(2, deletion.pts_count);
        TL_update.TL_updateEditMessage edit = (TL_update.TL_updateEditMessage) result.get(1);
        assertEquals(52, edit.pts);
        assertEquals(0, edit.pts_count);
    }

    @Test
    public void autoDeleteTimerIsRespected() {
        TLRPC.Message expired = message(10, "Мало зникнути");
        expired.date = NOW_SECONDS - 100;
        expired.ttl_period = 60;
        TLRPC.Message active = message(11, "Видалено раніше за таймер");
        active.date = NOW_SECONDS - 10;
        active.ttl_period = 3600;
        database.add(expired);
        database.add(active);
        TL_update.TL_updateDeleteMessages deletion = deletion(52, 2, 10, 11);

        List<TLRPC.Update> result = process(true, Feature.KEEP_DELETED, deletion);

        assertEquals(Collections.singletonList(10), deletion.messages);
        assertEquals(2, result.size());
        assertEquals(11, ((TL_update.TL_updateEditMessage) result.get(1)).message.id);
    }

    @Test
    public void autoDeleteTimerIsRespectedWhenPhoneClockIsLate() {
        TLRPC.Message expiring = message(10, "Мало зникнути");
        expiring.date = NOW_SECONDS - 30;
        expiring.ttl_period = 60;
        database.add(expiring);
        TL_update.TL_updateDeleteMessages deletion = deletion(50, 1, 10);

        process(true, Feature.KEEP_DELETED, deletion);

        assertEquals(Collections.singletonList(10), deletion.messages);
    }

    @Test
    public void ownSavedMessagesAreDeletedAsUsual() {
        TLRPC.Message saved = message(10, "Нотатка");
        saved.out = true;
        saved.from_id.user_id = ME;
        saved.peer_id.user_id = ME;
        saved.dialog_id = ME;
        database.add(saved);
        TL_update.TL_updateDeleteMessages deletion = deletion(50, 1, 10);

        List<TLRPC.Update> result = process(true, Feature.KEEP_DELETED, deletion);

        assertEquals(Collections.singletonList(deletion), result);
        assertEquals(Collections.singletonList(10), deletion.messages);
    }

    @Test
    public void albumGetsOneMarkNextToItsCaption() {
        TLRPC.Message first = message(10, "");
        TLRPC.Message second = message(11, "Підпис");
        TLRPC.Message third = message(12, "");
        for (TLRPC.Message part : Arrays.asList(first, second, third)) {
            part.grouped_id = 9;
            database.add(part);
        }

        List<TLRPC.Update> result = process(true, Feature.KEEP_DELETED, deletion(53, 3, 10, 11, 12));

        assertEquals(1, result.size());
        TL_update.TL_updateEditMessage edit = (TL_update.TL_updateEditMessage) result.get(0);
        assertEquals(11, edit.message.id);
        assertEquals(3, edit.pts_count);
    }

    @Test
    public void photoWithoutCaptionGetsOnlyTheMark() {
        database.add(message(10, ""));

        List<TLRPC.Update> result = process(false, Feature.KEEP_DELETED, deletion(50, 1, 10));

        TL_update.TL_updateEditMessage edit = (TL_update.TL_updateEditMessage) result.get(0);
        assertEquals("🗑 Видалено", edit.message.message);
        assertEquals(0, edit.message.entities.get(0).offset);
    }

    @Test
    public void messageIsMarkedOnlyOnce() {
        database.add(message(10, "Привіт\n\n🗑 Видалено 25.12, 14:05"));
        TL_update.TL_updateDeleteMessages deletion = deletion(50, 1, 10);

        List<TLRPC.Update> result = process(true, Feature.KEEP_DELETED, deletion);

        assertEquals(Collections.singletonList(deletion), result);
        assertTrue(deletion.messages.isEmpty());
    }

    @Test
    public void channelMessageIsKeptAsChannelMessage() {
        TLRPC.Message post = message(10, "Допис");
        post.peer_id.user_id = 0;
        post.peer_id.channel_id = CHANNEL;
        post.dialog_id = -CHANNEL;
        database.add(post);
        TL_update.TL_updateDeleteChannelMessages deletion = new TL_update.TL_updateDeleteChannelMessages();
        deletion.channel_id = CHANNEL;
        deletion.messages.add(10);
        deletion.pts = 7;
        deletion.pts_count = 1;

        List<TLRPC.Update> result = process(true, Feature.KEEP_DELETED, deletion);

        assertEquals(1, result.size());
        TL_update.TL_updateEditChannelMessage edit = (TL_update.TL_updateEditChannelMessage) result.get(0);
        assertEquals(7, edit.pts);
        assertEquals(1, edit.pts_count);
        assertEquals(CHANNEL, database.lastChannelId);
    }

    @Test
    public void deletionInShortUpdateIsNotMissed() {
        database.add(message(10, "Привіт"));
        TLRPC.Updates updates = new TLRPC.Updates() {
        };
        updates.update = deletion(50, 1, 10);

        new IncomingUpdates(Feature.KEEP_DELETED::equals, database, () -> NOW).process(0, updates);

        TL_update.TL_updateEditMessage edit = (TL_update.TL_updateEditMessage) updates.update;
        assertTrue(edit.message.message, edit.message.message.startsWith("Привіт\n\n🗑 Видалено "));
        assertEquals(1, edit.pts_count);
        assertTrue(updates.updates.isEmpty());
    }

    @Test
    public void deletionIsUntouchedWhenFeatureIsOff() {
        database.add(message(10, "Привіт"));
        TL_update.TL_updateDeleteMessages deletion = deletion(50, 1, 10);

        List<TLRPC.Update> result = process(true, Feature.KEEP_EDITS, deletion);

        assertEquals(Collections.singletonList(deletion), result);
        assertEquals(Collections.singletonList(10), deletion.messages);
    }

    // Правки.

    @Test
    public void previousTextIsKeptAsCollapsedQuote() {
        database.add(message(10, "Старий текст"));
        TLRPC.Message edited = edited(10, "Новий текст");

        process(true, Feature.KEEP_EDITS, edit(edited));

        assertTrue(edited.message, edited.message.startsWith("Новий текст\n\n✏️ до "));
        assertTrue(edited.message, edited.message.endsWith("\nСтарий текст"));
        TLRPC.MessageEntity quote = edited.entities.get(0);
        assertTrue(quote instanceof TLRPC.TL_messageEntityBlockquote);
        assertTrue(quote.collapsed);
        assertEquals("Новий текст\n\n".length(), quote.offset);
        assertEquals(edited.message.length(), quote.offset + quote.length);
    }

    @Test
    public void everyVersionIsKept() {
        database.add(message(10, "Перший"));
        TLRPC.Message second = edited(10, "Другий");
        process(true, Feature.KEEP_EDITS, edit(second));
        database.add(second);
        TLRPC.Message third = edited(10, "Третій");

        process(true, Feature.KEEP_EDITS, edit(third));

        assertTrue(third.message, third.message.startsWith("Третій\n\n✏️ до "));
        assertTrue(third.message, third.message.indexOf("Перший") < third.message.indexOf("Другий"));
        assertEquals(1, third.entities.size());
    }

    @Test
    public void unchangedTextKeepsOldHistoryWithoutNewVersion() {
        database.add(message(10, "Перший"));
        TLRPC.Message second = edited(10, "Другий");
        process(true, Feature.KEEP_EDITS, edit(second));
        database.add(second);
        TLRPC.Message reaction = edited(10, "Другий");

        process(true, Feature.KEEP_EDITS, edit(reaction));

        assertEquals(second.message, reaction.message);
    }

    @Test
    public void messageWithoutTextChangesIsUntouched() {
        database.add(message(10, "Текст"));
        TLRPC.Message edited = edited(10, "Текст");

        process(true, Feature.KEEP_EDITS, edit(edited));

        assertEquals("Текст", edited.message);
        assertTrue(edited.entities.isEmpty());
    }

    @Test
    public void longHistoryLosesOldestVersionsFirst() {
        String filler = String.join("", Collections.nCopies(900, "а"));
        database.add(message(10, "0" + filler));
        TLRPC.Message last = null;
        for (int version = 1; version <= 6; version++) {
            last = edited(10, version + filler);
            process(true, Feature.KEEP_EDITS, edit(last));
            database.add(last);
        }

        assertTrue(last.message.contains("5" + filler));
        assertTrue(!last.message.contains("0" + filler));
        TLRPC.MessageEntity quote = last.entities.get(0);
        assertTrue(quote.length <= 3000);
        assertTrue(last.message.startsWith("✏️ до ", quote.offset));
    }

    @Test
    public void ownAndBotEditsAreIgnored() {
        database.add(message(10, "Старий"));
        TLRPC.Message own = edited(10, "Новий");
        own.out = true;
        TLRPC.Message viaBot = edited(10, "Новий");
        viaBot.via_bot_id = 5;
        TLRPC.Message bot = edited(10, "Новий");

        process(true, Feature.KEEP_EDITS, edit(own));
        process(true, Feature.KEEP_EDITS, edit(viaBot));
        TLRPC.User robot = new TLRPC.User();
        robot.id = FRIEND;
        robot.bot = true;
        new IncomingUpdates(Feature.KEEP_EDITS::equals, database, () -> NOW)
                .process(0, new ArrayList<>(Collections.singletonList(edit(bot))), Collections.singletonList(robot), true);

        assertEquals("Новий", own.message);
        assertEquals("Новий", viaBot.message);
        assertEquals("Новий", bot.message);
    }

    @Test
    public void deletedMessageKeepsItsEditHistory() {
        database.add(message(10, "Перший"));
        TLRPC.Message second = edited(10, "Другий");
        process(true, Feature.KEEP_EDITS, edit(second));
        database.add(second);

        List<TLRPC.Update> result = process(true, Feature.KEEP_DELETED, deletion(51, 1, 10));

        String text = ((TL_update.TL_updateEditMessage) result.get(0)).message.message;
        assertTrue(text, text.contains("Перший"));
        assertTrue(text, text.lastIndexOf("🗑 Видалено") > text.indexOf("Перший"));
    }

    // Допоміжне.

    private List<TLRPC.Update> process(boolean live, Feature feature, TLRPC.Update... updates) {
        ArrayList<TLRPC.Update> list = new ArrayList<>(Arrays.asList(updates));
        new IncomingUpdates(feature::equals, database, () -> NOW)
                .process(0, list, Collections.emptyList(), live);
        return list;
    }

    private static TLRPC.Message message(int id, String text) {
        TLRPC.Message message = new TLRPC.Message();
        fill(message, id, text);
        return message;
    }

    private static void fill(TLRPC.Message message, int id, String text) {
        message.id = id;
        message.message = text;
        message.date = NOW_SECONDS - 3600;
        message.dialog_id = FRIEND;
        message.from_id = new TestPeer();
        message.from_id.user_id = FRIEND;
        message.peer_id = new TestPeer();
        message.peer_id.user_id = FRIEND;
    }

    /** Таким повідомлення надходить із сервера: у приватному чаті автора не вказано. */
    private static TLRPC.Message edited(int id, String text) {
        TLRPC.Message message = message(id, text);
        message.from_id = null;
        message.dialog_id = 0;
        message.edit_date = NOW_SECONDS;
        return message;
    }

    private static TL_update.TL_updateDeleteMessages deletion(int pts, int count, Integer... ids) {
        TL_update.TL_updateDeleteMessages deletion = new TL_update.TL_updateDeleteMessages();
        deletion.messages.addAll(Arrays.asList(ids));
        deletion.pts = pts;
        deletion.pts_count = count;
        return deletion;
    }

    private static TL_update.TL_updateEditMessage edit(TLRPC.Message message) {
        TL_update.TL_updateEditMessage edit = new TL_update.TL_updateEditMessage();
        edit.message = message;
        return edit;
    }

    private static final class TestPeer extends TLRPC.Peer {
    }

    private static final class FakeDatabase implements StoredMessages {

        private final List<TLRPC.Message> messages = new ArrayList<>();
        long lastChannelId;

        void add(TLRPC.Message message) {
            messages.removeIf(existing -> existing.id == message.id);
            messages.add(message);
        }

        @Override
        public List<TLRPC.Message> find(int account, long channelId, Collection<Integer> ids) {
            lastChannelId = channelId;
            List<TLRPC.Message> found = new ArrayList<>();
            for (TLRPC.Message message : messages) {
                if (ids.contains(message.id) && message.peer_id.channel_id == channelId) {
                    found.add(message);
                }
            }
            return found;
        }
    }
}
