package sectorvisual;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class HudEditScreen extends Screen {
    private final Screen parent;
    private String dragging;
    private int dx, dy;

    public HudEditScreen(Screen parent) {
        super(Component.literal("Расположение HUD"));
        this.parent = parent;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        g.drawCenteredString(font, "Перетаскивайте блоки мышью. Esc — готово", width / 2, height - 30, 0xFFFFFFFF);
        for (String id : Hud.IDS) {
            if (!Config.on(id)) continue;
            Hud.draw(g, id);
            int[] p = Hud.pos(id);
            g.renderOutline(p[0] - 1, p[1] - 1, Hud.width(id) + 2, Hud.height(id) + 2, 0xFF6C5CE7);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (String id : Hud.IDS) {
            int[] p = Hud.pos(id);
            if (Config.on(id) && mx >= p[0] && mx < p[0] + Hud.width(id) && my >= p[1] && my < p[1] + Hud.height(id)) {
                dragging = id;
                dx = (int) mx - p[0];
                dy = (int) my - p[1];
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double ddx, double ddy) {
        if (dragging == null) return false;
        int[] p = Hud.pos(dragging);
        p[0] = Math.max(0, Math.min(width - Hud.width(dragging), (int) mx - dx));
        p[1] = Math.max(0, Math.min(height - Hud.height(dragging), (int) my - dy));
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        Config.save();
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
