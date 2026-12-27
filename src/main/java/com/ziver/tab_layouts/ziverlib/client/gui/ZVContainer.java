package com.ziver.tab_layouts.ziverlib.client.gui;

import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenDirection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ZVContainer extends ZVElement implements ContainerEventHandler {
    private final List<GuiEventListener> children = new ArrayList<>();

    @Nullable
    private GuiEventListener focusedChild;

    @Nullable
    private GuiEventListener capturedChild;

    private boolean dragging;
    private int capturedButton = -1;
    private int borderWidth;
    private int padding;

    public ZVContainer(Rect bounds) {
        super(bounds);
    }

    @Nullable
    protected GuiEventListener findChildAt(double mouseX, double mouseY) {
        if (!isMouseOver(mouseX, mouseY)) return null;

        for (int i = this.children.size() - 1; i >= 0; i--) {
            GuiEventListener child = this.children.get(i);

            if (child instanceof ZVElement element) {
                if (element.hitTest(mouseX, mouseY)) return child;
            } else {
                if (child.isMouseOver(mouseX, mouseY)) return child;
            }
        }

        return null;
    }

    @Override
    protected boolean isHoverTarget(double mouseX, double mouseY) {
        return findChildAt(mouseX, mouseY) == null;
    }

    @Override
    protected void renderElement(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        GuiEventListener target = isHoveredWithin() ? findChildAt(mouseX, mouseY) : null;

        for (GuiEventListener child : this.children) {
            boolean hovered = child == target;
            boolean captured = child == this.capturedChild;

            if (child instanceof ZVElement element) {
                element.renderRouted(graphics, hovered || captured ? mouseX : -1, hovered || captured ? mouseY : -1, partialTick, hovered);
            } else if (child instanceof Renderable renderable) {
                renderable.render(graphics, hovered ? mouseX : -1, hovered ? mouseY : -1, partialTick);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isMouseOver(mouseX, mouseY)) return false;
        if (this.capturedButton >= 0) return true;

        GuiEventListener child = findChildAt(mouseX, mouseY);

        if (child != null) {
            if (!child.mouseClicked(mouseX, mouseY, button)) return false;
            if (!this.children.contains(child)) return true;

            setFocused(child);
        } else {
            if (!onPointerPressed(mouseX, mouseY, button)) return false;

            setFocused(null);
        }

        this.capturedChild = child;
        this.capturedButton = button;

        setDragging(button == 0);

        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button != this.capturedButton || this.capturedButton < 0) return false;

        GuiEventListener child = this.capturedChild;

        this.capturedChild = null;
        this.capturedButton = -1;

        setDragging(false);

        if (child instanceof ZVElement element) {
            boolean target = isReleaseTarget() && findChildAt(mouseX, mouseY) == child;

            element.releaseRouted(mouseX, mouseY, button, target);
        } else if (child != null) {
            child.mouseReleased(mouseX, mouseY, button);
        } else {
            onPointerReleased(mouseX, mouseY, button);
        }

        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button != this.capturedButton || this.capturedButton < 0) return false;

        if (this.capturedChild != null)
            this.capturedChild.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        else
            onPointerDragged(mouseX, mouseY, button, dragX, dragY);

        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!isMouseOver(mouseX, mouseY)) return false;

        GuiEventListener child = findChildAt(mouseX, mouseY);

        if (child != null && child.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) return true;

        return onPointerScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    protected boolean onPointerPressed(double mouseX, double mouseY, int button) {
        return false;
    }

    protected void onPointerReleased(double mouseX, double mouseY, int button) {
    }

    protected void onPointerDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
    }

    protected boolean onPointerScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return false;
    }

    protected void onPointerCancelled() {}

    @Override
    public void cancelPointerCapture() {
        if (this.capturedButton < 0) return;

        GuiEventListener child = this.capturedChild;

        this.capturedChild = null;
        this.capturedButton = -1;

        setDragging(false);

        if (child instanceof ZVElement element) {
            element.cancelPointerCapture();
        } else if (child == null) {
            onPointerCancelled();
        }
    }

    @Nullable
    @Override
    public ComponentPath nextFocusPath(@NotNull FocusNavigationEvent event) {
        return canFocus() ? ContainerEventHandler.super.nextFocusPath(event) : null;
    }

    @Nullable
    @Override
    public ComponentPath getCurrentFocusPath() {
        if (this.focusedChild != null) {
            ComponentPath path = this.focusedChild.getCurrentFocusPath();

            if (path != null) return ComponentPath.path(this, path);
        }

        return isFocused() ? ComponentPath.leaf(this) : null;
    }

    public boolean navigateFocus(int keyCode, int modifiers) {
        FocusNavigationEvent event = switch (keyCode) {
            case GLFW.GLFW_KEY_TAB -> new FocusNavigationEvent.TabNavigation((modifiers & GLFW.GLFW_MOD_SHIFT) == 0);
            case GLFW.GLFW_KEY_UP -> new FocusNavigationEvent.ArrowNavigation(ScreenDirection.UP);
            case GLFW.GLFW_KEY_DOWN -> new FocusNavigationEvent.ArrowNavigation(ScreenDirection.DOWN);
            case GLFW.GLFW_KEY_LEFT -> new FocusNavigationEvent.ArrowNavigation(ScreenDirection.LEFT);
            case GLFW.GLFW_KEY_RIGHT -> new FocusNavigationEvent.ArrowNavigation(ScreenDirection.RIGHT);
            default -> null;
        };

        if (event == null || !canFocus()) return false;

        ComponentPath path = nextFocusPath(event);

        if (path == null && event instanceof FocusNavigationEvent.TabNavigation) {
            setFocused((GuiEventListener) null);

            path = nextFocusPath(event);
        }

        if (path != null) {
            ComponentPath current = getCurrentFocusPath();

            if (current != null) current.applyFocus(false);

            path.applyFocus(true);
            setFocused(true);
        }

        return true;
    }

    @NotNull
    @Override
    public NarrationPriority narrationPriority() {
        NarratableEntry entry = narratableChild();

        return entry == null ? NarrationPriority.NONE : entry.narrationPriority();
    }

    @Override
    public void updateNarration(@NotNull NarrationElementOutput output) {
        NarratableEntry entry = narratableChild();

        if (entry != null) entry.updateNarration(output.nest());
    }

    @Nullable
    private NarratableEntry narratableChild() {
        if (!isActive()) return null;

        NarratableEntry selected = null;
        NarrationPriority priority = NarrationPriority.NONE;

        for (GuiEventListener child : this.children) {
            if (!(child instanceof NarratableEntry entry) || !entry.isActive()) continue;

            NarrationPriority current = entry.narrationPriority();
            if (current.compareTo(priority) <= 0) continue;

            selected = entry;
            priority = current;
        }

        return selected;
    }

    @NotNull
    @Override
    public List<? extends GuiEventListener> children() {
        return this.children;
    }

    public <T extends GuiEventListener> T add(T child) {
        this.children.add(child);

        return child;
    }

    public void remove(GuiEventListener child) {
        if (this.capturedChild == child) cancelPointerCapture();
        if (this.focusedChild == child) setFocused(null);

        this.children.remove(child);
    }

    public void clear() {
        cancelPointerCapture();
        setFocused(null);
        setDragging(false);

        this.children.clear();
    }

    public void setBorderWidth(int borderWidth) {
        this.borderWidth = Math.max(0, borderWidth);
    }

    public void setPadding(int padding) {
        this.padding = Math.max(0, padding);
    }

    public int borderWidth() {
        return this.borderWidth;
    }

    public int padding() {
        return this.padding;
    }

    public int contentInset() {
        return this.borderWidth + this.padding;
    }

    public Rect contentBounds() {
        return this.bounds.inset(contentInset());
    }

    @Nullable
    @Override
    public GuiEventListener getFocused() {
        return this.focusedChild;
    }

    @Override
    public void setFocused(@Nullable GuiEventListener listener) {
        if (this.focusedChild != listener) {
            if (this.focusedChild != null) this.focusedChild.setFocused(false);

            this.focusedChild = listener;
        }

        if (listener != null) {
            super.setFocused(true);
            listener.setFocused(true);
        }
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);

        if (!focused) setFocused(null);
    }

    @Override
    public boolean isDragging() {
        return this.dragging;
    }

    @Override
    public void setDragging(boolean dragging) {
        this.dragging = dragging;
    }
}