package fr.crystalium.client;

import fr.crystalium.menu.AbstractMachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Écran commun des machines : flamme (176,0 14x14) et flèche (176,14 24x16) dans la texture. */
public class MachineScreen<T extends AbstractMachineMenu> extends AbstractContainerScreen<T> {
    private final ResourceLocation texture;
    private final int flameX, flameY, arrowX, arrowY;

    public MachineScreen(T menu, Inventory inv, Component title, String texture, int flameX, int flameY, int arrowX, int arrowY) {
        super(menu, inv, title);
        this.texture = new ResourceLocation("crystalium", "textures/gui/" + texture + ".png");
        this.flameX = flameX;
        this.flameY = flameY;
        this.arrowX = arrowX;
        this.arrowY = arrowY;
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        g.blit(texture, x, y, 0, 0, imageWidth, imageHeight);
        if (menu.isLit()) {
            int k = menu.getBurnProgress(13);
            g.blit(texture, x + flameX, y + flameY + 12 - k, 176, 12 - k, 14, k + 1);
        }
        int l = menu.getWorkProgress(24);
        g.blit(texture, x + arrowX, y + arrowY, 176, 14, l + 1, 16);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
