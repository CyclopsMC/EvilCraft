package org.cyclops.evilcraft.block;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import org.cyclops.cyclopscore.config.extendedconfig.BlockClientConfig;
import org.cyclops.cyclopscore.config.extendedconfig.BlockConfigCommon;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;
import org.cyclops.evilcraft.client.render.model.ItemModelEntangledChalice;
import org.cyclops.evilcraft.client.render.model.ModelEntangledChaliceBaked;

/**
 * @author rubensworks
 */
public class BlockEntangledChaliceConfigClient extends BlockClientConfig<ModBaseNeoForge<?>> {
    public BlockEntangledChaliceConfigClient(BlockConfigCommon<ModBaseNeoForge<?>> blockConfig) {
        super(blockConfig);
        blockConfig.getMod().getConfigHandler().registerToRegistry(BuiltInClientRegistries.ITEM_MODEL_TYPE, ItemModelEntangledChalice.Unbaked.ID, () -> ItemModelEntangledChalice.Unbaked.MAP_CODEC);
        blockConfig.getMod().getConfigHandler().registerToRegistry(NeoForgeClientRegistries.BLOCK_STATE_MODEL_TYPE, ModelEntangledChaliceBaked.Unbaked.ID, () -> ModelEntangledChaliceBaked.Unbaked.CODEC);
    }
}
