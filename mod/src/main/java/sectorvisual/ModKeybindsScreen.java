package sectorvisual;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;

public class ModKeybindsScreen extends Screen {
    private record Entry(String title, KeyMapping key) {}

    private static final List<Entry> ENTRIES = List.of(
            new Entry("Главное меню", SectorVisual.menuKey),
            new Entry("Зум", SectorVisual.zoomKey),
            new Entry("Эмоция", SectorVisual.emoteKey),
            new Entry("Каталог косметики", SectorVisual.cosmeticsKey),
            new Entry("Круг свапа", SectorVisual.wheelKey),
            new Entry("Свап пары", SectorVisual.pairKey),
            new Entry("Поставить метку", SectorVisual.markKey),
            new Entry("Меню меток", SectorVisual.markMenuKey),
            new Entry("Друзья", SectorVisual.friendsKey));

    private final Screen parent;
    private Entry waitingFor;

    public ModKeybindsScreen(Screen parent) {
        super(Component.literal("Клавиши Sector Visual"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int y = height / 2 - 112;
        for (Entry entry : ENTRIES) {
            addRenderableWidget(Button.builder(label(entry), button -> {
                waitingFor = entry;
                button.setMessage(Component.literal("Нажмите клавишу или кнопку мыши..."));
            }).bounds(width / 2 - 125, y, 250, 20).build());
            y += 24;
        }
        addRenderableWidget(Button.builder(Component.literal("Назад"), button -> onClose())
                .bounds(width / 2 - 125, y + 4, 250, 20).build());
    }

    private static Component label(Entry entry) {
        return Component.literal(entry.title() + ": ").append(entry.key().getTranslatedKeyMessage());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingFor != null) {
            if (keyCode != InputConstants.KEY_ESCAPE) setKey(InputConstants.getKey(keyCode, scanCode));
            waitingFor = null;
            rebuildWidgets();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (waitingFor != null) {
            setKey(InputConstants.Type.MOUSE.getOrCreate(button));
            waitingFor = null;
            rebuildWidgets();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void setKey(InputConstants.Key key) {
        waitingFor.key().setKey(key);
        KeyMapping.resetMapping();
        minecraft.options.save();
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x80000000);
        graphics.fill(width / 2 - 145, height / 2 - 145, width / 2 + 145, height / 2 + 145, 0xF0141420);
        graphics.fill(width / 2 - 145, height / 2 - 145, width / 2 + 145, height / 2 - 142, 0xFF6C5CE7);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 132, 0xFFFFFFFF);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
