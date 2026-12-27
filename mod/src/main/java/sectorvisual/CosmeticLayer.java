package sectorvisual;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.world.entity.Entity;

public class CosmeticLayer extends RenderLayer<PlayerRenderState, PlayerModel> {
    public CosmeticLayer(RenderLayerParent<PlayerRenderState, PlayerModel> parent) { super(parent); }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, PlayerRenderState state, float yRot, float xRot) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity entity = mc.level.getEntity(state.id);
        if (entity == null || entity.isInvisible()) return;
        State.Look look = State.look(entity.getUUID());
        if (look == null) return;

        if (!look.mask().equals("none")) {
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            VertexConsumer out = Quads.buffer(buffers, "mask_" + look.mask());
            Quads.quad(pose, out, light, new float[]{
                    -0.27f, -0.52f, -0.29f, 0.27f, -0.52f, -0.29f, 0.27f, 0.02f, -0.29f, -0.27f, 0.02f, -0.29f});
            pose.popPose();
        }

        if (!look.cape().equals("none")) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            pose.translate(0, 0, 0.2f);
            float speed = (float) Math.min(1.0, entity.getDeltaMovement().horizontalDistance() * 4);
            pose.mulPose(Axis.XP.rotationDegrees(6 + speed * 45));
            VertexConsumer out = Quads.buffer(buffers, "cape_" + look.cape());
            Quads.quad(pose, out, light, new float[]{
                    -0.31f, 0, 0, 0.31f, 0, 0, 0.31f, 1.0f, 0, -0.31f, 1.0f, 0});
            pose.popPose();
        }

        if (!look.wings().equals("none")) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            pose.translate(0, 0.2f, 0.23f);
            float flap = 30 + (float) Math.sin((System.currentTimeMillis() % 100000) / 250.0) * 20;
            for (int side = -1; side <= 1; side += 2) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(-side * flap));
                VertexConsumer out = Quads.buffer(buffers, "wings_" + look.wings());
                Quads.quad(pose, out, light, new float[]{
                        0, -0.5f, 0, side * 1.1f, -0.5f, 0, side * 1.1f, 0.6f, 0, 0, 0.6f, 0});
                pose.popPose();
            }
            pose.popPose();
        }
    }
}
