package org.cyclops.evilcraft.block;


import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import org.cyclops.cyclopscore.config.extendedconfig.BlockConfig;
import org.cyclops.evilcraft.EvilCraft;

import java.util.Collection;
import java.util.Collections;

/**
 * Config for {@link BlockFluidBlood}.
 * @author rubensworks
 *
 */
public class BlockFluidBloodConfig extends BlockConfig {

    public BlockFluidBloodConfig() {
        super(
                EvilCraft._instance,
            "blood",
                eConfig -> new BlockFluidBlood(Block.Properties.of()
                        .liquid()
                        .noCollission()
                        .strength(100.0F)
                        .randomTicks()
                        .mapColor(MapColor.COLOR_RED)
                        .replaceable()
                        .pushReaction(PushReaction.DESTROY)),
                (eConfig, block) -> new BlockItem(block, new Item.Properties())
        );
    }

    @Override
    protected Collection<ItemStack> defaultCreativeTabEntries() {
        return Collections.emptyList();
    }
}
