package sectorvisual;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Плащ из файла config/sectorvisual-cape.png. Другие игроки видят свой файл, а не ваш. */
public class CustomCape {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("sectorvisual", "custom_cape");
    private static boolean ready = false;

    public static void reload() {
        ready = false;
        Path file = FabricLoader.getInstance().getConfigDir().resolve("sectorvisual-cape.png");
        if (!Files.exists(file)) return;
        try (InputStream in = Files.newInputStream(file)) {
            Minecraft.getInstance().getTextureManager().register(ID, new DynamicTexture(NativeImage.read(in)));
            ready = true;
        } catch (IOException | RuntimeException e) {
            System.err.println("[SectorVisual] Не удалось прочитать плащ: " + e);
        }
    }

    public static boolean ready() { return ready; }

    public static VertexConsumer buffer(MultiBufferSource source) {
        return source.getBuffer(RenderType.entityCutoutNoCull(ID));
    }
}
