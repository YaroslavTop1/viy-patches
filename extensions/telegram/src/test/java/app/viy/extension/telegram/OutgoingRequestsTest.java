package app.viy.extension.telegram;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.tgnet.tl.TL_stories;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class OutgoingRequestsTest {

    private static boolean isDropped(TLObject request, Feature... enabled) {
        return new OutgoingRequests(Arrays.asList(enabled)::contains).intercept(request, null);
    }

    @Test
    public void readReceiptsStayOnThePhone() {
        TLObject[] receipts = {
                new TLRPC.TL_messages_readHistory(),
                new TLRPC.TL_channels_readHistory(),
                new TLRPC.TL_messages_readDiscussion(),
                new TLRPC.TL_messages_readMessageContents(),
                new TLRPC.TL_channels_readMessageContents(),
                new TLRPC.TL_messages_readEncryptedHistory(),
        };
        for (TLObject receipt : receipts) {
            assertTrue(receipt.getClass().getSimpleName(), isDropped(receipt, Feature.HIDE_READ_RECEIPTS));
            assertFalse(receipt.getClass().getSimpleName(), isDropped(receipt, Feature.HIDE_TYPING, Feature.HIDE_STORY_VIEWS, Feature.REMOVE_ADS));
        }
    }

    @Test
    public void typingStaysOnThePhone() {
        assertTrue(isDropped(new TLRPC.TL_messages_setTyping(), Feature.HIDE_TYPING));
        assertTrue(isDropped(new TLRPC.TL_messages_setEncryptedTyping(), Feature.HIDE_TYPING));
        assertFalse(isDropped(new TLRPC.TL_messages_setTyping(), Feature.HIDE_READ_RECEIPTS));
    }

    @Test
    public void storyViewsStayOnThePhone() {
        assertTrue(isDropped(new TL_stories.TL_stories_readStories(), Feature.HIDE_STORY_VIEWS));
        assertTrue(isDropped(new TL_stories.TL_stories_incrementStoryViews(), Feature.HIDE_STORY_VIEWS));
        assertFalse(isDropped(new TL_stories.TL_stories_readStories(), Feature.HIDE_READ_RECEIPTS));
    }

    @Test
    public void onlineStatusIsSentAsOffline() {
        TL_account.updateStatus status = new TL_account.updateStatus();

        assertFalse(isDropped(status, Feature.HIDE_ONLINE));
        assertTrue(status.offline);
    }

    @Test
    public void onlineStatusIsUntouchedWhenFeatureIsOff() {
        TL_account.updateStatus status = new TL_account.updateStatus();

        assertFalse(isDropped(status, Feature.HIDE_READ_RECEIPTS, Feature.REMOVE_ADS));
        assertFalse(status.offline);
    }

    @Test
    public void adRequestsGetAnEmptyAnswer() {
        List<TLObject> answers = new ArrayList<>();
        OutgoingRequests requests = new OutgoingRequests(Feature.REMOVE_ADS::equals);

        assertTrue(requests.intercept(new TLRPC.TL_messages_getSponsoredMessages(), (response, error) -> {
            assertNull(error);
            answers.add(response);
        }));
        assertTrue(requests.intercept(new TLRPC.TL_contacts_getSponsoredPeers(), (response, error) -> {
            assertNull(error);
            answers.add(response);
        }));

        assertEquals(2, answers.size());
        assertTrue(answers.get(0) instanceof TLRPC.TL_messages_sponsoredMessagesEmpty);
        assertTrue(answers.get(1) instanceof TLRPC.TL_contacts_sponsoredPeersEmpty);
    }

    @Test
    public void appUpdateRequestIsAnsweredThatThereIsNone() {
        List<TLObject> answers = new ArrayList<>();
        OutgoingRequests requests = new OutgoingRequests(Feature.SKIP_APP_UPDATES::equals);

        assertTrue(requests.intercept(new TLRPC.TL_help_getAppUpdate(), (response, error) -> answers.add(response)));

        assertEquals(1, answers.size());
        assertTrue(answers.get(0) instanceof TLRPC.TL_help_noAppUpdate);
        assertFalse(isDropped(new TLRPC.TL_help_getAppUpdate(), Feature.REMOVE_ADS));
    }

    @Test
    public void otherRequestsPass() {
        assertFalse(isDropped(new TLObject(), Feature.values()));
        assertFalse(isDropped(new TLRPC.TL_messages_getSponsoredMessages(), Feature.HIDE_READ_RECEIPTS));
    }
}
