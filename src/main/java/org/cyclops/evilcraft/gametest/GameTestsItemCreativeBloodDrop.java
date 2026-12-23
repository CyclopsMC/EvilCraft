package org.cyclops.evilcraft.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.cyclops.cyclopscore.gametest.GameTest;
import org.cyclops.evilcraft.Reference;
import org.cyclops.evilcraft.RegistryEntries;

public class GameTestsItemCreativeBloodDrop {

    public static final String TEMPLATE_EMPTY = Reference.MOD_ID + ":empty10";

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testCreativeBloodDropExtractOnlyBlood(GameTestHelper helper) {
        ItemStack itemStack = new ItemStack(RegistryEntries.ITEM_CREATIVE_BLOOD_DROP);
        ResourceHandler<FluidResource> handler = itemStack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forStack(itemStack));

        try (var tx = Transaction.openRoot()) {
            helper.assertValueEqual(handler.extract(0, FluidResource.of(RegistryEntries.FLUID_BLOOD), 1000, tx), 1000, "Extracted blood");
            helper.assertValueEqual(handler.extract(0, FluidResource.of(Fluids.LAVA), 1000, tx), 0, "Extracted lava");
        }

        helper.succeed();
    }

}
