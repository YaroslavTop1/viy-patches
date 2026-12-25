package app.viy.patches.telegram.updates

import app.viy.patches.telegram.settings.featurePatch

@Suppress("unused")
val skipAppUpdatesPatch = featurePatch(
    name = "Без вбудованих оновлень",
    description = "Telegram не пропонує завантажити свою нову версію: на пропатчену вона не встановиться. " +
        "Оновлюйте застосунок через Morphe.",
    feature = "SKIP_APP_UPDATES",
)
