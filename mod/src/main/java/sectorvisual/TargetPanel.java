package sectorvisual;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.phys.Vec3;

public class TargetPanel {
    private static final double RANGE = 32;

    /** Игрок под прицелом (не дальше 32 блоков и не за стеной). */
    private static AbstractClientPlayer target(Minecraft mc) {
        if (mc.level == null || mc.player == null) return null;
        Vec3 from = mc.player.getEyePosition();
        Vec3 to = from.add(mc.player.getLookAngle().scale(RANGE));
        AbstractClientPlayer best = null;
        double bestDistance = Double.MAX_VALUE;
        for (AbstractClientPlayer p : mc.level.players()) {
            if (p == mc.player || p.isInvisible() || p.isSpectator()) continue;
            if (p.getBoundingBox().inflate(0.2).clip(from, to).isEmpty() || !mc.player.hasLineOfSight(p)) continue;
            double distance = p.distanceToSqr(mc.player);
            if (distance < bestDistance) {
                best = p;
                bestDistance = distance;
            }
        }
        return best;
    }

    public static void draw(GuiGraphics g, int x, int y, boolean preview) {
        Minecraft mc = Minecraft.getInstance();
        AbstractClientPlayer p = preview ? mc.player : target(mc);
        if (p == null) return;
        float health = Math.max(0, Math.min(1, p.getHealth() / p.getMaxHealth()));
        String style = Config.get(Features.TARGET_STYLE);
        switch (style) {
            case "compact" -> drawCompact(g, p, x, y, health);
            case "bar" -> drawBar(g, p, x, y, health);
            default -> drawClassic(g, p, x, y, health);
        }
    }

    private static void drawClassic(GuiGraphics g, AbstractClientPlayer p, int x, int y, float health) {
        Minecraft mc = Minecraft.getInstance();
        g.fill(x, y, x + 130, y + 36, 0x90101018);
        ring(g, x + 18, y + 18, health, 0xFFE04050, 0xFF707070);
        ItemStack held = p.getMainHandItem();
        if (!held.isEmpty()) g.renderItem(held, x + 10, y + 10);

        g.drawString(mc.font, p.getName().getString(), x + 38, y + 8, 0xFFFFFFFF);
        g.drawString(mc.font, "Здоровье: " + (int) Math.ceil(p.getHealth()), x + 38, y + 21, 0xFFCCCCCC);

        ItemStack used = p.getUseItem();
        if (p.isUsingItem() && used.getUseAnimation() == ItemUseAnimation.DRINK) {
            float done = Math.min(1f, p.getTicksUsingItem() / (float) Math.max(1, used.getUseDuration(p)));
            g.fill(x + 134, y, x + 170, y + 36, 0x90101018);
            int green = 0xFF000000 | mix(0x80, 0x40, done) << 16 | mix(0x80, 0xE0, done) << 8 | mix(0x80, 0x50, done);
            ring(g, x + 152, y + 18, done, green, 0xFF707070);
            g.renderItem(used, x + 144, y + 10);
        }
    }

    private static void drawCompact(GuiGraphics g, AbstractClientPlayer p, int x, int y, float health) {
        g.fill(x, y, x + 112, y + 24, 0xB0101018);
        g.fill(x, y, x + 112, y + 3, 0xFF2A2A36);
        g.fill(x, y + 3, x + (int) (112 * health), y + 5, 0xFFE04050);
        g.drawString(Minecraft.getInstance().font, p.getName().getString(), x + 5, y + 9, 0xFFFFFFFF);
        g.drawString(Minecraft.getInstance().font, (int) Math.ceil(p.getHealth()) + " HP",
                x + 5, y + 18, 0xFFCCCCCC);
        ItemStack held = p.getMainHandItem();
        if (!held.isEmpty()) g.renderItem(held, x + 92, y + 4);
    }

    private static void drawBar(GuiGraphics g, AbstractClientPlayer p, int x, int y, float health) {
        g.fill(x, y, x + 150, y + 28, 0xA0101018);
        g.drawString(Minecraft.getInstance().font, p.getName().getString(), x + 5, y + 4, 0xFFFFFFFF);
        g.fill(x + 5, y + 17, x + 145, y + 23, 0xFF303040);
        g.fill(x + 5, y + 17, x + 5 + (int) (140 * health), y + 23, 0xFFE04050);
        g.drawCenteredString(Minecraft.getInstance().font,
                (int) Math.ceil(p.getHealth()) + "/" + (int) p.getMaxHealth(),
                x + 75, y + 18, 0xFFFFFFFF);
        ItemStack held = p.getMainHandItem();
        if (!held.isEmpty()) g.renderItem(held, x + 132, y + 2);
    }

    private static int mix(int a, int b, float t) { return (int) (a + (b - a) * t); }

    /** Кольцо из точек: доля part закрашена цветом on, остальное off. */
    private static void ring(GuiGraphics g, int cx, int cy, float part, int on, int off) {
        for (int i = 0; i < 72; i++) {
            double a = Math.PI * 2 * i / 72;
            int px = cx + (int) Math.round(Math.sin(a) * 14);
            int py = cy - (int) Math.round(Math.cos(a) * 14);
            g.fill(px - 1, py - 1, px + 1, py + 1, i < part * 72 ? on : off);
        }
    }
}
