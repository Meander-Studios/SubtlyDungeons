package net.meander.subtlyd.mixin.client.gui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.meander.subtlyd.client.ShieldIndicatorStatus;
import net.meander.subtlyd.client.camera.CameraDirector;
import net.meander.subtlyd.resources.IdentifierSD;
import net.meander.subtlyd.tags.ItemTagsSD;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Shadow @Final private Minecraft minecraft;
    private static final Identifier CROSSHAIR_PLACE_SPRITE = IdentifierSD.identifier("hud/crosshair_place");
    private static final Identifier CROSSHAIR_SHIELD_INDICATOR_FULL_SPRITE = IdentifierSD.identifier("hud/crosshair_shield_indicator_full");
    private static final Identifier CROSSHAIR_SHIELD_INDICATOR_DISABLED_SPRITE = IdentifierSD.identifier("hud/crosshair_shield_indicator_disabled");
    private static final Identifier HOTBAR_SHIELD_INDICATOR_FULL_SPRITE = IdentifierSD.identifier("hud/hotbar_shield_indicator_full");
    private static final Identifier HOTBAR_SHIELD_INDICATOR_DISABLED_SPRITE = IdentifierSD.identifier("hud/hotbar_shield_indicator_disabled");

    @Shadow protected abstract boolean canRenderCrosshairForSpectator(HitResult hitResult);
    @Shadow @Nullable protected abstract Player getCameraPlayer();

    private boolean shouldRenderCrosshair() {
        MultiPlayerGameMode gameMode = minecraft.gameMode;

        if (!minecraft.options.getCameraType().isFirstPerson()) {
            return false;
        } else if (gameMode != null) {
            if (gameMode.getPlayerMode() == GameType.SPECTATOR && !canRenderCrosshairForSpectator(minecraft.hitResult)) {
                return false;
            }
        }

        return !minecraft.debugEntries.isCurrentlyEnabled(DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR);
    }

    private static ItemStack getShieldItemStack(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack itemStack = player.getItemInHand(hand);

            if (itemStack.is(ItemTagsSD.SHIELDS)) {
                return itemStack;
            }
        }

        return ItemStack.EMPTY;
    }


    private static boolean shouldShowPlaceCrosshair(Player player, Level level, HitResult hitResult) {
        if (hitResult instanceof BlockHitResult blockHit && hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = blockHit.getBlockPos();
            BlockState state = level.getBlockState(pos);

            if (!state.isAir()) {
                for (InteractionHand hand : InteractionHand.values()) {
                    ItemStack stack = player.getItemInHand(hand);

                    if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock().defaultBlockState().canSurvive(level, pos)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Inject(method = "extractCrosshair", at = @At("TAIL"))
    private void extractCrosshair(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (shouldRenderCrosshair()) {
            Player player = minecraft.player;
            Level level = minecraft.level;

            if (player != null && level != null) {
                int centerX = graphics.guiWidth() / 2;
                int centerY = graphics.guiHeight() / 2;

                if (minecraft.options.shieldIndicator().get() == ShieldIndicatorStatus.CROSSHAIR) {
                    ItemStack shieldStack = getShieldItemStack(player);
                    boolean onCooldown = player.getCooldowns().isOnCooldown(shieldStack);
                    boolean tryingToBlock = !shieldStack.isEmpty() && player.getActiveItem() == shieldStack && player.isUsingItem();

                    if (player.isBlocking() || tryingToBlock) {
                        int x = centerX - 8;
                        int y = centerY - 7 + 16;

                        Identifier sprite = tryingToBlock && onCooldown ? CROSSHAIR_SHIELD_INDICATOR_DISABLED_SPRITE : CROSSHAIR_SHIELD_INDICATOR_FULL_SPRITE;

                        graphics.blitSprite(GuiPipeline.CROSSHAIR, sprite, x, y, 16, 16);
                    }
                }
            }
        }
    }

    @WrapOperation(
            method = "extractCrosshair",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
            )
    )
    private void wrapCrosshairSprite(GuiGraphicsExtractor graphics, GuiPipeline guiPipeline, Identifier location, int x, int y, int width, int height, Operation<Void> original) {
        if (shouldRenderCrosshair()) {
            Player player = minecraft.player;
            Level level = minecraft.level;

            if (player != null && level != null) {
                if (shouldShowPlaceCrosshair(player, level, minecraft.hitResult)) {
                    original.call(graphics, guiPipeline, CROSSHAIR_PLACE_SPRITE, x, y, width, height);
                    return;
                }
            }
        }

        original.call(graphics, guiPipeline, location, x, y, width, height);
    }

    @Inject(method = "extractItemHotbar", at = @At("TAIL"))
    private void extractItemHotbar(GuiGraphicsExtractor graphics, CallbackInfo ci, @Local(name = "halfHotbar") int halfHotbar) {
        Options options = minecraft.options;

        if (options.shieldIndicator().get() == ShieldIndicatorStatus.HOTBAR) {
            Player player = getCameraPlayer();

            if (player != null) {
                ItemStack shieldStack = getShieldItemStack(player);
                boolean onCooldown = player.getCooldowns().isOnCooldown(shieldStack);
                boolean tryingToBlock = !shieldStack.isEmpty() && player.getActiveItem() == shieldStack && player.isUsingItem();

                if (player.isBlocking() || tryingToBlock) {
                    if (options.attackIndicator().get() != AttackIndicatorStatus.HOTBAR || player.getAttackStrengthScale(0.0F) >= 1.0F) {
                        HumanoidArm offhandArm = player.getMainArm().getOpposite();
                        int screenCenter = graphics.guiWidth() / 2;
                        int y = graphics.guiHeight() - 20;
                        int x = offhandArm == HumanoidArm.RIGHT ? screenCenter - halfHotbar - 22 : screenCenter + halfHotbar + 6;

                        Identifier sprite = tryingToBlock && onCooldown ? HOTBAR_SHIELD_INDICATOR_DISABLED_SPRITE : HOTBAR_SHIELD_INDICATOR_FULL_SPRITE;

                        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, 18, 18);
                    }
                }
            }
        }
    }

    @Inject(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Hud;extractSleepOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void extractCameraFade(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        graphics.nextStratum();
        graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), CameraDirector.fadeColor());
    }

    @ModifyArg(
            method = "extractSleepOverlay",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"
            ),
            index = 4
    )
    private int darkenSleepOverlay(int color) {
        return ARGB.color(ARGB.alpha(color), CommonColors.BLACK);
    }
}