package sectorvisual;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import net.minecraft.world.item.ItemStack;

public class Hud {
    public static final String[] IDS = {"fps", "ping", "coords", "armor", "keys", "target"};

    public static int width(String id) {
        return switch (id) { case "coords" -> 130; case "target" -> 130; case "armor" -> 76; case "keys" -> 62; default -> 60; };
    }

    public static int height(String id) {
        return switch (id) { case "armor" -> 20; case "target" -> 36; case "keys" -> 62; default -> 13; };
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
        marks(g, mc);
    }

    /** Матрицы камеры, их присылает GameRendererMixin каждый кадр. */
    public static Matrix4f projection = null;
    public static Matrix4f view = null;

    private static void marks(GuiGraphics g, Minecraft mc) {
        if (Social.marks.isEmpty() || mc.level == null) return;
        String world = mc.level.dimension().location().toString();
        int line = 0;
        for (Social.Mark m : Social.marks) {
            int color = Social.kindColor(m.kind());
            long left = Social.MARK_MS - (System.currentTimeMillis() - m.time());
            if (left <= 0) continue;
            if (!sameWorld(m.world(), world)) {
                // метка в другом мире: показываем строкой, стрелки там не будет
                String text = m.owner() + ": «" + Social.kindName(m.kind()) + "» в мире " + m.world();
                g.drawString(mc.font, text, 4, g.guiHeight() - 40 - line * 11, color);
                line++;
                continue;
            }
            Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
            double dist = cam.distanceTo(new Vec3(m.x(), m.y(), m.z()));
            int[] s = project(g, mc, m.x(), m.y() + 0.5, m.z());
            String label = m.owner() + " · " + Social.kindName(m.kind()) + " · " + (int) dist + " м";
            if (s == null) {
                // метка за спиной: показываем у края экрана
                g.drawString(mc.font, "← " + label, 4, g.guiHeight() - 40 - line * 11, color);
                line++;
                continue;
            }
            int x = s[0], y = s[1];
            g.fill(x - 3, y - 3, x + 4, y + 4, color);
            g.fill(x - 2, y - 2, x + 3, y + 3, 0xFF101018);
            g.fill(x - 1, y - 1, x + 2, y + 2, color);
            int w = mc.font.width(label);
            g.fill(x - w / 2 - 2, y - 17, x + w / 2 + 2, y - 6, 0xB0101018);
            g.drawString(mc.font, label, x - w / 2, y - 15, color);
        }
    }

    private static boolean sameWorld(String sent, String current) {
        // плагин присылает короткое имя мира (world, world_nether), клиент знает измерение
        String c = current.contains(":") ? current.substring(current.indexOf(':') + 1) : current;
        boolean sentNether = sent.endsWith("_nether"), sentEnd = sent.endsWith("_the_end");
        boolean curNether = c.equals("the_nether"), curEnd = c.equals("the_end");
        return sentNether == curNether && sentEnd == curEnd;
    }

    /** Точка мира -> пиксели GUI. null, если точка за спиной. */
    private static int[] project(GuiGraphics g, Minecraft mc, double wx, double wy, double wz) {
        if (projection == null || view == null) return null;
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        Vector4f v = new Vector4f((float) (wx - cam.x), (float) (wy - cam.y), (float) (wz - cam.z), 1f);
        v.mul(view);
        v.mul(projection);
        if (v.w <= 0.01f) return null;
        float nx = v.x / v.w, ny = v.y / v.w;
        if (Math.abs(nx) > 1.2f || Math.abs(ny) > 1.2f) return null;
        int sx = (int) ((nx * 0.5f + 0.5f) * g.guiWidth());
        int sy = (int) ((1f - (ny * 0.5f + 0.5f)) * g.guiHeight());
        return new int[]{Math.max(8, Math.min(g.guiWidth() - 8, sx)), Math.max(20, Math.min(g.guiHeight() - 8, sy))};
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
            case "target" -> TargetPanel.draw(g, x, y, mc.screen instanceof HudEditScreen);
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
