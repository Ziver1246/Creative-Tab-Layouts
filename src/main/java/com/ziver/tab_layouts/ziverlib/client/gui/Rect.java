package com.ziver.tab_layouts.ziverlib.client.gui;

public record Rect(int x, int y, int width, int height) {
    public static final Rect EMPTY = new Rect(0, 0, 0, 0);

    public Rect {
        width = Math.max(0, width);
        height = Math.max(0, height);
    }

    public int left() {
        return x;
    }

    public int top() {
        return y;
    }

    public int right() {
        return x + width;
    }

    public int bottom() {
        return y + height;
    }

    public int centerX() {
        return x + width / 2;
    }

    public int centerY() {
        return y + height / 2;
    }

    public boolean isEmpty() {
        return width == 0 || height == 0;
    }

    public boolean contains(double mouseX, double mouseY) {
        return !isEmpty() && mouseX >= left() && mouseX < right() && mouseY >= top() && mouseY < bottom();
    }

    public boolean intersects(Rect other) {
        return !isEmpty() && !other.isEmpty() && left() < other.right() && right() > other.left() && top() < other.bottom() && bottom() > other.top();
    }

    public Rect offset(int dx, int dy) {
        return isEmpty() || (dx == 0 && dy == 0) ? this : new Rect(x + dx, y + dy, width, height);
    }

    public Rect offsetX(int offset) {
        return offset(offset, 0);
    }

    public Rect offsetY(int offset) {
        return offset(0, offset);
    }

    public Rect inset(int amount) {
        return inset(amount, amount);
    }

    public Rect inset(int horizontal, int vertical) {
        int dx = Math.clamp(horizontal, 0, width / 2);
        int dy = Math.clamp(vertical, 0, height / 2);

        return new Rect(x + dx, y + dy, width - dx * 2, height - dy * 2);
    }
}