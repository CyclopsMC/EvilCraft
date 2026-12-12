package org.cyclops.evilcraft.block;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import org.cyclops.cyclopscore.config.extendedconfig.BlockClientConfig;
import org.cyclops.cyclopscore.config.extendedconfig.BlockConfigCommon;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;
import org.cyclops.evilcraft.client.render.blockentity.RenderItemStackBlockEntityBloodChest;

/**
 * @author rubensworks
 */
public class BlockBloodChestConfigClient extends BlockClientConfig<ModBaseNeoForge<?>>  {
    public BlockBloodChestConfigClient(BlockConfigCommon<ModBaseNeoForge<?>> blockConfig) {
        super(blockConfig);
        blockConfig.getMod().getConfigHandler().registerToRegistry(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, blockConfig.getResourceKey().identifier(), () -> RenderItemStackBlockEntityBloodChest.Unbaked.MAP_CODEC);
    }
}
