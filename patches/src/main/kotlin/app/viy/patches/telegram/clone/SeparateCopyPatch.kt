package app.viy.patches.telegram.clone

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.xml.XmlElement
import app.viy.patches.shared.TELEGRAM_DIRECT
import app.viy.patches.telegram.icons.LAUNCHER_ICON
import app.viy.patches.telegram.icons.iconsPatch

private const val COPY_PACKAGE = "app.viy.telegram"
private const val COPY_NAME = "Viy"

@Suppress("unused")
val separateCopyPatch = patch(
    name = "Окрема копія",
    description = "Встановлюється поруч з офіційним Telegram, має назву Viy і власний значок. " +
        "Без цього патча офіційний Telegram доведеться спершу видалити.",
    default = true,
) {
    compatibleWith(TELEGRAM_DIRECT)
    dependsOn(iconsPatch)

    // Після всіх інших патчів, бо вони теж можуть згадувати назву пакета.
    finalize {
        val original = packageMetadata.packageName

        listOf("AndroidManifest.xml", "res/xml/shortcuts.xml").forEach { path ->
            resourceXml(path).use { it.root.renamePackage(original, COPY_PACKAGE) }
        }

        resourceXml("AndroidManifest.xml").use {
            val application = it.root.children("application").single()
            application.setAttribute("android:icon", LAUNCHER_ICON)
            application.setAttribute("android:roundIcon", LAUNCHER_ICON)
        }

        resourceXml("res/values/strings.xml").use { it.resource("AppName").text = COPY_NAME }

        // У коді за назвою пакета Telegram знаходить власні FileProvider.
        val replaced = replaceStrings(
            string(original) to COPY_PACKAGE,
            string("$original.", StringComparisonType.STARTS_WITH) to "$COPY_PACKAGE.",
        )
        if (replaced == 0) {
            throw PatchException("У коді Telegram немає назви пакета $original")
        }
    }
}

/** Замінює назву пакета в усіх атрибутах, зокрема там, де вона є лише початком значення. */
private fun XmlElement.renamePackage(from: String, to: String) {
    attributeNames.forEach { name ->
        val value = attribute(name) ?: return@forEach
        if (value == from || value.startsWith("$from.")) {
            setAttribute(name, to + value.removePrefix(from))
        }
    }
    children.forEach { it.renamePackage(from, to) }
}
