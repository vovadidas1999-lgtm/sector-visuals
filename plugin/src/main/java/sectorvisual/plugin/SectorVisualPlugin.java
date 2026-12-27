package sectorvisual.plugin;

import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SectorVisualPlugin extends JavaPlugin implements Listener, PluginMessageListener {
    private static final String CHANNEL = "sectorvisual:main";
    private final Map<UUID, String> looks = new HashMap<>();
    private final Map<UUID, Boolean> drones = new HashMap<>();
    private final Map<UUID, Long> lastEmote = new HashMap<>();

    // друзья: хранятся в friends.yml
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int MAX_FRIENDS = 50;
    private final Map<UUID, Set<UUID>> friends = new HashMap<>();
    private final Map<UUID, String> codes = new HashMap<>();
    private final Map<String, UUID> byCode = new HashMap<>();
    private final Map<UUID, String> names = new HashMap<>();
    private final Map<UUID, Set<UUID>> requests = new HashMap<>(); // кому -> от кого
    private final Map<UUID, Long> lastPing = new HashMap<>();
    private final Map<UUID, Long> lastAdd = new HashMap<>();
    private File friendsFile;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getMessenger().registerOutgoingPluginChannel(this, CHANNEL);
        getServer().getMessenger().registerIncomingPluginChannel(this, CHANNEL, this);
        getServer().getPluginManager().registerEvents(this, this);
        friendsFile = new File(getDataFolder(), "friends.yml");
        loadFriends();
    }

    @Override
    public void onDisable() { saveFriends(); }

    private void loadFriends() {
        if (!friendsFile.exists()) return;
        YamlConfiguration y = YamlConfiguration.loadConfiguration(friendsFile);
        var section = y.getConfigurationSection("players");
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            try {
                UUID id = UUID.fromString(key);
                String code = section.getString(key + ".code", "");
                if (!code.isEmpty()) {
                    codes.put(id, code);
                    byCode.put(code, id);
                }
                names.put(id, section.getString(key + ".name", "?"));
                Set<UUID> set = new HashSet<>();
                for (String f : section.getStringList(key + ".friends")) set.add(UUID.fromString(f));
                friends.put(id, set);
            } catch (IllegalArgumentException ignored) { }
        }
    }

    private void saveFriends() {
        YamlConfiguration y = new YamlConfiguration();
        for (UUID id : codes.keySet()) {
            String base = "players." + id;
            y.set(base + ".code", codes.get(id));
            y.set(base + ".name", names.getOrDefault(id, "?"));
            List<String> list = new ArrayList<>();
            for (UUID f : friends.getOrDefault(id, Set.of())) list.add(f.toString());
            y.set(base + ".friends", list);
        }
        try {
            getDataFolder().mkdirs();
            y.save(friendsFile);
        } catch (IOException e) {
            getLogger().warning("Не удалось сохранить friends.yml: " + e);
        }
    }

    private String codeOf(UUID id) {
        String code = codes.get(id);
        if (code != null) return code;
        SecureRandom random = new SecureRandom();
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 6; i++) sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
            code = sb.toString();
        } while (byCode.containsKey(code));
        codes.put(id, code);
        byCode.put(code, id);
        return code;
    }

    private Player online(UUID id) { return getServer().getPlayer(id); }

    private boolean areFriends(UUID a, UUID b) { return friends.getOrDefault(a, Set.of()).contains(b); }

    /** Список друзей для меню: ник, в сети ли. */
    private void sendFriendList(Player player) { sendFriendList(player, null); }

    private void sendFriendList(Player player, UUID leaving) {
        StringBuilder sb = new StringBuilder("L");
        for (UUID f : friends.getOrDefault(player.getUniqueId(), Set.of())) {
            boolean here = online(f) != null && !f.equals(leaving);
            sb.append('|').append(names.getOrDefault(f, "?")).append(':').append(here ? '1' : '0');
        }
        send(player, sb.toString());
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
        } else if (text.equals("P?")) {
            names.put(id, player.getName());
            send(player, "P|" + player.getName() + "|" + codeOf(id));
            sendFriendList(player);
            for (UUID f : friends.getOrDefault(id, Set.of())) {
                Player other = online(f);
                if (other != null) sendFriendList(other);
            }
            saveFriends();
            Set<UUID> pending = requests.getOrDefault(id, Set.of());
            for (UUID from : pending) send(player, "R|" + names.getOrDefault(from, "?"));
        } else if (text.matches("A\\|[A-Za-z0-9]{6}")) {
            addFriend(player, text.substring(2).toUpperCase());
        } else if (text.matches("Y\\|[A-Za-z0-9_]{1,16}")) {
            answerRequest(player, text.substring(2), true);
        } else if (text.matches("N\\|[A-Za-z0-9_]{1,16}")) {
            answerRequest(player, text.substring(2), false);
        } else if (text.matches("X\\|[A-Za-z0-9_]{1,16}")) {
            removeFriend(player, text.substring(2));
        } else if (text.matches("M\\|[-0-9.]{1,20}\\|[-0-9.]{1,20}\\|[-0-9.]{1,20}\\|[a-z]{1,10}")) {
            sendPing(player, text.split("\\|"));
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
        for (UUID f : friends.getOrDefault(id, Set.of())) {
            Player other = online(f);
            if (other != null) sendFriendList(other, id);
        }
        lastPing.remove(id);
        lastAdd.remove(id);
        looks.remove(id);
        drones.remove(id);
        lastEmote.remove(id);
        for (Player other : getServer().getOnlinePlayers()) send(other, "Q|" + id);
    }

    private void addFriend(Player player, String code) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        if (now - lastAdd.getOrDefault(id, 0L) < 2000) return;
        lastAdd.put(id, now);
        UUID target = byCode.get(code);
        if (target == null) {
            send(player, "S|Игрока с таким ID нет");
            return;
        }
        if (target.equals(id)) {
            send(player, "S|Это ваш собственный ID");
            return;
        }
        if (areFriends(id, target)) {
            send(player, "S|Вы уже друзья");
            return;
        }
        if (friends.getOrDefault(id, Set.of()).size() >= MAX_FRIENDS) {
            send(player, "S|Список друзей заполнен");
            return;
        }
        // если он уже отправил заявку нам, считаем это согласием
        Set<UUID> mine = requests.get(id);
        if (mine != null && mine.remove(target)) {
            makeFriends(id, target);
            return;
        }
        requests.computeIfAbsent(target, k -> new HashSet<>()).add(id);
        send(player, "S|Заявка отправлена: " + names.getOrDefault(target, "?"));
        Player other = online(target);
        if (other != null) send(other, "R|" + player.getName());
    }

    private void answerRequest(Player player, String fromName, boolean accept) {
        UUID id = player.getUniqueId();
        Set<UUID> pending = requests.get(id);
        if (pending == null) return;
        UUID from = null;
        for (UUID u : pending) if (names.getOrDefault(u, "").equalsIgnoreCase(fromName)) from = u;
        if (from == null) return;
        pending.remove(from);
        if (accept) makeFriends(id, from);
        else send(player, "S|Заявка отклонена");
    }

    private void makeFriends(UUID a, UUID b) {
        friends.computeIfAbsent(a, k -> new HashSet<>()).add(b);
        friends.computeIfAbsent(b, k -> new HashSet<>()).add(a);
        saveFriends();
        for (UUID u : new UUID[]{a, b}) {
            Player p = online(u);
            if (p == null) continue;
            UUID other = u.equals(a) ? b : a;
            send(p, "S|Теперь вы друзья с " + names.getOrDefault(other, "?"));
            sendFriendList(p);
        }
    }

    private void removeFriend(Player player, String name) {
        UUID id = player.getUniqueId();
        UUID found = null;
        for (UUID f : friends.getOrDefault(id, Set.of())) if (names.getOrDefault(f, "").equalsIgnoreCase(name)) found = f;
        if (found == null) return;
        friends.get(id).remove(found);
        Set<UUID> theirs = friends.get(found);
        if (theirs != null) theirs.remove(id);
        saveFriends();
        sendFriendList(player);
        Player other = online(found);
        if (other != null) sendFriendList(other);
    }

    /** Метка: только друзьям с модом, в любом мире сервера. */
    private void sendPing(Player player, String[] a) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        if (now - lastPing.getOrDefault(id, 0L) < 1000) return;
        lastPing.put(id, now);
        try {
            double x = Double.parseDouble(a[1]), y = Double.parseDouble(a[2]), z = Double.parseDouble(a[3]);
            if (Math.abs(x) > 3.0E7 || Math.abs(z) > 3.0E7 || Math.abs(y) > 5000) return;
            String text = "M|" + player.getName() + "|" + player.getWorld().getName() + "|" + x + "|" + y + "|" + z + "|" + a[4];
            for (UUID f : friends.getOrDefault(id, Set.of())) {
                Player other = online(f);
                if (other != null) send(other, text);
            }
            send(player, "S|Метка отправлена друзьям");
        } catch (NumberFormatException ignored) { }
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
