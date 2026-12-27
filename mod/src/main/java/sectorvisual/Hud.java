package sectorvisual;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class Hud {
    public static final String[] IDS = {"fps", "ping", "coords", "armor", "keys"};

    public static int width(String id) {
        return switch (id) { case "coords" -> 130; case "armor" -> 76; case "keys" -> 62; default -> 60; };
    }

    public static int height(String id) {
        return switch (id) { case "armor" -> 20; case "keys" -> 62; default -> 13; };
    }

    public static int[] pos(String id) {
        int index = 0;
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(id)) index = i;
        return Config.pos(id, 4, 4 + index * 22);
    }

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (!(mc.screen instanceof HudEditScreen)) {
            for (String id : IDS) if (Config.on(id)) draw(g, id);
        }
        if (Config.on("crosshair") && mc.options.getCameraType().isFirstPerson()) crosshair(g);
    }

    public static void draw(GuiGraphics g, String id) {
        Minecraft mc = Minecraft.getInstance();
        int[] p = pos(id);
        int x = p[0], y = p[1];
        int color = 0xFF000000 | Integer.parseInt(Config.get(Features.HUD_COLOR), 16);
        switch (id) {
            case "fps" -> text(g, "FPS: " + mc.getFps(), x, y, width(id), color);
            case "ping" -> {
                PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(mc.player.getUUID());
                text(g, "Пинг: " + (info == null ? 0 : info.getLatency()), x, y, width(id), color);
            }
            case "coords" -> text(g, "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " "
                    + mc.player.getBlockZ(), x, y, width(id), color);
            case "armor" -> {
                g.fill(x, y, x + width(id), y + height(id), 0x90101018);
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                for (int i = 0; i < slots.length; i++) {
                    ItemStack stack = mc.player.getItemBySlot(slots[i]);
                    if (stack.isEmpty()) continue;
                    g.renderItem(stack, x + 3 + i * 18, y + 2);
                    g.renderItemDecorations(mc.font, stack, x + 3 + i * 18, y + 2);
                }
            }
            case "keys" -> {
                key(g, "W", mc.options.keyUp, x + 21, y, 20, color);
                key(g, "A", mc.options.keyLeft, x, y + 21, 20, color);
                key(g, "S", mc.options.keyDown, x + 21, y + 21, 20, color);
                key(g, "D", mc.options.keyRight, x + 42, y + 21, 20, color);
                key(g, "ЛКМ", mc.options.keyAttack, x, y + 42, 20, color);
                key(g, "__", mc.options.keyJump, x + 21, y + 42, 20, color);
                key(g, "ПКМ", mc.options.keyUse, x + 42, y + 42, 20, color);
            }
            default -> { }
        }
    }

    private static void text(GuiGraphics g, String s, int x, int y, int w, int color) {
        g.fill(x, y, x + w, y + 13, 0x90101018);
        g.drawString(Minecraft.getInstance().font, s, x + 3, y + 3, color);
    }

    private static void key(GuiGraphics g, String s, KeyMapping key, int x, int y, int w, int color) {
        g.fill(x, y, x + w, y + 20, key.isDown() ? 0xC06C5CE7 : 0x90101018);
        g.drawCenteredString(Minecraft.getInstance().font, s, x + w / 2, y + 6, color);
    }

    private static void crosshair(GuiGraphics g) {
        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
        int s = Integer.parseInt(Config.get(Features.CROSS_SIZE));
        int c = 0xFF000000 | Integer.parseInt(Config.get(Features.CROSS_COLOR), 16);
        switch (Config.get(Features.CROSS_SHAPE)) {
            case "dot" -> g.fill(cx - s / 3, cy - s / 3, cx + s / 3 + 1, cy + s / 3 + 1, c);
            case "square" -> {
                g.fill(cx - s, cy - s, cx + s + 1, cy - s + 1, c);
                g.fill(cx - s, cy + s, cx + s + 1, cy + s + 1, c);
                g.fill(cx - s, cy - s, cx - s + 1, cy + s + 1, c);
                g.fill(cx + s, cy - s, cx + s + 1, cy + s + 1, c);
            }
            default -> {
                g.fill(cx - s, cy, cx + s + 1, cy + 1, c);
                g.fill(cx, cy - s, cx + 1, cy + s + 1, c);
            }
        }
    }
}
