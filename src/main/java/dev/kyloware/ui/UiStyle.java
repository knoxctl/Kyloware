package dev.kyloware.ui;

import dev.kyloware.client.ClientServices;
import dev.kyloware.features.client.UiFeature;

public final class UiStyle {
    private static final int DEFAULT_PRIMARY = 0xFF6EC8FF;
    private static final int DEFAULT_SECONDARY = 0xFF2B7BB9;
    private static final int DEFAULT_BACKGROUND = 0xFF0E1A26;

    private UiStyle() {
    }

    private static UiFeature ui() {
        return ClientServices.uiFeature;
    }

    public static int primary() {
        UiFeature u = ui();
        int c = u == null ? DEFAULT_PRIMARY : u.primaryOption.getValue();
        return 0xFF000000 | (c & 0x00FFFFFF);
    }

    public static int secondary() {
        UiFeature u = ui();
        int c = u == null ? DEFAULT_SECONDARY : u.secondaryOption.getValue();
        return 0xFF000000 | (c & 0x00FFFFFF);
    }

    public static int baseBackground() {
        UiFeature u = ui();
        int c = u == null ? DEFAULT_BACKGROUND : u.backgroundColorOption.getValue();
        return c & 0x00FFFFFF;
    }

    public static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    public static int background(int alpha) {
        return withAlpha(baseBackground(), alpha);
    }

    public static boolean blur() {
        return ClientServices.blurFeature != null && ClientServices.blurFeature.isToggled();
    }

    public static int cornerRadius() {
        UiFeature u = ui();
        return u == null ? 4 : u.cornerRadiusOption.getValue().intValue();
    }

    public static int panel() {
        UiFeature u = ui();
        double o = u == null ? 0.30 : u.backgroundOpacityOption.getValue();
        o = Math.max(0.0, Math.min(1.0, o));
        return background((int) Math.round(o * 255.0));
    }

    public static int header() {
        return withAlpha(primary(), 170);
    }

    public static int screenDim() {
        return 0x00000000;
    }

    public static int moduleRow() {
        return moduleRow(true);
    }

    public static int moduleRow(boolean enabled) {
        return enabled ? withAlpha(primary(), 70) : background(45);
    }

    public static int row(boolean enabled) {
        return moduleRow(enabled);
    }

    public static int optionRow() {
        return background(60);
    }

    public static int bindRow() {
        return withAlpha(0xFFFFC857, 55);
    }

    public static int hudBackground() {
        return background(55);
    }

    public static int headerText() {
        return text();
    }

    public static int text() {
        UiFeature u = ui();
        int c = u == null ? 0xFFFFFFFF : u.textColorOption.getValue();
        return 0xFF000000 | (c & 0x00FFFFFF);
    }

    public static int textMuted() {
        return 0xFFD6E4F0;
    }

    public static int border() {
        return primary();
    }
}