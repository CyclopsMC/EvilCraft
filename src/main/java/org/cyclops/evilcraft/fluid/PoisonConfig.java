package org.cyclops.evilcraft.fluid;


import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.SoundActions;
import org.cyclops.cyclopscore.config.extendedconfig.FluidConfigNeoForge;
import org.cyclops.evilcraft.EvilCraft;
import org.cyclops.evilcraft.RegistryEntries;

/**
 * Config for poison.
 * @author rubensworks
 *
 */
public class PoisonConfig extends FluidConfigNeoForge {

    public PoisonConfig() {
        super(
                EvilCraft._instance,
                "poison",
                fluidConfig -> createDefaultFluid(properties -> properties
                                .bucketItem(RegistryEntries.ITEM_BUCKET_POISON.key())
                                .soundEvent(SoundEvents.BUCKET_FILL)
                                .rarity(Rarity.UNCOMMON)
                                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
                                .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)
                                .descriptionId("block.evilcraft.poison"),
                        RegistryEntries.BLOCK_POISON::get)
        );
    }

}
