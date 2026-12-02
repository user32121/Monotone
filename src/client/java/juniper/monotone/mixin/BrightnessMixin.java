package juniper.monotone.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import juniper.monotone.Monotone;
import juniper.monotone.command.VisibilitySetting;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;

@Mixin(LightmapRenderStateExtractor.class)
public class BrightnessMixin {
    @Inject(method = "extract", at = @At("TAIL"))
    private void forceNightVision(LightmapRenderState state, float partialTick, CallbackInfo ci) {
        if (Monotone.CONFIG.highlight.getOrDefault(VisibilitySetting.BRIGHT_VISION, false)) {
            state.nightVisionEffectIntensity = 1;
        }
    }
}
