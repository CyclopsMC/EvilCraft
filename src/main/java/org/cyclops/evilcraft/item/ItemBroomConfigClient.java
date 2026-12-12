package org.cyclops.evilcraft.item;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import org.cyclops.cyclopscore.config.extendedconfig.ItemClientConfig;
import org.cyclops.cyclopscore.config.extendedconfig.ItemConfigCommon;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;
import org.cyclops.evilcraft.client.render.model.ItemModelBroom;

/**
 * @author rubensworks
 */
public class ItemBroomConfigClient extends ItemClientConfig<ModBaseNeoForge<?>> {
    public ItemBroomConfigClient(ItemConfigCommon<ModBaseNeoForge<?>> itemConfig) {
        super(itemConfig);
        itemConfig.getMod().getConfigHandler().registerToRegistry(BuiltInClientRegistries.ITEM_MODEL_TYPE, ItemModelBroom.Unbaked.ID, () -> ItemModelBroom.Unbaked.MAP_CODEC);
    }
}
