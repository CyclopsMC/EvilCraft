package org.cyclops.evilcraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.cyclops.evilcraft.Reference;

/**
 * Game tests for blocks that should behave like their vanilla equivalents.
 * @author rubensworks
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public class GameTestsBlockProperties {

    public static final String TEMPLATE_EMPTY = "empty10";
    public static final BlockPos POS = BlockPos.ZERO.offset(2, 2, 2);

    protected Block block(String name) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, name));
    }

    /* Fluids */

    protected void assertFluidReplacedByPlacedBlock(GameTestHelper helper, Block fluid) {
        helper.setBlock(POS.below(), Blocks.STONE);
        helper.setBlock(POS, fluid);

        // Click the top of the block below the fluid, like a player looking through the fluid
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack itemStack = new ItemStack(Items.STONE);
        player.setItemInHand(InteractionHand.MAIN_HAND, itemStack);
        helper.placeAt(player, itemStack, POS.below(2), Direction.UP);

        helper.assertBlockPresent(Blocks.STONE, POS);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testBloodReplacedByPlacedBlock(GameTestHelper helper) {
        assertFluidReplacedByPlacedBlock(helper, block("blood"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testPoisonReplacedByPlacedBlock(GameTestHelper helper) {
        assertFluidReplacedByPlacedBlock(helper, block("poison"));
    }

    protected void assertDestroyedByPiston(GameTestHelper helper, Block block, BlockState state) {
        helper.setBlock(POS.east(), state);
        helper.setBlock(POS, Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST));
        helper.setBlock(POS.west(), Blocks.REDSTONE_BLOCK);

        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.PISTON_HEAD, POS.east());
            helper.assertBlockNotPresent(block, POS.east(2));
        });
    }

    protected void assertDestroyedByPiston(GameTestHelper helper, Block block) {
        assertDestroyedByPiston(helper, block, block.defaultBlockState());
    }

    protected void setFloor(GameTestHelper helper, Block floor) {
        helper.setBlock(POS.east().below(), floor);
        helper.setBlock(POS.east(2).below(), floor);
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testBloodDestroyedByPiston(GameTestHelper helper) {
        setFloor(helper, Blocks.STONE);
        assertDestroyedByPiston(helper, block("blood"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testPoisonDestroyedByPiston(GameTestHelper helper) {
        setFloor(helper, Blocks.STONE);
        assertDestroyedByPiston(helper, block("poison"));
    }

    /* Torches and sapling */

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testGemStoneTorchDestroyedByPiston(GameTestHelper helper) {
        setFloor(helper, Blocks.STONE);
        assertDestroyedByPiston(helper, block("gem_stone_torch"));
    }

    protected void assertWallTorchDestroyedByPiston(GameTestHelper helper, Block wallTorch) {
        // Walls behind both the original and the pushed position, so a moved torch would survive
        helper.setBlock(POS.east().south(), Blocks.STONE);
        helper.setBlock(POS.east(2).south(), Blocks.STONE);
        assertDestroyedByPiston(helper, wallTorch, wallTorch.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testGemStoneTorchWallDestroyedByPiston(GameTestHelper helper) {
        assertWallTorchDestroyedByPiston(helper, block("gem_stone_torch_wall"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadSaplingDestroyedByPiston(GameTestHelper helper) {
        setFloor(helper, Blocks.DIRT);
        assertDestroyedByPiston(helper, block("undead_sapling"));
    }

    /* Spiked plate */

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testSpikedPlateDestroyedByPiston(GameTestHelper helper) {
        setFloor(helper, Blocks.STONE);
        assertDestroyedByPiston(helper, block("spiked_plate"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testSpikedPlateNotWashedAwayByWater(GameTestHelper helper) {
        // A channel where water can only flow from its source into the plate
        for (BlockPos pos : BlockPos.betweenClosed(POS.offset(-2, -1, -1), POS.offset(1, 0, 1))) {
            helper.setBlock(pos, Blocks.STONE);
        }
        helper.setBlock(POS, block("spiked_plate"));
        helper.setBlock(POS.west(), Blocks.WATER);

        helper.runAfterDelay(40, () -> {
            helper.assertBlockPresent(block("spiked_plate"), POS);
            helper.succeed();
        });
    }

    /* Wood */

    protected void assertIgnitedByLava(GameTestHelper helper, Block block) {
        helper.setBlock(POS.below(), Blocks.STONE);
        helper.setBlock(POS.north(), Blocks.STONE);
        helper.setBlock(POS.south(), Blocks.STONE);
        helper.setBlock(POS.west(), Blocks.STONE);
        helper.setBlock(POS.east(), block);
        helper.setBlock(POS, Blocks.LAVA);

        // Game test servers disable fire ticks, so enable them only while lava is random ticked
        ServerLevel level = helper.getLevel();
        GameRules.BooleanValue fireTick = level.getGameRules().getRule(GameRules.RULE_DOFIRETICK);
        boolean fireTickBefore = fireTick.get();
        fireTick.set(true, level.getServer());
        try {
            BlockPos lavaPos = helper.absolutePos(POS);
            RandomSource random = RandomSource.create(0);
            for (int i = 0; i < 200; i++) {
                level.getFluidState(lavaPos).randomTick(level, lavaPos, random);
            }
        } finally {
            fireTick.set(fireTickBefore, level.getServer());
        }

        boolean fire = BlockPos.betweenClosedStream(POS.offset(-1, 1, -1), POS.offset(1, 1, 1))
                .anyMatch(pos -> helper.getBlockState(pos).is(BlockTags.FIRE));
        helper.assertTrue(fire, "Lava did not set fire next to " + block.getName().getString());
        helper.succeed();
    }

    protected void assertNoteBlockInstrument(GameTestHelper helper, Block block, NoteBlockInstrument instrument) {
        helper.setBlock(POS, block);

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack itemStack = new ItemStack(Items.NOTE_BLOCK);
        player.setItemInHand(InteractionHand.MAIN_HAND, itemStack);
        helper.placeAt(player, itemStack, POS, Direction.UP);

        helper.assertBlockProperty(POS.above(), NoteBlock.INSTRUMENT, instrument);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadLogIgnitedByLava(GameTestHelper helper) {
        assertIgnitedByLava(helper, block("undead_log"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadLogStrippedIgnitedByLava(GameTestHelper helper) {
        assertIgnitedByLava(helper, block("undead_log_stripped"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadWoodIgnitedByLava(GameTestHelper helper) {
        assertIgnitedByLava(helper, block("undead_wood"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadWoodStrippedIgnitedByLava(GameTestHelper helper) {
        assertIgnitedByLava(helper, block("undead_wood_stripped"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadPlanksIgnitedByLava(GameTestHelper helper) {
        assertIgnitedByLava(helper, block("undead_planks"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadPlanksStairsIgnitedByLava(GameTestHelper helper) {
        assertIgnitedByLava(helper, block("undead_planks_stairs"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadSlabIgnitedByLava(GameTestHelper helper) {
        assertIgnitedByLava(helper, block("undead_slab"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadFenceIgnitedByLava(GameTestHelper helper) {
        assertIgnitedByLava(helper, block("undead_fence"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadFenceGateIgnitedByLava(GameTestHelper helper) {
        assertIgnitedByLava(helper, block("undead_fence_gate"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadLogNoteBlockInstrument(GameTestHelper helper) {
        assertNoteBlockInstrument(helper, block("undead_log"), NoteBlockInstrument.BASS);
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadPlanksNoteBlockInstrument(GameTestHelper helper) {
        assertNoteBlockInstrument(helper, block("undead_planks"), NoteBlockInstrument.BASS);
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadSlabNoteBlockInstrument(GameTestHelper helper) {
        assertNoteBlockInstrument(helper, block("undead_slab"), NoteBlockInstrument.BASS);
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testUndeadFenceGateOpenNotReplacedByLavaBucket(GameTestHelper helper) {
        helper.setBlock(POS.below(), Blocks.STONE);
        helper.setBlock(POS, block("undead_fence_gate").defaultBlockState().setValue(FenceGateBlock.OPEN, true));
        helper.setBlock(POS.west(), Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        DispenserBlockEntity dispenser = helper.getBlockEntity(POS.west());
        dispenser.setItem(0, new ItemStack(Items.LAVA_BUCKET));
        helper.setBlock(POS.west(2), Blocks.REDSTONE_BLOCK);

        helper.runAfterDelay(20, () -> {
            helper.assertBlockPresent(block("undead_fence_gate"), POS);
            helper.succeed();
        });
    }

}
