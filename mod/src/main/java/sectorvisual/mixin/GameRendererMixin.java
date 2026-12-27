package sectorvisual.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sectorvisual.Config;
import sectorvisual.Features;
import sectorvisual.SectorVisual;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void sectorvisual$zoom(Camera camera, float partial, boolean useSetting, CallbackInfoReturnable<Float> cir) {
        if (useSetting && Config.on("zoom") && SectorVisual.zoomKey.isDown()) {
            cir.setReturnValue(cir.getReturnValueF() / Float.parseFloat(Config.get(Features.ZOOM)));
        }
    }
}
