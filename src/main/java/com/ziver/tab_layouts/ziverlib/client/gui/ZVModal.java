package com.ziver.tab_layouts.ziverlib.client.gui;

import com.ziver.tab_layouts.ziverlib.client.gui.style.ColorPalette;
import net.minecraft.client.gui.GuiGraphics;

public abstract class ZVModal extends ZVOverlay {
    private static final int BACKDROP_COLOR = 0x99000000;

    @Override
    protected void renderElement(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(this.viewport.left(), this.viewport.top(), this.viewport.right(), this.viewport.bottom(), BACKDROP_COLOR);

        renderPanel(graphics);
        renderModalContent(graphics, mouseX, mouseY, partialTick);

        super.renderElement(graphics, mouseX, mouseY, partialTick);
    }

    protected void renderPanel(GuiGraphics graphics) {
        ZVDraw.drawPlate(graphics, this.bounds, ColorPalette.NEUTRAL.normal());
    }

    protected void renderModalContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public boolean closesOnOutsideClick() {
        return false;
    }
}