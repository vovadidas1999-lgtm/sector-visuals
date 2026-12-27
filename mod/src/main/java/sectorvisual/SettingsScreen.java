package sectorvisual;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private final Features.Feature feature;

    public SettingsScreen(Screen parent, Features.Feature feature) {
        super(Component.literal(feature.name()));
        this.parent = parent;
        this.feature = feature;
    }

    @Override
    protected void init() {
        int y = height / 2 - 50;
        for (Option o : feature.options()) {
            addRenderableWidget(Button.builder(label(o), b -> {
                o.next(1);
                b.setMessage(label(o));
            }).bounds(width / 2 - 110, y, 220, 20).build());
            y += 24;
        }
        if (feature.id().equals("drone")) {
            addRenderableWidget(Button.builder(Component.literal("Проверить шахед"), b -> {
                var look = minecraft.player.getLookAngle();
                Drones.spawn(minecraft.player.getX() + look.x * 10, minecraft.player.getY(),
                        minecraft.player.getZ() + look.z * 10);
                minecraft.setScreen(null);
            }).bounds(width / 2 - 110, y, 220, 20).build());
            y += 24;
        }
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds(width / 2 - 110, y + 8, 220, 20).build());
    }

    private static Component label(Option o) { return Component.literal(o.title() + ": " + o.currentName()); }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0x80000000);
        g.fill(width / 2 - 125, height / 2 - 80, width / 2 + 125, height / 2 + 80, 0xF0141420);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        g.drawCenteredString(font, title, width / 2, height / 2 - 70, 0xFFFFFFFF);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
