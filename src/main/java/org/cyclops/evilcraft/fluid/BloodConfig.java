package org.cyclops.evilcraft.fluid;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.SoundActions;
import org.cyclops.cyclopscore.config.extendedconfig.FluidConfigNeoForge;
import org.cyclops.evilcraft.EvilCraft;
import org.cyclops.evilcraft.RegistryEntries;

/**
 * Config for blood.
 * @author rubensworks
 *
 */
public class BloodConfig extends FluidConfigNeoForge {

    public BloodConfig() {
        super(
                EvilCraft._instance,
                "blood",
                fluidConfig -> createDefaultFluid(properties -> properties
                                .bucketItem(RegistryEntries.ITEM_BUCKET_BLOOD.key())
                                .soundEvent(SoundEvents.BUCKET_FILL)
                                .rarity(Rarity.COMMON)
                                .supportsBoating(true)
                                .canHydrate(true)
                                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
                                .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)
                                .descriptionId("block.evilcraft.blood"),
                        RegistryEntries.BLOCK_BLOOD::get)
        );
    }

}
