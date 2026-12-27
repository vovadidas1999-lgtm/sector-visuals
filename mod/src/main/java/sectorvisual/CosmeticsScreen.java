package sectorvisual;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class CosmeticsScreen extends Screen {
    private final Screen parent;
    private float angle = 180;

    public CosmeticsScreen(Screen parent) {
        super(Component.literal("Косметика"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        if (!Config.on("cosmetics")) Config.toggle("cosmetics");
        CustomCape.reload();
        int y = height / 2 - 70;
        for (Option o : new Option[]{Features.WINGS, Features.CAPE, Features.BACKPACK, Features.EMOTE}) {
            addRenderableWidget(Button.builder(label(o), b -> {
                if (o != Features.EMOTE) Catalog.clearApparelSelection();
                o.next(hasShiftDown() ? -1 : 1);
                exclusive(o);
                rebuildWidgets();
            }).bounds(width / 2 - 150, y, 160, 20).build());
            y += 24;
        }
        addRenderableWidget(Button.builder(Component.literal("Показать эмоцию (N)"), b -> {
            minecraft.setScreen(null);
            SectorVisual.playEmote();
        }).bounds(width / 2 - 150, y, 160, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds(width / 2 - 150, y + 28, 160, 20).build());
    }

    /** Крылья, плащ и рюкзак нельзя надеть вместе. */
    private static void exclusive(Option chosen) {
        if (chosen == Features.EMOTE || Config.get(chosen).equals("none")) return;
        for (Option o : new Option[]{Features.WINGS, Features.CAPE, Features.BACKPACK}) {
            if (o != chosen) Config.set(o.key(), "none");
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (SectorVisual.cosmeticsKey.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private static Component label(Option o) { return Component.literal(o.title() + ": " + o.currentName()); }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0x80000000);
        g.fill(width / 2 - 165, height / 2 - 100, width / 2 + 165, height / 2 + 100, 0xF0141420);
        g.fill(width / 2 + 25, height / 2 - 75, width / 2 + 150, height / 2 + 85, 0xFF1D1D2C);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        g.drawCenteredString(font, title, width / 2, height / 2 - 90, 0xFFFFFFFF);
        g.drawCenteredString(font, "тяните мышью", width / 2 + 87, height / 2 + 74, 0xFF8888A0);
        LocalPlayer p = minecraft.player;
        if (p == null) return;
        float body = p.yBodyRot, yaw = p.getYRot(), pitch = p.getXRot(), head = p.yHeadRot, headOld = p.yHeadRotO;
        p.yBodyRot = 180 + angle;
        p.setYRot(180 + angle);
        p.setXRot(0);
        p.yHeadRot = 180 + angle;
        p.yHeadRotO = 180 + angle;
        InventoryScreen.renderEntityInInventory(g, width / 2f + 87, height / 2f + 8, 55,
                new Vector3f(0, p.getBbHeight() / 2 + 0.0625f, 0),
                new Quaternionf().rotateZ((float) Math.PI), null, p);
        p.yBodyRot = body;
        p.setYRot(yaw);
        p.setXRot(pitch);
        p.yHeadRot = head;
        p.yHeadRotO = headOld;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        angle += (float) dx * 2;
        return true;
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
