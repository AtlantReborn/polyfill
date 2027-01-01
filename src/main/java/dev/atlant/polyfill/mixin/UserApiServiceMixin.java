package dev.atlant.polyfill.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.yggdrasil.YggdrasilUserApiService;
import dev.atlant.polyfill.PolyfillMod;
import dev.atlant.polyfill.config.ModConfig;
//? if >=1.21.11 {
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Pseudo
@Mixin(value = YggdrasilUserApiService.class, remap = false, priority = 1500)
public abstract class UserApiServiceMixin {

    @Unique
    private static final long polyfill$PAUSE = 5000;

    @Unique
    private final Object polyfill$turn = new Object();
    @Unique
    private volatile Set<UUID> polyfill$loaded;
    @Unique
    private CompletableFuture<Void> polyfill$request;
    @Unique
    private long polyfill$nextRequest;

    @WrapOperation(method = "isBlockedPlayer", require = 0, at = @At(value = "INVOKE",
            target = "Lcom/mojang/authlib/yggdrasil/YggdrasilUserApiService;fetchBlockList()Ljava/util/Set;"))
    private Set<UUID> polyfill$fetch(YggdrasilUserApiService service, Operation<Set<UUID>> original) {
        return ModConfig.get().enabled ? polyfill$fetchInBackground(service, original) : original.call(service);
    }

    @WrapOperation(method = "refreshBlockList", require = 0, at = @At(value = "INVOKE",
            target = "Lcom/mojang/authlib/yggdrasil/YggdrasilUserApiService;forceFetchBlockList()Ljava/util/Set;"))
    private Set<UUID> polyfill$rememberRefreshed(YggdrasilUserApiService service, Operation<Set<UUID>> original) {
        return polyfill$remember(original.call(service));
    }

    @WrapMethod(method = "refreshBlockList", require = 0)
    private void polyfill$refreshInTurn(Operation<Void> original) {
        synchronized (polyfill$turn) {
            original.call();
        }
    }

    @Unique
    private synchronized Set<UUID> polyfill$fetchInBackground(YggdrasilUserApiService service,
                                                              Operation<Set<UUID>> original) {
        long now = System.currentTimeMillis();
        if (polyfill$loaded == null && (polyfill$request == null || polyfill$request.isDone())
                && now >= polyfill$nextRequest) {
            polyfill$nextRequest = now + polyfill$PAUSE;
            polyfill$request = CompletableFuture
                    .runAsync(() -> {
                        synchronized (polyfill$turn) {
                            polyfill$remember(original.call(service));
                        }
                    }, Util.ioPool())
                    .exceptionally(error -> {
                        PolyfillMod.logger().warn("Не удалось получить список блокировок", error);
                        return null;
                    });
        }
        return polyfill$loaded;
    }

    @Unique
    private Set<UUID> polyfill$remember(Set<UUID> list) {
        if (list != null) {
            polyfill$loaded = list;
        }
        return list;
    }
}
