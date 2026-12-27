package com.ziver.tab_layouts.ziverlib.client.gui;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;

public final class ZVPhysicalGraphics {
    private static final int SOFT_SAMPLES = 4;
    private static final int SOFT_TILE = 12;

    private final GuiGraphics graphics;

    public ZVPhysicalGraphics(GuiGraphics graphics) {
        this.graphics = graphics;
    }

    public double physicalScale() {
        return Minecraft.getInstance().getWindow().getGuiScale();
    }

    public int physicalCoordinate(double position) {
        return (int) Math.round(position * physicalScale());
    }

    public void physicalPixel(int x, int y, int color) {
        physicalFill(x, y, 1, 1, color);
    }

    public void physicalFill(int x, int y, int width, int height, int color) {
        if (width <= 0 || height <= 0 || (color >>> 24) == 0) return;

        double scale = physicalScale();

        float left = (float) (x / scale);
        float top = (float) (y / scale);
        float right = (float) ((x + width) / scale);
        float bottom = (float) ((y + height) / scale);

        Matrix4f pose = graphics.pose().last().pose();
        VertexConsumer vertices = graphics.bufferSource().getBuffer(RenderType.gui());

        vertices.addVertex(pose, left, top, 0).setColor(color);
        vertices.addVertex(pose, left, bottom, 0).setColor(color);
        vertices.addVertex(pose, right, bottom, 0).setColor(color);
        vertices.addVertex(pose, right, top, 0).setColor(color);
    }

    public void softLine(double x0, double y0, double x1, double y1, double thickness, boolean roundedEnds, int color) {
        softPolyline(thickness, roundedEnds, color, x0, y0, x1, y1);
    }

    public void softPolyline(double thickness, boolean roundedEnds, int color, double... points) {
        if (points == null || points.length < 4 || (points.length & 1) != 0 || thickness <= 0 || (color >>> 24) == 0) return;

        int count = points.length / 2;
        double[] xs = new double[count];
        double[] ys = new double[count];

        for (int i = 0; i < count; i++) {
            xs[i] = points[i * 2];
            ys[i] = points[i * 2 + 1];
        }

        renderPolyline(xs, ys, thickness, roundedEnds, color);
    }

    public void softCircle(double centerX, double centerY, double radius, int color) {
        softRing(centerX, centerY, radius, 0, color);
    }

    public void softCircleStroke(double centerX, double centerY, double radius, double thickness, int color) {
        if (thickness <= 0) return;

        softRing(centerX, centerY, radius, Math.max(0, radius - thickness), color);
    }

    public void softRing(double centerX, double centerY, double outerRadius, double innerRadius, int color) {
        if (outerRadius <= 0 || (color >>> 24) == 0) return;

        double scale = physicalScale();

        double cx = centerX * scale;
        double cy = centerY * scale;

        double outer = outerRadius * scale;
        double inner = Math.clamp(innerRadius, 0, outerRadius) * scale;

        double outer2 = outer * outer;
        double inner2 = inner * inner;

        int left = (int) Math.floor(cx - outer - 1);
        int top = (int) Math.floor(cy - outer - 1);
        int right = (int) Math.ceil(cx + outer + 1);
        int bottom = (int) Math.ceil(cy + outer + 1);

        for (int ty = top; ty < bottom; ty += SOFT_TILE) {
            int yEnd = Math.min(ty + SOFT_TILE, bottom);

            for (int tx = left; tx < right; tx += SOFT_TILE) {
                int xEnd = Math.min(tx + SOFT_TILE, right);

                for (int py = ty; py < yEnd; py++) {
                    for (int px = tx; px < xEnd; px++) {
                        int hits = 0;

                        for (int sy = 0; sy < SOFT_SAMPLES; sy++) {
                            double dy = py + (sy + 0.5) / SOFT_SAMPLES - cy;

                            for (int sx = 0; sx < SOFT_SAMPLES; sx++) {
                                double dx = px + (sx + 0.5) / SOFT_SAMPLES - cx;
                                double distance = dx * dx + dy * dy;

                                if (distance <= outer2 && distance >= inner2) hits++;
                            }
                        }

                        if (hits > 0)
                            physicalPixel(px, py, coverageColor(color, hits));
                    }
                }
            }
        }
    }

    private void renderPolyline(double[] xs, double[] ys, double thickness, boolean roundedEnds, int color) {
        double scale = physicalScale();
        double radius = thickness * scale / 2;
        double threshold = radius * radius;

        int count = xs.length;

        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;

        for (int i = 0; i < count; i++) {
            xs[i] *= scale;
            ys[i] *= scale;

            minX = Math.min(minX, xs[i]);
            minY = Math.min(minY, ys[i]);
            maxX = Math.max(maxX, xs[i]);
            maxY = Math.max(maxY, ys[i]);
        }

        int left = (int) Math.floor(minX - radius - 1);
        int top = (int) Math.floor(minY - radius - 1);
        int right = (int) Math.ceil(maxX + radius + 1);
        int bottom = (int) Math.ceil(maxY + radius + 1);

        int[] candidates = new int[count - 1];

        for (int ty = top; ty < bottom; ty += SOFT_TILE) {
            int yEnd = Math.min(ty + SOFT_TILE, bottom);

            for (int tx = left; tx < right; tx += SOFT_TILE) {
                int xEnd = Math.min(tx + SOFT_TILE, right);
                int candidateCount = 0;

                for (int i = 0; i < count - 1; i++) {
                    double ax = xs[i];
                    double ay = ys[i];
                    double bx = xs[i + 1];
                    double by = ys[i + 1];

                    if (Math.max(ax, bx) + radius < tx || Math.min(ax, bx) - radius > xEnd || Math.max(ay, by) + radius < ty || Math.min(ay, by) - radius > yEnd) continue;

                    candidates[candidateCount++] = i;
                }

                if (candidateCount == 0) continue;

                for (int py = ty; py < yEnd; py++) {
                    for (int px = tx; px < xEnd; px++) {
                        int hits = 0;

                        for (int sy = 0; sy < SOFT_SAMPLES; sy++) {
                            double sampleY = py + (sy + 0.5) / SOFT_SAMPLES;

                            for (int sx = 0; sx < SOFT_SAMPLES; sx++) {
                                double sampleX = px + (sx + 0.5) / SOFT_SAMPLES;

                                for (int j = 0; j < candidateCount; j++) {
                                    int i = candidates[j];

                                    double dx = xs[i + 1] - xs[i];
                                    double dy = ys[i + 1] - ys[i];
                                    double length2 = dx * dx + dy * dy;

                                    double t = length2 == 0 ? 0 : ((sampleX - xs[i]) * dx + (sampleY - ys[i]) * dy) / length2;

                                    if (!roundedEnds && ((i == 0 && t < 0) || (i == count - 2 && t > 1))) continue;

                                    t = Math.clamp(t, 0, 1);

                                    double ex = sampleX - (xs[i] + t * dx);
                                    double ey = sampleY - (ys[i] + t * dy);

                                    if (ex * ex + ey * ey <= threshold) {
                                        hits++;
                                        break;
                                    }
                                }
                            }
                        }

                        if (hits > 0)
                            physicalPixel(px, py, coverageColor(color, hits));
                    }
                }
            }
        }
    }

