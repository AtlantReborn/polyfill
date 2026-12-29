package dev.atlant.polyfill.render;

import com.mojang.math.Transformation;
import dev.atlant.polyfill.settings.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
//? if >=1.21.9 {
import net.minecraft.client.renderer.entity.state.DisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.renderer.entity.state.ItemDisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.entity.state.PigRenderState;
import net.minecraft.client.renderer.entity.state.TextDisplayEntityRenderState;
//?} else {
/*import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.decoration.ItemFrame;
*///?}
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
//? if >=1.21.2 {
import net.minecraft.world.item.equipment.Equippable;
//?} else {
/*import net.minecraft.world.item.component.DyedItemColor;
*///?}
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import org.jetbrains.annotations.Nullable;

public final class ServerUi {

    private static final float LOW_Y = -4500.0f;
    private static final float HIGH_Y = 512.0f;

    private static final int LEVEL_A = brightness(2, 1);
    private static final int LEVEL_B = brightness(15, 1);

    private static final byte KEY_A = (byte) (61 << 2 | 2);
    private static final byte KEY_B = (byte) (61 << 2);

    private static final float ANGLE = 36000.0f;
    private static final float ANGLE_RANGE = 4000.0f;

    //? if >=1.21.2 {
    private static final String GEAR = "cursor_mark";
    //?} else {
    /*private static final int TINT = 183;
    private static final float SMALL = 0.5f;
    *///?}

    private static final int MODEL_A = 14349;
    private static final int MODEL_B = 14350;

    private ServerUi() {
    }

    public static boolean keepOverlay() {
        LocalPlayer player = Minecraft.getInstance().player;
        return Settings.enabled() && player != null && Math.abs(player.getYRot() - ANGLE) < ANGLE_RANGE;
    }

    //? if >=1.21.9 {
    static boolean matches(EntityRenderState state) {
        if (state instanceof DisplayEntityRenderState display) {
            return display.renderState != null && matches(display.renderState, display.interpolationProgress,
                    display instanceof TextDisplayEntityRenderState, display instanceof ItemDisplayEntityRenderState);
        }
        if (state instanceof HorseRenderState horse) {
            return horse.isInvisible && matchesGear(horse.bodyArmorItem);
        }
        if (state instanceof PigRenderState pig) {
            return pig.isInvisible && matchesGear(pig.saddle);
        }
        return state instanceof ItemFrameRenderState frame && frame.isInvisible && frame.mapId != null
                && matchesMap(Minecraft.getInstance().level.getMapData(frame.mapId));
    }
    //?} else {
    /*static boolean matches(Entity entity, float partialTick) {
        if (entity instanceof Display display) {
            return display.renderState() != null
                    && matches(display.renderState(), display.calculateInterpolationProgress(partialTick),
                    display instanceof Display.TextDisplay, display instanceof Display.ItemDisplay);
        }
        if (entity instanceof Horse horse) {
            return horse.isInvisible() && matches(horse);
        }
        return entity instanceof ItemFrame frame && frame.isInvisible() && frame.getFramedMapId(frame.getItem()) != null
                && matchesMap(Minecraft.getInstance().level.getMapData(frame.getFramedMapId(frame.getItem())));
    }
    *///?}

    //? if >=1.21.2 {
    private static boolean matchesGear(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable
                //? if >=1.21.11 {
                .assetId().map(key -> key.identifier())
                //?} elif >=1.21.4 {
                /*.assetId().map(key -> key.location())
                *///?} else {
                /*.model()
                *///?}
                .filter(id -> id.getPath().endsWith(GEAR)).isPresent();
    }
    //?}

    //? if >=1.21.2 && <1.21.9 {
    /*private static boolean matches(Horse horse) {
        return matchesGear(horse.getBodyArmorItem());
    }
    *///?} elif <1.21.2 {
    /*private static boolean matches(Horse horse) {
        ItemStack stack = horse.getBodyArmorItem();
        DyedItemColor color = stack.get(DataComponents.DYED_COLOR);
        if (horse.getScale() > SMALL || !stack.is(Items.LEATHER_HORSE_ARMOR)
                || color == null || (color.rgb() & 0xFF) != TINT) {
            return false;
        }
        int level = color.rgb() >> 8 & 0xFF;
        return level == 0 || level == 192 || level == 255;
    }
    *///?}

    private static boolean matches(Display.RenderState state, float progress, boolean text, boolean item) {
        if (!text && !item) {
            return false;
        }
        Transformation transformation = state.transformation().get(progress);
        float y = transformation.getTranslation().y();
        if (y < LOW_Y) {
            return true;
        }
        return text
                ? state.brightnessOverride() == LEVEL_A
                        || state.brightnessOverride() == LEVEL_B
                : y > HIGH_Y;
    }

    static boolean hides(Entity entity) {
        if (!(entity instanceof Display.ItemDisplay display) || display.itemRenderState() == null) {
            return false;
        }
        ItemStack stack = display.itemRenderState().itemStack();
        CustomModelData data = stack.is(Items.PAPER) ? stack.get(DataComponents.CUSTOM_MODEL_DATA) : null;
        if (data == null) {
            return false;
        }
        //? if >=1.21.4 {
        Float model = data.getFloat(0);
        //?} else
        //Integer model = data.value();
        return model != null && (model == MODEL_A || model == MODEL_B);
    }

    static boolean hides(BlockState state) {
        return state.is(Blocks.LIGHT) && state.getValue(LightBlock.LEVEL) == 0 && state.getValue(LightBlock.WATERLOGGED);
    }

    private static boolean matchesMap(@Nullable MapItemSavedData map) {
        return map != null && (map.colors[0] == KEY_A || map.colors[0] == KEY_B);
    }

    private static int brightness(int block, int sky) {
        return block << 4 | sky << 20;
    }
}
