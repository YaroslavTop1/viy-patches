package app.viy.patches.telegram.notifications

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceXml
import app.viy.patches.telegram.network.CONNECTIONS_MANAGER
import app.viy.patches.telegram.settings.featurePatch

private const val BACKGROUND_NOTIFICATIONS = "Lapp/viy/extension/telegram/BackgroundNotifications;"

@Suppress("unused")
val backgroundNotificationsPatch = featurePatch(
    name = "Сповіщення у фоні",
    description = "Google надсилає сповіщення лише офіційному Telegram, тому пропатчений сам тримає з’єднання " +
        "із сервером. Під час першого запуску дозвольте йому працювати у фоні.",
    feature = "BACKGROUND_NOTIFICATIONS",
) {
    resourceXml("AndroidManifest.xml").use {
        it.root.appendChild("uses-permission") {
            setAttribute("android:name", "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS")
        }
    }

    // Цей клас Telegram завантажує раніше, ніж вирішує, чи запускати фонову службу.
    val classInitializer = mutableClassDefBy(CONNECTIONS_MANAGER).methods.singleOrNull { it.name == "<clinit>" }
        ?: throw PatchException("Не знайдено, де запускається мережевий шар Telegram")

    classInitializer.addInstructions(0, "invoke-static { }, $BACKGROUND_NOTIFICATIONS->start()V")
}
