package com.ziver.tab_layouts.ziverlib.client.gui;

import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

public abstract class ZVElement implements Renderable, GuiEventListener, NarratableEntry {
    private final WidgetTooltipHolder tooltip = new WidgetTooltipHolder();

    protected Rect bounds;
    protected boolean visible = true;
    protected boolean active = true;

    private boolean hovered;
    private boolean focused;

    private boolean hoveredWithin;
    private boolean releaseTarget = true;

    protected ZVElement(Rect bounds) {
        this.bounds = bounds;
    }

    @Override
    public final void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderRouted(graphics, mouseX, mouseY, partialTick, true);
    }

    final void renderRouted(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, boolean pointerAllowed) {
        this.hoveredWithin = pointerAllowed && hitTest(mouseX, mouseY) && graphics.containsPointInScissor(mouseX, mouseY);
        this.hovered = this.hoveredWithin && isHoverTarget(mouseX, mouseY);

        if (this.visible && !this.bounds.isEmpty())
            renderElement(graphics, mouseX, mouseY, partialTick);

        this.tooltip.refreshTooltipForNextRenderPass(isHovered(), this.visible && isFocused(), getRectangle());
    }

    protected abstract void renderElement(GuiGraphics graphics, int mouseX, int mouseY, float partialTick);

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return isActive() && hitTest(mouseX, mouseY);
    }

    protected boolean hitTest(double mouseX, double mouseY) {
        return this.visible && this.bounds.contains(mouseX, mouseY);
    }

    protected boolean isHoverTarget(double mouseX, double mouseY) {
        return true;
    }

    public boolean isHoveredWithin() {
        return this.hoveredWithin;
    }

    final boolean releaseRouted(double mouseX, double mouseY, int button, boolean target) {
        boolean previous = this.releaseTarget;
        this.releaseTarget = target;

        try {
            return mouseReleased(mouseX, mouseY, button);
        } finally {
            this.releaseTarget = previous;
        }
    }

    protected final boolean isReleaseTarget() {
        return this.releaseTarget;
    }

    public void cancelPointerCapture() {}

    @Nullable
    @Override
    public ComponentPath nextFocusPath(@NotNull FocusNavigationEvent event) {
        return canFocus() && !isFocused() ? ComponentPath.leaf(this) : null;
    }

    protected boolean canFocus() {
        return isActive() && !this.bounds.isEmpty();
    }

    @NotNull
    @Override
    public ScreenRectangle getRectangle() {
        return new ScreenRectangle(this.bounds.x(), this.bounds.y(), this.bounds.width(), this.bounds.height());
    }

    @NotNull
    @Override
    public NarrationPriority narrationPriority() {
        if (!isActive()) return NarrationPriority.NONE;
        if (isFocused()) return NarrationPriority.FOCUSED;
        if (isHovered()) return NarrationPriority.HOVERED;

        return NarrationPriority.NONE;
    }

    @Override
    public void updateNarration(@NotNull NarrationElementOutput output) {
        Tooltip tooltip = this.tooltip.get();

        if (tooltip != null) tooltip.updateNarration(output);
    }

    public ZVElement tooltip(Component message) {
        setTooltip(Tooltip.create(message));

        return this;
    }

    public ZVElement tooltip(String key, Object... args) {
        return tooltip(Component.translatable(key, args));
    }

    public ZVElement clearTooltip() {
        setTooltip(null);

        return this;
    }

    public void setTooltip(@Nullable Tooltip tooltip) {
        this.tooltip.set(tooltip);
    }

    @Nullable
    public Tooltip getTooltip() {
        return this.tooltip.get();
    }

    public void setTooltipDelay(Duration delay) {
        this.tooltip.setDelay(delay);
    }

    @Override
    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    @Override
    public boolean isFocused() {
        return this.focused;
    }

    @Override
    public boolean isActive() {
        return this.active && this.visible;
    }

    public boolean isHovered() {
        return this.hovered;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public Rect bounds() {
        return this.bounds;
    }

    public void setBounds(Rect bounds) {
        this.bounds = bounds;
    }

    public void setActive(boolean active) {
        this.active = active;

        if (!active) {
            cancelPointerCapture();
            setFocused(false);
        }
    }

    public void setVisible(boolean visible) {
        this.visible = visible;

        if (!visible) {
            cancelPointerCapture();
            setFocused(false);

            this.hovered = false;
            this.hoveredWithin = false;
        }
    }
}