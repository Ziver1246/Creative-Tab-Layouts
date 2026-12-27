package com.ziver.tab_layouts.ziverlib.client.gui;

import java.util.NavigableSet;

public final class ZVReorder {
    private ZVReorder() {}

    public static boolean changesOrder(int source, int boundary) {
        return source >= 0 && boundary >= 0 && boundary != source && boundary != source + 1;
    }

    public static boolean changesOrder(NavigableSet<Integer> selection, int boundary) {
        if (selection.isEmpty() || boundary < 0) return false;

        int first = selection.first();
        int last = selection.last();

        boolean contiguous = last - first + 1 == selection.size();

        return !contiguous || boundary < first || boundary > last + 1;
    }
}