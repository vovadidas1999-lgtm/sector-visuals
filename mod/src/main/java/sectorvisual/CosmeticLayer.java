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

        if (!look.pack().equals("none")) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            Catalog.Item catalogItem = Catalog.find(look.pack());
            VertexConsumer out = catalogItem == null ? Quads.buffer(buffers, "pack_" + look.pack())
                    : Catalog.buffer(buffers, catalogItem);
            box(pose, out, light, -0.23f, 0.05f, 0.14f, 0.23f, 0.66f, 0.40f);
            pose.popPose();
        }

        if (!look.cape().equals("none") && (!look.cape().equals("custom") || CustomCape.ready())) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            pose.translate(0, 0, 0.2f);
            float speed = (float) Math.min(1.0, entity.getDeltaMovement().horizontalDistance() * 4);
            pose.mulPose(Axis.XP.rotationDegrees(6 + speed * 45));
            Catalog.Item catalogItem = Catalog.find(look.cape());
            VertexConsumer out = look.cape().equals("custom") ? CustomCape.buffer(buffers)
                    : catalogItem == null ? Quads.buffer(buffers, "cape_" + look.cape())
                    : Catalog.buffer(buffers, catalogItem);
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
                Catalog.Item catalogItem = Catalog.find(look.wings());
                VertexConsumer out = catalogItem == null ? Quads.buffer(buffers, "wings_" + look.wings())
                        : Catalog.buffer(buffers, catalogItem);
                Quads.quad(pose, out, light, new float[]{
                        0, -0.9f, 0, side * 1.8f, -0.9f, 0, side * 1.8f, 0.95f, 0, 0, 0.95f, 0});
                pose.popPose();
            }
            pose.popPose();
        }
    }

    private static void box(PoseStack pose, VertexConsumer out, int light,
                            float x1, float y1, float z1, float x2, float y2, float z2) {
        Quads.quad(pose, out, light, new float[]{x2, y1, z2, x1, y1, z2, x1, y2, z2, x2, y2, z2}); // зад
        Quads.quad(pose, out, light, new float[]{x1, y1, z2, x1, y1, z1, x1, y2, z1, x1, y2, z2}); // бок
        Quads.quad(pose, out, light, new float[]{x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1}); // бок
        Quads.quad(pose, out, light, new float[]{x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2}); // верх
        Quads.quad(pose, out, light, new float[]{x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1}); // низ
    }
}
