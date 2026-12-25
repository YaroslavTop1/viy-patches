package app.viy.patches.telegram.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.viy.patches.shared.TELEGRAM_DIRECT
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val SETTINGS_ENTRY = "Lapp/viy/extension/telegram/SettingsEntry;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val TEXT = "Ljava/lang/CharSequence;"

@Suppress("unused")
val settingsEntryPatch = patch(
    name = "Пункт Viy у налаштуваннях",
    description = "Додає в налаштування Telegram розділ Viy з перемикачами функцій. " +
        "Без нього той самий екран відкривається довгим натисканням на значок застосунку.",
    default = true,
) {
    compatibleWith(TELEGRAM_DIRECT)
    dependsOn(settingsPatch)

    execute {
        val (_, createItem, addItem) = SettingsListFingerprint.instructionMatches

        mutableClassDefBy(SETTINGS_ENTRY).methods.single { it.name == "create" }.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p6 }, ${createItem.methodReference}
                move-result-object v0
                return-object v0
            """,
        )

        // Перед першим пунктом Telegram, «Мій акаунт», додаємо свій.
        val items = addItem.getInstruction<FiveRegisterInstruction>().registerC
        SettingsListFingerprint.method.addInstructions(
            addItem.index,
            "invoke-static/range { v$items .. v$items }, $SETTINGS_ENTRY->addTo(Ljava/util/ArrayList;)V",
        )

        hookClicks(itemType = createItem.methodReference.returnType)
    }
}

/** Натискання на пункт спершу бачить розширення. */
private fun hookClicks(itemType: String) {
    val screen = SettingsListFingerprint.classDef

    // Звичайне натискання нічого не повертає, а довге повертає boolean.
    val onClick = screen.methods.singleOrNull {
        it.returnType == "V" && it.parameterTypes.firstOrNull()?.toString() == itemType
    } ?: throw PatchException("Не знайдено обробник натискань у налаштуваннях Telegram")

    val getActivity = classDefBy(screen.superclass!!).methods.singleOrNull {
        it.returnType == ACTIVITY && it.parameterTypes.isEmpty()
    } ?: throw PatchException("Не знайдено, як екран Telegram дізнається своє вікно")

    onClick.addInstructions(
        0,
        """
            invoke-virtual/range { p0 .. p0 }, $getActivity
            move-result-object t0
            invoke-static { t0, p1 }, $SETTINGS_ENTRY->onClick(${ACTIVITY}Ljava/lang/Object;)Z
            move-result t0
            if-eqz t0, :other
            return-void
            :other
            nop
        """,
    )
}

/** Метод, який складає список налаштувань. Знаходимо його за значком пункту «Мій акаунт». */
private object SettingsListFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.DRAWABLE, "settings_account"),
        methodCall(parameters = listOf("I", "I", "I", "I", TEXT, TEXT, TEXT)),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "add"),
    ),
)
