package org.cyclops.evilcraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.cyclops.cyclopscore.gametest.GameTest;
import org.cyclops.evilcraft.Reference;
import org.cyclops.evilcraft.RegistryEntries;
import org.cyclops.evilcraft.blockentity.BlockEntityBloodStain;

public class GameTestsBloodStain {

    public static final String TEMPLATE_EMPTY = Reference.MOD_ID + ":empty10";
    public static final BlockPos POS = BlockPos.ZERO.offset(2, 1, 2);

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testBloodStainExtractOnlyBlood(GameTestHelper helper) {
        helper.setBlock(POS.below(), Blocks.STONE);
        helper.setBlock(POS, RegistryEntries.BLOCK_BLOOD_STAIN.get());
        BlockEntityBloodStain stain = helper.getBlockEntity(POS, BlockEntityBloodStain.class);
        stain.addAmount(1000, true);
        ResourceHandler<FluidResource> handler = helper.getLevel()
                .getCapability(Capabilities.Fluid.BLOCK, helper.absolutePos(POS), Direction.UP);

        try (var tx = Transaction.openRoot()) {
            helper.assertValueEqual(handler.extract(0, FluidResource.of(Fluids.LAVA), 400, tx), 0, "Extracted lava");
            helper.assertValueEqual(stain.getAmount(), 1000, "Stain amount after extracting lava");
            helper.assertValueEqual(handler.extract(0, FluidResource.of(RegistryEntries.FLUID_BLOOD), 400, tx), 400, "Extracted blood");
            tx.commit();
        }
        helper.assertValueEqual(stain.getAmount(), 600, "Stain amount after extracting blood");

        helper.succeed();
    }

}
