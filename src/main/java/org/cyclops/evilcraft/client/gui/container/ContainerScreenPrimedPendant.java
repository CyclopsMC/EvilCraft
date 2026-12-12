package org.cyclops.evilcraft.client.gui.container;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.cyclops.cyclopscore.client.gui.container.ContainerScreenExtended;
import org.cyclops.evilcraft.Reference;
import org.cyclops.evilcraft.inventory.container.ContainerPrimedPendant;
import org.cyclops.evilcraft.item.ItemPrimedPendant;

/**
 * GUI for the {@link ItemPrimedPendant}.
 * @author rubensworks
 *
 */
public class ContainerScreenPrimedPendant extends ContainerScreenExtended<ContainerPrimedPendant> {

    private static final int TEXTUREHEIGHT = 165;

    public ContainerScreenPrimedPendant(ContainerPrimedPendant container, Inventory inventory, Component title) {
        super(container, inventory, title);
    }

    @Override
    public Identifier constructGuiTexture() {
        return Identifier.fromNamespaceAndPath(Reference.MOD_ID, Reference.TEXTURE_PATH_GUI + "primed_pendant_gui.png");
    }

    @Override
    protected int getBaseYSize() {
        return TEXTUREHEIGHT;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics) {
        int x = guiGraphics.mouseX();
        int y = guiGraphics.mouseY();
        // super.drawGuiContainerForegroundLayer(matrixStack, x, y);
        ItemStack itemStack = container.getItemStack(getMinecraft().player);
        guiGraphics.text(this.font, itemStack.getHoverName(), 28, 6, 4210752, false);
    }

}
