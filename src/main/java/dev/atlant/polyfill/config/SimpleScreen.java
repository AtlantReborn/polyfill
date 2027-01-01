package dev.atlant.polyfill.config;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

final class SimpleScreen extends Screen {

    private static final int BUTTON_WIDTH = 200;
    private static final int TEXT_WIDTH = 300;
    private static final int GAP = 12;

    private final Screen parent;

    SimpleScreen(Screen parent) {
        super(Component.translatable("polyfill.settings.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
        layout.addTitleHeader(title, font);

        LinearLayout contents = layout.addToContents(LinearLayout.vertical().spacing(GAP));
        contents.defaultCellSetting().alignHorizontallyCenter();
        contents.addChild(CycleButton.onOffBuilder(ModConfig.get().enabled)
                .create(0, 0, BUTTON_WIDTH, Button.DEFAULT_HEIGHT, Component.literal("PolyFill"),
                        (button, value) -> {
                            ModConfig.get().enabled = value;
                            ModConfig.save();
                        }));
        contents.addChild(new MultiLineTextWidget(Component.translatable("polyfill.settings.hint"), font)
                .setMaxWidth(Math.min(TEXT_WIDTH, width - 2 * GAP))
                .setCentered(true));

        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .width(BUTTON_WIDTH)
                .build());
        layout.visitWidgets(this::addRenderableWidget);
        layout.arrangeElements();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
