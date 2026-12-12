package org.cyclops.evilcraft.item;

import com.google.common.collect.Lists;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import org.cyclops.cyclopscore.helper.IModHelpers;
import org.cyclops.cyclopscore.inventory.InventoryLocationPlayer;
import org.cyclops.cyclopscore.inventory.ItemLocation;
import org.cyclops.cyclopscore.inventory.NBTSimpleInventoryItemHeld;
import org.cyclops.cyclopscore.inventory.NBTSimpleInventoryItemStack;
import org.cyclops.cyclopscore.inventory.container.NamedContainerProviderItem;
import org.cyclops.evilcraft.core.item.ItemBloodContainer;
import org.cyclops.evilcraft.inventory.container.ContainerPrimedPendant;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

/**
 * One potion can be inserted to continuously apply it to the player.
 * @author rubensworks
 *
 */
public class ItemPrimedPendant extends ItemBloodContainer {

    private static final int TICK_MODULUS = IModHelpers.get().getMinecraftHelpers().getSecondInTicks() / 2;

    public ItemPrimedPendant(Item.Properties properties) {
        super(properties, ItemPrimedPendantConfig.capacity);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        super.appendHoverText(itemStack, context, tooltipDisplay, tooltipAdder, flag);
        ItemStack potionStack = getPotionStack(itemStack);
        if(!potionStack.isEmpty()) {
            PotionContents contents = potionStack.get(DataComponents.POTION_CONTENTS);
            if (contents != null) {
                List<MobEffectInstance> potionEffects = contents.customEffects();
                for (MobEffectInstance potionEffect : potionEffects) {
                    MutableComponent textComponent = Component.translatable(super.getDescriptionId() + ".potion",
                            Component.translatable(potionEffect.getDescriptionId()),
                            Component.translatable("enchantment.level." + (potionEffect.getAmplifier() + 1)));
                    Double multiplier = ItemPrimedPendantConfig.getMultiplier(potionEffect.getEffect());
                    if (multiplier != null && multiplier < 0) {
                        textComponent.withStyle(ChatFormatting.STRIKETHROUGH);
                    }
                    tooltipAdder.accept(textComponent);
                }
            }
        }
    }

    @Override
    public void inventoryTick(ItemStack itemStack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if(entity instanceof Player player && level.getGameTime() % TICK_MODULUS == 0) {
            ItemStack potionStack = getPotionStack(itemStack);
            if(!potionStack.isEmpty()) {
                PotionContents contents = potionStack.get(DataComponents.POTION_CONTENTS);
                if (contents != null) {
                    List<MobEffectInstance> potionEffects = Lists.newArrayList(contents.customEffects());
                    contents.potion().ifPresent(potionHolder -> {
                        Potion potion = potionHolder.value();
                        potionEffects.addAll(potion.getEffects());
                    });
                    for (MobEffectInstance potionEffect : potionEffects) {
                        int toDrain = ItemPrimedPendantConfig.usage * (potionEffect.getAmplifier() + 1);
                        Double multiplier = ItemPrimedPendantConfig.getMultiplier(potionEffect.getEffect());
                        if (multiplier != null) {
                            toDrain *= multiplier;
                        }
                        if ((multiplier == null || multiplier >= 0) && canConsume(toDrain, itemStack, player)) {
                            player.addEffect(
                                    new MobEffectInstance(potionEffect.getEffect(), TICK_MODULUS * 27, potionEffect.getAmplifier(),
                                            potionEffect.isAmbient(), true));
                            consume(toDrain, itemStack, player);
                        }
                    }
                }
            }
        }
        super.inventoryTick(itemStack, level, entity, slot);
    }

    public boolean hasPotionStack(ItemStack itemStack) {
        return !getPotionStack(itemStack).isEmpty();
    }

    public ItemStack getPotionStack(ItemStack itemStack) {
        Container inventory = getSupplementaryInventory(ItemAccess.forStack(itemStack));
        return inventory.getItem(0);
    }

    @Override
    public boolean isFoil(ItemStack itemStack) {
        return hasPotionStack(itemStack);
    }

    /**
     * Get the supplementary inventory of the item.
     * @param player The player using the item.
     * @param itemLocation The item location.
     * @return The inventory.
     */
    public Container getSupplementaryInventory(Player player, ItemLocation itemLocation) {
        return new NBTSimpleInventoryItemHeld(player, itemLocation, 1, 64, "inventoryItem");
    }

    /**
     * Get the supplementary inventory of the item.
     * @param itemAccess The item access.
     * @return The inventory.
     */
    public Container getSupplementaryInventory(ItemAccess itemAccess) {
        return new NBTSimpleInventoryItemStack(itemAccess, 1, 64, "inventoryItem");
    }

    // --- TODO: copy of ItemGui methods, clean this up future

    @Nullable
    public MenuProvider getContainer(Level world, Player playerEntity, ItemLocation itemLocation) {
        return new NamedContainerProviderItem(itemLocation,
                itemLocation.getItemStack(playerEntity).getHoverName(), ContainerPrimedPendant::new);
    }

    public Class<? extends AbstractContainerMenu> getContainerClass(Level world, Player playerEntity, ItemStack itemStack) {
        return ContainerPrimedPendant.class;
    }

    public boolean onDroppedByPlayer(ItemStack itemstack, Player player) {
        if (!itemstack.isEmpty() && player instanceof ServerPlayer && player.containerMenu != null && player.containerMenu.getClass() == this.getContainerClass(player.level(), player, itemstack)) {
            player.closeContainer();
        }

        return super.onDroppedByPlayer(itemstack, player);
    }

    public void openScreenForItemIndex(Level world, ServerPlayer player, ItemLocation itemLocation) {
        if (!world.isClientSide()) {
            MenuProvider containerProvider = this.getContainer(world, player, itemLocation);
            if (containerProvider != null) {
                IModHelpers.get().getMinecraftHelpers().openMenu(player, containerProvider, (packetBuffer) -> {
                    this.writeExtraGuiData(packetBuffer, world, player, itemLocation);
                });
                Stat<Identifier> openStat = this.getOpenStat();
                if (openStat != null) {
                    player.awardStat(openStat);
                }
            }
        }

    }

    public void writeExtraGuiData(FriendlyByteBuf packetBuffer, Level world, ServerPlayer player,
                                  ItemLocation itemLocation) {
        ItemLocation.writeToPacketBuffer(packetBuffer, itemLocation);
    }

    @Nullable
    protected Stat<Identifier> getOpenStat() {
        return null;
    }

    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (player instanceof FakePlayer) {
            return InteractionResult.FAIL;
        } else {
            if (player instanceof ServerPlayer) {
                openScreenForItemIndex(world, (ServerPlayer) player, InventoryLocationPlayer.getInstance().handToLocation(player, hand, player.getInventory().getSelectedSlot()));
            }

            return InteractionResult.SUCCESS.heldItemTransformedTo(itemStack);
        }
    }

}
