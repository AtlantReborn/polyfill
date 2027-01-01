package dev.atlant.polyfill.mixin;

import dev.atlant.polyfill.PolyfillMod;
import dev.atlant.polyfill.compat.ShaderPackTraits;
import dev.atlant.polyfill.render.MenuWater;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Unique
    private static final float POLYFILL$MIN_PITCH = 0.02f;

    @Shadow
    @Final
    private BlockPos.MutableBlockPos blockPosition;

    @Inject(method = "getFluidInCamera", at = @At("HEAD"), cancellable = true)
    private void polyfill$ignoreMenuWater(CallbackInfoReturnable<FogType> cir) {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null && MenuWater.hides(client.level.getBlockState(this.blockPosition), this.blockPosition)) {
            cir.setReturnValue(FogType.NONE);
        }
    }

    @ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float polyfill$avoidExactHorizon(float pitch) {
        return Math.abs(pitch) < POLYFILL$MIN_PITCH && PolyfillMod.active() && ShaderPackTraits.breaksAtHorizon()
                ? Math.copySign(POLYFILL$MIN_PITCH, pitch) : pitch;
    }
}
