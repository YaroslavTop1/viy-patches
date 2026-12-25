package app.viy.extension.telegram;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;

public class ApiKeysTest {

    private static final int OFFICIAL = 4;

    private final ApiKeys own = new ApiKeys(12345, "own");

    @Test
    public void everyWayToLogInUsesOwnKeys() {
        TLRPC.TL_auth_sendCode phone = new TLRPC.TL_auth_sendCode();
        TLRPC.TL_auth_exportLoginToken qrCode = new TLRPC.TL_auth_exportLoginToken();
        TLRPC.TL_auth_initFirebasePnvLogin firebase = new TLRPC.TL_auth_initFirebasePnvLogin();
        TL_account.initPasskeyLogin passkey = new TL_account.initPasskeyLogin();

        own.applyTo(phone);
        own.applyTo(qrCode);
        own.applyTo(firebase);
        own.applyTo(passkey);

        assertEquals("12345 own", phone.api_id + " " + phone.api_hash);
        assertEquals("12345 own", qrCode.api_id + " " + qrCode.api_hash);
        assertEquals("12345 own", firebase.api_id + " " + firebase.api_hash);
        assertEquals("12345 own", passkey.api_id + " " + passkey.api_hash);
        assertEquals(12345, own.idOr(OFFICIAL));
    }

    @Test
    public void firebaseIsNotOfferedWithOwnKeys() {
        TLRPC.TL_auth_sendCode request = new TLRPC.TL_auth_sendCode();
        request.settings = new TLRPC.TL_codeSettings();
        request.settings.allow_firebase = true;

        own.applyTo(request);

        assertFalse(request.settings.allow_firebase);
    }

    @Test
    public void officialKeysStayWithoutThePatch() {
        TLRPC.TL_auth_sendCode request = new TLRPC.TL_auth_sendCode();
        request.api_id = OFFICIAL;
        request.settings = new TLRPC.TL_codeSettings();
        request.settings.allow_firebase = true;

        ApiKeys.PATCHED.applyTo(request);

        assertEquals(OFFICIAL, request.api_id);
        assertNull(request.api_hash);
        assertTrue(request.settings.allow_firebase);
        assertEquals(OFFICIAL, ApiKeys.PATCHED.idOr(OFFICIAL));
    }
}
