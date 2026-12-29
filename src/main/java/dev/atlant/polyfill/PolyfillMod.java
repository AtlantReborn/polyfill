package dev.atlant.polyfill;

import dev.atlant.polyfill.settings.Settings;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PolyfillMod implements ClientModInitializer {

    public static final String MOD_ID = "polyfill";

    private static final Logger LOGGER = LoggerFactory.getLogger("PolyFill");

    public static Logger logger() {
        return LOGGER;
    }

    @Override
    public void onInitializeClient() {
        LOGGER.info(Settings.enabled() ? "PolyFill загружен." : "PolyFill загружен, но выключен в настройках.");
    }
}
