package com.ziver.tab_layouts.ziverlib.client.gui;

import com.ziver.tab_layouts.ziverlib.client.gui.style.InteractionState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public abstract class ZVList<T> extends ZVContainer {
    private final ZVScroll scroll;
    private final ZVDrag drag;

    private final int rowHeight;
    private final int gap;

    private final List<Row> rows = new ArrayList<>();

    private int focusedIndex = -1;
    private int pressedIndex = -1;
    private boolean pointerFocus;

    protected ZVList(int rowHeight, int gap, int dragThreshold, ZVScroll scroll) {
        super(Rect.EMPTY);

        this.rowHeight = Math.max(1, rowHeight);
        this.gap = Math.max(0, gap);
        this.drag = new ZVDrag(dragThreshold);
        this.scroll = scroll;
    }

    public void setEntries(List<T> entries, boolean resetScroll) {
        boolean restoreFocus = isFocused();

        clear();

        this.rows.clear();

        for (T entry : entries) {
            Row row = createRow(entry);
            row.index = this.rows.size();

            this.rows.add(add(row));
        }

        this.focusedIndex = this.rows.isEmpty() ? -1 : Math.clamp(this.focusedIndex, 0, this.rows.size() - 1);

        setActive(!this.rows.isEmpty());

        if (resetScroll) this.scroll.scrollToTop();

        layoutRows();

        if (restoreFocus && !this.rows.isEmpty()) focusRow(this.focusedIndex);
    }

    @Override
    public void setBounds(Rect bounds) {
        super.setBounds(bounds);

        layoutRows();
    }

    protected void layoutRows() {
        int height = Math.max(0, this.rows.size() * (this.rowHeight + this.gap) - this.gap);

        this.scroll.layout(contentBounds(), area -> height);

        refreshRows();
    }

    public final void refreshRows() {
        for (int i = 0; i < this.rows.size(); i++)
            this.rows.get(i).setBounds(rowBounds(i));
    }

    protected final void centerRow(int index) {
        if (this.rows.isEmpty()) return;

        index = Math.clamp(index, 0, this.rows.size() - 1);

        int center = index * (this.rowHeight + this.gap) + this.rowHeight / 2;

        this.scroll.setOffset(center - this.scroll.viewport().height() / 2);

        refreshRows();
    }

    @Nullable
    protected final T entryAt(double mouseX, double mouseY) {
        int index = rowAt(mouseX, mouseY);

        return index < 0 ? null : this.rows.get(index).entry();
    }

    @Override
    protected void renderElement(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.scroll.updateAutoScroll(this.drag.isDragging(), mouseX, mouseY);

        refreshRows();

        this.scroll.render(graphics, () -> {
            GuiEventListener target = isHoveredWithin() && !this.drag.isDragging() ? findChildAt(mouseX, mouseY) : null;

            for (Row row : this.rows) {
                if (!row.bounds().intersects(this.scroll.viewport())) continue;

                boolean hovered = row == target;

                row.renderRouted(graphics, hovered ? mouseX : -1, hovered ? mouseY : -1, partialTick, hovered);

                if (row.isFocused() && row.getFocused() == null && Minecraft.getInstance().getLastInputType().isKeyboard())
                    ZVDraw.drawFocus(graphics, row.bounds());
            }

            renderInsertion(graphics, mouseX, mouseY);
        });

        if (this.drag.isDragging() && this.pressedIndex >= 0 && this.pressedIndex < this.rows.size())
            renderDragPreview(graphics, this.rows.get(this.pressedIndex).entry, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.pointerFocus = true;

        try {
            return super.mouseClicked(mouseX, mouseY, button);
        } finally {
            this.pointerFocus = false;
        }
    }

    @Override
    protected boolean onPointerPressed(double mouseX, double mouseY, int button) {
        if (button != 0) return false;

        this.scroll.mouseClicked(mouseX, mouseY, button);

        return true;
    }

    @Override
    protected void onPointerReleased(double mouseX, double mouseY, int button) {
        this.scroll.mouseReleased(button);
    }

    @Override
    protected void onPointerDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.scroll.mouseDragged(mouseY, button)) refreshRows();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!isActive() || !this.scroll.mouseScrolled(mouseX, mouseY, scrollY)) return false;

        refreshRows();

        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!isActive() || !isFocused()) return false;

        if (this.pressedIndex >= 0) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) cancelPointerCapture();

            return true;
        }

        if (super.keyPressed(keyCode, scanCode, modifiers)) return true;

        switch (keyCode) {
            case GLFW.GLFW_KEY_HOME -> focusRow(0);
            case GLFW.GLFW_KEY_END -> focusRow(this.rows.size() - 1);

            default -> {
                return false;
            }
        }

        return true;
    }

    @Nullable
    @Override
    protected GuiEventListener findChildAt(double mouseX, double mouseY) {
        int index = rowAt(mouseX, mouseY);

        return index < 0 ? null : this.rows.get(index);
    }

    @Override
    public void setFocused(@Nullable GuiEventListener listener) {
        super.setFocused(listener);

        int index = this.rows.indexOf(listener);

        if (index < 0) return;

        this.focusedIndex = index;

        if (!this.pointerFocus) onRowFocused(index);
    }

    @NotNull
    @Override
    public NarrationPriority narrationPriority() {
        if (!isActive()) return NarrationPriority.NONE;
        if (isFocused()) return NarrationPriority.FOCUSED;
        if (isHoveredWithin()) return NarrationPriority.HOVERED;

        return NarrationPriority.NONE;
    }

    @Override
    public void updateNarration(@NotNull NarrationElementOutput output) {
        if (this.focusedIndex >= 0 && this.focusedIndex < this.rows.size())
            output.add(NarratedElementType.TITLE, rowLabel(this.rows.get(this.focusedIndex).entry));
    }

    @Override
    public void cancelPointerCapture() {
        super.cancelPointerCapture();

        resetRowPress();

        this.scroll.mouseReleased(0);
    }

    private void renderInsertion(GuiGraphics graphics, int mouseX, int mouseY) {
        if (!this.drag.isDragging()) return;

        int index = dropIndex(mouseX, mouseY);

        if (!ZVReorder.changesOrder(this.pressedIndex, index)) return;

        Rect viewport = this.scroll.viewport();
        Rect row = rowBounds(Math.min(index, this.rows.size() - 1));

        if (row.width() <= 4 || this.gap == 0) return;

        int y;

        if (index == this.rows.size()) y = row.bottom();
        else if (index == 0) y = row.top();
        else y = row.top() - this.gap;

        y = Math.clamp(y, viewport.top(), Math.max(viewport.top(), viewport.bottom() - this.gap));

        graphics.fill(row.left() + 2, y, row.right() - 2, y + this.gap, insertionColor());
    }

    public void focusRow(int index) {
        if (this.rows.isEmpty()) return;

        index = Math.clamp(index, 0, this.rows.size() - 1);

        Row row = this.rows.get(index);

        if (isFocused() && getFocused() != row) {
            ComponentPath path = row.nextFocusPath(new FocusNavigationEvent.TabNavigation(true));

            if (path != null) {
                ComponentPath.path(this, path).applyFocus(true);

                return;
            }
        }

        this.focusedIndex = index;

        onRowFocused(index);
    }

    protected void onRowFocused(int index) {
        Rect row = rowBounds(index);
        Rect viewport = this.scroll.viewport();

        if (row.top() < viewport.top()) {
            this.scroll.setOffset(this.scroll.offset() + row.top() - viewport.top());
        } else if (row.bottom() > viewport.bottom()) {
            this.scroll.setOffset(this.scroll.offset() + row.bottom() - viewport.bottom());
        }

        refreshRows();
    }

    protected final Rect rowBounds(int index) {
        Rect viewport = this.scroll.viewport();

        int y = viewport.y() + index * (this.rowHeight + this.gap) - this.scroll.offset();

        return new Rect(viewport.x(), y, viewport.width(), this.rowHeight);
    }

    private int rowAt(double mouseX, double mouseY) {
        Rect viewport = this.scroll.viewport();

        if (!isActive() || !viewport.contains(mouseX, mouseY)) return -1;

        int index = (int) ((mouseY - viewport.top() + this.scroll.offset()) / (this.rowHeight + this.gap));

        if (index < 0 || index >= this.rows.size()) return -1;

        return rowBounds(index).contains(mouseX, mouseY) ? index : -1;
    }

    private int dropIndex(double mouseX, double mouseY) {
        Rect viewport = this.scroll.viewport();

        if (!viewport.contains(mouseX, mouseY) || this.rows.isEmpty()) return -1;

        int step = this.rowHeight + this.gap;
        double y = mouseY - viewport.top() + this.scroll.offset();

        return Math.clamp((int) Math.floor((y + step - this.rowHeight / 2.0) / step), 0, this.rows.size());
    }

    private void resetRowPress() {
        this.pressedIndex = -1;
        this.drag.cancel();
        this.scroll.resetAutoScroll();
    }

    protected abstract Row createRow(T entry);

    protected abstract Component rowLabel(T entry);

    protected abstract void onRowActivated(T entry);

    protected boolean canReorder(T entry) {
        return false;
    }

    protected boolean canActivateOnRow(T entry) {
        return true;
    }

    protected void onRowMoved(int source, int destination) {
    }

    protected void renderDragPreview(GuiGraphics graphics, T entry, int mouseX, int mouseY) {
    }

    protected Rect focusBounds(Row row) {
        return row.bounds();
    }

    protected int insertionColor() {
        return 0xFFD5D5D5;
    }

    protected class Row extends ZVContainer {
        protected final T entry;

        private int index;

        protected Row(T entry) {
            super(Rect.EMPTY);

            this.entry = entry;
        }

        @Override
        protected boolean onPointerPressed(double mouseX, double mouseY, int button) {
            if (button != 0 || !canActivateOnRow(this.entry) && !canReorder(this.entry)) return false;

            pressedIndex = this.index;

            if (canReorder(this.entry))
                drag.begin(mouseX, mouseY);

            return true;
        }

        @Override
        protected void onPointerDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
            if (drag.isHolding())
                drag.update(mouseX, mouseY);
        }

        @Override
        protected void onPointerReleased(double mouseX, double mouseY, int button) {
            boolean moved = drag.isDragging();
            int destination = moved ? dropIndex(mouseX, mouseY) : -1;

            boolean activate = !moved && canActivateOnRow(this.entry)
                    && isReleaseTarget() && isMouseOver(mouseX, mouseY)
                    && findChildAt(mouseX, mouseY) == null;

            resetRowPress();

            if (moved) {
                if (ZVReorder.changesOrder(this.index, destination))
                    onRowMoved(this.index, destination);
            } else if (activate) {
                onRowActivated(this.entry);
            }
        }

        @Nullable
        @Override
        public ComponentPath nextFocusPath(@NotNull FocusNavigationEvent event) {
            if (!canFocus()) return null;

            ComponentPath path = super.nextFocusPath(event);

            if (path != null) return path;

            return !isFocused() && (canActivateOnRow(this.entry) || canReorder(this.entry)) ? ComponentPath.leaf(this) : null;
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (!isActive() || !isFocused()) return false;

            if (super.keyPressed(keyCode, scanCode, modifiers)) return true;

            if (!CommonInputs.selected(keyCode) || !canActivateOnRow(this.entry)) return false;

            onRowActivated(this.entry);

            return true;
        }

        @Override
        protected void onPointerCancelled() {
            resetRowPress();
        }

        public T entry() {
            return this.entry;
        }

        public boolean isDragged() {
            return pressedIndex == this.index && drag.isDragging();
        }

        public InteractionState interactionState() {
            if (isDragged()) return InteractionState.DISABLED;

            if (!canActivateOnRow(this.entry) && !canReorder(this.entry))
                return InteractionState.NORMAL;

            if (isHovered()) {
                if (pressedIndex == this.index) return InteractionState.PRESSED;

                return InteractionState.HOVERED;
            }

            return InteractionState.NORMAL;
        }
    }
}