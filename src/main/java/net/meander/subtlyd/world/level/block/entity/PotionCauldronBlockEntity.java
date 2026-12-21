package net.meander.subtlyd.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class PotionCauldronBlockEntity extends BlockEntity {
    private static final String TYPE_TAG = "PotionType";
    private static final String NAME_TAG = "PotionName";
    private Holder<Potion> potion;
    private Item potionType;

    public PotionCauldronBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityTypesSD.POTION_CAULDRON, pos, state);

        potion = Potions.HEALING;
        potionType = Items.POTION;
    }

    public Holder<Potion> getPotion() {
        return potion;
    }

    public void setPotion(Holder<Potion> potion) {
        this.potion = potion;
    }

    public @NotNull Item getPotionType() {
        return potionType;
    }

    public void setPotionType(Item potionType) {
        this.potionType = potionType;
    }

    @Override
    public void loadAdditional(ValueInput valueInput) {
        if (valueInput.getString(NAME_TAG).isPresent() && valueInput.getString(TYPE_TAG).isPresent()) {
            Identifier id = Identifier.tryParse(valueInput.getString(NAME_TAG).get());
            Identifier typeId = Identifier.tryParse(valueInput.getString(TYPE_TAG).get());

            if (id != null && typeId != null) {
                Optional<Holder.Reference<Potion>> holder = BuiltInRegistries.POTION.get(id);
                Optional<Holder.Reference<Item>> itemHolder = BuiltInRegistries.ITEM.get(typeId);

                if (holder.isPresent() && itemHolder.isPresent()) {
                    potion = holder.get();
                    potionType = itemHolder.get().value();
                }
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput valueOutput) {
        if (potion != null && potionType != null) {
            Identifier potionResource = BuiltInRegistries.POTION.getKey(potion.value());
            Identifier typeResource = BuiltInRegistries.ITEM.getKey(potionType);

            if (potionResource != null) {
                valueOutput.putString(NAME_TAG, potionResource.toString());
                valueOutput.putString(TYPE_TAG, typeResource.toString());
            }
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return saveWithFullMetadata(registries);
    }
}
