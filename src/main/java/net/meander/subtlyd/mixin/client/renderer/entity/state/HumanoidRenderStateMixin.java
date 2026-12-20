package net.meander.subtlyd.mixin.client.renderer.entity.state;

import net.meander.subtlyd.client.renderer.entity.state.HumanoidRenderStateSD;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(HumanoidRenderState.class)
public class HumanoidRenderStateMixin implements HumanoidRenderStateSD {
    private boolean isArmorHidden;

    @Override
    public boolean isArmorHidden() {
        return isArmorHidden;
    }

    @Override
    public void setArmorHidden(boolean hidden) {
        isArmorHidden = hidden;
    }
}