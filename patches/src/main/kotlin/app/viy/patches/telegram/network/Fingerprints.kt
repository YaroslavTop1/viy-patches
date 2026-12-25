package app.viy.patches.telegram.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/*
 * Telegram перейменовує майже всі свої класи в кожній збірці, але не мережевий шар org.telegram.tgnet.
 * Тому шукаємо місця лише за його іменами. Методи native_* та onUnparsedMessageReceived узагалі
 * не можуть змінитися непомітно: їх за іменем викликає бібліотека Telegram, написана на C++.
 */

internal const val CONNECTIONS_MANAGER = "Lorg/telegram/tgnet/ConnectionsManager;"
internal const val TL_OBJECT = "Lorg/telegram/tgnet/TLObject;"
internal const val UPDATES = "Lorg/telegram/tgnet/TLRPC\$Updates;"

/** Метод, через який запит покидає застосунок. */
internal object SendRequestFingerprint : Fingerprint(
    definingClass = CONNECTIONS_MANAGER,
    returnType = "V",
    isStatic = false,
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET, name = "currentAccount", type = "I"),
        methodCall(definingClass = CONNECTIONS_MANAGER, name = "native_sendRequest"),
    ),
)

/** Метод, який розбирає відповідь сервера на запит. */
internal object ReceiveResponseFingerprint : Fingerprint(
    definingClass = CONNECTIONS_MANAGER,
    returnType = "V",
    isStatic = false,
    filters = listOf(
        methodCall(definingClass = TL_OBJECT, name = "deserializeResponse"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

/** Метод, який отримує оновлення, надіслані сервером без запиту. */
internal object ReceiveUpdatesFingerprint : Fingerprint(
    definingClass = CONNECTIONS_MANAGER,
    name = "onUnparsedMessageReceived",
    returnType = "V",
    isStatic = true,
    parameters = listOf("J", "I", "J"),
    filters = listOf(
        methodCall(definingClass = UPDATES, name = "TLdeserialize"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)
