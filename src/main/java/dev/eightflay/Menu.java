package dev.eightflay;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;
import java.util.*;
import java.util.function.*;

public class Menu extends Screen {
    public enum Page { MAIN, PROTECT, LOOT, EFFECTS, HAND, DROP, TOTEM, COLOR }

    private record Area(int x, int y, int w, int h, DoubleConsumer action, boolean slider) {
        boolean has(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }
    private final List<Area> areas = new ArrayList<>();
    private Area dragging;
    private final Page page;
    private String search = "", hex = String.format("%06X", Config.c.accent);
    private boolean inventoryOnly = true;
    private int scroll;

    public Menu(Page page) { super(Component.literal("8flay Essentials")); this.page = page; }

    private int accent() { return 0xFF000000 | Config.c.accent; }
    private void go(Page p) { minecraft.setScreen(new Menu(p)); }

    private void box(GuiGraphics g, int x, int y, int w, int h, boolean hot) {
        g.fill(x, y, x + w, y + h, hot ? 0xD0303038 : 0xB0181820);
        int c = hot ? accent() : (accent() & 0x00FFFFFF) | 0x80000000;
        g.fill(x, y, x + w, y + 1, c); g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y, x + 1, y + h, c); g.fill(x + w - 1, y, x + w, y + h, c);
    }

    private void button(GuiGraphics g, int x, int y, int w, String text, boolean active, int mx, int my, Runnable run) {
        Area a = new Area(x, y, w, 20, v -> run.run(), false);
        areas.add(a);
        box(g, x, y, w, 20, a.has(mx, my) || active);
        g.drawCenteredString(font, text, x + w / 2, y + 6, active ? accent() : 0xFFFFFFFF);
    }

    private void slider(GuiGraphics g, int y, String name, float value, float min, float max, Consumer<Float> set) {
        int x = width / 2 - 100;
        g.drawString(font, name + ": " + String.format("%.2f", value), x, y, 0xFFFFFFFF);
        areas.add(new Area(x, y + 10, 200, 12,
                mx -> set.accept(min + (max - min) * (float) Math.clamp((mx - x) / 200.0, 0, 1)), true));
        int fill = (int) (200 * Math.clamp((value - min) / (max - min), 0, 1));
        g.fill(x, y + 14, x + 200, y + 18, 0xFF404048);
        g.fill(x, y + 14, x + fill, y + 18, accent());
        g.fill(x + fill - 2, y + 10, x + fill + 2, y + 22, 0xFFFFFFFF);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        areas.clear();
        Config c = Config.c;
        int cx = width / 2;
        g.pose().pushMatrix();
        g.pose().translate(cx, 10);
        g.pose().scale(2, 2);
        g.drawCenteredString(font, "8flay Essentials", 0, 0, accent());
        g.pose().popMatrix();
        button(g, width - 30, 8, 20, "X", false, mx, my, this::onClose);

        switch (page) {
            case MAIN -> main(g, mx, my);
            case PROTECT -> protect(g, mx, my);
            case LOOT -> button(g, cx - 100, 70, 200, "2D-Loot: " + onOff(c.flatLoot), c.flatLoot, mx, my, () -> c.flatLoot = !c.flatLoot);
            case EFFECTS -> {
                int y = 45;
                for (String name : KillEffects.TYPES.keySet()) {
                    boolean on = c.effects.contains(name);
                    button(g, cx - 100, y, 200, name + ": " + onOff(on), on, mx, my,
                            () -> { if (!c.effects.remove(name)) c.effects.add(name); });
                    y += 23;
                }
                button(g, cx - 100, y + 3, 200, "Alle aus", false, mx, my, c.effects::clear);
            }
            case HAND -> {
                slider(g, 45, "Größe", c.handScale, 0.2f, 2f, v -> c.handScale = v);
                slider(g, 73, "Links / Rechts", c.handX, -1, 1, v -> c.handX = v);
                slider(g, 101, "Unten / Oben", c.handY, -1, 1, v -> c.handY = v);
                slider(g, 129, "Nah / Fern", c.handZ, -1, 1, v -> c.handZ = v);
                button(g, cx - 100, 160, 200, "Zurücksetzen", false, mx, my, () -> { c.handScale = 1; c.handX = c.handY = c.handZ = 0; });
            }
            case DROP -> slider(g, 70, "Größe gedroppter Items", c.dropScale, 0.2f, 4f, v -> c.dropScale = v);
            case TOTEM -> slider(g, 70, "Größe der Totem-Animation", c.totemScale, 0.1f, 2f, v -> c.totemScale = v);
            case COLOR -> color(g, mx, my);
        }
        if (page != Page.MAIN) button(g, cx - 50, height - 26, 100, "Zurück", false, mx, my, () -> go(Page.MAIN));
    }

    private static String onOff(boolean b) { return b ? "AN" : "AUS"; }

