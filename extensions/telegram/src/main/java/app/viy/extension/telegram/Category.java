package app.viy.extension.telegram;

/** Категорії на екрані налаштувань, у тому порядку, у якому їх видно. */
enum Category {

    INVISIBILITY("Невидимість"),
    MESSAGES("Повідомлення"),
    NOTIFICATIONS("Сповіщення"),
    APP("Застосунок");

    final String title;

    Category(String title) {
        this.title = title;
    }
}
