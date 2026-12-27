package com.ziver.tab_layouts.ziverlib.client.gui;

import net.minecraft.client.gui.GuiGraphics;

import java.util.function.ToIntFunction;

public final class ZVScroll {
    private static final int BAR_WIDTH = 2;
    private static final int MIN_THUMB_HEIGHT = 6;
    private static final int STEP = 24;

    private static final int TRACK_COLOR = 0x8048505C;
    private static final int THUMB_COLOR = 0xFF808A96;

    private static final int AUTO_SCROLL_ZONE = 24;
    private static final double AUTO_SCROLL_SPEED = 180.0;

    private long autoScrollTime;
    private double autoScrollRemainder;

    private Rect bounds = Rect.EMPTY;
    private Rect viewport = Rect.EMPTY;
    private Rect track = Rect.EMPTY;

    private int contentHeight;
    private int offset;

    private boolean dragging;
    private double dragOrigin;

    private final int barGap;
    private final int trackInset;

    public ZVScroll() {
        this(1, 0);
    }

    public ZVScroll(int barGap, int trackInset) {
        this.barGap = Math.max(0, barGap);
        this.trackInset = Math.max(0, trackInset);
    }

    public void layout(Rect bounds, ToIntFunction<Rect> measure) {
        this.bounds = bounds;
        this.viewport = bounds;
        this.track = Rect.EMPTY;

        this.contentHeight = Math.max(0, measure.applyAsInt(this.viewport));

        int reserved = BAR_WIDTH + this.barGap;

        if (this.contentHeight > bounds.height() && bounds.width() > reserved && bounds.height() > 0) {
            int inset = Math.clamp((bounds.height() - 1) / 2, 0, this.trackInset);

            this.viewport = new Rect(bounds.x(), bounds.y(), bounds.width() - reserved, bounds.height());
            this.track = new Rect(bounds.right() - BAR_WIDTH, bounds.y() + inset, BAR_WIDTH, bounds.height() - inset * 2);

            this.contentHeight = Math.max(0, measure.applyAsInt(this.viewport));
        }

        setOffset(this.offset);

        if (!hasOverflow() || this.track.isEmpty()) this.dragging = false;
    }

    public Rect viewport() {
        return this.viewport;
    }

    public int offset() {
        return this.offset;
    }

    public int maxOffset() {
        return Math.max(0, this.contentHeight - this.viewport.height());
    }

    public boolean hasOverflow() {
        return maxOffset() > 0;
    }

    public void setOffset(int offset) {
        this.offset = Math.clamp(offset, 0, maxOffset());
    }

    public void scrollToTop() {
        setOffset(0);
    }

    private Rect thumb() {
        if (this.track.isEmpty() || !hasOverflow()) return Rect.EMPTY;

        int height = this.track.height();
        int minimum = Math.min(MIN_THUMB_HEIGHT, height);

        int thumbHeight = Math.clamp((int) ((long) height * this.viewport.height() / this.contentHeight), minimum, height);
        int travel = height - thumbHeight;

        int y = this.track.y() + (int) ((long) travel * this.offset / maxOffset());

        return new Rect(this.track.x(), y, this.track.width(), thumbHeight);
    }

    public void render(GuiGraphics graphics, Runnable content) {
        render(graphics, 0, content);
    }

    public void render(GuiGraphics graphics, int edgePadding, Runnable content) {
        if (!this.viewport.isEmpty()) {
            int padding = Math.max(0, edgePadding);

            int top = this.viewport.top() - (this.offset == 0 ? padding : 0);
            int bottom = this.viewport.bottom() + (this.offset == maxOffset() ? padding : 0);

            graphics.enableScissor(this.viewport.left(), top, this.viewport.right(), bottom);

            try {
                content.run();
            } finally {
                graphics.disableScissor();
            }
        }

        renderScrollbar(graphics);
    }

    private void renderScrollbar(GuiGraphics graphics) {
        Rect thumb = thumb();

        if (thumb.isEmpty()) return;

        if (thumb.top() > this.track.top())
            graphics.fill(this.track.left(), this.track.top(), this.track.right(), thumb.top(), TRACK_COLOR);

        graphics.fill(thumb.left(), thumb.top(), thumb.right(), thumb.bottom(), THUMB_COLOR);

        if (thumb.bottom() < this.track.bottom())
            graphics.fill(this.track.left(), thumb.bottom(), this.track.right(), this.track.bottom(), TRACK_COLOR);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
        if (!hasOverflow() || !this.bounds.contains(mouseX, mouseY)) return false;

        setOffset(this.offset - (int) Math.round(scrollY * STEP));

        return true;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !hasOverflow() || !this.track.contains(mouseX, mouseY)) return false;

        Rect thumb = thumb();

        this.dragging = true;

        if (thumb.contains(mouseX, mouseY)) {
            this.dragOrigin = mouseY - thumb.y();
        } else {
            this.dragOrigin = thumb.height() / 2.0;
            updateDrag(mouseY);
        }

        return true;
    }

    public boolean mouseDragged(double mouseY, int button) {
        if (button != 0 || !this.dragging) return false;

        updateDrag(mouseY);

        return true;
    }

    public boolean mouseReleased(int button) {
        if (button != 0 || !this.dragging) return false;

        this.dragging = false;

        return true;
    }

    private void updateDrag(double mouseY) {
        int travel = this.track.height() - thumb().height();

        if (travel <= 0) return;

        double progress = (mouseY - this.dragOrigin - this.track.y()) / travel;

        setOffset((int) Math.round(progress * maxOffset()));
    }

    public void updateAutoScroll(boolean active, double mouseX, double mouseY) {
        if (!active || !hasOverflow() || !this.viewport.contains(mouseX, mouseY)) {
            resetAutoScroll();
            return;
        }

        double zone = Math.min(AUTO_SCROLL_ZONE, this.viewport.height() / 2.0);

        double top = mouseY - this.viewport.top();
        double bottom = this.viewport.bottom() - mouseY;

        double direction = 0;

        if (top < zone) direction = -(1.0 - top / zone);
        else if (bottom < zone) direction = 1.0 - bottom / zone;

        if (direction == 0) {
            resetAutoScroll();
            return;
        }

        long now = System.nanoTime();

        double elapsed = this.autoScrollTime == 0 ? 0 : Math.min((now - this.autoScrollTime) / 1_000_000_000.0, 0.05);

        this.autoScrollTime = now;

        double speed = Math.copySign(direction * direction * AUTO_SCROLL_SPEED, direction);

        if (this.autoScrollRemainder * speed < 0) this.autoScrollRemainder = 0;

        this.autoScrollRemainder += speed * elapsed;

        int movement = (int) this.autoScrollRemainder;

        this.autoScrollRemainder -= movement;

        setOffset(this.offset + movement);

        if (this.offset == 0 && speed < 0 || this.offset == maxOffset() && speed > 0)
            this.autoScrollRemainder = 0;
    }

    public void resetAutoScroll() {
        this.autoScrollTime = 0;
        this.autoScrollRemainder = 0;
    }
}