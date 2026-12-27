package sectorvisual;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Catalog {
    public record Item(String id, String name, String category, String type, int primary, int secondary, int pattern) {}

    public static final String[] CATEGORIES = {"Все", "Плащи", "Рюкзаки", "Крылья", "Эмоции", "Частицы"};
    private static final String[] TYPES = {"cape", "pack", "wings"};
    private static final String[] TYPE_NAMES = {"Плащ", "Рюкзак", "Крылья"};
    private static final String[] COLORS = {
            "Белый", "Чёрный", "Красный", "Оранжевый", "Жёлтый", "Лаймовый", "Зелёный", "Бирюзовый",
            "Голубой", "Синий", "Фиолетовый", "Пурпурный", "Розовый", "Коричневый", "Серый", "Золотой",
            "Мятный", "Коралловый", "Индиго", "Серебряный"
    };
    private static final int[] COLOR_VALUES = {
            0xf2f2f2, 0x24242c, 0xe84155, 0xf17b35, 0xf0cd3c, 0xa5df45, 0x35a85b, 0x32b8a2,
            0x44c4e8, 0x3569dd, 0x8054dc, 0xc844bd, 0xf080ad, 0x87563b, 0x858591, 0xd5a72c,
            0x82d5b8, 0xe98268, 0x4545a8, 0xc4c6cf
    };
    private static final String[] PATTERNS = {"Полосы", "Клетка", "Градиент", "Звёзды", "Сердца"};
    private static final List<Item> ITEMS = createItems();
    private static final Set<String> REGISTERED_TEXTURES = new HashSet<>();

    private Catalog() {}

    private static List<Item> createItems() {
        List<Item> items = new ArrayList<>();
        for (int typeIndex = 0; typeIndex < TYPES.length; typeIndex++) {
            String type = TYPES[typeIndex];
            String category = CATEGORIES[typeIndex + 1];
            for (int color = 0; color < COLOR_VALUES.length; color++) {
                for (int pattern = 0; pattern < PATTERNS.length; pattern++) {
                    int accent = COLOR_VALUES[(color + 7 + pattern * 3) % COLOR_VALUES.length];
                    String id = type + "_" + color + "_" + pattern;
                    items.add(new Item(id, TYPE_NAMES[typeIndex] + ": " + COLORS[color] + " — " + PATTERNS[pattern],
                            category, type, COLOR_VALUES[color], accent, pattern));
                }
            }
        }
        for (int i = 0; i < Features.EMOTE.ids().length; i++) {
            items.add(new Item("emote_" + Features.EMOTE.ids()[i], Features.EMOTE.names()[i],
                    "Эмоции", "emote", 0, 0, 0));
        }
        for (int i = 0; i < Features.TRAIL.ids().length; i++) {
            items.add(new Item("particle_" + Features.TRAIL.ids()[i], Features.TRAIL.names()[i],
                    "Частицы", "particle", 0, 0, 0));
        }
        return List.copyOf(items);
    }

    public static List<Item> items() { return ITEMS; }

    public static List<Item> items(String category, String query) {
        String normalized = query.toLowerCase(java.util.Locale.ROOT).trim();
        return ITEMS.stream()
                .filter(item -> category.equals("Все") || item.category().equals(category))
                .filter(item -> item.name().toLowerCase(java.util.Locale.ROOT).contains(normalized))
                .toList();
    }

    public static Item find(String id) {
        for (Item item : ITEMS) if (item.id().equals(id)) return item;
        return null;
    }

    public static String selected(Item item) {
        return switch (item.type()) {
            case "emote" -> Config.get(Features.EMOTE);
            case "particle" -> Config.get(Features.TRAIL);
            default -> Config.get("catalog." + item.type(), "");
        };
    }

    public static void select(Item item) {
        switch (item.type()) {
            case "emote" -> Config.set(Features.EMOTE.key(), item.id().substring("emote_".length()));
            case "particle" -> Config.set(Features.TRAIL.key(), item.id().substring("particle_".length()));
            default -> {
                for (String type : TYPES) {
                    Config.set("catalog." + type, type.equals(item.type()) ? item.id() : "");
                }
            }
        }
    }

    public static void clearApparelSelection() {
        for (String type : TYPES) Config.set("catalog." + type, "");
    }

    public static ResourceLocation texture(Item item) {
        ensureTexture(item);
        return ResourceLocation.fromNamespaceAndPath("sectorvisual", "catalog/" + item.id());
    }

    public static VertexConsumer buffer(MultiBufferSource source, Item item) {
        return source.getBuffer(RenderType.entityCutoutNoCull(texture(item)));
    }

    public static int color(Item item) { return item.primary() | 0xff000000; }

    private static void ensureTexture(Item item) {
        if (!REGISTERED_TEXTURES.add(item.id())) return;
        NativeImage image = new NativeImage(32, 32, true);
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 32; x++) {
                int rgb = switch (item.pattern()) {
                    case 0 -> y % 8 < 4 ? item.primary() : item.secondary();
                    case 1 -> (x / 4 + y / 4) % 2 == 0 ? item.primary() : item.secondary();
                    case 2 -> blend(item.primary(), item.secondary(), y / 31f);
                    case 3 -> star(x, y) ? item.secondary() : item.primary();
                    default -> heart(x, y) ? item.secondary() : item.primary();
                };
                image.setPixelRGBA(x, y, rgb | 0xff000000);
            }
        }
        Minecraft.getInstance().getTextureManager().register(textureId(item), new DynamicTexture(image));
    }

    private static ResourceLocation textureId(Item item) {
        return ResourceLocation.fromNamespaceAndPath("sectorvisual", "catalog/" + item.id());
    }

    private static int blend(int first, int second, float amount) {
        int r = (int) (((first >> 16) & 255) * (1 - amount) + ((second >> 16) & 255) * amount);
        int g = (int) (((first >> 8) & 255) * (1 - amount) + ((second >> 8) & 255) * amount);
        int b = (int) ((first & 255) * (1 - amount) + (second & 255) * amount);
        return (r << 16) | (g << 8) | b;
    }

    private static boolean star(int x, int y) {
        int dx = Math.floorMod(x + 4, 12) - 6, dy = Math.floorMod(y + 4, 12) - 6;
        return Math.abs(dx) <= 1 && Math.abs(dy) <= 4 || Math.abs(dy) <= 1 && Math.abs(dx) <= 4;
    }

    private static boolean heart(int x, int y) {
        int px = Math.floorMod(x + 3, 12), py = Math.floorMod(y + 2, 12);
        return py >= 2 && py <= 5 && (px >= 1 && px <= 4 || px >= 7 && px <= 10)
                || py >= 5 && py <= 9 && px >= 2 + py - 5 && px <= 9 - py + 5;
    }
}
