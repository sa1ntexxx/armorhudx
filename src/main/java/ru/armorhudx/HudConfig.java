package ru.armorhudx;

import net.minecraftforge.common.ForgeConfigSpec;

public final class HudConfig {
    public enum TextMode { NONE, NUMBER, PERCENT }

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.BooleanValue VERTICAL;
    public static final ForgeConfigSpec.BooleanValue SHOW_BAR;
    public static final ForgeConfigSpec.BooleanValue COLOR_TEXT;
    public static final ForgeConfigSpec.BooleanValue HIDE_UNDAMAGED;
    public static final ForgeConfigSpec.BooleanValue SHOW_HAND;
    public static final ForgeConfigSpec.IntValue X;
    public static final ForgeConfigSpec.IntValue Y;
    public static final ForgeConfigSpec.DoubleValue SCALE;
    public static final ForgeConfigSpec.EnumValue<TextMode> TEXT_MODE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        ENABLED = b.comment("Показывать HUD").define("enabled", true);
        VERTICAL = b.comment("true = столбиком, false = в строку").define("vertical", true);
        SHOW_BAR = b.comment("Полоска прочности под иконкой").define("showBar", true);
        COLOR_TEXT = b.comment("Цвет текста зависит от прочности").define("colorText", true);
        HIDE_UNDAMAGED = b.comment("Не показывать неповреждённые предметы").define("hideUndamaged", false);
        SHOW_HAND = b.comment("Показывать предмет в основной руке (если у него есть прочность)").define("showHand", false);
        X = b.comment("Позиция X (в пикселях GUI)").defineInRange("x", 4, -10000, 10000);
        Y = b.comment("Позиция Y (в пикселях GUI)").defineInRange("y", 80, -10000, 10000);
        SCALE = b.comment("Размер").defineInRange("scale", 1.0, 0.5, 4.0);
        TEXT_MODE = b.comment("Текст: NONE / NUMBER (остаток) / PERCENT (проценты)").defineEnum("textMode", TextMode.PERCENT);
        SPEC = b.build();
    }

    public static void reset() {
        ENABLED.set(true);
        VERTICAL.set(true);
        SHOW_BAR.set(true);
        COLOR_TEXT.set(true);
        HIDE_UNDAMAGED.set(false);
        SHOW_HAND.set(false);
        X.set(4);
        Y.set(80);
        SCALE.set(1.0);
        TEXT_MODE.set(TextMode.PERCENT);
        SPEC.save();
    }

    private HudConfig() {}
}
