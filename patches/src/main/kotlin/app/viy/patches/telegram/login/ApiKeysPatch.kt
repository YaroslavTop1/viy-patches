package app.viy.patches.telegram.login

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly
import app.viy.patches.shared.TELEGRAM_DIRECT
import app.viy.patches.telegram.network.CONNECTIONS_MANAGER
import app.viy.patches.telegram.network.NETWORK_HOOKS
import app.viy.patches.telegram.network.networkHooksPatch
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val API_KEYS = "Lapp/viy/extension/telegram/ApiKeys;"

/** Аргументи native_init: номер акаунта, версія, шар протоколу, api_id… */
private const val API_ID_ARGUMENT = 3

@Suppress("unused")
val apiKeysPatch = patch(
    name = "Власні ключі API",
    description = "Вхід з вашими api_id та api_hash замість ключів офіційного застосунку. " +
        "Код для входу надійде в інший ваш Telegram, а не в SMS.",
    default = false,
) {
    compatibleWith(TELEGRAM_DIRECT)
    dependsOn(networkHooksPatch)

    val apiId by intOption(
        key = "api_id",
        title = "api_id",
        description = "Число з розділу API development tools на my.telegram.org.",
        required = true,
    ) { it != null && it > 0 }

    val apiHash by stringOption(
        key = "api_hash",
        title = "api_hash",
        description = "Рядок із 32 символів з того самого розділу. Нікому його не показуйте.",
        required = true,
    ) { it != null && it.matches(Regex("[0-9a-f]{32}")) }

    execute {
        mutableClassDefBy(API_KEYS).methods.run {
            single { it.name == "id" }.returnEarly(apiId!!)
            single { it.name == "hash" }.returnEarly(apiHash!!)
        }

        StartConnectionFingerprint.let {
            val call = it.instructionMatches.single()
            val arguments = call.instruction as? RegisterRangeInstruction
            if (arguments == null || call.methodReference.parameterTypes[API_ID_ARGUMENT].toString() != "I") {
                throw PatchException("Запуск з'єднання змінився: ${call.methodReference}")
            }

            val register = arguments.startRegister + API_ID_ARGUMENT
            it.method.addInstructions(
                call.index,
                """
                    invoke-static/range { v$register .. v$register }, $NETWORK_HOOKS->apiId(I)I
                    move-result v$register
                """,
            )
        }
    }
}

/** Метод, який запускає з'єднання з сервером. */
private object StartConnectionFingerprint : Fingerprint(
    definingClass = CONNECTIONS_MANAGER,
    returnType = "V",
    isStatic = false,
    filters = listOf(
        methodCall(definingClass = CONNECTIONS_MANAGER, name = "native_init"),
    ),
)
