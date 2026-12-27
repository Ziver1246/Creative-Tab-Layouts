package com.ziver.tab_layouts.ziverlib.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class ZVPhysicalDraw {
    private ZVPhysicalDraw() {}

    private static double iconScale(Rect bounds) {
        return Math.min(16, Math.min(bounds.width(), bounds.height())) / 24.0;
    }

    public static void drawPlate(GuiGraphics graphics, Rect bounds, int background, int border) {
        if (bounds.width() < 4 || bounds.height() < 4) return;

        ZVPhysicalGraphics physical = new ZVPhysicalGraphics(graphics);

        physical.roundedPanel(bounds, 2.5, background, border);

        graphics.flush();
    }

    public static void drawArrowLeft(GuiGraphics graphics, Rect bounds, int color) {
        if (bounds.isEmpty()) return;

        ZVPhysicalGraphics physical = new ZVPhysicalGraphics(graphics);

        double cx = bounds.x() + bounds.width() / 2.0;
        double cy = bounds.y() + bounds.height() / 2.0;
        double scale = iconScale(bounds);
        double stroke = 1.8 * scale;

        physical.softPolyline(stroke, true, color,
                cx + 7 * scale, cy,
                cx - 7 * scale, cy,
                cx - 1.4 * scale, cy - 5.6 * scale,
                cx - 7 * scale, cy,
                cx - 1.4 * scale, cy + 5.6 * scale);

        graphics.flush();
    }
    public static void drawSmoothChevronLeft(GuiGraphics graphics, Rect bounds, int color) {
        drawSmoothChevron(graphics, bounds, color, false);
    }

    public static void drawSmoothChevronRight(GuiGraphics graphics, Rect bounds, int color) {
        drawSmoothChevron(graphics, bounds, color, true);
    }

    private static void drawSmoothChevron(GuiGraphics graphics, Rect bounds, int color, boolean right) {
        if (bounds.width() < 5 || bounds.height() < 7) return;

        double scale = Minecraft.getInstance().getWindow().getGuiScale();

        int centerX = (int) Math.round((bounds.x() + bounds.width() / 2.0) * scale);
        int centerY = (int) Math.round((bounds.y() + bounds.height() / 2.0) * scale);

        int radius = (int) Math.ceil(4 * scale);

        graphics.pose().pushPose();
        graphics.pose().scale((float) (1 / scale), (float) (1 / scale), 1);

        for (int y = -radius; y < radius; y++) {
            for (int x = -radius; x < radius; x++) {
                double px = (x + 0.5) / scale * (right ? -1 : 1);
                double py = Math.abs((y + 0.5) / scale);

                double t = Math.clamp((px + 1.5 + py) / 6, 0, 1);

                double distance = Math.hypot(px - (-1.5 + 3 * t), py - 3 * t);
                double coverage = Math.clamp((0.75 - distance) * scale + 0.5, 0, 1);

                if (coverage <= 0) continue;

                int alpha = (int) Math.round((color >>> 24) * coverage);

                graphics.fill(centerX + x, centerY + y, centerX + x + 1, centerY + y + 1, alpha << 24 | color & 0xFFFFFF);
            }
        }

        graphics.pose().popPose();
    }

    public static void drawChevronLeft(GuiGraphics graphics, Rect bounds, int color) {
        drawChevron(graphics, bounds, color, false);
    }

    public static void drawChevronRight(GuiGraphics graphics, Rect bounds, int color) {
        drawChevron(graphics, bounds, color, true);
    }

    private static void drawChevron(GuiGraphics graphics, Rect bounds, int color, boolean right) {
        if (bounds.width() < 5 || bounds.height() < 7) return;

        int x = bounds.centerX() - 2;
        int y = bounds.centerY();

        for (int dy = -3; dy <= 3; dy++) {
            int px = x + (right ? 3 - Math.abs(dy) : Math.abs(dy));

            graphics.fill(px, y + dy, px + 2, y + dy + 1, color);
        }
    }

    public static void drawGear(GuiGraphics graphics, Rect bounds, int color) {
        if (bounds.isEmpty()) return;

        ZVPhysicalGraphics physical = new ZVPhysicalGraphics(graphics);

        double cx = bounds.x() + bounds.width() / 2.0;
        double cy = bounds.y() + bounds.height() / 2.0;
        double scale = iconScale(bounds);
        double stroke = 1.5 * scale;

        int teeth = 8;

        double innerRadius = 6.8 * scale;
        double outerRadius = 9 * scale;

        double[] offsets = {-18, -10, 10, 18};
        double[] radii = {innerRadius, outerRadius, outerRadius, innerRadius};
        double[] points = new double[teeth * 8 + 2];

        int index = 0;

        for (int tooth = 0; tooth < teeth; tooth++) {
            double centerAngle = -90 + tooth * 360.0 / teeth;

            for (int vertex = 0; vertex < 4; vertex++) {
                double angle = Math.toRadians(centerAngle + offsets[vertex]);

                points[index++] = cx + Math.cos(angle) * radii[vertex];
                points[index++] = cy + Math.sin(angle) * radii[vertex];
            }
        }

        points[index++] = points[0];
        points[index] = points[1];

        physical.softPolyline(stroke, true, color, points);
        physical.softCircleStroke(cx, cy, 2.9 * scale, stroke, color);

        graphics.flush();
    }

    public static void drawClose(GuiGraphics graphics, Rect bounds, int color) {
        if (bounds.isEmpty()) return;

        ZVPhysicalGraphics physical = new ZVPhysicalGraphics(graphics);

        double cx = bounds.x() + bounds.width() / 2.0;
        double cy = bounds.y() + bounds.height() / 2.0;
        double scale = iconScale(bounds);
        double stroke = 2.2 * scale;
        double radius = 4.75 * scale;

        physical.softPolyline(stroke, true, color,
                cx - radius, cy - radius,
                cx + radius, cy + radius,
                cx, cy,
                cx + radius, cy - radius,
                cx - radius, cy + radius);

        graphics.flush();
    }

    public static void drawSearch(GuiGraphics graphics, Rect bounds, int color) {
        if (bounds.isEmpty()) return;

        ZVPhysicalGraphics physical = new ZVPhysicalGraphics(graphics);

        double cx = bounds.x() + bounds.width() / 2.0;
        double cy = bounds.y() + bounds.height() / 2.0;
        double scale = iconScale(bounds);
        double stroke = 1.8 * scale;

        physical.softCircleStroke(cx - 1.9 * scale, cy - 1.9 * scale, 5.75 * scale, stroke, color);
        physical.softLine(cx + 2.2 * scale, cy + 2.2 * scale, cx + 7.6 * scale, cy + 7.6 * scale, stroke, true, color);

        graphics.flush();
    }
}