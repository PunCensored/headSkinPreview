package dev.headskinpreview.client;

import dev.headskinpreview.client.mixin.ContainerScreenAccessor;
import dev.headskinpreview.logic.PreviewLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.Optional;

/** Draws the preview for one frame, only when the hovered slot holds a head with a skin. */
final class PreviewOverlay {
    private final HeadSkinResolver resolver = new HeadSkinResolver();
    private final PlayerModelPainter painter = new PlayerModelPainter();

    void draw(Minecraft client, AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics, Slot hovered) {
        // Cheap checks first: this runs every frame a container screen is open.
        if (hovered == null) {
            return;
        }
        ItemStack stack = hovered.getItem();
        if (stack.getItem() != Items.PLAYER_HEAD) {
            return;
        }
        ResolvableProfile profile = stack.get(DataComponents.PROFILE);
        if (profile == null) {
            return;
        }
        Optional<HeadSkinResolver.HeadSkin> skin = resolver.resolve(client, profile);
        if (skin.isEmpty()) {
            return;
        }
        PreviewLayout.place(surroundings(client, screen, hovered, stack))
                .ifPresent(box -> painter.paint(client, graphics, skin.get(), box));
    }

    void reset() {
        resolver.clear();
        painter.clear();
    }

    private static PreviewLayout.Surroundings surroundings(Minecraft client, AbstractContainerScreen<?> screen,
                                                           Slot slot, ItemStack stack) {
        ContainerScreenAccessor geometry = (ContainerScreenAccessor) screen;
        int left = geometry.headskinpreview$getLeftPos();
        int top = geometry.headskinpreview$getTopPos();
        int width = geometry.headskinpreview$getImageWidth();
        int height = geometry.headskinpreview$getImageHeight();

        return new PreviewLayout.Surroundings(
                screen.width, screen.height, left, top, width, height,
                effectsWidth(client, screen, left + width),
                leftBoundary(screen, left, width),
                tooltipRight(client, screen, stack, left + slot.x));
    }

    private static int effectsWidth(Minecraft client, Screen screen, int guiRight) {
        boolean listsEffects = screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen;
        if (!listsEffects || client.player == null || client.player.getActiveEffects().isEmpty()) {
            return 0;
        }
        int widest = 0;
        for (MobEffectInstance effect : client.player.getActiveEffects()) {
            widest = Math.max(widest, client.font.width(effect.getEffect().value().getDisplayName()));
        }
        return PreviewLayout.effectsWidth(screen.width, guiRight, widest);
    }

    private static int leftBoundary(Screen screen, int guiLeft, int guiWidth) {
        // An open recipe book pushes the inventory right of centre and takes the space on its left.
        if (screen instanceof AbstractRecipeBookScreen<?> && guiLeft > (screen.width - guiWidth) / 2) {
            return Math.min(guiLeft, PreviewLayout.recipeBookLeft(screen.width));
        }
        return guiLeft;
    }

    private static int tooltipRight(Minecraft client, AbstractContainerScreen<?> screen, ItemStack stack, int slotLeft) {
        // The game hides item tooltips while an item is held on the cursor.
        if (!screen.getMenu().getCarried().isEmpty()) {
            return 0;
        }
        int textWidth = 0;
        for (Component line : Screen.getTooltipFromItem(client, stack)) {
            textWidth = Math.max(textWidth, client.font.width(line));
        }
        return PreviewLayout.tooltipRight(slotLeft, textWidth, ScreenHooks.MAX_TOOLTIP_TEXT_WIDTH);
    }
}
