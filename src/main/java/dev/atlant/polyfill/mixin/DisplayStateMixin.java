//? if >=1.21.9 {
package dev.atlant.polyfill.mixin;

import dev.atlant.polyfill.render.DisplayKind;
import dev.atlant.polyfill.render.KindHolder;
import net.minecraft.client.renderer.entity.state.DisplayEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(DisplayEntityRenderState.class)
public abstract class DisplayStateMixin implements KindHolder {

    @Unique
    private int polyfill$kind = DisplayKind.NONE;

    @Override
    public int polyfill$kind() {
        return this.polyfill$kind;
    }

    @Override
    public void polyfill$kind(int kind) {
        this.polyfill$kind = kind;
    }
}
//?}
