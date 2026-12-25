package app.viy.patches.telegram.invisibility

import app.viy.patches.telegram.settings.featurePatch

@Suppress("unused")
val hideReadReceiptsPatch = featurePatch(
    name = "Не показувати «прочитано»",
    description = "Співрозмовники не бачать, що ви прочитали повідомлення чи прослухали голосове. " +
        "На інших ваших пристроях чат лишається непрочитаним.",
    feature = "HIDE_READ_RECEIPTS",
)

@Suppress("unused")
val hideOnlinePatch = featurePatch(
    name = "Не показувати «онлайн»",
    description = "Ви лишаєтеся офлайн, поки користуєтеся Telegram. " +
        "Після надсилання повідомлення статус може ненадовго з’явитися.",
    feature = "HIDE_ONLINE",
)

@Suppress("unused")
val hideTypingPatch = featurePatch(
    name = "Не показувати набір тексту",
    description = "Співрозмовники не бачать, що ви друкуєте, записуєте голосове або надсилаєте файл.",
    feature = "HIDE_TYPING",
)

@Suppress("unused")
val hideStoryViewsPatch = featurePatch(
    name = "Анонімний перегляд історій",
    description = "Вас немає у списку глядачів. Реакція або відповідь на історію все одно вас видасть.",
    feature = "HIDE_STORY_VIEWS",
)
