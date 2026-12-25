package app.viy.extension.telegram;

/** Кольори екрана налаштувань: ті самі, що у стандартних темах Telegram. */
enum Palette {

    LIGHT(0xFFF1F1F3, 0xFFFFFFFF, 0xFFECECEC, 0xFF1A1D21, 0xFF82868A, 0xFF298ACF, 0xFF229AF0, 0xFFA6ADB3, 0x14000000),
    DARK(0xFF151E27, 0xFF1D2733, 0xFF151C24, 0xFFFFFFFF, 0xFF79848C, 0xFF79C4FC, 0xFF61A3D7, 0xFF5D7484, 0x1FFFFFFF);

    final int page;
    final int card;
    final int divider;
    final int text;
    final int secondaryText;
    final int category;
    final int switchOn;
    final int switchOff;
    final int ripple;

    Palette(int page, int card, int divider, int text, int secondaryText, int category,
            int switchOn, int switchOff, int ripple) {
        this.page = page;
        this.card = card;
        this.divider = divider;
        this.text = text;
        this.secondaryText = secondaryText;
        this.category = category;
        this.switchOn = switchOn;
        this.switchOff = switchOff;
        this.ripple = ripple;
    }
}
