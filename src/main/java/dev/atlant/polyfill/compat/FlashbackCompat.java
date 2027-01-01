package dev.atlant.polyfill.compat;

import dev.atlant.polyfill.PolyfillMod;
import dev.atlant.polyfill.config.ModConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

public final class FlashbackCompat {

    private static final String MOD_CLASS = "com.moulberry.flashback.Flashback";
    private static final String SERVER_CLASS = "com.moulberry.flashback.playback.ReplayServer";

    private static boolean resolved;
    private static Method inReplay;
    private static Method replayServer;
    private static Method recordedPlayerId;

    private FlashbackCompat() {
    }

    public static boolean hidesServerUi() {
        if (!inReplay()) {
            return false;
        }
        try {
            return !(ModConfig.get().flashbackHud && viewedByRecordedPlayer());
        } catch (Throwable error) {
            return giveUp(error);
        }
    }

    @Nullable
    public static Entity hudOwner() {
        if (!ModConfig.get().flashbackHud || !inReplay()) {
            return null;
        }
        try {
            Object server = replayServer.invoke(null);
            if (server == null || Minecraft.getInstance().level == null
                    || !ModConfig.get().flashbackHudAnyCamera && !viewedByRecordedPlayer()) {
                return null;
            }
            return Minecraft.getInstance().level.getEntity((int) recordedPlayerId.invoke(server));
        } catch (Throwable error) {
            giveUp(error);
            return null;
        }
    }

    public static boolean inReplay() {
        if (!ModConfig.get().enabled || !resolve()) {
            return false;
        }
        try {
            return (boolean) inReplay.invoke(null);
        } catch (Throwable error) {
            return giveUp(error);
        }
    }

    private static boolean giveUp(Throwable error) {
        PolyfillMod.logger().warn("Flashback API отвалилось, интерфейс в реплеях не трогаем", error);
        inReplay = null;
        return false;
    }

    private static boolean viewedByRecordedPlayer() throws ReflectiveOperationException {
        Entity camera = Minecraft.getInstance().getCameraEntity();
        Object server = replayServer.invoke(null);
        return camera != null && server != null && camera.getId() == (int) recordedPlayerId.invoke(server);
    }

    private static synchronized boolean resolve() {
        if (resolved) {
            return inReplay != null;
        }
        resolved = true;
        if (!FabricLoader.getInstance().isModLoaded("flashback")) {
            return false;
        }
        try {
            Class<?> modClass = Class.forName(MOD_CLASS);
            replayServer = modClass.getMethod("getReplayServer");
            recordedPlayerId = Class.forName(SERVER_CLASS).getMethod("getLocalPlayerId");
            inReplay = modClass.getMethod("isInReplay");
            PolyfillMod.logger().info("Flashback найден, поддержка реплеев включена.");
            return true;
        } catch (Throwable error) {
            PolyfillMod.logger().warn("Flashback есть, но его API недоступно — интерфейс в реплеях не трогаем", error);
            return false;
        }
    }
}
