package dev.headskinpreview;

import dev.headskinpreview.logic.PreviewLayout;
import dev.headskinpreview.logic.PreviewLayout.Box;
import dev.headskinpreview.logic.PreviewLayout.Surroundings;
import dev.headskinpreview.logic.TextureProperty;
import dev.headskinpreview.logic.TextureProperty.Kind;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

/** Run with {@code ./gradlew logicTest} (also part of {@code build}). */
public final class LogicTest {
    private static int checks;

    public static void main(String[] args) {
        textureData();
        placementAcrossScreens();
        sidesAndObstacles();
        System.out.println("LogicTest: " + checks + " checks passed");
    }

    private static void textureData() {
        expect(kind("{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/abc\"}}}"),
                Kind.CUSTOM_SKIN, "custom skin");
        expect(kind("{textures:{SKIN:{url:\"http://textures.minecraft.net/texture/abc\"}}}"),
                Kind.CUSTOM_SKIN, "old unquoted form");
        expect(kind("{\"timestamp\":1,\"textures\":{}}"), Kind.DEFAULT_SKIN, "account with default skin");
        expect(kind("{\"textures\":{\"CAPE\":{\"url\":\"x\"}}}"), Kind.DEFAULT_SKIN, "cape only");
        expect(kind("{\"textures\":{\"SKIN\":{}}}"), Kind.NONE, "skin without url");
        expect(kind("{\"textures\":{\"SKIN\":{\"url\":\"  \"}}}"), Kind.NONE, "blank url");
        expect(kind("{}"), Kind.NONE, "no textures object");
        expect(kind("[1,2]"), Kind.NONE, "not an object");
        expect(kind("{\"textures\":"), Kind.NONE, "truncated JSON");
        expect(TextureProperty.classify("%%% not base64 %%%"), Kind.NONE, "not Base64");
        expect(TextureProperty.classify(""), Kind.NONE, "empty");
        expect(TextureProperty.isDefaultSkinPath("textures/entity/player/wide/steve.png"), true, "bundled skin");
        expect(TextureProperty.isDefaultSkinPath("skins/0a1b2c"), false, "downloaded skin");
    }

    /** Every GUI size from the smallest the game allows to large, with common inventory shapes. */
    private static void placementAcrossScreens() {
        int[][] inventories = {{176, 166}, {176, 222}, {195, 136}, {276, 166}, {230, 219}, {176, 133}};
        for (int screenWidth = 320; screenWidth <= 1920; screenWidth += 1) {
            for (int screenHeight : new int[]{240, 270, 360, 540, 1080}) {
                for (int[] size : inventories) {
                    int left = (screenWidth - size[0]) / 2;
                    int top = (screenHeight - size[1]) / 2;
                    for (int tooltip : new int[]{0, left + size[0] + 60}) {
                        Surroundings s = new Surroundings(screenWidth, screenHeight, left, top,
                                size[0], size[1], 0, left, tooltip);
                        Optional<Box> placed = PreviewLayout.place(s);
                        if (placed.isEmpty()) {
                            // Only acceptable when neither side has room for the smallest preview.
                            require(left - 8 < PreviewLayout.MIN_WIDTH, "missing preview: " + s);
                            continue;
                        }
                        Box b = placed.get();
                        require(b.x() >= 0 && b.y() >= 0 && b.x() + b.width() <= screenWidth
                                && b.y() + b.height() <= screenHeight, "off screen: " + s + " " + b);
                        require(b.x() + b.width() <= left || b.x() >= left + size[0],
                                "covers the inventory: " + s + " " + b);
                        if (left - 8 >= PreviewLayout.PREFERRED_WIDTH) {
                            require(b.x() + b.width() <= left, "should be on the left: " + s + " " + b);
                        }
                    }
                }
            }
        }
    }

    private static void sidesAndObstacles() {
        // 1920x1080 at GUI scale 3, survival inventory.
        Box normal = place(new Surroundings(640, 360, 232, 97, 176, 166, 0, 232, 0));
        expect(normal, new Box(156, 112, 72, 136), "left of the inventory, vertically centred");

        Box busyRight = place(new Surroundings(640, 360, 232, 97, 176, 166, 122, 232, 477));
        expect(busyRight.x(), 156, "effect list and tooltip on the right do not matter on the left");

        // With the left side taken, it falls back to the right.
        Box tooltip = place(new Surroundings(640, 360, 232, 97, 176, 166, 0, 40, 477));
        expect(tooltip.x(), 481, "on the right, moves past the tooltip");

        Box noRoomPastTooltip = place(new Surroundings(427, 240, 125, 37, 176, 166, 0, 20, 370));
        expect(noRoomPastTooltip.x(), 305, "stays put when it cannot clear the tooltip");

        Box recipeBook = place(new Surroundings(640, 360, 309, 97, 176, 166, 124, 130, 0));
        require(recipeBook.x() + recipeBook.width() <= 130, "goes left of the recipe book: " + recipeBook);

        Box smallest = place(new Surroundings(320, 240, 72, 37, 176, 166, 0, 72, 0));
        expect(smallest.width(), 64, "shrinks on the smallest screen");
        require(smallest.x() + smallest.width() <= 72, "prefers the left on a tie: " + smallest);

        expect(PreviewLayout.place(new Surroundings(320, 240, 22, 37, 276, 166, 0, 22, 0)),
                Optional.empty(), "nothing when there is no room at all");

        expect(PreviewLayout.effectsWidth(640, 408, 80), 135, "wide effect list");
        expect(PreviewLayout.effectsWidth(427, 301, 80), 119, "effect list clipped to the screen");
        expect(PreviewLayout.effectsWidth(360, 268, 80), 34, "icon-only effect list");
        expect(PreviewLayout.effectsWidth(320, 300, 80), 0, "no room for effects");
    }

    private static Box place(Surroundings s) {
        return PreviewLayout.place(s).orElseThrow(() -> new AssertionError("no preview for " + s));
    }

    private static Kind kind(String json) {
        return TextureProperty.classify(Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8)));
    }

    private static void expect(Object actual, Object expected, String what) {
        require(expected.equals(actual), what + ": expected " + expected + " but got " + actual);
    }

    private static void require(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
