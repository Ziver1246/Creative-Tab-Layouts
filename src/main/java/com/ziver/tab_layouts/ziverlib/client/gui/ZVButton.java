package com.ziver.tab_layouts.ziverlib.client.gui;

import com.ziver.tab_layouts.ziverlib.client.gui.style.ColorPalette;
import com.ziver.tab_layouts.ziverlib.client.gui.style.InteractionState;
import com.ziver.tab_layouts.ziverlib.client.gui.style.StateColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class ZVButton extends ZVElement {
    private final Consumer<ZVButton> action;

    private Component message;
    private ColorPalette palette;

    private int padding = 4;

    private boolean pressed;
    private boolean checkbox;
    private boolean checked;

    @Nullable
    private ZVIcon icon;

    public ZVButton(Rect bounds, Component message, ColorPalette palette, Consumer<ZVButton> action) {
        super(bounds);
        this.message = message;
        this.palette = palette;
        this.action = action;
    }

    @Override
    protected void renderElement(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        StateColors colors = this.palette.resolve(interactionState());
        int textColor = this.active ? 0xFFF0F0F0 : 0xFF888888;

        if (this.checkbox) {
            ZVDraw.drawCheckbox(graphics, this.bounds, colors, this.checked, 0xFFF0CC7B);
        } else {
            ZVDraw.drawPlate(graphics, this.bounds, colors);

            if (this.icon != null) {
                this.icon.render(graphics, this.bounds, textColor);
            } else {
                ZVDraw.drawText(graphics, minecraft.font, this.bounds.inset(this.padding, 0), this.message, textColor, true);
            }
        }

        if (isFocused() && isActive() && minecraft.getLastInputType().isKeyboard()) ZVDraw.drawFocus(graphics, this.bounds);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !isMouseOver(mouseX, mouseY)) return false;

        this.pressed = true;

        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button != 0 || !this.pressed) return false;

        this.pressed = false;

        if (isReleaseTarget() && isMouseOver(mouseX, mouseY)) press();

        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!isActive() || !isFocused() || !CommonInputs.selected(keyCode)) return false;

        press();

        return true;
    }

    @Override
    public void updateNarration(@NotNull NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.message);
        output.add(NarratedElementType.USAGE, Component.translatable(isFocused() ? "narration.button.usage.focused" : "narration.button.usage.hovered"));

        super.updateNarration(output);
    }

    @Override
    public void cancelPointerCapture() {
        this.pressed = false;
    }

    public void press() {
        if (!isActive()) return;

        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));

        this.action.accept(this);
    }

    public InteractionState interactionState() {
        if (!isActive()) return InteractionState.DISABLED;
        if (this.pressed && isHovered()) return InteractionState.PRESSED;
        if (isHovered()) return InteractionState.HOVERED;

        return InteractionState.NORMAL;
    }

    public static int preferredWidth(Font font, Component message, int padding) {
        return font.width(message) + Math.max(0, padding) * 2;
    }

    public static int preferredHeight(Font font, int padding) {
        return font.lineHeight + Math.max(0, padding) * 2;
    }

    public int preferredWidth() {
        if (this.checkbox) return 12;
        if (this.icon != null) return preferredHeight();

        return preferredWidth(Minecraft.getInstance().font, this.message, this.padding);
    }

    public int preferredHeight() {
        if (this.checkbox) return 12;

        return preferredHeight(Minecraft.getInstance().font, this.padding);
    }

    public ZVButton icon(@Nullable ZVIcon icon) {
        this.icon = icon;

        return this;
    }

    public ZVButton checkbox(boolean checked) {
        this.checkbox = true;
        setChecked(checked);

        return this;
    }

    public ZVButton tooltip(Component message) {
        setTooltip(Tooltip.create(message));

        return this;
    }

    public ZVButton tooltip(String key, Object... args) {
        return tooltip(Component.translatable(key, args));
    }

    public ZVButton clearTooltip() {
        setTooltip(null);

        return this;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
        this.palette = checked ? ColorPalette.GOLD : ColorPalette.NEUTRAL;
    }

    public boolean isChecked() {
        return this.checked;
    }

    public void setMessage(Component message) {
        this.message = message;
    }

    public Component getMessage() {
        return this.message;
    }

    public void setPalette(ColorPalette palette) {
        this.palette = palette;
    }

    public void setPadding(int padding) {
        this.padding = Math.max(0, padding);
    }
}