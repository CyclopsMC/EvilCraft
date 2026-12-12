package org.cyclops.evilcraft.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;
import org.cyclops.cyclopscore.config.extendedconfig.BlockConfigCommon;
import org.cyclops.cyclopscore.init.IModBase;
import org.cyclops.evilcraft.EvilCraft;

/**
 * A config for {@link BlockHardenedBlood}.
 * @author rubensworks
 *
 */
public class BlockHardenedBloodConfig extends BlockConfigCommon<IModBase> {

    public BlockHardenedBloodConfig() {
        super(
                EvilCraft._instance,
            "hardened_blood",
                (eConfig, properties) -> new BlockHardenedBlood(properties
                        .strength(0.5F)
                        .sound(BlockSoundSets.STONE)),
                getDefaultItemConstructor(EvilCraft._instance)
        );
    }

}
