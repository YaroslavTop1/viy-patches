package app.viy.extension.telegram;

/** Повідомляє, які функції зараз увімкнено. */
interface Features {

    boolean isOn(Feature feature);
}
