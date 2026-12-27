package com.ziver.tab_layouts.ziverlib.client.gui;

import net.minecraft.client.gui.GuiGraphics;

@FunctionalInterface
public interface ZVIcon {
    void render(GuiGraphics graphics, Rect bounds, int color);
}