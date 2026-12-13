package org.cyclops.evilcraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import org.cyclops.cyclopscore.gametest.GameTest;
import org.cyclops.evilcraft.Reference;
import org.cyclops.evilcraft.RegistryEntries;
import org.cyclops.evilcraft.blockentity.BlockEntityDarkTank;
import org.cyclops.evilcraft.item.ItemBloodExtractorConfig;

import java.util.List;

public class GameTestsRecipes {

    public static final String TEMPLATE_EMPTY = Reference.MOD_ID + ":empty10";
    public static final BlockPos POS = BlockPos.ZERO.offset(2, 1, 2);

    protected static ItemStack findItem(GameTestHelper helper, Item item) {
        ItemStack itemStack = helper.findEntities(EntityTypes.ITEM, Vec3.atBottomCenterOf(POS), 10).stream()
                .filter(i -> i.getItem().getItem() == item)
                .findFirst()
                .map(i -> i.getItem())
                .orElse(null);
        if (itemStack == null) {
            throw new GameTestAssertException(Component.literal("Could not find a blood extractor item in the world"), (int) helper.getTick());
        }
        return itemStack;
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testRecipesCombineBloodExtractorsEmpty(GameTestHelper helper) {
        // Set crafter
        helper.setBlock(POS, Blocks.CRAFTER);
        CrafterBlockEntity crafter = helper.getBlockEntity(POS, CrafterBlockEntity.class);
        helper.setBlock(POS.north(), Blocks.REDSTONE_TORCH);

        // Set recipe
        crafter.setItem(0, new ItemStack(RegistryEntries.ITEM_BLOOD_EXTRACTOR));
        crafter.setItem(1, new ItemStack(RegistryEntries.ITEM_BLOOD_EXTRACTOR));

        helper.succeedWhen(() -> {
            ItemStack result = findItem(helper, RegistryEntries.ITEM_BLOOD_EXTRACTOR.get());
            helper.assertValueEqual(result.getItem(), RegistryEntries.ITEM_BLOOD_EXTRACTOR.get(), Component.literal("Result item is incorrect"));
            helper.assertValueEqual(result.get(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_CAPACITY), ItemBloodExtractorConfig.containerSize * 2, Component.literal("Result item capacity is incorrect"));
            helper.assertTrue(result.get(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_FLUID_CONTENT) == null, Component.literal("Result item fluid content is incorrect"));
        });
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testRecipesCombineBloodExtractorsFilled(GameTestHelper helper) {
        // Set crafter
        helper.setBlock(POS, Blocks.CRAFTER);
        CrafterBlockEntity crafter = helper.getBlockEntity(POS, CrafterBlockEntity.class);
        helper.setBlock(POS.north(), Blocks.REDSTONE_TORCH);

        // Set recipe
        crafter.setItem(0, new ItemStack(RegistryEntries.ITEM_BLOOD_EXTRACTOR));
        crafter.setItem(1, new ItemStack(RegistryEntries.ITEM_BLOOD_EXTRACTOR));

        // Add some blood
        crafter.getItem(0).set(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_FLUID_CONTENT, SimpleFluidContent.copyOf(new FluidStack(RegistryEntries.FLUID_BLOOD, 1000)));
        crafter.getItem(1).set(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_FLUID_CONTENT, SimpleFluidContent.copyOf(new FluidStack(RegistryEntries.FLUID_BLOOD, 1000)));

        helper.succeedWhen(() -> {
            ItemStack result = findItem(helper, RegistryEntries.ITEM_BLOOD_EXTRACTOR.get());
            helper.assertValueEqual(result.getItem(), RegistryEntries.ITEM_BLOOD_EXTRACTOR.get(), Component.literal("Result item is incorrect"));
            helper.assertValueEqual(result.get(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_CAPACITY), ItemBloodExtractorConfig.containerSize * 2, Component.literal("Result item capacity is incorrect"));
            helper.assertValueEqual(result.get(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_FLUID_CONTENT).getAmount(), 2000, Component.literal("Result item fluid content is incorrect"));
        });
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testRecipesCombineDarkTanksEmpty(GameTestHelper helper) {
        // Set crafter
        helper.setBlock(POS, Blocks.CRAFTER);
        CrafterBlockEntity crafter = helper.getBlockEntity(POS, CrafterBlockEntity.class);
        helper.setBlock(POS.north(), Blocks.REDSTONE_TORCH);

        // Set recipe
        crafter.setItem(0, new ItemStack(RegistryEntries.ITEM_DARK_TANK));
        crafter.setItem(1, new ItemStack(RegistryEntries.ITEM_DARK_TANK));

        helper.succeedWhen(() -> {
            ItemStack result = findItem(helper, RegistryEntries.ITEM_DARK_TANK.get());
            helper.assertValueEqual(result.getItem(), RegistryEntries.ITEM_DARK_TANK.get(), Component.literal("Result item is incorrect"));
            helper.assertValueEqual(result.get(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_CAPACITY), BlockEntityDarkTank.BASE_CAPACITY * 2, Component.literal("Result item capacity is incorrect"));
            helper.assertTrue(result.get(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_FLUID_CONTENT) == null, Component.literal("Result item fluid content is incorrect"));
        });
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testRecipesCombineDarkTanksFilled(GameTestHelper helper) {
        // Set crafter
        helper.setBlock(POS, Blocks.CRAFTER);
        CrafterBlockEntity crafter = helper.getBlockEntity(POS, CrafterBlockEntity.class);
        helper.setBlock(POS.north(), Blocks.REDSTONE_TORCH);

        // Set recipe
        crafter.setItem(0, new ItemStack(RegistryEntries.ITEM_DARK_TANK));
        crafter.setItem(1, new ItemStack(RegistryEntries.ITEM_DARK_TANK));

        // Add some blood
        crafter.getItem(0).set(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_FLUID_CONTENT, SimpleFluidContent.copyOf(new FluidStack(RegistryEntries.FLUID_BLOOD, 1000)));
        crafter.getItem(1).set(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_FLUID_CONTENT, SimpleFluidContent.copyOf(new FluidStack(RegistryEntries.FLUID_BLOOD, 1000)));

        helper.succeedWhen(() -> {
            ItemStack result = findItem(helper, RegistryEntries.ITEM_DARK_TANK.get());
            helper.assertValueEqual(result.getItem(), RegistryEntries.ITEM_DARK_TANK.get(), Component.literal("Result item is incorrect"));
            helper.assertValueEqual(result.get(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_CAPACITY), BlockEntityDarkTank.BASE_CAPACITY * 2, Component.literal("Result item capacity is incorrect"));
            helper.assertValueEqual(result.get(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_FLUID_CONTENT).getAmount(), 2000, Component.literal("Result item fluid content is incorrect"));
        });
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testRecipeClearDarkTank(GameTestHelper helper) {
        // Set crafter
        helper.setBlock(POS, Blocks.CRAFTER);
        CrafterBlockEntity crafter = helper.getBlockEntity(POS, CrafterBlockEntity.class);
        helper.setBlock(POS.north(), Blocks.REDSTONE_TORCH);

        // Set recipe
        crafter.setItem(0, new ItemStack(RegistryEntries.ITEM_DARK_TANK));
        crafter.getItem(0).set(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_FLUID_CONTENT,
                SimpleFluidContent.copyOf(new FluidStack(RegistryEntries.FLUID_BLOOD, 1000)));

        helper.succeedWhen(() -> {
            ItemStack result = findItem(helper, RegistryEntries.ITEM_DARK_TANK.get());
            helper.assertValueEqual(result.getItem(), RegistryEntries.ITEM_DARK_TANK.get(), "Result item is incorrect");
            helper.assertTrue(result.get(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_FLUID_CONTENT) == null,
                    "Result item fluid content is incorrect");
        });
    }

    protected static ItemStack assembleWithinTransaction(GameTestHelper helper, CraftingInput input) {
        ServerLevel level = helper.getLevel();
        CraftingRecipe recipe = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                .orElseThrow(() -> new GameTestAssertException(Component.literal("No recipe found"), (int) helper.getTick()))
                .value();
        // Callers such as hopper extraction may already hold a transaction while assembling.
        try (var tx = Transaction.openRoot()) {
            return recipe.assemble(input);
        }
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testRecipeCombineBloodExtractorsWithinTransaction(GameTestHelper helper) {
        ItemStack result = assembleWithinTransaction(helper, CraftingInput.of(2, 1, List.of(
                new ItemStack(RegistryEntries.ITEM_BLOOD_EXTRACTOR), new ItemStack(RegistryEntries.ITEM_BLOOD_EXTRACTOR))));
        helper.assertValueEqual(result.getItem(), RegistryEntries.ITEM_BLOOD_EXTRACTOR.get(), "Result item is incorrect");
        helper.assertValueEqual(result.get(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_CAPACITY), ItemBloodExtractorConfig.containerSize * 2, "Result item capacity is incorrect");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testRecipeCombineDarkTanksWithinTransaction(GameTestHelper helper) {
        ItemStack result = assembleWithinTransaction(helper, CraftingInput.of(2, 1, List.of(
                new ItemStack(RegistryEntries.ITEM_DARK_TANK), new ItemStack(RegistryEntries.ITEM_DARK_TANK))));
        helper.assertValueEqual(result.getItem(), RegistryEntries.ITEM_DARK_TANK.get(), "Result item is incorrect");
        helper.assertValueEqual(result.get(org.cyclops.cyclopscore.RegistryEntries.COMPONENT_CAPACITY), BlockEntityDarkTank.BASE_CAPACITY * 2, "Result item capacity is incorrect");
        helper.succeed();
    }

    protected static CraftingInput entangledChaliceInput(ItemStack center) {
        ItemStack gold = new ItemStack(Items.GOLD_INGOT);
        ItemStack tear = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("evilcraft:corrupted_tear")));
        ItemStack gem = new ItemStack(RegistryEntries.ITEM_DARK_GEM);
        return CraftingInput.of(3, 3, List.of(
                gold, tear, gold,
                gem, center, gem,
                gold, gold, gold));
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testRecipeEntangledChaliceNewWithinTransaction(GameTestHelper helper) {
        ItemStack result = assembleWithinTransaction(helper, entangledChaliceInput(new ItemStack(Items.GOLD_INGOT)));
        helper.assertValueEqual(result.getItem(), RegistryEntries.ITEM_ENTANGLED_CHALICE.get(), "Result item is incorrect");
        helper.assertValueEqual(result.getCount(), 2, "Result count is incorrect");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testRecipeEntangledChaliceCopyWithinTransaction(GameTestHelper helper) {
        ItemStack chalice = new ItemStack(RegistryEntries.ITEM_ENTANGLED_CHALICE);
        chalice.set(RegistryEntries.COMPONENT_WORLD_SHARED_TANK_ID, "gametest");
        ItemStack result = assembleWithinTransaction(helper, entangledChaliceInput(chalice));
        helper.assertValueEqual(result.getItem(), RegistryEntries.ITEM_ENTANGLED_CHALICE.get(), "Result item is incorrect");
        helper.assertValueEqual(result.getCount(), 2, "Result count is incorrect");
        helper.assertValueEqual(result.get(RegistryEntries.COMPONENT_WORLD_SHARED_TANK_ID), "gametest", "Result tank id is incorrect");
        helper.succeed();
    }

}
