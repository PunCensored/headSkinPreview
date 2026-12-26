package dev.headskinpreview.client;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import dev.headskinpreview.logic.TextureProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Turns a head's profile into a skin texture, using the same profile lookup and
 * skin download the game uses to draw the head icon. Never blocks: until a
 * result is ready, {@link #resolve} returns empty.
 */
final class HeadSkinResolver {
    record HeadSkin(Identifier texture, boolean slim) {
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("headskinpreview");
    private static final int MAX_ENTRIES = 64;

    /** Least recently used entry is dropped first. Only touched by the render thread. */
    private final Map<ResolvableProfile, CompletableFuture<Optional<HeadSkin>>> cache =
            new LinkedHashMap<>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<ResolvableProfile, CompletableFuture<Optional<HeadSkin>>> eldest) {
                    return size() > MAX_ENTRIES;
                }
            };

    Optional<HeadSkin> resolve(Minecraft client, ResolvableProfile profile) {
        return cache.computeIfAbsent(profile, key -> start(client, key)).getNow(Optional.empty());
    }

    void clear() {
        cache.clear();
    }

    private static CompletableFuture<Optional<HeadSkin>> start(Minecraft client, ResolvableProfile profile) {
        try {
            return load(client, profile).exceptionally(error -> {
                LOGGER.debug("Could not load the skin of a player head", error);
                return Optional.empty();
            });
        } catch (RuntimeException error) {
            LOGGER.debug("Could not read the profile of a player head", error);
            return CompletableFuture.completedFuture(Optional.empty());
        }
    }

    private static CompletableFuture<Optional<HeadSkin>> load(Minecraft client, ResolvableProfile profile) {
        PlayerSkin.Patch patch = profile.skinPatch();
        // A "texture" field in the profile replaces the skin with a resource pack texture.
        if (patch.body().isPresent()) {
            return CompletableFuture.completedFuture(
                    fromResourcePack(client, patch.body().get().texturePath(), patch));
        }
        // Looks up name-only or UUID-only profiles; profiles that carry data resolve at once.
        return profile.resolveProfile(client.services().profileResolver())
                .thenCompose(resolved -> download(client, resolved, patch));
    }

    private static Optional<HeadSkin> fromResourcePack(Minecraft client, Identifier texture, PlayerSkin.Patch patch) {
        if (client.getResourceManager().getResource(texture).isEmpty()) {
            return Optional.empty();
        }
        boolean slim = patch.model()
                .map(model -> model == PlayerModelType.SLIM)
                .orElse(texture.getPath().contains("/slim/"));
        return Optional.of(new HeadSkin(texture, slim));
    }

    private static CompletableFuture<Optional<HeadSkin>> download(Minecraft client, GameProfile profile,
                                                                  PlayerSkin.Patch patch) {
        TextureProperty.Kind kind = textureKind(profile);
        if (kind == TextureProperty.Kind.NONE) {
            return CompletableFuture.completedFuture(Optional.empty());
        }
        return client.getSkinManager().get(profile).thenApply(result -> result.flatMap(skin -> {
            Identifier texture = skin.body().texturePath();
            // A custom URL that comes back as a bundled skin was rejected by the game.
            if (kind == TextureProperty.Kind.CUSTOM_SKIN && TextureProperty.isDefaultSkinPath(texture.getPath())) {
                return Optional.empty();
            }
            boolean slim = patch.model().orElse(skin.model()) == PlayerModelType.SLIM;
            return Optional.of(new HeadSkin(texture, slim));
        }));
    }

    private static TextureProperty.Kind textureKind(GameProfile profile) {
        for (Property property : profile.properties().get("textures")) {
            return TextureProperty.classify(property.value());
        }
        return TextureProperty.Kind.NONE;
    }
}
