package dev.atlant.polyfill;

import dev.atlant.polyfill.compat.FlashbackCompat;
import dev.atlant.polyfill.compat.IrisCompat;
import dev.atlant.polyfill.config.ModConfig;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PolyfillMod implements ClientModInitializer {

    public static final String MOD_ID = "polyfill";

    private static final Logger LOGGER = LoggerFactory.getLogger("PolyFill");

    public static Logger logger() {
        return LOGGER;
    }

    public static boolean active() {
        return ModConfig.get().enabled && IrisCompat.shaderPackInUse();
    }

    public static boolean watching() {
        return active() || FlashbackCompat.inReplay();
    }

    @Override
    public void onInitializeClient() {
        ModConfig.load();
        LOGGER.info(ModConfig.get().enabled ? "PolyFill загружен." : "PolyFill загружен, но выключен в настройках.");
    }
}
