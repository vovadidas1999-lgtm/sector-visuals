package sectorvisual;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

public final class KillEffects {
    public static final String[] IDS = {
            "drone", "firework", "lightning", "hearts", "smoke", "slime", "flame", "soul", "snow",
            "crit", "totem", "shatter", "portal", "enchant", "dragon", "endrod", "explode", "sonic",
            "confetti", "blood"
    };
    public static final String[] NAMES = {
            "Шахед", "Фейерверк", "Молния", "Сердца", "Дым", "Слизь", "Пламя", "Души", "Снег",
            "Крит", "Тотем", "Разрыв на части", "Портал", "Зачарование", "Дракон", "Энд-стержень",
            "Взрыв", "Соник", "Конфетти", "Кровь"
    };

    private static final Random RANDOM = new Random();
    private static float previousHealth = -1;
    private static boolean previousDead;

    private KillEffects() {}

    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            previousHealth = -1;
            previousDead = false;
            return;
        }
        float health = mc.player.getHealth();
        if (previousHealth < 0) {
            previousHealth = health;
            previousDead = health <= 0;
            return;
        }
        if (health < previousHealth) playHitSound();
        if (health <= 0 && !previousDead) playDeathSound();
        previousHealth = health;
        previousDead = health <= 0;
    }

    public static void onKill(Vec3 position) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !Config.on("killeffects")) return;
        String effect = Config.get("kill.effect", "drone");
        if (effect.equals("drone")) Drones.spawn(position.x, position.y, position.z);
        burst(mc, position, effect);
        playKillSound(position);
    }

    private static void burst(Minecraft mc, Vec3 p, String effect) {
        int count = 60;
        SimpleParticleType particle = switch (effect) {
            case "hearts" -> ParticleTypes.HEART;
            case "smoke" -> ParticleTypes.LARGE_SMOKE;
            case "slime" -> ParticleTypes.ITEM_SLIME;
            case "flame" -> ParticleTypes.FLAME;
            case "soul" -> ParticleTypes.SOUL;
            case "snow" -> ParticleTypes.SNOWFLAKE;
            case "crit" -> ParticleTypes.CRIT;
            case "totem" -> ParticleTypes.TOTEM_OF_UNDYING;
            case "shatter" -> ParticleTypes.CRIT;
            case "portal" -> ParticleTypes.PORTAL;
            case "enchant" -> ParticleTypes.ENCHANT;
            case "dragon" -> ParticleTypes.DRAGON_BREATH;
            case "endrod" -> ParticleTypes.END_ROD;
            case "explode" -> ParticleTypes.EXPLOSION;
            case "sonic" -> ParticleTypes.SONIC_BOOM;
            case "confetti" -> ParticleTypes.FIREWORK;
            case "blood" -> ParticleTypes.DAMAGE_INDICATOR;
            default -> ParticleTypes.FIREWORK;
        };
        for (int i = 0; i < count; i++) {
            mc.level.addParticle(particle, p.x, p.y + 1, p.z,
                    RANDOM.nextGaussian() * 0.25, RANDOM.nextDouble() * 0.45,
                    RANDOM.nextGaussian() * 0.25);
        }
        if (effect.equals("firework")) {
            mc.level.playLocalSound(p.x, p.y, p.z, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST.value(),
                    SoundSource.PLAYERS, 1.2f, 1f, false);
        }
    }

    public static void playCustomOrBuiltIn(String category, Vec3 position, net.minecraft.sounds.SoundEvent builtIn,
                                           float volume, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Path file = FabricLoader.getInstance().getConfigDir().resolve("sectorvisual-sounds")
                .resolve(category + ".ogg");
        if (Files.exists(file)) {
            // Minecraft's built-in ResourceManager loads OGG only from a resource pack.
            // Use the game sound as a safe fallback until the resource pack is reloaded.
        }
        mc.level.playLocalSound(position.x, position.y, position.z, builtIn, SoundSource.PLAYERS, volume, pitch, false);
    }

    private static void playKillSound(Vec3 position) {
        float volume = Float.parseFloat(Config.get("kill.sound.volume", "1.0"));
        playCustomOrBuiltIn("kill", position, SoundEvents.EXPERIENCE_ORB_PICKUP.value(), volume, 1.15f);
    }

    private static void playHitSound() {
        Minecraft mc = Minecraft.getInstance();
        if (!Config.on("hitsounds")) return;
        float volume = Float.parseFloat(Config.get("hit.sound.volume", "1.0"));
        playCustomOrBuiltIn("hurt", mc.player.position(), SoundEvents.PLAYER_HURT, volume, 1f);
    }

    private static void playDeathSound() {
        Minecraft mc = Minecraft.getInstance();
        if (!Config.on("deathsounds")) return;
        float volume = Float.parseFloat(Config.get("death.sound.volume", "1.0"));
        playCustomOrBuiltIn("death", mc.player.position(), SoundEvents.PLAYER_DEATH, volume, 1f);
    }
}
