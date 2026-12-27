package sectorvisual;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

/** Друзья, профиль и метки. Всё, что приходит с сервера, лежит здесь. */
public class Social {
    public record Friend(String name, boolean online) {}
    public record Mark(String owner, String world, double x, double y, double z, String kind, long time) {}

    public static String myName = "";
    public static String myCode = "";
    public static final List<Friend> friends = new ArrayList<>();
    public static final List<String> requests = new ArrayList<>();
    public static final List<Mark> marks = new ArrayList<>();
    public static String status = "";
    public static final long MARK_MS = 30000;

    public static final String[] KINDS = {"here", "danger", "loot", "help"};
    public static final String[] KIND_NAMES = {"Сюда", "Опасно", "Добыча", "Помощь"};
    public static final int[] KIND_COLORS = {0xFF55CCFF, 0xFFFF5577, 0xFFFFDD55, 0xFF55FF88};

    public static void clear() {
        myName = "";
        myCode = "";
        friends.clear();
        requests.clear();
        marks.clear();
        status = "";
    }

    public static boolean connected() { return ClientPlayNetworking.canSend(Msg.TYPE); }

    public static void send(String text) {
        if (connected()) ClientPlayNetworking.send(new Msg(text));
    }

    public static void askProfile() { send("P?"); }

    public static void addByCode(String code) {
        code = code.trim().toUpperCase();
        if (!code.matches("[A-Z0-9]{6}")) {
            status = "ID — это 6 букв и цифр";
            return;
        }
        send("A|" + code);
    }

    public static void answer(String name, boolean accept) {
        send((accept ? "Y|" : "N|") + name);
        requests.remove(name);
    }

    public static void remove(String name) { send("X|" + name); }

    public static String kindName(String kind) {
        for (int i = 0; i < KINDS.length; i++) if (KINDS[i].equals(kind)) return KIND_NAMES[i];
        return kind;
    }

    public static int kindColor(String kind) {
        for (int i = 0; i < KINDS.length; i++) if (KINDS[i].equals(kind)) return KIND_COLORS[i];
        return 0xFFFFFFFF;
    }

    /** Ставит метку туда, куда смотрит игрок (до 200 блоков). Её увидят только друзья. */
    public static void placeMark(String kind) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (!connected()) {
            notice("Метки работают только на сервере с плагином");
            return;
        }
        var hit = mc.player.pick(200, 1f, false);
        var p = hit.getLocation();
        send("M|" + String.format(java.util.Locale.ROOT, "%.1f|%.1f|%.1f", p.x, p.y, p.z) + "|" + kind);
    }

    public static void notice(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.displayClientMessage(Component.literal(text), true);
    }

    public static void receive(String[] a) {
        switch (a[0]) {
            case "P" -> {
                myName = a[1];
                myCode = a[2];
            }
            case "L" -> {
                friends.clear();
                for (int i = 1; i < a.length; i++) {
                    String[] f = a[i].split(":");
                    if (f.length == 2) friends.add(new Friend(f[0], f[1].equals("1")));
                }
            }
            case "R" -> {
                if (!requests.contains(a[1])) requests.add(a[1]);
                notice("Заявка в друзья от " + a[1] + " (меню → Друзья)");
            }
            case "S" -> {
                status = a[1];
                notice(a[1]);
            }
            case "M" -> {
                // M|ник|мир|x|y|z|тип
                marks.removeIf(m -> m.owner().equals(a[1]));
                marks.add(new Mark(a[1], a[2], Double.parseDouble(a[3]), Double.parseDouble(a[4]),
                        Double.parseDouble(a[5]), a[6], System.currentTimeMillis()));
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    mc.player.displayClientMessage(Component.literal(a[1] + ": метка «" + kindName(a[6]) + "»"), true);
                    mc.player.playSound(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, 0.6f, 1.4f);
                }
            }
            default -> { }
        }
    }

    public static void expire() {
        long now = System.currentTimeMillis();
        marks.removeIf(m -> now - m.time() > MARK_MS);
    }
}
