package net.meander.subtlyd.mixin.common.server.packs.resources;

import com.llamalad7.mixinextras.sugar.Local;
import net.meander.subtlyd.client.EarlyReader;
import net.meander.subtlyd.server.packs.SafeModePackResources;
import net.meander.subtlyd.server.packs.VirtualResourceRegistry;
import net.meander.subtlyd.util.UtilSD;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

@Mixin(MultiPackResourceManager.class)
public class MultiPackResourceManagerMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, name = "packs")
    private static List<PackResources> modifyPacks(List<PackResources> packs, @Local(argsOnly = true, name = "type") PackType type) {
        List<PackResources> modified = new ArrayList<>(packs.size() + 1);

        if (EarlyReader.serverSafeMode()) {
            for (PackResources pack : packs) {
                if (!pack.packId().equals(UtilSD.NAMESPACE)) {
                    modified.add(pack);
                } else if (type == PackType.CLIENT_RESOURCES) {
                    modified.add(new SafeModePackResources(pack));
                }
            }
        } else {
            modified.addAll(packs);

            if (type == PackType.SERVER_DATA) {
                modified.add(VirtualResourceRegistry.getVirtualPack());
            }
        }

        return modified;
    }
}