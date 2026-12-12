package org.cyclops.evilcraft.block;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import org.cyclops.cyclopscore.config.extendedconfig.BlockClientConfig;
import org.cyclops.cyclopscore.config.extendedconfig.BlockConfigCommon;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;
import org.cyclops.evilcraft.client.render.blockentity.RenderItemStackBlockEntityBoxOfEternalClosure;
import org.cyclops.evilcraft.client.render.model.ItemModelBoxOfEternalClosure;
import org.cyclops.evilcraft.client.render.model.ModelBoxOfEternalClosureBaked;

/**
 * @author rubensworks
 */
public class BlockBoxOfEternalClosureConfigClient extends BlockClientConfig<ModBaseNeoForge<?>> {
    public BlockBoxOfEternalClosureConfigClient(BlockConfigCommon<ModBaseNeoForge<?>> blockConfig) {
        super(blockConfig);
        blockConfig.getMod().getConfigHandler().registerToRegistry(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, blockConfig.getResourceKey().identifier(), () -> RenderItemStackBlockEntityBoxOfEternalClosure.Unbaked.MAP_CODEC);
        blockConfig.getMod().getConfigHandler().registerToRegistry(BuiltInClientRegistries.ITEM_MODEL_TYPE, ItemModelBoxOfEternalClosure.Unbaked.ID, () -> ItemModelBoxOfEternalClosure.Unbaked.MAP_CODEC);
        blockConfig.getMod().getConfigHandler().registerToRegistry(NeoForgeClientRegistries.BLOCK_STATE_MODEL_TYPE, ModelBoxOfEternalClosureBaked.Unbaked.ID, () -> ModelBoxOfEternalClosureBaked.Unbaked.CODEC);
    }
}
