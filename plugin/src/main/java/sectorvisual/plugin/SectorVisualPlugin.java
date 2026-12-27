package sectorvisual.plugin;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SectorVisualPlugin extends JavaPlugin implements Listener, PluginMessageListener {
    private static final String CHANNEL = "sectorvisual:main";
    private final Map<UUID, String> looks = new HashMap<>();
    private final Map<UUID, Boolean> drones = new HashMap<>();
    private final Map<UUID, Long> lastEmote = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getMessenger().registerOutgoingPluginChannel(this, CHANNEL);
        getServer().getMessenger().registerIncomingPluginChannel(this, CHANNEL, this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] bytes) {
        if (!channel.equals(CHANNEL)) return;
        String text = decode(bytes);
        if (text == null) return;
        UUID id = player.getUniqueId();
        if (text.matches("C(\\|[a-z]{1,12}){4}\\|[01]")) {
            String[] a = text.split("\\|");
            boolean first = !looks.containsKey(id);
            String look = a[1] + "|" + a[2] + "|" + a[3] + "|" + a[4];
            looks.put(id, look);
            drones.put(id, a[5].equals("1"));
            for (Player other : getServer().getOnlinePlayers()) {
                if (!other.equals(player)) send(other, "C|" + id + "|" + look);
            }
            if (first) looks.forEach((uuid, value) -> {
                if (!uuid.equals(id)) send(player, "C|" + uuid + "|" + value);
            });
        } else if (text.matches("E\\|[a-z]{1,12}")) {
            long now = System.currentTimeMillis();
            if (now - lastEmote.getOrDefault(id, 0L) < 1000) return;
            lastEmote.put(id, now);
            nearby(player.getLocation(), "E|" + id + "|" + text.substring(2), player);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null || killer.equals(event.getEntity())) return;
        if (!getConfig().getBoolean("drone", true) || !drones.getOrDefault(killer.getUniqueId(), false)) return;
        Location l = event.getEntity().getLocation();
        nearby(l, "D|" + l.getX() + "|" + l.getY() + "|" + l.getZ(), null);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        looks.remove(id);
        drones.remove(id);
        lastEmote.remove(id);
        for (Player other : getServer().getOnlinePlayers()) send(other, "Q|" + id);
    }

    private void nearby(Location center, String text, Player except) {
        double radius = getConfig().getDouble("radius", 128);
        for (Player p : center.getWorld().getPlayers()) {
            if (p.equals(except) || p.getLocation().distanceSquared(center) > radius * radius) continue;
            send(p, text);
        }
    }

    /** Отправляет только игрокам с модом. Формат: VarInt длина + UTF-8. */
    private void send(Player player, String text) {
        if (!player.getListeningPluginChannels().contains(CHANNEL)) return;
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int length = data.length;
        while ((length & ~0x7F) != 0) {
            out.write((length & 0x7F) | 0x80);
            length >>>= 7;
        }
        out.write(length);
        out.writeBytes(data);
        player.sendPluginMessage(this, CHANNEL, out.toByteArray());
    }

    private String decode(byte[] bytes) {
        int length = 0, shift = 0, index = 0;
        while (index < bytes.length && shift < 21) {
            int b = bytes[index++];
            length |= (b & 0x7F) << shift;
            if ((b & 0x80) == 0) {
                if (length > 200 || length != bytes.length - index) return null;
                return new String(bytes, index, length, StandardCharsets.UTF_8);
            }
            shift += 7;
        }
        return null;
    }
}
