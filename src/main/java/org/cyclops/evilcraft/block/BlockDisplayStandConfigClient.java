package org.cyclops.evilcraft.block;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import org.cyclops.cyclopscore.config.extendedconfig.BlockClientConfig;
import org.cyclops.cyclopscore.config.extendedconfig.BlockConfigCommon;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;
import org.cyclops.evilcraft.client.render.model.ItemModelDisplayStand;
import org.cyclops.evilcraft.client.render.model.ModelDisplayStandBaked;

/**
 * Config for the {@link BlockDisplayStand}.
 * @author rubensworks
 *
 */
public class BlockDisplayStandConfigClient extends BlockClientConfig<ModBaseNeoForge<?>> {
    public BlockDisplayStandConfigClient(BlockConfigCommon<ModBaseNeoForge<?>> blockConfig) {
        super(blockConfig);
        blockConfig.getMod().getConfigHandler().registerToRegistry(BuiltInClientRegistries.ITEM_MODEL_TYPE, ItemModelDisplayStand.Unbaked.ID, () -> ItemModelDisplayStand.Unbaked.MAP_CODEC);
        blockConfig.getMod().getConfigHandler().registerToRegistry(NeoForgeClientRegistries.BLOCK_STATE_MODEL_TYPE, ModelDisplayStandBaked.Unbaked.ID, () -> ModelDisplayStandBaked.Unbaked.CODEC);
    }
}
