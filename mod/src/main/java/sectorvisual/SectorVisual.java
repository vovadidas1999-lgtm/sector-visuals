package sectorvisual;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;
import java.util.UUID;

public class SectorVisual implements ClientModInitializer {
    public static boolean dirty = true;
    public static KeyMapping menuKey, zoomKey, emoteKey;
    private static boolean addedVision = false;
    private static CameraType cameraBefore = null;

    @Override
    public void onInitializeClient() {
        Config.load();
        menuKey = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoomKey = key("zoom", GLFW.GLFW_KEY_C);
        emoteKey = key("emote", GLFW.GLFW_KEY_B);

        PayloadTypeRegistry.playC2S().register(Msg.TYPE, Msg.CODEC);
        PayloadTypeRegistry.playS2C().register(Msg.TYPE, Msg.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(Msg.TYPE, (msg, context) ->
                context.client().execute(() -> receive(msg.data())));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> dirty = true);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            State.others.clear();
            State.emotes.clear();
            Drones.clear();
            addedVision = false;
        });

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudRenderCallback.EVENT.register((g, delta) -> Hud.render(g));
        WorldRenderEvents.AFTER_ENTITIES.register(Drones::render);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerRenderer player) helper.register(new CosmeticLayer(player));
        });
    }

    private static KeyMapping key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.sectorvisual." + name, InputConstants.Type.KEYSYM, code, "category.sectorvisual"));
    }

    public static void playEmote() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !Config.on("cosmetics")) return;
        String id = Config.get(Features.EMOTE);
        State.emotes.put(mc.player.getUUID(), new State.Emote(id, System.currentTimeMillis()));
        if (cameraBefore == null) cameraBefore = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        if (ClientPlayNetworking.canSend(Msg.TYPE)) ClientPlayNetworking.send(new Msg("E|" + id));
    }

    private void tick(Minecraft mc) {
        while (menuKey.consumeClick()) if (mc.screen == null) mc.setScreen(new MenuScreen());
        while (emoteKey.consumeClick()) playEmote();
        if (mc.player == null || mc.level == null) return;

        if (dirty && ClientPlayNetworking.canSend(Msg.TYPE)) {
            State.Look l = State.own();
            ClientPlayNetworking.send(new Msg("C|" + l.wings() + "|" + l.mask() + "|" + l.cape() + "|"
                    + l.trail() + "|" + (Config.on("drone") ? "1" : "0")));
            dirty = false;
        }

        if (cameraBefore != null && State.emote(mc.player.getUUID()) == null) {
            mc.options.setCameraType(cameraBefore);
            cameraBefore = null;
        }

        boolean bright = Config.on("fullbright");
        if (bright && !mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,
                    MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
            addedVision = true;
        } else if (!bright && addedVision) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
            addedVision = false;
        }

        for (AbstractClientPlayer p : mc.level.players()) {
            State.Look l = State.look(p.getUUID());
            if (l == null || p.isInvisible() || p.tickCount % 3 != 0) continue;
            if (p.getDeltaMovement().horizontalDistanceSqr() < 0.001 && p.position().distanceToSqr(p.xo, p.yo, p.zo) < 0.001) continue;
            SimpleParticleType particle = switch (l.trail()) {
                case "flame" -> ParticleTypes.FLAME;
                case "heart" -> ParticleTypes.HEART;
                case "snow" -> ParticleTypes.SNOWFLAKE;
                case "soul" -> ParticleTypes.SOUL_FIRE_FLAME;
                default -> null;
            };
            if (particle != null) mc.level.addParticle(particle, p.getX(), p.getY() + 0.1, p.getZ(), 0, 0.01, 0);
        }
        Drones.tick();
    }

    private static void receive(String data) {
        String[] a = data.split("\\|");
        try {
            switch (a[0]) {
                case "C" -> State.others.put(UUID.fromString(a[1]), new State.Look(a[2], a[3], a[4], a[5]));
                case "E" -> State.emotes.put(UUID.fromString(a[1]), new State.Emote(a[2], System.currentTimeMillis()));
                case "Q" -> {
                    State.others.remove(UUID.fromString(a[1]));
                    State.emotes.remove(UUID.fromString(a[1]));
                }
                case "D" -> Drones.spawn(Double.parseDouble(a[1]), Double.parseDouble(a[2]), Double.parseDouble(a[3]));
                default -> { }
            }
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            System.err.println("[SectorVisual] Неверное сообщение сервера: " + data);
        }
    }
}
