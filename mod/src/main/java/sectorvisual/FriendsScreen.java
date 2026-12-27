package sectorvisual;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Профиль (ник и ID), добавление друга по ID, заявки и список друзей. */
public class FriendsScreen extends Screen {
    private static final int W = 300;
    private final Screen parent;
    private EditBox codeBox;
    private int scroll = 0;
    private int tick = 0;

    public FriendsScreen(Screen parent) {
        super(Component.literal("Друзья"));
        this.parent = parent;
    }

    private int left() { return (width - W) / 2; }

    private int top() { return Math.max(4, height / 2 - 110); }

    @Override
    protected void init() {
        Social.askProfile();
        int x = left(), y = top();
        codeBox = new EditBox(font, x + 10, y + 62, 110, 18, Component.literal("ID друга"));
        codeBox.setHint(Component.literal("ID друга"));
        codeBox.setMaxLength(6);
        addRenderableWidget(codeBox);
        addRenderableWidget(Button.builder(Component.literal("Добавить друга"), b -> {
            Social.addByCode(codeBox.getValue());
            codeBox.setValue("");
        }).bounds(x + 126, y + 61, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Метки"), b -> minecraft.setScreen(new MarkScreen(this)))
                .bounds(x + 232, y + 61, 58, 20).build());
    }

    @Override
    public void tick() {
        // ник и список обновляются по ответу сервера, редкий повторный запрос на случай задержки
        if (++tick % 100 == 0) Social.askProfile();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        int x = left(), y = top();
        g.fill(0, 0, width, height, 0x80000000);
        g.fill(x, y, x + W, y + 220, 0xF0141420);
        g.fill(x, y, x + W, y + 2, 0xFF6C5CE7);
    }

    private int rowY(int i) { return top() + 112 + i * 16; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        int x = left(), y = top();
        g.drawString(font, "ПРОФИЛЬ", x + 10, y + 8, 0xFFFFFFFF);
        if (!Social.connected()) {
            g.drawString(font, "Нет связи с плагином на этом сервере", x + 10, y + 24, 0xFFFF5577);
        } else {
            String name = Social.myName.isEmpty() ? "загрузка..." : Social.myName;
            String code = Social.myCode.isEmpty() ? "..." : Social.myCode;
            g.drawString(font, "Ник: " + name, x + 10, y + 22, 0xFFFFFFFF);
            g.drawString(font, "Ваш ID: " + code, x + 10, y + 36, 0xFF55FF88);
            g.drawString(font, "(нажмите на ID, чтобы скопировать)", x + 10, y + 48, 0xFF8888A0);
        }
        if (!Social.status.isEmpty()) g.drawString(font, Social.status, x + 10, y + 86, 0xFFFFDD55);

        int row = 0;
        if (!Social.requests.isEmpty()) {
            g.drawString(font, "ЗАЯВКИ", x + 10, y + 98, 0xFFFFDD55);
        }
        // заявки сверху, под ними друзья
        int shown = 0;
        for (String r : Social.requests) {
            int ry = rowY(row);
            if (ry > y + 205) break;
            g.drawString(font, r + " хочет дружить", x + 10, ry + 4, 0xFFFFFFFF);
            g.fill(x + 200, ry, x + 244, ry + 14, 0xFF2E7D32);
            g.drawCenteredString(font, "Принять", x + 222, ry + 3, 0xFFFFFFFF);
            g.fill(x + 248, ry, x + 290, ry + 14, 0xFF8E2A2A);
            g.drawCenteredString(font, "Нет", x + 269, ry + 3, 0xFFFFFFFF);
            row++;
            shown++;
        }
        g.drawString(font, "ДРУЗЬЯ (" + Social.friends.size() + ")", x + 10, rowY(row) - 12 + (Social.requests.isEmpty() ? 0 : 0), 0xFF8888A0);
        for (int i = scroll; i < Social.friends.size(); i++) {
            int ry = rowY(row);
            if (ry > y + 205) break;
            Social.Friend f = Social.friends.get(i);
            g.fill(x + 10, ry + 2, x + 16, ry + 8, f.online() ? 0xFF55FF88 : 0xFF606070);
            g.drawString(font, f.name(), x + 22, ry + 1, f.online() ? 0xFFFFFFFF : 0xFF8888A0);
            g.fill(x + 250, ry, x + 290, ry + 14, 0xFF3A3A4E);
            g.drawCenteredString(font, "Удалить", x + 270, ry + 3, 0xFFFFFFFF);
            row++;
        }
        if (Social.friends.isEmpty()) g.drawString(font, "Пока никого. Отправьте другу свой ID.", x + 10, rowY(row), 0xFF8888A0);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = left(), y = top();
        if (!Social.myCode.isEmpty() && mx >= x + 10 && mx < x + 130 && my >= y + 34 && my < y + 46) {
            minecraft.keyboardHandler.setClipboard(Social.myCode);
            Social.status = "ID скопирован";
            return true;
        }
        int row = 0;
        for (String r : java.util.List.copyOf(Social.requests)) {
            int ry = rowY(row);
            if (my >= ry && my < ry + 14) {
                if (mx >= x + 200 && mx < x + 244) { Social.answer(r, true); return true; }
                if (mx >= x + 248 && mx < x + 290) { Social.answer(r, false); return true; }
            }
            row++;
        }
        for (int i = scroll; i < Social.friends.size(); i++) {
            int ry = rowY(row);
            if (ry > y + 205) break;
            if (mx >= x + 250 && mx < x + 290 && my >= ry && my < ry + 14) {
                Social.remove(Social.friends.get(i).name());
                return true;
            }
            row++;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll = Math.max(0, Math.min(Math.max(0, Social.friends.size() - 3), scroll - (int) Math.signum(sy)));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (SectorVisual.friendsKey.matches(keyCode, scanCode) && !codeBox.isFocused()) {
            onClose();
            return true;
        }
        if (keyCode == 257 && codeBox.isFocused()) {
            Social.addByCode(codeBox.getValue());
            codeBox.setValue("");
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
