package app.viy.patches.telegram.network

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.viy.patches.shared.TELEGRAM_DIRECT
import app.viy.patches.telegram.extension.extensionPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val NETWORK_HOOKS = "Lapp/viy/extension/telegram/NetworkHooks;"
private const val REQUEST_DELEGATE = "Lorg/telegram/tgnet/RequestDelegate;"

/** Під'єднує розширення до мережевого шару Telegram. Сам по собі нічого не змінює. */
internal val networkHooksPatch = patch {
    compatibleWith(TELEGRAM_DIRECT)

    dependsOn(extensionPatch)

    execute {
        requireTelegramApi()

        // Поле з номером акаунта успадковане від класу з мінливою назвою, тож беремо його просто з коду.
        val currentAccount = SendRequestFingerprint.instructionMatches.first().fieldReference

        hookRequests()
        hookResponses(currentAccount.toString())
        hookUpdates()
    }
}

/** Кожен запит спершу бачить розширення. Якщо воно відповіло `true`, запит далі не йде. */
private fun hookRequests() {
    val method = SendRequestFingerprint.method

    val parameters = method.parameterTypes.take(2).map { it.toString() }
    if (parameters != listOf(TL_OBJECT, REQUEST_DELEGATE)) {
        throw PatchException("Метод надсилання запитів змінився: $parameters")
    }

    method.addInstructions(
        0,
        """
            invoke-static/range { p1 .. p2 }, $NETWORK_HOOKS->onSend($TL_OBJECT$REQUEST_DELEGATE)Z
            move-result t0
            if-eqz t0, :send
            return-void
            :send
            nop
        """,
    )
}

/** Розібрану відповідь сервера розширення може змінити, перш ніж її отримає Telegram. */
private fun hookResponses(currentAccount: String) {
    ReceiveResponseFingerprint.let {
        val result = it.instructionMatches.last()
        val response = result.getInstruction<OneRegisterInstruction>().registerA

        it.method.addInstructions(
            result.index + 1,
            """
                iget t0, p0, $currentAccount
                invoke-static { v$response, t0 }, $NETWORK_HOOKS->onResponse(${TL_OBJECT}I)V
            """,
        )
    }
}

/** Те саме для оновлень, які сервер надсилає сам. Другий параметр методу — номер акаунта. */
private fun hookUpdates() {
    ReceiveUpdatesFingerprint.let {
        val result = it.instructionMatches.last()
        val updates = result.getInstruction<OneRegisterInstruction>().registerA

        it.method.addInstructions(
            result.index + 1,
            "invoke-static { v$updates, p2 }, $NETWORK_HOOKS->onUpdates(${UPDATES}I)V",
        )
    }
}
