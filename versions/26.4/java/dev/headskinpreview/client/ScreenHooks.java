package dev.headskinpreview.client;

import dev.headskinpreview.client.mixin.HoveredSlotAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

import java.util.function.BiConsumer;

/** Minecraft 26.4 variant: every slot is a widget and the hovered one is asked for. */
final class ScreenHooks {
    /** 26.4 wraps item tooltips at this width. */
    static final int MAX_TOOLTIP_TEXT_WIDTH = 170;

    private ScreenHooks() {
    }

    /** Runs after the inventory is drawn and before the held item and tooltip. */
    static void afterForeground(AbstractContainerScreen<?> screen, BiConsumer<GuiGraphicsExtractor, Slot> draw) {
        ScreenEvents.afterForeground(screen).register((current, graphics) -> {
            SlotWidget widget = ((HoveredSlotAccessor) screen).headskinpreview$getHoveredSlotWidget();
            draw.accept(graphics, widget == null ? null : widget.slot());
        });
    }
}
