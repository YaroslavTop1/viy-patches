package app.viy.extension.telegram;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.EnumMap;
import java.util.Map;

/**
 * Екран, на якому вибрані функції вмикають і вимикають без повторного встановлення.
 *
 * <p>Має вигляд налаштувань Telegram, але складається лише зі стандартних елементів Android,
 * тому не залежить від його версії.
 */
public final class SettingsActivity extends Activity {

    private static final String EXTRA_DARK = "dark";

    private Palette palette;

    /** Перемикач «Сповіщення у фоні»: його стан зберігає Android, а не ми. */
    private Switch background;

    /** @param dark чи темна зараз тема в Telegram */
    static void open(Context context, boolean dark) {
        context.startActivity(new Intent(context, SettingsActivity.class).putExtra(EXTRA_DARK, dark));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Якщо екран відкрито не з Telegram, беремо тему телефону.
        boolean dark = getIntent().getBooleanExtra(EXTRA_DARK, isPhoneThemeDark());
        palette = dark ? Palette.DARK : Palette.LIGHT;
        setTheme(dark
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        super.onCreate(savedInstanceState);
        colorSystemBars(dark);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(cards());

        LinearLayout screen = column();
        screen.setBackgroundColor(palette.page);
        screen.setFitsSystemWindows(true);
        screen.addView(header());
        screen.addView(scroll, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(screen);
    }

    private View header() {
        TextView title = text("Viy", 17, palette.text);
        title.setTypeface(medium());
        title.setGravity(Gravity.CENTER);

        ImageButton back = new ImageButton(this);
        back.setImageDrawable(backIcon());
        back.setContentDescription("Назад");
        back.setBackground(new RippleDrawable(ColorStateList.valueOf(palette.ripple), circle(palette.card), null));
        back.setElevation(dp(2));
        back.setOnClickListener(view -> finish());

        FrameLayout.LayoutParams backParams = new FrameLayout.LayoutParams(dp(46), dp(46), Gravity.CENTER_VERTICAL);
        backParams.leftMargin = dp(6);

        FrameLayout header = new FrameLayout(this);
        header.addView(title, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(56)));
        header.addView(back, backParams);
        return header;
    }

    private Drawable backIcon() {
        TypedArray style = obtainStyledAttributes(new int[]{android.R.attr.homeAsUpIndicator});
        try {
            Drawable icon = style.getDrawable(0).mutate();
            icon.setTint(palette.text);
            return icon;
        } finally {
            style.recycle();
        }
    }

    /** Одна картка на категорію. Категорій без вибраних патчів не видно. */
    private View cards() {
        LinearLayout cards = column();
        cards.setPadding(dp(12), dp(4), dp(12), dp(12));

        Map<Category, LinearLayout> byCategory = new EnumMap<>(Category.class);
        for (Feature feature : Settings.INSTANCE.included()) {
            LinearLayout card = byCategory.get(feature.category);
            if (card == null) {
                card = card(feature.category);
                byCategory.put(feature.category, card);
                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
                params.bottomMargin = dp(12);
                cards.addView(card, params);
            } else {
                card.addView(divider());
            }
            card.addView(toggle(feature));
        }

        TextView hint = text("Зміни діють одразу. Набір функцій вибирають у Morphe Manager.", 13, palette.secondaryText);
        hint.setPadding(dp(20), 0, dp(20), 0);
        cards.addView(hint);
        return cards;
    }

    private LinearLayout card(Category category) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(palette.card);
        background.setCornerRadius(dp(16));

        TextView title = text(category.title, 15, palette.category);
        title.setTypeface(medium());
        title.setPadding(dp(20), dp(14), dp(20), dp(2));

        LinearLayout card = column();
        card.setBackground(background);
        card.setClipToOutline(true);
        card.addView(title);
        return card;
    }

    private View divider() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 1);
        params.leftMargin = dp(20);

        View divider = new View(this);
        divider.setBackgroundColor(palette.divider);
        divider.setLayoutParams(params);
        return divider;
    }

    /** Увесь рядок — це один системний перемикач, тому його правильно озвучує TalkBack. */
    private Switch toggle(Feature feature) {
        Switch toggle = new Switch(this);
        toggle.setText(label(feature));
        toggle.setTextColor(palette.text);
        toggle.setTextSize(16);
        toggle.setLineSpacing(dp(5), 1);
        toggle.setGravity(Gravity.CENTER_VERTICAL);
        toggle.setMinHeight(dp(64));
        toggle.setPadding(dp(20), dp(10), dp(20), dp(10));
        toggle.setSwitchPadding(dp(12));
        toggle.setShowText(false);
        toggle.setTrackDrawable(track());
        toggle.setThumbDrawable(thumb());
        toggle.setBackground(new RippleDrawable(
                ColorStateList.valueOf(palette.ripple), null, new ColorDrawable(Color.WHITE)));

        if (feature == Feature.BACKGROUND_NOTIFICATIONS) {
            background = toggle;
            toggle.setOnClickListener(view -> changeBackgroundPermission());
        } else {
            toggle.setChecked(Settings.INSTANCE.isOn(feature));
            toggle.setOnCheckedChangeListener((button, on) -> Settings.INSTANCE.set(feature, on));
        }
        return toggle;
    }

    private void changeBackgroundPermission() {
        boolean allowed = BackgroundNotifications.isAllowed(this);
        // Перемикач зміниться, лише коли користувач відповість на системний запит.
        background.setChecked(allowed);
        if (allowed) {
            BackgroundNotifications.openSystemSettings(this);
        } else {
            BackgroundNotifications.ask(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (background != null) {
            background.setChecked(BackgroundNotifications.isAllowed(this));
        }
    }

    private CharSequence label(Feature feature) {
        SpannableStringBuilder label = new SpannableStringBuilder(feature.title).append('\n');
        int summary = label.length();
        label.append(feature.summary);
        label.setSpan(new RelativeSizeSpan(13f / 16f), summary, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        label.setSpan(new ForegroundColorSpan(palette.secondaryText), summary, label.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return label;
    }

    /** Смужка нижча за кружечок, тому відступаємо зверху й знизу: інакше перемикач її розтягне. */
    private Drawable track() {
        GradientDrawable band = new GradientDrawable();
        band.setSize(dp(34), dp(14));
        band.setCornerRadius(dp(7));
        band.setColor(switchColors());

        LayerDrawable track = new LayerDrawable(new Drawable[]{band});
        track.setLayerInset(0, dp(1), dp(3), dp(1), dp(3));
        return track;
    }

    private Drawable thumb() {
        GradientDrawable thumb = circle(palette.card);
        thumb.setSize(dp(20), dp(20));
        thumb.setStroke(dp(2), switchColors());
        return thumb;
    }

    private ColorStateList switchColors() {
        return new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{palette.switchOn, palette.switchOff});
    }

    private static GradientDrawable circle(int color) {
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color);
        return circle;
    }

    private TextView text(CharSequence value, int size, int color) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        return text;
    }

    private static Typeface medium() {
        return Typeface.create("sans-serif-medium", Typeface.NORMAL);
    }

    private LinearLayout column() {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    /** Застарілі методи тут навмисно: на нових версіях Android вони працюють, а на старих замін їм немає. */
    @SuppressWarnings("deprecation")
    private void colorSystemBars(boolean dark) {
        Window window = getWindow();
        window.setStatusBarColor(palette.page);
        int flags = dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            window.setNavigationBarColor(palette.page);
            flags |= dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        window.getDecorView().setSystemUiVisibility(flags);
    }

    private boolean isPhoneThemeDark() {
        int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