    private static int coverageColor(int color, int hits) {
        int samples = SOFT_SAMPLES * SOFT_SAMPLES;
        int alpha = ((color >>> 24) * hits + samples / 2) / samples;

        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    public void roundedPanel(Rect bounds, double radius, int background, int border) {
        if (bounds.isEmpty()) return;

        int left = physicalCoordinate(bounds.left());
        int top = physicalCoordinate(bounds.top());
        int right = physicalCoordinate(bounds.right());
        int bottom = physicalCoordinate(bounds.bottom());

        int width = right - left;
        int height = bottom - top;

        if (width < 2 || height < 2) return;

        int limit = Math.min(width, height) / 2;
        int thickness = Math.clamp((int) Math.round(physicalScale()), 1, limit);

        double outerRadius = Math.clamp(radius * physicalScale(), 0, limit);
        double innerRadius = Math.max(0, outerRadius - thickness);

        int corner = Math.max(thickness, (int) Math.ceil(outerRadius));

        int middleWidth = width - corner * 2;
        int middleHeight = height - corner * 2;

        // Región central.
        physicalFill(left + corner, top, middleWidth, thickness, border);
        physicalFill(left + corner, top + thickness, middleWidth, height - thickness * 2, background);
        physicalFill(left + corner, bottom - thickness, middleWidth, thickness, border);

        // Laterales.
        physicalFill(left, top + corner, thickness, middleHeight, border);
        physicalFill(left + thickness, top + corner, corner - thickness, middleHeight, background);

        physicalFill(right - corner, top + corner, corner - thickness, middleHeight, background);
        physicalFill(right - thickness, top + corner, thickness, middleHeight, border);

        // Esquinas.
        for (int y = 0; y < corner; y++) {
            int start = 0;
            int previous = sampleCorner(0, y, outerRadius, innerRadius, thickness, background, border);

            for (int x = 1; x <= corner; x++) {
                int color = x == corner ? 0 : sampleCorner(x, y, outerRadius, innerRadius, thickness, background, border);

                if (color == previous && x < corner) continue;

                int length = x - start;

                if ((previous >>> 24) != 0) {
                    physicalFill(left + start, top + y, length, 1, previous);
                    physicalFill(right - x, top + y, length, 1, previous);
                    physicalFill(left + start, bottom - y - 1, length, 1, previous);
                    physicalFill(right - x, bottom - y - 1, length, 1, previous);
                }

                start = x;
                previous = color;
            }
        }
    }

    private int sampleCorner(int x, int y, double outerRadius, double innerRadius, int thickness, int background, int border) {
        int backgroundHits = 0;
        int borderHits = 0;

        for (int sy = 0; sy < SOFT_SAMPLES; sy++) {
            double py = y + (sy + 0.5) / SOFT_SAMPLES;

            for (int sx = 0; sx < SOFT_SAMPLES; sx++) {
                double px = x + (sx + 0.5) / SOFT_SAMPLES;

                if (!insideCorner(px, py, outerRadius)) continue;

                if (px >= thickness && py >= thickness && insideCorner(px - thickness, py - thickness, innerRadius)) {
                    backgroundHits++;
                } else {
                    borderHits++;
                }
            }
        }

        return mixCoverage(background, backgroundHits, border, borderHits);
    }

    private boolean insideCorner(double x, double y, double radius) {
        double dx = Math.max(0, radius - x);
        double dy = Math.max(0, radius - y);

        return dx * dx + dy * dy <= radius * radius;
    }

    private int mixCoverage(int background, int backgroundHits, int border, int borderHits) {
        int samples = SOFT_SAMPLES * SOFT_SAMPLES;

        int backgroundWeight = (background >>> 24) * backgroundHits;
        int borderWeight = (border >>> 24) * borderHits;
        int weight = backgroundWeight + borderWeight;

        if (weight == 0) return 0;

        int alpha = (weight + samples / 2) / samples;

        int red = (((background >> 16) & 255) * backgroundWeight + ((border >> 16) & 255) * borderWeight) / weight;
        int green = (((background >> 8) & 255) * backgroundWeight + ((border >> 8) & 255) * borderWeight) / weight;
        int blue = ((background & 255) * backgroundWeight + (border & 255) * borderWeight) / weight;

        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }
}