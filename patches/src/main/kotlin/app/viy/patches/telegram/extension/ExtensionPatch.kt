package app.viy.patches.telegram.extension

import app.morphe.patcher.patch.patch
import app.viy.patches.shared.TELEGRAM_DIRECT

/** Додає до Telegram код розширення. Від цього патча залежать усі, хто цей код викликає. */
internal val extensionPatch = patch {
    compatibleWith(TELEGRAM_DIRECT)

    extendWith("extensions/telegram.mpe")
}
