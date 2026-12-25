package app.viy.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/** Збірка Telegram з telegram.org. Саме на ній перевірено патчі. */
internal val TELEGRAM_DIRECT = Compatibility(
    name = "Telegram",
    packageName = "org.telegram.messenger.web",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x2AABEE,
    targets = listOf(
        AppTarget(version = "13.4.6"),
    ),
)
