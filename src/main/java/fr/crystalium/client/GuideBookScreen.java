package fr.crystalium.client;

import fr.crystalium.guide.RecipeBookData;
import fr.crystalium.guide.RecipeBookData.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Livre de recettes : à gauche tous les items du mod qui ont une recette, à droite la (les) recette(s) de
 * l'item choisi. Clic sur un ingrédient = aller à sa recette, clic droit = retour.
 * Purement client et en lecture seule : rien n'est envoyé au serveur.
 */
public class GuideBookScreen extends Screen {
    private static final int W = 336, H = 212, COLS = 8, ROWS = 9;
    private static final int BG = 0xF0202830, BORDER = 0xFF27B9C4, SLOT = 0xFF8B8B8B, SLOT_IN = 0xFF373737;

    private final LinkedHashMap<Item, List<Entry>> data;
    private final List<Item> items;
    private final Deque<Item> history = new ArrayDeque<>();
    private Item selected;
    private int recipeIndex;
    private int scroll;
    private ItemStack hovered = ItemStack.EMPTY;
    private final List<Hit> hits = new ArrayList<>();

    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mx, double my) { return mx >= x && my >= y && mx < x + w && my < y + h; }
    }

    public static void open() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        mc.setScreen(new GuideBookScreen(RecipeBookData.collect(mc.level.getRecipeManager(), mc.level.registryAccess())));
    }

    public GuideBookScreen(LinkedHashMap<Item, List<Entry>> data) {
        super(Component.translatable("guide.crystalium.title"));
        this.data = data;
        this.items = new ArrayList<>(data.keySet());
        this.selected = items.isEmpty() ? null : items.get(0);
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        hits.clear();
        hovered = ItemStack.EMPTY;
        int l = left(), t = top();
        g.fill(l - 1, t - 1, l + W + 1, t + H + 1, BORDER);
        g.fill(l, t, l + W, t + H, BG);
        g.drawString(font, title, l + 8, t + 7, 0xFF7FF0EA, false);
        g.fill(l + 158, t + 20, l + 159, t + H - 8, 0xFF3A4A55);

        // --- grille des items ---
        int maxScroll = Math.max(0, (items.size() + COLS - 1) / COLS - ROWS);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int idx = (row + scroll) * COLS + col;
                if (idx >= items.size()) break;
                Item item = items.get(idx);
                int x = l + 8 + col * 18, y = t + 22 + row * 20;
                if (item == selected) g.fill(x - 1, y - 1, x + 17, y + 17, BORDER);
                drawStack(g, new ItemStack(item), x, y, mx, my);
                hits.add(new Hit(x, y, 16, 16, () -> select(item, false)));
            }
        }
        if (maxScroll > 0) {
            g.drawString(font, (scroll + 1) + "/" + (maxScroll + 1), l + 8, t + H - 12, 0xFF8899AA, false);
        }

        // --- recette ---
        int rx = l + 166;
        if (selected != null) {
            List<Entry> list = data.get(selected);
            recipeIndex = Math.floorMod(recipeIndex, list.size());
            Entry e = list.get(recipeIndex);
            g.drawString(font, new ItemStack(selected).getHoverName().copy().withStyle(ChatFormatting.BOLD), rx, t + 24, 0xFFFFFFFF, false);
            g.drawString(font, Component.translatable("guide.crystalium.kind." + e.kind().name().toLowerCase()), rx, t + 38, 0xFF7FB0FF, false);
            if (list.size() > 1) {
                int ax = l + W - 52;
                g.drawString(font, "<", ax, t + 38, 0xFFFFFFFF, false);
                g.drawString(font, (recipeIndex + 1) + "/" + list.size(), ax + 10, t + 38, 0xFFCCCCCC, false);
                g.drawString(font, ">", ax + 36, t + 38, 0xFFFFFFFF, false);
                hits.add(new Hit(ax - 3, t + 35, 11, 13, () -> recipeIndex--));
                hits.add(new Hit(ax + 33, t + 35, 11, 13, () -> recipeIndex++));
            }
            drawEntry(g, e, rx, t + 56, mx, my);
            g.drawString(font, Component.translatable("guide.crystalium.help"), rx, t + H - 22, 0xFF667788, false);
        } else {
            g.drawString(font, Component.translatable("guide.crystalium.empty"), rx, t + 40, 0xFFCCCCCC, false);
        }

        super.render(g, mx, my, partial);
        if (!hovered.isEmpty()) g.renderTooltip(font, hovered, mx, my);
    }

    private void drawEntry(GuiGraphics g, Entry e, int x, int y, int mx, int my) {
        switch (e.kind()) {
            case SHAPED, SHAPELESS -> {
                int w = e.kind() == RecipeBookData.Kind.SHAPED ? Math.max(1, e.width()) : 3;
                for (int i = 0; i < 9; i++) {
                    int sx = x + (i % 3) * 18, sy = y + (i / 3) * 18;
                    slot(g, sx, sy);
                    int col = i % 3, row = i / 3;
                    int idx = e.kind() == RecipeBookData.Kind.SHAPED ? (col < w ? row * w + col : -1) : i;
                    if (idx >= 0 && idx < e.inputs().size()) ingredient(g, e.inputs().get(idx), sx, sy, mx, my);
                }
                arrow(g, x + 60, y + 19);
                output(g, e, 0, x + 92, y + 18, mx, my);
            }
            case SMELTING, BLASTING, CRUSHING -> {
                slot(g, x + 20, y + 18);
                ingredient(g, e.inputs().get(0), x + 20, y + 18, mx, my);
                arrow(g, x + 50, y + 19);
                output(g, e, 0, x + 92, y + 18, mx, my);
            }
            case ALLOYING -> {
                slot(g, x + 4, y + 18);
                slot(g, x + 26, y + 18);
                ingredient(g, e.inputs().get(0), x + 4, y + 18, mx, my);
                ingredient(g, e.inputs().get(1), x + 26, y + 18, mx, my);
                arrow(g, x + 54, y + 19);
                output(g, e, 0, x + 92, y + 18, mx, my);
            }
            case SIFTING -> {
                slot(g, x + 4, y + 18);
                ingredient(g, e.inputs().get(0), x + 4, y + 18, mx, my);
                arrow(g, x + 30, y + 19);
                for (int i = 0; i < e.outputs().size(); i++) {
                    int ox = x + 66 + (i % 2) * 40, oy = y + (i / 2) * 32;
                    output(g, e, i, ox, oy, mx, my);
                    String pct = String.format(java.util.Locale.ROOT, "%.1f%%", e.chances()[i] * 100F);
                    g.drawString(font, pct, ox - 2, oy + 19, 0xFFE8C547, false);
                }
            }
        }
        if (e.time() > 0) {
            g.drawString(font, Component.translatable("guide.crystalium.time", String.format(java.util.Locale.ROOT, "%.1f", e.time() / 20F)),
                    x, y + 66, 0xFFAAAAAA, false);
        }
        String machine = switch (e.kind()) {
            case CRUSHING -> "block.crystalium.crusher";
            case ALLOYING -> "block.crystalium.alloy_furnace";
            case SIFTING -> "block.crystalium.sifter";
            case SMELTING -> "block.minecraft.furnace";
            case BLASTING -> "block.minecraft.blast_furnace";
            default -> "block.minecraft.crafting_table";
        };
        g.drawString(font, Component.translatable("guide.crystalium.machine", Component.translatable(machine)), x, y + 78, 0xFFAAAAAA, false);
    }

    private void output(GuiGraphics g, Entry e, int i, int x, int y, int mx, int my) {
        g.fill(x - 3, y - 3, x + 19, y + 19, BORDER);
        slot(g, x, y);
        ItemStack out = e.outputs().get(i);
        drawStack(g, out, x, y, mx, my);
        Item item = out.getItem();
        if (item != selected && data.containsKey(item)) hits.add(new Hit(x, y, 16, 16, () -> select(item, true)));
    }

    private void ingredient(GuiGraphics g, List<ItemStack> alts, int x, int y, int mx, int my) {
        if (alts.isEmpty()) return;
        ItemStack s = alts.get((int) ((System.currentTimeMillis() / 1000L) % alts.size()));
        drawStack(g, s, x, y, mx, my);
        Item item = s.getItem();
        if (data.containsKey(item) && item != selected) hits.add(new Hit(x, y, 16, 16, () -> select(item, true)));
    }

    private void drawStack(GuiGraphics g, ItemStack s, int x, int y, int mx, int my) {
        g.renderItem(s, x, y);
        g.renderItemDecorations(font, s, x, y);
        if (mx >= x && my >= y && mx < x + 16 && my < y + 16) {
            hovered = s;
            g.fill(x, y, x + 16, y + 16, 0x50FFFFFF);
        }
    }

    private void slot(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, SLOT);
        g.fill(x, y, x + 16, y + 16, SLOT_IN);
    }

    private void arrow(GuiGraphics g, int x, int y) {
        g.fill(x, y + 6, x + 18, y + 9, 0xFFCCCCCC);
        for (int i = 0; i < 6; i++) g.fill(x + 18 + i, y + 1 + i, x + 19 + i, y + 14 - i, 0xFFCCCCCC);
    }

    private void select(Item item, boolean remember) {
        if (remember && selected != null) history.push(selected);
        selected = item;
        recipeIndex = 0;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 1 && !history.isEmpty()) {
            selected = history.pop();
            recipeIndex = 0;
            return true;
        }
        if (button == 0) {
            for (Hit h : List.copyOf(hits)) {
                if (h.contains(mx, my)) {
                    h.action().run();
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (mx < left() + 158) {
            scroll -= (int) Math.signum(delta);
            return true;
        }
        if (selected != null) recipeIndex -= (int) Math.signum(delta);
        return true;
    }
}
