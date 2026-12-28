package dev.headskinpreview.client;

import dev.headskinpreview.logic.PreviewLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * Draws a standing player model with the game's own GUI skin renderer. The
 * outer layers (hat, jacket, sleeves, trouser legs) are parts of the baked
 * player layer, so they are drawn with the rest of it.
 */
final class PlayerModelPainter {
    // Same framing as the game's skin widget: a slight three-quarter view.
    private static final float PITCH = -5.0f;
    private static final float YAW = 30.0f;
    private static final float MODEL_HEIGHT = 2.125f;
    private static final float FIT = 0.97f;
    private static final float PIVOT_Y = -1.0625f;

    private Model.Simple wide;
    private Model.Simple slim;

    void paint(Minecraft client, GuiGraphicsExtractor graphics, HeadSkinResolver.HeadSkin skin,
               PreviewLayout.Box box) {
        Model.Simple model;
        if (skin.slim()) {
            if (slim == null) {
                slim = bake(client, ModelLayers.PLAYER_SLIM);
            }
            model = slim;
        } else {
            if (wide == null) {
                wide = bake(client, ModelLayers.PLAYER);
            }
            model = wide;
        }
        float scale = FIT * box.height() / MODEL_HEIGHT;
        graphics.skin(model, skin.texture(), scale, PITCH, YAW, PIVOT_Y,
                box.x(), box.y(), box.x() + box.width(), box.y() + box.height());
    }

    /** Drops the baked models so a resource reload is picked up next time. */
    void clear() {
        wide = null;
        slim = null;
    }

    private static Model.Simple bake(Minecraft client, ModelLayerLocation layer) {
        return new Model.Simple(client.getEntityModels().bakeLayer(layer), RenderTypes::entityTranslucent);
    }
}
