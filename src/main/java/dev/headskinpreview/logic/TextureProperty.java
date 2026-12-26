package dev.headskinpreview.logic;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Reads the Base64 "textures" profile property that player heads carry.
 *
 * <p>The game itself downloads and decodes the image. This class only answers
 * "does this head actually name a skin?", because the game silently substitutes
 * a default skin for missing or broken data and the preview must not.</p>
 */
public final class TextureProperty {
    public enum Kind {
        /** Not valid texture data: show nothing. */
        NONE,
        /** Valid data with no custom skin: an account that uses a default skin. */
        DEFAULT_SKIN,
        /** Valid data that names a skin URL. */
        CUSTOM_SKIN
    }

    private TextureProperty() {
    }

    public static Kind classify(String base64) {
        try {
            String json = new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8);
            // Gson parses leniently here, so old-style unquoted keys are accepted too.
            JsonObject textures = JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("textures");
            if (textures == null) {
                return Kind.NONE;
            }
            JsonElement skin = textures.get("SKIN");
            if (skin == null) {
                return Kind.DEFAULT_SKIN;
            }
            String url = skin.getAsJsonObject().get("url").getAsString();
            return url.isBlank() ? Kind.NONE : Kind.CUSTOM_SKIN;
        } catch (RuntimeException invalid) {
            return Kind.NONE;
        }
    }

    /** True for the skins bundled with the game, as opposed to downloaded ones. */
    public static boolean isDefaultSkinPath(String texturePath) {
        return texturePath.startsWith("textures/entity/player/");
    }
}
