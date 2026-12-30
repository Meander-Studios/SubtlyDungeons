package net.meander.subtlyd.mixin;

import net.meander.subtlyd.util.SharedConstantsSD;
import net.meander.subtlyd.client.EarlyReader;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

import java.util.List;
import java.util.Set;

public final class ServerSafeMode implements IMixinConfigPlugin {
    private static final String MIXIN_ROOT = "net.meander." + SharedConstantsSD.NAMESPACE + ".mixin.";
    private static final Set<String> ALLOWED_MIXINS = Set.of(
            "client.GraphicsPresetMixin",
            "client.KeyboardHandlerMixin",
            "client.OptionsMixin",
            "client.color.block.BlockColorsMixin",
            "client.gui.screens.options.AccessibilityOptionsScreenMixin",
            "client.gui.screens.options.VideoSettingsScreenMixin",
            "client.gui.screens.options.controls.ControlsScreenMixin",
            "client.gui.screens.options.OnlineOptionsScreenMixin",
            "client.gui.screens.worldselection.CreateWorldScreenMixin",
            "client.level.LevelMixin",
            "client.multiplayer.ClientLevelMixin",
            "client.entity.EntityMixin",
            "common.server.packs.resources.MultiPackResourceManagerMixin"
    );
    private static final List<String> ALLOWED_MIXIN_PREFIXES = List.of(
            "client.renderer.",
            "client.resources.",
            "client.gui."
    );
    private static final Set<String> DISABLED_MIXINS = Set.of(
            "client.renderer.entity.LivingEntityRendererMixin",
            "client.renderer.entity.player.AvatarRendererMixin",
            "client.gui.inventory.tooltip.ClientBundleTooltipMixin",
            "client.gui.inventory.InventoryScreenMixin",
            "client.gui.BundleMouseActionsMixin"
    );

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (EarlyReader.serverSafeMode()) {
            String relativeName = mixinClassName.startsWith(MIXIN_ROOT) ? mixinClassName.substring(MIXIN_ROOT.length()) : mixinClassName;

            if (!DISABLED_MIXINS.contains(relativeName)) {
                return ALLOWED_MIXINS.contains(relativeName) || ALLOWED_MIXIN_PREFIXES.stream().anyMatch(relativeName::startsWith);
            }

            return false;
        }

        return true;
    }
}