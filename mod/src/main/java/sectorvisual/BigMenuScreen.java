package sectorvisual;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.Locale;

public class BigMenuScreen extends Screen {
    private static final int WIDTH = 460, HEIGHT = 280, TILE_W = 112, TILE_H = 48, COLUMNS = 3;
    private String category = Catalog.CATEGORIES[0];
    private EditBox search;
    private int scroll;

    public BigMenuScreen() { super(Component.literal("Косметика")); }

    private int left() { return (width - WIDTH) / 2; }
    private int top() { return (height - HEIGHT) / 2; }

    @Override
    protected void init() {
        if (!Config.on("cosmetics")) Config.toggle("cosmetics");
        search = new EditBox(font, left() + 104, top() + 8, 210, 18, Component.literal("Поиск"));
        search.setHint(Component.literal("Поиск предметов..."));
        search.setResponder(value -> scroll = 0);
        addRenderableWidget(search);
    }

    private List<Catalog.Item> shown() {
        return Catalog.items(category, search.getValue().toLowerCase(Locale.ROOT));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        int x = left(), y = top();
        g.fill(0, 0, width, height, 0x80000000);
        g.fill(x, y, x + WIDTH, y + HEIGHT, 0xF0141420);
        g.fill(x, y, x + WIDTH, y + 3, 0xFF6C5CE7);
        g.fill(x + 8, y + 37, x + 91, y + HEIGHT - 8, 0xff101018);
        g.fill(x + 96, y + 34, x + WIDTH - 8, y + HEIGHT - 8, 0xff191923);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        int x = left(), y = top();
        search.setY(y + 8);
        super.render(g, mouseX, mouseY, partial);
        g.drawString(font, "КАТАЛОГ SECTOR VISUAL", x + 10, y + 13, 0xffffffff);
        for (int i = 0; i < Catalog.CATEGORIES.length; i++) {
            int ty = y + 43 + i * 27;
            boolean active = Catalog.CATEGORIES[i].equals(category);
            g.fill(x + 12, ty, x + 87, ty + 22, active ? 0xff6c5ce7 : 0xff242432);
            g.drawString(font, Catalog.CATEGORIES[i], x + 17, ty + 7, 0xffffffff);
        }

        List<Catalog.Item> items = shown();
        int rows = (items.size() + COLUMNS - 1) / COLUMNS;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, rows - visibleRows())));
        for (int index = scroll * COLUMNS; index < items.size(); index++) {
            int local = index - scroll * COLUMNS;
            int col = local % COLUMNS, row = local / COLUMNS;
            int tx = x + 103 + col * (TILE_W + 5), ty = y + 42 + row * (TILE_H + 5);
            if (ty + TILE_H > y + HEIGHT - 14) break;
            Catalog.Item item = items.get(index);
            boolean selected = Catalog.selected(item).equals(item.type().equals("cape") || item.type().equals("pack")
                    || item.type().equals("wings") ? item.id() : item.id().substring(item.type().length() + 1));
            boolean hover = mouseX >= tx && mouseX < tx + TILE_W && mouseY >= ty && mouseY < ty + TILE_H;
            g.fill(tx, ty, tx + TILE_W, ty + TILE_H, selected ? 0xff5143a8 : hover ? 0xff303044 : 0xff232330);
            g.fill(tx + 5, ty + 6, tx + 25, ty + 26,
                    item.type().equals("emote") || item.type().equals("particle") ? 0xff6c5ce7 : Catalog.color(item));
            String label = item.name();
            while (font.width(label) > TILE_W - 34 && label.length() > 3) {
                label = label.substring(0, label.length() - 1);
            }
            if (!label.equals(item.name())) label = label.substring(0, label.length() - 2) + "...";
            g.drawString(font, label, tx + 30, ty + 7, 0xffffffff);
            String detail = switch (item.type()) {
                case "cape" -> "Плащ";
                case "pack" -> "Рюкзак";
                case "wings" -> "Крылья";
                case "emote" -> "Эмоция";
                default -> "Частицы";
            };
            g.drawString(font, detail, tx + 30, ty + 23, 0xffaaaabc);
        }
        if (items.isEmpty()) g.drawCenteredString(font, "Ничего не найдено", x + 280, y + 125, 0xffaaaabc);
        g.drawString(font, "Предметов: " + items.size() + "   Колесо мыши — прокрутка", x + 103,
                y + HEIGHT - 17, 0xffaaaabc);
    }

    private int visibleRows() {
        return Math.max(1, (HEIGHT - 63) / (TILE_H + 5));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = left(), y = top();
        for (int i = 0; i < Catalog.CATEGORIES.length; i++) {
            int ty = y + 43 + i * 27;
            if (mx >= x + 12 && mx < x + 87 && my >= ty && my < ty + 22) {
                category = Catalog.CATEGORIES[i];
                scroll = 0;
                return true;
            }
        }
        List<Catalog.Item> items = shown();
        for (int index = scroll * COLUMNS; index < items.size(); index++) {
            int local = index - scroll * COLUMNS;
            int col = local % COLUMNS, row = local / COLUMNS;
            int tx = x + 103 + col * (TILE_W + 5), ty = y + 42 + row * (TILE_H + 5);
            if (ty + TILE_H > y + HEIGHT - 14) break;
            if (mx >= tx && mx < tx + TILE_W && my >= ty && my < ty + TILE_H) {
                Catalog.select(items.get(index));
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int rows = (shown().size() + COLUMNS - 1) / COLUMNS;
        scroll = Math.max(0, Math.min(Math.max(0, rows - visibleRows()), scroll - (int) Math.signum(sy)));
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
