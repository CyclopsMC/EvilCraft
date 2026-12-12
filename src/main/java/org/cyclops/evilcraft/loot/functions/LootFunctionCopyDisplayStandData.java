package org.cyclops.evilcraft.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.cyclops.evilcraft.block.BlockDisplayStand;
import org.cyclops.evilcraft.blockentity.BlockEntityDisplayStand;

import java.util.Optional;

/**
 * Copies display stand data to the item.
 * @author rubensworks
 */
public class LootFunctionCopyDisplayStandData extends LootItemConditionalFunction {
    public static final MapCodec<LootFunctionCopyDisplayStandData> CODEC = RecordCodecBuilder.mapCodec(
            builder -> commonFields(builder).apply(builder, LootFunctionCopyDisplayStandData::new)
    );

    protected LootFunctionCopyDisplayStandData(Optional<Holder<LootItemCondition>> condition) {
        super(condition);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        BlockEntity tile = lootContext.getOptional(LootContextParams.BLOCK_ENTITY);
        if (tile instanceof BlockEntityDisplayStand) {
            ItemStack type = ((BlockEntityDisplayStand) tile).getDisplayStandType();
            if (type != null) {
                BlockDisplayStand.setDisplayStandType(itemStack, type);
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
