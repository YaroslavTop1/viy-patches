package app.viy.extension.telegram;

import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.tgnet.tl.TL_stories;

/** Вирішує, що робити із запитом Telegram, перш ніж він піде на сервер. */
final class OutgoingRequests {

    private final Features features;

    OutgoingRequests(Features features) {
        this.features = features;
    }

    /**
     * @param onComplete отримувач відповіді; Telegram дозволяє передати {@code null}
     * @return {@code true}, якщо надсилати запит не треба
     */
    boolean intercept(TLObject request, RequestDelegate onComplete) {
        if (request instanceof TL_account.updateStatus status) {
            // Запит не викидаємо: сервер має дізнатися, що ви офлайн, а Telegram чекає на відповідь.
            if (features.isOn(Feature.HIDE_ONLINE)) {
                status.offline = true;
            }
            return false;
        }

        if (isReadReceipt(request)) {
            return features.isOn(Feature.HIDE_READ_RECEIPTS);
        }

        if (isTyping(request)) {
            return features.isOn(Feature.HIDE_TYPING);
        }

        if (isStoryView(request)) {
            return features.isOn(Feature.HIDE_STORY_VIEWS);
        }

        if (request instanceof TLRPC.TL_messages_getSponsoredMessages && features.isOn(Feature.REMOVE_ADS)) {
            return answer(onComplete, new TLRPC.TL_messages_sponsoredMessagesEmpty());
        }

        if (request instanceof TLRPC.TL_contacts_getSponsoredPeers && features.isOn(Feature.REMOVE_ADS)) {
            return answer(onComplete, new TLRPC.TL_contacts_sponsoredPeersEmpty());
        }

        if (request instanceof TLRPC.TL_help_getAppUpdate && features.isOn(Feature.SKIP_APP_UPDATES)) {
            return answer(onComplete, new TLRPC.TL_help_noAppUpdate());
        }

        return false;
    }

    private static boolean isReadReceipt(TLObject request) {
        return request instanceof TLRPC.TL_messages_readHistory
                || request instanceof TLRPC.TL_channels_readHistory
                || request instanceof TLRPC.TL_messages_readDiscussion
                || request instanceof TLRPC.TL_messages_readMessageContents
                || request instanceof TLRPC.TL_channels_readMessageContents
                || request instanceof TLRPC.TL_messages_readEncryptedHistory;
    }

    private static boolean isTyping(TLObject request) {
        return request instanceof TLRPC.TL_messages_setTyping
                || request instanceof TLRPC.TL_messages_setEncryptedTyping;
    }

    private static boolean isStoryView(TLObject request) {
        return request instanceof TL_stories.TL_stories_readStories
                || request instanceof TL_stories.TL_stories_incrementStoryViews;
    }

    /** Відповідає замість сервера, щоб Telegram не лишався чекати. */
    private static boolean answer(RequestDelegate onComplete, TLObject response) {
        if (onComplete != null) {
            onComplete.run(response, null);
        }
        return true;
    }
}
