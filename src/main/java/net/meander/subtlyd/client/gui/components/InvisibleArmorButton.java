package net.meander.subtlyd.client.gui.components;

import net.meander.subtlyd.resources.IdentifierSD;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class InvisibleArmorButton extends AbstractButton {
    public boolean isArmorHidden;
    private static final WidgetSprites HIDDEN_SPRITES = new WidgetSprites(
            IdentifierSD.identifier("armor_hidden"),
            IdentifierSD.identifier("armor_hidden_highlighted")
    );
    private static final WidgetSprites VISIBLE_SPRITES = new WidgetSprites(
            IdentifierSD.identifier("armor_visible"),
            IdentifierSD.identifier("armor_visible_highlighted")
    );
    private final Runnable onToggle;

    public InvisibleArmorButton(int x, int y, int width, int height, boolean initialHidden, Runnable onToggle) {
        super(x, y, width, height, Component.empty());

        this.onToggle = onToggle;

        setArmorHidden(initialHidden);
    }

    public void setArmorHidden(boolean shouldHide) {
        isArmorHidden = shouldHide;

        setTooltip(Tooltip.create(Component.translatable(shouldHide ? "inventory.armor_hidden" : "inventory.armor_visible")));
    }

    @Override
    public void onPress(InputWithModifiers input) {
        setArmorHidden(!isArmorHidden);
        onToggle.run();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        WidgetSprites sprites = isArmorHidden ? HIDDEN_SPRITES : VISIBLE_SPRITES;
        Identifier sprite = sprites.get(isActive(), isHovered() || isFocused());

        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, getX(), getY(), width, height);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration) {
        defaultButtonNarrationText(narration);
    }
}