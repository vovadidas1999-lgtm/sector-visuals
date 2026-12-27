package sectorvisual;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;

/** Перекладывает выбранный предмет в левую руку. Одно нажатие — один клик. */
public class Swap {
    private static long last = 0;

    /** Предмет запоминается по типу и названию. */
    public static String id(ItemStack stack) {
        if (stack.isEmpty()) return "";
        return BuiltInRegistries.ITEM.getKey(stack.getItem()) + "|" + stack.getHoverName().getString();
    }

    public static String saved(int sector) { return Config.get("swap.item." + sector, ""); }

    /** Номер слота в инвентаре (0-40) или -1. */
    public static int find(String id) {
        Minecraft mc = Minecraft.getInstance();
        if (id.isEmpty() || mc.player == null) return -1;
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            if (id(mc.player.getInventory().getItem(i)).equals(id)) return i;
        }
        return -1;
    }

    public static void equip(int sector) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;
        if (mc.player.containerMenu != mc.player.inventoryMenu) return; // открыт сундук и т.п.
        String id = saved(sector);
        if (id.isEmpty() || id(mc.player.getOffhandItem()).equals(id)) return;
        long now = System.currentTimeMillis();
        if (now - last < 250) return;
        int slot = find(id);
        if (slot < 0 || slot == 40) {
            mc.player.displayClientMessage(Component.literal("Свап: предмет не найден в инвентаре"), true);
            return;
        }
        // слоты меню инвентаря: хотбар 36-44, броня 5-8 (ноги..голова = 8..5), остальное как есть
        int menuSlot = slot < 9 ? 36 + slot : slot >= 36 ? 8 - (slot - 36) : slot;
        mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, menuSlot, 40, ClickType.SWAP, mc.player);
        last = now;
    }

    public static void pair() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        equip(id(mc.player.getOffhandItem()).equals(saved(0)) ? 1 : 0);
    }
}
