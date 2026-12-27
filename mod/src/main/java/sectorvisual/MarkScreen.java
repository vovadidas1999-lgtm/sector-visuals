package sectorvisual;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Меню меток: какой тип ставить и на какую кнопку. Саму метку ставит клавиша. */
public class MarkScreen extends Screen {
    private final Screen parent;
    private boolean waiting = false;

    public MarkScreen(Screen parent) {
        super(Component.literal("Метки"));
        this.parent = parent;
    }

    private String current() { return Config.get("mark.kind", "here"); }

    @Override
    protected void init() {
        int y = height / 2 - 60;
        int total = Social.KINDS.length;
        int bw = 56;
        int startX = width / 2 - (total * (bw + 4) - 4) / 2;
        for (int i = 0; i < total; i++) {
            String kind = Social.KINDS[i];
            addRenderableWidget(Button.builder(Component.literal(Social.KIND_NAMES[i]), b -> {
                Config.set("mark.kind", kind);
            }).bounds(startX + i * (bw + 4), y, bw, 20).build());
        }
        y += 34;
        addRenderableWidget(Button.builder(keyLabel(), b -> {
            waiting = true;
            b.setMessage(Component.literal("Нажмите клавишу... (Esc — отмена)"));
        }).bounds(width / 2 - 110, y, 220, 20).build());
        y += 24;
        addRenderableWidget(Button.builder(modeLabel(), b -> {
            Config.set("markmenu.mode", Config.get("markmenu.mode", "press").equals("hold") ? "press" : "hold");
            b.setMessage(modeLabel());
        }).bounds(width / 2 - 110, y, 220, 20).build());
        y += 24;
        addRenderableWidget(Button.builder(Component.literal("Поставить метку сейчас"), b -> {
            minecraft.setScreen(null);
            Social.placeMark(current());
        }).bounds(width / 2 - 110, y, 220, 20).build());
        y += 24;
        addRenderableWidget(Button.builder(Component.literal("Друзья и профиль"),
                b -> minecraft.setScreen(new FriendsScreen(this))).bounds(width / 2 - 110, y, 220, 20).build());
        y += 32;
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds(width / 2 - 110, y, 220, 20).build());
    }

    private Component keyLabel() {
        return Component.literal("Кнопка метки: ").append(SectorVisual.markKey.getTranslatedKeyMessage());
    }

    private Component modeLabel() {
        return Component.literal("Меню меток: "
                + (Config.get("markmenu.mode", "press").equals("hold") ? "удерживать" : "открыть нажатием"));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waiting) {
            waiting = false;
            if (keyCode != InputConstants.KEY_ESCAPE) {
                SectorVisual.markKey.setKey(InputConstants.getKey(keyCode, scanCode));
                net.minecraft.client.KeyMapping.resetMapping();
                minecraft.options.save();
            }
            rebuildWidgets();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (waiting) {
            // на мышь тоже можно: колёсико или боковая кнопка
            if (button > 1) {
                SectorVisual.markKey.setKey(InputConstants.Type.MOUSE.getOrCreate(button));
                net.minecraft.client.KeyMapping.resetMapping();
                minecraft.options.save();
            }
            waiting = false;
            rebuildWidgets();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0x80000000);
        g.fill(width / 2 - 135, height / 2 - 95, width / 2 + 135, height / 2 + 105, 0xF0141420);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        g.drawCenteredString(font, title, width / 2, height / 2 - 86, 0xFFFFFFFF);
        g.drawCenteredString(font, "Выбрано: " + Social.kindName(current()), width / 2, height / 2 - 72,
                Social.kindColor(current()));
        g.drawCenteredString(font, "Метку видят только ваши друзья с модом", width / 2, height / 2 + 92, 0xFF8888A0);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
