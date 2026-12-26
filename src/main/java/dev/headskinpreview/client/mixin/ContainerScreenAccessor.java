package dev.headskinpreview.client.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Read-only access to where the inventory sits on screen. */
@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {
    @Accessor("leftPos")
    int headskinpreview$getLeftPos();

    @Accessor("topPos")
    int headskinpreview$getTopPos();

    @Accessor("imageWidth")
    int headskinpreview$getImageWidth();

    @Accessor("imageHeight")
    int headskinpreview$getImageHeight();
}
