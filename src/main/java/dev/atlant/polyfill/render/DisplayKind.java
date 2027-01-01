package dev.atlant.polyfill.render;

import com.mojang.math.Transformation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Brightness;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import org.joml.Vector3f;

public final class DisplayKind {

    public static final int NONE = 0;
    public static final int SCREEN = 1;
    public static final int WORLD = 2;
    public static final int HUD = 3;

    private static final float LOW_Y = -4500.0f;
    private static final float HIGH_Y = 512.0f;
    private static final float FAR_X = 50000.0f;

    private static final int LEVEL_A = brightness(2, 1);
    private static final int LEVEL_B = brightness(15, 1);
    private static final int LEVEL_C = brightness(15, 15);
    private static final int ALPHA_A = 254;
    private static final int ALPHA_B = 230;

    private static final int MODEL_FIRST = 32030;
    private static final int MODEL_LAST = 32032;
    private static final String MODEL_NAME = "aw_fx/tracer";

    private DisplayKind() {
    }

    public static boolean onScreen(int kind) {
        return kind == SCREEN || kind == HUD;
    }

    public static int of(Display display, float progress) {
        Display.RenderState state = display.renderState();
        if (state == null) {
            return NONE;
        }
        Transformation transformation = state.transformation().get(progress);
        Vector3f offset = new Vector3f(transformation.getTranslation());
        boolean facing = state.billboardConstraints() == Display.BillboardConstraints.CENTER;
        if (display instanceof Display.TextDisplay text) {
            return ofText(text.textRenderState(), state.brightnessOverride(), offset, facing, progress);
        }
        if (display instanceof Display.ItemDisplay item) {
            Display.ItemDisplay.ItemRenderState itemState = item.itemRenderState();
            return ofItem(itemState == null ? ItemStack.EMPTY : itemState.itemStack(), offset, facing);
        }
        return NONE;
    }

    private static int ofText(Display.TextDisplay.TextRenderState text, int brightness, Vector3f offset, boolean facing,
                              float progress) {
        if (brightness == LEVEL_A || brightness == LEVEL_B) {
            return SCREEN;
        }
        if (offset.y < LOW_Y) {
            return HUD;
        }
        if (text == null || !facing || brightness != LEVEL_C) {
            return NONE;
        }
        int alpha = text.textOpacity().get(progress) & 0xFF;
        return alpha == ALPHA_A || alpha == ALPHA_B || text.backgroundColor().get(progress) >>> 24 == ALPHA_A
                ? SCREEN : NONE;
    }

    private static int ofItem(ItemStack stack, Vector3f offset, boolean facing) {
        if (offset.x > FAR_X) {
            return SCREEN;
        }
        if (!facing && stack.is(Items.PLAYER_HEAD)) {
            return offset.y < -HIGH_Y || offset.z > HIGH_Y ? WORLD : NONE;
        }
        if (offset.y < LOW_Y) {
            return HUD;
        }
        return offset.y > HIGH_Y || needsPackShader(stack) ? WORLD : NONE;
    }

    private static boolean needsPackShader(ItemStack stack) {
        if (stack.is(Items.LEATHER_BOOTS)) {
            int model = modelNumber(stack.get(DataComponents.CUSTOM_MODEL_DATA));
            return model >= MODEL_FIRST && model <= MODEL_LAST;
        }
        //? if >=1.21.2 {
        if (stack.is(Items.FEATHER)) {
            var model = stack.get(DataComponents.ITEM_MODEL);
            return model != null && model.getPath().equals(MODEL_NAME);
        }
        //?}
        return false;
    }

    private static int modelNumber(CustomModelData data) {
        if (data == null) {
            return 0;
        }
        //? if >=1.21.4 {
        return data.floats().isEmpty() ? 0 : data.floats().get(0).intValue();
        //?} else {
        /*return data.value();
        *///?}
    }

    private static int brightness(int block, int sky) {
        return new Brightness(block, sky).pack();
    }
}
