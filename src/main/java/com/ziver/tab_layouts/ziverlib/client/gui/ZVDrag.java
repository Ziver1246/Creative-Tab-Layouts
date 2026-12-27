package com.ziver.tab_layouts.ziverlib.client.gui;

public final class ZVDrag {
    private final double threshold;

    private State state = State.IDLE;

    private double startX;
    private double startY;
    private double mouseX;
    private double mouseY;

    public ZVDrag(double threshold) {
        this.threshold = Math.max(0, threshold);
    }

    public void begin(double mouseX, double mouseY) {
        this.startX = this.mouseX = mouseX;
        this.startY = this.mouseY = mouseY;

        this.state = State.PRESSED;
    }

    public void update(double mouseX, double mouseY) {
        if (!isHolding()) return;

        this.mouseX = mouseX;
        this.mouseY = mouseY;

        if (this.state == State.PRESSED && Math.hypot(deltaX(), deltaY()) >= this.threshold)
            this.state = State.DRAGGING;
    }

    public void cancel() {
        this.state = State.IDLE;
    }

    public boolean isHolding() {
        return this.state != State.IDLE;
    }

    public boolean isDragging() {
        return this.state == State.DRAGGING;
    }

    public double deltaX() {
        return this.mouseX - this.startX;
    }

    public double deltaY() {
        return this.mouseY - this.startY;
    }

    public enum State {
        IDLE,
        PRESSED,
        DRAGGING
    }
}