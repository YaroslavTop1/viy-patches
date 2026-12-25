package app.viy.patches.telegram.settings

import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.viy.patches.shared.TELEGRAM_DIRECT
import app.viy.patches.telegram.extension.extensionPatch
import app.viy.patches.telegram.icons.LAUNCHER_ICON
import app.viy.patches.telegram.icons.iconsPatch

private const val SETTINGS_ACTIVITY = "app.viy.extension.telegram.SettingsActivity"
private const val TITLE = "viy_settings"

/**
 * Додає екран налаштувань.
 *
 * Його завжди можна відкрити довгим натисканням на значок застосунку або з відомостей про
 * застосунок у налаштуваннях телефону. Пункт усередині Telegram додає окремий [settingsEntryPatch].
 */
internal val settingsPatch = patch {
    compatibleWith(TELEGRAM_DIRECT)
    dependsOn(extensionPatch, iconsPatch)

    execute {
        addTitle()
        addActivity()
        addShortcut()
    }
}

private fun addTitle() {
    resourceXml("res/values/strings.xml", copy = false).use { strings ->
        strings.root.appendChild("string") {
            setAttribute("name", TITLE)
            text = "Налаштування Viy"
        }
    }
}

private fun addActivity() {
    resourceXml("AndroidManifest.xml").use { manifest ->
        manifest.root.children("application").single().appendChild("activity") {
            setAttribute("android:name", SETTINGS_ACTIVITY)
            setAttribute("android:label", "@string/$TITLE")
            setAttribute("android:exported", "true")

            appendChild("intent-filter") {
                appendChild("action") {
                    setAttribute("android:name", "android.intent.action.APPLICATION_PREFERENCES")
                }
                appendChild("category") {
                    setAttribute("android:name", "android.intent.category.DEFAULT")
                }
            }
        }
    }
}

private fun addShortcut() {
    resourceXml("res/xml/shortcuts.xml").use { shortcuts ->
        shortcuts.root.appendChild("shortcut") {
            setAttribute("android:shortcutId", TITLE)
            setAttribute("android:shortcutShortLabel", "@string/$TITLE")
            setAttribute("android:icon", LAUNCHER_ICON)

            appendChild("intent") {
                setAttribute("android:action", "android.intent.action.VIEW")
                setAttribute("android:targetPackage", packageMetadata.packageName)
                setAttribute("android:targetClass", SETTINGS_ACTIVITY)
            }
        }
    }
}
