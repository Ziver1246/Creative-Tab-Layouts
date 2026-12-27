package com.ziver.tab_layouts.ziverlib.client.gui;

import com.ziver.tab_layouts.ziverlib.client.gui.style.ColorPalette;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ZVTextField extends EditBox {
    private final Font font;

    private Rect bounds = Rect.EMPTY;
    private Rect iconArea = Rect.EMPTY;

    private int padding = 4;

    @Nullable
    private ZVIcon icon;

    public ZVTextField(Font font, Rect bounds, Component message) {
        super(font, 0, 0, 0, 0, message);

        this.font = font;

        setBordered(false);
        setBounds(bounds);
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.bounds.isEmpty()) return;

        this.isHovered = this.bounds.contains(mouseX, mouseY) && graphics.containsPointInScissor(mouseX, mouseY);

        int border = !isActive() ? ColorPalette.NEUTRAL.disabled().border() : isFocused() ? ColorPalette.NEUTRAL.hovered().border() : 0xFF454545;

        ZVDraw.drawRectangle(graphics, this.bounds, 0xFF101010, border);

        if (this.icon != null && !this.iconArea.isEmpty()) this.icon.render(graphics, this.iconArea, isActive() ? 0xFFAAAAAA : 0xFF666666);

        if (getWidth() <= 0 || getHeight() <= 0) return;

        Rect clip = this.bounds.inset(1);

        graphics.enableScissor(getX(), clip.top(), clip.right(), clip.bottom());

        try {
            super.renderWidget(graphics, mouseX, mouseY, partialTick);
        } finally {
            graphics.disableScissor();
        }
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return isActive() && this.bounds.contains(mouseX, mouseY);
    }

    @Override
    protected boolean clicked(double mouseX, double mouseY) {
        return isMouseOver(mouseX, mouseY);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        super.onClick(Math.clamp(mouseX, getX(), getX() + getWidth()), mouseY);
    }

    @NotNull
    @Override
    public ScreenRectangle getRectangle() {
        return new ScreenRectangle(this.bounds.x(), this.bounds.y(), this.bounds.width(), this.bounds.height());
    }

    public void setBounds(Rect bounds) {
        this.bounds = bounds;
        this.iconArea = Rect.EMPTY;

        Rect content = bounds.inset(this.padding, 1);

        int x = content.x();

        if (this.icon != null && content.width() >= 18) {
            this.iconArea = new Rect(x, content.y(), 14, content.height());
            x += this.iconArea.width() + 2;
        }

        int height = Math.min(this.font.lineHeight, content.height());
        int y = bounds.centerY() - height / 2;

        super.setPosition(x, y);
        super.setSize(Math.max(0, content.right() - x), height);
    }

    public Rect bounds() {
        return this.bounds;
    }

    public ZVTextField icon(@Nullable ZVIcon icon) {
        this.icon = icon;
        setBounds(this.bounds);

        return this;
    }

    public void setPadding(int padding) {
        this.padding = Math.max(0, padding);
        setBounds(this.bounds);
    }
}