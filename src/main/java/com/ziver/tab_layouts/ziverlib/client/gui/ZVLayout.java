package com.ziver.tab_layouts.ziverlib.client.gui;

import java.util.ArrayList;
import java.util.List;

public final class ZVLayout {
    private ZVLayout() {}

    public static List<Rect> row(Rect bounds, int padding, int gap, Size... sizes) {
        return distribute(bounds.inset(padding), gap, true, sizes);
    }

    public static List<Rect> column(Rect bounds, int padding, int gap, Size... sizes) {
        return distribute(bounds.inset(padding), gap, false, sizes);
    }

    private static List<Rect> distribute(Rect bounds, int gap, boolean horizontal, Size... sizes) {
        int count = sizes.length;
        if (count == 0) return List.of();

        int available = horizontal ? bounds.width() : bounds.height();

        gap = count > 1 ? Math.clamp(gap, 0, available / (count - 1)) : 0;
        available -= gap * (count - 1);

        int[] lengths = resolveSizes(available, sizes);
        int position = horizontal ? bounds.x() : bounds.y();

        List<Rect> result = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            int length = lengths[i];

            Rect rect = horizontal
                    ? new Rect(position, bounds.y(), length, bounds.height())
                    : new Rect(bounds.x(), position, bounds.width(), length);

            result.add(rect);
            position += length + gap;
        }

        return List.copyOf(result);
    }

    private static int[] resolveSizes(int available, Size[] sizes) {
        int count = sizes.length;

        int[] lengths = new int[count];
        int[] minimums = new int[count];
        int[] maximums = new int[count];

        long remaining = available;

        for (int i = 0; i < count; i++) {
            Size size = sizes[i];

            lengths[i] = size.preferred();
            minimums[i] = size.min();
            maximums[i] = size.max();

            remaining -= lengths[i];
        }

        if (remaining > 0) {
            adjust(lengths, maximums, remaining, true);
        } else if (remaining < 0) {
            long unresolved = adjust(lengths, minimums, -remaining, false);

            if (unresolved > 0)
                adjust(lengths, new int[count], unresolved, false);
        }

        return lengths;
    }

    private static long adjust(int[] lengths, int[] limits, long remaining, boolean grow) {
        while (remaining > 0) {
            int eligible = 0;

            for (int i = 0; i < lengths.length; i++) {
                if (grow ? lengths[i] < limits[i] : lengths[i] > limits[i]) eligible++;
            }

            if (eligible == 0) break;

            long share = Math.max(1, remaining / eligible);

            for (int i = 0; i < lengths.length && remaining > 0; i++) {
                int capacity = grow ? limits[i] - lengths[i] : lengths[i] - limits[i];
                if (capacity <= 0) continue;

                int amount = (int) Math.min(Math.min(share, capacity), remaining);

                lengths[i] += grow ? amount : -amount;
                remaining -= amount;
            }
        }

        return remaining;
    }

    public record Size(int min, int preferred, int max) {
        public Size {
            if (min < 0 || preferred < min || max < preferred)
                throw new IllegalArgumentException("Invalid size constraints");
        }

        public static Size fixed(int size) {
            return new Size(size, size, size);
        }

        public static Size preferred(int min, int preferred) {
            return new Size(min, preferred, preferred);
        }

        public static Size flex(int min) {
            return new Size(min, min, Integer.MAX_VALUE);
        }

        public static Size flex() {
            return flex(0);
        }
    }
}