package app.viy.patches.telegram.network

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_PACKAGE = "Lapp/viy/extension/"
private const val TELEGRAM_PACKAGE = "Lorg/telegram/"

/**
 * Перевіряє, що в Telegram є все, до чого звертається розширення.
 *
 * Без цього зміна в новій версії Telegram виявилася б аж на телефоні — збоєм або мовчазною
 * відмовою патча. Так патч одразу скаже, чого саме бракує.
 */
internal fun requireTelegramApi() {
    val missing = sortedSetOf<String>()

    classDefForEach { classDef ->
        if (!classDef.type.startsWith(EXTENSION_PACKAGE)) return@classDefForEach

        classDef.methods
            .mapNotNull { it.implementation }
            .flatMap { it.instructions }
            .mapNotNull { (it as? ReferenceInstruction)?.reference }
            .filterNot { it.isAvailable() }
            .forEach { missing += it.toString() }
    }

    if (missing.isNotEmpty()) {
        throw PatchException("Telegram змінився, розширенню бракує: ${missing.joinToString()}")
    }
}

private fun Reference.isAvailable(): Boolean = when (this) {
    is TypeReference -> !isTelegram(type) || classDefByOrNull(type).isPublic()

    is FieldReference -> !isTelegram(definingClass) || hierarchyOf(definingClass).any { owner ->
        owner.fields.any {
            it.name == name && it.type == type && AccessFlags.PUBLIC.isSet(it.accessFlags)
        }
    }

    is MethodReference -> !isTelegram(definingClass) || hierarchyOf(definingClass).any { owner ->
        owner.methods.any {
            it.name == name &&
                it.returnType == returnType &&
                it.parameterTypes.map(CharSequence::toString) == parameterTypes.map(CharSequence::toString) &&
                AccessFlags.PUBLIC.isSet(it.accessFlags)
        }
    }

    else -> true
}

private fun isTelegram(type: String) = type.startsWith(TELEGRAM_PACKAGE)

private fun ClassDef?.isPublic() = this != null && AccessFlags.PUBLIC.isSet(accessFlags)

/** Сам клас і його предки, поки вони належать застосунку. */
private fun hierarchyOf(type: String): Sequence<ClassDef> =
    generateSequence(classDefByOrNull(type)) { it.superclass?.let(::classDefByOrNull) }
