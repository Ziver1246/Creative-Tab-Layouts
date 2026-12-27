package com.ziver.tab_layouts.ziverlib.client.gui.style;

public record ColorPalette(StateColors normal, StateColors hovered, StateColors pressed, StateColors disabled) {

    public static final ColorPalette NEUTRAL = new ColorPalette(
            new StateColors(0xFF181C22, 0xFF454C57),
            new StateColors(0xFF252B33, 0xFF707985),
            new StateColors(0xFF343C46, 0xFF939CA8),
            new StateColors(0xFF15181D, 0xFF2D3138)
    );

    public static final ColorPalette GOLD = new ColorPalette(
            new StateColors(0xFF362B16, 0xFFC9A052),
            new StateColors(0xFF48391D, 0xFFE2B86B),
            new StateColors(0xFF594725, 0xFFF4D28C),
            new StateColors(0xFF211D14, 0xFF6B5835)
    );

    public StateColors resolve(InteractionState state) {
        return switch (state) {
            case NORMAL -> normal;
            case HOVERED -> hovered;
            case PRESSED -> pressed;
            case DISABLED -> disabled;
        };
    }
}