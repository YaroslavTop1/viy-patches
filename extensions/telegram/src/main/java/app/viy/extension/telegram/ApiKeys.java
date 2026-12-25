package app.viy.extension.telegram;

import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;

/** Власні ключі API замість ключів офіційного застосунку. */
final class ApiKeys {

    static final ApiKeys PATCHED = new ApiKeys(id(), hash());

    private final int id;
    private final String hash;

    /** @param id {@code 0}, щоб лишити ключі Telegram */
    ApiKeys(int id, String hash) {
        this.id = id;
        this.hash = hash;
    }

    /** Відповідь замінює {@code ApiKeysPatch.kt}. */
    private static int id() {
        return 0;
    }

    /** Відповідь замінює {@code ApiKeysPatch.kt}. */
    private static String hash() {
        return "";
    }

    int idOr(int original) {
        return id != 0 ? id : original;
    }

    /** Вписує ключі в запити, з яких починається вхід в акаунт. */
    void applyTo(TLObject request) {
        if (id == 0) {
            return;
        }
        if (request instanceof TLRPC.TL_auth_sendCode login) {
            login.api_id = id;
            login.api_hash = hash;
            if (login.settings != null) {
                // Підтвердження номера через Firebase Telegram дозволяє лише офіційним застосункам.
                login.settings.allow_firebase = false;
            }
        } else if (request instanceof TLRPC.TL_auth_exportLoginToken login) {
            login.api_id = id;
            login.api_hash = hash;
        } else if (request instanceof TLRPC.TL_auth_initFirebasePnvLogin login) {
            login.api_id = id;
            login.api_hash = hash;
        } else if (request instanceof TL_account.initPasskeyLogin login) {
            login.api_id = id;
            login.api_hash = hash;
        }
    }
}
