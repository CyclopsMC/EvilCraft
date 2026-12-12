package org.cyclops.evilcraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import org.cyclops.cyclopscore.gametest.GameTest;
import org.cyclops.evilcraft.Reference;
import org.cyclops.evilcraft.RegistryEntries;

public class GameTestsUndeadWood {

    public static final String TEMPLATE_EMPTY = Reference.MOD_ID + ":empty10";
    public static final BlockPos POS = BlockPos.ZERO.offset(2, 1, 2);

    protected void testStripsTo(GameTestHelper helper, Block log, Block stripped) {
        helper.setBlock(POS, log);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));

        helper.useBlock(POS, player);

        helper.assertBlockPresent(stripped, POS);
        helper.assertValueEqual(player.getItemInHand(InteractionHand.MAIN_HAND).getDamageValue(), 1, "Axe damage");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testUndeadLogStripping(GameTestHelper helper) {
        testStripsTo(helper, RegistryEntries.BLOCK_UNDEAD_LOG.get(), RegistryEntries.BLOCK_UNDEAD_LOG_STRIPPED.get());
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testUndeadWoodStripping(GameTestHelper helper) {
        testStripsTo(helper, RegistryEntries.BLOCK_UNDEAD_WOOD.get(), RegistryEntries.BLOCK_UNDEAD_WOOD_STRIPPED.get());
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testUndeadSaplingCompostable(GameTestHelper helper) {
        helper.setBlock(POS, Blocks.COMPOSTER);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(RegistryEntries.BLOCK_UNDEAD_SAPLING.get(), 64));

        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).has(DataComponents.COMPOSTABLE), "Sapling is not compostable");
        // Each use has a 30% chance, so 64 uses practically guarantee at least one level
        for (int i = 0; i < 64 && helper.getBlockState(POS).getValue(ComposterBlock.LEVEL) == 0; i++) {
            helper.useBlock(POS, player);
        }

        helper.assertTrue(helper.getBlockState(POS).getValue(ComposterBlock.LEVEL) > 0, "Composter level did not increase");
        helper.succeed();
    }

}
