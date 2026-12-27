package com.ziver.tab_layouts.ziverlib.client.gui;

public abstract class ZVOverlay extends ZVContainer {
    protected Rect viewport = Rect.EMPTY;

    protected ZVOverlay() {
        super(Rect.EMPTY);
    }

    public final void resize(Rect viewport) {
        this.viewport = viewport;

        layout(viewport);
    }

    protected abstract void layout(Rect viewport);

    public boolean closesOnOutsideClick() {
        return true;
    }

    public boolean closesOnEscape() {
        return true;
    }
}