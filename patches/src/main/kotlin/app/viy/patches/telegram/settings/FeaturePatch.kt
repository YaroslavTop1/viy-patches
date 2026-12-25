package app.viy.patches.telegram.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.viy.patches.shared.TELEGRAM_DIRECT
import app.viy.patches.telegram.network.networkHooksPatch

private const val FEATURE = "Lapp/viy/extension/telegram/Feature;"
private const val SETTINGS = "Lapp/viy/extension/telegram/Settings;"

/**
 * Патч, який вмикає одну функцію розширення.
 *
 * @param feature назва константи з `Feature.java`
 * @param change додаткові зміни в Telegram, якщо самого розширення не досить
 */
internal fun featurePatch(
    name: String,
    description: String,
    feature: String,
    change: () -> Unit = {},
) = patch(
    name = name,
    description = description,
    default = true,
) {
    compatibleWith(TELEGRAM_DIRECT)
    dependsOn(networkHooksPatch, settingsPatch)

    execute {
        val constant = classDefBy(FEATURE).fields.single { it.name == feature }

        mutableClassDefBy(SETTINGS).methods.single { it.name == "include" }.addInstructions(
            0,
            """
                sget-object t0, $constant
                invoke-interface { p0, t0 }, Ljava/util/Set;->add(Ljava/lang/Object;)Z
            """,
        )

        change()
    }
}
