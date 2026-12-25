package app.viy.extension.telegram;

/**
 * Функції, які додають патчі.
 *
 * <p>Назви констант використовують патчі, і під цими ж назвами зберігається вибір на екрані
 * налаштувань. Якщо константу перейменувати, користувач втратить свій вибір.
 */
enum Feature {

    HIDE_READ_RECEIPTS(Category.INVISIBILITY,
            "Не показувати «прочитано»", "На інших пристроях чат буде непрочитаним"),
    HIDE_ONLINE(Category.INVISIBILITY,
            "Не показувати «онлайн»", "Може з’явитися після вашого повідомлення"),
    HIDE_TYPING(Category.INVISIBILITY,
            "Не показувати набір тексту", "А також запис голосових і надсилання файлів"),
    HIDE_STORY_VIEWS(Category.INVISIBILITY,
            "Анонімний перегляд історій", "Вас немає у списку глядачів"),
    KEEP_DELETED(Category.MESSAGES,
            "Зберігати видалені повідомлення", "Лишаються в чаті з позначкою «Видалено»"),
    KEEP_EDITS(Category.MESSAGES,
            "Історія правок", "Попередній текст видно у згорнутій цитаті"),
    BACKGROUND_NOTIFICATIONS(Category.NOTIFICATIONS,
            "Сповіщення у фоні", "Інакше вони є лише у відкритому Telegram"),
    REMOVE_ADS(Category.APP,
            "Без реклами", "У каналах, відео та пошуку"),
    SKIP_APP_UPDATES(Category.APP,
            "Без вбудованих оновлень", "Оновлюйте застосунок через Morphe");

    final Category category;
    final String title;
    final String summary;

    Feature(Category category, String title, String summary) {
        this.category = category;
        this.title = title;
        this.summary = summary;
    }
}
