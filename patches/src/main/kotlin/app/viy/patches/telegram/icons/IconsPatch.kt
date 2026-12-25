package app.viy.patches.telegram.icons

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.viy.patches.shared.TELEGRAM_DIRECT

/** Око Вія на кольоровому тлі: значок застосунку та ярлика. */
internal const val LAUNCHER_ICON = "@drawable/viy_launcher"

private val FILES = listOf(
    "drawable/viy_eye.xml",
    "drawable/viy_launcher.xml",
    "drawable/viy_launcher_background.xml",
    "drawable/viy_launcher_foreground.xml",
    "drawable-anydpi-v26/viy_launcher.xml",
)

/** Додає значки Viy до ресурсів Telegram. Око без тла, `viy_eye`, бере розширення: див. `SettingsEntry.java`. */
internal val iconsPatch = patch {
    compatibleWith(TELEGRAM_DIRECT)

    execute {
        FILES.forEach { file ->
            val target = resourceFile("res/$file", false)
            target.parentFile.mkdirs()
            object {}.javaClass.classLoader.getResourceAsStream("icons/$file")!!.use {
                target.writeBytes(it.readBytes())
            }
        }
    }
}
