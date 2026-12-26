package org.cyclops.evilcraft.client.gui.container;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.cyclops.cyclopscore.infobook.InfoSection;
import org.cyclops.cyclopscore.infobook.ScreenInfoBook;
import org.cyclops.evilcraft.Reference;
import org.cyclops.evilcraft.RegistryEntries;
import org.cyclops.evilcraft.infobook.OriginsOfDarknessBook;
import org.cyclops.evilcraft.inventory.container.ContainerOriginsOfDarkness;

/**
 * Gui for the Origins of Darkness book.
 * @author rubensworks
 */
public class ContainerScreenOriginsOfDarkness extends ScreenInfoBook<ContainerOriginsOfDarkness> {

    public static final int X_OFFSET_OUTER = 20;
    public static final int X_OFFSET_INNER = 7;

    private static final int TEXTURE_PAGE_WIDTH = 142;
    private static final int TEXTURE_PAGE_HEIGHT = 180;
    private static final int MAX_PAGE_WIDTH = 220;
    private static final int MAX_HEIGHT = 252;
    private static final int MARGIN = 4;
    private static final int FOOTER_HEIGHT = 26;
    private static final int FOOTNOTE_MARGIN = 28;
    private static final int COLOR_SECONDARY = 0xFF8C7F76;

    public ContainerScreenOriginsOfDarkness(ContainerOriginsOfDarkness container, Inventory playerInventory, Component title) {
        super(container, playerInventory, title, OriginsOfDarknessBook.getInstance());
    }

    @Override
    protected ResourceLocation constructGuiTexture() {
        return ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, Reference.TEXTURE_PATH_GUI + "origins_of_darkness_gui.png");
    }

    @Override
    protected int getGuiWidth() {
        return getPageWidth() * 2 - 1;
    }

    @Override
    protected int getGuiHeight() {
        return Math.clamp(this.height - 16, TEXTURE_PAGE_HEIGHT, MAX_HEIGHT);
    }

    @Override
    protected int getPageWidth() {
        return Math.clamp(this.width / 2 - MARGIN, TEXTURE_PAGE_WIDTH, MAX_PAGE_WIDTH);
    }

    @Override
    protected int getTexturePageWidth() {
        return TEXTURE_PAGE_WIDTH;
    }

    @Override
    protected int getTexturePageHeight() {
        return TEXTURE_PAGE_HEIGHT;
    }

    @Override
    protected int[] getPageTextureInsets() {
        // The parchment between these edges is flat enough to be repeated
        return new int[]{60, 81, 44, 88};
    }

    @Override
    protected int getPageYOffset() {
        return 26;
    }

    @Override
    protected int getMaxLines(int lineHeight) {
        return (getGuiHeight() - getPageYOffset() - FOOTER_HEIGHT) / lineHeight;
    }

    @Override
    protected int getLinkOffsetY() {
        return 0;
    }

    @Override
    protected int getPrevNextOffsetX() {
        // Keeps the buttons clear of the buttons that JEI places in the corners of the window
        return -4;
    }

    @Override
    protected boolean hasBreadcrumbs() {
        return true;
    }

    @Override
    protected int getBreadcrumbOffsetY() {
        // Below the button that opens the web page
        return 12;
    }

    @Override
    protected int getSecondaryTextColor() {
        return COLOR_SECONDARY;
    }

    @Override
    protected int getOffsetXForPageBase(int page) {
        return page == 0 ? X_OFFSET_OUTER : X_OFFSET_INNER;
    }

    @Override
    protected int getFootnoteOffsetY() {
        return -16;
    }

    @Override
    public void drawPageFootnote(GuiGraphics guiGraphics, InfoSection section, int x, int y, int width, int page) {
        // Leaves room for the buttons to the previous and next page
        super.drawPageFootnote(guiGraphics, section, x + FOOTNOTE_MARGIN, y, width - 2 * FOOTNOTE_MARGIN, page);
    }

    @Override
    public void playPageFlipSound(SoundManager soundHandler) {
        soundHandler.play(SimpleSoundInstance.forUI(RegistryEntries.SOUNDEVENT_EFFECT_PAGE_FLIPSINGLE.get(), 1.0F));
    }

    @Override
    public void playPagesFlipSound(SoundManager soundHandler) {
        soundHandler.play(SimpleSoundInstance.forUI(RegistryEntries.SOUNDEVENT_EFFECT_PAGE_FLIPMULTIPLE.get(), 1.0F));
    }
}
