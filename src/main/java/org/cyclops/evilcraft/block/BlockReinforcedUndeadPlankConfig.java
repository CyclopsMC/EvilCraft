package org.cyclops.evilcraft.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;
import org.cyclops.cyclopscore.config.extendedconfig.BlockConfigCommon;
import org.cyclops.cyclopscore.init.IModBase;
import org.cyclops.evilcraft.EvilCraft;

/**
 * Config for the {@link BlockReinforcedUndeadPlank}.
 * @author rubensworks
 *
 */
public class BlockReinforcedUndeadPlankConfig extends BlockConfigCommon<IModBase> {

    public BlockReinforcedUndeadPlankConfig() {
        super(
                EvilCraft._instance,
            "reinforced_undead_planks",
                (eConfig, properties) -> new BlockReinforcedUndeadPlank(properties
                        .strength(5.0F)
                        .sound(BlockSoundSets.WOOD)
                        .noOcclusion()
                        .isValidSpawn((_, _, _, _) -> false)),
                getDefaultItemConstructor(EvilCraft._instance)
        );
    }

}
