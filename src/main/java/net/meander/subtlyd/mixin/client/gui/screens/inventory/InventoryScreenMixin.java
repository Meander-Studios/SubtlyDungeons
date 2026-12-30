package net.meander.subtlyd.mixin.client.gui.screens.inventory;

import net.meander.subtlyd.client.gui.components.InvisibleArmorButton;
import net.meander.subtlyd.network.PacketNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractRecipeBookScreen<InventoryMenu> {
    private static final int ARMOR_BUTTON_WIDTH = 10;
    private static final int ARMOR_BUTTON_HEIGHT = 6;
    private InvisibleArmorButton armorButton;

    protected InventoryScreenMixin(InventoryMenu menu, CraftingRecipeBookComponent recipeBook, Inventory inventory, Component title) {
        super(menu, recipeBook, inventory, title);
    }

    private int getArmorButtonY() {
        return topPos + 77 - ARMOR_BUTTON_HEIGHT;
    }

    private int getArmorButtonX() {
        return leftPos + 27;
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("HEAD"))
    private void createArmorToggleButton(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (armorButton != null && minecraft.player instanceof LocalPlayer player) {
            armorButton.setVisible(player.canHideArmor());
            armorButton.setPosition(getArmorButtonX(), getArmorButtonY());

            if (armorButton.isArmorHidden != player.isArmorHidden()) {
                armorButton.setArmorHidden(player.isArmorHidden());
            }
        }
    }

    @Override
    protected void init() {
        super.init();

        if (minecraft.player instanceof Player player) {
            armorButton = addRenderableWidget(new InvisibleArmorButton(
                    getArmorButtonX(),
                    getArmorButtonY(),
                    ARMOR_BUTTON_WIDTH,
                    ARMOR_BUTTON_HEIGHT,
                    player.isArmorHidden(),
                    () -> PacketNetworking.sendInvisibleArmorPackets(!player.isArmorHidden())
            ));
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (armorButton != null && armorButton.mouseClicked(event, doubleClick)) {
            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }
}