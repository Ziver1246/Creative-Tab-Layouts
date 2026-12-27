package com.ziver.tab_layouts.ziverlib.client.gui;

import com.ziver.tab_layouts.ziverlib.client.gui.style.StateColors;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class ZVDraw {
    private ZVDraw() {}

    private static final RenderMode DEFAULT_MODE = RenderMode.SMOOTH;

    public static void drawPlate(GuiGraphics graphics, Rect bounds, StateColors colors) {
        drawPlate(graphics, bounds, colors.background(), colors.border(), DEFAULT_MODE);
    }

    public static void drawPlate(GuiGraphics graphics, Rect bounds, int background, int border) {
        drawPlate(graphics, bounds, background, border, DEFAULT_MODE);
    }

    public static void drawPlate(GuiGraphics graphics, Rect bounds, StateColors colors, RenderMode mode) {
        drawPlate(graphics, bounds, colors.background(), colors.border(), mode);
    }

    public static void drawPlate(GuiGraphics graphics, Rect bounds, int background, int border, RenderMode mode) {
        switch (mode) {
            case PIXEL -> drawPixelPlate(graphics, bounds, background, border);
            case SMOOTH -> ZVPhysicalDraw.drawPlate(graphics, bounds, background, border);
        }
    }

    private static void drawPixelPlate(GuiGraphics graphics, Rect bounds, int background, int border) {
        if (bounds.width() < 4 || bounds.height() < 4) return;

        int left = bounds.left();
        int top = bounds.top();
        int right = bounds.right();
        int bottom = bounds.bottom();

        graphics.fill(left + 1, top + 2, right - 1, bottom - 2, background);
        graphics.fill(left + 2, top + 1, right - 2, top + 2, background);
        graphics.fill(left + 2, bottom - 2, right - 2, bottom - 1, background);

        graphics.fill(left + 2, top, right - 2, top + 1, border);
        graphics.fill(left + 2, bottom - 1, right - 2, bottom, border);
        graphics.fill(left, top + 2, left + 1, bottom - 2, border);
        graphics.fill(right - 1, top + 2, right, bottom - 2, border);

        graphics.fill(left + 1, top + 1, left + 2, top + 2, border);
        graphics.fill(right - 2, top + 1, right - 1, top + 2, border);
        graphics.fill(left + 1, bottom - 2, left + 2, bottom - 1, border);
        graphics.fill(right - 2, bottom - 2, right - 1, bottom - 1, border);
    }

    public static void drawCellMarker(GuiGraphics graphics, Rect bounds, int color, boolean top) {
        drawCellMarker(graphics, bounds, color, top, true);
    }

    public static void drawCellMarker(GuiGraphics graphics, Rect bounds, int color, boolean top, boolean smooth) {
        if (bounds.width() < 8 || bounds.height() < 20) return;

        int x = bounds.centerX() - 3;
        int y = top ? bounds.top() + 1 : bounds.bottom() - 2;

        double scale = Minecraft.getInstance().getWindow().getGuiScale();

        if (!smooth || scale <= 1) {
            graphics.fill(x, y, x + 6, y + 1, color);
            return;
        }

        double left = x * scale;
        double right = (x + 6) * scale;
        double centerY = (y + 0.5) * scale;
        double radius = scale / 2;

        graphics.pose().pushPose();
        graphics.pose().scale((float) (1 / scale), (float) (1 / scale), 1);

        for (int py = (int) Math.floor(y * scale); py < Math.ceil((y + 1) * scale); py++) {
            for (int px = (int) Math.floor(left); px < Math.ceil(right); px++) {
                double nearestX = Math.clamp(px + 0.5, left + radius, right - radius);
                double distance = Math.hypot(px + 0.5 - nearestX, py + 0.5 - centerY);
                double coverage = Math.clamp(radius + 0.5 - distance, 0, 1);

                if (coverage <= 0) continue;

                int alpha = (int) Math.round((color >>> 24) * coverage);

                graphics.fill(px, py, px + 1, py + 1, alpha << 24 | color & 0xFFFFFF);
            }
        }

        graphics.pose().popPose();
    }

    public static void drawSeparator(GuiGraphics graphics, Rect bounds, int color) {
        if (bounds.isEmpty()) return;

        graphics.fill(bounds.left(), bounds.top(), bounds.left() + 1, bounds.bottom(), color);

        if (bounds.width() > 1) graphics.fill(bounds.right() - 1, bounds.top(), bounds.right(), bounds.bottom(), color);
        if (bounds.width() > 2) graphics.fill(bounds.left() + 1, bounds.centerY(), bounds.right() - 1, bounds.centerY() + 1, color);
    }

    public static void drawVerticalSeparator(GuiGraphics graphics, Rect bounds, int color) {
        if (bounds.isEmpty()) return;

        int x = bounds.centerX();

        int left = Math.max(bounds.left(), x - 1);
        int right = Math.min(bounds.right(), x + 2);

        graphics.fill(left, bounds.top(), right, bounds.top() + 1, color);

        if (bounds.height() > 1)
            graphics.fill(left, bounds.bottom() - 1, right, bounds.bottom(), color);

        if (bounds.height() > 2)
            graphics.fill(x, bounds.top() + 1, x + 1, bounds.bottom() - 1, color);
    }

    public static void drawArrowLeft(GuiGraphics graphics, Rect bounds, int color) {
        if (bounds.width() < 9 || bounds.height() < 7) return;

        int x = bounds.centerX() - 4;
        int y = bounds.centerY();

        graphics.fill(x, y, x + 9, y + 1, color);

        for (int i = 1; i <= 3; i++) {
            graphics.fill(x + i, y - i, x + i + 1, y - i + 1, color);
            graphics.fill(x + i, y + i, x + i + 1, y + i + 1, color);
        }
    }

    public static void drawSearch(GuiGraphics graphics, Rect bounds, int color) {
        drawGlyph(graphics, bounds, color,
                "001110000",
                "010001000",
                "100000100",
                "100000100",
                "100000100",
                "010001000",
                "001110100",
                "000000010",
                "000000001");
    }

    public static void drawOrganized(GuiGraphics graphics, Rect bounds, int color) {
        drawGlyph(graphics, bounds, color,
                "111011101",
                "101010101",
                "111011101",
                "000000000",
                "111011101",
                "101010101",
                "111011101",
                "000000000",
                "000000000");
    }

    public static void drawScroll(GuiGraphics graphics, Rect bounds, int color) {
        drawGlyph(graphics, bounds, color,
                "111110001",
                "000000001",
                "111110001",
                "000000001",
                "111110001",
                "000000001",
                "111110001",
                "000000000",
                "000000000");
    }

    public static void drawPaginated(GuiGraphics graphics, Rect bounds, int color) {
        drawGlyph(graphics, bounds, color,
                "001111111",
                "001000001",
                "111111101",
                "100000101",
                "100000101",
                "100000101",
                "100000111",
                "100000100",
                "111111100");
    }

    public static void drawBookmark(GuiGraphics graphics, Rect bounds, int color) {
        drawGlyph(graphics, bounds, color,
                "011111110",
                "010000010",
                "010000010",
                "010000010",
                "010000010",
                "010000010",
                "010010010",
                "010101010",
                "011000110");
    }

    public static void drawHistory(GuiGraphics graphics, Rect bounds, int color) {
        drawGlyph(graphics, bounds, color,
                "000111000",
                "101000100",
                "110000010",
                "111010001",
                "000010001",
                "100011001",
                "010000010",
                "001000100",
                "000111000");
    }

    public static void drawTrash(GuiGraphics graphics, Rect bounds, int color) {
        drawGlyph(graphics, bounds, color,
                "000111000",
                "000000000",
                "111111111",
                "010000010",
                "010101010",
                "010101010",
                "010101010",
                "010000010",
                "011111110");
    }

    public static void drawCollapse(GuiGraphics graphics, Rect bounds, int color) {
        drawGlyph(graphics, bounds, color,
                "0001000",
                "0011100",
                "0110110",
                "1100011",
                "1000001");
    }

    public static void drawExpand(GuiGraphics graphics, Rect bounds, int color) {
        drawGlyph(graphics, bounds, color,
                "1000001",
                "1100011",
                "0110110",
                "0011100",
                "0001000");
    }

    private static void drawGlyph(GuiGraphics graphics, Rect bounds, int color, String... rows) {
        int width = rows[0].length();
        int x = bounds.centerX() - width / 2;
        int y = bounds.centerY() - rows.length / 2;

        for (int row = 0; row < rows.length; row++) {
            for (int column = 0; column < rows[row].length(); column++) {
                if (rows[row].charAt(column) == '1') graphics.fill(x + column, y + row, x + column + 1, y + row + 1, color);
            }
        }
    }

    public static void drawCheckbox(GuiGraphics graphics, Rect bounds, StateColors colors, boolean checked, int checkColor) {
        if (bounds.width() < 4 || bounds.height() < 4) return;

        graphics.fill(bounds.left(), bounds.top(), bounds.right(), bounds.top() + 1, colors.border());
        graphics.fill(bounds.left(), bounds.bottom() - 1, bounds.right(), bounds.bottom(), colors.border());
        graphics.fill(bounds.left(), bounds.top() + 1, bounds.left() + 1, bounds.bottom() - 1, colors.border());
        graphics.fill(bounds.right() - 1, bounds.top() + 1, bounds.right(), bounds.bottom() - 1, colors.border());
        graphics.fill(bounds.left() + 1, bounds.top() + 1, bounds.right() - 1, bounds.bottom() - 1, colors.background());

        if (!checked) return;

        Rect marker = bounds.inset(3);

        if (!marker.isEmpty()) graphics.fill(marker.left(), marker.top(), marker.right(), marker.bottom(), checkColor);
    }

    public static void drawRectangle(GuiGraphics graphics, Rect bounds, int background, int border) {
        if (bounds.isEmpty()) return;

        graphics.fill(bounds.left(), bounds.top(), bounds.right(), bounds.top() + 1, border);

        if (bounds.height() > 1)
            graphics.fill(bounds.left(), bounds.bottom() - 1, bounds.right(), bounds.bottom(), border);

        if (bounds.height() > 2) {
            graphics.fill(bounds.left(), bounds.top() + 1, bounds.left() + 1, bounds.bottom() - 1, border);

            if (bounds.width() > 1)
                graphics.fill(bounds.right() - 1, bounds.top() + 1, bounds.right(), bounds.bottom() - 1, border);

            if (bounds.width() > 2)
                graphics.fill(bounds.left() + 1, bounds.top() + 1, bounds.right() - 1, bounds.bottom() - 1, background);
        }
    }

    public static void drawFocus(GuiGraphics graphics, Rect bounds) {
        Rect inner = bounds.inset(1);

        int length = Math.min(3, Math.min(inner.width(), inner.height()) / 2);

        if (length <= 0) return;

        int left = inner.left();
        int top = inner.top();
        int right = inner.right();
        int bottom = inner.bottom();
        int color = 0xFFE0E0E0;

        graphics.fill(left, top, left + length, top + 1, color);
        graphics.fill(left, top + 1, left + 1, top + length, color);

        graphics.fill(right - length, top, right, top + 1, color);
        graphics.fill(right - 1, top + 1, right, top + length, color);

        graphics.fill(left, bottom - 1, left + length, bottom, color);
        graphics.fill(left, bottom - length, left + 1, bottom - 1, color);

        graphics.fill(right - length, bottom - 1, right, bottom, color);
        graphics.fill(right - 1, bottom - length, right, bottom - 1, color);
    }

    public static void drawText(GuiGraphics graphics, Font font, Rect bounds, Component message, int color, boolean centered) {
        if (bounds.isEmpty() || bounds.height() < font.lineHeight) return;

        int width = font.width(message);
        int y = bounds.centerY() - font.lineHeight / 2;

        if (width <= bounds.width()) {
            int x = centered ? bounds.centerX() - width / 2 : bounds.left();
            graphics.drawString(font, message, x, y, color, false);
            return;
        }

        int distance = width - bounds.width();
        long travel = Math.max(650L, distance * 35L);
        long pause = 900L;
        long phase = Util.getMillis() % (travel * 2 + pause * 2);
        double position;

        if (phase < pause) position = 0;
        else if (phase < pause + travel) position = (double) (phase - pause) / travel;
        else if (phase < pause * 2 + travel) position = 1;
        else position = 1 - (double) (phase - pause * 2 - travel) / travel;

        graphics.enableScissor(bounds.left(), bounds.top(), bounds.right(), bounds.bottom());

        try {
            graphics.drawString(font, message, bounds.left() - (int) Math.round(position * distance), y, color, false);
        } finally {
            graphics.disableScissor();
        }
    }

    public static void drawDiamond(GuiGraphics graphics, Rect bounds, int color) {
        if (bounds.width() < 7 || bounds.height() < 7) return;

        int x = bounds.centerX();
        int y = bounds.centerY();

        for (int dy = -3; dy <= 3; dy++) {
            int dx = 3 - Math.abs(dy);

            graphics.fill(x - dx, y + dy, x - dx + 1, y + dy + 1, color);

            if (dx > 0)
                graphics.fill(x + dx, y + dy, x + dx + 1, y + dy + 1, color);
        }
    }
}
