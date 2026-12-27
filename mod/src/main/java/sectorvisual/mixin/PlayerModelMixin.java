package sectorvisual.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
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
        float s = (float) Math.sin(t * 8);
        switch (emote.id()) {
            case "wave" -> {
                m.rightArm.xRot = -2.8f;
                m.rightArm.zRot = s * 0.5f;
            }
            case "dance" -> {
                m.rightArm.xRot = -1.5f + s;
                m.leftArm.xRot = -1.5f - s;
                m.rightLeg.xRot = s * 0.5f;
                m.leftLeg.xRot = -s * 0.5f;
                m.head.zRot = s * 0.25f;
            }
            case "salute" -> {
                m.rightArm.xRot = -2.1f;
                m.rightArm.yRot = -0.8f;
            }
            case "clap" -> {
                m.rightArm.xRot = -1.4f;
                m.leftArm.xRot = -1.4f;
                m.rightArm.yRot = -0.4f - s * 0.3f;
                m.leftArm.yRot = 0.4f + s * 0.3f;
            }
            default -> { }
        }
    }
}
