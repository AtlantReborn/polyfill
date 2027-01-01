//? if >=1.21.9 {
package dev.atlant.polyfill.mixin;

import dev.atlant.polyfill.PolyfillMod;
import dev.atlant.polyfill.render.DisplayKind;
import dev.atlant.polyfill.render.KindHolder;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.client.renderer.entity.state.DisplayEntityRenderState;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisplayRenderer.class)
public abstract class DisplayRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Display;Lnet/minecraft/client/renderer/entity/state/DisplayEntityRenderState;F)V",
            at = @At("TAIL"))
    private void polyfill$rememberKind(Display display, DisplayEntityRenderState state, float partialTick,
                                       CallbackInfo ci) {
        ((KindHolder) state).polyfill$kind(PolyfillMod.watching()
                ? DisplayKind.of(display, state.interpolationProgress) : DisplayKind.NONE);
    }
}
//?}
