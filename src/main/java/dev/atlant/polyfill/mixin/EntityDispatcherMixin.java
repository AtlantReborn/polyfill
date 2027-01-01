package dev.atlant.polyfill.mixin;

import dev.atlant.polyfill.render.MenuWater;
import dev.atlant.polyfill.render.ServerUiPass;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
//? if >=1.21.9 {
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//?}
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//? if >=1.21.9
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityDispatcherMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void polyfill$hideMenuMask(Entity entity, Frustum frustum, double x, double y, double z,
                                       CallbackInfoReturnable<Boolean> cir) {
        if (MenuWater.hides(entity)) {
            cir.setReturnValue(false);
        }
    }

    //? if >=1.21.9 {
    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private void polyfill$skipShadow(CallbackInfo ci, @Local(argsOnly = true) EntityRenderState state) {
        if (ServerUiPass.skipsShadow(state)) {
            ci.cancel();
        }
    }
    //?}
}
