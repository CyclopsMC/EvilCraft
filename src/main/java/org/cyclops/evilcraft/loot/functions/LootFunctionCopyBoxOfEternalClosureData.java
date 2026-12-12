package org.cyclops.evilcraft.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.cyclops.evilcraft.RegistryEntries;
import org.cyclops.evilcraft.blockentity.BlockEntityBoxOfEternalClosure;

import java.util.Optional;

/**
 * Copies BOEC data to the item.
 * @author rubensworks
 */
public class LootFunctionCopyBoxOfEternalClosureData extends LootItemConditionalFunction {
    public static final MapCodec<LootFunctionCopyBoxOfEternalClosureData> CODEC = RecordCodecBuilder.mapCodec(
            builder -> commonFields(builder).apply(builder, LootFunctionCopyBoxOfEternalClosureData::new)
    );

    protected LootFunctionCopyBoxOfEternalClosureData(Optional<Holder<LootItemCondition>> condition) {
        super(condition);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        BlockEntity tile = lootContext.getOptional(LootContextParams.BLOCK_ENTITY);
        if (tile instanceof BlockEntityBoxOfEternalClosure) {
            CompoundTag tag = new CompoundTag();
            CompoundTag spiritTag = ((BlockEntityBoxOfEternalClosure) tile).getSpiritTag();
            String playerId = ((BlockEntityBoxOfEternalClosure) tile).getPlayerId();
            String playerName = ((BlockEntityBoxOfEternalClosure) tile).getPlayerName();
            // Player data without a spirit is stale, so only copy data if a spirit is present.
            if (!spiritTag.isEmpty()) {
                itemStack.set(RegistryEntries.COMPONENT_BOX_SPIRIT_DATA, spiritTag);
                if (playerId != null && !playerId.isEmpty()) {
                    itemStack.set(RegistryEntries.COMPONENT_BOX_PLAYER_ID, playerId);
                }
                if (playerName != null && !playerName.isEmpty()) {
                    itemStack.set(RegistryEntries.COMPONENT_BOX_PLAYER_NAME, playerName);
                }
            }
        }
        return itemStack;
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return CODEC;
    }

    @Override
    protected void validateCustom(ValidationContext context) {
    }
}
