package dev.atlant.polyfill.mixin;

import dev.atlant.polyfill.compat.FlashbackPanel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.moulberry.flashback.editor.ui.windows.VisualsWindow", remap = false)
public abstract class FlashbackPanelMixin {

    @Inject(method = "render", require = 0, at = @At(value = "INVOKE", ordinal = 1,
            target = "Lcom/moulberry/flashback/editor/ui/ImGuiHelper;separatorWithText(Ljava/lang/String;)V"))
    private static void polyfill$addToggles(CallbackInfo ci) {
        FlashbackPanel.render();
    }
}
