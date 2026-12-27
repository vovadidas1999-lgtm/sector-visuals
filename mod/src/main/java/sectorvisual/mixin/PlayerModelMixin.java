package sectorvisual.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sectorvisual.State;

@Mixin(PlayerModel.class)
public class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;)V", at = @At("TAIL"))
    private void sectorvisual$emote(PlayerRenderState state, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity entity = mc.level.getEntity(state.id);
        if (entity == null) return;
        State.Emote emote = State.emote(entity.getUUID());
        if (emote == null) return;
        PlayerModel m = (PlayerModel) (Object) this;
        float t = (System.currentTimeMillis() - emote.start()) / 1000f;
        float[] basePose = capturePose(m);
        float s = (float) Math.sin(t * 8);
        float c = (float) Math.cos(t * 6);
        float slow = (float) Math.sin(t * 3);
        switch (emote.id()) {
            case "wave" -> {
                m.rightArm.xRot = -2.8f + s * 0.12f;
                m.rightArm.zRot = s * 0.5f;
                m.head.yRot = c * 0.08f;
            }
            case "dance" -> {
                m.rightArm.xRot = -1.5f + s;
                m.leftArm.xRot = -1.5f - s;
                m.rightLeg.xRot = s * 0.5f;
                m.leftLeg.xRot = -s * 0.5f;
                m.head.zRot = s * 0.25f;
                m.body.yRot = c * 0.18f;
            }
            case "salute" -> {
                m.rightArm.xRot = -2.1f + s * 0.08f;
                m.rightArm.yRot = -0.8f + c * 0.06f;
                m.head.xRot = -0.08f;
            }
            case "clap" -> {
                m.rightArm.xRot = -1.4f + Math.abs(s) * 0.15f;
                m.leftArm.xRot = -1.4f + Math.abs(s) * 0.15f;
                m.rightArm.yRot = -0.4f - s * 0.3f;
                m.leftArm.yRot = 0.4f + s * 0.3f;
                m.body.xRot = -0.05f + Math.abs(s) * 0.05f;
            }
            case "overclap" -> {
                m.rightArm.xRot = -2.85f + Math.abs(s) * 0.12f;
                m.leftArm.xRot = -2.85f + Math.abs(s) * 0.12f;
                m.rightArm.zRot = -0.2f - c * 0.08f;
                m.leftArm.zRot = 0.2f + c * 0.08f;
                m.head.xRot = -0.12f;
                m.body.yRot = slow * 0.08f;
            }
            case "sixseven" -> {
                boolean rightUp = s >= 0;
                m.rightArm.xRot = rightUp ? -2.75f : -0.35f;
                m.leftArm.xRot = rightUp ? -0.35f : -2.75f;
                m.rightArm.zRot = -0.2f + c * 0.1f;
                m.leftArm.zRot = 0.2f - c * 0.1f;
                m.body.zRot = slow * 0.08f;
                m.rightLeg.xRot = slow * 0.18f;
                m.leftLeg.xRot = -slow * 0.18f;
            }
            case "floss" -> {
                m.rightArm.xRot = -0.4f + s * 0.25f;
                m.leftArm.xRot = -0.4f - s * 0.25f;
                m.rightArm.zRot = -1.1f + c * 0.14f;
                m.leftArm.zRot = 1.1f + c * 0.14f;
                m.body.yRot = s * 0.28f;
                m.rightLeg.xRot = c * 0.28f;
                m.leftLeg.xRot = -c * 0.28f;
                m.head.zRot = slow * 0.1f;
            }
            case "dab" -> {
                m.rightArm.xRot = -2.55f + s * 0.08f;
                m.rightArm.zRot = -0.25f;
                m.leftArm.xRot = -0.55f;
                m.leftArm.zRot = 1.15f;
                m.head.zRot = -0.28f;
                m.body.zRot = 0.14f;
            }
            case "robot" -> {
                m.rightArm.xRot = -1.1f + (float) Math.sin(t * 4) * 0.2f;
                m.leftArm.xRot = -1.1f - (float) Math.sin(t * 4) * 0.2f;
                m.rightArm.zRot = -0.65f;
                m.leftArm.zRot = 0.65f;
                m.body.yRot = (float) Math.sin(t * 4) * 0.12f;
                m.head.yRot = (float) Math.cos(t * 4) * 0.1f;
                m.rightLeg.xRot = (float) Math.sin(t * 4) * 0.12f;
                m.leftLeg.xRot = -(float) Math.sin(t * 4) * 0.12f;
            }
            case "bodywave" -> {
                m.head.xRot = (float) Math.sin(t * 5) * 0.15f;
                m.body.xRot = (float) Math.sin(t * 5 - 1) * 0.18f;
                m.rightArm.xRot = -0.4f + (float) Math.sin(t * 5 - 2) * 0.2f;
                m.leftArm.xRot = -0.4f + (float) Math.sin(t * 5 - 2) * 0.2f;
                m.rightLeg.xRot = (float) Math.sin(t * 5 - 3) * 0.12f;
                m.leftLeg.xRot = (float) Math.sin(t * 5 - 3) * 0.12f;
            }
            case "bow" -> {
                m.body.xRot = 0.45f + slow * 0.08f;
                m.head.xRot = 0.55f + slow * 0.1f;
                m.rightArm.xRot = -0.25f;
                m.leftArm.xRot = -0.25f;
                m.rightLeg.xRot = -0.08f;
                m.leftLeg.xRot = -0.08f;
            }
            case "jump" -> {
                float hop = Math.abs(s);
                m.body.xRot = -0.12f + hop * 0.18f;
                m.rightArm.xRot = -1.8f + slow * 0.12f;
                m.leftArm.xRot = -1.8f - slow * 0.12f;
                m.rightLeg.xRot = -0.35f + hop * 0.2f;
                m.leftLeg.xRot = -0.35f + hop * 0.2f;
                m.head.xRot = -0.08f;
            }
            case "spin" -> {
                m.body.yRot = (float) Math.sin(t * 4) * 0.9f;
                m.rightArm.xRot = -1.45f + c * 0.18f;
                m.leftArm.xRot = -1.45f - c * 0.18f;
                m.rightLeg.xRot = s * 0.22f;
                m.leftLeg.xRot = -s * 0.22f;
                m.head.yRot = -m.body.yRot * 0.35f;
            }
            case "victory" -> {
                m.rightArm.xRot = -2.85f + Math.abs(s) * 0.12f;
                m.leftArm.xRot = -2.85f + Math.abs(s) * 0.12f;
                m.rightArm.zRot = -0.5f;
                m.leftArm.zRot = 0.5f;
                m.body.xRot = -0.12f + slow * 0.08f;
                m.head.xRot = -0.16f;
                m.rightLeg.xRot = s * 0.15f;
                m.leftLeg.xRot = -s * 0.15f;
            }
            case "cry" -> {
                m.head.xRot = 0.42f + Math.abs(s) * 0.08f;
                m.head.zRot = c * 0.05f;
                m.rightArm.xRot = -1.15f + s * 0.06f;
                m.leftArm.xRot = -1.15f - s * 0.06f;
                m.rightArm.zRot = -0.4f;
                m.leftArm.zRot = 0.4f;
                m.body.xRot = 0.16f + Math.abs(s) * 0.04f;
            }
            case "laugh" -> {
                m.head.xRot = -0.18f + Math.abs(s) * 0.22f;
                m.head.zRot = s * 0.12f;
                m.body.xRot = -0.12f + Math.abs(s) * 0.2f;
                m.rightArm.xRot = -0.8f + s * 0.1f;
                m.leftArm.xRot = -0.8f - s * 0.1f;
                m.rightLeg.xRot = s * 0.12f;
                m.leftLeg.xRot = -s * 0.12f;
            }
            case "heart" -> {
                m.rightArm.xRot = -1.45f;
                m.leftArm.xRot = -1.45f;
                m.rightArm.yRot = -0.35f - Math.abs(s) * 0.06f;
                m.leftArm.yRot = 0.35f + Math.abs(s) * 0.06f;
                m.head.xRot = -0.12f;
                m.body.yRot = slow * 0.06f;
            }
            case "shrug" -> {
                m.rightArm.xRot = -0.75f + s * 0.08f;
                m.leftArm.xRot = -0.75f - s * 0.08f;
                m.rightArm.zRot = -0.75f;
                m.leftArm.zRot = 0.75f;
                m.head.zRot = slow * 0.12f;
                m.body.zRot = -slow * 0.06f;
            }
            case "flex" -> {
                m.rightArm.xRot = -1.4f + s * 0.08f;
                m.leftArm.xRot = -1.4f - s * 0.08f;
                m.rightArm.zRot = -1.05f;
                m.leftArm.zRot = 1.05f;
                m.body.xRot = -0.08f;
                m.head.xRot = -0.1f;
            }
            case "moonwalk" -> {
                m.rightLeg.xRot = s * 0.3f;
                m.leftLeg.xRot = -s * 0.3f;
                m.body.yRot = c * 0.08f;
                m.rightArm.xRot = -0.55f + s * 0.1f;
                m.leftArm.xRot = -0.55f - s * 0.1f;
                m.head.yRot = -c * 0.06f;
            }
            case "breakdance" -> {
                m.body.zRot = s * 0.22f;
                m.body.xRot = 0.18f + Math.abs(c) * 0.12f;
                m.rightArm.xRot = -1.5f + s * 0.18f;
                m.leftArm.xRot = -1.5f - s * 0.18f;
                m.rightLeg.xRot = c * 0.45f;
                m.leftLeg.xRot = -c * 0.45f;
                m.head.zRot = -s * 0.1f;
            }
            case "cheer" -> {
                m.rightArm.xRot = -2.5f + s * 0.12f;
                m.leftArm.xRot = -2.5f - s * 0.12f;
                m.rightArm.zRot = -0.35f;
                m.leftArm.zRot = 0.35f;
                m.body.xRot = -0.1f + slow * 0.1f;
                m.rightLeg.xRot = c * 0.16f;
                m.leftLeg.xRot = -c * 0.16f;
            }
            case "think" -> {
                m.rightArm.xRot = -1.65f;
                m.rightArm.yRot = -0.35f;
                m.head.xRot = -0.1f + slow * 0.06f;
                m.head.yRot = 0.12f + c * 0.08f;
                m.leftArm.xRot = -0.2f;
                m.body.zRot = c * 0.04f;
            }
            case "celebrate" -> {
                m.rightArm.xRot = -2.8f + s * 0.1f;
                m.leftArm.xRot = -2.8f - s * 0.1f;
                m.rightArm.zRot = -0.55f;
                m.leftArm.zRot = 0.55f;
                m.rightLeg.xRot = slow * 0.2f;
                m.leftLeg.xRot = -slow * 0.2f;
                m.body.yRot = s * 0.1f;
            }
            default -> { }
        }
        float duration = State.EMOTE_MS / 1000f;
        float fadeIn = clamp(t / 0.25f);
        float fadeOut = clamp((duration - t) / 0.35f);
        float blend = smoothstep(Math.min(fadeIn, fadeOut));
        blendPose(m, basePose, blend);
    }

    private static float[] capturePose(PlayerModel m) {
        return new float[]{
                m.head.xRot, m.head.yRot, m.head.zRot,
                m.body.xRot, m.body.yRot, m.body.zRot,
                m.rightArm.xRot, m.rightArm.yRot, m.rightArm.zRot,
                m.leftArm.xRot, m.leftArm.yRot, m.leftArm.zRot,
                m.rightLeg.xRot, m.rightLeg.yRot, m.rightLeg.zRot,
                m.leftLeg.xRot, m.leftLeg.yRot, m.leftLeg.zRot
        };
    }

    private static void blendPose(PlayerModel m, float[] base, float weight) {
        int i = 0;
        i = blendPart(m.head, base, i, weight);
        i = blendPart(m.body, base, i, weight);
        i = blendPart(m.rightArm, base, i, weight);
        i = blendPart(m.leftArm, base, i, weight);
        i = blendPart(m.rightLeg, base, i, weight);
        blendPart(m.leftLeg, base, i, weight);
    }

    private static int blendPart(ModelPart part, float[] base, int index, float weight) {
        part.xRot = lerp(base[index], part.xRot, weight);
        part.yRot = lerp(base[index + 1], part.yRot, weight);
        part.zRot = lerp(base[index + 2], part.zRot, weight);
        return index + 3;
    }

    private static float lerp(float from, float to, float amount) {
        return from + (to - from) * amount;
    }

    private static float clamp(float value) {
        return Math.max(0, Math.min(1, value));
    }

    private static float smoothstep(float value) {
        return value * value * (3 - 2 * value);
    }
}
