package dev.atlant.polyfill.compat;

import dev.atlant.polyfill.PolyfillMod;
import dev.atlant.polyfill.config.ModConfig;
import net.minecraft.client.resources.language.I18n;

import java.lang.reflect.Method;

public final class FlashbackPanel {

    private static final String[] GUI_CLASSES = {"imgui.moulberry90.ImGui", "imgui.moulberry92.ImGui", "imgui.ImGui"};

    private static boolean resolved;
    private static Method checkbox;

    private FlashbackPanel() {
    }

    public static void render() {
        ModConfig config = ModConfig.get();
        if (!config.enabled || !resolve()) {
            return;
        }
        try {
            if (clicked("polyfill.flashback.hud", config.flashbackHud)) {
                config.flashbackHud = !config.flashbackHud;
                ModConfig.save();
            }
            if (config.flashbackHud && clicked("polyfill.flashback.hud_any", config.flashbackHudAnyCamera)) {
                config.flashbackHudAnyCamera = !config.flashbackHudAnyCamera;
                ModConfig.save();
            }
        } catch (Throwable error) {
            checkbox = null;
            PolyfillMod.logger().warn("Галочки в панели Flashback недоступны, настройки остаются в Mod Menu", error);
        }
    }

    private static boolean clicked(String key, boolean value) throws ReflectiveOperationException {
        return (boolean) checkbox.invoke(null, I18n.get(key), value);
    }

    private static boolean resolve() {
        if (resolved) {
            return checkbox != null;
        }
        resolved = true;
        for (String name : GUI_CLASSES) {
            try {
                checkbox = Class.forName(name).getMethod("checkbox", String.class, boolean.class);
                return true;
            } catch (ReflectiveOperationException absent) {
                checkbox = null;
            }
        }
        PolyfillMod.logger().warn("Панель Flashback не распознана, настройки остаются в Mod Menu");
        return false;
    }
}
