package sectorvisual;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Круговое меню. Это обычный экран, а не контейнер: забрать из него предметы нельзя. */
public class WheelScreen extends Screen {
    private int picking = -1;

    public WheelScreen() { super(Component.literal("Круг свапа")); }

    private int size() { return Integer.parseInt(Config.get(Features.SWAP_SIZE)); }

    private int sectorX(int i) { return width / 2 + (int) (Math.sin(Math.PI * 2 * i / size()) * 70); }

    private int sectorY(int i) { return height / 2 - (int) (Math.cos(Math.PI * 2 * i / size()) * 70); }

    private int sectorAt(double mx, double my) {
        for (int i = 0; i < size(); i++) {
            if (Math.abs(mx - sectorX(i)) <= 24 && Math.abs(my - sectorY(i)) <= 24) return i;
        }
        return -1;
    }

    private int gridX(int slot) { return width / 2 - 90 + (slot % 9) * 20; }

    private int gridY(int slot) { return height / 2 - 50 + (slot / 9) * 20; }

    private int slotAt(double mx, double my) {
        for (int i = 0; i < minecraft.player.getInventory().getContainerSize(); i++) {
            if (mx >= gridX(i) && mx < gridX(i) + 18 && my >= gridY(i) && my < gridY(i) + 18) return i;
        }
        return -1;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0x80000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        if (minecraft.player == null) return;
        if (picking >= 0) renderPicker(g, mouseX, mouseY);
        else renderWheel(g, mouseX, mouseY);
    }

    private void renderWheel(GuiGraphics g, int mouseX, int mouseY) {
        int hover = sectorAt(mouseX, mouseY);
        for (int i = 0; i < size(); i++) {
            int x = sectorX(i), y = sectorY(i);
            g.fill(x - 24, y - 24, x + 24, y + 24, i == hover ? 0xE06C5CE7 : 0xE01D1D2C);
            int slot = Swap.find(Swap.saved(i));
            if (slot >= 0) g.renderItem(minecraft.player.getInventory().getItem(slot), x - 8, y - 8);
            else g.drawCenteredString(font, Swap.saved(i).isEmpty() ? "+" : "нет", x, y - 4, 0xFFAAAAAA);
            g.drawString(font, String.valueOf(i + 1), x - 21, y - 21, 0xFFFFFFFF);
        }
        g.drawCenteredString(font, "ЛКМ — в левую руку", width / 2, height / 2 - 10, 0xFFFFFFFF);
        g.drawCenteredString(font, "ПКМ — выбрать предмет", width / 2, height / 2 + 2, 0xFFFFFFFF);
    }

    private void renderPicker(GuiGraphics g, int mouseX, int mouseY) {
        g.fill(width / 2 - 96, height / 2 - 70, width / 2 + 96, height / 2 + 60, 0xF0141420);
        g.drawCenteredString(font, "Предмет для сектора " + (picking + 1), width / 2, height / 2 - 64, 0xFFFFFFFF);
        ItemStack hovered = ItemStack.EMPTY;
        int hover = slotAt(mouseX, mouseY);
        for (int i = 0; i < minecraft.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            g.fill(gridX(i), gridY(i), gridX(i) + 18, gridY(i) + 18, i == hover ? 0xFF6C5CE7 : 0xFF2C2C44);
            if (stack.isEmpty()) continue;
            g.renderItem(stack, gridX(i) + 1, gridY(i) + 1);
            if (i == hover) hovered = stack;
        }
        g.drawCenteredString(font, "инвентарь, броня и левая рука", width / 2, height / 2 + 48, 0xFF8888A0);
        if (!hovered.isEmpty()) g.renderTooltip(font, hovered, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (minecraft.player == null) return false;
        if (picking >= 0) {
            int slot = slotAt(mx, my);
            if (slot >= 0) Config.set("swap.item." + picking, Swap.id(minecraft.player.getInventory().getItem(slot)));
            picking = -1;
            return true;
        }
        int sector = sectorAt(mx, my);
        if (sector < 0) return false;
        if (button == 1 || Swap.saved(sector).isEmpty()) picking = sector;
        else {
            Swap.equip(sector);
            onClose();
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
