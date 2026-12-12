package org.cyclops.evilcraft.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.StairBlock;
import org.cyclops.cyclopscore.config.extendedconfig.BlockConfigCommon;
import org.cyclops.cyclopscore.init.IModBase;
import org.cyclops.evilcraft.EvilCraft;
import org.cyclops.evilcraft.RegistryEntries;

/**
 * Config for the Dark Blood Brick Stairs.
 * @author rubensworks
 *
 */
public class BlockDarkBloodBrickStairsConfig extends BlockConfigCommon<IModBase> {

    public BlockDarkBloodBrickStairsConfig() {
        super(
                EvilCraft._instance,
                "dark_blood_brick_stairs",
                (eConfig, properties) -> new StairBlock(RegistryEntries.BLOCK_DARK_BLOOD_BRICK.get().defaultBlockState(),
                        properties
                                .requiresCorrectToolForDrops()
                                .strength(5.0F)
                                .sound(BlockSoundSets.STONE)),
                getDefaultItemConstructor(EvilCraft._instance)
        );
    }

}
