package sectorvisual;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;

public final class KillWatcher {
    private static final int TIMEOUT_TICKS = 20 * 10;

    private static UUID targetId;
    private static Vec3 targetPosition;
    private static int ticksLeft;

    private KillWatcher() {}

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (!Config.on("drone") || mc.player == null || mc.level == null) {
            clear();
            return;
        }

        if (mc.options.keyAttack.isDown() && mc.crosshairPickEntity instanceof Player target
                && target != mc.player && mc.player.distanceToSqr(target) <= 36
                && hasClearLine(mc, target)) {
            targetId = target.getUUID();
            targetPosition = target.position();
            ticksLeft = TIMEOUT_TICKS;
        }

        if (targetId == null) return;
        Player target = mc.level.getPlayerByUUID(targetId);
        if (target == null || target.isRemoved() || target.getHealth() <= 0) {
            Vec3 position = target != null ? target.position() : targetPosition;
            Drones.spawn(position.x, position.y, position.z);
            clear();
            return;
        }

        targetPosition = target.position();
        if (--ticksLeft <= 0) clear();
    }

    public static void clear() {
        targetId = null;
        targetPosition = null;
        ticksLeft = 0;
    }

    private static boolean hasClearLine(Minecraft mc, Player target) {
        return mc.level.clip(new ClipContext(mc.player.getEyePosition(), target.getEyePosition(),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.MISS;
    }
}
