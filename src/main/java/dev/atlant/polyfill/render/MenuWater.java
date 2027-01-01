package dev.atlant.polyfill.render;

import dev.atlant.polyfill.PolyfillMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class MenuWater {

    private static final String MASK_NAME = "aw_fx/water_mask";

    private static final int MODEL_A = 14349;
    private static final int MODEL_B = 14350;

    private static final Set<BlockPos> BLOCKS = ConcurrentHashMap.newKeySet();
    private static volatile boolean fluidsSeen;

    private MenuWater() {
    }

    public static boolean hides(Entity entity) {
        return fluidsSeen && entity instanceof Display.ItemDisplay display && (isMask(display) || isNumberedMask(display))
                && PolyfillMod.active();
    }

    public static boolean hides(BlockState state, BlockPos pos) {
        return matches(state) && BLOCKS.contains(pos) && PolyfillMod.active();
    }

    public static boolean hidesFluid(BlockState state, BlockPos pos) {
        if (!fluidsSeen) {
            fluidsSeen = true;
        }
        return hides(state, pos);
    }

    public static void remember(BlockState state, BlockPos pos) {
        if (matches(state)) {
            BLOCKS.add(pos.immutable());
        }
    }

    private static boolean matches(BlockState state) {
        return state.is(Blocks.LIGHT) && state.getValue(LightBlock.LEVEL) == 0 && state.getValue(LightBlock.WATERLOGGED);
    }

    private static boolean isNumberedMask(Display.ItemDisplay display) {
        Display.ItemDisplay.ItemRenderState state = display.itemRenderState();
        ItemStack stack = state == null ? ItemStack.EMPTY : state.itemStack();
        CustomModelData data = stack.is(Items.PAPER) ? stack.get(DataComponents.CUSTOM_MODEL_DATA) : null;
        if (data == null) {
            return false;
        }
        //? if >=1.21.4 {
        Float model = data.getFloat(0);
        //?} else {
        /*Integer model = data.value();
        *///?}
        return model != null && (model == MODEL_A || model == MODEL_B);
    }

    private static boolean isMask(Display.ItemDisplay display) {
        //? if >=1.21.2 {
        Display.ItemDisplay.ItemRenderState state = display.itemRenderState();
        if (state == null || !state.itemStack().is(Items.FEATHER)) {
            return false;
        }
        var model = state.itemStack().get(DataComponents.ITEM_MODEL);
        return model != null && model.getPath().equals(MASK_NAME);
        //?} else {
        /*return isMaskShaped(display);
        *///?}
    }

    //? if <1.21.2 {
    /*private static final float SIZE_ERROR = 0.002f;

    private static boolean isMaskShaped(Display.ItemDisplay display) {
        Display.ItemDisplay.ItemRenderState item = display.itemRenderState();
        Display.RenderState state = display.renderState();
        if (item == null || state == null || !item.itemStack().is(Items.FEATHER)) {
            return false;
        }
        var transformation = state.transformation().get(1.0f);
        var size = transformation.getScale();
        var offset = transformation.getTranslation();
        var bounds = display.getBoundingBoxForCulling();
        return size.y > 1.0f && size.x > 1.0f && size.z > 1.0f
                && Math.abs(offset.x) < SIZE_ERROR && Math.abs(offset.z) < SIZE_ERROR
                && Math.abs(offset.y - size.y * 0.5f) < SIZE_ERROR
                && Math.abs(bounds.getYsize() - size.y) < SIZE_ERROR
                && Math.abs(bounds.getXsize() - Math.max(size.x, size.z)) < SIZE_ERROR;
    }
    *///?}
}
