package org.cyclops.evilcraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.cyclops.evilcraft.Reference;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public class GameTestsObscuredGlass {

    public static final String TEMPLATE_EMPTY = "empty10";
    public static final BlockPos POS = BlockPos.ZERO.offset(2, 1, 2);

    protected Block glass() {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "obscured_glass"));
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testObscuredGlassDoesNotSuffocate(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(POS.offset(-1, -1, -1), POS.offset(1, 2, 1))) {
            helper.setBlock(pos, glass());
        }
        Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, POS);

        helper.runAfterDelay(40, () -> {
            helper.assertFalse(pig.isInWall(), "Pig is in a wall of obscured glass");
            helper.assertFalse(helper.getBlockState(POS).isViewBlocking(helper.getLevel(), helper.absolutePos(POS)), "Obscured glass is view blocking");
            helper.assertValueEqual(pig.getHealth(), pig.getMaxHealth(), "Pig health inside obscured glass");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testObscuredGlassDoesNotConductRedstone(GameTestHelper helper) {
        helper.setBlock(POS.east(), glass());
        helper.setBlock(POS.east(2), Blocks.REDSTONE_LAMP);
        helper.setBlock(POS.below(), Blocks.STONE);
        helper.setBlock(POS, Blocks.REPEATER.defaultBlockState().setValue(RepeaterBlock.FACING, Direction.WEST));
        helper.setBlock(POS.west(), Blocks.REDSTONE_BLOCK);

        helper.runAfterDelay(20, () -> {
            helper.assertBlockProperty(POS, RepeaterBlock.POWERED, true);
            helper.assertBlockProperty(POS.east(2), RedstoneLampBlock.LIT, false);
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE_EMPTY, timeoutTicks = 100)
    public void testObscuredGlassSpawnRules(GameTestHelper helper) {
        helper.setBlock(POS, glass());
        BlockPos spawnPos = helper.absolutePos(POS.above());

        helper.assertFalse(SpawnPlacements.isSpawnPositionOk(EntityType.ZOMBIE, helper.getLevel(), spawnPos), "Zombies can spawn on obscured glass");
        helper.succeed();
    }

}
