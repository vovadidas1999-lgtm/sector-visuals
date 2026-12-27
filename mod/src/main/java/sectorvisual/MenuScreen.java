package sectorvisual;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MenuScreen extends Screen {
    private static final int W = 320, H = 220, ROW = 26, VISIBLE = 5;
    private final long opened = System.currentTimeMillis();
    private final Map<String, Float> switches = new HashMap<>();
    private String tab = "Все";
    private int scroll = 0;
    private EditBox search;

    public MenuScreen() { super(Component.literal("Sector Visual")); }

    private int left() { return (width - W) / 2; }

    private int top() {
        float t = Math.min(1f, (System.currentTimeMillis() - opened) / 200f);
        return (height - H) / 2 + (int) ((1 - t) * (1 - t) * 40);
    }

    @Override
    protected void init() {
        search = new EditBox(font, left() + 200, (height - H) / 2 + 6, 112, 16, Component.literal("Поиск"));
        search.setHint(Component.literal("Поиск..."));
        search.setResponder(s -> scroll = 0);
        addRenderableWidget(search);
    }

    private List<Features.Feature> shown() {
        String q = search.getValue().toLowerCase(Locale.ROOT).trim();
        return Features.ALL.stream()
                .filter(f -> tab.equals("Все") || f.tab().equals(tab))
                .filter(f -> f.name().toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        int x = left(), y = top();
        g.fill(0, 0, width, height, 0x80000000);
        g.fill(x, y, x + W, y + H, 0xF0141420);
        g.fill(x, y, x + W, y + 2, 0xFF6C5CE7);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        int x = left(), y = top();
        search.setY(y + 6);
        super.render(g, mouseX, mouseY, partial);
        g.drawString(font, "SECTOR VISUAL", x + 10, y + 10, 0xFFFFFFFF);
        for (int i = 0; i < Features.TABS.length; i++) {
            int ty = y + 32 + i * 22;
            boolean active = Features.TABS[i].equals(tab);
            g.fill(x + 8, ty, x + 80, ty + 18, active ? 0xFF6C5CE7 : 0xFF202030);
            g.drawString(font, Features.TABS[i], x + 14, ty + 5, 0xFFFFFFFF);
        }
        List<Features.Feature> list = shown();
        for (int i = 0; i < VISIBLE && i + scroll < list.size(); i++) {
            Features.Feature f = list.get(i + scroll);
            int ry = y + 32 + i * ROW;
            boolean hover = mouseX >= x + 86 && mouseX < x + 312 && mouseY >= ry && mouseY < ry + ROW - 2;
            g.fill(x + 86, ry, x + 312, ry + ROW - 2, hover ? 0xFF2C2C44 : 0xFF1D1D2C);
            g.drawString(font, f.name(), x + 92, ry + 3, 0xFFFFFFFF);
            g.drawString(font, f.info(), x + 92, ry + 13, 0xFF8888A0);
            float target = Config.on(f.id()) ? 1 : 0;
            float now = switches.getOrDefault(f.id(), target);
            now += (target - now) * 0.25f;
            switches.put(f.id(), now);
            g.fill(x + 286, ry + 2, x + 308, ry + 11, Config.on(f.id()) ? 0xFF6C5CE7 : 0xFF404055);
            int knob = x + 287 + (int) (now * 13);
            g.fill(knob, ry + 3, knob + 7, ry + 10, 0xFFFFFFFF);
        }
        g.fill(x + 86, y + 168, x + 312, y + 186, 0xFF202030);
        g.drawCenteredString(font, "Расположить HUD", x + 199, y + 173, 0xFFFFFFFF);
        g.fill(x + 86, y + 188, x + 312, y + 204, 0xFF202030);
        g.drawCenteredString(font, "Настройки клавиш", x + 199, y + 192, 0xFFFFFFFF);
        g.drawCenteredString(font, "ЛКМ — вкл/выкл   ПКМ — настройки   колесо — листать", x + W / 2, y + H - 14, 0xFF8888A0);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = left(), y = top();
        for (int i = 0; i < Features.TABS.length; i++) {
            int ty = y + 32 + i * 22;
            if (mx >= x + 8 && mx < x + 80 && my >= ty && my < ty + 18) {
                tab = Features.TABS[i];
                scroll = 0;
                return true;
            }
        }
        List<Features.Feature> list = shown();
        for (int i = 0; i < VISIBLE && i + scroll < list.size(); i++) {
            int ry = y + 32 + i * ROW;
            if (mx >= x + 86 && mx < x + 312 && my >= ry && my < ry + ROW - 2) {
                Features.Feature f = list.get(i + scroll);
                if (button == 0) Config.toggle(f.id());
                else if (button == 1) {
                    if (f.id().equals("cosmetics")) minecraft.setScreen(new CosmeticsScreen(this));
                    else minecraft.setScreen(new SettingsScreen(this, f));
                }
                return true;
            }
        }
        if (mx >= x + 86 && mx < x + 312 && my >= y + 168 && my < y + 186) {
            minecraft.setScreen(new HudEditScreen(this));
            return true;
        }
        if (mx >= x + 86 && mx < x + 312 && my >= y + 188 && my < y + 204) {
            minecraft.setScreen(new ModKeybindsScreen(this));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll = Math.max(0, Math.min(Math.max(0, shown().size() - VISIBLE), scroll - (int) Math.signum(sy)));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (SectorVisual.menuKey.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
