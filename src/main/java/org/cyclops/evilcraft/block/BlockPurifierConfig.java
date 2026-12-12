package org.cyclops.evilcraft.block;

import com.google.common.collect.Lists;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import org.cyclops.cyclopscore.config.ConfigurablePropertyCommon;
import org.cyclops.cyclopscore.config.extendedconfig.BlockConfigCommon;
import org.cyclops.cyclopscore.init.IModBase;
import org.cyclops.evilcraft.EvilCraft;
import org.cyclops.evilcraft.core.item.ItemBlockFluidContainer;

import java.util.List;

/**
 * Config for the {@link BlockPurifier}.
 * @author rubensworks
 *
 */
public class BlockPurifierConfig extends BlockConfigCommon<IModBase> {

    @ConfigurablePropertyCommon(category = "machine", comment = "Item that can not be disenchanted. Regular expressions are allowed.", isCommandable = true)
    public static List<String> disenchantBlacklist = Lists.newArrayList(
            "tetra:.*"
    );
    @ConfigurablePropertyCommon(category = "machine", comment = "The duration limit in ticks for which potion effect can be collected. Set to a negative value to allow any duration.", isCommandable = true)
    public static int maxPotionEffectDuration = EvilCraft._instance.getModHelpers().getMinecraftHelpers().getSecondInTicks() * 60 * 5;
    @ConfigurablePropertyCommon(category = "machine", comment = "Enchantments to be disqualified from disenchantment, or curses disallowed from purification. Regular expressions are allowed.", isCommandable = true)
    public static List<String> enchantmentIdBlacklist = Lists.newArrayList();

    /**
     * Check if the given enchantment is blacklisted.
     * @param enchantment The enchantment to check.
     * @return True if blacklisted.
     */
    public static boolean isEnchantmentBlacklisted(Holder<Enchantment> enchantment) {
        String enchantmentId = enchantment.getRegisteredName();
        for (String pattern : enchantmentIdBlacklist) {
            if (enchantmentId.matches(pattern)) {
                return true;
            }
        }
        return false;
    }

    public BlockPurifierConfig() {
        super(
                EvilCraft._instance,
            "purifier",
                (eConfig, properties) -> new BlockPurifier(properties
                        .requiresCorrectToolForDrops()
                        .strength(2.5F)
                        .sound(BlockSoundSets.STONE)),
                (eConfig, block) -> new ItemBlockFluidContainer(block, eConfig.createDefaultItemProperties())
        );
    }

}
