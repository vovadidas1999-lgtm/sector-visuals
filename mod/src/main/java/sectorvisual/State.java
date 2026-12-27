package sectorvisual;

import net.minecraft.client.Minecraft;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class State {
    public record Look(String wings, String pack, String cape, String trail) {}
    public record Emote(String id, long start) {}

    public static final Map<UUID, Look> others = new HashMap<>();
    public static final Map<UUID, Emote> emotes = new HashMap<>();
    public static final long EMOTE_MS = 5000;

    public static Look own() {
        boolean c = Config.on("cosmetics");
        String catalogPack = Catalog.find(Config.get("catalog.pack", "")) == null
                ? "" : Config.get("catalog.pack", "");
        String catalogWings = Catalog.find(Config.get("catalog.wings", "")) == null
                ? "" : Config.get("catalog.wings", "");
        String catalogCape = Catalog.find(Config.get("catalog.cape", "")) == null
                ? "" : Config.get("catalog.cape", "");
        if (c && (!catalogPack.isEmpty() || !catalogWings.isEmpty() || !catalogCape.isEmpty())) {
            String pack = catalogPack.isEmpty() ? "none" : catalogPack;
            String wings = catalogPack.isEmpty() && !catalogWings.isEmpty() ? catalogWings : "none";
            String cape = catalogPack.isEmpty() && catalogWings.isEmpty() && !catalogCape.isEmpty()
                    ? catalogCape : "none";
            return new Look(wings, pack, cape, Config.on("trail") ? Config.get(Features.TRAIL) : "none");
        }
        String pack = c ? Config.get(Features.BACKPACK) : "none";
        String wings = c && pack.equals("none") ? Config.get(Features.WINGS) : "none";
        String cape = c && pack.equals("none") && wings.equals("none") ? Config.get(Features.CAPE) : "none";
        return new Look(wings, pack, cape,
                Config.on("trail") ? Config.get(Features.TRAIL) : "none");
    }

    public static Look look(UUID id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getUUID().equals(id)) return own();
        return others.get(id);
    }

    public static Emote emote(UUID id) {
        Emote e = emotes.get(id);
        if (e != null && System.currentTimeMillis() - e.start() > EMOTE_MS) {
            emotes.remove(id);
            return null;
        }
        return e;
    }
}
