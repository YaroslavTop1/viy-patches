package app.viy.patches.telegram.ads

import app.viy.patches.telegram.settings.featurePatch

@Suppress("unused")
val removeAdsPatch = featurePatch(
    name = "Без реклами",
    description = "Прибирає спонсорські повідомлення в каналах, відео та пошуку.",
    feature = "REMOVE_ADS",
)
