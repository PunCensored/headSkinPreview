package dev.headskinpreview.client;

import dev.headskinpreview.client.mixin.HoveredSlotAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

import java.util.function.BiConsumer;

/** Minecraft 26.3 variant: the screen keeps the hovered slot in a field. */
final class ScreenHooks {
    /** 26.3 does not cap the width of item tooltips. */
    static final int MAX_TOOLTIP_TEXT_WIDTH = Integer.MAX_VALUE / 2;

    private ScreenHooks() {
    }

    /** Runs after the inventory is drawn and before the held item and tooltip. */
    static void afterForeground(AbstractContainerScreen<?> screen, BiConsumer<GuiGraphicsExtractor, Slot> draw) {
        ScreenEvents.afterForeground(screen).register((current, graphics, mouseX, mouseY, tickProgress) ->
                draw.accept(graphics, ((HoveredSlotAccessor) screen).headskinpreview$getHoveredSlot()));
    }
}