    private void main(GuiGraphics g, int mx, int my) {
        String[][] tiles = {
                {"Drop Protection", "Items sperren"}, {"Dropped Loot", "2D-Darstellung"}, {"Kill Effects", "Partikel"},
                {"Handheld Item Size", "First Person"}, {"Dropped Item Scale", "Item-Größe"}, {"Totem Pop Size", "Animation"}};
        Item[] icons = {Items.CHEST, Items.MAP, Items.BLAZE_POWDER, Items.DIAMOND_SWORD, Items.EMERALD, Items.TOTEM_OF_UNDYING};
        int w = Math.min(130, (width - 30) / 3), h = 62, x0 = width / 2 - (3 * w + 10) / 2;
        for (int i = 0; i < 6; i++) {
            int x = x0 + i % 3 * (w + 5), y = 36 + i / 3 * (h + 5);
            Page target = Page.values()[i + 1];
            Area a = new Area(x, y, w, h, v -> go(target), false);
            areas.add(a);
            box(g, x, y, w, h, a.has(mx, my));
            g.renderItem(new ItemStack(icons[i]), x + w / 2 - 8, y + 9);
            g.drawCenteredString(font, tiles[i][0], x + w / 2, y + 33, 0xFFFFFFFF);
            g.drawCenteredString(font, tiles[i][1], x + w / 2, y + 46, 0xFFA0A0A8);
        }
        int y = 36 + 2 * (h + 5) + 3;
        button(g, width / 2 - 155, y, 150, "Mod enabled " + onOff(Config.c.enabled), Config.c.enabled, mx, my,
                () -> Config.c.enabled = !Config.c.enabled);
        button(g, width / 2 + 5, y, 150, "Accent Color", false, mx, my, () -> go(Page.COLOR));
    }

    private void protect(GuiGraphics g, int mx, int my) {
        int cx = width / 2;
        button(g, cx - 101, 34, 100, "Inventar", inventoryOnly, mx, my, () -> { inventoryOnly = true; scroll = 0; });
        button(g, cx + 1, 34, 100, "Alle Items", !inventoryOnly, mx, my, () -> { inventoryOnly = false; scroll = 0; });
        g.drawCenteredString(font, search.isEmpty() ? "Tippen zum Suchen, Klick zum Sperren" : "Suche: " + search, cx, 58, 0xFFA0A0A8);

        Map<Item, ItemStack> found = new LinkedHashMap<>();
        if (inventoryOnly && minecraft.player != null) {
            var inv = minecraft.player.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++)
                if (!inv.getItem(i).isEmpty()) found.putIfAbsent(inv.getItem(i).getItem(), inv.getItem(i));
        } else {
            for (Item item : BuiltInRegistries.ITEM) if (item != Items.AIR) found.put(item, new ItemStack(item));
        }
        List<ItemStack> list = found.values().stream()
                .filter(s -> (s.getHoverName().getString() + " " + Config.id(s)).toLowerCase().contains(search.toLowerCase()))
                .toList();

        int cols = 12, rows = Math.max(1, (height - 100) / 20);
        scroll = Math.clamp(scroll, 0, Math.max(0, (list.size() + cols - 1) / cols - rows));
        for (int i = scroll * cols; i < Math.min(list.size(), (scroll + rows) * cols); i++) {
            ItemStack s = list.get(i);
            int x = cx - cols * 10 + i % cols * 20, y = 70 + (i / cols - scroll) * 20;
            Area a = new Area(x, y, 20, 20, v -> {
                if (!Config.c.locked.remove(Config.id(s))) Config.c.locked.add(Config.id(s));
            }, false);
            areas.add(a);
            box(g, x, y, 20, 20, a.has(mx, my) || Config.c.locked.contains(Config.id(s)));
            g.renderItem(s, x + 2, y + 2);
            g.renderItemDecorations(font, s, x + 2, y + 2, "");
            if (a.has(mx, my)) g.setTooltipForNextFrame(font, s, mx, my);
        }
    }

    private void color(GuiGraphics g, int mx, int my) {
        int[] presets = {0x8B5CF6, 0xEF4444, 0xF97316, 0xEAB308, 0x22C55E, 0x06B6D4, 0x3B82F6, 0xEC4899};
        for (int i = 0; i < presets.length; i++) {
            int col = presets[i], x = width / 2 - 100 + i * 25, y = 50;
            areas.add(new Area(x, y, 22, 22, v -> { Config.c.accent = col; hex = String.format("%06X", col); }, false));
            if (Config.c.accent == col) g.fill(x - 2, y - 2, x + 24, y + 24, 0xFFFFFFFF);
            g.fill(x, y, x + 22, y + 22, 0xFF000000 | col);
        }
        g.drawCenteredString(font, "Eigener Hex-Wert (einfach tippen)", width / 2, 90, 0xFFA0A0A8);
        box(g, width / 2 - 50, 104, 100, 20, true);
        g.drawCenteredString(font, "#" + hex + "_", width / 2, 110, 0xFFFFFFFF);
    }

    @Override public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        if (e.button() != 0) return false;
        for (Area a : areas) if (a.has(e.x(), e.y())) {
            a.action.accept(e.x());
            if (a.slider) dragging = a; else Config.save();
            return true;
        }
        return false;
    }
    @Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (dragging == null) return false;
        dragging.action.accept(e.x());
        return true;
    }
    @Override public boolean mouseReleased(MouseButtonEvent e) {
        if (dragging != null) { dragging = null; Config.save(); }
        return true;
    }
    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll -= (int) Math.signum(sy);
        return true;
    }
    @Override public boolean keyPressed(KeyEvent e) {
        if (e.key() == GLFW.GLFW_KEY_BACKSPACE) {
            if (page == Page.PROTECT && !search.isEmpty()) { search = search.substring(0, search.length() - 1); scroll = 0; }
            if (page == Page.COLOR && !hex.isEmpty()) hex = hex.substring(0, hex.length() - 1);
            return true;
        }
        return super.keyPressed(e);
    }
    @Override public boolean charTyped(CharacterEvent e) {
        String s = e.codepointAsString();
        if (page == Page.PROTECT) { search += s; scroll = 0; }
        if (page == Page.COLOR && hex.length() < 6 && s.matches("[0-9a-fA-F]")) {
            hex += s.toUpperCase();
            if (hex.length() == 6) { Config.c.accent = Integer.parseInt(hex, 16); Config.save(); }
        }
        return true;
    }
    @Override public void onClose() { Config.save(); super.onClose(); }
    @Override public boolean isPauseScreen() { return false; }
}
