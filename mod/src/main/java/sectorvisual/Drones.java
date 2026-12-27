package sectorvisual;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Drones {
    private static final int FLIGHT = 40;
    private static final Random RANDOM = new Random();

    private static class Drone {
        Vec3 from, to;
        int age;

        Vec3 at(float t) { return from.lerp(to, Math.min(1f, t / FLIGHT)); }
    }

    private static final List<Drone> LIST = new ArrayList<>();

    public static void clear() { LIST.clear(); }

    public static void spawn(double x, double y, double z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || LIST.size() >= 8) return;
        Drone d = new Drone();
        double angle = RANDOM.nextDouble() * Math.PI * 2;
        d.to = new Vec3(x, y + 1, z);
        d.from = d.to.add(Math.cos(angle) * 30, 18, Math.sin(angle) * 30);
        LIST.add(d);
        mc.level.playLocalSound(x, y, z, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 3f, 0.5f, false);
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Iterator<Drone> it = LIST.iterator();
        while (it.hasNext()) {
            Drone d = it.next();
            d.age++;
            Vec3 p = d.at(d.age);
            mc.level.addParticle(ParticleTypes.SMOKE, p.x, p.y, p.z, 0, 0, 0);
            if (d.age >= FLIGHT) {
                explode(d.to);
                it.remove();
            }
        }
    }

    private static void explode(Vec3 p) {
        Minecraft mc = Minecraft.getInstance();
        mc.level.addParticle(ParticleTypes.EXPLOSION_EMITTER, p.x, p.y, p.z, 0, 0, 0);
        for (int i = 0; i < 60; i++) {
            mc.level.addParticle(i % 2 == 0 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z,
                    RANDOM.nextGaussian() * 0.2, RANDOM.nextDouble() * 0.3, RANDOM.nextGaussian() * 0.2);
        }
        float volume = Float.parseFloat(Config.get(Features.DRONE_SOUND));
        mc.level.playLocalSound(p.x, p.y, p.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS,
                volume * 2f, 0.9f, false);
    }

    public static void render(WorldRenderContext context) {
        if (LIST.isEmpty() || context.consumers() == null || context.matrixStack() == null) return;
        PoseStack pose = context.matrixStack();
        Vec3 camera = context.camera().getPosition();
        float partial = context.tickCounter().getGameTimeDeltaPartialTick(false);
        int light = LightTexture.FULL_BRIGHT;
        for (Drone d : LIST) {
            Vec3 p = d.at(d.age + partial);
            Vec3 dir = d.to.subtract(d.from).normalize();
            pose.pushPose();
            pose.translate(p.x - camera.x, p.y - camera.y, p.z - camera.z);
            pose.mulPose(Axis.YP.rotation((float) Math.atan2(dir.x, dir.z)));
            pose.mulPose(Axis.XP.rotation((float) -Math.asin(dir.y)));
            VertexConsumer out = Quads.buffer(context.consumers(), "drone");
            // треугольное крыло (нос по +Z)
            Quads.quad(pose, out, light, new float[]{0, 0, 0.9f, 0, 0, 0.9f, 1.0f, 0, -0.8f, -1.0f, 0, -0.8f});
            // корпус
            Quads.quad(pose, out, light, new float[]{-0.12f, 0.12f, 1.2f, 0.12f, 0.12f, 1.2f, 0.12f, 0.12f, -0.9f, -0.12f, 0.12f, -0.9f});
            Quads.quad(pose, out, light, new float[]{-0.12f, -0.12f, 1.2f, 0.12f, -0.12f, 1.2f, 0.12f, -0.12f, -0.9f, -0.12f, -0.12f, -0.9f});
            Quads.quad(pose, out, light, new float[]{0.12f, 0.12f, 1.2f, 0.12f, -0.12f, 1.2f, 0.12f, -0.12f, -0.9f, 0.12f, 0.12f, -0.9f});
            Quads.quad(pose, out, light, new float[]{-0.12f, 0.12f, 1.2f, -0.12f, -0.12f, 1.2f, -0.12f, -0.12f, -0.9f, -0.12f, 0.12f, -0.9f});
            // кили на концах крыла
            for (float x : new float[]{-1.0f, 1.0f}) {
                Quads.quad(pose, out, light, new float[]{x, 0.3f, -0.5f, x, 0.3f, -0.8f, x, -0.3f, -0.8f, x, -0.3f, -0.5f});
            }
            pose.popPose();
        }
    }
}
