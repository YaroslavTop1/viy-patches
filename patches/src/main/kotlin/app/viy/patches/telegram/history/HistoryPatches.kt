package app.viy.patches.telegram.history

import app.viy.patches.telegram.settings.featurePatch

@Suppress("unused")
val keepDeletedPatch = featurePatch(
    name = "Зберігати видалені повідомлення",
    description = "Повідомлення, видалене співрозмовником, лишається в чаті з позначкою «Видалено». " +
        "Зберігається лише те, що встигло надійти на цей телефон.",
    feature = "KEEP_DELETED",
)

@Suppress("unused")
val keepEditsPatch = featurePatch(
    name = "Історія правок",
    description = "Під зміненим повідомленням видно його попередній текст у згорнутій цитаті. " +
        "Ваші правки та повідомлення ботів не враховуються.",
    feature = "KEEP_EDITS",
)
