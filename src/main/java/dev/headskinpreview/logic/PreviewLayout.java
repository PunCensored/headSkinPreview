package dev.headskinpreview.logic;

import java.util.Optional;

/** Decides where the preview goes. All values are scaled GUI pixels. */
public final class PreviewLayout {
    public static final int PREFERRED_WIDTH = 72;
    public static final int PREFERRED_HEIGHT = 136;
    /** Below this width the model is too small to be useful, so nothing is drawn. */
    public static final int MIN_WIDTH = 32;
    public static final int GAP = 4;
    public static final int MARGIN = 4;

    public record Box(int x, int y, int width, int height) {
    }

    /**
     * @param rightExtra   pixels already used right of the inventory (status effect list)
     * @param leftBoundary left edge of whatever occupies the left side (inventory or recipe book)
     * @param tooltipRight right edge of the hovered item's tooltip, or 0 if there is none
     */
    public record Surroundings(int screenWidth, int screenHeight,
                               int guiLeft, int guiTop, int guiWidth, int guiHeight,
                               int rightExtra, int leftBoundary, int tooltipRight) {
    }

    private PreviewLayout() {
    }

    public static Optional<Box> place(Surroundings s) {
        int fullHeight = Math.min(PREFERRED_HEIGHT, s.screenHeight() - 2 * MARGIN);
        int fullWidth = widthFor(fullHeight);
        int rightStart = s.guiLeft() + s.guiWidth() + s.rightExtra() + GAP;
        int rightSpace = s.screenWidth() - MARGIN - rightStart;
        int leftEnd = s.leftBoundary() - GAP;
        int leftSpace = leftEnd - MARGIN;

        // Right if it fits, else left if it fits, else whichever side is larger.
        boolean onRight = rightSpace >= fullWidth || (leftSpace < fullWidth && rightSpace >= leftSpace);
        int width = Math.min(fullWidth, onRight ? rightSpace : leftSpace);
        if (width < MIN_WIDTH) {
            return Optional.empty();
        }
        int height = Math.min(fullHeight, heightFor(width));

        int centred = s.guiTop() + (s.guiHeight() - height) / 2;
        int y = Math.max(MARGIN, Math.min(centred, s.screenHeight() - MARGIN - height));

        int x;
        if (onRight) {
            x = rightStart;
            // Step clear of the item tooltip when the screen has room for both.
            int pastTooltip = s.tooltipRight() + GAP;
            if (pastTooltip > x && pastTooltip + width <= s.screenWidth() - MARGIN) {
                x = pastTooltip;
            }
        } else {
            x = leftEnd - width;
        }
        return Optional.of(new Box(x, y, width, height));
    }

    /** Width the vanilla status effect list takes to the right of the inventory. */
    public static int effectsWidth(int screenWidth, int guiRight, int widestEffectName) {
        int available = screenWidth - (guiRight + 2);
        if (available < 32) {
            return 0;
        }
        if (available < 120) {
            return 2 + 32; // icon-only layout
        }
        // Icon, padding and level numeral around the name; rounded up on purpose.
        return 2 + Math.min(available - 7, Math.max(120, widestEffectName + 53));
    }

    /** Left edge of an open recipe book (including its tabs) when it sits beside the inventory. */
    public static int recipeBookLeft(int screenWidth) {
        return (screenWidth - 147) / 2 - 86 - 35;
    }

    /**
     * Furthest right the tooltip can reach while the mouse is anywhere over a slot.
     * Based on the slot, not the mouse, so the preview does not jitter.
     */
    public static int tooltipRight(int slotLeft, int textWidth, int maxTextWidth) {
        return slotLeft + 17 + 12 + Math.min(textWidth, maxTextWidth) + 4;
    }

    private static int widthFor(int height) {
        return Math.round(height * (float) PREFERRED_WIDTH / PREFERRED_HEIGHT);
    }

    private static int heightFor(int width) {
        return Math.round(width * (float) PREFERRED_HEIGHT / PREFERRED_WIDTH);
    }
}
