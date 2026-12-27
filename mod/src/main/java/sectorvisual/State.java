package sectorvisual;

import net.minecraft.client.Minecraft;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class State {
    public record Look(String wings, String mask, String cape, String trail) {}
    public record Emote(String id, long start) {}

    public static final Map<UUID, Look> others = new HashMap<>();
    public static final Map<UUID, Emote> emotes = new HashMap<>();
    public static final long EMOTE_MS = 5000;

    public static Look own() {
        boolean c = Config.on("cosmetics");
        return new Look(c ? Config.get(Features.WINGS) : "none",
                c ? Config.get(Features.MASK) : "none",
                c ? Config.get(Features.CAPE) : "none",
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
