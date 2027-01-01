package dev.atlant.polyfill.render;

import dev.atlant.polyfill.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
//? if >=1.21.9 {
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.entity.state.PigRenderState;
//?} else {
/*import net.minecraft.world.entity.animal.horse.Horse;
*///?}
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.2 {
import net.minecraft.world.item.equipment.Equippable;
//?} else {
/*import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
*///?}
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import org.jetbrains.annotations.Nullable;

public final class ServerUi {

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

    private ServerUi() {
    }

    public static boolean keepOverlay() {
        if (!ModConfig.get().enabled) {
            return false;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && Math.abs(player.getYRot() - ANGLE) < ANGLE_RANGE;
    }

    //? if >=1.21.9 {
    static int kind(EntityRenderState state) {
        if (state instanceof KindHolder holder) {
            return holder.polyfill$kind();
        }
        if (state instanceof HorseRenderState horse) {
            return horse.isInvisible && isCursor(horse.bodyArmorItem) ? DisplayKind.SCREEN : DisplayKind.NONE;
        }
        if (state instanceof PigRenderState pig) {
            return pig.isInvisible && isCursor(pig.saddle) ? DisplayKind.SCREEN : DisplayKind.NONE;
        }
        return state instanceof ItemFrameRenderState frame && frame.isInvisible && frame.mapId != null
                && matchesMap(Minecraft.getInstance().level.getMapData(frame.mapId)) ? DisplayKind.HUD : DisplayKind.NONE;
    }
    //?}

    static int kind(Entity entity, float partialTick) {
        if (entity instanceof Display display) {
            return DisplayKind.of(display, display.calculateInterpolationProgress(partialTick));
        }
        //? if <1.21.9 {
        /*if (entity instanceof Horse horse) {
            return horse.isInvisible() && isCursor(horse) ? DisplayKind.SCREEN : DisplayKind.NONE;
        }
        *///?}
        return entity instanceof ItemFrame frame && frame.isInvisible() && frame.getFramedMapId(frame.getItem()) != null
                && matchesMap(Minecraft.getInstance().level.getMapData(frame.getFramedMapId(frame.getItem())))
                ? DisplayKind.HUD : DisplayKind.NONE;
    }

    //? if >=1.21.2 {
    private static boolean isCursor(ItemStack stack) {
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
    /*private static boolean isCursor(Horse horse) {
        return isCursor(horse.getBodyArmorItem());
    }
    *///?} elif <1.21.2 {
    /*private static boolean isCursor(Horse horse) {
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

    private static boolean matchesMap(@Nullable MapItemSavedData map) {
        return map != null && (map.colors[0] == KEY_A || map.colors[0] == KEY_B);
    }
}
