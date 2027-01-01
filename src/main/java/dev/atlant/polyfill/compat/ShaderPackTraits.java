package dev.atlant.polyfill.compat;

import dev.atlant.polyfill.PolyfillMod;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class ShaderPackTraits {

    private static final String IRIS_CLASS = "net.irisshaders.iris.Iris";
    private static final float MIN_SCALE = 0.1f;

    private static boolean failed;
    private static Object pack;
    private static float worldScale = 1.0f;
    private static boolean breaksAtHorizon;

    private ShaderPackTraits() {
    }

    public static float worldScale() {
        refresh();
        return worldScale;
    }

    public static boolean breaksAtHorizon() {
        refresh();
        return breaksAtHorizon;
    }

    private static void refresh() {
        if (failed) {
            return;
        }
        try {
            Class<?> iris = IrisHolder.CLASS;
            Object current = ((Optional<?>) IrisHolder.CURRENT_PACK.invoke(null)).orElse(null);
            if (current == pack) {
                return;
            }
            pack = current;
            worldScale = 1.0f;
            breaksAtHorizon = false;
            if (current == null) {
                return;
            }
            String name = String.valueOf(iris.getMethod("getCurrentPackName").invoke(null));
            breaksAtHorizon = name.toLowerCase(Locale.ROOT).contains("fastpbr");
            worldScale = readScale(new Options(current));
            if (worldScale != 1.0f) {
                PolyfillMod.logger().info("Шейдерпак {} рисует мир в {}% экрана — учитываем.", name, Math.round(worldScale * 100.0f));
            }
        } catch (Throwable error) {
            failed = true;
            worldScale = 1.0f;
            breaksAtHorizon = false;
            PolyfillMod.logger().warn("Настройки шейдерпака прочитать не удалось — считаем, что он рисует во весь экран", error);
        }
    }

    private static float readScale(Options options) throws ReflectiveOperationException {
        float scale = 1.0f;
        if (options.hasNumber("ResolutionScale")) {
            scale = options.number("ResolutionScale");
        } else if (options.enabled("TAAU") && options.hasNumber("TAAU_RENDER_SCALE")) {
            scale = options.number("TAAU_RENDER_SCALE");
        } else if (options.enabled("TAA_UPSCALING") && options.hasNumber("SCALE_FACTOR")) {
            scale = options.number("SCALE_FACTOR");
        } else if (options.hasNumber("RENDER_SCALE_OPTION")) {
            scale = options.number("RENDER_SCALE_OPTION") * 0.01f;
        }
        return scale >= MIN_SCALE && scale < 1.0f ? scale : 1.0f;
    }

    private static final class IrisHolder {

        private static final Class<?> CLASS;
        private static final java.lang.reflect.Method CURRENT_PACK;

        static {
            try {
                CLASS = Class.forName(IRIS_CLASS);
                CURRENT_PACK = CLASS.getMethod("getCurrentPack");
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException(error);
            }
        }
    }

    private static final class Options {

        private final Object values;
        private final Class<?> type;
        private final Map<?, ?> flags;
        private final Map<?, ?> numbers;

        private Options(Object pack) throws ReflectiveOperationException {
            Object options = pack.getClass().getMethod("getShaderPackOptions").invoke(pack);
            var getter = options.getClass().getMethod("getOptionValues");
            values = getter.invoke(options);
            type = getter.getReturnType();
            Object set = options.getClass().getMethod("getOptionSet").invoke(options);
            flags = (Map<?, ?>) set.getClass().getMethod("getBooleanOptions").invoke(set);
            numbers = (Map<?, ?>) set.getClass().getMethod("getStringOptions").invoke(set);
        }

        private boolean enabled(String name) throws ReflectiveOperationException {
            return flags.containsKey(name)
                    && (boolean) type.getMethod("getBooleanValueOrDefault", String.class).invoke(values, name);
        }

        private boolean hasNumber(String name) {
            return numbers.containsKey(name);
        }

        private float number(String name) throws ReflectiveOperationException {
            try {
                return Float.parseFloat(String.valueOf(
                        type.getMethod("getStringValueOrDefault", String.class).invoke(values, name)));
            } catch (NumberFormatException notNumber) {
                return 1.0f;
            }
        }
    }
}
