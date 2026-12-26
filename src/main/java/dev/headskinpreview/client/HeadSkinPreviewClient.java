package dev.headskinpreview.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public final class HeadSkinPreviewClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PreviewOverlay overlay = new PreviewOverlay();

        // Fabric recreates per-screen events on every init, so register each time.
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof AbstractContainerScreen<?> container) {
                ScreenHooks.afterForeground(container,
                        (graphics, hovered) -> overlay.draw(client, container, graphics, hovered));
                ScreenEvents.remove(screen).register(removed -> overlay.reset());
            }
        });
    }
}
