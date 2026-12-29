package dev.atlant.polyfill.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.atlant.polyfill.render.ServerUiPass;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.fabric.render.FluidRendererImpl", remap = false)
public abstract class FluidRendererMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void polyfill$skipFluid(CallbackInfo ci, @Local(argsOnly = true) BlockState state,
                                    @Local(argsOnly = true, ordinal = 0) BlockPos pos) {
        if (ServerUiPass.skips(state, pos)) {
            ci.cancel();
        }
    }
}
