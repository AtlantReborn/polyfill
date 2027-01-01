package dev.atlant.polyfill.mixin;

import dev.atlant.polyfill.render.SceneDepth;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LevelRenderer.class, priority = 1700)
public abstract class LevelRendererEndMixin {

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void polyfill$expandDepth(CallbackInfo ci) {
        SceneDepth.expand();
    }
}
