package net.meander.subtlyd.mixin.client.gui.screens;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.util.function.Supplier;

@Mixin(TitleScreen.class)
public class TitleScreenMixin extends Screen {
    @Shadow private boolean fading;
    private static final boolean USE_EXPERIMENTAL_GUI = Minecraft.getInstance().options.experimentalGui().get();
    private final int BUTTON_HEIGHT = 20;
    private final int SPRITE_XPOS = 4;
    private AvatarRenderState playerState;
    private Supplier<PlayerSkin> skinLookup;
    private EntityPortraitWidget avatarWidget;

    protected TitleScreenMixin(Component component) {
        super(component);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void initAvatarWidget(CallbackInfo ci) {
        if (USE_EXPERIMENTAL_GUI) {
            EntityDimensions dimensions = EntityTypes.PLAYER.getDimensions();
            GameProfile profile = minecraft.getGameProfile();

            skinLookup = minecraft.getSkinManager().createLookup(profile, true);
            playerState = new AvatarRenderState();
            playerState.boundingBoxWidth = dimensions.width();
            playerState.boundingBoxHeight = dimensions.height();
            playerState.eyeHeight = dimensions.eyeHeight();

            int avatarWidth = 76;
            int avatarHeight = 114;
            avatarWidget = new EntityPortraitWidget(avatarWidth, avatarHeight, 0.0025F, playerState);
            avatarWidget.setPosition(width / 2 + 170 - avatarWidth / 2, height / 4 + 152 - avatarHeight); // 132
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void tickAvatarState(CallbackInfo ci) {
        if (playerState != null) {
            playerState.ageInTicks++;
        }
    }

    @ModifyVariable(method = "init", at = @At(value = "STORE", ordinal = 2), name = "topPos")
    private int modifySpacing(int topPos) {
        if (USE_EXPERIMENTAL_GUI) {
            return topPos - 12;
        }

        return topPos;
    }

    @ModifyArgs(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/SpriteIconButton;setPosition(II)V", ordinal = 0))
    private void setLanguagePos(Args args) {
        if (USE_EXPERIMENTAL_GUI) {
            args.set(0, SPRITE_XPOS);
            args.set(1, height - (BUTTON_HEIGHT + 4));
        }
    }

    @ModifyArgs(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/SpriteIconButton;setPosition(II)V", ordinal = 1))
    private void setAccessibilityPos(Args args) {
        if (USE_EXPERIMENTAL_GUI) {
            args.set(0, SPRITE_XPOS + (BUTTON_HEIGHT + 4));
            args.set(1, height - (BUTTON_HEIGHT + 4));
        }
    }

    @ModifyArgs(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/FriendsButton;setPosition(II)V"))
    private void setFriendsPos(Args args) {
        if (USE_EXPERIMENTAL_GUI) {
            args.set(0, SPRITE_XPOS + (BUTTON_HEIGHT + 4) * 2);
            args.set(1, height - (BUTTON_HEIGHT + 4));
        }
    }

    @Redirect(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V"))
    private void removeVersionText(GuiGraphicsExtractor graphics, Font font, String str, int x, int y, int color) {
        if (!USE_EXPERIMENTAL_GUI) {
            graphics.text(font, str, x, y, color);
        }
    }

    /**
     * Renders the player in the bottom right corner of the screen after the fade animation is complete, as player skins do not support transparency.
     */
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void extractAvatarRenderState(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (USE_EXPERIMENTAL_GUI && !fading && avatarWidget != null && skinLookup != null) {
            Options options = Minecraft.getInstance().options;

            playerState.isCrouching = false;
            playerState.isVisuallySwimming = false;
            playerState.isFallFlying = false;
            playerState.isUsingItem = false;
            playerState.skin = skinLookup.get();
            playerState.showHat = options.isModelPartEnabled(PlayerModelPart.HAT);
            playerState.showJacket = options.isModelPartEnabled(PlayerModelPart.JACKET);
            playerState.showLeftSleeve = options.isModelPartEnabled(PlayerModelPart.LEFT_SLEEVE);
            playerState.showRightSleeve = options.isModelPartEnabled(PlayerModelPart.RIGHT_SLEEVE);
            playerState.showLeftPants = options.isModelPartEnabled(PlayerModelPart.LEFT_PANTS_LEG);
            playerState.showRightPants = options.isModelPartEnabled(PlayerModelPart.RIGHT_PANTS_LEG);
            playerState.showCape = options.isModelPartEnabled(PlayerModelPart.CAPE);

            avatarWidget.extractRenderState(graphics);
        }
    }
}
