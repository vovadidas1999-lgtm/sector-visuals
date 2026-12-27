package sectorvisual;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class Quads {
    public static VertexConsumer buffer(MultiBufferSource source, String texture) {
        return source.getBuffer(RenderType.entityCutoutNoCull(
                ResourceLocation.fromNamespaceAndPath("sectorvisual", "textures/" + texture + ".png")));
    }

    /** Четыре угла по порядку: левый верхний, правый верхний, правый нижний, левый нижний. */
    public static void quad(PoseStack stack, VertexConsumer out, int light, float[] p) {
        PoseStack.Pose pose = stack.last();
        float[][] uv = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
        for (int i = 0; i < 4; i++) {
            out.addVertex(pose, p[i * 3], p[i * 3 + 1], p[i * 3 + 2])
                    .setColor(-1)
                    .setUv(uv[i][0], uv[i][1])
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(pose, 0, 1, 0);
        }
    }
}
