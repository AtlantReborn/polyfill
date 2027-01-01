package dev.atlant.polyfill.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.atlant.polyfill.config.ModConfig;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.CompletableFuture;

@Mixin(value = PlayerSocialManager.class, priority = 1500)
public abstract class PlayerSocialManagerMixin {

    @WrapOperation(method = "isBlocked", require = 0, at = @At(value = "INVOKE", remap = false,
            target = "Ljava/util/concurrent/CompletableFuture;join()Ljava/lang/Object;"))
    private Object polyfill$skipWaiting(CompletableFuture<?> refresh, Operation<Object> original) {
        return ModConfig.get().enabled && !refresh.isDone() ? null : original.call(refresh);
    }
}
