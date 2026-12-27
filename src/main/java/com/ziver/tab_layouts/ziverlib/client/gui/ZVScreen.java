package com.ziver.tab_layouts.ziverlib.client.gui;

import com.ziver.tab_layouts.ziverlib.client.gui.style.ColorPalette;
import com.ziver.tab_layouts.ziverlib.client.gui.style.StateColors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public abstract class ZVScreen extends Screen {
    private static final StateColors ROOT_COLORS = new StateColors(0xFF14171C, 0xFF59616D);

    @Nullable
    protected final Screen parent;

    private final List<LayoutFrame> frames = new ArrayList<>();

    @Nullable
    private ZVOverlay overlay;

    @Nullable
    private GuiEventListener previousFocus;

    @Nullable
    private ZVElement capturedElement;

    private boolean suppressLeftRelease;

    private int capturedButton = -1;

    protected ZVScreen(Component title, @Nullable Screen parent) {
        super(title);
        this.parent = parent;
    }

    @Override
    protected void init() {
        cancelPointerCapture();

        super.init();

        this.frames.clear();

        addRenderableOnly(this::renderLayout);

        layout(viewport());

        if (this.overlay != null) {
            this.previousFocus = null;

            attachOverlay();
        }
    }

    protected abstract void layout(Rect viewport);

    protected final Rect viewport() {
        return new Rect(0, 0, this.width, this.height);
    }

    @Override
    public void onClose() {
        if (hasOverlay()) {
            closeOverlay();
            return;
        }

        if (this.minecraft != null) this.minecraft.setScreen(this.parent);
    }

    @Override
    public final void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean overlayOpen = hasOverlay();

        renderContent(graphics, overlayOpen ? -1 : mouseX, overlayOpen ? -1 : mouseY, partialTick);

        if (this.overlay != null) {
            graphics.flush();

            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 200);

            try {
                this.overlay.render(graphics, mouseX, mouseY, partialTick);
            } finally {
                graphics.flush();
                graphics.pose().popPose();
            }
        }
    }

    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public final boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.overlay == null) {
            if (button == 0) this.suppressLeftRelease = false;

            return onMouseClicked(mouseX, mouseY, button);
        }

        if (button == 0) this.suppressLeftRelease = true;

        if (this.overlay.bounds().contains(mouseX, mouseY)) {
            this.overlay.mouseClicked(mouseX, mouseY, button);
        } else if (this.overlay.closesOnOutsideClick()) {
            closeOverlay();
        }

        return true;
    }

    @Override
    public final boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean suppressed = button == 0 && this.suppressLeftRelease;

        if (button == 0) this.suppressLeftRelease = false;

        if (this.overlay != null) {
            this.overlay.mouseReleased(mouseX, mouseY, button);

            return true;
        }

        return suppressed || onMouseReleased(mouseX, mouseY, button);
    }

    @Override
    public final boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.overlay != null) {
            this.overlay.mouseDragged(mouseX, mouseY, button, dragX, dragY);

            return true;
        }

        if (button == 0 && this.suppressLeftRelease) return true;

        return onMouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public final boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.overlay != null) {
            this.overlay.mouseScrolled(mouseX, mouseY, scrollX, scrollY);

            return true;
        }

        return onMouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public final void mouseMoved(double mouseX, double mouseY) {
        if (this.overlay != null) this.overlay.mouseMoved(mouseX, mouseY);
        else onMouseMoved(mouseX, mouseY);
    }

    @Override
    public final boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.overlay == null) return onKeyPressed(keyCode, scanCode, modifiers);

        if (this.overlay.keyPressed(keyCode, scanCode, modifiers)) return true;

        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (this.overlay.closesOnEscape()) closeOverlay();

            return true;
        }

        this.overlay.navigateFocus(keyCode, modifiers);

        return true;
    }

    @Override
    public final boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (this.overlay == null) return onKeyReleased(keyCode, scanCode, modifiers);

        this.overlay.keyReleased(keyCode, scanCode, modifiers);

        return true;
    }

    @Override
    public final boolean charTyped(char codePoint, int modifiers) {
        if (this.overlay == null) return onCharTyped(codePoint, modifiers);

        this.overlay.charTyped(codePoint, modifiers);

        return true;
    }

    protected boolean onMouseClicked(double mouseX, double mouseY, int button) {
        if (this.capturedElement != null) return true;

        GuiEventListener target = null;
        List<? extends GuiEventListener> children = super.children();

        for (int i = children.size() - 1; i >= 0; i--) {
            GuiEventListener child = children.get(i);

            boolean inside = child instanceof ZVElement element ? element.hitTest(mouseX, mouseY) : child.isMouseOver(mouseX, mouseY);

            if (inside) {
                target = child;
                break;
            }
        }

        if (!(target instanceof ZVElement element))
            return super.mouseClicked(mouseX, mouseY, button);

        if (!element.mouseClicked(mouseX, mouseY, button)) return false;
        if (!super.children().contains(element) || hasOverlay()) return true;

        this.capturedElement = element;
        this.capturedButton = button;

        setFocused(element);
        setDragging(button == 0);

        return true;
    }

    protected boolean onMouseReleased(double mouseX, double mouseY, int button) {
        if (this.capturedElement == null || this.capturedButton != button)
            return super.mouseReleased(mouseX, mouseY, button);

        ZVElement captured = this.capturedElement;

        this.capturedElement = null;
        this.capturedButton = -1;

        setDragging(false);

        boolean target = captured.isMouseOver(mouseX, mouseY);

        List<? extends GuiEventListener> children = super.children();

        for (int i = children.size() - 1; target && i >= 0; i--) {
            GuiEventListener child = children.get(i);

            if (child == captured) break;

            if (child instanceof ZVElement element ? element.hitTest(mouseX, mouseY) : child.isMouseOver(mouseX, mouseY))
                target = false;
        }

        captured.releaseRouted(mouseX, mouseY, button, target);

        return true;
    }

    protected boolean onMouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.capturedElement != null && this.capturedButton == button) {
            this.capturedElement.mouseDragged(mouseX, mouseY, button, dragX, dragY);

            return true;
        }

        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    protected boolean onMouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    protected void onMouseMoved(double mouseX, double mouseY) {
        super.mouseMoved(mouseX, mouseY);
    }

    protected boolean onKeyPressed(int keyCode, int scanCode, int modifiers) {
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    protected boolean onKeyReleased(int keyCode, int scanCode, int modifiers) {
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    protected boolean onCharTyped(char codePoint, int modifiers) {
        return super.charTyped(codePoint, modifiers);
    }


    protected final void openOverlay(ZVOverlay overlay) {
        cancelPointerCapture();

        if (this.overlay != null) closeOverlay();

        this.previousFocus = getFocused();

        clearFocus();
        setFocused(null);
        setDragging(false);

        this.overlay = overlay;

        attachOverlay();
    }

    protected final void closeOverlay() {
        if (this.overlay == null) return;

        ZVOverlay closed = this.overlay;

        closed.cancelPointerCapture();

        clearFocus();
        setFocused(null);
        setDragging(false);

        closed.setDragging(false);
        closed.setFocused(null);

        removeWidget(closed);

        this.overlay = null;

        if (this.previousFocus != null && super.children().contains(this.previousFocus)) setFocused(this.previousFocus);

        this.previousFocus = null;
    }

    private void attachOverlay() {
        if (this.overlay == null) return;

        this.overlay.resize(viewport());

        addWidget(this.overlay);
        setFocused(this.overlay);

        this.overlay.navigateFocus(GLFW.GLFW_KEY_TAB, 0);
    }

    protected final boolean hasOverlay() {
        return this.overlay != null;
    }

    @NotNull
    @Override
    public List<? extends GuiEventListener> children() {
        return this.overlay == null ? super.children() : List.of(this.overlay);
    }

    private void cancelPointerCapture() {
        if (this.capturedElement != null) this.capturedElement.cancelPointerCapture();

        this.capturedElement = null;
        this.capturedButton = -1;

        setDragging(false);
    }
    @Override
    public void removed() {
        cancelPointerCapture();

        if (this.overlay != null) this.overlay.cancelPointerCapture();

        super.removed();
    }


    protected final Rect frame(String name, Rect bounds) {
        this.frames.add(new LayoutFrame(name, bounds));

        return bounds;
    }

    protected final Rect frame(String name, int x, int y, int width, int height) {
        return frame(name, new Rect(x, y, width, height));
    }

    protected void renderLayout(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        for (LayoutFrame frame : this.frames) {
            Rect bounds = frame.bounds();

            if (bounds.isEmpty()) continue;

            StateColors colors = frame.name().equals("root") ? ROOT_COLORS : ColorPalette.NEUTRAL.normal();

            ZVDraw.drawPlate(graphics, bounds, colors);
        }
    }

    private record LayoutFrame(String name, Rect bounds) {}
}