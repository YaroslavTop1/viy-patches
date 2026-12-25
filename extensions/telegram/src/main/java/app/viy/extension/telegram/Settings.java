package app.viy.extension.telegram;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.EnumSet;
import java.util.Set;

/** Функції, вибрані в Morphe Manager. Кожну можна вимкнути на екрані налаштувань. */
final class Settings implements Features {

    static final Settings INSTANCE = new Settings();

    private final Set<Feature> included = EnumSet.noneOf(Feature.class);

    private Settings() {
        include(included);
    }

    /** Кожен вибраний патч дописує сюди свою функцію, див. {@code FeaturePatch.kt}. */
    private static void include(Set<Feature> features) {
    }

    /** Функції, для яких вибрано патч, незалежно від того, чи вони зараз увімкнені. */
    Set<Feature> included() {
        return included;
    }

    @Override
    public boolean isOn(Feature feature) {
        return included.contains(feature) && preferences().getBoolean(feature.name(), true);
    }

    void set(Feature feature, boolean on) {
        preferences().edit().putBoolean(feature.name(), on).apply();
    }

    static SharedPreferences preferences() {
        return AppContext.get().getSharedPreferences("viy", Context.MODE_PRIVATE);
    }
}
